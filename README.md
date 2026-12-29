# Big Beacons — NeoForge 1.21.1

NeoForge source port of **Big Beacons 1.2.7**, based on the uploaded Fabric 1.21.1 JAR and the upstream author's 1.21.1 source.

## Target
- Minecraft: 1.21.1
- NeoForge: 21.1.267
- Java: 21
- Mod ID: `bigbeacons`

## Preserved behavior
- Reuses the original `bigbeacon.png` GUI texture from the supplied Fabric JAR.
- Restores the expanded Beacon screen with Primary, Secondary, and Tertiary Power panels and the original button/label placement.
- Moves the payment slot outside the visible screen and bypasses the payment-item check, so selecting beacon powers does not consume or require an ingot.
- Expands the beacon pyramid level limit from 4 to 16.
- Keeps the eight original effect groups: Speed/Haste, Resistance/Jump Boost, Strength, Regeneration, Fire Resistance, Saturation, Absorption, and Luck.
- At level 10, matching primary and secondary powers also grant the primary effect at amplifier 2 (level III).
- At level 16, players with this mod installed receive the custom Flight effect. The custom effect is hidden from the inventory and the HUD, as in the original design.
- Luck adds to Looting and Fortune calculations.
- Uses NeoForge payload registration and client-extension events for tasks that do not need mixins.

## Beacon structure note
The supplied upstream source raises the maximum level of a **single beacon pyramid** to 16. It does not contain a mechanic that merges ten separate beacon blocks into one beacon using a 34×37 ore-block rectangle. That additional multi-beacon merge mechanic is not included in this port.

## Build
Use Java 21 and Gradle 8.10.2:
```bash
gradle --no-daemon clean build
```
The GitHub Actions workflow at `.github/workflows/build.yml` performs this build and uploads the resulting JAR as an Actions artifact.

## Attribution and license
Original mod: Big Beacons by ColdLavaLamp. The original JAR contains the GPL-3.0 license text; it is retained as `LICENSE_bigbeacons`. This port also uses the original GUI and effect texture assets.

## Validation status
The source, resource paths, JSON, and mod metadata have been statically checked. A local Gradle build and in-game client/server test were not run in this environment, so this source package must not be treated as a verified compiled JAR yet.


Source project was pushed to the repository; the Actions workflow runs on the next push or manual dispatch.
