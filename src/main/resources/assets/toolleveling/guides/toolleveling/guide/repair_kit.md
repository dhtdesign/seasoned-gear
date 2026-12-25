---
navigation:
  title: Repair Kit
  icon: toolleveling:repair_kit
  position: 70
item_ids:
  - toolleveling:repair_kit
  - toolleveling:crude_repair_kit
---

# Repair Kit

<ItemImage id="toolleveling:repair_kit" scale="2" />

The repair kit fixes your gear on the go. Fill it with ingots and gems, then use it to repair tools by hand.
Keep it anywhere in your inventory and it also repairs your armor when it gets low.

<RecipeFor id="toolleveling:repair_kit" />

## Crude Repair Kit

<ItemImage id="toolleveling:crude_repair_kit" scale="2" />

A cheap, worn-out kit for the early game. It holds only **100 points** and works **by hand only**: right-click it onto
damaged tools or armor in your inventory. It never repairs anything by itself and doesn't fit in a [Tool Belt](tool_belt.md).
It charges with the same items as the normal kit.

<RecipeFor id="toolleveling:crude_repair_kit" />

## Charging it

Put the kit in a crafting grid with ingots, gems or their storage blocks around it. You get the kit back with more repair points.
One item is used from each filled slot, so a full grid adds up to 8 items at once. The bar under the kit shows how full it is.

| Item | Points | Block |
| --- | --- | --- |
| Copper ingot | 1 | 9 |
| Iron ingot | 2 | 18 |
| Gold ingot | 3 | 27 |
| Emerald | 4 | 36 |
| Diamond | 8 | 72 |
| Netherite ingot | 32 | 288 |

A Repair Kit holds up to 1000 points, a Crude Repair Kit up to 100. **Points are never wasted:** if the items in the
grid are worth more than the room left in the kit, no result appears. Take some out or use smaller items.
A netherite block (288 points) never fits in a Crude Repair Kit.

## Repairing tools

Open your inventory, pick up the kit and **right-click** it onto a damaged tool (or pick up the tool and right-click
it onto the kit). The kit repairs it as far as its points allow, spending **1 point for every 25 durability**.
An iron ingot (2 points) is worth 50 durability. This works on any damaged item, including broken leveling items.

## Armor auto-repair

Only the normal Repair Kit does this. Every **20 seconds** the kit checks the armor you are wearing. When a piece is at **10%** durability or less,
the kit repairs it with the same points. If the kit runs out it repairs as much as it can and tells you it is empty.
With more than one kit, they are used one after the other.

## In a Tool Belt

Put the normal Repair Kit in its own slot in your [Tool Belt](tool_belt.md). Every **30 seconds** it then repairs everything at **10%** durability or less:
the items in your hands, your armor, items in Curios slots and the tools in the belt. Broken items go first.

A kit in your normal inventory also repairs the tools in the belt, after your armor.
