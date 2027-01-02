---
navigation:
  title: Minecraft Changes
  icon: minecraft:grass_block
  position: 78
item_ids:
  - minecraft:fletching_table
---

# Minecraft Changes

Everything the mod changes in the normal game, apart from the new items it adds and the levels and perks of your gear.

| What | Change |
|---|---|
| [Gear](minecraft_changes.md#gear) | Never breaks and disappears. Found gear already has levels |
| [Mining and digging](minecraft_changes.md#mining-and-digging) | Pickaxes and shovels rarely break blocks instantly |
| [Enchanting table](minecraft_changes.md#enchanting-table) | Lapis stays inside |
| [Fletching table](minecraft_changes.md#fletching-table) | Craft arrows and bolts, or modify ammunition |
| [Anvils and repairs](minecraft_changes.md#anvils-and-repairs) | Silk Touch and Fortune together, safer repairs |
| [Potions](minecraft_changes.md#potions) | Stack to 3 |
| [Wandering trader](minecraft_changes.md#wandering-trader) | Sells a Mastery Tome |
| [Villagers](minecraft_changes.md#villagers) | A new job, the Gearsmith |
| [Loot](minecraft_changes.md#loot) | Leveled gear, cards and templates in chests, echo shards from the Warden |
| [Dig sites](minecraft_changes.md#dig-sites) | More common, and can hold Ancient Tomes |
| [Mobs and XP orbs](minecraft_changes.md#mobs-and-xp-orbs) | Your gear takes a small share |
| [Screen and tooltips](minecraft_changes.md#screen-and-tooltips) | Icons, durability, a lower shield |

## Gear

* **Almost all tools, weapons and armor level up**, also wood, gold, chainmail and gear from other mods. See [Seasoned Gear](index.md) and [Other gear](tools.md#other-gear).
* **Leveling gear never breaks and disappears.** It stops working when it is nearly used up, until you repair it.
* **New ways to upgrade:** at its top level, stone, leather, copper, iron and diamond gear can become the next material in your hands, without a smithing table.

## Mining and digging

In normal Minecraft, a fast enough tool breaks blocks instantly. Here, stone to netherite pickaxes and shovels need at least **0.1 seconds** per block, even with Efficiency V.

* **Shovels** can still dig instantly while you have **Haste** from a beacon or potion.
* **Pickaxes** can only do it on **normal stone**, at level 50 and with Haste.

Blocks that break instantly by hand, like torches and flowers, still do.

## Enchanting table

<ItemImage id="minecraft:lapis_lazuli" scale="2" />

**Lapis lazuli stays in the table** when you close it, so you don't have to put it back in every time.
Every player who opens that table can use it or take it out. If the table is broken, the lapis drops.

To enchant a [Mastery Tome](mastery_tome.md), use a Card Station within 8 blocks of this table.

## Fletching table

<ItemImage id="minecraft:fletching_table" scale="2" />

<Row gap="0">

![The Craft tab of the Fletching Table](images/fletching_table_window.png)

<Column gap="0">

Right-click a Fletching Table to open it. Fletchers still use it as their job site. Use the two icon tabs on the left to switch between Craft and Modify. Changing tabs or closing the window returns unused ingredients.

**Craft** uses three slots for the tip, shaft and tail. Each slot only accepts items that a recipe uses there. Shift-click ingredients in any order to send them to the right slots. Faded icons cycle through examples every two seconds.

</Column>

</Row>

**Send to quiver** is a switch on the Craft tab. While it is on, what you take from the result slot goes straight into your quiver. Without a quiver, or when it is full, you take it as usual.

**Modify** takes ammunition and a modifier. The steel bar shows what you can make. The light button is the one you chose, and faint pictures are missing their ingredient. Click one to put its ingredient in or swap it. Under the bar you see its name and what it needs: green when you have it, red when you don't. Hold Shift over a bolt to see its full tooltip and what it does.

The table makes twice as many regular and spectral arrows by default. Use eight arrows and one lingering potion to make eight tipped arrows.

<Recipe id="toolleveling:guide/ammo/arrow" fallbackText="" />

<RecipeFor id="toolleveling:sniper_bolt" seasoned="bolt" fallbackText="Netherite Scrap + Iron Ingot + Feather → 8 Sniper Bolts" />

<Recipe id="toolleveling:guide/ammo/spectral_arrow" fallbackText="" />

<Recipe id="toolleveling:guide/ammo/tipped_arrow" fallbackText="" />

**With JEI or EMI**, look up a recipe while the table is open and click its "+" button. It moves the ingredients from your inventory into the slots and opens the right tab. Shift + click puts in as many as fit. Other items in the slots go back to your inventory first. If something is missing, the button is gray and says what. Click the gray arrow before the result to see all recipes of this table, including arrows from other mods.

Hover over the result to see its effects. Shift-click the result to craft in bulk. See [Specialized Bolts](special_bolts.md#recipes) for all eight bolt conversions.

Weapon oils cannot tip arrows.

To unlock the table in a [Utility Toolkit](utility_toolkit.md), combine an Upgrade Smithing Template, the Toolkit and a Fletching Table at a smithing table.

## Anvils and repairs

* **Anvil:** a pickaxe or shovel can hold both Silk Touch and Fortune, and a trident both Riptide and Loyalty. Only one of the two works at a time. See [Pickaxe](pickaxe.md), [Shovel](shovel.md) and [Trident](trident.md).
* **Anvil:** enchantments one level above the normal maximum, with an [Ancient Tome](ancient_tome.md). Combining the item later doesn't lower them again.
* **Anvil:** when you combine two of the same item, you keep the one with the higher level, on either side. It also gets the upgrade cards that only the other one has. If both have the same card, one is used up.
* **Crafting grid:** two damaged items make a new one, as always, but it starts at level 0 without upgrade cards. Only an anvil keeps them.
* **Crafting grid:** if a recipe uses up levels, XP or upgrade cards, the result shows a red **You will lose** line with what they are. You can still craft it.
* **Grindstone:** when you combine two leveling items, you keep the one with the higher level.

## Potions

<ItemImage id="minecraft:potion" scale="2" />

**Identical potions stack to 3**, splash and lingering potions too. Drinking one from a stack still gives you the empty bottle.
A brewing stand still takes one potion per slot. To carry more, see [Alchemical Vial and Flask](potion_vial.md).

## Wandering trader

<Row>
  <ItemImage id="minecraft:experience_bottle" scale="2" />
  <ItemImage id="minecraft:echo_shard" scale="2" />
  <ItemImage id="toolleveling:mastery_tome" scale="2" />
</Row>

Every wandering trader sells **1 [Mastery Tome](mastery_tome.md)** on top of its normal trades, for **5 bottles o' enchanting and 1 echo shard**.
It is at the top of its list, and you don't have to enchant it any more.

## Villagers

A villager without a job can become a [Gearsmith](gearsmith.md) at a Card Station. The other jobs and their trades stay the same.

## Loot

**Gear you find in chests or catch while fishing** is already level 5 to 20. Copper only goes up to level 10, so it gets 5 to 10. Stone and leather only go up to level 5, so they get 0 to 3. This also works for trial vaults and chests from other mods.

Some chests can also hold an [upgrade card](upgrades.md):

| Where | Card | Chance per chest |
|---|---|---|
| Bastion Remnant | **[Auto Smelt](card_auto_smelt.md)** | 10% |
| Stronghold, End City | **[Void Filter](card_void_filter.md)** | 10% |
| End City | **[Advanced Crash Guard](card_advanced_crash_guard.md)** | 10% |
| Ancient City | **[Sniper](card_sniper.md)** | 5% |
| Ancient City | **[Soulbound](card_soulbound.md)** | 5% |

**Gear in chests** also has a **5% chance** to have a card on it already. See [Upgrade Cards](upgrades.md#cards-on-found-gear).

**Village blacksmiths:** the weaponsmith's chest always holds an [Upgrade Smithing Template](upgrades.md#finding-the-first-template), and a toolsmith's or armorer's chest has a 50% chance.

**The Warden** always drops 1 to 5 echo shards, on top of its normal drop.

## Dig sites

<ItemImage id="minecraft:suspicious_sand" scale="2" />

Places with suspicious sand and gravel are more common, so you travel less to use your [brush](brush.md):

| Place | How common |
|---|---|
| Trail ruins | 4 times |
| Desert wells | 4 times |
| Desert pyramids | About 2 times |
| Ocean ruins | About 2 times |

This only counts for land that is generated with the mod installed. Places you already explored stay the same.

Every suspicious block also has a **3% chance** to hold an [Ancient Tome](ancient_tome.md).

## Mobs and XP orbs

When you kill a mob, a small part of its XP orbs goes into your gear: 5% for the weapon, 10% for armor and 3% for a shield. You get the rest. See [Combat](combat.md).

## Screen and tooltips

* **Icons instead of text:** damage, attack speed, armor and similar stats are [icons](icons.md) under the item's name.
* **Durability** is always written in the tooltip of tools, weapons and armor.
* **The shield in your other hand** is held lower while you don't block, so you see more.
