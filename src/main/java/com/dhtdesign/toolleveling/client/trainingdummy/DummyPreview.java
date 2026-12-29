package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.registry.ModEntities;
import com.dhtdesign.toolleveling.trainingdummy.DummyMob;
import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings.MobType;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The picture in the window: what a dummy with these settings looks like. It is a dummy that is not in the world, drawn by the same code
 * as the ones that are. Like the player in the inventory it looks at your mouse.
 */
final class DummyPreview {

    private static final int NOT_IN_THE_WORLD = -1;
    /** Pixels for a block. A small mob doesn't get bigger than this. */
    private static final float BIGGEST = 60;
    /** How wide the normal dummy is, with its arms. */
    private static final float DUMMY_WIDTH = 1.9F;
    /** Arms, tails and wings stick out of a mob's box, also when it turns. This is enough for most mobs. */
    private static final float WIDER = 1.3F;
    private static final float ARMS = 0.65F;
    private static final float TALLER = 1.1F;
    /** Room for every pose: arms to both sides, and above the head. */
    private static final float POSE_WIDTH = 1.95F;
    private static final float POSE_HEIGHT = 2.45F;
    /** Legs that point forwards reach a bit below the ground. */
    private static final float POSE_BELOW = 0.12F;
    /** A player who lies down is drawn more from the side. */
    private static final float LONG_POSE_YAW = 50;
    /** For these it isn't: how wide they are drawn, in blocks. */
    private static final Map<EntityType<?>, Float> WIDTHS = Map.ofEntries(
            Map.entry(EntityTypes.ALLAY, 1.3F), Map.entry(EntityTypes.BAT, 1.3F), Map.entry(EntityTypes.BEE, 1.4F), Map.entry(EntityTypes.VEX, 1.3F),
            Map.entry(EntityTypes.FROG, 1.55F), Map.entry(EntityTypes.BREEZE, 1.55F), Map.entry(EntityTypes.DOLPHIN, 1.85F), Map.entry(EntityTypes.STRIDER, 2.3F),
            Map.entry(EntityTypes.TURTLE, 2.35F), Map.entry(EntityTypes.PHANTOM, 2.75F), Map.entry(EntityTypes.WARDEN, 3.2F), Map.entry(EntityTypes.WITHER, 3.5F),
            Map.entry(EntityTypes.ELDER_GUARDIAN, 3.9F), Map.entry(EntityTypes.GHAST, 6.1F), Map.entry(EntityTypes.ENDER_DRAGON, 15F));
    /** The same for how tall they are: hats, long necks and ears. */
    private static final Map<EntityType<?>, Float> HEIGHTS = Map.of(
            EntityTypes.WITCH, 2.6F, EntityTypes.WARDEN, 3.8F, EntityTypes.LLAMA, 2.3F, EntityTypes.TRADER_LLAMA, 2.3F, EntityTypes.RABBIT, 1.1F);

    private TrainingDummy dummy;

    /** @param tick for mobs that move a little */
    void draw(GuiGraphicsExtractor graphics, Level level, DummySettings settings, int tick, int x, int y, int width, int height, int mouseX, int mouseY, float partialTick) {
        float sideways = (float) Math.atan((x + width / 2F - mouseX) / 40);
        float upwards = (float) Math.atan((y + height / 2F - mouseY) / 40);
        draw(graphics, level, settings, tick, x, y, width, height, sideways * 20, upwards * 20, settings.shownPose() != DummyPose.STANDING, partialTick);
    }

    /** One of the pictures to choose a pose from. All of them have the same scale. */
    void drawPose(GuiGraphicsExtractor graphics, Level level, DummySettings settings, int x, int y, int width, int height, float yaw, float pitch, float partialTick) {
        draw(graphics, level, settings, 0, x, y, width, height, yaw, pitch, true, partialTick);
    }

    private void draw(GuiGraphicsExtractor graphics, Level level, DummySettings settings, int tick, int x, int y, int width, int height, float turn, float pitch, boolean inPose, float partialTick) {
        if (dummy == null || dummy.level() != level) {
            dummy = new TrainingDummy(ModEntities.trainingDummy(MobType.NORMAL), level);
            dummy.setId(NOT_IN_THE_WORLD);
        }
        dummy.showAs(settings);
        dummy.tickCount = tick;
        float yaw = 180 + turn + (dummy.pose().stance.isLong() ? LONG_POSE_YAW : 0);
        dummy.setYRot(yaw);
        dummy.yRotO = dummy.yBodyRot = dummy.yBodyRotO = dummy.yHeadRot = dummy.yHeadRotO = yaw;

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        if (!(dispatcher.extractEntity(dummy, partialTick) instanceof TrainingDummyRenderState state)) return;
        state.labels.clear();
        state.health = -1;
        state.nameTag = null;
        state.shadowPieces.clear();
        if (state.mob != null) state.mob.shadowPieces.clear();

        // How much there is to see, in blocks. A mob that flies has only air below it, but tentacles reach the ground.
        DummyMob mob = state.mob == null ? null : dummy.look();
        EntityDimensions size = mob == null ? dummy.getType().getDimensions() : mob.room();
        float lift = mob == null ? 0 : mob.lift();
        float bottom = mob != null && mob.hangsDown() ? 0 : lift;
        float wide = mob == null ? DUMMY_WIDTH : WIDTHS.getOrDefault(mob.type(), size.width() * WIDER + ARMS);
        float tall = mob == null ? size.height() : HEIGHTS.getOrDefault(mob.type(), lift + size.height() - bottom);
        float scale = Math.min(BIGGEST, Math.min((height - 3) / (tall * TALLER), (width - 1) / wide));
        if (inPose && mob != null) {
            bottom = -POSE_BELOW;
            tall = POSE_HEIGHT;
            scale = Math.min(BIGGEST, Math.min((height - 3) / tall, (width - 1) / POSE_WIDTH));
        }

        Quaternionf tilt = new Quaternionf().rotateX(pitch * ((float) Math.PI / 180));
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
        graphics.entity(state, scale, new Vector3f(0, bottom + tall / 2, 0), rotation, tilt, x, y, x + width, y + height);
    }
}
