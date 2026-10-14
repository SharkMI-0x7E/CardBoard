/**
 * CardboardPowered - Bukkit/Spigot for Fabric
 * Copyright (C) 2020-2026 CardboardPowered.org and contributors
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 3 of the License, or (at your
 * option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser
 * General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 51 Franklin
 * Street, Fifth Floor, Boston, MA 02110-1301, USA.
 */
package org.cardboardpowered.egg;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.cardboardpowered.CardboardConfig;
import org.cardboardpowered.CardboardMod;

/**
 * Easter eggs 1 and 7, plus the 5.12 linkage quips (design doc 5.x).
 *
 * <p>Startup quips (policy focus, 02:00-05:00, startup #100/#1000, April Fools,
 * the 5.12 distance/streak/stuck/US-doldrums lines) are printed after the
 * research bureau's own startup sequence. Shutdown, first-player, last-player
 * and the 24h runtime quips are wired from their respective Mixin points.
 *
 * <p>Everything is wrapped so a quip can never break the game or hide a real
 * error.
 */
public final class MiscEggs {

    private static final String[][] POLICY = {
        {"\u653f\u7b56\u300c\u542f\u52a8\u670d\u52a1\u5668\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1aCardboard Ambition\uff08\u63d2\u4ef6\u517c\u5bb9\u6027 +10%\uff0c\u5185\u5b58 -X%\uff09",
            "National focus \"Boot Server\" completed. Acquired national spirit: Cardboard Ambition (plugin compatibility +10%, RAM -X%)"},
        {"\u653f\u7b56\u300c\u5de5\u4e1a\u6269\u5f20\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u519b\u5de5\u590d\u5408\u4f53\uff08\u63d2\u4ef6\u52a0\u8f7d\u901f\u5ea6 +X%\uff0c\u542f\u52a8\u65f6\u95f4 -X%\uff09",
            "National focus \"Industrial Expansion\" completed. Acquired national spirit: Military-Industrial Complex (plugin load speed +X%, startup time -X%)"},
        {"\u653f\u7b56\u300c\u57fa\u7840\u8bbe\u65bd\u5efa\u8bbe\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u57fa\u5efa\u72c2\u9b54\uff08\u5185\u5b58\u5360\u7528 -X%\uff0cTPS +X\uff09",
            "National focus \"Infrastructure Effort\" completed. Acquired national spirit: Infrastructure Fanatic (RAM usage -X%, TPS +X)"},
        {"\u653f\u7b56\u300c\u79d1\u7814\u7a81\u7834\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u7535\u5b50\u65f6\u4ee3\uff08\u6a21\u7ec4\u517c\u5bb9\u6027 +X%\uff0c\u5d29\u6e83\u7387 -X%\uff09",
            "National focus \"Research Breakthrough\" completed. Acquired national spirit: Electronic Age (mod compatibility +X%, crash rate -X%)"},
        {"\u653f\u7b56\u300c\u519b\u4e8b\u7406\u8bba\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u95ea\u7535\u6218\uff08\u542f\u52a8\u901f\u5ea6 +X%\uff0c\u63d2\u4ef6\u6570\u91cf +X\uff09",
            "National focus \"Military Theory\" completed. Acquired national spirit: Blitzkrieg (startup speed +X%, plugin count +X)"},
        {"\u653f\u7b56\u300c\u7a33\u5b9a\u56fd\u5185\u5c40\u52bf\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u793e\u4f1a\u7a33\u5b9a\uff08\u8fd0\u884c\u65f6\u957f +X \u5c0f\u65f6\uff0c\u5d29\u6e83\u7387 -X%\uff09",
            "National focus \"Stabilize the Nation\" completed. Acquired national spirit: Social Stability (uptime +X hours, crash rate -X%)"},
        {"\u653f\u7b56\u300c\u4e89\u53d6\u56fd\u9645\u652f\u6301\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u5916\u4ea4\u80dc\u5229\uff08\u5728\u7ebf\u4eba\u6570 +X\uff0c\u73a9\u5bb6\u7559\u5b58 +X%\uff09",
            "National focus \"Seek International Support\" completed. Acquired national spirit: Diplomatic Victory (player count +X, player retention +X%)"},
        {"\u653f\u7b56\u300c\u6218\u65f6\u7ecf\u6d4e\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u5168\u9762\u52a8\u5458\uff08\u5185\u5b58 -X%\uff0cTPS +X\uff09",
            "National focus \"War Economy\" completed. Acquired national spirit: Total Mobilization (RAM -X%, TPS +X)"},
        {"\u653f\u7b56\u300c\u88c5\u7532\u5148\u950b\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u88c5\u7532\u90e8\u961f\uff08\u6a21\u7ec4\u6570\u91cf +X\uff0c\u517c\u5bb9\u6027 +X%\uff09",
            "National focus \"Armored Vanguard\" completed. Acquired national spirit: Panzer Corps (mod count +X, compatibility +X%)"},
        {"\u653f\u7b56\u300c\u7a7a\u4e2d\u4f18\u52bf\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u5236\u7a7a\u6743\uff08\u542f\u52a8\u65f6\u95f4 -X%\uff0c\u63d2\u4ef6\u52a0\u8f7d +X%\uff09",
            "National focus \"Air Superiority\" completed. Acquired national spirit: Air Supremacy (startup time -X%, plugin loading +X%)"},
        {"\u653f\u7b56\u300c\u6838\u6b66\u5668\u8ba1\u5212\u300d\u5df2\u5b8c\u6210\uff0c\u83b7\u5f97\u56fd\u5bb6\u7cbe\u795e\uff1a\u6838\u5a01\u6192\uff08\u5185\u5b58 -X%\uff0c\u7a33\u5b9a\u6027 +X%\uff09",
            "National focus \"Nuclear Program\" completed. Acquired national spirit: Nuclear Deterrence (RAM -X%, stability +X%)"}
    };

    private static volatile boolean milestone100Printed = false;
    private static volatile boolean milestone1000Printed = false;
    private static volatile boolean firstPlayerPrinted = false;
    private static volatile boolean runtimeTimerStarted = false;
    private static ScheduledExecutorService runtimeTimer;

    private MiscEggs() {
        // static utility
    }

    /** Startup quips: policy focus (egg 1), egg 7 startup items, and 5.12 linkage. */
    public static void printStartupQuips(ResearchState state, long prevStartMillis) {
        if (!CardboardConfig.EASTER_EGGS) {
            return;
        }
        try {
            printPolicy();
            printEgg7Startup(state);
            printLinkage(state, prevStartMillis);
        } catch (Throwable ignored) {
            // must never break startup
        }
    }

    private static void printPolicy() {
        if (CardboardMod.random.nextInt(100) < 50) {
            int idx = CardboardMod.random.nextInt(POLICY.length);
            String[] line = buildPolicy(idx);
            CardboardMod.LOGGER.info(line[0]);
            CardboardMod.LOGGER.info(line[1]);
        }
    }

    private static String[] buildPolicy(int idx) {
        String[] base = POLICY[idx];
        if (idx != 0) {
            return base;
        }
        // Policy #1 uses the real memory usage percentage (design doc egg 1 note).
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        int mem = (int) Math.round((double) used / rt.maxMemory() * 100);
        String zh = base[0].replace("X%", mem + "%");
        String en = base[1].replace("X%", mem + "%");
        return new String[]{zh, en};
    }

    private static void printEgg7Startup(ResearchState state) {
        int hour = LocalTime.now().getHour();
        if (hour >= 2 && hour < 5) {
            info("[cardboard] \u51cc\u6668\u4e09\u70b9\u5f00\u670d\u3002\u7814\u53d1\u5c40\u8868\u793a\u7406\u89e3\uff0c\u5e76\u9012\u4e0a\u4e86\u4e00\u676f\u5496\u5561\u3002",
                "[cardboard] Starting the server at 3 AM. The Bureau understands, and hands you a coffee.");
        }
        if (state.total_starts == 100 && !milestone100Printed) {
            milestone100Printed = true;
            info("[cardboard] \u8fd9\u662f\u7b2c 100 \u6b21\u542f\u52a8\u3002Cardboard \u5df2\u7ecf\u5f00\u59cb\u6709\u70b9\u5305\u6d46\u4e86\u3002",
                "[cardboard] This is startup #100. Cardboard is starting to develop a nice patina.");
        }
        if (state.total_starts == 1000 && !milestone1000Printed) {
            milestone1000Printed = true;
            info("[cardboard] \u7b2c 1000 \u6b21\u542f\u52a8\u3002\u4f60\u786e\u5b9a\u4e0d\u662f\u5728\u5237\u542f\u52a8\u6b21\u6570\uff1f",
                "[cardboard] Startup #1000. You're not just farming startup counts, are you?");
        }
        LocalDate today = LocalDate.now();
        if (today.getMonthValue() == 4 && today.getDayOfMonth() == 1) {
            info("[cardboard] \u4eca\u5929\u662f\u611a\u4eba\u8282\u3002Cardboard \u51b3\u5b9a\u4eca\u5929\u4e0d\u62a5\u9519\u3002\u5f00\u73a9\u7b11\u7684\uff0c\u8be5\u62a5\u8fd8\u5f97\u62a5\u3002",
                "[cardboard] Today is April Fools'. Cardboard decided not to log errors today. Just kidding, it still will.");
        }
    }

    private static void printLinkage(ResearchState state, long prevStartMillis) {
        // 5.12-1: >24h since last start.
        if (prevStartMillis > 0) {
            long gapHours = (System.currentTimeMillis() - prevStartMillis) / 3_600_000L;
            if (gapHours > 24) {
                info("Cardboard \u7814\u53d1\u5c40 \u2502 \u4f60\u56de\u6765\u4e86\u3002\u7814\u53d1\u5c40\u7b49\u4e86\u4f60 " + gapHours + " \u5c0f\u65f6\u3002",
                    "Cardboard Research Bureau \u2502 You're back. The Bureau waited " + gapHours + " hours.");
            }
        }
        // 5.12-2: 7-day perfect attendance.
        if (state.daily_streak >= 7) {
            info("Cardboard \u7814\u53d1\u5c40 \u2502 \u672c\u5468\u5168\u52e4\u3002\u540e\u52e4\u90e8\u95e8\u8868\u793a\u6ee1\u610f\uff0c\u4f46\u4e0d\u53d1\u5956\u91d1\u3002",
                "Cardboard Research Bureau \u2502 Perfect attendance this week. Logistics is satisfied, but no bonus.");
        }
        // 5.12-3: a line stuck on the same node for >20 starts.
        for (int li = 0; li < VehicleData.LINES.length; li++) {
            ResearchState.LineState ls = state.lines.get(VehicleData.LINES[li]);
            if (ls.stuck_count > 20 && (ls.stuck_count - 21) % 20 == 0) {
                String vehicle = (ls.completed < 12)
                    ? VehicleData.MAIN_VEHICLES[li][ls.completed][0] : "";
                info("Cardboard \u7814\u53d1\u5c40 \u2502 \u4f60\u5728 " + vehicle
                        + " \u4e0a\u5361\u4e86 " + ls.stuck_count + " \u6b21\u4e86\u3002\u8981\u4e0d\u8981\u6362\u4e2a\u7ebf\uff1f",
                    "Cardboard Research Bureau \u2502 You've been stuck on " + vehicle
                        + " for " + ls.stuck_count + " starts. Maybe try another line?");
            }
        }
        // 5.12-4: US tree at >=90% main progress, small chance.
        if (CardboardMod.random.nextInt(100) < 10) {
            for (int li : new int[]{2, 5}) { // usa_tank, usa_air
                ResearchState.LineState ls = state.lines.get(VehicleData.LINES[li]);
                if (ls.completed < 12) {
                    double frac = ls.completed + (double) ls.current_rp / VehicleData.NODE_RP[ls.completed];
                    if (frac >= 10.8) { // 90% of 12 nodes
                        CardboardMod.LOGGER.info("[cardboard] \u7f8e\u7cfb\u7814\u53d1\u8fdb\u5ea6\uff1aM60 \u2192 M1A1");
                        CardboardMod.LOGGER.info("[cardboard] \uff08\u7814\u53d1\u5c40\u5907\u6ce8\uff1a\u4e0a\u4e00\u4efb\u8f66\u957f\u8d26\u53f7\u5df2\u5c01\u7981\uff0c\u672c\u8f66\u7531\u82cf\u7cfb\u8f6c\u5c97\u9a7e\u9a76\u5458\u63a5\u624b\uff09");
                        CardboardMod.LOGGER.info("[cardboard] US tree progress stalled.");
                        CardboardMod.LOGGER.info("[cardboard] (Note: previous US account permanently banned. Driver reassigned from Soviet line.)");
                        break;
                    }
                }
            }
        }
    }

    /** Egg 7-4: normal shutdown. Print only; never touch lifecycle methods. */
    public static void printShutdownQuip() {
        if (!CardboardConfig.EASTER_EGGS) {
            return;
        }
        try {
            info("[cardboard] \u670d\u52a1\u5668\u6b63\u5728\u5173\u95ed\u3002Cardboard \u6536\u62eb\u597d\u4e1c\u897f\uff0c\u5173\u706f\uff0c\u8d70\u4e86\u3002",
                "[cardboard] Server shutting down. Cardboard packs up, turns off the lights, and leaves.");
        } catch (Throwable ignored) {
            // never interfere with shutdown
        }
    }

    /** Egg 7-5: first player path this run. Print once per JVM. */
    public static void onFirstPlayer() {
        if (!CardboardConfig.EASTER_EGGS) {
            return;
        }
        try {
            if (firstPlayerPrinted) {
                return;
            }
            firstPlayerPrinted = true;
            info("[cardboard] \u6b63\u5728\u52a0\u8f7d ServerPlayer \u7c7b\u3002\u662f\u7684\uff0c\u73a9\u5bb6\u4e5f\u662f\u7c7b\u3002\u54f2\u5b66\u95ee\u9898\uff0c\u4e0d\u5c55\u5f00\u3002",
                "[cardboard] Loading ServerPlayer class. Yes, players are classes too. Philosophical question, moving on.");
        } catch (Throwable ignored) {
            // ignore
        }
    }

    /** Egg 7-6: last player just left (online count -> 0). */
    public static void onLastPlayerLeft(int playerCountBeforeRemoval) {
        if (!CardboardConfig.EASTER_EGGS) {
            return;
        }
        try {
            // Called from PlayerList#remove HEAD; the leaving player is still in the
            // list at that point, so size()==1 means this quit empties the server.
            if (playerCountBeforeRemoval != 1) {
                return;
            }
            info("[cardboard] \u670d\u52a1\u5668\u7a7a\u4e86\u3002Cardboard \u7ee7\u7eed\u8fd0\u884c\uff0c\u56e0\u4e3a\u8fd9\u662f\u5b83\u7684\u5de5\u4f5c\u3002",
                "[cardboard] Server empty. Cardboard keeps running, because that's its job.");
        } catch (Throwable ignored) {
            // ignore
        }
    }

    /** Egg 7-8: every 24h of continuous runtime. Re-arms each JVM start. */
    public static synchronized void startRuntimeTimer() {
        if (!CardboardConfig.EASTER_EGGS) {
            return;
        }
        if (runtimeTimerStarted) {
            return;
        }
        runtimeTimerStarted = true;
        try {
            runtimeTimer = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "CardboardEggRuntimeQuip");
                t.setDaemon(true);
                return t;
            });
            runtimeTimer.scheduleAtFixedRate(() -> {
                try {
                    ResearchState state = ResearchConfig.load().state;
                    if (state.all_complete_celebrated) {
                        return; // nothing more to say
                    }
                    info("[cardboard] \u670d\u52a1\u5668\u5df2\u8fde\u7eed\u8fd0\u884c 24 \u5c0f\u65f6\u3002Cardboard \u6709\u70b9\u7d2f\u4e86\uff0c\u4f46\u6ca1\u8bf4\u3002",
                        "[cardboard] Server has been up for 24 hours straight. Cardboard is a bit tired, but didn't say anything.");
                    state.last_24h_milestone += 1;
                    ResearchConfig.save(state);
                } catch (Throwable ignored) {
                    // never break the server
                }
            }, 24, 24, TimeUnit.HOURS);
        } catch (Throwable ignored) {
            // timer failure must not break the server
        }
    }

    private static void info(String zh, String en) {
        CardboardMod.LOGGER.info(zh);
        CardboardMod.LOGGER.info(en);
    }
}
