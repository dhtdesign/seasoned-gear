---
navigation:
  title: Shovel
  icon: minecraft:diamond_shovel
  position: 25
item_ids:
  - minecraft:stone_shovel
  - minecraft:copper_shovel
  - minecraft:iron_shovel
  - minecraft:diamond_shovel
  - minecraft:netherite_shovel
---

# Shovel

<Row>
  <ItemImage id="minecraft:diamond_shovel" scale="2" />
  <BlockImage id="minecraft:sand" scale="2" />
  <BlockImage id="minecraft:gravel" scale="2" />
</Row>

## Earning XP

Shovels earn **1 XP per natural block** they dig: dirt, grass, sand, gravel, clay, mud and so on. Blocks that players placed give no XP, and neither do thin snow layers.

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Levels 10, 20, 30 ...: +20% digging speed.

## With enchantments

Perks and enchantments work together. For a netherite shovel:

| Shovel | Digging speed | Dirt or sand | Blocks until broken |
|---|---|---|---|
| Level 0 | 9 | 0.1 s | 2,030 |
| Level 50 | 18 | 0.1 s | 4,570 |
| Level 0, Efficiency V, Unbreaking III | 35 | 0.1 s | 8,120 |
| Level 50, Efficiency V, Unbreaking III | 70 | 0.1 s | 18,280 |

* **Efficiency** is added first, then the speed perk multiplies the total: (9 + 26) x 2 = 70.
* **Instant only with Haste:** a shovel needs at least 0.1 s per block, even with Efficiency V. With **Haste** from a beacon or potion
  it can dig instantly.
  Extra speed still helps in water, in the air and on harder blocks.
* **Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks.

## Column Clearer

![Column Clearer on](icons/column_clearer_on.png) ![Column Clearer off](icons/column_clearer_off.png) Its icon in the tooltip: colored when on, gray when off.

At **level 30** the shovel unlocks Column Clearer: dig a block of natural sand or gravel and everything stacked on top
of it comes down at once, instead of falling block by block.

* Works on sand, red sand and gravel, also mixed in one column, up to 64 blocks high.
* Only natural blocks: the column stops at sand or gravel that a player placed, and at suspicious sand and gravel.
* Every block gives its normal drops and XP, and uses durability.
* Taller columns take longer: every block that comes down adds its digging time, so a column of 10 takes 10 times as long as one block.

Press <KeyBind id="key.toolleveling.tool_settings" /> while holding the shovel to open Tool Settings, where you switch Column Clearer on or off.

## Upgrade cards

You can add these cards to any shovel: **3x3 Mining**, **5x5 Mining** (diamond or netherite), **Auto Smelt**, **Void Filter**, **Magnet** and **Soulbound**. See [Upgrade Cards](upgrades.md).
