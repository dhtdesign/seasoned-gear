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

## <Color color="#B98CFF">Column Clearer</Color>

![Column Clearer on](icons/column_clearer_on.png) ![Column Clearer off](icons/column_clearer_off.png) Its icon in the tooltip: colored when on, gray when off.

At **level 30** the shovel unlocks <Color color="#B98CFF">Column Clearer</Color>: dig a block of natural sand or gravel and everything stacked on top
of it comes down at once, instead of falling block by block.

* Works on sand, red sand and gravel, also mixed in one column, up to 64 blocks high.
* Only natural blocks: the column stops at sand or gravel that a player placed, and at suspicious sand and gravel.
* Every block gives its normal drops and XP, and uses durability.
* Taller columns take longer: every block that comes down adds its digging time, so a column of 10 takes 10 times as long as one block.

Press <KeyBind id="key.toolleveling.tool_settings" /> while holding the shovel to open Tool Settings, where you switch <Color color="#B98CFF">Column Clearer</Color> on or off.

## <Color color="#B98CFF">Vein Miner</Color>

![Vein Miner on](icons/vein_miner_on.png) ![Vein Miner off](icons/vein_miner_off.png) Its icon in the tooltip: colored when on, gray when off. Hold **Ctrl** to see how many blocks it digs at once.

At **level 50** the shovel unlocks <Color color="#B98CFF">Vein Miner</Color>, the same as on a level 50 [pickaxe](pickaxe.md). Hold **Sneak** while digging to dig up to **64 blocks** at once.

* Hold **Sneak** and **scroll** to choose a shape: Shapeless, 1x1, 1x2, Mining Tunnel, Escape Tunnel, or 3x3 with the <Color color="#FFAA00">3x3 or 5x5 Mining Card</Color>.
* It digs everything a shovel is made for. Stone and other blocks stay, and block the way.
* **<Color color="#B98CFF">Column Clearer</Color>** and <Color color="#FFAA00">3x3 Mining</Color> do nothing while you dig with <Color color="#B98CFF">Vein Miner</Color>. Let go of Sneak to use them again.
* The sand and gravel above the hole falls down as usual.
* It has its own switch in Tool Settings.

## Silk Touch and Fortune on one shovel

Enchant the shovel with one of them, then put it in an anvil with an enchanted book of the other (5 levels). Other enchantments on that book that fit are added too, for their normal price.
The shovel now holds both. Only one works at a time: switch between them in Tool Settings.
The tooltip shows the one that is switched out. Until the shovel has one of them, Enchant shows a padlock.

With **only Silk Touch**, you can switch it off and on there, for example to use <Color color="#FFAA00">Auto Smelt</Color>. The enchantment stays on the shovel, and the tooltip shows it as OFF.

* **Silk Touch** gives you grass blocks, mycelium, podzol and whole clay blocks.
* **Fortune** gives more flint from gravel. At level III, every gravel block drops flint.

## Upgrade cards

You can add these cards to any shovel:

* ![3x3 Mining](icons/area_mining_on.png) **<Color color="#FFAA00">3x3 Mining</Color>**
* ![5x5 Mining](icons/area_mining_5x5_on.png) **<Color color="#FFAA00">5x5 Mining</Color>**: diamond or netherite
* ![Auto Smelt](icons/auto_smelt_on.png) **<Color color="#FFAA00">Auto Smelt</Color>**
* ![Void Filter](icons/void_filter_on.png) **<Color color="#FFAA00">Void Filter</Color>**
* ![Magnet](icons/magnet_on.png) **<Color color="#FFAA00">Magnet</Color>**
* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**

See [Upgrade Cards](upgrades.md).
