---
navigation:
  title: Lunch Bag
  icon: toolleveling:lunch_box
  parent: utility.md
  position: 40
item_ids:
  - toolleveling:lunch_box
  - toolleveling:advanced_lunch_box
---

# Lunch Bag

<ItemImage id="toolleveling:lunch_box" scale="2" />

Carry different kinds of food in one item and eat straight from it. It holds **3 stacks**.

<RecipeFor id="toolleveling:lunch_box" />

## Picnic Basket

<ItemImage id="toolleveling:advanced_lunch_box" scale="2" />

Holds **9 stacks** and can feed you by itself. Upgrading a Lunch Bag keeps its food, locks, mode and name.

<RecipeFor id="toolleveling:advanced_lunch_box" />

## Controls

| Action | Result |
| --- | --- |
| Hold right-click | Eat |
| Sneak + right-click | Open it |
| Right-click food onto the bag or basket in your inventory (or the other way around) | Put it in |
| Scroll over it in your inventory | Select a food |
| Shift + click in the open bag or basket | Move food in or out |
| Middle-click a food slot in the open bag or basket | Lock or unlock it |

Eating from it is the same as eating from your hand: same time, hunger, saturation and effects.
Empty bowls and bottles go to your inventory, or drop on the ground if it is full.

## The window

![The Picnic Basket window with the Eat and Refill tabs on its side panel](images/lunch_box_window.png)

* **Top right:** how much food is in it, how much fits, and the button that opens and closes the side panel. The button shows the mode. In the Selected mode it is the food you selected.
* **The light next to that button (Picnic Basket only):** green = auto-eat is on, gray = off.
* **Food slots:** the food you eat next has a yellow border. An orange padlock = locked by you, a purple one = protected food. See [Locked and protected food](lunch_box.md#locked-and-protected-food).
* **Next:** the food you eat next, with its shanks and saturation. The arrows select another food.
* **Side panel:** click a mode to choose it. With the [Restocking Upgrade](upgrades.md#permanent-utility-upgrades) it has two tabs: **Eat** for the modes and auto-eat, and **Refill** for the restocking settings, as in the picture.
* **Auto-eat (Picnic Basket only):** the switch turns it on (green line) or off (red circle). Click a shank to choose at how many shanks it starts.
* **Fill to full (on by default):** once auto-eat starts, it keeps eating until all 10 hunger shanks are full. Turn this off to keep the original behaviour.

## Modes

The mode decides what you eat next.

| Mode | What it eats |
| --- | --- |
| Selected | Always the food you selected |
| Sequential | The first slot until it is empty, then the next one |
| Hunger | The food that fits your missing hunger best |
| Saturation | The food with the most saturation |
| Variety | A different kind each time |

Selecting a food, by scrolling or with the arrows, switches to the Selected mode.

## Locked and protected food

**Locked** slots are only eaten by hand, in the Selected mode. The other modes and automatic eating skip them.
Golden apples, enchanted golden apples and chorus fruit are **protected**: they always work that way, with a purple padlock.

## Automatic eating

Only the Picnic Basket does this. When your hunger is at **7 shanks** or less, it feeds you with the food its mode picks.
Your hands stay free, and it takes as long as eating normally. Open the basket to turn it on or off, or to choose from 1 to 9 shanks.

With **Fill to full** enabled, the threshold decides when a meal starts, not when it stops. For example, with auto-eat at 5 shanks and food that restores 2 shanks, the basket feeds you at 5, then brings you to 7, 9 and finally 10. When it is disabled, eating stops at 7, because hunger is above 5. Each piece still takes its normal eating time.

The setting is saved separately on each basket. A refill stops when the player is full, the basket is no longer available, auto-eat is disabled, the player starts eating by hand, or the basket has no eligible food. Locked and protected foods are still skipped.

In the Selected mode it stops when the selected slot is empty. Pick another mode to use up everything in the basket.

Put the basket in its own slot in your [Tool Belt](tool_belt.md). Right-click it there to open it.
Without the Curios mod it also works from anywhere in your inventory.

## Food counter

<Row gap="0">

![The food and arrow counters](images/hud_counters.png)

<Column gap="0">

Left of the hotbar you see the next food and how much of it is left. The number turns red at 0.
A green dot means automatic eating is on. With a [Quiver](quiver.md) as well, the food is shown above the arrows.
For a basket in your [Tool Belt](tool_belt.md) you can hide it: click the sliders button in the open belt.

</Column>

</Row>

## Upgrade cards

* ![Soulbound](icons/soulbound.png) **[Soulbound](card_soulbound.md)**: only the Picnic Basket. You keep the basket and the food in it when you die

You can't put this card on a Lunch Bag.

If you carry the basket in a [Tool Belt](tool_belt.md), put the card on the belt instead. You then keep the belt and everything in it.

How to get and use the card: [Soulbound](card_soulbound.md).

The Picnic Basket supports Reinforced Storage (18 slots by default) and Restocking, with its settings on the Refill tab of the side panel. The Lunch Bag does not accept either upgrade. See [Permanent utility upgrades](upgrades.md).

## Card Station examples

<Recipe id="toolleveling:guide/station/reinforced_storage_upgrade/advanced_lunch_box" fallbackText="" />

<Recipe id="toolleveling:guide/station/restocking_upgrade/advanced_lunch_box" fallbackText="" />
