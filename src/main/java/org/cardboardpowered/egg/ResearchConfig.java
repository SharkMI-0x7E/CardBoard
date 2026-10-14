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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Random;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Loads/saves research.json under config/cardboard.
 * Implements design doc 5.8 fault tolerance:
 *   1. parse failure -> rename to research.json.broken-<timestamp>, then try .bak
 *   2. .bak also bad -> empty progress
 *   3. extra: dir missing, .bak missing/broken, or semantically invalid -> same fallback
 */
public class ResearchConfig {

    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("cardboard");
    private static final Path FILE = DIR.resolve("research.json");
    private static final Path BAK = DIR.resolve("research.json.bak");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    // Design doc 5.10: flavor quips printed (zh + en) when research.json fails to parse.
    // Chinese is unicode-escaped so it survives the GBK default javac on Windows.
    private static final String[] ZH = {
        "[cardboard] " + "\u89E3\u6790\u5931\u8D25\u3002\u7814\u53D1\u5C40\u628A\u574F\u6863\u6848\u6536\u8FDB\u62BD\u5C49\uFF0C\u6309\u5907\u4EFD\u7EE7\u7EED\u3002",
        "[cardboard] " + "\u4F60\u6539\u7684 research.json \u5C11\u4E86\u4E2A\u9017\u53F7\u3002\u7814\u53D1\u5C40\u8868\u793A\u7406\u89E3\uFF0C\u8C01\u6CA1\u5E72\u8FC7\u3002",
        "[cardboard] " + "JSON \u574F\u4E86\uFF0C\u4E14\u6CA1\u6709\u5907\u4EFD\u3002\u7814\u53D1\u5C40\uFF1A\u540C\u5FD7\uFF0C\u4ECE\u96F6\u5F00\u59CB\u4E5F\u662F\u4E00\u79CD\u6D6A\u6F2B\u3002",
        "[cardboard] " + "\u68C0\u6D4B\u5230 research.json \u88AB\u624B\u52A8\u7F16\u8F91\u8FC7\u3002\u7814\u53D1\u5C40\u9009\u62E9\u7741\u4E00\u53EA\u773C\u95ED\u4E00\u53EA\u773C\u3002",
        "[cardboard] " + "research.json \u8BED\u6CD5\u9519\u8BEF\u3002\u7814\u53D1\u5C40\u5EFA\u8BAE\uFF1A\u4E0B\u6B21\u6539\u4E4B\u524D\u5148\u590D\u5236\u4E00\u4EFD\u3002",
        "[cardboard] " + "\u6863\u6848\u8BFB\u53D6\u5931\u8D25\u3002\u7814\u53D1\u5C40\u5DF2\u628A\u73B0\u573A\u4FDD\u7559\u5728 research.json.broken-*\uFF0C\u8BF7\u81EA\u884C\u53D6\u8BC1\u3002",
        "[cardboard] " + "research.json \u88AB\u624B\u6539\u574F\u4E86\u3002\u7814\u53D1\u5C40\uFF1A\u8FD9\u4E0D\u662F\u7B2C\u4E00\u6B21\uFF0C\u4E5F\u4E0D\u4F1A\u662F\u6700\u540E\u4E00\u6B21\u3002",
        "[cardboard] " + "JSON \u89E3\u6790\u5668\u54ED\u4E86\u3002\u7814\u53D1\u5C40\u9012\u4E86\u5F20\u7EB8\u5DFE\uFF0C\u7EE7\u7EED\u7528\u5907\u4EFD\u3002"
    };
    private static final String[] EN = {
        "[cardboard] research.json failed to parse. Research bureau filed it away and resumed from backup.",
        "[cardboard] Your research.json is missing a comma. Research bureau understands; we've all been there.",
        "[cardboard] JSON corrupted, no backup. Research bureau: starting from zero is its own kind of romance, comrade.",
        "[cardboard] Hand-edited research.json detected. Research bureau is choosing to look the other way.",
        "[cardboard] research.json syntax error. Research bureau suggests: copy before you edit next time.",
        "[cardboard] Archive read failed. Research bureau preserved the scene at research.json.broken-* for your investigation.",
        "[cardboard] research.json hand-edited into oblivion. Research bureau: not the first time, won't be the last.",
        "[cardboard] The JSON parser cried. Research bureau handed it a tissue and continued from backup."
    };
    // Quips appropriate when a backup rescued the run (recovered from research.json.bak).
    private static final int[] BAK_POOL = {0, 5, 7};
    // Quips appropriate when there was no backup to recover from (from zero).
    private static final int[] ZERO_POOL = {1, 2, 3, 4, 6};
    private static final Random QUIP_RANDOM = new Random();

    /**
     * Load the research state. On a parse failure, the returned {@link LoadResult#quip}
     * carries a flavor quip (design doc 5.10) for the caller to surface; the state falls
     * back to backup or empty as before. When the file loads cleanly the quip is null.
     */
    public static LoadResult load() {
        try {
            Files.createDirectories(DIR);
        } catch (IOException ignored) {
            // best effort; proceed to read regardless
        }
        boolean fileBroken = false;
        if (Files.exists(FILE)) {
            try {
                ResearchState s = GSON.fromJson(Files.readString(FILE), ResearchState.class);
                if (s != null && isValid(s)) {
                    return new LoadResult(s, null);
                }
                fileBroken = true; // parsed but semantically invalid -> treat as broken
            } catch (JsonSyntaxException | IOException e) {
                moveBroken();
                fileBroken = true;
            }
        }
        if (fileBroken) {
            if (Files.exists(BAK)) {
                try {
                    ResearchState s = GSON.fromJson(Files.readString(BAK), ResearchState.class);
                    if (s != null && isValid(s)) {
                        return new LoadResult(s, randQuip(BAK_POOL));
                    }
                } catch (JsonSyntaxException | IOException ignored) {
                    // broken backup -> fall through to zero
                }
            }
            return new LoadResult(empty(), randQuip(ZERO_POOL));
        }
        // FILE absent: genuine first run, or FILE missing with a BAK present (recovered silently).
        if (Files.exists(BAK)) {
            try {
                ResearchState s = GSON.fromJson(Files.readString(BAK), ResearchState.class);
                if (s != null && isValid(s)) {
                    return new LoadResult(s, null);
                }
            } catch (JsonSyntaxException | IOException ignored) {
                // broken backup -> empty
            }
        }
        return new LoadResult(empty(), null);
    }

    private static String[] randQuip(int[] pool) {
        int i = pool[QUIP_RANDOM.nextInt(pool.length)];
        return new String[]{ZH[i], EN[i]};
    }

    /** Result of {@link #load()}: the state plus an optional parse-failure quip (zh + en). */
    public static final class LoadResult {
        public final ResearchState state;
        public final String[] quip; // null when loaded cleanly
        public LoadResult(ResearchState state, String[] quip) {
            this.state = state;
            this.quip = quip;
        }
    }

    private static void moveBroken() {
        try {
            if (Files.exists(FILE)) {
                Files.move(FILE, DIR.resolve("research.json.broken-" + LocalDate.now().format(TS_FMT)));
            }
        } catch (IOException ignored) {
            // unable to preserve; continue with fallback
        }
    }

    // Reject JSON that is well-formed but semantically impossible (design doc 5.8 extra scenario).
    private static boolean isValid(ResearchState s) {
        if (s == null || s.version != 1 || s.lines == null) {
            return false;
        }
        for (Map.Entry<String, ResearchState.LineState> en : s.lines.entrySet()) {
            ResearchState.LineState ls = en.getValue();
            if (ls == null || ls.completed < 0 || ls.completed > 12) {
                return false;
            }
        }
        return true;
    }

    public static void save(ResearchState s) {
        try {
            Files.createDirectories(DIR);
            if (Files.exists(FILE)) {
                Files.copy(FILE, BAK, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.writeString(FILE, GSON.toJson(s));
        } catch (IOException ignored) {
            // persistence is best-effort; the bureau still runs in-memory
        }
    }

    public static ResearchState empty() {
        ResearchState s = new ResearchState();
        for (String line : VehicleData.LINES) {
            s.lines.put(line, new ResearchState.LineState());
        }
        return s;
    }
}
