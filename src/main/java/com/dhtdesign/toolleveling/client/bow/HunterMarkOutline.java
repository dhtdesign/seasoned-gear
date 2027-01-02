package com.dhtdesign.toolleveling.client.bow;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/**
 * Hunter's Mark: draws the outline of the Glowing effect around the mobs you marked, also behind blocks.
 * The mobs don't really glow: only your own game draws it, so other players see nothing.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class HunterMarkOutline {

    /** Orange, so you can tell it from the white outline of spectral arrows. */
    private static final int COLOR = 0xFFFF9A2E;

    /** Entity id -> game time at which its mark ends. */
    private static final Map<Integer, Long> MARKS = new HashMap<>();
    /** The world the marks are in. Ids mean something else in another one. */
    private static ClientLevel markedIn;

    /** Called when the server says that you hit a mob. */
    public static void mark(int entityId, int ticks) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        if (level != markedIn) MARKS.clear();
        markedIn = level;
        long now = level.getGameTime();
        MARKS.values().removeIf(end -> end <= now);
        MARKS.put(entityId, now + ticks);
    }

    /** The marks are no use after you leave, and they would keep the world in memory. */
    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        MARKS.clear();
        markedIn = null;
    }

    @SubscribeEvent
    public static void registerModifier(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(rendererClass(), HunterMarkOutline::addOutline);
    }

    /** All entities: the Ender Dragon isn't drawn like other mobs. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Class<EntityRenderer<Entity, EntityRenderState>> rendererClass() {
        return (Class) EntityRenderer.class;
    }

    /** Does this mob have a mark right now? */
    public static boolean isMarked(Entity entity) {
        if (MARKS.isEmpty() || entity.level() != markedIn) return false;
        Long end = MARKS.get(entity.getId());
        return end != null && entity.level().getGameTime() < end;
    }

    /** Runs for every entity in every frame. */
    private static void addOutline(Entity entity, EntityRenderState state) {
        if (!state.appearsGlowing() && isMarked(entity)) state.outlineColor = COLOR; // a real glow keeps its own color
    }
}
