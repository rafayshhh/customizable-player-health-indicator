# Shhh Player Health Indicators

See player health and absorption above or below name tags using the values the server shares.

[**Download on CurseForge**](https://www.curseforge.com/minecraft/mc-mods/customizable-player-health-indicator)

![Health displayed above the player in third person](docs/images/player-health.jpg)

## Installation

For **Fabric 26.3**, open [GitHub release v1.0.0](https://github.com/rafayshhh/customizable-player-health-indicator/releases/tag/v1.0.0%2Bmc26.3) and select `customizable-player-health-indicator-1.0.0+mc26.3.jar` under **Assets**.

| Minecraft Java | Loader | Required mods | Optional |
| --- | --- | --- | --- |
| 26.3 · Java 25 | Fabric 0.20.1+ | [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) for 26.3 | Mod Menu |

Close Minecraft, put the JARs in your Fabric profile’s `mods` folder and launch that profile. Install on the client only.

## Check a player’s health

1. Join a world where health overlays are permitted. Look at another player or use the third-person self display.
2. Press **0** and choose a position above or below the name tag. Choose **Lifesteal** to see hearts and HP together.
3. Press **F12** to hide or show the display. With absorption enabled, a golden apple adds gold hearts alongside ordinary health.

If values look wrong, compare them with the server’s scoreboard. A server can hide or replace health data. The overlay cannot recover missing values.

For creatures and bosses, use [Shhh Mob Health Bars](https://www.curseforge.com/minecraft/mc-mods/customizable-mobs-health-indicator).

Both health mods use **F12** and **0** on Fabric 26.3. In **Options → Controls → Key Binds**, search for “health” and give one mod two unused keys.

## Build and test

Use JDK 25 for Fabric 26.3. From the repository root in PowerShell, run

```powershell
cd 26.3
.\gradlew.bat clean build
```

The wrapper runs the configured tests and writes the mod JAR to `build/libs/` in the Gradle project.

[Report an issue](https://github.com/rafayshhh/customizable-player-health-indicator/issues) · [MIT license](LICENSE)
