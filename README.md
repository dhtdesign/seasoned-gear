<p align="center"><img src="src/main/resources/toolleveling.png" alt="Seasoned Gear logo" width="128"></p>

# Seasoned Gear

**Your tools, weapons and armor level up as you use them.** They get stronger, unlock perks, and can be upgraded from stone to netherite without losing their level or enchantments.

In normal Minecraft you throw away your iron pickaxe as soon as you find diamonds. Here you keep it: mine with it, level it up, and turn that same pickaxe into a diamond one.

- **13 kinds of gear level up:** pickaxes, axes, shovels, hoes, fishing rods, shears, brushes, swords, spears, tridents, bows and crossbows, shields, and armor.
- **80 special perks**, from felling whole trees to a second jump in mid-air. You can switch many of them on and off.
- **15 upgrade cards** add abilities such as 3x3 mining, automatic smelting and flight. A Card Station removes cards and installs permanent utility upgrades.
- **New items:** repair kits, a Tool Belt, portable workstations, a Quiver, a Rocket Pouch, food bags, alchemical containers and two kinds of tomes.
- **New combat supplies:** nine specialized Sniper bolts, nine weapon oils with concentrated variants, and a Cleaning Cloth.
- **Utility upgrades:** increase storage capacity and automatically restock supplies from your inventory.
- **A Training Dummy** that shows your damage and DPS, with the armor and health you choose.
- **A new villager job**, the Gearsmith, who sells cards and gear.
- **Almost every number can be changed**, in a config file or with a command.

| | |
|---|---|
| Minecraft | 26.3 |
| Mod loader | NeoForge 26.3.0.119 or newer |
| Needed on | Both the client and the server |
| Optional mods | [Curios](#curios), [GuideME](#guideme), a [recipe viewer](#recipe-viewer) |
| Mod ID | `toolleveling` |
| Latest test build | [1.3.1-rc1](CHANGELOG.md#131-rc1) |

> **AI disclosure:** this mod was made with the assistance of AI (Claude by Anthropic), which helped with the code, icons, guide and this README. The ideas, design choices and in-game testing are by DHT.

<p align="center"><img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/tool_settings.png" alt="The Tool Settings window of a level 47 pickaxe, with its perks and upgrade cards" width="448"></p>

All numbers in this README are the defaults. A server or modpack can change them. Older screenshots may show previous layouts or capacities.

For the complete history of every update, see the [full changelog](CHANGELOG.md).

## Contents

- **Start here:** [Installing](#installing) · [Quick start](#quick-start) · [How leveling works](#how-leveling-works) · [All gear at a glance](#all-gear-at-a-glance)
- **Tools:** [Pickaxe](#pickaxe) · [Axe](#axe) · [Shovel](#shovel) · [Hoe](#hoe) · [Fishing rod](#fishing-rod) · [Shears](#shears) · [Brush](#brush)
- **Combat:** [Sword](#sword) · [Spear](#spear) · [Trident](#trident) · [Bow and crossbow](#bow-and-crossbow) · [Shield](#shield) · [Armor](#armor) · [Other gear](#other-gear) · [Training Dummy](#training-dummy)
- **Upgrade cards:** [How cards work](#upgrade-cards) · [Each card](#each-card) · [Card Station](#card-station) · [Permanent utility upgrades](#permanent-utility-upgrades) · [Cards on found gear](#cards-on-found-gear)
- **Items:** [Repair kits](#repair-kits) · [Tool Belt](#tool-belt) · [Utility Toolkit](#utility-toolkit) · [Quiver](#quiver) · [Specialized crossbow bolts](#specialized-crossbow-bolts) · [Weapon Oils](#weapon-oils) · [Rocket Pouch](#rocket-pouch) · [Lunch Bag and Picnic Basket](#lunch-bag-and-picnic-basket) · [Alchemical Vial and Flask](#alchemical-vial-and-flask) · [Mastery Tome](#mastery-tome) · [Ancient Tome](#ancient-tome)
- **World:** [Gearsmith villager](#gearsmith-villager) · [Changes to Minecraft](#changes-to-minecraft) · [Advancements](#advancements)
- **Look it up:** [Recipes](#recipes) · [Keys](#keys) · [Tool Settings](#tool-settings) · [Tooltips](#tooltips) · [Common questions](#common-questions)
- **Servers and modpacks:** [Commands](#commands) · [Config](#config) · [Data packs](#data-packs) · [Optional mods](#optional-mods)
- **Developers:** [Building the mod](#building-the-mod) · [Code layout](#code-layout) · [Resource files](#resource-files)
- [Feedback](#feedback) · [License](#license)

## Installing

1. Install [NeoForge](https://neoforged.net/) for Minecraft 26.3.
2. Download `seasonedgear-neoforge-26.3-<version>.jar` from the [releases page](https://github.com/dhtdesign/seasoned-gear/releases).
3. Put it in the `mods` folder. On a multiplayer server, the server and every player need it.

**Updating from version 1.2.9 or older:** delete the old jar first. Its name started with `toolleveling-`, so the new one does not replace it. Your worlds and items keep working, because the mod ID is still the same.

## Quick start

1. Craft any stone, copper, iron or diamond tool and use it. From its first XP on, the tooltip shows its level and XP.
2. Hold **Ctrl** over the item to read what its perks do.
3. When it reaches the top level of its material, hold the next material in your offhand and **sneak + right-click** in the air to [upgrade it](#upgrading-to-the-next-material).
4. Press **V** with the item in your hand to switch perks on or off.
5. Find an [Upgrade Smithing Template](#the-template) in the chest of a village blacksmith, and use it to put your first [upgrade card](#upgrade-cards) on a tool.

## How leveling works

### Levels and materials

The material decides the highest level. Every crafted item starts at level 0, also an iron or diamond one, and earns all the lower perks on the way up.

| Material | Top level | Total XP from level 0 | Upgrade to the next material |
|---|---|---|---|
| Stone (tools), leather (armor) | 5 | 123 | 3 copper ingots |
| Copper | 10 | 304 | 3 iron ingots |
| Iron | 20 | 962 | 3 diamonds |
| Diamond | 40 | 5,438 | 1 netherite ingot |
| Netherite | 50 | 12,047 | |

- **Without materials:** tridents, bows, crossbows, shields, fishing rods, shears and brushes go from 0 to 50.
- **Other gear:** wood, gold, chainmail and gear from other mods also go from 0 to 50, with fewer bonuses. See [Other gear](#other-gear).
- **XP per level:** the first level costs 21 XP, and each next one 8% more. Swords, spears and tridents need 50% more XP than the table shows.
- **Rounding:** amounts that aren't whole numbers are rounded by chance. 0.2 XP is a 20% chance of 1 XP.

### Perks

| When | What every item gets |
|---|---|
| Levels 5, 15, 25, 35, 45 | +25% durability. Fishing rods, shears and brushes get +50% |
| Levels 10, 20, 30, 40, 50 | A bonus that depends on the item, for example +20% mining speed |
| Fixed levels | Special perks, listed for each item below |

Perks add up, work together with enchantments, and stay when you upgrade.

### Upgrading to the next material

At the top level, hold the item in your main hand and the material in your offhand, then **sneak + right-click** in the air.

- The item keeps its level, perks, cards, enchantments and name, and is fully repaired. Dyed leather loses its color.
- Minecraft's own smithing table upgrade from diamond to netherite also works, at any level, and keeps the level and perks.

### Broken items

Leveling items never disappear. With 2 uses left they become **broken** and stop working until you repair them.

- At 10% durability or less, every use shows a warning above the hotbar.
- A broken item can't mine, hit, shoot, block, fish, cut or brush. Broken armor gives no protection, and its enchantments stop too, except Mending and curses. Special perks stop as well.
- Repair it with a [repair kit](#repair-kits), an anvil or Mending.

### Combining two items

- **Anvil:** you keep the item with the higher level, on either side. It also gets the upgrade cards that only the other one has. If both have the same card, one is used up.
- **Grindstone:** you keep the item with the higher level.
- **Crafting grid:** works like normal Minecraft, also in autocrafters. You get a new item at level 0, without XP or cards.

### Crafting with leveled gear

If a recipe uses up levels, XP or upgrade cards, the result shows a red line with everything you lose, such as `⚠ You will lose: Level 30, Magnet Card`. It is only a warning: nothing stops you from crafting it. Recipes that keep everything, such as dyeing armor, don't show it.

## All gear at a glance

| Item | XP from | Levels ending in 5 | Levels ending in 0 | Special perks (first level) |
|---|---|---|---|---|
| [Pickaxe](#pickaxe) | Ore drops, natural stone | +25% durability | +20% mining speed | Stone Saver (5), Vein Miner (5), Prospector (15), Mineral Recovery (30), Deep Miner (40), Motherlode (50) |
| [Axe](#axe) | Natural logs | +25% durability | +20% chopping speed | Timber Saver (5), Bark Stripper (10), Seed Collector (20), Lumberjack (30), Reforestation (40), Timber Master (50) |
| [Shovel](#shovel) | Natural blocks | +25% durability | +20% digging speed | Column Clearer (30), Vein Miner (50) |
| [Hoe](#hoe) | Ripe crops | +25% durability | None | Area Harvest (4), Mass Planting (6), Seed Saver (10), Green Thumb (25), Soil Keeper (30), Cultivator (40), Bountiful Harvest (50) |
| [Fishing rod](#fishing-rod) | Catches | +50% durability | +20% bite speed, +1 luck | Quick Cast (5), Bountiful Catch (10), Lure Master (20), Deep Angler (30), Treasure Sense (40), Shipwreck Treasure (50) |
| [Shears](#shears) | Wool, honeycomb, natural leaves, vines, cobwebs | +50% durability | +20% cutting speed | Mass Shearing (10), Hedge Trimmer (10), Gentle Harvest (30), Master Shearer (50) |
| [Brush](#brush) | Suspicious blocks | +50% durability | +20% brushing speed | Careful Excavation (10), Archaeologist's Eye (20), Hidden Relics (30), Artifact Hunter (40), Ancient Discovery (50) |
| [Sword](#sword) | Killing mobs | +25% durability | +20% damage and swing speed | Wide Sweep (10), Executioner (20), Battle Frenzy (30), Finishing Blow (40), Lifesteal (netherite) |
| [Spear](#spear) | Killing mobs | +25% durability | +20% damage and swing speed | Extended Reach (15), Impale (25), Armor Piercer (35), Relentless Charge (50) |
| [Trident](#trident) | Killing mobs | +25% durability | +20% damage | Tidal Thrust (5), Storm Channel (15), Swift Return (25), Aqua Affinity (35), Riptide Mastery (50) |
| [Bow, crossbow](#bow-and-crossbow) | Killing mobs with arrows | +25% durability | +20% draw speed, +15% arrow damage | Bow only: Steady Aim (5), Mobile Archer (15), Longshot (25), Hunter's Mark (35), Quick Nock (45), Ricochet (50) |
| [Shield](#shield) | Blocking, killing mobs | +25% durability | None | Quick Guard (10), Unshaken (20), Thorns (30), Shield Bash (40), Deflection (50) |
| [Armor](#armor) | Damage taken, killing mobs | +25% durability | +5% armor, +2% toughness | Five for each piece |
| [Other gear](#other-gear) | Mining, digging, chopping, killing mobs, damage taken | +25% durability | Armor only: +5% armor, +2% toughness | None |

# Tools

In this chapter, **natural** means that no player placed the block. Placed blocks give no XP.

The tables called **With enchantments** compare level 0 and level 50 for netherite gear. Unbreaking III makes durability last 4 times as long on average, on top of the durability perks.

## Pickaxe

**XP**

- **Ores:** 2 for every item that drops, so Fortune gives more. Silk Touch gives 2. The pickaxe must be able to mine the ore.
- **Natural stone:** 1 for every 20 blocks. Stone, deepslate, granite, diorite, andesite, tuff, netherrack, basalt and blackstone count together.

| Perk | Level 5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|---|---|
| Stone Saver | 5% | | 10% | | 15% | | 20% | | 25% | |
| Vein Miner (blocks) | 4 | 8 | 16 | 24 | 32 | 40 | 48 | 56 | 64 | 64, all blocks |
| Prospector (blocks) | | | 4 | | 6 | | 8 | | 10 | |
| Mineral Recovery | | | | | | 0.5% | | 1% | | 1.5% |
| Deep Miner | | | | | | | | 25% | | 50% |
| Motherlode | | | | | | | | | | 0.05% |

- **Stone Saver:** chance that a natural stone block costs no durability, on top of Unbreaking. It works on the same kinds of stone that give XP.
- **Prospector:** press **H** to learn which ores are nearby, but not where or how many. Placed ores don't count. A scan costs 2 durability, also when it finds nothing. Then you wait 15 seconds, also with another pickaxe.
- **Mineral Recovery:** chance that natural stone in the Overworld also drops raw copper (35%), raw iron (25%), coal (20%), redstone (10%), lapis (7%) or raw gold (3%).
- **Deep Miner:** makes the mining penalty smaller. Normally you mine at 20% speed underwater, and at 20% while you don't stand on the ground. At level 40 both become 40%, at level 50 60%. Aqua Affinity still removes the underwater part completely.
- **Motherlode:** chance that natural deepslate at Y 0 or lower in the Overworld also drops a treasure: diamond (30%), emerald (25%), block of raw gold (20%), amethyst shard (15%), echo shard (8%) or Mastery Tome (2%).

Mineral Recovery and Motherlode give no XP and cost no durability. Fortune doesn't count for them, Silk Touch turns them off, and stone made by lava and water gives nothing. Every block of 3x3 Mining counts, and Auto Smelt, Void Filter and Magnet work on what they find.

### Vein Miner

Hold **Sneak** while mining an ore to mine the connected ores of the same kind too. If you set a Vein Miner key, hold that instead.

- An outline shows the blocks that will be mined: ores also through stone, other blocks only where you can see them. It can't know about land that other mods protect.
- Every block gives its own drops and XP, and uses durability. The extra blocks break 8 per tick, so 64 take about 0.4 seconds.
- **Hunger:** 64 blocks cost about 4 points (2 shanks), from your saturation first. It doesn't work with 3 shanks or fewer.
- It stops when you change tools or get too hungry, and before the pickaxe becomes broken.

**At level 50** it works on every block a pickaxe is made for. Hold **Sneak** and scroll to choose a shape. It is saved on the pickaxe.

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/vein_miner_shapes.png" alt="The panel with the Vein Miner shapes" width="396">

| Shape | What it mines | Blocks deep |
|---|---|---|
| Shapeless | Connected blocks of the same kind in front of you, the closest first | |
| 1x1 Tunnel | A straight line | 64 |
| 1x2 Tunnel | The block you hit (at eye level) and the one below it | 32 |
| Mining Tunnel | One block forward and one down each time, straight into the side you hit | 64 |
| Escape Tunnel | One block forward and one up each time, straight into the side you hit | 64 |
| 3x3 Tunnel | All around the block you hit. Needs the 3x3 or 5x5 Mining Card | 7 |

- **Ores go first:** hitting an ore always mines its vein, whatever shape is chosen.
- **Tunnels** mine different kinds of blocks, but nothing more than twice as hard as the block you hit. They end where they come out in a cave. Dirt, gravel and other blocks a pickaxe isn't made for are in the way, and so are blocks that hold something, such as chests and spawners.
- **Shafts:** hit a floor or ceiling. The 1x2 shaft is the block you hit and the one in front of you. The Mining and Escape Tunnel go the way you are facing.
- **Mining and Escape Tunnel** dig a single diagonal line. Clear the blocks around it, for example with 3x3 Mining, to make stairs.

### Silk Touch and Fortune together

In an anvil, combine a pickaxe that has one of them with an enchanted book of the other (5 levels). Only one is active at a time, and you swap them in [Tool Settings](#tool-settings). With only Silk Touch, you can switch it off and on there. While it is off, the enchanting table offers nothing for that pickaxe.

### Speed limit

A block takes at least 0.1 seconds. Only normal stone can break instantly, with a level 50 pickaxe while you have Haste. It also needs Efficiency III or higher.

**With enchantments**

| Netherite pickaxe | Mining speed | Stone | Deepslate | Blocks until broken |
|---|---|---|---|---|
| Level 0 | 9 | 0.25 s | 0.5 s | 2,030 |
| Level 50 | 18 | 0.15 s | 0.25 s | 4,570 |
| Level 0, Efficiency V, Unbreaking III | 35 | 0.1 s | 0.15 s | 8,120 |
| Level 50, Efficiency V, Unbreaking III | 70 | 0.1 s | 0.1 s | 18,280 |

Efficiency is added first, then the speed perk multiplies the total: (9 + 26) x 2 = 70. Stone Saver is not in the table.

**Cards that fit:** 3x3 Mining, 5x5 Mining (diamond and netherite), Torch, Auto Smelt, Void Filter, Magnet, Soulbound.

## Axe

**XP:** 1 per natural log.

| Perk | Level 5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|---|---|
| Timber Saver | 5% | | 10% | | 15% | | 20% | | 25% | |
| Bark Stripper (logs) | | 8 | | 16 | | 32 | | 64 | | 128 |
| Seed Collector | | | | 10% | | 20% | | 30% | | 40% |
| Lumberjack | | | | | | Yes | | | | |
| Reforestation | | | | | | | | Yes | | |
| Timber Master | | | | | | | | | | 10% |

- **Timber Saver:** chance that a natural log costs no durability, on top of Unbreaking.
- **Bark Stripper:** sneak + right-click strips all connected logs of the same block, also placed ones. An outline shows which ones. Each log costs 1 durability and gives no XP. Without sneaking you strip one log, as always.
- **Seed Collector:** chance of one more sapling when natural leaves drop one.
- **Lumberjack:** chopping a log of a natural tree fells the whole tree from that log up, at most 256 logs, and clears its leaves.
  - Every log gives XP and uses durability. Each extra log adds 13% of one log's chopping time.
  - The leaves drop saplings, sticks and apples at Minecraft's normal chances, and Fortune on the axe counts.
  - It only works on trees with natural leaves, so log houses are safe.
- **Reforestation:** replants a tree felled with Lumberjack if you chopped its lowest log. It uses the tree's own saplings first, then yours. A 2x2 trunk needs four. Mangroves are usually not replanted, because they stand on roots.
- **Timber Master:** chance of one more log per natural log, without extra XP or durability.

If an axe is ready to upgrade and you hold the material, sneak + right-click upgrades it and strips nothing.

**With enchantments**

| Netherite axe | Chopping speed | One log | Logs until broken |
|---|---|---|---|
| Level 0 | 9 | 0.35 s | 2,030 |
| Level 50 | 18 | 0.2 s | 4,570 |
| Level 0, Efficiency V, Unbreaking III | 35 | 0.1 s | 8,120 |
| Level 50, Efficiency V, Unbreaking III | 70 | Instant | 18,280 |

Timber Saver is not in the table.

**Cards that fit:** Void Filter, Magnet, Soulbound.

## Shovel

**XP:** 1 per natural block, for everything a shovel is made for except thin snow layers.

- **Column Clearer** (level 30): dig a natural sand, red sand or gravel block, and the natural sand and gravel stacked on it comes down at once, up to 64 blocks. Every block gives drops and XP, uses durability and adds its digging time.
- **Vein Miner** (level 50): works as on a [level 50 pickaxe](#vein-miner), with the same shapes, 64 blocks and hunger cost, on every block a shovel is made for. While it works, Column Clearer and 3x3 Mining do nothing. Sand and gravel are dug all at once instead of 8 per tick, because they would fall away.
- **Silk Touch and Fortune together:** the same as on the [pickaxe](#silk-touch-and-fortune-together).
- **Speed limit:** a block takes at least 0.1 seconds, unless you have Haste.

**With enchantments**

| Netherite shovel | Digging speed | Dirt or sand | Blocks until broken |
|---|---|---|---|
| Level 0 | 9 | 0.1 s | 2,030 |
| Level 50 | 18 | 0.1 s | 4,570 |
| Level 0, Efficiency V, Unbreaking III | 35 | 0.1 s | 8,120 |
| Level 50, Efficiency V, Unbreaking III | 70 | 0.1 s | 18,280 |

**Cards that fit:** 3x3 Mining, 5x5 Mining (diamond and netherite), Auto Smelt, Void Filter, Magnet, Soulbound.

## Hoe

**XP:** 1 per ripe crop, harvested with right-click or broken by hand.

| Perk | Level 4 | 6 | 8 | 10 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Area Harvest | 3x3 | | 5x5 | | 9x9 | | 11x11 | | | | |
| Mass Planting | | 3x3 | | 5x5 | | 9x9 | | 11x11 | | | |
| Seed Saver | | | | 5% | 10% | | 15% | | 20% | | 25% |
| Green Thumb | | | | | | 5% | | | | | |
| Soil Keeper | | | | | | | 50% | | 75% | | 100% |
| Cultivator | | | | | | | | | 3x3 | 5x5 | 7x7 |
| Bountiful Harvest | | | | | | | | | | | 10% |

- **Area Harvest:** right-click a crop to harvest the ripe ones around it. Below level 4, or with the perk switched off, it harvests only the crop you click.
  - It works on wheat, carrots, potatoes, beetroots, nether wart and most crops from other mods.
  - One right-click costs 1 durability for the whole area, and Fortune works on every crop.
  - The soil stays empty until the hoe has Mass Planting.
- **Mass Planting** does two things:
  - **Replanting:** every crop you harvest with right-click is planted again, over the whole harvested area. That takes 1 seed or crop from the drops, or from your inventory if the drops have none.
  - **Planting:** sneak + right-click farmland with seeds in your offhand to plant a square. It uses 1 seed per crop, from your offhand first and then the same seeds from your inventory. One click costs 1 durability and gives no XP.
- **Seed Saver:** chance that a crop harvested with right-click is replanted without using a seed. Mass Planting does the replanting, so with that switched off it does nothing.
- **Green Thumb:** each ripe crop you harvest has this chance to make a random growing crop within 3 blocks grow by one stage.
- **Soil Keeper:** chance not to trample farmland while you hold the hoe in either hand. Other players and mobs still do.
- **Cultivator:** sneak + right-click a growing crop with bone meal in your offhand to fertilize a square. It uses 1 bone meal per crop, skips ripe crops and nether wart, costs 1 durability per click and gives no XP.
- **Bountiful Harvest:** chance that a ripe crop drops one more, never seeds. Fortune doesn't raise it. That is about 12 more in a full 11x11.

Hoes get no mining speed. Their harvest area grows instead.

**With enchantments**

| Netherite hoe | Mining speed | Carrots per crop | Harvests until broken |
|---|---|---|---|
| Level 0 | 9 | 2.7 | 2,030 |
| Level 50 | 9 | 2.8 | 4,570 |
| Level 0, Efficiency V, Fortune III, Unbreaking III | 35 | 4.4 | 8,120 |
| Level 50, Efficiency V, Fortune III, Unbreaking III | 35 | 4.5 | 18,280 |

The carrots are averages. Replanting takes 1 of them, unless Seed Saver plants it for free.

**Cards that fit:** 3x3 Mining, 5x5 Mining (diamond and netherite), Void Filter, Magnet, Soulbound.

## Fishing rod

**XP:** fish 5, junk 1, treasure 10. Pulling in a mob gives none.

| Perk | Level 5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|---|---|
| Quick Cast | 5% | | 10% | | 15% | | 20% | | 25% | |
| Bountiful Catch | | 5% | | 10% | | 15% | | 20% | | |
| Lure Master | | | | +10% | | +20% | | +30% | | |
| Deep Angler (blocks) | | | | | | 2 | | 3 | | 4 |
| Treasure Sense | | | | | | | | +25% | | +50% |
| Shipwreck Treasure | | | | | | | | | | 1% |

- **Quick Cast:** the bobber reaches the water faster and lands in the same place.
- **Bountiful Catch:** chance of one more of the same fish.
- **Lure Master:** makes the treasure chance bigger, so 20% becomes 22%, 24% or 26%. It needs open water.
- **Deep Angler:** the bobber sinks deeper, and catches fly to you 25%, 50% or 75% faster. The depth doesn't change the loot.
- **Treasure Sense:** each catch can also bring up special loot, in any water. The table shows the chances with its bonus.
- **Shipwreck Treasure:** chance of a random item from a shipwreck's treasure chest. With Treasure Sense it is 1.5%.

| Special loot | What's in it | Level 40 | Level 50 |
|---|---|---|---|
| Ocean ruins | One item from an ocean ruin chest | 1.25% | 1.5% |
| Buried treasure | One item from a buried treasure chest | 0.63% | 0.75% |
| Rare find | An enchanted book, an Auto Smelt Card or a Void Filter Card | 0.63% | 0.75% |

Extra items cost no durability and give rod XP.

**With enchantments**

| Rod | Average bite | Treasure chance |
|---|---|---|
| Level 0 | 20 s | 5% |
| Level 50 | 11.3 s | 21% |
| Level 0, Lure III, Luck of the Sea III | 10 s | 11% |
| Level 50, Lure III, Luck of the Sea III | 6.3 s | 28% |

Treasure only bites in **open water**: keep the 5x5 area around the bobber free of blocks, in the water and above it.

**Cards that fit:** Void Filter, Soulbound.

## Shears

**XP:** 3 per wool, 5 per mooshroom or bogged, 3 per honeycomb, 1 per natural leaf, vine or cobweb.

| Perk | Level 10 | 20 | 30 | 40 | 50 |
|---|---|---|---|---|---|
| Mass Shearing: sheep (distance) | 3 (2 blocks) | 5 (3) | 8 (4) | 12 (5) | 16 (6) |
| Hedge Trimmer (blocks) | 8 | 16 | 32 | 64 | 128 |
| Gentle Harvest | | | Yes | | |
| Master Shearer | | | | | Yes |

- **Mass Shearing:** sneak + right-click a sheep to also shear the ones around it. Each sheep gives its own wool and XP and costs 1 durability.
- **Hedge Trimmer:** hold **Sneak** (or the Vein Miner key) while cutting a leaf, vine or cobweb to cut connected ones of the same kind. It also clears grass, flowers and other small plants, which give no XP. An outline shows the blocks.
- **Gentle Harvest:** taking honeycomb never angers the bees, without a campfire.
- **Master Shearer:** 1 or 2 extra wool per sheep.

A button in the top right corner of Tool Settings chooses what Hedge Trimmer drops:

| Button | Drops |
|---|---|
| Shear | The plants themselves |
| Break | What you get without shears: seeds from grass, saplings from leaves |
| Void | Nothing, everything is destroyed. Needs the Void Filter Card. At most 64 blocks, and each extra block costs hunger like Vein Miner |

**With enchantments**

| Shears | Speed on leaves and cobwebs | One wool block | Uses until broken |
|---|---|---|---|
| Level 0 | 15 | 0.25 s | 236 |
| Level 50 | 30 | 0.15 s | 831 |
| Level 0, Efficiency V, Unbreaking III | 41 | Instant | 944 |
| Level 50, Efficiency V, Unbreaking III | 82 | Instant | 3,324 |

**Cards that fit:** 3x3 Mining, 5x5 Mining (from level 20), Void Filter, Magnet, Soulbound.

## Brush

**XP:** 30 per suspicious block, plus 20 for a pottery sherd or 30 for a smithing template that comes out.

| Perk | Level 10 | 20 | 30 | 40 | 50 |
|---|---|---|---|---|---|
| Careful Excavation | 10% | 20% | 30% | 40% | |
| Archaeologist's Eye (blocks) | | 8 | | 16 | |
| Hidden Relics | | | 10% | 20% | |
| Artifact Hunter | | | | +20% | +40% |
| Ancient Discovery | | | | | 2% |

- **Careful Excavation:** chance that a block costs no durability, on top of Unbreaking.
- **Archaeologist's Eye:** outlines suspicious blocks near you, also through other blocks, while you hold the brush in either hand.
- **Hidden Relics:** chance of one more item from the block's own loot.
- **Artifact Hunter:** a bigger chance of smithing templates, music discs and sniffer eggs, in places that have them (trail ruins and warm ocean ruins). The item is picked at the first stroke, so start with this brush.
- **Ancient Discovery:** chance of an extra treasure: ancient debris (25%), echo shard (25%), Mastery Tome (20%), music disc "otherside" (15%), heart of the sea (10%) or enchanted golden apple (5%).

| Brush | One block | Blocks until broken |
|---|---|---|
| Level 0 | 5 s | 62 |
| Level 50 | 2.5 s | 370 on average |
| Level 0, Unbreaking III | 5 s | 248 on average |
| Level 50, Unbreaking III | 2.5 s | 1,480 on average |

Any brush can also find an [Ancient Tome](#ancient-tome), and [dig sites are more common](#dig-sites) with this mod.

**Cards that fit:** Soulbound.

# Combat

**Weapons only earn XP when they kill a mob:** 10% of the mob's max health (a zombie gives 2) plus a share of its XP orbs. You get the rest of the orbs. Killing players gives nothing.

| Gear | Share of the XP orbs |
|---|---|
| The sword, spear, trident, bow or crossbow that made the kill | 5% |
| Armor you wear | 10% |
| A shield you hold | 3% |

**Random critical hits:** every melee hit with a leveling sword, axe, spear or trident has a 3% chance to be critical without jumping, at any level. It does 50% more damage (not the part from enchantments), needs a full attack bar, and a sword still sweeps with it. Not for thrown tridents, and not on the Ender Dragon.

## Sword

| Perk | Level 10 | 20 | 30 | 40 | 50 |
|---|---|---|---|---|---|
| Wide Sweep (blocks) | +0.5 | +1 | +1.5 | +2 | +2.5 |
| Executioner | | +15% | +20% | +25% | +30% |
| Battle Frenzy | | | Yes | | |
| Finishing Blow | | | | Yes | |

- **Damage and swing speed** at levels ending in 0 count from the sword's own values: 5 damage becomes 6, then 7.
- **Wide Sweep:** sweep attacks reach further. Walls protect mobs in the extra area.
- **Executioner:** more damage to enemies below 20% of their health.
- **Battle Frenzy:** every hostile mob you kill gives +5% attack speed, up to 5 times, until 8 seconds after the last kill. Putting the sword away ends it.
- **Finishing Blow:** killing a hostile mob with a fully charged attack recharges the sword at once.
- **Lifesteal** (every netherite sword): hits heal you for 20% of the damage they deal to the mob you aim at. Other mobs in a sweep don't heal you.

**With enchantments**

| Netherite sword | Damage per hit | Swings per second | Lifesteal per hit | Hits until broken |
|---|---|---|---|---|
| Level 0 | 8 | 1.6 | 0.8 hearts | 2,030 |
| Level 50 | 16 | 3.2 | 1.6 hearts | 4,570 |
| Level 0, Sharpness V, Unbreaking III | 11 | 1.6 | 1.1 hearts | 8,120 |
| Level 50, Sharpness V, Unbreaking III | 19 | 3.2 | 1.9 hearts | 18,280 |

Sharpness and Smite are added after the damage perk, so the perk doesn't multiply them.

**Cards that fit:** Void Filter, Magnet, Soulbound.

## Spear

Spears have the same damage and swing speed bonuses as swords. Stabs and charges both count, and each mob hit costs 1 durability.

| Perk | Level 15 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|
| Extended Reach (blocks) | +0.5 | | +1 | | | +1.5 | |
| Impale (enemies) | | 2 | | | 3 | | 4 |
| Armor Piercer | | | | 10% | 15% | | 25% |
| Relentless Charge | | | | | | | Yes |

- **Extended Reach:** stabs and charges reach further. A normal spear reaches 4.5 blocks.
- **Impale:** a stab goes on up to 3 blocks past its reach, into enemies behind the first. There the 2nd enemy takes 75% damage, the 3rd 50% and the 4th 25%. Walls stop it and your pets are skipped.
- **Armor Piercer:** armor protects that much less.
- **Relentless Charge:** a kill during a charge restarts it at full power, and you keep sprinting.

**With enchantments**

| Netherite spear | Damage per stab | Stabs per second | Hits until broken |
|---|---|---|---|
| Level 0 | 5 | 0.9 | 2,030 |
| Level 50 | 10 | 1.7 | 4,570 |
| Level 0, Sharpness V, Unbreaking III | 8 | 0.9 | 8,120 |
| Level 50, Sharpness V, Unbreaking III | 13 | 1.7 | 18,280 |

**Cards that fit:** Soulbound.

## Trident

Kills in melee, with a throw and with Riptide all count. Kills by Channeling's lightning don't.

| Perk | Level 5 | 15 | 25 | 30 | 35 | 45 | 50 |
|---|---|---|---|---|---|---|---|
| Tidal Thrust | +10% | +20% | +30% | | +40% | +50% | |
| Storm Channel | | +15% | | +30% | | +50% | |
| Swift Return | | | 20% | | 35% | 50% | |
| Aqua Affinity | | | | | +15% | | |
| Riptide Mastery | | | | | | | Yes |

- **Tidal Thrust:** swimming speed with the trident in your main hand.
- **Storm Channel:** more damage while rain falls on you. For a throw, what counts is where you stand when you throw.
- **Swift Return:** with Loyalty, the trident comes back in less time.
- **Aqua Affinity:** more attack speed and damage while your head is underwater. It adds up with Storm Channel.
- **Riptide Mastery:** Riptide launches with 25% more power and has a 50% chance to cost no durability.

**Riptide and Loyalty together:** in an anvil, combine a trident that has one of them with an enchanted book of the other (5 levels). Only one is active at a time, and you swap them in Tool Settings. Channeling is on Loyalty's side.

**With enchantments**

| Trident | Melee | Thrown | Thrown in the rain | Uses until broken |
|---|---|---|---|---|
| Level 0 | 9 | 8 | 8 | 248 |
| Level 50 | 18 | 16 | 24 | 561 |
| Level 0, Impaling V, Unbreaking III | 21.5 | 20.5 | 20.5 | 992 |
| Level 50, Impaling V, Unbreaking III | 30.5 | 28.5 | 36.5 | 2,244 |

The rows with Impaling are for water mobs. The perks never raise that part of the damage.

**Cards that fit:** Magnet, Soulbound.

## Bow and crossbow

- The kill must be made by your arrow. XP goes to the bow that shot it, also when you hold something else by then.
- The **arrow damage** perks multiply each other: 6 damage becomes 6.9, then 7.9, up to 12.1 at level 50. They don't raise the extra damage from Power.
- The **draw speed** perk also makes crossbows load faster, down to 0.25 seconds.

Bows also have six special perks. Crossbows don't.

| Perk | Level 5 | 15 | 25 | 30 | 35 | 45 | 50 |
|---|---|---|---|---|---|---|---|
| Steady Aim | 10% | 20% | 30% | | 40% | 50% | |
| Mobile Archer | | 35% | | 50% | | 65% | |
| Longshot | | | +10% | | +20% | +30% | |
| Hunter's Mark | | | | | 3 s | 5 s | 8 s |
| Quick Nock | | | | | | Yes | |
| Ricochet | | | | | | | Yes |

- **Steady Aim:** fully drawn arrows spread that much less.
- **Mobile Archer:** the share of your walking speed you keep while drawing (normally 20%). You still can't sprint.
- **Longshot:** extra damage for fully drawn arrows. It starts at 15 blocks, grows evenly and is full from 40 blocks on. It never raises the damage from Power.
- **Hunter's Mark:** a fully drawn hit outlines a hostile mob, also behind blocks. Only you see it.
- **Quick Nock:** killing a hostile mob with an arrow makes your next draw 25% shorter, for 5 seconds and one shot, down to 0.25 seconds.
- **Ricochet:** a fully drawn hit on a hostile mob has a 25% chance to bounce to another one within 6 blocks, and then to one more, for 50% and 25% of the arrow's base damage. Each bounce that hits costs 1 durability. It skips players, pets, Endermen and calm neutral mobs.

**With enchantments**

| Bow | Draw time | Arrow damage | Shots until broken |
|---|---|---|---|
| Level 0 | 1 s | 6 | 380 |
| Level 50 | 0.5 s | 12.1 | 860 |
| Level 0, Power V, Unbreaking III | 1 s | 15 | 1,540 |
| Level 50, Power V, Unbreaking III | 0.5 s | 21.1 | 3,460 |

| Crossbow | Load time | Arrow damage | Shots until broken |
|---|---|---|---|
| Level 0 | 1.25 s | 9 | 460 |
| Level 50 | 0.6 s | 18.1 | 1,050 |
| Level 0, Quick Charge III, Unbreaking III | 0.5 s | 9 | 1,860 |
| Level 50, Quick Charge III, Unbreaking III | 0.25 s | 18.1 | 4,180 |

**Cards that fit:** Void Filter, Magnet, Sniper (crossbow), Soulbound.

## Shield

**XP:** 1 per point of damage blocked, at least 1 per block, and 3% of the XP orbs of mobs you kill while you hold it.

| Level | Perk | What it does |
|---|---|---|
| 10 | Quick Guard | Blocks the moment you raise it, without the 0.25 second delay |
| 20 | Unshaken | An axe disables it for 2.5 seconds instead of 5 |
| 30 | Thorns | Blocked attacks deal 25% of the blocked damage back to the attacker |
| 40 | Shield Bash | Attack while you block: knocks mobs in front of you back about 5 blocks, every 5 seconds |
| 50 | Deflection | Blocked shots fly back at the shooter |

- **Shield Bash** reaches 3.5 blocks and does no damage. It never pushes players or tamed animals.
- **Deflection** works on arrows, blaze and ghast fireballs, wither skulls, shulker bullets, wind charges and the tridents of Drowned. It doesn't work on tridents thrown by players, potions and fireworks. Blazes are immune to their own fireballs.
- In first person, a shield in your offhand is held lower while you don't block, so you see more.

**With enchantments**

| Shield | Durability lasts like | Thorns from a blocked 10 damage hit |
|---|---|---|
| Level 0 | 340 | 0 |
| Level 50 | 760 | 2.5 damage |
| Level 0, Unbreaking III | 1,340 | 0 |
| Level 50, Unbreaking III | 3,020 | 2.5 damage |

**Cards that fit:** Soulbound.

## Armor

Each piece you wear earns its own XP:

- **Damage you take:** 20% of it. Damage your armor stops counts too, damage a shield blocks doesn't. One hit counts for at most 40 damage.
- **Mobs you kill with any weapon:** 10% of their max health, plus 10% of their XP orbs.

**Every level** a piece gains repairs 10% of its durability.

### Helmet

| Level | Perk | What it does |
|---|---|---|
| 5 | Quick Learner | +10% experience from orbs. The extra part does not go to Mending |
| 15 | Longer Breath | Your breath lasts twice as long underwater: 30 seconds instead of 15 |
| 30 | Night Vision | Switch it with **B**. Dark places look as if a torch is burning 7 blocks away. That is dimmer than the potion, and it never flickers |
| 40 | Danger Sense | While you sneak, hostile mobs within 12 blocks get a red outline, even through walls |
| 50 | Clear Sight | Immune to Blindness and Darkness |

**Cards that fit:** Crash Guard or Advanced Crash Guard, Ocean Card, Diver's Lens, Soulbound.

### Chestplate

| Level | Perk | What it does |
|---|---|---|
| 5 | Environmental Protection | Cactus, berry bushes and freezing do 50% less damage |
| 15 | Environmental Protection | Those and magma blocks do nothing, fire and lava 50% less, and you burn half as long |
| 20 | Purity | Poison and Wither last half as long |
| 30 | Guardian | A barrier absorbs 3 hearts. It is full again after 15 seconds without damage |
| 40 | Shockwave | When an attack breaks the Guardian barrier, hostile mobs within 4 blocks are knocked back. Falling or fire doesn't start it |
| 50 | Last Stand | Under 25% health you take 40% less damage for 10 seconds, every 120 seconds |

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/guardian_shield.png" alt="The Guardian shield above the experience level" width="232">

**The Guardian shield** above your XP level shows the barrier: gold is full, silver is partly used, dim is almost gone, dark is recharging.

**Cards that fit:** Elytra Flight and Creative Flight (diamond and netherite), Soulbound.

### Leggings

| Level | Perk | What it does |
|---|---|---|
| 5 | Quick Climb | Climb ladders and vines 50% faster |
| 15 | Light Sprint | Sprinting and sprint-jumping cost 50% less hunger |
| 30 | Swift Stride | +10% movement speed |
| 40 | Quick Recovery | Slowness and Weakness last half as long |
| 50 | Unhindered | Cobwebs, soul sand, honey, berry bushes and powder snow slow you 50% less |

**Cards that fit:** Soulbound.

### Boots

| Level | Perk | What it does |
|---|---|---|
| 5, 15, 25, 35, 45 | Soft Landing | 5% less fall damage each time |
| 15, 30, 45 | Lightfoot | +15% jump height each time |
| 25, 35, 45 | Steady Footing | 10% less knockback each time |
| 35 | Air Step | A second jump in the air, for 1 durability |
| 50 | Windrunner | **Left Alt** in the air: a 4-block dash, for 2 durability, every 5 seconds |

- **Air Step** counts your fall from the second jump, so a well-timed one saves you from a long fall.
- **Air Step and an elytra:** the first press of the jump key in the air is Air Step, the next one opens the elytra. With Air Step off, the first press opens it.
- **Windrunner while gliding** gives a short boost in the direction you look, like a firework rocket.

**Cards that fit:** Step Assist, Soulbound.

### Extra hearts

These are switched off by default. With `armorHealthEnabled` set to `true`, each piece gives +1 heart at level 30, +1 at 40 and +0.5 at 50.

### Armor with enchantments

For a full netherite set, when a mob hits you for 20 damage (10 hearts):

| Armor set | Damage you take | Chestplate lasts like |
|---|---|---|
| Level 0 | 7.2 | 590 |
| Level 50 | 4 | 1,330 |
| Level 0, Protection IV, Unbreaking III | 2.6 | 850 |
| Level 50, Protection IV, Unbreaking III | 1.4 | 1,900 |

Armor can take off at most 80% of a hit. Unbreaking III helps armor less than tools: it lasts about 1.4 times as long.

For a fall of 23 blocks (20 damage), with only netherite boots on:

| Boots | Damage you take | Boots last like |
|---|---|---|
| Level 0 | 20, you die | 480 |
| Level 50 | 15 | 1,080 |
| Level 0, Feather Falling IV, Unbreaking III | 10.4 | 690 |
| Level 50, Feather Falling IV, Unbreaking III | 7.8 | 1,550 |

## Other gear

Every other tool, weapon and armor piece with durability goes from level 0 to 50: gear from **other mods**, and wood, gold, chainmail, maces, turtle helmets and elytra. There are no special perks and nothing to upgrade to.

- **Bonuses at level 50:** +125% durability, and on armor +25% armor and +10% toughness.
- **XP for tools and weapons** depends on what you do, not on the kind of tool, so hammers and tools that are several tools in one work too. Natural ores, stone, logs, shovel blocks, ripe crops and mobs you kill by hitting them give the same XP as for the pickaxe, axe, shovel, hoe and sword.
- **XP for armor**, and the repair on every level, work like all [armor](#armor).
- **Broken** at 2 uses left like everything else. An elytra stops at 1, like in Minecraft.
- **Not included:** bows, shields, fishing rods and brushes from other mods, and items without durability.

**Leaving gear out:** set `otherGearBlacklist` in the config to a mod ID (`somemod`) for a whole mod, or an item ID (`somemod:big_hammer`) for one item. That is useful for mods whose tools have their own levels. `minecraft` leaves out wood, gold and the rest. `otherGearEnabled` turns all of it off.

Example: `/seasonedgear config set otherGearBlacklist somemod,othermod:big_hammer`

## Training Dummy

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/training_dummy_statistics.png" alt="The Statistics tab of a Training Dummy" width="400"> <img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/training_dummy_target.png" alt="The Target tab with armor, protection, mob type and health" width="400">

A target that shows how much damage you do, with Minecraft's real damage rules. It never dies.

- **Place it** like an armor stand. **Right-click** opens its window, and **sneak + right-click** with an empty hand picks it up with its settings.
- **Numbers** beside it show the damage after armor. Left: white for normal hits, gold for critical hits, blue for what an energy shield on custom armor took. Right: purple for the part a special perk added. The label above it shows your DPS of the last 5 seconds. Everyone sees only their own. Dummies that stand close together show smaller texts, with the damage numbers in front of them.
- **Statistics:** a session ends after 5 seconds without a hit, and the next hit starts a new one. The table shows this session next to the one before it, with green arrows for better and red ones for worse. Above each column is a picture of the weapon you hit it with last; hover over it to see its level and enchantments. Reset Statistics forgets both. Fire, poison and Wither count as damage, but not as hits.
- **Unlimited Health** never goes down. **Simulated Health** (10 to 1000) does: at zero the dummy falls over, stands up again after 3 seconds, and you see the time and hits it took. Perks that need low health or a kill only work with this one.

| Setting | What you can choose |
|---|---|
| Preset | Standard (the normal dummy, no armor), or a real zombie in a full set, undead and with 20 health: Iron (17 armor), Diamond (22 armor, 8 toughness), Netherite (22, 12), Seasoned (27, 13.2: netherite at level 50). The 2 armor of the zombie itself is included |
| Custom armor | Copies of armor from your inventory or that you wear, also from other mods, with their level, enchantments and data. You keep the real pieces and nobody can take the copies. The dummy becomes a player with your skin that wears them, or stays the player you chose. A button puts them on a zombie instead (with its own 2 armor, undead). Armor, Toughness and Protection are locked and show what the pieces give. The copies don't wear, and each session starts with fresh ones. On a player, energy shields that a mod builds into players (such as Draconic Next's) take the hits first, recharge and break. Other effects made only for players may not work |
| Mob | Any hostile mob or animal, also from other mods, from a list with a search box. Sets its real armor, health and mob type |
| Player | Type a name below the list of mobs: the dummy gets that player's skin, 20 health and no armor. The presets then dress the player instead of a zombie, without the 2 extra armor (15, 20, 20 and 25) |
| Armor, Toughness | 0 to 30, 0 to 20 |
| Protection | 0 to 20, all four pieces together |
| Resistance | None to IV |
| Mob Type | Normal, Undead (Smite), Arthropod (Bane of Arthropods), Aquatic (Impaling) |
| Look like the mob | On by default: the dummy has the shape and size of the mob you chose. With an armor preset it looks like a zombie in the full set. If a block or another dummy is in the way, it keeps its own look and works as always |
| Show cape | Off by default. In the list of mobs, below the name of the player: when on, the player on the dummy shows their cape, if they have one |
| Decoration | Off by default. When on, the dummy can't be hit, arrows fly through it and it shows no texts. You can still open its window and pick it up |
| Size | Only for a decoration: 20% to 200%, with the real size in the middle of the slider. A bigger size needs more space. As a target, a dummy always has the real size |
| Pose | Only for a decoration that is a player: 29 poses, such as Sitting, Waving and Sleeping. Holding, Sword Up, Guard, Archer and Battle can hold a copy of any item from your inventory |
| Custom pose | The first one in the list of poses: sliders for the head, body, arms, legs and the whole body, which can also move up to 1 block to every side, with elbows and knees that bend, a copy of any item in each hand, and a Reset button. You walk around the dummy while its page is open |
| Tooltip | A dummy that you picked up or set up before shows its mob or player, armor, health, Decoration and pose, with a small picture that turns |
| Pose on paper | Saves a pose with its items on a paper (uses 1). Its tooltip shows you in that pose, with the items. Right-click another player decoration with it to copy the pose; the paper isn't used up |
| Knockback | Off by default. When on, the dummy goes back to its place 5 seconds after the last hit |
| Combat perks | On by default |
| Durability | Off by default: your weapons don't wear. Arrows are always used up |
| Full redstone signal at | 5 to 200 damage, 30 by default: a hit this hard gives a signal of 15, see below |
| Who can change it | Only the player who placed it (default), or everyone. The same goes for picking it up |

**Redstone:** every hit gives a signal for 1 second, and a harder hit gives a stronger one (1 to 15, by the damage after armor). A comparator reads it from the solid block below the dummy or the one below that, so it can be hidden under the floor. Nothing but comparators notices it. If you hit again within the second, the signal stays on and changes to the strength of the new hit. Fire, poison, Wither and a dummy in Decoration mode give no signal, and a block that a comparator reads anyway, such as a barrel, keeps its own.

**Mobs** with special rules keep them:

- **Wither:** heals 1 health per second, and below half health arrows and thrown tridents do nothing.
- **Ender Dragon:** full damage only on the head and neck. The body, wings and tail take about a quarter, like on the real one. If the dummy keeps its own look, its head counts as the dragon's head. No critical hits with melee weapons.
- **Enderman, Breeze:** arrows and thrown tridents don't hurt them. **Witch:** magic does only 15%.
- **Other mods:** their mobs have the right armor, health and mob type, but not the special rules their mod made for them.
- **Animals:** perks that only work on hostile mobs (Battle Frenzy, Finishing Blow, Quick Nock, Hunter's Mark, Ricochet) don't work on them. Horses, donkeys, mules and llamas have 30 health (real ones 15 to 30). Villagers and golems are not in the list.
- The numbers are for a mob without gear. Slimes, magma cubes and sulfur cubes are the biggest that spawn.
- **Players:** perks that only work on hostile mobs don't work on them either. The skin is looked up on Mojang's servers by the game itself. Without internet, or for a name that doesn't exist, it is one of the default skins.
- **Leaving mobs out:** set `trainingDummyMobBlacklist` in the config to a mob ID (`somemod:big_boss`) for one mob, or a mod ID (`somemod`) for a whole mod. `minecraft:player` turns players off. The Giant and the Creaking are on it by default. Dummies that already are such a mob become a normal target with the same armor and health.
- **Shape:** the Ender Dragon has its real size and needs 13 x 13 blocks, 7 high, starting 1 block above the ground. Flying mobs, such as the Phantom, Bat and Ender Dragon, float 1 block above the ground. The Ghast needs about 5 x 5 blocks, 9 high.

Example: `/seasonedgear config set trainingDummyMobBlacklist minecraft:giant,minecraft:creaking,somemod`

**No free rewards:** no XP for you or your gear, no loot, no Lifesteal, no advancements, no Damage Dealt statistic. Bonuses from defeating it, such as Battle Frenzy, end as soon as you hit anything else.

# Upgrade cards

A card gives an item a new ability. In a smithing table, put the **Upgrade Smithing Template** in the first slot, the item in the middle and the card in the last slot. The item keeps its level, perks and enchantments. An item can hold several different cards, but only one of each.

The optional [recipe viewer](#recipe-viewer) shows which gear each card and Toolkit unlock fits, rather than grouping unrelated inputs together.

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/smithing_upgrade.png" alt="Putting an upgrade card on a pickaxe in the smithing table" width="364">

### The template

The first template can't be crafted. Look in the chests of a village blacksmith that nobody has opened yet:

| Chest | Chance |
|---|---|
| Weaponsmith | Always 1 |
| Toolsmith, armorer | 50% |

After that, copy it: 1 template and copper worth 40 ingots give 2 templates (see [Recipes](#recipes)). A [Gearsmith](#gearsmith-villager) sells them for 16 copper ingots each.

### All cards

| Card | Fits on | What it does | How to get it |
|---|---|---|---|
| [3x3 Mining](#3x3-mining) | Any pickaxe, shovel, hoe or shears | Mines a flat 3x3 facing you. Hoes also till 3x3 | Craft, Gearsmith |
| [5x5 Mining](#5x5-mining) | Diamond and netherite pickaxes, shovels and hoes, and shears from level 20 | Mines a 5x5. Hoes also till 5x5 | Craft |
| [Torch](#torch) | Any pickaxe | Right-click a block to place a torch | Craft, Gearsmith |
| [Auto Smelt](#auto-smelt) | Any pickaxe or shovel* | Smelts what you mine | Bastion chests, 10% each |
| [Void Filter](#void-filter) | Any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or fishing rod* | Destroys the drops you select | Stronghold and End City chests, 10% each |
| [Magnet](#magnet) | Any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or trident | Drops and XP come to you | Craft, Gearsmith |
| [Elytra Flight](#elytra-flight) | Diamond and netherite chestplates | Glide like an elytra | Craft |
| [Creative Flight](#creative-flight) | Chestplates that already have Elytra Flight | Fly like in creative mode | Craft |
| [Crash Guard](#crash-guard) | Any helmet* | 30% less damage when you crash while gliding | Craft |
| [Advanced Crash Guard](#crash-guard) | Any helmet* | 60% less damage when you crash while gliding | End City chests, 10% each |
| [Ocean Card](#ocean-card) | Any helmet* | 100% longer breath, normal mining speed underwater and 20% faster swimming | Craft |
| [Diver's Lens](#divers-lens) | Any helmet* | Removes the fog underwater | Craft |
| [Step Assist](#step-assist) | Any boots* | Walk up full blocks without jumping | Craft, Gearsmith |
| [Sniper](#sniper) | Any crossbow* | Arrows fly straight to the crosshair, and you can zoom in | Craft, or Ancient City chests, 5% each |
| [Soulbound](#soulbound) | Any gear, and items for Curios slots | Stays in its slot when you die | Craft, or Ancient City chests, 5% each |

\* Also from other mods.

Auto Smelt and Void Filter are also a rare find with a level 40 [fishing rod](#fishing-rod). Some cards can already be [on gear you find](#cards-on-found-gear).

## Each card

### 3x3 Mining

- **Which blocks:** only blocks the tool can mine that are at most twice as hard as the first one. It leaves suspicious sand and gravel, budding amethyst, spawners, rails, and blocks with an inventory alone.
- **Durability:** 1 for each extra block. Unbreaking doesn't reduce that, Stone Saver does.
- **Time:** 15% longer for each extra block, so a full 3x3 takes 2.2 times as long as one block (`areaMiningExtraTimePerBlock`).
- **Cracks:** on a pickaxe, every block that will break shows the breaking cracks while you mine. Other players only see them on the block you hit.
- Vein Miner and Hedge Trimmer take over while they work.

Press **Z** to switch it on or off.

### 5x5 Mining

It replaces the 3x3 card, and follows the same rules. A full 5x5 costs 24 extra durability and takes 4.6 times as long as one block.

- **On walls** it reaches 3 blocks above and 1 below the block you hit, so the floor of your tunnel stays flat. **On floors and ceilings** it is centered.
- An outline shows what will break.
- **Choose 1x1, 3x3 or 5x5** with **Z**, or in Tool Settings.

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/area_mining_window.png" alt="The window where you choose 1x1, 3x3 or 5x5" width="364">

### Torch

Each torch costs the pickaxe 2 durability. It uses no torches from your inventory.

- Chests, doors and other blocks you can use open first. Sneak to put a torch on them.
- A shield, bucket, bow or food you can eat in your offhand also goes first. Sneak to place a torch anyway.
- A block in your offhand is placed instead of the torch, also when you sneak.

### Auto Smelt

- It smelts after Fortune: 3 raw iron becomes 3 iron ingots. It needs no fuel.
- You get the furnace's experience for natural ores and shovel blocks.
- It also works on the extra blocks from Vein Miner, 3x3 Mining, 5x5 Mining and Column Clearer.
- **Stone and deepslate** drop as themselves, like with Silk Touch. That costs 1 extra durability for every 5 blocks, and Unbreaking and Stone Saver don't reduce it (`autoSmeltBlocksPerDurability`). Sand that becomes glass costs the same.
- It does nothing while Silk Touch is active.

### Void Filter

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/void_filter.png" alt="The Void Filter window with three filtered items" width="364">

It destroys up to 9 kinds of items when they drop from blocks, crops, animals you shear, mobs or fishing. You still get all the XP. The card starts switched off.

- **Choose items:** press **V**, click **Filter**, then click an item in your inventory and a filter slot. Right-click a slot to clear it.
- With Auto Smelt on, select the smelted item: stone instead of cobblestone.
- Enchanted, renamed and filled items are never destroyed, and neither are items already in your inventory.

The card also unlocks the Trash Can in a [Utility Toolkit](#utility-toolkit).

### Magnet

- **Tools and melee weapons:** drops and experience orbs of blocks you break, mobs you kill and animals you shear fly to you, through walls. Each item is pulled for up to 5 seconds from up to 16 blocks away. Drops of blocks farther away, such as the end of a Vein Miner tunnel, still come to you.
  - With a full inventory they stay at your feet.
  - The pull stops when you put the tool away, switch Magnet off or the tool breaks.
- **Bows, crossbows and thrown tridents:** loot and XP go straight into your inventory, from any distance, even if you switched items before the arrow hit. What doesn't fit drops at your feet.

It leaves items alone that were already on the ground or that players drop.

### Elytra Flight

Jump while falling to glide, like with an elytra. Fireworks work too. It costs the chestplate 1 durability per second while gliding, and stops just before a leveling chestplate breaks.

### Creative Flight

Double-tap jump to start and stop flying. It costs no durability, and there is no fall damage while it is on. [Gear Settings](#tool-settings) switches between elytra and creative mode.

### Crash Guard

Both cards work with an elytra and with Elytra Flight, when you hit a wall or the ground while gliding. They are always active. Other falls do their normal damage. The advanced card replaces the normal one, and the two don't add up.

### Ocean Card

- **Breath:** it doubles what you have, so 15 seconds becomes 30, and 30 seconds with Longer Breath becomes 60. Respiration is doubled too.
- **Mining:** the same as Aqua Affinity. The two don't add up. While you float you still mine slower.
- **Swimming:** works together with Depth Strider and Tidal Thrust.

It is always active.

### Diver's Lens

It works in water only, not in lava. It doesn't make dark water brighter, Night Vision does that. Shader packs that draw their own fog may ignore it. Switch it on or off in [Gear Settings](#tool-settings).

### Step Assist

It costs no durability and no extra hunger. Press **N** to switch it on or off on the boots you wear.

### Sniper

With a loaded crossbow in your main hand:

- **Hold right-click** to zoom, and **left-click** to shoot.
- **Scroll** while zoomed in to change the zoom (1.5x to 10x). The last one is remembered.
- You stay zoomed in until you let go of right-click, and only then can you load again.

Arrows start to fall after about 200 blocks or in water. It doesn't work together with Multishot: on a crossbow with both, choose one in Tool Settings.

### Soulbound

- The card isn't used up when you die. Each item needs its own card.
- It fits on every tool, weapon, shield and armor piece, the Tool Belt, Quiver and Utility Toolkit, the Repair Kit and Advanced Repair Kit, the Picnic Basket, and Curios items from any mod. It doesn't fit on a Crude Repair Kit or Lunch Bag.
- On a Tool Belt, one card keeps the belt and everything in it.
- Curse of Vanishing still destroys the item.

## Card Station

The Cards tab takes cards off again. Put the gear in the left slot and click a card. The panel beside the window tells what the card does and what it costs. Then take the card out of the right slot.

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/card_station_window.png" alt="The original Cards tab layout (before the utility upgrade tabs)" width="540">

*Older screenshot showing the card removal workflow. The current Card Station has Cards and Upgrades tabs above these slots.*

- It costs **5 experience levels** per card (`cardRemovalCost`). You get the card back, and the gear keeps its level, perks, enchantments and other cards.
- The card's settings are lost, such as the items in a Void Filter.
- The 5x5 card comes back as the 5x5 card. The 3x3 card it replaced doesn't come back. Advanced Crash Guard works the same way.
- Creative Flight comes off before Elytra Flight.
- Workstations in a Utility Toolkit and permanent utility upgrades can't be taken out.
- With JEI or EMI, the [Card Removal](#recipe-viewer) category shows recoverable cards, compatible gear, the configured XP cost and both returned items.

### Permanent utility upgrades

The **Upgrades** tab installs a crafted upgrade on a compatible utility. Put the utility in the left slot, the upgrade in the middle and an Upgrade Smithing Template in the right slot, then click Install. The upgrade and template are consumed; the utility keeps its contents, name, cards and settings. Each upgrade can be installed once. The Smithing Table continues to install cards as before.

| Utility | Reinforced Storage | Restocking |
|---|---|---|
| Quiver | 10 stacks of arrows and 10 shared crossbow stacks | Yes |
| Rocket Pouch | 12 stacks (768 rockets) | Yes |
| Picnic Basket | 18 food slots (1,152 items at 64 per stack) | Yes |
| Alchemical Vial / Flask | No | Yes |

Reinforced Storage doubles the configured capacity by default. Restocking checks the main inventory every 20 ticks; it consumes real compatible items, not other containers. It does not change manual ammo/flight choices. Settings: on/off, All compatible, Previously stored (default), Selected only, Keep 0–64 of each exact type in inventory, and Reset remembered. Previously stored types remain remembered even when depleted. Existing food restrictions still apply. Alchemical containers remember the last matching potion or oil variant and never mix contents.

Hold an upgraded utility and press the Tool Settings key (V by default), or edit it in the Card Station. The Picnic Basket also has a Restocking page in its side panel. Settings are per item. With JEI or EMI, look up the Card Station or either utility upgrade to see its compatible installation recipes and upgraded item previews. Lowered storage config retains overflow; remove/eat/shoot contents to make room. Restocking pauses in other open container menus.

A villager without a job becomes a [Gearsmith](#gearsmith-villager) at this block.

## Cards on found gear

Gear in chests has a **5% chance** to have one card on it, if there is one that fits (`lootCardChance`). Use it as it is, or take the card off in a Card Station. Gear from fishing never has one.

| Card | Where |
|---|---|
| 3x3 Mining, Torch, Magnet, Step Assist | Any chest |
| Auto Smelt | Bastion Remnant |
| Void Filter | Stronghold, End City |
| Elytra Flight | End City |
| Soulbound | Ancient City. Sniper too, but Minecraft puts no crossbows there |

# Items

All recipes are under [Recipes](#recipes).

## Repair kits

| | Crude Repair Kit | Repair Kit | Advanced Repair Kit |
|---|---|---|---|
| Stores | 2,500 durability | 15,000 durability | 50,000 durability |
| Repairs by hand | Yes | Yes | Yes |
| Repairs by itself | No | Yes | Yes, with your own settings |
| Fits in the Tool Belt | No | Yes | Yes |

**Charging:** put the kit in a crafting grid with materials. If they don't all fit in the kit there is no result, so nothing is lost. Normal and Advanced Repair Kits also have a nine-slot charging window: sneak + right-click in hand, or right-click the kit in the open Tool Belt. The normal kit has no Settings tab; the advanced kit retains both tabs.

| Material | Durability | As a block |
|---|---|---|
| Copper ingot | 5 | 45 |
| Nether quartz | 10 | 40 |
| Iron ingot | 15 | 135 |
| Amethyst shard | 20 | 80 |
| Gold ingot | 30 | 270 |
| Emerald | 50 | 450 |
| Diamond | 200 | 1,800 |
| Netherite ingot | 1,000 | 9,000 |
| Nether Star | 5,000 | No vanilla block |

**Existing worlds:** saved synced config values are preserved. To use the new default capacities, an operator can run:

```
/seasonedgear config reset crudeRepairKitCapacity
/seasonedgear config reset repairKitCapacity
/seasonedgear config reset advancedRepairKitCapacity
/seasonedgear config reset repairKitMaterials
```

Resetting the material list replaces any customized entries. If you have custom materials, use the commands below to add new entries without replacing the list. Quartz and amethyst blocks count as four pieces; other listed storage blocks count as nine.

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

**Repairing by hand:** in your inventory, right-click the kit onto a damaged item, or the item onto the kit. 1 stored durability repairs exactly 1 durability.

**Repairing by itself:** every 30 seconds, a Repair Kit repairs what is at 10% durability or less. Broken items always go first.

| Where the kit is | What it repairs |
|---|---|
| Loose in your inventory | Worn armor, and the tools in your Tool Belt |
| In the Tool Belt | Also held items, and items in Curios slots |

### Advanced Repair Kit

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/advanced_repair_kit_settings.png" alt="The Repair Settings tab of the Advanced Repair Kit" width="364"> <img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/advanced_repair_kit_charging.png" alt="The Charging tab of the Advanced Repair Kit" width="364">

Open its window by right-clicking it in the open Tool Belt, or with sneak + right-click.

- **What it repairs:** armor, held items and Tool Belt each have their own threshold, place in the order and switch. In the belt it repairs every 10 seconds. Loose it does only armor and the belt's tools, every 30 seconds.
- **Full Repair** repairs to 100%. **Maintenance** repairs to 25 percentage points above the threshold. **Emergency Repair** repairs only broken items, to 25%.
- **Emergency reserve:** up to 5,000 durability that automatic repairs keep for broken items.
- **Charging tab:** 9 slots and a Charge button. It uses only whole items that fit, and gives the rest back.
- **Counter:** right of the hotbar you see what is left while the kit is in the belt.
- **Messages:** warnings when it is below 10%, reaches its reserve or is empty. A message for every repaired item is off by default. Each kit has its own choice: Warnings only, All or Off.

**Kits from older versions:** each repair point becomes 25 stored durability. A kit can be over the new limit this way: you can use all of it, but not charge it until it is below the limit.

## Tool Belt

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/tool_belt_menu.png" alt="The radial menu of the Tool Belt" width="360"> <img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/tool_belt_window.png" alt="The Tool Belt window" width="364">

Holds 9 tools, weapons or other held equipment, also from other mods, and the Utility Toolkit. No armor and no other Tool Belt.

- **Swap a tool:** hold **R**, point at a tool and let go. It swaps with the item in the hotbar slot you are holding. Broken tools are red. **Empty Hand** puts the tool you hold into the belt.
- **Open it** by clicking the middle of that menu, or with sneak + right-click.
- **Where it works:** with Curios it has its own slot and only works there. Without Curios it works anywhere in your inventory.
- A dropped belt with something in it doesn't burn or disappear.

**Three extra slots** keep working from inside the belt:

| Slot | What it does there |
|---|---|
| Repair Kit, normal or advanced | Repairs your gear. Right-click either one to open its window |
| Picnic Basket | Feeds you. Right-click it to open it |
| Totem of Undying | Saves you from any belt you carry, worn or in your inventory. A totem in your hand is used first |

**The sliders button** in the belt's window has switches for what you see next to the hotbar: the Advanced Repair Kit's counter, the basket's next food, the totem icon and the quiver's arrow count. Without a belt the arrow count always shows.

## Utility Toolkit

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/utility_toolkit_window.png" alt="The Utility Toolkit window with its nine workstations" width="328"> <img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/trash_can_window.png" alt="The Trash Can window, which refuses a sword" width="274"> <img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/toolkit_smithing_window.png" alt="The Toolkit's Smithing Table with worn armor on the left and stored templates on the right" width="294">

Opens 9 workstations without placing them: Crafting Table (always there), Stonecutter, Loom, Cartography Table, Smithing Table, Grindstone, Anvil, Ender Chest and Trash Can.

- **Right-click** opens the selected one, and **sneak + right-click** lets you choose. Scrolling over it in the inventory selects the next one.
- **Unlock one** in a smithing table: Upgrade Smithing Template + Toolkit + the workstation block. The Trash Can takes a Void Filter Card instead.
- **The Smithing Table** has slots for the armor you wear and your offhand, and a storage for smithing templates: one slot for each kind, up to one stack, with the two upgrade templates always at the top. A click on a stored template uses 1, right-click takes the stack, and shift + click stores one from your inventory. They are saved in the Toolkit and are lost if it burns or despawns.
- **The Anvil** has the same slots for your armor and offhand. It wears down like a real one (12% chance per use). When it breaks, install a new one. Only an undamaged anvil can be installed.
- **The Trash Can** has 27 slots. You can take items out again until you close it. Then everything still in it is **deleted for good**, also when you die or leave the server.
- **Protect gear**, a button in the Trash Can, keeps out tools, weapons, armor and accessories. It is on at first and saved on the Toolkit. With it off, any item except the open Toolkit can go in.

## Quiver

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/quiver_menu.png" alt="The quiver's radial menu before the flight-rocket separation" width="360"> <img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/quiver_tooltip.png" alt="The quiver's tooltip" width="394">

A bundle for arrows and crossbow ammunition. It holds 5 stacks of ordinary arrows (320) and 5 shared stacks of crossbow ammunition (damaging firework rockets and specialized bolts). Flight rockets go in the Rocket Pouch.

- Bows and crossbows shoot from it, anywhere in your inventory. With Curios it also has its own slot.
- **Choose an arrow:** hold **Shift** with a bow or crossbow in your main hand. The menu opens when there are at least two kinds.
- **Arrows and dropped bolt items you walk over** go into the quiver first. Rockets you pick up go to your inventory.
- **A counter** left of the hotbar shows how many arrows are in it.

**Which one is shot:** eligible ammunition in your other hand, the bolt you chose (active Sniper), the rocket you chose (crossbow), the arrow you chose, the first ordinary arrows in the quiver, then loose arrows.

**Firework rockets** are only in the menu with a crossbow, and only a crossbow shoots them. It never shoots them until you choose them. Choose an arrow to go back, or the same rocket again if there are no arrows. The numbers under each rocket are its flight (white arrow) and its stars (yellow star).

## Specialized crossbow bolts

Specialized bolts require an active Sniper Card and a scoped shot with a main-hand crossbow. Hold Shift to choose one in the Quiver, right-click to load, release and hold right-click to scope, then left-click to fire. Selecting the chosen bolt again returns to ordinary ammunition. Bolts have a separate remembered selection, share the Quiver's crossbow ammunition capacity with damaging rockets, and are never automatically spent when ordinary ammunition runs out. They are always consumed in Survival.

| Bolt | Effect | Recipe |
|---|---|---|
| Sniper Bolt | No damage falloff over distance | Netherite Scrap, iron ingot, feather (4) |
| Armor-Piercing Bolt | Ignores 50% of armor damage reduction by default | Sniper Bolt + iron nugget |
| Incendiary Bolt | Ignites target for 8 seconds by default | Sniper Bolt + blaze powder |
| Explosive Bolt | Strength 1.5 blast on impact by default; no block damage or fire | Sniper Bolt + gunpowder |
| High-Explosive Bolt | Strength 2.5 blast, no block damage or fire | Explosive Bolt + TNT |
| Fragmentation Bolt | 4 health points of splash damage within 3 blocks | Sniper Bolt + iron bars |
| Hollow-Point Bolt | 50% extra damage against targets with zero armor | Sniper Bolt + copper ingot |
| Cryogenic Bolt | Slowness III for 5 seconds and frozen ticks on freeze-capable targets | Sniper Bolt + packed ice |
| Shock Bolt | Slowness VII and blocked ordinary melee damage for 2 seconds | Sniper Bolt + redstone |

All nine keep launch-speed damage without changing trajectory; none can be recovered. Special effects are configurable. The crossbow capacity retains its existing quiverFireworkStacks config key. Existing ammunition is never deleted if its section is over capacity. Fire a loaded bolt before switching to Multishot.

## Weapon Oils

Brew Weapon Oils in a normal Brewing Stand. A Water Bottle and a Slimeball make Base Weapon Oil (up to three bottles per reagent). Brew one more time with the ingredient below. No Netherite is needed for oils.

| Oil | Brewing ingredient | Default effect |
|---|---|---|
| Venom | Spider Eye | Poison III for 5 seconds |
| Frostbite | Packed Ice | Slowness III for 5 seconds and frozen ticks |
| Paralytic | Pufferfish | Slowness VII and blocked direct melee damage for 2 seconds |
| Hemorrhage | Ghast Tear | 1 health point of base bleed damage per second per stack for 5 seconds, up to 3 stacks |
| Disruption | Fermented Spider Eye | 75% less healing for 8 seconds |
| Weakening | Brown Mushroom | 25% less direct melee and projectile attack damage for 6 seconds |
| Nullification | Echo Shard | Prevents the target inflicting harmful status effects on others for 6 seconds |
| Withering | Wither Rose | Wither II for 5 seconds |
| Brittleness | Amethyst Shard | Next successful melee or projectile hit deals 25% more damage within 8 seconds |

* Right-click a finished oil onto a weapon in the inventory, or the weapon onto the oil. Applying returns an empty bottle in the same slot/cursor. The same oil refills to the configured capacity (8 normal, 16 concentrated by default); a different oil is rejected until the old one is removed.
* **Concentrated oils:** brew any finished oil with a Wind Charge (up to three bottles per reagent). Doubles weapon charges, not the 15% chance, duration or strength. Concentrated oils have Rare (aqua) names, like a Nether Star. Normal and concentrated variants stack separately to 3; already concentrated oil cannot be concentrated again. A normal bottle never reduces existing charges.
* **Cleaning Cloth:** 1 wool (any color) + 1 string makes 4. Use it the same way to remove oil and discard its remaining charges. It does not change any other item data.
* An independent 15% chance per fully charged primary melee hit. Successful activations consume exactly one charge, not misses or failed rolls. Immune targets do not waste a charge when no effect is applied. Weapon data persists, with no expiry.
* Works on swords, axes, spears, tridents in melee, maces, and tagged or attack-damage-bearing modded weapons. Vanilla mining tool tags and ranged weapon items are excluded by default; modded swords and other weapons using normal melee attack paths work without leveling. Add individual item or mod IDs to the synced config lists for compatibility. Custom attack implementations that bypass vanilla player/stab/charge paths may need integration.
* Only the primary hit can activate oil. Sweeps, secondary piercing hits, thrown weapons and Riptide do not activate it. A spear charge can roll on its first damaging target per vanilla charge damage pass. Training Dummies do not consume oil or receive oil effects.
* The weaponOils synced config includes chance, charges, eligibility lists and effect durations/strengths. Bosses in toolleveling:oil_bosses are immune to Paralytic and Nullification, and other timed effects have half duration. Disruption, Weakening, Brittleness and bleed damage also have half strength on bosses. Existing enchantments and weapon perks are unchanged.
* Oils are separate non-drinkable items (no splash or lingering oil), with tinted vanilla potion bottle models. Identical base and finished oils stack up to 3. Applying one returns a glass bottle without consuming the remaining oils. Brew with hoppers in the same way as other Brewing Stand recipes. Store matching finished oils in an [Alchemical Vial or Flask](#alchemical-vial-and-flask) for multiple applications.
* Nullification blocks new harmful effects from the marked attacker or its projectiles when an effect source is available. It does not remove existing effects, block direct damage, or affect environmental/status sources with no attributable attacker.

## Rocket Pouch

A separate bundle for flight rockets. Holds up to **384 rockets (six shared stacks)**, in any mix of Flight Duration 1, 2 and 3. Rockets with stars are rejected. It works from your inventory or its dedicated Curios slot, and cannot be nested in the Tool Belt, Quiver or containers that use Minecraft's nesting restriction.

- **Crafting:** eight flight rockets around an empty bundle. The pouch starts empty.
- **Filling:** left-click rockets onto the pouch, or the pouch onto them; right-click to remove a stack. Hover and scroll to choose a stack.
- **Selection:** hold **Shift** while gliding. Three segments show the combined count for each flight duration. The lowest available flight duration is selected automatically. A manual choice is saved until that duration runs out or the pouch is refilled.
- **Rocket Boost:** press or hold **X** while gliding. It uses the selected duration while available, then switches to the lowest remaining duration. If only one tier is stored, that tier is used automatically.
- The rocket HUD displays the duration, quantity and cooldown. This works with Elytra and the Elytra Flight Card.
- On upgrade, flight rockets already inside carried Quivers are returned to the inventory or dropped nearby if there is no room.

## Lunch Bag and Picnic Basket

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/lunch_box_window.png" alt="The previous Picnic Basket window with its side panel (now also includes Fill to full)" width="582">

| | Lunch Bag | Picnic Basket |
|---|---|---|
| Food slots | 3 | 9 |
| Eats by itself | No | Yes |
| Fits in the Tool Belt | No | Yes |

- **Eat** by holding right-click. It works the same as eating from your hand.
- **Open** it with sneak + right-click. The button in the top right corner opens and closes the side panel, and shows the mode.
- **In the inventory**, right-click food onto it to put it in, and scroll over it to select a food.
- **Automatic eating** starts at 7 shanks or less, which you can change in the window. **Fill to full** (on by default) continues eating until all 10 shanks are full, or no eligible food remains. Turn it off to stop once hunger rises above the threshold. This setting is saved on each basket. Auto-eat works from the Tool Belt. Without Curios it also works loose in your inventory.
- **Middle-click** a food slot in the window to lock it. Locked slots, golden apples and chorus fruit are only eaten by hand, in the Selected mode.

| Mode | What you eat next |
|---|---|
| Selected | Always the food you selected |
| Sequential | The first slot until it is empty, then the next one |
| Hunger | The food that fits your missing hunger best |
| Saturation | The food with the most saturation |
| Variety | A different kind each time |

## Alchemical Vial and Flask

An Alchemical Vial holds 8 drinks or oil applications, and an Alchemical Flask holds 16. Timed potion effects last 50% longer from the Flask by default; oils receive no bonus to chance, duration, strength or weapon charges.

- **Fill:** craft with identical drinkable potions or identical finished weapon oils of the same concentration, one charge per bottle. No mixing or empty bottles returned. Overfilling gives no result.
- **Potions:** drink normally. The container uses its potion's name and color, such as Vial of Regeneration or Flask of Strength.
- **Oils:** right-click the container onto a weapon in your inventory, or the weapon onto the container. Each successful application restores the oil's configured weapon charges (8 normal, 16 concentrated by default) and spends one container charge. Wrong oils, fully charged weapons and invalid items do not spend a charge. An oil-filled container cannot be drunk.
- **Empty:** consuming the last charge restores the empty container; crafting it alone discards its contents.
- **Upgrade:** a Vial retains its potion or oil, remaining charges, concentration, installed Restocking upgrade, name and Soulbound card when crafted into a Flask.

## Mastery Tome

Turns 30 of your own experience levels into 5 item levels, with their perks. From level 40 on it gives 2, because high levels take far more XP.

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/mastery_tome_enchanting.png" alt="A blank Mastery Tome in the enchanting table" width="364">

1. Buy a **Blank Mastery Tome** from a Master [Gearsmith](#gearsmith-villager) for 1 echo shard. It can't be crafted.
2. Enchant it in an enchanting table with 15 bookshelves and 3 lapis. It takes all 30 levels.
3. In a smithing table, put the item in the middle and the **Mastery Tome** in the last slot, with no template.

Wandering traders sell a finished one for 5 bottles o' enchanting and 1 echo shard.

It works on everything that levels up, but never goes past the top level of the item's material. Just below that level, the extra levels are lost, and a red line in the tooltip warns you.

## Ancient Tome

Holds one enchantment at **one level above its normal maximum**, such as Fortune IV or Sharpness VI.

- **Find it** by brushing: every suspicious block has a 3% chance to also hold one, with a brush of any level.
- **Use it** in an anvil for 10 levels. The item doesn't need the enchantment yet, but it has to fit and not conflict with another one.
- The enchantment is random. Curses, enchantments without levels such as Mending, and Depth Strider (III is already Minecraft's maximum) are never in it.

# World

## Gearsmith villager

A villager without a job becomes a **Gearsmith** at a [Card Station](#card-station). You don't find them in villages: only a player can make one.

| Level | You give | You get |
|---|---|---|
| Novice | 16 to 30 copper ingots | Crude Repair Kit, Tool Belt, Utility Toolkit, Quiver **or** Lunch Bag |
| Novice | 4 emeralds | 8 to 16 raw copper |
| | **or** 3 to 7 emeralds | 6 to 12 raw iron |
| Novice | 4 emeralds | Training Dummy |
| Apprentice | 16 copper ingots | Upgrade Smithing Template |
| Apprentice | 4 amethyst shards | 1 emerald |
| | **or** 8 to 28 emeralds | Rabbit's foot |
| | **or** 35 to 64 emeralds | Phantom membrane |
| Journeyman | 20 emeralds + 10 slime balls | Torch **or** Step Assist Card |
| Expert | 20 emeralds + 1 diamond | Magnet **or** 3x3 Mining Card |
| Master | 24 emeralds | Level 15 to 20 diamond gear, or gear without materials such as a bow |
| Master | 25 emeralds + a compass | A map to a Bastion Remnant **or** Ancient City |
| Master | 1 echo shard | Blank Mastery Tome |

- **"Or":** each Gearsmith has one of these trades, picked at random with its price. Don't like what the Novice sells? Break the Card Station before your first trade and place it again.
- **The bastion map** marks a place in the Nether.
- **Prices** of the Novice's item, the Training Dummy, templates, cards, gear and maps are in the config section `gearsmith`. The game saves a villager's trades, so changes only count for trades it gets later.

## Changes to Minecraft

- **Mining:** stone to netherite pickaxes and shovels need at least 0.1 seconds per block. See the speed limits of the [pickaxe](#speed-limit) and [shovel](#shovel).
- **Wandering traders** sell 1 Mastery Tome for 5 bottles o' enchanting and 1 echo shard, on top of their normal trades.
- **The Warden** always drops 1 to 5 echo shards on top of its normal drops.
- **Potions** stack to 3, also splash and lingering ones.
- **Enchanting tables** keep the lapis you leave in them. Everyone who opens that table sees it, and breaking the table drops it.
- **Anvils** can put [Silk Touch and Fortune](#silk-touch-and-fortune-together) on one tool, and Riptide and Loyalty on one [trident](#trident). See also [Combining two items](#combining-two-items).
- **Village blacksmith chests** can hold an [Upgrade Smithing Template](#the-template).

### Leveled gear in chests

Gear in chests, and gear you catch while fishing, already has a random level with its perks and enchantments:

| Material | Level |
|---|---|
| Stone, leather | 0 to 3 |
| Copper | 5 to 10 |
| Everything else | 5 to 20 |

Chests from other mods count too if their loot table is in a `chests` folder. Mob drops and piglin trades have no levels.

### Dig sites

Places with suspicious sand and gravel are more common, in chunks that are not generated yet:

| Place | How common |
|---|---|
| Trail ruins, desert wells | 4 times |
| Desert pyramids, ocean ruins | About 2 times |

## Advancements

The mod has its own tab in the advancements window. It appears with your first advancement, and shows the ones up to two steps ahead of what you have.

| Advancement | How to get it | Kind |
|---|---|---|
| Seasoned Gear | Get the first level on any gear | Normal |
| Moving Up | Upgrade gear to the next material | Normal |
| Old Reliable | Reach level 25 with any gear | Normal |
| Fully Seasoned | Reach level 50 with any gear | Challenge, 100 XP |
| Dressed to Impress | Wear four level 50 armor pieces | Challenge, 250 XP |
| Jack of All Trades | Get a pickaxe, axe, shovel, hoe and sword to level 50 | Challenge, 250 XP |
| Timber! | Fell a tree of 40 logs or more with one chop (Lumberjack) | Normal |
| House Rules | Put an upgrade card on your gear | Normal |
| Never Letting Go | Die and keep an item with the Soulbound Card | Normal |
| Full Hand | Have 5 upgrade cards on one item | Goal |
| Clear Waters | Dive with the Ocean Card and the Diver's Lens | Normal |
| No Elytra Needed | Fly with the Creative Flight Card | Goal |
| Balanced Diet, Sort Of | Let the Picnic Basket feed you | Normal |
| Tool Time | Fill all 9 slots of the Tool Belt | Goal |
| Workshop in a Pocket | Unlock all 9 workstations of the Utility Toolkit | Goal |
| Trade Secrets | Trade with a Gearsmith | Normal |
| Lost Knowledge | Find an Ancient Tome | Goal |
| Stop Hitting Yourself | Hit a Training Dummy that looks like you | Normal |
| One Punch | Deal 100 damage to a Training Dummy in one hit | Challenge, 50 XP |

There are also two hidden ones.

- **Existing worlds:** levels, cards and items you already have count, a few seconds after you join. So does gear you found or bought. Things you *did* before, such as a trade, don't.
- **Chat:** every advancement is announced. Turn that off with `advancementsInChat` in the config, or with Minecraft's own game rule.

# Look it up

## Recipes

Each column is one row of the crafting grid, and "–" is an empty slot. Copper, iron, gold and netherite are ingots.

| Item | Top row | Middle row | Bottom row |
|---|---|---|---|
| 2 Upgrade Smithing Templates | block of copper, copper, block of copper | copper, Upgrade Smithing Template, copper | block of copper, copper, block of copper |
| Card Station | copper, Upgrade Smithing Template, copper | planks, smithing table, planks | planks, planks, planks |
| 3x3 Mining Card | redstone, paper, redstone | paper, diamond, paper | redstone, paper, redstone |
| 5x5 Mining Card | block of redstone, paper, block of redstone | diamond, 3x3 Mining Card, diamond | block of redstone, paper, block of redstone |
| Torch Card | torch, paper, torch | paper, block of coal, paper | torch, paper, torch |
| Magnet Card | gold, redstone, iron | lapis, diamond, lapis | iron, redstone, gold |
| Elytra Flight Card | phantom membrane, paper, phantom membrane | paper, elytra, paper | phantom membrane, paper, phantom membrane |
| Skybound Core | resin brick, nether star, resin brick | dragon's breath, heavy core, dragon's breath | resin brick, nether star, resin brick |
| Creative Flight Card | echo shard, echo shard, echo shard | echo shard, Skybound Core, echo shard | echo shard, echo shard, echo shard |
| Crash Guard Card | slime ball, paper, slime ball | paper, turtle scute, paper | slime ball, paper, slime ball |
| Ocean Card | paper, nautilus shell, paper | nautilus shell, heart of the sea, nautilus shell | paper, nautilus shell, paper |
| Diver's Lens | prismarine crystals, paper, prismarine crystals | paper, glass, paper | prismarine crystals, paper, prismarine crystals |
| Step Assist Card | feather, paper, feather | paper, rabbit's foot, paper | feather, paper, feather |
| Sniper Card | echo shard, spyglass, echo shard | paper, nether star, paper | echo shard, paper, echo shard |
| Soulbound Card | echo shard, paper, echo shard | paper, nether star, paper | echo shard, paper, echo shard |
| Crude Repair Kit | –, leather, – | iron, copper, iron | iron, iron, iron |
| Repair Kit ¹ | diamond, gold, diamond | iron, Crude Repair Kit, iron | diamond, gold, diamond |
| Advanced Repair Kit ¹ | shulker shell, echo shard, shulker shell | netherite, Repair Kit, netherite | shulker shell, echo shard, shulker shell |
| Reinforced Storage Upgrade | iron, shulker shell, iron | shulker shell, diamond, shulker shell | iron, shulker shell, iron |
| Restocking Upgrade | copper, redstone, copper | redstone, hopper, redstone | copper, redstone, copper |
| Tool Belt | leather, iron, leather | leather, chest, leather | leather, iron, leather |
| Utility Toolkit | copper, leather, copper | leather, crafting table, leather | copper, leather, copper |
| Quiver (2 wide) | string, leather | string, leather | string, leather |
| Rocket Pouch | flight rocket, flight rocket, flight rocket | flight rocket, empty bundle, flight rocket | flight rocket, flight rocket, flight rocket |
| Lunch Bag | leather, leather, leather | copper, –, copper | copper, copper, copper |
| Picnic Basket ¹ | iron, iron, iron | iron, Lunch Bag, iron | iron, diamond, iron |
| Alchemical Vial | –, diamond, – | glass, glass bottle, glass | –, glass, – |
| Alchemical Flask ¹ | –, nether star, – | blaze rod, Alchemical Vial, blaze rod | –, blaze rod, – |
| Training Dummy | –, leather, – | hay bale, armor stand, hay bale | |
| Guide book (needs GuideME) | book + copper, in any shape | | |

¹ Keeps what was in the item it is made from: stored durability, food, or potion/oil charges.

Everything except the guide book is also in the **Seasoned Gear** creative tab.

**Not craftable**

| Item | Where to get it |
|---|---|
| Auto Smelt Card, Void Filter Card | [Chests](#all-cards), or a rare find with a level 40 fishing rod |
| Advanced Crash Guard Card | End City chests |
| Blank Mastery Tome | A Master Gearsmith |
| Mastery Tome | Enchant a blank one, or buy one from a wandering trader |
| Ancient Tome | Brushing |

## Keys

| Key | What it does |
|---|---|
| **V** | Opens Tool Settings for the item in your hand. With an empty hand, Gear Settings: for the armor you wear and the shield in your offhand |
| **Ctrl** (hold, over an item) | Shows its perks and cards in the tooltip |
| **Sneak** (hold) | Vein Miner, Hedge Trimmer, Bark Stripper and Mass Shearing |
| **Sneak + scroll** (level 50 pickaxe or shovel) | Next or previous Vein Miner shape |
| **Z** (with the 3x3 or 5x5 Mining card) | Next mining size: 1x1, 3x3, 5x5. On QWERTZ keyboards this is the key marked Y |
| **H** (with a pickaxe) | Prospector: tells which ores are nearby |
| **R** (hold) | Opens the Tool Belt menu |
| **Shift** (hold, with a bow or crossbow) | Opens the quiver menu |
| **Shift** (hold, while gliding) | Opens the Rocket Pouch flight selection menu |
| **X** (while gliding) | Rocket Boost: uses a rocket from the Rocket Pouch |
| **B** | Switches Night Vision on or off on the helmet you wear |
| **N** | Switches Step Assist on or off on the boots you wear |
| **Left Alt** (in the air) | Windrunner |
| **Attack** (while blocking with a level 40 shield) | Shield Bash |
| **Right-click / left-click** (loaded Sniper crossbow) | Zooms in / shoots |
| **Right-click + scroll** (loaded Sniper crossbow) | Changes the zoom |
| **G** (over an item, needs GuideME) | Opens its guide page |

You can change V, Z, H, R, X, B, N, Left Alt and the quiver key in Options > Controls > Key Binds, under "Seasoned Gear". The **Vein Miner** key there starts empty. If you set it, it replaces Sneak for Vein Miner and Hedge Trimmer.

## Tool Settings

Press **V** to open it. It works for every item that has perks, and for other leveling items with an upgrade card that can be switched. The left side shows all perks in the order they unlock, the right side the upgrade cards. Point at a box to read what it does, and click it to switch it. The settings are saved on the item.

- **Green:** on. **Red:** off.
- **Blue:** always on, it has no switch.
- **Gray:** locked (with a padlock), or not in use, such as Swift Return without Loyalty. Pointing at it shows what it needs.

| Item | Perks you can switch | Cards and enchantments you can switch |
|---|---|---|
| Pickaxe | Vein Miner, Prospector, Mineral Recovery, Motherlode | Silk Touch / Fortune, 3x3 or 5x5 Mining, Auto Smelt, Void Filter, Magnet |
| Axe | Bark Stripper, Lumberjack, Reforestation | Void Filter, Magnet |
| Shovel | Column Clearer, Vein Miner | Silk Touch / Fortune, 3x3 or 5x5 Mining, Auto Smelt, Void Filter, Magnet |
| Hoe | Area Harvest, Mass Planting, Cultivator, Bountiful Harvest | 3x3 or 5x5 Mining, Void Filter, Magnet |
| Fishing rod | Deep Angler | Void Filter |
| Shears | Mass Shearing, Hedge Trimmer, Gentle Harvest | 3x3 or 5x5 Mining, Void Filter, Magnet |
| Brush | Archaeologist's Eye | |
| Sword | All five | Void Filter, Magnet |
| Spear | All four | |
| Trident | | Riptide / Loyalty, Magnet |
| Bow | Hunter's Mark, Ricochet | Void Filter, Magnet |
| Crossbow | | Void Filter, Magnet. With both on it: Sniper / Multishot |
| Shield | Shield Bash, Deflection | |
| Helmet | Night Vision, Danger Sense | Diver's Lens |
| Chestplate | Shockwave | Elytra Flight, Creative Flight |
| Leggings | Swift Stride | |
| Boots | Lightfoot, Air Step, Windrunner | Step Assist |

For armor and shields the window is called **Gear Settings**. With an empty hand, the tabs on the left go through the armor you wear and the shield in your offhand. The tabs for empty slots and for gear without perks are faded.

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/armor_settings.png" alt="Gear Settings for boots, with the armor tabs on the left" width="490">

## Tooltips

- **A row of icons** under the name shows the item's numbers with all bonuses added in, such as damage, mining speed, armor, draw time or bite time.
- **Unlocked perks and installed cards** have an icon too. The ones you can switch are colored when on and gray when off.
- **Below that** come the level, the XP and, when the item is ready, how to upgrade it. Gear that hasn't earned any XP yet doesn't show this, so a freshly crafted item looks normal.
- **Durability** is the last line: white, yellow under 25%, red under 10%.

Hold **Ctrl** to read what every perk and card does:

<img src="src/main/resources/assets/toolleveling/guides/toolleveling/guide/images/tooltip_ctrl.png" alt="The tooltip of a level 50 pickaxe while holding Ctrl" width="524">

## Common questions

**Why do I get no XP?** Blocks placed by a player give none, and neither do blocks broken in Creative. Weapons only earn XP from kills. At the top level of its material an item stops until you upgrade it.

**Why did my tool stop working?** It is broken: it has 2 uses left. [Repair it](#broken-items) and everything works again.

**Why does sneak + right-click not upgrade my item?** It must be at the top level of its material, with enough of the [next material](#levels-and-materials) in your offhand.

**Why does Vein Miner do nothing?** Look for the outline. Without one it won't work right now, for example because you have 3 shanks or fewer, or because it is switched off.

**My pickaxe has Efficiency V. Why isn't mining instant?** That is the [speed limit](#speed-limit) of 0.1 seconds per block. The config can only make it slower, not faster (`pickaxeMinDigTicks`).

**Why are the numbers in my game different?** Your server or modpack changed the config. The guide book always shows the defaults.

# Servers and modpacks

## Commands

These need cheats or operator rights. `/seasonedgear` and `/toolleveling` do the same.

| Command | What it does |
|---|---|
| `/seasonedgear xp add <amount>` | Gives XP to the item in your main hand |
| `/seasonedgear level set <level>` | Sets its level, with the matching perks |
| `/seasonedgear config list` | Shows every config value |
| `/seasonedgear config get <name>` | Shows one value, its default and its description |
| `/seasonedgear config set <name> <value>` | Changes it, for example `config set veinMinerSizes 4,8,16,24,32,40,48,56,64` |
| `/seasonedgear config reset <name>` | Puts it back to the default |
| `/seasonedgear repairkit add <item> <value>` | Adds a new charging material with a durability value per item |
| `/seasonedgear repairkit set <item> <value>` | Changes an accepted charging material's value |
| `/seasonedgear repairkit remove <item>` | Disables an accepted charging material |
| `/seasonedgear repairkit list` | Lists all charging materials and their values |
| `/seasonedgear repairkit reset` | Restores the default charging material list |

To get an Ancient Tome: `/give @s toolleveling:ancient_tome[stored_enchantments={"minecraft:fortune":4}]`

## Config

Each world has its own file, created the first time the world loads:

`.minecraft/saves/<world name>/syncedconfig/toolleveling-synced.toml`

- Open it in any text editor. Every value has a description, and NeoForge reloads the file while the world is open.
- The commands above change the same values, and send them to all players right away.
- On a multiplayer server everyone uses the server's numbers.
- What each player chooses for their own screen, such as the last Sniper zoom, is in `config/toolleveling-client.toml`.

| Section | What you can change there |
|---|---|
| `leveling` | XP for the first level, how fast it grows, the top level of each material |
| `otherGear` | Leveling of gear from other mods, wood, gold and so on: on/off, top level, blacklist |
| `perks` | The normal durability and speed bonuses |
| `upgrade` | The material and amount for each upgrade |
| `durability` | When the low durability warning and the broken state start |
| `pickaxe` | Pickaxe XP from ores and stone, the mining speed limit |
| `veinMiner` | Levels, sizes, shapes, speed, block blacklist and hunger |
| `outline` | The brightness of the block outlines |
| `pickaxePerks` | The other five pickaxe perks: levels, chances, Prospector's radius, cooldown and cost |
| `lumberjack`, `barkStripper`, `forestry` | The axe perks |
| `shovel`, `hoe`, `shears`, `brush`, `fishingRod` | XP and perks of those tools |
| `sword` | XP, damage and swing speed of swords, spears and tridents, and Lifesteal |
| `randomCriticals` | The chance of a critical hit without jumping |
| `swordPerks`, `spear`, `trident` | Their special perks |
| `bow`, `shield`, `armor` | XP and perks, and the step height of Step Assist (in `armor`) |
| `repairKit`, `quiver`, `rocketPouch`, `lunchBox`, `toolBelt`, `utilityToolkit`, `potionVial` | The items |
| `utilityUpgrades` | Enable storage/restocking, storage multiplier (2), scan interval (20 ticks), template requirement (true) |
| `weaponOils` | Oil activation chance, charges, concentration multiplier (2), eligibility, strength and duration |
| `enchantingTable`, `masteryTome`, `ancientTome`, `wanderingTrader` | Lapis storage, the tomes and the trader's price for one |
| `leveledLoot` | Random levels on gear from chests and fishing: on/off, lowest and highest level, highest level of stone and leather. Also the chance of an upgrade card on gear in chests |
| `cardStation` | What it costs to take a card off |
| `upgradeTemplate` | The chance of a template in village blacksmith chests |
| `gearsmith` | The Gearsmith's prices, and the level of its gear |
| `advancements` | Whether completed goals and challenges are announced in chat |
| `trainingDummy` | How long a defeated dummy lies on the ground, when a session ends, the mob blacklist, and whether the dummy of the mod's author talks (`trainingDummyAuthorLines`) |
| `specialPerks` | On/off switches for special perks and cards, card values, and specialized Sniper bolt effects |

### Switching things off

**Too strong for a modpack?** Set a switch in `specialPerks` to `false`. Items keep what they unlocked, so turning it back on restores it.

<details>
<summary><b>All switches for perks and cards</b></summary>

| For | Switches |
|---|---|
| Pickaxe | `stoneSaverEnabled`, `prospectorEnabled`, `veinMinerEnabled`, `mineralRecoveryEnabled`, `deepMinerEnabled`, `motherlodeEnabled` |
| Axe | `timberSaverEnabled`, `barkStripperEnabled`, `seedCollectorEnabled`, `lumberjackEnabled`, `reforestationEnabled`, `timberMasterEnabled` |
| Shovel | `columnClearerEnabled`, `shovelVeinMinerEnabled` |
| Hoe | `hoeHarvestEnabled`, `seedSaverEnabled`, `massPlantingEnabled`, `greenThumbEnabled`, `soilKeeperEnabled`, `cultivatorEnabled`, `bountifulHarvestEnabled` |
| Fishing rod | `quickCastEnabled`, `bountifulCatchEnabled`, `lureMasterEnabled`, `deepAnglerEnabled`, `treasureSenseEnabled` |
| Shears | `massShearingEnabled`, `hedgeTrimmerEnabled`, `gentleHarvestEnabled`, `masterShearerEnabled` |
| Brush | `carefulExcavationEnabled`, `archaeologistsEyeEnabled`, `hiddenRelicsEnabled`, `artifactHunterEnabled`, `ancientDiscoveryEnabled` |
| Sword | `wideSweepEnabled`, `executionerEnabled`, `battleFrenzyEnabled`, `finishingBlowEnabled`, `lifestealEnabled` |
| Spear | `extendedReachEnabled`, `impaleEnabled`, `armorPiercerEnabled`, `relentlessChargeEnabled` |
| Trident | `tidalThrustEnabled`, `stormChannelEnabled`, `swiftReturnEnabled`, `aquaAffinityEnabled`, `riptideMasteryEnabled` |
| Bow | `steadyAimEnabled`, `mobileArcherEnabled`, `longshotEnabled`, `huntersMarkEnabled`, `quickNockEnabled`, `ricochetEnabled` |
| Shield | `quickGuardEnabled`, `unshakenEnabled`, `shieldThornsEnabled`, `shieldBashEnabled`, `deflectionEnabled` |
| Helmet | `quickLearnerEnabled`, `nightVisionEnabled`, `dangerSenseEnabled`, `helmetImmunityEnabled` |
| Chestplate | `environmentalProtectionEnabled`, `purityEnabled`, `guardianEnabled`, `shockwaveEnabled`, `lastStandEnabled` |
| Leggings | `quickClimbEnabled`, `quickRecoveryEnabled` |
| Boots | `softLandingEnabled`, `lightfootEnabled`, `steadyFootingEnabled`, `airStepEnabled`, `windrunnerEnabled` |
| Armor | `armorHealthEnabled` (extra hearts, off by default) |
| Cards | `areaMiningEnabled`, `areaMining5x5Enabled`, `torchEnabled`, `autoSmeltEnabled`, `voidFilterEnabled`, `magnetEnabled`, `flightEnabled`, `creativeFlightEnabled`, `crashGuardEnabled`, `oceanCardEnabled`, `diversLensEnabled`, `stepAssistEnabled`, `sniperEnabled`, `soulboundEnabled` |

</details>

- **Items** have their switches in their own section: `masteryTomeEnabled`, `ancientTomeEnabled`, `utilityToolkitEnabled` and one per workstation, such as `toolkitAnvilEnabled` or `toolkitTrashCanEnabled`, and `lunchBoxAutoEatEnabled`.
- **Shipwreck Treasure** has no switch: set `fishingShipwreckChance` to 0.
- **Normal perks** get weaker when you lower `durabilityBonus`, `speedBonus`, `damageBonus`, `swingSpeedBonus`, `armorPointsBonus`, `armorToughnessBonus`, `drawSpeedBonus`, `bowDamageBonus`, `biteSpeedBonus` or `fishingLuckBonus`. 0 turns that bonus off.

## Data packs

These are normal data files, so a data pack can replace them or add to them. Paths start at `data/toolleveling/`.

| File | What it decides |
|---|---|
| `recipe/*.json` | The crafting recipes |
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
| `lucky` | A [random critical hit](#combat). Without this group it is like any other hit |
| `defeated` | While it lies on the ground (Simulated Health) |
| `self` | The first line when Steve hits it. Without this group Steve gets the same lines as everyone |

- **Only `player` is needed.** Without `hit`, `weak`, `strong` or `defeated`, the dummy says nothing at that moment.
- **`player`** is a name or an account ID with dashes. A name is easier, an ID still works after the player changes their name.
- **Length:** up to 200 characters for a line. Short ones look best.
- **When:** at most one line every 10 seconds, and only the player who hits the dummy sees it.
- **`/reload`** loads your changes, for everyone on the server. Players don't have to install anything. If a file has a mistake, the server log says which one.
- With two files for the same player, only the first one by name counts.
- Lines for dhtdesign, who made this mod, are built in, and a data pack can't change them. `trainingDummyAuthorLines` turns them off.

## Optional mods

### Curios

With [Curios](https://www.curseforge.com/minecraft/mc-mods/curios) 17.0.2 or newer:

- the Quiver, Rocket Pouch and Tool Belt each get their own slot,
- a Repair Kit in the Tool Belt also repairs items in Curios slots,
- the Soulbound Card also fits on items for Curios slots from other mods, such as rings and backpacks.

### GuideME

With [GuideME](https://www.curseforge.com/minecraft/mc-mods/guideme) 26.3.7-alpha or newer, the mod has an in-game guide book with a page for every item.

- Craft it from a **book + copper ingot**, or use `/give @s guideme:guide[guideme:guide_id="toolleveling:guide"]`.
- Hover over a leveling item and press **G** to open its page.

### Recipe viewer

[JEI](https://www.curseforge.com/minecraft/mc-mods/jei) or [EMI - Port Forward](https://www.curseforge.com/minecraft/mc-mods/pf-emi) is recommended for looking up recipes and item uses. Both are optional: Seasoned Gear does not require either of them on the client or server.

In addition to ordinary crafting and brewing recipes, the viewers show:

| Category | What you can look up |
|---|---|
| Utility Upgrades (Card Station) | Each compatible utility, the upgrade item, the Upgrade Smithing Template and the actual upgraded item. Install these in the Upgrades tab. |
| Card Removal (Card Station) | One example per recoverable card, cycling through compatible gear with the installed card. Shows the configured XP cost (5 levels by default), the returned gear and recovered card. Use the Cards tab. |
| Upgrade Smithing (Smithing Table) | Separate recipes for every upgrade card or Toolkit unlock, showing only compatible base gear and its matching upgraded result. |

Look up usages on a Card Station, Smithing Table, Upgrade Smithing Template, card or utility upgrade to find the relevant previews. Upgrade Smithing replaces the old universal smithing preview in the recipe viewers only. The real Smithing Table recipe and Card Station behavior are unchanged. Permanent utility upgrades and installed Toolkit workstations are not removable.

# For developers

## Building the mod

1. Open the project in IntelliJ with **Java 25**. It uses ModDevGradle and is compiled against NeoForge 26.3.0.119.
2. Run the Gradle task `runClient` to start Minecraft with the mod.
3. Test in a **Survival** world with cheats on. Blocks broken in Creative don't drop, so they give no XP.
4. Run the Gradle task `build` to make the mod. The file is `build/libs/seasonedgear-neoforge-26.3-<version>.jar`. The version is `mod_version` in `gradle.properties`.

For testing:

- `/seasonedgear level set 36` gives the item in your hand a level right away.
- `/give @s minecraft:copper_pickaxe[damage=180]` gives a pickaxe that is almost broken.
- With `firstLevelXp` and `xpGrowth` both at 1.0, levels come very quickly.
- The config of a test world is in `run/saves/<world name>/syncedconfig/`.

### Libraries

Curios, GuideME, JEI and EMI are optional integrations. JEI and EMI are compile-only dependencies for their recipe viewer plugins; the development game also includes EMI for testing. Building Wands and Cloth Config are test-game dependencies. None of these external mods are bundled in the Seasoned Gear jar.

| Library in `build.gradle` | Version |
|---|---|
| `top.theillusivec4.curios:curios-neoforge` | 17.0.2+26.3 |
| `org.appliedenergistics:guideme` | 26.3.7-alpha |
| `maven.modrinth:jei` | 31.25.0.136 (Modrinth version ID `h0ChCCm1`, compile only) |
| `maven.modrinth:pf-emi` | 2.0.2+26.3+neoforge |
| `maven.modrinth:building-wands` | 3.3.4_release_neoforge_26.3 |
| `maven.modrinth:cloth-config` | 26.3.159+neoforge |

Remove a `runtimeOnly` line to test without that mod. Keep the recipe viewers' `compileOnly` dependencies so their plugin classes can compile. To test JEI instead of EMI, use a matching JEI development runtime. Curios and GuideME are listed as optional in `src/main/templates/META-INF/neoforge.mods.toml`. JEI and EMI discover their own plugin entry points when installed; common mod code does not depend on these entry points at runtime.

## Code layout

The Java code is in `src/main/java/com/dhtdesign/toolleveling/`, one folder per subject.

- In `tools/`, `armor/`, `client/`, `network/` and `upgrade/`, files that several items share are directly in the folder. Files for one item or card are in a subfolder with its name.
- The same item has the same subfolder name everywhere: `tools/pick/`, `client/pick/` and `network/pick/` all belong to the pickaxe.
- Classes with `@EventBusSubscriber` are found automatically. Items, item data, recipe types and the config are registered in `ToolLeveling.java`.

**Where to add things**

| To add | Change |
|---|---|
| A config value | `config/ToolConfig.java`, and its name in `lang/en_us.json` (`toolleveling.configuration.<name>`) |
| An item | `registry/ModItems.java`, `registry/ModCreativeTabs.java`, its name in `lang/en_us.json`, and the three files under [Resource files](#resource-files) |
| An upgrade card | The same as an item, plus a line in `upgrade/UpgradeCards.java`, `upgrade/CardTooltip.java` and `upgrade/AnvilCombine.java`, and in `loot/LootCards.java` if found gear can have it |
| A switch in Tool Settings | `client/ToolSettingsScreen.java` and `network/ToolSettingPayload.java` |
| A command | `command/ModCommands.java`, for every name in `ModCommands.NAMES` |
| A guide page | A `.md` file in the `guide/` folder. Update the pages when you change a default number |
| A permanent utility upgrade | `utilityupgrade/UtilityUpgrades.java`, the item and recipe registrations, the Card Station and the shared `compat/recipeviewer/CardStationRecipes.java` previews |
| Recipe viewer compatibility | Shared display data in `compat/recipeviewer/`, with separate JEI and EMI plugin classes. Keep viewer APIs out of common gameplay code. |

If you remove or rename a recipe type, delete its old `.json` recipe too. A leftover one stops worlds from loading.

### Java files

Click a folder to see what each file does.

| File | What it does |
|---|---|
| `ToolLeveling.java` | The main class: registers everything |
| `ToolLevelingClient.java` | The client side of the main class: the in-game config screen |

<details>
<summary><code>config/</code> (2 files)</summary>

| File | What it does |
|---|---|
| `ToolConfig.java` | Every changeable value, with descriptions (becomes the config file) |
| `ClientConfig.java` | What is remembered on your own computer: the last Sniper zoom, whether the side panels of the Lunch Bag and Tool Belt windows are open, and whether the belt's food, its totem and the quiver's arrows are shown next to the hotbar, and which numbers of a Training Dummy you see (`config/toolleveling-client.toml`) |

</details>

<details>
<summary><code>mixin/</code> (19 files)</summary>

| File | What it does |
|---|---|
| `AbstractArrowMixin.java` | Retains launch-speed damage for authorized specialized Sniper bolts |
| `ProjectileWeaponItemMixin.java` | Ensures a special bolt is a single consumed shot without changing ordinary ammunition |
| `OilPlayerAttackMixin.java` | Hooks standard player melee attacks for weapon oils |
| `OilPiercingWeaponMixin.java` | Hooks piercing weapon attacks for primary-hit oil effects |
| `OilKineticWeaponMixin.java` | Hooks charging weapon attacks for oil effects |
| `HumanoidModelMixin.java` | Applies player-decoration poses to Training Dummy models |
| `ItemInHandLayerMixin.java` | Adjusts held-item rendering for Training Dummy poses |
| `ServerLevelAccessor.java` | Gives dragon-shaped Training Dummies access to the dimension's dragon-part lookup |
| `ItemStackMixin.java` | Other gear stops wearing at its broken point, and weapons don't wear on a Training Dummy |
| `EntityTypePredicateMixin.java` | Enchantments such as Smite see the mob that a Training Dummy stands in for |
| `ComparatorBlockMixin.java` | Lets comparators read the signal of a Training Dummy |
| `LivingEntityMixin.java` | Lets a Totem of Undying in the Tool Belt save the player |
| `VillagerMixin.java` | Gives a Gearsmith its trades when it reaches a level |
| `PlayerHurtEntityTriggerMixin.java` | Hits on a Training Dummy don't count for advancements |
| `PlayerMixin.java` | Hits on a Training Dummy don't count in the Damage Dealt statistic |
| `RepairItemRecipeMixin.java` | Two items combined in a crafting grid get the normal durability, without durability perks |
| `ServerPlayerMixin.java` | Lets the hidden player of a Training Dummy recharge its shield |
| `ModelPartMixin.java` | Lets arms and legs of a player decoration bend |
| `ContainerScreenAccessor.java` | Lets the Lunch Bag, Tool Belt and Toolkit Smithing Table windows get wider with their side panel |

These are the only changes inside Minecraft's own code. They are listed in `toolleveling.mixins.json`.

</details>

<details>
<summary><code>registry/</code> (8 files)</summary>

| File | What it does |
|---|---|
| `ModComponents.java` | Registers the item data stored on each item. Keep the old entries nothing uses any more, such as `step_progress` and `guardian`: older items need them to load |
| `ModCreativeTabs.java` | The "Seasoned Gear" creative tab |
| `ModBlocks.java` | Registers the Card Station block |
| `ModItems.java` | Registers all the mod's items and recipe types |
| `ModAttachments.java` | Registers the per-chunk lists of player-placed logs, shovel blocks, ores, stone, vines and cobwebs, the stone each player mined since the last XP from it, the pull of the Magnet card on items, and the lapis stored in enchanting tables |
| `ModMenus.java` | Registers the windows with item slots |
| `ModEntities.java` | Registers the Training Dummy: one entity type for each mob type |
| `ModVillagers.java` | Registers the Gearsmith: its job block and profession |

</details>

<details>
<summary><code>tools/</code> (58 files)</summary>

| File | What it does |
|---|---|
| `ToolProgress.java` | The XP, level and perk data on each tool |
| `MobPush.java` | Knocks mobs back without damage, for Shield Bash and Shockwave |
| `ToolProgression.java` | All shared rules and numbers: tiers, levels, perks, upgrades, durability, tooltip |
| `ToolEvents.java` | Game events: XP, upgrade click, broken state, speed perk |
| `RandomCriticals.java` | The 3% chance of a critical hit without jumping, for swords, axes, spears and tridents |
| `SmithingFix.java` | Smithing diamond to netherite keeps level and perks; fixes the durability |
| `PlacedBlocks.java` | The list of player-placed blocks that `PlacedLogs`, `PlacedSoil`, `PlacedOres`, `StoneMining` and `PlacedVines` share |
| `PlacedBlockEvents.java` | Keeps that list right when a piston moves placed blocks or a new tree grows |
| `othergear/OtherGear.java` | Gear from other mods, wood, gold and so on: which items level, the blacklist, and the broken point |
| `othergear/OtherGearEvents.java` | Its XP from blocks, and what a broken one can't do |
| `axe/Lumberjack.java` | Axe Lumberjack (tree felling and leaf clearing) |
| `axe/BarkStripper.java` | Axe Bark Stripper: which logs, stripping, durability |
| `axe/AxePerk.java` | The four forestry perks: unlock levels, switches, texts |
| `axe/Forestry.java` | What Timber Saver, Seed Collector and Timber Master do |
| `axe/Reforestation.java` | Reforestation: keeping saplings back and replanting |
| `axe/PlacedLogs.java` | Remembers which logs players placed |
| `bow/BowEvents.java` | Bow/crossbow XP, faster drawing, low durability warning, broken state |
| `bow/BowPerk.java` | The six bow perks: unlock levels, switches, texts |
| `bow/BowPerkEvents.java` | What Steady Aim, Longshot, Hunter's Mark, Quick Nock and Ricochet do |
| `bow/RicochetArrow.java` | The arrow that bounces to the next mob |
| `brush/BrushEvents.java` | Brush XP, faster brushing, extra items (Hidden Relics, Ancient Discovery), broken state |
| `brush/BrushPerk.java` | The five brush perks: unlock levels, switches, texts |
| `brush/ArtifactHunterLoot.java` | Artifact Hunter: rarer finds in suspicious blocks |
| `fishingrod/FishingEvents.java` | Fishing rod XP, luck, extra items (Bountiful Catch, special loot), faster retrieval, broken state |
| `fishingrod/FishingPerk.java` | The six fishing rod perks: unlock levels, switches, texts |
| `fishingrod/FishingBobber.java` | The bobber: faster bites, Quick Cast, Deep Angler's depth |
| `fishingrod/LureMasterLoot.java` | Lure Master: the bigger treasure chance |
| `fishingrod/SpecialFishingLoot.java` | Loads the Treasure Sense loot sources |
| `hoe/HoeEvents.java` | Hoe right-click harvest, replanting, Seed Saver, Green Thumb and Bountiful Harvest |
| `hoe/HoePerk.java` | The five newer hoe perks: unlock levels, switches, texts |
| `hoe/FieldWork.java` | What Mass Planting, Cultivator and Soil Keeper do |
| `pick/PickaxePerk.java` | The five newer pickaxe perks: unlock levels, switches, texts |
| `pick/MiningPerks.java` | What Stone Saver, Mineral Recovery, Deep Miner and Motherlode do |
| `pick/Prospector.java` | Prospector: the scan, its cooldown and message |
| `pick/VeinMiner.java` | Pickaxe and shovel Vein Miner: when it works, and the mining itself |
| `pick/VeinPlan.java` | Which blocks Vein Miner will mine, for the mining and the outline |
| `pick/VeinShape.java` | The Vein Miner shapes: Shapeless and the tunnels |
| `pick/PlacedOres.java` | Remembers which ores players placed |
| `pick/StoneMining.java` | Pickaxe XP for natural stone: counts the blocks and remembers which stone players placed, or lava and water made |
| `potion/StackablePotions.java` | Potions stack to 3 (the number is at the top of the file) |
| `shears/ShearsEvents.java` | Shearing sheep and beehives: XP, Mass Shearing, Gentle Harvest, Master Shearer, broken state |
| `shears/ShearsPerk.java` | The four shears perks: unlock levels, switches, texts |
| `shears/HedgeTrimmer.java` | Shears Hedge Trimmer: which blocks, cutting |
| `shears/PlacedVines.java` | Remembers which vines and cobwebs players placed |
| `shield/ShieldEvents.java` | Shield XP, broken state and warnings, and Quick Guard, Unshaken and Thorns |
| `shield/ShieldPerk.java` | The five shield perks: unlock levels, switches, texts |
| `shield/ShieldBash.java` | Shield Bash: which mobs, the push and the cooldown |
| `shield/Deflection.java` | Deflection: sends blocked shots back |
| `shovel/ColumnClearer.java` | Shovel Column Clearer |
| `shovel/PlacedSoil.java` | Remembers which dirt, sand, gravel ... players placed |
| `spear/SpearPerk.java` | The four spear perks: unlock levels, switches, texts |
| `spear/SpearEvents.java` | What the spear perks do: reach, Impale, Armor Piercer, Relentless Charge |
| `sword/SwordEvents.java` | Sword and spear XP, damage and swing speed bonuses, broken spears |
| `sword/SwordPerk.java` | The sword perks: unlock levels, switches, texts |
| `sword/SwordPerkEvents.java` | What the sword perks do: Wide Sweep, Executioner, Battle Frenzy, Finishing Blow |
| `trident/TridentPerk.java` | The five trident perks: unlock levels, texts (always active, no switches) |
| `trident/TridentEvents.java` | Trident XP, damage and broken state, and what the perks do |
| `trident/ThrownTridentPerks.java` | What the perks give one thrown trident |

</details>

<details>
<summary><code>armor/</code> (12 files)</summary>

| File | What it does |
|---|---|
| `ArmorPiece.java` | What all armor pieces share, and the hooks for piece-only perks |
| `ArmorEvents.java` | Armor XP, armor bonus, broken state and warnings |
| `ShorterEffects.java` | Purity and Quick Recovery: bad effects that end sooner |
| `boots/Boots.java` | The boots: connects their perks to the shared armor code |
| `boots/BootsPerk.java` | The five boots perks: levels, switches and texts |
| `boots/BootsMoves.java` | The server's part of Air Step and Windrunner: durability, sound, wind, and checking the one jump and the cooldown again |
| `chestplate/Chestplate.java` | The chestplate: connects its perks to the shared armor code |
| `chestplate/ChestplatePerk.java` | The five chestplate perks: levels, switches and texts |
| `chestplate/ChestplateEvents.java` | What the chestplate perks do |
| `chestplate/ChestplateTimers.java` | The Guardian and Last Stand clocks saved on the player |
| `helmet/Helmet.java` | The helmet and its perks, Night Vision too |
| `leggings/Leggings.java` | The leggings and their perks |

</details>

<details>
<summary><code>upgrade/</code> (29 files)</summary>

| File | What it does |
|---|---|
| `UpgradeSmithingRecipe.java` | The universal smithing recipe for upgrade cards |
| `UpgradeCards.java` | The list of cards and which items they fit. Add a line here for a new card |
| `CardTooltip.java` | The Ctrl text that explains each installed card. Add a line here for a new card too |
| `CraftingLoss.java` | Works out which levels, XP and cards a recipe would use up |
| `AnvilCombine.java` | Two of the same item in an anvil: keeps the higher level and the cards of both |
| `EnchantSwitch.java` | Silk Touch / Fortune on pickaxes and shovels, and Riptide / Loyalty on tridents: anvil step and the switch |
| `areamining/AreaMiner.java` | The 3x3 and 5x5 mining: which blocks break, durability, slowdown, choosing the pattern |
| `areamining/AreaMiningMode.java` | The patterns 1x1, 3x3 and 5x5: size, height, durability, and which one a tool uses |
| `areamining/AreaTiller.java` | The 3x3 and 5x5 cards on a hoe: tills the same square |
| `autosmelt/AutoSmelt.java` | Auto Smelt card: smelts the drops, furnace XP, toggle |
| `autosmelt/AutoSmeltLoot.java` | Puts the Auto Smelt card in bastion chests |
| `crashguard/CrashGuard.java` | Both Crash Guard cards: less damage from crashing while gliding |
| `crashguard/CrashGuardLoot.java` | Puts the Advanced Crash Guard card in End City chests |
| `diverslens/DiversLens.java` | Diver's Lens: which items it fits and the on/off switch |
| `flight/FlightEvents.java` | Elytra Flight: the on/off switch, stops gliding when broken or turned off |
| `magnet/Magnet.java` | Magnet card: which drops are pulled, instant collection for ranged kills, toggle |
| `magnet/MagnetPull.java` | The pull on one item or experience orb: how it flies, and when it stops |
| `ocean/OceanCard.java` | Ocean Card: breath, underwater mining and swimming speed |
| `sniper/Sniper.java` | Sniper card: straight arrows, the Sniper / Multishot switch, which items it fits |
| `sniper/SniperLoot.java` | Puts the Sniper card in Ancient City chests |
| `sniper/SpecialBoltItem.java` | Specialized bolt item types, kept separate from ordinary arrows |
| `sniper/SpecialBolts.java` | Server-side authorization of scoped Sniper shots, projectile data and specialized bolt effects |
| `soulbound/Soulbound.java` | Soulbound card: keeps items on death, which items it fits, tooltip |
| `soulbound/SoulboundLoot.java` | Puts the Soulbound card in Ancient City chests |
| `stepassist/StepAssist.java` | Step Assist card: step height and the on/off switch |
| `torch/TorchPlacer.java` | Torch card: places the torch, durability cost |
| `voidfilter/VoidFilter.java` | Void Filter card: destroys selected drops, toggle |
| `voidfilter/VoidFilterData.java` | What the card saves on the tool: on/off and the selected items |
| `voidfilter/VoidFilterLoot.java` | Puts the Void Filter card in stronghold and End City chests |

</details>

<details>
<summary><code>client/</code> (76 files)</summary>

| File | What it does |
|---|---|
| `WindowParts.java` | Drawing parts that several windows share: a window of any size, boxes, bars and sliders |
| `IronSwitch.java` | The on/off switch in the Tool Belt, Picnic Basket and Advanced Repair Kit windows |
| `ToolSettingsScreen.java` | The Tool Settings screen |
| `StatsTooltip.java` | The row of icons in every tooltip, including perks and cards |
| `CraftingWarning.java` | The red "You will lose" line on the result of a recipe |
| `RepairKitBar.java` | The green bar in the tooltip of the repair kits |
| `ClientEvents.java` | Tooltips, and the keys for Tool Settings, Vein Miner, Step Assist, Night Vision, Windrunner, Prospector and the mining size |
| `HotbarCounter.java` | Draws the counters next to the hotbar: arrows and food on the left, the Advanced Repair Kit and the totem on the right |
| `BlockOutline.java` | The block outline that the ore, log, leaf and brush outlines share |
| `areamining/AreaMiningScreen.java` | Area Mining Settings: choose 1x1, 3x3 or 5x5 |
| `areamining/AreaMiningOutline.java` | Shows the blocks 5x5 Mining will break |
| `areamining/AreaMiningCracks.java` | Pickaxes: breaking cracks on every block 3x3 or 5x5 Mining will break |
| `author/AuthorCape.java` | The cape of the mod's author |
| `author/AuthorLines.java` | What a Training Dummy that looks like the author says |
| `axe/BarkStripperOutline.java` | Shows the logs Bark Stripper will strip, with the same outline |
| `boots/BootsMovement.java` | Air Step and Windrunner themselves: the keys, the second jump and the dash |
| `brush/ArchaeologistsEye.java` | The outline around nearby suspicious blocks |
| `bow/HunterMarkOutline.java` | Draws the outline of Hunter's Mark |
| `bow/MobileArcher.java` | Mobile Archer: faster walking while drawing |
| `chestplate/GuardianHud.java` | Draws the Guardian shield above the XP level |
| `helmet/DangerSense.java` | Draws the outline of Danger Sense |
| `helmet/DiversLensClient.java` | Removes the water's fog for the Diver's Lens |
| `helmet/NightVisionClient.java` | Draws the helmet's Night Vision |
| `leggings/QuickClimb.java` | Quick Climb: the faster climbing |
| `lunchbox/LunchBoxScreen.java` | The window of an open bag or basket, with its side panel |
| `lunchbox/LunchBoxClient.java` | Scrolling over the bag or basket, and its tooltip |
| `lunchbox/LunchBoxHud.java` | The food counter left of the hotbar |
| `pick/VeinOutline.java` | Draws the outline around the blocks Vein Miner will mine |
| `pick/VeinShapeHud.java` | Changing the Vein Miner shape with the mouse wheel, and the panel that shows it |
| `quiver/QuiverHud.java` | The arrow counter left of the hotbar |
| `rocketpouch/RocketHud.java` | The rockets left, above the hotbar while you glide |
| `rocketpouch/RocketPouchClient.java` | Rocket Boost key and pouch tooltip |
| `rocketpouch/RocketPouchRadialScreen.java` | Flight duration selection menu |
| `repair/RepairKitScreen.java` | The window of the normal or Advanced Repair Kit |
| `repair/RepairKitHud.java` | The durability counter right of the hotbar |
| `quiver/QuiverClient.java` | The shared Shift key, scrolling through the quiver's arrows, and its tooltip lines |
| `quiver/QuiverRadialScreen.java` | The quiver's radial menu |
| `shears/HedgeTrimmerOutline.java` | Shows the blocks Hedge Trimmer will cut, with the same outline |
| `shield/ShieldBashClient.java` | Notices the attack button while you block |
| `shield/ShieldPosition.java` | Holds the offhand shield lower while you don't block |
| `cardstation/CardStationScreen.java` | The Card Station Cards and Upgrades tabs, card selection, installation and restocking settings |
| `utilityupgrade/RestockSettingsScreen.java` | The portable restocking settings panel opened with the Tool Settings key |
| `sniper/SniperZoom.java` | Sniper card: the mouse buttons, zoom, round view, slower mouse and sounds |
| `tome/AncientTomeClient.java` | The Ancient Tome's tooltip |
| `tome/MasteryTomeClient.java` | The tomes' tooltips, in the enchanting and smithing table too |
| `toolbelt/ToolBeltClient.java` | The R key and the belt's tooltip |
| `toolbelt/ToolBeltRadialScreen.java` | The radial menu |
| `toolbelt/BeltTotemHud.java` | The totem icon right of the hotbar |
| `toolbelt/ToolBeltScreen.java` | The window of an open belt, with the Hotbar Info side panel |
| `toolkit/UtilityToolkitClient.java` | Scrolling over the Toolkit, and its tooltip |
| `toolkit/UtilityToolkitScreen.java` | The selection window |
| `toolkit/TrashCanScreen.java` | The window of the Trash Can |
| `toolkit/ToolkitSmithingScreen.java` | The window of the Smithing Table, with stored templates on the right |
| `toolkit/ToolkitAnvilScreen.java` | The window of the Anvil |
| `toolkit/WornPanel.java` | The panel with worn armor and the offhand, left of the Smithing Table and Anvil |
| `trainingdummy/DummyClient.java` | Remembers the hits you see: the floating numbers and the DPS label |
| `trainingdummy/DummySpeech.java` | Chooses what a talking dummy says, and when |
| `trainingdummy/DummyArmorPage.java` | The page for custom armor: the four pieces and your inventory |
| `trainingdummy/DummyPosePage.java` | The page with the poses, and the inventory to choose an item for a hand |
| `trainingdummy/DummyCustomPage.java` | The page with the sliders for a custom pose |
| `trainingdummy/DummyWalk.java` | Walking and looking around while that page is open |
| `trainingdummy/DummyPaperPage.java` | The page that saves a pose on paper |
| `trainingdummy/DummyPoseModel.java` | Puts the player's model in its pose |
| `trainingdummy/DummyTooltip.java` | The tooltip of a dummy you set up before, with a picture that turns |
| `trainingdummy/DummyBend.java`, `trainingdummy/BendablePart.java` | Draw arms and legs with an elbow or a knee |
| `trainingdummy/DummyMobScreen.java` | The list of mobs with its search box, and the field for a player's name |
| `trainingdummy/DummyLook.java` | Draws the dummy as the mob or player you chose |
| `trainingdummy/DummyPlayer.java` | The player it draws, with the skin that belongs to the name |
| `trainingdummy/DummyPreview.java` | The picture of the dummy in its window |
| `trainingdummy/Steel.java` | The light gray window of the dummy, and the steel buttons, boxes and grooves. Also used by the radial menus, the eating modes and the Hotbar Info rows |
| `trainingdummy/TrainingDummyModel.java` | The model, and how it wobbles and falls over |
| `trainingdummy/TrainingDummyRenderer.java` | Draws the dummy with its numbers |
| `trainingdummy/TrainingDummyRenderState.java` | What the renderer needs to know each frame |
| `trainingdummy/TrainingDummyScreen.java` | The window with the three tabs |
| `voidfilter/VoidFilterScreen.java` | The screen where you choose the items |

</details>

<details>
<summary><code>network/</code> (27 files)</summary>

| File | What it does |
|---|---|
| `ToolSettingPayload.java` | Tells the server you clicked a switch in Tool Settings |
| `boots/BootsMovePayload.java` | Tells the server you used Air Step or Windrunner |
| `helmet/ToggleNightVisionPayload.java` | Tells the server you pressed the Night Vision key |
| `lunchbox/LunchBoxPayload.java` | Tells the server which setting you changed |
| `pick/ProspectPayload.java` | Tells the server you pressed the Prospecting key |
| `pick/VeinKeyPayload.java` | Tells the server when you hold or release the Vein Miner key |
| `quiver/QuiverPayload.java` | Tells the server which arrow or rocket you picked in the quiver's radial menu |
| `rocketpouch/RocketBoostPayload.java` | Tells the server you pressed the Rocket Boost key |
| `rocketpouch/RocketPouchSelectPayload.java` | Selects a flight duration on carried pouches |
| `sniper/SniperShotPayload.java` | Tells the server that you left-clicked to shoot, and where you look |
| `bow/HunterMarkPayload.java` | Tells the archer which mob to outline (Hunter's Mark) |
| `shield/ShieldBashPayload.java` | Tells the server you used Shield Bash |
| `spear/ChargeRestartPayload.java` | Tells players nearby that Relentless Charge restarted a charge |
| `stepassist/ToggleStepAssistPayload.java` | Tells the server you pressed the Step Assist key |
| `sword/SwordRechargePayload.java` | Tells a player that Finishing Blow recharged their sword |
| `repair/RepairKitPayload.java` | Tells the server what you pressed in the window of the normal or Advanced Repair Kit |
| `toolbelt/ToolBeltPayload.java` | Tells the server what you picked in the radial menu, that you open the basket or either Repair Kit in the belt, or that you switch the kit's counter |
| `toolkit/UtilityToolkitPayload.java` | Tells the server which workstation you selected |
| `trainingdummy/DummyArmorPayload.java` | Tells the server which armor to copy onto the dummy, or to take off |
| `trainingdummy/DummyHitPayload.java` | Tells you what your hit did, with your statistics |
| `trainingdummy/DummyLinesPayload.java` | Sends the lines from data packs to a player who joins |
| `trainingdummy/DummyStatePayload.java` | Sends the dummy's settings to its window |
| `trainingdummy/DummyChangePayload.java` | Tells the server what you changed in the window, or that you reset the statistics |
| `trainingdummy/DummyPosePayload.java` | Tells the server which pose you chose, and which item goes in which hand |
| `trainingdummy/DummyPaperPayload.java` | Tells the server to save the pose on a paper |
| `voidfilter/VoidFilterPayload.java` | Tells the server which item you clicked |
| `utilityupgrade/RestockSettingsPayload.java` | Sends changes from the held utility restocking settings panel to the server |

</details>

<details>
<summary><code>repair/</code> (8 files)</summary>

| File | What it does |
|---|---|
| `RepairKitItem.java` | All three repair kits: stored durability, bar, tooltip and right-click repair in the inventory |
| `RepairKitChargeRecipe.java` | Crafting-grid recipe that charges the kit |
| `RepairKitMaterials.java` | Shared charging values, automatic storage blocks and material list updates |
| `RepairKitUpgradeRecipe.java` | Recipes of the Repair Kit and the Advanced Repair Kit, keep what the kit before it had |
| `RepairKitSettings.java` | What the player set up on an Advanced Repair Kit: categories, mode, reserve, counter |
| `RepairKitMenu.java` | The slots and buttons of the normal or Advanced Repair Kit's window, on the server |
| `CarriedKit.java` | A kit the player carries: loose, or inside a Tool Belt |
| `RepairKitEvents.java` | Auto-repair: a loose kit repairs worn armor, a kit in the Tool Belt also held items and Curios items, the advanced kit with its own settings |

</details>

<details>
<summary><code>toolbelt/</code> (6 files)</summary>

| File | What it does |
|---|---|
| `ToolBeltItem.java` | The Tool Belt: what fits, putting tools and accessories in |
| `ToolBeltData.java` | What a belt saves: its tools, the Repair Kit, the Picnic Basket and the totem |
| `BeltTotem.java` | Lets a Totem of Undying in the belt save the player |
| `ToolBelts.java` | Finding the active belt and switching tools |
| `ToolBeltEvents.java` | A dropped belt with something in it never disappears |
| `ToolBeltMenu.java` | The slots of an open belt |

</details>

<details>
<summary><code>toolkit/</code> (8 files)</summary>

| File | What it does |
|---|---|
| `UtilityToolkitItem.java` | The Utility Toolkit: right-click, selecting, name |
| `ToolkitData.java` | What a Toolkit saves: workstations, the selected one, the Anvil's condition, the smithing templates |
| `Workstation.java` | The list of workstations, with what unlocks them and their config switch |
| `ToolkitMenus.java` | Opens the workstations, checks that you still have the Toolkit |
| `TrashCanMenu.java` | The slots of the Trash Can, and deleting what is left when it closes |
| `ToolkitSmithingMenu.java` | The slots of the Smithing Table, with the storage for templates |
| `ToolkitAnvilMenu.java` | The slots of the Anvil, and wearing it down |
| `WornSlots.java` | The slots for worn armor and the offhand that the Smithing Table and Anvil share |

</details>

<details>
<summary><code>quiver/</code> (2 files)</summary>

| File | What it does |
|---|---|
| `QuiverItem.java` | The quiver: a bundle that takes arrows, specialized bolts and damaging firework rockets |
| `QuiverEvents.java` | Bows shoot from the quiver, crossbows also its chosen rockets, picked-up arrows go into it |


</details>

<details>
<summary><code>rocketpouch/</code> (5 files)</summary>

| File | Purpose |
| --- | --- |
| `RocketPouchItem.java` | Stores flight rockets and its selected duration |
| `RocketPouches.java` | Finds carried pouches, groups counts and chooses the active duration |
| `RocketBoost.java` | Uses the selected flight rockets while gliding |
| `RocketPouchRecipe.java` | Crafts a pouch from an empty bundle and eight flight rockets |
| `RocketFlightSelection.java` | Shared rule for manual flight selection and automatic lowest-duration fallback |

</details>


<details>
<summary><code>lunchbox/</code> (7 files)</summary>

| File | What it does |
|---|---|
| `LunchBoxItem.java` | Lunch Bag and Picnic Basket: putting food in, eating, settings, bar |
| `LunchBoxData.java` | What a bag or basket saves: food, locks, mode and settings |
| `FoodRules.java` | Which food fits, and which food is eaten next |
| `LunchBoxMenu.java` | The slots of an open bag or basket |
| `CarriedBox.java` | A bag or basket you carry: a normal item, or in the Tool Belt |
| `LunchBoxEvents.java` | Automatic eating |
| `LunchBoxUpgradeRecipe.java` | Crafting the Picnic Basket keeps the food and settings |

</details>

<details>
<summary><code>potion/</code> (3 files)</summary>

| File | What it does |
|---|---|
| `PotionFlaskItem.java` | Alchemical Vial and Flask: potion/oil charges, drinking, application, name, bar, tooltip |
| `ElixirUpgradeRecipe.java` | Crafting a Flask from a Vial, keeping its potion or oil and charges |
| `PotionChargeRecipe.java` | Crafting-grid recipe that charges them with potions |

</details>

<details>
<summary><code>tome/</code> (2 files)</summary>

| File | What it does |
|---|---|
| `MasteryTomeRecipe.java` | The smithing recipe: item + Mastery Tome = 5 levels more (2 from level 40 on) |
| `AncientTome.java` | Ancient Tomes: making them, using them in an anvil, keeping the extra level |

</details>

<details>
<summary><code>enchanting/</code> (3 files)</summary>

| File | What it does |
|---|---|
| `StoredLapis.java` | The lapis stored in enchanting tables: saving, opening the window, dropping it when the table breaks |
| `LapisEnchantmentMenu.java` | The enchanting window that leaves the lapis in the table |
| `TomeEnchantmentMenu.java` | The enchanting window that can enchant a Blank Mastery Tome for 30 levels |

</details>

<details>
<summary><code>cardstation/</code> (2 files)</summary>

| File | What it does |
|---|---|
| `CardStationBlock.java` | The Card Station block: opens the window |
| `CardStationMenu.java` | Server-side slots, tab switching, card removal, permanent upgrade installation and restocking settings |

</details>

<details>
<summary><code>trading/</code> (2 files)</summary>

| File | What it does |
|---|---|
| `TraderTome.java` | The Mastery Tome at wandering traders |
| `GearsmithTrades.java` | Everything a Gearsmith sells, and the treasure map |

</details>

<details>
<summary><code>trainingdummy/</code> (20 files)</summary>

| File | What it does |
|---|---|
| `TrainingDummy.java` | The dummy itself: taking hits, falling over, standing up, who can change it |
| `TrainingDummyItem.java` | Placing it, with the settings the item remembers |
| `DummySettings.java` | All settings of one dummy, the presets and the mob types |
| `DummyArmor.java` | The copies of custom armor, and what they add up to |
| `DummyPose.java` | The 29 poses |
| `DummyShape.java`, `DummyJoint.java` | A custom pose, and all of its sliders |
| `DummyPosture.java` | The pose of one dummy together with the items in both hands |
| `DummyLines.java` | What the dummy of one player can say: the format of the data pack files |
| `DummyLinesLoader.java` | Loads those files, and sends them to the players |
| `DummyStandIn.java` | A hidden player that wears the custom armor, so energy shields that only work on players work on the dummy |
| `PlayerTick.java` | Lets the hidden player recharge its shield, see `mixin/ServerPlayerMixin` |
| `DummyMob.java` | Reads the armor, health and mob type of every hostile mob and animal from the game, also of other mods |
| `DummyPart.java` | The head, neck, body, wings and tail that you can hit when the dummy looks like the Ender Dragon |
| `DummySession.java` | Counts one player's hits on one dummy |
| `DummyStats.java` | The numbers of a session, as they are sent to the player |
| `DummyWeapons.java` | The last weapon of a session and of the one before it |
| `DummySignal.java` | The redstone signal of a hit: which blocks have one, how strong, and when it ends |
| `DummyDurability.java` | Weapons, bows and thrown tridents don't wear on a dummy |
| `DummyEvents.java` | Notices critical hits, and ends bonuses earned on a dummy when you hit something else |

</details>

<details>
<summary><code>advancement/</code> (2 files)</summary>

| File | What it does |
|---|---|
| `ModAdvancement.java` | The list of the mod's advancements, gives them to a player and announces them in chat |
| `AdvancementEvents.java` | Decides when a player gets them |

</details>

<details>
<summary><code>author/</code> (1 file)</summary>

| File | What it does |
|---|---|
| `Author.java` | The Minecraft account of the mod's author, for a small easter egg |

</details>

<details>
<summary><code>loot/</code> (3 files)</summary>

| File | What it does |
|---|---|
| `LeveledLoot.java` | Random levels on gear from chests and fishing: which loot tables, rolling the level |
| `TemplateLoot.java` | The Upgrade Smithing Template in village blacksmith chests |
| `LootCards.java` | Upgrade cards on gear from chests: the chance, and which card can be where |

</details>

<details>
<summary><code>command/</code> (3 files)</summary>

| File | What it does |
|---|---|
| `ConfigCommands.java` | Operator-only `/seasonedgear config list / get / set / reset` |
| `RepairKitCommands.java` | Operator-only `/seasonedgear repairkit add / set / remove / list / reset` |
| `ModCommands.java` | `/seasonedgear xp add <amount>` and `/seasonedgear level set <level>`, and the list of command names (`/toolleveling` too) |

</details>

<details>
<summary><code>compat/</code> (10 files)</summary>

| File | What it does |
|---|---|
| `ModCompat.java` | Checks if optional mods (Curios) are installed |
| `CuriosCompat.java` | Finds Quivers, Rocket Pouches, Tool Belts and damaged items in Curios slots, and keeps Soulbound items there (only used when Curios is installed) |
| `BeltSlotMigration.java` | Gives back Repair Kits and Picnic Baskets from the old Curios belt slots |
| `recipeviewer/CardStationRecipes.java` | Shared utility upgrade installation previews |
| `recipeviewer/CardRemovalRecipes.java` | Shared examples of recoverable cards, returned gear and configured XP cost |
| `recipeviewer/CardSmithingRecipes.java` | Shared compatible input/output pairs for upgrade cards and Toolkit unlocks |
| `recipeviewer/CardStationJeiPlugin.java` | JEI categories for utility upgrades and card removal |
| `recipeviewer/CardStationEmiPlugin.java` | EMI categories for utility upgrades and card removal |
| `recipeviewer/CardSmithingJeiPlugin.java` | JEI per-card smithing previews, hiding the universal preview |
| `recipeviewer/CardSmithingEmiPlugin.java` | EMI per-card smithing previews, hiding the universal preview |

</details>

<details>
<summary><code>oil/</code> (4 files)</summary>

| File | What it does |
|---|---|
| `OilData.java` | Saved weapon oil type, charges and concentration |
| `OilType.java` | Definitions of the nine oil types |
| `WeaponOilItem.java` | Applying, refilling and removing oils in the inventory, and consuming bottles |
| `WeaponOils.java` | Server-side melee activation, eligibility, effect handling and boss resistance |

</details>

<details>
<summary><code>utilityupgrade/</code> (3 files)</summary>

| File | What it does |
|---|---|
| `UtilityUpgrades.java` | Permanent upgrades, compatibility and capacity modifiers |
| `RestockSettings.java` | Saved restocking mode, reserve and remembered item types |
| `Restocking.java` | Periodic transfer of compatible items from the player's main inventory |

</details>

## Resource files

All under `src/main/resources/`. Most items have three files with their name (oils reuse the vanilla potion model): `assets/toolleveling/items/<name>.json` (which model to use), `assets/toolleveling/models/item/<name>.json` (the model) and `assets/toolleveling/textures/item/<name>.png` (the 16x16 texture). The Card Station is a block: it has `assets/toolleveling/blockstates/`, `models/block/` and `textures/block/` files, and drops itself through `data/toolleveling/loot_table/blocks/card_station.json`. The Quiver, Rocket Pouch, Alchemical Vial and Flask have a second model for when they are filled.

Two names in the files differ from the game: `lunch_box` is the Lunch Bag and `advanced_lunch_box` is the Picnic Basket.

| Path | What it is |
|---|---|
| `assets/toolleveling/lang/en_us.json` | Names of items, keys and config values |
| `assets/toolleveling/textures/gui/sprites/tooltip/` | The 9x9 tooltip icons |
| `assets/toolleveling/textures/gui/sprites/quiver/` | The shared 7x7 flight icon and the Quiver's star icon |
| `assets/toolleveling/textures/gui/sprites/rocketpouch/` | The dark rocket for the Rocket Boost cooldown |
| `assets/toolleveling/textures/gui/sprites/card_station/` | The card buttons of the Card Station window, and its small experience orb |
| `assets/toolleveling/textures/gui/sprites/slot/` | The icons of the empty Curios slots and the empty accessory slots of the Tool Belt |
| `assets/toolleveling/guideme_guides/`, `assets/toolleveling/guides/` | The GuideME guide |
| `data/toolleveling/` | Recipes, loot and tags, see [Data packs](#data-packs) |
| `data/toolleveling/recipe/card_upgrade.json`, `mastery_tome_smithing.json`, `repair_kit_charge.json`, `potion_charge.json` | Turn on the mod's own recipe types |
| `data/toolleveling/advancement/` | The advancements: icon, frame, place in the tree and XP. Their texts are in `en_us.json` |
| `assets/toolleveling/textures/gui/advancements/backgrounds/dark_steel.png` | The background of the advancement tab |
| `data/curios/`, `data/toolleveling/curios/` | The Curios slots, ignored without Curios |
| `data/minecraft/worldgen/` | More dig sites |
| `data/minecraft/tags/point_of_interest_type/acquirable_job_site.json` | Lets villagers look for a Card Station |
| `data/minecraft/tags/entity_type/` | Which Training Dummy is undead, an arthropod or aquatic |
| `assets/toolleveling/textures/entity/` | The Gearsmith's clothes, for the villager and the zombie villager. Also the Training Dummy, standing and defeated, and the author's cape |
| `toolleveling.png` | The mod's logo |

# Feedback

Found a bug or have an idea? [Open an issue](https://github.com/dhtdesign/seasoned-gear/issues). For a crash, please add your crash report or `latest.log`.

# License

Copyright (c) 2026 dhtdesign. All rights reserved. You may play with this mod and include it in modpacks. You may not copy, change or re-upload its code or images without permission. See [LICENSE.txt](LICENSE.txt). The NeoForge template files are covered by [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt).

*NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.*
