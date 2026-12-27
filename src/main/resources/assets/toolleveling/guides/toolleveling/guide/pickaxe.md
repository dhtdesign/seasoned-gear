---
navigation:
  title: Pickaxe
  icon: minecraft:diamond_pickaxe
  position: 10
item_ids:
  - minecraft:stone_pickaxe
  - minecraft:copper_pickaxe
  - minecraft:iron_pickaxe
  - minecraft:diamond_pickaxe
  - minecraft:netherite_pickaxe
---

# Pickaxe

<Row>
  <ItemImage id="minecraft:diamond_pickaxe" scale="2" />
  <BlockImage id="minecraft:diamond_ore" scale="2" />
</Row>

## Earning XP

* **Ores:** each item an ore drops is **2 XP**, so **Fortune counts**: a diamond ore that drops 3 diamonds gives 6 XP.
* **Natural stone:** every **20 blocks** you mine give **1 XP**. Stone, deepslate, granite, diorite, andesite, tuff, netherrack, basalt and blackstone all count together.

Ores and stone that a player placed give nothing.

**<Color color="#55FF55">Tip:</Color>** <Color color="#55FF55">use Fortune while you level up: more drops give more XP. Silk Touch also stops</Color> <Color color="#B98CFF">Mineral Recovery</Color> <Color color="#55FF55">and</Color> <Color color="#B98CFF">Motherlode</Color><Color color="#55FF55">.</Color>

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Levels 10, 20, 30 ...: +20% mining speed.
* Six special perks between level 5 and 50, see below.

## With enchantments

Perks and enchantments work together. For a netherite pickaxe:

| Pickaxe | Mining speed | Stone | Deepslate | Blocks until broken |
|---|---|---|---|---|
| Level 0 | 9 | 0.25 s | 0.5 s | 2,030 |
| Level 50 | 18 | 0.15 s | 0.25 s | 4,570 |
| Level 0, Efficiency V, Unbreaking III | 35 | 0.1 s | 0.15 s | 8,120 |
| Level 50, Efficiency V, Unbreaking III | 70 | 0.1 s | 0.1 s | 18,280 |

* **Efficiency** is added first, then the speed perk multiplies the total: (9 + 26) x 2 = 70.
* **Instant mining:** only **normal stone** can break instantly, and only with a **level 50** pickaxe while you have **Haste** from a beacon or potion.
  It also needs **Efficiency III** or higher to be fast enough. Everything else takes at least 0.1 s per block.
* **Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks.
* **<Color color="#B98CFF">Stone Saver</Color>** is not in the table: at level 45 and up, natural stone lasts another third longer.
* **Fortune** gives more drops and so more XP. A diamond ore gives 2 XP without it, and on average 2.7 with Fortune I, 3.5 with II and 4.4 with III.
* **Silk Touch** drops the ore block itself, which is 2 XP.

## Special perks

<Color color="#B98CFF">Stone Saver</Color> and <Color color="#B98CFF">Deep Miner</Color> are always active. The others have a switch in Tool Settings: press <KeyBind id="key.toolleveling.tool_settings" /> while holding the pickaxe.
Their icons in the tooltip are colored when on and gray when off. A broken pickaxe has no perks until you repair it.

| Perk | 5 | 15 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|
| <Color color="#B98CFF">Stone Saver</Color> | 5% | 10% | 15% | | 20% | | 25% | |
| <Color color="#B98CFF">Vein Miner</Color> | 4 blocks | 16 | 32 | 40 | 48 | 56 | 64 | All blocks |
| <Color color="#B98CFF">Prospector</Color> | | 4 blocks | 6 | | 8 | | 10 | |
| <Color color="#B98CFF">Mineral Recovery</Color> | | | | 0.5% | | 1% | | 1.5% |
| <Color color="#B98CFF">Deep Miner</Color> | | | | | | 25% | | 50% |
| <Color color="#B98CFF">Motherlode</Color> | | | | | | | | 0.05% |

"Natural" below means that no player placed the block.

### <Color color="#B98CFF">Stone Saver</Color>

![Stone Saver on](icons/stone_saver_on.png) ![Stone Saver off](icons/stone_saver_off.png) From **level 5**, each natural stone block has a chance to cost **no durability**: stone, deepslate, granite, diorite, andesite, tuff, netherrack, basalt and blackstone.
It works on top of Unbreaking, and every block of <Color color="#FFAA00">3x3 Mining</Color> is rolled separately.

### <Color color="#B98CFF">Prospector</Color>

![Prospector on](icons/prospector_on.png) ![Prospector off](icons/prospector_off.png) From **level 15**, press <KeyBind id="key.toolleveling.prospecting" /> with the pickaxe in your hand to learn **which ores are nearby**, for example "Nearby deposits: Diamond, Gold, Iron".

* It doesn't say where they are or how many. The names are always in alphabetical order.
* Ores a player placed don't count. Ores from other mods do.
* Each scan costs **2 durability**, also when it finds nothing. After that you wait **15 seconds**, also with another pickaxe.

### <Color color="#B98CFF">Mineral Recovery</Color>

![Mineral Recovery on](icons/mineral_recovery_on.png) ![Mineral Recovery off](icons/mineral_recovery_off.png) From **level 30**, natural stone in the **Overworld** sometimes drops a mineral as well:

| Mineral | Chance |
|---|---|
| Raw Copper | 35% |
| Raw Iron | 25% |
| Coal | 20% |
| Redstone Dust | 10% |
| Lapis Lazuli | 7% |
| Raw Gold | 3% |

### <Color color="#B98CFF">Deep Miner</Color>

![Deep Miner on](icons/deep_miner_on.png) ![Deep Miner off](icons/deep_miner_off.png) Normally you mine at 20% speed underwater, and at 20% while you don't stand on the ground: swimming, climbing or falling.
At **level 40** both become **40%**, at **level 50** **60%**. Aqua Affinity still takes the underwater penalty away completely. Mining Fatigue isn't reduced.

### <Color color="#B98CFF">Motherlode</Color>

![Motherlode on](icons/motherlode_on.png) ![Motherlode off](icons/motherlode_off.png) At **level 50**, natural **deepslate** at **Y 0 or lower** in the Overworld drops a treasure about once in 2,000 blocks. You hear a bell and see golden sparks.

| Treasure | Chance |
|---|---|
| Diamond | 30% |
| Emerald | 25% |
| Block of Raw Gold | 20% |
| Amethyst Shard | 15% |
| Echo Shard | 8% |
| Mastery Tome | 2% |

**<Color color="#B98CFF">Mineral Recovery</Color> and <Color color="#B98CFF">Motherlode</Color>** always come on top of the normal drop. They give no XP and cost no durability, and Fortune doesn't give more of them.
They don't work with Silk Touch, or on stone made by lava and water. <Color color="#FFAA00">Auto Smelt</Color>, <Color color="#FFAA00">Void Filter</Color> and <Color color="#FFAA00">Magnet</Color> work on what they find.

## <Color color="#B98CFF">Vein Miner</Color>

![Vein Miner on](icons/vein_miner_on.png) ![Vein Miner off](icons/vein_miner_off.png) Its icon in the tooltip: colored when on, gray when off. Hold **Ctrl** to see how many blocks it mines at once.

Hold **Sneak** while mining an ore to also mine the connected ores of the same kind. You can bind a different key
to <KeyBind id="key.toolleveling.vein_miner" /> in Controls.

| Level | 5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|---|---|
| Blocks at once | 4 | 8 | 16 | 24 | 32 | 40 | 48 | 56 | 64 | 64, all blocks |

* An outline shows every block that will be mined. You see ores through stone too, and of other blocks the visible parts.
  No outline means <Color color="#B98CFF">Vein Miner</Color> won't work right now, for example because you are too hungry or it is switched off.
* Every extra block gives its own drops (with Fortune or Silk Touch) and XP, uses durability and makes you hungrier.
* You need more than 3 hunger shanks. It also stops when you change tools, and before the pickaxe breaks.
* Blocks that hold something, such as chests and spawners, are left alone.

### All blocks and tunnels

<Row gap="0">

![The Vein Miner shapes](images/vein_miner_shapes.png)

<Column gap="0">

At **level 50** <Color color="#B98CFF">Vein Miner</Color> works on every block a pickaxe is made for. Hold **Sneak** and **scroll** to choose a shape. It is saved on the pickaxe.

This panel shows while you hold Sneak and look at a block. The shape with the yellow border is the chosen one. The shapes from left to right:

</Column>

</Row>

| Shape | What it mines | Blocks deep |
|---|---|---|
| Shapeless | Connected blocks of the same kind in front of you, the closest first | |
| 1x1 Tunnel | A straight line | 64 |
| 1x2 Tunnel | The block you hit (at eye level) and the one below it | 32 |
| Mining Tunnel | One block forward and one down each time, straight into the side you hit | 64 |
| Escape Tunnel | One block forward and one up each time, straight into the side you hit | 64 |
| 3x3 Tunnel | All around the block you hit. Needs the [3x3](card_3x3_mining.md) or [5x5 Mining Card](card_5x5_mining.md) | 7 |

* **Ores go first:** hit an ore and you mine its vein, whatever shape is chosen.
* Tunnels mine different kinds of blocks, also ores on the way, but nothing more than twice as hard as the block you hit.
* Only connected blocks are mined: a tunnel ends where it comes out in a cave. Dirt, gravel and other blocks a pickaxe isn't made for stay, and block the way.
* Hit a floor or ceiling to dig a shaft. The 1x2 shaft is the block you hit and the one in front of you. The Mining and Escape Tunnel go the way you are facing there.
* **Mining and Escape Tunnel** dig a single diagonal line. Clear the blocks around it, for example with <Color color="#FFAA00">3x3 Mining</Color>, to make stairs you can walk on.

## Tool Settings

<Row gap="0">

![The Tool Settings screen](images/tool_settings.png)

<Column gap="0">

Hold a pickaxe and press <KeyBind id="key.toolleveling.tool_settings" /> to open **Tool Settings**. Settings are saved on the pickaxe.

* **Left:** all perks, in the order they unlock. The green line shows how far your level has come.
* **Right:** upgrade cards, and the choice between **Silk Touch** and **Fortune**.
* **Point** at a box to read what it does. **Click** it to switch it.
* **Green** is on, **red** is off, **blue** is always on.
* **Gray** with a padlock is still locked: point at it to see how to get it.

All other items with perks have this window too. For armor, press the key with an **empty hand** while you wear it.

</Column>

</Row>

## Silk Touch and Fortune on one pickaxe

Enchant the pickaxe with one of them, then put it in an anvil with an enchanted book of the other (5 levels). Other enchantments on that book that fit are added too, for their normal price.
The pickaxe now holds both. Only one works at a time: switch between them in Tool Settings.
The tooltip shows the one that is switched out. Until the pickaxe has one of them, Enchant shows a padlock.

With **only Silk Touch**, you can switch it off and on there, for example to use <Color color="#FFAA00">Auto Smelt</Color>. The enchantment stays on the pickaxe, and the tooltip shows it as OFF.

## Upgrade cards

You can add these cards to any pickaxe:

* ![3x3 Mining](icons/area_mining_on.png) **<Color color="#FFAA00">3x3 Mining</Color>**
* ![5x5 Mining](icons/area_mining_5x5_on.png) **<Color color="#FFAA00">5x5 Mining</Color>**: diamond or netherite
* ![Torch](icons/torch.png) **<Color color="#FFAA00">Torch</Color>**
* ![Auto Smelt](icons/auto_smelt_on.png) **<Color color="#FFAA00">Auto Smelt</Color>**
* ![Void Filter](icons/void_filter_on.png) **<Color color="#FFAA00">Void Filter</Color>**
* ![Magnet](icons/magnet_on.png) **<Color color="#FFAA00">Magnet</Color>**
* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**

See [Upgrade Cards](upgrades.md).
