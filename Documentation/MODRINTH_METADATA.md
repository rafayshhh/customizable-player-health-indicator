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
| **Categories** | Utility, PvP | Primary categories. |
| **Client / Server Side** | Client: Required, Server: Unsupported | Pure client-side mod. |
| **License** | MIT | Standard open source license. |
| **Source Repository** | https://github.com/rafayshhh/customizable-player-health-indicator | GitHub repository link. |
| **Issue Tracker** | https://github.com/rafayshhh/customizable-player-health-indicator/issues | GitHub issues link. |
| **Project Icon** | Upload `Documentation/showcase/icon.png` (or `Assets/icon.png`) | Square PNG. |

---

## Mod Description Body (Markdown for Modrinth Page)

```markdown
# Customizable Player Health Indicator

**A modern, customizable client-side Fabric mod that displays overhead player health indicators with Golden Apple absorption support, multiple visual presets, and public server compatibility.**

---

## ✨ Features

- **Authentic 9x9 Pixel-Art Heart Sprites**: Uses genuine vanilla HUD heart textures with black borders and specular highlights, seamlessly integrated into the font rendering pipeline.
- **Stacked Multi-Row Hearts (10 Hearts Per Row)**: Red hearts and absorption shields dynamically stack into rows of 10 overhead directly above/below the player's name tag, with left-aligned columns.
- **5 High-Contrast Visual Presets**:
  - **Classic Hearts** *(Default)*: Full red hearts, half hearts, empty containers, and golden absorption with stacked multi-row hearts.
  - **Compact**: Clean heart icon with numeric health ratio (e.g. `❤ 34/40 HP`) and absorption tag (`+4.0 💛`).
  - **Health Bar**: Sleek HUD-style solid segmented health bar (`[██████████] 34/40 (+4.0 💛)`).
  - **Minimal Numeric**: Tactical tournament badge (`❤ 34.0 / 40.0 HP (+4.0)`).
  - **Lifesteal**: Dual Heart + HP display tailored for Lifesteal SMP (`❤ 17/20 Hearts  34/40 HP (+4.0 💛)`).
- **Full Lifesteal SMP Support**: Unclamped health calculations and adaptive max-health memory cache to retain accurate health percentages during PvP.
- **Golden Apple & Enchanted Golden Apple Support**: Accurately tracks absorption (+4.0 absorption for standard Golden Apple; +16.0 absorption for Enchanted Golden Apple).
- **Public & Private Server Compatibility**: Automatic throttled scoreboard objective fallback (`DisplaySlot.BELOW_NAME`, `DisplaySlot.LIST`, custom objectives).
- **Positioning**: Configurable **Above Name Tag** *(Default)* or **Below Name Tag**.
- **In-Game Settings Menu**: Responsive 2-column layout preventing vertical screen overflow on any GUI scale. Fully compatible with ModMenu.
- **Keybindings & Client Commands**:
  - `F12`: Toggle Health Indicators ON/OFF.
  - `0`: Open Settings Screen.
  - Commands: `/phi`, `/phi toggle`, `/phi preset <type>`, `/phi help`.
```
