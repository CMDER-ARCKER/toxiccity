TOXIC CITIES  (Forge 1.20.1)
============================
Toxic gas for the Lost Cities dimension. Gas drains the filters on the Fieldframe M50 gas mask.
With no mask, or empty filters, you get hurt. Adds a Gas Detector.

BUILD
1. Install JDK 17 (Eclipse Temurin 17 from adoptium.net).  Check:  java -version  -> shows 17
2. Open a terminal in this folder.
   Windows:  gradlew.bat build
   Mac/Linux: chmod +x gradlew   then   ./gradlew build
3. Wait for BUILD SUCCESSFUL (first run downloads a lot, several minutes).
4. Your mod is build/libs/toxiccities-1.0.0.jar

INSTALL
Put the jar in the mods folder of your Forge 1.20.1 profile (Modrinth: profile -> Content -> add file).
Needs Fieldframe for the mask to work. Lost Cities is what the gas is for.

CONFIG  (appears after first launch: config/toxiccities-common.toml)
Gas dimensions, street level, how deep "dense" and "toxic" start, filter drain speed, damage.

TEST
 /gamemode survival      (creative and spectator players are immune)
 /execute in lostcities:lostcity run tp @s ~ 80 ~
Craft the Gas Detector (iron, copper, comparator, redstone) and hold it.
