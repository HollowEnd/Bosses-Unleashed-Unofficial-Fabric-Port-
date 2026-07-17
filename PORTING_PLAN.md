# Bosses Unleashed: Forge-to-Fabric 1.20.1 Porting Plan

## Baseline and scope

- Upstream: <https://github.com/min2222/Bosses-Unleashed>
- Reviewed revision: `6f31498df6824fc3c945b21bd66e8d084e360880` (`main`)
- Original author: **min01**
- Original package and mod id: `com.min01.unleashed` / `bossesunleashed`
- Declared upstream license: **GPLv3**
- Upstream baseline: `gradlew build` succeeds with Java 17 (no test sources are present).
- Port target: Fabric Loader on Minecraft 1.20.1, retaining Mojang mappings so that the large vanilla-facing gameplay implementation can stay close to upstream.

The repository contains 122 Java files (about 15,000 lines), 92 client assets, 15 data-pack resources, and no external gameplay library. The current upstream revision itself contains several explicit TODOs and orphaned Brute goal classes; those pre-existing incomplete areas are not treated as Fabric regressions. They will remain source-compatible and will not be deleted or falsely represented as finished upstream features.

**Status:** all six stages are implemented and verified. See [PARITY_REPORT.md](PARITY_REPORT.md) for the final compatibility decisions and test record.

## Feature inventory to preserve

1. **Celestial Jellyfish encounter**
   - Boss entity, clone phases, dash/rewind logic, celestial orbs and beams, wormholes and black holes.
   - Celestial Field dimension, biome/noise settings, saved encounter state, respawn behavior, and build restriction.
   - Custom boss bar, particles, sounds, post-processing shaders, trails, camera shake, armor, jelly/core loot, crafting recipes, and umbrella traversal/combat behavior.
2. **The Mad Lumberjack encounter**
   - Boss entity, custom navigation and animation goals, axe/shotgun/grab/smash/sweep behavior, block destruction, bear traps, boss bar, hut structure and structure piece.
   - Associated spawn egg, textures/models, and crafting components.
3. **Shared systems**
   - Entity animation synchronization, custom Vec3 tracked-data serialization, five bidirectional/clientbound messages, player dash state, custom rendering layers, dimension effects, tags, localized text, and resource-pack shader decryption support.
4. **Repository content**
   - All existing textures, models, shaders, sounds, recipes, loot, tags, worldgen JSON, and the structure NBT remain in the distributable JAR unless a path must be renamed for Fabric compatibility.

## Forge-to-Fabric compatibility map

| Forge facility | Fabric implementation |
| --- | --- |
| `@Mod` and mod event bus | `ModInitializer` and `ClientModInitializer` entrypoints |
| `DeferredRegister` / `RegistryObject` | Vanilla `Registry.register` with a small local holder preserving `.get()` call sites |
| Forge entity data serializer registry | Fabric tracked-data handler registry |
| `SimpleChannel` / packet distributor | Fabric play networking with explicit packet identifiers and main-thread handlers |
| Player capability | Player mixin-backed persistent dash component, NBT serialization, clone copy, and tracking/self synchronization |
| Forge config spec | Dependency-free TOML-compatible config loader with the same file name, keys, defaults, and range clamping |
| Entity attributes/renderers/particles | Vanilla entity registration plus Fabric attribute and client rendering/particle registries |
| Lifecycle and interaction events | Fabric lifecycle/interaction callbacks where equivalent |
| Missing explosion/spawn/camera/player-render hooks | Narrow, documented Mixins at the equivalent vanilla call sites |
| Forge spawn packets | Fabric entity networking (`EntitySpawnPacket` support) |
| Forge client item extensions | Fabric armor renderer plus humanoid-model Mixins for the umbrella arm pose |
| Forge boss overlay event | Boss-health-overlay Mixin that replaces only mapped custom boss bars |
| Dimension effects/reload listeners | Fabric dimension rendering and resource-loader APIs |
| Access transformer | Fabric access widener for the same Entity/PostChain members |
| Forge registries lookup | Vanilla built-in registry lookup |
| Forge mob-griefing hooks | Vanilla `mobGriefing` game-rule checks and block-destruction semantics |

## Staged implementation

### Stage 1 — Fabric foundation and legal metadata

- Replace ForgeGradle with Fabric Loom, Fabric Loader, Fabric API, Java 17, and Mojang mappings.
- Add `fabric.mod.json`, Fabric entrypoints, an access widener, and Fabric-compatible Mixin metadata.
- Add the complete GPLv3 license text, modification notice, original author/team/art credits, third-party acknowledgements, and source-availability directions.
- Preserve the original Git history and make the unofficial nature of the port explicit.
- Gate: Gradle resolves the Fabric toolchain and reaches Java compilation.

### Stage 2 — Registries, configuration, resources, and world content

- Port entity, item, creative tab, particle, sound, tracked-data serializer, structure, and structure-piece registration.
- Replace Forge spawn eggs with vanilla/Fabric equivalents while retaining colors and entity types.
- Port configuration without introducing a required config-library dependency.
- Change the Forge `bosses` tag namespace to the conventional shared `c` namespace while retaining a compatibility copy if useful.
- Verify every asset/data file is packaged and every JSON/NBT resource parses or loads under 1.20.1.
- Gate: resource processing and common-source compilation succeed.

### Stage 3 — Networking and persistent player state

- Port all five packet payloads and preserve directions, encoding, validation, and client-thread scheduling.
- Replace the dash capability with persistent per-player state exposed through a mixin interface.
- Synchronize to the owning player and tracking players; copy state across respawn where appropriate.
- Preserve existing animation position-array and boss-bar synchronization.
- Gate: dedicated-server classes contain no accidental client references; packet registration succeeds at startup.

### Stage 4 — Server gameplay and world hooks

- Register boss attributes and reproduce player ticking, entity-load behavior, death/respawn behavior, dimension block-placement restrictions, and explosion immunity.
- Reproduce the natural End-highlands Enderman-to-wormhole substitution with a targeted spawn hook carrying the original spawn reason.
- Preserve saved-data, dimension, structure placement, boss AI, projectiles, block destruction, loot, and crafting.
- Gate: headless dedicated server reaches a stable startup; targeted tests cover config/state serialization and registry/resource invariants.

### Stage 5 — Client rendering and effects

- Register models, renderers, particles, item predicates, armor rendering, dimension effects, and resource reload listeners.
- Port custom armor layers, umbrella arm pose, dash player transform, camera shake, custom boss bars, shader effects, trails, and post chains.
- Replace reflection/Forge resource wrappers with Fabric/vanilla-safe resource handling while keeping encrypted shader resource support when such a pack is present.
- Gate: client reaches the title screen with no Mixin or resource-reload errors; a development world can load both registered bosses/entities.

### Stage 6 — Verification and parity report

- Run `clean build`, unit tests, Mixin validation, resource checks, and a headless dedicated-server smoke test.
- Run a client startup smoke test and inspect the log for registry, shader, model, and networking failures.
- Compare registered identifiers and packaged resources against the upstream inventory.
- Document exact substitutions and any runtime behavior that cannot be made byte-for-byte identical on Fabric; no feature is removed solely to satisfy compilation.

## Known high-risk areas and closest-practical replacements

- **Forge-only event cancellation:** Fabric does not expose every Forge event. Equivalent vanilla call-site Mixins are preferred over dropping behavior.
- **Custom arm-pose enum extension:** the Fabric replacement applies the same transform from `HumanoidModel` rather than adding a Forge enum value.
- **Forge delegated encrypted resources:** Fabric has no `DelegatingPackResources` type. Decryption will be detected by the resource header instead of Forge pack-wrapper class identity.
- **Natural spawn replacement:** the hook must retain the `MobSpawnType.NATURAL` condition; a generic entity-load callback alone is insufficient because it could affect chunk reloads.
- **Custom post-processing:** internal `PostChain` access is retained through an access widener. Client startup and resource reload are mandatory acceptance tests.
- **Upstream TODOs:** phase 2/3 Lumberjack goals, reload/eating/roar comments, and unregistered Brute goal classes are upstream incompleteness, not port features to erase or silently fabricate.

## Definition of done

The port is complete when the Fabric JAR builds for Minecraft 1.20.1, loads on both client and dedicated server, retains all upstream registered content and packaged resources, preserves GPLv3 and all identified upstream and third-party credits, and has a written parity report for every non-identical Fabric substitution.
