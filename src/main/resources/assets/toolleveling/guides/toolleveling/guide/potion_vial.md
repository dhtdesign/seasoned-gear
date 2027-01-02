---
navigation:
  title: Alchemical Vial and Flask
  icon: toolleveling:potion_vial
  parent: utility.md
  position: 50
item_ids:
  - toolleveling:potion_vial
  - toolleveling:elixir
---

# Alchemical Vial and Flask

Both hold drinks of one potion or applications of one finished [Weapon Oil](weapon_oils.md). They cannot contain both.

| | Capacity | Timed potion duration |
| --- | --- | --- |
| Alchemical Vial | 8 | Same as the potion |
| Alchemical Flask | 16 | +50% by default |

A 3:00 potion lasts 4:30 from a Flask. Instant effects stay the same. Oils never receive the duration bonus or any other boost.

<ItemImage id="toolleveling:potion_vial" scale="2" />

<RecipeFor id="toolleveling:potion_vial" />

<ItemImage id="toolleveling:elixir" scale="2" />

<RecipeFor id="toolleveling:elixir" />

A Flask is made from a Vial, and keeps its potion or oil concentration, remaining charges and Restocking upgrade.

## Filling it

Put it in a crafting grid with drinkable potions or finished oils. Each bottle adds one charge, up to 8 per crafting grid. All must match the existing contents, including potion strength and duration.

* If the bottles don't all fit, no result appears.
* Water, awkward, splash and lingering potions and base weapon oil cannot fill it.
* You don't get empty bottles back.

The container takes its contents' name and color, for example **Vial of Regeneration** or **Flask of Venom Oil**.

<Recipe id="toolleveling:guide/charge/potion_vial" fallbackText="" />

<Recipe id="toolleveling:guide/charge/elixir" fallbackText="" />

## Using it

Drink a potion-filled container normally. For oils, right-click the container onto a weapon in your inventory, or the weapon onto the container. Each successful application restores 8 normal or 16 concentrated weapon charges by default and spends one container charge. Wrong oils, invalid items and already-full weapons do not spend a charge. Oil-filled containers cannot be drunk.

## Emptying it

After the last charge the container is empty. To clear it early, craft the container alone; its remaining contents are lost.

## Normal potions

Identical potions stack to 3. Drinking one from a stack still gives you the empty bottle.

Normal and concentrated oils cannot be mixed in one container. Each stored bottle is one application. The [Restocking Upgrade](upgrades.md) can refill matching bottles from inventory, but Reinforced Storage does not fit Alchemical Vials or Flasks.

## Card Station examples

<Recipe id="toolleveling:guide/station/restocking_upgrade/potion_vial" fallbackText="" />

<Recipe id="toolleveling:guide/station/restocking_upgrade/elixir" fallbackText="" />
