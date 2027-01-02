---
navigation:
  title: Utility Toolkit
  icon: toolleveling:utility_toolkit
  position: 73
item_ids:
  - toolleveling:utility_toolkit
---

# Utility Toolkit

<ItemImage id="toolleveling:utility_toolkit" scale="2" />

Carry up to **10 workstations** in one item and use them anywhere, without placing a block. A new Toolkit has the Crafting Table.
It has no levels and no durability.

<RecipeFor id="toolleveling:utility_toolkit" />

## Controls

| Action | Result |
| --- | --- |
| Right-click | Open the selected workstation |
| Sneak + right-click | Choose a workstation |
| Scroll over the Toolkit in your inventory | Select the next workstation |
| Hold **Ctrl** over the Toolkit | List every workstation, locked ones too |

<Row gap="0">

![The Utility Toolkit window](images/utility_toolkit_window.png)

<Column gap="0">

Click a workstation to select it and close the menu. The one with the yellow edge is what right-click opens. Dark ones with a padlock are still locked: point at one to see how to unlock it.

The Toolkit remembers your choice, and its name shows it, like *Utility Toolkit (Loom)*.

</Column>

</Row>

## Unlocking workstations

<Row gap="0">

![Installing a Smithing Table in the Toolkit](images/utility_toolkit_upgrade.png)

<Column gap="0">

In a smithing table, put an [Upgrade Smithing Template](upgrades.md) in the first slot, the Toolkit in the middle and the workstation block in the last slot.
The Trash Can has no block: use a <Color color="#FFAA00">Void Filter Card</Color> instead. The template and the block or card are used up. Install them in any order, each one once. The Toolkit's own Smithing Table can upgrade the Toolkit too.

</Column>

</Row>

| Workstation | Unlock with |
| --- | --- |
| Crafting Table | Always included |
| Stonecutter | <ItemImage id="minecraft:stonecutter" /> |
| Loom | <ItemImage id="minecraft:loom" /> |
| Cartography Table | <ItemImage id="minecraft:cartography_table" /> |
| Smithing Table | <ItemImage id="minecraft:smithing_table" /> |
| Grindstone | <ItemImage id="minecraft:grindstone" /> |
| Anvil | <ItemImage id="minecraft:anvil" /> |
| Ender Chest | <ItemImage id="minecraft:ender_chest" /> |
| [Fletching Table](minecraft_changes.md#fletching-table) | <ItemImage id="minecraft:fletching_table" /> |
| Trash Can | <ItemImage id="toolleveling:void_filter_card" /> |

The blocks work like the real ones, with the same recipes and XP costs, also from other mods.

<Recipe id="toolleveling:guide/toolkit/stonecutter" fallbackText="" />

<Recipe id="toolleveling:guide/toolkit/loom" fallbackText="" />

<Recipe id="toolleveling:guide/toolkit/cartography_table" fallbackText="" />

<Recipe id="toolleveling:guide/toolkit/smithing_table" fallbackText="" />

<Recipe id="toolleveling:guide/toolkit/grindstone" fallbackText="" />

<Recipe id="toolleveling:guide/toolkit/anvil" fallbackText="" />

<Recipe id="toolleveling:guide/toolkit/ender_chest" fallbackText="" />

<Recipe id="toolleveling:guide/toolkit/fletching_table" fallbackText="" />

<Recipe id="toolleveling:guide/toolkit/trash_can" fallbackText="" />

## The Smithing Table

<Row gap="0">

![The Toolkit's Smithing Table with worn armor on the left and stored templates on the right](images/toolkit_smithing_window.png)

<Column gap="0">

The Toolkit's Smithing Table has more slots than the real one.

**Left:** the armor you wear and your offhand. Shift + click a piece to upgrade it. Shift + click the result to put it back on.

**Right:** a storage for smithing templates: armor trims, the Netherite Upgrade and the [Upgrade Smithing Template](upgrades.md).

</Column>

</Row>

Each kind of template has one slot for up to one stack. The first two slots are only for the Netherite Upgrade and the Upgrade Smithing Template, so those are always at the top. Below them there is always one free slot for the next kind, up to 32 slots.

| Action | Result |
| --- | --- |
| Shift + click a template in your inventory | Store it |
| Click a stored template | Use 1: it goes into the first slot |
| Right-click a stored template | Take the stack |
| Shift + click a stored template | Move the stack to your inventory |

A template you didn't use goes back to the storage when you close the window.
The templates are saved in the Toolkit. If it burns or despawns, they are gone too.

## The Anvil

<Row gap="0">

![Enchanting a worn chestplate in the Toolkit's Anvil, with the other armor on the left](images/toolkit_anvil_window.png)

<Column gap="0">

It has the same slots on the left as the Toolkit's Smithing Table: the armor you wear and your offhand.

Shift + click a piece to repair, enchant or rename it. Shift + click the result to put it back on.

A piece with Curse of Binding goes to your inventory instead, because you couldn't take it off again.

</Column>

</Row>

### It wears down

Each use has a 12% chance to damage it, like a real anvil: Anvil, Chipped Anvil, Damaged Anvil, broken. Hold **Ctrl** over the Toolkit to see its condition.
When it breaks, the Toolkit goes back to the Crafting Table and keeps everything else. Install a new Anvil to use it again.
Only an undamaged Anvil can be installed.

## The Ender Chest

Opens your own Ender Chest, the same one as every Ender Chest block. Its items are not in the Toolkit.
If you put the Toolkit in there, the window closes, and you need a real Ender Chest or another Toolkit to get it back.

## The Trash Can

<Row gap="0">

![A protected sword in the Trash Can window](images/trash_can_window.png)

<Column gap="0">

Deletes items you don't want. Put them in its 27 slots, by hand or with Shift + click. You can take them out again as long as the window is open.
**Closing the Trash Can permanently deletes everything left inside.** This also happens if you die or disconnect.

**Protect gear**, the button at the top, is on at first: then tools, weapons, armor, anything else with durability, and accessories like the Tool Belt can't go in.
Gear that is already in the Trash Can when you switch it on goes back to your inventory. The Toolkit remembers your choice. Pointing at protected gear says so.

</Column>

</Row>

With the button off it takes everything, also enchanted, renamed and filled items. Only the Toolkit you opened it with is stuck in its slot until you close the window.
You get no experience or anything else for deleted items.

The <Color color="#FFAA00">Void Filter Card</Color> that unlocks it can be crafted: see [Void Filter](card_void_filter.md).

## Good to know

* The window closes when you drop the Toolkit. Items in it go back to your inventory, or fall on the ground if it is full. Only the Trash Can deletes them.
* The Toolkit fits in a tool slot of the [Tool Belt](tool_belt.md), so you can pick it from the radial menu.
* The Toolkit takes the ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>** card: see [Soulbound](card_soulbound.md).
