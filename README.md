# Iron's Spell Scroll Ponder

> [常速实机对照、修正结果与生命周期实测](docs/compatibility/VISUAL_LIFECYCLE_ZH.md) · [按法术筛选](docs/compatibility/VISUAL_SAMPLES_ZH.csv)。此前批次的结果保留作历史基线。

Iron's Spell Scroll Ponder adds an interactive spell preview to scrolls from
[Iron's Spells 'n Spellbooks](https://www.curseforge.com/minecraft/mc-mods/irons-spells-n-spellbooks).
Hover a valid spell scroll and hold Ponder's configurable key (`W` by default)
to open a live preview.

Instead of maintaining a hand-authored scene for every spell, the mod casts the
selected spell on a server-side simulated player in an isolated preview
dimension. Entities, blocks, particles, sounds, cast state, and selected Iron's
Spellbooks client packets are projected into a Ponder virtual level. This gives
built-in spells and many add-on spells a useful preview without per-spell scene
code.

See the [December dependency and compatibility report](docs/compatibility/DECEMBER_2026.md)
for current fixture versions, real-client results and exclusions.

## Add-on Compatibility

Most Iron's Spellbooks add-ons work automatically because this mod discovers
their registered spells through `SpellRegistry` and executes the real spell on
a server-side simulated player. It then projects the resulting entities,
particles, sounds, block changes, cast state, and reviewed visual packets into
the Ponder scene. An ordinary add-on spell that uses Iron's standard casting and
world APIs does not need a dedicated integration.

### Experimental complex-spell adapters (1.1.0)

Optional integrations add follow-up actions for selected spells from Legendary,
Cataclysm Spellbooks, T.O Magic (Forge), Alshanex's Familiars, Hazen 'n
Stuff (NeoForge), GTBC's Spellbooks (NeoForge), Geomancy Plus and Alex's Caves
Spellbooks. Ordinary spells keep using the generic preview. No add-on becomes
a required dependency.

This feature is **disabled by default**. Set `experimental.enabled = true` in
`config/iss_ponder-common.toml` and restart to opt in. Each add-on also has its
own `experimental.addons.<modid>` switch. Disabled providers are not loaded;
unknown add-on versions are skipped, and matching rules are guarded against
runtime/linkage failures. Explicit adapters registered by add-on authors win.
These guards cannot repair arbitrary exceptions in the add-on's own spell code.

Forge also offers a separate, default-off `experimental.cataclysmLegacyPatch`
for Cataclysm Spellbooks 1.2.9 with Cataclysm 3.31. It requires the master switch,
is skipped when BielGG's Spells is installed, and does not exist on NeoForge.
See the [compatibility guide](docs/compatibility/README.md) for the exact audited
versions, configuration, startup recovery instructions and limitations;
[SPELL_AUDIT.md](docs/compatibility/SPELL_AUDIT.md) records individual spell
reviews. Real-client registry smoke runs and remaining upstream restrictions
are recorded in the development guide; complete visual/mechanical and
dedicated-server verification is still required. T.O's deprecated 1.21.1 release is
not included in the supported experimental profiles.

For opt-in development dependencies, isolated add-on profiles and a real-client
preview runner, see [Development testing](docs/compatibility/DEVELOPMENT_TESTING.md).
These fixtures are not release dependencies. The guide separates actual
rendered-complete cases, blocked cases and outstanding visual review;
compilation alone does not certify demonstrations.

### Integration API for add-on authors

Complex spells may require an adapter when their important behavior happens
after the initial cast, such as a recast, a later physical attack, an effect
removal callback, or another gameplay interaction. Add-on authors can register a
server-side `SpellPreviewAdapter` during common initialization:

```java
SpellPreviewAdapters.register(
        ResourceLocation.fromNamespaceAndPath("your_mod", "complex_spell"),
        new SpellPreviewAdapter() {
            @Override
            public void onCastCompleted(SpellPreviewContext context) {
                // Prepare any state required by the follow-up demonstration.
            }

            @Override
            public Action tickAfterCast(SpellPreviewContext context) {
                if (context.ticksSinceLastCast() == 12) {
                    context.performPhysicalAttack(1.0F);
                }
                return context.ticksSinceLastCast() >= 20 ? Action.COMPLETE : Action.WAIT;
            }
        });
```

The adapter lifecycle also provides `primaryTargetType` for spells that require
a specific target, `initialBlocks` for origin-relative scene structures,
`onSceneReady`, `beforeCast`, `beforeRecast`, and `onSessionClosed`. Override
`castSource` only when normal validation requires a source other than COMMAND
(for example, a book-exclusive spell with its required Curios book equipped).
`SpellPreviewContext`
exposes bounded helpers for common interactions. Return `false` from
`allowsSimulation` for spells that cannot be isolated safely, such as persistent
portals or cross-dimension travel. Custom client-only packets are not
automatically trusted: prefer standard entity, particle, sound, and block APIs,
or contribute a narrowly reviewed projection handler for that packet. See
[`SpellPreviewAdapter`](src/main/java/com/p1nero/iss_ponder/api/SpellPreviewAdapter.java)
and [`SpellPreviewContext`](src/main/java/com/p1nero/iss_ponder/api/SpellPreviewContext.java)
for the complete API.

## Features

- Hold the normal Ponder key while viewing a scroll tooltip to open the preview.
- Display spell name, description, school, rarity, level, cast type, mana cost,
  cooldown, spell power, unique statistics, and observed target damage.
- Render a `7 x 11` checkerboard with one zombie by default. Adapters can replace
  it or request two secondary targets via `needsSecondaryTargets()` for chain attacks.
  Observed damage sums server health decreases on these targets since the last
  start, replay or switch. Healing resets the baseline without undoing prior hits.
- Play once on open or spell change, then hold the final frame. Play starts
  looping; Pause freezes just your demonstration, not the game.
- Browse enabled spells by school, search them, and switch the active preview.
- Rotate, pan, and zoom the Ponder-style scene.
- Show server-synchronized cast progress for charged and continuous spells.
- Run spell logic on the server while keeping the real player in place.
- Bundle Ponder and Flywheel inside the distributable JAR.

## Requirements

This branch targets:

- Minecraft `1.21.1`
- NeoForge `21.1.268` (development baseline; dependency metadata remains permissive)
- Iron's Spells 'n Spellbooks `1.21.1-3.16.4 (development baseline; dependency metadata remains permissive)`
- Java `21`

Ponder `1.0.92+mc1.21.1` and Flywheel `1.0.7` are packaged with Jar-in-Jar and do not
need to be installed separately. Iron's Spellbooks and its normal runtime
dependencies are still required. Install this mod on both the client and server.

## Usage

1. Open an inventory screen and hover a valid Iron's Spellbooks scroll.
2. Hold the Ponder key shown in the tooltip.
3. Drag or scroll over the right-hand scene to rotate or zoom; use WASD, Space and Shift to pan.
4. Scroll over the left text for more stats. The drop key (normally Q) hides or restores the text.
5. Click the spell icon to search, or press Left / Right to switch spells.
6. Click Play/Pause, click the cast status, or press P. Play resumes in a loop.
   After 60 seconds of server pause time, Play restarts instead. R / Down
   replays from the beginning without enabling a loop on its own.
7. Press Escape, the inventory key or the Ponder close button to end the session.

The Ponder key can be changed in Minecraft's key bindings.
The generated `config/iss_ponder-client.toml` file provides
`tooltip.showScrollSpellDescription`; set it to `false` to stop adding the
spell's guide description to scroll tooltips without disabling the preview
prompt.

## Safety and Compatibility

Spell code is executable mod code, so automatic compatibility can never be
absolute. The preview limits a cast sequence to 400 ticks and isolates each player in a
distant cell of `iss_ponder:spell_preview`. The built-in `pocket_dimension`,
`recall`, and `portal` spells are information-only because they can change
dimensions or persistent world state.

Add-on spells that depend on a biome, structure, block interaction, real player
inventory, or a second gameplay action may need a dedicated adapter. Custom
client packets also require explicit review before they are replayed in the
virtual level.

The project includes dedicated follow-up adapters for multi-stage, recast,
reactive defense, and subsequent-projectile mechanics. See
[SPECIAL_SPELLS.md](SPECIAL_SPELLS.md) for the test matrix and
[TECHNICAL_NOTES.md](TECHNICAL_NOTES.md) for the verified architecture, source
references, and upgrade checklist.

## Development

The `1.21.1` branch uses ModDevGradle `2.0.143`, Gradle `8.11.1`, Parchment
`2024.11.17`, and Java `21`:

```text
./gradlew build
./gradlew runClient
```

The release artifact is `build/libs/iss_ponder-neoforge1.21.1-1.1.0.jar`.

## License

The mod's current metadata declares **All Rights Reserved**. Bundled dependencies
retain their own licenses; Ponder is distributed under the MIT License.
