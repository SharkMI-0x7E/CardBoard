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

import java.util.Locale;

/**
 * Dependency-free codec for the 24-bit research archive password (design doc 5.9).
 *
 * <p>Kept free of any Cardboard/Fabric reference so it can be unit-tested without
 * a Minecraft runtime. {@link ResearchBureau} owns the only caller.
 *
 * <p>Layout (6 groups of 4 hex digits, dash-separated):
 * <pre>
 *   g1: total_starts              (4 hex)
 *   g2: completed[0] + completed[1] (2 hex each)
 *   g3: completed[2] + completed[3]
 *   g4: completed[4] + completed[5]
 *   g5: activeLine(1) + reserved(1) + activeRp high (2)
 *   g6: activeRp low (2) + checksum(1) + reserved(1)
 * </pre>
 * Checksum = low 4 bits of XOR over groups 1..5, stored in g6's second nibble.
 */
public final class ArchiveCodec {

    private ArchiveCodec() {
        // static utility
    }

    /** Decoded password payload. {@code completed} always has length 6. */
    public static final class Decoded {
        public int totalStarts;
        public int[] completed = new int[6];
        public int activeLine;
        public int activeRp;
    }

    public static String encode(int totalStarts, int[] completed, int activeIdx, int activeRp) {
        if (completed == null || completed.length != 6) {
            throw new IllegalArgumentException("completed must have exactly 6 entries");
        }
        String g1 = hex4(totalStarts);
        String g2 = hex2(completed[0]) + hex2(completed[1]);
        String g3 = hex2(completed[2]) + hex2(completed[3]);
        String g4 = hex2(completed[4]) + hex2(completed[5]);
        String g5 = hex1(activeIdx < 0 ? 0 : activeIdx) + "0" + hex2((activeRp >> 8) & 0xFF);
        int xor = parseInt(g1) ^ parseInt(g2) ^ parseInt(g3) ^ parseInt(g4) ^ parseInt(g5);
        int cs = xor & 0xF;
        String g6 = hex2(activeRp & 0xFF) + hex1(cs) + "0";
        return g1 + "-" + g2 + "-" + g3 + "-" + g4 + "-" + g5 + "-" + g6;
    }

    /**
     * Parse a password back into its core fields. Throws {@link IllegalArgumentException}
     * on a malformed length or a checksum mismatch (design doc 5.9: validation failure
     * must report, never silently accept).
     */
    public static Decoded decode(String raw) throws IllegalArgumentException {
        if (raw == null) {
            throw new IllegalArgumentException("null");
        }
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
            parseInt(g1), parseInt(g2), parseInt(g3), parseInt(g4), parseInt(g5)
        };
        int xor = groups[0] ^ groups[1] ^ groups[2] ^ groups[3] ^ groups[4];
        int cs = xor & 0xF;
        int g6cs = parseInt(g6.substring(2, 3));
        if (cs != g6cs) {
            throw new IllegalArgumentException("checksum");
        }
        Decoded d = new Decoded();
        d.totalStarts = groups[0];
        d.completed[0] = (groups[1] >> 8) & 0xFF;
        d.completed[1] = groups[1] & 0xFF;
        d.completed[2] = (groups[2] >> 8) & 0xFF;
        d.completed[3] = groups[2] & 0xFF;
        d.completed[4] = (groups[3] >> 8) & 0xFF;
        d.completed[5] = groups[3] & 0xFF;
        d.activeLine = (groups[4] >> 12) & 0xF;
        d.activeRp = ((groups[4] & 0xFF) << 8) | parseInt(g6.substring(0, 2));
        return d;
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

    private static int parseInt(String s) {
        return Integer.parseInt(s, 16);
    }
}
