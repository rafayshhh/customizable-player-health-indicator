<div align="center">

<img src="Assets/icon.png" alt="Customizable Player Health Indicator Icon" width="128" height="128" />

# Customizable Player Health Indicator

**A modern, client-side Fabric mod for Minecraft 26.3 featuring authentic pixel-art heart textures, full Lifesteal SMP support, Golden Apple absorption, 5 visual presets, client commands, and an in-game settings menu.**

[![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=flat-square)](LICENSE)
[![GitHub](https://img.shields.io/badge/GitHub-Repository-181717?style=flat-square&logo=github)](https://github.com/rafayshhh/customizable-player-health-indicator)
[![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-green?style=flat-square)](https://fabricmc.net)
[![Modloader: Fabric](https://img.shields.io/badge/Modloader-Fabric-dbb884?style=flat-square)](https://fabricmc.net)

<br/>

*Track opponent and teammate health cleanly with authentic vanilla heart textures, absorption shields, stacked multi-row hearts, Lifesteal SMP support, and zero HUD clutter.*

<br/>

<img src="Assets/Showcase_Presets.jpg" alt="Customizable Player Health Indicator Presets Showcase" width="100%" />

</div>

---

## 📌 Supported Versions

| Minecraft Version | Mod Loader | Java Version | Directory | Status |
| :--- | :--- | :--- | :--- | :--- |
| **26.3** | Fabric Loader 0.20.1+ | Java 25+ | [`26.3`](26.3) | Release 1.0.0 (26.3) |

---

## Install and check the overlay

1. Choose a Minecraft **26.3** instance with Java 25 or later and Fabric Loader 0.20.1 or later.
2. Put Fabric API for 26.3 and the mod JAR in that instance’s `mods/` folder. Mod Menu is optional. See the [Fabric manifest](26.3/src/main/resources/fabric.mod.json) for dependencies.
3. Launch the Fabric profile and look at another player on a server that allows health overlays. Press **F12** to toggle the display and **0** to open settings while chat and other screens are closed.

If you also use Customizable Mobs Health Indicator, the two mods share default keys. Assign distinct keys under **Options → Controls → Key Binds** to manage each overlay independently.

## Build from source

From the [26.3](26.3) directory, use JDK 25 and run `.\gradlew.bat build` in PowerShell or `./gradlew build` on macOS or Linux. Look for the mod JAR under `build/libs/`.

## ✨ Features

- **Authentic 9x9 Pixel-Art Heart Sprites**:
  - Replaces flat unicode text glyphs with true 9x9 pixel-art Minecraft heart sprites generated directly from official vanilla assets.
  - Features iconic black borders, specular highlights, and shaded depth.
  - Fully integrated into Minecraft's font pipeline: 100% billboarded, shader/Iris/Sodium compatible, and automatically adapts nameplate background padding.
- **Full Lifesteal SMP Server Compatibility**:
  - **Unclamped Health Engine**: Accurately tracks high-capacity health pools (30, 40, 60, 100+ HP / 15–50+ hearts).
  - **Adaptive Max-Health Memory Cache**: Remembers players' true max health throughout combat so damaged players maintain accurate health bars and percentages (e.g. `24/40` = 60%) instead of shrinking to `24/24` (100%).
  - **Multi-Slot Scoreboard Fallback**: Automatically discovers health across `DisplaySlot.BELOW_NAME`, `DisplaySlot.LIST` (player tab list), and custom server objectives (`health`, `hp`, `hearts`, `lifesteal`).

<div align="center">
  <img src="Assets/Lifesteal_SMP_Support.jpg" alt="Lifesteal SMP Support" width="100%" />
</div>

- **5 High-Contrast Visual Presets**:
  - **Classic Hearts** *(Default)*: Full red hearts, coral half hearts, empty containers, and golden absorption hearts. Always renders every player's full heart count across as many **stacked multi-row hearts** (10 hearts per row) as needed with no row cap, directly overhead.
  - **Compact**: High-contrast modern PvP HUD with bold dynamic status color on current HP, dark slate `/` divider, silver max HP, and brilliant gold absorption (`❤ 34/40 HP (+4.0 💛)`).
  - **Health Bar**: Seamless, solid 10-segment bar with deep charcoal background blocks and gold absorption extensions (`[██████████] 34/40 (+4.0 💛)`).
  - **Minimal Numeric**: Clean tactical tournament badge (`❤ 34.0 / 40.0 HP (+4.0)`).
  - **Lifesteal**: Dual Heart + HP display tailored specifically for Lifesteal SMP communication (`❤ 17/20 Hearts  34/40 HP (+4.0 💛)`).
- **Golden Apple & Enchanted Golden Apple Support**:
  - Accurately tracks absorption status effect health via `LivingEntity.getAbsorptionAmount()`.
  - Displays 2 golden hearts for a standard Golden Apple (+4.0 HP).
  - Displays 8 golden hearts for an Enchanted Golden Apple (+16.0 HP).
- **Heart Texture Styles**:
  - Choose between `Vanilla (Textured)`, `Hardcore (Textured)`, and `Unicode (❤)` in settings.
- **Flexible Positioning**:
  - **Above Name Tag** *(Default)*: Cleanly stacked above the player's nametag.
  - **Below Name Tag**: Positioned between the player's head and their nametag.
- **In-Game Settings Screen**:
  - Native UI built with vanilla Minecraft layout components (balanced 2-column layout).
  - Fully compatible with **ModMenu**.
- **Stealth Friendly**:
  - Automatically hides indicators when players are sneaking (can be toggled in settings).
- **Client-Side Only**:
  - Runs 100% locally on your client. No server installation required.

---

## ⌨️ Controls & Client Commands

<div align="center">
  <img src="Assets/Keybindings_Controls.jpg" alt="Controls & Keybindings" width="100%" />
</div>

### Keybindings
Keybindings can be rebound in **Options → Controls → Key Binds → Customizable Player Health Indicator**:

| Action | Default Key | Category | What it does |
| :--- | :---: | :--- | :--- |
| **Toggle Health Indicators** | <kbd>F12</kbd> | Customizable Player Health Indicator | Quickly turns health indicators ON or OFF |
| **Open Settings Screen** | <kbd>0</kbd> | Customizable Player Health Indicator | Opens the in-game configuration menu |

> [!NOTE]
> Keybindings include built-in screen guards (`client.gui.screen() == null`), so pressing `0` while typing in chat, search bars, creative inventory, signs, or containers will never accidentally open the settings screen.

### Client Commands
Commands run 100% locally on your client (no server plugins or OP permissions required). Supported aliases: `/cphi`, `/healthindicators`, `/phi`, `/customhealth`:

| Command | Description |
| :--- | :--- |
| `/cphi` or `/cphi gui` | Opens the settings screen directly from chat |
| `/cphi toggle` | Fast toggle health indicators ON or OFF |
| `/cphi enable` / `/cphi disable` | Explicitly turn health indicators ON or OFF |
| `/cphi preset <hearts\|compact\|bar\|numeric\|lifesteal>` | Instantly switch indicator preset |
| `/cphi position <above\|below>` | Set indicator position above or below player nametag |
| `/cphi texture <vanilla\|hardcore\|unicode>` | Switch heart texture sprite style |
| `/cphi distance <8-64>` | Set maximum render distance in blocks |
| `/cphi absorption [on\|off]` | Toggle or set Golden Apple absorption hearts visibility |
| `/cphi sneaking [on\|off]` | Toggle or set whether indicators hide when sneaking |
| `/cphi self [on\|off]` | Toggle or set third-person (F5) indicator visibility |
| `/cphi colorgrading [on|off]` | Toggle or set dynamic health percentage color grading |
| `/cphi scoreboard [on\|off]` | Toggle or set public/Lifesteal server scoreboard fallback |
| `/cphi status` | View a formatted breakdown of all active settings |
| `/cphi reset` | Reset all configuration settings to factory defaults |
| `/cphi help` | Displays interactive in-game command help |

---

## ⚙️ In-Game Configuration

<div align="center">
  <img src="Assets/Settings_Menu.jpg" alt="In-Game Settings Menu" width="100%" />
</div>

Access the configuration menu by pressing **`0`**, typing **`/cphi`**, or via **Mod Menu**. The menu features a balanced, responsive **2-column layout** that fits comfortably on all screen resolutions and GUI scales without vertical clipping:

| Left Column | Right Column |
| :--- | :--- |
| **Health Indicators**: Master ON / OFF toggle | **Max Distance**: Slider from 8m to 64m (default: 32m) |
| **Preset**: Cycle 5 presets (Hearts, Compact, Bar, Numeric, Lifesteal) | **Hide When Sneaking**: Hide indicators when sneaking to preserve stealth |
| **Position**: Toggle `Above Name Tag` vs `Below Name Tag` | **Show Self (F5)**: View your own indicator in third-person mode |
| **Heart Texture**: Cycle `Vanilla (Textured)`, `Hardcore`, `Unicode` | **Dynamic Color Grading**: Smooth status coloring by remaining health |
| **Absorption Hearts**: Toggle Golden Apple absorption visibility | **Scoreboard Fallback**: Throttled objective resolution for public servers |

Settings are automatically persisted to `.minecraft/config/customizable-player-health-indicator.json` with self-healing corruption recovery and seamless backward-compatibility migration.

---

## 📂 Repository Structure

```text
Customizable Player Health Indicator/
├── 26.3/                     # Minecraft 26.3 Fabric mod project (Java 25)
│   ├── src/                  # Client source code, mixins, and resources
│   │   ├── client/           # Client-side renderers, GUI screens, and health tracker
│   │   └── main/             # Mod descriptors, font definitions, and sprite sheet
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
  - Repository: [customizable-player-health-indicator](https://github.com/rafayshhh/customizable-player-health-indicator)

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).  
*Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.*
