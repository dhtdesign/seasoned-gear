---
navigation:
  title: Specialized Bolts
  icon: toolleveling:sniper_bolt
  parent: combat.md
  position: 67
item_ids:
  - toolleveling:sniper_bolt
  - toolleveling:armor_piercing_bolt
  - toolleveling:incendiary_bolt
  - toolleveling:explosive_bolt
  - toolleveling:high_explosive_bolt
  - toolleveling:fragmentation_bolt
  - toolleveling:hollow_point_bolt
  - toolleveling:cryogenic_bolt
  - toolleveling:shock_bolt
---

# Specialized Bolts

Special ammunition for a crossbow with an active [Sniper Card](card_sniper.md).

All nine bolts retain their launch-speed damage over distance. They do not change the usual Sniper trajectory, and are always consumed when loaded in Survival. They cannot be recovered after impact. Multishot and ordinary bows cannot use them.

| Bolt | Additional effect (default settings) |
|---|---|
| <ItemImage id="toolleveling:sniper_bolt" /> Sniper Bolt | No additional effect |
| <ItemImage id="toolleveling:armor_piercing_bolt" /> Armor-Piercing Bolt | Ignores 50% of armor's damage reduction |
| <ItemImage id="toolleveling:incendiary_bolt" /> Incendiary Bolt | Sets targets on fire for 8 seconds |
| <ItemImage id="toolleveling:explosive_bolt" /> Explosive Bolt | Blast on impact (strength 1.5), no block damage or fire |
| <ItemImage id="toolleveling:high_explosive_bolt" /> High-Explosive Bolt | Stronger blast (2.5), no block damage or fire |
| <ItemImage id="toolleveling:fragmentation_bolt" /> Fragmentation Bolt | 4 health points of base splash damage within 3 blocks; excludes direct target, shooter and allies |
| <ItemImage id="toolleveling:hollow_point_bolt" /> Hollow-Point Bolt | 50% extra damage against targets with zero armor |
| <ItemImage id="toolleveling:cryogenic_bolt" /> Cryogenic Bolt | Slowness III for 5 seconds and frozen ticks if target can freeze |
| <ItemImage id="toolleveling:shock_bolt" /> Shock Bolt | Slowness VII and blocked ordinary melee damage for 2 seconds |

## Loading and firing

* Store bolts in the [Quiver](quiver.md) in the shared Crossbow Ammunition section alongside damaging rockets. With an active Sniper crossbow in your main hand, hold <KeyBind id="key.toolleveling.quiver" /> and choose a bolt, or hold the desired bolt in your offhand.
* Right-click to load. After loading, release and hold right-click to use the scope.
* Left-click while scoped to shoot. You can still watch the shot until you release right-click.
* Choose the same bolt again to return to regular ammunition. Bolts are never automatically selected when normal arrows run out.
* Your normal arrow choice is remembered separately. Switching to a bow, ordinary crossbow or Multishot hides specialized bolts from the menu.
* A loaded special bolt cannot be shot while Sniper is inactive; reactivate Sniper before firing. Fire a loaded bolt before switching to Multishot.

## Recipes

The Base Sniper Bolt recipe now costs one Netherite Scrap, one Iron Ingot and one Feather for four bolts. The other recipes still convert those base bolts.

<RecipeFor id="toolleveling:sniper_bolt" />

<RecipeFor id="toolleveling:armor_piercing_bolt" />

<RecipeFor id="toolleveling:incendiary_bolt" />

<RecipeFor id="toolleveling:explosive_bolt" />

<RecipeFor id="toolleveling:high_explosive_bolt" />

<RecipeFor id="toolleveling:fragmentation_bolt" />

<RecipeFor id="toolleveling:hollow_point_bolt" />

<RecipeFor id="toolleveling:cryogenic_bolt" />

<RecipeFor id="toolleveling:shock_bolt" />
