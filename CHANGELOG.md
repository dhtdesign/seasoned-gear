# Changelog

All changes to Seasoned Gear, for each version. The newest version is always on top.

Dates are written as year-month-day. Versions marked `-beta` or `-rc` are test builds.

| Version | Date | In short |
|---|---|---|
| [1.4.0-beta.2](#140-beta2) | Pending | New Card Station, Fletching Table and restocking windows, Send to quiver, a "+" button in JEI and EMI for the Fletching Table, salvaging up to 8 pieces at once, updated guide, protected areas, config warnings, better Training Dummy statistics, faster Lumberjack and Fletching Table, fixes for bleeding, bolt blasts, Lifesteal and trees grown with bone meal |
| [1.4.0-beta.1](#140-beta1) | 2027-01-02 | Card Station salvage, Mastery Tomes, balance changes, Training Dummy, fletching and Torch bows |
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

## 1.4.0-beta.2

Beta build for Minecraft 26.3 and NeoForge. Install the same version on the server and all clients.

### Card Station

Rebuilt all four tabs. Recipes, fragment costs and salvage rewards are unchanged.

| Part | Before | Now |
|---|---|---|
| Side panel | On every tab | Only on the Upgrades tab |
| Taking off a card | Take the card out of a slot on the right | Select the card and click **Take off** |
| Salvaging | 1 piece at a time | Up to 8 pieces at once |
| Mastery Crystals and Blank Mastery Tomes | Crafting grid only | Crafting grid or the Mastery tab |
| Charging a Mastery Tome | Put the blank tome in a slot | Uses a blank tome from your inventory |
| Applying a Mastery Tome | Smithing table only | Smithing table or the Mastery tab |

- The window is slightly taller (215 pixels instead of 192) and the inventory stays in the same place on every tab.
- Gear that also fits on the Cards, Upgrades or **Use a tome** page you switch to stays in its slot. Everything else returns to your inventory. Closing the window returns everything.
- The four tabs now have their own symbols instead of items: a card moving out, an arrow out of a box, recycle arrows and a rank badge.

**Cards tab**

- The gear, its cards and the selected card are now together on one dark panel. It shows the card's name, what it does, its cost and how many fragments you have.
- **Take off** pays the fragments and puts the card in your inventory. The default cost is still 2 Mastery Fragments per card, and the gear keeps its level, enchantments and other cards.
- Taking off a card now needs room in your inventory. If there is no room or you have too few fragments, the button is gray and its tooltip says why.
- Only the cards on the gear are shown. The empty card places are gone.
- Without gear, the window says what taking off a card costs. Hover over a card to see its full tooltip and the gear it fits on.

**Upgrades tab**

- Installing Reinforced Storage and Restocking Upgrades works as before, with the same ingredients.
- The side panel now has the new restocking controls described under [Restocking settings](#restocking-settings).
- For items that can also hold Reinforced Storage, the panel says whether it is installed.

**Salvage tab**

- Added 8 slots for gear. They are all salvaged together.
- A list shows the fragments for each piece, and the total is shown beside the slots. If the list is too long, the last line says how many more pieces there are.
- Hover over a piece to see how many fragments come from its level and how many from its cards.
- The **Salvage** button shows how many pieces it will destroy. The station then asks with **Cancel** and **Destroy**, and says how many pieces and cards will be lost. Changing the gear in the slots cancels the question.
- You need room for all of the fragments before you can salvage.
- A piece that gives nothing turns red, stays in its slot and is never destroyed. The list says why:

| Text in the list | Reason |
|---|---|
| too low | Below the minimum level, 5 by default |
| no reward | The configured reward for its level is 0 |
| not allowed | On the salvage blacklist |
| not loot | The server only allows gear found as loot |
| empty it first | It has items inside or is loaded with ammunition |
| turned off | Salvaging is disabled |

**Mastery tab**

The tab now has two pages, **Make** and **Use a tome**. Make uses the items in your inventory, and the result goes to your inventory:

| Item | Default cost |
|---|---|
| Mastery Crystal | 4 Mastery Fragments |
| Blank Mastery Tome | 8 Mastery Fragments + 1 Book |
| Mastery Tome | 10 Mastery Fragments + 1 Blank Mastery Tome + 30 experience levels, with an enchanting table within 8 blocks |

- A missing requirement is shown in red. Hover over a row to see all of them.
- Crystals and blank tomes follow their crafting recipes. If a datapack removes or changes the recipe so that these ingredients no longer work, the station can't make that item either.
- In Creative mode, making these items costs no fragments or levels. The book or blank tome is still used up.
- **Use a tome** has a slot for finished Mastery Tomes and one for the gear. It shows the level before and after, with a bar up to the level cap.
- The levels are the same as at a smithing table: 5, 4, 3 or 2 depending on the gear's level. A warning in the tooltip says when some of them don't fit under the level cap. Gear at its cap can't use a tome.

### Fletching Table

Rebuilt the Craft and Modify tabs. Recipes and output amounts are unchanged. The window is taller (194 pixels instead of 166) to make room for the new controls.

- The Craft and Modify tabs now have their own symbols (a hammer, and fire, ice and shock) instead of arrows.

**Craft tab**

- Added a **Send to quiver** switch. While it is on, arrows and bolts you take from the result slot go straight into your quiver.
- A click crafts one batch into the quiver. Shift-click crafts as many batches as fit.
- A whole batch must fit in the quiver. Without a quiver, or without enough room, a click takes the result normally and shift-click sends it to your inventory.
- The switch is on by default and your choice is remembered on your computer. Without a quiver it is gray and says **No quiver with you**.
- Each slot now only accepts items that an arrow or bolt recipe uses there, including compatible recipes of other mods.
- The third slot is now called **Tail** instead of Fletching.

**Modify tab**

- The modifier buttons are now one steel bar, as long as its choices. Each picture shows the finished bolt or arrow instead of the ingredient. Tipped Arrows show the potion.

| On the bar | Meaning |
|---|---|
| Light button | The modifier you chose |
| Normal picture | You have the ingredient. Click to insert it or swap it with the current one |
| Faint picture | The ingredient is missing |

- Under the bar you see the name and a **Needs** line with the ingredient's picture and name, for the one under the mouse or else the chosen one. It is green when you have the ingredient and red when you don't. The effect is no longer shown there. Hold Shift to see it in the tooltip.
- The potion picture is now the potion in the slot, or else the one a click takes from your inventory. It is gray when you have none. Before, it was always Poison.
- Hold Shift over a bolt to see its full tooltip. Potions show theirs without Shift.
- The window now says when ammunition has no modifiers.

**"+" button in JEI and EMI**

- Fletching Table recipes now have a "+" button, like recipes for a crafting table. Open a Fletching Table (or the one in a Utility Toolkit), look up a recipe and click it. The ingredients go from your inventory into the slots, and the window switches to Craft or Modify by itself.

| You do | What happens |
|---|---|
| Click | Puts in the ingredients for one batch. If this recipe is already in the slots, it adds one more batch |
| Shift + click | Puts in as many batches as you have ingredients for and as fit in the slots |
| Click with other items in the slots | Those go back to your inventory first |
| Click with other items in the slots and no room for them | Nothing moves. The button is gray and says that your inventory has no room |
| Hover while something is missing | The button is gray and says what you need, such as "Missing: 4 Glowstone Dust". The missing slots are red |

- For Tipped Arrows it takes the potion in the recipe, not another one.
- It uses your inventory, hotbar and the slots of the table. It doesn't take items out of your offhand, quiver or other bags.
- The server moves the items, all of them or none, so nothing can get lost or doubled. It works the same if JEI or EMI is only on your computer and not on the server.

**Clickable arrow**

- With JEI or EMI, the gray arrow before the result slot opens all Fletching Table recipes, like the arrow of a furnace. It turns blue under the mouse and says **Show recipes**. With both mods it opens EMI. Without them it is just an arrow.

**Arrows from other mods in JEI and EMI**

- The Fletching Table page in JEI and EMI now comes from the recipes the server has loaded instead of a fixed list. Every recipe the table can make is there, also from other mods and datapacks.

| | Before | Now |
|---|---|---|
| Arrows from other mods and datapacks | Worked at the table, but only showed as crafting recipes | On the Fletching Table page too, with their "+" button |
| Recipe that accepts several items | Not there | The slot shows all of them in turn |
| A datapack changes the recipe for arrows or bolts | Still showed the old recipe | Shows the changed recipe |
| Amounts | Calculated apart from the table | The amount the table really makes, including the 2x bonus |

- Tipped Arrows are now at the end of the page, after all other recipes. With `fletchingAllowFlasks` on, potions without an effect, such as Water, no longer show an Alchemical Vial or Flask, because those can't hold them.
- Recipes you saved as a favorite in EMI stay saved.

### Restocking settings

The settings window, the Picnic Basket and the Card Station now use the same controls. What restocking does is unchanged, and saved settings on your items are kept.

| Before | Now |
|---|---|
| Restocking: ON / OFF button | On/off switch |
| One button that went through the modes | A list with all three modes, click the one you want |
| All compatible | **All that fits** |
| Previously stored (default) | **Stored before** (default) |
| Selected only | Selected only |
| - and + buttons, one item per click | A slider from 0 to 64 (default 0) |
| Reset remembered | **Forget** |

- The slider sets how many items of each kind always stay in your inventory. Drag it, click on it, or use the left and right arrow keys to change it by 1.
- Hover over a mode to see what it does.
- The windows now show how many kinds the item remembers. **Forget** drops every kind that is not in the item at that moment. It is gray when there is nothing to forget.
- A Picnic Basket with the Restocking Upgrade has two tabs on its side panel: **Eat** for the eating modes and **Refill** for restocking. They replace the button at the bottom of the panel.

### Reinforced Storage and Restocking Upgrades

- The Reinforced Storage Upgrade now needs 4 Mastery Crystals instead of 4 iron ingots. The 4 shulker shells and the diamond stay. Upgrades you already made or installed keep working.
- New icons for both: a chest on a steel plate and a hopper on a copper plate.

### Special bolts

The crossbow's damage perk (+15% per 10 levels, each on top of the last) also raised the blast and splash of special bolts. It now raises only the direct hit of the bolt. A shooter caught in their own explosion no longer takes the extra damage either.

Default blast or splash damage in health points:

| Crossbow level | Explosive, before | High-Explosive, before | Fragmentation, before |
|---|---:|---:|---:|
| 0 to 9 | 22 | 36 | 4 |
| 10 to 19 | 25.3 | 41.4 | 4.6 |
| 20 to 29 | 29.1 | 47.6 | 5.3 |
| 30 to 39 | 33.5 | 54.8 | 6.1 |
| 40 to 49 | 38.5 | 63.0 | 7.0 |
| 50 | 44.2 | 72.4 | 8.0 |
| **Now, at every level** | **22** | **36** | **4** |

- The numbers are for hits on mobs, before armor and other protection. Explosion damage to players also depends on the difficulty. Explosive and High-Explosive show the most damage possible, at the center of the blast. It gets lower with distance and behind cover.
- The configured values are unchanged: blast strength 1.5 and 2.5, and 4 splash damage within 3 blocks.
- The direct hit of all nine bolts and their other effects are unchanged.

### Hemorrhage Oil

Bleeding counted as a melee hit by the player. It now has its own damage type, `toolleveling:bleed`.

| When a target bleeds | Before | Now |
|---|---|---|
| Each bleed tick | Pushed the target away from you | Doesn't push it |
| Lifesteal on the sword in your hand | Could heal you on each tick | Doesn't heal you |
| The target dies from bleeding | The melee weapon in your hand got kill XP | No kill XP for that weapon |
| The target is a Guardian with its spikes out | The spikes could hurt you for 2 damage on each tick | They don't hurt you |
| You keep attacking | Most bleeding was lost | Every tick does its full damage |
| Your next hit right after a tick | Lost that damage, and did no knockback | Full damage and normal knockback |

- The last two come from a Minecraft rule: for half a second after damage, a mob ignores weaker damage, and stronger damage only counts for the difference. Bleeding now stays out of that rule in both directions. Poison and Wither from Venom and Withering Oil work as before, like in normal Minecraft.
- Example: a hit for 8, a bleed tick of 3 a moment later, then another hit for 8 half a second after the first.

| | Damage before | Damage now |
|---|---:|---:|
| First hit | 8 | 8 |
| Bleed tick, 3 stacks | 0 | 3 |
| Second hit | 8 | 8 |
| **Total** | **16** | **19** |


- The bleed damage itself is unchanged: 1 health point per second per stack for 5 seconds, up to 3 stacks. It still ignores armor.
- You still get credit for the kill. Magnet and Void Filter Cards still work on the drops.

### Training Dummy statistics

The Effects tab is new. It had 19 rows, and most of them were empty.

- It only shows what happened in this session or the one before it, in three groups: damage from effects with its total, oils, and bonus damage.
- Each oil has one row with how often it worked and how often it was tried. Hover over it for the percentage, and for how often the target was immune.
- New: the bonus damage of Brittleness Oil, Hollow-Point Bolts and Armor-Piercing Bolts. The Damage tab shows it for each hit as Oil share and Bolt share.
- Explosions are only on the Ranged tab now, and the Before numbers are under their heading.

| What you do | Before | Now |
|---|---|---|
| Use weapon oils on a Wither or Ender Dragon dummy | They worked as on a normal mob. One bleeding stack did 5 damage in total | They work as on the real boss. One bleeding stack does 1 damage in total |
| Hit it with an explosive bolt | The blast was a second hit, and a critical one if the bolt was | Same hit, with the damage of both |
| Stand it next to the target of a Fragmentation Bolt | The splash counted as a direct shot | Counts as a blast |
| Let it burn, bleed or suffer after your last hit | Stopped counting after 5 seconds, and made the average DPS too high | Counts for 10 seconds in Total Damage, and never in the average DPS |
| Start a new session on a dummy with Simulated Health | It still missed the health from the last one, so **Time to Kill** was too short and Executioner started too early | It starts with full health, unless another player is still fighting it |
| Call lightning on it, such as with Channeling | No damage | Counts as your hit, called Lightning in the History |
| Use a mod with its own bleeding or burning | Not counted, or counted as hits | Counts as an effect, if the modpack adds it to a tag |

- On a real mob, Channeling lightning mostly adds nothing right after a strong trident hit, because weaker damage is ignored for half a second. The dummy does the same. The Ender Dragon ignores lightning, so its dummy does too.

### Protected areas

Minecraft checks spawn protection only for the block a player clicks or mines. Perks that change more blocks now check every extra block too.

| Perk or card | Inside spawn protection, before | Now |
|---|---|---|
| 3x3 and 5x5 Mining Cards | Extra blocks were mined | Skipped |
| Column Clearer | Blocks above were dug | Skipped |
| Lumberjack | Logs and leaves were removed | Skipped |
| Area Harvest | Crops were harvested | Skipped |
| Green Thumb | Crops could grow | Skipped |
| Hedge Trimmer | Plants and kelp were cut | Skipped |

- The world border is checked in the same way.
- Lumberjack's leaves and the kelp of Hedge Trimmer now also ask land-claim mods, like the other blocks already did. Felling a tree at the edge of a claim no longer removes leaves inside it.
- Green Thumb can't ask land-claim mods, because nothing is broken or placed when a crop grows.
- Blocks outside protected areas work as before. Operators can still change blocks inside spawn protection, and single-player worlds don't have it.

### Lifesteal

Lifesteal healed 20% of the full damage of a hit, even when the mob had less health left. It now heals 20% of the health the mob really loses.

| Hit | Before | Now |
|---|---:|---:|
| 16 damage on a mob with 40 health left | 3.2 | 3.2 |
| 16 damage on a mob with 10 health left | 3.2 | 2 |
| 16 damage on a mob with 4 health left | 3.2 | 0.8 |

The numbers are health points. One heart is 2 health points.

### Performance

These changes don't change what anything does.

- Felling a tree with Lumberjack now looks at every block around the tree only once. Before, it looked again for every leaf, so one big tree could cause up to about 746,000 block lookups at once with the default settings. In a test with the same number of leaves it is now about 9,000.
- The Fletching Table now remembers which crafting recipes can make arrows or bolts, until the recipes are reloaded. Before, it went through every crafting recipe each time a slot changed, which is slow in big modpacks.
- The Fletching Table window now looks for your quiver, and the Salvage tab calculates its rewards, once per tick (20 times per second) instead of on every frame.

### Bug fixes

- Fixed nearly broken crossbows gaining durability from firework rockets. A rocket costs 3 uses, and the mod made room for all 3 so the crossbow couldn't be destroyed. When Unbreaking then saved durability, the crossbow could end up with 1 or 2 more uses than before the shot.
- Fixed the same problem between the arrows of one Multishot shot, where a crossbow that had just reached its broken point could get 1 use back.
- A shot now never adds uses. It takes what it really costs after Unbreaking, and still can't wear the bow or crossbow past its broken point.
- Fixed Hemorrhage Oil bleeding counting as a melee hit, special bolt blasts growing with the crossbow's level and Lifesteal counting damage beyond the mob's last health. See the sections above.
- Fixed Hemorrhage Oil bleeding doing almost no damage while you keep attacking, and weakening your next hit.
- Fixed the text on steel buttons you can't click, such as **Salvage** and **Install**, being almost invisible. These buttons are now dark with light text. The selected choice in Training Dummy settings that you can't change is easier to read too.
- Fixed trees and huge fungi grown with bone meal having one log that counted as placed by the player: the bottom log, or the north-west corner log of a 2x2 tree. Chopping that log first didn't start Lumberjack and gave no XP, and it stayed standing when you felled the tree from another log. Trees that were already grown with bone meal keep this problem on that one log.
- Fixed perks that change several blocks reaching into spawn protection, and Lumberjack removing leaves inside land claims.
- Fixed `/seasonedgear xp add` with a huge amount, such as `2147483647`, on gear that already has XP. The XP went below zero (about minus 2.1 billion), so the gear could no longer level up by playing. It now levels up to its maximum. Gear that already has this problem goes back to 0 XP the next time it earns XP, and then levels up normally.
- Fixed data from the last world staying in memory after you leave it: the last mob killed with a bow, trident, Magnet Card or Thorns, the last Hedge Trimmer cut, the last critical hit with a spear, and the outlines of Hunter's Mark. On servers, the last target of a player who left could also stay in memory. This doesn't change how anything plays.
- Fixed a rare problem in single-player where the Rocket Boost cooldown could count as ready too early, the first time it was checked after starting the game.
- Fixed the Quiver menu cutting "Armor-Piercing Bolt" in the middle of a word. It now shows "Armor-" and "Piercing Bolt". The same goes for other long words with a hyphen.

### Guide and documentation

- The page list on the left is now grouped, so it has 8 rows instead of 20. Click a group to open it:

| Group | Pages |
|---|---|
| Tools (new page) | Pickaxe, Axe, Shovel, Hoe, Shears, Brush, Fishing Rod |
| Combat | As before |
| Utility (new page) | Repair Kit, Tool Belt, Utility Toolkit, Lunch Bag, Alchemical Vial and Flask |
| Upgrades (new page) | Upgrade Cards with all card pages, Mastery Tome, Ancient Tome, Gearsmith |

- The three new pages have a table that links to everything in the group. Tools also shows how each tool earns XP, Utility what fits in the Tool Belt, and Upgrades what each Card Station tab does.
- The Other Gear page is now a section on the Tools page. The guide key on wood, gold and chainmail gear, maces, turtle helmets and elytra opens the Tools page.
- The Upgrade Cards and Utility Toolkit pages no longer show the same smithing recipe as a picture and as a recipe. Only the recipe is left, next to the text.
- Card names in the guide are now links to their page.
- Added the missing Magma Walker entry to the icon list, and the tooltip icons to the Magma Walker and Unraveling pages.
- The Unraveling and Magma Walker guide icons are now 72×72 pixels like the others. They were 9×9.
- Added 13 pictures: four for the Card Station (one for each tab), one for the Fletching Table, two for the Rocket Pouch and six for the Training Dummy.
- Replaced 15 outdated pictures of the Armor Settings, Advanced Repair Kit, Picnic Basket, Quiver, Training Dummy and Utility Toolkit. The Advanced Repair Kit pictures now show its capacity of 100,000 instead of 25,000.
- Split the Training Dummy settings in the guide into General and Simulation, with an explanation of each simulation switch.
- Added the "+" button and the clickable arrow of the Fletching Table to the guide and README.
- Updated the guide and README for protected areas, the new windows, bleeding, bolt blasts and Lifesteal. Added the new client setting and the bleed damage type to [ADMIN_GUIDE.md](ADMIN_GUIDE.md).

### Configuration and datapacks

| Setting | File | Default | What it does |
|---|---|---|---|
| `fletchingToQuiver` | Client | `true` | The Send to quiver switch of the Fletching Table |

- No synced settings were added or changed, so existing worlds don't need a config reset.
- The log now has a warning for synced settings that can't work. Before, they failed without a message. The values and what they do are unchanged.

| Mistake | What it does | Before | Now |
|---|---|---|---|
| A misspelled item in `copperUpgradeItem`, `ironUpgradeItem`, `diamondUpgradeItem` or `netheriteUpgradeItem` | Nobody can upgrade to that tier | No message | Warning |
| A misspelled item or a wrong number in `repairKitMaterials`, such as `minecraft:diamond=8oo` | The item adds nothing to a Repair Kit | No message | Warning |
| `salvageLevels` and `salvageFragments` with a different number of values | Salvaging gives nothing | No message | Warning |
| Another pair of lists with a different number of values, such as `veinMinerLevels` and `veinMinerSizes` | The extra values are never used | No message | Warning |

- The check runs when a world or server starts and after each config change. Every mistake is reported once. Look for `Seasoned Gear config` in `logs/latest.log`.
- Repair Kit materials of mods that aren't installed give no warning.
- Added the damage type `toolleveling:bleed` (`damage_type/bleed.json`). Datapacks that protect against or change Hemorrhage Oil bleeding should use it instead of `minecraft:indirect_magic`.
- The new damage type is in these tags: `minecraft:no_knockback`, `minecraft:bypasses_armor`, `minecraft:bypasses_wolf_armor`, `minecraft:avoids_guardian_thorns`, `minecraft:panic_causes`, `minecraft:witch_resistant_to` and `neoforge:is_magic`.
- Added the damage type tag `toolleveling:training_dummy_lasting_damage`. The Training Dummy counts damage in it as an effect, not as a hit. Add the bleeding or burning of other mods there.

## 1.4.0-beta.1

Beta build for Minecraft 26.3 and NeoForge. Install the same version on the server and all clients.

### Card Station and equipment salvaging

- Added four left-side icon tabs for Cards, Upgrades, Salvage and Mastery, matching the Armor Settings interface. Hover over a tab to show its name.
- Added equipment salvaging: unwanted leveling gear can be converted into Mastery Fragments at the Card Station.
- Equipment must be at least level 5. Both found leveled gear and gear leveled by the player are accepted by default; administrators can restrict salvaging to leveled loot.
- The Salvage tab previews the base fragment reward, the number of installed cards, the card bonus and the total reward before confirming.
- Each installed upgrade card adds 2 Mastery Fragments by default. Cards that have been replaced by stronger versions do not count twice.
- Salvaging permanently destroys the equipment, including its enchantments, levels and installed cards. Remove cards you want to keep first. Empty stored items and unload ammunition before salvaging.
- Salvaging does not award player XP.
- Added configurable minimum level, fragment reward tiers, card bonuses, permitted gear sources and an item blacklist for modded gear.

Default base rewards:

| Gear level | Mastery Fragments |
|---|---:|
| 5–9 | 2 |
| 10–14 | 3 |
| 15–19 | 4 |
| 20–29 | 6 |
| 30–39 | 10 |
| 40–49 | 16 |
| 50 and above | 24 |

For example, level 10 gear with two installed cards yields 7 fragments: 3 from the equipment and 4 from the cards.

### Mastery Fragments, Crystals and card removal

- Added Mastery Fragments as a resource obtained through salvaging.
- Added Mastery Crystals. Craft four Mastery Fragments in a 2×2 crafting grid to obtain one crystal.
- Removing an upgrade card at the Card Station now costs 2 Mastery Fragments from the player's inventory instead of player XP.
- The recovered card and equipment are returned separately. Equipment retains its levels, enchantments, perks and remaining cards.
- The fragment cost is configurable and shown in the Card Station, JEI, EMI and the in-game guide.
- Added Mastery Crystals to advanced upgrade card crafting recipes to connect equipment salvaging with progression.

### Mastery Tome rework

- Blank Mastery Tomes can now be crafted with a book surrounded by 8 Mastery Fragments. Existing sources for Blank Mastery Tomes remain available.
- Charge a Blank Mastery Tome in the Card Station's Mastery tab using 10 Mastery Fragments and 30 experience levels.
- An enchanting table must be within 8 blocks of the Card Station by default. No bookshelves or lapis lazuli are required.
- The nearby table requirement and its range can be configured. Modded enchanting tables can be added through the `toolleveling:mastery_enchanting_tables` block tag.
- Moved tome charging out of the enchanting table interface, so tome charging no longer needs to replace its normal menu.
- Finished Mastery Tomes remain applicable at a smithing table and cannot exceed the equipment's material or type level cap.
- Reworked the level gain into four configurable progression tiers.

| Equipment level before using a tome | Levels granted |
|---|---:|
| 0–19 | 5 |
| 20–29 | 4 |
| 30–39 | 3 |
| 40 and above | 2 |

### Magma Walker Card

- Added a craftable upgrade card for boots, including compatible modded boots.
- Requires the Frost Walker enchantment to function. It uses the enchantment level to determine the walking radius.
- Creates temporary Crusted Lava over exposed lava source blocks while walking. Flowing lava and water are unaffected.
- Crusted Lava cracks as it ages and eventually restores the original lava source.
- The crust cannot be collected or pushed. The card does not provide fire resistance or additional protection from magma blocks.
- Added independent Frost Walker and Magma Walker switches in Gear Settings. Either effect can be used without the other, or both can be active together.
- Frost Walker's ice-formation switch is available on enchanted boots even without a Magma Walker Card. Switching off ice formation does not remove the enchantment or its normal protection from hot blocks.
- Added a configurable Magma Walker enable switch, card tooltips, crafting and installation recipes, guide entries, and recipe viewer support.

### Unraveling Card

- Added a new craftable upgrade card for shears. Install it at a smithing table using an Upgrade Smithing Template.
- Recover wool or string from compatible items in the crafting grid. The upgraded shears remain in the grid and lose durability.
- Normal shearing, block breaking and block drops are unchanged. Recycling has no in-world interaction.
- Supports all 16 wool colors. Beds and banners return wool in their base color; banner patterns and other materials are lost. Three carpets must be the same color. Wool of different colors can be converted into string together.
- Eight wool blocks in eight crafting slots can yield 32 string in one batch.
- Recycling preserves the shears' level, XP, enchantments and cards. It consumes the listed durability before Unbreaking reductions and grants no equipment XP or Fortune bonus.
- Added safeguards against recycling named, damaged, enchanted, leveled or upgraded gear by default. Bundles must be emptied and crossbows unloaded first. The protected durability limit is respected.
- Added datapack-defined recipes using the `toolleveling:unraveling` recipe type, including item or tag ingredients, input count, output, durability cost and recipe groups.
- Added synced recycling settings and JEI, EMI and GuideME support.
- Updated the card icon's frame and bottom stripe to match the other upgrade cards.

Included recycling recipes (in addition to the upgraded shears):

| Input | Output | Shears durability cost |
|---|---|---:|
| 1 wool | 4 string | 1 |
| 3 matching carpets | 2 matching wool | 1 |
| 1 bed | 3 matching wool | 2 |
| 1 banner | 6 matching wool | 2 |
| 1 painting | 1 white wool | 1 |
| 1 cobweb | 9 string | 1 |
| 1 bow | 3 string | 1 |
| 1 crossbow | 2 string | 2 |
| 1 fishing rod | 2 string | 1 |
| 2 leads | 4 string | 1 |
| 1 bundle | 1 string | 1 |
| 6 scaffolding | 1 string | 1 |
| 1 candle | 1 string | 1 |

### Upgrade card recipes

- Added a crafting recipe for the Void Filter Card. Existing loot and fishing sources remain available.
- Added a crafting recipe for the Unraveling Card and Magma Walker Card.
- Rebalanced advanced card recipes. Basic card recipes and the Skybound Core recipe remain unchanged.
- Auto Smelt and Advanced Crash Guard remain loot-only.

New and revised crafting ingredients:

| Card | Ingredients per card |
|---|---|
| Void Filter | 4 Obsidian, 4 Paper, 1 Ender Pearl |
| Unraveling | 6 String, 2 Iron Nuggets, 1 Paper |
| 5x5 Mining | 4 Redstone Blocks, 2 Diamonds, 1 3x3 Mining Card, 2 Mastery Crystals |
| Ocean | 2 Paper, 4 Nautilus Shells, 1 Heart of the Sea, 2 Mastery Crystals |
| Elytra Flight | 4 Phantom Membranes, 2 Paper, 1 Elytra, 2 Mastery Crystals |
| Magma Walker | 4 Magma Cream, 2 Magma Blocks, 1 Netherite Scrap, 2 Mastery Crystals |
| Sniper | 4 Echo Shards, 1 Spyglass, 1 Nether Star, 3 Mastery Crystals |
| Soulbound | 4 Echo Shards, 1 Nether Star, 4 Mastery Crystals |
| Creative Flight | 4 Echo Shards, 1 Skybound Core, 4 Mastery Crystals |

The exact shaped crafting layouts are shown in-game and in the README.

### Fletching Table

- Made the vanilla Fletching Table a functional ammunition crafting workstation. Fletchers retain their profession and can still use it as their job site.
- Added Craft and Modify icon tabs on the left, matching the Card Station and Gear Settings.
- Craft mode uses three slots for the tip, shaft and fletching. Modify mode uses ammunition and a modifier.
- Added support for compatible vanilla and modded arrow crafting recipes, with configurable recipe imports and exclusions.
- By default, regular and spectral arrows have a 2× crafting output multiplier at the Fletching Table. Their regular crafting recipes are unchanged.
- Tipped arrows always use eight arrows per potion and produce eight tipped arrows. Regular potions, splash potions and charged alchemical containers are optional and disabled by default.
- When alchemical containers are enabled for tipping, one stored potion charge is consumed without the Flask duration bonus. Weapon oils cannot tip arrows.
- All nine specialized bolts are exclusive to the Fletching Table while the feature is enabled. No duplicate regular crafting recipes are available in that mode.
- Disabling the Fletching Table restores the standard crafting-grid bolt recipes.
- Shift-clicking ingredients routes them to compatible slots regardless of insertion order.
- Added modifier shortcuts that insert or replace ingredients, including when a modifier is already present. Existing stacks are returned safely.
- Removed the redundant information panel and compacted the interface.
- Added rotating faded ingredient examples, clearer slot labels, a larger output slot and result tooltips.
- Changing tabs or closing the window returns unused ingredients.
- Shift-clicking the output crafts multiple batches when space and ingredients allow.
- Added a Fletching Table unlock for the Utility Toolkit, using an Upgrade Smithing Template, the Toolkit and a Fletching Table at a smithing table.
- Added dedicated Fletching Table recipes and previews to JEI, EMI and GuideME.

Default ammunition recipe examples:

| Ingredients | Output |
|---|---|
| 1 Flint + 1 Stick + 1 Feather | 8 Arrows |
| 1 Arrow + 4 Glowstone Dust | 4 Spectral Arrows |
| 8 Arrows + 1 Lingering Potion | 8 Tipped Arrows |
| 1 Netherite Scrap + 1 Iron Ingot + 1 Feather | 8 Sniper Bolts |

### Specialized bolt balance

- Increased the Sniper Bolt batch output from 4 to 8, both at the Fletching Table and in its fallback crafting recipe.
- Shock Bolts now grant the affected target a configurable 5-second stun immunity after the stun expires.
- Repeated Shock Bolt hits still deal their damage during the stun and immunity period, but cannot continuously reapply the stun.
- The other specialized bolt damage values and effects remain unchanged.

### Torch Card for bows

- Added bow compatibility to the Torch Card.
- Select torches in the ammunition wheel to enter torch-shooting mode.
- Fire a torch to place it at a valid block impact position, allowing lighting at a distance.
- A Survival shot consumes a torch and bow durability, rather than a normal arrow. Torch shots are not intended to deal combat damage.
- Normal bow ammunition can be selected again through the ammunition wheel.

### Training Dummy improvements

- Split combat statistics into General, Damage, Ranged, Effects and History tabs.
- General statistics retain the current and previous combat session comparison, including DPS, hit counts, damage totals and simulated kill information.
- Added damage breakdowns, damage reductions, shield damage and health damage for more detailed equipment and target testing.
- Added attack distance, projectile speed and projectile travel time to the ranged statistics, for testing bows, crossbows and different ammunition types.
- Added weapon oil activation counts, damage-over-time statistics and effect tracking.
- Added a clickable attack history that retains hits across combat sessions instead of discarding earlier sessions when a new one starts.
- Added session separators and a draggable scrollbar. The history retains 20 hits per player by default (configurable from 1 to 100).
- Collapsed the unused weapon icon row when there is no icon to display, reclaiming space for statistics.
- Added a Simulation settings page. Weapon oils can be tested without consuming charges by default. Normal Survival ammunition consumption is unchanged.

### Repair Kit rebalance

Increased the default storage capacities of all three Repair Kit tiers and added configurable repair efficiency.

| Repair Kit | Capacity before | New capacity (stored points) | Durability restored per 100 points |
|---|---:|---:|---:|
| Crude | 2,500 | 5,000 | 100 |
| Normal | 15,000 | 25,000 | 110 |
| Advanced | 50,000 | 100,000 | 125 |

- Normal and Advanced Repair Kits now restore 10% and 25% more durability per stored point, respectively. Crude kits retain 100% efficiency.
- Efficiency applies to both manual and automatic repairs. Unused fractional repair bonuses carry forward to small subsequent repairs.
- Rebalanced material charging values to better account for the durability that repair materials restore in an anvil.
- Added Netherite Scrap as a charging material.
- Added support for tagged modded ingots through `c:ingots` and `toolleveling:repair_kit_materials`. Automatic fallback charging values cannot exceed the configured iron-ingot value.
- Added support for verified modded storage blocks that compact and unpack into nine matching ingots. Their automatic charging values are capped at nine times the iron-ingot value.
- The modded storage block conversion list is synchronized with clients so charging previews agree with the server.
- Added the `toolleveling:repair_kit_blacklist` item tag to exclude unwanted materials.
- Explicit material and block overrides remain supported, including disabling a material by setting its value to zero.

New default material charging values, before repair efficiency:

| Material | Stored points per item | Stored points per storage block |
|---|---:|---:|
| Copper Ingot | 60 | 540 |
| Nether Quartz | 40 | 160 |
| Iron Ingot | 100 | 900 |
| Amethyst Shard | 75 | 300 |
| Gold Ingot | 150 | 1,350 |
| Emerald | 200 | 1,800 |
| Diamond | 800 | 7,200 |
| Netherite Scrap | 1,000 | Not applicable |
| Netherite Ingot | 4,000 | 36,000 |
| Nether Star | 15,000 | Not applicable |

### Equipment progression and balance

**Weapons**

- Boss kills grant 3× the usual health-based weapon XP by default.
- Added the `toolleveling:weapon_xp_bosses` entity type tag so modpacks can customize which mobs qualify for the bonus.
- The multiplier is configurable and does not change vanilla XP orb drops.

**Fishing Rod**

Increased fishing XP to improve progression:

| Catch | Previous XP | New XP |
|---|---:|---:|
| Junk | 1 | 3 |
| Fish | 5 | 12 |
| Treasure | 10 | 30 |
| Special treasure | Item dependent | 50 additional XP per successful special roll |

Special treasure rolls, including Shipwreck Treasure, grant the bonus on top of the catch's normal XP. The values are configurable.

**Brush**

- Increased the XP earned for completely brushing out a suspicious block to 150.
- Pottery sherds now grant an additional 75 XP (225 total).
- Smithing templates now grant an additional 150 XP (300 total).
- The increased XP better reflects the limited number of suspicious sand and gravel blocks available for archaeology.

### JEI and EMI integration

- Added Repair Kit Charging recipes for Crude, Normal and Advanced Repair Kits, showing the amount of durability added by each material and the kit's capacity.
- Materials that add the same amount of durability share cycling ingredient slots. The previews use the synced settings and exclude disabled materials and items that cannot fit into an empty kit.
- Added Alchemical Filling recipes for Vials and Flasks using matching drinkable potions, weapon oils and concentrated weapon oils.
- Each matching bottle adds one charge. Up to eight matching bottles can be combined with a container in the crafting grid at once.
- Added Fletching Table recipes and ammunition modification previews.
- Removed duplicate bolt crafting recipes from the recipe viewers when the Fletching Table is enabled.
- Added Unraveling recipes with the actual materials, output and durability cost.
- Added Card Station salvage and Mastery Tome charging previews.
- Updated Card Removal previews to display the Mastery Fragment cost.
- Added the new cards to compatible equipment installation and removal previews.

### GuideME, README and documentation

- Added reusable crafting-style recipe panels with actual item icons, ingredient slots and outputs for custom mechanics, rather than plain inline ingredient lists.
- Added panels for Fletching Table recipes, weapon oil brewing and concentration, Repair Kit charging, alchemical filling, card installation and removal, Utility Toolkit workstations, Unraveling, salvaging and Mastery Tomes.
- Specialized bolt guide recipes now display Fletching Table recipes when enabled and regular crafting recipes when disabled, preventing missing-recipe errors.
- Moved the Fletching Table instructions into Minecraft Changes instead of maintaining a separate guide page under Upgrade Cards.
- Simplified Unraveling examples to show white wool, carpets, beds and banners as representatives of all 16 colors. The recipes for other colors remain functional, and custom recycling recipes remain supported.
- Updated guide pages to reflect the new features, material values, balancing, card recipes and interfaces.
- Moved administrative config instructions, operator commands and datapack examples out of the player-facing guide and into the dedicated [ADMIN_GUIDE.md](ADMIN_GUIDE.md).
- Updated the README with the latest gameplay information, recipes and links to the admin documentation.

### Bug fixes

- Fixed a critical leggings sprint perk bug that used the player's lifetime sprint distance instead of the current sprint distance when refunding exhaustion. This could make exhaustion hugely negative and prevent hunger and saturation from draining even after the leggings were removed.
- The leggings perk now reduces the actual vanilla sprint and sprint-jump exhaustion charges by `leggingsSprintSaving`. A setting of 0.50 reduces these costs by 50%, while walking, normal jumping, swimming and other exhaustion sources remain unchanged.
- Negative exhaustion saved in affected player data is automatically reset to zero the next time that data loads. Existing hunger, saturation and other player data are preserved, regardless of which gear the player is wearing. No manual player data editing or death is required.
- Fixed Training Dummy attack history being discarded when a new combat session starts.
- Fixed Fletching Table shift-click routing placing ingredients in the wrong slots.
- Fixed modifier shortcuts failing when another modifier was already inserted.
- Fixed specialized bolts remaining craftable in regular crafting grids when Fletching Table exclusivity was enabled.
- Fixed duplicate specialized bolt previews in JEI and EMI and missing custom-recipe displays in GuideME.

### Configuration and datapacks

- Added `/seasonedgear config reset` without a setting name to restore all synced configuration values to their built-in defaults.
- The full reset creates a timestamped backup of the existing synced TOML file before changing anything. If the backup fails, no settings are reset.
- The existing named-setting reset remains available for targeted changes.
- Added configuration options for equipment salvaging, Mastery Tome progression and charging, boss XP, fishing XP, Repair Kit efficiency and material compatibility, Magma Walker, Shock Bolt immunity, Fletching Table recipes and Training Dummy history.
- Added datapack support for custom Unraveling recipes and tags for Repair Kit materials, Repair Kit blacklists, boss XP, compatible enchanting tables and bonus ammunition.
- See [the admin guide](ADMIN_GUIDE.md) for all settings, commands, tags and datapack examples.

### Upgrading existing worlds and servers

Existing configurations retain their saved values. Back up your world before updating.

To adopt **all new synced defaults**, run:

```mcfunction
/seasonedgear config reset
```

This replaces all custom synced gameplay settings, including the Repair Kit material list and fishing XP values. A timestamped config backup is created automatically. Personal client settings and existing gear are not reset.

To apply **only the new Repair Kit capacities and material values**, use:

```mcfunction
/seasonedgear config reset crudeRepairKitCapacity
/seasonedgear config reset repairKitCapacity
/seasonedgear config reset advancedRepairKitCapacity
/seasonedgear repairkit reset
```

The last command replaces the entire charging material list with the built-in values, including custom material and block overrides. Skip it if you want to retain those entries. None of these commands empties existing kits.

If you disabled the leggings sprint perk to work around the hunger bug, restore the default with:

```mcfunction
/seasonedgear config reset leggingsSprintSaving
```

Affected players' negative saved exhaustion will be repaired automatically when their data loads. No extra recovery commands are needed.

For selective config resets, backup restoration and detailed migration instructions, see [Updating an existing world](ADMIN_GUIDE.md#updating-an-existing-world).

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
