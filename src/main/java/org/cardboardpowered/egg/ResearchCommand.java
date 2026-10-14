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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.command.CommandSender;
import org.bukkit.util.StringUtil;
import org.cardboardpowered.CardboardConfig;

/**
 * Handles {@code /cardboard research ...} (design doc 5.11).
 *
 * <p>Routes: overview, single-line detail, {@code focus} to switch a line's RP
 * target between its main tree and an unlocked side branch, and {@code import}
 * to rebuild state from a 24-bit archive password.
 */
public final class ResearchCommand {

    private static final String[] LINE_DISPLAY = {"德国", "苏联", "美国", "德国", "苏联", "美国"};

    private static final Map<String, Integer> NAME_TO_IDX = new HashMap<>();
    static {
        NAME_TO_IDX.put("德坦", 0); NAME_TO_IDX.put("det", 0);
        NAME_TO_IDX.put("苏坦", 1); NAME_TO_IDX.put("sot", 1);
        NAME_TO_IDX.put("美坦", 2); NAME_TO_IDX.put("ust", 2);
        NAME_TO_IDX.put("德飞", 3); NAME_TO_IDX.put("dea", 3);
        NAME_TO_IDX.put("苏飞", 4); NAME_TO_IDX.put("soa", 4);
        NAME_TO_IDX.put("美飞", 5); NAME_TO_IDX.put("usa", 5);
    }

    private ResearchCommand() {
        // static utility
    }

    public static boolean execute(CommandSender sender, String[] args) {
        if (!CardboardConfig.EASTER_EGGS) {
            sender.sendMessage("[cardboard] 彩蛋系统当前已关闭（默认）。");
            sender.sendMessage("[cardboard] Easter eggs are currently off (default).");
            sender.sendMessage("[cardboard] 在 cardboard-config.yml 设置 easter-eggs: true 可启用。");
            sender.sendMessage("[cardboard] Set 'easter-eggs: true' in cardboard-config.yml to enable.");
            return true;
        }
        try {
            if (args.length == 0) {
                overview(sender, ResearchConfig.load().state);
                return true;
            }
            String sub = args[0].toLowerCase(Locale.ROOT);
            if (sub.equals("focus")) {
                focus(sender, args);
                return true;
            }
            if (sub.equals("import")) {
                importArchive(sender, args);
                return true;
            }
            Integer idx = NAME_TO_IDX.get(sub);
            if (idx == null) {
                unknownLine(sender);
                return true;
            }
            detail(sender, idx, ResearchConfig.load().state);
            return true;
        } catch (Throwable t) {
            sender.sendMessage("[cardboard] research command failed: " + t.getClass().getSimpleName());
            return true;
        }
    }

    private static void overview(CommandSender sender, ResearchState state) {
        sender.sendMessage("Cardboard 研发局 · 载具一览");
        sender.sendMessage("");
        sender.sendMessage("【坦克】");
        for (int i = 0; i < 3; i++) {
            overviewLine(sender, i, state);
        }
        sender.sendMessage("");
        sender.sendMessage("【飞机】");
        for (int i = 3; i < 6; i++) {
            overviewLine(sender, i, state);
        }
        sender.sendMessage("");
        int mainDone = 0;
        int sideUnlocked = 0;
        for (int i = 0; i < 6; i++) {
            ResearchState.LineState ls = state.lines.get(VehicleData.LINES[i]);
            mainDone += ls.completed;
            sideUnlocked += ls.side_unlocked.size();
        }
        sender.sendMessage("主线：" + mainDone + "/72 完成 │ 支线：" + sideUnlocked + "/18 解锁");
        sender.sendMessage("输入 /cardboard research <德坦|苏坦|美坦|德飞|苏飞|美飞> 查看单线详情");
        sender.sendMessage("输入 /cardboard research focus <线名> [main|<支线代号>] 切换研发目标");
    }

    private static void overviewLine(CommandSender sender, int idx, ResearchState state) {
        ResearchState.LineState ls = state.lines.get(VehicleData.LINES[idx]);
        StringBuilder bar = new StringBuilder(12);
        for (int n = 0; n < 12; n++) {
            if (n < ls.completed) {
                bar.append('✓');
            } else if (n == ls.completed) {
                bar.append('▸');
            } else {
                bar.append('·');
            }
        }
        sender.sendMessage("  " + LINE_DISPLAY[idx] + " │ " + bar + "  " + ls.completed + "/12");
    }

    private static void detail(CommandSender sender, int idx, ResearchState state) {
        String line = VehicleData.LINES[idx];
        ResearchState.LineState ls = state.lines.get(line);
        String kind = (idx < 3) ? "坦克线" : "飞机线";
        sender.sendMessage("Cardboard 研发局 · " + LINE_DISPLAY[idx] + kind);
        sender.sendMessage("");
        for (int n = 0; n < 12; n++) {
            String zh = VehicleData.MAIN_VEHICLES[idx][n][0];
            if (n < ls.completed) {
                sender.sendMessage("  ✓ " + (n + 1) + ". " + zh + "        完成");
            } else if (n == ls.completed) {
                int req = VehicleData.NODE_RP[n];
                int cur = ls.current_rp;
                int pct = (int) Math.round(cur / (double) req * 100);
                String mark = (ls.focused_side != null) ? " (支线研发中)" : "";
                sender.sendMessage("  ▸ " + (n + 1) + ". " + zh + "  研发中 " + pct + "% │ "
                    + cur + "/" + req + " RP" + mark);
            } else {
                sender.sendMessage("  · " + (n + 1) + ". " + zh + "           未开始");
            }
        }
        sender.sendMessage("");
        sender.sendMessage("支线：");
        int sideDone = 0;
        for (String[] side : VehicleData.SIDE_VEHICLES[idx]) {
            String code = side[0];
            String zh = side[1];
            int attach = Integer.parseInt(side[3]);
            if (ls.side_unlocked.contains(code)) {
                int req = VehicleData.sideRp(attach);
                int cur = ls.side_rp.getOrDefault(code, 0);
                if (cur >= req) {
                    sideDone++;
                    String mark = code.equals(ls.focused_side) ? " ← 研发中" : "";
                    sender.sendMessage("  ✓ " + zh + "（挂载于节点 " + attach + "）       已完成" + mark);
                } else {
                    String mark = code.equals(ls.focused_side) ? " ← 研发中" : "";
                    sender.sendMessage("  ▸ " + zh + "（挂载于节点 " + attach + "） 研发中 "
                        + cur + "/" + req + " RP" + mark);
                }
            } else {
                sender.sendMessage("  · " + zh + "（挂载于节点 " + attach + "）       未解锁");
            }
        }
        sender.sendMessage("");
        sender.sendMessage("进度：" + ls.completed + "/12 主线完成 │ 支线 " + sideDone + "/3 │ 累计启动 "
            + state.total_starts + " 次");
    }

    private static void focus(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("用法: /cardboard research focus <线名> [main|<支线代号>]");
            return;
        }
        Integer idx = NAME_TO_IDX.get(args[1].toLowerCase(Locale.ROOT));
        if (idx == null) {
            unknownLine(sender);
            return;
        }
        ResearchState state = ResearchConfig.load().state;
        ResearchState.LineState ls = state.lines.get(VehicleData.LINES[idx]);
        String target = args[2].toLowerCase(Locale.ROOT);
        if (target.equals("main")) {
            ls.focused_side = null;
            ResearchConfig.save(state);
            sender.sendMessage("已将 " + LINE_DISPLAY[idx] + (idx < 3 ? "坦克线" : "飞机线")
                + " 研发目标切回主线。");
            sender.sendMessage("Switched " + LINE_DISPLAY[idx] + (idx < 3 ? " tank" : " air")
                + " line back to its main tree.");
            return;
        }
        String code = resolveSideCode(idx, target);
        if (code == null) {
            sender.sendMessage("[cardboard] 该线没有这个支线代号。");
            return;
        }
        if (!ls.side_unlocked.contains(code)) {
            sender.sendMessage("[cardboard] 支线尚未解锁（需先完成挂载节点）。");
            return;
        }
        ls.focused_side = code;
        ResearchConfig.save(state);
        String zh = sideZh(idx, code);
        sender.sendMessage("已将研发目标切到支线 " + zh + "。下次启动的 RP 将流向该支线。");
        sender.sendMessage("Now researching side branch " + zh
            + "; next startup's RP flows there.");
    }

    private static void importArchive(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("用法: /cardboard research import <密码>");
            return;
        }
        try {
            ResearchBureau.DecodedArchive d = ResearchBureau.decodeArchive(args[1]);
            ResearchState ns = ResearchConfig.empty();
            ns.total_starts = d.totalStarts;
            for (int i = 0; i < 6; i++) {
                ResearchState.LineState ls = ns.lines.get(VehicleData.LINES[i]);
                ls.completed = Math.min(12, d.completed[i]);
                ResearchBureau.reconcileSides(i, ls);
                // Rebuild rule (design doc 5.9): current node RP reset to 0 for all lines.
                ls.current_rp = 0;
                for (Map.Entry<String, Integer> e : ls.side_rp.entrySet()) {
                    ls.side_rp.put(e.getKey(), 0); // side progress not encoded in the password
                }
                ls.focused_side = null;
            }
            if (d.activeLine >= 0 && d.activeLine < 6) {
                ResearchState.LineState ls = ns.lines.get(VehicleData.LINES[d.activeLine]);
                if (ls.completed < 12) {
                    int req = VehicleData.NODE_RP[ls.completed];
                    ls.current_rp = Math.min(d.activeRp, req);
                }
            }
            ResearchConfig.save(ns);
            sender.sendMessage("档案已导入。注意：支线进度与研发目标不会从密码恢复（信息损失）。");
            sender.sendMessage("Archive imported. Note: side progress and focus are not recovered "
                + "from the password (known information loss).");
        } catch (IllegalArgumentException e) {
            sender.sendMessage("[cardboard] 密码无效（格式错误或校验失败）。不清零。");
            sender.sendMessage("[cardboard] Invalid password (bad format or checksum). State kept.");
        }
    }

    private static void unknownLine(CommandSender sender) {
        sender.sendMessage("[cardboard] 没有这条线。可用：德坦 苏坦 美坦 德飞 苏飞 美飞");
        sender.sendMessage("[cardboard] No such line. Available: det sot ust dea soa usa");
    }

    private static String resolveSideCode(int idx, String input) {
        for (String[] side : VehicleData.SIDE_VEHICLES[idx]) {
            if (side[0].equalsIgnoreCase(input)
                    || side[1].equalsIgnoreCase(input)
                    || side[2].equalsIgnoreCase(input)) {
                return side[0];
            }
        }
        return null;
    }

    private static String sideZh(int idx, String code) {
        for (String[] side : VehicleData.SIDE_VEHICLES[idx]) {
            if (side[0].equals(code)) {
                return side[1];
            }
        }
        return code;
    }

    // --------------------------------------------------------------- tabComplete

    public static List<String> tabComplete(String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length <= 1) {
            return prefixMatches(Arrays.asList("德坦", "苏坦", "美坦", "德飞", "苏飞", "美飞",
                "det", "sot", "ust", "dea", "soa", "usa", "focus", "import"),
                args.length == 1 ? args[0] : "");
        }
        if (args[0].equalsIgnoreCase("focus")) {
            if (args.length == 2) {
                return prefixMatches(Arrays.asList("德坦", "苏坦", "美坦", "德飞", "苏飞", "美飞",
                    "det", "sot", "ust", "dea", "soa", "usa"), args[1]);
            }
            if (args.length == 3) {
                Integer idx = NAME_TO_IDX.get(args[1].toLowerCase(Locale.ROOT));
                List<String> targets = new ArrayList<>();
                targets.add("main");
                if (idx != null) {
                    for (String[] side : VehicleData.SIDE_VEHICLES[idx]) {
                        targets.add(side[0]);
                    }
                }
                return prefixMatches(targets, args[2]);
            }
        }
        return out;
    }

    private static List<String> prefixMatches(List<String> options, String prefix) {
        List<String> out = new ArrayList<>();
        for (String option : options) {
            if (StringUtil.startsWithIgnoreCase(option, prefix)) {
                out.add(option);
            }
        }
        return out;
    }
}
