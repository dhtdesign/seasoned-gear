---
navigation:
  title: Armor
  icon: minecraft:diamond_chestplate
  parent: combat.md
  position: 40
item_ids:
  - minecraft:leather_helmet
  - minecraft:copper_helmet
  - minecraft:iron_helmet
  - minecraft:diamond_helmet
  - minecraft:netherite_helmet
  - minecraft:leather_chestplate
  - minecraft:copper_chestplate
  - minecraft:iron_chestplate
  - minecraft:diamond_chestplate
  - minecraft:netherite_chestplate
  - minecraft:leather_leggings
  - minecraft:copper_leggings
  - minecraft:iron_leggings
  - minecraft:diamond_leggings
  - minecraft:netherite_leggings
  - minecraft:leather_boots
  - minecraft:copper_boots
  - minecraft:iron_boots
  - minecraft:diamond_boots
  - minecraft:netherite_boots
---

# Armor

<Row>
  <ItemImage id="minecraft:diamond_helmet" />
  <ItemImage id="minecraft:diamond_chestplate" />
  <ItemImage id="minecraft:diamond_leggings" />
  <ItemImage id="minecraft:diamond_boots" />
</Row>

Helmets, chestplates, leggings and boots level up separately. Each piece you wear earns its own XP.

## Earning XP

* **Taking damage:** each piece you wear gets 20% of the damage as XP. A hit of 10 damage gives every piece 2 XP.
  The damage your armor stops counts too, so strong armor doesn't level slower. Damage blocked with a shield doesn't count.
* **Killing mobs**, with any weapon: each piece you wear gets 10% of the mob's max health as XP. A zombie gives every piece 2 XP.
* **XP orbs:** your armor absorbs 10% of the mob's XP orbs (you get the rest), and every piece you wear gets that amount.

## Repairs on level up

Every level a piece gains repairs **10% of its durability**. Levels from a [Mastery Tome](mastery_tome.md) count too, so a tome that gives 5 levels repairs 50%.

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Levels 10, 20, 30 ...: +5% of the piece's own armor and +2% of its armor toughness.

![Armor](icons/armor.png) Armor and ![Toughness](icons/toughness.png) toughness in the tooltip include these bonuses.

Each piece also has special perks of its own, below. Their icons show in the tooltip once the piece has unlocked them. Hold **Ctrl** over the piece to read what they do.
They stop working while the piece is broken.

## Gear Settings

<Row gap="0">

![Gear Settings for boots, with the armor tabs on the left](images/armor_settings.png)

<Column gap="0">

Wear your armor and press <KeyBind id="key.toolleveling.tool_settings" /> with an **empty hand** to open **Gear Settings**.

* **Tabs on the left:** your helmet, chestplate, leggings, boots, and the [shield](shield.md) in your offhand. Click one to see its perks and cards.
* A **faded** tab can't be opened: that slot is empty, or the piece has no perks. Point at it to see which.
  Armor without perks can be opened once it has an upgrade card that can be switched.
* You need at least one piece that can be opened, or the key does nothing.
* **Point** at a perk or card to read what it does. **Click** it to switch it on or off.
* **Green** is on, **red** is off, **blue** is always on. **Gray** with a padlock is still locked.
* **Frost Walker** shows only on boots with that enchantment. [Magma Walker](card_magma_walker.md) needs it too.

You can also hold one piece in your hand and press <KeyBind id="key.toolleveling.tool_settings" />. Then you see only that piece, without tabs.
Settings are saved on the piece itself.

</Column>

</Row>

## Helmet perks

| Level | Perk |
|---|---|
| 5 | <Color color="#B98CFF">Quick Learner</Color> |
| 15 | <Color color="#B98CFF">Longer Breath</Color> |
| 30 | <Color color="#B98CFF">Night Vision</Color> |
| 40 | <Color color="#B98CFF">Danger Sense</Color> |
| 50 | <Color color="#B98CFF">Clear Sight</Color> |

You can switch <Color color="#B98CFF">Night Vision</Color> and <Color color="#B98CFF">Danger Sense</Color> on or off in [Gear Settings](armor.md#gear-settings). The others are always active.

### <Color color="#B98CFF">Quick Learner</Color>

![Quick Learner](icons/quick_learner.png) Experience orbs give you **10% more experience**. The extra part goes to you, not to Mending.

### <Color color="#B98CFF">Longer Breath</Color>

![Longer Breath](icons/helmet_breath.png) Your breath lasts **twice as long underwater**: 30 seconds instead of 15.

### <Color color="#B98CFF">Night Vision</Color>

![Night Vision](icons/night_vision_on.png) Wear the helmet and press <KeyBind id="key.toolleveling.toggle_night_vision" /> to **see in the dark**, and press it again to switch it off. You can also switch it in Gear Settings. The setting is saved on the helmet.

Dark places look as if a **torch** is burning 7 blocks away, so it is dimmer than a Night Vision potion. It never flickers, and it doesn't use up or remove a Night Vision potion.

### <Color color="#B98CFF">Danger Sense</Color>

![Danger Sense](icons/danger_sense_on.png) While you **sneak**, hostile mobs within 12 blocks get a **red outline**, even through walls. Only you see it.

### <Color color="#B98CFF">Clear Sight</Color>

![Clear Sight](icons/clear_sight.png) You are **immune to Blindness and Darkness**.

## Chestplate perks

| Level | Perk |
|---|---|
| 5 | <Color color="#B98CFF">Environmental Protection</Color>: cactus, sweet berry bushes, freezing |
| 15 | <Color color="#B98CFF">Environmental Protection</Color>: also magma blocks, fire and lava |
| 20 | <Color color="#B98CFF">Purity</Color> |
| 30 | <Color color="#B98CFF">Guardian</Color> |
| 40 | <Color color="#B98CFF">Shockwave</Color> |
| 50 | <Color color="#B98CFF">Last Stand</Color> |

You can switch <Color color="#B98CFF">Shockwave</Color> and flight on or off in [Gear Settings](armor.md#gear-settings). The others are always active.

### <Color color="#B98CFF">Environmental Protection</Color>

![Environmental Protection](icons/environmental_protection_on.png) From level 5, cactus, sweet berry bushes and freezing do **50% less damage**.

From level 15, those three and magma blocks do **no** damage. Fire and lava do 50% less damage, and you burn half as long.

### <Color color="#B98CFF">Purity</Color>

![Purity](icons/purity_on.png) **Poison and Wither last half as long.** Effects of 2 seconds or less stay as they are.

### <Color color="#B98CFF">Guardian</Color>

<Row gap="0">

![The Guardian shield](images/guardian_shield.png)

<Column gap="0">

![Guardian](icons/guardian_on.png) A barrier takes the **first 3 hearts of damage**. It is full again after 15 seconds without damage.

The shield above your XP level shows how much is left: gold rim = full, silver rim = more than 1 heart left, dim = 1 heart or less, dark = empty and recharging.
Taking the chestplate off removes the barrier, and the 15 seconds start over when you put it back on. The void ignores it.

</Column>

</Row>

### <Color color="#B98CFF">Shockwave</Color>

![Shockwave](icons/shockwave_on.png) When an attack breaks the <Color color="#B98CFF">Guardian</Color> barrier, hostile mobs within 4 blocks are **knocked back**, and so are other mobs that are attacking you. It does no damage, and never pushes tamed animals. Damage without an attacker, such as falling or fire, doesn't start it.

### <Color color="#B98CFF">Last Stand</Color>

![Last Stand](icons/last_stand_on.png) When a hit leaves you under 25% health, you take **40% less damage for 10 seconds**. It can start again after 120 seconds.

Changing chestplates or leaving the world doesn't shorten the wait. The void ignores it.

## Leggings perks

| Level | Perk |
|---|---|
| 5 | <Color color="#B98CFF">Quick Climb</Color> |
| 15 | <Color color="#B98CFF">Light Sprint</Color> |
| 30 | <Color color="#B98CFF">Swift Stride</Color> |
| 40 | <Color color="#B98CFF">Quick Recovery</Color> |
| 50 | <Color color="#B98CFF">Unhindered</Color> |

You can switch <Color color="#B98CFF">Swift Stride</Color> on or off in [Gear Settings](armor.md#gear-settings). The others are always active.

### <Color color="#B98CFF">Quick Climb</Color>

![Quick Climb](icons/quick_climb.png) You climb ladders, vines and similar blocks **50% faster**: 3.5 blocks per second instead of 2.4. Going down stays the same.

### <Color color="#B98CFF">Light Sprint</Color>

![Light Sprint](icons/sprint_hunger.png) Sprinting and sprint-jumping cost **50% less hunger**.

### <Color color="#B98CFF">Swift Stride</Color>

![Swift Stride](icons/leggings_speed.png) You move **10% faster**.

### <Color color="#B98CFF">Quick Recovery</Color>

![Quick Recovery](icons/quick_recovery.png) **Slowness and Weakness last half as long.** Effects of 2 seconds or less stay as they are.

### <Color color="#B98CFF">Unhindered</Color>

![Unhindered](icons/slowdown.png) Cobwebs, soul sand, honey, sweet berry bushes and powder snow **slow you 50% less**.

## Boots perks

| Level | Perk |
|---|---|
| 5 | <Color color="#B98CFF">Soft Landing</Color>: -5% |
| 15 | <Color color="#B98CFF">Soft Landing</Color>: -10%, <Color color="#B98CFF">Lightfoot</Color>: +15% |
| 25 | <Color color="#B98CFF">Soft Landing</Color>: -15%, <Color color="#B98CFF">Steady Footing</Color>: -10% |
| 30 | <Color color="#B98CFF">Lightfoot</Color>: +30% |
| 35 | <Color color="#B98CFF">Soft Landing</Color>: -20%, <Color color="#B98CFF">Steady Footing</Color>: -20%, <Color color="#B98CFF">Air Step</Color> |
| 45 | <Color color="#B98CFF">Soft Landing</Color>: -25%, <Color color="#B98CFF">Lightfoot</Color>: +45%, <Color color="#B98CFF">Steady Footing</Color>: -30% |
| 50 | <Color color="#B98CFF">Windrunner</Color> |

You can switch <Color color="#B98CFF">Lightfoot</Color>, <Color color="#B98CFF">Air Step</Color> and <Color color="#B98CFF">Windrunner</Color> on or off in [Gear Settings](armor.md#gear-settings). The others are always active.

### <Color color="#B98CFF">Soft Landing</Color>

![Soft Landing](icons/soft_landing_on.png) You take **less fall damage**.

### <Color color="#B98CFF">Lightfoot</Color>

![Lightfoot](icons/lightfoot_on.png) You **jump higher**. From level 30 you can jump over fences and walls.

### <Color color="#B98CFF">Steady Footing</Color>

![Steady Footing](icons/steady_footing_on.png) Hits **push you back less**. It is also part of the ![Knockback resistance](icons/knockback.png) number in the tooltip.

### <Color color="#B98CFF">Air Step</Color>

![Air Step](icons/air_step_on.png) Press <KeyBind id="key.jump" /> in the air to **jump a second time**. It costs 1 durability, and you can do it again after landing.

Your fall is counted from the second jump, so a well-timed one saves you from a long fall.

* **With an elytra:** the first press in the air is <Color color="#B98CFF">Air Step</Color>, the next one opens the elytra. With <Color color="#B98CFF">Air Step</Color> switched off, the first press opens it.
* **With creative flight:** tapping jump twice quickly still starts and stops flying.

### <Color color="#B98CFF">Windrunner</Color>

![Windrunner](icons/windrunner_on.png) Press <KeyBind id="key.toolleveling.windrunner" /> in the air to **dash 4 blocks** in the direction you are moving. It costs 2 durability and works every 5 seconds.

**While gliding** with an elytra or the [Elytra Flight card](card_elytra_flight.md), the same key speeds you up in the direction you look, like a short firework rocket. It lasts 0.75 seconds.
Used every 5 seconds, it keeps you at the same height when you look slightly up, and you climb when you look up further. So you don't need rockets to keep flying.

## With enchantments

Perks and enchantments work together. For a **full netherite set** when a mob hits you for 20 damage (10 hearts):

| Armor set | Damage you take | Chestplate lasts like |
|---|---|---|
| Level 0 | 7.2 | 590 |
| Level 50 | 4 | 1,330 |
| Level 0, Protection IV, Unbreaking III | 2.6 | 850 |
| Level 50, Protection IV, Unbreaking III | 1.4 | 1,900 |

* **Protection IV** on all four pieces takes off 64% of the damage that is left after armor.
* **Fire, Blast and Projectile Protection** are twice as strong as Protection, but only against their own kind of damage.
* **Unbreaking III** helps armor less than tools: it lasts about 1.4 times as long.
* Armor can take off at most **80%** of a hit. A full netherite set reaches that for a hit of 20 damage at level 40. Higher levels only help against even stronger hits.

### Helmet and breath

Respiration and the level 15 perk add up. How long your breath lasts, on average:

| Helmet | Breath |
|---|---|
| Below level 15 | 15 seconds |
| Level 15 | 30 seconds |
| Below level 15, Respiration III | 60 seconds |
| Level 15, Respiration III | 75 seconds |

An [Ocean Card](card_ocean.md) doubles all of these.

### Chestplate and fire

**Fire Protection** and the level 15 perk multiply. Fire Protection IV on one piece makes you burn 60% shorter, and the perk halves what is left, so you burn 80% shorter.

### Leggings and speed

In blocks per second:

| Leggings | Walking | Sprinting | Sneaking |
|---|---|---|---|
| Below level 30 | 4.3 | 5.6 | 1.3 |
| Level 30 | 4.7 | 6.2 | 1.4 |
| Below level 30, Swift Sneak III | 4.3 | 5.6 | 3.2 |
| Level 30, Swift Sneak III | 4.7 | 6.2 | 3.6 |

**Soul Speed** boots already take away the whole soul sand slowdown, so the level 50 perk adds nothing there. The +10% speed does count on top of them.

### Boots and falling

Armor points don't help against falls, but Feather Falling does. For a fall of 23 blocks (20 damage) with only netherite boots on:

| Boots | Damage you take | Hearts left | Boots last like |
|---|---|---|---|
| Level 0 | 20 | none, you die | 480 |
| Level 50 | 15 | 2.5 of 10 | 1,080 |
| Level 0, Feather Falling IV, Unbreaking III | 10.4 | 4.8 of 10 | 690 |
| Level 50, Feather Falling IV, Unbreaking III | 7.8 | 6.1 of 10 | 1,550 |

**Feather Falling IV** takes off 48% of the fall damage that <Color color="#B98CFF">Soft Landing</Color> leaves over.

### Boots and jumping

How high you jump, in blocks. **Jump Boost** potions add to <Color color="#B98CFF">Lightfoot</Color>:

| Boots | Jump | With Jump Boost II |
|---|---|---|
| Below level 15 | 1.25 | 2.5 |
| Level 15 | 1.4 | 2.8 |
| Level 30 | 1.6 | 3.0 |
| Level 45 | 1.8 | 3.3 |

### Boots and knockback

<Color color="#B98CFF">Steady Footing</Color> adds up with the 10% knockback resistance of each netherite piece: a full netherite set has 40%, and 70% with level 45 boots.

## Upgrading

Hold the piece in your main hand, put the material in your offhand and sneak + right-click, the same as tools.
Armor starts at **leather**: at level 5 it upgrades to copper with 3 copper ingots. Dyed leather loses its color.

## Broken armor

At 2 uses left a piece stops losing durability and gives **no protection** until you repair it. Its enchantments stop working too, except Mending and curses.

## Upgrade cards

You can add these cards to armor:

* ![Elytra Flight](icons/flight.png) **[Elytra Flight](card_elytra_flight.md)**, then **[Creative Flight](card_creative_flight.md)** (same icon): diamond and netherite chestplates
* ![Crash Guard](icons/crash_guard.png) **[Crash Guard](card_crash_guard.md)** or ![Advanced Crash Guard](icons/advanced_crash_guard.png) **[Advanced Crash Guard](card_advanced_crash_guard.md)**: any helmet
* ![Ocean Card](icons/ocean.png) **[Ocean Card](card_ocean.md)** and ![Diver's Lens](icons/divers_lens_on.png) **[Diver's Lens](card_divers_lens.md)**: any helmet
* ![Step Assist](icons/step_assist_on.png) **[Step Assist](card_step_assist.md)**: any boots
* ![Magma Walker](icons/magma_walker_on.png) **[Magma Walker](card_magma_walker.md)**: any boots with Frost Walker
* ![Soulbound](icons/soulbound.png) **[Soulbound](card_soulbound.md)**: any armor piece

See [Upgrade Cards](upgrades.md).

### Walker enchantments

Boots with Frost Walker have a switch in Gear Settings to control ice formation. The [Magma Walker Card](card_magma_walker.md) adds an independent switch for temporary lava crust. Both work with the Frost Walker enchantment level.
