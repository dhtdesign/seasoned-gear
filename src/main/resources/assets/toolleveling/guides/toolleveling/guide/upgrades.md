---
navigation:
  title: Upgrade Cards
  icon: toolleveling:upgrade_template
  position: 80
item_ids:
  - toolleveling:upgrade_template
  - toolleveling:card_station
  - toolleveling:area_mining_card
  - toolleveling:area_mining_5x5_card
  - toolleveling:flight_card
  - toolleveling:skybound_core
  - toolleveling:creative_flight_card
  - toolleveling:crash_guard_card
  - toolleveling:advanced_crash_guard_card
  - toolleveling:torch_card
  - toolleveling:auto_smelt_card
  - toolleveling:void_filter_card
  - toolleveling:magnet_card
  - toolleveling:step_assist_card
  - toolleveling:sniper_card
  - toolleveling:soulbound_card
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

<RecipeFor id="toolleveling:upgrade_template" />

## Taking a card off

<ItemImage id="toolleveling:card_station" scale="2" />

The **Card Station** is a block that takes cards off again. Put the gear in the left slot and click one of its cards.
The panel on the right tells what the card does and what it costs. Then take the card out of the right slot. You get the card back, and the gear keeps its level, perks, enchantments and other cards. It costs **5 experience levels** per card.

* The card's settings are lost, like the items chosen in a <Color color="#FFAA00">Void Filter</Color>.
* The <Color color="#FFAA00">5x5 Mining Card</Color> comes back as the 5x5 card. A 3x3 card it replaced does not come back. The same goes for <Color color="#FFAA00">Advanced Crash Guard</Color> and the normal one.
* <Color color="#FFAA00">Creative Flight</Color> has to come off before <Color color="#FFAA00">Elytra Flight</Color>. You get both cards back.
* Workstations in a [Utility Toolkit](utility_toolkit.md) can't be taken out.

<RecipeFor id="toolleveling:card_station" />

## Cards on found gear

Gear in chests has a **5% chance** to have a card on it, if there is one that fits. You can use it as it is, or take the card off for your own gear.

| Card | Where |
|---|---|
| <Color color="#FFAA00">3x3 Mining</Color>, <Color color="#FFAA00">Torch</Color>, <Color color="#FFAA00">Magnet</Color>, <Color color="#FFAA00">Step Assist</Color> | Any chest |
| <Color color="#FFAA00">Auto Smelt</Color> | Bastion Remnant |
| <Color color="#FFAA00">Void Filter</Color> | Stronghold, End City |
| <Color color="#FFAA00">Elytra Flight</Color> | End City |
| <Color color="#FFAA00">Soulbound</Color> | Ancient City |

## <Color color="#FFAA00">3x3 Mining Card</Color> (pickaxes, shovels, hoes and shears)

![3x3 Mining on](icons/area_mining_on.png) ![3x3 Mining off](icons/area_mining_off.png) Its icon in the tooltip: colored when on, gray when off.

<RecipeFor id="toolleveling:area_mining_card" />

Mining a block also mines the 8 blocks around it, in a flat 3x3 square facing you.

* Only blocks the tool can mine properly are broken, and not blocks much harder than the one you hit.
* It leaves suspicious sand and gravel, budding amethyst, spawners, rails, and blocks with an inventory alone. You can still mine those one by one.
* Every extra block costs 1 durability (Unbreaking does not help here) and gives its drops and XP.
* Mining takes **15% longer for each extra block** that breaks with it, so a full 3x3 takes 2.2 times as long as one block.
* **Pickaxe:** all the blocks that will break show cracks while you mine. While [Vein Miner](pickaxe.md) works, it takes over. At level 50 this card also gives it a 3x3 tunnel.
* **Shovel:** with [Column Clearer](shovel.md) on, the sand and gravel above all 9 blocks comes down. While <Color color="#B98CFF">Vein Miner</Color> works (level 50), it takes over, and this card gives it a 3x3 tunnel.
* **Hoe:** tilling one block also tills the 3x3 around it. Each extra block costs 1 durability, and blocks with something on top are skipped.
* **Shears:** cuts leaves, vines, cobwebs, wool and glow lichen. While [Hedge Trimmer](shears.md) works, it takes over.

Hold the tool and press <KeyBind id="key.toolleveling.tool_settings" /> to switch it on or off in Tool Settings, or press <KeyBind id="key.toolleveling.area_mining" /> to do it right away.

## <Color color="#FFAA00">5x5 Mining Card</Color> (diamond and netherite pickaxes, shovels and hoes, and shears)

![5x5 Mining on](icons/area_mining_5x5_on.png) ![5x5 Mining off](icons/area_mining_5x5_off.png) Its icon in the tooltip: colored when on, gray when off. While the 3x3 pattern is chosen, you see the 3x3 icon.

<RecipeFor id="toolleveling:area_mining_5x5_card" />

<Row gap="0">

![The Area Mining Settings window](images/area_mining_window.png)

<Column gap="0">

Made for tunnels: mining a block also mines up to 24 blocks around it. Shears need to be level 20 or higher.

* **Walls:** the 5x5 reaches 3 blocks above and 1 below the block you hit. Hit the block at eye level and the floor of your tunnel stays flat.
* **Floors and ceilings:** the 5x5 is centered on the block you hit.
* An outline shows which blocks will break.
* The rules of the <Color color="#FFAA00">3x3 Mining Card</Color> count here too: which blocks break, 1 durability for each extra block, and 15% more time for each extra block. A full 5x5 takes 4.6 times as long as one block.
* **Hoe:** tilling one block also tills the 5x5 around it.

If the tool has the <Color color="#FFAA00">3x3 Mining Card</Color>, this card replaces it, and you can still use the 3x3 pattern.

Hold the tool and press <KeyBind id="key.toolleveling.area_mining" /> to go from 1x1 (normal mining) to 3x3, 5x5 and back to 1x1.
You can also press <KeyBind id="key.toolleveling.tool_settings" /> and click **Mining** to choose one in this window: **P** is the block you hit, **X** are the blocks that break with it.

</Column>

</Row>

## <Color color="#FFAA00">Torch Card</Color> (pickaxes)

![Torch](icons/torch.png) Its icon in the tooltip.

<RecipeFor id="toolleveling:torch_card" />

Right-click a block with the pickaxe to place a torch. It uses no torches: each one costs the pickaxe 2 durability
(Unbreaking does not help here). A broken pickaxe can't place any. Chests, doors and other blocks you can use open first:
sneak to put a torch on them. If you hold a block in your offhand, that block is placed instead.

A shield, food you can eat, a bucket or a bow in your offhand also goes first, so you can still block with your shield. Sneak to place a torch anyway.

## <Color color="#FFAA00">Auto Smelt Card</Color> (pickaxes and shovels)

![Auto Smelt on](icons/auto_smelt_on.png) ![Auto Smelt off](icons/auto_smelt_off.png) Its icon in the tooltip: colored when on, gray when off.

<ItemImage id="toolleveling:auto_smelt_card" scale="2" />

This card can't be crafted. Look for it in the chests of a **Bastion Remnant** in the Nether: each chest has a 10% chance.

Blocks you break with the tool drop their smelted version: raw iron becomes iron ingots, sand becomes glass, cobblestone becomes stone.
Everything a furnace can smelt works, also items from other mods.

* **Fortune** counts first, then all the drops are smelted: 3 raw iron becomes 3 iron ingots.
* Extra blocks from <Color color="#B98CFF">Vein Miner</Color>, <Color color="#FFAA00">3x3 Mining</Color> and <Color color="#B98CFF">Column Clearer</Color> are smelted too, and the <Color color="#FFAA00">Magnet Card</Color> pulls the smelted items.
* You also get the experience a furnace would have given for natural ores, sand, clay and other shovel blocks. Stone and blocks a player placed give none. The tool earns the same XP as without the card.
* **Stone and deepslate cost 1 extra durability for every 5 blocks**, because they drop as themselves, like with Silk Touch. **Sand that becomes glass** costs the same. Unbreaking and <Color color="#B98CFF">Stone Saver</Color> don't reduce that. Ores, clay and everything else cost nothing extra.
* **Silk Touch** wins: while it is active, nothing is smelted, and Tool Settings shows the card in gray as "Not in use". Switch Silk Touch off or swap to Fortune there to smelt again.
* Only blocks the tool is made for: a log broken with a pickaxe stays a log.

**<Color color="#55FF55">Tip:</Color>** <Color color="#55FF55">if you need stone, use Silk Touch or pay the extra durability. Glass costs extra too. Use</Color> <Color color="#FFAA00">Auto Smelt</Color> <Color color="#55FF55">sparingly, and switch it off when you only want to dig.</Color>

Switch it on or off in Tool Settings.

## <Color color="#FFAA00">Void Filter Card</Color> (tools, bows and fishing rods)

![Void Filter on](icons/void_filter_on.png) ![Void Filter off](icons/void_filter_off.png) Its icon in the tooltip: colored when on, gray when off.

<ItemImage id="toolleveling:void_filter_card" scale="2" />

This card can't be crafted. Look for it in the chests of a **Stronghold** or an **End City**: each chest has a 10% chance.

It also unlocks the Trash Can in a [Utility Toolkit](utility_toolkit.md).

Fits any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or fishing rod. You choose the items you don't want, and they are **destroyed for good**
when they drop from blocks you break, crops you harvest, sheep you shear, mobs you kill or fish you catch with it.

<Row gap="0">

![The Void Filter screen](images/void_filter.png)

<Column gap="0">

Hold the tool, press <KeyBind id="key.toolleveling.tool_settings" /> and click **Filter** in the top right corner to choose the items:

* **Add:** click an item in your inventory to pick up a copy, then click a filter slot. There is room for 9 kinds of items.
* **Remove:** right-click a filter slot.
* A **green border** in your inventory marks items that are already in the filter.
* The card starts **switched off**: click the switch at the top when your filter is ready.
* **Esc** goes back.

Hold **Ctrl** over the tool to see what it filters.

</Column>

</Row>

* Works on the extra blocks from <Color color="#B98CFF">Vein Miner</Color>, <Color color="#FFAA00">3x3 Mining</Color>, <Color color="#B98CFF">Lumberjack</Color>, <Color color="#B98CFF">Column Clearer</Color> and <Color color="#B98CFF">Hedge Trimmer</Color> too, and goes before the <Color color="#FFAA00">Magnet Card</Color>.
* On shears it adds **Void** to the drops button of [Hedge Trimmer](shears.md), which destroys everything <Color color="#B98CFF">Hedge Trimmer</Color> cuts. That works even with an empty filter or the filter switched off.
* With **<Color color="#FFAA00">Auto Smelt</Color>** on, select the smelted item: stone instead of cobblestone.
* You still get all the XP, and it costs no extra durability.
* Harvesting with a hoe replants first, so filtering seeds never stops the replanting.
* Items in your inventory and items you pick up from the ground are never touched.
* Enchanted, renamed and filled items are never destroyed, and neither is what a killed player drops.

Switch it on or off in Tool Settings.

## <Color color="#FFAA00">Magnet Card</Color> (any tool, bow, crossbow or trident)

![Magnet on](icons/magnet_on.png) ![Magnet off](icons/magnet_off.png) Its icon in the tooltip: colored when on, gray when off.

<RecipeFor id="toolleveling:magnet_card" />

Fits any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or trident. It costs no durability or hunger.

**Tools and melee weapons** pull their drops and experience orbs to you, right through walls:

* It works on blocks you break, mobs you kill in melee, and sheep and beehives you shear. Extra blocks from <Color color="#B98CFF">Vein Miner</Color>, <Color color="#FFAA00">3x3 and 5x5 Mining</Color>, <Color color="#B98CFF">Lumberjack</Color>, <Color color="#B98CFF">Column Clearer</Color> and the hoe's <Color color="#B98CFF">Area Harvest</Color> count too.
* Each item is pulled for up to 5 seconds, from up to 16 blocks away. Drops of blocks you broke farther away, like the end of a long tunnel, still come to you.
* With a full inventory they still fly to you and stay at your feet. Make room and you pick them up.
* The pull stops when you put the tool away, switch <Color color="#FFAA00">Magnet</Color> off, or the tool breaks. The items stay on the ground.
* Other items on the ground, and items that you or other players drop, are left alone.

**Bows, crossbows and thrown tridents** put the loot and experience of a kill straight into your inventory, from any distance,
even if you switch to another item before the arrow hits. What doesn't fit drops at your feet.

The <Color color="#FFAA00">Void Filter</Color> goes first, and Mending works as normal. Switch it on or off in Tool Settings.

## <Color color="#FFAA00">Elytra Flight Card</Color> (diamond and netherite chestplates)

![Elytra Flight on](icons/flight.png) ![Elytra Flight off](icons/flight_off.png) Its icon in the tooltip: colored when on, gray when off.

<RecipeFor id="toolleveling:flight_card" />

The chestplate flies like an elytra: jump while falling to glide, and fireworks boost you, also [straight from the quiver](quiver.md#rocket-boost). You keep the chestplate's armor.
Gliding uses the chestplate's durability like an elytra (1 per second). A leveling chestplate stops gliding just before it would break.
Wear the chestplate and press <KeyBind id="key.toolleveling.tool_settings" /> with an empty hand to switch it on or off.

## <Color color="#FFAA00">Creative Flight Card</Color> (chestplates with <Color color="#FFAA00">Elytra Flight</Color>)

<RecipeFor id="toolleveling:creative_flight_card" />

Lets you fly like in creative mode: **double-tap jump** to start and stop, jump to go up and sneak to go down.
The chestplate needs the **<Color color="#FFAA00">Elytra Flight Card</Color>** first. This card upgrades it, so both share one tooltip icon.

Wear the chestplate and press <KeyBind id="key.toolleveling.tool_settings" /> with an empty hand. **<Color color="#FFAA00">Elytra Flight</Color>** switches all flying on or off,
and the **Mode** box below it switches between elytra and creative flight.

* Creative flight costs no durability, and you take no fall damage while it is switched on.
* Switching it off, taking the chestplate off or letting it break in the air makes you fall.
* Mining in the air is slower, as always when you are not standing on the ground.

The recipe needs 8 **echo shards** and a **Skybound Core**:

<RecipeFor id="toolleveling:skybound_core" />

The core takes a **heavy core** (from ominous vaults in Trial Chambers), 2 **nether stars**, 2 **dragon's breath** and 4 **resin bricks**.

## <Color color="#FFAA00">Crash Guard Card</Color> (helmets)

![Crash Guard](icons/crash_guard.png) Its icon in the tooltip.

<RecipeFor id="toolleveling:crash_guard_card" />

You take **30% less damage when you crash while gliding**, into a wall or into the ground. It is always active and has no switch.
It works with an elytra and with a flying chestplate.

Other falls do their normal damage. For those there is <Color color="#B98CFF">Soft Landing</Color> on [boots](armor.md).

## <Color color="#FFAA00">Advanced Crash Guard Card</Color> (helmets)

![Advanced Crash Guard](icons/advanced_crash_guard.png) Its icon in the tooltip.

<ItemImage id="toolleveling:advanced_crash_guard_card" scale="2" />

The stronger version: **60% less damage when you crash while gliding**. It replaces a normal <Color color="#FFAA00">Crash Guard Card</Color> on the item, but doesn't need one.

This card can't be crafted. Look for it in the chests of an **End City**: each chest has a 10% chance.

## <Color color="#FFAA00">Step Assist Card</Color> (any boots)

![Step Assist on](icons/step_assist_on.png) ![Step Assist off](icons/step_assist_off.png) Its icon in the tooltip: colored when on, gray when off.

<RecipeFor id="toolleveling:step_assist_card" />

Walk straight up full blocks without jumping, right away and at any boots level. The recipe needs a **rabbit's foot**, a rare drop from rabbits
(Looting helps). Wear the boots and press <KeyBind id="key.toolleveling.toggle_step_assist" /> to switch it on or off, or do it in [Gear Settings](armor.md#gear-settings). The setting is saved on the boots. Broken boots lose it until repaired.

## <Color color="#FFAA00">Sniper Card</Color> (crossbows)

![Sniper on](icons/sniper.png) ![Sniper off](icons/sniper_off.png) Its icon in the tooltip: gray while you use Multishot instead.

<RecipeFor id="toolleveling:sniper_card" />

Arrows from the crossbow fly in a straight line to your crosshair. They don't drop and have no random spread, zoomed in or not.

With the crossbow in your main hand, the mouse buttons work like in a shooter:

* **Right-click** loads it, as always.
* When it is loaded, **hold right-click** to zoom in like a spyglass. After loading, let go first and then hold it again.
* **Scroll** while zoomed in to zoom in or out, from 1.5x to 10x. The zoom you last used is remembered, and the wheel doesn't change your hotbar slot while you hold right-click.
* **Left-click** shoots, zoomed in or not. A loaded crossbow can't hit or mine.
* After a shot you **stay zoomed in** for as long as you hold right-click, so you can see the arrow land. Let go, then right-click again to load.

Doors, chests and other things you can use still open with right-click. In your offhand the crossbow keeps the normal buttons: right-click shoots.

More to know:

* Arrows still slow down on the way, so a far shot does less damage. After about 200 blocks, or in water, they start to fall.
* **Multishot:** <Color color="#FFAA00">Sniper</Color> and Multishot don't work together. On a crossbow with both, press <KeyBind id="key.toolleveling.tool_settings" /> to choose one in Tool Settings.
  It starts with <Color color="#FFAA00">Sniper</Color>, which shoots one arrow. With Multishot the crossbow shoots three normal arrows, with the normal buttons and no zoom.
* **Fireworks** fly as they always do, but you can zoom in to aim them.

The recipe needs a **spyglass**, a **nether star** and 4 **echo shards**.
You can also find the finished card in the chests of an **Ancient City**: each chest has a 5% chance.

## <Color color="#FFAA00">Soulbound Card</Color> (any gear and Curios items)

![Soulbound](icons/soulbound.png) Its icon in the tooltip.

<RecipeFor id="toolleveling:soulbound_card" />

The item stays with you when you die, in the slot it was in. It fits every tool, weapon, shield and armor piece, the [Quiver](quiver.md), the Utility Toolkit, and
anything that goes in a Curios slot, such as a backpack. The card is not used up when you die. Curse of Vanishing still destroys the item.

The recipe needs a **nether star** and 4 **echo shards**. The Warden always drops 1 to 5 echo shards, so you can farm them.
You can also find the finished card in the chests of an **Ancient City**, deep in the Deep Dark: each chest has a 5% chance.
