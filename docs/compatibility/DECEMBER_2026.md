# Development baseline — 2026-12-17

> [常速实机对照、修正结果与生命周期实测](VISUAL_LIFECYCLE_ZH.md) · [按法术筛选](VISUAL_SAMPLES_ZH.csv)。此前批次的结果保留作历史基线。

The [fixture lock](../../gradle/compat-test-lock.json) records the exact filenames,
CurseForge project and file IDs and SHA-256 digests for both loaders. The runtime
versions and declared dependencies of upgraded spell providers are appended to
[releases.json](releases.json); previous audited versions remain supported.

## Release checks

| Source | Forge 1.20.1 | NeoForge 1.21.1 |
| --- | --- | --- |
| [Forge Maven](https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml) / [NeoForge Maven](https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml) | 47.4.4 → 47.4.29 | 21.1.248 → 21.1.268 |
| [Iron's Spellbooks](https://code.redspace.io/releases/io/redspace/irons_spellbooks/maven-metadata.xml) | 3.16.3 → [3.16.4](https://www.curseforge.com/minecraft/mc-mods/irons-spells-n-spellbooks/files/9702213) | 3.16.3 → [3.16.4](https://www.curseforge.com/minecraft/mc-mods/irons-spells-n-spellbooks/files/9702219) |
| [Iron's Lib](https://code.redspace.io/releases/io/redspace/irons_lib/maven-metadata.xml) | 2.1.0 → 2.5.0 | 2.1.0 → 2.5.0 |
| [Ponder](https://maven.createmod.net/net/createmod/ponder/) | 1.0.92 | 1.0.87 → 1.0.92+mc1.21.1 |
| [Flywheel](https://maven.createmod.net/dev/engine-room/flywheel/) | 1.0.0-215 → 1.0.6 | 1.0.6 → 1.0.7 |
| [GeckoLib](https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/software/bernie/geckolib/) | 4.8.4 → 4.8.6 | 4.9.2 → 4.9.6 |
| [Curios](https://maven.theillusivec4.top/top/theillusivec4/curios/curios-neoforge/maven-metadata.xml) | 5.14.1 (6418456) | 9.5.1 → 9.6.1 |
| [Player Animator](https://maven.kosmx.dev/dev/kosmx/player-anim/player-animation-lib-forge/maven-metadata.xml) | 1.0.2-rc1+1.20 (4587214) | 2.0.4+1.21.1 |
| [AppleSkin](https://www.curseforge.com/minecraft/mc-mods/appleskin/files/all) | 2.5.1 (4770828) | 3.0.9 (7854442) |

For CurseForge fixtures, matched the MC and loader tags in the public file index
(`https://api.cfwidget.com/<project>`), then fetched actual release JARs from
ForgeCDN and checked internal metadata and runtime behavior. CurseForge file URLs
use `https://www.curseforge.com/minecraft/mc-mods/<slug>/files/<file>` from the lock.
The index can lag. NeoForge Legendary 0.4.0 and Cataclysm Spellbooks 1.1.15 are
tagged beta; included after testing the exact builds. Wind's NeoForge file is
tagged 1.21 and runs on 1.21.1. Deprecated T.O for NeoForge stays excluded.

| Development fixtures | Forge | NeoForge |
| --- | --- | --- |
| Wind's / Legendary / Legendary Monsters | 1.0.3 / 0.4.1 / 2.2.4 | 1.0.5 / 0.4.0 / 2.2.4 |
| Cataclysm Spellbooks / Cataclysm / Lionfish / AzureLib | 1.2.9 / 3.31 / 3.0 / 3.2.13 | 1.1.15 / 3.33 / 3.1 / 3.2.11 |
| Familiars / FamiliarsLib | 4.1.2 / 1.11 | 5.1 / 2.1 |
| Geomancy / GTBC Spell Lib / Mowzie's | 2.0.0 / 3.0.0 / 1.8.2 | 1.1.0 / 2.2.0 / 1.8.2 |
| Darker Magic / Deeper and Darker | 1.4.0 / 1.3.3 | 1.3.3 / 1.4.1 |
| Alex's Caves Spellbooks / Alex's Caves / Citadel | 1.2.0 / 2.0.2 / 2.6.3 | 1.2.1 / 2.0.10 / 2.7.1 |
| Illage / Respillaged | 1.5.0 / 1.2.8 | — |
| T.O / Apothic Attributes / Placebo | 7.2.0 / 1.3.7 / 8.6.3 | — |
| BielGG / Patchouli | 1.7-2-Hotfix2 / 85 | — |
| GTBC Spellbooks / Ace's Spell Utils | — | 3.0.0 / 1.2.7.5 |
| Hazen / HazenTouvelib / Caelus / Prometheus / Cobweb | — | 1.4.0.14 / 1.0.14 / 7.0.1 / 1.2.5 / 1.4.0 |

Forge Geomancy 2.0.0 failed at construction against Spell Lib 3.2.0 because
`com.gametechbc.spelllib.item.AdvancedEchoCurio` is missing. Confirmed that
3.1.0, 3.1.1 and 3.1.2 only ship `AdvancedEchoCurioLegacy`. Use [3.0.0](https://www.curseforge.com/minecraft/mc-mods/gtbcs-spelllib/files/9729885)
in `all` and `geomancy`. T.O 7.2.0 now requires Cataclysm 3.31 and Spell Lib
≥2.2.0. Its separate `traveloptics` profile uses 3.2.0, Cataclysm 3.31 and
Lionfish 3.0; do not mix two Spell Lib versions. BielGG is isolated due to patch
ownership. NeoForge Legendary Monsters still has placeholder metadata; 21.1.268
accepted it in the real client.

## Behavioral checks

Before updates, Fireball and Wind's Iron Slash both completed on each loader.
The new profiles were run serially in isolated, freshly created flat worlds.
All numbers are selected max-level cases, not a rerun of October's full matrix.

- Forge `smoke,traveloptics` off: **Rift of the Waning Moon** and **Descent of Decay**
  failed; Blood Howl, Fireball and Iron Slash completed. The two new rules match
  exact IDs/classes in [7.2.0](https://www.curseforge.com/minecraft/mc-mods/to-tweaks-irons-spells/files/9588270).
  `RiftOfWaningMoonSpell.checkPreCastConditions` requires Lament of the Moon with
  100 Luna; the adapter calls `ElementalFuelManager.setLuna` on a temporary stack.
  `DescentOfDecaySpell` requires Reckoning of the Eternal Hunger. On: **5/5**.
- Forge `all,smoke`: **8/8**, including Default Note, Geyser, Thoth's Witness,
  Geo Conductor and Iron Slash. Handemic, Spirits Chosen and Venomous Reborn
  complete without adapters on Illage 1.5.0. The safety restrictions only apply
  to the old 1.1.0 release with the missing `OwnerGetter` API.
- NeoForge `familiars,legendary,smoke` off: Geyser, Energy Beam and Switcheroo
  failed; Fireball, Iron Slash and Annihilation Beam completed. On: **6/6**.
  Annihilation Beam stays generic; it accepts COMMAND. NeoForge `all,smoke`:
  **5/5** (Rewire, Geo Conductor, Reversal, Dazzling Obliteration, Iron Slash).
- Both loaders: `smoke,wind` with the following probes exercises missing Legendary,
  missing provider class, partially constructed provider, failed factory, changed
  callback ABI, ordinary exception, duplicate-call quarantine, surviving sibling,
  explicit registry identity and wrapped fatal propagation. The UI probe hides
  and restores the left information with Q, toggles looping twice via the status,
  opens search via the spell icon, types `f`, closes the browser and scrolls
  the information down and back up. Both
  clients completed Fireball, Echoing Strikes and Iron Slash (3/3 each).
- With Legendary installed, both loaders completed Fireball, Flame Eater and
  Iron Slash (3/3 each) with the master disabled and again with only Legendary
  disabled. JVM class-load traces showed the dispatch entry point and, on Forge,
  the Mixin gate, but no optional providers or support adapters in either run.
- Forge `cataclysm,smoke`: **3/3** (Thoth's Witness, Rewire, Iron Slash).
  `bielgg,smoke`: **0 cases started**. With the competing patch yielded,
  BielGG 1.7-2-Hotfix2 read a config value before load in
  `LightweightConfig.unstableEnabled:276` during Forge client startup. Keep
  this profile separate. This is a development runtime observation.

`build verifyCompatTestRuntime -PcompatTestProfile=all,smoke` resolved 19 Forge
and 24 NeoForge fixtures. `build -PcompatTestProfile=none` also passed on Java
17 and 21 respectively. The bundled JARs include Ponder and Flywheel, not the
development probes. The Gradle test source sets are empty; the checks above
use the game clients and the separate smoke report checker.

The browser indexes and sorts once per menu, filters on query changes, caches
the count and skips drawing off-screen rows. The left column builds no stats
while hidden and refreshes at most every four ticks while visible unless
invalidated. Rule lookup reuses the session's spell and caches failed factories.
The UI probe exercised these paths; no FPS comparison was made.

```sh
./gradlew runClient -PcompatTestProfile=smoke,wind -PcompatSmoke=true -PcompatAutoWorld=true -PcompatSmokeExit=true -PcompatAdapterProbe=true -PcompatUiProbe=true -PcompatSpells=irons_spellbooks:fireball,irons_spellbooks:echoing_strikes,wind_spellbooks:iron_slash
node tools/compat/check-smoke-results.mjs run/compat/smoke+wind-on
```

Use the fault injection probe only with this profile, master enabled and Legendary
absent. The runner is development-only. A completed case records real casting and
projected entities, not full visual equivalence. Large T.O effects can exceed the
default framing. Dedicated servers and installed modpacks were not exercised.
