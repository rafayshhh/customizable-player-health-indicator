# Changelog

All notable changes to the "Shhh Player Health Indicators" project will be documented in this file.

## [1.0.0] - Official Release - Modern Overhead Health Indicators for Fabric 26.3

**Shhh Player Health Indicators v1.0.0** is the debut release for Minecraft 26.3 on Fabric (Client-Only).

### Features:
- **Overhead Health Indicators**:
  - Renders above player nameplates in 3D world space using native billboarded `submitNameTag`.
  - Zero OpenGL leaks, shader/Sodium/Iris friendly.
- **Multiple Visual Presets**:
  - `Classic Hearts` (Default): Full red hearts, dark gray container silhouettes, and golden absorption hearts matching vanilla HUD.
  - `Compact`: Heart icon with numeric ratio (`❤ 20/20`) and absorption tag (`+4.0 💛`).
  - `Health Bar`: Sleek HUD-style segmented bar (`[████████░░] 16.0`).
  - `Minimal Numeric`: Ultra-clean text (`20.0 HP`) with dynamic color grading.
- **Golden Apple & Enchanted Golden Apple Support**:
  - Full absorption tracking (`LivingEntity.getAbsorptionAmount()`).
  - Renders 2 golden hearts for normal Golden Apple (+4.0 HP).
  - Renders 8 golden hearts for Enchanted Golden Apple (+16.0 HP).
- **Public & Private Server Compatibility**:
  - Direct entity metadata tracking.
  - Automatic non-mutating scoreboard objective fallback (`DisplaySlot.BELOW_NAME` and `DisplaySlot.LIST`) for servers that mask entity metadata.
- **In-Game Settings Screen**:
  - Native UI matching Shhh Brightness Toggle (built with `HeaderAndFooterLayout` and `LinearLayout`).
  - ModMenu integration support.
  - Configurable: Presets, Positioning (Above/Below Name Tag), Absorption toggle, Sneaking stealth toggle, Max Distance slider (8m–64m), Show Self toggle, Dynamic Color Grading toggle.
- **Streamlined Keybindings**:
  - `F12`: Toggle Health Indicators ON/OFF with system message feedback.
  - `0`: Open Settings Screen.
