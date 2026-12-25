---
navigation:
  title: Seasoned Gear
  icon: minecraft:copper_pickaxe
  position: 0
---

# Seasoned Gear

Pickaxes, axes, shovels, hoes, shears, fishing rods, brushes, swords, spears, tridents and armor level up as you use them. Higher levels give perks, and at the top of each tier
you can upgrade the item to the next material without losing anything.

<Row>
  <ItemImage id="minecraft:stone_pickaxe" />
  <ItemImage id="minecraft:copper_pickaxe" />
  <ItemImage id="minecraft:iron_pickaxe" />
  <ItemImage id="minecraft:diamond_pickaxe" />
  <ItemImage id="minecraft:netherite_pickaxe" />
</Row>

In a leveling item's tooltip, hold **Ctrl** to see its perks and what each installed upgrade card does. The row of icons under the name shows its numbers, perks and cards: see [Tooltip Icons](icons.md) for what each one means.

Hover over a leveling item and press the GuideME key (<KeyBind id="key.guideme.guide" />) to jump to its page.

The numbers in this guide are the defaults. A server or modpack can change them in the config file.

## Tiers and levels

Every stone, copper, iron, diamond and netherite tool, sword and spear levels up, and so does leather, copper, iron, diamond and netherite armor.
Shields, bows, crossbows, tridents, fishing rods, shears and brushes go from 0 to 50. Wood, gold, chainmail and gear from other mods have no tiers: they go to 50 too, but without special perks. See [Other Gear](other_gear.md).
Every item starts at level 0, and each tier has a level cap:

| Tier | Level cap |
|---|---|
| Stone (tools) or leather (armor) | 5 |
| Copper | 10 |
| Iron | 20 |
| Diamond | 40 |
| Netherite | 50 |
| [Other gear](other_gear.md) | 50 |

A crafted iron tool climbs from 0 to 20 and earns the stone and copper perks on the way. Levels never reset.
At the very last level (netherite 50, shield 50) the level line disappears from the tooltip.
Each level needs 8% more XP than the one before.

## Perks every item gets

* **Every level ending in 5** (5, 15, 25 ...): +25% durability (+50% for fishing rods, shears and brushes).
* **Every level ending in 0** (10, 20, 30 ...): +20% mining speed for pickaxes, axes, shovels and shears.
  Swords and spears get damage and swing speed instead, tridents get damage, armor gets armor and toughness, fishing rods get faster bites and more luck, brushes brush faster.
  Hoes get no speed: their harvest area grows instead. Tools and weapons that are [other gear](other_gear.md) get nothing here.

Perks stack and are kept when you upgrade.

Perks also work together with enchantments. The page of each tool and armor piece has a table comparing level 0 and level 50, with and without them.

## Upgrading

At the tier's top level, put the next material in your offhand, hold the item in your main hand,
and **sneak + right-click**:

* <ItemImage id="minecraft:copper_ingot" /> 3 copper ingots to upgrade stone tools or leather armor to copper
* <ItemImage id="minecraft:iron_ingot" /> 3 iron ingots to upgrade copper to iron
* <ItemImage id="minecraft:diamond" /> 3 diamonds to upgrade iron to diamond
* <ItemImage id="minecraft:netherite_ingot" /> 1 netherite ingot to upgrade diamond to netherite

The item keeps its level, perks, enchantments and name, and comes out fully repaired. Dyed leather armor loses its color.
Smithing a diamond item into netherite also keeps everything.

## Broken items

Leveling items never break and disappear. At 2 uses left they become **broken**: tools can't mine or attack,
and armor gives no protection until you repair it (anvil, Mending or a [Repair Kit](repair_kit.md)). A crafting grid can't repair items that have XP, a level or a card, because it would make a new item without them. Below 10% durability you get a
warning every time you use the item.

## Special perks

Tools:

* [Pickaxe: Vein Miner, Prospector, Motherlode and more](pickaxe.md)
* [Axe: Lumberjack, Bark Stripper, Reforestation and more](axe.md)
* [Shovel: Column Clearer](shovel.md)
* [Hoe: area harvest, replant and Green Thumb](hoe.md)
* [Shears: Mass Shearing, Hedge Trimmer, Gentle Harvest and Master Shearer](shears.md)
* [Fishing Rod: faster bites, more fish and special treasure](fishing_rod.md)
* [Brush: Archaeologist's Eye and more, rarer finds](brush.md)

[Combat](combat.md):

* [Sword](sword.md): Wide Sweep (level 10), Executioner (20), Battle Frenzy (30), Finishing Blow (40) and Lifesteal (netherite)
* [Spear](spear.md): Extended Reach (level 15), Impale (25), Armor Piercer (35) and Relentless Charge (50)
* [Trident](trident.md): Tidal Thrust (level 5), Storm Channel (15), Swift Return (25), Aqua Affinity (35) and Riptide Mastery (50)
* [Armor: Night Vision on helmets, a Guardian barrier on chestplates, faster leggings, a double jump and a dash on boots](armor.md)
* [Shield: Thorns](shield.md)
* [Bow and Crossbow](bow.md): faster draw and stronger arrows. Bows also get Steady Aim (level 5), Mobile Archer (15), Longshot (25), Hunter's Mark (35), Quick Nock (45) and Ricochet (50)

Carry more tools than your hotbar holds with a [Tool Belt](tool_belt.md), keep your gear fixed on the go with a [Repair Kit](repair_kit.md), carry your food in a [Lunch Bag](lunch_box.md), your workstations in a [Utility Toolkit](utility_toolkit.md), your arrows in a [Quiver](quiver.md) and your potions in a [Potion Vial or Elixir](potion_vial.md), and add extra abilities with [Upgrade Cards](upgrades.md).

Short on time? Turn 30 of your own experience levels into up to 5 item levels with a [Mastery Tome](mastery_tome.md). [Wandering traders](wandering_trader.md) sell level 30 gear for emeralds.
Want Fortune IV? Brush for an [Ancient Tome](ancient_tome.md).

## Commands (operators)

* `/toolleveling xp add <amount>` and `/toolleveling level set <level>` for the item in your hand.
* `/toolleveling config list`, `get`, `set` and `reset` change the settings on a running server.
