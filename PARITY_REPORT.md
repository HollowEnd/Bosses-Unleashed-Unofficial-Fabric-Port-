# Fabric 1.20.1 Port Parity Report

## Result

The upstream revision `6f31498df6824fc3c945b21bd66e8d084e360880` has been ported from Forge to Fabric for Minecraft 1.20.1. All upstream registered gameplay content, assets, data resources, identifiers, and configuration options remain present. No feature was removed to obtain a successful build.

The distributable uses Fabric Loader, Fabric API, Java 17, and Mojang mappings with Parchment parameter metadata. The original Git history is retained.

## Preserved systems

- Celestial Jellyfish boss, clone phases, dash and rewind behavior, projectiles, wormholes, black holes, particles, sounds, camera shake, boss overlay, post-processing, and encounter state.
- Celestial Field dimension, biome and noise data, respawn flow, build restriction, and End natural-spawn replacement.
- Mad Lumberjack boss, combat and animation goals, navigation, block destruction, bear traps, boss overlay, hut structure, loot, and crafting content.
- Celestial armor rendering, emissive layer and glint, umbrella inventory and in-hand models, folding predicate, arm pose, traversal, and combat behavior.
- Persistent player dash state, respawn copying, owner and tracker synchronization, all five upstream packet behaviors, and custom tracked `Vec3` data.
- Every upstream texture, model, shader, sound, recipe, loot table, tag, world-generation JSON, localization file, and structure NBT resource.
- Runtime decryption of the 42 upstream `BOSSESUN`-header encrypted PNG resources.

## Fabric substitutions

| Upstream Forge behavior | Fabric implementation and parity note |
| --- | --- |
| Forge deferred registries and holders | Direct vanilla registration with a small local holder retaining existing `.get()` call sites. IDs and entity properties are preserved. |
| Forge event buses | Fabric lifecycle and interaction callbacks, with narrowly targeted Mixins where Fabric has no matching callback. |
| Forge player capability | Player mixin-backed persistent NBT state, copied on respawn and synchronized to owners and trackers. |
| Forge `SimpleChannel` | Fabric play networking with the same payload fields and directions; client-originating renderer arrays are additionally bounded and finite-value checked. |
| Forge config specification | Dependency-free `bosses-unleashed.toml` loader preserving file name, keys, defaults, and range clamping. |
| Forge arm-pose extension | The same umbrella transforms are applied in `HumanoidModel`; Fabric cannot extend Forge's custom pose enum because that enum does not exist. |
| Forge client item extensions | Fabric built-in item rendering/model loading for separate inventory and hand umbrella models, plus Fabric armor rendering. |
| Forge custom boss-overlay event | A client boss-overlay Mixin replaces only overlays mapped to the two custom boss entity types. |
| Forge resource wrapper detection | Loader-independent `BOSSESUN` header detection and decryption at the vanilla resource boundary. |
| Namespaced post-program references | Minecraft 1.20.1 post chains only accept vanilla program lookup paths, so uniquely prefixed program copies are generated under `assets/minecraft` at build time. Shader behavior is unchanged. |
| Forge mob-griefing hooks | Vanilla `mobGriefing`, block tags, liquid state, and destroy-speed checks. Fabric has no general cross-mod veto event equivalent to Forge's hook. |
| Forge swim-speed attribute | Vanilla swimming movement is used because Fabric/vanilla 1.20.1 has no equivalent Forge swim-speed attribute. No custom swim-speed modifier was present upstream. |
| Forge spawn packets | Vanilla entity add packets, which Fabric synchronizes for the registered entity types. |

## Deliberately retained upstream state

The port does not invent functionality for code that is incomplete in the reviewed upstream revision. The Mad Lumberjack phase 2/3 and several reload/eating/roar areas still contain upstream TODOs, and the orphaned Brute goal classes remain unregistered. The hut structure NBT also retains upstream references to optional `graveyard` entities and loot tables; `graveyard` is declared as a suggested integration rather than a hard dependency. The upstream hut does not contain an embedded Lumberjack entity or marker, so the port does not add one without an upstream design basis.

One upstream persistence defect was corrected: previous-position data now loads into the previous-position map rather than overwriting respawn positions. The dash countdown is also clamped at zero to prevent endless zero-value synchronization while preserving its original twice-per-tick timing.

## Verification record

- The original Forge revision built successfully with Java 17 before porting, establishing the baseline.
- `gradlew clean build` passes, including Java compilation, resource processing, access-widener validation, JSON validation, legal and metadata checks, resource inventory checks, JAR remapping, and source-JAR remapping.
- The dedicated Fabric server reaches a stable running state, loads the Celestial Field dimension, saves all dimensions, and stops cleanly without side-only class, Mixin, registry, or datapack errors.
- A server-start construction test successfully created and added all eight registered entity types to an initialized overworld, including both bosses and the wormhole.
- The Fabric client completed resource reload and entered a live integrated world. Encrypted textures, item models, entity renderers, dimension effects, Mixins, and shader post chains loaded without fatal errors.
- The final JAR contains the GPLv3 license, modification and attribution notice, third-party notices, README/source-distribution directions, Fabric metadata, access widener, Mixins, all upstream resources, the custom dimension data, and the generated shader-program compatibility copies.

No dedicated Java test sources existed upstream. The remaining recommended validation is hands-on multiplayer encounter testing across every long-running boss phase and every graphics setting; automated build and startup checks cannot fully assess combat balance, animation timing, or shader appearance.
