# Big Beacons — NeoForge 1.21.1

NeoForge source port of **Big Beacons 1.2.7**, based on the uploaded Fabric 1.21.1 JAR and the upstream author's source.

## Target
- Minecraft: 1.21.1
- NeoForge: 21.1.268
- Java: 21
- Mod ID: `bigbeacons`

## Beacon power progression

The port preserves the original 1.2.7 effect order and tier unlocks:

| Pyramid level | Available power |
|---:|---|
| 1 | Primary: Speed I or Haste I |
| 2 | Primary: Resistance I or Jump Boost I |
| 3 | Primary: Strength I |
| 4 | Secondary: Regeneration I, or select the same Primary power to upgrade it to level II (for example Haste II) |
| 5 | Primary: Regeneration I |
| 6 | Primary: Fire Resistance I |
| 7 | Primary: Saturation I |
| 8 | Primary: Absorption I |
| 9 | Primary: Luck I |
| 10 | When Primary and Secondary match, the Primary effect is upgraded to level III |
| 16 | Grants the special Flight effect to players with the mod installed |

Levels 1–9 use Minecraft's normal beacon effect application. The port extends the effect-choice list and unlock tiers, then adds the original level-10 level-III upgrade and level-16 Flight behavior. Luck also adds levels to Fortune and Looting, matching the original mod behavior.

## Gamerules

The original Flight toggle is preserved:

```mcfunction
/gamerule beaconFlight true
/gamerule beaconFlight false
```

It defaults to `true`. Setting it to `false` disables the level-16 Flight effect without affecting the other Beacon powers.

## Preserved behavior
- Reuses the original `bigbeacon.png` GUI texture.
- Restores the expanded Beacon screen with Primary, Secondary, and Tertiary Power panels and the original button/label placement.
- Replaces only the Beacon screen background texture; vanilla button sprites remain vanilla.
- Moves the payment slot outside the visible screen and bypasses the payment-item check, so selecting beacon powers does not consume or require an ingot.
- Expands the maximum pyramid level from 4 to 16.
- Keeps the eight original primary effect groups in their original order.
- Keeps Luck's Fortune and Looting bonuses using NeoForge's gameplay enchantment APIs.
- Sends the custom Flight effect only to clients with Big Beacons installed, preserving vanilla-client compatibility.
- Uses automatic mod-bus detection for the client-only effect display extension.

## Structure note

The upstream source raises the maximum level of a **single beacon pyramid** to 16. It does not contain a mechanic that merges ten separate beacon blocks into one beacon using a 34×37 ore-block rectangle. That additional multi-beacon merge mechanic is not included in this port.

## Build

Use Java 21 and Gradle 8.10.2:

```bash
gradle --no-daemon clean build
```

The GitHub Actions workflow at `.github/workflows/build.yml` builds the mod and uploads the resulting JAR as an Actions artifact.

## Attribution and license

Original mod: Big Beacons by ColdLavaLamp. The uploaded original JAR contains the GNU GPL v3 license text; it is retained as `LICENSE_bigbeacons`. This port also uses the original GUI and effect texture assets.

## Validation status

The source changes are pushed to the repository. A successful GitHub Actions build checks compilation; an in-game client/server test is still required to confirm every effect tier in your Minecraft instance.
