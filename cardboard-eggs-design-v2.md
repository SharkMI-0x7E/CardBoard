# Cardboard 彩蛋系统 · 设计文档 v2（评审回填版）

> 本文档供 AI 智能体实现使用。所有彩蛋均为**纯日志文字**，零游戏作用。所有文案中英双语，中文地道、英文地道，禁止机翻腔。
> 项目背景：Cardboard 是 Bukkit-on-Fabric 桥接层，跑在 MC 1.21.11，给作者一个人的服务器用。作者自嘲「AI slop」，笑点是反差。
> v2 相对初版：回填了实现前评审发现的所有 P0/P1/P2 设计缺口（见文末「修订记录」一节）。

**已砍**：彩蛋 3（在线人数）、彩蛋 4（README FAQ）、彩蛋 6（稳定 50 小时）。

---

## 通用约定

- **日志前缀三档规则**（消除初版不一致）：
  - 研发局就绪 / 进度 / 档案行、国策行：采用无前缀的叙事风格（即初版示例的样子）。
  - 错误吐槽（彩蛋 2）、彩蛋 7 全部条目：统一带 `[cardboard]` 前缀。
- 中文里「纸板」一律用原文 `Cardboard`，不翻译。
- 数值优先填真实数据（内存、插件数、启动耗时、TPS、在线人数、运行时长），填不了用 `X` 并标注 `（随机）` / `(random value)`。
- 彩蛋触发时**不能吞掉或掩盖任何真实错误**。

---

## 启动日志编排顺序（v2 新增）

一次启动内，彩蛋相关日志按以下顺序打印，避免互相穿插：

1. 研发局就绪两行（5.1）
2. 当前活跃线进度行（5.5）
3. 档案密码行（5.9）
4. 国策行（彩蛋 1，50% 概率）
5. 彩蛋 7 相关（凌晨 02:00–05:00 / 第 100 次 / 第 1000 次 / 4 月 1 日等，按条件）
6. 距离上次启动 / 全勤 / 卡节点等联动（5.12，按条件）

彩蛋 2 **不参与启动序列**，仅在真实异常堆栈打印后追加。正常情况下一次启动最多打印约 6–10 行彩蛋内容。

---

# 彩蛋 1：钢铁雄心4国策

**触发**：服务器启动完成时，50% 概率触发；触发时从 11 条池子里**随机抽 1 条**。50% 什么都不打印。

**格式**：`国策「XXX」已完成，获得国家精神：XXX（效果）`

| # | 中文 | 英文 |
|---|---|---|
| 1 | 国策「启动服务器」已完成，获得国家精神：Cardboard Ambition（插件兼容性 +10%，内存 -X%） | National focus "Boot Server" completed. Acquired national spirit: Cardboard Ambition (plugin compatibility +10%, RAM -X%) |
| 2 | 国策「工业扩张」已完成，获得国家精神：军工复合体（插件加载速度 +X%，启动时间 -X%） | National focus "Industrial Expansion" completed. Acquired national spirit: Military-Industrial Complex (plugin load speed +X%, startup time -X%) |
| 3 | 国策「基础设施建设」已完成，获得国家精神：基建狂魔（内存占用 -X%，TPS +X） | National focus "Infrastructure Effort" completed. Acquired national spirit: Infrastructure Fanatic (RAM usage -X%, TPS +X) |
| 4 | 国策「科研突破」已完成，获得国家精神：电子时代（模组兼容性 +X%，崩溃率 -X%） | National focus "Research Breakthrough" completed. Acquired national spirit: Electronic Age (mod compatibility +X%, crash rate -X%) |
| 5 | 国策「军事理论」已完成，获得国家精神：闪电战（启动速度 +X%，插件数量 +X） | National focus "Military Theory" completed. Acquired national spirit: Blitzkrieg (startup speed +X%, plugin count +X) |
| 6 | 国策「稳定国内局势」已完成，获得国家精神：社会稳定（运行时长 +X 小时，崩溃率 -X%） | National focus "Stabilize the Nation" completed. Acquired national spirit: Social Stability (uptime +X hours, crash rate -X%) |
| 7 | 国策「争取国际支持」已完成，获得国家精神：外交胜利（在线人数 +X，玩家留存 +X%） | National focus "Seek International Support" completed. Acquired national spirit: Diplomatic Victory (player count +X, player retention +X%) |
| 8 | 国策「战时经济」已完成，获得国家精神：全面动员（内存 -X%，TPS +X） | National focus "War Economy" completed. Acquired national spirit: Total Mobilization (RAM -X%, TPS +X) |
| 9 | 国策「装甲先锋」已完成，获得国家精神：装甲部队（模组数量 +X，兼容性 +X%） | National focus "Armored Vanguard" completed. Acquired national spirit: Panzer Corps (mod count +X, compatibility +X%) |
| 10 | 国策「空中优势」已完成，获得国家精神：制空权（启动时间 -X%，插件加载 +X%） | National focus "Air Superiority" completed. Acquired national spirit: Air Supremacy (startup time -X%, plugin loading +X%) |
| 11 | 国策「核武器计划」已完成，获得国家精神：核威慑（内存 -X%，稳定性 +X%） | National focus "Nuclear Program" completed. Acquired national spirit: Nuclear Deterrence (RAM -X%, stability +X%) |

**注**：
- 第 1 条里的内存 -X% 是真实内存占用百分比（`(totalMemory - freeMemory) / maxMemory × 100`）。读不到就随机一个数并标注「（数值随机）」/`(random value)`。
- **TPS 真实取值说明**：标准 Bukkit API **没有 `getTPS()`**（它是 Paper/Spigot 扩展）。实现时先探测 `CraftServer` 是否实现了该扩展方法，取不到则按通用约定填 `X` 并标注 `(random value)`，不得伪造。

---

# 彩蛋 2：报错时的小概率吐槽

**触发**：真实异常堆栈**完整照常打印**，仅在末尾**小概率（建议 10–15%，陪伴向）**追加一行。**绝不能误导或吞掉错误。**

**实现策略（v2 新增）**：
- 挂点选 Log4j2 自定义 Appender/Filter，在捕获到异常级别日志事件并 flush 完成后追加一行；若环境不便注入 Log4j 配置，则在统一异常处理入口（catch 块）于原堆栈打印之后追加。
- **彩蛋打印自身必须整体 `try` 住**：即使本彩蛋打印失败，也绝不能抛出任何异常影响启动或掩盖原始错误。
- 追加行位置保证在原始堆栈之后；不得出现在堆栈之前或中间。

| # | 中文 | 英文 |
|---|---|---|
| 1 | `[cardboard]`（上面的报错是真的，这句纯属我嘴贱） | `[cardboard]` (the error above is real; this line is just me being annoying) |
| 2 | `[cardboard]` 报错是真的。我只是想在你修它的时候陪你聊两句。 | `[cardboard]` The error is real. I just wanted to keep you company while you fix it. |
| 3 | `[cardboard]` 别关日志。上面那个是真的。这句不是。 | `[cardboard]` Don't close the log. That one above is real. This line isn't. |
| 4 | `[cardboard]` 错误堆栈是真的，我的存在是假的。请以真错误为准。 | `[cardboard]` The stack trace is real. My existence is not. Please refer to the real error. |
| 5 | `[cardboard]` 上面是真的崩了。我只是崩得比较有幽默感。 | `[cardboard]` Something above genuinely broke. I just broke with more humor. |
| 6 | `[cardboard]` 请修上面的。我这句话不修也行。 | `[cardboard]` Please fix the one above. This line is optional. |
| 7 | `[cardboard]` 上面那段是真错误。这段是 Cardboard 在摸鱼。 | `[cardboard]` That block above is a real error. This line is Cardboard slacking off. |
| 8 | `[cardboard]` 我发誓上面的报错是真的。这句我发誓是假的。 | `[cardboard]` I swear the error above is real. This line, I swear, is fake. |

---

# 彩蛋 5：战争雷霆研发长线玩法

**核心机制**：每次服务器启动推进一点研发，像养老游戏一样长期养。独立功能，存档在 `config/cardboard/research.json`。

---

## 5.1 功能命名

**主名**：`Cardboard 研发局`
**副标题**：`安东星设计局驻 Cardboard 办事处`
**英文主名**：`Cardboard Research Bureau`
**英文副标题**：`Anton's Planet Design Bureau, Cardboard Branch Office`

日志里两行都出现：

```
Cardboard 研发局（安东星设计局驻 Cardboard 办事处）已就绪。
Cardboard Research Bureau (Anton's Planet Design Bureau, Cardboard Branch Office) is online.
```

---

## 5.2 研发点机制

- 每次启动获得 **80–130 随机 RP**，平均 105
- **1/6 概率翻倍**（后勤超常发挥），当次 RP ×2
- **1/100 概率直接完成当前载具**（缴获原型车），无视剩余 RP

**同次启动同时命中翻倍与直接完成的优先级（v2 新增）**：
- 若同一启动既命中 1/6 翻倍又命中 1/100 直接完成，**直接完成优先**，不叠加翻倍（避免白送一整个节点）。
- **直接完成时的 RP 结转规则（v2 新增）**：直接完成只清掉当前节点剩余需求，当次已发放且超出当前节点需求的那部分 RP **结转到下一节点**的 `current_rp`，不丢弃。

---

## 5.3 RP 需求曲线（六线通用）

| 节点 | 代 | RP 需求 | 约启动次数 | 累计 RP |
|---|---|---|---|---|
| 1 | 一战/间战期 | 350 | 3–4 | 350 |
| 2 | 二战早期 | 500 | 5 | 850 |
| 3 | 二战早期 | 700 | 7 | 1550 |
| 4 | 二战中期 | 900 | 9 | 2450 |
| 5 | 二战中期 | 1200 | 11 | 3650 |
| 6 | 二战后期 | 1500 | 14 | 5150 |
| 7 | 冷战早期 | 1900 | 18 | 7050 |
| 8 | 冷战中期 | 2400 | 23 | 9450 |
| 9 | 冷战中期 | 3000 | 29 | 12450 |
| 10 | 冷战后期 | 3800 | 36 | 16250 |
| 11 | 现代 | 4800 | 46 | 21050 |
| 12 | 现代 | 6000 | 57 | 27050 |

- **单线总需求**：27050 RP，约 **258 次启动**
- **六线总需求**：162300 RP，约 **1546 次启动**
- **计入 1/6 翻倍 + 1/100 直接完成**：实际约 **1300–1400 次启动**，按一天 1–2 次约 **2–3.5 年**
- **支线定价**：挂载节点 RP 的 60%

### 5.3.1 主线 / 支线分配与切换（v2 新增，核心机制）

采用「**主线优先 + 手动切支线**」模型：

- **主线自动推进**：每条线的 RP 默认只流向当前主线节点。主线节点完成时自动推进到下一主线节点。
- **支线解锁**：当某主线节点完成时，其挂载的支线自动写入该线的 `side_unlocked`（无需手动操作）。
- **支线需手动切入**：已解锁的支线**不会自动研发**。玩家必须用 `focus` 子命令把研发目标切到支线，RP 才流向该支线：
  - `/cardboard research focus <线名> <支线代号>` → 切到某支线研发
  - `/cardboard research focus <线名> main` → 切回主线
- **切回主线时**：该支线已攒的 `current_rp` 保留在支线上；主线 `current_rp` 独立，互不干扰（每条线内主线与支线各有独立 `current_rp`，见 5.8 结构）。
- **支线完成后**：自动切回该线主线（若主线未完），或保持空闲等待玩家再切。

> 设计理由：保留「养老」节奏的同时，让支线成为可主动探索的可选项，而不是强制顺序或完全自由的混沌。

---

## 5.4 载具名单（六线定稿）

### 德国坦克线

**主线（12）**

| # | 中文名 | 英文名 | 年代 | WT 内名称 |
|---|---|---|---|---|
| 1 | A7V | A7V Sturmpanzerwagen | 1918 | A7V |
| 2 | 四号 F1 型 | Panzer IV Ausf. F1 | 1941 | Pz.IV F1 |
| 3 | 四号 F2 型 | Panzer IV Ausf. F2 | 1942 | Pz.IV F2 |
| 4 | 虎式 E 型 | Tiger I Ausf. E | 1942 | Tiger H1 / Tiger E |
| 5 | 黑豹 D 型 | Panther Ausf. D | 1943 | Panther D |
| 6 | 虎王（亨舍尔炮塔） | Tiger II (H) | 1944 | Tiger II (H) |
| 7 | M48A2 G A2 | M48A2 G A2 | 1960s（西德） | M48A2 G A2 |
| 8 | 豹 1 | Leopard 1 | 1965 | Leopard 1 |
| 9 | 豹 2 | Leopard 2 | 1979 | Leopard 2A4 / 2A5 / 2A6 |
| 10 | 豹 2A7V | Leopard 2A7V | 2014 | Leopard 2A7V |
| 11 | 黄鼠狼 1A3 | Marder 1A3 | 1971/1998 | 不在 WT |
| 12 | PzH 2000 | Panzerhaubitze 2000 | 1998 | 不在 WT |

**支线（3）**：鼠式（挂载节点 6）、球形坦克（挂载节点 8）、灰熊突击坦克（挂载节点 5）

---

### 苏联坦克线

**主线（12）**

| # | 中文名 | 英文名 | 年代 | WT 内名称 |
|---|---|---|---|---|
| 1 | T-26 1933 年型 | T-26 Model 1933 | 1932 | T-26 |
| 2 | BT-7 | BT-7 | 1935 | BT-7 |
| 3 | T-34-76（1942 年型） | T-34/76 Model 1942 | 1942 | T-34 (1942) |
| 4 | T-34-57 | T-34-57 (ZIS-4M) | 1943 | T-34-57 |
| 5 | T-34-85 | T-34-85 (ZIS-S-53) | 1944 | T-34-85 |
| 6 | T-44 | T-44 | 1944 | T-44 |
| 7 | T-54（1949 年型） | T-54 Model 1949 | 1949 | T-54 (1949) |
| 8 | T-55 | T-55 | 1958 | T-55A |
| 9 | T-72「乌拉尔」 | T-72 Ural | 1973 | T-72A / T-72B |
| 10 | T-80B | T-80B | 1978 | T-80B |
| 11 | T-80U | T-80U | 1985 | T-80U |
| 12 | T-90A | T-90A | 1993 | T-90A |

**支线（3）**：T-35（挂载节点 3）、T-28（挂载节点 2）、SMK（挂载节点 4）

---

### 美国坦克线

**主线（12）**

| # | 中文名 | 英文名 | 年代 | WT 内名称 |
|---|---|---|---|---|
| 1 | M2 轻型坦克 | M2 Light Tank | 1935 | M2A4 |
| 2 | M3 斯图亚特 | M3 Stuart | 1941 | M3 Stuart / M3A1 |
| 3 | M3 李 | M3 Lee | 1941 | M3 Lee |
| 4 | M4 谢尔曼（75mm） | M4 Sherman (75mm) | 1942 | M4 / M4A1 |
| 5 | M4A3E8 谢尔曼（76mm） | M4A3E8 Sherman (76mm) | 1944 | M4A3E8 |
| 6 | M26 潘兴 | M26 Pershing | 1945 | M26 |
| 7 | M46 巴顿 | M46 Patton | 1949 | M46 |
| 8 | M47 巴顿 | M47 Patton | 1951 | M47 |
| 9 | M60 巴顿 | M60 Patton | 1960 | M60 / M60A1 / M60A3 |
| 10 | M1 艾布拉姆斯 | M1 Abrams | 1980 | M1 / M1A1 |
| 11 | M1A2 SEP v2 | M1A2 SEP v2 | 1993 | M1A2 SEP v2 |
| 12 | M1A2C | M1A2C (SEP v3) | 2020 | M1A2 SEP v3 |

**支线（3）**：T28 超重型（挂载节点 6）、T95 中型（挂载节点 8，存疑）、M50 昂图斯（挂载节点 9）

---

### 德国飞机线

**主线（12）**

| # | 中文名 | 英文名 | 年代 | WT 内名称 |
|---|---|---|---|---|
| 1 | Bf 109 B | Messerschmitt Bf 109 B | 1937 | Bf 109 B-1 |
| 2 | Bf 109 F-4 | Messerschmitt Bf 109 F-4 | 1941 | Bf 109 F-4 |
| 3 | Fw 190 A-1 | Focke-Wulf Fw 190 A-1 | 1941 | Fw 190 A-1 |
| 4 | Bf 109 G-6 | Messerschmitt Bf 109 G-6 | 1943 | Bf 109 G-6 |
| 5 | Fw 190 D-9 | Focke-Wulf Fw 190 D-9 | 1944 | Fw 190 D-9 |
| 6 | Me 262 A-1a | Messerschmitt Me 262 A-1a | 1944 | Me 262 A-1a |
| 7 | F-86K | North American F-86K | 1957（西德） | F-86K |
| 8 | F-104G 星战士 | Lockheed F-104G Starfighter | 1961（西德） | F-104G |
| 9 | 狂风 IDS | Panavia Tornado IDS | 1979（德国） | Tornado IDS WTD 61 |
| 10 | MiG-29G | Mikoyan MiG-29G | 1988（东德引进） | MiG-29 (Germany) |
| 11 | F-4F ICE | F-4F Phantom II (ICE) | 1990s | F-4F KWS LV (ICE) |
| 12 | 台风 | Eurofighter Typhoon | 2003（德国空军） | EF-2000 Block 10 |

**支线（3）**：Me 163 B（挂载节点 6）、Ho 229 V3（挂载节点 6）、Ju 287（挂载节点 7）

---

### 苏联飞机线

**主线（12）**

| # | 中文名 | 英文名 | 年代 | WT 内名称 |
|---|---|---|---|---|
| 1 | I-15 | Polikarpov I-15 | 1934 | I-15 |
| 2 | I-16 | Polikarpov I-16 | 1934 | I-16 type 5 / 10 / 18 |
| 3 | 雅克-1 | Yakovlev Yak-1 | 1940 | Yak-1 |
| 4 | 拉-5FN | Lavochkin La-5FN | 1943 | La-5FN |
| 5 | 拉-7 | Lavochkin La-7 | 1944 | La-7 |
| 6 | 雅克-9U | Yakovlev Yak-9U | 1944 | Yak-9U |
| 7 | 米格-15 比斯 | MiG-15bis | 1949 | MiG-15bis |
| 8 | 米格-17 | MiG-17 | 1952 | MiG-17 |
| 9 | 米格-21 比斯 | MiG-21bis | 1972 | MiG-21bis |
| 10 | 米格-29 | MiG-29 | 1983 | MiG-29 |
| 11 | 苏-27 | Su-27 | 1985 | Su-27 |
| 12 | 苏-57 | Su-57 | 2020 | 不在 WT |

**支线（3）**：P-39 飞蛇（挂载节点 5）、图-2（挂载节点 4）、拉格-3（挂载节点 3）

---

### 美国飞机线

**主线（12）**

| # | 中文名 | 英文名 | 年代 | WT 内名称 |
|---|---|---|---|---|
| 1 | P-26 玩具枪 | Boeing P-26 Peashooter | 1934 | P-26A-33 |
| 2 | P-40 战鹰 | Curtiss P-40 Warhawk | 1940 | P-40E-1 / P-40F-10 |
| 3 | P-47D 雷电 | Republic P-47D Thunderbolt | 1943 | P-47D-25 / P-47D-28 |
| 4 | P-51B/C 野马 | North American P-51B/C Mustang | 1943 | P-51C-10 |
| 5 | P-51D 野马 | North American P-51D Mustang | 1944 | P-51D-5 / P-51D-30 |
| 6 | F4U-4 海盗 | Vought F4U-4 Corsair | 1944 | F4U-4 / F4U-4B |
| 7 | F-86F 佩刀 | North American F-86F Sabre | 1949 | F-86F-25 / F-86F-2 |
| 8 | F-4E 鬼怪 II | McDonnell Douglas F-4E Phantom II | 1967 | F-4E |
| 9 | F-15A 鹰 | McDonnell Douglas F-15A Eagle | 1976 | F-15A |
| 10 | F-16A 战隼 | General Dynamics F-16A Fighting Falcon | 1979 | F-16A / F-16A ADF |
| 11 | F-22A 猛禽 | Lockheed Martin F-22A Raptor | 2005 | 不在 WT |
| 12 | F-35A 闪电 II | Lockheed Martin F-35A Lightning II | 2016 | 不在 WT |

**支线（3）**：XP-55 升腾（挂载节点 6）、B-29 超级堡垒（挂载节点 6）、F-117 夜鹰（挂载节点 10）

---

**存疑项**：
- T95 中型坦克（美国坦克支线）：战雷里有 T95E1，但 T95 基础型是否实装存疑
- 台风 / 狂风：WT 内名称已确认为 `EF-2000 Block 10` 和 `Tornado IDS WTD 61`

---

## 5.5 进度行文案

**格式**：`Cardboard 研发局 │ [载具名] [进度条] [百分比] │ [当前RP]/[总RP] [可选尾巴]`

**进度条规则（v2 明确）**：进度条固定 **20 格**，实心 `█` 数 = `floor(当前RP / 节点RP × 20)`，空心 `░` 补足 20 格；百分比 = `round(当前RP / 节点RP × 100)`。**载具名一律取自 5.4 定稿名单**；分母 `[总RP]` 一律取该载具对应节点在 5.3 的 RP 需求（**非固定 800**）。

| # | 文案 | 对应节点/分母 |
|---|---|---|
| 1 | `Cardboard 研发局 │ 四号 F1 型 [██████░░░░░░░░░░░░] 31% │ 108/350 RP` | 德坦节点1=350 |
| 2 | `Cardboard 研发局 │ T-34-85 [████░░░░░░░░░░░░░░] 22% │ 264/1200 RP │ 同志，进度就是力量。` | 苏坦节点5=1200 |
| 3 | `Cardboard 研发局 │ 虎式 E 型 [████████░░░░░░░░░░] 41% │ 369/900 RP │ 效率至上。` | 德坦节点4=900（虎I=虎式E俗称） |
| 4 | `Cardboard 研发局 │ M4 谢尔曼 [██████████░░░░░░░░] 52% │ 468/900 RP │ 底特律还在转。` | 美坦节点4=900 |
| 5 | `Cardboard 研发局 │ T-90A [███████████████████] 99% │ 5940/6000 RP │ 就差一点。就差一点。` | 苏坦节点12=6000 |
| 6 | `Cardboard 研发局 │ 豹 2 [░░░░░░░░░░░░░░░░░░░] 1% │ 30/3000 RP │ 路还长。` | 德坦节点9=3000（刚切入新节点） |
| 7 | `Cardboard 研发局 │ T-72 乌拉尔 [███████░░░░░░░░░░░] 36% │ 1080/3000 RP │ 银狮已清零。` | 苏坦节点9=3000 |
| 8 | `Cardboard 研发局 │ M1A2 [████████████░░░░░░] 63% │ 2394/3800 RP │ 分房 +1.0，习惯了。` | 美坦节点10=3800 |

**特殊进度行**（触发时替换）：

```
Cardboard 研发局 │ 豹 1 [████████████████░░░] 82% │ 1968/2400 RP │ 后勤超常发挥 ×2！
```

```
Cardboard 研发局 │ 虎王 [███████████████████] 100% │ 缴获原型车！直接完成。
```

---

## 5.6 研发完成播报

**选取规则（v2 新增）**：载具若在下方专属表中，使用专属文案；**其余所有载具使用默认模板**（中英双语，`{载具名}` 占位）。

**默认模板**：
- `★ 研发完成：{载具名}！已驶入 Cardboard 车库。`
- `★ Research complete: {vehicle}! Rolled into the Cardboard garage.`

**专属文案（v2 共 16 条，初版 10 条 + 每线各补 1 条）**：

| # | 中文 | 英文 |
|---|---|---|
| 1 | ★ 研发完成：虎式 E 型！已驶入 Cardboard 车库。 | ★ Research complete: Tiger I! Rolled into the Cardboard garage. |
| 2 | ★ 研发完成：T-34-85！同志，上车。 | ★ Research complete: T-34-85! Hop in, comrade. |
| 3 | ★ 研发完成：M4A3E8！谢尔曼家族又添一辆。 | ★ Research complete: M4A3E8! Another Sherman joins the family. |
| 4 | ★ 研发完成：豹 1！德国战后第一辆，请慢用。 | ★ Research complete: Leopard 1! Germany's first postwar tank. Enjoy. |
| 5 | ★ 研发完成：Me 262！喷气时代，从 Cardboard 开始。 | ★ Research complete: Me 262! The jet age starts on Cardboard. |
| 6 | ★ 研发完成：T-80U！燃气轮机，油费自理。 | ★ Research complete: T-80U! Gas turbine — fuel not included. |
| 7 | ★ 研发完成：M1A2！贫铀装甲，快递到货。 | ★ Research complete: M1A2! Depleted uranium armor, delivered. |
| 8 | ★ 研发完成：台风！欧洲联合，Cardboard 独享。 | ★ Research complete: Eurofighter! European joint project, Cardboard exclusive. |
| 9 | ★ 研发完成：T-90A！焊接炮塔，诚意满满。 | ★ Research complete: T-90A! Welded turret, maximum sincerity. |
| 10 | ★ 研发完成：F-22！隐身进场，雷达无感。 | ★ Research complete: F-22! Stealth entry, radar won't notice. |
| 11（新增·德坦） | ★ 研发完成：黑豹 D 型！战争后期的主力，请验收。 | ★ Research complete: Panther D! The late-war workhorse, at your service. |
| 12（新增·苏坦） | ★ 研发完成：T-34-76！卫国战争的脊梁。 | ★ Research complete: T-34/76! The backbone of the Great Patriotic War. |
| 13（新增·美坦） | ★ 研发完成：M4 谢尔曼！流水线造出来的传奇。 | ★ Research complete: M4 Sherman! A legend mass-produced on the line. |
| 14（新增·德飞） | ★ 研发完成：Bf 109 F-4！帝国的氧气面罩。 | ★ Research complete: Bf 109 F-4! The Reich's improvised oxygen mask. |
| 15（新增·苏飞） | ★ 研发完成：雅克-9U！活塞机最后的优雅。 | ★ Research complete: Yak-9U! The piston fighter's last elegance. |
| 16（新增·美飞） | ★ 研发完成：P-51D！最棒的护航战机。 | ★ Research complete: P-51D! The finest escort fighter there was. |

> 其余 74 个载具走默认模板。后续想给更多车加梗，直接往本表追加即可。

---

## 5.7 全线通关终极庆祝

**触发**：六线 × 12 主线 + 18 支线 = 90 个载具全部完成，**只触发一次**（由 JSON `all_complete_celebrated` 标志位控制，见 5.8）。

```
★ ★ ★ 全线通关 ★ ★ ★

六条科技树，九十辆载具，全部研发完毕。
从 A7V 到 M1A2，从 Bf 109 B 到 F-22，
一百年的军事史，在你一个人的服务器里走完了。

Cardboard 研发局宣布：本项目已无可研发之物。
恭喜你，指挥官。现在，你可以开始研究下一个模组了。

★ ★ ★ ALL TREES COMPLETE ★ ★ ★

Six nations, ninety vehicles, fully researched.
From A7V to M1A2, from Bf 109 B to F-22 —
a century of military history, walked through on a server built for one.

Cardboard Research Bureau declares: there is nothing left to research.
Congratulations, Commander. Now you can start researching your next mod.
```

**附赠吐槽**（主文案之后，小字）：

```
（Gaijin 应该感到羞愧。）
(Gaijin should be ashamed.)
```

```
战雷里你都没做到的事，在 Cardboard 上做到了。
Something you never did in War Thunder, you did on Cardboard.
```

```
一个 AI 写的研发系统，被一个人玩穿了。
An AI-written research system, beaten by one person.
```

---

## 5.8 存档系统

**主存档**：`config/cardboard/research.json`，唯一真相源。

**结构（v2）**：

```json
{
  "version": 1,
  "total_starts": 128,
  "last_start_time": 1760000000000,
  "last_start_date": "2026-10-14",
  "daily_streak": 3,
  "last_24h_milestone": 0,
  "all_complete_celebrated": false,
  "lines": {
    "germany_tank": {
      "completed": 3,
      "current_rp": 108,
      "side_unlocked": ["maus"],
      "side_rp": { "maus": 0 },
      "stuck_count": 0
    },
    "soviet_tank":  { "completed": 5, "current_rp": 330, "side_unlocked": [], "side_rp": {}, "stuck_count": 0 },
    "usa_tank":     { "completed": 0, "current_rp": 0,   "side_unlocked": [], "side_rp": {}, "stuck_count": 0 },
    "germany_air":  { "completed": 0, "current_rp": 0,   "side_unlocked": [], "side_rp": {}, "stuck_count": 0 },
    "soviet_air":   { "completed": 0, "current_rp": 0,   "side_unlocked": [], "side_rp": {}, "stuck_count": 0 },
    "usa_air":      { "completed": 0, "current_rp": 0,   "side_unlocked": [], "side_rp": {}, "stuck_count": 0 }
  },
  "stats": {
    "prototype_captures": 1,
    "logistics_doubles": 8
  }
}
```

**新增字段用途（v2）**：
- `last_start_time`（epoch ms）：5.12-1 距上次 >24h、彩蛋 7-8 跨 24h 结算。
- `last_start_date`（yyyy-MM-dd）：计算连续天数 / 每日重置 `daily_streak`。
- `daily_streak`（int）：5.12-2 连续 7 天全勤。
- `last_24h_milestone`（int）：彩蛋 7-8 已报的第几个 24h（每满 24h +1，重触发用）。
- `all_complete_celebrated`（bool）：5.7 只触发一次。
- `lines[].side_rp`（map）：每条线内**支线独立的 `current_rp`**（与主线 `current_rp` 分离，支持 5.3.1 切换模型）。
- `lines[].stuck_count`（int）：5.12-3 卡同一节点超过 20 次启动。

**容错**：
1. 启动时读 JSON，解析失败 → **不覆盖文件**，坏文件重命名为 `research.json.broken-YYYYMMDD-HHMMSS`
2. 先尝试从 `research.json.bak` 恢复
3. 都失败 → 空进度启动，打印吐槽
4. **v2 新增场景**：`research.json.bak` 也损坏 → 同第 3 步；`config/cardboard/` 目录不存在 → 自动创建；JSON 合法但语义非法（如 `completed > 12`、`version` 为未知高版本）→ 按「解析失败」走第 1–3 步，不静默接受。

RP 曲线表写在代码常量或 YAML 里，**不放进 JSON**。JSON 只存状态。

---

## 5.9 展示密码（真实数据编码）

**定位**：不是装饰，是**真实数据编码**，可解析回 JSON 核心字段，未来支持 `/cardboard research import <code>`。

**格式（v2 扩为 24 位 hex，分 6 组）**：

```
XXXX-XXXX-XXXX-XXXX-XXXX-XXXX
```

**字段分配（v2，每线完成数扩为 2 位 hex，上限 255，留足余量）**：

| 组 | 位 | 含义 |
|---|---|---|
| 1 | 4 位 hex | 总启动次数（最大 0xFFFF = 65535） |
| 2 | 4 位 hex | 德坦完成数(2) + 苏坦完成数(2) |
| 3 | 4 位 hex | 美坦完成数(2) + 德飞完成数(2) |
| 4 | 4 位 hex | 苏飞完成数(2) + 美飞完成数(2) |
| 5 | 4 位 hex | 当前线编号(1) + 保留(1) + 当前 RP 高 2 位 |
| 6 | 4 位 hex | 当前 RP 低 2 位 + 校验(1) + 保留(1) |

**校验算法**：第 1–5 组所有 hex 位逐位 XOR，取低 4 位作为校验位，放在第 6 组倒数第二位。

**示例（v2 重算）**：
- 总启动 128 → `0080`
- 六线完成数：德坦 3 / 苏坦 5 / 美坦 0 / 德飞 0 / 苏飞 0 / 美飞 0 → 各 2 位 → `0305` + `0000` + `0000`
- 当前线：苏联坦克（编号 1）→ `1`
- 当前 RP：610 → hex `0262` → 高 `02`，低 `62`
- 组 5：`1`(线编号) + `0`(保留) + `02`(RP高) = `1020`
- 校验：`0080 XOR 0305 XOR 0000 XOR 0000 XOR 1020 = 0x13A5` → 低 4 位 = `5`
- 组 6：`62`(RP低) + `5`(校验) + `0`(保留) = `6250`

最终密码：`0080-0305-0000-0000-1020-6250`

**日志展示**：

```
Cardboard 研发局档案 │ 0080-0305-0000-0000-1020-6250
Cardboard Research Bureau archive │ 0080-0305-0000-0000-1020-6250
```

**导入时的重建规则**：密码只存核心字段。导入时其他线未完成节点的 RP 按「已完成节点全额 + 当前节点 0」重建；**`side_unlocked` 与支线 RP 不在密码编码范围内**，导入后支线状态按「已完成主线节点对应的挂载支线自动解锁、支线 RP 归零」重建（即密码无法携带支线进度，此为已知信息损失，需在 import 提示中声明）。

**校验失败**：明确报错，**不清零**。

---

## 5.10 JSON 解析失败吐槽（8 条）

| # | 中文 | 英文 |
|---|---|---|
| 1 | `[cardboard]` research.json 解析失败。研发局把坏档案收进抽屉，按备份继续。 | `[cardboard]` research.json failed to parse. Research bureau filed it away and resumed from backup. |
| 2 | `[cardboard]` 你改的 research.json 少了个逗号。研发局表示理解，谁没干过。 | `[cardboard]` Your research.json is missing a comma. Research bureau understands; we've all been there. |
| 3 | `[cardboard]` JSON 坏了，且没有备份。研发局：同志，从零开始也是一种浪漫。 | `[cardboard]` JSON corrupted, no backup. Research bureau: starting from zero is its own kind of romance, comrade. |
| 4 | `[cardboard]` 检测到 research.json 被手动编辑过。研发局选择睁一只眼闭一只眼。 | `[cardboard]` Hand-edited research.json detected. Research bureau is choosing to look the other way. |
| 5 | `[cardboard]` research.json 语法错误。研发局建议：下次改之前先复制一份。 | `[cardboard]` research.json syntax error. Research bureau suggests: copy before you edit next time. |
| 6 | `[cardboard]` 档案读取失败。研发局已把现场保留在 research.json.broken-*，请自行取证。 | `[cardboard]` Archive read failed. Research bureau preserved the scene at research.json.broken-* for your investigation. |
| 7 | `[cardboard]` research.json 被手改坏了。研发局：这不是第一次，也不会是最后一次。 | `[cardboard]` research.json hand-edited into oblivion. Research bureau: not the first time, won't be the last. |
| 8 | `[cardboard]` JSON 解析器哭了。研发局递了张纸巾，继续用备份。 | `[cardboard]` The JSON parser cried. Research bureau handed it a tissue and continued from backup. |

---

## 5.11 命令：`/cardboard research`

```
/cardboard research                       → 总览（坦克/飞机分开，六线符号）
/cardboard research <线名>                 → 单线详情
/cardboard research focus <线名> main      → 切回该线主线
/cardboard research focus <线名> <支线代号> → 切到该线某支线研发
/cardboard research import <密码>           → 导入（未来实现）
```

**线名参数**：`德坦` `苏坦` `美坦` `德飞` `苏飞` `美飞`（英文 `det` `sot` `ust` `dea` `soa` `usa`，大小写不敏感）
**支线代号**：各支线的英文/中文简称，如 `maus`（鼠式）、`t35`、`t28`、`smk` 等，实现时与 5.4 支线一一对应。

**总览输出**：

```
Cardboard 研发局 · 载具一览

【坦克】
  德国 │ ✓✓✓▸·········  3/12
  苏联 │ ✓✓✓✓✓▸······  5/12
  美国 │ ············  0/12

【飞机】
  德国 │ ············  0/12
  苏联 │ ············  0/12
  美国 │ ············  0/12

主线：8/72 完成 │ 支线：0/18 解锁
输入 /cardboard research <德坦|苏坦|美坦|德飞|苏飞|美飞> 查看单线详情
输入 /cardboard research focus <线名> [main|<支线代号>] 切换研发目标
```

图例：`✓` 已完成，`▸` 研发中（每线最多 1 个），`·` 未开始。

**单线详情输出**（以 `/cardboard research 苏坦` 为例）：

```
Cardboard 研发局 · 苏联坦克线

  ✓ 1. T-26 1933 年型        完成
  ✓ 2. BT-7                  完成
  ✓ 3. T-34-76 (1942)        完成
  ✓ 4. T-34-57 (1943)        完成
  ✓ 5. T-34-85               完成
  ▸ 6. T-44        研发中 22% │ 330/1500 RP
  · 7. T-54 (1949)           未开始
  · 8. T-55                  未开始
  · 9. T-72 乌拉尔            未开始
  · 10. T-80B                未开始
  · 11. T-80U                未开始
  · 12. T-90A                未开始

支线：
  · T-35（挂载于节点 3）       未解锁
  · T-28（挂载于节点 2）       未解锁
  · SMK（挂载于节点 4）        未解锁

进度：5/12 主线完成 │ 支线 0/3 │ 累计启动 128 次
```

**输错线名**：

```
[cardboard] 没有这条线。可用：德坦 苏坦 美坦 德飞 苏飞 美飞
[cardboard] No such line. Available: det sot ust dea soa usa
```

---

## 5.12 联动小细节（4 条）

**1. 距上次启动超过 24 小时**

```
Cardboard 研发局 │ 你回来了。研发局等了你 26 小时。
Cardboard Research Bureau │ You're back. The Bureau waited 26 hours.
```
（用 JSON `last_start_time` 计算差值；不足 24h 不打印。）

**2. 连续 7 天启动（全勤）**

```
Cardboard 研发局 │ 本周全勤。后勤部门表示满意，但不发奖金。
Cardboard Research Bureau │ Perfect attendance this week. Logistics is satisfied, but no bonus.
```
（用 `last_start_date` + `daily_streak` 判断；跨天重置 streak，连续 ≥7 天触发。）

**3. 某条线卡同一节点超过 20 次启动**

```
Cardboard 研发局 │ 你在 T-72 乌拉尔 上卡了 20 次了。要不要换个线？
Cardboard Research Bureau │ You've been stuck on T-72 Ural for 20 starts. Maybe try another line?
```
（用该线 `stuck_count`；每次启动若主线 `completed` 未推进则 +1，推进则清零；>20 触发，触发后不清零但只提示一次/阶段。）

**4. 美系线进度 90% 以上时偶发**

```
[cardboard] 美系研发进度：M60 → M1A1
[cardboard] （研发局备注：上一任车长账号已封禁，本车由苏系转岗驾驶员接手）
[cardboard] US tree progress stalled.
[cardboard] (Note: previous US account permanently banned. Driver reassigned from Soviet line.)
```
（美坦或美飞主线进度 ≥90% 时小概率触发，概率实现自定，建议 ≤10%。）

---

# 彩蛋 7：自由发挥（8 条）

| # | 触发条件 | 中文 | 英文 |
|---|---|---|---|
| 1 | 凌晨 02:00–05:00 启动 | `[cardboard]` 凌晨三点开服。研发局表示理解，并递上了一杯咖啡。 | `[cardboard]` Starting the server at 3 AM. The Bureau understands, and hands you a coffee. |
| 2 | `total_starts == 100`，只触发一次 | `[cardboard]` 这是第 100 次启动。Cardboard 已经开始有点包浆了。 | `[cardboard]` This is startup #100. Cardboard is starting to develop a nice patina. |
| 3 | `total_starts == 1000`，只触发一次 | `[cardboard]` 第 1000 次启动。你确定不是在刷启动次数？ | `[cardboard]` Startup #1000. You're not just farming startup counts, are you? |
| 4 | onServerExit 正常关闭时（**仅打印，绝不调用 stopServer() 等生命周期方法**，避免二次保存卡死，见 AGENTS.md 铁律 DO NOT 6） | `[cardboard]` 服务器正在关闭。Cardboard 收拾好东西，关灯，走了。 | `[cardboard]` Server shutting down. Cardboard packs up, turns off the lights, and leaves. |
| 5 | ServerPlayer **首次玩家相关路径**（JVM 无类加载监听 API，实现为首次实例化/首个玩家进入时打印，无法严格监听类加载时机），只打印一次 | `[cardboard]` 正在加载 ServerPlayer 类。是的，玩家也是类。哲学问题，不展开。 | `[cardboard]` Loading ServerPlayer class. Yes, players are classes too. Philosophical question, moving on. |
| 6 | 在线人数从 N 变成 0（最后一个玩家离开） | `[cardboard]` 服务器空了。Cardboard 继续运行，因为这是它的工作。 | `[cardboard]` Server empty. Cardboard keeps running, because that's its job. |
| 7 | 启动日期为 4 月 1 日 | `[cardboard]` 今天是愚人节。Cardboard 决定今天不报错。开玩笑的，该报还得报。 | `[cardboard]` Today is April Fools'. Cardboard decided not to log errors today. Just kidding, it still will. |
| 8 | 连续运行满 24 小时，每满 24 小时重触发（用 `last_24h_milestone` 记录已报次数，启动后由运行计时器按真实 uptime 结算，不依赖启动时刻） | `[cardboard]` 服务器已连续运行 24 小时。Cardboard 有点累了，但没说。 | `[cardboard]` Server has been up for 24 hours straight. Cardboard is a bit tired, but didn't say anything. |

---

# 已砍清单

以下内容**不实现**：

- 彩蛋 3：每小时在线人数梗
- 彩蛋 4：README 自嘲 FAQ
- 彩蛋 6：服务器连续稳定运行满 50 小时
- 彩蛋 5 (h) 第 2 条：研发完成 ASCII 小图
- 彩蛋 7 原第 1 条：玩家首次进服
- 彩蛋 7 原第 7 条：在线人数从 1 变成 2

---

# 修订记录（v2，评审回填）

本版相对初版，基于实现前评审填平了所有 P0/P1/P2 缺口：

**P0（不补会实现打架）**
- 5.3.1 新增「主线/支线分配与切换」机制（主线优先 + 手动 `focus` 切支线；支线独立 `side_rp`）。
- 5.5 示例载具名与分母全部对齐 5.4 名单与 5.3 曲线表（原 `四号H型`/`IS-2`/`T-72B3`/`豹2A6` 及固定 `/800` 全部修正；进度条 20 格规则明确定义）。
- 5.6 新增选取规则 + 默认模板 + 每线各补 1 条专属（共 16 条）。
- 5.8 结构补齐 `last_start_time` / `last_start_date` / `daily_streak` / `last_24h_milestone` / `all_complete_celebrated` / `lines[].side_rp` / `lines[].stuck_count`，并补充容错场景。

**P1（会翻车）**
- 5.9 密码扩为 24 位（每线完成数 2 位 hex，留余量）；示例校验位重算为 `6250`（初版 `62A0` 与算法实算不符，已更正）。
- 彩蛋 2 补充实现策略（Log4j Appender/Filter 兜底 + 彩蛋自身 try 住，绝不抛异常）。
- 5.2 补充「翻倍与直接完成同时命中」的优先级与 RP 结转规则。

**P2（打磨）**
- 通用约定新增「日志前缀三档规则」，消除前缀不一致。
- 彩蛋 7-4 / 7-5 补充实现注记（onServerExit 不调 stopServer；类加载用近似）。
- 彩蛋 1 补充 TPS 真实取值说明（标准 Bukkit 无 getTPS，取不到走随机）。
- 新增「启动日志编排顺序」一节，定义一次启动最多打印行数。

**按用户决策修改**：研发机制=主线优先+手动切支线；彩蛋 2 概率=10–15%；密码=24 位；播报=每线补 1 条（+6 条专属）。

**待用户后续确认/扩展**：`/cardboard research focus` 支线代号具体命名；5.12-4 偶发概率；是否给更多载具补专属播报（当前默认模板兜底其余 74 个）。
