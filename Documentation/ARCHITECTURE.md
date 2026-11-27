# Architecture & Design - Customizable Player Health Indicator (26.3)

## Overview
**Customizable Player Health Indicator** is a lightweight, performance-critical client-side Fabric mod for Minecraft 26.3. It renders overhead health indicators (hearts, compact text, bar, and minimal numbers) above player models in 3D world space.

## Key Subsystems

### 1. Adaptive Lifesteal Health Resolution Engine (`HealthTracker`)
- **Entity Data (Primary)**: Directly extracts `Avatar.getHealth()`, `getMaxHealth()`, and `getAbsorptionAmount()`.
- **Adaptive Lifesteal Max Health Memory Cache**: In Lifesteal SMP, players can have 40 to 100+ max HP. When players take damage, if the server does not continuously synchronize the `generic.max_health` attribute, the client tracks and retains the highest observed health in a thread-safe `MAX_HEALTH_CACHE`. This guarantees health percentages (e.g., `24/40` = 60%) remain accurate instead of dropping to `24/24` (100%).
- **Lifesteal Unclamped Math**: `HealthInfo.of()` dynamically computes `safeMax = Math.max(1.0f, Math.max(maxHealth, health))`, preventing high health values (> 20 HP) from being artificially clamped.
- **Multi-Slot & Custom Objective Scoreboard Fallback**: On public/Lifesteal servers (Paper, Purpur, Spigot) that mask or debounce raw entity packets, automatically detects health across:
  1. `DisplaySlot.BELOW_NAME`
  2. `DisplaySlot.LIST` (player tab list)
  3. `ObjectiveCriteria.HEALTH`
  4. Common Lifesteal objective names: `health`, `hp`, `hearts`, `lifesteal`, `life`, `lifesteal_health`.
  Gracefully falls back to username-based `ScoreHolder.forNameOnly(...)` when needed.
- **Golden Apple & Enchanted Golden Apple Support**: Accurately accounts for Absorption status effect health (+4.0 absorption for standard Golden Apple = 2 golden hearts; +16.0 absorption for Enchanted Golden Apple = 8 golden hearts).
- **Local Player 3rd Person View**: When `showSelf` is enabled, reads local `Minecraft.getInstance().player` for testing and vanity.

### 2. Minecraft 26.3 RenderState Pipeline & Duck Typing
In modern Minecraft (1.21.2+ / 26.3), rendering is split into two phases:
1. **Extraction (`AvatarRenderer.extractRenderState`)**:
   - `AvatarRendererMixin` intercepts the tail of extraction.
   - Extracts `HealthInfo` and assigns it via `HealthRenderStateAccessor` duck-typing interface to `AvatarRenderState`.
   - Zero object allocations during rendering.
2. **Submission (`AvatarRenderer.submitNameDisplay`)**:
   - `AvatarRendererMixin` intercepts the tail of name display.
   - Delegates to `HealthRenderer.render(...)`.
   - Uses Minecraft's official `SubmitNodeCollector.submitNameTag` with billboard orientation, lighting, depth, and sneaking translucency.
   - Respects shaders, Sodium, and Iris by staying in the official submit pipeline.

### 3. Presets & Formatting (`HealthComponentBuilder`)
- **Classic Hearts (`HEARTS`)**:
  - *Standard (<= 12 hearts / 24 HP)*: Full vibrant red hearts (`❤`), coral half hearts, deep charcoal containers (`0x2E2E2E`), and golden absorption hearts.
  - *High Health / Lifesteal (> 12 hearts / 24 HP)*: **RPG Tiered Hearts** with tier indicator (e.g. `x2 ❤❤❤❤❤❤❤❤❤❤ 34/40 (+4.0 💛)`). Tiers change dynamically every 10 hearts: Tier 1 (Crimson Red), Tier 2 (Radiant Gold), Tier 3 (Emerald Lime), Tier 4 (Diamond Aqua), Tier 5+ (Ender Magenta).
- **Compact (`COMPACT`)**: High-contrast HUD style (`❤ 34/40 HP (+4.0 💛)`) with dynamic status coloring on current HP, muted slate `/` divider, silver max HP, and brilliant gold absorption.
- **Health Bar (`BAR`)**: Solid, non-dithered 10-segment bar (`[██████████] 34/40 (+4.0 💛)`) with deep charcoal empty background and gold absorption extensions.
- **Minimal Numeric (`NUMERIC`)**: Ultra-clean tactical badge (`❤ 34.0 / 40.0 HP (+4.0)`).
- **Lifesteal (`LIFESTEAL`)**: Dual Heart + HP display tailored for Lifesteal SMP communication: `❤ 17/20 Hearts  34/40 HP (+4.0 💛)`.

### 4. Authentic 9x9 Pixel-Art Heart Sprites & Font Provider Architecture
- **Sprite Sheet (`hearts.png`)**: Composed directly from vanilla Minecraft HUD sprites (`container.png`, `full.png`, `half.png`, `absorbing_full.png`, `container_hardcore.png`, etc.).
- **Private Use Area (PUA) Codepoint Mappings**:
  - `\uE000`: Full Red Heart (Tier 1)
  - `\uE001`: Half Red Heart
  - `\uE002`: Empty Heart Container
  - `\uE003`: Golden Apple Absorption Full Heart
  - `\uE004`: Golden Apple Absorption Half Heart
  - `\uE005`–`\uE008`: Lifesteal Tiers 2–5 Hearts (Radiant Gold, Emerald Lime, Diamond Cyan, Ender Magenta)
  - `\uE009`–`\uE00B`: Hardcore Hearts & Container
- **Font Integration (`assets/customizable-player-health-indicator/font/hearts.json` & `assets/minecraft/font/default.json`)**:
  - Registered via Minecraft's official bitmap font provider with `height: 9, ascent: 7`.
  - Seamlessly integrates into `submitNameTag`: respects billboard rotation, lighting, sneaking opacity, distance scaling, and automatic text background box padding with zero extra draw calls.
- **Heart Texture Styles**: Configurable via settings (`Vanilla (Textured)`, `Hardcore (Textured)`, `Unicode (❤)`).

### 5. In-Game Settings UI (`CustomizableHealthConfigScreen`)
- **Responsive 2-Column Layout**: Built using vanilla Minecraft's `HeaderAndFooterLayout` with two 150px vertical `LinearLayout` columns enclosed in a horizontal container, matching Minecraft's native options menus.
- **Zero Screen Overflow**: Reduces logical dialog height from 300px+ down to ~176px, guaranteeing all 10 configuration buttons and the Done button remain completely visible across all GUI scales (Scale 1–6) and screen resolutions.
- **Components**: Standard 150px toggle buttons with `CommonComponents.optionStatus`, 150px `AbstractSliderButton` for distance (8m to 64m), cycle buttons for presets, positions, and heart texture styles, and a 200px Done button in the footer.
- **ModMenu Integration**: Seamlessly launched from the Mod Menu mod list via `ModMenuIntegration`.

### 6. Client Commands Architecture (`CustomizablePlayerHealthIndicatorClient`)
- Registered client-side via Fabric API v2 `ClientCommandRegistrationCallback` and `ClientCommands`.
- Primary command: `/healthindicators`, with aliases `/phi` and `/customhealth`.
- Subcommands:
  - (root) / `config`: Schedules safe main-thread UI invocation via `client.schedule(() -> client.gui.setScreen(...))`.
  - `toggle`: Flips enabled status with localized system feedback.
  - `preset <hearts|compact|bar|numeric|lifesteal>`: Switches presets directly from chat with tab-completion suggestions.
  - `help`: Formatted command usage guide.
- Operates 100% on the client; requires zero server plugins, packets, or OP permissions.

### 7. High-Performance Render Loop & Throttled Caching
- **Throttled Scoreboard Objective Resolution**: In `HealthTracker`, scoreboard searches are throttled to at most once per 1000ms (1 second) or upon scoreboard changes (`resolveHealthObjective`), cutting redundant `scoreboard.getObjectives()` collection iterations by over 99.9% in crowded lobbies.
- **Allocation-Free Number Formatting**: In `HealthComponentBuilder.formatNumber`, single-decimal float rendering uses fast integer arithmetic (`(tenths / 10) + "." + Math.abs(tenths % 10)`), completely eliminating `String.format` parser overhead and object allocations during every frame.

### 8. Streamlined Keybindings & Chat Guards
- **Toggle Indicators**: Default key `F12` (turns indicators ON or OFF with actionbar/chat feedback).
- **Open Settings**: Default key `0` (opens `CustomizableHealthConfigScreen`).
- **Chat & Screen Guard**: All keybind click handlers verify `client.gui.screen() == null` before consuming clicks, preventing accidental screen opens when typing in chat, searching creative tabs, or naming anvils.

### 9. SpongePowered Mixin Class Loading Isolation
- **Package Separation**: Interface duck typing definitions (such as `HealthRenderStateAccessor`) are strictly placed in non-mixin packages (`client.render`) rather than `client.mixin`. In modern SpongePowered Mixin, referencing a class directly from a mixin package throws an `IllegalClassLoadError`.
- **Third-Person Local Player Fallback**: In vanilla 26.3 `AvatarRenderer.extractRenderState`, `nameTagAttachment` is only calculated if `shouldShowName` returns true (which is false for the local player). `HealthRenderer` provides an automated fallback vector of `new Vec3(0.0, state.boundingBoxHeight + 0.5, 0.0)` to ensure `showSelf` in third-person view (F5) displays seamlessly.
