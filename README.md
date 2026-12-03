# SL Clint - A optimization mod made by SOLO
Minecraft 26.2 | Fabric | client-side | Java 25

## Menu
Right Shift (in-game) opens the menu. Hold C = zoom. Config: .minecraft/config/slclient.properties

## Build (easiest, no PC needed): GitHub Actions
1. Create a GitHub repo, upload ALL files of this folder (keep .github/workflows/build.yml).
2. Open Actions tab -> "build" -> wait ~3 min -> download artifact "sl-clint" (contains sl-clint-1.0.0.jar).

## Build on PC
Install JDK 25 + Gradle 9.5, then:  gradle build   -> build/libs/sl-clint-1.0.0.jar

## Install
1. Install Fabric Loader (0.19.3+) for Minecraft 26.2.
2. Put in mods/ : sl-clint-1.0.0.jar + Fabric API 0.154.2+26.2 (+ optional Sodium, Lithium, FerriteCore, EntityCulling, ImmediatelyFast, ModernFix).
3. Launch with Java 25.

## Mobile launcher JVM args (PojavLauncher / Zalith / FCL, 6GB device)
-Xms1G -Xmx2G -XX:+UseG1GC -XX:MaxGCPauseMillis=30 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:G1NewSizePercent=30
Then in SL Clint menu: Presets -> "Mobile Heat Saver".
