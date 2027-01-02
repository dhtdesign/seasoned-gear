---
navigation:
  title: 5x5 Mining
  icon: toolleveling:area_mining_5x5_card
  parent: upgrades.md
  position: 20
item_ids:
  - toolleveling:area_mining_5x5_card
---

# <Color color="#FFAA00">5x5 Mining Card</Color>

<ItemImage id="toolleveling:area_mining_5x5_card" scale="2" />

Mining one block also mines up to 24 blocks around it. Made for big tunnels.

**Fits on:** diamond and netherite pickaxes, shovels and hoes, and shears from level 20.

![5x5 Mining on](icons/area_mining_5x5_on.png) ![5x5 Mining off](icons/area_mining_5x5_off.png) Its icon in the tooltip: colored when on, gray when off. While the 3x3 pattern is chosen, you see the 3x3 icon.

## How to get it

<RecipeFor id="toolleveling:area_mining_5x5_card" />

This card requires 2 [Mastery Crystals](mastery_tome.md#mastery-crystals).

The recipe uses up a [3x3 Mining Card](card_3x3_mining.md). The tool itself doesn't need one. If it has the 3x3 card, this card replaces it.

## How it digs

* **Walls:** the 5x5 reaches 3 blocks above and 1 below the block you hit. Hit the block at eye level and the floor of your tunnel stays flat.
* **Floors and ceilings:** the 5x5 is centered on the block you hit.
* An outline shows which blocks will break.
* **Hoe:** tilling one block also tills the 5x5 around it.

[Which blocks break](card_3x3_mining.md#which-blocks-break) is the same as for <Color color="#FFAA00">3x3 Mining</Color>, and so are the rules for each tool.

## What it costs

* **Durability:** 1 for every extra block, so a full 5x5 costs 24 extra. Bring a [Repair Kit](repair_kit.md) on long digs.
* **Time:** 15% longer for each extra block. A full 5x5 takes 4.6 times as long as one block.

## Choosing the pattern

<Row gap="0">

![The Area Mining Settings window](images/area_mining_window.png)

<Column gap="0">

Hold the tool and press <KeyBind id="key.toolleveling.area_mining" /> to go from 1x1 (normal mining) to 3x3, 5x5 and back to 1x1.

You can also press <KeyBind id="key.toolleveling.tool_settings" /> and click **Mining** to choose one in this window:

* The **blue** square is the block you hit.
* The **dark** squares are the blocks that break with it.
* **Durability** is what one full swing costs.

Click a picture to choose it. The green one is in use.

The choice is saved on the tool, so two pickaxes can use different patterns.

</Column>

</Row>

## Installing and removing the card

<Recipe id="toolleveling:guide/card/area_mining_5x5_card/pickaxe" fallbackText="" />

<Recipe id="toolleveling:guide/remove/area_mining_5x5_card/pickaxe" fallbackText="" />

See [Card Station](upgrades.md#taking-a-card-off) for the removal cost and what the gear keeps.
