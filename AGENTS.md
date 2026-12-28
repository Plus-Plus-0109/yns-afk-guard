# AGENTS.md（ynsafkguard / Minecraft 版本分支）

本目录是 YanoStar's AFK Guard 的 **Minecraft 版本长期分支**，也是当前仓库的默认分支（最新稳定版本分支 `26.3`）。仓库不再保留 `main`：最新稳定的版本分支负责仓库入口文档（`README.md`、`README_zh.md`、`AGENTS.md`）与该版本的完整工程，其他 Minecraft 版本各自维护长期版本分支。当前分支的具体版本、依赖和构建目标以本分支的 `README.md`、`README_zh.md`、`gradle.properties` 和 `src/main/resources/fabric.mod.json` 为准；下面的具体事实核对于 2026-12-28（CST，UTC+8）的 26.3 基线，切换到其他版本分支或开始移植时必须逐项重新核对，不能直接沿用。

开始前先阅读本分支的英文入口 [README.md](README.md)、中文版本 [README_zh.md](README_zh.md)，以及 `build.gradle`、`gradle.properties`、`src/main/resources/fabric.mod.json`。版本号和功能会演进，发生冲突时以本分支源码、构建配置和实际运行结果为准。

## 项目定位

- 当前 26.3 基线是面向 Minecraft: Java Edition 26.3 的**纯客户端** Fabric 模组，Java 25，使用 Gradle Wrapper 9.8.2、Fabric Loom 1.19.4、Fabric Loader 0.20.1。`26.4` 分支目前只是从该基线派生的开发起点，移植完成前不是 26.4 兼容版本。
- 挂机保护开启后锁定键鼠并把帧率限制到配置值；受伤、低血量、低饱食度、图腾不足、苦力怕靠近、恶魂火焰弹靠近或坠落风险达到条件时，单人游戏打开 ESC 暂停菜单，多人游戏主动断开连接。
- 服务器不需要安装本模组；当前没有服务端入口、网络包或服务端业务代码。不要擅自增加服务端依赖，也不要把客户端类移到 `main` 源集。
- 许可为 GPL-3.0-or-later；`LICENSE` 会被打进模组 jar，不要移除或更换许可。

## 项目地图

| 路径 | 用途 |
|---|---|
| `src/client/java/com/yanostar/ynsafkguard/YnsAfkGuardClient.java` | 客户端入口：加载配置，注册默认未绑定的切换热键，注册客户端 tick 回调与 HUD |
| `src/client/java/com/yanostar/ynsafkguard/GuardManager.java` | 保护状态机：开关、逐 tick 检测、触发原因、暂停或断线、图腾/威胁/坠落判定 |
| `src/client/java/com/yanostar/ynsafkguard/config/GuardConfig.java` | 可序列化配置字段及默认值 |
| `src/client/java/com/yanostar/ynsafkguard/config/ConfigManager.java` | 读写 `ynsafkguard.json`、数值钳制、枚举字符串与旧布尔配置兼容 |
| `src/client/java/com/yanostar/ynsafkguard/config/GuardConfigScreen.java` | Cloth Config 配置界面：顶部版本与说明、四个配置分组及保存回调 |
| `src/client/java/com/yanostar/ynsafkguard/config/GuardConfigButtons.java` | 替换 Cloth 底部按钮为“应用 / 取消 / 确定” |
| `src/client/java/com/yanostar/ynsafkguard/config/ActivationMode.java` | 单项检测的 OFF / SINGLEPLAYER / ALWAYS 策略及配置 ID |
| `src/client/java/com/yanostar/ynsafkguard/config/HudPosition.java` | HUD 的六个位置及配置 ID |
| `src/client/java/com/yanostar/ynsafkguard/hud/GuardHud.java` | Fabric HUD 元素：状态、数值、提示或触发原因 |
| `src/client/java/com/yanostar/ynsafkguard/integration/YnsAfkGuardModMenu.java` | Mod Menu 可选集成，仅负责提供配置界面工厂 |
| `src/client/java/com/yanostar/ynsafkguard/mixin/` | 键鼠锁定、帧率上限、Cloth 右键上一项及两个访问器 Mixin |
| `src/client/resources/ynsafkguard.client.mixins.json` | 客户端 Mixin 注册表 |
| `src/main/resources/fabric.mod.json` | 模组 ID、入口、Mixin、环境、依赖与推荐依赖 |
| `src/main/resources/assets/ynsafkguard/lang/` | `zh_cn.json` 与 `en_us.json` 全部界面文本 |
| `docs/banner.png` | 仓库 README 顶部的公共横幅（只在最新版本分支修改） |
| `build.gradle`、`gradle.properties`、`settings.gradle`、`gradle/wrapper/` | 构建、版本、镜像与 Wrapper 配置 |
| `libs/` | 随项目提供的本地依赖：Fabric API 聚合 jar（提供 `fabric-api` ID 与内嵌模块）及编译用模块 jar、Cloth Config、Mod Menu、基础库替代包 |
| `.gradle/`、`build/`、`run/`、`out/`、`.idea/`、`.agent-tmp/` | 已忽略的生成物、本地环境或 Agent 临时文件；`libs/` 不是临时目录，不能清理 |

## 常用命令与验证

在项目根目录的 PowerShell 中执行：

```powershell
.\gradlew.bat build       # 编译、处理资源并打包，不验证游戏内行为
.\gradlew.bat runClient   # 启动开发客户端进行人工验证
```

- 必须使用 JDK 25；优先使用项目自带 Wrapper，不要依赖全局 Gradle。
- 当前没有 `src/test`、测试依赖或 lint/format 插件，`build` 没有可依赖的自动化测试套件。不要声称“测试通过”；如未来新增测试，运行对应测试任务并同时保留构建验证。
- 纯文档改动无需为形式运行构建，但要检查链接、事实描述及最终 diff。代码改动后运行 `.\gradlew.bat build`。
- 涉及 Mixin、键鼠拦截、帧率、HUD、配置界面、暂停/断线或世界切换的改动，编译成功不足以证明可用。条件允许时运行 `runClient` 实际验证相关场景；无法运行时必须明确说明“未进行游戏内验证”，不要凭代码推断“已通过测试”。
- `runClient` 通过 Fabric Loader 读取 `fabric.mod.json` 的 `fabric-api` 硬依赖；`libs/fabric-api/` 中以 `fabric-api-` 开头的聚合 jar（内含各模块）是开发运行所必需的，不要把它当成重复模块删除。其余模块 jar 供编译类路径使用。
- 验证结束后只关闭自己启动的开发客户端及相关进程，别留下会占用文件或端口的进程；不要停止不属于本次任务的进程。
- 首次构建需要联网下载 Minecraft 库。腾讯 Gradle 镜像、BMCLAPI、`libs/` 本地依赖以及 `build.gradle` 对 `fastutil`、`azure-json` 的排除都是为了适应当前网络环境，不要无故切回官方源、删除本地 jar 或改动 Wrapper/排除项。
- 若依赖镜像重定向后出现证书链不受 JDK 信任（如 `certificate_unknown` / `PKIX path`），可仅在当前命令环境设置 `JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT` 后重试，让 Gradle 使用 Windows 系统证书库；不要把本机证书路径或该临时设置写入项目配置。

## 架构与必须保持的行为

### 状态机与触发

- `YnsAfkGuardClient` 只做初始化：`ConfigManager.load()`、注册 `key.ynsafkguard.toggle`（默认未分配，MISC 分类）、挂接 `GuardManager::onClientTick` 和 `ynsafkguard:guard_status` HUD。保持热键默认未绑定，避免与玩家现有按键冲突。
- `GuardManager.activate()` 仅在当前未激活、存在玩家和世界、没有打开界面、游戏未暂停时生效；开启时记录 `activeLevel`、初始血量与受伤计时。每个客户端 tick 发现玩家不存在、世界不存在、世界对象变化（含切换维度/世界）或玩家死亡时，必须调用重置路径退出保护。新增状态时同步清理 `reset()`，避免跨世界泄漏。
- 检测顺序为：受伤 → 低血量 → 低饱食度 → 图腾不足 → 苦力怕 → 恶魂火焰弹 → 坠落；命中一个立即触发并返回。调整顺序或阈值语义时同时检查触发原因、HUD 与断线提示；README 改动只在最新版本分支进行。
- `ActivationMode` 语义不能随意改变：`OFF` 不检测；`ALWAYS` 在所有世界检测，多人触发时断线；`SINGLEPLAYER` 仅在真正可暂停的单人存档检测。真正单人必须同时满足 `hasSingleplayerServer()`、单人服务端非空且 `!server.isPublished()`；**已开放局域网的单人世界按多人处理**，触发后应断线而不是打开暂停菜单。
- 触发时先重置激活状态和键位，再记录原因与时间戳，发送系统消息；单人打开 `PauseScreen(true)`，否则在存在连接时打开带原因的 `DisconnectedScreen`。触发后原因保留约 6 秒（`TRIGGER_HUD_MILLIS`）供 HUD 展示，即使保护已经停止。
- 受伤检测同时识别“受伤动画开始”（`hurtTime > 0 && lastHurtTime == 0`）和相对上一 tick 的取整血量下降；低血量、低饱食度和图腾不足使用严格小于阈值的判定，血量按 `Math.round` 取整。图腾数量遍历玩家完整物品栏容器（覆盖主背包、快捷栏和副手）；阈值为 0 时 `count < 0` 不成立，表示不触发。
- 苦力怕和火焰弹只统计存活且未移除的对应实体，先用膨胀 AABB 粗筛，再用 `distanceToSqr` 做欧氏距离判定。火焰弹使用 `LargeFireball` 类型判定；现有注释说明客户端 owner 不可靠，不要未经核实改成 owner 过滤。
- 坠落在观战、飞行能力、落地、水中、岩浆中、可攀爬、鞘翅滑翔或骑乘时不算风险，且 `fallDistance` 小于 1 不触发。自动模式阈值 = 自动估算致死高度 × `fallTriggerPercent / 100`，手动阈值不生效；估算基于当前血量 + 吸收伤害、护甲减伤上限 80% 并额外留 1 格余量，刻意忽略保护/摔落保护附魔以偏早触发。不要无声改变这种保守性。

### 键鼠与帧率

- 保护期间键盘锁定会拦截除切换热键和 ESC 外的输入；ESC 必须解除保护并继续交给原版打开暂停菜单。鼠标按钮热键、移动、滚轮和累积视角移动的拦截也必须在热键判断之后执行，确保绑定了鼠标热键时仍能退出。**不要制造把玩家困在保护状态里的路径。**
- 键盘/鼠标热键目前只在没有打开界面且按键按下（action 1）时切换，并取消原事件以免同时触发移动、攻击或使用物品。修改 `KeyboardHandlerMixin`、`MouseHandlerMixin` 时保留这两个前置分支。
- 激活/解除/重置时若开启键盘锁定，会调用 `KeyMapping.releaseAll()` 释放残留按键；不要删除，否则可能留下持续移动状态。
- 帧率上限在 `FramerateLimitTrackerMixin` 中覆盖 `getFramerateLimit`，保护开启时直接返回配置的 FPS，而不是只改原版限帧器；因为玩家选择“无限制”时原版循环会跳过限帧器。保持“在 tracker 层覆盖”的实现，否则该配置在无限制模式下失效。

### Mixin、配置与界面

- 本项目使用客户端 Mixin，配置为 `required: true`、`compatibilityLevel: JAVA_25`、`defaultRequire: 1`。新增或删除 Mixin 必须同步更新 `ynsafkguard.client.mixins.json`；注入/访问器方法统一使用 `ynsafkguard$` 前缀。注入目标来自 Minecraft 26.3 与 Cloth Config 内部实现，升级版本后必须重新验证。
- Cloth Config 是必需依赖，Mod Menu 是可选推荐依赖。`YnsAfkGuardModMenu` 只能通过 Mod Menu 入口加载，不要把 Mod Menu 类型引入核心初始化或配置逻辑，否则未安装 Mod Menu 时可能直接崩溃。
- 配置位于 `.minecraft/config/ynsafkguard.json`；开发客户端通常位于 `run/config/ynsafkguard.json`。JSON 字段沿用 `GuardConfig` 的字段名，模式 ID 为 `off` / `singleplayer` / `always`，HUD 位置 ID 见 `HudPosition`。保留旧布尔模式配置的兼容读取，不要无故改名或改枚举 ID，以免破坏玩家已有配置。
- `ConfigManager.get()` 返回同一个可变配置对象，Cloth 条目通过保存回调写入它；读取配置时统一走 `ConfigManager.get()`，不要复制出第二份状态。`GuardManager` 和 `GuardHud` 当前每次调用都会读取最新对象，因此点击“应用”或“确定”保存后修改立即生效（保护开启期间也无需重开）；“取消”不保存并返回父界面。
- 所有检测默认关闭。当前默认值/范围：血量阈值 6（1–20）、饱食度阈值 6（0–20）、图腾阈值 1（0–64）、苦力怕距离 8（1–32）、火焰弹距离 16（1–48）、坠落手动高度 24（4–128）、自动触发比例 80%（1–100%）、自动高度开启、FPS 10（1–60）；键盘/鼠标锁定与 HUD 默认开启，HUD 默认居中偏下。修改默认值或范围时，必须同时核对 `GuardConfig`、`ConfigManager.clamp()`、`GuardConfigScreen` 的控件默认值和逻辑以及本分支语言文件；README 只在最新版本分支同步修改。
- 配置界面底部为“应用”（保存并停留）、“取消”（不保存并返回父界面，同时恢复打开界面前的热键绑定）、“确定”（保存并返回父界面）。`ConfigScreenRightClickMixin` 与两个访问器负责 Cloth 枚举/选择器的右键上一项和添加按钮；Cloth 内部字段或 widget 结构变化时优先修复访问器，不要把反射散落到业务代码。
- 配置界面顶部通过 `startTextDescription` 展示适用版本、通用说明和三态模式说明，各分组内保留默认关闭/即时生效提示与坠落免疫说明。改动配置项说明时保持这些文本与 `GuardManager` 的真实行为一致。
- HUD 由 Fabric HUD 注册表末尾添加；仅当 HUD 开启且保护激活，或触发后 6 秒内显示，并需要有效玩家。面板包含标题、血量/饱食度/图腾/FPS 与热键提示或触发原因，六个位置都需限制在屏幕内并避开底部快捷栏。颜色是 `GuardHud` 内的 ARGB 常量，新增显示内容继续使用真实客户端数据与翻译组件。

## 配置、界面与新增功能清单

- 所有面向玩家的文本使用 `Component.translatable(...)`；每个新 key 同时加入 `zh_cn.json` 和 `en_us.json`，保持 `%s` 等占位符一致，并沿用 `ynsafkguard.` 前缀（热键 key 为 `key.ynsafkguard.toggle`）。触发原因 key 同时用于系统消息与 HUD，不能只改一处。
- 新增一项检测时至少完成：`GuardConfig` 字段/默认值 → `ConfigManager` 钳制与保存 → `GuardConfigScreen` 控件、默认值、工具提示、保存消费回调 → `GuardManager` 模式判断、检测函数、触发 key 与顺序 → 中英文本；若当前就是最新版本分支，再更新两份 README 的功能/范围/行为说明，旧版本分支不得修改 README。需要展示时再扩展 HUD。
- 界面分组保持“通用 / 状态检测 / 实体威胁 / 坠落检测”的现有结构；新增字段应归入最接近的一组，不要无故重排现有配置项。
- Java 沿用 4 空格、显式 import、K&R 花括号和现有 `final` 工具类 + 私有构造器风格；Gradle 与 JSON 沿用制表符。代码注释/Javadoc 目前以英文为主；`README.md` 是英文入口，`README_zh.md` 是简体中文版本，`AGENTS.md` 使用中文。项目没有统一格式化器或 linter，不要引入无关的大规模格式化。
- 保持 `fabric.mod.json` 中 `environment: "client"`、客户端入口和 Mixin 声明；`${version}` 由 `processResources` 从 `gradle.properties` 展开，不要把版本写死回 JSON。
- 模组版本、Minecraft/Loader/Loom、Cloth Config、Mod Menu 或 Java 版本变化时，同步检查 `gradle.properties`、`build.gradle`、`fabric.mod.json`、`gradle/wrapper/gradle-wrapper.properties`、`libs/` 实际 jar 及 `ynsafkguard.client.mixins.json`。README 与 AGENTS 的同步只在最新版本分支进行，旧版本分支不要单独改动这些文档。本地依赖只参与编译/开发运行，不随发布 jar 打包，玩家仍需自行安装 Fabric API、Cloth Config 和可选的 Mod Menu。

## 多版本分支与 Git 工作流

- 仓库不保留长期 `main` 分支：默认分支由最新稳定的 Minecraft 版本长期分支担任（当前为 `26.3`），其他 Minecraft 版本各自使用长期版本分支（如未来的 `26.4`）。默认分支同时保存仓库入口文档与该版本的完整 Gradle 工程；当更新的版本稳定并切换默认分支时，迁移仓库入口文档并同步本规则与保护设置。
- 本分支只处理自己的 Minecraft 版本。日常开发从目标版本分支创建短期工作分支（建议 `feat/<mc版本>-<主题>`、`fix/<mc版本>-<主题>`、`docs/<mc版本>-<主题>`），完成后向对应版本分支提 PR；不要向已删除的 `main` 提 PR。默认分支上的仓库级文档修改同样走短期分支和 PR。
- 不要将不同版本分支整体互相 merge 或 rebase；共享修复使用 `cherry-pick` 只移植目标提交，并在目标版本重新核对依赖、游戏映射、Mixin 目标、语言文件与默认值。其他版本分支上的 README/AGENTS 历史副本不能覆盖最新版本分支的文档与规则；具体代码、资源和构建事实则以当前工作分支的源码与配置为准。
- 各长期分支由 GitHub 分支保护约束：要求 PR、禁止直接推送、强制推送和删除，管理员不例外。除非用户在当前任务中明确要求推送或等效远程操作，否则不要推送；`git push --force`、删除远程分支或标签、创建或修改 Release 都必须获得当次明确授权。
- 一个独立改动对应一个本地 commit，完成验证后及时提交，不把无关修改混入同一提交。发布标签以模组版本为主、附加 Minecraft 版本，统一使用 `v<模组版本>-<Minecraft版本>`（例如 `v1.0.0-26.3`、`v1.0.1-26.3`）。同一个模组版本可以为多个 Minecraft 版本分别发行，各自使用不同标签。Release 标题使用 `<模组名> <模组版本> for Minecraft <Minecraft版本>` 的形式；正文与资产必须明确对应 Minecraft 版本。已发布的标签与 Release 不再移动或复用。
- Agent 工作产生的脚本、日志、截图、下载和中间产物不属于交付物。优先放系统临时目录；若需放在工作区，统一放已忽略的根目录 `.agent-tmp/`。不得把这些文件写入 `src/`、`libs/` 或根目录其他位置，不得提交，任务结束清理自己产生的部分；需要保留的源码、配置、文档或交付物不得放进临时目录。
- `.gradle/`、`build/`、`run/`、`out/`、`.idea/` 等已忽略，不要强制加入版本控制。不要读取或记录凭据、令牌、密钥或与本项目无关的个人配置。

## README 与 AGENTS 维护规则

- `README.md`、`README_zh.md`、`AGENTS.md` 只在**当前最新版本分支**（当前为默认分支 `26.3`）修改。其他版本分支（如 `26.4`）不得独立修改、补写或“顺手同步”这三个文件。
- 旧版本分支中的 README/AGENTS 只是派生时的历史快照。发生差异时，以最新版本分支内的 `README.md`、`README_zh.md`、`AGENTS.md` 为准；开始旧版本开发或修复前，先核对最新版本分支内的文档和规则。旧版本分支的源码、资源和构建事实仍以该分支自己的文件为准。
- 只有某个新版本分支准备好成为最新版本并切换默认分支时，才在该分支上统一更新 README、AGENTS、版本导航与发布说明，再完成默认分支切换。
- 最新版本分支上的 README/AGENTS 修改仍需通过短期分支与 PR，并保持中英文 README 同步。

## 协作与完成检查

- 面对目标或范围存在实质歧义的新需求，先向用户提问，每次只问一个最关键的问题，直到有足够把握理解真实目标再动手；需求已经明确时不要反复确认或擅自扩大范围。
- 不要伪造游戏内验证、测试结果或缺失的功能。未接入的能力明确说明未实现；当前客户端只使用本地游戏数据，不采集或上传玩家数据。
- 只有最新版本分支可以修改 `README.md`、`README_zh.md`、`AGENTS.md`；修改时保持英文和中文 README、仓库规则同步。旧版本分支只更新本分支的源码、资源、构建配置和版本说明。
- 交付前确认：代码改动已实际通过 `.\gradlew.bat build`；游戏内相关路径已实测或明确标注未验证；本分支配置与语言文件同步；若当前是最新版本分支，两份 README 与 AGENTS 已同步；`git status` 只含预期的源码/文档改动，没有临时产物、`build/`、`run/`、日志或敏感文件；本次启动的客户端进程已关闭；未越权推送、强推、删分支或发布。
