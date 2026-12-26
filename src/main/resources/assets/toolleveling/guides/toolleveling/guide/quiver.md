---
navigation:
  title: Quiver
  icon: toolleveling:quiver
  parent: combat.md
  position: 65
item_ids:
  - toolleveling:quiver
---

# Quiver

<ItemImage id="toolleveling:quiver" scale="2" />

A bundle just for arrows. It holds **5 stacks (320 arrows)**, and you can mix normal, tipped and spectral arrows.
[Bows and crossbows](bow.md) shoot straight from it.

<RecipeFor id="toolleveling:quiver" />

## Filling it

It works like a bundle:

* **Left-click** arrows onto the quiver, or the quiver onto arrows, to put them in.
* **Right-click** the quiver to take a stack out. In your inventory you can scroll to choose which one.
* Hold it and **right-click** to throw the arrows out.

## Picking up arrows

Arrows you walk over go into the quiver first: dropped arrows and arrows stuck in blocks.
When it is full they go to your inventory as normal.

## Arrow counter

<Row gap="0">

![The food and arrow counters](images/hud_counters.png)

<Column gap="0">

While you carry a quiver, a quiver icon left of the hotbar shows how many arrows are in it. The number turns red at 0.
Loose arrows in your inventory are not counted.
The food above it is the counter of a [Lunch Bag or Picnic Basket](lunch_box.md).

</Column>

</Row>

## Choosing an arrow

<Row gap="0">

![The arrow radial menu](images/quiver_menu.png)

<Column gap="0">

With a bow or crossbow in your main hand, **hold Shift**, point at an arrow and let go. This only chooses which arrow is shot: nothing leaves the quiver.

* Arrows of the same kind share one segment, with their total number. The yellow edge marks the arrow that is shot next.
* Letting go in the middle changes nothing. You can keep walking while the menu is open.
* The menu opens when there are at least two kinds of arrows to choose from, and not while you are drawing the bow.
* Shift also makes you sneak. To keep sneaking without the menu, click in its middle and hold Shift.
* Your choice is remembered, also when that kind runs out and you pick up more.

You can change the key in Options > Controls > Key Binds, under "Seasoned Gear".

## Which arrow is shot

1. Arrows in your other hand.
2. The arrows you chose in the radial menu.
3. The first arrows in the quiver, if you chose nothing or the chosen kind has run out.
4. Loose arrows in your inventory.

Arrows you pick up never change the order.
Infinity works with arrows in the quiver.

</Column>

</Row>

## Curios quiver slot

The quiver works from anywhere in your inventory. If the Curios mod is installed, it also has its own **quiver** slot.

## Upgrade cards

* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**: you keep the quiver and the arrows in it when you die, in your inventory or in its Curios slot

See [Upgrade Cards](upgrades.md).
