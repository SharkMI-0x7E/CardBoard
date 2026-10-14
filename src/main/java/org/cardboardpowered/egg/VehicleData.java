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

/**
 * Static vehicle roster and RP curve for the research bureau.
 * Mirrors design doc 5.3 (shared RP curve) and 5.4 (six-line vehicle roster).
 *
 * MAIN_VEHICLES[line][node0..11] = { zh, en, wtName }
 * SIDE_VEHICLES[line][0..2]      = { code, zh, en, attachNode1 }
 *
 * Line order is fixed and used by the 24-bit password encoder (design doc 5.9).
 */
public final class VehicleData {

    public static final String[] LINES = {
        "germany_tank", "soviet_tank", "usa_tank", "germany_air", "soviet_air", "usa_air"
    };

    // Node RP requirements, shared across all six lines (design doc 5.3).
    public static final int[] NODE_RP = {
        350, 500, 700, 900, 1200, 1500, 1900, 2400, 3000, 3800, 4800, 6000
    };

    public static final String[][][] MAIN_VEHICLES = {
        { // germany_tank
            {"A7V", "A7V Sturmpanzerwagen", "A7V"},
            {"四号 F1 型", "Panzer IV Ausf. F1", "Pz.IV F1"},
            {"四号 F2 型", "Panzer IV Ausf. F2", "Pz.IV F2"},
            {"虎式 E 型", "Tiger I Ausf. E", "Tiger H1"},
            {"黑豹 D 型", "Panther Ausf. D", "Panther D"},
            {"虎王（亨舍尔炮塔）", "Tiger II (H)", "Tiger II (H)"},
            {"M48A2 G A2", "M48A2 G A2", "M48A2 G A2"},
            {"豹 1", "Leopard 1", "Leopard 1"},
            {"豹 2", "Leopard 2", "Leopard 2A4"},
            {"豹 2A7V", "Leopard 2A7V", "Leopard 2A7V"},
            {"黄鼠狼 1A3", "Marder 1A3", "不在 WT"},
            {"PzH 2000", "Panzerhaubitze 2000", "不在 WT"}
        },
        { // soviet_tank
            {"T-26 1933 年型", "T-26 Model 1933", "T-26"},
            {"BT-7", "BT-7", "BT-7"},
            {"T-34-76（1942 年型）", "T-34/76 Model 1942", "T-34 (1942)"},
            {"T-34-57", "T-34-57 (ZIS-4M)", "T-34-57"},
            {"T-34-85", "T-34-85 (ZIS-S-53)", "T-34-85"},
            {"T-44", "T-44", "T-44"},
            {"T-54（1949 年型）", "T-54 Model 1949", "T-54 (1949)"},
            {"T-55", "T-55", "T-55A"},
            {"T-72「乌拉尔」", "T-72 Ural", "T-72A"},
            {"T-80B", "T-80B", "T-80B"},
            {"T-80U", "T-80U", "T-80U"},
            {"T-90A", "T-90A", "T-90A"}
        },
        { // usa_tank
            {"M2 轻型坦克", "M2 Light Tank", "M2A4"},
            {"M3 斯图亚特", "M3 Stuart", "M3 Stuart"},
            {"M3 李", "M3 Lee", "M3 Lee"},
            {"M4 谢尔曼（75mm）", "M4 Sherman (75mm)", "M4"},
            {"M4A3E8 谢尔曼（76mm）", "M4A3E8 Sherman (76mm)", "M4A3E8"},
            {"M26 潘兴", "M26 Pershing", "M26"},
            {"M46 巴顿", "M46 Patton", "M46"},
            {"M47 巴顿", "M47 Patton", "M47"},
            {"M60 巴顿", "M60 Patton", "M60"},
            {"M1 艾布拉姆斯", "M1 Abrams", "M1"},
            {"M1A2 SEP v2", "M1A2 SEP v2", "M1A2 SEP v2"},
            {"M1A2C", "M1A2C (SEP v3)", "M1A2 SEP v3"}
        },
        { // germany_air
            {"Bf 109 B", "Messerschmitt Bf 109 B", "Bf 109 B-1"},
            {"Bf 109 F-4", "Messerschmitt Bf 109 F-4", "Bf 109 F-4"},
            {"Fw 190 A-1", "Focke-Wulf Fw 190 A-1", "Fw 190 A-1"},
            {"Bf 109 G-6", "Messerschmitt Bf 109 G-6", "Bf 109 G-6"},
            {"Fw 190 D-9", "Focke-Wulf Fw 190 D-9", "Fw 190 D-9"},
            {"Me 262 A-1a", "Messerschmitt Me 262 A-1a", "Me 262 A-1a"},
            {"F-86K", "North American F-86K", "F-86K"},
            {"F-104G 星战士", "Lockheed F-104G Starfighter", "F-104G"},
            {"狂风 IDS", "Panavia Tornado IDS", "Tornado IDS WTD 61"},
            {"MiG-29G", "Mikoyan MiG-29G", "MiG-29 (Germany)"},
            {"F-4F ICE", "F-4F Phantom II (ICE)", "F-4F KWS LV (ICE)"},
            {"台风", "Eurofighter Typhoon", "EF-2000 Block 10"}
        },
        { // soviet_air
            {"I-15", "Polikarpov I-15", "I-15"},
            {"I-16", "Polikarpov I-16", "I-16"},
            {"雅克-1", "Yakovlev Yak-1", "Yak-1"},
            {"拉-5FN", "Lavochkin La-5FN", "La-5FN"},
            {"拉-7", "Lavochkin La-7", "La-7"},
            {"雅克-9U", "Yakovlev Yak-9U", "Yak-9U"},
            {"米格-15 比斯", "MiG-15bis", "MiG-15bis"},
            {"米格-17", "MiG-17", "MiG-17"},
            {"米格-21 比斯", "MiG-21bis", "MiG-21bis"},
            {"米格-29", "MiG-29", "MiG-29"},
            {"苏-27", "Su-27", "Su-27"},
            {"苏-57", "Su-57", "不在 WT"}
        },
        { // usa_air
            {"P-26 玩具枪", "Boeing P-26 Peashooter", "P-26A-33"},
            {"P-40 战鹰", "Curtiss P-40 Warhawk", "P-40E-1"},
            {"P-47D 雷电", "Republic P-47D Thunderbolt", "P-47D-25"},
            {"P-51B/C 野马", "North American P-51B/C Mustang", "P-51C-10"},
            {"P-51D 野马", "North American P-51D Mustang", "P-51D-5"},
            {"F4U-4 海盗", "Vought F4U-4 Corsair", "F4U-4"},
            {"F-86F 佩刀", "North American F-86F Sabre", "F-86F-25"},
            {"F-4E 鬼怪 II", "McDonnell Douglas F-4E Phantom II", "F-4E"},
            {"F-15A 鹰", "McDonnell Douglas F-15A Eagle", "F-15A"},
            {"F-16A 战隼", "General Dynamics F-16A Fighting Falcon", "F-16A"},
            {"F-22A 猛禽", "Lockheed Martin F-22A Raptor", "不在 WT"},
            {"F-35A 闪电 II", "Lockheed Martin F-35A Lightning II", "不在 WT"}
        }
    };

    // code, zh, en, attachNode1 (1-based main node the side branch hangs off).
    public static final String[][][] SIDE_VEHICLES = {
        { // germany_tank
            {"maus", "鼠式", "Maus", "6"},
            {"kugelpanzer", "球形坦克", "Kugelpanzer", "8"},
            {"brummbar", "灰熊突击坦克", "Brummbar", "5"}
        },
        { // soviet_tank
            {"t35", "T-35", "T-35", "3"},
            {"t28", "T-28", "T-28", "2"},
            {"smk", "SMK", "SMK", "4"}
        },
        { // usa_tank
            {"t28", "T28 超重型", "T28", "6"},
            {"t95", "T95 中型", "T95", "8"},
            {"ontos", "M50 昂图斯", "M50 Ontos", "9"}
        },
        { // germany_air
            {"me163", "Me 163 B", "Me 163 B", "6"},
            {"ho229", "Ho 229 V3", "Ho 229 V3", "6"},
            {"ju287", "Ju 287", "Ju 287", "7"}
        },
        { // soviet_air
            {"p39", "P-39 飞蛇", "P-39 Airacobra", "5"},
            {"tu2", "图-2", "Tu-2", "4"},
            {"lagg3", "拉格-3", "LaGG-3", "3"}
        },
        { // usa_air
            {"xp55", "XP-55 升腾", "XP-55 Ascender", "6"},
            {"b29", "B-29 超级堡垒", "B-29 Superfortress", "6"},
            {"f117", "F-117 夜鹰", "F-117 Nighthawk", "10"}
        }
    };

    public static int lineIndex(String line) {
        for (int i = 0; i < LINES.length; i++) {
            if (LINES[i].equals(line)) {
                return i;
            }
        }
        return -1;
    }

    public static int nodeRp(int node0) {
        return NODE_RP[node0];
    }

    // Side branch RP = 60% of the RP requirement of its attach node (design doc 5.3).
    public static int sideRp(int attachNode1) {
        return (int) (NODE_RP[attachNode1 - 1] * 0.6);
    }
}
