---
navigation:
  title: Training Dummy
  icon: toolleveling:training_dummy
  parent: combat.md
  position: 70
item_ids:
  - toolleveling:training_dummy
---

# Training Dummy

<ItemImage id="toolleveling:training_dummy" scale="2" />

A target that shows how much damage you do. It uses Minecraft's real damage rules, never dies, and gives no XP or loot.

<RecipeFor id="toolleveling:training_dummy" />

Every [Gearsmith](gearsmith.md) also sells one for 4 emeralds, right from the start.

## Using it

* **Place it** on the ground like an armor stand. It faces you.
* **Hit it** with anything: swords, spears, tridents, bows, crossbows, or your fist.
* **Right-click** it to open its window. The picture in the corner shows what the dummy looks like. With a bow, spear, trident, potion or food in your hand, right-click uses that item instead.
* **Sneak + right-click** with an empty hand to pick it up. It [keeps its settings](training_dummy.md#picking-it-up).

It wobbles when you hit it, but stays in its place.

### Picking it up

<Row gap="0">

![The tooltip of a dummy that looks like a Wither](images/training_dummy_tooltip.png)

<Column gap="0">

A dummy you pick up remembers everything you set. Hover over it in your inventory to see what is saved:

* The **mob** or [player](training_dummy.md#players) it looks like
* Its **armor**, if you gave it some
* Its **health**, or that it is a [decoration](training_dummy.md#decoration) and how big
* The [pose](training_dummy.md#poses) of a player in Decoration mode
* A small **picture** that turns around

Place it again and it is the same as before. A new dummy shows none of this.

</Column>

</Row>

## The numbers

Every hit shows its damage beside the dummy, after its armor. Your hits are on the left, and what perks did is on the right:

| Color | What it is |
|---|---|
| White | A normal hit |
| Gold | A critical hit |
| Blue | What an energy shield on [custom armor](training_dummy.md#custom-armor) took of your hit |
| Purple | The part of the hit that a special perk added, or a hit that a perk made by itself, such as <Color color="#B98CFF">Ricochet</Color> |

The label above the dummy is your **DPS** (damage per second) of the last 5 seconds. After a session you see the average for a while.
Only you see your own numbers.

When dummies stand close together, their texts get smaller and the damage numbers appear in front of each dummy, so they don't cover each other.

## Statistics

<Row gap="0">

![The General tab of the statistics](images/training_dummy_statistics.png)

<Column gap="0">

A session starts with your first hit. After 5 seconds without a hit it is over, and the next hit starts a new one. Until then you can read everything in peace.

* **Now** is this session, **Before** is the one before it. Try two weapons after each other to compare them.
* The **pictures** above Now and Before are the weapons you hit it with last. Hover over one to see its level and enchantments. A fist has no picture.
* The **arrows** show what changed. Green is better, red is worse.
* **Reset Statistics** forgets both.

* Each player has their own statistics.
* **Fire, poison, Wither and bleeding** count as damage, but not as hits. What is left of them after your last hit still counts in Total Damage, up to 10 seconds after it. **Average DPS** leaves that part out.
* **The blast** of a special bolt that hits the dummy belongs to the same hit. It is damage, but not a second hit, and never a critical one.
* **Lightning** that you call, such as with Channeling, counts as your hit. Right after a trident hit it mostly adds nothing, like on a real mob: for half a second, weaker damage is ignored.
* **Perk Damage** is what your special perks added in total.
* **Time to Kill, Hits to Kill** and **Kills** need Simulated Health.

</Column>

</Row>

### Training Dummy reports

Click a tab above the numbers to choose a report. Most pictures compare a bow (**Now**) with a Sniper crossbow (**Before**).

**General** compares this session with the previous one. Scroll to reach the last rows.

<Row gap="0">

![The Damage tab](images/training_dummy_damage.png)

<Column gap="0">

**Damage** shows incoming damage, reductions, shield and health damage, critical status and perk share. Other change is the remaining difference after measured reductions. Perk share is already part of the total. So are Oil share and Bolt share, which you only see when a weapon oil or special bolt made the hit stronger. The game can combine weapon, level, enchantment and critical bonuses before the dummy receives a hit.

</Column>

</Row>

<Row gap="0">

![The Ranged tab](images/training_dummy_ranged.png)

<Column gap="0">

**Ranged** tracks distance from the launch point to the dummy, flight time and speed in blocks per second. Speed loss alone cannot tell you how much damage a projectile lost. Sniper bolts retain their launch-speed damage. Missing launch data appears as a dash.

</Column>

</Row>

<Row gap="0">

![The Effects tab](images/training_dummy_effects.png)

<Column gap="0">

**Effects** shows only what happened in this session or the one before it:

* **Damage from effects:** bleeding, fire, poison, Wither and the like, with their total. Poison shares a damage type with magic. Explosions are on the Ranged tab.
* **Oils:** how often each oil worked and how often it was tried. Hover over an oil for the percentage, and for how often the target was immune.
* **Bonus damage:** what Brittleness Oil, Hollow-Point Bolts and Armor-Piercing Bolts added to your hits.

This picture compares a sword with Hemorrhage Oil (**Now**) with an axe with Brittleness Oil (**Before**).

</Column>

</Row>

<Row gap="0">

![The History tab](images/training_dummy_history.png)

<Column gap="0">

**History** keeps the latest 20 hits across combat sessions per player and dummy. A line separates sessions. Scroll with the mouse wheel or drag the steel scrollbar. Click a hit to inspect its damage. Earlier sessions show a single saved hit. Click Damage to return to the newest hit. Reset Statistics clears both sessions and history. History is kept in memory while the dummy is loaded.

</Column>

</Row>

In **Settings > Simulation**, choose whether to simulate combat perks, weapon oils, special bolt effects, fire damage and harmful status effects. Oil tests require both oils and status effects to be enabled. Oil charges and equipment durability are preserved by default. Survival ammunition is still consumed. A passive dummy can show activations of offensive debuffs even when it never attacks back.

## Target

<Row gap="0">

![The Target tab](images/training_dummy_target.png)

<Column gap="0">

Choose what you want to test against. A change counts from the next hit.

* **Iron, Diamond, Netherite and Seasoned** make it a real zombie that wears the whole set: undead, with 20 health. If you chose a [player](training_dummy.md#players), the player wears it.
* **Standard** is the normal dummy. Move a slider for your own target.
* **Custom...** puts copies of [your own armor](training_dummy.md#custom-armor) on it, also from other mods.
* **Choose mob...** makes the dummy like any [hostile mob or animal](training_dummy.md#mobs), or like a [player](training_dummy.md#players).
* **Protection** is all four armor pieces together: 16 is Protection IV on each.
* **Resistance** is the potion effect, 20% less damage for each level.
* **Mob Type** is for Smite (undead), Bane of Arthropods (arthropod) and Impaling (aquatic).

</Column>

</Row>

| Button | Armor | Toughness |
|---|---|---|
| Standard | 0 | 0 |
| Iron | 17 | 0 |
| Diamond | 22 | 8 |
| Netherite | 22 | 12 |
| Seasoned (level 50 netherite) | 27 | 13.2 |

A zombie has 2 armor of its own, which is included here. A player doesn't: 15, 20, 20 and 25.

**Unlimited Health** never goes down, which is best for testing DPS.
**Simulated Health** (10 to 1000) goes down like on a real mob. At zero the dummy falls over and stands up again after 3 seconds. It is also back to full health when a new session starts, which is your first hit after a short break (5 seconds by default). If another player is still fighting it, it keeps its health.

**<Color color="#55FF55">Tip:</Color>** <Color color="#B98CFF">Executioner</Color><Color color="#55FF55">, </Color><Color color="#B98CFF">Battle Frenzy</Color><Color color="#55FF55">, </Color><Color color="#B98CFF">Finishing Blow</Color><Color color="#55FF55">, </Color><Color color="#B98CFF">Quick Nock</Color><Color color="#55FF55"> and </Color><Color color="#B98CFF">Relentless Charge</Color><Color color="#55FF55"> need low health or a kill, so test them with Simulated Health.</Color>

## Custom armor

<Row gap="0">

![The page for custom armor](images/training_dummy_armor.png)

<Column gap="0">

Test against any armor you have, also from other mods. Press **Custom...** on the Target tab.

* **Click armor** in your inventory, or a piece you wear, to put a copy on the dummy. You keep the real one, and nobody can take the copy.
* The copy has everything that is on the piece: its level, enchantments and the data of other mods. If your piece changes later, click it again.
* The columns are armor, toughness and **Protection** levels. Hover over a piece to see all of it.
* The **red cross** takes off one piece, **Clear** takes off all of them.

</Column>

</Row>

**You** wear it: the dummy becomes a player with your skin and 20 health, or stays the [player](training_dummy.md#players) you chose. The **Zombie** button puts the armor on a zombie instead, which has 2 armor of its own and is undead, so Smite and perks against monsters work. **Player** changes it back to you.

Armor, Toughness and Protection are locked on the Target tab, because they come from the pieces. You can still change the rest.

* The copies don't wear, and each session starts with fresh ones.
* An armor button, a mob or **Clear** ends it. Then your own player goes away too, but a player you chose stays.
* **Thorns** on a copy hurts you, like on a real enemy.
* Minecraft rounds armor down when you hit: 25.8 counts as 25.
* **Energy shields:** armor such as that of Draconic Next only has its shield on a player, not on the zombie. The shield takes hits, recharges and breaks like on a real player. What it takes is a blue number and counts in your statistics. It is full again in the next session if it was full when you copied the piece.
* **Other mods:** armor, toughness and enchantments work if the mod uses Minecraft's own armor system. Not every special effect that a mod made for players works. Neither do perks such as <Color color="#B98CFF">Guardian</Color> and <Color color="#B98CFF">Last Stand</Color>.

## Mobs

<Row gap="0">

![The list of mobs](images/training_dummy_mobs.png)

<Column gap="0">

See how much damage you do to a mob without facing it. The list has every hostile mob and every animal in the game, also from other mods. Villagers and golems are not in it.

* **Search** by the name of a mob or of its mod. Enter chooses the first one.
* **Click a mob** and the dummy gets its armor, health and mob type. It also takes its [shape](training_dummy.md#shape).
* **Hover** over a mob to see what is special about it.

If you change the armor, protection, resistance or mob type afterwards, it is a Custom target again. You can change the health.

</Column>

</Row>

### Players

<Row gap="0">

![A player as the target](images/training_dummy_player.png)

<Column gap="0">

Type the name of a player below the list and press **Choose player**. The dummy gets the skin of that player.

* It has 20 health and no armor, and it isn't undead.
* The **armor buttons** and [custom armor](training_dummy.md#custom-armor) dress the player. **Standard** takes the armor off again.
* The Armor, Toughness, Protection and Resistance sliders and buttons keep the player too.
* **Show cape** below the name shows the cape of the player, if they have one. It is off by default.
* To get rid of the player, choose a mob or another mob type.
* Perks that only work on monsters don't work on a player, just like on a real one.

The skin comes from Mojang, so it can take a moment. If there is no such player, or without internet, you see one of Minecraft's default skins.

</Column>

</Row>

Some player dummies **talk** when you hit them.

### Shape

The dummy looks like the mob you chose and is just as big. It doesn't move or attack, but it turns red when you hit it and falls over when you defeat it.

* **Big mobs need space.** With a block or another dummy in the way, the dummy keeps its own look and works as always. It checks this every second, so it changes as soon as there is space.
* **The Ender Dragon** needs 13 x 13 blocks, 7 high, starting 1 block above the ground. Place it with some room behind it for the tail.
* **Dinnerbone and Grumm** stand on their head. A mob does it too when you give the dummy one of these names with a name tag.
* **Name tags** also work like on real mobs: a sheep named `jeb_` has rainbow wool.
* **Flying mobs**, such as the Phantom, Bat and Ender Dragon, float 1 block above the ground.
* **The Ghast** has its real size and needs about 5 x 5 blocks, 9 high. You can hit its tentacles from the ground.
* You can only change the size of a [decoration](training_dummy.md#decoration), so a test is always against the real size.
* Switch it off with **Look like the mob** in the settings.

### Special rules

These mobs have special rules, and the dummy follows them:

| Mob | What is special |
|---|---|
| Wither | Heals 1 health per second. Below half health, arrows and thrown tridents do nothing |
| Ender Dragon | Full damage only on the head and neck. The rest takes about a quarter. No critical hits with melee weapons |
| Ender Dragon | Lightning does nothing |
| Enderman | Arrows and thrown tridents do nothing |
| Wither and Ender Dragon | [Weapon oils](weapon_oils.md) work as on the real bosses: some do nothing, the others are weaker and shorter |
| Breeze | Sends arrows and thrown tridents back |
| Witch | Magic, such as Harming, does only 15% |

For the Ender Dragon it matters where you hit it: its head, neck, body, wings and tail are where they are on the real one. If the dummy keeps its own look, its **head** counts as the dragon's head.
If a mob can't burn, be poisoned or be pushed, the dummy can't either.

* A slime, magma cube or sulfur cube is the biggest one that spawns. A shulker has its shell open.
* **Animals** are not hostile, so <Color color="#B98CFF">Battle Frenzy</Color>, <Color color="#B98CFF">Finishing Blow</Color>, <Color color="#B98CFF">Quick Nock</Color>, <Color color="#B98CFF">Hunter's Mark</Color> and <Color color="#B98CFF">Ricochet</Color> don't work on them, just like on real animals.
* Horses, donkeys, mules and llamas have 30 health here. Real ones have 15 to 30.
* The numbers are for a mob without gear. Harder worlds can give a mob armor or more health.
* **Mobs from other mods** have their own armor, health and mob type here, but not the special rules their mod made for them.
* The Giant and the Creaking are not in the list.

## Settings

<Row gap="0">

![The Settings tab](images/training_dummy_settings.png)

<Column gap="0">

The settings have two pages: **General**, and [Simulation](training_dummy.md#simulation) for what works on the dummy.

**For you** changes only your own screen: which numbers you see, and the DPS label.

**This dummy** changes the dummy for everyone:

* **Decoration:** it is only for [looking at](training_dummy.md#decoration).
* **Look like the mob:** it takes the shape of the mob or player you chose, or of a zombie in armor.
* **Enable Knockback:** hits push it. It goes back 5 seconds after the last one.
* **Full redstone signal at:** how much damage gives the strongest [redstone signal](training_dummy.md#redstone).
* **Changed by:** only the player who placed it, or everyone. The same goes for picking it up. Hover over it to see the owner.

</Column>

</Row>

### Simulation

<Row gap="0">

![The Simulation page of the settings](images/training_dummy_simulation.png)

<Column gap="0">

These switches change the dummy for everyone too:

* **Simulate Combat Perks:** special perks and [random critical hits](combat.md) work on it.
* **Simulate Weapon Oils:** oils can work on it. This needs **Simulate Status Effects** too.
* **Simulate Bolt Effects:** special bolts do their extra damage and effects.
* **Simulate Fire Damage:** fire damage counts.
* **Simulate Status Effects:** harmful effects and weapon oils work on it.
* **Consume Equipment Durability:** your weapons wear. Off by default. Arrows are always used up.
* **Consume Oil Charges:** every time an oil works, it costs a charge. Off by default.

</Column>

</Row>

## Redstone

![A comparator hidden under the floor](images/training_dummy_redstone.png)

Every hit gives a redstone signal for 1 second. It goes 2 blocks down into the ground, so you can hide the redstone under the floor.

* **Comparator:** put it next to the block below the dummy, or next to the one below that. The back of the comparator has to touch that block.
* Only comparators notice the signal. Redstone dust and lamps next to these blocks don't.
* The block that the comparator reads must be a normal solid block, not glass or a slab.
* **A harder hit** gives a stronger signal, from 1 to 15. Set the damage for 15 in the settings, from 5 to 200. It is 30 at first, so 10 damage gives 5.
* The damage after armor counts, the same number you see beside the dummy.
* If you hit again within the second, the signal stays on and changes to the strength of the new hit.
* Fire, poison, Wither and bleeding give no signal, and neither does a decoration.
* If the block is a barrel, a composter or something else that a comparator can read, the comparator shows that instead.

## Decoration

<Row gap="0">

![The Settings tab of a decoration](images/training_dummy_decoration.png)

<Column gap="0">

Switch on **Decoration** in the settings to put a mob somewhere just for its looks:

* It can't be hit, arrows fly through it, and it shows no texts.
* The **Size** slider makes it 20% to 200% as big. The middle is 100%, its real size. It works for the normal dummy and the zombies in armor too.
* A bigger size needs more space. Without it, the dummy stays at its normal size.
* Right-click still opens the window, and sneak + right-click still picks it up. The item remembers the size.

Every player sees the mob and the size you chose.
Switch Decoration off to test on it again, at its real size.

</Column>

</Row>

### Poses

<Row gap="0">

![The page with poses](images/training_dummy_poses.png)

<Column gap="0">

A decoration that is a **player** can have a pose:

* Type a player's name in the **Target** tab, switch on **Decoration**, and click **Pose** in the settings.
* There are 29 poses, such as Sitting, Waving and Sleeping. Scroll to see them all. Armor and the size stay as they are.
* **Holding**, **Sword Up**, **Guard**, **Archer** and **Battle** can hold any item. The first time, the dummy gets a copy of the item in your hand.
* Click **Item** to choose another item from your inventory, or none. You keep yours, and nobody can take the copy.
* **Sitting** and **Chair** sit on the block the dummy stands on. Put it on a slab for a seat, or on stairs: then it sits on the lower half.
* You can put a cushion under any pose. Place the dummy first, then the cushion.

</Column>

</Row>

### Your own pose

![The page with the sliders](images/training_dummy_custom_pose.png)

**Custom**, the first pose in the list, opens a page where you make your own. The real dummy stays in view between the two panels.

#### The panels

* Choose a part of the body on the left and move it with the sliders on the right. The dummy moves at once.
* The mouse wheel moves a slider one step at a time. Right-click puts it back.
* **Reset** puts every slider of every part back to 0. The items stay in its hands.
* **Bend** is for elbows and knees. Armor bends too, but armor from other mods with its own 3D shape may stay straight.
* The head and arms follow the **Body**. The legs follow when it turns, and stay down when it leans.
* **Whole Body** moves everything together: up and down, and up to 1 block to the front, back, left and right. The dummy keeps its own place.
* **Start from...** begins with one of the other poses, **Mirror** swaps left and right, and **Paper...** [saves the pose](training_dummy.md#poses-on-paper).
* With both legs forward and the body low enough, it sits on stairs like **Sitting** does.

#### Moving around

* You can walk, jump, sneak and fly around the dummy while the page is open.
* Hold the mouse button between the panels and drag to look around.
* Your hotbar and health are hidden, but you can still get hurt.
* On a small screen, or with a big GUI scale, it is one window with a picture that you drag. You can't walk around then.

#### Items in its hands

<Row gap="0">

![The page to choose an item for its hand](images/training_dummy_hand_item.png)

<Column gap="0">

* Click the slot below **Right hand** or **Left hand** to choose any item from your inventory. The dummy gets a copy, and you keep yours.
* **No item** empties the hand again.
* **Turn** next to a slot has sliders that turn the item in every direction.

</Column>

</Row>

### Poses on paper

<Row gap="0">

![The page to save a pose on paper](images/training_dummy_pose_paper.png)

<Column gap="0">

You can copy a pose to other dummies:

* Click **Paper...** below the poses, type a name and save. This uses 1 paper, and you get one with the pose on it.
* Right-click another dummy with it. It takes the pose and copies of the items in both hands. Its armor, size and skin stay.
* It isn't used up, and you can give it to other players.
* It only works on a player in **Decoration** mode that you are allowed to change.

</Column>

</Row>

<Row gap="0">

![The tooltip of a paper with a pose](images/training_dummy_paper_tooltip.png)

<Column gap="0">

Hover over the paper to see what is saved on it:

* A small picture of **you** in that pose, with the items in the hands. It turns around.
* The names of the **items** in both hands.
* **Based on** shows which ready-made pose it is, if you gave the paper another name.

</Column>

</Row>

## What it doesn't do

* No XP for you or your gear, no loot, and no <Color color="#B98CFF">Lifesteal</Color>.
* Hits don't count for advancements or the Damage Dealt statistic.
* Bonuses you get from defeating it, such as <Color color="#B98CFF">Battle Frenzy</Color>, end as soon as you hit anything else.
