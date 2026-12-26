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

Carries **9 tools** and swaps them with the one in your hand. It takes tools, weapons and other equipment you hold,
also from other mods, and several of the same kind. The [Utility Toolkit](utility_toolkit.md) fits too. It doesn't take armor or another Tool Belt.

It also has a slot for a [Repair Kit](repair_kit.md) and one for a [Picnic Basket](lunch_box.md).

<RecipeFor id="toolleveling:tool_belt" />

## Controls

| Action | Result |
| --- | --- |
| Hold <KeyBind id="key.toolleveling.tool_belt" />, point at a tool and let go | Swap it with the tool in your hand |
| Hold <KeyBind id="key.toolleveling.tool_belt" /> and let go in the middle | Change nothing |
| Hold <KeyBind id="key.toolleveling.tool_belt" /> and click the middle | Open the belt |
| Sneak + right-click with the belt in your hand | Open the belt |
| Right-click a tool, Repair Kit or Picnic Basket onto the belt in your inventory (or the belt onto it) | Put it in |
| Right-click the Picnic Basket in the open belt | Open the basket |
| Right-click the Advanced Repair Kit in the open belt | Open its repair settings |

<Row gap="0">

![The Tool Belt window](images/tool_belt_window.png)

<Column gap="0">

## Repair Kit and Picnic Basket

The two slots under the tools only take these items. They work by themselves, so they are not in the radial menu and don't count as tools.

* **Repair Kit:** every **30 seconds** it repairs the items in your hands, your armor, items in Curios slots and the tools in the belt. See [Repairs](tool_belt.md#repairs).
  The [Advanced Repair Kit](repair_kit.md) fits here too: it repairs every **10 seconds**, with your own settings.
* **Picnic Basket:** feeds you when you are hungry, with the mode, locks and food you chose.

Take them out whenever you want: they keep their stored durability, food and settings.

</Column>

</Row>

## The radial menu

<Row gap="0">

![The Tool Belt radial menu](images/tool_belt_menu.png)

<Column gap="0">

Each part shows a tool with its level, its durability and, if you renamed it, its name. Point at one to see more in the middle.
**Red** tools are broken. A **yellow edge** marks what is in your hand. You can keep walking while the menu is open.

## Swapping

The tool you select swaps with the item in your hand, in the hotbar slot you are holding. So keep the tools you use most in your hotbar,
and swap one of them for a tool you need less often.

* A tool that came out of the belt goes back to its own place. If that place is taken, the two tools trade places.
* A tool that was never in the belt trades places with the one you select.
* With an empty hotbar slot in your hand, the tool just goes there.
* **Empty Hand** puts the tool you hold into the belt. If the belt is full, a message tells you.
* Items that don't fit in the belt, like blocks, are never touched: nothing is swapped and you get a message.

</Column>

</Row>

## Your tools are safe

* Tools are moved, never copied, so levels, enchantments, upgrade cards and filters stay as they are.
* A dropped belt with something in it doesn't burn and doesn't disappear after 5 minutes. If a cactus or an explosion destroys it, everything falls out.
* Tools in your hotbar are normal items. If you take off or drop the belt, or die, they don't go back into it.

The belt takes the ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>** card: see [Upgrade Cards](upgrades.md). Put it on the belt itself to keep everything inside when you die.
A card on a tool only works while that tool is outside the belt.

**<Color color="#55FF55">Tip:</Color>** <Color color="#55FF55">put your</Color> <Color color="#FFAA00">Soulbound</Color> <Color color="#55FF55">card on the belt, not on the tools in it. One card then keeps everything inside when you die.</Color>

## Repairs

A [Repair Kit](repair_kit.md) in the belt repairs items at **10%** durability or less. Broken items go first, in this order: held items, armor,
Curios items, tools in the belt. Then the ones that are low, in the same order. A kit in your normal inventory only repairs armor and the tools in the belt.
With an Advanced Repair Kit you choose the percentages and the order yourself.

## Curios slot

If the Curios mod is installed, the belt has its own **tool belt** slot and only works from there.
Without Curios it works from anywhere in your inventory. With more than one belt, the first one is used.

The Repair Kit and the Picnic Basket have no Curios slot of their own any more. If you wore them there in an older version, they are back in your inventory.
