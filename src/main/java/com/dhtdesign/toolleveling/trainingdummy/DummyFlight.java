package com.dhtdesign.toolleveling.trainingdummy;

import com.dhtdesign.toolleveling.ToolLeveling;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Server-only launch snapshots. Reloaded projectiles have unknown launch data. */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public record DummyFlight(Vec3 origin, long tick, float speed) {
    private static final Map<Projectile, DummyFlight> FLIGHTS = new WeakHashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void launch(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()
                || !(event.getEntity() instanceof Projectile shot) || !(shot.getOwner() instanceof ServerPlayer)) return;
        FLIGHTS.putIfAbsent(shot, new DummyFlight(shot.position(), shot.level().getGameTime(),
                (float) shot.getDeltaMovement().length() * 20));
    }

    static DummyFlight of(Projectile shot) { return FLIGHTS.get(shot); }
}
