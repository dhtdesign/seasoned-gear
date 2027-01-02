---
navigation:
  title: Auto Smelt
  icon: toolleveling:auto_smelt_card
  parent: upgrades.md
  position: 40
item_ids:
  - toolleveling:auto_smelt_card
---

# <Color color="#FFAA00">Auto Smelt Card</Color>

<ItemImage id="toolleveling:auto_smelt_card" scale="2" />

Blocks you break drop their smelted version: raw iron becomes iron ingots, sand becomes glass, cobblestone becomes stone.
Everything a furnace can smelt works, also items from other mods. It needs no fuel.

**Fits on:** any pickaxe or shovel, also from other mods.

![Auto Smelt on](icons/auto_smelt_on.png) ![Auto Smelt off](icons/auto_smelt_off.png) Its icon in the tooltip: colored when on, gray when off.

## How to get it

This card can't be crafted.

* **Bastion Remnant** in the Nether: each chest has a 10% chance.
* It can already be on gear in those chests, see [Cards on found gear](upgrades.md#cards-on-found-gear).
* A rare catch with a level 40 [Fishing Rod](fishing_rod.md).

## What you get

* **Fortune** counts first, then all the drops are smelted: 3 raw iron becomes 3 iron ingots.
* You also get the **experience** a furnace would have given for natural ores, sand, clay and other shovel blocks. Stone and blocks a player placed give none.
* The tool earns the same XP as without the card.
* Only blocks the tool is made for: a log broken with a pickaxe stays a log.

## What it costs

| Block | Extra durability |
|---|---|
| Stone and deepslate, because they drop as themselves | 1 for every 5 blocks |
| Sand that becomes glass | 1 for every 5 blocks |
| Ores, clay and everything else | None |

Unbreaking and <Color color="#B98CFF">Stone Saver</Color> don't reduce that.

**<Color color="#55FF55">Tip:</Color>** <Color color="#55FF55">if you need stone, use Silk Touch or pay the extra durability. Glass costs extra too. Use</Color> <Color color="#FFAA00">Auto Smelt</Color> <Color color="#55FF55">sparingly, and switch it off when you only want to dig.</Color>

## With other cards and perks

* **Silk Touch** wins: while it is active, nothing is smelted, and Tool Settings shows the card in gray as "Not in use". Switch Silk Touch off or swap to Fortune there to smelt again.
* Extra blocks from <Color color="#B98CFF">Vein Miner</Color>, <Color color="#FFAA00">3x3 Mining</Color>, <Color color="#FFAA00">5x5 Mining</Color> and <Color color="#B98CFF">Column Clearer</Color> are smelted too.
* The [Magnet Card](card_magnet.md) pulls the smelted items to you.
* The [Void Filter Card](card_void_filter.md) looks at the smelted item, so select stone instead of cobblestone.

## Switching it on and off

Hold the tool, press <KeyBind id="key.toolleveling.tool_settings" /> and click it in Tool Settings. It starts switched on.

## Installing and removing the card

<Recipe id="toolleveling:guide/card/auto_smelt_card/pickaxe" fallbackText="" />

<Recipe id="toolleveling:guide/remove/auto_smelt_card/pickaxe" fallbackText="" />

See [Card Station](upgrades.md#taking-a-card-off) for the removal cost and what the gear keeps.
