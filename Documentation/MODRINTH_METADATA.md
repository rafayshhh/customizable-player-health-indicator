# Modrinth Project Metadata & Setup Guide

- **Mod Name**: Customizable Player Health Indicator
- **Mod Slug**: `customizable-player-health-indicator`
- **Author**: RafayShhh (https://modrinth.com/user/RafayShhh)
- **Target Version**: Minecraft 26.3 (Fabric)

---

## Project Details

| Field | Value to Enter | Notes |
| :--- | :--- | :--- |
| **Project Name** | Customizable Player Health Indicator | The public display name. |
| **Project Slug / ID** | `customizable-player-health-indicator` | URL: `https://modrinth.com/mod/customizable-player-health-indicator` |
| **Project Type** | Mod | Standard client mod. |
| **Short Summary** | Overhead player health indicators with authentic heart textures, Lifesteal SMP & absorption support. | Under 100 characters. |
| **Categories** | Utility, PvP | Primary categories on Modrinth. |
| **Client / Server Side** | Client: Required, Server: Unsupported | Pure client-side mod. |
| **License** | MIT | Standard open source license. |
| **Source Repository** | https://github.com/rafayshhh/customizable-player-health-indicator | GitHub repository link. |
| **Issue Tracker** | https://github.com/rafayshhh/customizable-player-health-indicator/issues | GitHub issues link. |
| **Project Icon** | Upload `Assets/Showcase_Presets.jpg` (or square crop) | Mod avatar / icon. |

---

## Mod Description Body (Markdown)

```markdown
![Customizable Player Health Indicator](https://raw.githubusercontent.com/rafayshhh/customizable-player-health-indicator/main/Assets/Showcase_Presets.jpg)

# Customizable Player Health Indicator

**Customizable Player Health Indicator** is a 100% client-side Fabric mod for Minecraft 26.3 that renders clean, customizable player health indicators above or below player name tags. It features authentic vanilla HUD heart sprites, stacked 10-heart multi-rows for high-health players, dynamic Golden Apple absorption, 5 visual presets, full Lifesteal SMP compatibility, a responsive settings screen, and chat commands!

---

## ✨ Key Features

- **❤️ Stacked Multi-Row Hearts (10 Hearts Per Row)**: Red hearts and absorption shields dynamically stack into rows of 10 overhead. Partial rows (e.g. 2 absorption hearts) align directly with the left side of the row below (Heart 1 above Heart 1), eliminating centered float and tier multiplier text!
- **🎨 Authentic 9x9 Pixel-Art Heart Sprites**: Replaces flat unicode glyphs with authentic vanilla Minecraft HUD heart textures with specular highlights and crisp outlines.
- **📊 5 High-Contrast Visual Presets**:
  - **Classic Hearts** *(Default)*: Authentic red hearts, half hearts, empty containers, and golden absorption hearts.
  - **Compact**: Minimalist PvP HUD with dynamic health percentage coloring and absorption badge (`❤ 34/40 HP (+4.0 💛)`).
  - **Health Bar**: Solid 10-segment HUD bar with absorption extensions (`[██████████] 34/40 (+4.0 💛)`).
  - **Minimal Numeric**: Tournament badge (`❤ 34.0 / 40.0 HP (+4.0)`).
  - **Lifesteal**: Dual Heart + HP display tailored for Lifesteal SMP communication (`❤ 17/20 Hearts  34/40 HP (+4.0 💛)`).
- **⚔️ Lifesteal SMP Server Compatibility**: Unclamped health calculations supporting large health pools (40, 60, 100+ HP), adaptive max-health memory cache, and throttled scoreboard fallback.
- **🍎 Golden Apple & Enchanted GApple Support**: Accurately tracks and displays absorption shields (+4.0 HP / 2 golden hearts for GApples; +16.0 HP / 8 golden hearts for Enchanted GApples).
- **🌐 Public Server Compatibility**: Works seamlessly on public servers, competitive networks, and vanilla SMPs using throttled scoreboard scanning.
- **📍 Customizable Positioning**: Display health indicators *Above Name Tag* (default) or *Below Name Tag*.
- **⚙️ Balanced 2-Column Settings Screen**: Clean vanilla UI (Mod Menu compatible) that never overflows on high GUI scales.
- **⌨️ Keybindings & Client-Side Command Suite**: Fast toggle with `F12`, open settings with `0` or `/cphi`, and configure everything directly from chat.

---

## 🖼️ Showcase & Screenshots

### Settings Menu
![Settings Menu](https://raw.githubusercontent.com/rafayshhh/customizable-player-health-indicator/main/Assets/Settings_Menu.jpg)

### Lifesteal SMP Support
![Lifesteal SMP Support](https://raw.githubusercontent.com/rafayshhh/customizable-player-health-indicator/main/Assets/Lifesteal_SMP_Support.jpg)

### Controls & Keybindings
![Controls and Keybindings](https://raw.githubusercontent.com/rafayshhh/customizable-player-health-indicator/main/Assets/Keybindings_Controls.jpg)

---

## ⌨️ Controls & Client Commands

### Default Keybindings
- `F12` — Toggle Health Indicators ON/OFF
- `0` (Zero) — Open Settings Menu

### Client Commands
Aliases: `/cphi`, `/healthindicators`, `/phi`, `/customhealth`

- `/cphi` or `/cphi config` — Open the in-game settings screen
- `/cphi toggle` — Toggle health indicators ON / OFF
- `/cphi preset <hearts|compact|bar|numeric|lifesteal>` — Change visual preset
- `/cphi position <above|below>` — Change nametag position
- `/cphi texture <vanilla|hardcore|unicode>` — Switch heart style
- `/cphi maxrows <1-5>` — Set max stacked heart rows (default: 3)
- `/cphi distance <4-64>` — Set render distance in blocks
- `/cphi status` — Show current configuration summary
- `/cphi help` — View command reference

---

## 📦 Installation & Requirements

- **Minecraft Version:** 26.3 Snapshot
- **Java Runtime:** Java 25
- **Mod Loader:** Fabric Loader 0.18.4+
- **Fabric API:** Required
- **Mod Menu:** Supported (Optional)

Simply drop `customizable-player-health-indicator-1.0.0.jar` into your `.minecraft/mods` folder and launch the game!
```
