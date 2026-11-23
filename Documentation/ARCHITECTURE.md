# Architecture & Design - Shhh Player Health Indicators (26.3)

## Overview
**Shhh Player Health Indicators** is a lightweight, performance-critical client-side Fabric mod for Minecraft 26.3. It renders overhead health indicators (hearts, compact text, bar, and minimal numbers) above player models in 3D world space.

## Key Subsystems

### 1. Dual Health Resolution Engine (`HealthTracker`)
- **Entity Data (Primary)**: Directly extracts `Avatar.getHealth()`, `getMaxHealth()`, and `getAbsorptionAmount()`.
- **Golden Apple & Enchanted Golden Apple Support**: Accurately accounts for Absorption status effect health (+4.0 absorption for standard Golden Apple = 2 golden hearts; +16.0 absorption for Enchanted Golden Apple = 8 golden hearts).
- **Public Server Fallback (Scoreboard)**: On public competitive servers (e.g., Hypixel, Bedwars, UHC) that mask or debounce entity health tracked data, automatically reads `DisplaySlot.BELOW_NAME` and `DisplaySlot.LIST` objectives using non-mutating `Scoreboard.getPlayerScoreInfo`.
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
- **Classic Hearts (`HEARTS`)**: Renders vanilla red hearts (`❤`), dark gray empty heart containers, and golden absorption hearts.
- **Compact (`COMPACT`)**: `❤ 20/20` + gold `+4.0 💛`.
- **Health Bar (`BAR`)**: Visual progress bar `[████████░░] 16.0 (+4.0)`.
- **Minimal Numeric (`NUMERIC`)**: Clean text `20.0 HP (+4.0)` with dynamic color grading (Green -> Yellow -> Orange -> Red).

### 4. In-Game Settings UI (`ShhhHealthConfigScreen`)
- Built using vanilla Minecraft's `HeaderAndFooterLayout` and `LinearLayout` without external GUI dependencies.
- Toggle buttons with `CommonComponents.optionStatus`.
- Distance slider (`AbstractSliderButton` from 8m to 64m).
- Cycle buttons for Presets and Positioning.
- Integrated into ModMenu via `ModMenuIntegration`.

### 5. Streamlined Keybindings & Chat Guards
- **Toggle Indicators**: Default key `F12` (turns indicators ON or OFF with actionbar/chat feedback).
- **Open Settings**: Default key `0` (opens `ShhhHealthConfigScreen`).
- **Chat & Screen Guard**: All keybind click handlers verify `client.gui.screen() == null` before consuming clicks, preventing accidental screen opens when typing in chat, searching creative tabs, or naming anvils.

### 6. SpongePowered Mixin Class Loading Isolation
- **Package Separation**: Interface duck typing definitions (such as `HealthRenderStateAccessor`) are strictly placed in non-mixin packages (`client.render`) rather than `client.mixin`. In modern SpongePowered Mixin, referencing a class directly from a mixin package throws an `IllegalClassLoadError`.
- **Third-Person Local Player Fallback**: In vanilla 26.3 `AvatarRenderer.extractRenderState`, `nameTagAttachment` is only calculated if `shouldShowName` returns true (which is false for the local player). `HealthRenderer` provides an automated fallback vector of `new Vec3(0.0, state.boundingBoxHeight + 0.5, 0.0)` to ensure `showSelf` in third-person view (F5) displays seamlessly.
