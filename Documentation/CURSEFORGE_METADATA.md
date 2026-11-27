# CurseForge Project Listing & Submission Guide

Everything you need to publish **Customizable Player Health Indicator** on CurseForge.

---

## 📌 Project Details

- **Project Name**: `Customizable Player Health Indicator`
- **Short Summary** *(Max 255 characters)*:
  ```text
  Overhead player health indicators with authentic vanilla HUD heart textures, stacked multi-rows, Golden Apple absorption, Lifesteal SMP support, and customizable presets.
  ```
- **Primary Category**: `Map and Information` (or `Information`)
- **Secondary Categories**: `Cosmetic`, `Utility`
- **License**: `MIT`
- **Source Repository**: `https://github.com/rafayshhh/customizable-player-health-indicator`
- **Issue Tracker**: `https://github.com/rafayshhh/customizable-player-health-indicator/issues`

---

## 🖼️ Media & Gallery (Upload These 4 Images)

Upload the assets located in the project's `Assets/` directory:

1. **`Assets/Showcase_Presets.jpg`** *(Recommended as Main Project Avatar / Feature Image)*
2. **`Assets/Settings_Menu.jpg`** *(Settings Menu Showcase)*
3. **`Assets/Lifesteal_SMP_Support.jpg`** *(Lifesteal SMP & Stacked Hearts Showcase)*
4. **`Assets/Keybindings_Controls.jpg`** *(Controls & Keybindings Showcase)*

---

## 📝 Project Description (Markdown Format for CurseForge)

Copy and paste this directly into the CurseForge description editor in Markdown mode:

```markdown
![Customizable Player Health Indicator](https://raw.githubusercontent.com/rafayshhh/customizable-player-health-indicator/main/Assets/Showcase_Presets.jpg)

# Customizable Player Health Indicator

**Customizable Player Health Indicator** is a 100% client-side Fabric mod for Minecraft 26.3 that renders clean, customizable player health indicators above or below player name tags. It features authentic vanilla HUD heart sprites, stacked 10-heart multi-rows for high-health players, dynamic Golden Apple absorption, 5 visual presets, full Lifesteal SMP compatibility, a responsive settings screen, and chat commands!

---

## ✨ Key Features

- **❤️ Stacked Multi-Row Hearts (10 Hearts Per Row):** Red hearts and absorption shields dynamically stack into rows of 10 overhead. Partial rows (e.g. 2 absorption hearts) align directly with the left side of the row below (Heart 1 above Heart 1), eliminating centered float and tier multiplier text!
- **🎨 Authentic 9x9 Pixel-Art Heart Sprites:** Replaces flat unicode glyphs with authentic vanilla Minecraft HUD heart textures with specular highlights and outlines.
- **📊 5 High-Contrast Visual Presets:**
  - **Classic Hearts:** Authentic red hearts, half hearts, empty containers, and golden absorption hearts.
  - **Compact:** Minimalist PvP HUD with dynamic health percentage coloring and absorption badge (`❤ 34/40 HP (+4.0 💛)`).
  - **Health Bar:** Solid 10-segment HUD bar with absorption extensions (`[██████████] 34/40 (+4.0 💛)`).
  - **Minimal Numeric:** Tournament badge (`❤ 34.0 / 40.0 HP (+4.0)`).
  - **Lifesteal:** Dual Heart + HP display tailored for Lifesteal SMP communication (`❤ 17/20 Hearts  34/40 HP (+4.0 💛)`).
- **⚔️ Lifesteal SMP Server Compatibility:** Unclamped health calculations supporting large health pools (40, 60, 100+ HP), adaptive max-health memory cache, and throttled scoreboard fallback.
- **🍎 Golden Apple & Enchanted GApple Support:** Accurately tracks and displays absorption shields (+4.0 HP / 2 golden hearts for GApples; +16.0 HP / 8 golden hearts for Enchanted GApples).
- **🌐 Public Server Compatibility:** Works seamlessly on public servers, competitive networks, and vanilla SMPs using throttled scoreboard scanning.
- **📍 Customizable Positioning:** Display health indicators *Above Name Tag* (default) or *Below Name Tag*.
- **⚙️ Balanced 2-Column Settings Screen:** Clean vanilla UI (Mod Menu compatible) that never overflows on high GUI scales.
- **⌨️ Keybindings & Client-Side Command Suite:** Fast toggle with `F12`, open settings with `0` or `/cphi`, and configure everything directly from chat.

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

---

## 📝 Project Description (HTML Format for CurseForge)

CurseForge's rich-text editor also accepts standard HTML. Copy the snippet below:

```html
<p align="center">
  <img src="https://raw.githubusercontent.com/rafayshhh/customizable-player-health-indicator/main/Assets/Showcase_Presets.jpg" alt="Customizable Player Health Indicator Presets" width="100%"/>
</p>

<h1>Customizable Player Health Indicator</h1>
<p><strong>Customizable Player Health Indicator</strong> is a 100% client-side Fabric mod for Minecraft 26.3 that renders clean, customizable player health indicators above or below player name tags. It features authentic vanilla HUD heart sprites, stacked 10-heart multi-rows for high-health players, dynamic Golden Apple absorption, 5 visual presets, full Lifesteal SMP compatibility, a responsive settings screen, and chat commands!</p>

<hr/>

<h2>✨ Key Features</h2>
<ul>
  <li><strong>❤️ Stacked Multi-Row Hearts (10 Hearts Per Row):</strong> Red hearts and absorption shields dynamically stack into rows of 10 overhead. Partial rows (e.g. 2 absorption hearts) align directly with the left side of the row below (Heart 1 above Heart 1), eliminating centered float and tier multiplier text!</li>
  <li><strong>🎨 Authentic 9x9 Pixel-Art Heart Sprites:</strong> Replaces flat unicode glyphs with authentic vanilla Minecraft HUD heart textures with specular highlights and outlines.</li>
  <li><strong>📊 5 High-Contrast Visual Presets:</strong>
    <ul>
      <li><strong>Classic Hearts:</strong> Authentic red hearts, half hearts, empty containers, and golden absorption hearts.</li>
      <li><strong>Compact:</strong> Minimalist PvP HUD with dynamic health percentage coloring and absorption badge (<code>❤ 34/40 HP (+4.0 💛)</code>).</li>
      <li><strong>Health Bar:</strong> Solid 10-segment HUD bar with absorption extensions (<code>[██████████] 34/40 (+4.0 💛)</code>).</li>
      <li><strong>Minimal Numeric:</strong> Tournament badge (<code>❤ 34.0 / 40.0 HP (+4.0)</code>).</li>
      <li><strong>Lifesteal:</strong> Dual Heart + HP display tailored for Lifesteal SMP communication (<code>❤ 17/20 Hearts  34/40 HP (+4.0 💛)</code>).</li>
    </ul>
  </li>
  <li><strong>⚔️ Lifesteal SMP Server Compatibility:</strong> Unclamped health calculations supporting large health pools (40, 60, 100+ HP), adaptive max-health memory cache, and throttled scoreboard fallback.</li>
  <li><strong>🍎 Golden Apple & Enchanted GApple Support:</strong> Accurately tracks and displays absorption shields (+4.0 HP / 2 golden hearts for GApples; +16.0 HP / 8 golden hearts for Enchanted GApples).</li>
  <li><strong>🌐 Public Server Compatibility:</strong> Works seamlessly on public servers, competitive networks, and vanilla SMPs using throttled scoreboard scanning.</li>
  <li><strong>📍 Customizable Positioning:</strong> Display health indicators <em>Above Name Tag</em> (default) or <em>Below Name Tag</em>.</li>
  <li><strong>⚙️ Balanced 2-Column Settings Screen:</strong> Clean vanilla UI (Mod Menu compatible) that never overflows on high GUI scales.</li>
  <li><strong>⌨️ Keybindings & Client-Side Command Suite:</strong> Fast toggle with <code>F12</code>, open settings with <code>0</code> or <code>/cphi</code>, and configure everything directly from chat.</li>
</ul>

<hr/>

<h2>🖼️ Showcase & Screenshots</h2>

<h3>Settings Menu</h3>
<p align="center">
  <img src="https://raw.githubusercontent.com/rafayshhh/customizable-player-health-indicator/main/Assets/Settings_Menu.jpg" alt="Settings Menu" width="100%"/>
</p>

<h3>Lifesteal SMP Support</h3>
<p align="center">
  <img src="https://raw.githubusercontent.com/rafayshhh/customizable-player-health-indicator/main/Assets/Lifesteal_SMP_Support.jpg" alt="Lifesteal SMP Support" width="100%"/>
</p>

<h3>Controls & Keybindings</h3>
<p align="center">
  <img src="https://raw.githubusercontent.com/rafayshhh/customizable-player-health-indicator/main/Assets/Keybindings_Controls.jpg" alt="Controls and Keybindings" width="100%"/>
</p>

<hr/>

<h2>⌨️ Controls & Client Commands</h2>

<h3>Default Keybindings</h3>
<ul>
  <li><code>F12</code> — Toggle Health Indicators ON/OFF</li>
  <li><code>0</code> (Zero) — Open Settings Menu</li>
</ul>

<h3>Client Commands</h3>
<p>Aliases: <code>/cphi</code>, <code>/healthindicators</code>, <code>/phi</code>, <code>/customhealth</code></p>
<ul>
  <li><code>/cphi</code> or <code>/cphi config</code> — Open the in-game settings screen</li>
  <li><code>/cphi toggle</code> — Toggle health indicators ON / OFF</li>
  <li><code>/cphi preset &lt;hearts|compact|bar|numeric|lifesteal&gt;</code> — Change visual preset</li>
  <li><code>/cphi position &lt;above|below&gt;</code> — Change nametag position</li>
  <li><code>/cphi texture &lt;vanilla|hardcore|unicode&gt;</code> — Switch heart style</li>
  <li><code>/cphi maxrows &lt;1-5&gt;</code> — Set max stacked heart rows (default: 3)</li>
  <li><code>/cphi distance &lt;4-64&gt;</code> — Set render distance in blocks</li>
  <li><code>/cphi status</code> — Show current configuration summary</li>
  <li><code>/cphi help</code> — View command reference</li>
</ul>

<hr/>

<h2>📦 Installation & Requirements</h2>
<ul>
  <li><strong>Minecraft Version:</strong> 26.3 Snapshot</li>
  <li><strong>Java Runtime:</strong> Java 25</li>
  <li><strong>Mod Loader:</strong> Fabric Loader 0.18.4+</li>
  <li><strong>Fabric API:</strong> Required</li>
  <li><strong>Mod Menu:</strong> Supported (Optional)</li>
</ul>

<p>Simply drop <code>customizable-player-health-indicator-1.0.0.jar</code> into your <code>.minecraft/mods</code> folder and launch the game!</p>
```

---

## 📤 File Upload Details (For the "Files" Tab)

When uploading your `.jar` file to CurseForge:

- **File to Upload**: `26.3/build/libs/customizable-player-health-indicator-1.0.0.jar`
- **Display Name**: `Customizable Player Health Indicator v1.0.0 (Fabric 26.3)`
- **Release Type**: `Release`
- **Supported Minecraft Versions**: Select `26.3` (or latest snapshot)
- **Mod Loaders**: Select `Fabric`
- **Java Version**: `Java 25`
- **Changelog**:
  ```markdown
  ### Customizable Player Health Indicator v1.0.0 (Minecraft 26.3)
  
  - Initial public release!
  - Stacked Multi-Row Hearts (10 hearts per row) with left-aligned columns for high-health Lifesteal players.
  - Authentic 9x9 vanilla HUD heart sprites with specular highlights.
  - 5 High-Contrast Visual Presets (Classic Hearts, Compact, Health Bar, Minimal Numeric, Lifesteal).
  - Full Golden Apple (+4 HP) and Enchanted Golden Apple (+16 HP) absorption tracking.
  - Unclamped health support and adaptive max-health memory cache for Lifesteal SMPs.
  - Throttled scoreboard fallback for public competitive servers.
  - In-game responsive 2-column settings menu (Mod Menu compatible).
  - Keybindings (F12, 0) and full client command suite (/cphi, /healthindicators, /phi, /customhealth).
  ```
