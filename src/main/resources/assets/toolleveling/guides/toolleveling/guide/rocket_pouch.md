---
navigation:
  title: Rocket Pouch
  icon: toolleveling:rocket_pouch
  parent: combat.md
  position: 66
item_ids:
  - toolleveling:rocket_pouch
---

# Rocket Pouch

<ItemImage id="toolleveling:rocket_pouch" scale="2" />

Carries up to **384 firework rockets**, six shared stacks, for flight. Mix Flight Duration 1, 2 and 3 freely. Rockets with firework stars go in the [Quiver](quiver.md) instead.

<RecipeFor id="toolleveling:rocket_pouch" />

The recipe needs an empty bundle. The eight rockets must be flight rockets without stars.

## Filling

<Row gap="0">

![The Rocket Pouch tooltip](images/rocket_pouch_tooltip.png)

<Column gap="0">

* Left-click rockets onto the pouch, or the pouch onto rockets, to fill it.
* Right-click to take a stack out. Scroll over the pouch to choose a stack to remove.
* The tooltip shows combined counts per duration, the selected duration (yellow) and total capacity.
* The small yellow number on a rocket is its flight duration.

The keys in the tooltip are your own. In this picture the menu key was changed to a mouse button.

</Column>

</Row>

## Choosing a duration

<Row gap="0">

![The Rocket Pouch radial menu](images/rocket_pouch_menu.png)

<Column gap="0">

* While gliding, hold <KeyBind id="key.toolleveling.quiver" /> and choose which duration to use. The lowest available flight duration is used by default. A manual choice stays on the pouch until that duration runs out or the pouch is refilled.
* The **yellow** edge marks the duration in use, the **green** edge the one you point at. Gray means you have none left.

</Column>

</Row>

## Rocket Boost

While gliding, press or hold <KeyBind id="key.toolleveling.rocket_boost" /> to boost with the selected flight duration. A rocket above the hotbar shows the flight, count and cooldown.

No rockets of that duration left? The pouch automatically switches to the lowest remaining duration. If you have only one tier, it uses that tier. Adding rockets returns the pouch to automatic selection.

It works with an Elytra and the [Elytra Flight Card](card_elytra_flight.md).

## Carrying it

It works anywhere in your inventory, or in its own Rocket Pouch Curios slot. It does not go inside the Tool Belt, Quiver or another pouch.

Reinforced Storage raises capacity to 768 by default. Restocking moves only flight rockets from inventory and preserves manual flight selection. See [Permanent utility upgrades](upgrades.md).

## Card Station examples

<Recipe id="toolleveling:guide/station/reinforced_storage_upgrade/rocket_pouch" fallbackText="" />

<Recipe id="toolleveling:guide/station/restocking_upgrade/rocket_pouch" fallbackText="" />
