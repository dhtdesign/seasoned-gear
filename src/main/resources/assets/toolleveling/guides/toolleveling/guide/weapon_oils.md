---
navigation:
  title: Weapon Oils
  icon: toolleveling:base_weapon_oil
  parent: combat.md
  position: 68
item_ids:
  - toolleveling:base_weapon_oil
  - toolleveling:cleaning_cloth
  - toolleveling:venom_oil
  - toolleveling:frostbite_oil
  - toolleveling:paralytic_oil
  - toolleveling:hemorrhage_oil
  - toolleveling:disruption_oil
  - toolleveling:weakening_oil
  - toolleveling:nullification_oil
  - toolleveling:withering_oil
  - toolleveling:brittleness_oil
  - toolleveling:concentrated_venom_oil
  - toolleveling:concentrated_frostbite_oil
  - toolleveling:concentrated_paralytic_oil
  - toolleveling:concentrated_hemorrhage_oil
  - toolleveling:concentrated_disruption_oil
  - toolleveling:concentrated_weakening_oil
  - toolleveling:concentrated_nullification_oil
  - toolleveling:concentrated_withering_oil
  - toolleveling:concentrated_brittleness_oil
---

# Weapon Oils

<ItemImage id="toolleveling:base_weapon_oil" scale="2" /> <ItemImage id="toolleveling:cleaning_cloth" scale="2" />

Weapon Oils are consumable, temporary combat effects. They work with ordinary melee weapons and supported modded weapons, even without gear levels or cards.

## Brewing

1. Brew Water Bottles with a Slimeball to create Base Weapon Oil, up to three bottles at a time.
2. Brew Base Weapon Oil with the requested ingredient. Oil bottles use tinted vanilla potion models, are not drinkable and cannot become splash or lingering potions. Identical Base Weapon Oil and finished oils stack to 3; brewing stands still use one bottle per slot.

3. Brew any finished oil with a Wind Charge to make its concentrated variant. One reagent works on up to three bottles. It doubles weapon charges (8 to 16 by default) without changing effect strength, duration or activation chance. Normal and concentrated oils stack to 3 separately. Already concentrated oil cannot be brewed again.

<Recipe id="toolleveling:guide/brew/base_weapon_oil" reagent="minecraft:slime_ball" fallbackText="" />

| Oil | Brewing ingredient | Effect (defaults) |
|---|---|---|
| <ItemImage id="toolleveling:venom_oil" /> Venom Oil | Spider Eye | Poison III, 5 seconds |
| <ItemImage id="toolleveling:frostbite_oil" /> Frostbite Oil | Packed Ice | Slowness III, 5 seconds, plus freezing for freeze-capable targets |
| <ItemImage id="toolleveling:paralytic_oil" /> Paralytic Oil | Pufferfish | Slowness VII and blocked melee damage, 2 seconds |
| <ItemImage id="toolleveling:hemorrhage_oil" /> Hemorrhage Oil | Ghast Tear | 1 base health point per second per stack for 5 seconds, up to 3 stacks |
| <ItemImage id="toolleveling:disruption_oil" /> Disruption Oil | Fermented Spider Eye | 75% less healing, 8 seconds |
| <ItemImage id="toolleveling:weakening_oil" /> Weakening Oil | Brown Mushroom | 25% less direct melee and projectile damage, 6 seconds |
| <ItemImage id="toolleveling:nullification_oil" /> Nullification Oil | Echo Shard | Prevents inflicting harmful status effects on others, 6 seconds |
| <ItemImage id="toolleveling:withering_oil" /> Withering Oil | Wither Rose | Wither II, 5 seconds |
| <ItemImage id="toolleveling:brittleness_oil" /> Brittleness Oil | Amethyst Shard | Next successful melee or projectile hit deals +25% damage, within 8 seconds |

## Oil effects explained

### Venom Oil

<Recipe id="toolleveling:guide/brew/venom_oil" reagent="minecraft:spider_eye" fallbackText="" />

<Recipe id="toolleveling:guide/brew/concentrated_venom_oil" reagent="minecraft:wind_charge" fallbackText="" />

<ItemImage id="toolleveling:venom_oil" />

Inflicts Poison III for 5 seconds, dealing damage over time. Poison cannot deliver a killing blow and does not work on poison-immune enemies, such as undead mobs.

**Useful against:** living enemies that are not immune to poison.

### Frostbite Oil

<Recipe id="toolleveling:guide/brew/frostbite_oil" reagent="minecraft:packed_ice" fallbackText="" />

<Recipe id="toolleveling:guide/brew/concentrated_frostbite_oil" reagent="minecraft:wind_charge" fallbackText="" />

<ItemImage id="toolleveling:frostbite_oil" />

Inflicts Slowness III for 5 seconds, reducing movement speed by 45%. Non-boss targets susceptible to freezing also have their frozen ticks raised to the freezing threshold.

**Useful against:** fast-moving enemies or targets trying to escape.

### Paralytic Oil

<Recipe id="toolleveling:guide/brew/paralytic_oil" reagent="minecraft:pufferfish" fallbackText="" />

<Recipe id="toolleveling:guide/brew/concentrated_paralytic_oil" reagent="minecraft:wind_charge" fallbackText="" />

<ItemImage id="toolleveling:paralytic_oil" />

Inflicts Slowness VII and prevents the target from dealing direct melee damage for 2 seconds. Ranged attacks and other damage sources are unaffected. Bosses are immune.

**Useful against:** dangerous melee enemies, creating a brief opening to attack or retreat.

### Hemorrhage Oil

<Recipe id="toolleveling:guide/brew/hemorrhage_oil" reagent="minecraft:ghast_tear" fallbackText="" />

<Recipe id="toolleveling:guide/brew/concentrated_hemorrhage_oil" reagent="minecraft:wind_charge" fallbackText="" />

<ItemImage id="toolleveling:hemorrhage_oil" />

Causes bleeding for 5 seconds. Each stack deals 1 base health point (half a heart) per second. Reapplying adds a stack and refreshes the duration, up to 3 stacks, for a maximum of 1.5 hearts of base damage per second. Bosses take half the base damage per stack for half the duration.

Bleeding keeps its full damage while you keep attacking, and it doesn't weaken your next hit. It doesn't push the target, and it isn't a melee hit: it doesn't trigger <Color color="#B98CFF">Lifesteal</Color>, and a mob that dies from bleeding gives your weapon no kill XP.

**Useful against:** enemies with large health pools, particularly when multiple activations occur close together.

### Disruption Oil

<Recipe id="toolleveling:guide/brew/disruption_oil" reagent="minecraft:fermented_spider_eye" fallbackText="" />

<Recipe id="toolleveling:guide/brew/concentrated_disruption_oil" reagent="minecraft:wind_charge" fallbackText="" />

<ItemImage id="toolleveling:disruption_oil" />

Reduces incoming healing by 75% for 8 seconds when the healing passes through the game's healing hook. For example, a target that would recover 4 hearts instead recovers 1 heart.

**Useful against:** regenerating enemies or enemies with healing abilities.

### Weakening Oil

<Recipe id="toolleveling:guide/brew/weakening_oil" reagent="minecraft:brown_mushroom" fallbackText="" />

<Recipe id="toolleveling:guide/brew/concentrated_weakening_oil" reagent="minecraft:wind_charge" fallbackText="" />

<ItemImage id="toolleveling:weakening_oil" />

Reduces the affected target's direct melee and projectile attack damage by 25% for 6 seconds. An attack that would deal 8 damage instead deals 6 before other applicable modifiers.

**Useful against:** enemies with powerful physical attacks.

### Nullification Oil

<Recipe id="toolleveling:guide/brew/nullification_oil" reagent="minecraft:echo_shard" fallbackText="" />

<Recipe id="toolleveling:guide/brew/concentrated_nullification_oil" reagent="minecraft:wind_charge" fallbackText="" />

<ItemImage id="toolleveling:nullification_oil" />

Prevents the affected enemy from inflicting harmful status effects on other entities for 6 seconds, when the source can be identified. For example, an affected Cave Spider cannot apply Poison to you.

Existing effects are not removed, direct damage is unaffected, and unattributed environmental effects still apply. Bosses are immune.

**Useful against:** enemies that apply Poison, Wither, Levitation or other harmful effects.

### Withering Oil

<Recipe id="toolleveling:guide/brew/withering_oil" reagent="minecraft:wither_rose" fallbackText="" />

<Recipe id="toolleveling:guide/brew/concentrated_withering_oil" reagent="minecraft:wind_charge" fallbackText="" />

<ItemImage id="toolleveling:withering_oil" />

Inflicts Wither II for 5 seconds, dealing damage over time. Unlike Poison, Wither can deliver a killing blow to a susceptible enemy.

**Useful against:** weakened enemies and enemies resistant to Poison but susceptible to Wither.

### Brittleness Oil

<Recipe id="toolleveling:guide/brew/brittleness_oil" reagent="minecraft:amethyst_shard" fallbackText="" />

<Recipe id="toolleveling:guide/brew/concentrated_brittleness_oil" reagent="minecraft:wind_charge" fallbackText="" />

<ItemImage id="toolleveling:brittleness_oil" />

Makes the target vulnerable for 8 seconds. The next successful melee or projectile hit deals 25% more damage and consumes the effect. The hit can come from another player.

**Useful against:** enemies you intend to follow up with a powerful attack, or when fighting as a group.

### Boss resistance

Bosses are immune to Paralytic and Nullification. Other timed oil effects have half duration. Bleeding damage, healing reduction, attack damage reduction and the Brittleness damage bonus are also halved on bosses.

## Applying and cleaning

* Right-click a finished oil onto a weapon in your inventory, or right-click the weapon onto the oil. One oil bottle is consumed and you receive an empty Glass Bottle. If oils remain in the stack, the empty bottle goes into your inventory (or drops if full). Creative players do not consume the bottle.
* Matching finished oils can be stored in an [Alchemical Vial or Flask](potion_vial.md). Each successful application from the container spends one bottle charge, with no extra oil bonus.
* Each normal oil has 8 charges and concentrated oil has 16 charges by default, and cannot expire on its own. Applying the same type refills it to the relevant capacity without reducing its remaining charges; trying a different type will not override it.
* Apply a Cleaning Cloth to remove an existing oil and discard its charges. Levels, enchantments, durability and cards are not changed.

<RecipeFor id="toolleveling:cleaning_cloth" />

## Combat

Every successful fully charged primary melee attack has an independent 15% roll. A charge is spent only if a real effect activates. Misses, blocked hits, failed rolls, and immune targets do not consume charges.

Swords, axes, spears, tridents, maces and supported modded melee weapons work. Secondary sweep or Impale hits, thrown projectiles and Riptide cannot activate oils. A spear charge may activate on its first damaging contact in a charge damage pass. Training Dummies simulate oils by default without consuming charges. Open Settings > Simulation to change this. Nonstandard combat systems may need compatibility fixes.

See [Boss resistance](weapon_oils.md#boss-resistance) for exceptions.
