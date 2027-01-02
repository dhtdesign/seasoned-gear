package com.dhtdesign.toolleveling.trainingdummy;

import com.dhtdesign.toolleveling.ToolLeveling;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * "Consume Equipment Durability" switched off: hitting the dummy doesn't wear your gear.
 * - Melee: the wear of that hit is left out (mixin/ItemStackMixin).
 * - Bows, crossbows and thrown tridents already wear when you shoot, and nobody knows yet what the shot will hit. So we remember what each
 *   shot really cost (Unbreaking can make that nothing), and give exactly that back when it hits a dummy.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class DummyDurability {

    private static class Shot {
        private ItemStack weapon = ItemStack.EMPTY;
        private int cost;
    }

    /** Wear of an item that a thrown trident may be made of, just before it leaves the hand. */
    private record Wear(ItemStack item, int cost, long time) {
    }

    private static final Map<Entity, Shot> SHOTS = new WeakHashMap<>();
    /** The shot whose wear comes next: Minecraft takes it right after the arrow appears. */
    private static final Map<UUID, Shot> LAST_SHOT = new HashMap<>();
    private static final Map<UUID, Long> LAST_SHOT_TIME = new HashMap<>();
    private static final Map<UUID, Wear> LAST_WEAR = new HashMap<>();
    /** True while a weapon would wear from a melee hit on such a dummy. */
    private static boolean freeHit;

    /** Around the wear of a melee hit. Called by mixin/ItemStackMixin. */
    public static void meleeHit(LivingEntity target, Runnable wear) {
        boolean before = freeHit;
        freeHit = TrainingDummy.keepsDurability(target);
        try {
            wear.run();
        } finally {
            freeHit = before;
        }
    }

    public static boolean isFreeHit() {
        return freeHit;
    }

    /** An item just got this much damage. Called by mixin/ItemStackMixin. */
    public static void onWear(ItemStack item, int cost, LivingEntity user) {
        if (cost <= 0 || !(user instanceof ServerPlayer player)) return;
        UUID id = player.getUUID();
        long now = player.level().getGameTime();
        Shot shot = LAST_SHOT.remove(id);
        if (shot != null && LAST_SHOT_TIME.getOrDefault(id, -1L) == now) {
            shot.weapon = item;
            shot.cost = cost;
        } else {
            LAST_WEAR.put(id, new Wear(item, cost, now));
        }
    }

    /** Last, after the bow perks may have changed the bow's durability themselves. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onShot(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        Entity projectile = event.getEntity();
        ServerPlayer player = projectile instanceof AbstractArrow arrow && arrow.getOwner() instanceof ServerPlayer owner ? owner
                : projectile instanceof FireworkRocketEntity rocket && rocket.isShotAtAngle() && rocket.getOwner() instanceof ServerPlayer owner ? owner : null;
        if (player == null) return;
        Shot shot = new Shot();
        if (projectile instanceof ThrownTrident trident) { // wears before it's thrown
            Wear wear = LAST_WEAR.remove(player.getUUID());
            if (wear == null || wear.time() != player.level().getGameTime()) return;
            shot.weapon = trident.getPickupItemStackOrigin();
            shot.cost = wear.cost();
            if (!ItemStack.isSameItem(shot.weapon, wear.item()) && !wear.item().isEmpty()) return;
        } else {
            LAST_SHOT.put(player.getUUID(), shot);
            LAST_SHOT_TIME.put(player.getUUID(), player.level().getGameTime());
        }
        SHOTS.put(projectile, shot);
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (!TrainingDummy.keepsDurability(event.getEntity()) || event.getSource().getDirectEntity() == null) return;
        Shot shot = SHOTS.remove(event.getSource().getDirectEntity()); // removed: an arrow that goes through more dummies pays back once
        if (shot == null || shot.cost <= 0 || !shot.weapon.isDamageableItem()) return;
        shot.weapon.setDamageValue(Math.max(0, shot.weapon.getDamageValue() - shot.cost));
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        LAST_SHOT.remove(id);
        LAST_SHOT_TIME.remove(id);
        LAST_WEAR.remove(id);
    }
}
