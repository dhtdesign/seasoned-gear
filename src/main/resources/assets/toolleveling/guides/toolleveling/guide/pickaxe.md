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

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Levels 10, 20, 30 ...: +20% mining speed.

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
* **Fortune** gives more drops and so more XP. A diamond ore gives 2 XP without it, and on average 2.7 with Fortune I, 3.5 with II and 4.4 with III.
* **Silk Touch** drops the ore block itself, which is 2 XP.

## Vein Miner

![Vein Miner on](icons/vein_miner_on.png) ![Vein Miner off](icons/vein_miner_off.png) Its icon in the tooltip: colored when on, gray when off. The number next to it is how many ores it mines at once.

Diamond and netherite pickaxes unlock Vein Miner in steps:

| Level | Ores mined at once |
|---|---|
| 24 | 4 |
| 28 | 8 |
| 32 | 16 |
| 36 | 32 |

Hold **Sneak** while mining an ore to also mine the connected ores of the same kind. You can bind a different key
to <KeyBind id="key.toolleveling.vein_miner" /> in Controls.

* While you hold the key and look at an ore, a white outline shows every ore that will be mined, also behind stone.
  No outline means Vein Miner won't work right now, for example because you are too hungry or it is switched off.
* Only ores, only the same kind as the one you broke.
* Every extra ore drops its items (with Fortune), gives XP and uses durability.
* Each extra ore makes you hungrier, and you need more than 3 hunger shanks to vein mine.

## Tool Settings

Hold a pickaxe and press <KeyBind id="key.toolleveling.tool_settings" /> to open **Tool Settings**. There you switch
**Vein Miner** and some upgrade cards on or off, and pick between **Silk Touch** and **Fortune**. Settings are saved on the pickaxe.
Click a name or its icon to switch it: a colored icon is on, a gray one is off.
Anything the pickaxe hasn't unlocked yet has a padlock on its icon: point at it to see how to get it.

![The Tool Settings screen](images/tool_settings.png)

## Void Filter

![Void Filter on](icons/void_filter_on.png) ![Void Filter off](icons/void_filter_off.png) Its icon in the tooltip: colored when on, gray when off.

With the **Void Filter Card** on your pickaxe, drops you don't want, such as cobblestone, are **destroyed for good** as you mine.
In Tool Settings, click **Filter** in the top right corner to choose them:

![The Void Filter screen](images/void_filter.png)

* **Add:** click an item in your inventory to pick up a copy, then click a filter slot. There is room for 9 kinds of items.
* **Remove:** right-click a filter slot.
* A **green border** in your inventory marks items that are already in the filter.
* The filter starts **switched off**: click the switch at the top when your list is ready.

Items already in your inventory are never touched. See [Upgrade Cards](upgrades.md) for where to find the card and all its rules.

## Silk Touch and Fortune on one pickaxe

Enchant the pickaxe with one of them, then put it in an anvil with an enchanted book of the other (5 levels). Other enchantments on that book that fit are added too, for their normal price.
The pickaxe now holds both. Only one works at a time: switch between them in Tool Settings.
The tooltip shows the one that is switched out. Until the pickaxe has both, Enchant shows a padlock.

## Upgrade cards

You can add these cards to any pickaxe: **3x3 Mining**, **Torch**, **Auto Smelt**, **Void Filter**, **Magnet** and **Soulbound**. See [Upgrade Cards](upgrades.md).
