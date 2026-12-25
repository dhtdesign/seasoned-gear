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

## <Color color="#B98CFF">Harvest</Color>

![Harvest](icons/harvest.png) Its icon in the tooltip, with the size of the area. It shows from 3x3.

**Right-click a crop** to harvest the ripe crops and plant them again. The crop you click is the middle of the area:

| Hoe level | Area |
|---|---|
| 0 | 1 crop |
| 5 | 3x3 |
| 10 | 5x5 |
| 15 | 9x9 |

* Works on wheat, carrots, potatoes, beetroots and nether wart, and on most crops from other mods.
* Crops that are still growing are left alone.
* Replanting uses 1 seed (or carrot, potato, nether wart) per crop. It comes from that crop's drops, or from your inventory
  if it dropped none. Without any, the spot stays empty.
* One right-click costs 1 durability, however many crops it harvests.
* A stone hoe stops at level 5, so it reaches 3x3. A copper hoe stops at level 10, so 9x9 needs at least an iron hoe.

## <Color color="#B98CFF">Green Thumb</Color>

![Green Thumb](icons/green_thumb.png) Its icon in the tooltip, with the chance.

At **level 25** the hoe unlocks <Color color="#B98CFF">Green Thumb</Color>: every ripe crop you harvest has a **5% chance** to make a nearby crop grow by one stage.
Green sparkles show which one.

* The lucky crop is a random one that is still growing, up to 3 blocks away. Crops you just replanted count too.
* A full 9x9 harvest makes about 4 crops grow. Each crop grows at most once per harvest.
* It also works when you break ripe crops by hand.
* An iron hoe stops at level 20, so this needs a diamond hoe.

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Hoes get no mining speed perk. The harvest area above grows instead.

## With enchantments

Perks and enchantments work together. For a netherite hoe:

| Hoe | Mining speed | Carrots per crop | Harvests until broken |
|---|---|---|---|
| Level 0 | 9 | 2.7 | 2,030 |
| Level 50 | 9 | 2.7 | 4,570 |
| Level 0, Efficiency V, Fortune III, Unbreaking III | 35 | 4.4 | 8,120 |
| Level 50, Efficiency V, Fortune III, Unbreaking III | 35 | 4.4 | 18,280 |

* **Fortune** works on every crop in the area. The carrots are averages, and replanting takes 1 of them.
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
