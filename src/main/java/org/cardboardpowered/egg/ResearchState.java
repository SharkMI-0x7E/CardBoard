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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gson-backed persistence model for the research bureau.
 * Mirrors design doc 5.8 (v2). JSON is the single source of truth for state;
 * the RP curve lives in code (VehicleData), not in JSON.
 */
public class ResearchState {

    public int version = 1;
    public int total_starts = 0;
    public long last_start_time = 0;
    public String last_start_date = "";
    public int daily_streak = 0;
    public int last_24h_milestone = 0;
    public boolean all_complete_celebrated = false;
    public Map<String, LineState> lines = new LinkedHashMap<>();
    public Stats stats = new Stats();

    public static class LineState {
        public int completed = 0;
        public int current_rp = 0;
        public int stuck_count = 0;
        public List<String> side_unlocked = new ArrayList<>();
        // Independent current_rp for each unlocked side branch (design doc 5.3.1).
        public Map<String, Integer> side_rp = new LinkedHashMap<>();
        // Which branch (if any) currently receives this line's RP. null = main tree.
        // Persisted so the next startup's RP grant follows the player's choice.
        public String focused_side = null;
    }

    public static class Stats {
        public int prototype_captures = 0;
        public int logistics_doubles = 0;
    }
}
