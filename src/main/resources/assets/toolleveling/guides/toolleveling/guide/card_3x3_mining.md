---
navigation:
  title: 3x3 Mining
  icon: toolleveling:area_mining_card
  parent: upgrades.md
  position: 10
item_ids:
  - toolleveling:area_mining_card
---

# <Color color="#FFAA00">3x3 Mining Card</Color>

<ItemImage id="toolleveling:area_mining_card" scale="2" />

Mining one block also mines the 8 blocks around it, in a flat 3x3 square facing you. Good for clearing rooms, digging sand and tilling fields.

**Fits on:** any pickaxe, shovel or hoe from wood to netherite, and shears.

![3x3 Mining on](icons/area_mining_on.png) ![3x3 Mining off](icons/area_mining_off.png) Its icon in the tooltip: colored when on, gray when off.

## How to get it

<RecipeFor id="toolleveling:area_mining_card" />

A [Gearsmith](gearsmith.md) can sell it too, and it can already be [on gear in chests](upgrades.md#cards-on-found-gear).

## Which blocks break

* Only blocks your tool is made for. A pickaxe leaves the dirt between the stone.
* Only blocks up to **twice as hard** as the one you hit. Hit stone, and the ores in it break too, but obsidian stays.
* Suspicious sand and gravel, budding amethyst, spawners, rails and every block with an inventory are left alone. You can still mine those one by one.

The square follows the side you hit: hit a wall and it stands upright, hit the floor or ceiling and it lies flat.

## What it costs

* **Durability:** 1 for every extra block, so a full 3x3 costs 8 extra. Unbreaking does not help here, but the pickaxe's [Stone Saver](pickaxe.md) does.
* **Time:** 15% longer for each extra block that breaks. A full 3x3 takes 2.2 times as long as one block, which is still much faster than mining all 9.

Every extra block gives its normal drops and XP, and Fortune and Silk Touch work on all of them.

## On each tool

* **Pickaxe:** all the blocks that will break show cracks while you mine. While [Vein Miner](pickaxe.md) works, it takes over. At level 50 this card also gives it a 3x3 tunnel.
* **Shovel:** with [Column Clearer](shovel.md) on, the sand and gravel above all 9 blocks comes down. While <Color color="#B98CFF">Vein Miner</Color> works (level 50), it takes over, and this card gives it a 3x3 tunnel.
* **Hoe:** also **tills** a 3x3 with one click. Each extra block costs 1 durability, and blocks with something on top are skipped.
* **Shears:** cuts leaves, vines, cobwebs, wool and glow lichen. While [Hedge Trimmer](shears.md) works, it takes over.

## Switching it on and off

Hold the tool and press <KeyBind id="key.toolleveling.area_mining" />, or press <KeyBind id="key.toolleveling.tool_settings" /> and click it in Tool Settings. It starts switched on.

Want more? The [5x5 Mining Card](card_5x5_mining.md) replaces this card and keeps the 3x3 as a choice.

## Installing and removing the card

<Recipe id="toolleveling:guide/card/area_mining_card/pickaxe" fallbackText="" />

<Recipe id="toolleveling:guide/remove/area_mining_card/pickaxe" fallbackText="" />

See [Card Station](upgrades.md#taking-a-card-off) for the removal cost and what the gear keeps.
