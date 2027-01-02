package com.dhtdesign.toolleveling.trainingdummy;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.tools.RandomCriticals;
import com.dhtdesign.toolleveling.tools.bow.BowPerkEvents;
import com.dhtdesign.toolleveling.tools.sword.SwordPerkEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;

/** What the Training Dummy needs from outside: which hits are critical, and that bonuses earned on it stay on it. */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class DummyEvents {

    /** Minecraft has no critical melee hits on the Ender Dragon. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDragonCritical(CriticalHitEvent event) {
        if (!event.isVanillaCritical() || !(event.getTarget() instanceof TrainingDummy dummy) || !dummy.isLike(EntityTypes.ENDER_DRAGON)) return;
        event.setCriticalHit(false);
        event.setDamageMultiplier(1);
    }

    /** Last, because other mods can still change whether a hit is critical. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCritical(CriticalHitEvent event) {
        if (event.getTarget() instanceof TrainingDummy dummy && event.getEntity() instanceof ServerPlayer player) dummy.markCritical(player, event.isCriticalHit(), RandomCriticals.isLucky(player));
    }

    /** Before the attack's strength is worked out. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(AttackEntityEvent event) {
        if (event.getTarget() instanceof DummyPart part) {
            event.setCanceled(true); // the same attack again, but on the whole dummy
            part.getParent().attackPart(event.getEntity(), part);
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity target) endBonuses(player, target);
    }

    /** Arrows and spears don't fire the attack event. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHit(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) endBonuses(player, event.getEntity());
    }

    /** Battle Frenzy, Finishing Blow and Quick Nock from a defeated dummy end when you hit anything else, so nobody can prepare for a real fight with it. */
    private static void endBonuses(ServerPlayer player, LivingEntity target) {
        if (target instanceof TrainingDummy) return;
        SwordPerkEvents.endDummyBonuses(player);
        BowPerkEvents.endDummyBonus(player);
    }
}
