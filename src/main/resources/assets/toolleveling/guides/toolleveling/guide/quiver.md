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

A bundle for arrows and crossbow ammunition. It holds **5 stacks (320 arrows)**, and you can mix normal, tipped and spectral arrows.
Next to them it has room for **5 shared stacks of crossbow ammunition**, any mix of damaging firework rockets and specialized bolts. Flight rockets without stars belong in the [Rocket Pouch](rocket_pouch.md).
[Bows and crossbows](bow.md) shoot straight from it.

<RecipeFor id="toolleveling:quiver" />

## Filling it

<Row gap="0">

![The quiver tooltip with arrows and crossbow ammunition](images/quiver_tooltip.png)

<Column gap="0">

It works like a bundle:

* **Left-click** arrows, bolts or damaging rockets onto the quiver, or the quiver onto them, to put them in.
* **Right-click** the quiver to take a stack out. In your inventory you can scroll to choose which one.
* Hold it and **right-click** to throw everything out.

Arrows and crossbow ammunition never take each other's room. Hover over the quiver to see both labeled sections, each with its own fullness bar. Previously filled quivers keep every stored item even if the new crossbow section is over capacity. Withdraw ammunition before adding more.

The keys in the tooltip are your own. In this picture the menu key was changed to a mouse button.

</Column>

</Row>

## Picking up arrows

Arrows you walk over go into the quiver first: dropped arrows and arrows stuck in blocks. Dropped specialized bolt items are picked up into the crossbow section; fired bolts cannot be recovered.
When it is full they go to your inventory as normal.
Rockets you pick up always go to your inventory, so put them in yourself.

## Arrow counter

<Row gap="0">

![The food and arrow counters](images/hud_counters.png)

<Column gap="0">

While you carry a quiver, a quiver icon left of the hotbar shows how many ordinary arrows are in it (not bolts or rockets). The number turns red at 0.
Loose arrows in your inventory are not counted either.

To hide the arrow count, open your [Tool Belt](tool_belt.md#hotbar-info), click the sliders button and turn off **Arrows**. Without a Tool Belt, the arrow count always shows.

The food above it is the counter of a [Lunch Bag or Picnic Basket](lunch_box.md).

</Column>

</Row>

## Choosing an arrow

<Row gap="0">

![The radial menu with arrows, bolts and damaging rockets](images/quiver_menu.png)

<Column gap="0">

With a bow or crossbow in your main hand, **hold Shift**, point at an arrow and let go. This only chooses which arrow is shot: nothing leaves the quiver.

* Arrows of the same kind share one segment, with their total number. The yellow edge marks the arrow that is shot next.
* Letting go in the middle changes nothing. You can keep walking while the menu is open.
* The menu opens when there are at least two kinds to choose from, or one kind of rocket with a crossbow or one kind of bolt with active Sniper, and not while you are drawing the bow.
* Shift also makes you sneak. To keep sneaking without the menu, click in its middle and hold Shift.
* Your choice is remembered, also when that kind runs out and you pick up more.

You can change the key in Options > Controls > Key Binds, under "Seasoned Gear".

## Which arrow is shot

1. Eligible ammunition in your other hand.
2. The specialized bolt you chose, if Sniper is active.
3. The damaging rocket you chose, if using a crossbow.
4. The ordinary arrow you chose.
5. The first ordinary arrows in the quiver, if you chose nothing or the chosen kind has run out.
6. Loose arrows in your inventory.

Arrows you pick up never change the order.
Infinity works with arrows in the quiver.

## Firework rockets

With a **crossbow** in your main hand, the rockets in the quiver are in the menu too. A bow can't choose or shoot them.

* The crossbow only shoots rockets after you chose them. It never uses them up by itself when the arrows run out.
* To go back, choose an arrow. If there are only rockets in the quiver, choose the same rocket again.
* When the chosen rockets run out, the crossbow shoots arrows again.
* The numbers under a rocket help you tell them apart: the white arrow is how far it flies, and the yellow star is how many stars it has. Only rockets with stars fit in the Quiver.
* Your bow keeps its own chosen arrow.

</Column>

</Row>

## Specialized bolts

A crossbow with an active [Sniper Card](card_sniper.md) can choose [Specialized Bolts](special_bolts.md) in the radial menu. They share the five Crossbow Ammunition stacks with damaging rockets, not the ordinary arrow slots. Pick the selected bolt again to return to ordinary ammo. Bolts cannot be shot with ordinary bows or with Multishot.

## Curios quiver slot

The quiver works from anywhere in your inventory. If the Curios mod is installed, it also has its own **quiver** slot.

## Upgrade cards

* ![Soulbound](icons/soulbound.png) **[Soulbound](card_soulbound.md)**: you keep the quiver and the arrows in it when you die, in your inventory or in its Curios slot

See [Upgrade Cards](upgrades.md).

Reinforced Storage doubles each ammunition section independently. Restocking refills accepted ammunition without changing selection. See [Permanent utility upgrades](upgrades.md).

## Card Station examples

<Recipe id="toolleveling:guide/station/reinforced_storage_upgrade/quiver" fallbackText="" />

<Recipe id="toolleveling:guide/station/restocking_upgrade/quiver" fallbackText="" />
