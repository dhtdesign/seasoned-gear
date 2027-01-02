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

Bows also get six special perks, see below. Crossbows don't have those.

The tooltip shows ![Draw time](icons/draw.png) the draw time (bow 1 s, crossbow 1.25 s, shorter with perks) and ![Arrow damage](icons/arrow.png) the typical arrow damage
at full draw.

## Special perks (bow only)

| Level | Perk |
|---|---|
| 5 | <Color color="#B98CFF">Steady Aim</Color>: -10% |
| 15 | <Color color="#B98CFF">Steady Aim</Color>: -20%, <Color color="#B98CFF">Mobile Archer</Color>: 35% |
| 25 | <Color color="#B98CFF">Steady Aim</Color>: -30%, <Color color="#B98CFF">Longshot</Color>: up to +10% |
| 30 | <Color color="#B98CFF">Mobile Archer</Color>: 50% |
| 35 | <Color color="#B98CFF">Steady Aim</Color>: -40%, <Color color="#B98CFF">Longshot</Color>: up to +20%, <Color color="#B98CFF">Hunter's Mark</Color>: 3 s |
| 45 | <Color color="#B98CFF">Steady Aim</Color>: -50%, <Color color="#B98CFF">Mobile Archer</Color>: 65%, <Color color="#B98CFF">Longshot</Color>: up to +30%, <Color color="#B98CFF">Hunter's Mark</Color>: 5 s, <Color color="#B98CFF">Quick Nock</Color> |
| 50 | <Color color="#B98CFF">Hunter's Mark</Color>: 8 s, <Color color="#B98CFF">Ricochet</Color> |

You can switch <Color color="#B98CFF">Hunter's Mark</Color> and <Color color="#B98CFF">Ricochet</Color> on or off with <KeyBind id="key.toolleveling.tool_settings" />. The other perks are always active.

<Color color="#B98CFF">Steady Aim</Color>, <Color color="#B98CFF">Longshot</Color>, <Color color="#B98CFF">Hunter's Mark</Color> and <Color color="#B98CFF">Ricochet</Color> need a **fully drawn** bow.

### <Color color="#B98CFF">Steady Aim</Color>

![Steady Aim](icons/steady_aim_on.png) Arrows spread less, so they land closer to where you aim. They still drop on the way.

### <Color color="#B98CFF">Mobile Archer</Color>

![Mobile Archer](icons/mobile_archer_on.png) You keep more of your walking speed while you draw: normally only 20%. You still can't sprint while drawing.

### <Color color="#B98CFF">Longshot</Color>

![Longshot](icons/longshot_on.png) More damage to enemies far away. The bonus starts at **15 blocks**, grows evenly and is full from **40 blocks** on. It doesn't raise the damage from Power.

### <Color color="#B98CFF">Hunter's Mark</Color>

![Hunter's Mark](icons/hunters_mark_on.png) A hostile mob you hit gets an orange outline that you also see through blocks. Only you see it. Another hit restarts the time.

### <Color color="#B98CFF">Quick Nock</Color>

![Quick Nock](icons/quick_nock_on.png) Killing a hostile mob with an arrow makes your **next shot** draw in 25% less time. Start drawing within 5 seconds and keep the bow in your hand. If you stop drawing without shooting, you keep the bonus.

### <Color color="#B98CFF">Ricochet</Color>

![Ricochet](icons/ricochet_on.png) A hit on a hostile mob has a **25% chance** to bounce to the nearest other hostile mob within 6 blocks, and from there to one more.
The first bounce does 50% of the arrow's base damage, the second 25%. Power, <Color color="#B98CFF">Longshot</Color>, critical hits, Punch, Flame and potion effects don't count for bounces.

* Each bounce that hits costs 1 durability. Kills give XP as usual.
* It never goes through blocks, hits the same mob twice, or picks players, pets, Endermen or calm neutral mobs such as zombified piglins.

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
* **Multishot:** each of the three arrows gets the full damage perk. It doesn't work together with the **<Color color="#FFAA00">Sniper</Color>** card: you choose one.
* **Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks.

The numbers in the tooltip include Power, Quick Charge and the perks.

## Arrows

Keep your arrows in a [Quiver](quiver.md): bows and crossbows shoot from it, and it picks up arrows you walk over. It also holds firework rockets for your crossbow.

## Broken

At 2 uses left the bow can't be drawn until you repair it.

## Upgrade cards

You can add these cards to a bow or crossbow:

* ![Void Filter](icons/void_filter_on.png) **<Color color="#FFAA00">Void Filter</Color>**
* ![Magnet](icons/magnet_on.png) **<Color color="#FFAA00">Magnet</Color>**
* ![Torch](icons/torch.png) [Torch](card_torch.md) for bows. Choose torches in the ammunition wheel.
* ![Sniper](icons/sniper.png) **<Color color="#FFAA00">Sniper</Color>**: crossbows only
* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**

See [Upgrade Cards](upgrades.md).
