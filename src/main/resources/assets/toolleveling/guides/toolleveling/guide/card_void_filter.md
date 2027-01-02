---
navigation:
  title: Void Filter
  icon: toolleveling:void_filter_card
  parent: upgrades.md
  position: 50
item_ids:
  - toolleveling:void_filter_card
---

# <Color color="#FFAA00">Void Filter Card</Color>

<ItemImage id="toolleveling:void_filter_card" scale="2" />

Choose up to 9 kinds of items you don't want. When they drop, they are **destroyed for good**, so your inventory doesn't fill up with cobblestone or rotten flesh.

**Fits on:** any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or fishing rod, also from other mods.

![Void Filter on](icons/void_filter_on.png) ![Void Filter off](icons/void_filter_off.png) Its icon in the tooltip: colored when on, gray when off.

## How to get it

<RecipeFor id="toolleveling:void_filter_card" />

* **Stronghold** and **End City**: each chest has a 10% chance.
* It can already be on gear in those chests, see [Cards on found gear](upgrades.md#cards-on-found-gear).
* A rare catch with a level 40 [Fishing Rod](fishing_rod.md).

The card also unlocks the Trash Can in a [Utility Toolkit](utility_toolkit.md).

## Choosing the items

<Row gap="0">

![The Void Filter screen](images/void_filter.png)

<Column gap="0">

Hold the tool, press <KeyBind id="key.toolleveling.tool_settings" /> and click **Filter** in the top right corner to choose the items:

* **Add:** click an item in your inventory to pick up a copy, then click a filter slot. There is room for 9 kinds of items.
* **Remove:** right-click a filter slot.
* A **green border** in your inventory marks items that are already in the filter.
* The card starts **switched off**: click the switch at the top when your filter is ready.
* **Esc** goes back.

Hold **Ctrl** over the tool to see what it filters.

</Column>

</Row>

## What it destroys

Selected items that drop from:

* blocks you break and crops you harvest
* sheep, beehives and other animals you shear
* mobs you kill
* fish you catch

You still get all the XP, and it costs no extra durability.

## What is always safe

* Items in your inventory, and items you pick up from the ground.
* Enchanted and renamed items, and shulker boxes or bundles with something in them.
* Everything a killed player drops.
* The seeds a hoe needs: it replants first, so filtering seeds never stops the replanting.

## With other cards and perks

* It works on the extra blocks from <Color color="#B98CFF">Vein Miner</Color>, <Color color="#FFAA00">3x3 Mining</Color>, <Color color="#FFAA00">5x5 Mining</Color>, <Color color="#B98CFF">Lumberjack</Color>, <Color color="#B98CFF">Column Clearer</Color> and <Color color="#B98CFF">Hedge Trimmer</Color> too.
* It goes before the [Magnet Card](card_magnet.md), so destroyed items never fly to you.
* With [Auto Smelt](card_auto_smelt.md) on, select the smelted item: stone instead of cobblestone.
* On shears it adds **Void** to the drops button of [Hedge Trimmer](shears.md), which destroys everything <Color color="#B98CFF">Hedge Trimmer</Color> cuts. That works even with an empty filter or the filter switched off.

## Switching it on and off

Click the switch in the filter window, or the card in Tool Settings (<KeyBind id="key.toolleveling.tool_settings" />).

## Installing and removing the card

<Recipe id="toolleveling:guide/card/void_filter_card/pickaxe" fallbackText="" />

<Recipe id="toolleveling:guide/remove/void_filter_card/pickaxe" fallbackText="" />

See [Card Station](upgrades.md#taking-a-card-off) for the removal cost and what the gear keeps.
