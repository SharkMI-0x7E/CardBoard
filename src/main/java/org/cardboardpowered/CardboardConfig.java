/**
 * Cardboard - Spigot/Paper for Fabric
 * Copyright (C) 2020-2026 CardboardPowered.org and contributors
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 3
 * of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package org.cardboardpowered;

import me.isaiah.config.FileConfiguration;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.cardboardpowered.library.Libraries;

public class CardboardConfig {

	private static final int CONFIG_VERSION = 1;
    
	private static DefaultConfig DEFAULT_CONF = new DefaultConfig()
			.addSection(new ConfigSection()
				.comments(
						"# This is the Configuration file for Cardboard",
			 		   "# config-version internal use, do not modify"
				)
				.keys("config-version")
				.values("" + CONFIG_VERSION)
			)
			.addSection(new ConfigSection("chat-mixin")
				.comments(
						"# Invoke ChatEvent from PlayerManager instead of NetworkHandler",
						"# This can solve issues with other mods that overwrite the chat method,"
				)
				.keys("use_alternative_chat_mixin")
				.values("false")
			)
			.addSection(new ConfigSection("registry-command-fix")
				.comments(
						"# Registry Command Fix",
						"# Commands like \"/give\" or \"/setblock\" don't work when",
						"# executed by entities unless \"minecraft:\" prefix is specified.",
						"# Enabling will break chat signatures."
				)
				.keys("registry-command-fix")
				.values("true")
			)
			.addSection(new ConfigSection("reflection-remapper-skip")
				.comments(
						"# Reflection Remapper Skip",
						"# Our current Reflection remapper might cause issues with some plugins",
						"# You can add plugin names here (that dont use Reflection) to our SKIP array"
				)
				.keys("skip_reflection_for_plugin")
				.values("\n\t- vault\n\t- worldguard")
			)
			.addSection(new ConfigSection("forcefully-disable-mixins")
				.comments(
						"# Forcefully Disable Mixins - If a mixin is causing an issue you can disable it here"
				)
				.keys("mixin-force-disable")
				.values("\n\t- None")
			)
			.addSection(new ConfigSection("register-mods-command")
				.comments(
						"# Register '/mods' Command",
						"# This will add a command to view all Fabric mods similar to /plugins"
				)
				.keys("add-mods-command")
				.values("true")
			)
			.addSection(new ConfigSection("auto-conflict-resolution")
			.comments(
					"# Automatic Mod Conflict Resolution",
					"# When enabled, Cardboard automatically reads the mod-compatibility.yml",
					"# and handles known mixin conflicts with other Fabric mods."
			)
			.keys("auto_conflict_resolution")
			.values("true")
		)
		.addSection(new ConfigSection("mixin-conflict-detection")
			.comments(
					"# Mixin Conflict Detection",
					"# When enabled, Cardboard scans all loaded mods at startup",
					"# and reports potential Mixin conflicts.",
					"# This is a developer diagnostic, disabled by default."
			)
			.keys("runtime_conflict_scan", "conflict_scan_json_output", "auto_disable_fatal_conflicts")
			.values("false", "false", "false")
		)
		.addSection(new ConfigSection("prefix-loggers")
				.comments(
						"# Console Logging - ",
						"# \tLog Prefix: Add a prefix to loggers with the plugins's ID like in Paper (ex: '[Essentials]')",
						"# \tColor Strip: will strip all Bukkit ChatColor info from Console text",
						"# \tColored Console: colorize Cardboard's own log lines on the terminal (not written to latest.log)",
						"# \tColor Pattern: log4j2 pattern for the colored console line; 'default' = built-in multi-color layout",
						"# (Colored console works alongside BetterFabricConsole; the logger prefix stays off when it is present)"
				)
				.keys("prefix-loggers", "should-strip-console-color", "colored-console", "console-color-pattern")
				.values("true", "false", "true", "default")
			)
			.addSection(new ConfigSection("debug-stuff")
				.comments(
						"# Debug Mode - Set to true to enable all debug logging below",
						"# Set to false to disable all debug logging regardless of individual settings",
						"# Individual debug_* keys below act as sub-toggles when debug_mode is true"
				)
				.keys("debug_mode")
				.values("false")
			)
			.addSection(new ConfigSection("debug-options")
				.comments(
						"# \tdebug_print_event_call: Print event call information",
						"# \tdebug_print_all_calls: Print verbose NMS remap calls",
						"# \tdebug_player: Print player-related debug info",
						"# \tdebug_other: Print other debug info",
						"# \tdebug_print_remaputil: Print RemapUtils mapping details"
				)
			.keys("debug_print_event_call", "debug_print_all_calls", "debug_player", "debug_other", "debug_print_remaputil")
			.values("false", "false", "false", "false", "false")
		)
		.addSection(new ConfigSection("easter-eggs")
			.comments(
					"# Easter Eggs - opt-in, text-only console flavor",
					"# OFF by default. When false, no egg logic runs and no egg files are written.",
					"# When true, enables the Cardboard 'Research Bureau' and other console quips.",
					"# The bureau's own progress lives in research.json (written by gameplay), not here."
			)
			.keys("easter-eggs")
			.values("false")
		);

	private static class DefaultConfig {
		private ArrayList<ConfigSection> sections;
		
		public DefaultConfig() {
			this.sections = new ArrayList<>();
		}
		
		public DefaultConfig addSection(ConfigSection sec) {
			this.sections.add(sec);
			return this;
		}
		
		public String asString() {
			return sections.stream()
					.map(ConfigSection::asString)
					.collect(Collectors.joining("\n"));
		}
	}
	
	private static class ConfigSection {
		
		private String name;
		private String[] comments;
		private String[] keys;
		private String[] values;
		
		public ConfigSection() {
			this.name = "";
		}
		
		public ConfigSection(String name) {
			this.name = name;
		}
		
		public ConfigSection comments(String... strs) {
			this.comments = strs;
			return this;
		}
		
		public ConfigSection keys(String... strs) {
			this.keys = strs;
			return this;
		}
		
		public ConfigSection values(String... strs) {
			this.values = strs;
			return this;
		}

		public String joinKeyValuePairs() {
			return IntStream.range(0, Math.min(keys.length, values.length))
							.mapToObj(i -> keys[i] + (values[i].contains("\n") ? ":" : ": ") + values[i])
							.collect(Collectors.joining("\n"));
		}

		public String asString() {
			return String.join("\n", comments) + "\n" + joinKeyValuePairs() + "\n";
		}

	}

	private static final String DEF_CONFIG_TEXT = DEFAULT_CONF.asString();

    public static ArrayList<String> disabledMixins = new ArrayList<>();
    public static boolean ALT_CHAT = false;
	public static boolean REGISTRY_COMMAND_FIX = true;
	
    public static boolean DEBUG_MODE = false;
    public static boolean DEBUG_EVENT_CALL = false;
    public static boolean DEBUG_VERBOSE_CALLS = false;
    public static boolean DEBUG_OTHER = false;
    public static boolean DEBUG_PLAYER = false;
    public static boolean DEBUG_LOG_REMAP = false;
    public static boolean DEBUG_REMAP_WE = false;

	public static boolean addModsCommand = true;
	public static boolean addPluginPrefixToLogger = true;
	public static boolean shouldStripConsoleColor = false;
	public static boolean coloredConsole = true;
	public static String consoleColorPattern = "default";
	public static boolean autoConflictResolution = true;
	public static boolean runtimeConflictScan = false;
	public static boolean conflictScanJsonOutput = false;
	public static boolean autoDisableFatalConflicts = false;
	public static boolean EASTER_EGGS = false;

    public static void setup() throws Exception {
        File fabDir = FabricLoader.getInstance().getConfigDir().toFile();
        File oldDir = new File(fabDir, "bukkit4fabric");
        File dir = new File(fabDir, "cardboard");
        if (oldDir.exists()) {
            for (File fi : oldDir.listFiles()) fi.renameTo(new File(dir, fi.getName()));
            oldDir.delete();
        }

        dir.mkdirs();
        File f = new File(dir, "cardboard-config.yml");
        save_default(f);

        File oldConfig = new File(fabDir, "cardboard.yml");
        if (oldConfig.exists()) {
            migrate_config(oldConfig, f);
        }

        fill_missing_config_keys(f);

        FileConfiguration config = new FileConfiguration(f);
        ALT_CHAT = config.getBoolean("use_alternative_chat_mixin");
		REGISTRY_COMMAND_FIX = config.getBoolean("registry-command-fix");

        ArrayList<String> disables = (ArrayList<String>)config.getObject("mixin-force-disable");
        disabledMixins.clear(); // avoid unbounded growth when config is reloaded
        disabledMixins.addAll(disables);
        
        try {
        	setup_debug(config);
        } catch (Exception ignore) {
        	// Entry does not exist.
        }
        
        addModsCommand = config.getOrDefault("add-mods-command", true);
        addPluginPrefixToLogger = config.getOrDefault("prefix-plugin-logger", true);
        shouldStripConsoleColor = config.getOrDefault("should-strip-console-color", false);
        coloredConsole = config.getOrDefault("colored-console", true);
        consoleColorPattern = config.getOrDefault("console-color-pattern", "default");
        autoConflictResolution = config.getOrDefault("auto_conflict_resolution", true);
        runtimeConflictScan = config.getOrDefault("runtime_conflict_scan", false);
        conflictScanJsonOutput = config.getOrDefault("conflict_scan_json_output", false);
        autoDisableFatalConflicts = config.getOrDefault("auto_disable_fatal_conflicts", false);
        EASTER_EGGS = config.getOrDefault("easter-eggs", false);
        
        if (shouldStripConsoleColor && isBetterConsole()) {
        	shouldStripConsoleColor = false;
        }
    }
    
    public static boolean shouldAddPrefixToLoggers() {
    	return addPluginPrefixToLogger && !isBetterConsole();
    }
    
    public static boolean isBetterConsole() {
    	return checkIfModLoaded("better-fabric-console") || checkIfModLoaded("org_jline_jline");
    }
    
    private static boolean checkIfModLoaded(String modId) {
    	boolean isLoaded = FabricLoader.getInstance().isModLoaded(modId);
    	boolean isPresent = FabricLoader.getInstance().getModContainer(modId).isPresent();
    	return isLoaded || isPresent;
    }
    
    private static void setup_debug(FileConfiguration config) throws Exception {
        DEBUG_MODE = config.getOrDefault("debug_mode", false);
        DEBUG_EVENT_CALL = config.getOrDefault("debug_print_event_call", false);
        DEBUG_VERBOSE_CALLS =  config.getOrDefault("debug_print_all_calls", false);
        DEBUG_OTHER = config.getOrDefault("debug_other", false);
        DEBUG_PLAYER = config.getOrDefault("debug_player", false);
        DEBUG_LOG_REMAP = config.getOrDefault("debug_print_remaputil", false);
        DEBUG_REMAP_WE = config.getOrDefault("debug_print_remap_for_worldedit", false);

        if (!DEBUG_MODE) {
            DEBUG_EVENT_CALL = false;
            DEBUG_VERBOSE_CALLS = false;
            DEBUG_OTHER = false;
            DEBUG_PLAYER = false;
            DEBUG_LOG_REMAP = false;
            DEBUG_REMAP_WE = false;
        }

        String extraJar = config.getOrDefault("debug_extra_lib_file", "debug_extra.jar");
        if (extraJar.length() > 2) {
        	File file = new File(new File("lib"), extraJar);
            if (file.exists()) {
	            try {
	                Libraries.propose(file);
	            } catch (Exception e) {
	                e.printStackTrace();
	            }
        	}
        }
    }

    private static boolean fill_missing_config_keys(File configFile) throws IOException {
        String existing = Files.readString(configFile.toPath());
        StringBuilder added = new StringBuilder();
        for (ConfigSection section : DEFAULT_CONF.sections) {
            boolean sectionMissing = false;
            for (String key : section.keys) {
                if (!existing.contains(key + ":")) {
                    sectionMissing = true;
                    break;
                }
            }
            if (sectionMissing) {
                added.append("\n").append(section.asString());
            }
        }
        if (added.length() == 0) return false;

        File backup = new File(configFile.getParentFile(), configFile.getName() + ".bak");
        Files.copy(configFile.toPath(), backup.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        Files.writeString(configFile.toPath(), existing + "\n# [Auto-generated] Missing configuration keys added on startup:\n" + added.toString());
        return true;
    }

    private static void save_default(File file) throws IOException {
        if (!file.exists()) {
            file.createNewFile();
            Files.write(file.toPath(), DEF_CONFIG_TEXT.getBytes());
        }
    }

    private static void migrate_config(File oldConfig, File newConfig) throws IOException {
        System.out.println("Migrating old configuration...");
        for (String line : Files.readAllLines(oldConfig.toPath())) {
            if (line.startsWith("#")) continue;
            if (line.indexOf('=') != -1) {
                line = line.trim();
                String val = line.split("=")[1];
                if (line.startsWith("use_alternative_chat_mixin")) ALT_CHAT = Boolean.valueOf(val);
                if (line.startsWith("mixin_force_disable")) {
                    if (val.startsWith("org.cardboardpowered.mixin."))
                        disabledMixins.add(val);
                    else disabledMixins.add("org.cardboardpowered.mixin." + val);
                }
            }
        }

        StringBuilder con = new StringBuilder();
        for (String line : Files.readAllLines(newConfig.toPath())){con.append(line).append("\n");}
        con = new StringBuilder(con.toString()
		        .replace("use_alternative_chat_mixin: false", "use_alternative_chat_mixin: " + ALT_CHAT));
        Files.write(newConfig.toPath(), con.toString().getBytes());
        oldConfig.delete();
    }

}
