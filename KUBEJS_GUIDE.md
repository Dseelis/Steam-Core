# SteamCore KubeJS Integration

Use KubeJS to customize SteamCore tables, Greate recipes, and built-in structures.

## Events

### Disassembly Event

Fired on the server after the player selects an eligible recipe in the Disassembly Table. The table and EMI preview the built-in recipe. Custom outputs supplied by a script are resolved during the operation.

**Event Type:** `DisassemblyEvent`

**Example Usage:**

```javascript
// In your KubeJS startup script or server script
SteamCoreEvents.disassembly(event => {
    let input = event.getInput();
    
    // Cancel default behavior and provide custom outputs
    if (input.id === 'minecraft:diamond_sword') {
        event.setCustomOutputs([
            Item.of('minecraft:diamond', 2),
            Item.of('minecraft:stick', 1),
            Item.of('steamcore:forgotten_essence', 1)
        ]);
    }
    
    // Or simply cancel the disassembly
    if (input.id === 'minecraft:netherite_sword') {
        event.cancel();
    }
});
```

**Available Methods:**
- `getLevel()` - Get the world/level
- `getInput()` - Get the input ItemStack being disassembled
- `isCancelled()` - Check if cancelled
- `cancel()` - Cancel the default disassembly logic
- `setCustomOutputs(ItemStack...)` - Set custom outputs (also cancels default)
- `getCustomOutputs()` - Get custom outputs if set
- `hasCustomOutputs()` - Check if custom outputs were set

---

### Engineering Table Event

Fired when goggles or a spyglass are being installed into or removed from a helmet in the Engineering Table.

**Event Type:** `EngineeringTableEvent`

**Example Usage:**

```javascript
// In your KubeJS startup script or server script
SteamCoreEvents.engineeringTable(event => {
    let helmet = event.getHelmet();
    let goggles = event.getGoggles();
    let spyglass = event.getSpyglass(); // Empty when no spyglass is being installed or removed
    
    // Only allow attaching goggles to diamond helmets
    if (event.isAttach() && helmet.id !== 'minecraft:diamond_helmet') {
        event.cancel('Only diamond helmets can have goggles attached!');
    }
    
    // Prevent detaching goggles from netherite helmets
    if (event.isDetach() && helmet.id === 'minecraft:netherite_helmet') {
        event.cancel('Cannot remove goggles from netherite helmets!');
    }
});
```

**Available Methods:**
- `getLevel()` - Get the world/level
- `getHelmet()` - Get the helmet ItemStack
- `getGoggles()` - Get the goggles ItemStack (may be empty for detach)
- `getSpyglass()` - Get the spyglass ItemStack (may be empty when unused)
- `getType()` - Get operation type (ATTACH or DETACH)
- `isAttach()` - Check if this is an attach operation
- `isDetach()` - Check if this is a detach operation
- `isCancelled()` - Check if cancelled
- `cancel()` - Cancel the operation
- `cancel(String message)` - Cancel with a message
- `getCancelMessage()` - Get the cancellation message

---

## Tiered Greate Recipes

With KubeJS Create installed, the tiered processing schemas are available under `event.recipes.greate`. The following script registers a saw recipe from `kubejs/server_scripts/greate_recipes.js`.

```js
ServerEvents.recipes(event => {
  event.recipes.greate.cutting(['minecraft:stick'], ['minecraft:oak_planks'])
    .recipeTier(1)
    .circuitNumber(5)
    .processingTime(60)
    .id('steamcore:oak_sticks_with_tiered_saw')
})
```

The minimum machine tier starts at `0` for andesite alloy and reaches `9` for neutronium. A circuit number of `-1` accepts any setting on machines with a circuit selector. The example runs in cutting mode on a steel or higher saw set to circuit 5. For a single input that consumes several items per operation, use the `greate:counted` custom ingredient, such as `{type: 'greate:counted', input: {ingredient: {item: 'minecraft:oak_planks'}, count: 2}}`.

Converted recipes use IDs of the form `greate:<greate_recipe_type>/integration/<source_namespace>/<source_path>`. Scripts can remove a converted recipe by ID. The `ignoredRecipeTypes` and `ignoredModIds` settings in `greate-recipes.yaml` control automatic conversion.

## Built-in Structures

SteamCore loads its structures when the world opens. To override one, copy the files you want to change from the [built-in data](src/main/resources/data/steamcore) into `kubejs/data/steamcore/` and keep their relative paths. A standalone datapack uses the same paths under `data/steamcore/`.

| Path relative to `kubejs/data/steamcore/` | What to change for `steamcore:example_ruin` |
| --- | --- |
| `structure/example_ruin.nbt` | Replace the building with an NBT template exported using a structure block. |
| `worldgen/template_pool/example_ruin/start.json` | Change the templates the jigsaw structure can start with. |
| `worldgen/structure/example_ruin.json` | Change the biome selector, starting height, or generation settings. |
| `worldgen/structure_set/example_ruin.json` | Adjust `spacing` and `separation` to change how the ruin is distributed. Keep `spacing` greater than `separation`. |
| `tags/worldgen/biome/has_structure/example_ruin.json` | Change eligible biomes. Set `"replace": true` to replace the entire tag. |

Natural generation of the example ruin is disabled by default. To enable it, remove `steamcore:example_ruin` from **SteamCore → Structures → Disabled structures** or from the server's `config/steamcore/steamcore.toml`.

```toml
[structures]
disabledStructures = ["steamcore:example_ruin"]
```

Reopen the world or restart the server after changing the config or worldgen files. Natural generation changes apply to new chunks. Use `/place structure steamcore:example_ruin` to test the whole structure or `/place template steamcore:example_ruin` to test the NBT alone. Both commands are available while natural generation is disabled.

For a new structure with its own config toggle, give it a dedicated structure set. Set `placement.type` to `steamcore:configurable_random_spread` and `placement.structure` to its full ID. The other placement fields use the vanilla `minecraft:random_spread` format. Add the ID to `disabledStructures` to turn off its natural generation.

## Installation

1. Install KubeJS mod alongside SteamCore
2. Create a script file in `kubejs/startup_scripts/` or `kubejs/server_scripts/`
3. Use the event bindings as shown above

## Notes

- The Disassembly Event allows you to override the default disassembly logic completely
- The Engineering Table Event allows you to add restrictions or requirements
- Events are fired on the server side
- All custom outputs must fit together in the six output slots. If they fit, the override consumes one input item. If they do not fit, the input and outputs stay in their slots.

## Example: Custom Disassembly Recipes

```javascript
// Give more essence for modded relics
SteamCoreEvents.disassembly(event => {
    let input = event.getInput();
    
    // Check if item is from a specific mod
    if (input.id.startsWith('artifacts:')) {
        event.setCustomOutputs([
            Item.of('steamcore:forgotten_essence', 5),
            Item.of('minecraft:diamond', 1)
        ]);
    }
    
    // Prevent disassembling quest items
    if (input.hasTag('quest_item')) {
        event.cancel();
    }
});
```

## Example: Engineering Table Restrictions

```javascript
// Only allow specific helmet types
const ALLOWED_HELMETS = [
    'minecraft:diamond_helmet',
    'minecraft:netherite_helmet',
    'create:copper_backtank' // if you want to support backtanks
];

SteamCoreEvents.engineeringTable(event => {
    if (event.isAttach()) {
        let helmetId = event.getHelmet().id;
        if (!ALLOWED_HELMETS.includes(helmetId)) {
            event.cancel('This helmet type cannot have goggles attached!');
        }
    }
});
```

---

**Last Updated:** 2026-12-16
**SteamCore Version:** 1.1.4b+
**Minecraft Version:** 1.21.1
