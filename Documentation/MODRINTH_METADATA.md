# Modrinth Project Metadata & Setup Guide

- **Mod Name**: Shhh Player Health Indicators
- **Mod Slug**: `shhh-player-health-indicators`
- **Author**: RafayShhh (https://modrinth.com/user/RafayShhh)
- **Target Version**: Minecraft 26.3 (Fabric)

---

## Project Details

| Field | Value to Enter | Notes |
| :--- | :--- | :--- |
| **Project Name** | Shhh Player Health Indicators | The public display name. |
| **Project Slug / ID** | `shhh-player-health-indicators` | URL: `https://modrinth.com/mod/shhh-player-health-indicators` |
| **Project Type** | Mod | Standard client mod. |
| **Short Summary** | Customizable overhead player health indicators with Golden Apple absorption & public server support. | Under 100 characters. |
| **Categories** | Utility, PvP | Primary categories. |
| **Client / Server Side** | Client: Required, Server: Unsupported | Pure client-side mod. |
| **License** | MIT | Standard open source license. |
| **Source Repository** | https://github.com/rafayshhh/shhh-player-health-indicators | GitHub repository link. |
| **Issue Tracker** | https://github.com/rafayshhh/shhh-player-health-indicators/issues | GitHub issues link. |
| **Project Icon** | Upload `Documentation/showcase/icon.png` (or `Assets/icon.png`) | Square PNG. |

---

## Mod Description Body (Markdown for Modrinth Page)

```markdown
# Shhh Player Health Indicators

**A modern, customizable client-side Fabric mod that displays overhead player health indicators with Golden Apple absorption support, multiple visual presets, and public server compatibility.**

---

## ✨ Features

- **Multiple Visual Presets**:
  - **Classic Hearts** *(Default)*: Vanilla-style red hearts, dark gray empty containers, and golden absorption hearts.
  - **Compact**: Clean heart icon with numeric health ratio (e.g. `❤ 20/20`) and absorption tag (`+4.0 💛`).
  - **Health Bar**: Sleek HUD-style segmented health bar (`[████████░░] 16.0`).
  - **Minimal Numeric**: Ultra-clean text (`20.0 HP`) with dynamic color grading.
- **Golden Apple & Enchanted Golden Apple Support**: Accurately tracks absorption (+4.0 absorption for standard Golden Apple; +16.0 absorption for Enchanted Golden Apple).
- **Public & Private Server Compatibility**: Works on local worlds, LAN, private servers, and public competitive servers (with automatic scoreboard objective fallbacks for servers that mask entity health data).
- **Positioning**: Configurable **Above Name Tag** *(Default)* or **Below Name Tag**.
- **In-Game Settings Menu**: Built natively using vanilla layout components. Compatible with ModMenu.
- **Streamlined Keybindings**:
  - `F12`: Toggle Health Indicators ON/OFF.
  - `0`: Open Settings Screen.
```
