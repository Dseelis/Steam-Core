# Greate integration into SteamCore: Technical Specification

**Project:** Steamcreate II (TFC + Create + GregTech)  
**Scope:** Integrate Greate into SteamCore and stabilize the combined mod before modpack-specific balance changes  
**Target platform:** Minecraft 1.21.1, NeoForge 21.1.x, Java 21  
**Status:** The combined SteamCore JAR builds against GTCEu commit `639d05f` and includes the gameplay backport from Greate `eb9f9b1` described below.  
**Audit date:** 2026-12-12

## 1. Decisions

1. Base the port on the upstream `GreateBeyondTheHorizon/Greate` **`neo-1.21.1`** branch, not a new translation of `forge-1.20.1`.
2. Establish a frozen, reproducible version matrix for NeoForge, Create, GregTech, Registrate, Flywheel, Ponder, and other APIs. The checked upstream branch uses NeoForge `21.1.200`, Create `6.0.8-158`, GTCEu `7.0.2`, Greate `0.0.46`. These are a **historical source baseline**, not an endorsed final version set.
3. Use the GregTech 1.21.1 Addon Template as a reference for Java 21, ModDevGradle, dependency and metadata generation patterns; do **not** replace all existing Greate code with template boilerplate.
4. Ship one NeoForge mod and one JAR under `steamcore`. Preserve existing `greate:*` registry IDs, data and asset namespaces, and config filenames wherever possible. Remove the standalone Greate JAR from the instance when migrating. Scripts that check whether the `greate` mod is loaded must check for `steamcore` instead.
5. Keep Greate mechanics in the upstream Java package `electrolyte.greate`. Keep SteamCreate-specific TFC recipes, research, story gates and endgame in SteamCore’s progression and integration code.
6. Allow rebase and upstream contribution. Respect Greate MIT license and the licenses of referenced dependencies; keep attribution and license notices.

## 2. Verified repository observations

| Repository | Branch audited | Evidence / relevance |
|---|---|---|
| `GreateBeyondTheHorizon/Greate` | `forge-1.20.1` | Default branch. ForgeGradle, Java 17, Greate 0.0.82, Create 6.0.8-288, GTCEu 7.5.3. |
| Same repository | `neo-1.21.1` | Exists and contains 226 `.java` files. NeoForge 21.1.200, Java 21, Greate 0.0.46, Create 6.0.8-158, GTCEu 7.0.2. Most recent commit found: 2025-11-24. |
| `GregTechCEu/GregTech-Modern` | `latest-1.21` | `gradle.properties` declares GTCEu 8.0.0, Java 21 build. GitHub also lists `1.21` branch. Freeze exact commit before attempting source compatibility. |
| `GregTechCEu/1.21.1-Addon-Template` | default (`main`) | NeoForge 21.1.234, ModDevGradle 2.0.141, Java 21, GTCEu 8.0.0-SNAPSHOT in its version catalog at time of inspection. These are template references, not a validated Greate dependency combination. |
| `TerraFirmaGreg-Team/Modpack-Modern` | `dev` | Pack content includes `config`, `defaultconfigs`, `kubejs`, Pakku project manifest and lockfile. Use for concept and recipe audit, not blind copying. |
| `TerraFirmaGreg-Team/Core-Modern` | `dev` | Core describes TFC + GT integration; the inspected build properties use Forge 1.20.1 and Java 17, so this is a conceptual/API reference, not a directly runnable 1.21.1 dependency. |

### Critical code findings

- In the Greate `neo-1.21.1` main class, several registration calls are commented out, including `CREATIVE_TABS.register(...)`, the Create Registrate listener, and GT integration callbacks. Review actual runtime registration before assuming blocks exist.
- `GreateRegistries` hooks GT registry events to register materials, shafts, belts, cogwheels, crushing wheels, fans, gearboxes, girders, presses, mixers, mills, saws, pumps, block entities, recipe types and machines. Confirm registration ordering against GTCEu 8.x rather than mechanically reusing prior code.
- `GreateValues` defines stress tiers and maps recipe families between GTCEu and Create. Port must preserve intended tier behavior and protect against incorrect energy-tier mapping.
- The source branches target different generations of APIs. Example: Forge 1.20.1 fluid pump uses `ForgeCapabilities.FLUID_HANDLER` / `LazyOptional`; NeoForge 1.21.1 needs a capability implementation compatible with its API.
- `neo-1.21.1` uses metadata generation; its Gradle replacement map contains `minecraft_verison` (typo) rather than `minecraft_version`. Audit the template placeholders before compiling.
- There are no workflow runs returned in the queried `neo-1.21.1` GitHub Actions list. No successful build or in-game test was observed in this audit.
- The upstream Greate LICENSE is MIT (requires preservation of license and copyright notice).

## 3. Architectural boundary

```text
Steamcreate II modpack
├─ TerraFirmaCraft                 geological/climate/primitive survival
├─ Create                         mechanical systems
├─ GregTech Modern                industrial/electrical/chemical tiers
└─ SteamCore (steamcore)
   ├─ Greate mechanics           tiered Create + GT machinery (greate:* IDs)
   ├─ SteamCore systems          storyline, Eternal Core, custom machines
   └─ Pack integration           TFC recipes, gates and balance
```

Pack integration should use stable Greate APIs, tags and recipes. Keep generic fixes in the imported Greate package so they can be contributed upstream.

## 4. Port work packages

### P0: Build and baseline inventory

Greate sources live in [`src/main/java/electrolyte/greate/`](src/main/java/electrolyte/greate/); its original resource namespaces are kept in the main and generated resource trees. Build the single SteamCore JAR with `./gradlew build` from the repository root.

- Imported all 1,654 files from [`neo-1.21.1` at `74c13f797124554476ff918fa95e4152674c525c`](https://github.com/GreateBeyondTheHorizon/Greate/commit/74c13f797124554476ff918fa95e4152674c525c) and verified their Git blob hashes before applying changes. The original [MIT license](src/main/resources/META-INF/licenses/Greate-MIT.txt) is included in the SteamCore JAR.
- [`gradle.properties`](gradle.properties) pins NeoForge `21.1.250`, Create `6.0.10-280`, Registrate `MC1.21-1.3.0+67`, Flywheel `1.0.6` and Ponder `1.0.82`. GTCEu is pinned to Maven snapshot `8.0.0-20261211.094844-156`, built from [`639d05f7cc19d310c5bffb2cf2c538dea2f4b173`](https://github.com/GregTechCEu/GregTech-Modern/commit/639d05f7cc19d310c5bffb2cf2c538dea2f4b173). It embeds ModularUI `3.3.1-SNAPSHOT` and requires Configuration `3.1.1`.
- Compared Java file paths with [`forge-1.20.1` at `25570342db15e027b99a10c9a59e578daaad2940`](https://github.com/GreateBeyondTheHorizon/Greate/commit/25570342db15e027b99a10c9a59e578daaad2940). Of 260 Forge and 226 NeoForge Java paths, 206 are shared. The Forge-only paths include tiered chain conveyors, windows, Create Factory Logistics compatibility, compressor and forge hammer recipes, and belt and rotation hooks. Compare the implementations before treating path differences as missing behavior. Chain conveyors have no corresponding registration or block classes in the NeoForge tree.
- The original Gradle `8.14.3` standalone baseline compiled on JDK 21 after switching Configuration 3.1.0 for NeoForge 1.21.1 to CurseMaven file `5774720`. The integrated project uses the SteamCore wrapper and has passed `./gradlew build`.
- The SteamCore metadata includes the Greate Mixin config and access transformer. Generated loot tables, recipes and tags use the Minecraft 1.21.1 data directory names. The shared KubeJS plugin file declares both integrations.
- Belt block IDs use the pulley material as the suffix, matching the upstream assets and tags. Upper-tier fans and crushing wheels likewise use the resource IDs for rhodium-plated palladium and naquadah alloy. Saves made with the incomplete NeoForge branch may contain the broken interim IDs; migration for those IDs has not been verified.

- Track changes against the recorded `neo-1.21.1` commit and generate dependency lock files.
- Run `./gradlew --version`, `./gradlew clean compileJava`, `./gradlew build` using JDK 21.
- Capture Gradle errors; separate dependency-resolution, Java compile, resources and launch failures.
- Compare file inventory with `forge-1.20.1`; identify features absent from existing NeoForge branch.
- Remove obsolete 1.20.x flags/remapping paths only after confirming alternatives; verify `neoforge.mods.toml`, Mixins and access transformers.

**Done when:** compilation works reproducibly on a clean development environment, or failures are inventoried by file/API with traceable blockers.

### Backport from Greate 0.0.82

The Forge comparison is pinned to [`eb9f9b1f879ddd8ff7d10210cc94e4af8e299d08`](https://github.com/GreateBeyondTheHorizon/Greate/commit/eb9f9b1f879ddd8ff7d10210cc94e4af8e299d08), with [`f8230e493bf38fe6d10402fa95104c273d6e2141`](https://github.com/GreateBeyondTheHorizon/Greate/commit/f8230e493bf38fe6d10402fa95104c273d6e2141) as the common ancestor of the imported NeoForge branch and the Forge release.

- Kinetics use material rotation limits of 25 to 256 RPM. Create still accounts for stress consumption and capacity, and recipe tiers still follow the machine material. The former per-tier SU limits have no effect on network capacity.
- Chain conveyors use the existing Create 6 chain interaction and show the material of the shaft in the inventory and in the world. Greate validates material, connection count and distance on the server. Tiered blocks and block entities use the `greate` namespace.
- Tiered saws persist cutting and stonecutting modes in `ActiveRecipeType`. The screwdriver switches modes and the circuit selector filters tiered recipes. Saves without the mode use cutting. The base Create saw retains its normal recipe path.
- GTCEu generates the Greate crafting and machine recipes. The easy large water wheel takes a steel shaft. Rubber and treated wood windows, the configurable window pane recipes, raw zinc processing and heated brass mixing follow the Forge recipe changes.
- The configurable limits for small and large water wheels apply to each Create network. Tiered belts use Create's transport loop and expose a NeoForge item capability for automation.
- An isolated client created a new world, opened the Greate creative tab, loaded the new recipes, joined two steel chain conveyors, rejected a mixed-tier pair, checked the saw recipe mode and its saved value, and verified the andesite and steel shaft behavior at 32 RPM. The test profile used one FML initialization thread after intermittent Create Registrate startup failures with automatic threading.

- Supported Create and GregTech recipes are converted with the NeoForge recipe codec. The conversion keeps the original recipe, item quantities, the minimum material tier, the circuit setting where the target machine supports it, and supported fluid inputs and outputs. GregTech recipes whose recipe conditions, non-consumed inputs or special outputs cannot be represented stay in GregTech.
- KubeJS Create provides typed Greate schemas. Recipe conversion runs both before and after scripts so datapacks and script-added recipes can produce tiered variants, and script removals of existing variants persist. See [Tiered Greate Recipes](KUBEJS_GUIDE.md#tiered-greate-recipes) for script examples and derived recipe IDs.
- Tiered fans use the NeoForge fluid capability and a circuit selector for washing. A wash consumes only enough liquid for complete batches and passes through any unprocessed input. Tiered belts can be placed by Create's schematicannon using the material of the shaft and connector.
- Tiered saws can read composite packages through the optional Create Factory Logistics 1.6.1 API. An isolated dedicated server test verified registered content, recipe conversion, counted inputs, washing with a partly full tank, and opening a composite package without loading KubeJS.
- The port uses generated models for the ten supported material tiers. The Forge runtime generator for custom material sets and some Forge-only recipe overrides remain unported.

### P1: Registration and startup

- SteamCore owns the CreativeModeTab deferred register, both Registrate instances and the GT addon entry point. GT Registrate registers the Greate materials, and Greate registers its kinetic content in GTCEu's post-material event. Components that construct item stacks register after the item registry is populated.
- GTCEu's generated resource and data packs include the `greate` namespace alongside the `steamcore` addon ID. The isolated client created and saved a world with KubeJS `2101.7.2-build.368`, which previously crashed while loading recipes with GTCEu `7.0.2`. The isolated GameTest server passed mod initialization and stopped because SteamCore has no registered GameTests.
- The full development profile passed a new-world test with Sable `2.0.6`, Sodium `0.8.13`, EMI `1.1.24` and Iris `1.8.14-beta.1` after Colorwheel was removed. Iris `1.8.12` had crashed on world entry with Sodium `0.8.13`.

- Fix registry ownership and event timing for Create Registrate and GTRegistrate.
- Restore registration of blocks, items, creative tab, block entities, recipe types, materials and GT machines.
- Avoid client-side model/renderer class references on dedicated server.
- Verify Mixins apply only against valid target methods, including failure behavior for optional integrations.
- Run client, dedicated server and datagen tasks.

**Done when:** clean client/server starts, IDs exist, no missing-registry and classloading errors, and world can be created and reopened.

### P2: Kinetic components

Verify each item in game, including placement, rotation, network reconnection, save/load and chunk unload/reload:

| Component | Required behavior |
|---|---|
| Shafts, cogwheels and gearboxes | Correct speed direction, stress transfer, tier restrictions and visual updates. |
| Belts | Item transport, rotation, slicing/length, rendering, tiers and persistence. |
| Encased fans | Airflow, splash/haunt recipes, neighboring blocks and tier behavior. |
| Millstones and crushing wheels | Recipe matching, input/output, speed and stress limits. |
| Mechanical presses, mixers and saws | Processing, basin behaviors, sequenced assembly compatibility. |
| Pumps | NeoForge fluid capability, flow direction, pressure and fluid network edge cases. |

**Done when:** components function under ordinary and boundary values, and do not produce duplication, item loss or server crashes.

### P3: GTCEu 8.x compatibility

- Update Material API and custom properties (`KineticProperty`, `BeltProperty`, `CogwheelProperty`, etc.).
- Update recipe type/ingredient/content handling and builders.
- Validate GT machine/multiblock definitions and power inputs.
- Check tier constants and `GTValues` lookups for index and voltage correctness.
- Verify electricity/kinetics interaction is explicit and balanceable, not accidental free power.
- Document breaking changes and attach small compatibility tests.

**Done when:** Greate machines appear, craft, process recipes and interact with the selected GTCEu 8.x build.

### P4: Data, UX and optional compatibility

- Generate item/block models, loot tables, tags, recipes, language and item descriptions.
- Restore JEI/EMI recipe categories as compatible with final dependencies.
- Restore Ponder scenes and client visuals.
- Validate KubeJS Create and KubeJS Greate integration only if available on the frozen platform.
- Put optional Jade and other plugins behind robust presence checks.

**Done when:** no missing textures, broken recipe screens, unresolved language or server-side client references in the supported test matrix.

### P5: Release engineering

- CI: Linux JDK 21, build + datagen checks, source formatting, artifact upload.
- Release as part of SteamCore and record the upstream Greate commit in release notes.
- Ship a license notice and port provenance; publish changes against specific upstream commits.
- Clearly label beta builds and their pinned Create/GT versions.

**Done when:** build artifacts are reproducible and tested on client and dedicated server, with release notes and compatibility matrix.

## 5. Expected incompatibility / risk register

| Risk | Severity | Mitigation |
|---|---|---|
| Outdated GTCEu 7.x registry/recipe calls versus 8.x | Critical | Port core GT adapter separately; pin exact GT commit. |
| Create internals and Mixin target changes | Critical | Inventory every Mixin and target; prefer stable APIs where possible. |
| Missing registration in Neo branch | Critical | Test registry lists on client and server before content work. |
| Legacy Forge fluids API | High | Implement NeoForge 1.21.1 capability integration and integration tests. |
| Render/Flywheel API drift | High | Separate client source, validate all machine models and visuals. |
| Datagen template placeholder typo | Medium | Test generated metadata and validate final JAR contents. |
| KubeJS/JEI/EMI dependency drift | Medium | Treat optional integrations as staged tasks. |
| Over-coupled modpack balance in Greate | High | Keep `steamcreate-integration` separately. |
| Content/save migration from previous pack | High | No guarantee of world compatibility; document save conversion later. |

## 6. Required smoke tests

1. Launch client and dedicated server in a clean instance with only mandatory dependencies.
2. Enumerate every expected Greate block, item, BE type, recipe type and machine ID.
3. Place and break every tiered kinetic machine, test creative acquisition and intended recipe.
4. Make stress overload and insufficient-stress cases deterministic and safe.
5. Save, quit, reload and re-enter chunks containing working rotational and fluid networks.
6. Exercise mechanical/GT recipe transformation at each relevant tier.
7. Transfer fluids between Create pump, tanks and GT machines in both directions where supported.
8. Check reloading datapacks and world joins with recipes and Mixins active.
9. Validate JEI/EMI display and Ponder when installed.
10. Confirm multiplayer sync with a dedicated server and at least two clients.

## 7. TFC integration later (not included in generic port)

For SteamCore’s pack integration:

- Make TFC geology and ores authoritative where possible, with a deliberate conversion chain to GT materials and ore processing.
- Map TFC metal grades and forging to Create mechanical age and GregTech steam/LV era; prevent alternate easy recipes from skipping ages.
- Define consistent fluid units, heat, item tags and metallurgy routes; recipes must have no accidental infinite-resource loops.
- Keep Create mechanically meaningful into the electric ages through industrial throughput, transport and specialization, not only an early-game prerequisite.
- Make boss fragments/Eternal Core storyline requirements independent of GregTech's maximum voltage tier; design a distinct final research branch.
- Add recipe audit tests for loops, duplicated alternative inputs, tier bypasses and missing acquisition paths.

## 8. Acceptance gates

- **Gate A: Foundation:** complete P0 and P1. The port loads and registers content.
- **Gate B: Machines:** complete P2. Core Create mechanics work and persist.
- **Gate C: GT integration:** complete P3. GTCEu 8.x support verified.
- **Gate D: Feature parity:** complete P4 and compare features against chosen upstream reference.
- **Gate E: Modpack integration:** complete P5, then start separate TFC/Create/GT balance module.

If a gate fails, do not proceed with dependent gameplay balancing because recipe changes cannot compensate for broken registrations or kinetic mechanics.

## 9. Links and exact references

- Greate `neo-1.21.1`: https://github.com/GreateBeyondTheHorizon/Greate/tree/neo-1.21.1
- Greate `forge-1.20.1`: https://github.com/GreateBeyondTheHorizon/Greate/tree/forge-1.20.1
- GTCEu Modern `latest-1.21`: https://github.com/GregTechCEu/GregTech-Modern/tree/latest-1.21
- GregTech 1.21.1 Addon Template: https://github.com/GregTechCEu/1.21.1-Addon-Template
- TerraFirmaGreg Modpack: https://github.com/TerraFirmaGreg-Team/Modpack-Modern
- TerraFirmaGreg Core: https://github.com/TerraFirmaGreg-Team/Core-Modern

**Limitations:** TFC 1.21.1 compatibility, migration of existing worlds and machine behavior remain to be verified.
