# Changelog

## Clarification · 2026-12-19

The Lifesteal display uses available health and scoreboard data. Servers can hide or replace those values.

All notable changes to the "Customizable Player Health Indicator" project are documented in this file.

## [1.0.0+mc26.3] - Initial release and bug fixes (Minecraft 26.3)

### Fixed
- Corrected negative fractional number formatting and prevented overflow for very large finite health values.
- Applied valid scoreboard health values consistently when servers mask entity health metadata.
- Kept the health animation cache within its configured limit and cleared player-specific caches on world join.
- Kept small positive health and absorption values visible as half hearts.

## [1.0.0] - Initial Public Release (Minecraft 26.3 Snapshot)

### Highlights:
- **Stacked Multi-Row Hearts (10 Hearts Per Row)**:
  - Red hearts and absorption shields dynamically stack into rows of 10 overhead directly above/below the player's name tag, displaying every player's full heart count across as many rows as needed with no row cap.
  - Partial rows (e.g. 2 golden absorption hearts) align directly with the left side of the row below (Heart 1 above Heart 1, Heart 2 above Heart 2) using a dedicated 9px invisible font spacer (`\uE00F`), eliminating centered float and tier multiplier text.
- **Authentic 9x9 Pixel-Art Heart Sprites**:
  - Replaces flat unicode glyphs with authentic vanilla Minecraft HUD heart sprites extracted directly from vanilla assets.
  - Custom font resource integration (`customizable-player-health-indicator:hearts`) for billboarded text tags.
  - Support for `Vanilla (Textured)`, `Hardcore (Textured)`, and `Unicode (❤)` texture styles.
- **5 High-Contrast Visual Presets**:
  - `Classic Hearts` (Default): Authentic red hearts, half hearts, empty containers, and golden absorption hearts with multi-row stacking.
  - `Compact`: Minimalist PvP HUD with dynamic health percentage coloring and absorption badge (`❤ 34/40 HP (+4.0 💛)`).
  - `Health Bar`: Solid 10-segment HUD bar with absorption extensions (`[██████████] 34/40 (+4.0 💛)`).
  - `Minimal Numeric`: Tournament badge (`❤ 34.0 / 40.0 HP (+4.0)`).
  - `Lifesteal`: Dual Heart + HP display tailored for Lifesteal SMP communication (`❤ 17/20 Hearts  34/40 HP (+4.0 💛)`).
- **Lifesteal SMP Support & Unclamped Health**:
  - Unclamped health calculations supporting large health pools (40, 60, 100+ HP).
  - Thread-safe adaptive max-health memory cache (`MAX_HEALTH_CACHE`) preventing health bar shrinkage during PvP combat.
  - Throttled scoreboard fallback (`DisplaySlot.BELOW_NAME`, `DisplaySlot.LIST`, custom objectives).
- **Golden Apple & Enchanted Golden Apple Support**:
  - Full absorption tracking: +4.0 HP (2 golden hearts) for regular Golden Apples; +16.0 HP (8 golden hearts) for Enchanted Golden Apples.
- **In-Game Settings Screen & Mod Menu Integration**:
  - Balanced 2-column settings menu built entirely with native vanilla components (no external GUI library dependencies).
  - Integrated into Mod Menu.
- **Keybindings & Client-Side Command Suite**:
  - Default keybinds: `F12` (Toggle ON/OFF), `0` (Open Settings Screen).
  - Full client command suite: `/cphi`, `/healthindicators`, `/phi`, and `/customhealth` with subcommands `toggle`, `enable`, `disable`, `preset`, `position`, `texture`, `distance`, `absorption`, `sneaking`, `self`, `colorgrading`, `scoreboard`, `status`, `reset`, and `help`.

### Client Commands:
- **Command Suite**: Registered client-side commands `/healthindicators`, `/phi`, and `/customhealth` via `fabric-command-api-v2` (`ClientCommands`).
- **Subcommands**:
  - `/phi` / `/phi config`: Opens the settings screen safely from chat.
  - `/phi toggle`: Fast toggles indicators ON/OFF with localized feedback.
  - `/phi preset <hearts|compact|bar|numeric|lifesteal>`: Switches presets directly from chat with tab completion.
  - `/phi help`: Command overview and syntax.

### UI & UX Polish:
- **Responsive 2-Column Settings Screen**: Converted single vertical 10-button column into a balanced 2-column layout (5 options on left, 5 on right) with standard 150px buttons. Eliminates screen overflow and button clipping across all GUI scales (1–6).
- **Refined Button Text**: Concise, clean labels designed specifically for 150px button widths.

### High-Frequency Render Loop Optimizations:
- **Throttled Scoreboard Scanning**: Added `resolveHealthObjective` in `HealthTracker` with 1000ms scan throttling and scoreboard instance caching. Eliminates continuous `scoreboard.getObjectives()` and `COMMON_LIFESTEAL_OBJECTIVES` iteration loops on every frame for every visible entity.
- **Allocation-Free Number Formatting**: Replaced `String.format(Locale.ROOT, "%.1f", val)` in `HealthComponentBuilder.formatNumber` with fast integer arithmetic, removing recurring garbage collector pressure in 144+ FPS environments.

## [1.2.0] - Authentic Minecraft Heart Textures & Sprite Sheet Overhaul

### Authentic 9x9 Heart Sprites:
- **Vanilla Sprite Sheet (`hearts.png`)**: Composite 144x9 sprite sheet compiled directly from official vanilla Minecraft HUD heart sprites (`container.png`, `full.png`, `half.png`, `absorbing_full.png`, `absorbing_half.png`, `container_hardcore.png`, etc.).
- **Pixel-Art Accuracy**: Replaced flat monochrome unicode text glyphs (`"❤"`) with true pixel-art hearts featuring iconic black borders, specular highlights, and shaded depth.
- **PUA Font Integration**: Registered under `customizable-player-health-indicator:hearts` and `minecraft:default` with ascent 7 and height 9, providing automatic billboard rotation, lighting, sneaking opacity, and dynamic background box padding.
- **Multi-Preset Integration**:
  - `Classic Hearts`: True red hearts, half hearts, empty containers, gold absorption, and RPG tier hearts.
  - `Compact`, `Health Bar`, `Minimal Numeric`, `Lifesteal`: Anchored with pixel-art heart sprites and absorption icons.
- **Heart Texture Style Setting**: Added configurable setting in `CustomizableHealthConfigScreen` allowing players to switch between `Vanilla (Textured)`, `Hardcore (Textured)`, and `Unicode (❤)`.

## [1.1.0] - Lifesteal Server Compatibility & Complete Presets Overhaul

### Lifesteal SMP Architecture:
- **Unclamped Lifesteal Health Engine**: Fixed health clamping in `HealthInfo.of()` so player health pools beyond 20 HP (30, 40, 60, 100+ HP) are fully respected.
- **Adaptive Max Health Memory Cache**: Added thread-safe client cache `MAX_HEALTH_CACHE` in `HealthTracker` that tracks and remembers each player's highest observed health. In Lifesteal battles, damaged players continue to display their accurate max health and percentage (e.g. `24/40` = 60%) instead of shrinking to `24/24` (100%).
- **Multi-Slot & Custom Objective Scoreboard Fallback**: Expanded scoreboard detection across `DisplaySlot.BELOW_NAME`, `DisplaySlot.LIST` (player tab list), `ObjectiveCriteria.HEALTH`, and standard Lifesteal objectives (`health`, `hp`, `hearts`, `lifesteal`, `life`, `lifesteal_health`).

### Visual Presets Overhaul:
- **RPG Tiered Hearts for Classic Hearts (`HEARTS`)**:
  - Automatically activates for high-health Lifesteal players (> 12 containers / > 24 HP).
  - Replaces plain text with dynamic 10-heart tiers: Tier 1 (Crimson Red), Tier 2 (Radiant Gold), Tier 3 (Emerald Lime), Tier 4 (Diamond Aqua), Tier 5+ (Ender Magenta).
  - Displays tier multiplier (`x2`), active tier hearts, missing hearts in previous tier color, numeric counter, and gold absorption (e.g. `x2 ❤❤❤❤❤❤❤❤❤❤ 34/40 (+4.0 💛)`).
- **High-Contrast Compact Preset (`COMPACT`)**:
  - Completely restyled with bold dynamic status color on current HP, dark slate `/` divider, silver max HP, and brilliant gold absorption tag (`❤ 34/40 HP (+4.0 💛)`).
- **Smooth Solid Health Bar (`BAR`)**:
  - Replaced blurry dithering `░` with deep charcoal background blocks `█`, forming a seamless, solid, high-definition health bar (`[██████████] 34/40 (+4.0 💛)`).
- **Minimal Numeric Preset (`NUMERIC`)**:
  - Upgraded to a clean tactical tournament badge (`❤ 34.0 / 40.0 HP (+4.0)`).
- **New Dedicated Preset: Lifesteal (`LIFESTEAL`)**:
  - Provides a dual Heart and HP readout tailored specifically for Lifesteal SMP communication: `❤ 17/20 Hearts  34/40 HP (+4.0 💛)`.

### Settings Menu Enhancements:
- Added dedicated toggle button for **Public / Lifesteal Server Fallback**.
- Tightened widget spacing in `CustomizableHealthConfigScreen` for improved presentation on all GUI scales.

## [1.0.0] - Official Release - Modern Overhead Health Indicators for Fabric 26.3

**Customizable Player Health Indicator v1.0.0** is the debut release for Minecraft 26.3 on Fabric (Client-Only).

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

### Hotfixes & Stability Improvements:
- **Mixin Package Isolation Fix**: Relocated `HealthRenderStateAccessor` from `client.mixin` to `client.render` to prevent SpongePowered Mixin `IllegalClassLoadError` on game startup.
- **Third-Person Attachment Fallback**: Added fallback `nameTagAttachment` vector (`state.boundingBoxHeight + 0.5`) in `HealthRenderer` ensuring the local player's health indicator renders in F5 third-person mode even when vanilla nameplates are suppressed.
- **Keybind Screen Guard**: Added active screen check (`client.gui.screen() != null`) to keybinding tick handlers so typing numbers (such as `0`) in chat, commands, or containers does not accidentally open the configuration screen.
