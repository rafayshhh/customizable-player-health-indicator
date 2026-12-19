# Contributing

## Build and test

Use JDK 25 for Fabric 26.3. From the repository root in PowerShell, run

```powershell
cd 26.3
.\gradlew.bat clean build
```

The wrapper runs the configured tests and writes the mod JAR to `build/libs/` in the Gradle project.

Check player targets, absorption and missing scoreboard values. Preserve the existing command and config keys.
