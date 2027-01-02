---
navigation:
  title: Fishing Rod
  icon: minecraft:fishing_rod
  position: 27
item_ids:
  - minecraft:fishing_rod
---

# Fishing Rod

<Row>
  <ItemImage id="minecraft:fishing_rod" scale="2" />
  <ItemImage id="minecraft:cod" scale="2" />
  <ItemImage id="minecraft:nautilus_shell" scale="2" />
</Row>

Fishing rods level up too. They have no tiers and can't be upgraded: they level from 0 to 50.

## Earning XP

Every catch gives XP:

| Catch | XP |
|---|---|
| Fish | 12 |
| Junk | 3 |
| Treasure | 30 |
| Special treasure from Shipwreck Treasure or Treasure Sense | 50 extra per successful roll |

Pulling in a mob or an empty line gives none. Extra items from the perks below give XP too.

## Every level

* Levels 5, 15, 25 ...: **+50% durability**, twice as much as other items.
* Levels 10, 20, 30 ...: **+20% bite speed** and **+1 luck**.

![Bite time](icons/bite.png) **Bite time** in the tooltip is the average wait for a bite. It works together with Lure:
the perk shortens the wait that Lure leaves.

![Luck](icons/treasure.png) **Luck** works like Luck of the Sea and adds to it: more treasure (enchanted books, bows, name tags,
saddles, nautilus shells) and less junk.

| Rod | Average bite | Treasure chance |
|---|---|---|
| Level 0 | 20 s | 5% |
| Level 50 | 11.3 s | 21% |
| Level 0, Lure III, Luck of the Sea III | 10 s | 11% |
| Level 50, Lure III, Luck of the Sea III | 6.3 s | 28% |

The level 50 rows include <Color color="#B98CFF">Lure Master</Color> (see below).

Treasure only bites in **open water**: keep the 5x5 area around the bobber free of blocks, both in the water and above it.
Rain makes fish bite faster, and a roof over the water makes them slower.

**<Color color="#55FF55">Tip:</Color>** <Color color="#55FF55">fish in open water under the open sky, best while it rains. You then get treasure and the fastest bites.</Color>

## Special perks

These perks are always active. Only <Color color="#B98CFF">Deep Angler</Color> can be switched off: hold the rod and press <KeyBind id="key.toolleveling.tool_settings" />.

| Perk | Level 5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
|---|---|---|---|---|---|---|---|---|---|---|
| <Color color="#B98CFF">Quick Cast</Color> | -5% | | -10% | | -15% | | -20% | | -25% | |
| <Color color="#B98CFF">Bountiful Catch</Color> | | 5% | | 10% | | 15% | | 20% | | |
| <Color color="#B98CFF">Lure Master</Color> | | | | +10% | | +20% | | +30% | | |
| <Color color="#B98CFF">Deep Angler</Color> | | | | | | 2 blocks | | 3 blocks | | 4 blocks |
| <Color color="#B98CFF">Treasure Sense</Color> | | | | | | | | +25% | | +50% |
| <Color color="#B98CFF">Shipwreck Treasure</Color> | | | | | | | | | | 1% |

### <Color color="#B98CFF">Quick Cast</Color>

![Quick Cast](icons/quick_cast_on.png) The bobber flies to the water in less time and lands in the same place. The wait for a bite stays the same.

### <Color color="#B98CFF">Bountiful Catch</Color>

![Bountiful Catch](icons/bountiful_catch_on.png) A chance to catch **a second fish** of the same kind. Only for fish, not for junk or treasure.
The second fish gives its own XP and costs no durability.

### <Color color="#B98CFF">Lure Master</Color>

![Lure Master](icons/lure_master_on.png) Makes your treasure chance bigger, after all luck is counted: +30% turns a 20% chance into 26%.
Fish and junk get rarer to make room. It still needs open water.

### <Color color="#B98CFF">Deep Angler</Color>

![Deep Angler](icons/deep_angler_on.png) The bobber **sinks** up to 2, 3 or 4 blocks below the surface and fishes there. It stops higher up in shallow water,
and never goes so deep that open water stops counting. When a fish bites, the water splashes above it.
Catches also fly to you 25%, 50% or 75% faster. Mobs you hook are pulled as usual.

### <Color color="#B98CFF">Treasure Sense</Color>

![Treasure Sense](icons/treasure_sense_on.png) Opens three new kinds of loot, on top of the normal catch and without open water:

| Special loot | What's in it | Level 40 | Level 50 |
|---|---|---|---|
| Ocean ruins | One item from an ocean ruin chest | 1.25% | 1.5% |
| Buried treasure | One item from a buried treasure chest, maybe a Heart of the Sea | 0.63% | 0.75% |
| Rare find | An enchanted book, an <Color color="#FFAA00">Auto Smelt Card</Color> or a <Color color="#FFAA00">Void Filter Card</Color> | 0.63% | 0.75% |

It makes <Color color="#B98CFF">Shipwreck Treasure</Color> likelier too.

### <Color color="#B98CFF">Shipwreck Treasure</Color>

![Shipwreck Treasure](icons/shipwreck_treasure_on.png) At **level 50**, every catch has a **1% chance** (1.5% with <Color color="#B98CFF">Treasure Sense</Color>) to also bring up one random item from the
treasure chest of a shipwreck. That's mostly iron, emeralds, lapis and nuggets, and rarely a diamond, nautilus armor or the Coast armor trim.
It doesn't need open water.

## Broken

At 2 uses left the rod can't be cast until you repair it, and its special perks stop.

## Upgrade cards

You can add these cards to a fishing rod:

* ![Void Filter](icons/void_filter_on.png) **<Color color="#FFAA00">Void Filter</Color>**: also checks the extra items from the perks
* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**

See [Upgrade Cards](upgrades.md).
