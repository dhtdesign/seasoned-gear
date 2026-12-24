---
navigation:
  title: Bow and Crossbow
  icon: minecraft:bow
  parent: combat.md
  position: 60
item_ids:
  - minecraft:bow
  - minecraft:crossbow
---

# Bow and Crossbow

<Row>
  <ItemImage id="minecraft:bow" scale="2" />
  <ItemImage id="minecraft:crossbow" scale="2" />
</Row>

Bows and crossbows level up too. Like shields they have no tiers: they level from 0 to 50.

## Earning XP

Only when one of your arrows **kills a mob** while you hold the bow or crossbow:

* 10% of the mob's max health (a zombie gives 2 XP).
* 5% of the XP orbs the mob drops. The bow absorbs them, and you get the rest.

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Levels 10, 20, 30 ...: **+20% draw speed**. Bows draw and crossbows load faster.
  Arrows also deal **+15% damage**, each time on top of the last: a 6-damage shot becomes 6.9, then 7.9, 9.1, 10.5 and 12.1 at level 50.

The tooltip shows ![Draw time](icons/draw.png) the draw time (bow 1 s, crossbow 1.25 s, shorter with perks) and ![Arrow damage](icons/arrow.png) the typical arrow damage
at full draw.

## With enchantments

Perks and enchantments work together. Arrow damage is on a mob without armor. A fully drawn bow also adds a random critical bonus on top; the crossbow number is a typical shot.

| Bow | Draw time | Arrow damage | Shots until broken |
|---|---|---|---|
| Level 0 | 1 s | 6 | 380 |
| Level 50 | 0.5 s | 12.1 | 860 |
| Level 0, Power V, Unbreaking III | 1 s | 15 | 1,540 |
| Level 50, Power V, Unbreaking III | 0.5 s | 21.1 | 3,460 |

| Crossbow | Load time | Arrow damage | Shots until broken |
|---|---|---|---|
| Level 0 | 1.25 s | 9 | 460 |
| Level 50 | 0.6 s | 18.1 | 1,050 |
| Level 0, Quick Charge III, Unbreaking III | 0.5 s | 9 | 1,860 |
| Level 50, Quick Charge III, Unbreaking III | 0.25 s | 18.1 | 4,180 |

* **Power V** adds 9 damage to a full shot. The damage perk only raises the arrow's own 6 damage (12.1 at level 50), not the part from Power. Crossbows can't get Power.
* **Quick Charge** shortens the load time first, then the draw speed perk halves what is left. The perk never makes it faster than 0.25 seconds.
* **Multishot:** each of the three arrows gets the full damage perk. It doesn't work together with the **Sniper** card: you choose one.
* **Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks.

The numbers in the tooltip include Power, Quick Charge and the perks.

## Arrows

Keep your arrows in a [Quiver](quiver.md): bows and crossbows shoot from it, and it picks up arrows you walk over.

## Broken

At 2 uses left the bow can't be drawn until you repair it.

## Upgrade cards

You can add the **Void Filter** and **Soulbound** cards to a bow or crossbow, and the **Sniper** card to a crossbow. See [Upgrade Cards](upgrades.md).
