---
navigation:
  title: Repair Kit
  icon: toolleveling:repair_kit
  position: 70
item_ids:
  - toolleveling:repair_kit
  - toolleveling:crude_repair_kit
  - toolleveling:advanced_repair_kit
---

# Repair Kit

Repair kits fix your gear on the go. Fill one with ingots and gems, then use it to repair tools and armor.
There are three, and each one is made from the one before.

## Crude Repair Kit

<ItemImage id="toolleveling:crude_repair_kit" scale="2" />

A cheap, worn-out kit for the early game. It stores only **2,500 durability** and works **by hand only**: right-click it onto
damaged tools or armor in your inventory. It never repairs anything by itself and doesn't fit in a [Tool Belt](tool_belt.md).
It charges with the same items as the other kits.

<RecipeFor id="toolleveling:crude_repair_kit" />

## Normal Repair Kit

<ItemImage id="toolleveling:repair_kit" scale="2" />

It stores **15,000 durability**. Use it by hand, or keep it anywhere in your inventory and it also repairs your armor when it gets low.
It fits in a [Tool Belt](tool_belt.md), where it repairs your other equipment too. Sneak + right-click in hand or right-click it in the open Tool Belt to open its charging window. It has no settings tabs.

<RecipeFor id="toolleveling:repair_kit" />

The Crude Repair Kit in the recipe passes on its stored durability and its name.

## Advanced Repair Kit

<ItemImage id="toolleveling:advanced_repair_kit" scale="2" />

The late-game kit. It stores **50,000 durability**, and you decide how it repairs your equipment.
Everything on this page about charging and repairing by hand works the same for it.

<RecipeFor id="toolleveling:advanced_repair_kit" />

The Repair Kit in the recipe passes on its stored durability, its name and its Soulbound card.

| | Crude | Normal | Advanced |
| --- | --- | --- | --- |
| Stores | 2,500 | 15,000 | 50,000 |
| Repairs by itself | No | Yes | Yes |
| Tool Belt slot | No | Yes | Yes |
| Interval in the Tool Belt | - | 30 seconds | 10 seconds |
| Threshold and order | - | Fixed | Your choice |

<Row gap="0">

![The Advanced Repair Kit window with the kit in the Tool Belt](images/advanced_repair_kit_settings.png)

<Column gap="0">

### Repair settings

**Right-click** the kit in the open [Tool Belt](tool_belt.md), or **sneak + right-click** with it in your hand. Then click **Settings** at the top.

* **Automatic repairs** at the bottom switches all of them on or off. **Counter** does the same for the number next to the hotbar.
* **Repairs** has three kinds of equipment: armor, held items and Tool Belt. Click one to switch its repairs on (green) or off (red). The top one is repaired first. Use the arrows to change the order.
* **The percentage** is the threshold: equipment is repaired at that durability or less. Click for the next value, **Shift** + click to go back, or scroll for steps of 5%.

Broken equipment always goes first, in the same order.

In the Tool Belt, as in this picture, all three kinds are repaired, every **10 seconds**.

</Column>

</Row>

<Row gap="0">

![The Advanced Repair Kit window with a loose kit](images/advanced_repair_kit_loose.png)

<Column gap="0">

### Loose in your inventory

A kit that isn't in your Tool Belt repairs only armor and the tools in your Tool Belt, every **30 seconds**.
**Held Items** is gray, because that needs the kit in the Tool Belt.

You can still change all settings. They stay on the kit when you put it in the belt.

</Column>

</Row>

### Repair modes

| Mode | What it does |
| --- | --- |
| Full Repair | Repairs to 100% |
| Maintenance | Repairs to 25 percentage points above the threshold, so Mending still has something to do |
| Emergency Repair | Repairs only broken equipment, to 25% |

### Emergency reserve

Keeps 500, 1,000, 2,500 or 5,000 durability for broken equipment. With a reserve of 1,000 and 1,200 left in the kit, normal
automatic repairs use only 200. Repairs by hand can use everything.

<Row gap="0">

![The Charging page](images/advanced_repair_kit_charging.png)

<Column gap="0">

### Charging in its window

Both normal and advanced kits open on the **Charging** page. Only the Advanced Repair Kit has a Settings tab. Put any mix of materials in the 9 slots and press **Charge**. It uses the most valuable items first, and only
whole items that fit. What is left goes back to you when you close the window.

Point at an item to see how much durability one gives, and the whole stack.

The green number is what **Charge** will add. Here that is 64 iron ingots (960), 64 copper ingots (320), 32 diamonds (6,400) and
1 netherite ingot (1,000): together 8,680.

</Column>

</Row>

<Row gap="0">

![The Charging page with an almost full kit](images/advanced_repair_kit_charging_full.png)

<Column gap="0">

### When the kit is full

**Nothing here fits** means that every item in the slots would add more than there is room for. This kit has room for 120 more,
and a diamond adds 200. Smaller items, such as iron or copper ingots, would still fit.

### Messages

In the chat, the kit warns you when its stored durability drops below 10%, when it reaches the emergency reserve and when it is empty.
In its window you can also turn on a message for every repaired item, or switch all of them off.

</Column>

</Row>

<Row gap="0">

![The counter of the Advanced Repair Kit](images/repair_kit_counter.png)

<Column gap="0">

### Counter

While the kit is in your Tool Belt, a counter right of the hotbar shows what is left in it: green, yellow at 25% or less, red below 10%, and
dark red when it is empty. You can switch it off in the kit's window.

</Column>

</Row>

## Charging it

Put the kit in a crafting grid with ingots, gems or their storage blocks around it. You get the kit back with more stored durability.
One item is used from each filled slot, so a full grid adds up to 8 items at once. The bar under the kit shows how full it is.

| Item | Durability | Block |
| --- | --- | --- |
| Copper ingot | 5 | 45 |
| Nether quartz | 10 | 40 |
| Iron ingot | 15 | 135 |
| Amethyst shard | 20 | 80 |
| Gold ingot | 30 | 270 |
| Emerald | 50 | 450 |
| Diamond | 200 | 1,800 |
| Netherite ingot | 1,000 | 9,000 |
| Nether Star | 5,000 | No vanilla block |

A Repair Kit stores up to **15,000** durability, a Crude Repair Kit up to **2,500**, an Advanced Repair Kit up to **50,000**. **Nothing is ever wasted:** if the items in the
grid are worth more than the room left in the kit, no result appears. Take some out or use smaller items.
A Crude Repair Kit can accept diamond blocks and netherite ingots if there is enough room. A Nether Star or netherite block never fits. Existing worlds may need their saved capacity and material values updated in the synced config. Screenshots above show the earlier capacity values.

## Custom charging materials

Operators can add vanilla and modded items as charging materials without editing the config file.

* `/seasonedgear repairkit add minecraft:bone 10` adds bones, worth 10 durability each.
* `/seasonedgear repairkit set minecraft:bone 25` changes the value.
* `/seasonedgear repairkit remove minecraft:bone` disables the material.
* `/seasonedgear repairkit list` shows the current materials and values, including storage blocks.
* `/seasonedgear repairkit reset` restores the default materials, removing custom entries and overrides.

Use registered item IDs and a positive value up to 1,000,000. Automatic block values follow their material unless overridden by Set. Removing a block disables it even if the material still works. Changes are saved and apply to all three kits; their capacities do not change.

## Repairing tools

Open your inventory, pick up the kit and **right-click** it onto a damaged tool (or pick up the tool and right-click
it onto the kit). The kit repairs it as far as it can. **1 stored durability repairs exactly 1 durability**, so repairing 137
durability takes 137 from the kit. This works on any damaged item, including broken leveling items.

## Armor auto-repair

This is how the normal Repair Kit works. Every **30 seconds** the kit checks the armor you are wearing. When a piece is at **10%** durability or less,
the kit repairs it from the same stored durability. If the kit runs out it repairs as much as it can and tells you it is empty.
With more than one kit, they are used one after the other.

## In a Tool Belt

Put the normal Repair Kit in its own slot in your [Tool Belt](tool_belt.md). Every **30 seconds** it then repairs everything at **10%** durability or less:
the items in your hands, your armor, items in Curios slots and the tools in the belt. Broken items go first.

A kit in your normal inventory also repairs the tools in the belt, after your armor.

## Kits from older versions

Older kits had repair points. Each point is now **25 stored durability**. A kit can hold more than the new limit this way: you can use all of it,
but you can't charge the kit until it is below the limit again.

## Upgrade cards

* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**: the normal and the Advanced Repair Kit. You keep the kit when you die

You can't put this card on a Crude Repair Kit.

If you carry the kit in a [Tool Belt](tool_belt.md), put the card on the belt instead. You then keep the belt and everything in it.

How to get and use the card: [Soulbound](card_soulbound.md).

The Advanced Repair Kit recipe uses four Shulker Shells in the corners instead of diamonds, alongside two Echo Shards, two Netherite Ingots and the normal Repair Kit. See [Permanent utility upgrades](upgrades.md).
