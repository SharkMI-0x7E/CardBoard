/*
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
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
 */
package org.cardboardpowered.egg;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ArchiveCodec} (design doc 5.9).
 *
 * <p>The codec is dependency-free, so these run with no Minecraft/Fabric
 * runtime. The core invariants: the documented example password decodes to
 * its known fields, encode/decode is a perfect round-trip, and malformed
 * input (bad checksum, bad length, null) is rejected rather than silently
 * accepted.
 */
class ArchiveCodecTest {

    // Design doc 5.9 canonical example: 0080-0305-0000-0000-1020-6250
    private static final String EXAMPLE = "0080-0305-0000-0000-1020-6250";

    @Test
    void exampleDecodesToDocumentedFields() {
        ArchiveCodec.Decoded d = ArchiveCodec.decode(EXAMPLE);
        assertEquals(128, d.totalStarts, "total_starts");
        assertArrayEquals(new int[]{3, 5, 0, 0, 0, 0}, d.completed, "completed[]");
        assertEquals(1, d.activeLine, "activeLine");
        // activeRp = ((0x1020 & 0xFF) << 8) | 0x62 = 0x2062 = 8290
        assertEquals(8290, d.activeRp, "activeRp");
    }

    @Test
    void exampleIsStableThroughReencode() {
        ArchiveCodec.Decoded d = ArchiveCodec.decode(EXAMPLE);
        String reencoded = ArchiveCodec.encode(
            d.totalStarts, d.completed, d.activeLine, d.activeRp);
        assertEquals(EXAMPLE, reencoded, "re-encode must reproduce the canonical code");
    }

    @Test
    void roundTripAcrossInputs() {
        // Each row: { totalStarts, c0, c1, c2, c3, c4, c5, activeLine, activeRp }
        int[][] inputs = {
            {0,     0,  0,  0,  0,  0,  0,  0,      0},
            {1,     1,  2,  3,  4,  5,  6,  2,      255},
            {4095,  12, 12, 12, 12, 12, 12, 5,      65535},
            {65535, 11, 10, 9,  8,  7,  6,  3,      12345},
        };
        for (int[] in : inputs) {
            int totalStarts = in[0];
            int[] completed = new int[]{in[1], in[2], in[3], in[4], in[5], in[6]};
            int activeLine = in[7];
            int activeRp = in[8];
            String code = ArchiveCodec.encode(totalStarts, completed, activeLine, activeRp);
            ArchiveCodec.Decoded d = ArchiveCodec.decode(code);
            assertEquals(totalStarts, d.totalStarts, "total_starts round-trip");
            assertArrayEquals(completed, d.completed, "completed[] round-trip");
            assertEquals(activeLine, d.activeLine, "activeLine round-trip");
            assertEquals(activeRp, d.activeRp, "activeRp round-trip");
        }
    }

    @Test
    void decodeToleratesLowercaseAndSpaces() {
        ArchiveCodec.Decoded d = ArchiveCodec.decode(" 0080-0305-0000-0000-1020-6250 ".toLowerCase());
        assertEquals(128, d.totalStarts);
        assertEquals(8290, d.activeRp);
    }

    @Test
    void badChecksumIsRejected() {
        // Flip the checksum nibble (5 -> 1 in g6's middle position); computed checksum is 5.
        assertThrows(IllegalArgumentException.class,
            () -> ArchiveCodec.decode("0080-0305-0000-0000-1020-6210"));
    }

    @Test
    void badLengthIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> ArchiveCodec.decode("0080-0305"));
        assertThrows(IllegalArgumentException.class, () -> ArchiveCodec.decode("0080-0305-0000-0000-1020-625"));
    }

    @Test
    void nullInputIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> ArchiveCodec.decode(null));
    }

    @Test
    void encodeRejectsWrongCompletedLength() {
        assertThrows(IllegalArgumentException.class,
            () -> ArchiveCodec.encode(1, new int[]{0, 0, 0, 0, 0}, 0, 0));
    }
}
