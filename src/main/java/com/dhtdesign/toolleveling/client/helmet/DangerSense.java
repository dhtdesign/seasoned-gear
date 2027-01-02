package com.dhtdesign.toolleveling.client.helmet;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.helmet.Helmet;
import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.client.bow.HunterMarkOutline;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.sword.SwordPerkEvents;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/**
 * Danger Sense: while you sneak, hostile mobs near you get the outline of the Glowing effect, also behind blocks.
 * The mobs don't really glow: only your own game draws it, so other players see nothing.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class DangerSense {

    /** Red, so you can tell it from the orange of Hunter's Mark and the white of spectral arrows. */
    private static final int COLOR = 0xFFFF4545;

    private static int checkedTick = -1;
    private static boolean active;

    @SubscribeEvent
    public static void registerModifier(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(rendererClass(), DangerSense::addOutline);
    }

    /** All entities: the Ender Dragon isn't drawn like other mobs. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Class<EntityRenderer<Entity, EntityRenderState>> rendererClass() {
        return (Class) EntityRenderer.class;
    }

    /** Runs for every entity in every frame, so the helmet is only looked at once per tick. */
    private static void addOutline(Entity entity, EntityRenderState state) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        if (checkedTick != ClientEvents.ticks()) {
            checkedTick = ClientEvents.ticks();
            active = ToolConfig.isLoaded() && player.isShiftKeyDown() && Helmet.dangerSenseActive(player);
        }
        if (!active || entity instanceof TrainingDummy || state.appearsGlowing() || HunterMarkOutline.isMarked(entity)) return; // those keep their own color
        double radius = ToolConfig.DANGER_SENSE_RADIUS.get();
        if (entity instanceof LivingEntity mob && mob.isAlive() && SwordPerkEvents.isHostile(mob) && mob.distanceToSqr(player) <= radius * radius) {
            state.outlineColor = COLOR;
        }
    }
}
