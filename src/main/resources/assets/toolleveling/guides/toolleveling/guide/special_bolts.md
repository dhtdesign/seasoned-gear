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
| <ItemImage id="toolleveling:shock_bolt" /> Shock Bolt | Slowness VII and blocked ordinary melee damage for 2 seconds, followed by 5 seconds of stun immunity. Further hits still deal damage. |

The crossbow's damage perk raises the bolt's direct hit. The blast of Explosive and High-Explosive Bolts and the splash of Fragmentation Bolts are the same at every crossbow level.

## Loading and firing

* Store bolts in the [Quiver](quiver.md) in the shared Crossbow Ammunition section alongside damaging rockets. With an active Sniper crossbow in your main hand, hold <KeyBind id="key.toolleveling.quiver" /> and choose a bolt, or hold the desired bolt in your offhand.
* Right-click to load. After loading, release and hold right-click to use the scope.
* Left-click while scoped to shoot. You can still watch the shot until you release right-click.
* Choose the same bolt again to return to regular ammunition. Bolts are never automatically selected when normal arrows run out.
* Your normal arrow choice is remembered separately. Switching to a bow, ordinary crossbow or Multishot hides specialized bolts from the menu.
* A loaded special bolt cannot be shot while Sniper is inactive; reactivate Sniper before firing. Fire a loaded bolt before switching to Multishot.

## Recipes

<ItemImage id="minecraft:fletching_table" scale="2" /> **[Fletching Table](minecraft_changes.md#fletching-table)**

Use **Craft** for the first batch. Use **Modify** for each conversion. Hover over an icon to identify the ingredient. High-Explosive Bolts need an Explosive Bolt first.

If the recipe shows a crafting grid, place the three Sniper Bolt ingredients vertically. Bolt conversions work in any arrangement.

### Sniper Bolt

<RecipeFor id="toolleveling:sniper_bolt" seasoned="bolt" fallbackText="Netherite Scrap + Iron Ingot + Feather → 8 Sniper Bolts" />

### Armor-Piercing Bolt

<RecipeFor id="toolleveling:armor_piercing_bolt" seasoned="bolt" fallbackText="Sniper Bolt + Iron Nugget → 1 Armor Piercing Bolt" />

### Incendiary Bolt

<RecipeFor id="toolleveling:incendiary_bolt" seasoned="bolt" fallbackText="Sniper Bolt + Blaze Powder → 1 Incendiary Bolt" />

### Explosive Bolt

<RecipeFor id="toolleveling:explosive_bolt" seasoned="bolt" fallbackText="Sniper Bolt + Gunpowder → 1 Explosive Bolt" />

### High-Explosive Bolt

<RecipeFor id="toolleveling:high_explosive_bolt" seasoned="bolt" fallbackText="Explosive Bolt + Tnt → 1 High Explosive Bolt" />

### Fragmentation Bolt

<RecipeFor id="toolleveling:fragmentation_bolt" seasoned="bolt" fallbackText="Sniper Bolt + Iron Bars → 1 Fragmentation Bolt" />

### Hollow-Point Bolt

<RecipeFor id="toolleveling:hollow_point_bolt" seasoned="bolt" fallbackText="Sniper Bolt + Copper Ingot → 1 Hollow Point Bolt" />

### Cryogenic Bolt

<RecipeFor id="toolleveling:cryogenic_bolt" seasoned="bolt" fallbackText="Sniper Bolt + Packed Ice → 1 Cryogenic Bolt" />

### Shock Bolt

<RecipeFor id="toolleveling:shock_bolt" seasoned="bolt" fallbackText="Sniper Bolt + Redstone → 1 Shock Bolt" />
