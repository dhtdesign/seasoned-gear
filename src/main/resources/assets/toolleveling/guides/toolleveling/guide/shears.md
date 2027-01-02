---
navigation:
  title: Shears
  icon: minecraft:shears
  position: 28
item_ids:
  - minecraft:shears
---

# Shears

<Row>
  <ItemImage id="minecraft:shears" scale="2" />
  <ItemImage id="minecraft:white_wool" scale="2" />
  <ItemImage id="minecraft:honeycomb" scale="2" />
</Row>

Shears level from 0 to 50. They accept upgrade cards and have no material tiers.

## Recycling in the crafting grid

Install the [Unraveling Card](card_unraveling.md) to turn wool into string and recover textile materials. Your shears stay in the grid and wear down. This gives no XP and leaves normal shearing unchanged.

## Earning XP

| Action | XP |
|---|---|
| Shearing a sheep | 3 per wool |
| Shearing a mooshroom or a bogged | 5 |
| Taking honeycomb from a beehive or bee nest | 3 per honeycomb |
| Cutting a natural leaf, vine or cobweb | 1 |

Leaves, vines and cobwebs that players placed give none. Grass, flowers and other small plants never give XP.

## Perks

* Levels 5, 15, 25 ...: **+50% durability**, twice as much as other tools.
* Levels 10, 20, 30 ...: **+20% cutting speed**.

| Level | Unlocks |
|---|---|
| 10 | <Color color="#B98CFF">Mass Shearing</Color> and <Color color="#B98CFF">Hedge Trimmer</Color>. Both get bigger at 20, 30, 40 and 50 |
| 30 | <Color color="#B98CFF">Gentle Harvest</Color> |
| 50 | <Color color="#B98CFF">Master Shearer</Color> |

Press <KeyBind id="key.toolleveling.tool_settings" /> while holding the shears to switch <Color color="#B98CFF">Mass Shearing</Color>, <Color color="#B98CFF">Hedge Trimmer</Color> and <Color color="#B98CFF">Gentle Harvest</Color> on or off. <Color color="#B98CFF">Master Shearer</Color> is always active.

## <Color color="#B98CFF">Mass Shearing</Color>

![Mass Shearing on](icons/mass_shearing_on.png) ![Mass Shearing off](icons/mass_shearing_off.png) Its icon in the tooltip: colored when on, gray when off.

* **Right-click** a sheep: shears that one, as always.
* **Sneak + right-click** a sheep: also shears the sheep around it, closest first.

| Shears level | Sheep at once | Distance |
|---|---|---|
| 10 | 3 | 2 blocks |
| 20 | 5 | 3 blocks |
| 30 | 8 | 4 blocks |
| 40 | 12 | 5 blocks |
| 50 | 16 | 6 blocks |

Only grown sheep with wool count. Each sheep gives its own wool and XP and costs durability. The sheep you click may be bare: then only the others are sheared.

## <Color color="#B98CFF">Hedge Trimmer</Color>

![Hedge Trimmer on](icons/hedge_trimmer_on.png) ![Hedge Trimmer off](icons/hedge_trimmer_off.png) Its icon in the tooltip: colored when on, gray when off.

Hold **Sneak** and cut a leaf, vine or cobweb: connected blocks of the same kind are cut too. If you set a <Color color="#B98CFF">Vein Miner</Color> key, hold that key instead.

It also works on small plants: short and tall grass, ferns, dry grass, bushes, leaf litter, petals, flowers, nether roots, seagrass and kelp. Different plants next to each other are cut together, so you can clear a whole meadow.

An outline shows the blocks that will be cut.

| Shears level | Blocks at once |
|---|---|
| 10 | 8 |
| 20 | 16 |
| 30 | 32 |
| 40 | 64 |
| 50 | 128 |

* Works on placed leaves too, for trimming hedges. Those give no XP.
* A tall plant counts as one block: both halves of tall grass, or a whole kelp from the sea floor to the top.
* Every block costs durability. It costs no hunger, except on Void. With little durability left, fewer blocks are outlined and cut.

The **Shear** button in the top right corner of Tool Settings chooses what the blocks drop. Click it to go to the next one:

| Button | Drops |
|---|---|
| **Shear** | What shears get: the grass, leaves or vines themselves |
| **Break** | What you get without shears: seeds from grass, saplings and sticks from leaves. Vines give nothing |
| **Void** | Nothing, everything is destroyed. Only with the [Void Filter Card](card_void_filter.md) |

It only counts for blocks you cut with <Color color="#B98CFF">Hedge Trimmer</Color>. Without holding **Sneak**, shears always shear.

On Void it cuts at most 64 blocks at once. Each extra block makes you hungrier, and you need more than 3 hunger shanks, the same as with <Color color="#B98CFF">Vein Miner</Color>.

## <Color color="#B98CFF">Gentle Harvest</Color>

![Gentle Harvest on](icons/gentle_harvest_on.png) ![Gentle Harvest off](icons/gentle_harvest_off.png) Its icon in the tooltip: colored when on, gray when off.

At **level 30** you can take honeycomb from beehives and bee nests without a campfire. The bees stay calm and inside.

## <Color color="#B98CFF">Master Shearer</Color>

![Master Shearer](icons/master_shearer_on.png) At **level 50** every sheep gives 1 or 2 extra wool: 2 to 5 instead of 1 to 3.

## With enchantments

| Shears | Speed on leaves and cobwebs | One wool block | Uses until broken |
|---|---|---|---|
| Level 0 | 15 | 0.25 s | 236 |
| Level 50 | 30 | 0.15 s | 831 |
| Level 0, Efficiency V, Unbreaking III | 41 | instant | 944 |
| Level 50, Efficiency V, Unbreaking III | 82 | instant | 3,324 |

Leaves are cut instantly at any level.

## Broken

At 2 uses left the shears can't cut or shear until you repair them.

## Upgrade cards

You can add these cards to shears:

* ![Unraveling](icons/unraveling.png) [Unraveling](card_unraveling.md)
* ![3x3 Mining](icons/area_mining_on.png) **<Color color="#FFAA00">3x3 Mining</Color>**
* ![5x5 Mining](icons/area_mining_5x5_on.png) **<Color color="#FFAA00">5x5 Mining</Color>**: from level 20
* ![Void Filter](icons/void_filter_on.png) **<Color color="#FFAA00">Void Filter</Color>**
* ![Magnet](icons/magnet_on.png) **<Color color="#FFAA00">Magnet</Color>**
* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**

See [Upgrade Cards](upgrades.md).
