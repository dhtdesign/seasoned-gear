---
navigation:
  title: Lunch Bag
  icon: toolleveling:lunch_box
  position: 72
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
| Click a padlock | Lock or unlock that slot |

Eating from it is the same as eating from your hand: same time, hunger, saturation and effects.
Empty bowls and bottles go to your inventory, or drop on the ground if it is full.

## The window

<Row gap="0">

![The Picnic Basket window](images/lunch_box_window.png)

<Column gap="0">

From top to bottom:

* **Top right:** how much food is in it, and how much fits.
* **Food slots:** the food you eat next has a yellow border.
* **Padlocks:** gray and open = normal, orange = locked by you, purple = protected food. See [Locked and protected food](lunch_box.md#locked-and-protected-food).
* **Next:** the food you eat next, with its shanks and saturation. The arrows select another food.
* **Mode:** click it for the next mode.
* **Auto-eat (Picnic Basket only):** the slider sets at how many shanks it starts, the switch turns it on (green) or off.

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

</Column>

</Row>

## Locked and protected food

**Locked** slots are only eaten by hand, in the Selected mode. The other modes and automatic eating skip them.
Golden apples, enchanted golden apples and chorus fruit are **protected**: they always work that way, with a purple padlock.

## Automatic eating

Only the Picnic Basket does this. When your hunger is at **7 shanks** or less, it feeds you with the food its mode picks.
Your hands stay free, and it takes as long as eating normally. Open the basket to turn it on or off, or to move the slider from 1 to 9 shanks.

In the Selected mode it stops when the selected slot is empty. Pick another mode to use up everything in the basket.

Put the basket in its own slot in your [Tool Belt](tool_belt.md). Right-click it there to open it.
Without the Curios mod it also works from anywhere in your inventory.

## Food counter

<Row gap="0">

![The food and arrow counters](images/hud_counters.png)

<Column gap="0">

Left of the hotbar you see the next food and how much of it is left. The number turns red at 0.
A green dot means automatic eating is on. With a [Quiver](quiver.md) as well, the food is shown above the arrows.

</Column>

</Row>
