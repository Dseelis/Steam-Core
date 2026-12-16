# SteamCore KubeJS Integration

This document describes how to customize SteamCore tables, mob progression, boss rewards, and NPC dialogue through KubeJS.

## Story, Progression, and NPCs

SteamCore exposes a `SteamCoreStory` binding and story hooks in `SteamCoreEvents`. Define dialogue during startup so it is available before entities are configured. A dialogue is a JSON object with a start node and an array of nodes. Choices either navigate to another node with `next` or fire a script action with `action`.

```javascript
// kubejs/startup_scripts/steamcore.js
SteamCoreStory.registerDialogue('steamcore:mechanic', JSON.stringify({
  start: 'hello',
  nodes: [
    { id: 'hello', speaker: { en_us: 'The Mechanic', ru_ru: 'Механик' },
      text: { en_us: 'It is time to return to the world.', ru_ru: 'Пора возвращаться в мир.' }, choices: [
      { label: { en_us: 'What happened?', ru_ru: 'Что случилось?' }, next: 'explain' },
      { label: { en_us: 'I am ready', ru_ru: 'Я готов' }, action: 'ready' }
    ]},
    { id: 'explain', speaker: { en_us: 'The Mechanic', ru_ru: 'Механик' },
      text: { en_us: 'The Paradox destroyed your old world.', ru_ru: 'Парадокс уничтожил твой прошлый мир.' }, choices: [
      { label: { en_us: 'I understand', ru_ru: 'Понятно' }, next: 'hello' }
    ]}
  ]
}));
```

Spawn a stationary, protected villager NPC, assign a dialogue to an existing entity, or open a dialogue directly for a player:

```javascript
let npc = SteamCoreStory.spawnNpc(level, 8.5, 65, -3.5, 'Quartermaster', 'steamcore:mechanic');
SteamCoreStory.setNpcDialogue(entity, 'steamcore:mechanic');
let dialogueId = SteamCoreStory.getNpcDialogue(entity);
SteamCoreStory.openDialogue(player, 'steamcore:mechanic');
```

Right-clicking an entity assigned with `setNpcDialogue` opens the dialogue. `clearNpcDialogue(entity)` removes the assignment. Choice actions fire `SteamCoreEvents.dialogueChoice`:

The built-in prologue and mechanic dialogue have English (`en_us`) and Russian (`ru_ru`) translations. In JSON script dialogues, `speaker`, `text`, and `label` accept either a plain string or a locale map. Locale maps use the player's selected Minecraft language and fall back to English, then to the first supplied value.

```javascript
SteamCoreEvents.dialogueChoice(event => {
  if (event.getActionId() === 'ready') {
    event.getPlayer().tell('Твой путь начинается.');
  }
});
```

Progression state is stored per world. `setMobProgressionEnabled(level, enabled)` controls whether new hostile mobs get scaling; `isMobProgressionEnabled(level)` reads the setting. `getBossProgressPoints(level)` reads the world-wide boss score. Scripts may use `addBossProgressPoints(level, points)` for scripted rewards or `recordBossDefeat(level, bossId, points)` for a once-per-world unique boss reward.

```javascript
SteamCoreStory.setMobProgressionEnabled(level, true);
SteamCoreStory.addBossProgressPoints(level, 1);
SteamCoreStory.recordBossDefeat(level, 'my_pack:sky_guardian', 1);
```

`SteamCoreEvents.mobLevel` runs when SteamCore assigns a level to a newly spawned hostile mob. Change the proposed level (clamped from 1 to 10) or cancel scaling for that mob:

```javascript
SteamCoreEvents.mobLevel(event => {
  if (event.getMob().type === 'minecraft:zombie') event.setMobLevel(4);
  if (event.getMob().type === 'minecraft:creeper') event.cancel();
});
```

`SteamCoreEvents.bossProgress` can change or cancel the points awarded by a recognized boss death:

```javascript
SteamCoreEvents.bossProgress(event => {
  if (event.getBossId() === 'cataclysm:ignis') event.setPoints(2);
});
```

These hooks run on the server. `mobLevel` is only fired if progression is enabled and the entity is eligible for scaling. Boss death hooks cover SteamCore's recognized vanilla and Cataclysm bosses.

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

**Last Updated:** 2026-07-14
**SteamCore Version:** 1.1.4b+
**Minecraft Version:** 1.21.1
