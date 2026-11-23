<div align="center">

<img src="Assets/icon.png" alt="Shhh Player Health Indicators Icon" width="128" height="128" />

# Shhh Player Health Indicators

**A modern, customizable client-side Fabric mod that displays overhead player health indicators with Golden Apple absorption support, multiple visual presets, and public server compatibility.**

[![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=flat-square)](LICENSE)
[![GitHub](https://img.shields.io/badge/GitHub-Repository-181717?style=flat-square&logo=github)](https://github.com/rafayshhh/shhh-player-health-indicators)
[![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-green?style=flat-square)](https://fabricmc.net)
[![Modloader: Fabric](https://img.shields.io/badge/Modloader-Fabric-dbb884?style=flat-square)](https://fabricmc.net)

<br/>

*Track opponent and teammate health cleanly with vanilla-style hearts, absorption shields, and zero HUD clutter.*

</div>

---

## 📌 Supported Versions

| Minecraft Version | Mod Loader | Java Version | Directory | Status |
| :--- | :--- | :--- | :--- | :--- |
| **26.3** | Fabric Loader | Java 25+ | [`26.3`](26.3) | Ready for Release |

---

## ✨ Features

- **Multiple Visual Presets**:
  - **Classic Hearts** *(Default)*: Full red hearts (`❤`), dark gray empty heart containers, and golden absorption hearts matching standard vanilla HUD styling.
  - **Compact**: Clean heart icon with numeric health ratio (e.g. `❤ 20/20`) and absorption tag (`+4.0 💛`).
  - **Health Bar**: Sleek HUD-style segmented health bar (`[████████░░] 16.0`).
  - **Minimal Numeric**: Ultra-clean text (`20.0 HP`) with dynamic color grading.
- **Golden Apple & Enchanted Golden Apple Support**:
  - Accurately tracks absorption status effect health via `LivingEntity.getAbsorptionAmount()`.
  - Displays 2 golden hearts for a standard Golden Apple (+4.0 HP).
  - Displays 8 golden hearts for an Enchanted Golden Apple (+16.0 HP).
- **Public & Private Server Compatibility**:
  - Works on singleplayer worlds, LAN, private SMPs, and public competitive servers (Bedwars, Duels, UHC).
  - Built-in automatic fallback to scoreboard objectives (`DisplaySlot.BELOW_NAME` / `DisplaySlot.LIST`) for servers that mask or delay raw entity metadata.
- **Flexible Positioning**:
  - **Above Name Tag** *(Default)*: Cleanly stacked above the player's nametag.
  - **Below Name Tag**: Positioned between the player's head and their nametag.
- **In-Game Settings Screen**:
  - Native UI built with vanilla Minecraft layout components (matching the design of **Shhh Brightness Toggle**).
  - Fully compatible with **ModMenu**.
- **Stealth Friendly**:
  - Automatically hides indicators when players are sneaking (can be toggled in settings).
- **Client-Side Only**:
  - Runs 100% locally on your client. No server installation required.

---

## ⌨️ Default Controls

Keybindings can be rebound in **Options → Controls → Key Binds → Shhh Player Health Indicators**:

| Action | Default Key | Category | What it does |
| :--- | :---: | :--- | :--- |
| **Toggle Health Indicators** | <kbd>F12</kbd> | Shhh Player Health Indicators | Quickly turns health indicators ON or OFF |
| **Open Settings Screen** | <kbd>0</kbd> | Shhh Player Health Indicators | Opens the in-game configuration menu |

---

## ⚙️ In-Game Configuration

Access the configuration menu by pressing **`0`** in-game or via **Mod Menu**:

- **Health Indicators**: Master ON / OFF toggle.
- **Preset**: Cycle between `Classic Hearts`, `Compact`, `Health Bar`, and `Minimal Numeric`.
- **Position**: Toggle between `Above Name Tag` and `Below Name Tag`.
- **Golden Apple Absorption**: Toggle absorption / golden hearts visibility.
- **Hide When Sneaking**: Hide indicators for sneaking players to preserve stealth.
- **Max Distance**: Slider from 8m to 64m (default: 32m).
- **Show Self (Third Person)**: View your own indicator in F5 camera mode.
- **Dynamic Color Grading**: Color shifts from Green (`>60%`) to Yellow (`>35%`), Orange (`>15%`), and Red (`<15%`).
- **Public Server Fallback**: Enables automatic scoreboard objective reading when playing on competitive servers.

Settings are saved to `.minecraft/config/shhh-player-health-indicators.json` with automatic corruption recovery.

---

## 📂 Repository Structure

```text
Shhh Player Health Indicators/
├── 26.3/                     # Minecraft 26.3 Fabric mod project (Java 25)
│   ├── src/                  # Client source code, mixins, and resources
│   └── build.gradle          # Fabric Loom build script
├── Assets/                   # Logos, icons, and graphic assets
├── Documentation/            # Modrinth & CurseForge metadata, architecture, changelogs
├── .gitignore
├── LICENSE
└── README.md
```

---

## 👤 Author and Credits

- **Created by**: **RafayShhh**
  - GitHub: [@rafayshhh](https://github.com/rafayshhh)
  - Repository: [shhh-player-health-indicators](https://github.com/rafayshhh/shhh-player-health-indicators)

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).  
*Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.*
