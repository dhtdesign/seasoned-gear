---
navigation:
  title: Hoe
  icon: minecraft:diamond_hoe
  position: 27
item_ids:
  - minecraft:stone_hoe
  - minecraft:copper_hoe
  - minecraft:iron_hoe
  - minecraft:diamond_hoe
  - minecraft:netherite_hoe
---

# Hoe

<Row>
  <ItemImage id="minecraft:diamond_hoe" scale="2" />
  <ItemImage id="minecraft:wheat" scale="2" />
  <ItemImage id="minecraft:carrot" scale="2" />
</Row>

## Earning XP

Hoes earn **1 XP per ripe crop** they harvest, by right-click or by breaking it. Crops that aren't ripe give no XP.

## <Color color="#B98CFF">Area Harvest</Color>

![Area Harvest on](icons/harvest_on.png) ![Area Harvest off](icons/harvest_off.png) Its icon in the tooltip. It shows from 3x3.

**Right-click a crop** to harvest the ripe crops. The crop you click is the middle of the area:

| Hoe level | Area |
|---|---|
| 0 | 1 crop |
| 4 | 3x3 |
| 8 | 5x5 |
| 20 | 9x9 |
| 30 | 11x11 |

* Works on wheat, carrots, potatoes, beetroots and nether wart, and on most crops from other mods.
* Crops that are still growing are left alone.
* The soil stays empty, until your hoe has <Color color="#B98CFF">Mass Planting</Color> (level 6). Then every harvested crop is planted again.
* One right-click costs 1 durability, however many crops it harvests.
* Switched off in Tool Settings (V), a right-click harvests only the crop you click.
* A stone hoe stops at level 5, so it reaches 3x3. A copper hoe stops at level 10, so it reaches 5x5. 9x9 needs at least an iron hoe, and 11x11 a diamond hoe.

## <Color color="#B98CFF">Mass Planting</Color>

![Mass Planting on](icons/mass_planting_on.png) ![Mass Planting off](icons/mass_planting_off.png) Its icon in the tooltip.

From **level 6** it does two things:

* **Replanting:** every crop you harvest with a right-click is planted again, over the whole harvested area. It uses 1 seed (or carrot,
  potato, nether wart) per crop, from that crop's drops, or from your inventory if it dropped none. Without any, the spot stays empty.
* **Planting:** hold seeds in your offhand and **sneak + right-click farmland** to plant a whole square. The block you click is the middle.

| Hoe level | 6 | 10 | 25 | 35 |
|---|---|---|---|---|
| Area | 3x3 | 5x5 | 9x9 | 11x11 |

* Works with the same crops as <Color color="#B98CFF">Area Harvest</Color>. Nether wart needs soul sand.
* Planting uses 1 seed per crop: from your offhand first, then the same seeds from your inventory. It stops when they run out.
* Spots that are taken or can't grow the crop are skipped.
* One planting click costs 1 durability and gives no XP.
* Switched off in Tool Settings (V), harvested crops aren't replanted either.

## <Color color="#B98CFF">Seed Saver</Color>

![Seed Saver](icons/seed_saver_on.png) Its icon in the tooltip.

From **level 10**, every crop you harvest with a right-click has a chance to be replanted **without using a seed**. You then keep everything it dropped.
It works together with <Color color="#B98CFF">Mass Planting</Color>, which does the replanting. With that switched off, it does nothing.

| Hoe level | 10 | 20 | 30 | 40 | 50 |
|---|---|---|---|---|---|
| Chance | 5% | 10% | 15% | 20% | 25% |

## <Color color="#B98CFF">Green Thumb</Color>

![Green Thumb](icons/green_thumb.png) Its icon in the tooltip.

At **level 25** the hoe unlocks <Color color="#B98CFF">Green Thumb</Color>: every ripe crop you harvest has a **5% chance** to make a nearby crop grow by one stage.
Green sparkles show which one.

* The lucky crop is a random one that is still growing, up to 3 blocks away. Crops you just replanted count too.
* A full 11x11 harvest makes about 6 crops grow. Each crop grows at most once per harvest.
* It also works when you break ripe crops by hand.
* An iron hoe stops at level 20, so this needs a diamond hoe.

## <Color color="#B98CFF">Soil Keeper</Color>

![Soil Keeper](icons/soil_keeper_on.png) Its icon in the tooltip.

From **level 30**, you often **don't trample farmland** when you land on it. Hold the hoe in either hand.

| Hoe level | 30 | 40 | 50 |
|---|---|---|---|
| Chance | 50% | 75% | 100% |

* It only stops you, not other players or mobs.
* It costs no durability. A broken hoe doesn't protect the soil.

## <Color color="#B98CFF">Cultivator</Color>

![Cultivator on](icons/cultivator_on.png) ![Cultivator off](icons/cultivator_off.png) Its icon in the tooltip.

From **level 40**, hold bone meal in your offhand and **sneak + right-click a growing crop** to fertilize a whole square.

| Hoe level | 40 | 45 | 50 |
|---|---|---|---|
| Area | 3x3 | 5x5 | 7x7 |

* Each crop uses 1 bone meal from your offhand and grows as much as it normally would.
* Ripe crops, and crops that bone meal doesn't work on (nether wart), are skipped.
* One click costs 1 durability and gives no XP.

## <Color color="#B98CFF">Bountiful Harvest</Color>

![Bountiful Harvest on](icons/bountiful_harvest_on.png) ![Bountiful Harvest off](icons/bountiful_harvest_off.png) Its icon in the tooltip.

At **level 50**, every ripe crop has a **10% chance** to drop one more: 1 wheat, carrot, potato, beetroot or nether wart, never seeds.

* A full 11x11 harvest gives about 12 more crops.
* Fortune doesn't raise it, and it gives no extra XP.
* It also works when you break ripe crops by hand.

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Hoes get no mining speed perk. The harvest area above grows instead.

## With enchantments

Perks and enchantments work together. For a netherite hoe:

| Hoe | Mining speed | Carrots per crop | Harvests until broken |
|---|---|---|---|
| Level 0 | 9 | 2.7 | 2,030 |
| Level 50 | 9 | 2.8 | 4,570 |
| Level 0, Efficiency V, Fortune III, Unbreaking III | 35 | 4.4 | 8,120 |
| Level 50, Efficiency V, Fortune III, Unbreaking III | 35 | 4.5 | 18,280 |

* **Fortune** works on every crop in the area. The carrots are averages, and replanting takes 1 of them, unless <Color color="#B98CFF">Seed Saver</Color> plants it for free. <Color color="#B98CFF">Bountiful Harvest</Color> adds 0.1 at level 50.
* **Efficiency** adds 26 mining speed at any level, for leaves, hay, moss and other blocks a hoe is made for. Harvesting crops is instant anyway.
* **Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks.

## Upgrade cards

You can add these cards to any hoe:

* ![3x3 Mining](icons/area_mining_on.png) **<Color color="#FFAA00">3x3 Mining</Color>**
* ![5x5 Mining](icons/area_mining_5x5_on.png) **<Color color="#FFAA00">5x5 Mining</Color>**: diamond or netherite
* ![Void Filter](icons/void_filter_on.png) **<Color color="#FFAA00">Void Filter</Color>**
* ![Magnet](icons/magnet_on.png) **<Color color="#FFAA00">Magnet</Color>**
* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**

See [Upgrade Cards](upgrades.md).
