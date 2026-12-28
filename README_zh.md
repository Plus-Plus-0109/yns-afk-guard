[English](README.md) | **简体中文**

![YanoStar's AFK Guard——面向 Minecraft: Java Edition 的客户端挂机保护模组](docs/banner.png)

# YanoStar's AFK Guard

**开源许可：** 本项目采用 [GPL-3.0-or-later](LICENSE) 许可。

<p align="center">
  <a href="https://github.com/Plus-Plus-0109/yns-afk-guard/releases/latest"><img src="https://img.shields.io/github/v/release/Plus-Plus-0109/yns-afk-guard?style=flat-square&amp;label=release" alt="最新版本"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0--or--later-gold?style=flat-square" alt="许可：GPL-3.0-or-later"></a>
  <img src="https://img.shields.io/badge/Minecraft-Java%20Edition-3C8527?style=flat-square" alt="Minecraft: Java Edition">
  <img src="https://img.shields.io/badge/mod%20loader-Fabric-DBB876?style=flat-square" alt="Fabric">
  <img src="https://img.shields.io/badge/environment-client--side-4C8BF5?style=flat-square" alt="纯客户端">
</p>

**锁定输入，限制帧率，安心挂机。**

一个长期维护、支持多个 Minecraft 版本的 Fabric 客户端模组，面向 **Minecraft: Java Edition**。离开前开启保护，它会锁定键盘和鼠标输入、限制渲染帧率，并在检测到已配置的危险时自动暂停游戏或断开连接。每个 Minecraft 版本都在独立分支上维护，拥有自己的构建与发布线。

## 链接

- **网站：** [yanostar.com](https://yanostar.com/projects)
- **爱发电：** [支持作者](https://afdian.com/a/plus-plus-0109)
- **bilibili：** [哔哩哔哩主页](https://space.bilibili.com/1849033938?spm_id_from=333.1007.0.0)

## Minecraft 版本

最新稳定版本分支是当前仓库的默认分支，并承载项目级文档。新的 Minecraft 版本会在各自独立的长期分支上维护，并拥有自己的发行版本。

| Minecraft | 分支 | 状态 | 最新发行 |
| --- | --- | --- | --- |
| 26.4 | — | 规划中 | — |
| 26.3 | `26.3`（默认） | 受支持 | [v1.0.0-26.3](https://github.com/Plus-Plus-0109/yns-afk-guard/releases/tag/v1.0.0-26.3) |

请使用与你游玩的 Minecraft 版本匹配的分支和发行版。发布标签采用 `v<模组版本>-<Minecraft版本>` 格式，因此同一个模组版本可以为多个 Minecraft 版本分别发行。

## 概述

YanoStar's AFK Guard 围绕一个简单的想法设计：当你离开键盘时，游戏应当能自我保护。输入锁定、威胁检测以及每一次暂停或断线决策都在你的客户端本地完成。单人游戏使用原版暂停菜单；多人游戏和局域网世界会直接断开连接，而不是假装游戏能够暂停。所有检测项默认关闭，由你决定启用哪些保护。

### 设计目标

- **安全可预期。** 对配置的危险条件立即作出反应；坠落估算偏保守，宁可提前触发也不延后。
- **行为清晰。** 单人游戏采用原版暂停行为，无法暂停时如实断开连接，并始终保留 ESC 与切换热键。
- **本地运行。** 保护逻辑完全在客户端运行，不采集或上传玩家数据。

## 功能

### 输入与帧率

- **热键开关：** 默认未分配。可在“选项 → 控制 → 按键绑定”或模组配置界面中绑定。按一次开启保护，再按一次关闭。
- **键盘锁定：** 保护开启期间，除切换热键和 ESC 外的所有按键都会被拦截，包括移动、物品栏、聊天和 F3。可在配置中单独关闭。
- **鼠标锁定：** 视角、左/右键和滚轮会被冻结。绑定到鼠标的切换热键仍然可用，鼠标锁定也可以在配置中单独关闭。
- **帧率限制：** 保护开启期间限制渲染帧率。滑块范围为 1–60 FPS，默认 10。

### 威胁检测

每项检测都可以设为 **关**、**仅单人游戏** 或 **开**。所有检测项默认均为 **关**，只需开启你需要的项目。“仅单人游戏”只在未开放局域网的真单人存档中运行；“开”也会在服务器和局域网世界中运行，触发时直接断开连接。

| 检查 | 触发条件 |
| --- | --- |
| 受伤 | 检测到任意掉血，或受伤动画开始 |
| 低血量 | 血量低于设定阈值 |
| 低饱食度 | 饱食度低于设定阈值 |
| 图腾不足 | 主背包、快捷栏和副手中的不死图腾总数低于阈值 |
| 苦力怕 | 存活的苦力怕进入设定距离 |
| 恶魂火焰弹 | 恶魂发射的大火焰弹进入设定距离 |
| 坠落 | 坠落高度达到设定值或自动估算阈值 |

### 保护行为

- **自动解除：** 按 ESC 或切换热键可解除保护。死亡、退出世界或切换维度时也会自动关闭。
- **屏幕状态：** 保护开启期间，HUD 会在可配置位置显示保护状态、血量、饱食度、图腾数量、帧率上限和热键提示；触发后会短暂显示触发原因。
- **不会锁死：** 即使同时开启键盘和鼠标锁定，ESC 与切换热键仍然可用；切换热键在未打开界面时响应。

## 环境与依赖

YanoStar's AFK Guard 是一个**纯客户端 Fabric 模组**。具体依赖与运行时版本取决于 Minecraft 版本，会在对应发行版的说明中列出：

- **必需：** Fabric Loader、Fabric API 和 Cloth Config
- **可选：** Mod Menu，用于从模组列表快捷打开配置界面
- **运行环境：** Minecraft: Java Edition 以及该发行版支持的 Java 版本
- **纯客户端：** 服务器不需要安装

## 安装

1. 在上方的 Minecraft 版本表中找到与你的 Minecraft 版本匹配的发行版。发布标签由模组版本和 Minecraft 版本组成，例如 `v1.0.0-26.3`。
2. 按照该发行版的说明，安装对应版本的 Java、Fabric Loader、Fabric API、Cloth Config，以及可选的 Mod Menu。
3. 从该发行版下载模组 jar，放入 `mods` 文件夹。
4. 启动游戏，根据需要绑定切换热键，并开启需要的保护项。所有检测项默认关闭。

## 单人 / 多人行为

| 环境 | 触发后的行为 |
| --- | --- |
| 单人游戏（未开放局域网） | 释放输入并打开原版 ESC 菜单，游戏会像正常按下 ESC 一样暂停 |
| 多人游戏或已开放局域网的单人世界 | 立即断开连接，并显示触发原因 |

## 配置

- **配置文件：** `.minecraft/config/ynsafkguard.json`
- **图形界面：** 安装 Mod Menu 后，在模组列表中点击 YanoStar's AFK Guard 的齿轮图标；也可以直接编辑 JSON。
- **界面布局：** 配置界面顶部显示适用版本与使用说明，设置按“通用 / 状态检测 / 实体威胁 / 坠落检测”分组。
- **枚举选择器：** 左键选择下一项，右键选择上一项。
- **应用 / 取消 / 确定：** 点击“应用”或“确定”后立即保存，即使保护正在运行也无需重启或重新开启；点击“取消”会放弃未保存的修改，并恢复打开界面前的热键绑定。

| 设置 | 可选值 | 默认值 |
| --- | --- | --- |
| 检测模式（每项检测） | 关 / 仅单人游戏 / 开 | 关 |
| 血量阈值 | 1–20 点 | 6（3 颗心） |
| 饱食度阈值 | 0–20 点 | 6（3 个鸡腿） |
| 图腾阈值 | 0–64 | 1 |
| 苦力怕距离 | 1–32 格 | 8 |
| 火焰弹距离 | 1–48 格 | 16 |
| 自动坠落高度 | 开 / 关 | 开 |
| 自动触发比例 | 1–100% | 80% |
| 手动坠落高度 | 4–128 格 | 24 |
| 帧率上限 | 1–60 | 10 |
| 锁定键盘 | 开 / 关 | 开 |
| 锁定鼠标 | 开 / 关 | 开 |
| 显示 HUD | 开 / 关 | 开 |
| HUD 位置 | 左上 / 右上 / 左下 / 右下 / 居中偏下 / 居中偏上 | 居中偏下 |

- 图腾阈值设为 0 时，不会按图腾数量触发。自动模式下，手动坠落高度不生效。
- 坠落自动计算会根据当前血量和护甲估算阈值，不考虑保护与摔落保护附魔，因此倾向于提前触发而不是延后触发。

## 许可

YanoStar's AFK Guard 是自由且开源的软件，采用 [GPL-3.0-or-later](LICENSE) 许可。你可以在该许可条款下使用、研究、分享和修改本项目。完整条款见 [LICENSE](LICENSE)。
