# Seasoned Gear

A NeoForge mod for Minecraft 26.3. Your normal tools, weapons and armor level up as you use them, unlock perks, and can be upgraded to the next material without losing anything.

- **13 kinds of gear level up:** pickaxes, axes, shovels, hoes, swords, spears, tridents, bows and crossbows, shields, armor, fishing rods, shears and brushes.
- **Over 50 perks**, from Vein Miner and Lumberjack to a double jump. Many have their own on/off switch, the rest are always active.
- **13 upgrade cards** that add abilities such as 3x3 mining, automatic smelting and flight.
- **New items:** a Card Station to take cards off again, repair kits, a tool belt, portable workstations, a quiver, food bags, potion vials and two kinds of tomes.
- **Almost every number can be changed** in one config file, or in the game with a command.

| | |
|---|---|
| Mod ID | `toolleveling` |
| Java package | `com.dhtdesign.toolleveling` |
| Needs | Minecraft 26.3, NeoForge 26.3, Java 25 |
| Works with, not required | [Curios](#curios) (extra slots), [GuideME](#guideme) (in-game guide book) |

> **AI disclosure:** this mod was made with the assistance of AI (Claude by Anthropic), which helped with the code, icons, guide and this README. The ideas, design choices and in-game testing are by DHT.

All numbers below are the defaults. A server or modpack can change them.

## Contents

- [Quick start](#quick-start)
- [How leveling works](#how-leveling-works)
- [All gear at a glance](#all-gear-at-a-glance)
- [Tools](#tools): [pickaxe](#pickaxe), [axe](#axe), [shovel](#shovel), [hoe](#hoe), [fishing rod](#fishing-rod), [shears](#shears), [brush](#brush)
- [Combat](#combat): [sword](#sword), [spear](#spear), [trident](#trident), [bow and crossbow](#bow-and-crossbow), [shield](#shield), [armor](#armor), [other gear](#other-gear)
- [Upgrade cards](#upgrade-cards): [Card Station](#card-station)
- [Items](#items): [repair kits](#repair-kits), [Tool Belt](#tool-belt), [Utility Toolkit](#utility-toolkit), [Quiver](#quiver), [Lunch Bag and Picnic Basket](#lunch-bag-and-picnic-basket), [Potion Vial and Elixir](#potion-vial-and-elixir), [Mastery Tome](#mastery-tome), [Ancient Tome](#ancient-tome)
- [Gearsmith villager](#gearsmith-villager)
- [Changes to the world and vanilla items](#changes-to-the-world-and-vanilla-items)
- [Recipes](#recipes)
- [Keys](#keys)
- [Tool Settings](#tool-settings)
- [Tooltips](#tooltips)
- [Commands](#commands)
- [Config file](#config-file)
- [Data packs](#data-packs)
- [Optional mods](#optional-mods)
- [For developers](#for-developers)

## Quick start

1. Craft any stone, copper, iron or diamond tool and use it. The tooltip shows its level and XP.
2. Hold **Ctrl** over the item to read what its perks do.
3. When it reaches the top level of its material, put the next material in your offhand and **sneak + right-click** in the air to upgrade it.
4. Press **V** with the item in your hand to switch perks on or off.
5. Find an **Upgrade Smithing Template** in the chest of a village blacksmith, copy it with copper, and craft a card to add more abilities in a smithing table.

## How leveling works

### Levels and materials

The material decides the highest level. Every item starts at level 0, also a crafted iron or diamond one, and earns all the lower perks on the way up.

| Material | Top level | Total XP from level 0 | Upgrade to the next material |
|---|---|---|---|
| Stone (tools), leather (armor) | 5 | 123 | 3 copper ingots |
| Copper | 10 | 304 | 3 iron ingots |
| Iron | 20 | 962 | 3 diamonds |
| Diamond | 40 | 5,438 | 1 netherite ingot |
| Netherite | 50 | 12,047 | |

- Tridents, bows, crossbows, shields, fishing rods, shears and brushes have no materials. They go from 0 to 50.
- Wooden, golden and chainmail items, and gear from other mods, have no materials to climb either. They go from 0 to 50 with fewer bonuses: see [Other gear](#other-gear).
- The first level costs 21 XP, and each next one costs 8% more. Swords, spears and tridents need 50% more XP per level.
- XP amounts that aren't whole numbers are rounded by chance: 0.2 XP is a 20% chance of 1 XP.

### Perks

- **Every level ending in 5** gives +25% durability. Fishing rods, shears and brushes get +50%.
- **Every level ending in 0** gives a boost that depends on the item, for example +20% mining speed.
- **Special perks** unlock at fixed levels. They are listed for each item below.
- Perks stack, work together with enchantments, and stay when you upgrade.

### Upgrading

At the top level, hold the item in your main hand and the material in your offhand, then **sneak + right-click** in the air.

- The item keeps its level, perks, cards, enchantments and name, and is fully repaired. Dyed leather loses its color.
- Minecraft's own smithing table upgrade from diamond to netherite also works, at any level, and keeps the level and perks.

### Broken items

- At 10% durability or less, every use shows a warning above the hotbar.
- In an anvil, combining two of the same item keeps the one with the higher level, on either side, and adds the upgrade cards that only the other one has.
- Leveling items never disappear. With 2 uses left they become **broken** and stop working until you repair them with a repair kit, an anvil or Mending. A crafting grid can't repair items that have XP, a level or a card, because it would make a new item without them.
- A broken item can't mine, hit, shoot, block, fish, cut or brush. Broken armor gives no protection, and its enchantments stop too (except Mending and curses). Special perks stop too.

## All gear at a glance

| Item | XP from | Levels ending in 5 | Levels ending in 0 | Special perks (first level) |
|---|---|---|---|---|
| [Pickaxe](#pickaxe) | Items dropped by ores, natural stone | +25% durability | +20% mining speed | Stone Saver (5), Vein Miner (5), Prospector (15), Mineral Recovery (30), Deep Miner (40), Motherlode (50) |
| [Axe](#axe) | Natural logs | +25% durability | +20% mining speed | Timber Saver (5), Bark Stripper (10), Seed Collector (20), Lumberjack (30), Reforestation (40), Timber Master (50) |
| [Shovel](#shovel) | Natural blocks | +25% durability | +20% mining speed | Column Clearer (30), Vein Miner (50) |
| [Hoe](#hoe) | Ripe crops | +25% durability | None | Area Harvest (4), Mass Planting (6), Seed Saver (10), Green Thumb (25), Soil Keeper (30), Cultivator (40), Bountiful Harvest (50) |
| [Fishing rod](#fishing-rod) | Catches | +50% durability | +20% bite speed, +1 luck | Quick Cast (5), Bountiful Catch (10), Lure Master (20), Deep Angler (30), Treasure Sense (40), Shipwreck Treasure (50) |
| [Shears](#shears) | Wool, honeycomb, natural leaves, vines, cobwebs | +50% durability | +20% cutting speed | Mass Shearing (10), Hedge Trimmer (10), Gentle Harvest (30), Master Shearer (50) |
| [Brush](#brush) | Suspicious blocks | +50% durability | +20% brushing speed | Careful Excavation (10), Archaeologist's Eye (20), Hidden Relics (30), Artifact Hunter (40), Ancient Discovery (50) |
| [Sword](#sword) | Killing mobs | +25% durability | +20% damage and swing speed | Wide Sweep (10), Executioner (20), Battle Frenzy (30), Finishing Blow (40), Lifesteal (netherite) |
| [Spear](#spear) | Killing mobs | +25% durability | +20% damage and swing speed | Extended Reach (15), Impale (25), Armor Piercer (35), Relentless Charge (50) |
| [Trident](#trident) | Killing mobs | +25% durability | +20% damage | Tidal Thrust (5), Storm Channel (15), Swift Return (25), Aqua Affinity (35), Riptide Mastery (50) |
| [Bow, crossbow](#bow-and-crossbow) | Killing mobs with arrows | +25% durability | +20% draw speed, +15% arrow damage | Bow only: Steady Aim (5), Mobile Archer (15), Longshot (25), Hunter's Mark (35), Quick Nock (45), Ricochet (50) |
| [Shield](#shield) | Blocking, killing mobs | +25% durability | None | Quick Guard (10), Unshaken (20), Thorns (30), Shield Bash (40), Deflection (50) |
| [Armor](#armor) | Damage taken, killing mobs | +25% durability | +5% armor, +2% toughness | Each piece has its own |
| [Other gear](#other-gear) | Mining, digging, chopping, killing mobs, damage taken | +25% durability | Armor only: +5% armor, +2% toughness | None |

## Tools

### Pickaxe

**XP:** 2 for every item an ore drops, so Fortune gives more. Silk Touch gives 2. The pickaxe must be able to mine the ore. Natural stone gives 1 XP for every 20 blocks: stone, deepslate, granite, diorite, andesite, tuff, netherrack, basalt and blackstone count together. Ores and stone placed by a player give nothing.

| Perk | Level 5 | 15 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|
| Stone Saver | 5% | 10% | 15% | | 20% | | 25% | |
| Prospector | | 4 blocks | 6 | | 8 | | 10 | |
| Mineral Recovery | | | | 0.5% | | 1% | | 1.5% |
| Deep Miner | | | | | | 25% | | 50% |
| Motherlode | | | | | | | | 0.05% |

- **Stone Saver:** chance that a natural stone block costs no durability, on top of Unbreaking. The same kinds of stone that give XP count.
- **Prospector:** press **H** to learn which ores are nearby, not where or how many. Placed ores don't count. A scan costs 2 durability, and then you wait 15 seconds, also with another pickaxe.
- **Mineral Recovery:** chance that natural stone in the Overworld also drops raw copper (35%), raw iron (25%), coal (20%), redstone (10%), lapis (7%) or raw gold (3%).
- **Deep Miner:** makes the mining penalty smaller. Normally you mine at 20% speed underwater, and at 20% while not standing on the ground. At level 40 that is 40%, at level 50 60%. Aqua Affinity still removes the underwater part completely.
- **Motherlode:** chance that natural deepslate at Y 0 or lower in the Overworld also drops a diamond (30%), an emerald (25%), a block of raw gold (20%), an amethyst shard (15%), an echo shard (8%) or a Mastery Tome (2%).
- Mineral Recovery and Motherlode give no XP and cost no durability. Fortune doesn't count, Silk Touch turns them off, and stone made by lava and water gives nothing. Every block of 3x3 Mining counts, and Auto Smelt, Void Filter and Magnet work on the finds.

**Vein Miner** (from level 5) mines connected ores of the same kind at once. Hold **Sneak** while mining, or the Vein Miner key if you set one.

| Level | 5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|---|---|
| Blocks at once | 4 | 8 | 16 | 24 | 32 | 40 | 48 | 56 | 64 | 64, all blocks |

At level 50 it works on every block a pickaxe is made for. Hold **Sneak** and scroll to choose a shape, which is saved on the pickaxe:

| Shape | What it mines | Blocks deep |
|---|---|---|
| Shapeless | Connected blocks of the same kind in front of you, the closest first | |
| 1x1 Tunnel | A straight line | 64 |
| 1x2 Tunnel | The block you hit (at eye level) and the one below it | 32 |
| Mining Tunnel | One block forward and one down each time, straight into the side you hit | 64 |
| Escape Tunnel | One block forward and one up each time, straight into the side you hit | 64 |
| 3x3 Tunnel | All around the block you hit. Needs the 3x3 or 5x5 Mining card | 7 |

- **Ores go first:** hitting an ore always mines its vein, whatever shape is chosen.
- An outline shows the blocks that will be mined: ores through stone too, of other blocks the visible parts. It can't know about land that other mods protect.
- Every block gives its own drops and XP, and uses durability. The extra blocks break 8 per tick, so 64 take about 0.4 seconds.
- Hunger: 16 extra blocks cost 1 point of saturation, or of hunger once saturation is empty, so 64 blocks cost about 4 points (2 shanks). It doesn't work with 3 shanks or fewer.
- It stops when you change tools or get too hungry, and before the pickaxe becomes broken.
- Tunnels mine different kinds of blocks, but nothing more than twice as hard as the block you hit. Only connected blocks are mined, so a tunnel ends where it comes out in a cave. Dirt, gravel and other blocks a pickaxe isn't made for block the way, and so do blocks that hold something.
- Hit a floor or ceiling to dig a shaft. The 1x2 shaft is the block you hit and the one in front of you. The Mining and Escape Tunnel go the way you are facing there.
- **Mining Tunnel** and **Escape Tunnel** dig a single diagonal line of blocks. You clear the blocks around it yourself, for example with 3x3 Mining, to make stairs of it.

**Speed limit:** a block takes at least 0.1 seconds. Only normal stone can break instantly, with a level 50 pickaxe while you have Haste.

**Silk Touch and Fortune on one pickaxe:** in an anvil, combine a pickaxe that has one of them with an enchanted book of the other (5 levels). Only one is active at a time, and you swap them in Tool Settings. With only Silk Touch, you can switch it off and on there. While it is off, the enchanting table offers nothing for that pickaxe.

### Axe

**XP:** 1 per naturally grown log. Logs placed by a player give nothing.

| Perk | Level 5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|---|---|
| Timber Saver | 5% | | 10% | | 15% | | 20% | | 25% | |
| Bark Stripper | | 8 logs | | 16 | | 32 | | 64 | | 128 |
| Seed Collector | | | | 10% | | 20% | | 30% | | 40% |
| Lumberjack | | | | | | Yes | | | | |
| Reforestation | | | | | | | | Yes | | |
| Timber Master | | | | | | | | | | 10% |

- **Timber Saver:** chance that a natural log costs no durability, on top of Unbreaking.
- **Bark Stripper:** sneak + right-click strips all connected logs of the same block. An outline shows which ones. Each log costs 1 durability and gives no XP. Without sneaking you strip one log, as always.
- **Seed Collector:** chance of one more sapling when natural leaves drop one.
- **Lumberjack:** chopping a log of a natural tree fells the whole tree from that log up, at most 256 logs, and clears its leaves.
  - Every log gives XP and uses durability. Each extra log adds 13% of one log's chopping time.
  - The leaves drop saplings, sticks and apples at Minecraft's normal chances, and Fortune on the axe counts.
  - It only works on trees with natural leaves, so log houses are safe.
- **Reforestation:** replants a tree felled with Lumberjack if you chopped its lowest log. It uses the tree's own saplings first, then yours. A 2x2 trunk needs four. Mangroves are usually not replanted, because they stand on roots.
- **Timber Master:** chance of one more log per natural log, without extra XP or durability.

If a maxed axe is ready to upgrade and you hold the material, sneak + right-click upgrades it and strips nothing.

### Shovel

**XP:** 1 per natural block, for everything a shovel is made for except thin snow layers. Blocks placed by a player give nothing.

**Column Clearer** (level 30): dig a natural sand, red sand or gravel block, and the natural sand and gravel stacked on it comes down at once, up to 64 blocks. Every block gives drops and XP, uses durability and adds its digging time.

**Vein Miner** (level 50): works as on a [level 50 pickaxe](#pickaxe), with the same shapes, 64 blocks and hunger cost, on every block a shovel is made for. While it works, Column Clearer and 3x3 Mining do nothing. Sand and gravel are dug all at once instead of 8 per tick, because they would fall away. It has its own switch in Tool Settings.

**Silk Touch and Fortune on one shovel:** works the same as on the [pickaxe](#pickaxe).

**Speed limit:** a block takes at least 0.1 seconds, unless you have Haste.

### Hoe

**XP:** 1 per ripe crop, harvested with right-click or broken by hand.

**Area Harvest:** right-click a crop to harvest the ripe ones. The soil stays empty until the hoe has Mass Planting.

| Level | 0 | 4 | 8 | 20 | 30 |
|---|---|---|---|---|---|
| Area | 1 crop | 3x3 | 5x5 | 9x9 | 11x11 |

- Works on wheat, carrots, potatoes, beetroots, nether wart and most crops from other mods.
- One right-click costs 1 durability for the whole area. Fortune works on every crop.
- Switched off in Tool Settings, it harvests only the crop you click.

**Mass Planting** (from level 6):

- **Replanting:** every crop you harvest with right-click is planted again, over the whole harvested area. That takes 1 seed or crop from the drops, or from your inventory if the drops have none.
- **Planting:** sneak + right-click farmland with seeds in your offhand to plant a square. It uses 1 seed per crop, from your offhand first and then the same seeds from your inventory. One click costs 1 durability and gives no XP.

| Level | 6 | 10 | 25 | 35 |
|---|---|---|---|---|
| Area | 3x3 | 5x5 | 9x9 | 11x11 |

**Seed Saver** (levels 10, 20, 30, 40, 50): each crop harvested with right-click has a 5, 10, 15, 20 or 25% chance to be replanted without using a seed. Mass Planting does the replanting, so with that switched off it does nothing.

**Green Thumb** (level 25): each ripe crop you harvest has a 5% chance to make a random growing crop within 3 blocks grow by one stage.

**Soil Keeper** (levels 30, 40, 50): while you hold the hoe in either hand, you have a 50, 75 or 100% chance not to trample farmland. Other players and mobs still do.

**Cultivator** (levels 40, 45, 50): sneak + right-click a growing crop with bone meal in your offhand to fertilize a 3x3, 5x5 or 7x7. It uses 1 bone meal per crop from your offhand, skips ripe crops and nether wart, costs 1 durability per click and gives no XP.

**Bountiful Harvest** (level 50): each ripe crop has a 10% chance to drop one more, not raised by Fortune. That is about 12 more in a full 11x11.

Hoes get no mining speed. Their harvest area grows instead.

### Fishing rod

**XP:** fish 5, junk 1, treasure 10. Pulling in a mob gives none.

| Perk | Level 5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|---|---|
| Quick Cast | 5% | | 10% | | 15% | | 20% | | 25% | |
| Bountiful Catch | | 5% | | 10% | | 15% | | 20% | | |
| Lure Master | | | | +10% | | +20% | | +30% | | |
| Deep Angler | | | | | | 2 blocks | | 3 blocks | | 4 blocks |
| Treasure Sense | | | | | | | | +25% | | +50% |
| Shipwreck Treasure | | | | | | | | | | 1% |

- **Quick Cast:** the bobber reaches the water faster and lands in the same place.
- **Bountiful Catch:** chance of one more of the same fish.
- **Lure Master:** makes the treasure chance bigger, so 20% becomes 22%, 24% or 26%. Needs open water.
- **Deep Angler:** the bobber sinks deeper, and catches fly to you 25%, 50% or 75% faster. The depth doesn't change the loot.
- **Treasure Sense:** adds special loot to each catch, before its bonus: ocean ruins 1%, buried treasure 0.5%, and a rare find 0.5% (an enchanted book, an Auto Smelt Card or a Void Filter Card).
- **Shipwreck Treasure:** chance of a random item from a shipwreck's treasure chest, 1.5% with Treasure Sense.

Extra items cost no durability and give rod XP.

### Shears

**XP:** 3 per wool, 5 per mooshroom or bogged, 3 per honeycomb, 1 per natural leaf, vine or cobweb.

| Perk | Level 10 | 20 | 30 | 40 | 50 |
|---|---|---|---|---|---|
| Mass Shearing: sheep (distance) | 3 (2 blocks) | 5 (3) | 8 (4) | 12 (5) | 16 (6) |
| Hedge Trimmer: blocks | 8 | 16 | 32 | 64 | 128 |
| Gentle Harvest | | | Yes | | |
| Master Shearer | | | | | Yes |

- **Mass Shearing:** sneak + right-click a sheep to also shear the ones around it. Each sheep gives its own wool and XP and costs 1 durability.
- **Hedge Trimmer:** hold **Sneak** (or the Vein Miner key) while cutting a leaf, vine or cobweb to cut connected ones of the same kind. It also clears grass, flowers and other small plants, which give no XP. An outline shows the blocks.
  - A button in Tool Settings chooses the drops: **Shear** (the plants themselves), **Break** (as if broken without shears: seeds from grass, saplings from leaves) or, with the Void Filter card, **Void** (everything is destroyed). On Void it cuts at most 64 blocks, and each extra block costs hunger like Vein Miner does.
- **Gentle Harvest:** taking honeycomb never angers the bees, without a campfire.
- **Master Shearer:** 1 or 2 extra wool per sheep.

### Brush

**XP:** 30 per suspicious block, plus 20 for a pottery sherd or 30 for a smithing template that comes out.

A block takes 5 seconds at level 0 and 2.5 at level 50.

| Perk | Level 10 | 20 | 30 | 40 | 50 |
|---|---|---|---|---|---|
| Careful Excavation | 10% | 20% | 30% | 40% | |
| Archaeologist's Eye | | 8 blocks | | 16 blocks | |
| Hidden Relics | | | 10% | 20% | |
| Artifact Hunter | | | | +20% | +40% |
| Ancient Discovery | | | | | 2% |

- **Careful Excavation:** chance that a block costs no durability, on top of Unbreaking.
- **Archaeologist's Eye:** outlines suspicious blocks near you, also through other blocks.
- **Hidden Relics:** chance of one more item from the block's own loot.
- **Artifact Hunter:** a bigger chance of smithing templates, music discs and sniffer eggs, in places that have them (trail ruins and warm ocean ruins).
- **Ancient Discovery:** chance of an extra treasure: ancient debris 25%, echo shard 25%, Mastery Tome 20%, music disc "otherside" 15%, heart of the sea 10%, enchanted golden apple 5%.

## Combat

Weapons only earn XP when they **kill a mob**: 10% of the mob's max health (a zombie gives 2) plus 5% of its XP orbs, which the weapon absorbs. You get the rest of the orbs. Killing players gives nothing.

### Sword

The damage and swing speed perks count from the sword's own values: 5 damage becomes 6, then 7.

| Perk | Level 10 | 20 | 30 | 40 | 50 |
|---|---|---|---|---|---|
| Wide Sweep | +0.5 blocks | +1 | +1.5 | +2 | +2.5 |
| Executioner | | +15% | +20% | +25% | +30% |
| Battle Frenzy | | | Yes | | |
| Finishing Blow | | | | Yes | |

- **Wide Sweep:** sweep attacks reach further. Walls protect mobs in the extra area.
- **Executioner:** more damage to enemies below 20% of their health.
- **Battle Frenzy:** every hostile mob you kill gives +5% attack speed, up to 5 times, until 8 seconds after the last kill. Putting the sword away ends it.
- **Finishing Blow:** killing a hostile mob with a fully charged attack recharges the sword at once.
- **Lifesteal** (every netherite sword): hits heal you for 20% of the damage they deal to the mob you aim at. Other mobs in a sweep don't heal you.

### Spear

Levels like a sword. Stabs and charges both count, and each mob hit costs 1 durability.

| Perk | Level 15 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|
| Extended Reach | +0.5 blocks | | +1 | | | +1.5 | |
| Impale | | 2 enemies | | | 3 | | 4 |
| Armor Piercer | | | | 10% | 15% | | 25% |
| Relentless Charge | | | | | | | Yes |

- **Extended Reach:** stabs and charges reach further.
- **Impale:** a stab goes on up to 3 blocks past its reach, into enemies behind the first. There the 2nd enemy takes 75% damage, the 3rd 50% and the 4th 25%. Walls stop it and your pets are skipped.
- **Armor Piercer:** armor protects that much less.
- **Relentless Charge:** a kill during a charge restarts it at full power, and you keep sprinting.

### Trident

Kills in melee, with a throw and with Riptide all count. The damage perks raise the trident's own damage (melee 9 to 18, thrown 8 to 16), not the part from Impaling.

| Perk | Level 5 | 15 | 25 | 30 | 35 | 45 | 50 |
|---|---|---|---|---|---|---|---|
| Tidal Thrust | +10% | +20% | +30% | | +40% | +50% | |
| Storm Channel | | +15% | | +30% | | +50% | |
| Swift Return | | | 20% | | 35% | 50% | |
| Aqua Affinity | | | | | +15% | | |
| Riptide Mastery | | | | | | | Yes |

- **Tidal Thrust:** swimming speed with the trident in your main hand.
- **Storm Channel:** more damage while rain falls on you.
- **Swift Return:** with Loyalty, the trident comes back in less time.
- **Aqua Affinity:** more attack speed and damage while your head is underwater. Adds up with Storm Channel.
- **Riptide Mastery:** Riptide launches with 25% more power and has a 50% chance to cost no durability.

**Riptide and Loyalty on one trident:** in an anvil, combine a trident that has one of them with an enchanted book of the other (5 levels). Only one is active at a time, and you swap them in Tool Settings. Channeling is on Loyalty's side.

### Bow and crossbow

- The kill counts when your arrow does it.
- The arrow damage perks multiply each other: 6 damage becomes 6.9, then 7.9, up to 12.1 at level 50. They don't raise the extra damage from Power.
- The draw speed perk also makes crossbows load faster, down to 0.25 seconds.
- XP goes to the bow that shot the arrow, also when you hold something else by then.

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
- **Longshot:** extra damage for fully drawn arrows. It starts at 15 blocks, grows evenly and is full from 40 blocks on. Never raises the damage from Power.
- **Hunter's Mark:** a fully drawn hit outlines a hostile mob, also behind blocks. Only you see it.
- **Quick Nock:** killing a hostile mob with an arrow makes your next draw 25% shorter, for 5 seconds and one shot, down to 0.25 seconds.
- **Ricochet:** a fully drawn hit on a hostile mob has a 25% chance to bounce to another one within 6 blocks, and then to one more, for 50% and 25% of the arrow's base damage. Each bounce that hits costs 1 durability. It skips players, pets, Endermen and calm neutral mobs.

### Shield

**XP:** 1 per point of damage blocked, at least 1 per block. While you hold it, it also absorbs 3% of the XP orbs of mobs you kill.

| Level | Perk | What it does |
|---|---|---|
| 10 | Quick Guard | Blocks the moment you raise it, without the 0.25 second delay |
| 20 | Unshaken | An axe disables it for 2.5 seconds instead of 5 |
| 30 | Thorns | Blocked attacks deal 25% of the blocked damage back to the attacker |
| 40 | Shield Bash | Attack while you block: knocks mobs in front of you back about 5 blocks, every 5 seconds |
| 50 | Deflection | Blocked shots fly back at the shooter |

- **Shield Bash** reaches 3.5 blocks and does no damage. It never pushes players or tamed animals.
- **Deflection** works on arrows, blaze and ghast fireballs, wither skulls, shulker bullets, wind charges and the tridents of Drowned. Not on tridents thrown by players, potions and fireworks. Blazes are immune to their own fireballs.
- In first person, a shield in your offhand is held lower while you don't block, so you see more.

### Armor

**XP**, for each piece you wear:

- 20% of the damage you take. Damage your armor stops counts too, damage a shield blocks doesn't. One hit counts for at most 40 damage.
- 10% of the max health of every mob you kill with any weapon, plus 10% of its XP orbs.

**Every level** a piece gains repairs 10% of its durability.

| Piece | Level | Perk | What it does |
|---|---|---|---|
| Helmet | 5 | Quick Learner | +10% experience from orbs. The extra part does not go to Mending |
| | 15 | Longer Breath | Your breath lasts twice as long underwater |
| | 30 | Night Vision | Switch with **B**. Dark places look as if a torch is burning 7 blocks away (dimmer than the potion), and it never flickers |
| | 40 | Danger Sense | While you sneak, hostile mobs within 12 blocks get a red outline, even through walls |
| | 50 | Clear Sight | Immune to Blindness and Darkness |
| Chestplate | 5 | Environmental Protection | Cactus, berry bushes and freezing do 50% less damage |
| | 15 | Environmental Protection | Those and magma blocks do nothing, fire and lava 50% less, and you burn half as long |
| | 20 | Purity | Poison and Wither last half as long |
| | 30 | Guardian | A barrier absorbs 3 hearts. It is full again after 15 seconds without damage |
| | 40 | Shockwave | When an attack breaks the Guardian barrier, hostile mobs within 4 blocks are knocked back. Falling or fire does not start it |
| | 50 | Last Stand | Under 25% health you take 40% less damage for 10 seconds, every 120 seconds |
| Leggings | 5 | Quick Climb | Climb ladders and vines 50% faster |
| | 15 | Light Sprint | Sprinting and sprint-jumping cost 50% less hunger |
| | 30 | Swift Stride | +10% movement speed |
| | 40 | Quick Recovery | Slowness and Weakness last half as long |
| | 50 | Unhindered | Cobwebs, soul sand, honey, berry bushes and powder snow slow you 50% less |
| Boots | 5, 15, 25, 35, 45 | Soft Landing | 5% less fall damage each time |
| | 15, 30, 45 | Lightfoot | +15% jump height each time |
| | 25, 35, 45 | Steady Footing | 10% less knockback each time |
| | 35 | Air Step | A second jump in the air, for 1 durability |
| | 50 | Windrunner | **Left Alt** in the air: a 4-block dash, for 2 durability, every 5 seconds |

- **Guardian** shows a small shield above the XP level: gold is full, silver is partly used, dim is almost gone, dark is recharging.
- **Windrunner while gliding** gives a short boost in the direction you look, like a firework rocket.
- **The jump key in the air:** the first press is Air Step, the next one opens an elytra. With Air Step off, the first press opens it.
- **Extra hearts** are switched off by default. With `armorHealthEnabled` set to `true`, each piece gives +1 heart at level 30, +1 at 40 and +0.5 at 50.

### Other gear

Every other tool, weapon and armor piece with durability goes from level 0 to 50: gear from **other mods**, and wood, gold, chainmail, maces, turtle helmets and elytra. There are no special perks and nothing to upgrade to.

- **Bonuses at level 50:** +125% durability, and on armor +25% armor and +10% toughness.
- **XP for tools and weapons** depends on what you do, not on the kind of tool, so hammers and tools that are several tools in one work too. Natural ores, stone, logs, shovel blocks and ripe crops, and mobs you kill by hitting them, give the same XP as for the pickaxe, axe, shovel, hoe and sword.
- **XP for armor**, and the repair on every level, work like all [armor](#armor).
- **Broken** at 2 uses left like everything else, so it never disappears. An elytra stops at 1, like in Minecraft.
- **Not included:** bows, shields, fishing rods and brushes from other mods, and items without durability.
- **Leave gear out** with `otherGearBlacklist` in the config: a mod ID (`somemod`) for a whole mod, an item ID (`somemod:big_hammer`) for one item. Useful for mods whose tools have their own levels. `minecraft` leaves out wood, gold and the rest. `otherGearEnabled` turns all of it off.

Example: `/toolleveling config set otherGearBlacklist somemod,othermod:big_hammer`

## Upgrade cards

In a smithing table, put the **Upgrade Smithing Template** in the first slot, the item in the middle and the card in the last slot. The item keeps its level, perks and enchantments. An item can hold several different cards, but only one of each.

**The first template** can't be crafted. It is always in the chest of a village weaponsmith, and with a 50% chance in that of a toolsmith or armorer (only chests nobody has opened yet). After that, copy it with 40 copper ingots (4 of them as ingots, the rest as 4 blocks), or buy more from a [Gearsmith](#gearsmith-villager) for 16 copper ingots each.

| Card | Fits on | What it does | How to get it |
|---|---|---|---|
| **3x3 Mining** | Any pickaxe, shovel, hoe or shears | Mines a flat 3x3 facing you. Hoes also till 3x3 | Craft |
| **5x5 Mining** | Diamond and netherite pickaxes, shovels and hoes, and shears from level 20 | Mines a 5x5 facing you, raised one block for tunnels. Replaces the 3x3 card and keeps its pattern. Hoes also till 5x5 | Craft |
| **Torch** | Any pickaxe | Right-click a block to place a torch, for 2 durability | Craft |
| **Auto Smelt** | Any pickaxe or shovel* | Smelts what you mine, after Fortune | Bastion chests, 10% each |
| **Void Filter** | Any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or fishing rod* | Destroys the drops you select, up to 9 kinds | Stronghold and End City chests, 10% each |
| **Magnet** | Any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or trident | Drops and XP fly to you. Loot of ranged kills goes straight into your inventory | Craft |
| **Elytra Flight** | Diamond and netherite chestplates | Glide like an elytra, fireworks included | Craft |
| **Creative Flight** | Chestplates that already have Elytra Flight | Fly like in creative mode | Craft |
| **Crash Guard** | Any helmet* | 30% less damage when you crash while gliding, into a wall or the ground | Craft |
| **Advanced Crash Guard** | Any helmet*. Replaces the normal card | 60% less damage when you crash while gliding | End City chests, 10% each |
| **Step Assist** | Any boots* | Walk up full blocks without jumping | Craft |
| **Sniper** | Any crossbow* | Arrows fly straight to the crosshair, and you can zoom in | Craft, or Ancient City chests, 5% each |
| **Soulbound** | Any tool, weapon, shield, armor piece, Tool Belt, Utility Toolkit or Curios item | Stays in its slot when you die | Craft, or Ancient City chests, 5% each |

\* Also from other mods.

- **3x3 Mining** only breaks blocks the tool can mine that are at most twice as hard as the first one. Each extra block costs 1 durability, and Unbreaking doesn't reduce that (Stone Saver does). Each extra block also adds 15% mining time, so a full 3x3 takes 2.2 times as long as one block (`areaMiningExtraTimePerBlock`). Vein Miner and Hedge Trimmer take over while they work. It leaves suspicious sand and gravel, budding amethyst, spawners, rails, and blocks with an inventory alone.
- **5x5 Mining** follows the same rules as 3x3 Mining, so a full 5x5 costs 24 extra durability and takes 4.6 times as long as one block. On walls it reaches 3 blocks above and 1 below the block you hit, on floors and ceilings it is centered. An outline shows what will break. Choose 1x1, 3x3 or 5x5 in Tool Settings.
- **Cracks:** on a pickaxe, every block that 3x3 or 5x5 Mining will break shows the breaking cracks while you mine. Other players only see them on the block you hit.
- **Torch** uses no torches from your inventory. Chests and doors open first: sneak to put a torch on them. A block, shield, bucket, bow or food you can eat in your offhand also goes before the torch. Sneak to place a torch anyway, except with a block.
- **Auto Smelt** also works on the extra blocks from Vein Miner, 3x3 Mining and Column Clearer, and gives the furnace's experience for natural ores and shovel blocks. Stone and deepslate drop as themselves, like with Silk Touch, so every 5 blocks cost 1 extra durability that Unbreaking and Stone Saver don't reduce (`autoSmeltBlocksPerDurability`). Sand that becomes glass costs the same. It does nothing while Silk Touch is active.
- **Void Filter** starts switched off. Press **V**, click **Filter**, then click an item in your inventory and a filter slot. Right-click a slot to clear it. With Auto Smelt on, select the smelted item. Enchanted, renamed and filled items are never destroyed.
- **Magnet** on tools and melee weapons pulls the drops and experience orbs of blocks you break, mobs you kill and animals you shear, through walls. Each item is pulled for up to 5 seconds from up to 16 blocks away. Drops of blocks farther away, such as the end of a Vein Miner tunnel, still come to you. With a full inventory they stay at your feet. The pull stops when you put the tool away, switch Magnet off or the tool breaks.
- **Magnet** on bows, crossbows and thrown tridents puts loot and XP straight into your inventory, from any distance, even if you switched items before the arrow hit. What doesn't fit drops at your feet.
- **Elytra Flight** costs the chestplate 1 durability per second while gliding, and stops just before a leveling chestplate breaks.
- **Creative Flight** costs no durability, and there is no fall damage while it is on. Gear Settings switches between elytra and creative mode.
- **Sniper:** with a loaded crossbow in your main hand, hold **right-click** to zoom and **left-click** to shoot. **Scroll** while zoomed in to change the zoom (1.5x to 10x); the last one is remembered. You stay zoomed in until you let go of right-click, and only then can you load again. Arrows start to fall after about 200 blocks or in water. It doesn't work together with Multishot: on a crossbow with both, choose one in Tool Settings.
- **Soulbound** isn't used up when you die. Curse of Vanishing still destroys the item.

### Card Station

**Taking a card off:** put the gear in a **Card Station** (a block, see [Recipes](#recipes)) and click the card's button. The panel beside the window tells what the card does and what it costs. Then take the card out of the right slot: you get it back for 5 experience levels (`cardRemovalCost`), and the gear keeps its level, perks, enchantments and other cards. The card's settings are lost, such as the items in a Void Filter. The 5x5 card comes back as the 5x5 card, and Creative Flight comes off before Elytra Flight. Workstations in a Utility Toolkit can't be taken out.

## Items

### Repair kits

| | Crude Repair Kit | Repair Kit | Advanced Repair Kit |
|---|---|---|---|
| Stores | 1,000 durability | 10,000 durability | 25,000 durability |
| Repair by hand | Yes | Yes | Yes |
| Repairs by itself | No | Yes | Yes, with your own settings |
| Fits in the Tool Belt | No | Yes | Yes |

- **Charge it** in a crafting grid: copper ingot 5 durability, iron 15, gold 30, emerald 50, diamond 200, netherite 1,000. Storage blocks give 9 times as much. If it doesn't all fit there is no result, so nothing is lost.
- **Repair by hand:** in your inventory, right-click the kit onto a damaged item, or the item onto the kit. 1 stored durability repairs exactly 1 durability.
- **Repairs by itself:** every 30 seconds, a Repair Kit in your inventory repairs worn armor at 10% durability or less. In its slot in the Tool Belt it also repairs held items and items in Curios slots.
- Both also repair the tools inside your Tool Belt. Broken items always go first, then those at 10% or less.
- **Advanced Repair Kit:** right-click it in the open Tool Belt, or sneak + right-click with it, for its window.
  - Armor, held items and Tool Belt each have their own threshold, place in the order and switch. In the belt it repairs every 10 seconds; loose it does only armor and the belt's tools, every 30 seconds.
  - Modes: Full Repair (to 100%), Maintenance (to 25 percentage points above the threshold), Emergency Repair (only broken items, to 25%).
  - Emergency reserve: up to 5,000 durability that automatic repairs keep for broken items.
  - Charging tab: 9 slots and a Charge button. It uses only whole items that fit, and gives the rest back.
  - A counter right of the hotbar shows what is left while it is in the belt.
  - Chat messages: warnings when it is below 10%, reaches its reserve or is empty. A message for every repaired item is off by default. Each kit has its own choice: Warnings only, All or Off.
- **Kits from older versions:** each repair point becomes 25 stored durability. A kit can be over the new limit this way: you can use all of it, but not charge it until it is below the limit.

### Tool Belt

Holds 9 tools, weapons or other held equipment, also from other mods, and the Utility Toolkit. No armor and no other Tool Belt. Three extra slots take a Repair Kit (normal or advanced), a Picnic Basket and a Totem of Undying, which keep working from there. The totem saves you from any belt you carry, worn in its Curios slot or in your inventory; a totem in your hand is used first. A totem icon right of the hotbar shows that one is ready. The sliders button in the belt's window opens a side panel with switches for what is shown next to the hotbar: the Advanced Repair Kit's counter, the basket's next food, the totem icon and the quiver's arrow count. Without a belt the arrow count always shows.

- **Hold R**, point at a tool and let go. It swaps with the item in the hotbar slot you are holding. Broken tools are red.
- **Open it** by clicking the middle of that menu, or with sneak + right-click.
- **Right-click the Picnic Basket** in the open belt to open it.
- With Curios it has its own slot and only works there. Without Curios it works anywhere in your inventory.
- A dropped belt with something in it doesn't burn or disappear.

### Utility Toolkit

Opens 9 workstations without placing them: Crafting Table (always there), Stonecutter, Loom, Cartography Table, Smithing Table, Grindstone, Anvil, Ender Chest and a Trash Can.

- **Right-click** opens the selected one, **sneak + right-click** lets you choose, and scrolling over it in the inventory selects the next one.
- **Unlock** one in a smithing table: Upgrade Smithing Template + Toolkit + the workstation block. The Trash Can takes a Void Filter Card instead.
- **The Anvil** wears down like a real one (12% chance per use). When it breaks, install a new one. Only an undamaged anvil can be installed.
- **The Trash Can** has 27 slots. You can take items out again until you close it, then everything still in it is deleted for good, also when you die or leave the server. The **Protect gear** button, on at first and saved on the Toolkit, keeps out tools, weapons, armor and accessories. With it off, any item except the open Toolkit can go in.

### Quiver

A bundle for arrows and firework rockets. It holds 5 stacks (320 arrows) of any kind, also mixed, and next to them 5 stacks of firework rockets.

- Bows and crossbows shoot from it, anywhere in your inventory. With Curios it also has its own slot.
- **Hold Shift** with a bow or crossbow in your main hand to choose which arrow is shot. The menu opens when there are at least two kinds.
- **Firework rockets** are only in the menu with a crossbow, and only a crossbow shoots them. It never shoots them until you choose them. Choose an arrow to go back, or the same rocket again if there are no arrows. The numbers under each rocket are its flight (white arrow) and its stars (yellow star).
- **Order:** arrows in your other hand, the rocket you chose (crossbow), the arrow you chose, the first arrows in the quiver, then loose arrows.
- Arrows you walk over go into the quiver first. A counter left of the hotbar shows how many arrows are in it. Rockets you pick up go to your inventory.
- **Rocket Boost:** press **X** while gliding to use a rocket from the quiver, whatever you hold. Hold it to keep going: the next rocket is only used when the last one has burned out. It only uses rockets without stars, because the others hurt you, and the longest flight goes first. While you glide, a rocket above the hotbar shows their flight (left) and how many are left (right). It turns dark and fills up again while a rocket burns.

### Lunch Bag and Picnic Basket

| | Lunch Bag | Picnic Basket |
|---|---|---|
| Food slots | 3 | 9 |
| Eats by itself | No | Yes |
| Fits in the Tool Belt | No | Yes |

- **Eat** by holding right-click. It works the same as eating from your hand.
- **Open** it with sneak + right-click. In the inventory, right-click food onto it to put it in, and scroll over it to select a food.
- **Modes:** Selected, Sequential, Hunger, Saturation and Variety decide what you eat next.
- **The window** has a side panel with the modes and automatic eating. The button in the top right corner opens and closes it, and shows the mode. In the Selected mode it is the selected food.
- **Middle-click** a food slot in the window to lock it.
- **Locked slots**, golden apples and chorus fruit are only eaten by hand, in the Selected mode.
- **Automatic eating** starts at 7 shanks or less, which you can change in the window. It works from its slot in the Tool Belt. Without Curios it also works loose in your inventory.

### Potion Vial and Elixir

A Potion Vial holds 8 drinks of one potion, an Elixir 16. Timed effects last 50% longer from an Elixir.

- **Charge them** in a crafting grid with drinkable potions that are all the same, 1 charge each. You don't get the bottles back.
- **Empty them** by putting them alone in a crafting grid. The charges are lost.

### Mastery Tome

Turns 30 of your own experience levels into 5 item levels, with their perks. From level 40 on it gives 2, because high levels take far more XP.

1. Buy a **Blank Mastery Tome** from a Master [Gearsmith](#gearsmith-villager) for 1 echo shard. It can't be crafted.
2. Enchant it in an enchanting table with 15 bookshelves and 3 lapis. It takes all 30 levels.
3. In a smithing table, put the item in the middle and the **Mastery Tome** in the last slot, with no template.

It works on everything that levels up, but never goes past the top level of the item's material. Just below that level, the extra levels are lost, and a red line in the tooltip warns you.

### Ancient Tome

Holds one enchantment at **one level above its normal maximum**, such as Fortune IV or Sharpness VI.

- **Find it** by brushing: every suspicious block has a 3% chance to also hold one, with a brush of any level.
- **Use it** in an anvil for 10 levels. The item doesn't need the enchantment yet, but it has to fit and not conflict with another one.
- The enchantment is random. Curses, enchantments without levels such as Mending, and Depth Strider (III is already Minecraft's maximum) are never in it.

## Gearsmith villager

A villager without a job becomes a **Gearsmith** at a Card Station. They are not found in villages: only a player can make one.

| Level | You give | You get |
|---|---|---|
| Novice | 16 to 30 copper ingots | Crude Repair Kit, Tool Belt, Utility Toolkit, Quiver or Lunch Bag |
| Novice | 4 emeralds, or 3 to 7 emeralds | 8 to 16 raw copper, or 6 to 12 raw iron |
| Apprentice | 16 copper ingots | Upgrade Smithing Template |
| Apprentice | 4 amethyst shards, 8 to 28 emeralds, or 35 to 64 emeralds | 1 emerald, a rabbit's foot, or a phantom membrane |
| Journeyman | 20 emeralds + 10 slime balls | Torch or Step Assist Card |
| Expert | 20 emeralds + 1 diamond | Magnet or 3x3 Mining Card |
| Master | 24 emeralds | Level 15 to 20 diamond gear, or gear without tiers such as a bow |
| Master | 25 emeralds + a compass | A map to a Bastion Remnant or Ancient City |
| Master | 1 echo shard | Blank Mastery Tome |

- **"Or" in the table:** each Gearsmith has one of these trades, picked at random with its price.
- **The bastion map** marks a place in the Nether.
- **Prices** of the Novice's item, templates, cards, gear and maps are in the config section `gearsmith`. The game saves a villager's trades, so changes only count for trades it gets later.

## Changes to the world and vanilla items

- **Village blacksmith chests** can hold an Upgrade Smithing Template, see [Upgrade cards](#upgrade-cards).

- **Wandering traders** sell 1 Mastery Tome for 5 bottles o' enchanting and 1 echo shard, on top of their normal trades.
- **Gear in chests** and gear you catch while fishing already has a random level from 5 to 20, with its perks and enchantments. It never goes above the material's top level: copper gets 5 to 10. Stone and leather only go up to level 5, so they get 0 to 3. Chests from other mods count too if their loot table is in a `chests` folder. Mob drops and piglin trades have no levels.
- **Cards on found gear:** gear in chests has a 5% chance to have one upgrade card on it, if there is one that fits (`lootCardChance`). 3x3 Mining, Torch, Magnet and Step Assist can be in any chest, Auto Smelt in bastions, Void Filter in strongholds and End Cities, Elytra Flight in End Cities, Soulbound in Ancient Cities (Sniper too, but Minecraft puts no crossbows there). Gear from fishing never has one.
- **Dig sites are more common** in chunks that are not generated yet: trail ruins and desert wells 4 times, desert pyramids and ocean ruins 2 times.
- **The Warden** always drops 1 to 5 echo shards on top of its normal drops.
- **Potions** stack to 3, also splash and lingering ones.
- **Enchanting tables** keep the lapis you leave in them. Everyone who opens that table sees it, and breaking the table drops it.

## Recipes

Each group in brackets is one row of the crafting grid.

| Item | Recipe |
|---|---|
| 2 Upgrade Smithing Templates | [block of copper, copper ingot, block of copper] [copper ingot, Upgrade Smithing Template, copper ingot] [block of copper, copper ingot, block of copper] |
| Card Station | [copper ingot, Upgrade Smithing Template, copper ingot] [planks, smithing table, planks] [planks, planks, planks] |
| 3x3 Mining Card | [redstone, paper, redstone] [paper, diamond, paper] [redstone, paper, redstone] |
| 5x5 Mining Card | [block of redstone, paper, block of redstone] [diamond, 3x3 Mining Card, diamond] [block of redstone, paper, block of redstone] |
| Torch Card | [torch, paper, torch] [paper, block of coal, paper] [torch, paper, torch] |
| Magnet Card | [gold, redstone, iron] [lapis, diamond, lapis] [iron, redstone, gold] (ingots) |
| Elytra Flight Card | [phantom membrane, paper, phantom membrane] [paper, elytra, paper] [phantom membrane, paper, phantom membrane] |
| Skybound Core | [resin brick, nether star, resin brick] [dragon's breath, heavy core, dragon's breath] [resin brick, nether star, resin brick] |
| Creative Flight Card | Skybound Core with 8 echo shards around it |
| Crash Guard Card | [slime ball, paper, slime ball] [paper, iron helmet, paper] [slime ball, paper, slime ball] |
| Step Assist Card | [feather, paper, feather] [paper, rabbit's foot, paper] [feather, paper, feather] |
| Sniper Card | [echo shard, spyglass, echo shard] [paper, nether star, paper] [echo shard, paper, echo shard] |
| Soulbound Card | [echo shard, paper, echo shard] [paper, nether star, paper] [echo shard, paper, echo shard] |
| Potion Vial | [empty, diamond, empty] [glass, glass bottle, glass] [empty, glass, empty] |
| Elixir | [empty, nether star, empty] [gold, Potion Vial, gold] [empty, gold, empty] (ingots); keeps the vial's potion and charges |
| Crude Repair Kit | [empty, leather, empty] [iron, copper, iron] [iron, iron, iron] (ingots) |
| Repair Kit | [diamond, gold ingot, diamond] [iron ingot, Crude Repair Kit, iron ingot] [diamond, gold ingot, diamond]. Keeps the stored durability and name |
| Advanced Repair Kit | [diamond, echo shard, diamond] [netherite ingot, Repair Kit, netherite ingot] [diamond, echo shard, diamond]. Keeps the stored durability, name and Soulbound card |
| Lunch Bag | [leather, leather, leather] [copper, empty, copper] [copper, copper, copper] (ingots) |
| Picnic Basket | [iron, iron, iron] [iron, Lunch Bag, iron] [iron, diamond, iron] (ingots) |
| Tool Belt | [leather, iron, leather] [leather, chest, leather] [leather, iron, leather] (ingots) |
| Utility Toolkit | [copper, leather, copper] [leather, crafting table, leather] [copper, leather, copper] (ingots) |
| Quiver | [string, leather] [string, leather] [string, leather] |
| Guide book (needs GuideME) | Book + copper ingot, in any shape |

Everything except the guide book is also in the **Seasoned Gear** creative tab.

**Not craftable:** the Auto Smelt Card and Void Filter Card (chests, or a rare find with a level 40 fishing rod), the Advanced Crash Guard Card (End City chests), the Blank Mastery Tome (sold by a Master [Gearsmith](#gearsmith-villager)), the Mastery Tome (enchant a blank one, or buy one from a wandering trader) and the Ancient Tome (brushing).

**Made in place, without a recipe of their own:** charging a repair kit or a potion vial in a crafting grid, and putting a card, a workstation or a Mastery Tome on an item in a smithing table.

## Keys

| Key | What it does |
|---|---|
| **Sneak** (hold) | Vein Miner, Hedge Trimmer, Bark Stripper and Mass Shearing |
| **Sneak + scroll** (level 50 pickaxe or shovel) | Next or previous Vein Miner shape |
| **V** | Opens Tool Settings for the item in your hand. With an empty hand, Gear Settings: for the armor you wear and the shield in your offhand |
| **R** (hold) | Opens the Tool Belt menu |
| **Shift** (hold, with a bow or crossbow) | Opens the quiver menu |
| **X** (while gliding) | Rocket Boost: uses a rocket without stars from the quiver |
| **B** | Switches Night Vision on or off on the helmet you wear |
| **Z** (with the 3x3 or 5x5 Mining card) | Next mining size: 1x1, 3x3, 5x5. On QWERTZ keyboards this is the key marked Y |
| **H** (with a pickaxe) | Prospector: tells which ores are nearby |
| **N** | Switches Step Assist on or off on the boots you wear |
| **Left Alt** (in the air) | Windrunner |
| **Attack** (while blocking with a level 40 shield) | Shield Bash |
| **Right-click / left-click** (loaded Sniper crossbow) | Zooms in / shoots |
| **Right-click + scroll** (loaded Sniper crossbow) | Changes the zoom |
| **Ctrl** (hold, over an item) | Shows its perks and cards in the tooltip |
| **G** (over an item, needs GuideME) | Opens its guide page |

You can change V, R, X, Z, B, H, N, Left Alt and the quiver key in Options > Controls > Key Binds, under "Seasoned Gear". The **Vein Miner** key there starts empty. If you set it, it replaces Sneak for Vein Miner and Hedge Trimmer.

## Tool Settings

Press **V** to open it. It works for every item that has perks, and for other leveling items with an upgrade card that can be switched. The left side shows all perks in the order they unlock, the right side the upgrade cards. Point at a box to read what it does, and click it to switch it. The settings are saved on the item.

- **Green:** on. **Red:** off.
- **Blue:** always on, it has no switch.
- **Gray:** locked (with a padlock), or not in use, such as Swift Return without Loyalty. Pointing at it shows what it needs.

| Item | What you can switch |
|---|---|
| Pickaxe | Prospector, Vein Miner, Mineral Recovery, Motherlode, Silk Touch / Fortune, 3x3 Mining (with the 5x5 card: 1x1, 3x3 or 5x5), Auto Smelt, Void Filter, Magnet |
| Axe | Bark Stripper, Lumberjack, Reforestation, Void Filter, Magnet |
| Shovel | Column Clearer, Vein Miner, Silk Touch / Fortune, 3x3 Mining (with the 5x5 card: 1x1, 3x3 or 5x5), Auto Smelt, Void Filter, Magnet |
| Hoe | Area Harvest, Mass Planting, Cultivator, Bountiful Harvest, 3x3 Mining (with the 5x5 card: 1x1, 3x3 or 5x5), Void Filter, Magnet |
| Fishing rod | Deep Angler, Void Filter |
| Shears | Mass Shearing, Hedge Trimmer, Gentle Harvest, 3x3 Mining (with the 5x5 card: 1x1, 3x3 or 5x5), Void Filter, Magnet |
| Brush | Archaeologist's Eye |
| Sword | All five perks, Void Filter, Magnet |
| Spear | All four perks |
| Trident | Riptide / Loyalty, Magnet |
| Bow | Hunter's Mark, Ricochet, Void Filter, Magnet |
| Crossbow | Void Filter, Magnet. With both on it: Sniper / Multishot |
| Chestplate | Shockwave, Elytra Flight, Creative Flight |
| Boots | Lightfoot, Air Step, Windrunner, Step Assist |
| Helmet | Night Vision, Danger Sense |
| Leggings | Swift Stride |
| Shield | Shield Bash, Deflection |

For armor and shields the window is called Gear Settings. With an empty hand, the tabs on the left of it go through the armor you wear and the shield in your offhand. All five tabs are always there; the ones for empty slots and for gear without perks are faded and say so when you point at them.

## Tooltips

- A row of icons under the name shows the item's numbers with all bonuses added in, such as damage, mining speed, armor, draw time or bite time.
- Unlocked perks and installed cards have an icon too. The ones you can switch are colored when on and gray when off.
- Below that come the level, the XP and, when the item is ready, how to upgrade it.
- Durability is the last line: white, yellow under 25%, red under 10%.

## Commands

These need cheats or operator rights.

| Command | What it does |
|---|---|
| `/toolleveling xp add <amount>` | Gives XP to the item in your main hand |
| `/toolleveling level set <level>` | Sets its level, with the matching perks |
| `/toolleveling config list` | Shows every config value |
| `/toolleveling config get <name>` | Shows one value, its default and its description |
| `/toolleveling config set <name> <value>` | Changes it, for example `config set veinMinerSizes 4,8,16,24,32,40,48,56,64` |
| `/toolleveling config reset <name>` | Puts it back to the default |

To get an Ancient Tome: `/give @s toolleveling:ancient_tome[stored_enchantments={"minecraft:fortune":4}]`

## Config file

Each world has its own file, created the first time the world loads:

- **Normal game:** `.minecraft/saves/<world name>/syncedconfig/toolleveling-synced.toml`
- **Development project:** `run/saves/<world name>/syncedconfig/toolleveling-synced.toml`

Open it in any text editor. Every value has a description, and NeoForge reloads the file while the world is open. The commands above change the same values, and send them to all players right away. On a multiplayer server everyone uses the server's numbers.

| Section | What you can change there |
|---|---|
| `leveling` | XP for the first level, how fast it grows, the top level of each material |
| `otherGear` | Leveling of gear from other mods, wood, gold and so on: on/off, top level, blacklist |
| `perks` | The normal durability and speed bonuses |
| `upgrade` | The material and amount for each upgrade |
| `durability` | When the low durability warning and the broken state start |
| `veinMiner`, `outline`, `pickaxe` | Vein Miner levels, sizes, shapes, speed, block blacklist and hunger, the outline's brightness, pickaxe XP from ores and stone, the mining speed limit |
| `pickaxePerks` | The other five pickaxe perks: levels, chances, Prospector's radius, cooldown and cost |
| `lumberjack`, `barkStripper`, `forestry` | The axe perks |
| `shovel`, `hoe`, `shears`, `brush`, `fishingRod` | XP and perks of those tools |
| `sword` | XP, damage and swing speed of swords, spears and tridents, and Lifesteal |
| `swordPerks`, `spear`, `trident` | Their special perks |
| `bow`, `shield`, `armor` | XP and perks, and the step height of Step Assist (in `armor`) |
| `repairKit`, `quiver`, `lunchBox`, `toolBelt`, `utilityToolkit`, `potionVial` | The items |
| `enchantingTable`, `masteryTome`, `ancientTome`, `wanderingTrader` | Lapis storage, the tomes and the trader's price for one |
| `leveledLoot` | Random levels on gear from chests and fishing: on/off, lowest and highest level, highest level of stone and leather. Also the chance of an upgrade card on gear in chests |
| `cardStation` | What it costs to take a card off |
| `upgradeTemplate` | The chance of a template in village blacksmith chests |
| `gearsmith` | The Gearsmith's prices, and the level of its gear |
| `specialPerks` | On/off switches for special perks and cards, and a few card values |

**Too strong for a modpack?** Set a switch in `specialPerks` to `false`. Items keep what they unlocked, so turning it back on restores it.

| For | Switches |
|---|---|
| Pickaxe | `stoneSaverEnabled`, `prospectorEnabled`, `veinMinerEnabled`, `mineralRecoveryEnabled`, `deepMinerEnabled`, `motherlodeEnabled` |
| Shovel | `columnClearerEnabled` |
| Axe | `timberSaverEnabled`, `barkStripperEnabled`, `seedCollectorEnabled`, `lumberjackEnabled`, `reforestationEnabled`, `timberMasterEnabled` |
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
| Cards | `areaMiningEnabled`, `areaMining5x5Enabled`, `torchEnabled`, `autoSmeltEnabled`, `voidFilterEnabled`, `magnetEnabled`, `flightEnabled`, `creativeFlightEnabled`, `crashGuardEnabled`, `stepAssistEnabled`, `sniperEnabled`, `soulboundEnabled` |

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
| `loot_table/archaeology/ancient_discovery.json` | The Ancient Discovery treasure |
| `loot_table/gameplay/fishing_rare_finds.json` | The rare finds of Treasure Sense |
| `loot_table/entities/warden_echo_shards.json` | How many echo shards the Warden drops |
| `tags/block/hedge_trimmer_plants.json` | Small plants Hedge Trimmer cuts |
| `tags/block/area_mining_skips.json` | Blocks 3x3 Mining leaves alone, besides every block that holds something |
| `loot_table/gameplay/mineral_recovery.json` | What Mineral Recovery finds |
| `loot_table/gameplay/motherlode.json` | What Motherlode finds |
| `tags/block/pickaxe_xp_stone.json` | The stone that gives pickaxe XP, and that Stone Saver and Mineral Recovery work on |
| `tags/block/prospector_ores.json` | The ores Prospector detects (now: every ore, also from other mods) |
| `tags/block/motherlode_blocks.json` | The blocks that can hold a Motherlode treasure (now: deepslate) |
| `tags/item/bountiful_catch_fish.json` | Fish that Bountiful Catch doubles |
| `tags/item/rare_artifacts.json` | Items that Artifact Hunter makes likelier |
| `tags/item/protected_food.json` | Food that is never eaten automatically |
| `tags/item/tool_belt_items.json` | Extra items that fit the Tool Belt (now: spyglass, Utility Toolkit) |
| `tags/enchantment/no_ancient_tome.json` | Enchantments that are never in an Ancient Tome |

`data/minecraft/recipe/repair_item.json` replaces Minecraft's own crafting grid repair, so that it refuses leveled items.

How common the dig sites are is set by files in `data/minecraft/worldgen/`: a smaller `spacing` in `structure_set/` means more of a structure (keep it larger than `separation`), and a smaller `chance` in `placed_feature/desert_well.json` means more wells.

## Optional mods

### Curios

With [Curios](https://www.curseforge.com/minecraft/mc-mods/curios) installed:

- the Quiver and the Tool Belt each get their own slot. The Repair Kit and the Picnic Basket go inside the Tool Belt. A Totem of Undying in a belt also works when the belt is in the inventory,
- a Repair Kit in the Tool Belt also repairs items in Curios slots,
- the Soulbound Card also fits on items for Curios slots from other mods, such as rings and backpacks.

### GuideME

With [GuideME](https://www.curseforge.com/minecraft/mc-mods/guideme) installed, the mod has an in-game guide book with a page for every item.

- Craft it from a **book + copper ingot**, or use `/give @s guideme:guide[guideme:guide_id="toolleveling:guide"]`.
- Hover over a leveling item and press **G** to open its page.
- The guide shows the default numbers, also when you changed the config.

### Recipe viewer

[JEI](https://www.curseforge.com/minecraft/mc-mods/jei) or [EMI - Port Forward](https://www.curseforge.com/minecraft/mc-mods/pf-emi) is recommended, to look up crafting recipes and uses in the game.

## For developers

### Run it

1. Open the project in IntelliJ with **Java 25**. It is built on the NeoForge starter project with ModDevGradle, and the code is compiled against NeoForge 26.3.0.119.
2. Run the Gradle task `runClient`. It starts Minecraft with the mod.
3. Test in a **Survival** world with cheats on. Blocks broken in Creative don't drop, so they give no XP.
4. To make the mod's `.jar`, run the Gradle task `build`. The file appears in `build/libs/`.

For testing:

- `/toolleveling level set 36` gives the item in your hand a level right away.
- `/give @s minecraft:copper_pickaxe[damage=180]` gives a pickaxe that is almost broken.
- With `firstLevelXp` and `xpGrowth` both at 1.0, levels come very quickly.

### Libraries in `build.gradle`

The first two are for the optional mods. The last three are only for the test game: a recipe viewer, and Building Wands with the library it needs. None of them are packed into the mod.

```groovy
repositories {
    maven { url = "https://maven.theillusivec4.top/" }
    exclusiveContent {
        forRepository { maven { url = "https://api.modrinth.com/maven" } }
        filter { includeGroup "maven.modrinth" }
    }
}

dependencies {
    compileOnly "top.theillusivec4.curios:curios-neoforge:17.0.2+26.3:api"
    runtimeOnly "top.theillusivec4.curios:curios-neoforge:17.0.2+26.3"
    runtimeOnly "org.appliedenergistics:guideme:26.3.7-alpha"

    runtimeOnly "maven.modrinth:pf-emi:2.0.2+26.3+neoforge"
    runtimeOnly "maven.modrinth:building-wands:3.3.4_release_neoforge_26.3"
    runtimeOnly "maven.modrinth:cloth-config:26.3.159+neoforge"
}
```

Remove a `runtimeOnly` line to test without that mod. Curios and GuideME are listed as optional in `src/main/templates/META-INF/neoforge.mods.toml`.

### How the code is organized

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
| A guide page | A `.md` file in the `guide/` folder. Update the pages when you change a default number |

If you remove or rename a recipe type, delete its old `.json` recipe too. A leftover one stops worlds from loading.

### Java files

| File | What it does |
|---|---|
| `ToolLeveling.java` | The main class: registers everything |
| `ToolLevelingClient.java` | The client side of the main class: the in-game config screen |

**`config/`**

| File | What it does |
|---|---|
| `ToolConfig.java` | Every changeable value, with descriptions (becomes the config file) |
| `ClientConfig.java` | What is remembered on your own computer: the last Sniper zoom, whether the side panels of the Lunch Bag and Tool Belt windows are open, and whether the belt's food, its totem and the quiver's arrows are shown next to the hotbar (`config/toolleveling-client.toml`) |

**`mixin/`**

| File | What it does |
|---|---|
| `ItemStackMixin.java` | Other gear stops wearing at its broken point |
| `LivingEntityMixin.java` | Lets a Totem of Undying in the Tool Belt save the player |
| `VillagerMixin.java` | Gives a Gearsmith its trades when it reaches a level |
| `ContainerScreenAccessor.java` | Lets the Lunch Bag and Tool Belt windows get wider when their side panel opens |

These are the only changes inside Minecraft's own code. They are listed in `toolleveling.mixins.json`.

**`registry/`**

| File | What it does |
|---|---|
| `ModComponents.java` | Registers the item data stored on each item. Keep the old entries nothing uses any more, such as `step_progress` and `guardian`: older items need them to load |
| `ModCreativeTabs.java` | The "Seasoned Gear" creative tab |
| `ModBlocks.java` | Registers the Card Station block |
| `ModItems.java` | Registers all the mod's items and recipe types |
| `ModAttachments.java` | Registers the per-chunk lists of player-placed logs, shovel blocks, ores, stone, vines and cobwebs, the stone each player mined since the last XP from it, the pull of the Magnet card on items, and the lapis stored in enchanting tables |
| `ModMenus.java` | Registers the windows with item slots |
| `ModVillagers.java` | Registers the Gearsmith: its job block and profession |

**`tools/`**

| File | What it does |
|---|---|
| `ToolProgress.java` | The XP, level and perk data on each tool |
| `MobPush.java` | Knocks mobs back without damage, for Shield Bash and Shockwave |
| `ToolProgression.java` | All shared rules and numbers: tiers, levels, perks, upgrades, durability, tooltip |
| `ToolEvents.java` | Game events: XP, upgrade click, broken state, speed perk |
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

**`armor/`**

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

**`upgrade/`**

| File | What it does |
|---|---|
| `UpgradeSmithingRecipe.java` | The universal smithing recipe for upgrade cards |
| `UpgradeCards.java` | The list of cards and which items they fit. Add a line here for a new card |
| `CardTooltip.java` | The Ctrl text that explains each installed card. Add a line here for a new card too |
| `AnvilCombine.java` | Two of the same item in an anvil: keeps the higher level and the cards of both |
| `EnchantSwitch.java` | Silk Touch / Fortune on pickaxes and shovels, and Riptide / Loyalty on tridents: anvil step and the switch |
| `areamining/AreaMiner.java` | The 3x3 and 5x5 mining: which blocks break, durability, slowdown, choosing the pattern |
| `areamining/AreaMiningMode.java` | The patterns 1x1, 3x3 and 5x5: size, height, durability, and which one a tool uses |
| `areamining/AreaTiller.java` | The 3x3 and 5x5 cards on a hoe: tills the same square |
| `autosmelt/AutoSmelt.java` | Auto Smelt card: smelts the drops, furnace XP, toggle |
| `autosmelt/AutoSmeltLoot.java` | Puts the Auto Smelt card in bastion chests |
| `crashguard/CrashGuard.java` | Both Crash Guard cards: less damage from crashing while gliding |
| `crashguard/CrashGuardLoot.java` | Puts the Advanced Crash Guard card in End City chests |
| `flight/FlightEvents.java` | Elytra Flight: the on/off switch, stops gliding when broken or turned off |
| `magnet/Magnet.java` | Magnet card: which drops are pulled, instant collection for ranged kills, toggle |
| `magnet/MagnetPull.java` | The pull on one item or experience orb: how it flies, and when it stops |
| `sniper/Sniper.java` | Sniper card: straight arrows, the Sniper / Multishot switch, which items it fits |
| `sniper/SniperLoot.java` | Puts the Sniper card in Ancient City chests |
| `soulbound/Soulbound.java` | Soulbound card: keeps items on death, which items it fits, tooltip |
| `soulbound/SoulboundLoot.java` | Puts the Soulbound card in Ancient City chests |
| `stepassist/StepAssist.java` | Step Assist card: step height and the on/off switch |
| `torch/TorchPlacer.java` | Torch card: places the torch, durability cost |
| `voidfilter/VoidFilter.java` | Void Filter card: destroys selected drops, toggle |
| `voidfilter/VoidFilterData.java` | What the card saves on the tool: on/off and the selected items |
| `voidfilter/VoidFilterLoot.java` | Puts the Void Filter card in stronghold and End City chests |

**`client/`**

| File | What it does |
|---|---|
| `IronSwitch.java` | The on/off switch in the Tool Belt, Picnic Basket and Advanced Repair Kit windows |
| `ToolSettingsScreen.java` | The Tool Settings screen |
| `StatsTooltip.java` | The row of icons in every tooltip, including perks and cards |
| `RepairKitBar.java` | The green bar in the tooltip of the repair kits |
| `ClientEvents.java` | Tooltips, and the keys for Tool Settings, Vein Miner, Step Assist, Night Vision, Windrunner, Prospector and the mining size |
| `HotbarCounter.java` | Draws the counters next to the hotbar: arrows and food on the left, the Advanced Repair Kit and the totem on the right |
| `BlockOutline.java` | The block outline that the ore, log, leaf and brush outlines share |
| `areamining/AreaMiningScreen.java` | Area Mining Settings: choose 1x1, 3x3 or 5x5 |
| `areamining/AreaMiningOutline.java` | Shows the blocks 5x5 Mining will break |
| `areamining/AreaMiningCracks.java` | Pickaxes: breaking cracks on every block 3x3 or 5x5 Mining will break |
| `axe/BarkStripperOutline.java` | Shows the logs Bark Stripper will strip, with the same outline |
| `boots/BootsMovement.java` | Air Step and Windrunner themselves: the keys, the second jump and the dash |
| `brush/ArchaeologistsEye.java` | The outline around nearby suspicious blocks |
| `bow/HunterMarkOutline.java` | Draws the outline of Hunter's Mark |
| `bow/MobileArcher.java` | Mobile Archer: faster walking while drawing |
| `chestplate/GuardianHud.java` | Draws the Guardian shield above the XP level |
| `helmet/DangerSense.java` | Draws the outline of Danger Sense |
| `helmet/NightVisionClient.java` | Draws the helmet's Night Vision |
| `leggings/QuickClimb.java` | Quick Climb: the faster climbing |
| `lunchbox/LunchBoxScreen.java` | The window of an open bag or basket, with its side panel |
| `lunchbox/LunchBoxClient.java` | Scrolling over the bag or basket, and its tooltip |
| `lunchbox/LunchBoxHud.java` | The food counter left of the hotbar |
| `pick/VeinOutline.java` | Draws the outline around the blocks Vein Miner will mine |
| `pick/VeinShapeHud.java` | Changing the Vein Miner shape with the mouse wheel, and the panel that shows it |
| `quiver/QuiverHud.java` | The arrow counter left of the hotbar |
| `quiver/RocketHud.java` | The rockets left, above the hotbar while you glide |
| `repair/RepairKitScreen.java` | The window of the Advanced Repair Kit |
| `repair/RepairKitHud.java` | The durability counter right of the hotbar |
| `quiver/QuiverClient.java` | The Shift key, the Rocket Boost key, scrolling through the quiver's arrows, and its tooltip lines |
| `quiver/QuiverRadialScreen.java` | The quiver's radial menu |
| `shears/HedgeTrimmerOutline.java` | Shows the blocks Hedge Trimmer will cut, with the same outline |
| `shield/ShieldBashClient.java` | Notices the attack button while you block |
| `shield/ShieldPosition.java` | Holds the offhand shield lower while you don't block |
| `cardstation/CardStationScreen.java` | The window of the Card Station: the card buttons, and the panel about the selected card |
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
| `voidfilter/VoidFilterScreen.java` | The screen where you choose the items |

**`network/`**

| File | What it does |
|---|---|
| `ToolSettingPayload.java` | Tells the server you clicked a switch in Tool Settings |
| `boots/BootsMovePayload.java` | Tells the server you used Air Step or Windrunner |
| `helmet/ToggleNightVisionPayload.java` | Tells the server you pressed the Night Vision key |
| `lunchbox/LunchBoxPayload.java` | Tells the server which setting you changed |
| `pick/ProspectPayload.java` | Tells the server you pressed the Prospecting key |
| `pick/VeinKeyPayload.java` | Tells the server when you hold or release the Vein Miner key |
| `quiver/QuiverPayload.java` | Tells the server which arrow or rocket you picked in the quiver's radial menu |
| `quiver/RocketBoostPayload.java` | Tells the server you pressed the Rocket Boost key |
| `sniper/SniperShotPayload.java` | Tells the server that you left-clicked to shoot, and where you look |
| `bow/HunterMarkPayload.java` | Tells the archer which mob to outline (Hunter's Mark) |
| `shield/ShieldBashPayload.java` | Tells the server you used Shield Bash |
| `spear/ChargeRestartPayload.java` | Tells players nearby that Relentless Charge restarted a charge |
| `stepassist/ToggleStepAssistPayload.java` | Tells the server you pressed the Step Assist key |
| `sword/SwordRechargePayload.java` | Tells a player that Finishing Blow recharged their sword |
| `repair/RepairKitPayload.java` | Tells the server what you pressed in the window of the Advanced Repair Kit |
| `toolbelt/ToolBeltPayload.java` | Tells the server what you picked in the radial menu, that you open the basket or the Advanced Repair Kit in the belt, or that you switch the kit's counter |
| `toolkit/UtilityToolkitPayload.java` | Tells the server which workstation you selected |
| `voidfilter/VoidFilterPayload.java` | Tells the server which item you clicked |

**`repair/`**

| File | What it does |
|---|---|
| `RepairKitItem.java` | All three repair kits: stored durability, bar, tooltip and right-click repair in the inventory |
| `RepairKitChargeRecipe.java` | Crafting-grid recipe that charges the kit |
| `RepairKitUpgradeRecipe.java` | Recipes of the Repair Kit and the Advanced Repair Kit, keep what the kit before it had |
| `RepairKitSettings.java` | What the player set up on an Advanced Repair Kit: categories, mode, reserve, counter |
| `RepairKitMenu.java` | The slots and buttons of the Advanced Repair Kit's window, on the server |
| `CarriedKit.java` | A kit the player carries: loose, or inside a Tool Belt |
| `SafeRepairRecipe.java` | Minecraft's crafting grid repair, but it refuses items with XP, a level or a card |
| `RepairKitEvents.java` | Auto-repair: a loose kit repairs worn armor, a kit in the Tool Belt also held items and Curios items, the advanced kit with its own settings |

**`toolbelt/`**

| File | What it does |
|---|---|
| `ToolBeltItem.java` | The Tool Belt: what fits, putting tools and accessories in |
| `ToolBeltData.java` | What a belt saves: its tools, the Repair Kit, the Picnic Basket and the totem |
| `BeltTotem.java` | Lets a Totem of Undying in the belt save the player |
| `ToolBelts.java` | Finding the active belt and switching tools |
| `ToolBeltEvents.java` | A dropped belt with something in it never disappears |
| `ToolBeltMenu.java` | The slots of an open belt |

**`toolkit/`**

| File | What it does |
|---|---|
| `UtilityToolkitItem.java` | The Utility Toolkit: right-click, selecting, name |
| `ToolkitData.java` | What a Toolkit saves: workstations, the selected one, the Anvil's condition |
| `Workstation.java` | The list of workstations, with what unlocks them and their config switch |
| `ToolkitMenus.java` | Opens the workstations, checks that you still have the Toolkit, wears down the Anvil |
| `TrashCanMenu.java` | The slots of the Trash Can, and deleting what is left when it closes |

**`quiver/`**

| File | What it does |
|---|---|
| `QuiverItem.java` | The quiver: a bundle that only takes arrows and firework rockets |
| `QuiverEvents.java` | Bows shoot from the quiver, crossbows also its chosen rockets, picked-up arrows go into it |
| `RocketBoost.java` | The Rocket Boost key: flies with a rocket without stars from the quiver |

**`lunchbox/`**

| File | What it does |
|---|---|
| `LunchBoxItem.java` | Lunch Bag and Picnic Basket: putting food in, eating, settings, bar |
| `LunchBoxData.java` | What a bag or basket saves: food, locks, mode and settings |
| `FoodRules.java` | Which food fits, and which food is eaten next |
| `LunchBoxMenu.java` | The slots of an open bag or basket |
| `CarriedBox.java` | A bag or basket you carry: a normal item, or in the Tool Belt |
| `LunchBoxEvents.java` | Automatic eating |
| `LunchBoxUpgradeRecipe.java` | Crafting the Picnic Basket keeps the food and settings |

**`potion/`**

| File | What it does |
|---|---|
| `PotionFlaskItem.java` | Potion Vial and Elixir: charges, drinking, name, bar, tooltip |
| `ElixirUpgradeRecipe.java` | Crafting an Elixir from a Potion Vial, keeping its potion and charges |
| `PotionChargeRecipe.java` | Crafting-grid recipe that charges them with potions |

**`tome/`**

| File | What it does |
|---|---|
| `MasteryTomeRecipe.java` | The smithing recipe: item + Mastery Tome = 5 levels more (2 from level 40 on) |
| `AncientTome.java` | Ancient Tomes: making them, using them in an anvil, keeping the extra level |

**`enchanting/`**

| File | What it does |
|---|---|
| `StoredLapis.java` | The lapis stored in enchanting tables: saving, opening the window, dropping it when the table breaks |
| `LapisEnchantmentMenu.java` | The enchanting window that leaves the lapis in the table |
| `TomeEnchantmentMenu.java` | The enchanting window that can enchant a Blank Mastery Tome for 30 levels |

**`cardstation/`**

| File | What it does |
|---|---|
| `CardStationBlock.java` | The Card Station block: opens the window |
| `CardStationMenu.java` | Its slots and buttons: select a card on the gear, take it off, and the cost |

**`trading/`**

| File | What it does |
|---|---|
| `TraderTome.java` | The Mastery Tome at wandering traders |
| `GearsmithTrades.java` | Everything a Gearsmith sells, and the treasure map |

**`loot/`**

| File | What it does |
|---|---|
| `LeveledLoot.java` | Random levels on gear from chests and fishing: which loot tables, rolling the level |
| `TemplateLoot.java` | The Upgrade Smithing Template in village blacksmith chests |
| `LootCards.java` | Upgrade cards on gear from chests: the chance, and which card can be where |

**`command/`**

| File | What it does |
|---|---|
| `ConfigCommands.java` | Operator-only `/toolleveling config list / get / set / reset` |
| `ModCommands.java` | `/toolleveling xp add <amount>` and `/toolleveling level set <level>` |

**`compat/`**

| File | What it does |
|---|---|
| `ModCompat.java` | Checks if optional mods (Curios) are installed |
| `CuriosCompat.java` | Finds quivers, Tool Belts and damaged items in Curios slots, and keeps Soulbound items there (only used when Curios is installed) |
| `BeltSlotMigration.java` | Gives back Repair Kits and Picnic Baskets from the old Curios belt slots |

### Resource files

All under `src/main/resources/`. Every item has three files with its name: `assets/toolleveling/items/<name>.json` (which model to use), `assets/toolleveling/models/item/<name>.json` (the model) and `assets/toolleveling/textures/item/<name>.png` (the 16x16 texture). The Card Station is a block: it has `assets/toolleveling/blockstates/`, `models/block/` and `textures/block/` files, and drops itself through `data/toolleveling/loot_table/blocks/card_station.json`. The Quiver, Potion Vial and Elixir have a second model for when they are filled.

Two names in the files differ from the game: `lunch_box` is the Lunch Bag and `advanced_lunch_box` is the Picnic Basket.

| Path | What it is |
|---|---|
| `assets/toolleveling/lang/en_us.json` | Names of items, keys and config values |
| `assets/toolleveling/textures/gui/sprites/tooltip/` | The 9x9 tooltip icons |
| `assets/toolleveling/textures/gui/sprites/quiver/` | The 7x7 flight and star icons of the quiver's menu, and the dark rocket for the Rocket Boost cooldown |
| `assets/toolleveling/textures/gui/sprites/card_station/` | The card buttons of the Card Station window, and its small experience orb |
| `assets/toolleveling/textures/gui/sprites/slot/` | The icons of the empty Curios slots and the empty accessory slots of the Tool Belt |
| `assets/toolleveling/guideme_guides/`, `assets/toolleveling/guides/` | The GuideME guide |
| `data/toolleveling/` | Recipes, loot and tags, see [Data packs](#data-packs) |
| `data/toolleveling/recipe/card_upgrade.json`, `mastery_tome_smithing.json`, `repair_kit_charge.json`, `potion_charge.json` | Turn on the mod's own recipe types |
| `data/curios/`, `data/toolleveling/curios/` | The Curios slots, ignored without Curios |
| `data/minecraft/worldgen/` | More dig sites |
| `data/minecraft/tags/point_of_interest_type/acquirable_job_site.json` | Lets villagers look for a Card Station |
| `assets/toolleveling/textures/entity/` | The Gearsmith's clothes, for the villager and the zombie villager |
| `toolleveling.png` | The mod's logo |
