---
navigation:
  title: Brush
  icon: minecraft:brush
  parent: tools.md
  position: 60
item_ids:
  - minecraft:brush
---

# Brush

<Row>
  <ItemImage id="minecraft:brush" scale="2" />
  <ItemImage id="minecraft:suspicious_sand" scale="2" />
  <ItemImage id="minecraft:suspicious_gravel" scale="2" />
</Row>

Brushes level up too. They have no tiers and can't be upgraded: they level from 0 to 50.
Look for suspicious sand and gravel in desert wells, desert pyramids, ocean ruins and trail ruins.

These places are more common than in normal Minecraft: trail ruins and desert wells 4 times, desert pyramids and ocean ruins 2 times.
This only counts for land that nobody has visited yet.

## Ancient Tomes

<ItemImage id="toolleveling:ancient_tome" /> Every suspicious block has a **3% chance** to also hold an [Ancient Tome](ancient_tome.md), with a brush of any level.
It raises an enchantment one level above its maximum.

## Earning XP

| Action | XP |
|---|---|
| Brushing out a suspicious block | 150 |
| A pottery sherd comes out | 75 extra |
| A smithing template comes out | 150 extra |

So a block with a pottery sherd gives 225 XP. Extra items from the perks below count too.

## Every level

* Levels 5, 15, 25 ...: **+50% durability**, twice as much as other tools.
* Levels 10, 20, 30 ...: **+20% brushing speed**.

| Brush | One block | Blocks until broken |
|---|---|---|
| Level 0 | 5 s | 62 |
| Level 50 | 2.5 s | 370 on average |
| Level 0, Unbreaking III | 5 s | 248 on average |
| Level 50, Unbreaking III | 2.5 s | 1,480 on average |

The level 50 rows include <Color color="#B98CFF">Careful Excavation</Color> (see below).

## Special perks

These perks are always active. Only <Color color="#B98CFF">Archaeologist's Eye</Color> can be switched off: hold the brush and press <KeyBind id="key.toolleveling.tool_settings" />.

| Perk | Level 10 | 20 | 30 | 40 | 50 |
|---|---|---|---|---|---|
| <Color color="#B98CFF">Careful Excavation</Color> | 10% | 20% | 30% | 40% | |
| <Color color="#B98CFF">Archaeologist's Eye</Color> | | 8 blocks | | 16 blocks | |
| <Color color="#B98CFF">Hidden Relics</Color> | | | 10% | 20% | |
| <Color color="#B98CFF">Artifact Hunter</Color> | | | | +20% | +40% |
| <Color color="#B98CFF">Ancient Discovery</Color> | | | | | 2% |

### <Color color="#B98CFF">Careful Excavation</Color>

![Careful Excavation](icons/careful_excavation_on.png) A chance that brushing out a block costs **no durability**. It works on top of Unbreaking.

### <Color color="#B98CFF">Archaeologist's Eye</Color>

![Archaeologist's Eye](icons/archaeologists_eye_on.png) While you hold the brush in either hand, suspicious sand and gravel within 8 blocks gets a **glowing outline**. From level 40 it reaches 16 blocks.
You see it through other blocks too, so it also finds buried ones.

### <Color color="#B98CFF">Hidden Relics</Color>

![Hidden Relics](icons/hidden_relics_on.png) A chance that **one more item** comes out of the block. It is picked from the same loot as the first one.

### <Color color="#B98CFF">Artifact Hunter</Color>

![Artifact Hunter](icons/artifact_hunter_on.png) Makes the chance of **rare artifacts** bigger: +40% turns a 10% chance into 14%.
Rare artifacts are smithing templates, music discs and sniffer eggs. Those are only found in trail ruins and warm ocean ruins, so it does nothing in other places.

The item is picked at the first stroke, so start brushing with this brush.

### <Color color="#B98CFF">Ancient Discovery</Color>

![Ancient Discovery](icons/ancient_discovery_on.png) At **level 50**, every suspicious block has a **2% chance** to also hold a treasure you can't brush up in any other way:

| Treasure | Share |
|---|---|
| <ItemImage id="minecraft:ancient_debris" /> Ancient Debris | 25% |
| <ItemImage id="minecraft:echo_shard" /> Echo Shard | 25% |
| <ItemImage id="toolleveling:mastery_tome" /> [Mastery Tome](mastery_tome.md) | 20% |
| <ItemImage id="minecraft:music_disc_otherside" /> Music Disc (otherside) | 15% |
| <ItemImage id="minecraft:heart_of_the_sea" /> Heart of the Sea | 10% |
| <ItemImage id="minecraft:enchanted_golden_apple" /> Enchanted Golden Apple | 5% |

## Broken

At 2 uses left the brush can't be used until you repair it, and its special perks stop.

## Upgrade cards

You can add this card to a brush:

* ![Soulbound](icons/soulbound.png) **[Soulbound](card_soulbound.md)**

See [Upgrade Cards](upgrades.md).
