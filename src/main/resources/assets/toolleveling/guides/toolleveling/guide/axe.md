---
navigation:
  title: Axe
  icon: minecraft:diamond_axe
  parent: tools.md
  position: 20
item_ids:
  - minecraft:stone_axe
  - minecraft:copper_axe
  - minecraft:iron_axe
  - minecraft:diamond_axe
  - minecraft:netherite_axe
---

# Axe

<Row>
  <ItemImage id="minecraft:diamond_axe" scale="2" />
  <BlockImage id="minecraft:oak_log" scale="2" />
</Row>

## Earning XP

Axes earn **1 XP per log from a naturally grown tree**. Logs that players placed give no XP, so log farms of
placed blocks don't work.

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Levels 10, 20, 30 ...: +20% chopping speed.

| Level | Special perk | What it does |
|---|---|---|
| 5 | <Color color="#B98CFF">Timber Saver</Color> | Natural logs sometimes cost no durability |
| 10 | <Color color="#B98CFF">Bark Stripper</Color> | Strips connected logs together |
| 20 | <Color color="#B98CFF">Seed Collector</Color> | Leaves sometimes drop a second sapling |
| 30 | <Color color="#B98CFF">Lumberjack</Color> | Fells the whole tree |
| 40 | <Color color="#B98CFF">Reforestation</Color> | Replants the tree |
| 50 | <Color color="#B98CFF">Timber Master</Color> | Natural logs sometimes drop one more log |

You can switch <Color color="#B98CFF">Bark Stripper</Color>, <Color color="#B98CFF">Lumberjack</Color> and <Color color="#B98CFF">Reforestation</Color> on or off in Tool Settings: press <KeyBind id="key.toolleveling.tool_settings" /> while holding the axe. The other perks are always active.

## With enchantments

Perks and enchantments work together. For a netherite axe:

| Axe | Chopping speed | One log | Logs until broken |
|---|---|---|---|
| Level 0 | 9 | 0.35 s | 2,030 |
| Level 50 | 18 | 0.2 s | 4,570 |
| Level 0, Efficiency V, Unbreaking III | 35 | 0.1 s | 8,120 |
| Level 50, Efficiency V, Unbreaking III | 70 | instant | 18,280 |

* **Efficiency** is added first, then the speed perk multiplies the total: (9 + 26) x 2 = 70.
* **Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks.
* **<Color color="#B98CFF">Timber Saver</Color>** is not in the table. At 25% it makes natural logs cost a quarter less, so the axe lasts a third longer on trees.
* **Fortune** gives more saplings, sticks and apples from the leaves <Color color="#B98CFF">Lumberjack</Color> clears.

## <Color color="#B98CFF">Lumberjack</Color>

![Lumberjack on](icons/lumberjack_on.png) ![Lumberjack off](icons/lumberjack_off.png) Its icon in the tooltip: colored when on, gray when off.

At **level 30** the axe unlocks <Color color="#B98CFF">Lumberjack</Color>: chop one log of a natural tree and the whole tree comes down.

* Only natural trees with natural leaves, so your log house is safe. Stripped trees count too, as long as they still have their leaves.
* The tree's leaves are cleared too and drop saplings, sticks and apples at normal Minecraft chances. Fortune on the axe raises them.
* Every log still gives XP and uses durability.
* Logs and leaves in spawn protection or someone else's claim stay.
* Bigger trees take longer to chop: each extra log adds 13% of one log's time.

## <Color color="#B98CFF">Bark Stripper</Color>

![Bark Stripper on](icons/bark_stripper_on.png) ![Bark Stripper off](icons/bark_stripper_off.png) Its icon in the tooltip: colored when on, gray when off.

From **level 10** the axe can strip several connected logs at once:

* **Sneak** and look at a log: an outline shows the logs that will be stripped.
* **Sneak + right-click**: strips all of them.
* **Right-click** without sneaking: strips one log, as always.

| Axe level | Logs at once |
|---|---|
| 0 to 9 | 1 |
| 10 | 8 |
| 20 | 16 |
| 30 | 32 |
| 40 | 64 |
| 50 | 128 |

* The logs must be the same block and touch each other's sides. Oak logs and oak wood are different blocks.
* Works on tree logs and placed logs, also from other mods. Every log keeps its direction.
* Each log costs 1 durability and gives no XP. With little durability left, fewer logs are outlined and stripped, so the axe never breaks halfway.
* Logs in someone else's claim are skipped, even if the outline shows them.
* With the material for the next tier in your offhand, sneak + right-click on a maxed axe upgrades it and strips nothing.

## <Color color="#B98CFF">Timber Saver</Color>

![Timber Saver on](icons/timber_saver_on.png) ![Timber Saver off](icons/timber_saver_off.png) From **level 5**, each natural log has a chance to cost **no durability**. <Color color="#B98CFF">Lumberjack</Color>'s logs are rolled one by one. It works on top of Unbreaking.

| Axe level | Chance |
|---|---|
| 5 | 5% |
| 15 | 10% |
| 25 | 15% |
| 35 | 20% |
| 45 | 25% |

## <Color color="#B98CFF">Seed Collector</Color>

![Seed Collector on](icons/seed_collector_on.png) ![Seed Collector off](icons/seed_collector_off.png) From **level 20**, when natural leaves drop a sapling, there is a chance of **one more** of the same kind. It works on leaves <Color color="#B98CFF">Lumberjack</Color> clears and on leaves you break with the axe. Sticks and apples stay the same.

| Axe level | Chance |
|---|---|
| 20 | 10% |
| 30 | 20% |
| 40 | 30% |
| 50 | 40% |

## <Color color="#B98CFF">Reforestation</Color>

![Reforestation on](icons/reforestation_on.png) ![Reforestation off](icons/reforestation_off.png) At **level 40**, a tree you fell with <Color color="#B98CFF">Lumberjack</Color> is **replanted** where it stood.

* Chop the **lowest log**. If you start higher up, the stump is still in the way and nothing is planted.
* It uses the saplings the tree dropped first, then the ones in your inventory. It never makes free ones.
* A 2x2 trunk needs 4 saplings. With too few, nothing is planted and the saplings drop as normal.
* It needs soil the sapling can grow on, and a place where you are allowed to build. Mangroves usually stand on roots instead of soil, so those are not replanted.
* It costs no durability.

**<Color color="#55FF55">Tip:</Color>** <Color color="#55FF55">keep a few saplings of the tree in your inventory, 4 for a 2x2 trunk. Not every tree drops enough to replant itself.</Color>

## <Color color="#B98CFF">Timber Master</Color>

![Timber Master on](icons/timber_master_on.png) ![Timber Master off](icons/timber_master_off.png) At **level 50**, every natural log has a **10%** chance to drop one more log. That log costs no durability and gives no XP. Placed logs and <Color color="#B98CFF">Bark Stripper</Color> don't count.

## Upgrade cards

You can add these cards to any axe:

* ![Void Filter](icons/void_filter_on.png) **[Void Filter](card_void_filter.md)**
* ![Magnet](icons/magnet_on.png) **[Magnet](card_magnet.md)**
* ![Soulbound](icons/soulbound.png) **[Soulbound](card_soulbound.md)**

See [Upgrade Cards](upgrades.md).
