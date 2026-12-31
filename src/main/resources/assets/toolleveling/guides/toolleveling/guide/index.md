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

<Row gap="0">

![A leveled pickaxe's tooltip while holding Ctrl](images/tooltip_ctrl.png)

<Column gap="0">

In a leveling item's tooltip, hold **Ctrl** to see its perks and what each installed upgrade card does, like on this level 50 pickaxe.

* **Icons under the name:** its numbers, perks and cards. See [Tooltip Icons](icons.md) for what each one means.
* **Perks** and **Upgrades:** what the tool has unlocked by leveling, and what its installed cards do.
* **Green lines:** perks and cards that are working.
* **Gray (OFF) lines:** switched off, for example in Tool Settings (<KeyBind id="key.toolleveling.tool_settings" />).

Hover over a leveling item and press the GuideME key (<KeyBind id="key.guideme.guide" />) to jump to its page.

</Column>

</Row>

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
A new item shows its level and XP in the tooltip once it has earned its first XP.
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
and armor gives no protection until you repair it (anvil, Mending or a [Repair Kit](repair_kit.md)). Two damaged items in a crafting grid also make a whole one, but that is a new item: its level, XP and cards are gone. A red line on the result warns you. Below 10% durability you get a
warning every time you use the item.

## Special perks

Tools:

* [Pickaxe](pickaxe.md): <Color color="#B98CFF">Vein Miner</Color>, <Color color="#B98CFF">Prospector</Color>, <Color color="#B98CFF">Motherlode</Color> and more
* [Axe](axe.md): <Color color="#B98CFF">Lumberjack</Color>, <Color color="#B98CFF">Bark Stripper</Color>, <Color color="#B98CFF">Reforestation</Color> and more
* [Shovel](shovel.md): <Color color="#B98CFF">Column Clearer</Color> and <Color color="#B98CFF">Vein Miner</Color>
* [Hoe](hoe.md): harvest, replant, plant and fertilize whole squares
* [Shears](shears.md): <Color color="#B98CFF">Mass Shearing</Color>, <Color color="#B98CFF">Hedge Trimmer</Color>, <Color color="#B98CFF">Gentle Harvest</Color> and <Color color="#B98CFF">Master Shearer</Color>
* [Fishing Rod](fishing_rod.md): faster bites, more fish and special treasure
* [Brush](brush.md): <Color color="#B98CFF">Archaeologist's Eye</Color> and more, rarer finds

[Combat](combat.md):

* [Sword](sword.md): <Color color="#B98CFF">Wide Sweep</Color> (level 10), <Color color="#B98CFF">Executioner</Color> (20), <Color color="#B98CFF">Battle Frenzy</Color> (30), <Color color="#B98CFF">Finishing Blow</Color> (40) and <Color color="#B98CFF">Lifesteal</Color> (netherite)
* [Spear](spear.md): <Color color="#B98CFF">Extended Reach</Color> (level 15), <Color color="#B98CFF">Impale</Color> (25), <Color color="#B98CFF">Armor Piercer</Color> (35) and <Color color="#B98CFF">Relentless Charge</Color> (50)
* [Trident](trident.md): <Color color="#B98CFF">Tidal Thrust</Color> (level 5), <Color color="#B98CFF">Storm Channel</Color> (15), <Color color="#B98CFF">Swift Return</Color> (25), <Color color="#B98CFF">Aqua Affinity</Color> (35) and <Color color="#B98CFF">Riptide Mastery</Color> (50)
* [Armor](armor.md): <Color color="#B98CFF">Night Vision</Color> and <Color color="#B98CFF">Danger Sense</Color> on helmets, a <Color color="#B98CFF">Guardian</Color> barrier on chestplates, faster leggings, a double jump and a dash on boots
* [Shield](shield.md): <Color color="#B98CFF">Quick Guard</Color> (level 10), <Color color="#B98CFF">Unshaken</Color> (20), <Color color="#B98CFF">Thorns</Color> (30), <Color color="#B98CFF">Shield Bash</Color> (40) and <Color color="#B98CFF">Deflection</Color> (50)
* [Bow and Crossbow](bow.md): faster draw and stronger arrows. Bows also get <Color color="#B98CFF">Steady Aim</Color> (level 5), <Color color="#B98CFF">Mobile Archer</Color> (15), <Color color="#B98CFF">Longshot</Color> (25), <Color color="#B98CFF">Hunter's Mark</Color> (35), <Color color="#B98CFF">Quick Nock</Color> (45) and <Color color="#B98CFF">Ricochet</Color> (50)

Carry more tools than your hotbar holds with a [Tool Belt](tool_belt.md), keep your gear fixed on the go with a [Repair Kit](repair_kit.md), carry your food in a [Lunch Bag](lunch_box.md), your workstations in a [Utility Toolkit](utility_toolkit.md), your arrows in a [Quiver](quiver.md), flight rockets in a [Rocket Pouch](rocket_pouch.md) and your potions in a [Potion Vial or Elixir](potion_vial.md), and add extra abilities with [Upgrade Cards](upgrades.md).

Test your weapons on a [Training Dummy](training_dummy.md): it shows your damage and DPS.

Short on time? Turn 30 of your own experience levels into up to 5 item levels with a [Mastery Tome](mastery_tome.md). [Wandering traders](minecraft_changes.md#wandering-trader) sell a finished tome, and a [Gearsmith](gearsmith.md) sells upgrade cards.
Gear you find in chests or catch while fishing is already level 5 to 20. Copper gets 5 to 10, stone and leather 0 to 3.
See everything the mod changes in the normal game on [Minecraft Changes](minecraft_changes.md).
Looking for goals? See the [Advancements](advancements.md).
Want Fortune IV? Brush for an [Ancient Tome](ancient_tome.md).

## Commands (operators)

* `/toolleveling xp add <amount>` and `/toolleveling level set <level>` for the item in your hand.
* `/toolleveling config list`, `get`, `set` and `reset` change the settings on a running server.
