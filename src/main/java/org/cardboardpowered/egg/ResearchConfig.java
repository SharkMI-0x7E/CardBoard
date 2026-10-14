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

    public static ResearchState load() {
        try {
            Files.createDirectories(DIR);
        } catch (IOException ignored) {
            // best effort; proceed to read regardless
        }
        if (Files.exists(FILE)) {
            try {
                ResearchState s = GSON.fromJson(Files.readString(FILE), ResearchState.class);
                if (s != null && isValid(s)) {
                    return s;
                }
            } catch (JsonSyntaxException | IOException e) {
                moveBroken();
            }
        }
        if (Files.exists(BAK)) {
            try {
                ResearchState s = GSON.fromJson(Files.readString(BAK), ResearchState.class);
                if (s != null && isValid(s)) {
                    return s;
                }
            } catch (JsonSyntaxException | IOException e) {
                moveBroken();
            }
        }
        return empty();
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
