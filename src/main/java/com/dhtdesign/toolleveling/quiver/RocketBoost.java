package com.dhtdesign.toolleveling.quiver;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.UseCooldown;

/**
 * The Rocket Boost key: while gliding, uses a firework rocket from the quiver, whatever you hold in your hands.
 * Only rockets without stars, because the others hurt you when they go off. The longest flight goes first.
 * It has nothing to do with the rocket chosen for the crossbow.
 */
public class RocketBoost {

    /** A rocket (a copy), and the quiver it is in. */
    private record Found(ItemStack quiver, ItemStack rocket) {
    }

    /**
     * The cooldown while a rocket burns, in Minecraft's own list of item cooldowns, which also sends it to the player's screen.
     * It has its own name, so a rocket in your hand works as always. This stack is only used to look that name up.
     */
    private static final Identifier COOLDOWN = Identifier.fromNamespaceAndPath("toolleveling", "rocket_boost");
    private static ItemStack cooldownKey;

    /** How much of the cooldown is left: 1 = just used a rocket, 0 = ready. */
    public static float cooldown(Player player, float partialTick) {
        if (cooldownKey == null) {
            cooldownKey = new ItemStack(Items.FIREWORK_ROCKET);
            cooldownKey.set(DataComponents.USE_COOLDOWN, new UseCooldown(1f, Optional.of(COOLDOWN)));
        }
        return player.getCooldowns().getCooldownPercent(cooldownKey, partialTick);
    }

    /** How long a rocket burns, in ticks. Minecraft adds 0 to 11 ticks at random, so take the middle: 2.3 seconds for flight 3. */
    private static int burnTicks(ItemStack rocket) {
        return 10 * (flight(rocket) + 1) + 6;
    }

    /** Without stars, so it does no damage. */
    public static boolean isSafe(ItemStack rocket) {
        Fireworks fireworks = rocket.get(DataComponents.FIREWORKS);
        return QuiverItem.isRocket(rocket) && (fireworks == null || fireworks.explosions().isEmpty());
    }

    public static int flight(ItemStack rocket) {
        Fireworks fireworks = rocket.get(DataComponents.FIREWORKS);
        return fireworks == null ? 0 : fireworks.flightDuration();
    }

    private static Found findRocket(List<ItemStack> quivers) {
        Found best = null;
        for (ItemStack quiver : quivers) {
            for (ItemStack rocket : QuiverItem.allArrows(quiver)) {
                if (!isSafe(rocket)) continue;
                if (best == null || flight(rocket) > flight(best.rocket())) best = new Found(quiver, rocket);
            }
        }
        return best;
    }

    /** The rockets the key uses next, with the number of that kind in all quivers as the count. EMPTY if there are none. */
    public static ItemStack nextRockets(Player player) {
        List<ItemStack> quivers = QuiverEvents.findQuivers(player);
        Found found = findRocket(quivers);
        if (found == null) return ItemStack.EMPTY;
        int count = 0;
        for (ItemStack quiver : quivers) {
            for (ItemStack rocket : QuiverItem.allArrows(quiver)) {
                if (ItemStack.isSameItemSameComponents(rocket, found.rocket())) count += rocket.getCount();
            }
        }
        return found.rocket().copyWithCount(count);
    }

    /** The key is pressed or held: one rocket at a time, the next one when it has burned out. Does the same as using a rocket from your hand (Minecraft's FireworkRocketItem). Server side only. */
    public static void boost(ServerPlayer player) {
        if (!player.isFallFlying() || player.isSpectator() || cooldown(player, 0f) > 0f) return;
        List<ItemStack> quivers = QuiverEvents.findQuivers(player);
        if (quivers.isEmpty()) return;
        Found found = findRocket(quivers);
        if (found == null) {
            player.sendOverlayMessage(Component.translatable("toolleveling.quiver.no_safe_rockets").withStyle(ChatFormatting.RED));
            return;
        }
        ItemStack rocket = found.rocket().copyWithCount(1);
        if (player.getCooldowns().isOnCooldown(rocket)) return; // only if another mod or a server sets one

        ServerLevel level = player.level();
        if (player.dropAllLeashConnections(null)) {
            level.playSound(null, player, SoundEvents.LEAD_BREAK, SoundSource.NEUTRAL, 1f, 1f);
        }
        Projectile.spawnProjectile(new FireworkRocketEntity(level, rocket, player), level, rocket);
        player.getCooldowns().addCooldown(COOLDOWN, burnTicks(rocket));
        if (!player.hasInfiniteMaterials()) QuiverItem.remove(found.quiver(), rocket, 1);
        player.awardStat(Stats.ITEM_USED.get(rocket.getItem()));
    }
}
