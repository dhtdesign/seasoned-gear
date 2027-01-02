# Seasoned Gear admin guide

**1.4.0-beta.2 · Minecraft 26.3 · NeoForge**

[Back to the README](README.md) · [Updating a world](#updating-an-existing-world) · [Config files](#config) · [Commands](#commands) · [Settings reference](#settings-reference)

| I want to… | Go to |
|---|---|
| Change kit capacity or refill values | [Repair Kit materials](#repair-kit-materials) |
| Exclude items or mobs from another mod | [Exclusions](#exclusions) |
| Adjust arrow yields or move bolts back to crafting | [Fletching Table](#fletching-table) |
| Add recycling recipes | [Unraveling datapacks](#unraveling-datapacks) |
| Customize tags, trades, loot or world generation | [Data packs](#data-packs) |
| Give player dummies custom dialogue | [Talking Training Dummies](#talking-training-dummies) |
| Check optional dependencies | [Compatibility](#compatibility) |

## Updating an existing world

Back up the world and its configuration. Install matching Seasoned Gear versions on the server and every client. Existing installations retain saved values.

**Leggings sprint hunger fix:** when players join after updating, any negative saved exhaustion is reset to zero automatically, with no change to hunger or saturation. No death, player-data edit or config reset is needed. If you previously disabled the perk as a workaround, restore `leggingsSprintSaving` to your preferred value (default `0.50`) using `/seasonedgear config reset leggingsSprintSaving` or the individual setting command.

**To adopt every synced default in one step**, run the following command as an operator.

```mcfunction
/seasonedgear config reset
```

This replaces **all custom gameplay settings**, including Repair Kit materials, blacklists and XP rates. It leaves client preferences, gear and player progress alone. The command first copies the active TOML file to a timestamped `.bak` file beside it. If the backup fails, nothing changes. The command reports the backup filename and saves the defaults once for NeoForge to sync to connected players.

To restore a backup, close the world or stop the server. Copy the backup over the active synced TOML file using its original filename, then restart.

**To keep other custom settings**, skip the full reset and use only the individual commands below. These do not create an automatic backup.

**Repair Kit changes in 1.4.0.** The first three commands restore capacities of 5,000, 25,000 and 100,000 durability. The last command replaces all custom charging entries and block overrides. Skip that command to keep your list. None of these commands empties a kit.

```mcfunction
/seasonedgear config reset crudeRepairKitCapacity
/seasonedgear config reset repairKitCapacity
/seasonedgear config reset advancedRepairKitCapacity
/seasonedgear repairkit reset
```

Check the result with `/seasonedgear config get repairKitCapacity` and `/seasonedgear repairkit list`. See the [changelog](CHANGELOG.md#140-beta1) for the full update.

To adopt the higher fishing XP on an existing world, reset only the values you want to change.

```mcfunction
/seasonedgear config reset fishingXpJunk
/seasonedgear config reset fishingXpFish
/seasonedgear config reset fishingXpTreasure
```

The old `cardRemovalCost` and `masteryTomeBookshelves` settings are retired. See [cardStation](#cardstation), [salvaging](#salvaging) and [masteryTome](#masterytome). If you restrict salvaging, keep a source of fragments available for card removal and tome charging. Repair efficiency changes the durability restored per point without changing the refill values or the reserve.

## Config

| Scope | File relative to the instance root | Who controls it |
|---|---|---|
| Synced gameplay rules | `config/toolleveling-synced.toml` | Server owner or single-player host |
| Personal display preferences | `config/toolleveling-client.toml` | Each player |

Launch the game or server once to generate the files. If you use a custom instance layout, look for `Loaded TOML config file` in `logs/debug.log` to confirm the active path. Client preferences are separate from synced gameplay settings.

For a live change, use the commands below. For bulk edits, back up the TOML file, stop the instance, edit the existing section and restart. Keep the key names and capitalization. For example, to keep regular arrows at double yield and spectral arrows at normal yield, edit these values under the existing section.

```toml
[fletchingTable]
arrowOutputMultiplier = 2
spectralArrowOutputMultiplier = 1
```

### Wrong values

Some mistakes are valid TOML but can't work, such as a misspelled item. The mod writes a warning for them in `logs/latest.log` when the world or server starts, and after each config change. Search for `Seasoned Gear config`. The warnings cover:

* The four `...UpgradeItem` settings: the item must exist, unless the matching `...UpgradeCount` is 0.
* `repairKitMaterials`: each entry needs the form `item=number`. Items of mods that aren't installed are ignored without a warning.
* `salvageLevels` and `salvageFragments`: they need the same number of values, otherwise salvaging gives nothing.
* Every other pair of lists, such as `veinMinerLevels` and `veinMinerSizes`: extra values in the longer list are never used.

The mod doesn't correct the values for you.

### Protected areas

Perks that change several blocks check spawn protection and the world border for each block. Perks that break blocks also fire the normal block break event for each one, so land-claim mods can refuse it. The hoe perk Green Thumb makes crops grow without breaking or placing anything. It respects spawn protection, but land-claim mods aren't asked.

## Commands

These need cheats or operator rights. `/seasonedgear` and `/toolleveling` do the same.

| Command | What it does |
|---|---|
| `/seasonedgear xp add <amount>` | Gives XP to the item in your main hand |
| `/seasonedgear level set <level>` | Sets its level, with the matching perks |
| `/seasonedgear config list` | Shows every config value |
| `/seasonedgear config get <name>` | Shows one value, its default and its description |
| `/seasonedgear config set <name> <value>` | Changes it, for example `config set veinMinerSizes 4,8,16,24,32,40,48,56,64` |
| `/seasonedgear config reset` | [Backs up and resets all synced settings](#updating-an-existing-world), including custom Repair Kit materials |
| `/seasonedgear config reset <name>` | Restores just the named setting to its default |
| `/seasonedgear repairkit add <item> <value>` | Adds a new charging material with a durability value per item |
| `/seasonedgear repairkit set <item> <value>` | Changes an accepted charging material's value |
| `/seasonedgear repairkit remove <item>` | Disables an accepted charging material |
| `/seasonedgear repairkit list` | Lists all charging materials and their values |
| `/seasonedgear repairkit reset` | Restores the default charging material list |

To get an Ancient Tome: `/give @s toolleveling:ancient_tome[stored_enchantments={"minecraft:fortune":4}]`

Use the bare key, such as `repairKitCapacity`, for config commands. The section heading is only needed in TOML. Enter lists as comma-separated values without brackets. The XP and level commands require the player to hold the item in their main hand. XP must be positive. Level may be zero. In the console omit the leading slash.

## Repair Kit materials

Modded ingots tagged `c:ingots` give up to the configured iron value. Automatic storage blocks must carry a `c:storage_blocks/<metal>` tag and convert both ways between one block and nine ingots. Use `toolleveling:repair_kit_materials` for extra materials and `toolleveling:repair_kit_blacklist` to block items. The blacklist takes priority over individual entries, which take priority over automatic values. Set an entry to zero to disable it.

**Custom charging materials:** operators can change the charging materials in-game or from the server console. For example:

```
/seasonedgear repairkit add minecraft:bone 10
/seasonedgear repairkit set minecraft:bone 25
/seasonedgear repairkit remove minecraft:bone
/seasonedgear repairkit list
/seasonedgear repairkit reset
```

These commands work with registered vanilla and modded item IDs, including tab completion. Values are durability per individual item (1 to 1,000,000). Add only accepts materials not currently enabled; Set changes an existing material. List includes the calculated values of storage blocks. Set a block directly to override its multiplier, or Remove it to disable it. Adding it again enables it with the specified value. Changing an ingot or gem also changes its automatic block value unless that block has its own entry.

Changes apply to all three kits, both crafting-grid and window charging, and are saved in the synced config. The usual capacity limits still apply. Reset restores the default charging material list and removes custom entries and block overrides; it does not change kit capacities or stored durability. `/toolleveling repairkit` works too.

## Exclusions

**Leaving gear out:** set `otherGearBlacklist` in the config to a mod ID (`somemod`) for a whole mod, or an item ID (`somemod:big_hammer`) for one item. That is useful for mods whose tools have their own levels. `minecraft` leaves out wood, gold and the rest. `otherGearEnabled` turns all of it off.

Example: `/seasonedgear config set otherGearBlacklist somemod,othermod:big_hammer`

**Leaving mobs out:** set `trainingDummyMobBlacklist` in the config to a mob ID (`somemod:big_boss`) for one mob, or a mod ID (`somemod`) for a whole mod. `minecraft:player` turns players off. The Giant and the Creaking are on it by default. Dummies that already are such a mob become a normal target with the same armor and health.

Example: `/seasonedgear config set trainingDummyMobBlacklist minecraft:giant,minecraft:creaking,somemod`

## Fletching Table

The server checks loaded vertical three-ingredient crafting recipes, including compatible modded ingredients. Add arrow types to `toolleveling:fletching_bonus_ammunition` to opt into the ordinary arrow bonus. The optional JEI and EMI categories show every recipe the table can make. The server sends that list when a player joins and after `/reload`, so use `/reload` after you change one of the settings below to update their recipe pages.

In `[fletchingTable]`, set `enableFletchingTable = false` to restore crafting grid bolt recipes. When enabled, the Fletching Table is the only station for all nine bolts, including conversions. Set `arrowOutputMultiplier` and `spectralArrowOutputMultiplier` to 1 for normal yields. Use `fletchingImportArrowRecipes`, `fletchingImportModdedRecipes` and `fletchingRecipeBlacklist` to control imports. Optional tipping switches are `fletchingAllowRegularPotions`, `fletchingAllowSplashPotions` and `fletchingAllowFlasks`.

## Compatibility

Curios adds equipment slots. GuideME adds the book. JEI and EMI provide recipe and usage displays independently. None is required for basic gameplay. See [optional mods](README.md#optional-mods) for versions and links.

Gearsmith price changes apply to new trades. Existing villager offers are saved. Use `advancementsInChat` to change announcements. For extra weapons, check the eligibility lists in [weaponOils](#weaponoils). Weapons with custom attack code may need a separate integration.

## Data packs

For a mod that replaces the enchanting table block, add the replacement's registered block ID to `data/toolleveling/tags/block/mastery_enchanting_tables.json`. A mod that only changes the vanilla table's interface needs no extra entry for the proximity check. For a custom boss, use its entity type ID in `data/toolleveling/tags/entity_type/weapon_xp_bosses.json`. Both files use the same tag format. Replace the example ID before running `/reload`.

```json
{"replace": false, "values": ["example:arcane_table"]}
```

These are normal data files, so a data pack can replace them or add to them. Paths start at `data/toolleveling/`.

| File | What it decides |
|---|---|
| `recipe/*.json` | Crafting and smithing recipes, including `blank_mastery_tome.json` |
| `tags/entity_type/weapon_xp_bosses.json` | Boss XP targets. Includes the Ender Dragon, Wither and optional `#c:bosses`. |
| `tags/block/mastery_enchanting_tables.json` | Extra enchanting table blocks that qualify for Mastery. Vanilla enchanting tables always count. |
| `recipe/brewing/*.json` | Base oil, finished oils and concentrated variants |
| `recipe/unraveling/*.json` | Recycling ingredients, outputs and durability costs |
| `tags/item/repair_kit_materials.json` | Extra charging materials |
| `tags/item/repair_kit_blacklist.json` | Items excluded from charging |
| `tags/item/fletching_bonus_ammunition.json` | Ammunition eligible for the regular arrow yield multiplier |
| `tags/item/oil_weapons.json` | Additional weapons eligible for oils |
| `tags/entity_type/oil_bosses.json` | Boss resistance and immunity to oil effects |
| `damage_type/bleed.json` | The bleeding of Hemorrhage Oil, `toolleveling:bleed`. Add it to damage type tags to change what resists it. |
| `tags/damage_type/training_dummy_lasting_damage.json` | Damage that the Training Dummy counts as an effect, not as a hit, such as the bleeding or burning of other mods. Has Minecraft's `on_fire`, `magic` and `wither`. Hemorrhage Oil always counts. |
| `loot_modifiers/*.json` | Which chests can hold a card or template. The chances are in the config |
| `trade_set/gearsmith/level_1.json` to `level_5.json` | Don't exist by default. Add them for extra Gearsmith trades, in the same format as Minecraft's own |
| `fishing_special_loot/*.json` | The Treasure Sense loot. New files work in any namespace: `{ "name": "Ocean ruins", "loot_table": "minecraft:chests/underwater_ruin_big", "chance": 0.01 }` |
| `training_dummy_lines/*.json` | What the Training Dummy of a player says, see [Talking Training Dummies](#talking-training-dummies). The mod has none itself, and new files work in any namespace |
| `loot_table/archaeology/ancient_discovery.json` | The Ancient Discovery treasure |
| `loot_table/gameplay/fishing_rare_finds.json` | The rare finds of Treasure Sense |
| `loot_table/gameplay/mineral_recovery.json` | What Mineral Recovery finds |
| `loot_table/gameplay/motherlode.json` | What Motherlode finds |
| `loot_table/entities/warden_echo_shards.json` | How many echo shards the Warden drops |
| `tags/block/pickaxe_xp_stone.json` | The stone that gives pickaxe XP, and that Stone Saver and Mineral Recovery work on |
| `tags/block/prospector_ores.json` | The ores Prospector detects (now: every ore, also from other mods) |
| `tags/block/motherlode_blocks.json` | The blocks that can hold a Motherlode treasure (now: deepslate) |
| `tags/block/hedge_trimmer_plants.json` | Small plants Hedge Trimmer cuts |
| `tags/block/area_mining_skips.json` | Blocks 3x3 Mining leaves alone, besides every block that holds something |
| `tags/item/bountiful_catch_fish.json` | Fish that Bountiful Catch doubles |
| `tags/item/rare_artifacts.json` | Items that Artifact Hunter makes likelier |
| `tags/item/protected_food.json` | Food that is never eaten automatically |
| `tags/item/tool_belt_items.json` | Extra items that fit the Tool Belt (now: spyglass, Utility Toolkit) |
| `tags/enchantment/no_ancient_tome.json` | Enchantments that are never in an Ancient Tome |

- **Dig sites** are set by files in `data/minecraft/worldgen/`. A smaller `spacing` in `structure_set/` means more of a structure (keep it larger than `separation`). A smaller `chance` in `placed_feature/desert_well.json` means more wells.

### Talking Training Dummies

Make the Training Dummy of a player say something when you hit it. One data pack can hold as many players as you like, with one file for each:

```
datapacks/dummy_lines/pack.mcmeta
datapacks/dummy_lines/data/dummy_lines/training_dummy_lines/steve.json
```

The `datapacks` folder is in the folder of your world. `dummy_lines` and `steve` are only examples: use any name you like, in small letters. Only `training_dummy_lines` has to stay as it is. `pack.mcmeta`:

```json
{
  "pack": {
    "description": "Lines for Training Dummies",
    "min_format": 121,
    "max_format": 121
  }
}
```

`steve.json`:

```json
{
  "player": "Steve",
  "hit": ["Hey, that's my good side!", "I'm telling the admin."],
  "weak": ["Did you say something?"],
  "strong": ["Ouch."],
  "lucky": ["Lucky shot."],
  "defeated": ["I'll be back."],
  "self": ["Why am I hitting myself?"]
}
```

| Group | When the dummy says one of these |
|---|---|
| `hit` | A normal hit |
| `weak` | Less than 2 damage |
| `strong` | 100 damage or more |
| `lucky` | A [random critical hit](README.md#combat). Without this group it is like any other hit |
| `defeated` | While it lies on the ground (Simulated Health) |
| `self` | The first line when Steve hits it. Without this group Steve gets the same lines as everyone |

- **Only `player` is needed.** Without `hit`, `weak`, `strong` or `defeated`, the dummy says nothing at that moment.
- **`player`** is a name or an account ID with dashes. A name is easier, an ID still works after the player changes their name.
- **Length:** up to 200 characters for a line. Short ones look best.
- **When:** at most one line every 10 seconds, and only the player who hits the dummy sees it.
- **`/reload`** loads your changes, for everyone on the server. Players don't have to install anything. If a file has a mistake, the server log says which one.
- With two files for the same player, only the first one by name counts.
- Lines for dhtdesign, who made this mod, are built in, and a data pack can't change them. `trainingDummyAuthorLines` turns them off.

### Adding a tag entry

Save this example as `data/toolleveling/tags/item/repair_kit_materials.json` inside your pack. Replace the sample ID with a registered item. Keep `replace` false to preserve other packs’ entries.

```json
{
  "replace": false,
  "values": ["example:brass_ingot"]
}
```

Use `/reload`, then check `/seasonedgear repairkit list`. The [bundled data files](src/main/resources/data/toolleveling) provide more examples.

### Unraveling datapacks

Add a JSON file such as `data/mypack/recipe/unraveling/rope.json`. Replace the example item IDs with those from your pack. Use an ingredient tag such as `#minecraft:wool` to accept any member, including mixed variants. Override a default by using its exact path, for example `data/toolleveling/recipe/unraveling/wool.json`. Run `/reload` after changes.

```json
{
  "type": "toolleveling:unraveling",
  "ingredient": "example:hemp_rope",
  "count": 1,
  "result": { "id": "example:hemp_fiber", "count": 4 },
  "durability_cost": 2,
  "group": "textile"
}
```

Input `count` is 1 to 8. The default count and durability cost are both 1. Groups are `textile` (default), `equipment` and `decorative`. The synced `[unraveling]` settings are `enabled`, `allowTextileRecycling`, `allowEquipmentRecycling`, `allowDecorativeRecycling` and `durabilityMultiplier` (default 1.0, rounded up after multiplying the total cost).

Recipes reject installed cards. Optional `allow_damaged`, `allow_enchanted`, `allow_leveled` and `allow_custom_name` default to false. Keep `require_empty` true to protect bundles, containers and loaded projectiles. Custom inventories stored in mod-specific components need separate checks. Consumed materials lose all data and contents. Check recovery ratios against your pack's crafting recipes.

## Settings reference

These are the defaults shipped with this build. Search for a key or select a TOML section below. In-game commands use the synced keys. Client preferences appear last.

- [leveling](#leveling) · [otherGear](#othergear) · [perks](#perks) · [upgrade](#upgrade) · [durability](#durability) · [veinMiner](#veinminer)
- [outline](#outline) · [lumberjack](#lumberjack) · [barkStripper](#barkstripper) · [forestry](#forestry) · [pickaxe](#pickaxe) · [pickaxePerks](#pickaxeperks)
- [shovel](#shovel) · [hoe](#hoe) · [sword](#sword) · [randomCriticals](#randomcriticals) · [swordPerks](#swordperks) · [spear](#spear)
- [trident](#trident) · [armor](#armor) · [shield](#shield) · [bow](#bow) · [fishingRod](#fishingrod) · [shears](#shears)
- [brush](#brush) · [repairKit](#repairkit) · [utilityUpgrades](#utilityupgrades) · [quiver](#quiver) · [rocketPouch](#rocketpouch) · [lunchBox](#lunchbox)
- [toolBelt](#toolbelt) · [utilityToolkit](#utilitytoolkit) · [potionVial](#potionvial) · [cardStation](#cardstation) · [salvaging](#salvaging) · [enchantingTable](#enchantingtable) · [masteryTome](#masterytome)
- [ancientTome](#ancienttome) · [wanderingTrader](#wanderingtrader) · [upgradeTemplate](#upgradetemplate) · [gearsmith](#gearsmith) · [trainingDummy](#trainingdummy) · [advancements](#advancements)
- [leveledLoot](#leveledloot) · [specialPerks](#specialperks) · [fletchingTable](#fletchingtable) · [weaponOils](#weaponoils) · [unraveling](#unraveling) · [Client](#client)

### leveling

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `firstLevelXp` | `21.0` | 1.0 to 100000.0 | XP needed to go from level 0 to level 1. |
| `xpGrowth` | `1.08` | 1.0 to 10.0 | Each level costs this many times more XP than the one before. 1.08 = +8% per level. 1.0 = every level costs the same. |
| `stoneMaxLevel` | `5` | 1 to 1000 | Top level of the first tier: stone tools and leather armor. They can be upgraded to copper at this level. |
| `copperMaxLevel` | `10` | 1 to 1000 | Top level of the copper tier (copper starts where stone and leather end). The tool can be upgraded to iron at this level. |
| `ironMaxLevel` | `20` | 1 to 1000 | Top level of the iron tier (iron starts where copper ends). Upgrade to diamond at this level. |
| `diamondMaxLevel` | `40` | 1 to 1000 | Top level of the diamond tier (diamond starts where iron ends). Upgrade to netherite at this level. |
| `netheriteMaxLevel` | `50` | 1 to 1000 | Top level of the netherite tier (netherite starts where diamond ends). The highest level a tool can reach. |

[Back to settings](#settings-reference)

### otherGear

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `otherGearEnabled` | `true` | Boolean | false = only the items this mod has perks for level up. Other gear keeps its level for when you turn this back on. |
| `otherGearMaxLevel` | `50` | 1 to 1000 | Top level of other gear. |
| `otherGearBlacklist` | `[]` | List | Other gear that must not level up. A mod ID leaves out everything from that mod, an item ID leaves out one item. Example: [\ , \ ]. \  leaves out wood, gold, chainmail, maces, turtle helmets and elytra. Good for mods whose tools already have levels of their own. Items with perks from this mod are never left out. |

[Back to settings](#settings-reference)

### perks

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `durabilityBonus` | `0.25` | 0.0 to 10.0 | Extra max durability per durability perk. 0.25 = +25% of the tool's normal durability. |
| `speedBonus` | `0.20` | 0.0 to 10.0 | Extra mining/chopping/digging speed per speed perk (pickaxes, axes, shovels and shears), and extra brushing speed (brushes). 0.20 = +20%. |

[Back to settings](#settings-reference)

### upgrade

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `copperUpgradeItem` | `"minecraft:copper_ingot"` | Text | Item needed in the offhand to upgrade stone tools and leather armor -> copper. |
| `copperUpgradeCount` | `3` | 0 to 64 | How many of that item the stone or leather -> copper upgrade uses. |
| `ironUpgradeItem` | `"minecraft:iron_ingot"` | Text | Item needed in the offhand to upgrade copper -> iron (item ID, like minecraft:iron_ingot). |
| `ironUpgradeCount` | `3` | 0 to 64 | How many of that item the copper -> iron upgrade uses. |
| `diamondUpgradeItem` | `"minecraft:diamond"` | Text | Item needed in the offhand to upgrade iron -> diamond. |
| `diamondUpgradeCount` | `3` | 0 to 64 | How many of that item the iron -> diamond upgrade uses. |
| `netheriteUpgradeItem` | `"minecraft:netherite_ingot"` | Text | Item needed in the offhand to upgrade diamond -> netherite. |
| `netheriteUpgradeCount` | `1` | 0 to 64 | How many of that item the diamond -> netherite upgrade uses. |

[Back to settings](#settings-reference)

### durability

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `lowDurabilityWarning` | `0.10` | 0.0 to 1.0 | Show a warning on every use once durability is at or below this share of the max. 0.10 = 10%. |
| `brokenAtUsesLeft` | `2` | 2 to 100 | The tool becomes 'broken' (can't mine or attack until repaired) with this many uses left. Keep it at 2 or more: hitting a mob costs 2 durability, and at 0 vanilla would destroy the tool. |

[Back to settings](#settings-reference)

### veinMiner

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `veinMinerUnlockLevel` | `5` | 0 to 1000 | Pickaxe level that unlocks Vein Miner, with the first number of veinMinerSizes. |
| `veinMinerLevels` | `[5, 10, 15, 20, 25, 30, 35, 40, 45]` | Nonempty list | Pickaxe levels at which Vein Miner mines more blocks at once, from low to high. The first one is the unlock level: change that with veinMinerUnlockLevel. |
| `veinMinerSizes` | `[4, 8, 16, 24, 32, 40, 48, 56, 64]` | Nonempty list | How many blocks are mined at once from each of those levels (the block you mine counts). Same order as veinMinerLevels. |
| `veinMinerMaxBlocks` | `64` | 1 to 512 | Never more blocks at once than this, whatever veinMinerSizes says. |
| `veinMinerAllBlocksLevel` | `50` | 0 to 1000 | Pickaxe level from which Shapeless also mines blocks that aren't ores. |
| `veinMinerShapesLevel` | `50` | 0 to 1000 | Pickaxe level that unlocks the tunnel shapes. |
| `veinMinerTunnelsEnabled` | `true` | Boolean | false = no tunnel shapes, only Shapeless. |
| `veinMinerTunnelShapes` | `["1x1", "1x2", "mining", "escape", "3x3"]` | List | The tunnel shapes players can choose: 1x1, 1x2, mining (diagonally down), escape (diagonally up) and 3x3. Shapeless is always there. 3x3 also needs the 3x3 or 5x5 Mining card. |
| `veinMinerDefaultShape` | `"shapeless"` | Text | The shape of a tool for which the player hasn't chosen one yet: shapeless, 1x1, 1x2, mining, escape or 3x3. |
| `veinMinerShapeScrolling` | `true` | Boolean | Hold the Vein Miner key and scroll to change the shape. false = the mouse wheel always changes the hotbar slot. |
| `veinMinerOrePriority` | `true` | Boolean | true = mining an ore always mines its vein, whatever shape is chosen. false = with a tunnel shape, an ore starts a tunnel too. |
| `veinMinerBlocksPerTick` | `8` | 1 to 512 | How many of the extra blocks are mined per tick (20 ticks = 1 second). Lower = lighter for the server, but slower. |
| `veinMinerMaxHardnessRatio` | `2.0` | 1.0 to 1000.0 | Tunnels leave blocks that are more than this many times harder than the block you mine. 2.0 = the same as 3x3 Mining. |
| `veinMinerBlacklist` | `[]` | List | Blocks Vein Miner never mines, and doesn't start on. A block ID leaves out one block, a mod ID every block of that mod. Example: [\ , \ ]. |
| `exhaustionPerExtraBlock` | `0.25` | 0.0 to 40.0 | Hunger cost for each EXTRA block, and for each extra block of Hedge Trimmer on Void. 4.0 = 1 point of saturation (or hunger once saturation is empty), so 0.25 = 1 point for every 16 blocks. |
| `veinMinerOutlineEnabled` | `true` | Boolean | While the Vein Miner key is held, the blocks that will be mined get an outline. |
| `veinOutlineThroughBlocks` | `true` | Boolean | The outline of ores: true = you also see it through stone. false = only on ores you can already see. Of other blocks you always see only the visible parts. |

[Back to settings](#settings-reference)

### outline

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `outlineBrightness` | `70` | 0 to 100 | How light the outline is, in percent. 100 = white, 70 = light gray, 0 = black. Around 50 it is hard to see on stone. |

[Back to settings](#settings-reference)

### lumberjack

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `unlockLevel` | `30` | 0 to 1000 | Axe level that unlocks Lumberjack. |
| `extraTimePerLog` | `0.13` | 0.0 to 10.0 | Each extra log in the tree adds this much of one log's chopping time. 0.13 = a 32-log tree takes about 5x as long as one log (3 seconds -> about 15 seconds). 0 = no slowdown. |
| `maxLogs` | `256` | 1 to 4096 | Most logs felled at once (giant jungle trees can have 200+). |
| `maxLeaves` | `1024` | 0 to 8192 | Most leaves cleared at once after felling. |
| `minNaturalLeaves` | `4` | 0 to 100 | A tree only counts as natural if its logs touch at least this many natural leaves. Stops Lumberjack on log buildings. |
| `leafLogRadius` | `4` | 0 to 10 | After felling, a leaf is only removed if no other log is within this many blocks, so nearby trees keep their leaves. |
| `leafSpread` | `6` | 0 to 16 | How far (in leaf blocks) leaf clearing spreads out from the felled logs. |

[Back to settings](#settings-reference)

### barkStripper

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `barkStripperLevels` | `[10, 20, 30, 40, 50]` | Nonempty list | Axe levels at which Bark Stripper strips more logs. The first one unlocks it. |
| `barkStripperSizes` | `[8, 16, 32, 64, 128]` | Nonempty list | Most logs stripped at once from each level above (the log you click counts). Same order as barkStripperLevels. At most 1024. |
| `barkStripperDurability` | `1` | 0 to 100 | Durability each stripped log costs. Unbreaking works as normal. 0 = free. |
| `barkStripperOutline` | `true` | Boolean | While you sneak and look at a log, the logs that will be stripped get an outline. false = no outline. |
| `barkStripperOutlineThroughBlocks` | `false` | Boolean | true = you also see that outline through other blocks. false = only where you can see the logs. |

[Back to settings](#settings-reference)

### forestry

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `timberSaverLevels` | `[5, 15, 25, 35, 45]` | Nonempty list | Timber Saver: axe levels at which natural logs more often cost no durability. The first one unlocks it. |
| `timberSaverChance` | `[0.05, 0.10, 0.15, 0.20, 0.25]` | Nonempty list | Chance per natural log to use no durability, from each level above. Same order as timberSaverLevels. 0.25 = 25%. Unbreaking still works too. |
| `seedCollectorLevels` | `[20, 30, 40, 50]` | Nonempty list | Seed Collector: axe levels at which a second sapling gets more likely. The first one unlocks it. |
| `seedCollectorChance` | `[0.10, 0.20, 0.30, 0.40]` | Nonempty list | When natural leaves drop a sapling: chance of one more, from each level above. Same order as seedCollectorLevels. 0.40 = 40%. Counts for leaves cleared by Lumberjack and leaves you break with the axe. |
| `reforestationLevel` | `40` | 0 to 1000 | Axe level that unlocks Reforestation: trees felled with Lumberjack are replanted. |
| `reforestationSaplings` | `["minecraft:mangrove_leaves=minecraft:mangrove_propagule", "minecraft:azalea_leaves=minecraft:azalea", "minecraft:flowering_azalea_leaves=minecraft:flowering_azalea", "minecraft:red_poplar_leaves=minecraft:poplar_sapling", "minecraft:orange_poplar_leaves=minecraft:poplar_sapling", "minecraft:yellow_poplar_leaves=minecraft:poplar_sapling"]` | List | Which sapling belongs to which leaves, as leaves ID=sapling ID. Only needed when the names don't match: birch_leaves and birch_sapling find each other without being listed, also in other mods. |
| `timberMasterLevel` | `50` | 0 to 1000 | Axe level that unlocks Timber Master: natural logs sometimes drop one more log. |
| `timberMasterChance` | `0.10` | 0.0 to 1.0 | Chance per natural log of one more log. 0.10 = 10%. |

[Back to settings](#settings-reference)

### pickaxe

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `oreXpPerDrop` | `2.0` | 0.0 to 100.0 | XP for each item a natural ore drops, so Fortune gives more. Ores a player placed give none. Parts are rounded by chance: 0.5 = every other item on average. |
| `stoneBlocksPerXp` | `20` | 0 to 100000 | How many natural stone blocks (stone, deepslate, granite, netherrack ...) a pickaxe mines for 1 XP. Placed blocks don't count. 20 = 1 XP for every 20 blocks. 0 = no XP from stone. |
| `pickaxeMinDigTicks` | `2` | 2 to 200 | Pickaxes never mine a block faster than this many ticks (20 ticks = 1 second), whatever the level or Efficiency. Only exception: normal stone, with a pickaxe at the highest level (netherite, 50) while you have the Haste effect. 2 = 0.1 seconds, the fastest that isn't instant. |

[Back to settings](#settings-reference)

### pickaxePerks

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `stoneSaverLevels` | `[5, 15, 25, 35, 45]` | Nonempty list | Stone Saver: pickaxe levels at which natural stone more often costs no durability. The first one unlocks it. |
| `stoneSaverChance` | `[0.05, 0.10, 0.15, 0.20, 0.25]` | Nonempty list | Chance per natural stone block to use no durability, from each level above. Same order as stoneSaverLevels. 0.25 = 25%. Unbreaking still works too. |
| `prospectorLevels` | `[15, 25, 35, 45]` | Nonempty list | Prospector: pickaxe levels at which it detects ores from farther away. The first one unlocks it. |
| `prospectorRadius` | `[4, 6, 8, 10]` | Nonempty list | How many blocks away it detects ores, from each level above. Same order as prospectorLevels. At most 32. |
| `prospectorCooldown` | `15` | 0 to 3600 | Seconds between two scans of the same player, also with another pickaxe. |
| `prospectorDurabilityCost` | `2` | 0 to 1000 | Durability the pickaxe loses for each scan. 0 = free. Unbreaking doesn't save it. |
| `mineralRecoveryLevels` | `[30, 40, 50]` | Nonempty list | Mineral Recovery: pickaxe levels at which natural stone in the Overworld more often drops a mineral too. The first one unlocks it. |
| `mineralRecoveryChance` | `[0.005, 0.01, 0.015]` | Nonempty list | Chance per natural stone block, from each level above. Same order as mineralRecoveryLevels. 0.015 = 1.5%. |
| `deepMinerLevels` | `[40, 50]` | Nonempty list | Deep Miner: pickaxe levels at which mining underwater and in the air gets less slow. The first one unlocks it. |
| `deepMinerReduction` | `[0.25, 0.50]` | Nonempty list | How much smaller the penalty gets, from each level above. Same order as deepMinerLevels. Without it you mine at 20% speed underwater, and at 20% in the air. 0.25 = 40% speed, 0.50 = 60%, 1.0 = no penalty. |
| `motherlodeLevel` | `50` | 0 to 1000 | Pickaxe level that unlocks Motherlode: natural deepslate deep in the Overworld very rarely drops a treasure too. |
| `motherlodeChance` | `0.0005` | 0.0 to 1.0 | Chance per block. 0.0005 = 0.05%, about one treasure in 2000 blocks. |
| `motherlodeMaxY` | `0` | -2048 to 2048 | Highest Y level at which Motherlode works. 0 = at Y 0 and below. |

[Back to settings](#settings-reference)

### shovel

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `shovelXpPerBlock` | `1.0` | 0.0 to 100.0 | XP for each natural block a shovel digs (dirt, grass, sand, gravel, clay ...). Placed blocks and thin snow layers give none. 1 = the same as an axe gets per log. Parts are rounded by chance: 0.5 = every other block on average. |
| `shovelMinDigTicks` | `2` | 2 to 200 | Shovels never dig a block faster than this many ticks (20 ticks = 1 second), whatever the level or Efficiency. With the Haste effect there is no limit. 2 = 0.1 seconds, the fastest that isn't instant. |
| `columnClearerLevel` | `30` | 0 to 1000 | Shovel level that unlocks Column Clearer. |
| `columnClearerBottomOnly` | `false` | Boolean | true = only works on the very bottom block of a column (no sand or gravel under it). false = works from any block of the column: everything above the block you dig comes down. |
| `columnClearerMaxBlocks` | `64` | 1 to 512 | Most blocks cleared above the block you dig. |
| `columnClearerTimePerBlock` | `1.0` | 0.0 to 10.0 | Each block that comes down with the one you dig adds this much of one block's digging time. 1 = the full time: a column of 10 takes 10x as long as one block. 0 = no extra time. |
| `shovelVeinMinerLevel` | `50` | 0 to 1000 | Shovel level that unlocks Vein Miner, on every block a shovel is made for and with all shapes. Its other settings are in veinMiner. The number of blocks is what veinMinerSizes gives a pickaxe of the same level. |

[Back to settings](#settings-reference)

### hoe

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `hoeXpPerCrop` | `1.0` | 0.0 to 100.0 | XP for each ripe crop harvested with a hoe, by right-click or by breaking it. Unripe crops give none. Parts are rounded by chance: 0.5 = every other crop on average. |
| `areaHarvestLevels` | `[4, 8, 20, 30]` | Nonempty list | Area Harvest: hoe levels that make the harvested square bigger. Pairs with areaHarvestSizes. Below the first one only the clicked crop is harvested. |
| `areaHarvestSizes` | `[3, 5, 9, 11]` | Nonempty list | Width of the harvested square at each of those levels: 3 = 3x3, 11 = 11x11. Use odd numbers, 15 at most. |
| `hoeHarvestDurability` | `1` | 0 to 1000 | Durability one right-click harvest costs, however many crops it harvests. Unbreaking helps. 0 = free. |
| `greenThumbLevel` | `25` | 0 to 1000 | Hoe level that unlocks Green Thumb: harvesting has a small chance to make a nearby crop grow. |
| `greenThumbChance` | `0.05` | 0.0 to 1.0 | Green Thumb: chance for each ripe crop you harvest to make one nearby crop grow. 0.05 = 5%, so a full 11x11 harvest (121 crops) makes about 6 crops grow. |
| `greenThumbRadius` | `3` | 1 to 8 | Green Thumb: how many blocks away (in each direction, same height) the growing crop can be. |
| `greenThumbStages` | `1` | 1 to 7 | Green Thumb: growth stages it adds. Wheat, carrots and potatoes need 7 stages to ripen, beetroots and nether wart 3. |
| `seedSaverLevels` | `[10, 20, 30, 40, 50]` | Nonempty list | Seed Saver: hoe levels at which a harvested crop is more often replanted without using a seed. The first one unlocks it. Only does something while Mass Planting replants. |
| `seedSaverChance` | `[0.05, 0.10, 0.15, 0.20, 0.25]` | Nonempty list | Chance per harvested crop, from each level above. Same order as seedSaverLevels. 0.25 = 25%. |
| `massPlantingAreaLevels` | `[6, 10, 25, 35]` | Nonempty list | Mass Planting: hoe levels at which sneak + right-click with seeds in the offhand plants a bigger square. The first one unlocks it, and from then on harvested crops are replanted too. |
| `massPlantingSizes` | `[3, 5, 9, 11]` | Nonempty list | Width of the planted square at each of those levels: 3 = 3x3, 11 = 11x11. Use odd numbers, 15 at most. |
| `massPlantingDurability` | `1` | 0 to 1000 | Durability one Mass Planting click costs, however many crops it plants. Unbreaking helps. 0 = free. |
| `soilKeeperLevels` | `[30, 40, 50]` | Nonempty list | Soil Keeper: hoe levels at which the player holding the hoe tramples farmland less often. The first one unlocks it. |
| `soilKeeperChance` | `[0.50, 0.75, 1.0]` | Nonempty list | Chance that farmland is not trampled, from each level above. Same order as soilKeeperLevels. 1.0 = never trampled. |
| `cultivatorLevels` | `[40, 45, 50]` | Nonempty list | Cultivator: hoe levels at which sneak + right-click with bone meal in the offhand fertilizes a bigger square. The first one unlocks it. |
| `cultivatorSizes` | `[3, 5, 7]` | Nonempty list | Width of the fertilized square at each of those levels: 3 = 3x3, 7 = 7x7. Use odd numbers, 15 at most. |
| `cultivatorDurability` | `1` | 0 to 1000 | Durability one Cultivator click costs, however many crops it fertilizes. Unbreaking helps. 0 = free. |
| `bountifulHarvestLevel` | `50` | 0 to 1000 | Hoe level that unlocks Bountiful Harvest: ripe crops sometimes drop one more. |
| `bountifulHarvestChance` | `0.10` | 0.0 to 1.0 | Bountiful Harvest: chance per ripe crop. 0.10 = 10%, so a full 11x11 harvest (121 crops) gives about 12 more. Fortune doesn't raise it. |

[Back to settings](#settings-reference)

### sword

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `damageBonus` | `0.20` | 0.0 to 10.0 | Extra attack damage per milestone, as a share of the weapon's normal damage. 0.20 = +20%. Also counts for a spear's charge. |
| `swingSpeedBonus` | `0.20` | 0.0 to 10.0 | Extra attack (swing) speed per milestone, as a share of the weapon's normal attack speed. 0.20 = +20%. |
| `bossKillXpMultiplier` | `3.0` | 1.0 to 100.0 | Multiplies health-based kill XP for all supported weapons, including bows and tridents. Orb XP is unchanged. |
| `xpPerKillHealth` | `0.1` | 0.0 to 100.0 | Swords and spears only get XP when they kill a mob (not per swing): this share of the mob's max health as XP. 0.1 = 10%: a zombie (20 health) gives 2 XP. Small amounts are rounded by chance. Killing players gives no XP. |
| `lifesteal` | `0.2` | 0.0 to 10.0 | Netherite sword perk: heal the player for this share of the melee damage dealt. 0.2 = heal 20% of the damage (default), 1.0 = all of it, 0 = off. |
| `lifestealMainTargetOnly` | `true` | Boolean | true = Lifesteal only heals from the mob you aim at. false = every mob in a sweep heals you too, so crowds can heal you faster than they hurt you. |
| `orbXpShare` | `0.05` | 0.0 to 0.05 | Share of a mob's experience orbs the sword or spear absorbs when it kills the mob (the player gets the rest). 0.05 = 5% (the most allowed). Small amounts are rounded by chance, e.g. 0.25 XP = 25% chance of 1 XP. 0 = off. |
| `xpCostMultiplier` | `1.5` | 1.0 to 10.0 | Swords and spears need this many times more XP per level than pickaxes and axes (they also earn XP from orbs). 1.5 = +50%. |

[Back to settings](#settings-reference)

### randomCriticals

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `randomCriticalChance` | `0.03` | 0.0 to 1.0 | Chance per hit. 0.03 = 3%, 0 = off. The attack bar must be full. A critical hit does 50% more damage, without the part from enchantments. Critical hits from jumping always work as normal. |

[Back to settings](#settings-reference)

### swordPerks

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `wideSweepLevels` | `[10, 20, 30, 40, 50]` | Nonempty list | Wide Sweep: sword levels at which sweep attacks cover a bigger area. The first one unlocks it. |
| `wideSweepBlocks` | `[0.5, 1.0, 1.5, 2.0, 2.5]` | Nonempty list | Extra blocks of sweep radius from each level above (not added up). Same order as wideSweepLevels. Minecraft sweeps mobs up to 1 block around the target and 3 blocks from you: both get this much longer. |
| `executionerLevels` | `[20, 30, 40, 50]` | Nonempty list | Executioner: sword levels that raise the damage against weakened enemies. The first one unlocks it. |
| `executionerDamage` | `[0.15, 0.20, 0.25, 0.30]` | Nonempty list | Extra damage from each level above (not added up). Same order as executionerLevels. 0.15 = +15%. |
| `executionerHealth` | `0.2` | 0.0 to 1.0 | Executioner only works on enemies below this share of their max health. 0.2 = 20%. |
| `battleFrenzyLevel` | `30` | 0 to 1000 | Sword level that unlocks Battle Frenzy: killing hostile mobs makes you attack faster for a while. |
| `battleFrenzySpeed` | `0.05` | 0.0 to 10.0 | Battle Frenzy: extra attack speed per kill (stack). 0.05 = +5%. |
| `battleFrenzyMaxStacks` | `5` | 1 to 100 | Battle Frenzy: the most stacks you can have. 5 stacks of 5% = +25%. |
| `battleFrenzySeconds` | `8.0` | 0.0 to 3600.0 | Battle Frenzy: how many seconds it lasts after your last kill. |
| `finishingBlowLevel` | `40` | 0 to 1000 | Sword level that unlocks Finishing Blow: killing a hostile mob with a fully charged attack recharges the sword at once. |

[Back to settings](#settings-reference)

### spear

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `extendedReachLevels` | `[15, 30, 45]` | Nonempty list | Extended Reach: spear levels at which stabs and charges reach further. The first one unlocks it. |
| `extendedReachBlocks` | `[0.5, 1.0, 1.5]` | Nonempty list | Extra blocks of reach from each level above (not added up). Same order as extendedReachLevels. A normal spear reaches 4.5 blocks. A spear you already hold changes when you select it again. |
| `impaleLevels` | `[25, 40, 50]` | Nonempty list | Impale: spear levels at which a stab drives on into more enemies behind the one you hit. The first one unlocks it. |
| `impaleTargets` | `[2, 3, 4]` | Nonempty list | How many enemies in a row Impale can bring one stab to, from each level above. Same order as impaleLevels. Minecraft's own stab already hits every enemy within reach for full damage. Those count here, but are never skipped or weakened. |
| `impaleDamage` | `[0.75, 0.50, 0.25]` | Nonempty list | Share of the stab's damage for the 2nd, 3rd, 4th ... enemy in the row, when it stands beyond the spear's normal reach. 0.75 = 75%. Enemies after the end of this list get the last value. |
| `impaleExtraReach` | `3.0` | 0.0 to 32.0 | How many blocks past the spear's reach Impale drives on. Walls stop it. |
| `armorPiercerLevels` | `[35, 40, 50]` | Nonempty list | Armor Piercer: spear levels at which stabs and charges ignore more armor. The first one unlocks it. |
| `armorPiercerShares` | `[0.10, 0.15, 0.25]` | Nonempty list | Share of the enemy's armor protection that is ignored from each level above. Same order as armorPiercerLevels. 0.25 = 25%. |
| `relentlessChargeLevel` | `50` | 0 to 1000 | Spear level that unlocks Relentless Charge: a kill during a charge restarts it at full power, and you keep sprinting. |

[Back to settings](#settings-reference)

### trident

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `tridentMaxLevel` | `50` | 1 to 1000 | Highest level a trident can reach. |
| `tidalThrustLevels` | `[5, 15, 25, 35, 45]` | Nonempty list | Tidal Thrust: trident levels at which you swim faster while you hold it in your main hand. The first one unlocks it. |
| `tidalThrustSpeed` | `[0.10, 0.20, 0.30, 0.40, 0.50]` | Nonempty list | Extra swimming speed from each level above (not added up). Same order as tidalThrustLevels. 0.50 = +50%. |
| `stormChannelLevels` | `[15, 30, 45]` | Nonempty list | Storm Channel: trident levels at which it does more damage while rain falls on you. The first one unlocks it. |
| `stormChannelDamage` | `[0.15, 0.30, 0.50]` | Nonempty list | Extra damage from each level above (not added up), for melee, throws and Riptide. Same order as stormChannelLevels. 0.50 = +50%. It never raises the extra damage of Impaling. |
| `swiftReturnLevels` | `[25, 35, 45]` | Nonempty list | Swift Return: trident levels at which a trident with Loyalty flies back faster. The first one unlocks it. |
| `swiftReturnReduction` | `[0.20, 0.35, 0.50]` | Nonempty list | How much shorter the way back takes, from each level above (not added up). Same order as swiftReturnLevels. 0.50 = half the time. 0.90 at most. |
| `aquaAffinityLevel` | `35` | 0 to 1000 | Trident level that unlocks Aqua Affinity: faster attacks and more damage while your head is underwater. |
| `aquaAffinityAttackSpeed` | `0.15` | 0.0 to 10.0 | Aqua Affinity: extra attack speed underwater. 0.15 = +15%. |
| `aquaAffinityDamage` | `0.15` | 0.0 to 10.0 | Aqua Affinity: extra damage underwater, for melee, throws and Riptide. 0.15 = +15%. Adds up with Storm Channel, and never raises Impaling. |
| `riptideMasteryLevel` | `50` | 0 to 1000 | Trident level that unlocks Riptide Mastery: a stronger Riptide launch that costs less durability. |
| `riptideMasteryDistance` | `0.25` | 0.0 to 10.0 | Riptide Mastery: how much stronger the launch is. 0.25 = +25%. In water you get about that much further, in the air it also depends on the angle. |
| `riptideMasteryDurabilitySaving` | `0.50` | 0.0 to 1.0 | Riptide Mastery: chance that a launch costs no durability. 0.50 = 50%. Unbreaking still works on the other launches. |

[Back to settings](#settings-reference)

### armor

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `armorDamageXpShare` | `0.20` | 0.0 to 10.0 | XP from damage you take: every worn leveling piece gets this share of the damage as XP. Counted before your armor makes it smaller. 0.20 = 20%: taking 10 damage (5 hearts) gives each piece 2 XP. Small amounts are rounded by chance. |
| `armorDamageXpCap` | `40.0` | 0.0 to 100000.0 | The most damage one hit can count for in armorDamageXpShare, so a huge hit (like /kill) doesn't give huge XP. 40 = 20 hearts. |
| `armorXpPerKillHealth` | `0.1` | 0.0 to 100.0 | XP when you kill a mob with any weapon: every worn leveling piece gets this share of the mob's max health. 0.1 = 10%: a zombie (20 health) gives each piece 2 XP. Killing players gives no XP. 0 = off. |
| `armorLevelUpRepair` | `0.10` | 0.0 to 1.0 | Every level an armor piece gains repairs this share of its max durability. 0.10 = 10%. 0 = off. Levels from a Mastery Tome repair too: 5 levels = 50%. |
| `armorOrbXpShare` | `0.10` | 0.0 to 1.0 | Share of a killed mob's XP orbs your armor absorbs (you get the rest). Every worn piece gets that amount. 0.10 = 10%. |
| `armorPointsBonus` | `0.05` | 0.0 to 10.0 | Extra armor per milestone (levels ending in 0), as a share of the piece's own armor. 0.05 = +5%. 0 = off. |
| `armorToughnessBonus` | `0.02` | 0.0 to 10.0 | Extra armor toughness per milestone (levels ending in 0), as a share of the piece's own toughness. 0.02 = +2%. 0 = off. |
| `armorHealthLevels` | `[30, 40, 50]` | Nonempty list | Armor levels that give extra max health (each piece on its own). Pairs with armorHealthSteps. Only used when armorHealthEnabled is true. |
| `armorHealthSteps` | `[2.0, 2.0, 1.0]` | Nonempty list | Extra max health given at each of those levels, in health points (2 = 1 heart). They add up: 2, 2, 1 = 1 heart at 30, 1 more at 40, half a heart at 50 = 2.5 hearts per piece, 10 hearts for a full set. |
| `quickLearnerLevel` | `5` | 0 to 1000 | Helmet level that unlocks Quick Learner: more experience from orbs. |
| `quickLearnerBonus` | `0.10` | 0.0 to 10.0 | How much more experience orbs give you. 0.10 = +10%. Mending does not use the bonus. 0 = off. |
| `helmetBreathLevel` | `15` | 0 to 1000 | Helmet level that unlocks longer breath underwater. |
| `helmetBreathBonus` | `1.0` | 0.0 to 1000.0 | How much longer your breath lasts with that perk. 1.0 = +100%, so twice as long (15 seconds -> 30). 0 = off. Each level of Respiration also adds 1.0, so with Respiration III it lasts 5x as long instead of 4x. |
| `helmetNightVisionLevel` | `30` | 0 to 1000 | Helmet level that unlocks Night Vision (switch it with the Night Vision key, B). |
| `helmetNightVisionLight` | `7` | 1 to 15 | How bright the helmet's Night Vision makes dark places, as a block light level (a torch is 14, one less per block away from it). 7 = like standing 7 blocks from a torch. Never brighter than a Night Vision potion, which you reach at about 11. A real Night Vision potion always keeps its full brightness. |
| `dangerSenseLevel` | `40` | 0 to 1000 | Helmet level that unlocks Danger Sense: while you sneak, hostile mobs near you get an outline that only you see. |
| `dangerSenseRadius` | `12.0` | 1.0 to 64.0 | How far away Danger Sense shows mobs, in blocks. |
| `helmetImmunityLevel` | `50` | 0 to 1000 | Helmet level that makes you immune to the Blindness and Darkness effects. |
| `quickClimbLevel` | `5` | 0 to 1000 | Leggings level that unlocks Quick Climb: you climb ladders, vines and similar blocks faster. |
| `quickClimbBonus` | `0.50` | 0.0 to 5.0 | How much faster you climb up. 0.50 = +50%. Going down stays the same. 0 = off. |
| `leggingsSprintLevel` | `15` | 0 to 1000 | Leggings level that makes sprinting cost less hunger. |
| `leggingsSprintSaving` | `0.50` | 0.0 to 1.0 | How much less hunger sprinting and sprint-jumping cost. 0.50 = 50% less, 1.0 = free, 0 = off. |
| `leggingsSpeedLevel` | `30` | 0 to 1000 | Leggings level that makes you move faster. |
| `leggingsSpeedBonus` | `0.10` | 0.0 to 10.0 | How much faster you move with that perk. 0.10 = +10% (a Speed I potion is +20%). 0 = off. |
| `quickRecoveryLevel` | `40` | 0 to 1000 | Leggings level that unlocks Quick Recovery: Slowness and Weakness end sooner. |
| `quickRecoveryReduction` | `0.50` | 0.0 to 0.95 | How much shorter those effects are. 0.50 = half as long. Effects of 2 seconds or less stay as they are. 0 = off. |
| `leggingsSlowdownLevel` | `50` | 0 to 1000 | Leggings level that makes cobwebs, soul sand, honey, sweet berry bushes and powder snow slow you less. |
| `leggingsSlowdownReduction` | `0.50` | 0.0 to 1.0 | How much of that slowdown is taken away. 0.50 = half of it, 1.0 = those blocks never slow you, 0 = off. |
| `environmentalFirstLevel` | `5` | 0 to 1000 | Chestplate level that unlocks the first stage of Environmental Protection: less damage from cactus, sweet berry bushes and freezing. |
| `environmentalFirstReduction` | `0.50` | 0.0 to 1.0 | How much less damage those three do in the first stage. 0.50 = 50% less. |
| `environmentalProtectionLevel` | `15` | 0 to 1000 | Chestplate level for the full Environmental Protection: no damage from cactus, sweet berry bushes, freezing and magma blocks, less damage from fire and lava, and you burn for a shorter time. |
| `environmentalFireReduction` | `0.50` | 0.0 to 1.0 | How much less damage fire, campfires and burning do. 0.50 = 50% less, 1.0 = none, 0 = normal damage. |
| `environmentalLavaReduction` | `0.50` | 0.0 to 1.0 | How much less damage lava does. 0.50 = 50% less, 1.0 = none, 0 = normal damage. |
| `environmentalBurnTimeReduction` | `0.50` | 0.0 to 1.0 | How much shorter you burn. 0.50 = half as long. Works on what is left after Fire Protection. |
| `purityLevel` | `20` | 0 to 1000 | Chestplate level that unlocks Purity: Poison and Wither end sooner. |
| `purityReduction` | `0.50` | 0.0 to 0.95 | How much shorter those effects are. 0.50 = half as long. Effects of 2 seconds or less stay as they are. 0 = off. |
| `guardianLevel` | `30` | 0 to 1000 | Chestplate level that unlocks Guardian: a barrier that takes damage before your hearts do. The shield above the XP level shows how much is left. |
| `guardianAbsorption` | `6.0` | 1.0 to 100.0 | How much damage a full Guardian barrier absorbs, in health points (2 = 1 heart). 6 = 3 hearts. |
| `guardianRechargeTime` | `15` | 1 to 3600 | Seconds without taking damage until the Guardian barrier is full again. |
| `shockwaveLevel` | `40` | 0 to 1000 | Chestplate level that unlocks Shockwave: when an attack breaks the Guardian barrier, it knocks the mobs around you back. Damage without an attacker, such as falling, never starts it. |
| `shockwaveRadius` | `4.0` | 1.0 to 32.0 | How far the Shockwave reaches, in blocks. |
| `shockwaveStrength` | `1.0` | 0.0 to 10.0 | How hard it pushes. 0.4 = like a normal hit, 1.0 = about 5 blocks. |
| `lastStandLevel` | `50` | 0 to 1000 | Chestplate level that unlocks Last Stand: when your health gets low, you take less damage for a while. |
| `lastStandHealthThreshold` | `0.25` | 0.0 to 1.0 | Last Stand starts when a hit leaves you under this share of your max health. 0.25 = 25%. |
| `lastStandDamageReduction` | `0.40` | 0.0 to 1.0 | How much less damage you take during Last Stand. 0.40 = 40% less. |
| `lastStandDuration` | `10` | 1 to 3600 | How many seconds Last Stand lasts. |
| `lastStandCooldown` | `120` | 1 to 86400 | Seconds from the start of Last Stand until it can start again. It only counts down while you are in the world. |
| `softLandingLevels` | `[5, 15, 25, 35, 45]` | Nonempty list | Boots levels where Soft Landing takes away part of the fall damage. The first one unlocks it, each next one makes it stronger. |
| `softLandingReduction` | `0.05` | 0.0 to 1.0 | How much less fall damage at each of those levels. 0.05 = 5% less per step, so 25% less after five steps. Feather Falling works on what is left. |
| `lightfootLevels` | `[15, 30, 45]` | Nonempty list | Boots levels where Lightfoot makes you jump higher. The first one unlocks it, each next one makes it stronger. |
| `lightfootJumpHeight` | `0.15` | 0.0 to 10.0 | How much higher at each of those levels. 0.15 = +15% jump height per step. A normal jump is 1.25 blocks, with three steps it is 1.8. |
| `steadyFootingLevels` | `[25, 35, 45]` | Nonempty list | Boots levels where Steady Footing makes hits push you back less. The first one unlocks it, each next one makes it stronger. |
| `steadyFootingResistance` | `0.10` | 0.0 to 1.0 | How much less knockback at each of those levels. 0.10 = 10% less per step. Adds up with the 10% of each netherite armor piece. |
| `airStepLevel` | `35` | 0 to 1000 | Boots level that unlocks Air Step: one extra jump in the air. You get it back when you land. |
| `airStepDurabilityCost` | `1` | 0 to 1000 | Durability one Air Step costs. Unbreaking can save it. 0 = free. |
| `windrunnerLevel` | `50` | 0 to 1000 | Boots level that unlocks Windrunner: a short dash in the air, or a boost while gliding with an elytra, with its own key. |
| `windrunnerDistance` | `4.0` | 0.5 to 20.0 | How far the dash goes, in blocks. |
| `windrunnerGlideBoostTime` | `0.75` | 0.05 to 10.0 | While gliding with an elytra, Windrunner pulls you along like a firework rocket for this many seconds. The smallest rocket lasts 1 to 1.5 seconds. 0.75 with the 5 second cooldown is just enough to stay at the same height when you look slightly up. |
| `windrunnerDurabilityCost` | `2` | 0 to 1000 | Durability one dash costs. Unbreaking can save it. 0 = free. |
| `windrunnerCooldown` | `5` | 0 to 3600 | Seconds from one dash until the next one. |
| `stepHeight` | `1.0` | 0.6 to 3.0 | How high the Step Assist card lets you step, in blocks. Normal is 0.6 (slabs); 1.0 = a full block. |

[Back to settings](#settings-reference)

### shield

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `shieldMaxLevel` | `50` | 1 to 1000 | Highest level a shield can reach. |
| `shieldBlockXpPerDamage` | `1.0` | 0.0 to 100.0 | XP for a successful block: this much per point of damage blocked (at least 1 XP per block). A zombie hit is about 3 damage. |
| `shieldOrbXpShare` | `0.03` | 0.0 to 1.0 | Share of a killed mob's XP orbs your shield absorbs while you hold it (you get the rest). 0.03 = 3%. |
| `quickGuardLevel` | `10` | 0 to 1000 | Shield level that unlocks Quick Guard: the shield blocks the moment you raise it, without the 0.25 second delay. |
| `unshakenLevel` | `20` | 0 to 1000 | Shield level that unlocks Unshaken: axes disable the shield for a shorter time. |
| `unshakenReduction` | `0.50` | 0.0 to 1.0 | How much shorter. 0.50 = half as long: 2.5 seconds instead of 5. |
| `shieldThornsLevel` | `30` | 0 to 1000 | Shield level that unlocks Thorns: blocked attacks hurt the attacker. |
| `shieldThornsShare` | `0.25` | 0.0 to 10.0 | Thorns: share of the blocked damage sent back to the attacker. 0.25 = 25%. |
| `shieldBashLevel` | `40` | 0 to 1000 | Shield level that unlocks Shield Bash: attack while you block to knock the mobs in front of you back. |
| `shieldBashRange` | `3.5` | 1.0 to 16.0 | How far Shield Bash reaches, in blocks. |
| `shieldBashStrength` | `1.0` | 0.0 to 10.0 | How hard it pushes. 0.4 = like a normal hit, 1.0 = about 5 blocks. |
| `shieldBashCooldown` | `5.0` | 0.0 to 3600.0 | Seconds until the next Shield Bash. |
| `deflectionLevel` | `50` | 0 to 1000 | Shield level that unlocks Deflection: blocked arrows, fireballs, wither skulls, shulker bullets and wind charges fly back at the shooter. |
| `offhandShieldLowering` | `0.28` | 0.0 to 1.0 | First person: how much lower the offhand shield is held while you don't block. 0 = the normal Minecraft height, 0.28 = only the top edge shows, 0.5 = out of view. |

[Back to settings](#settings-reference)

### bow

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `bowMaxLevel` | `50` | 1 to 1000 | Highest level a bow or crossbow can reach. |
| `drawSpeedBonus` | `0.20` | 0.0 to 10.0 | Faster drawing (bow) and loading (crossbow) per milestone (levels ending in 0). 0.20 = +20%. |
| `crossbowMinLoadTicks` | `5` | 1 to 25 | The draw speed bonus never makes a crossbow load in fewer ticks than this (20 ticks = 1 second), also with Quick Charge IV. 5 = a quarter of a second. 1 = no limit. |
| `bowDamageBonus` | `0.15` | 0.0 to 10.0 | More arrow damage per milestone (levels ending in 0), stacking on top of each other: 0.15 = +15% each time, so 6 -> 6.9 -> 7.9 -> 9.1 -> 10.5 -> 12.1 at level 50. |
| `bowPowerPerkShare` | `0.0` | 0.0 to 1.0 | How much of the extra damage from Power the damage perk (bowDamageBonus) also raises. 0 = none: the perk only raises the arrow's own damage, and Power is added as in vanilla. 1 = all of it. Level 50 bow with Power V, before the random critical bonus: 0 = 21 damage, 0.5 = 26, 1 = 30. |
| `bowXpPerKillHealth` | `0.1` | 0.0 to 100.0 | XP when an arrow from your bow/crossbow kills a mob: this share of the mob's max health. 0.1 = a zombie gives 2 XP. |
| `bowOrbXpShare` | `0.05` | 0.0 to 1.0 | Share of the XP orbs of a mob killed by your arrow that the bow absorbs (you get the rest). 0.05 = 5%. |
| `steadyAimLevels` | `[5, 15, 25, 35, 45]` | Nonempty list | Steady Aim: bow levels at which fully drawn arrows spread less. The first one unlocks it. |
| `steadyAimReduction` | `[0.10, 0.20, 0.30, 0.40, 0.50]` | Nonempty list | How much of the random spread goes away, from each level above (not added up). Same order as steadyAimLevels. 0.50 = half, 1 = always exactly on the crosshair. |
| `mobileArcherLevels` | `[15, 30, 45]` | Nonempty list | Mobile Archer: bow levels at which you walk faster while drawing. The first one unlocks it. |
| `mobileArcherSpeed` | `[0.35, 0.50, 0.65]` | Nonempty list | Share of your normal walking speed you keep while drawing, from each level above (not added up). Same order as mobileArcherLevels. Without the perk it is 0.20. 1 = no slowdown. You never sprint while drawing. |
| `longshotLevels` | `[25, 35, 45]` | Nonempty list | Longshot: bow levels at which fully drawn arrows do more damage to enemies far away. The first one unlocks it. |
| `longshotDamage` | `[0.10, 0.20, 0.30]` | Nonempty list | The most extra damage, from each level above (not added up). Same order as longshotLevels. 0.30 = +30%. It never raises the extra damage of Power. |
| `longshotMinDistance` | `15.0` | 0.0 to 500.0 | Longshot: distance in blocks at which the extra damage starts. From here it grows evenly up to longshotMaxDistance. |
| `longshotMaxDistance` | `40.0` | 0.0 to 500.0 | Longshot: distance in blocks at which the extra damage reaches its maximum. |
| `huntersMarkLevels` | `[35, 45, 50]` | Nonempty list | Hunter's Mark: bow levels at which fully drawn hits outline hostile mobs for longer. The first one unlocks it. |
| `huntersMarkSeconds` | `[3.0, 5.0, 8.0]` | Nonempty list | How many seconds the outline stays, from each level above (not added up). Same order as huntersMarkLevels. |
| `quickNockLevel` | `45` | 0 to 1000 | Bow level that unlocks Quick Nock: killing a hostile mob with an arrow makes the next draw shorter. |
| `quickNockReduction` | `0.25` | 0.0 to 0.9 | Quick Nock: how much shorter the next draw is, after the normal draw speed bonus. 0.25 = 25% shorter. |
| `quickNockSeconds` | `5.0` | 0.1 to 600.0 | Quick Nock: how many seconds you have to start drawing. |
| `quickNockMinDrawTicks` | `5` | 1 to 20 | Quick Nock never makes a full draw shorter than this (20 ticks = 1 second). |
| `ricochetLevel` | `50` | 0 to 1000 | Bow level that unlocks Ricochet: a fully drawn hit on a hostile mob can bounce to other hostile mobs nearby. |
| `ricochetChance` | `0.25` | 0.0 to 1.0 | Ricochet: chance per shot. 0.25 = 25%. Later bounces of the same shot need no luck, only another mob. |
| `ricochetRadius` | `6.0` | 0.5 to 32.0 | Ricochet: how many blocks away the next mob can be. |
| `ricochetDamage` | `[0.50, 0.25]` | Nonempty list | Ricochet: damage of each bounce as a share of the first hit. The number of values is the most bounces per shot. The first hit counts here without Power, Longshot and the random critical bonus. |
| `ricochetDurability` | `1` | 0 to 100 | Ricochet: durability for each bounce that hits. Unbreaking still helps. |

[Back to settings](#settings-reference)

### fishingRod

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `fishingRodMaxLevel` | `50` | 1 to 1000 | Highest level a fishing rod can reach. |
| `fishingXpFish` | `12` | 0 to 100000 | XP for catching a fish (every item in the tags minecraft:fishes and toolleveling:bountiful_catch_fish). |
| `fishingXpJunk` | `3` | 0 to 100000 | XP for catching junk: everything that is not fish or treasure. |
| `fishingXpTreasure` | `30` | 0 to 100000 | XP for catching treasure: the items in fishingTreasureItems, and anything enchanted. |
| `fishingXpSpecialTreasure` | `50` | 0 to 100000 | Extra XP for each successful Shipwreck Treasure or Treasure Sense roll. |
| `fishingTreasureItems` | `["minecraft:enchanted_book", "minecraft:name_tag", "minecraft:saddle", "minecraft:nautilus_shell", "minecraft:bow"]` | List | Items that count as treasure (item IDs). Enchanted items, like a treasure fishing rod, always count. Add treasure from other mods or data packs here. |
| `fishingDurabilityBonus` | `0.50` | 0.0 to 10.0 | Extra max durability per milestone (levels ending in 5), used instead of durabilityBonus. 0.50 = +50%. |
| `fishingShipwreckChance` | `0.01` | 0.0 to 1.0 | At the rod's top level: chance per catch to also get one random item from the shipwreck treasure chest. 0.01 = 1%. 0 = off. Treasure Sense raises it (1% becomes 1.5% at level 50). |
| `biteSpeedBonus` | `0.20` | 0.0 to 10.0 | Faster bites per milestone (levels ending in 0). 0.20 = +20%, so at level 50 the wait for a fish is half as long. Works on the time that is left after the Lure enchantment. |
| `fishingLuckBonus` | `1.0` | 0.0 to 100.0 | Extra luck per milestone (levels ending in 0). 1.0 = the same as one level of Luck of the Sea, and it adds to that enchantment. More luck = more treasure and less junk. Treasure still needs open water, like in normal Minecraft. |
| `quickCastLevels` | `[5, 15, 25, 35, 45]` | Nonempty list | Quick Cast: rod levels at which the bobber flies to the water faster. The first one unlocks it. |
| `quickCastReduction` | `[0.05, 0.10, 0.15, 0.20, 0.25]` | Nonempty list | How much shorter the flight takes from each level above (not added up). Same order as quickCastLevels. 0.25 = 25% less time. It lands in the same place. The wait for a bite does not change. |
| `bountifulCatchLevels` | `[10, 20, 30, 40]` | Nonempty list | Bountiful Catch: rod levels at which a second fish gets more likely. The first one unlocks it. Which items count as fish: the item tag toolleveling:bountiful_catch_fish (data pack). |
| `bountifulCatchChance` | `[0.05, 0.10, 0.15, 0.20]` | Nonempty list | Chance per caught fish of one more of the same fish, from each level above. Same order as bountifulCatchLevels. 0.20 = 20%. |
| `lureMasterLevels` | `[20, 30, 40]` | Nonempty list | Lure Master: rod levels at which treasure gets more likely. The first one unlocks it. |
| `lureMasterBonus` | `[0.10, 0.20, 0.30]` | Nonempty list | How much bigger the treasure chance gets from each level above, after luck. Same order as lureMasterLevels. 0.30 turns a 20% chance into 26%. Fish and junk both get rarer to make room. Still needs open water. |
| `deepAnglerLevels` | `[30, 40, 50]` | Nonempty list | Deep Angler: rod levels at which the bobber sinks deeper and catches fly to you faster. The first one unlocks it. |
| `deepAnglerDepth` | `[2, 3, 4]` | Nonempty list | How many blocks below the surface the bobber sinks at most, from each level above (0 to 16). Same order as deepAnglerLevels. It stops earlier when the water is not deep enough. The depth itself does not change what you catch. |
| `deepAnglerRetrievalSpeed` | `[0.25, 0.50, 0.75]` | Nonempty list | How much faster caught items fly to you, from each level above. Same order as deepAnglerLevels. 0.75 = +75%. Hooked mobs and boats are pulled with the normal force. |
| `treasureSenseLevels` | `[40, 50]` | Nonempty list | Treasure Sense: rod levels at which special loot gets more likely. The first one unlocks it. It also opens the extra loot sources in data/toolleveling/fishing_special_loot (data packs can change them or add more). |
| `treasureSenseBonus` | `[0.25, 0.50]` | Nonempty list | How much bigger the chance of special loot gets, from each level above. Same order as treasureSenseLevels. Counts for Shipwreck Treasure too: 0.50 turns 1% into 1.5%. |

[Back to settings](#settings-reference)

### shears

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `shearsMaxLevel` | `50` | 1 to 1000 | Highest level shears can reach. |
| `shearsDurabilityBonus` | `0.50` | 0.0 to 10.0 | Extra max durability per milestone (levels ending in 5), used instead of durabilityBonus. 0.50 = +50%. |
| `shearsXpPerWool` | `3` | 0 to 100000 | XP for each wool a sheep drops when you shear it. |
| `shearsXpMushrooms` | `5` | 0 to 100000 | XP for shearing a mooshroom or a bogged. |
| `shearsXpPerHoneycomb` | `3` | 0 to 100000 | XP for each honeycomb you take from a beehive or bee nest. |
| `shearsXpPerBlock` | `1.0` | 0.0 to 100.0 | XP for each natural leaf, vine or cobweb you cut. Placed ones give none. Parts are rounded by chance: 0.5 = every other block on average. |
| `massShearingLevels` | `[10, 20, 30, 40, 50]` | Nonempty list | Mass Shearing (sneak + right-click a sheep): levels at which it shears more sheep. The first one unlocks it. |
| `massShearingSizes` | `[3, 5, 8, 12, 16]` | Nonempty list | Most sheep sheared at once from each level above (the one you click counts). Same order as massShearingLevels. |
| `massShearingRadii` | `[2, 3, 4, 5, 6]` | Nonempty list | How many blocks from the clicked sheep the others may be, from each level above. At most 32. |
| `hedgeTrimmerLevels` | `[10, 20, 30, 40, 50]` | Nonempty list | Hedge Trimmer (hold Sneak or the Vein Miner key while cutting): levels at which it cuts more connected leaves, vines, cobwebs or small plants. The first one unlocks it. |
| `hedgeTrimmerSizes` | `[8, 16, 32, 64, 128]` | Nonempty list | Most blocks cut at once from each level above (the one you cut counts). Same order as hedgeTrimmerLevels. At most 1024. |
| `hedgeTrimmerVoidMaxBlocks` | `64` | 1 to 1024 | Most blocks cut at once while Hedge Trimmer is on Void (Void Filter card: destroys what it cuts), whatever the level. On Void each extra block also costs hunger, as much as an extra ore with Vein Miner (exhaustionPerExtraBlock). |
| `hedgeTrimmerMixPlants` | `true` | Boolean | true = small plants (grass, ferns, flowers, leaf litter ...) are all cut together. false = only plants of the same kind as the one you cut. |
| `hedgeTrimmerOutline` | `true` | Boolean | While you hold the key and look at something Hedge Trimmer cuts, the blocks that will be cut get an outline. false = no outline. |
| `hedgeTrimmerOutlineThroughBlocks` | `false` | Boolean | true = you also see that outline through other blocks. false = only where you can see the blocks. |
| `gentleHarvestLevel` | `30` | 0 to 1000 | Shears level that unlocks Gentle Harvest: taking honeycomb without a campfire doesn't anger the bees. |
| `masterShearerLevel` | `50` | 0 to 1000 | Shears level that unlocks Master Shearer: more wool per sheep. |
| `masterShearerExtraWoolMin` | `1` | 0 to 64 | Master Shearer: least extra wool per sheep. A sheep normally drops 1 to 3, so 1 to 2 extra makes 2 to 5. |
| `masterShearerExtraWoolMax` | `2` | 0 to 64 | Master Shearer: most extra wool per sheep. |

[Back to settings](#settings-reference)

### brush

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `brushMaxLevel` | `50` | 1 to 1000 | Highest level a brush can reach. |
| `brushDurabilityBonus` | `0.50` | 0.0 to 10.0 | Extra max durability per milestone (levels ending in 5), used instead of durabilityBonus. 0.50 = +50%. |
| `brushXpPerBlock` | `150` | 0 to 100000 | XP for every suspicious block you brush out completely, whatever is in it. |
| `brushXpSherd` | `75` | 0 to 100000 | Extra XP for each pottery sherd that comes out, on top of brushXpPerBlock. |
| `brushXpTemplate` | `150` | 0 to 100000 | Extra XP for each smithing template that comes out, on top of brushXpPerBlock. |
| `carefulExcavationLevels` | `[10, 20, 30, 40]` | Nonempty list | Careful Excavation: brush levels at which brushing out a block more often costs no durability. The first one unlocks it. |
| `carefulExcavationChance` | `[0.10, 0.20, 0.30, 0.40]` | Nonempty list | Chance to use no durability, from each level above. Same order as carefulExcavationLevels. 0.40 = 40%. Unbreaking still works too. |
| `archaeologistsEyeLevels` | `[20, 40]` | Nonempty list | Archaeologist's Eye: brush levels at which you see suspicious blocks from farther away (they get an outline while you hold the brush). The first one unlocks it. |
| `archaeologistsEyeRanges` | `[8.0, 16.0]` | Nonempty list | How many blocks away you see them, from each level above. Same order as archaeologistsEyeLevels. 64 at most. |
| `archaeologistsEyeThroughBlocks` | `true` | Boolean | true = you also see buried suspicious blocks, through other blocks. false = only the ones in plain sight. |
| `hiddenRelicsLevels` | `[30, 40]` | Nonempty list | Hidden Relics: brush levels at which an additional item gets more likely. The first one unlocks it. |
| `hiddenRelicsChance` | `[0.10, 0.20]` | Nonempty list | Chance per suspicious block of one more item from the same loot, from each level above. Same order as hiddenRelicsLevels. 0.20 = 20%. |
| `artifactHunterLevels` | `[40, 50]` | Nonempty list | Artifact Hunter: brush levels at which rare artifacts get more likely. The first one unlocks it. Which items are rare: the item tag toolleveling:rare_artifacts (data pack). |
| `artifactHunterBonus` | `[0.20, 0.40]` | Nonempty list | How much bigger the chance of a rare artifact gets, from each level above. Same order as artifactHunterLevels. 0.40 turns a 10% chance into 14%. It does nothing for blocks that can't have rare artifacts. |
| `ancientDiscoveryLevel` | `50` | 0 to 1000 | Brush level that unlocks Ancient Discovery: a small chance of an extra, exclusive treasure. What it can be: the loot table toolleveling:archaeology/ancient_discovery (data pack). |
| `ancientDiscoveryChance` | `0.02` | 0.0 to 1.0 | Chance per suspicious block of an Ancient Discovery. 0.02 = 2%. |

[Back to settings](#settings-reference)

### repairKit

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `repairKitAcceptModdedIngots` | `true` | Boolean | Repair kit accept modded ingots |
| `repairKitModdedIngotValue` | `100` | 0 to 1000000 | Repair kit modded ingot value |
| `repairKitAcceptModdedBlocks` | `true` | Boolean | Repair kit accept modded blocks |
| `repairKitCapacity` | `25000` | 1 to 1000000 | Maximum stored points in a normal kit. |
| `crudeRepairKitEfficiency` | `100` | 100 to 1000 | Durability restored per 100 points spent by a Crude Repair Kit. |
| `repairKitEfficiency` | `110` | 100 to 1000 | Durability restored per 100 points spent by a normal Repair Kit. |
| `advancedRepairKitEfficiency` | `125` | 100 to 1000 | Durability restored per 100 points spent by an Advanced Repair Kit. |
| `crudeRepairKitCapacity` | `5000` | 1 to 1000000 | Most durability one Crude Repair Kit can store. The crude kit never auto-repairs and doesn't fit in a Tool Belt. |
| `repairKitMaterials` | `["minecraft:copper_ingot=60", "minecraft:iron_ingot=100", "minecraft:gold_ingot=150", "minecraft:emerald=200", "minecraft:diamond=800", "minecraft:netherite_ingot=4000", "minecraft:quartz=40", "minecraft:amethyst_shard=75", "minecraft:netherite_scrap=1000", "minecraft:nether_star=15000"]` | List | Items that charge the kits, as item ID=durability. Items from other mods work too. The vanilla storage blocks (copper, iron, gold, emerald, diamond, netherite) work without being listed: they give 9 times their item's durability. Quartz and amethyst blocks give 4 times their material value. List a block yourself to give it another value (0 = not usable). |
| `repairKitThreshold` | `0.10` | 0.0 to 1.0 | The kit auto-repairs worn armor once its durability left is at or below this share. 0.10 = 10%. 1.0 = repair any damage. Also used for tools in a Tool Belt, and for held items and Curios items with a kit in a Tool Belt. |
| `repairKitInventoryCheckSeconds` | `30` | 1 to 3600 | How often (in seconds) a kit in your inventory checks your armor for auto-repair. |
| `repairKitCuriosCheckSeconds` | `30` | 1 to 3600 | How often (in seconds) a kit in the Tool Belt checks held items, armor and items in Curios slots. It repairs them at the same durability share as above. |
| `advancedRepairKitCapacity` | `100000` | 1 to 1000000 | Most durability one Advanced Repair Kit can store. |
| `advancedRepairKitIntervalTicks` | `200` | 1 to 72000 | How often an Advanced Repair Kit in the Tool Belt repairs, in ticks. 20 ticks = 1 second. Loose in the inventory it uses repairKitInventoryCheckSeconds, like the normal kit. |
| `advancedRepairKitDefaultThreshold` | `0.10` | 0.01 to 1.0 | The threshold of every category on a new Advanced Repair Kit. 0.10 = 10%. Players change it in the kit's window. |
| `advancedRepairKitDefaultMode` | `"full"` | Text | The repair mode of a new Advanced Repair Kit: full, maintenance or emergency. |
| `advancedRepairKitMaintenanceIncrease` | `0.25` | 0.01 to 1.0 | Maintenance mode repairs to this much above the threshold. 0.25 = 25 percentage points, so 10% becomes 35%. |
| `advancedRepairKitEmergencyTarget` | `0.25` | 0.01 to 1.0 | Emergency Repair mode repairs broken equipment to this share of its durability. 0.25 = 25%. |
| `advancedRepairKitDefaultReserve` | `0` | 0 to 1000000 | The emergency reserve of a new Advanced Repair Kit: durability kept for broken equipment. 0 = disabled. Repairs by hand can always use everything. |
| `advancedRepairKitLowWarning` | `0.10` | 0.0 to 1.0 | Automatic repairs warn you once when the Advanced Repair Kit drops below this share of its capacity. 0.10 = 10%, 0 = never. |
| `advancedRepairKitDefaultMessages` | `"warnings"` | Text | The chat messages of a new Advanced Repair Kit: warnings (low, reserve reached and empty), all (also every repaired item) or off. Players change it in the kit's window. |
| `repairKitChargingGui` | `true` | Boolean | true = the normal Repair Kit can be charged in its own window. The crafting grid always works. |
| `advancedRepairKitChargingGui` | `true` | Boolean | true = the Advanced Repair Kit can be charged in its own window. The crafting grid always works. |
| `advancedRepairKitShowHud` | `true` | Boolean | Shows what is left in the Advanced Repair Kit in your Tool Belt, next to the hotbar. Players can also switch it off for their own kit, in its window. |

[Back to settings](#settings-reference)

### utilityUpgrades

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `reinforcedStorageEnabled` | `true` | Boolean | Allow the Reinforced Storage upgrade. |
| `reinforcedStorageMultiplier` | `2` | 1 to 3 | Multiply capacity for items with Reinforced Storage. |
| `restockingEnabled` | `true` | Boolean | Allow automatic restocking of upgraded utilities. |
| `restockingCheckInterval` | `20` | 1 to 1200 | Ticks between inventory checks for restocking. |
| `upgradeTemplateRequired` | `true` | Boolean | Require an Upgrade Smithing Template to install a utility upgrade. |

[Back to settings](#settings-reference)

### quiver

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `quiverStacks` | `5` | 1 to 64 | How many stacks of arrows a quiver holds. 5 = 320 arrows. If you lower it, fuller quivers keep their arrows but take no new ones until there is room. |
| `quiverFireworkStacks` | `5` | 0 to 64 | Shared stacks of crossbow-only ammunition (damaging fireworks and specialized bolts). 0 = disabled. If you lower it, fuller quivers keep their crossbow ammunition but take no new ones until there is room. |

[Back to settings](#settings-reference)

### rocketPouch

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `rocketPouchStacks` | `6` | 1 to 64 | Shared stacks of flight rockets. Lowering this does not remove existing rockets. |

[Back to settings](#settings-reference)

### lunchBox

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `lunchBoxSlots` | `3` | 1 to 9 | Food slots in a Lunch Box. If you lower it, food in the removed slots stays until it is taken out or eaten. |
| `advancedLunchBoxSlots` | `9` | 1 to 9 | Food slots in an Advanced Lunch Box. |
| `lunchBoxAutoEatEnabled` | `true` | Boolean | Automatic eating with the Advanced Lunch Box. false = nobody can use it. |
| `lunchBoxAutoEatThreshold` | `14` | 1 to 19 | Automatic eating starts at this many hunger points or less (2 points = 1 shank, 20 = full). Players can choose their own number in the box's window. This is what a new box starts with. |
| `lunchBoxAutoEatRequiresCurios` | `true` | Boolean | Only with the Curios mod: true = automatic eating only works from the Tool Belt. false = also from anywhere in the inventory. Without Curios it always works from the inventory. |
| `lunchBoxAutoEatProtected` | `false` | Boolean | true = the box may pick protected food by itself (golden apples, enchanted golden apples, chorus fruit). false = protected food is only eaten when a player selects it. The list is the item tag toolleveling:protected_food. |
| `lunchBoxAllowNegativeEffects` | `true` | Boolean | false = food with a harmful effect (rotten flesh, pufferfish, spider eyes ...) can't go in the box or be eaten from it. |
| `lunchBoxShowHud` | `true` | Boolean | Shows the next food and how much of it is left, next to the hotbar. |
| `lunchBoxBlacklist` | `[]` | List | Item IDs of food that can't go in a Lunch Box or be eaten from it, for example \ . |

[Back to settings](#settings-reference)

### toolBelt

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `toolBeltToolSlots` | `9` | 1 to 9 | Tool slots in a Tool Belt. If you lower it, tools in the removed slots stay until they are taken out. |
| `toolBeltShowLevel` | `true` | Boolean | Show each tool's level in the radial menu. |
| `toolBeltShowDurability` | `true` | Boolean | Show each tool's durability in the radial menu. |
| `toolBeltAllowBroken` | `true` | Boolean | true = broken tools can still be selected. They are red in the radial menu either way. |
| `toolBeltRepairStored` | `true` | Boolean | true = a Repair Kit also repairs tools inside the Tool Belt, after held items, worn armor and Curios items: first broken tools, then tools at or below repairKitThreshold. Uses stored durability as normal. |
| `toolBeltCuriosSupport` | `true` | Boolean | Only with the Curios mod: true = the Tool Belt works from its own Curios slot only. false = it works from anywhere in the inventory, like without Curios. |

[Back to settings](#settings-reference)

### utilityToolkit

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `utilityToolkitEnabled` | `true` | Boolean | false = the Utility Toolkit does nothing. Its installed workstations stay stored. |
| `toolkitStonecutterEnabled` | `true` | Boolean | false = the Stonecutter can't be installed or opened. Installed ones stay stored, also for the switches below. |
| `toolkitLoomEnabled` | `true` | Boolean | false = the Loom can't be installed or opened. |
| `toolkitCartographyEnabled` | `true` | Boolean | false = the Cartography Table can't be installed or opened. |
| `toolkitSmithingEnabled` | `true` | Boolean | false = the Smithing Table can't be installed or opened. |
| `toolkitGrindstoneEnabled` | `true` | Boolean | false = the Grindstone can't be installed or opened. |
| `toolkitAnvilEnabled` | `true` | Boolean | false = the Anvil can't be installed or opened. |
| `toolkitEnderChestEnabled` | `true` | Boolean | false = the Ender Chest can't be installed or opened. |
| `toolkitAnvilDegradation` | `true` | Boolean | true = the Anvil wears down like a real one (12% chance per use, breaks after 3 times). false = it lasts forever. |
| `toolkitTrashCanEnabled` | `true` | Boolean | false = the Trash Can can't be installed or opened. |
| `toolkitTrashCanSlots` | `27` | 1 to 54 | How many slots the Trash Can has, 9 in a row. |
| `toolkitTrashCanDeleteOnClose` | `true` | Boolean | true = items left in the Trash Can are deleted for good when it closes. false = they go back to the player's inventory, so nothing is ever deleted. |
| `toolkitTrashCanAllowEnchantedItems` | `true` | Boolean | false = enchanted items can't be put in the Trash Can. |
| `toolkitTrashCanAllowRenamedItems` | `true` | Boolean | false = renamed items can't be put in the Trash Can. |
| `toolkitTrashCanAllowFilledContainers` | `true` | Boolean | false = items with other items inside (shulker boxes, bundles, Tool Belts ...) can't be put in the Trash Can. |

[Back to settings](#settings-reference)

### potionVial

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `potionVialCharges` | `8` | 1 to 1000 | Most charges (drinks) a Potion Vial holds. Each potion adds 1. |
| `elixirCharges` | `16` | 1 to 1000 | Most charges (drinks) an Elixir holds. Each potion adds 1. |
| `elixirDurationBonus` | `0.50` | 0.0 to 10.0 | How much longer timed effects last when drunk from an Elixir. 0.50 = +50%, 0 = the same as the potion. Instant effects, like Healing, don't change. An Elixir filled before you change this shows the old time until its next drink or charge. |

[Back to settings](#settings-reference)

### cardStation

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `cardRemovalFragmentCost` | `2` | 1 to 64 | Mastery Fragments spent from the player's inventory per card. |

[Back to settings](#settings-reference)

### salvaging

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `enableSalvaging` | `true` | Boolean | Allow gear to be destroyed for fragments at a Card Station. |
| `allowPlayerLeveledGear` | `true` | Boolean | If false, only items marked as leveled loot when generated qualify. Older items lack this marker. |
| `minimumSalvageLevel` | `5` | 1 to 1000 | Minimum gear level, checked before the yield table. |
| `salvageLevels` | `[5, 10, 15, 20, 30, 40, 50]` | Integers from 1 to 1000 | Highest threshold reached determines the reward. Use distinct thresholds. |
| `salvageFragments` | `[2, 3, 4, 6, 10, 16, 24]` | Integers from 1 to 64 | Fragment counts paired with the thresholds in order. Unequal list lengths disable salvage. |
| `salvageFragmentsPerCard` | `2` | 0 to 64 | Extra fragments per installed card destroyed with eligible gear. Replaced cards do not count twice. Zero removes the bonus but still consumes cards. The removal price is independent. |
| `salvageBlacklist` | `[]` | Item IDs | Exclude gear such as items with private inventories. |

[Back to settings](#settings-reference)

### enchantingTable

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `enchantingTableKeepsLapis` | `true` | Boolean | true = lapis stays in the enchanting table when you close it. false = you get it back, as in normal Minecraft. Lapis still in a table when you turn this off goes to the next player who opens and closes that table. |

[Back to settings](#settings-reference)

### masteryTome

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `masteryTomeEnabled` | `true` | Boolean | false = blank tomes can't be enchanted, and finished tomes do nothing. |
| `masteryTomeLevels` | `5` | 1 to 1000 | First tier reward. All tiers respect the gear's material cap. |
| `masteryTomeSecondFrom` | `20` | 1 to 1000 | Starting level for the second tier. |
| `masteryTomeSecondLevels` | `4` | 1 to 1000 | Levels granted in the second tier. |
| `masteryTomeThirdFrom` | `30` | 1 to 1000 | Starting level for the third tier. |
| `masteryTomeThirdLevels` | `3` | 1 to 1000 | Levels granted in the third tier. |
| `masteryTomeHighFrom` | `40` | 1 to 1000 | Starting level for the highest tier. Keep thresholds in ascending order. |
| `masteryTomeHighLevels` | `2` | 1 to 1000 | Levels one tome gives from masteryTomeHighFrom on. The same as masteryTomeLevels = no difference. |
| `masteryTomeXpLevels` | `30` | 1 to 1000 | Experience levels it takes to enchant a blank tome. All of them are used up. |
| `masteryTomeFragmentCost` | `10` | 1 to 64 | Fragments consumed in addition to the XP levels when charging a blank tome. |
| `requireEnchantingTable` | `true` | Boolean | Require a nearby enchanting table. Bookshelves and lapis are never required. |
| `enchantingTableRange` | `8` | 1 to 16 | Inclusive radius in blocks from the Card Station, measured in three dimensions. Only loaded blocks count. |

[Back to settings](#settings-reference)

### ancientTome

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `ancientTomeEnabled` | `true` | Boolean | false = no more tomes are found, and tomes do nothing in an anvil. Items keep the levels they already got. |
| `ancientTomeChance` | `0.03` | 0.0 to 1.0 | Chance that a suspicious block also holds a tome, with a brush of any level. 0.03 = 3%. |
| `ancientTomeXpCost` | `10` | 1 to 39 | Experience levels it costs to use a tome in an anvil. |

[Back to settings](#settings-reference)

### wanderingTrader

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `traderTomeStock` | `1` | 0 to 64 | How many Mastery Tomes each wandering trader sells. 0 = none. |
| `traderTomeBottles` | `5` | 1 to 64 | Price of a tome in bottles o' enchanting. |
| `traderTomeEchoShards` | `1` | 0 to 64 | Echo shards a tome costs on top of that. 0 = none. |

[Back to settings](#settings-reference)

### upgradeTemplate

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `templateWeaponsmithChance` | `1.0` | 0.0 to 1.0 | Chance of a template in the chest of a village weaponsmith. 1.0 = always. |
| `templateOtherSmithChance` | `0.5` | 0.0 to 1.0 | Chance of a template in the chest of a village toolsmith or armorer. 0.5 = 50%. |

[Back to settings](#settings-reference)

### gearsmith

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `gearsmithStarterCopperMin` | `16` | 1 to 64 | Lowest price, in copper ingots, of the item a Novice sells: a Crude Repair Kit, Tool Belt, Utility Toolkit, Quiver or Lunch Bag. The price is picked at random for each Gearsmith. |
| `gearsmithStarterCopperMax` | `30` | 1 to 64 | Highest price of that item, in copper ingots. |
| `gearsmithTemplateCopper` | `16` | 0 to 64 | Copper ingots for one Upgrade Smithing Template (Apprentice). |
| `gearsmithCardPrice` | `20` | 0 to 64 | Price of the common cards it sells, on top of the material (Journeyman: Torch or Step Assist for 10 slime balls, Expert: Magnet or 3x3 Mining for 1 diamond). |
| `gearsmithGearPrice` | `24` | 0 to 64 | Price of the leveled diamond tool, weapon or armor piece (Master). |
| `gearsmithGearMinLevel` | `15` | 0 to 1000 | Lowest level of that gear. |
| `gearsmithGearMaxLevel` | `20` | 0 to 1000 | Highest level of that gear. It can't go above the item's own top level (ironMaxLevel for iron gear). |
| `gearsmithMapPrice` | `25` | 0 to 64 | Price of the map to a Bastion Remnant or an Ancient City, on top of a compass (Master). |
| `gearsmithDummyPrice` | `4` | 0 to 64 | Price of a Training Dummy. Every Novice sells it. |

[Back to settings](#settings-reference)

### trainingDummy

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `trainingDummyDownSeconds` | `3.0` | 0.5 to 60.0 | How long a defeated dummy (Simulated Health) lies on the ground, in seconds. |
| `trainingDummyHistoryLimit` | `20` | 1 to 100 | Most recent attacks kept across sessions per player and training dummy. |
| `trainingDummySessionSeconds` | `5.0` | 1.0 to 600.0 | Your statistics start over with the first hit after this many seconds without one. |
| `trainingDummyMobBlacklist` | `["minecraft:giant", "minecraft:creaking"]` | List | Mobs you can't choose for a dummy. A mob ID leaves out one mob, a mod ID every mob of that mod. Example: [\ , \ ]. A dummy that already is such a mob becomes a normal dummy with the same armor and health. The Giant is not used by Minecraft itself, and a Creaking can't be hurt. With \  nobody can choose a player. |
| `trainingDummyAuthorLines` | `true` | Boolean | A dummy that looks like dhtdesign, who made this mod, says something when you hit it. Lines for other players come from data packs, see the README. |

[Back to settings](#settings-reference)

### advancements

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `advancementsInChat` | `true` | Boolean | Tell everyone in chat when a player completes one of them. Minecraft's game rule for advancement messages turns them off too. |

[Back to settings](#settings-reference)

### leveledLoot

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `leveledLootEnabled` | `true` | Boolean | false = gear from chests and fishing starts at level 0, like crafted gear. |
| `leveledLootMinLevel` | `5` | 0 to 1000 | Lowest level the gear can have. Stone and leather have their own setting: leveledLootStoneMaxLevel. |
| `leveledLootMaxLevel` | `20` | 0 to 1000 | Highest level the gear can have. An item never goes above its own top level: copper gets 5 to 10. If this is lower than leveledLootMinLevel, all gear gets this level. |
| `leveledLootStoneMaxLevel` | `3` | 0 to 1000 | Highest level of stone tools and leather armor. They get a random level from 0 to this one. 0 = always level 0. |
| `lootCardChance` | `0.05` | 0.0 to 1.0 | Chance that a piece of gear in a chest has an upgrade card on it, if there is one that fits. 0.05 = 5%. 0 = never. 3x3 Mining, Torch, Magnet and Step Assist can be in any chest, the rare cards only where you can find the card itself. Not for fishing. |

[Back to settings](#settings-reference)

### specialPerks

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `veinMinerEnabled` | `true` | Boolean | Pickaxe Vein Miner (level 5+). false = holding the Vein Miner key does nothing for pickaxes. |
| `stoneSaverEnabled` | `true` | Boolean | Pickaxe Stone Saver (level 5+). false = every stone block costs durability as normal. |
| `prospectorEnabled` | `true` | Boolean | Pickaxe Prospector (level 15+). false = the Prospecting key does nothing. |
| `mineralRecoveryEnabled` | `true` | Boolean | Pickaxe Mineral Recovery (level 30+). false = stone never drops minerals. |
| `deepMinerEnabled` | `true` | Boolean | Pickaxe Deep Miner (level 40+). false = mining underwater and in the air is as slow as normal. |
| `motherlodeEnabled` | `true` | Boolean | Pickaxe Motherlode (level 50). false = deepslate never drops treasure. |
| `lumberjackEnabled` | `true` | Boolean | Axe Lumberjack (level 30+). false = axes only chop one log at a time. |
| `barkStripperEnabled` | `true` | Boolean | Axe Bark Stripper (level 10+). false = axes only strip one log at a time. |
| `timberSaverEnabled` | `true` | Boolean | Axe Timber Saver (level 5+). false = every log costs durability as normal. |
| `seedCollectorEnabled` | `true` | Boolean | Axe Seed Collector (level 20+). false = leaves never drop a second sapling. |
| `reforestationEnabled` | `true` | Boolean | Axe Reforestation (level 40+). false = felled trees are never replanted. |
| `timberMasterEnabled` | `true` | Boolean | Axe Timber Master (level 50). false = never an additional log. |
| `columnClearerEnabled` | `true` | Boolean | Shovel Column Clearer (level 30+). false = sand and gravel columns fall as normal. |
| `shovelVeinMinerEnabled` | `true` | Boolean | Shovel Vein Miner (level 50). false = holding the Vein Miner key does nothing for shovels. |
| `hoeHarvestEnabled` | `true` | Boolean | Hoe right-click harvest. false = hoes only harvest crops by breaking them. |
| `greenThumbEnabled` | `true` | Boolean | Hoe Green Thumb (level 25+). false = harvesting never makes other crops grow. |
| `seedSaverEnabled` | `true` | Boolean | Hoe Seed Saver (level 10+). false = replanting always uses a seed. |
| `massPlantingEnabled` | `true` | Boolean | Hoe Mass Planting (level 6+). false = seeds are only planted one at a time, and harvested crops are not replanted. |
| `soilKeeperEnabled` | `true` | Boolean | Hoe Soil Keeper (level 30+). false = holding a hoe never stops trampling. |
| `cultivatorEnabled` | `true` | Boolean | Hoe Cultivator (level 40+). false = bone meal only works on one crop at a time. |
| `bountifulHarvestEnabled` | `true` | Boolean | Hoe Bountiful Harvest (level 50). false = never an additional crop. |
| `massShearingEnabled` | `true` | Boolean | Shears Mass Shearing (level 10+). false = shears only shear one sheep at a time. |
| `hedgeTrimmerEnabled` | `true` | Boolean | Shears Hedge Trimmer (level 10+). false = shears only cut one block at a time. |
| `gentleHarvestEnabled` | `true` | Boolean | Shears Gentle Harvest (level 30+). false = taking honeycomb always needs a campfire to keep the bees calm. |
| `masterShearerEnabled` | `true` | Boolean | Shears Master Shearer (level 50). false = sheep never give extra wool. |
| `wideSweepEnabled` | `true` | Boolean | Sword Wide Sweep (level 10+). false = sweep attacks keep their normal size. |
| `executionerEnabled` | `true` | Boolean | Sword Executioner (level 20+). false = no extra damage against weakened enemies. |
| `battleFrenzyEnabled` | `true` | Boolean | Sword Battle Frenzy (level 30+). false = kills never make you attack faster. |
| `finishingBlowEnabled` | `true` | Boolean | Sword Finishing Blow (level 40+). false = kills don't recharge the sword. |
| `extendedReachEnabled` | `true` | Boolean | Spear Extended Reach (level 15+). false = spears keep their normal reach. |
| `impaleEnabled` | `true` | Boolean | Spear Impale (level 25+). false = stabs only hit enemies within the spear's reach. |
| `armorPiercerEnabled` | `true` | Boolean | Spear Armor Piercer (level 35+). false = armor protects against spears as normal. |
| `relentlessChargeEnabled` | `true` | Boolean | Spear Relentless Charge (level 50). false = kills don't restart a charge. |
| `tidalThrustEnabled` | `true` | Boolean | Trident Tidal Thrust (level 5+). false = you swim at the normal speed. |
| `stormChannelEnabled` | `true` | Boolean | Trident Storm Channel (level 15+). false = rain makes no difference to the damage. |
| `swiftReturnEnabled` | `true` | Boolean | Trident Swift Return (level 25+). false = Loyalty brings it back at the normal speed. |
| `aquaAffinityEnabled` | `true` | Boolean | Trident Aqua Affinity (level 35+). false = no bonus underwater. |
| `riptideMasteryEnabled` | `true` | Boolean | Trident Riptide Mastery (level 50). false = normal Riptide launches and durability cost. |
| `steadyAimEnabled` | `true` | Boolean | Bow Steady Aim (level 5+). false = arrows spread as normal. |
| `mobileArcherEnabled` | `true` | Boolean | Bow Mobile Archer (level 15+). false = drawing slows you as normal. |
| `longshotEnabled` | `true` | Boolean | Bow Longshot (level 25+). false = distance makes no difference to the damage. |
| `huntersMarkEnabled` | `true` | Boolean | Bow Hunter's Mark (level 35+). false = hits don't outline mobs. |
| `quickNockEnabled` | `true` | Boolean | Bow Quick Nock (level 45+). false = kills don't make the next draw shorter. |
| `ricochetEnabled` | `true` | Boolean | Bow Ricochet (level 50). false = arrows never bounce. |
| `quickCastEnabled` | `true` | Boolean | Fishing rod Quick Cast (level 5+). false = the bobber flies at the normal speed. |
| `bountifulCatchEnabled` | `true` | Boolean | Fishing rod Bountiful Catch (level 10+). false = never a second fish. |
| `lureMasterEnabled` | `true` | Boolean | Fishing rod Lure Master (level 20+). false = the treasure chance depends on luck only. |
| `deepAnglerEnabled` | `true` | Boolean | Fishing rod Deep Angler (level 30+). false = the bobber floats and catches fly at the normal speed. |
| `treasureSenseEnabled` | `true` | Boolean | Fishing rod Treasure Sense (level 40+). false = no extra loot sources, and Shipwreck Treasure keeps its base chance. |
| `carefulExcavationEnabled` | `true` | Boolean | Brush Careful Excavation (level 10+). false = every block costs durability as normal. |
| `archaeologistsEyeEnabled` | `true` | Boolean | Brush Archaeologist's Eye (level 20+). false = suspicious blocks never get an outline. |
| `hiddenRelicsEnabled` | `true` | Boolean | Brush Hidden Relics (level 30+). false = never an additional item. |
| `artifactHunterEnabled` | `true` | Boolean | Brush Artifact Hunter (level 40+). false = rare artifacts keep their normal chance. |
| `ancientDiscoveryEnabled` | `true` | Boolean | Brush Ancient Discovery (level 50). false = no exclusive treasures. |
| `lifestealEnabled` | `true` | Boolean | Netherite sword Lifesteal. false = no healing on hit. |
| `magmaWalkerEnabled` | `true` | Boolean | Magma Walker card creates temporary lava crust when Frost Walker is enchanted on the boots. |
| `stepAssistEnabled` | `true` | Boolean | Step Assist card on boots (smithing table). false = normal step height. |
| `nightVisionEnabled` | `true` | Boolean | Helmet Night Vision (level 30+). false = helmets never give night vision. |
| `helmetImmunityEnabled` | `true` | Boolean | Helmet immunity to Blindness and Darkness (level 50). false = those effects work as normal. |
| `quickLearnerEnabled` | `true` | Boolean | Helmet Quick Learner (level 5+). false = orbs give the normal experience. |
| `dangerSenseEnabled` | `true` | Boolean | Helmet Danger Sense (level 40+). false = sneaking shows no mobs. |
| `quickClimbEnabled` | `true` | Boolean | Leggings Quick Climb (level 5+). false = normal climbing speed. |
| `quickRecoveryEnabled` | `true` | Boolean | Leggings Quick Recovery (level 40+). false = Slowness and Weakness last as long as normal. |
| `quickGuardEnabled` | `true` | Boolean | Shield Quick Guard (level 10+). false = shields have the normal delay. |
| `unshakenEnabled` | `true` | Boolean | Shield Unshaken (level 20+). false = axes disable shields for the normal time. |
| `shieldBashEnabled` | `true` | Boolean | Shield Bash (level 40+). false = attacking while you block does nothing. |
| `deflectionEnabled` | `true` | Boolean | Shield Deflection (level 50). false = blocked shots don't fly back. |
| `shieldThornsEnabled` | `true` | Boolean | Shield Thorns. false = blocking never hurts the attacker. |
| `areaMiningEnabled` | `true` | Boolean | Pickaxe, shovel, hoe and shears 3x3 Mining upgrade (smithing table). false = upgraded tools only mine one block at a time. |
| `areaMining5x5Enabled` | `true` | Boolean | 5x5 Mining upgrade (smithing table, diamond and netherite tools). false = tools with the 5x5 card can only mine 3x3 or one block. |
| `areaMining5x5Size` | `5` | 3 to 9 | How many blocks wide and high the 5x5 pattern is. Only odd numbers have a middle block: 4 works like 3, 6 like 5. |
| `areaMining5x5VerticalOffset` | `1` | 0 to 4 | How many blocks the 5x5 pattern moves up when you mine a wall. 1 = 3 blocks above and 1 below the block you hit, 0 = centered. Floors and ceilings are always centered. The block you hit always stays inside the pattern. |
| `areaMining5x5ExtraDurability` | `1` | 0 to 100 | Durability each extra block of 5x5 Mining costs (the block you hit costs the normal 1). Always charged in full: Unbreaking doesn't reduce it. |
| `areaMining5x5OutlineEnabled` | `true` | Boolean | While 5x5 Mining is chosen, the blocks that will be mined get an outline. false = no outline. |
| `armorHealthEnabled` | `false` | Boolean | Extra hearts on armor (levels 30, 40 and 50). Off by default. true = armor gives them again, also armor that already has the levels. |
| `environmentalProtectionEnabled` | `true` | Boolean | Chestplate Environmental Protection (level 5+, better at 15+). false = hazards hurt as normal. |
| `purityEnabled` | `true` | Boolean | Chestplate Purity (level 20+). false = Poison and Wither last as long as normal. |
| `guardianEnabled` | `true` | Boolean | Chestplate Guardian (level 30+). false = no barrier. |
| `shockwaveEnabled` | `true` | Boolean | Chestplate Shockwave (level 40+). false = nothing happens when the Guardian barrier breaks. |
| `lastStandEnabled` | `true` | Boolean | Chestplate Last Stand (level 50). false = low health gives no protection. |
| `softLandingEnabled` | `true` | Boolean | Boots Soft Landing (level 5+). false = normal fall damage. |
| `lightfootEnabled` | `true` | Boolean | Boots Lightfoot (level 15+). false = normal jump height. |
| `steadyFootingEnabled` | `true` | Boolean | Boots Steady Footing (level 25+). false = normal knockback. |
| `airStepEnabled` | `true` | Boolean | Boots Air Step (level 35+). false = no second jump. |
| `windrunnerEnabled` | `true` | Boolean | Boots Windrunner (level 50). false = no dash. |
| `flightEnabled` | `true` | Boolean | Chestplate Elytra Flight card (smithing table). false = upgraded chestplates can't glide. |
| `creativeFlightEnabled` | `true` | Boolean | Chestplate Creative Flight card (smithing table). false = upgraded chestplates can only fly like an elytra. |
| `crashGuardEnabled` | `true` | Boolean | Crash Guard cards (both) on helmets (smithing table). false = normal damage from crashing while gliding. |
| `crashGuardCardReduction` | `0.30` | 0.0 to 1.0 | How much less damage you take with the Crash Guard card when you crash while gliding. 0.30 = 30% less. |
| `advancedCrashGuardReduction` | `0.60` | 0.0 to 1.0 | The same for the Advanced Crash Guard card. 0.60 = 60% less. |
| `advancedCrashGuardChestChance` | `0.10` | 0.0 to 1.0 | Chance to find an Advanced Crash Guard card in each End City chest. 0.10 = 10%. 0 = never. Only counts for chests nobody has opened yet. |
| `oceanCardEnabled` | `true` | Boolean | Ocean Card on helmets (smithing table). false = the card does nothing. |
| `oceanCardBreathBonus` | `1.0` | 0.0 to 10.0 | How much longer your breath lasts underwater with the Ocean Card, on top of the helmet's perk and Respiration. 1.0 = 100% longer, so twice as long. |
| `oceanCardSwimBonus` | `0.20` | 0.0 to 5.0 | How much faster you move in water with the Ocean Card. 0.20 = 20% faster. |
| `diversLensEnabled` | `true` | Boolean | Diver's Lens on helmets (smithing table). false = you see the normal fog underwater. |
| `magnetEnabled` | `true` | Boolean | Magnet card (smithing table). false = drops fall on the ground as normal. |
| `magnetRange` | `16.0` | 1.0 to 64.0 | Magnet: how far away (in blocks) items and experience orbs can be. Farther away they are let go. Drops of a block you broke from farther away, such as the end of a Vein Miner tunnel, still come to you. |
| `magnetAttractionDuration` | `100` | 1 to 6000 | Magnet: how long each item is attracted, in ticks. 100 = 5 seconds. After that it's a normal item on the ground. |
| `magnetMaxSpeed` | `1.0` | 0.05 to 3.0 | Magnet: how fast items can fly, in blocks per tick. 1 = 20 blocks per second. |
| `magnetAcceleration` | `0.1` | 0.01 to 3.0 | Magnet: how much faster items fly every tick, until magnetMaxSpeed. 0.1 = full speed after 10 ticks. |
| `magnetAttractExperience` | `true` | Boolean | Magnet: true = also collects experience. false = experience orbs drop as normal, for ranged kills too. |
| `magnetAttractWhenFull` | `true` | Boolean | Magnet: true = items also fly to you when they don't fit in your inventory. false = they are let go. |
| `magnetThroughWalls` | `true` | Boolean | Magnet: true = items fly through blocks. false = blocks stop them. |
| `magnetOwnDropsOnly` | `true` | Boolean | Magnet: true = only drops you made with the tool. false = also other loose items and orbs in range, except items that a player threw away. |
| `magnetRangedInstantPickup` | `true` | Boolean | Magnet on a bow, crossbow or thrown trident: true = loot and experience go straight to you. false = they fly to you like other drops, so only from within magnetRange. |
| `magnetRangedUnlimitedRange` | `true` | Boolean | Magnet on ranged weapons: true = from any distance. false = only from within magnetRange. |
| `magnetRangedOverflowAtPlayer` | `true` | Boolean | Magnet on ranged weapons: true = loot that doesn't fit in your inventory drops at your feet. false = it stays at the mob. |
| `autoSmeltEnabled` | `true` | Boolean | Pickaxe and shovel Auto Smelt card. false = upgraded tools drop the normal, unsmelted items. |
| `autoSmeltGivesXp` | `true` | Boolean | true = Auto Smelt also gives the experience a furnace would have given for those items. |
| `autoSmeltBlocksPerDurability` | `5` | 0 to 1000 | Auto Smelt takes 1 extra durability for every this many blocks of stone or deepslate that dropped as themselves, or sand that became glass. 0 = free. Unbreaking and Stone Saver don't reduce it. |
| `autoSmeltChestChance` | `0.10` | 0.0 to 1.0 | Chance to find an Auto Smelt card in each bastion chest (all four kinds). 0.10 = 10%. 0 = never. Only counts for chests nobody has opened yet. |
| `voidFilterEnabled` | `true` | Boolean | Void Filter card. false = selected items drop as normal. |
| `voidFilterChestChance` | `0.10` | 0.0 to 1.0 | Chance to find a Void Filter card in each stronghold chest (all three kinds) and End City chest. 0.10 = 10%. 0 = never. Only counts for chests nobody has opened yet. |
| `sniperEnabled` | `true` | Boolean | Sniper card (crossbows). false = arrows drop as normal and there is no zoom. |
| `sniperZoom` | `10.0` | 1.5 to 10.0 | The most the Sniper card can zoom in. 10 = the same as a spyglass (the most Minecraft allows). Players scroll to zoom less, down to 1.5. |
| `sniperBoltArmorIgnore` | `0.50` | 0.0 to 1.0 | Fraction of armor damage reduction ignored by armor-piercing bolts. |
| `sniperBoltFireSeconds` | `8.0` | 0.0 to 60.0 | Seconds an incendiary bolt sets its target on fire. |
| `sniperBoltExplosionPower` | `1.5` | 0.0 to 4.0 | Explosive bolt blast strength. Never breaks blocks or starts fires. |
| `sniperBoltHighExplosionPower` | `2.5` | 0.0 to 6.0 | High-explosive bolt blast strength. Never breaks blocks or starts fires. |
| `sniperBoltFragmentRadius` | `3.0` | 0.0 to 12.0 | Fragmentation bolt splash radius in blocks. |
| `sniperBoltFragmentDamage` | `4.0` | 0.0 to 40.0 | Fragmentation bolt splash base damage in health points, before armor. |
| `sniperBoltHollowBonus` | `0.50` | 0.0 to 3.0 | Extra damage against targets with zero armor. 0.5 = 50%. |
| `sniperBoltCryoSeconds` | `5` | 0 to 60 | Cryogenic bolt slows targets at Slowness III for this many seconds. Freeze-capable targets also get frozen ticks. |
| `sniperBoltShockSeconds` | `2` | 0 to 20 | Shock bolt disables ordinary melee damage and ground movement (Slowness VII) for this many seconds. |
| `sniperBoltShockImmunitySeconds` | `5` | 0 to 120 | Seconds of stun immunity after the stun expires. Additional bolts still deal damage. |
| `sniperChestChance` | `0.05` | 0.0 to 1.0 | Chance to find a Sniper card in each Ancient City chest. 0.05 = 5%. 0 = never. Only counts for chests nobody has opened yet. |
| `soulboundEnabled` | `true` | Boolean | Soulbound card (smithing table). false = soulbound items drop on death like everything else. |
| `soulboundChestChance` | `0.05` | 0.0 to 1.0 | Chance to find a Soulbound card in each Ancient City chest. 0.05 = 5%. 0 = never. Only counts for chests nobody has opened yet. |
| `areaMiningExtraTimePerBlock` | `0.15` | 0.0 to 10.0 | Extra mining time for each extra block that 3x3 or 5x5 Mining breaks. 0.15 = +15%, so a full 3x3 takes 2.2 times as long as one block, and a full 5x5 4.6 times. 0 = no slowdown. |
| `areaMiningDurabilityPerBlock` | `1` | 0 to 100 | Durability each extra block of 3x3 Mining costs (the block you hit costs the normal 1). Always charged in full: Unbreaking doesn't reduce it. |
| `torchEnabled` | `true` | Boolean | Pickaxe Torch card (smithing table). false = right-clicking with an upgraded pickaxe places no torch. |
| `torchDurabilityCost` | `2` | 0 to 1000 | Durability a pickaxe with the Torch card loses for each torch it places. 0 = free. Always charged in full: Unbreaking doesn't reduce it. |

[Back to settings](#settings-reference)

### fletchingTable

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `enableFletchingTable` | `true` | Boolean | Enable fletching table |
| `arrowOutputMultiplier` | `2` | 1 to 16 | Arrow output multiplier |
| `spectralArrowOutputMultiplier` | `2` | 1 to 16 | Spectral arrow output multiplier |
| `fletchingImportArrowRecipes` | `true` | Boolean | Fletching import arrow recipes |
| `fletchingImportModdedRecipes` | `true` | Boolean | Fletching import modded recipes |
| `fletchingAllowRegularPotions` | `false` | Boolean | Fletching allow regular potions |
| `fletchingAllowSplashPotions` | `false` | Boolean | Fletching allow splash potions |
| `fletchingAllowFlasks` | `false` | Boolean | Fletching allow flasks |
| `fletchingRecipeBlacklist` | `[]` | List | Excluded fletching recipes |

[Back to settings](#settings-reference)

### weaponOils

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `activationChance` | `0.15` | 0.0 to 1.0 | Chance per eligible melee attack. 0.15 = 15%. |
| `concentratedOilMultiplier` | `2` | 1 to 10 | Charge multiplier for concentrated weapon oils. |
| `charges` | `8` | 1 to 1000 | Charges supplied by one oil bottle. |
| `weaponWhitelist` | `[]` | List | Oil weapon whitelist. Item IDs or mod IDs. Blacklist takes priority; ranged weapon items are always excluded. |
| `weaponBlacklist` | `[]` | List | Oil weapon blacklist. Item IDs or mod IDs. Blacklist takes priority; ranged weapon items are always excluded. |
| `venomSeconds` | `5` | 0 to 120 | venom effect duration in seconds. |
| `venomLevel` | `3` | 1 to 10 | venom status effect level (1 = I). |
| `frostbiteSeconds` | `5` | 0 to 120 | frostbite effect duration in seconds. |
| `frostbiteLevel` | `3` | 1 to 10 | frostbite status effect level (1 = I). |
| `witheringSeconds` | `5` | 0 to 120 | withering effect duration in seconds. |
| `witheringLevel` | `2` | 1 to 10 | withering status effect level (1 = I). |
| `paralyticSeconds` | `2` | 0 to 60 | Paralysis length in seconds. Bosses immune. |
| `hemorrhageSeconds` | `5` | 0 to 120 | Bleeding duration, refreshed on each activation. |
| `hemorrhageDamagePerStack` | `1.0` | 0.0 to 20.0 | Base health points per second per bleed stack. |
| `hemorrhageMaxStacks` | `3` | 1 to 10 | Maximum stacks of hemorrhage. |
| `disruptionSeconds` | `8` | 0 to 120 | disruption duration in seconds. |
| `disruptionAmount` | `0.75` | 0.0 to 1.0 | disruption fraction, reduced by half on configured bosses. |
| `weakeningSeconds` | `6` | 0 to 120 | weakening duration in seconds. |
| `weakeningAmount` | `0.25` | 0.0 to 1.0 | weakening fraction, reduced by half on configured bosses. |
| `nullificationSeconds` | `6` | 0 to 120 | Duration for which nullification prevents the target inflicting harmful status effects on others. Configured bosses are immune. |
| `brittlenessSeconds` | `8` | 0 to 120 | brittleness duration in seconds. |
| `brittlenessAmount` | `0.25` | 0.0 to 1.0 | brittleness fraction, reduced by half on configured bosses. |

[Back to settings](#settings-reference)

### unraveling

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `enabled` | `true` | Boolean | Enable Unraveling recipes in crafting grids. |
| `durabilityMultiplier` | `1.0` | 0.0 to 100.0 | Multiply the total durability cost per craft, rounded up before Unbreaking. |
| `allowEquipmentRecycling` | `true` | Boolean | Allow equipment recycling |
| `allowTextileRecycling` | `true` | Boolean | Allow textile recycling |
| `allowDecorativeRecycling` | `true` | Boolean | Allow decorative recycling |

[Back to settings](#settings-reference)

### Client

These keys are in the client file at the top level.

| Key | Default | Range or type | Effect |
|---|---|---|---|
| `sniperLastZoom` | `10.0` | 1.5 to 10.0 | The zoom you last used with the Sniper card. Scrolling while zoomed in changes it. It never goes over sniperZoom in the world's own config. |
| `lunchBoxPanelOpen` | `true` | Boolean | Whether the side panel of the Lunch Bag and Picnic Basket window is open. The button in the top right corner of that window changes it. |
| `toolBeltPanelOpen` | `false` | Boolean | Whether the side panel of the Tool Belt window is open. The button in the top right corner of that window changes it. |
| `toolBeltShowFood` | `true` | Boolean | Show the next food of the Picnic Basket in your Tool Belt, left of the hotbar. Lunch Bags and baskets outside the belt are not affected. |
| `toolBeltShowTotem` | `true` | Boolean | Show the totem icon right of the hotbar while there is a Totem of Undying in your Tool Belt. |
| `toolBeltShowArrows` | `true` | Boolean | Show the quiver's arrow count left of the hotbar. Only works while you carry a Tool Belt. Without one the count always shows. |
| `fletchingToQuiver` | `true` | Boolean | Fletching Table, Craft tab: what you take from the result slot goes straight into your quiver. The Send to quiver switch in that window changes it. Without a quiver, or when it is full, nothing is different. |
| `trainingDummyNumbers` | `true` | Boolean | Show the damage of your hits above a Training Dummy. This and the next four settings are also in the dummy's window, on the Settings tab. |
| `trainingDummyNormalNumbers` | `true` | Boolean | White numbers: normal hits, and damage from fire and poison. |
| `trainingDummyCriticalNumbers` | `true` | Boolean | Gold numbers: critical hits. |
| `trainingDummyPerkNumbers` | `true` | Boolean | Purple numbers: the damage that special perks added. |
| `trainingDummyDps` | `true` | Boolean | Show your damage per second above a Training Dummy. |

[Back to settings](#settings-reference)
