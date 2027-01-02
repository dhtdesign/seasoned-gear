# Changelog

All changes to Seasoned Gear, for each version. The newest version is always on top.

Dates are written as year-month-day. Versions marked `-beta` or `-rc` are test builds.

| Version | Date | In short |
|---|---|---|
| [1.4.0-beta.1](#140-beta1) | Pending | Card Station salvage, Mastery Tomes, balance changes, Training Dummy, fletching and Torch bows |
| [1.3.1-rc1](#131-rc1) | 2026-12-31 | Rocket Pouch, Sniper bolts, weapon oils, repair kit and basket improvements, alchemical containers, permanent utility upgrades and Card Station tabs |
| [1.3.0](#130) | 2026-12-29 | Release of everything in the five test builds, plus a redstone signal and weapon pictures for the Training Dummy |
| [1.3.0-rc5](#130-rc5) | 2026-12-29 | Custom poses for the Training Dummy, poses on paper, pictures in the tooltip |
| [1.3.0-rc4](#130-rc4) | 2026-12-29 | Advancements, 29 poses, talking Training Dummies |
| [1.3.0-rc3](#130-rc3) | 2026-12-29 | Custom armor and energy shields on the Training Dummy |
| [1.3.0-rc2](#130-rc2) | 2026-12-29 | Training Dummy, Ocean Card, Diver's Lens, random critical hits |
| [1.3.0-rc1](#130-rc1) | 2026-12-27 | Card Station, Gearsmith, Crash Guard cards, new armor and shield perks |
| [1.2.9](#129) | 2026-12-26 | New Tool Settings window, hoe perks, Advanced Repair Kit, Magnet rework |
| [1.2.4](#124) | 2026-12-25 | Vein Miner rework, 5x5 Mining Card, pickaxe perks |
| [1.2.1](#121) | 2026-12-25 | Leveling for all other gear, bow perks |
| [1.1.0](#110) | 2026-12-25 | Break mode for Hedge Trimmer |
| [1.0.0](#100) | 2026-12-25 | First public version |

## 1.4.0-beta.1

Beta build. Install the same version on the server and all clients.

### Fixes

- Fixed the leggings sprint perk using the lifetime sprint distance to refund exhaustion, which could permanently stop hunger and saturation from draining. It now reduces only the current sprint and sprint-jump charge by the configured percentage.
- Negative exhaustion saved by older versions is automatically reset to zero when player data loads, even without the leggings equipped. Hunger, saturation and other player data are unchanged.

### Upgrade card progression and walker settings

- Added Mastery Crystals, crafted from four Mastery Fragments.
- Rebalanced 5x5 Mining, Ocean, Elytra Flight, Sniper, Soulbound and Creative Flight recipes. Creative Flight uses four crystals, four echo shards and the unchanged Skybound Core.
- Added the Magma Walker Card for boots with Frost Walker. It creates temporary Crusted Lava over exposed lava sources, which cracks and melts back into lava. Lava and water effects can be toggled independently; Frost Walker can be toggled even without the card.
- Replaced the Fletching Table's Craft and Modify buttons with compact left-side icon tabs matching the other gear interfaces.
- Updated the in-game guide, README and admin documentation.

### Upgrading from 1.3.0

The Release channel skipped 1.3.1. This beta includes the changes from [1.3.1-rc1](#131-rc1), including the Rocket Pouch, specialized bolts, weapon oils, alchemical storage and permanent utility upgrades.

### Fixes included from 1.3.1-rc1

- Fixed unresponsive Card Station buttons on Minecraft 26.3. You can now switch between Cards and Upgrades, select cards, install utility upgrades and change Restocking settings.
- Fixed misleading JEI and EMI smithing previews. Each card and Utility Toolkit unlock now shows only compatible gear and the matching result.

### Card Station and Mastery Fragments

- Moved Cards, Upgrades, Salvage and Mastery to icon tabs on the left, matching Armor Settings. Hover over a tab to see its name.
- Salvage gear from level 5 onward for 2 to 24 Mastery Fragments plus 2 per installed card. The preview shows the base reward, card bonus and total. Confirming destroys the item, enchantments and cards. Remove any cards you want to keep first.
- Removing a card now costs 2 Mastery Fragments instead of player XP.
- Craft a Blank Mastery Tome with a book and 8 fragments. Charge it in the Card Station's Mastery tab for 10 more fragments and 30 XP levels. An enchanting table must be within 8 blocks. No bookshelves or lapis are needed.
- Mastery Tomes grant 5 levels at levels 0 to 19, 4 at 20 to 29, 3 at 30 to 39 and 2 from 40 onward. Material caps still apply.
- Added guide and recipe viewer examples for salvage and tome charging. See [the admin guide](ADMIN_GUIDE.md#data-packs) for modded enchanting tables and bosses.

### Balance

- Boss kills give 3 times the usual health-based weapon XP. XP orbs are unchanged.
- Fishing grants 3 XP for junk, 12 for fish and 30 for treasure. Special treasure adds 50 XP per successful roll. Existing worlds can [reset saved fishing values](ADMIN_GUIDE.md#updating-an-existing-world).
- Crude, normal and Advanced Repair Kits restore 100, 110 and 125 durability per 100 stored points. The rates are configurable.
- One batch makes 8 Sniper Bolts at the Fletching Table or in the fallback crafting recipe. Shock Bolts still deal damage during the stun and the following 5 seconds of stun immunity.

### Guide and documentation

- Simplified the in-game guide and moved commands, configuration and datapack examples into [ADMIN_GUIDE.md](ADMIN_GUIDE.md).
- Unraveling now shows white examples for all 16 colors in GuideME. Updated the card frame and bottom stripe to match the other upgrade cards.

### Unraveling Card

- Craft the new card and install it on shears to recover string and wool in the crafting grid. Normal shearing and block drops stay the same.
- Added recycling recipes for wool, carpets, beds, banners, paintings, cobwebs, bows, fishing rods, leads, bundles, crossbows, scaffolding and candles. The shears stay in the grid and lose durability. Recycling grants no XP.
- Added datapack recipes, synced recycling settings, protection for valuable gear, and examples in GuideME, JEI and EMI.

### JEI and EMI

- Repair Kit Charging shows the durability added per material and the capacity of each kit. Materials worth the same amount share a slot. The list uses server settings and skips disabled materials and items that would overfill an empty kit.
- Alchemical Filling shows matching bottles and filled Vials or Flasks for drinkable potions, weapon oils and concentrated oils. Each bottle adds one charge. Up to eight matching bottles fit in a crafting grid with the container.

### Fletching and bows

- Moved Fletching Table instructions into Minecraft Changes. Added GuideME recipe panels for ammunition, oil brewing and concentration, kit charging, alchemical containers, cards, Toolkit stations and Mastery Tomes. Bolt panels switch to crafting when fletching is disabled.
- Centered the Fletching Table, removed its side panel and added rotating ingredient hints, a larger output slot and hover tooltips.
- Shift-click routes ingredients to compatible slots. Modifier buttons swap stacks even with a full inventory.
- Added Craft and Modify tabs to the vanilla Fletching Table and a Utility Toolkit unlock. Fletchers keep their job site.
- Added configurable arrow yields, potion tipping, optional Alchemical container support and JEI/EMI examples. All nine bolts are exclusive to the Fletching Table while enabled. Disabling it restores grid crafting. JEI and EMI hide duplicate bolt recipes.
- Added torch shots to bows with the Torch Card. Choose torches in the ammunition wheel.

### Progression and repair

- Increased default kit capacities to 5,000, 25,000 and 100,000. Rebalanced refill values and added netherite scrap, tagged ingots, verified storage blocks and a blacklist.
- Raised brush XP to 150 per completed block, plus 75 for sherds or 150 for templates.
- Added a Void Filter Card recipe. Existing loot and fishing sources remain available.

#### Existing servers and worlds

Existing configurations keep their saved values. Operators can now run `/seasonedgear config reset` to restore **all synced defaults** in one step, including fishing XP and custom Repair Kit material lists. The command creates a timestamped backup beside the active config before resetting it. See [the admin guide](ADMIN_GUIDE.md#updating-an-existing-world) for recovery instructions.

To reset **only** the Repair Kit settings, use these commands instead.

**Back up custom settings first.** The first three commands reset the Crude, Normal and Advanced kit capacities to 5,000, 25,000 and 100,000 durability respectively. The last command replaces the entire charging material list with the built-in defaults, including the new refill values. Skip it if you want to keep your custom entries.

```mcfunction
/seasonedgear config reset crudeRepairKitCapacity
/seasonedgear config reset repairKitCapacity
/seasonedgear config reset advancedRepairKitCapacity
/seasonedgear repairkit reset
```

### Training Dummy

- Added General, Damage, Ranged, Effects and History pages with per-player session comparisons and a clickable history across sessions (20 hits by default, configurable from 1 to 100).
- Added session separators and a draggable scrollbar. The icon row collapses when empty.
- Added attack distance, projectile speed and travel time, damage reductions, shield and health damage, oil activation counts and damage over time.
- Added a Simulation settings page. Weapon oils work on dummies without consuming charges by default. Survival ammunition costs are unchanged.

## 1.3.1-rc1

2026-12-31, test build. The server and all players need the same version.

### New
* Repair Kit material commands: operators can add, set, remove, list and reset charging materials using vanilla or modded item IDs under `/seasonedgear repairkit` (also `/toolleveling`). Changes are saved in the synced config and shared by all three kit tiers and both charging methods. Automatic storage block values can be overridden or disabled independently.
* Picnic Basket: a per-basket Fill to full switch (enabled by default) continues automatic eating beyond the selected start threshold until all hunger shanks are filled. Disabling it restores the original threshold-only behavior. Existing eating modes, food locks and eating times are preserved.
* Normal Repair Kits now have the Advanced Repair Kit's nine-slot charging window without settings tabs, opened from the hand or Tool Belt.
* Alchemical Vials and Flasks store up to 8 or 16 matching finished weapon oils as well as potions. Each successful oil application consumes one stored bottle and refills weapon charges. Different types cannot be mixed. Vial upgrades preserve the contents; only potions receive the Flask duration bonus.
* Weapon Oils: Base Weapon Oil brewed from Water Bottles and Slimeballs, nine specialized oils, and Cleaning Cloth. Eight charges per bottle and a 15% chance to activate per fully charged primary melee hit; oils are applied/refilled in inventory and can be removed without affecting levels or enchantments.
* Weapon Oils work independently of leveling, including tagged and attack-damage-bearing modded weapons that use standard melee attacks. Configurable chance, capacity, effects, and weapon lists; bosses have reduced effects or immunities.
* Rocket Pouch: six shared stacks of flight rockets, automatic lowest available flight duration, dedicated Curios slot, and the Rocket Boost key and HUD.
* Hold the existing Quiver menu key while gliding to choose the flight duration. Manual selection lasts until the chosen rockets run out or the pouch is manually refilled. Automatic restocking preserves the manual choice. Automatic fallback is always enabled.
* Specialized Sniper ammunition: Sniper, Armor-Piercing, Incendiary, Explosive, High-Explosive, Fragmentation, Hollow-Point, Cryogenic and Shock Bolts, with recipes, textures and a guide. All retain full launch-speed damage at range and require active Sniper and a scoped shot.
* Separate remembered bolt selection in the Quiver, one consumed bolt per Survival shot, and configurable bolt effects and matching reinforced shaft textures with colored blunt tips.
* Concentrated variants of all nine finished weapon oils: a Wind Charge brews up to three bottles, with 16 weapon charges by default. Normal and concentrated oils remain distinct, stack to three and have identical effect chance, duration and strength. Concentrated oils use the Rare aqua item-name color. A normal application cannot lower an existing weapon charge count.
* Card Station Cards and Upgrades tabs. Permanent utility upgrades consume the upgrade and an Upgrade Smithing Template, preserve item data and cannot be installed twice. Existing card removal and Smithing Table card installation are unchanged.
* Reinforced Storage Upgrade doubles configured Quiver, Rocket Pouch and Picnic Basket capacity (10 + 10 stacks, 12 stacks, and 18 food slots by default).
* Restocking Upgrade automatically moves compatible items from inventory into Quivers, Rocket Pouches, Picnic Baskets and Alchemical Vials/Flasks. Per-item controls: on/off, compatible/remembered/selected filters, inventory reserve, reset remembered types. Existing ammo selections and food rules are preserved.
* Restocking settings are accessible in the Card Station, through the held item's Tool Settings key, and in the Picnic Basket's side panel.
* Optional JEI and EMI integrations show Card Station upgrade installation recipes and usages, including compatible utility gear, required templates and actual upgraded item previews.
* Card Removal recipe category for JEI and EMI: each recoverable card has a preview that cycles through compatible gear, displays the configured XP cost, and shows the returned gear and recovered card. Permanent utility upgrades and Toolkit workstations are not removable.
* Upgrade Smithing previews in JEI and EMI now show a separate linked recipe for each card or Toolkit unlock, with only compatible base items and their matching upgraded results. The misleading universal recipe is hidden only in the viewers; real Smithing Table behavior is unchanged.

### Changed
* Base Weapon Oil and all nine finished oils now stack to 3. Each direct application consumes just one bottle, returning a glass bottle while keeping remaining oils; blocked applications and Creative mode consume nothing.
* Expanded the in-game Weapon Oils guide with descriptions, examples, use cases and boss resistance details for each oil. Updated Picnic Basket instructions and tooltips for Fill to full.
* Repair Kit default capacities increased to 2,500 (Crude), 15,000 (Normal) and 50,000 (Advanced). Added quartz (10), amethyst (20) and Nether Stars (5,000) as charging materials; quartz and amethyst blocks give four times the individual value. Emeralds retain 50 durability (450 per block). Existing saved config values are not overwritten.
* Potion Vial and Elixir renamed to Alchemical Vial and Alchemical Flask, with their existing item IDs preserved. Oil bottles now use tinted vanilla potion models, and oil-filled containers display the stored oil's color and application tooltip.
* Nullification Oil now prevents affected enemies from inflicting harmful status effects on others for 6 seconds by default, rather than removing beneficial effects. Boss immunity and the 15% activation chance remain. Effects require an attributable source.
* Base Sniper Bolt recipe: Netherite Scrap + Iron Ingot + Feather produces four bolts. Specialized conversion recipes are unchanged.
* Unupgraded Quivers retain five ordinary arrow stacks and five shared crossbow ammunition stacks (damaging rockets and all specialized bolts). Flight rockets cannot be stored. Existing over-capacity contents are preserved.
* Existing carried Quivers return non-damaging rockets to the inventory, or drop overflow nearby.
* Advanced Repair Kit recipe uses four Shulker Shells instead of diamonds, retaining Echo Shards, Netherite Ingots and the Repair Kit. No capacity changes.
* Alchemical containers preserve oil concentration across charging, applications and Vial-to-Flask upgrades and reject mixtures of different concentrations. No potion-duration bonus applies to oil.
* New synced utility upgrade settings and concentrated oil multiplier; reduced storage settings leave existing overflow intact.
* Updated in-game guide, recipes, tooltip capacity indicators and item icons.

### Fixed
* Card Station buttons now use Minecraft 26.3 widget input handling, fixing tab switching, card selection, utility installation and restocking settings. The tabs match the Repair Kit steel slider design, and the new action buttons share the Training Dummy steel button style, including the portable and Picnic Basket restocking panels.

## 1.3.0

2026-12-29. The server and all players need the same version.

This is the release of everything in the test builds 1.3.0-rc1 to 1.3.0-rc5 below. New since rc5:

### New
- **Redstone signal from the Training Dummy:** every hit gives a signal for 1 second, and a harder hit gives a stronger one, up to 15.
  - A comparator reads it from the solid block below the dummy or the one below that, so you can hide it under the floor. Nothing but comparators notices it.
  - The slider "Full redstone signal at" in the dummy's settings sets the damage for the strongest signal: 5 to 200, 30 by default.
  - Fire, poison, Wither and a dummy in Decoration mode give no signal.
- **Weapons in the statistics:** a picture above Now and Before shows the weapon you hit the Training Dummy with last. Hover over it to see its level and enchantments.
- **Reset button for custom poses:** puts every slider back to 0. The items stay in the hands.
- **Saved pose in the paper's tooltip:** a small turning picture shows you in the pose, with the items in the hands and their names. It works for papers from before too.

### Changed
- The page for a custom pose opens with Whole Body selected instead of Right Arm.

## 1.3.0-rc5

2026-12-29, test build. The server and all players need the same version.

### New
- **Custom poses for the Training Dummy:** "Custom" is the first pose in the list, for a player in Decoration mode.
  - Sliders for the head, body, arms, legs and the whole body.
  - The page has a panel on the left and right, with the real dummy between them and no blur. You can walk, jump, sneak and fly around it, and drag with the mouse to look. On a small screen it stays one window with a picture.
  - Elbows and knees bend, and normal armor bends with them.
  - The whole body can also move up, down and up to 1 block to every side.
  - Each hand can hold a copy of any item from your inventory, and three sliders turn that item in every direction.
  - "Start from..." begins with one of the other poses, and "Mirror" swaps left and right.
- **Poses on paper:** save a pose with its items on a paper. Right-click another player decoration with it to copy the pose. Saving uses 1 paper, and the paper isn't used up when you copy.
- **Show cape:** a switch in the Choose a Mob window for the cape of a player on the dummy.
- **Training Dummy tooltip:** a dummy that you set up before shows its mob or player, armor, health, Decoration and pose, with a small picture that turns.
- **Rainbow sheep:** name tags work on mob dummies like on real mobs. `jeb_` gives a sheep rainbow wool, and `Toast` gives a rabbit its special fur.
- **Dinnerbone and Grumm:** a Training Dummy of one of these players stands on its head, like the real ones. A mob on the dummy does it too with that name on a name tag. Poses that sit, lie or fly and custom poses stay as they are.

### Changed
- Capes on Training Dummies are off by default. Dummies you already placed lose their cape until you switch it on.
- The slot for the item in your own offhand is now called "Your offhand", and only shows when you hold something there.

### Fixed
- Hostile mobs were missing on Training Dummies on Peaceful difficulty.
- The side heads of a Wither on a Training Dummy always looked south. Now they look to the front.

## 1.3.0-rc4

2026-12-29, test build

### New
- **Advancements:** a Seasoned Gear tab with 21 advancements, 2 of them hidden. Levels, cards and items you already have count in existing worlds.
- **Poses for the Training Dummy:** a player in Decoration mode can have one of 29 poses, such as Sitting, Waving and Sleeping.
  - A new page shows a picture of every pose.
  - Holding, Sword Up, Guard, Archer and Battle can hold a copy of any item from your inventory.
  - Sitting and Chair sit on the lower half of stairs. Every pose sits or stands on top of a cushion instead of inside it.
- **Talking Training Dummies:** server owners can make the dummy of any player talk, with one small file per player in a data pack.
  - There are different lines for normal, weak, strong and lucky hits, for a defeated dummy, and for hitting yourself.
  - `/reload` loads changes, and players don't have to install the data pack. The README explains how to make one.
- A small surprise about the author of the mod.

### Changed
- Many Training Dummies no longer slow down the server. Decorations that stand still cost much less, and only a dummy that looks like the dragon has the dragon's hit boxes.
- A dragon in Decoration mode has one box to click on instead of eight.

### Fixed
- A posed player no longer has a turned shadow.

### Config
- `advancementsInChat` turns off the chat messages for advancements.
- `trainingDummyAuthorLines` turns off the talking part of the surprise.

## 1.3.0-rc3

2026-12-29, test build

### New
- **Custom armor on the Training Dummy:** on the new "Custom..." page, click armor in your inventory or a piece you wear to put a copy on the dummy.
  - It works with armor from other mods too. You keep the real pieces, and nobody can take the copies.
  - The copies keep their level, enchantments and data from other mods. They don't wear, and each session starts with fresh ones.
  - Custom armor goes on a player with your skin, or on the player you chose. A button puts it on a zombie instead.
- **Energy shields:** shields that other mods build into players, such as those of Draconic Next, now work on a player target. They take hits, recharge and break. What a shield takes is shown as a blue number and counts in the statistics.

### Changed
- Armor, Toughness and Protection are locked while custom armor is on.
- Dispensers can't put armor on the dummy any more.

## 1.3.0-rc2

2026-12-29, test build

### New
- **Training Dummy:** a target that shows your damage and DPS, with statistics for this session and the one before.
  - Choose its armor, toughness, Protection, Resistance, health and mob type, or a preset: Standard, Iron, Diamond, Netherite or Seasoned.
  - It can look like any hostile mob or animal, also from other mods, or like a player if you type a name.
  - Decoration mode has a size slider, from 20% to 200%.
  - Hitting it gives no XP, loot, Lifesteal or advancements, and weapons don't wear by default.
  - Crafted from an armor stand, 2 hay bales and leather. Every Novice Gearsmith also sells it for 4 emeralds.
- **Ocean Card** (helmets): 100% longer breath, normal mining speed underwater and 20% faster swimming. Crafted from a heart of the sea, 4 nautilus shells and 4 paper.
- **Diver's Lens** (helmets): removes the fog underwater, with a switch in Gear Settings (V). Crafted from 4 prismarine crystals, 4 paper and glass.
- **Random critical hits:** leveling swords, axes, spears and tridents have a 3% chance for a critical hit without jumping.
- **Utility Toolkit:** the Smithing Table and Anvil have slots for the armor you wear and your offhand.
- **Template storage:** the Toolkit's Smithing Table stores your smithing templates, up to one stack of each kind. Click one to use it, or right-click to take the whole stack.
- **Crafting warning:** a red "You will lose" line on the result shows the levels, XP and cards a recipe would use up.

### Changed
- Combining two damaged items in a crafting grid works like normal Minecraft again, also in autocrafters. The new item starts at level 0. Use an anvil to keep levels and cards.
- New gear shows its level and XP only after it earns its first XP.
- The Crash Guard Card needs a turtle scute instead of an iron helmet.
- The Elixir needs 3 blaze rods instead of gold.
- A Utility Toolkit with stored templates counts as filled, so the Trash Can doesn't take it by mistake.
- **Advanced Repair Kit window:** new layout that opens on the Charging page and shows how much durability each item gives.
- **Area Mining window:** a picture, block count and durability cost for each size.
- **Utility Toolkit window:** a round menu that closes after you select a workstation.
- **Void Filter window:** a simpler top with an iron switch.
- Steel look for the Tool Belt and Quiver menus, the eating modes and the Hotbar Info rows.
- The README is completely rewritten, with pictures, install steps and common questions.

### Fixed
- The mod no longer writes the player's name to the log.
- `/seasonedgear config set` gives an error for a misspelled true or false.

### Config
- `randomCriticalChance`, `oceanCardEnabled`, `oceanCardBreathBonus`, `oceanCardSwimBonus` and `diversLensEnabled`.
- Training Dummy: price, session time, time on the ground and a mob blacklist.

## 1.3.0-rc1

2026-12-27, test build

**Delete the old jar first.** The file name now starts with `seasonedgear` instead of `toolleveling`, so the new file doesn't replace the old one. Your worlds and items stay.

### New
- **Card Station:** a block that takes an upgrade card off your gear for 5 XP levels. You get the card back.
- **Gearsmith:** a villager without a job becomes one at a Card Station. It sells starter gear, templates, upgrade cards, leveled diamond gear, the Blank Mastery Tome, and maps to an Ancient City or a Bastion Remnant.
- **Crash Guard Card** (helmets): 30% less damage when you crash while gliding.
- **Advanced Crash Guard Card** (helmets): 60% less. Found in End City chests.
- Gear in chests has a 5% chance to have one upgrade card on it.
- **Helmet perks:** Quick Learner (level 5) and Danger Sense (40).
- **Chestplate perks:** Purity (20) and Shockwave (40).
- **Leggings perks:** Quick Climb (5) and Quick Recovery (40).
- **Shield perks:** Quick Guard (10), Unshaken (20), Shield Bash (40) and Deflection (50).
- **Quiver:** 5 extra stacks for firework rockets, which only a crossbow can select and shoot. The menu shows the flight and stars of each rocket.
- **Rocket Boost:** press or hold X while gliding to use a rocket without stars from the quiver. The flight, rockets left and cooldown are shown above the hotbar.
- **Tool Belt:** a slot for a Totem of Undying, with an icon next to the hotbar.
- **Hotbar Info:** a panel to show or hide the Repair Kit, basket, totem and arrow info.
- **Command `/seasonedgear`:** does the same as `/toolleveling`, which still works.

### Changed
- **Upgrade Smithing Template:** find the first one in village blacksmith chests: always at a weaponsmith, 50% at a toolsmith or armorer. A template, 4 copper ingots and 4 blocks of copper then give 2 templates. The old recipe is gone.
- **Blank Mastery Tome:** no recipe any more. A Master Gearsmith sells it for 1 echo shard.
- **Wandering traders** sell a finished Mastery Tome for 5 bottles o' enchanting and 1 echo shard, instead of leveled gear. Traders that already sell gear keep it until they leave.
- Stone and leather gear from chests and fishing is level 0 to 3 (was always 5).
- **Torch Card:** a shield, bow, bucket or food in your offhand is used first. Sneak to place a torch anyway.
- **Night Vision** from the helmet is dimmer, like the light 7 blocks from a torch.
- Always on, without a switch: Environmental Protection, Guardian, Last Stand, Soft Landing and Steady Footing.
- Swift Stride can be switched off.
- Empty Hand is hidden in the Tool Belt menu when the belt is full.
- New on/off switches in the Tool Belt, Picnic Basket and Advanced Repair Kit windows.
- Every upgrade card has its own guide page.

### Fixed
- **Anvil:** combining two of the same item keeps the one with the higher level, whichever side it is on. The result also gets the upgrade cards that only the other item has.
- **Anvil:** a switched-off enchantment, such as Silk Touch or Fortune, is no longer lost.
- The missing icon of a switched-off Advanced Crash Guard Card.

### Config
- New settings for the new perks, the cards, the Card Station and the Gearsmith's prices.
- `helmetNightVisionLight` sets the brightness of the helmet's Night Vision. It replaces `helmetNightVisionStrength`.

## 1.2.9

2026-12-26

### New
- **Tool Settings (V):** a new window with the item, its level and XP at the top, perks on the left and upgrade cards on the right.
  - Green is on, red is off, blue is always on, and gray is locked or not in use. Point at a box to read what it does.
  - It opens for every item that has perks.
- **Gear Settings:** the same window for your armor and the shield in your offhand, with a tab for each piece. Night Vision and Step Assist can be switched here too.
- **Hoe perks:** Mass Planting (level 6), Seed Saver (10), Soil Keeper (30), Cultivator (40) and Bountiful Harvest (50).
- **Advanced Repair Kit:** stores 25,000 durability. Its own window sets the repair modes, thresholds, order, reserve, charging and messages. A counter shows on the right of the hotbar.
- **Trash Can:** the ninth workstation of the Utility Toolkit, unlocked with a Void Filter Card. You can take items back until you close it, then they are deleted. "Protect gear" keeps tools, weapons, armor and accessories out.
- **Tool Belt:** nine tool slots instead of eight, and slots for a Repair Kit and a Picnic Basket that keep working from there. The Utility Toolkit fits in a tool slot.
- **Leveled loot:** gear from chests and fishing has a random level from 5 to 20, with its perks. It never goes above the top level of its material.
- **Silk Touch and Fortune:** shovels can hold both, like pickaxes. A pickaxe or shovel with only Silk Touch can switch it off and on.

### Changed
- **Magnet Card:** items and experience now fly to you, through walls, for up to 5 seconds and 16 blocks. With a full inventory they stay at your feet.
- **Magnet Card** also fits bows, crossbows and tridents. Loot and experience from ranged kills go straight into your inventory, from any distance.
- **Hoe:** Area Harvest only harvests now, and grows up to 11x11 (levels 4, 8, 20 and 30). Mass Planting does the replanting.
- **Repair Kits** store durability instead of points: 1,000 in the Crude Repair Kit and 10,000 in the Repair Kit. Old kits convert by themselves. The Repair Kit is now made from a Crude Repair Kit.
- The Repair Kit in the belt repairs held items, armor, items in Curios slots and the tools in the belt. Broken items go first.
- **Picnic Basket and Lunch Bag:** a new window with a side panel for the eating mode. Click the shanks to set when automatic eating starts, and middle-click a food to lock it.
- **Sniper Card:** scroll while zoomed in to change the zoom, from 1.5x to 10x. The zoom stays after a shot until you let go of right-click.
- **Auto Smelt:** stone, deepslate and sand cost 1 extra durability for every 5 blocks. The card shows "Not in use" while Silk Touch is active.
- 24 perks are always active once unlocked, and no longer have a switch.
- **Tooltips:** only the basic stats have numbers. Perk and card icons sit close together.
- **Guide:** new screenshots, tips, a Gear Settings section and a Minecraft Changes page that lists what the mod changes in the normal game.

### Removed
- The Curios belt slots for the Repair Kit and Picnic Basket. Items in them go back to your inventory.

### Config
- `toolBeltSlots` is now `toolBeltToolSlots`, with 9 as the default.
- `sniperZoom` is now the maximum zoom.
- `autoSmeltBlocksPerDurability` sets the extra durability cost of Auto Smelt (0 is free).
- New settings for the Magnet Card, the Trash Can and leveled loot.
- The settings for the hoe's harvest and the Repair Kits have new names. Set them again if you changed them.

## 1.2.4

2026-12-25

### New
- **Vein Miner rework:** pickaxes unlock it at level 5 (was 24). It grows every 5 levels, from 4 blocks to 64 blocks at level 45.
  - At level 50 it works on every block a pickaxe is made for, not only ores.
  - Level 50 also unlocks shapes: Shapeless, 1x1, 1x2, 3x3 (needs the 3x3 or 5x5 Mining Card), Mining Tunnel (diagonally down) and Escape Tunnel (diagonally up). Hold Sneak and scroll to change the shape.
  - Ores are always mined as a vein, whatever shape you choose.
  - An outline and a panel show what will be mined.
  - Level 50 shovels get Vein Miner too.
- **5x5 Mining Card:** fits diamond and netherite pickaxes, shovels and hoes, and shears from level 20. Crafted from the 3x3 Mining Card, 4 blocks of redstone, 2 diamonds and 2 paper.
  - It replaces the 3x3 Mining Card on your tool. Choose 1x1, 3x3 or 5x5 in the Area Mining Settings window, or press Z for the next size.
  - On walls it mines 3 blocks above and 1 below the block you hit, so tunnel floors stay flat.
  - Hoes also till 5x5.
- **Pickaxe perks:**
  - Stone Saver (level 5): natural stone sometimes costs no durability.
  - Prospector (level 15): press H to learn which ores are nearby.
  - Mineral Recovery (level 30): natural stone in the Overworld sometimes drops extra minerals.
  - Deep Miner (level 40): you mine faster underwater and while not standing on the ground.
  - Motherlode (level 50): natural deepslate at Y 0 or lower very rarely drops a treasure.

### Changed
- Vein Miner costs much less hunger: about 2 shanks for 64 blocks.
- 3x3 Mining is slower: each extra block adds 15% mining time. A full 3x3 takes 2.2 times as long as one block.
- Pickaxes show breaking cracks on every block that 3x3 or 5x5 Mining will break.
- Perk names in the guide are purple.

### Config
- New settings for Vein Miner's levels, sizes, shapes, speed and hunger, and a block blacklist. Some have new names, so set them again if you changed them.
- `areaMining5x5Enabled`, `areaMining5x5Size`, `areaMining5x5VerticalOffset`, `areaMining5x5ExtraDurability` and `areaMining5x5OutlineEnabled`.

## 1.2.1

2026-12-25

### New
- **All other gear levels up:** tools, weapons and armor from other mods level from 0 to 50. So do wooden and golden gear, chainmail, maces, turtle helmets and elytra.
  - This gear has no perks, only better stats: +25% durability at levels 5, 15, 25, 35 and 45. Armor also gets +5% armor and +2% toughness at levels 10, 20, 30, 40 and 50.
  - When it runs out of durability it becomes broken instead of disappearing, so you can repair it.
  - The Mastery Tome works on it.
  - Not included: bows, shields, fishing rods and brushes from other mods, and items without durability.
- **Bow perks**, each with its own switch. Crossbows don't get them.
  - Steady Aim (level 5): fully drawn arrows fly straighter.
  - Mobile Archer (level 15): walk faster while drawing.
  - Longshot (level 25): more damage against distant enemies.
  - Hunter's Mark (level 35): fully drawn hits outline hostile mobs. Only you see the outline.
  - Quick Nock (level 45): killing a hostile mob with an arrow makes your next draw faster.
  - Ricochet (level 50): fully drawn hits on hostile mobs can bounce to up to two more.

### Changed
- Ores give pickaxes 2 XP per dropped item (was 1).
- Pickaxes also get 1 XP for every 20 natural stone blocks. Blocks placed by players give no XP.

### Config
- Leveling for other gear can be turned off, can get another maximum level, and has a blacklist for a whole mod or a single item.
- `oreXpPerDrop` and `stoneBlocksPerXp`. The block tag `toolleveling:pickaxe_xp_stone` decides which stone counts.

## 1.1.0

2026-12-25

### New
- **Hedge Trimmer Break mode** (shears): breaks plants normally instead of shearing them, so you get seeds from grass and saplings from leaves. The button in Tool Settings (V) now has Shear, Break and Void. Void destroys the drops and still needs the Void Filter Card.

## 1.0.0

2026-12-25

First public version, for Minecraft 26.3 with NeoForge. Your tools, weapons and armor level up as you use them, unlock perks, and upgrade to the next material without losing anything.

### New
- **Leveling** for pickaxes, axes, shovels, hoes, swords, spears, tridents, bows and crossbows, shields, armor, fishing rods, shears and brushes.
- **Materials:** gear goes from stone or leather to copper, iron, diamond and netherite, with a top level of 5, 10, 20, 40 and 50. It keeps its level, perks, cards, enchantments and name.
- **Over 50 perks**, such as Vein Miner, Lumberjack, Area Harvest, Mass Shearing, Lifesteal, Guardian and a jump in the air.
- **Broken state:** leveling items never disappear. They stop working until you repair them.
- **10 upgrade cards:** 3x3 Mining, Torch, Auto Smelt, Void Filter, Magnet, Elytra Flight, Creative Flight, Step Assist, Sniper and Soulbound.
- **Crude Repair Kit and Repair Kit:** repair your gear from the inventory.
- **Tool Belt:** holds 8 tools, with a round menu (R) to swap them.
- **Utility Toolkit:** portable workstations, from a crafting table to an ender chest.
- **Quiver:** holds 5 stacks of arrows of any kind.
- **Lunch Bag and Picnic Basket:** eat from a bag. The basket also feeds you by itself.
- **Potion Vial and Elixir:** hold 8 or 16 drinks of one potion.
- **Mastery Tome:** turns 30 experience levels into 5 levels for an item.
- **Ancient Tome:** found by brushing, with one enchantment at one level above its normal maximum.
- **Tool Settings (V), tooltips with icons, and an in-game guide** (needs GuideME).
- **Config file and commands:** almost every number can be changed.

### Changes to normal Minecraft
- Wandering traders sell 2 random pieces of level 30 gear for 64 emeralds each.
- Trail ruins, desert wells, desert pyramids and ocean ruins are more common in new chunks.
- The Warden always drops 1 to 5 echo shards.
- Potions stack to 3.
- Enchanting tables keep the lapis you leave in them.
