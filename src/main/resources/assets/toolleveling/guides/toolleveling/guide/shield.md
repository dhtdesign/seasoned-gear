---
navigation:
  title: Shield
  icon: minecraft:shield
  parent: combat.md
  position: 50
item_ids:
  - minecraft:shield
---

# Shield

<ItemImage id="minecraft:shield" scale="2" />

Shields level up too. They have no tiers and can't be upgraded: they just level from 0 to 50.

## Earning XP

* **Blocking:** every successful block gives 1 XP per point of damage blocked (at least 1 XP).
* **Killing mobs:** while you hold the shield, it absorbs 3% of the mob's XP orbs (you get the rest).

## Perks

* Levels 5, 15, 25 ...: +25% durability.

| Level | Perk |
|---|---|
| 10 | <Color color="#B98CFF">Quick Guard</Color> |
| 20 | <Color color="#B98CFF">Unshaken</Color> |
| 30 | <Color color="#B98CFF">Thorns</Color> |
| 40 | <Color color="#B98CFF">Shield Bash</Color> |
| 50 | <Color color="#B98CFF">Deflection</Color> |

You can switch <Color color="#B98CFF">Shield Bash</Color> and <Color color="#B98CFF">Deflection</Color> on or off in Gear Settings. The others are always active.

### <Color color="#B98CFF">Quick Guard</Color>

![Quick Guard](icons/quick_guard_on.png) The shield blocks **the moment you raise it**. A normal shield needs 0.25 seconds first.

### <Color color="#B98CFF">Unshaken</Color>

![Unshaken](icons/unshaken_on.png) An axe **disables the shield half as long**: 2.5 seconds instead of 5.

### <Color color="#B98CFF">Thorns</Color>

![Thorns](icons/thorns_on.png) Every attack you block sends **25% of the blocked damage back** to the attacker. A blocked arrow hurts the one who shot it.

### <Color color="#B98CFF">Shield Bash</Color>

![Shield Bash](icons/shield_bash_on.png) Press <KeyBind id="key.attack" /> **while you block** to knock back the mobs in front of you, up to 3.5 blocks away. They fly about 5 blocks. It does no damage and works every 5 seconds.

It never pushes players or tamed animals.

### <Color color="#B98CFF">Deflection</Color>

![Deflection](icons/deflection_on.png) What you block **flies back at the shooter** and does its normal damage. A mob it kills counts as your kill.

* **Works on** arrows, the fireballs of blazes and ghasts, wither skulls, shulker bullets, wind charges and the tridents of Drowned.
* **Doesn't work on** tridents thrown by players, potions and fireworks.
* A shot from a dispenser flies where you look. Blazes are immune to fire, so their own fireballs don't hurt them.

## Gear Settings

To see its perks and cards, press <KeyBind id="key.toolleveling.tool_settings" /> with the shield in your main hand.
With the shield in your offhand and an empty main hand, it has its own tab next to your armor. See [Gear Settings](armor.md#gear-settings).

## With enchantments

Shields can only get Unbreaking and Mending as useful enchantments:

| Shield | Durability lasts like | <Color color="#B98CFF">Thorns</Color> from a blocked 10 damage hit |
|---|---|---|
| Level 0 | 340 | 0 |
| Level 50 | 760 | 2.5 damage |
| Level 0, Unbreaking III | 1,340 | 0 |
| Level 50, Unbreaking III | 3,020 | 2.5 damage |

**Unbreaking III** makes durability last 4 times as long on average, on top of the durability perks. It doesn't change <Color color="#B98CFF">Thorns</Color>.

## Broken shield

At 2 uses left the shield stops losing durability and can't block until you repair it.

## Upgrade cards

You can add this card to a shield:

* ![Soulbound](icons/soulbound.png) **<Color color="#FFAA00">Soulbound</Color>**

See [Upgrade Cards](upgrades.md).
