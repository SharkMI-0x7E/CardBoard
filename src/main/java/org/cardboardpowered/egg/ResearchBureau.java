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
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.cardboardpowered.CardboardConfig;
import org.cardboardpowered.CardboardMod;

/**
 * Core logic for the research bureau easter egg (design doc 5.x).
 *
 * <p>On every server start it grants RP to each line's main node, advances
 * progression, unlocks side branches, prints the bureau's startup sequence
 * (ready lines, active-line progress, archive password) and the completion
 * broadcasts / all-complete celebration, then persists state.
 *
 * <p>This class is the single entry point driven by DedicatedServerMixin.
 * It must never throw: any failure is swallowed and logged so it can never
 * break server startup or hide a real error.
 */
public final class ResearchBureau {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Last loaded state, exposed for other egg modules (policy / misc quips).
    private static ResearchState currentState;
    // Start time recorded BEFORE this startup overwrites it (for the >24h gap quip).
    private static long prevStartMillis;

    // (line:node) -> { zhLine, enLine } completion broadcasts (design doc 5.6, 16 specials).
    private static final Map<String, String[]> SPECIAL = new LinkedHashMap<>();
    static {
        SPECIAL.put("germany_tank:4", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1a\u864e\u5f0f E \u578b\uff01\u5df2\u9a71\u5165 Cardboard \u8f66\u5e93\u3002",
            "\u2605 Research complete: Tiger I! Rolled into the Cardboard garage."});
        SPECIAL.put("germany_tank:5", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1a\u9ed1\u8c79 D \u578b\uff01\u6218\u4e89\u540e\u671f\u7684\u4e3b\u529b\uff0c\u8bf7\u9a8c\u6536\u3002",
            "\u2605 Research complete: Panther D! The late-war workhorse, at your service."});
        SPECIAL.put("germany_tank:8", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1a\u8c79 1\uff01\u5fb7\u56fd\u6218\u540e\u7b2c\u4e00\u8f86\uff0c\u8bf7\u6162\u7528\u3002",
            "\u2605 Research complete: Leopard 1! Germany's first postwar tank. Enjoy."});
        SPECIAL.put("soviet_tank:3", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aT-34-76\uff01\u536b\u56fd\u6218\u4e89\u7684\u810a\u6881\u3002",
            "\u2605 Research complete: T-34/76! The backbone of the Great Patriotic War."});
        SPECIAL.put("soviet_tank:5", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aT-34-85\uff01\u540c\u5fd7\uff0c\u4e0a\u8f66\u3002",
            "\u2605 Research complete: T-34-85! Hop in, comrade."});
        SPECIAL.put("soviet_tank:10", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aT-80U\uff01\u71c3\u6c14\u8f6e\u673a\uff0c\u6cb9\u8d39\u81ea\u7406\u3002",
            "\u2605 Research complete: T-80U! Gas turbine \u2014 fuel not included."});
        SPECIAL.put("soviet_tank:12", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aT-90A\uff01\u710a\u63a5\u70ae\u5854\uff0c\u8bda\u610f\u6ee1\u6ee1\u3002",
            "\u2605 Research complete: T-90A! Welded turret, maximum sincerity."});
        SPECIAL.put("usa_tank:4", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aM4 \u8c22\u5c14\u66fc\uff01\u6d41\u6c34\u7ebf\u9020\u51fa\u6765\u7684\u4f20\u5947\u3002",
            "\u2605 Research complete: M4 Sherman! A legend mass-produced on the line."});
        SPECIAL.put("usa_tank:5", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aM4A3E8\uff01\u8c22\u5c14\u66fc\u5bb6\u65cf\u53c8\u6dfb\u4e00\u8f86\u3002",
            "\u2605 Research complete: M4A3E8! Another Sherman joins the family."});
        SPECIAL.put("usa_tank:10", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aM1A2\uff01\u8d2b\u94c0\u88c5\u7532\uff0c\u5feb\u9012\u5230\u8d27\u3002",
            "\u2605 Research complete: M1A2! Depleted uranium armor, delivered."});
        SPECIAL.put("germany_air:2", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aBf 109 F-4\uff01\u5e1d\u56fd\u7684\u6c27\u6c14\u9762\u7f72\u3002",
            "\u2605 Research complete: Bf 109 F-4! The Reich's improvised oxygen mask."});
        SPECIAL.put("germany_air:6", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aMe 262\uff01\u55b7\u6c14\u65f6\u4ee3\uff0c\u4ece Cardboard \u5f00\u59cb\u3002",
            "\u2605 Research complete: Me 262! The jet age starts on Cardboard."});
        SPECIAL.put("germany_air:12", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1a\u53f0\u98ce\uff01\u6b27\u6d32\u8054\u5408\uff0cCardboard \u72ec\u4eab\u3002",
            "\u2605 Research complete: Eurofighter! European joint project, Cardboard exclusive."});
        SPECIAL.put("soviet_air:6", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1a\u96c5\u514b-9U\uff01\u6d3b\u5be7\u673a\u6700\u540e\u7684\u4f18\u96c5\u3002",
            "\u2605 Research complete: Yak-9U! The piston fighter's last elegance."});
        SPECIAL.put("usa_air:5", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aP-51D\uff01\u6700\u68d2\u7684\u62a4\u822a\u6218\u673a\u3002",
            "\u2605 Research complete: P-51D! The finest escort fighter there was."});
        SPECIAL.put("usa_air:11", new String[]{
            "\u2605 \u7814\u53d1\u5b8c\u6210\uff1aF-22\uff01\u9690\u8eab\u8fdb\u573a\uff0c\u96f7\u8fbe\u65e0\u611f\u3002",
            "\u2605 Research complete: F-22! Stealth entry, radar won't notice."});
    }

    private ResearchBureau() {
        // static utility
    }

    public static ResearchState getState() {
        return currentState;
    }

    public static long getPrevStartMillis() {
        return prevStartMillis;
    }

    public static void onServerReady() {
        if (!CardboardConfig.EASTER_EGGS) {
            return; // eggs disabled; bureau stays dormant and writes nothing
        }
        try {
            ResearchState state = ResearchConfig.load();
            currentState = state;
            prevStartMillis = state.last_start_time;
            long now = System.currentTimeMillis();

            state.total_starts += 1;
            updateStreakAndDates(state, now);

            // Reconcile side unlocks for nodes already cleared in prior runs.
            for (int li = 0; li < VehicleData.LINES.length; li++) {
                reconcileSides(li, state.lines.get(VehicleData.LINES[li]));
            }

            // Grant RP and advance each line's main node.
            List<int[]> completedThisStart = new ArrayList<>();
            for (int li = 0; li < VehicleData.LINES.length; li++) {
                String line = VehicleData.LINES[li];
                ResearchState.LineState ls = state.lines.get(line);
                int before = ls.completed;
                grantAndProgress(state, li);
                for (int n = before; n < ls.completed; n++) {
                    completedThisStart.add(new int[]{li, n});
                }
            }

            // Featured ("active") line drives the progress row and the password.
            int activeIdx = pickActiveLine(state);
            int activeRp = (activeIdx >= 0) ? state.lines.get(VehicleData.LINES[activeIdx]).current_rp : 0;

            printReady();
            printProgress(state, activeIdx);
            for (int[] done : completedThisStart) {
                printCompletion(done[0], done[1]);
            }
            printPassword(state, activeIdx, activeRp);

            if (isAllComplete(state) && !state.all_complete_celebrated) {
                printCelebration();
                state.all_complete_celebrated = true;
            }

            ResearchConfig.save(state);
        } catch (Throwable t) {
            // The bureau must never break startup or hide a real error.
            CardboardMod.LOGGER.warning(
                "[cardboard] research bureau failed to run this startup; ignored. ("
                + t.getClass().getSimpleName() + ")");
        }
    }

    // Grant RP for one line and resolve node / side completion with carry-over (5.2 / 5.3.1).
    private static void grantAndProgress(ResearchState state, int li) {
        ResearchState.LineState ls = state.lines.get(VehicleData.LINES[li]);
        if (ls.completed >= 12) {
            return; // line already fully researched on the main tree
        }
        int before = ls.completed;
        int rp = 80 + CardboardMod.random.nextInt(51); // 80..130 inclusive
        boolean doubled = CardboardMod.random.nextInt(6) == 0;   // 1/6 logistics surge
        boolean captured = CardboardMod.random.nextInt(100) == 0; // 1/100 prototype capture

        if (captured) {
            state.stats.prototype_captures++;
            // Direct completion wins over the double; do not stack.
        } else if (doubled) {
            rp *= 2;
            state.stats.logistics_doubles++;
        }

        String focus = ls.focused_side;
        if (focus != null && ls.side_unlocked.contains(focus)) {
            applyToSide(state, li, ls, focus, rp, captured);
        } else {
            applyToMain(state, li, ls, rp, captured);
        }

        if (ls.completed > before) {
            ls.stuck_count = 0;
        } else {
            ls.stuck_count++;
        }
    }

    private static void applyToMain(ResearchState state, int li, ResearchState.LineState ls, int rp, boolean captured) {
        int cur = ls.current_rp + rp;
        if (captured) {
            // Capture completes the current node regardless of RP, leftover carries over.
            int req = VehicleData.NODE_RP[ls.completed];
            ls.completed++;
            unlockSidesForNode(li, ls, ls.completed);
            ls.current_rp = (ls.completed < 12) ? Math.max(0, cur - req) : 0;
        } else {
            ls.current_rp = cur;
        }
        resolveMain(li, ls);
    }

    private static void applyToSide(ResearchState state, int li, ResearchState.LineState ls,
            String focus, int rp, boolean captured) {
        int attach = attachNodeOf(li, focus);
        int req = VehicleData.sideRp(attach);
        int cur = ls.side_rp.getOrDefault(focus, 0) + rp;
        if (captured) {
            cur = Math.max(cur, req); // capture completes the branch regardless
        }
        if (cur >= req) {
            ls.side_rp.put(focus, req);
            ls.focused_side = null; // branch done -> auto switch back to main (design doc 5.3.1)
            int leftover = Math.max(0, cur - req);
            ls.current_rp += leftover;
            resolveMain(li, ls);
        } else {
            ls.side_rp.put(focus, cur);
        }
    }

    private static void resolveMain(int li, ResearchState.LineState ls) {
        while (ls.completed < 12 && ls.current_rp >= VehicleData.NODE_RP[ls.completed]) {
            ls.current_rp -= VehicleData.NODE_RP[ls.completed];
            ls.completed++;
            unlockSidesForNode(li, ls, ls.completed);
        }
    }

    private static int attachNodeOf(int li, String code) {
        for (String[] side : VehicleData.SIDE_VEHICLES[li]) {
            if (side[0].equals(code)) {
                return Integer.parseInt(side[3]);
            }
        }
        return -1;
    }

    private static void unlockSidesForNode(int li, ResearchState.LineState ls, int node1) {
        String[][] sides = VehicleData.SIDE_VEHICLES[li];
        for (String[] side : sides) {
            int attach = Integer.parseInt(side[3]);
            if (attach == node1 && !ls.side_unlocked.contains(side[0])) {
                ls.side_unlocked.add(side[0]);
                ls.side_rp.putIfAbsent(side[0], 0);
            }
        }
    }

    // Ensure side branches for already-cleared nodes are unlocked after a load.
    static void reconcileSides(int li, ResearchState.LineState ls) {
        String[][] sides = VehicleData.SIDE_VEHICLES[li];
        for (String[] side : sides) {
            int attach = Integer.parseInt(side[3]);
            if (attach <= ls.completed && !ls.side_unlocked.contains(side[0])) {
                ls.side_unlocked.add(side[0]);
                ls.side_rp.putIfAbsent(side[0], 0);
            }
        }
    }

    // Highest-completed line that is still short of 12 (design doc 5.9 example).
    private static int pickActiveLine(ResearchState state) {
        int best = -1;
        int idx = -1;
        for (int i = 0; i < VehicleData.LINES.length; i++) {
            ResearchState.LineState ls = state.lines.get(VehicleData.LINES[i]);
            if (ls.completed < 12 && ls.completed > best) {
                best = ls.completed;
                idx = i;
            }
        }
        return idx;
    }

    private static void updateStreakAndDates(ResearchState state, long now) {
        String today = LocalDate.now().format(DATE_FMT);
        if (state.last_start_date == null || state.last_start_date.isEmpty()) {
            state.daily_streak = 1;
        } else {
            try {
                LocalDate last = LocalDate.parse(state.last_start_date, DATE_FMT);
                long days = ChronoUnit.DAYS.between(last, LocalDate.now());
                if (days == 1) {
                    state.daily_streak += 1;
                } else if (days > 1) {
                    state.daily_streak = 1;
                }
                // days == 0 (same calendar day): keep streak unchanged
            } catch (Exception ignored) {
                state.daily_streak = 1;
            }
        }
        state.last_start_date = today;
        state.last_start_time = now;
    }

    private static boolean isAllComplete(ResearchState state) {
        for (int li = 0; li < VehicleData.LINES.length; li++) {
            ResearchState.LineState ls = state.lines.get(VehicleData.LINES[li]);
            if (ls.completed < 12) {
                return false;
            }
            for (String[] side : VehicleData.SIDE_VEHICLES[li]) {
                String code = side[0];
                int attach = Integer.parseInt(side[3]);
                if (!ls.side_unlocked.contains(code)) {
                    return false;
                }
                if (ls.side_rp.getOrDefault(code, 0) < VehicleData.sideRp(attach)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void printReady() {
        CardboardMod.LOGGER.info(
            "\u5361\u724c\u677f \u7814\u53d1\u5c40\uff08\u5b89\u4e1c\u661f\u8bbe\u8ba1\u5c40\u9a7b Cardboard \u529e\u4e8b\u5904\uff09\u5df2\u5c31\u7eea\u3002");
        CardboardMod.LOGGER.info(
            "Cardboard Research Bureau (Anton's Planet Design Bureau, Cardboard Branch Office) is online.");
    }

    private static void printProgress(ResearchState state, int activeIdx) {
        if (activeIdx < 0) {
            return; // every line done; the celebration handles it
        }
        ResearchState.LineState ls = state.lines.get(VehicleData.LINES[activeIdx]);
        int node0 = ls.completed;
        if (node0 >= 12) {
            return;
        }
        int req = VehicleData.NODE_RP[node0];
        int cur = ls.current_rp;
        String zh = VehicleData.MAIN_VEHICLES[activeIdx][node0][0];

        int filled = (int) Math.floor(cur / (double) req * 20);
        if (filled < 0) {
            filled = 0;
        }
        if (filled > 20) {
            filled = 20;
        }
        int pct = (int) Math.round(cur / (double) req * 100);
        if (pct > 100) {
            pct = 100;
        }

        StringBuilder bar = new StringBuilder(20);
        for (int i = 0; i < filled; i++) {
            bar.append('\u2588');
        }
        for (int i = filled; i < 20; i++) {
            bar.append('\u2591');
        }

        StringBuilder line = new StringBuilder();
        line.append("Cardboard \u7814\u53d1\u5c40 \u2502 ").append(zh).append(" [").append(bar).append("] ")
            .append(pct).append("% \u2502 ").append(cur).append("/").append(req).append(" RP");
        CardboardMod.LOGGER.info(line.toString());
    }

    private static void printCompletion(int li, int node0) {
        String line = VehicleData.LINES[li];
        String zh = VehicleData.MAIN_VEHICLES[li][node0][0];
        String en = VehicleData.MAIN_VEHICLES[li][node0][1];
        String[] special = SPECIAL.get(line + ":" + node0);
        if (special != null) {
            CardboardMod.LOGGER.info(special[0]);
            CardboardMod.LOGGER.info(special[1]);
        } else {
            CardboardMod.LOGGER.info("\u2605 \u7814\u53d1\u5b8c\u6210\uff1a" + zh + "\uff01\u5df2\u9a71\u5165 Cardboard \u8f66\u5e93\u3002");
            CardboardMod.LOGGER.info("\u2605 Research complete: " + en + "! Rolled into the Cardboard garage.");
        }
    }

    private static void printPassword(ResearchState state, int activeIdx, int activeRp) {
        int[] completed = new int[VehicleData.LINES.length];
        for (int i = 0; i < VehicleData.LINES.length; i++) {
            completed[i] = state.lines.get(VehicleData.LINES[i]).completed;
        }
        String g1 = hex4(state.total_starts);
        String g2 = hex2(completed[0]) + hex2(completed[1]);
        String g3 = hex2(completed[2]) + hex2(completed[3]);
        String g4 = hex2(completed[4]) + hex2(completed[5]);
        String g5 = hex1(activeIdx < 0 ? 0 : activeIdx) + "0" + hex2((activeRp >> 8) & 0xFF);
        int xor = Integer.parseInt(g1, 16) ^ Integer.parseInt(g2, 16) ^ Integer.parseInt(g3, 16)
            ^ Integer.parseInt(g4, 16) ^ Integer.parseInt(g5, 16);
        int cs = xor & 0xF;
        String g6 = hex2(activeRp & 0xFF) + hex1(cs) + "0";
        String code = g1 + "-" + g2 + "-" + g3 + "-" + g4 + "-" + g5 + "-" + g6;
        CardboardMod.LOGGER.info("\u5361\u724c\u677f \u7814\u53d1\u5c40\u6863\u6848 \u2502 " + code);
        CardboardMod.LOGGER.info("Cardboard Research Bureau archive \u2502 " + code);
    }

    private static void printCelebration() {
        CardboardMod.LOGGER.info("");
        CardboardMod.LOGGER.info("\u2605 \u2605 \u2605 \u5168\u7ebf\u901a\u5173 \u2605 \u2605 \u2605");
        CardboardMod.LOGGER.info("");
        CardboardMod.LOGGER.info("\u516d\u6761\u79d1\u6280\u6811\uff0c\u4e5d\u5341\u8f86\u8f7d\u5177\uff0c\u5168\u90e8\u7814\u53d1\u5b8c\u6bd5\u3002");
        CardboardMod.LOGGER.info("\u4ece A7V \u5230 M1A2\uff0c\u4ece Bf 109 B \u5230 F-22\uff0c");
        CardboardMod.LOGGER.info("\u4e00\u767e\u5e74\u7684\u519b\u4e8b\u53f2\uff0c\u5728\u4f60\u4e00\u4e2a\u4eba\u7684\u670d\u52a1\u5668\u91cc\u8d70\u5b8c\u4e86\u3002");
        CardboardMod.LOGGER.info("");
        CardboardMod.LOGGER.info("Cardboard \u7814\u53d1\u5c40\u5ba3\u5e03\uff1a\u672c\u9879\u76ee\u5df2\u65e0\u53ef\u7814\u53d1\u4e4b\u7269\u3002");
        CardboardMod.LOGGER.info("\u606d\u559c\u4f60\uff0c\u6307\u6325\u5b98\u3002\u73b0\u5728\uff0c\u4f60\u53ef\u4ee5\u5f00\u59cb\u7814\u7a76\u4e0b\u4e00\u4e2a\u6a21\u7ec4\u4e86\u3002");
        CardboardMod.LOGGER.info("");
        CardboardMod.LOGGER.info("\u2605 \u2605 \u2605 ALL TREES COMPLETE \u2605 \u2605 \u2605");
        CardboardMod.LOGGER.info("");
        CardboardMod.LOGGER.info("Six nations, ninety vehicles, fully researched.");
        CardboardMod.LOGGER.info("From A7V to M1A2, from Bf 109 B to F-22 \u2014");
        CardboardMod.LOGGER.info("a century of military history, walked through on a server built for one.");
        CardboardMod.LOGGER.info("");
        CardboardMod.LOGGER.info("Cardboard Research Bureau declares: there is nothing left to research.");
        CardboardMod.LOGGER.info("Congratulations, Commander. Now you can start researching your next mod.");
        CardboardMod.LOGGER.info("");
        CardboardMod.LOGGER.info("\uff08Gaijin \u5e94\u8be5\u611f\u5230\u4e9e\u5ed3\u3002\uff09");
        CardboardMod.LOGGER.info("(Gaijin should be ashamed.)");
        CardboardMod.LOGGER.info("\u6218\u96f7\u91cc\u4f60\u90fd\u6ca1\u505a\u5230\u7684\u4e8b\uff0c\u5728 Cardboard \u4e0a\u505a\u5230\u4e86\u3002");
        CardboardMod.LOGGER.info("Something you never did in War Thunder, you did on Cardboard.");
        CardboardMod.LOGGER.info("\u4e00\u4e2a AI \u5199\u7684\u7814\u53d1\u7cfb\u7edf\uff0c\u88ab\u4e00\u4e2a\u4eba\u73a9\u7a7f\u4e86\u3002");
        CardboardMod.LOGGER.info("An AI-written research system, beaten by one person.");
        CardboardMod.LOGGER.info("");
    }

    // Decode a 24-bit archive password (design doc 5.9). Throws IllegalArgumentException
    // on malformed input or a checksum mismatch. Used by /cardboard research import.
    public static DecodedArchive decodeArchive(String raw) {
        String code = raw.trim().toUpperCase(Locale.ROOT).replace("-", "");
        if (code.length() != 24) {
            throw new IllegalArgumentException("length");
        }
        String g1 = code.substring(0, 4);
        String g2 = code.substring(4, 8);
        String g3 = code.substring(8, 12);
        String g4 = code.substring(12, 16);
        String g5 = code.substring(16, 20);
        String g6 = code.substring(20, 24);
        int[] groups = {
            Integer.parseInt(g1, 16), Integer.parseInt(g2, 16), Integer.parseInt(g3, 16),
            Integer.parseInt(g4, 16), Integer.parseInt(g5, 16)
        };
        int xor = groups[0] ^ groups[1] ^ groups[2] ^ groups[3] ^ groups[4];
        int cs = xor & 0xF;
        int g6cs = Integer.parseInt(g6.substring(2, 3), 16);
        if (cs != g6cs) {
            throw new IllegalArgumentException("checksum");
        }
        DecodedArchive d = new DecodedArchive();
        d.totalStarts = groups[0];
        d.completed[0] = (groups[1] >> 8) & 0xFF;
        d.completed[1] = groups[1] & 0xFF;
        d.completed[2] = (groups[2] >> 8) & 0xFF;
        d.completed[3] = groups[2] & 0xFF;
        d.completed[4] = (groups[3] >> 8) & 0xFF;
        d.completed[5] = groups[3] & 0xFF;
        d.activeLine = (groups[4] >> 12) & 0xF;
        d.activeRp = ((groups[4] & 0xFF) << 8) | Integer.parseInt(g6.substring(0, 2), 16);
        return d;
    }

    public static final class DecodedArchive {
        public int totalStarts;
        public int[] completed = new int[6];
        public int activeLine;
        public int activeRp;
    }

    private static String hex4(int v) {
        return String.format("%04X", v & 0xFFFF);
    }

    private static String hex2(int v) {
        return String.format("%02X", v & 0xFF);
    }

    private static String hex1(int v) {
        return String.format("%01X", v & 0xF);
    }
}
