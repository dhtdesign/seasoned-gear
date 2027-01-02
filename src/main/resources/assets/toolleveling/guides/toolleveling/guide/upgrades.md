---
navigation:
  title: Upgrade Cards
  icon: toolleveling:upgrade_template
  position: 80
item_ids:
  - toolleveling:upgrade_template
  - toolleveling:card_station
  - toolleveling:mastery_fragment
  - toolleveling:reinforced_storage_upgrade
  - toolleveling:restocking_upgrade
---

# Upgrade Cards

<ItemImage id="toolleveling:upgrade_template" scale="2" />

<Row gap="0">

![An upgrade card in the smithing table](images/smithing_upgrade.png)

<Column gap="0">

The **Upgrade Smithing Template** puts an upgrade card on a tool or armor piece. In a smithing table put the template
in the first slot, the item in the middle and the card in the last slot. The item keeps its level, perks and enchantments.
The template and card are used up, and an item can't get the same card twice.

The template also installs workstations in a [Utility Toolkit](utility_toolkit.md).

</Column>

</Row>

<Recipe id="toolleveling:guide/card/torch_card/pickaxe" fallbackText="" />

## All cards

Click a card to read how to get it and what it does.

| Card | What it does | Fits on |
|---|---|---|
| ![3x3 Mining](icons/area_mining_on.png) [3x3 Mining](card_3x3_mining.md) | Mines a 3x3 | Pickaxe, shovel, hoe, shears |
| ![5x5 Mining](icons/area_mining_5x5_on.png) [5x5 Mining](card_5x5_mining.md) | Mines a 5x5 | Diamond or netherite pickaxe, shovel, hoe; shears |
| ![Unraveling](icons/unraveling.png) [Unraveling](card_unraveling.md) | Recover wool and string in a crafting grid | Shears |
| ![Torch](icons/torch.png) [Torch](card_torch.md) | Place or shoot a torch | Pickaxe, bow |
| ![Auto Smelt](icons/auto_smelt_on.png) [Auto Smelt](card_auto_smelt.md) | Smelts what you mine | Pickaxe, shovel |
| ![Void Filter](icons/void_filter_on.png) [Void Filter](card_void_filter.md) | Destroys drops you don't want | Tools, sword, bow, crossbow, fishing rod |
| ![Magnet](icons/magnet_on.png) [Magnet](card_magnet.md) | Drops and XP come to you | Tools, sword, bow, crossbow, trident |
| ![Elytra Flight](icons/flight.png) [Elytra Flight](card_elytra_flight.md) | Glide like an elytra | Diamond or netherite chestplate |
| ![Creative Flight](icons/flight.png) [Creative Flight](card_creative_flight.md) | Fly like in creative mode | Chestplate with <Color color="#FFAA00">Elytra Flight</Color> |
| ![Crash Guard](icons/crash_guard.png) [Crash Guard](card_crash_guard.md) | 30% less crash damage while gliding | Helmet |
| ![Advanced Crash Guard](icons/advanced_crash_guard.png) [Advanced Crash Guard](card_advanced_crash_guard.md) | 60% less crash damage while gliding | Helmet |
| ![Ocean Card](icons/ocean.png) [Ocean Card](card_ocean.md) | Longer breath, faster swimming and normal mining underwater | Helmet |
| ![Diver's Lens](icons/divers_lens_on.png) [Diver's Lens](card_divers_lens.md) | No fog underwater | Helmet |
| ![Step Assist](icons/step_assist_on.png) [Step Assist](card_step_assist.md) | Walk up full blocks | Boots |
| ![Magma Walker](icons/magma_walker_on.png) [Magma Walker](card_magma_walker.md) | Walk over temporary lava crust with Frost Walker | Boots |
| ![Sniper](icons/sniper.png) [Sniper](card_sniper.md) | Straight arrows and a zoom | Crossbow |
| ![Soulbound](icons/soulbound.png) [Soulbound](card_soulbound.md) | Keep the item when you die | All gear and Curios items |

## Finding the first template

You can't craft a template from nothing. The first one is in a chest of a **village blacksmith**:

| Chest | Chance |
|---|---|
| Weaponsmith | Always 1 |
| Toolsmith, armorer | 50% |

Not every village has one, so you may have to visit a few. Chests you opened before the mod had this don't get one.

**Then copy it:** a template with 4 copper ingots and 4 blocks of copper around it gives 2. That is 40 copper ingots. An Apprentice [Gearsmith](gearsmith.md) sells templates for only 16.

<RecipeFor id="toolleveling:upgrade_template" />

**<Color color="#55FF55">Tip:</Color>** <Color color="#55FF55">always keep one template to copy. If you use your last one, you have to find another or buy it from a</Color> [Gearsmith](gearsmith.md)<Color color="#55FF55">.</Color>

## Taking a card off

<ItemImage id="toolleveling:card_station" scale="2" />

The **Card Station** has four tabs on the left. From top to bottom they are **Cards**, **Upgrades**, **Salvage** and **Mastery**. Hover over an icon to see its name.

Choose **Cards** to remove a card. Put the gear in the left slot and click one of its cards.
The panel on the right tells what the card does and what it costs. Then take the card out of the right slot. You get the card back, and the gear keeps its level, perks, enchantments and other cards. Each card costs **2 [Mastery Fragments](upgrades.md#salvage)** from your inventory. You keep all your experience levels.

<Recipe id="toolleveling:guide/remove/torch_card/pickaxe" fallbackText="" />

A green line under a card means it is selected.

* The card's settings are lost, like the items chosen in a <Color color="#FFAA00">Void Filter</Color>.
* The <Color color="#FFAA00">5x5 Mining Card</Color> comes back as the 5x5 card. A 3x3 card it replaced does not come back. The same goes for <Color color="#FFAA00">Advanced Crash Guard</Color> and the normal one.
* <Color color="#FFAA00">Creative Flight</Color> has to come off before <Color color="#FFAA00">Elytra Flight</Color>. You get both cards back.
* Workstations in a [Utility Toolkit](utility_toolkit.md) can't be taken out.

A villager without a job who finds a Card Station becomes a [Gearsmith](gearsmith.md), who sells some of these cards.

<RecipeFor id="toolleveling:card_station" />

## Salvage

<ItemImage id="toolleveling:mastery_fragment" scale="2" />

Put a spare piece of **level 5 or higher** gear into the Card Station's **Salvage** tab. Empty it and unload any ammunition first. Each installed card adds **2 Mastery Fragments** to the base reward below. For example, level 10 gear with two cards yields **7 fragments** (3 from the gear and 4 from the cards).

**Confirming destroys the item, its enchantments and all installed cards.** To keep a card, remove it in the Cards tab before salvaging. Check the preview for the total. Salvaging gives no player XP.

| Gear level | Base fragments |
|---|---|
| 5 to 9 | 2 |
| 10 to 14 | 3 |
| 15 to 19 | 4 |
| 20 to 29 | 6 |
| 30 to 39 | 10 |
| 40 to 49 | 16 |
| 50 and above | 24 |

<Recipe id="toolleveling:guide/salvage/example" fallbackText="" />

## Mastery

Use fragments to craft a blank tome and enchant it here. See [Mastery Tome](mastery_tome.md) for the recipe and level bonuses.

## Permanent utility upgrades

Switch to **Upgrades** in the Card Station. Put the utility, upgrade item and Upgrade Smithing Template in their slots and click Install. The upgrade and template are consumed; the utility keeps all existing data. The Smithing Table still installs cards, and the Cards tab still removes them.

<ItemImage id="toolleveling:reinforced_storage_upgrade" scale="2" /> **Reinforced Storage Upgrade**

<RecipeFor id="toolleveling:reinforced_storage_upgrade" />

<Recipe id="toolleveling:guide/station/reinforced_storage_upgrade/quiver" fallbackText="" />

Doubles storage. The Quiver holds 10 stacks in each ammunition section, the Rocket Pouch holds 768 flight rockets, and the Picnic Basket holds 18 food stacks.

<ItemImage id="toolleveling:restocking_upgrade" scale="2" /> **Restocking Upgrade**

<RecipeFor id="toolleveling:restocking_upgrade" />

<Recipe id="toolleveling:guide/station/restocking_upgrade/quiver" fallbackText="" />

Fits Quiver, Rocket Pouch, Picnic Basket, Alchemical Vial and Flask. Refills from the main inventory every 20 ticks by default. No containers are drained. Open settings with the Tool Settings key while holding it, in the Card Station, or in the Picnic Basket side panel.

* All compatible: any accepted item.
* Previously stored: remember items even when depleted (default).
* Selected only: currently chosen ammo, food or alchemical content.
* Keep: leave this many matching items in the main inventory (0–64).
* Reset remembered: forget old types, retaining currently stored ones.

Restocking never mixes potions or oil variants and does not change your manual ammo choices. Permanent upgrades cannot be removed.

## Cards on found gear

Gear in chests has a **5% chance** to have a card on it, if there is one that fits. You can use it as it is, or take the card off for your own gear.

| Card | Where |
|---|---|
| <Color color="#FFAA00">3x3 Mining</Color>, <Color color="#FFAA00">Torch</Color>, <Color color="#FFAA00">Magnet</Color>, <Color color="#FFAA00">Step Assist</Color> | Any chest |
| <Color color="#FFAA00">Auto Smelt</Color> | Bastion Remnant |
| <Color color="#FFAA00">Void Filter</Color> | Stronghold, End City |
| <Color color="#FFAA00">Elytra Flight</Color> | End City |
| <Color color="#FFAA00">Soulbound</Color> | Ancient City |
