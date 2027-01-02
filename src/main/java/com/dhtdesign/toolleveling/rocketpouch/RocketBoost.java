package com.dhtdesign.toolleveling.rocketpouch;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.quiver.QuiverItem;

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
import net.minecraft.world.item.component.UseCooldown;

/**
 * The Rocket Boost key: while gliding, uses a firework rocket from the Rocket Pouch, whatever you hold in your hands.
 * Only rockets without stars, because the others hurt you when they go off. Uses the selected flight duration.
 * It has nothing to do with the rocket chosen for the crossbow.
 */
public class RocketBoost {

    /** A rocket (a copy), and the pouch it is in. */
    private record Found(ItemStack pouch, ItemStack rocket) {
    }

    /**
     * The cooldown while a rocket burns, in Minecraft's own list of item cooldowns, which also sends it to the player's screen.
     * It has its own name, so a rocket in your hand works as always. This stack is only used to look that name up.
     */
    private static final Identifier COOLDOWN = ToolLeveling.id("rocket_boost");

    /** In a class of its own, so Java makes it only once and finishes it first: in singleplayer the screen and the server can ask at the same time. */
    private static class CooldownKey {
        private static final ItemStack STACK = new ItemStack(Items.FIREWORK_ROCKET);

        static {
            STACK.set(DataComponents.USE_COOLDOWN, new UseCooldown(1f, Optional.of(COOLDOWN)));
        }
    }

    /** How much of the cooldown is left: 1 = just used a rocket, 0 = ready. */
    public static float cooldown(Player player, float partialTick) {
        return player.getCooldowns().getCooldownPercent(CooldownKey.STACK, partialTick);
    }

    /** How long a rocket burns, in ticks. Minecraft adds 0 to 11 ticks at random, so take the middle: 2.3 seconds for flight 3. */
    private static int burnTicks(ItemStack rocket) {
        return 10 * (flight(rocket) + 1) + 6;
    }

    public static int flight(ItemStack rocket) { return RocketPouchItem.flight(rocket); }

    private static Found findRocket(Player player) {
        List<ItemStack> pouches = RocketPouches.carried(player);
        int flight = RocketPouches.activeFlight(player);
        for (ItemStack pouch : pouches) {
            ItemStack rocket = QuiverItem.firstArrow(pouch, stack -> RocketPouchItem.accepts(stack)
                    && RocketPouchItem.flight(stack) == flight);
            if (!rocket.isEmpty()) return new Found(pouch, rocket);
        }
        return null;
    }

    /** The selected flight and combined quantity across carried pouches. */
    public static ItemStack nextRockets(Player player) {
        Found found = findRocket(player);
        return found == null ? ItemStack.EMPTY : found.rocket().copyWithCount(
                RocketPouches.count(player, flight(found.rocket())));
    }

    /** The key is pressed or held: one rocket at a time, the next one when it has burned out. Does the same as using a rocket from your hand (Minecraft's FireworkRocketItem). Server side only. */
    public static void boost(ServerPlayer player) {
        if (!player.isFallFlying() || player.isSpectator() || cooldown(player, 0f) > 0f) return;
        if (RocketPouches.carried(player).isEmpty()) return;
        Found found = findRocket(player);
        if (found == null) {
            player.sendOverlayMessage(Component.translatable("toolleveling.rocket_pouch.no_rockets").withStyle(ChatFormatting.RED));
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
        if (!player.hasInfiniteMaterials()) {
            QuiverItem.remove(found.pouch(), rocket, 1);
            // Once the selected flight runs out, go back to automatic lowest-available selection.
            if (RocketPouches.count(player, flight(rocket)) == 0) RocketPouches.resetSelection(player);
        }
        player.awardStat(Stats.ITEM_USED.get(rocket.getItem()));
    }
}
