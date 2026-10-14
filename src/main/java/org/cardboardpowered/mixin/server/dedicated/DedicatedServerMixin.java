/**
 * CardboardPowered - Bukkit/Spigot for Fabric
 * Copyright (C) CardboardPowered.org and contributors
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package org.cardboardpowered.mixin.server.dedicated;

import org.cardboardpowered.BukkitLogger;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.plugin.PluginLoadOrder;
import org.bukkit.plugin.java.JavaPluginLoader;
import org.cardboardpowered.CardboardConfig;
import org.cardboardpowered.egg.EggErrorAppender;
import org.cardboardpowered.egg.MiscEggs;
import org.cardboardpowered.egg.ResearchBureau;
import org.cardboardpowered.bridge.server.dedicated.DedicatedServerBridge;
import org.cardboardpowered.impl.util.CardboardMagicNumbers;
import org.cardboardpowered.mixin.server.MCServerMixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
import java.util.List;
import net.minecraft.server.ConsoleInput;
import net.minecraft.server.dedicated.DedicatedPlayerList;
import net.minecraft.server.dedicated.DedicatedServer;

@Mixin(DedicatedServer.class)
public abstract class DedicatedServerMixin extends MCServerMixin implements DedicatedServerBridge {

	@Shadow
	@Final
	private List<ConsoleInput> consoleInput;

	@Inject(at = @At(value = "HEAD"), method = "initServer()Z")
	private void initVar(CallbackInfoReturnable<Boolean> callbackInfo) {
		CraftServer.server = (DedicatedServer) (Object) this;
	}

	@Inject(at = @At(value = "JUMP", ordinal = 8), method = "initServer()Z")
	private void init(CallbackInfoReturnable<Boolean> ci) {

		// Register Bukkit Enchantments
		// for(Enchantment enchantment : Registries.ENCHANTMENT) {
		//     TODO: check for 1.20.3+
        //     TODO note: Do we really need this? like this TODO note as we can just uncomment this
		//     org.bukkit.enchantments.Enchantment.registerEnchantment(new CardboardEnchantment(enchantment));
		// }

		CardboardMagicNumbers.test();
		CardboardMagicNumbers.setupUnknownModdedMaterials();

		DedicatedServer server = (DedicatedServer) (Object) this;

		System.setProperty("bukkit.version", "Cardboard");

		server.setPlayerList(new DedicatedPlayerList(server, server.registries(), playerDataStorage));

		CraftServer craftServer = new CraftServer(server);

		Bukkit.setServer(craftServer);
		CraftServer.server = server;
		CraftServer.INSTANCE = craftServer;

		org.spigotmc.SpigotConfig.init(new File("spigot.yml"));

		Bukkit.getLogger().info("Loading Bukkit plugins...");
		File pluginsDir = new File("plugins");
		pluginsDir.mkdir();

		Bukkit.getPluginManager().registerInterface(JavaPluginLoader.class);

		craftServer.loadPlugins();
		craftServer.enablePlugins(PluginLoadOrder.STARTUP);

		Bukkit.getLogger().info("");
	}

	// Runs after plugins are loaded and the server is up (design doc 5.1/5.5/5.9).
	// Only drives the research bureau after a successful init; the bureau never
	// throws, so it can never interfere with real startup errors.
	@Inject(at = @At("TAIL"), method = "initServer()Z")
	private void eggResearchBureau(CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue()) {
			return;
		}
		// Idempotent; re-adds the error-quip appender if logging was reconfigured.
		EggErrorAppender.register();
		ResearchBureau.onServerReady();
		// Egg 1 / egg 7 startup items / 5.12 linkage, after the bureau's own sequence.
		MiscEggs.printStartupQuips(ResearchBureau.getState(), ResearchBureau.getPrevStartMillis());
		// Egg 7-8: 24h runtime quip timer.
		MiscEggs.startRuntimeTimer();
	}

	@Inject(at = @At("TAIL"), method = "onServerExit")
	public void killProcess(CallbackInfo ci) {
		BukkitLogger.getLogger().info("Goodbye!");
		// Egg 7-4: normal shutdown quip. Print only; never touches lifecycle methods.
		MiscEggs.printShutdownQuip();
		// NOTE: do NOT call server.stopServer() here. MinecraftServer.runServer()
		// already ran stopServer() (with the Bukkit plugin shutdown + world save)
		// before onServerExit. Calling it again starts a SECOND save pass while the
		// chunk storage is already shutting down -> hangs forever on
		// "Saving chunks for level ... overworld" and the process never exits.
		//
		// Even a perfectly clean shutdown can leave non-daemon threads behind: our own pools,
		// and pools owned by plugins / shaded libraries (e.g. a plugin's bundled bStats creates
		// "bStats-Metrics"). The JVM only exits once EVERY non-daemon thread has finished, so we
		// must not depend on third parties being well-behaved. Report what is left, then exit
		// deterministically. See docs/ai/entries/BUG-019-non-daemon-pool-thread-blocks-jvm-exit.md
		java.util.List<String> lingering = new java.util.ArrayList<>();
		for (Thread t : Thread.getAllStackTraces().keySet()) {
			if (t == Thread.currentThread() || t.isDaemon() || !t.isAlive()) continue;
			// DestroyJavaVM is the JVM's own "wait for non-daemon threads" thread, not a leak.
			if ("DestroyJavaVM".equals(t.getName())) continue;
			lingering.add(t.getName());
		}
		if (!lingering.isEmpty()) {
			BukkitLogger.getLogger().warning("Shutdown report: " + lingering.size()
					+ " non-daemon thread(s) still alive at shutdown: " + lingering);
		}
		// Force the exit unconditionally. This MATCHES UPSTREAM Cardboard's killProcess(),
		// which also calls halt(0) right here (a fork once removed it by mistake - see BUG-019).
		// World saving has already finished (stopServer ran before onServerExit), so halting now
		// cannot lose data. halt() runs no shutdown hooks and cannot be blocked by a stuck hook.
		// We deliberately do NOT use System.exit(): it runs shutdown hooks while holding the
		// Shutdown.class monitor, so a blocking hook would also block Ctrl+C, leaving only "kill -9".
		// See docs/ai/entries/BUG-019-non-daemon-pool-thread-blocks-jvm-exit.md
		Runtime.getRuntime().halt(0);
	}

	/**
	 * @author BukkitFabric
	 * @reason ServerCommandEvent
	 */
	@Overwrite
	public void handleConsoleInputs() {
		while (!this.consoleInput.isEmpty()) {
			ConsoleInput servercommand = (ConsoleInput) this.consoleInput.remove(0);

			ServerCommandEvent event = new ServerCommandEvent(CraftServer.INSTANCE.getConsoleSender(), servercommand.msg);

			CraftServer.INSTANCE.getPluginManager().callEvent(event);

			if (event.isCancelled()) continue;

			servercommand = new ConsoleInput(event.getCommand(), servercommand.source);

			CraftServer.INSTANCE.dispatchServerCommand(
					CraftServer.INSTANCE.getConsoleSender(),
					servercommand
			);
		}
	}

	@Inject(method = "enforceSecureProfile", at = @At("HEAD"), cancellable = true)
	public void dontEnforceWithFix(CallbackInfoReturnable<Boolean> cir) {
		if (CardboardConfig.REGISTRY_COMMAND_FIX)
			cir.setReturnValue(false);
	}

	@Override
	public boolean isDebugging() {
		return false;
	}
}
