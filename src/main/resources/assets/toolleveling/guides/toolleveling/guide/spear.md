---
navigation:
  title: Spear
  icon: minecraft:diamond_spear
  parent: combat.md
  position: 35
item_ids:
  - minecraft:stone_spear
  - minecraft:copper_spear
  - minecraft:iron_spear
  - minecraft:diamond_spear
  - minecraft:netherite_spear
---

# Spear

<ItemImage id="minecraft:netherite_spear" scale="2" />

Spears level up like [swords](sword.md), with the same tiers, XP and upgrades, and have four special perks of their own.

## Earning XP

Spears earn XP when they **kill a mob**, with a stab or a charge:

* 10% of the mob's max health (a zombie gives 2 XP).
* 5% of the XP orbs the mob drops. The spear absorbs them, and you get the other 95%.

Small amounts are rounded by chance. Killing players gives nothing.
Spears need 50% more XP per level than pickaxes and axes, the same as swords.

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Levels 10, 20, 30 ...: **+20% damage and +20% swing speed**. The damage counts for stabs and for charges.

![Damage](icons/damage.png) Damage and ![Attack speed](icons/speed.png) attack speed in the tooltip are for stabs, with this bonus included. A charge depends on how fast you move.

## Special perks

| Level | Perk |
|---|---|
| 15 | <Color color="#B98CFF">Extended Reach</Color>: +0.5 blocks |
| 25 | <Color color="#B98CFF">Impale</Color>: 2 enemies |
| 30 | <Color color="#B98CFF">Extended Reach</Color>: +1 block |
| 35 | <Color color="#B98CFF">Armor Piercer</Color>: 10% |
| 40 | <Color color="#B98CFF">Impale</Color>: 3 enemies, <Color color="#B98CFF">Armor Piercer</Color>: 15% |
| 45 | <Color color="#B98CFF">Extended Reach</Color>: +1.5 blocks |
| 50 | <Color color="#B98CFF">Impale</Color>: 4 enemies, <Color color="#B98CFF">Armor Piercer</Color>: 25%, <Color color="#B98CFF">Relentless Charge</Color> |

You can switch each one on or off with <KeyBind id="key.toolleveling.tool_settings" />.

### <Color color="#B98CFF">Extended Reach</Color>

![Extended Reach](icons/extended_reach_on.png) Stabs and charges reach further. A normal spear reaches 4.5 blocks, a level 45 spear 6 blocks.

### <Color color="#B98CFF">Impale</Color>

![Impale](icons/impale_on.png) Every spear stab hits all enemies in a line **within its reach** for full damage. With <Color color="#B98CFF">Impale</Color>, a stab that hits something drives on **up to 3 blocks past that reach**, into enemies standing behind:

| Enemy in the row | Damage beyond normal reach |
|---|---|
| 2nd | 75% |
| 3rd (level 40) | 50% |
| 4th (level 50) | 25% |

* Enemies within normal reach count as part of the row, but always take full damage.
* Walls stop it, and it skips your own pets.
* Every enemy it hits costs 1 durability, and kills give normal XP.

### <Color color="#B98CFF">Armor Piercer</Color>

![Armor Piercer](icons/armor_piercer_on.png) Stabs and charges ignore part of the enemy's armor protection. If armor would block 10 damage, it blocks 7.5 at level 50.

### <Color color="#B98CFF">Relentless Charge</Color>

![Relentless Charge](icons/relentless_charge_on.png) A charge gets weaker the longer you hold it, until it no longer hurts. With this perk, every kill during a charge **restarts it at full power**, and the hit doesn't stop your sprint. Works on foot and on a mount.

## With enchantments

Perks and enchantments work together. For stabs with a netherite spear on a mob without armor:

| Spear | Damage per stab | Stabs per second | Hits until broken |
|---|---|---|---|
| Level 0 | 5 | 0.9 | 2,030 |
| Level 50 | 10 | 1.7 | 4,570 |
| Level 0, Sharpness V, Unbreaking III | 8 | 0.9 | 8,120 |
| Level 50, Sharpness V, Unbreaking III | 13 | 1.7 | 18,280 |

* **Sharpness V** adds 3 damage to a stab after the damage perk. On a charge, the perk multiplies the Sharpness damage too.
* One stab or charge can hit several mobs, and every mob it hits costs 1 durability.
* **Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks.

## Broken spears

At 2 uses left the spear is broken: it can't stab or charge until you repair it.

## Upgrade cards

You can add this card to any spear:

* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**

See [Upgrade Cards](upgrades.md).
