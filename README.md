# Moderner Foundrier

Moderner Foundrier is a fork of [Modern Foundry](https://github.com/Modern-Mods/ModernFoundry) 4.1.8 for NeoForge 1.21.1 that fixes bugs in tools, the Melting Pan, tables and the smeltery, changes two things about casting tables, and shows in Jade which of its tools can mine a block. It keeps Modern Foundry's `modernfoundry` mod ID, item IDs and Java packages, so you can swap it in for the Modern Foundry jar in an existing world, and addons made for Modern Foundry still work. Install one or the other, not both.

## Fixes

* Tools save their persistent data to the item. Shields keep blocking while you hold right click, charged abilities such as Springing, Flinging and Throwing charge, bows and crossbows draw at their real speed, and tool tanks and overslime keep their contents. Modern Foundry 4.1.8 edited a copy of the item's data and dropped those changes.
* The `modifier_hook` loot modifier is registered, so Melting, Autosmelt and the other modifiers that change drops run on block and mob loot.
* The Melting Pan's fluid goes into the pan you are holding. Minecraft computes block drops with a copy of the held tool, and the fluid used to stay in that copy.
* The Melting Pan keeps every drop it can't melt: items without a melting recipe, items whose fluid differs from the tank's, and items that don't fit. A full tank or a different fluid no longer makes the pan count as the wrong tool for a block, which used to make the block drop nothing.
* Tool inventories keep their items. Whatever you put in a tool belt, a quiver, the Smelting modifier's slots or any other tool inventory used to vanish, because only the slot number was saved. Enchanted items can go in them too.
* The Smelting modifier saves its cooking progress and what it cooks.
* Other mods can reach a tool's inventory, tank and energy. Modern Foundry 4.1.8 never registered those capabilities with NeoForge.
* Creative slot items add and remove slots again. Using one, or a modifier crystal, in the creative inventory no longer throws an error.
* Breaking a crafting station, part builder, tinker station, modifier worktable, anvil, casting table or basin, casting tank, melter, heater or duct drops what was inside it. Modern Foundry 4.1.8 deleted the contents.
* Tinkers' chests, melters, alloyers, heaters, faucets, channels, ducts, drains, chutes, fluid cannons and proxy tanks keep their contents and settings when the world is saved and loaded again. Modern Foundry 4.1.8 saved none of it, so they came back empty. Casting tables and basins now keep their fluid and casting progress as well as their items.
* Switching station tabs leaves the cursor where it was.
* With an empty hand and a Modern Foundry chestplate on, right-clicking a block works the same as without the chestplate. A Create depot, for example, gives back its item.

## Casting table changes

* You can also mold a sand cast by putting it onto the piece. Put an ingot, gem or tool part on an empty casting table and right-click it with a blank or shaped sand cast: the cast takes that shape, and the piece stays on top, so an empty hand takes it back first. Putting the piece onto the sand cast works as before.
* A gold cast only burns away the item it's poured around when that item's material burns, like a stick or a wooden tool part. An iron ingot, a diamond or an iron pick head stays on the table next to the new cast. JEI still labels every gold cast recipe as using up the item.

Still off, as in Modern Foundry 4.1.8: the Wither Bone, Tasty bacon, Chrysophilite and Lustrous loot modifiers are not registered.

## Jade

With [Jade](https://www.curseforge.com/minecraft/mc-mods/jade) installed, the row of harvest tool icons Jade shows for a block also lists every Moderner Foundrier tool that can mine it, drawn in wood. A tool appears even when the block needs a higher tier than wood. A line under the block's name says whether the item in your hand is right for the block:

* "✔ Right tool" in green: it mines the block at full speed and the block drops its items.
* "✕ Wrong tool": the item isn't made for this block, like an empty hand on stone.
* "✕ Tier too low": the item is made for this block but can't harvest it, like a wooden pickaxe on iron ore.
* "✕ Tool is broken": the tool needs repairing.

If the block needs a tier above wood, the line adds the lowest tier that works, as in "needs Stone or better". A red line means the block would drop nothing, and a yellow one means it only mines slowly. Blocks that no tool helps with, like glass, get no line. Jade lists the option as Foundry Harvest Tools, and it follows Jade's own Harvest Tool options: it stays hidden in creative mode unless that option is on, and blocks that drop without a tool only get it when Effective Tool is on. Jade is optional; this was tested with Jade 15.11.0.

## Building

Run `./gradlew build` with JDK 21. The jar is `build/libs/ModernerFoundrier-1.21.1-4.1.8.5-NeoForge.jar`, and `./gradlew test` runs the unit tests.

## License

MIT, like Modern Foundry and the Tinkers' Construct code it ports. See [LICENSE](LICENSE).

## About Modern Foundry

![Header](https://i.imgur.com/AqONaeU.png)

## Forge tools. Refine materials. Make the result yours.

Modern Foundry is an **unofficial** and **independent** NeoForge port of [Tinker's Construct](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct) for 1.21.1. It brings modular tools, material parts, molten fluids, casting, modifiers, armor, ranged equipment, slime content, and foundry machinery into one coherent Minecraft experience.

The central idea is simple: the tool is not finished when it is crafted. Gather the right materials, shape the parts, melt and alloy resources, cast components, assemble the tool, and then tune it with upgrades and traits for the work ahead.

**Requires:** [Hilt](https://www.curseforge.com/minecraft/mc-mods/hilt)

## What is in the foundry

### Modular toolcrafting

Modern Foundry supports the full workshop loop through:

*   Part Builder patterns and material-aware part recipes
*   Tinker Station tool assembly, repair, part swapping, and renaming
*   Modifier Worktable upgrades and modifier management
*   Tinkers' and Scorched Anvils for advanced station layouts
*   Data-driven tool definitions, station slot layouts, material stats, and material traits
*   Repair kits, casts, tool recycling, and material-based repair paths

Tool parts include pick heads, hammer heads, axe heads, blades, adze heads, plates, bindings, handles, bow limbs, bow grips, arrow components, shield cores, armor plating, maille, and other specialized components.

### A working smeltery and foundry

The processing line is built around both seared and scorched structures. Depending on the job, players can use:

*   Melters, heaters, alloyers, Smeltery Controllers, and Foundry Controllers
*   Seared and scorched tanks, casting tanks, gauges, drains, ducts, chutes, channels, and faucets
*   Native NeoForge fluid capabilities on smeltery drains and ducts for compatible fluid pipes and transport mods
*   Seared melters and fuel tanks use the common glass tag and are harvestable with a stone pickaxe
*   Casting Tables and Casting Basins for parts, ingots, nuggets, gems, plates, gears, wires, and special components
*   Fluid cannons, portable tanks, copper cans, and other fluid-handling tools
*   Data-driven melting, alloying, casting, container-filling, and cast-duplication recipes

This makes the foundry more than a single machine: it is a connected production system for turning raw resources and byproducts into useful materials and equipment.

### Tools for every job

The current tool library covers mining, excavation, farming, combat, ranged combat, exploration, and utility. Examples include pickaxes, sledge hammers, vein hammers, mattocks, pickadzes, excavators, hand axes, broad axes, kamas, scythes, daggers, swords, cleavers, longbows, crossbows, fishing rods, javelins, arrows, shurikens, throwing axes, staffs, melting pans, war picks, battlesigns, and swashers.

The bundle also includes modifiable shields, slime-themed armor, slime wings, crystalshot ammunition, and other equipment built on the same material-and-modifier systems.

Ordinary Modern Foundry tools and weapons use vanilla-style first-person equip, attack-speed cooldown, and swing animations.

Server-side modifiable-tool block breaking uses the shared harvest path, preserving tool-specific area-of-effect mining and other block-break behavior.

FTB Ultimine can use Modern Foundry's primary and stone mining tools when both mods are installed; ordinary tools and weapons remain unchanged.

### Materials, fluids, and traits

Materials affect the statistics and behavior of the parts they make up. The repository includes materials such as cobalt, steel, slimesteel, amethyst bronze, rose gold, pig iron, cinderslime, Queen's Slime, manyullyn, hepatizon, knightmetal, Knightslime, soulsteel, and additional material families loaded from data.

Modern Foundry metals also work with vanilla systems: the more expensive metals (such as cobalt, manyullyn, and Queen's Slime) build beacon bases and pay for beacon effects, and most Modern Foundry ingots and all four slime crystals are armor trim materials.

The fluid system includes molten metals and alloys alongside material-specific fluids such as slime, blood, venom, magma, soul, and other processing or food-related fluids. Modern Foundry's fluid block-entity and projectile renderers use Minecraft's shader-compatible translucent path so tank contents and fluid effects remain visible with shader packs. Material stats, repair values, traits, tool slots, and modifier effects are kept separate so the combinations can be expanded without hard-coding every tool recipe.

### Modifiers and equipment progression

Modifiers let a tool specialize after assembly. Upgrade, ability, and trait families cover effects such as autosmelting, silk harvesting, magnetic pickup, fiery or freezing attacks, ranged projectile behavior, tank and energy storage, durability changes, mobility, armor defenses, and tool interactions.

Tools store their materials, statistics, modifiers, and additional data as part of the tool stack. This allows the same construction system to support ordinary mining tools, combat weapons, bows, shields, armor, and unusual utility equipment.

### Slime and world content

Modern Foundry extends the foundry theme into the world with slime materials, crystals, foliage, trees, grass, vines, blocks, heads, particles, structures, and custom entities. Earth, sky, ender, magma, and other slime-related content connect exploration and world generation back to the materials used in tool construction.

Nether cobalt ore is a Diamond+ harvest block: diamond and netherite pickaxes can mine it for drops.

Slime wood behaves like vanilla wood: it works in vanilla wooden recipes and connects to vanilla fences, but it does not burn as furnace fuel.

## The core progression

1.  Gather ores, wood, patterns, and crafting components.
2.  Build a Crafting Station, Part Builder, and Tinker Station.
3.  Use patterns and the Part Builder to create parts from the materials you have found.
4.  Build a Melter or a larger Smeltery/Foundry to process molten materials and alloys.
5.  Cast tool parts, ingots, upgrades, and special components.
6.  Assemble a tool from its parts and choose the combination that fits the job.
7.  Apply modifiers, repair the tool, and continue refining it as the world becomes more dangerous.

The goal is for material choice, part choice, and modifier choice to create meaningful differences in durability, mining speed, attack behavior, reach, utility, and survivability.

## Development status

Modern Foundry is under active development. The current source is forked from the original MIT Source Code, and AI was utilzied to assist in the porting process, as well as create promotional material such as the thumbnail and banner art.

## Automated builds and releases

Pushes to `Neo/1.21.1` run the GitHub Actions workflow in `.github/workflows/build.yml`. It fetches the pinned [Hilt](https://github.com/Modern-Mods/Hilt) release JAR required by the source, then builds only Modern Foundry. Hilt is not checked out or built by this workflow.

Each new `mod_version` publishes a GitHub release marked **Latest** with the current `ModernFoundry-1.21.1-<version>-NeoForge.jar`. Builds still run on every push, but release creation is skipped when that version already has a release. Increment `mod_version` when a new Modern Foundry release/build number is ready; Hilt is released independently.

## Credits and attribution

[Tinker's Construct - Original Mod](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct)

Thanks to the SlimeKnights projects and contributors, NeoForge, Just Enough Items, and the other libraries and integrations that make this work possible.

Project source: [Modern-Mods/ModernFoundry](https://github.com/Modern-Mods/ModernFoundry)
