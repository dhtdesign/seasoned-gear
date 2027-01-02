---
navigation:
  title: Sword
  icon: minecraft:diamond_sword
  parent: combat.md
  position: 30
item_ids:
  - minecraft:stone_sword
  - minecraft:copper_sword
  - minecraft:iron_sword
  - minecraft:diamond_sword
  - minecraft:netherite_sword
---

# Sword

<ItemImage id="minecraft:netherite_sword" scale="2" />

## Earning XP

Swords only earn XP when they **kill a mob** with a melee hit, not on every swing:

* 10% of the mob's max health (a zombie gives 2 XP).
* 5% of the XP orbs the mob drops. The sword absorbs them, and you get the other 95%.

Small amounts are rounded by chance. Killing players gives nothing.
Swords need 50% more XP per level than pickaxes and axes.

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Levels 10, 20, 30 ...: **+20% damage and +20% swing speed**, worked out from the sword's own values.
  A sword that does 5 damage does 6 after the first milestone.

![Damage](icons/damage.png) Damage and ![Attack speed](icons/speed.png) attack speed in the tooltip include this bonus.

## Special perks

| Level | Perk |
|---|---|
| 10 | <Color color="#B98CFF">Wide Sweep</Color>: +0.5 blocks |
| 20 | <Color color="#B98CFF">Wide Sweep</Color>: +1 block, <Color color="#B98CFF">Executioner</Color>: +15% |
| 30 | <Color color="#B98CFF">Wide Sweep</Color>: +1.5 blocks, <Color color="#B98CFF">Executioner</Color>: +20%, <Color color="#B98CFF">Battle Frenzy</Color> |
| 40 | <Color color="#B98CFF">Wide Sweep</Color>: +2 blocks, <Color color="#B98CFF">Executioner</Color>: +25%, <Color color="#B98CFF">Finishing Blow</Color> |
| 50 | <Color color="#B98CFF">Wide Sweep</Color>: +2.5 blocks, <Color color="#B98CFF">Executioner</Color>: +30% |
| Any, on netherite | <Color color="#B98CFF">Lifesteal</Color> |

You can switch each one on or off with <KeyBind id="key.toolleveling.tool_settings" />.

### <Color color="#B98CFF">Wide Sweep</Color>

![Wide Sweep](icons/wide_sweep_on.png) A normal sweep attack hits mobs up to 1 block around your target and 3 blocks from you. <Color color="#B98CFF">Wide Sweep</Color> makes **both distances longer**. The damage stays the same, and Sweeping Edge works as usual.

Mobs behind a wall are safe from the extra area.

### <Color color="#B98CFF">Executioner</Color>

![Executioner](icons/executioner_on.png) Your hits deal **extra damage to enemies below 20% of their max health**. Sweeps count too.

### <Color color="#B98CFF">Battle Frenzy</Color>

![Battle Frenzy](icons/battle_frenzy_on.png) Every hostile mob you kill with the sword gives you **+5% attack speed for 8 seconds**, up to +25% after 5 kills. Each kill starts the 8 seconds again.

Putting the sword away ends it. Animals don't count.

### <Color color="#B98CFF">Finishing Blow</Color>

![Finishing Blow](icons/finishing_blow_on.png) Killing a hostile mob with a **fully charged attack** recharges the sword at once, so your next hit has full power right away.

### <Color color="#B98CFF">Lifesteal</Color>

![Lifesteal](icons/lifesteal_on.png) **Netherite** swords heal you for 20% of the damage each melee hit deals to the mob you aim at. Only health the mob really loses counts, so a hard hit on a weak mob heals less. Other mobs in a sweep don't heal you.

## With enchantments

Perks and enchantments work together. For a netherite sword, with fully charged hits on a mob without armor:

| Sword | Damage per hit | Swings per second | <Color color="#B98CFF">Lifesteal</Color> per hit | Hits until broken |
|---|---|---|---|---|
| Level 0 | 8 | 1.6 | 0.8 hearts | 2,030 |
| Level 50 | 16 | 3.2 | 1.6 hearts | 4,570 |
| Level 0, Sharpness V, Unbreaking III | 11 | 1.6 | 1.1 hearts | 8,120 |
| Level 50, Sharpness V, Unbreaking III | 19 | 3.2 | 1.9 hearts | 18,280 |

* **Sharpness V** adds 3 damage after the damage perk, so the perk doesn't multiply it. <Color color="#B98CFF">Lifesteal</Color> heals from the total.
* **Smite V** adds 12.5 damage against undead mobs instead: 20.5 at level 0 and 28.5 at level 50.
* **Sweeping Edge III** hits the mobs around your target for 7 damage at level 0 and 13 at level 50.
* **Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks.

## Upgrade cards

You can add these cards to any sword:

* ![Void Filter](icons/void_filter_on.png) **[Void Filter](card_void_filter.md)**
* ![Magnet](icons/magnet_on.png) **[Magnet](card_magnet.md)**
* ![Soulbound](icons/soulbound.png) **[Soulbound](card_soulbound.md)**

See [Upgrade Cards](upgrades.md).
