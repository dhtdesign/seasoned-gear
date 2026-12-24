---
navigation:
  title: Tool Belt
  icon: toolleveling:tool_belt
  position: 71
item_ids:
  - toolleveling:tool_belt
---

# Tool Belt

<ItemImage id="toolleveling:tool_belt" scale="2" />

Carries **8 tools** and swaps them with the one in your hand. It takes tools, weapons and other equipment you hold,
also from other mods, and several of the same kind. It doesn't take armor or another Tool Belt.

<RecipeFor id="toolleveling:tool_belt" />

## Controls

| Action | Result |
| --- | --- |
| Hold <KeyBind id="key.toolleveling.tool_belt" />, point at a tool and let go | Swap it with the tool in your hand |
| Hold <KeyBind id="key.toolleveling.tool_belt" /> and let go in the middle | Change nothing |
| Hold <KeyBind id="key.toolleveling.tool_belt" /> and click the middle | Open the belt |
| Sneak + right-click with the belt in your hand | Open the belt |
| Right-click a tool onto the belt in your inventory (or the belt onto a tool) | Put it in |

![The Tool Belt window](images/tool_belt_window.png)

## The radial menu

Each part shows a tool with its level, its durability and, if you renamed it, its name. Point at one to see more in the middle.
**Red** tools are broken. A **yellow edge** marks what is in your hand. You can keep walking while the menu is open.

![The Tool Belt radial menu](images/tool_belt_menu.png)

## Swapping

The tool you select swaps with the item in your hand, in the hotbar slot you are holding. So keep the tools you use most in your hotbar,
and swap one of them for a tool you need less often.

* A tool that came out of the belt goes back to its own place. If that place is taken, the two tools trade places.
* A tool that was never in the belt trades places with the one you select.
* With an empty hotbar slot in your hand, the tool just goes there.
* **Empty Hand** puts the tool you hold into the belt. If the belt is full, a message tells you.
* Items that don't fit in the belt, like blocks, are never touched: nothing is swapped and you get a message.

## Your tools are safe

* Tools are moved, never copied, so levels, enchantments, upgrade cards and filters stay as they are.
* A dropped belt with tools in it doesn't burn and doesn't disappear after 5 minutes. If a cactus or an explosion destroys it, the tools fall out.
* Tools in your hotbar are normal items. If you take off or drop the belt, or die, they don't go back into it.

The belt takes the **Soulbound** card: see [Upgrade Cards](upgrades.md). Put it on the belt itself to keep everything inside when you die.
A card on a tool only works while that tool is outside the belt.

## Repairs

A [Repair Kit](repair_kit.md) also repairs the tools inside the belt: broken ones first, then those at **10%** durability or less.

## Curios slot

If the Curios mod is installed, the belt has its own **tool belt** slot and only works from there.
Without Curios it works from anywhere in your inventory. With more than one belt, the first one is used.
