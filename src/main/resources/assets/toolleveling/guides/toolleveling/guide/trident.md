---
navigation:
  title: Trident
  icon: minecraft:trident
  parent: combat.md
  position: 37
item_ids:
  - minecraft:trident
---

# Trident

<ItemImage id="minecraft:trident" scale="2" />

Tridents have no tiers: every trident levels from 0 to 50. They get stronger in water and storms, and make Loyalty and Riptide better.

## Earning XP

Tridents earn XP when they **kill a mob**, in melee, thrown or with a Riptide attack:

* 10% of the mob's max health (a zombie gives 2 XP).
* 5% of the XP orbs the mob drops. The trident absorbs them, and you get the other 95%.

Small amounts are rounded by chance. Killing players gives nothing, and neither does Channeling's lightning.
Tridents need as much XP per level as [swords](sword.md). A thrown trident earns its XP in flight and brings it back.

## Perks

* Levels 5, 15, 25 ...: +25% durability.
* Levels 10, 20, 30 ...: **+20% damage**, for melee, throws and Riptide.

![Damage](icons/damage.png) Damage in the tooltip is for melee, with this bonus included. A throw or Riptide attack does 1 to 2 less.

## Special perks

| Level | Perk |
|---|---|
| 5 | <Color color="#B98CFF">Tidal Thrust</Color>: +10% |
| 15 | <Color color="#B98CFF">Tidal Thrust</Color>: +20%, <Color color="#B98CFF">Storm Channel</Color>: +15% |
| 25 | <Color color="#B98CFF">Tidal Thrust</Color>: +30%, <Color color="#B98CFF">Swift Return</Color>: -20% |
| 30 | <Color color="#B98CFF">Storm Channel</Color>: +30% |
| 35 | <Color color="#B98CFF">Tidal Thrust</Color>: +40%, <Color color="#B98CFF">Swift Return</Color>: -35%, <Color color="#B98CFF">Aqua Affinity</Color> |
| 45 | <Color color="#B98CFF">Tidal Thrust</Color>: +50%, <Color color="#B98CFF">Storm Channel</Color>: +50%, <Color color="#B98CFF">Swift Return</Color>: -50% |
| 50 | <Color color="#B98CFF">Riptide Mastery</Color> |

You can switch each one on or off with <KeyBind id="key.toolleveling.tool_settings" />.

### <Color color="#B98CFF">Tidal Thrust</Color>

![Tidal Thrust](icons/tidal_thrust_on.png) You swim faster while you hold the trident in your **main hand**. Only for real swimming (sprinting in water), not for walking on the bottom, and not for Riptide.
It adds to Depth Strider and Dolphin's Grace.

### <Color color="#B98CFF">Storm Channel</Color>

![Storm Channel](icons/storm_channel_on.png) More damage while **rain falls on you**, also in a thunderstorm. For a throw, what counts is where you stand when you throw.
Under water it works too, if it rains on the open water right above you. It doesn't summon lightning: that is still Channeling's job.

### <Color color="#B98CFF">Swift Return</Color>

![Swift Return](icons/swift_return_on.png) A thrown trident with **Loyalty** flies back in less time, with every Loyalty level. Without Loyalty this perk does nothing.

### <Color color="#B98CFF">Aqua Affinity</Color>

![Aqua Affinity](icons/aqua_affinity_on.png) While your head is underwater: **+15% damage** and **+15% attack speed**, against every enemy. This is not the helmet enchantment with the same name.

### <Color color="#B98CFF">Riptide Mastery</Color>

![Riptide Mastery](icons/riptide_mastery_on.png) **Riptide** launches you with 25% more power, and half of the launches cost no durability. Unbreaking still works on the others. Without Riptide this perk does nothing.
It still needs water or rain, and it doesn't protect you from falling.

## With enchantments

| Trident | Melee | Thrown | Thrown in the rain | Uses until broken |
|---|---|---|---|---|
| Level 0 | 9 | 8 | 8 | 248 |
| Level 50 | 18 | 16 | 24 | 561 |
| Level 0, Impaling V, Unbreaking III | 21.5 | 20.5 | 20.5 | 992 |
| Level 50, Impaling V, Unbreaking III | 30.5 | 28.5 | 36.5 | 2,244 |

* **Impaling V** adds 12.5 damage against water mobs only, so those rows are for them. The perks never raise that part.
* <Color color="#B98CFF">Storm Channel</Color> and <Color color="#B98CFF">Aqua Affinity</Color> add up: +65% for a level 50 trident under open water in the rain.
* **Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks.
* **Loyalty** and **Channeling** go together for throwing. **Riptide** never works at the same time as those two, but a trident can hold both: see below.

## Riptide and Loyalty on one trident

Only one of them works at a time, and you choose which:

1. Enchant the trident with Riptide or Loyalty.
2. In an anvil, add an enchanted book (5 levels) or an [Ancient Tome](ancient_tome.md) with the other one. The trident stores it. Other enchantments on that book that fit the trident are added too, for their normal price.
3. Swap them in Tool Settings: <KeyBind id="key.toolleveling.tool_settings" />.

Channeling is on Loyalty's side, so it switches along with it.
The perks follow: **<Color color="#B98CFF">Swift Return</Color>** works with Loyalty, **<Color color="#B98CFF">Riptide Mastery</Color>** with Riptide. The one that isn't in use has a gray icon.

## Broken tridents

At 2 uses left the trident is broken: it can't attack, be thrown or use Riptide until you repair it.

## Upgrade cards

You can add these cards to any trident:

* ![Magnet](icons/magnet_on.png) **<Color color="#FFAA00">Magnet</Color>**
* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**: keeps the trident in your inventory when you die, not one that is still flying

See [Upgrade Cards](upgrades.md).
