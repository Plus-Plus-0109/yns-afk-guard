**English** | [简体中文](README_zh.md)

![YanoStar's AFK Guard — client-side AFK protection for Minecraft: Java Edition](docs/banner.png)

# YanoStar's AFK Guard

**License:** This project is licensed under [GPL-3.0-or-later](LICENSE).

<p align="center">
  <a href="https://github.com/Plus-Plus-0109/yns-afk-guard/releases/latest"><img src="https://img.shields.io/github/v/release/Plus-Plus-0109/yns-afk-guard?style=flat-square&amp;label=release" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0--or--later-gold?style=flat-square" alt="License: GPL-3.0-or-later"></a>
  <img src="https://img.shields.io/badge/Minecraft-Java%20Edition-3C8527?style=flat-square" alt="Minecraft: Java Edition">
  <img src="https://img.shields.io/badge/mod%20loader-Fabric-DBB876?style=flat-square" alt="Fabric">
  <img src="https://img.shields.io/badge/environment-client--side-4C8BF5?style=flat-square" alt="Client-side">
</p>

**Lock input. Cap FPS. Stay protected while AFK.**

A long-term, multi-version Fabric client mod for **Minecraft: Java Edition**. Enable the guard before stepping away and it locks keyboard and mouse input, caps the framerate, and automatically pauses the game or disconnects you when a configured danger is detected. Each Minecraft version is maintained on its own branch with its own build and release line.

## Links

- **Website:** [yanostar.com](https://yanostar.com/projects)
- **Afdian:** [Support the author](https://afdian.com/a/plus-plus-0109)
- **bilibili:** [Bilibili profile](https://space.bilibili.com/1849033938?spm_id_from=333.1007.0.0)

## Minecraft Versions

The latest stable version branch is this repository's default branch and carries the project-level documentation. New Minecraft versions are maintained on separate long-lived branches with their own releases.

| Minecraft | Branch | Status | Latest release |
| --- | --- | --- | --- |
| 26.4 | — | Planned | — |
| 26.3 | `26.3` (default) | Supported | [v1.0.0-26.3](https://github.com/Plus-Plus-0109/yns-afk-guard/releases/tag/v1.0.0-26.3) |

Use the branch and release that match the Minecraft version you play. Release tags use the format `v<mod-version>-<minecraft-version>`, so the same mod version can ship for multiple Minecraft versions.

## Overview

YanoStar's AFK Guard is built around a simple idea: when you step away from the keyboard, the game should protect itself. Input locking, threat checks, and every pause or disconnect decision run locally on your client. Singleplayer uses the vanilla pause menu; multiplayer and LAN worlds disconnect instead of pretending the game can pause. Every detection check starts disabled, so you decide exactly what guards you.

### Design goals

- **Predictable safety.** Respond to configured danger conditions immediately, with conservative fall estimation that triggers early rather than late.
- **Clear behavior.** Use vanilla pause semantics in singleplayer, disconnect honestly when pausing is impossible, and always keep ESC and the toggle hotkey available.
- **Local by design.** Protection logic runs entirely on the client; the mod does not collect or upload player data.

## Features

### Input and FPS

- **Toggle hotkey:** Unbound by default. Bind it in Options → Controls → Key Binds or in the mod configuration screen. Press once to enable the guard and again to disable it.
- **Keyboard lock:** While the guard is active, every key except the toggle hotkey and ESC is intercepted, including movement, inventory, chat, and F3. It can be disabled separately in the configuration.
- **Mouse lock:** Camera movement, left/right clicks, and the scroll wheel are frozen. A mouse-bound toggle hotkey still works, and mouse locking can be disabled separately.
- **Framerate limit:** Caps the rendering framerate while the guard is active. The slider covers 1–60 FPS; the default is 10.

### Threat checks

Every check can be set to **Off**, **Singleplayer only**, or **Always**. All checks default to **Off**; enable only the ones you want. Singleplayer only runs in a true singleplayer world with LAN closed. Always also runs on servers and LAN worlds, where a trigger disconnects.

| Check | Triggers when |
| --- | --- |
| Damage | Any health loss or the start of the hurt animation is detected |
| Low health | Health falls below the configured threshold |
| Low hunger | Hunger falls below the configured threshold |
| Low totems | Fewer Totems of Undying than the threshold are found across the main inventory, hotbar, and off hand |
| Creeper | A living creeper is within the configured distance |
| Ghast fireball | A large fireball from a ghast is within the configured distance |
| Fall | Fall distance reaches the configured or automatically estimated threshold |

### Guard behavior

- **Automatic release:** Press ESC or the toggle hotkey to release the guard. It also turns off automatically on death, when leaving a world, and when changing dimensions.
- **On-screen status:** While the guard is active, a HUD element in a configurable position shows the guard state, health, hunger, totem count, FPS cap, and hotkey hint. After a trigger, it briefly shows the reason.
- **No lock trap:** ESC and the toggle hotkey remain usable even with keyboard and mouse locking enabled; the toggle hotkey is handled while no screen is open.

## Requirements

YanoStar's AFK Guard is a **client-side Fabric mod**. Exact dependency and runtime versions depend on the Minecraft version and are listed in the notes of the matching release:

- **Required:** Fabric Loader, Fabric API, and Cloth Config
- **Optional:** Mod Menu, which provides a shortcut for opening the configuration screen from the mod list
- **Runtime:** Minecraft: Java Edition and a Java version supported by that release
- **Client side only:** servers do not need to install the mod

## Installation

1. Find the release that matches your Minecraft version in the Minecraft Versions table above. Release tags combine the mod version with the Minecraft version, for example `v1.0.0-26.3`.
2. Install the Java, Fabric Loader, Fabric API, Cloth Config, and optional Mod Menu versions listed in that release's notes.
3. Download the mod jar from that release and place it in your `mods` folder.
4. Launch the game, bind the toggle hotkey if desired, and enable the checks you want. All detection checks are off by default.

## Singleplayer vs. Multiplayer

| Environment | What happens on a trigger |
| --- | --- |
| Singleplayer (LAN closed) | Input is released and the vanilla ESC menu opens; the game pauses just like pressing ESC normally does |
| Multiplayer or LAN-opened singleplayer | The mod disconnects immediately and displays the trigger reason |

## Configuration

- **Configuration file:** `.minecraft/config/ynsafkguard.json`
- **In-game GUI:** With Mod Menu installed, click the gear icon for YanoStar's AFK Guard in the mod list. You can also edit the JSON directly.
- **Screen layout:** The top of the configuration screen shows the target version and usage notes. Settings are grouped under General, Status checks, Entity threats, and Fall detection.
- **Enum selectors:** Left-click selects the next value and right-click selects the previous value.
- **Apply / Cancel / OK:** Clicking Apply or OK saves changes immediately, even while the guard is active; no restart or re-enable is needed. Cancel discards unsaved changes and restores the hotkey binding from before the screen was opened.

| Setting | Values | Default |
| --- | --- | --- |
| Detection mode (each check) | Off / Singleplayer only / Always | Off |
| Health threshold | 1–20 points | 6 (3 hearts) |
| Hunger threshold | 0–20 points | 6 (3 drumsticks) |
| Totem threshold | 0–64 | 1 |
| Creeper distance | 1–32 blocks | 8 |
| Fireball distance | 1–48 blocks | 16 |
| Auto fall height | On / Off | On |
| Auto trigger ratio | 1–100% | 80% |
| Manual fall height | 4–128 blocks | 24 |
| FPS cap | 1–60 | 10 |
| Lock keyboard | On / Off | On |
| Lock mouse | On / Off | On |
| Show HUD | On / Off | On |
| HUD position | Top left / Top right / Bottom left / Bottom right / Center lower / Center upper | Center lower |

- Setting the totem threshold to 0 disables totem-count triggering. In auto mode, the manual fall height has no effect.
- Fall auto-calculation estimates the threshold from current health and armor. It ignores Protection and Feather Falling enchantments, so it tends to trigger early rather than late.

## License

YanoStar's AFK Guard is free and open-source software licensed under [GPL-3.0-or-later](LICENSE). You may use, study, share, and modify it under the terms of the license. See [LICENSE](LICENSE) for the full text.
