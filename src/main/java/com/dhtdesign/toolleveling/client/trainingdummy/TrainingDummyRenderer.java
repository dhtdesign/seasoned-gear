package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.trainingdummy.DummyClient.FloatingNumber;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.registry.ModEntities;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings.MobType;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Draws the Training Dummy, your DPS and the health bar above it, and the damage numbers beside it. */
public class TrainingDummyRenderer extends LivingEntityRenderer<TrainingDummy, TrainingDummyRenderState, TrainingDummyModel> {

    private static final Identifier TEXTURE = texture("training_dummy");
    private static final Identifier TEXTURE_DOWN = texture("training_dummy_down");

    /** Size of a font pixel in blocks, the same as name tags. */
    private static final float PIXEL = 0.025F;
    /** Nobody can read the labels from further away. */
    private static final double LABEL_DISTANCE = 32;
    private static final float FALL_ANGLE = 85 * Mth.DEG_TO_RAD;

    private static final int GREEN = 0xFF7DFF5A;
    private static final int GOLD = 0xFFFFAA00;
    private static final int GRAY = 0xFFC8C8C8;
    private static final int WHITE = 0xFFFFFFFF;
    /** The dark box behind a text, so you can read it on sand and snow too. It fades out with its text. */
    private static final int BACKGROUND_ALPHA = 0x60;

    private static final int BAR_WIDTH = 64;
    private static final int BAR_HEIGHT = 7;
    private static final int LINE = 12;

    /** The speech bubble: longer texts get another line. */
    private static final int BUBBLE_WIDTH = 120;
    private static final int BUBBLE_BORDER = 5;
    private static final int BUBBLE_LINE = 10;
    private static final int BUBBLE_TIP = 4;
    private static final int BUBBLE_COLOR = 0xFFE6E8F2;
    private static final int BUBBLE_EDGE = 0xFF1E1E1E;
    private static final int BUBBLE_TEXT = 0xFF2B2E3A;

    /** Between other dummies all texts stay this narrow: a little less than one block. */
    private static final int COLUMN = 38;
    /** Before the body, so it doesn't hide the numbers. */
    private static final int IN_FRONT = 18;

    /** Damage numbers: past the end of its arms, from the height of its belt to its head. */
    private static final int NUMBERS_X = 44;
    private static final int LANE_WIDTH = 40;
    /** How high they start, in blocks above the ground. For a small mob it is half of its height. */
    private static final float NUMBERS_HEIGHT = 1;
    /** How far they move up, in font pixels. */
    private static final int NUMBERS_RISE = 44;

    /** Above a mob taller than this you wouldn't see the texts from close by. They are in front of it instead, at this height. */
    private static final float TALL = 4.2F;
    private static final float TALL_LABELS = 3.2F;
    /** The dragon is so long that the texts come towards you: up to this many blocks, and never closer to you than this. */
    private static final float LONG_FRONT = 6;
    private static final float LONG_DISTANCE = 3;

    public TrainingDummyRenderer(EntityRendererProvider.Context context) {
        super(context, new TrainingDummyModel(context.bakeLayer(TrainingDummyModel.LAYER)), 0.5F);
    }

    @EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
    public static class Registration {
        @SubscribeEvent
        public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(TrainingDummyModel.LAYER, TrainingDummyModel::createLayer);
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            for (MobType mobType : MobType.values()) event.registerEntityRenderer(ModEntities.trainingDummy(mobType), TrainingDummyRenderer::new);
        }
    }

    private static Identifier texture(String name) {
        return ToolLeveling.id("textures/entity/" + name + ".png");
    }

    @Override
    public Identifier getTextureLocation(TrainingDummyRenderState state) {
        return state.down ? TEXTURE_DOWN : TEXTURE;
    }

    @Override
    public TrainingDummyRenderState createRenderState() {
        return new TrainingDummyRenderState();
    }

    /** Only a dummy with a name of its own shows a name tag, when you look at it. */
    @Override
    protected boolean shouldShowName(TrainingDummy dummy, double distance) {
        return dummy.hasCustomName() && (dummy.isCustomNameVisible() || entityRenderDispatcher.crosshairPickEntity != null && entityRenderDispatcher.crosshairPickEntity.is(dummy)) && super.shouldShowName(dummy, distance);
    }

    /** The labels are around the dummy, and it can lie beside its place. */
    @Override
    protected AABB getBoundingBoxForCulling(TrainingDummy dummy, float partialTick) {
        return super.getBoundingBoxForCulling(dummy, partialTick).inflate((dummy.isDragon() ? 12 : dummy.look() == null ? 2 : 4) * Math.max(1, dummy.getScale()));
    }

    // ---------------- What to draw in this frame ----------------

    @Override
    public void extractRenderState(TrainingDummy dummy, TrainingDummyRenderState state, float partialTick) {
        super.extractRenderState(dummy, state, partialTick);
        state.down = dummy.isDown();

        // From a direction on the map to sideways and forwards for the model.
        float yaw = state.bodyRot * Mth.DEG_TO_RAD;
        float sideways = dummy.leanX() * Mth.cos(yaw) + dummy.leanZ() * Mth.sin(yaw);
        float forwards = -dummy.leanX() * Mth.sin(yaw) + dummy.leanZ() * Mth.cos(yaw);
        float fall = dummy.fall(partialTick);
        fall = fall * fall * FALL_ANGLE; // faster and faster
        float wobble = fall > 0 ? 0 : dummy.wobble(partialTick) * Mth.DEG_TO_RAD;
        state.leanX = forwards * wobble;
        state.leanZ = sideways * wobble;
        state.fallX = forwards * fall;
        state.fallZ = sideways * fall;

        state.mapX = dummy.leanX();
        state.mapZ = dummy.leanZ();
        state.mapWobble = wobble;
        state.mapFall = fall;
        state.mob = DummyLook.extract(dummy, entityRenderDispatcher, partialTick);
        state.copies = DummyLook.copies(dummy);
        if (state.mob != null) {
            state.mobScale = dummy.getScale();
            state.mob.outlineColor = state.outlineColor;
        }
        state.lift = dummy.lift();
        state.seat = dummy.seat();
        state.dragon = dummy.isDragon();
        if (state.nameTagAttachment != null) state.nameTagAttachment = state.nameTagAttachment.add(state.seat).add(dummy.aside()).add(0, state.lift, 0);
        boolean tall = state.dragon || state.lift + state.boundingBoxHeight > TALL;
        state.labelHeight = tall ? TALL_LABELS : state.lift + state.boundingBoxHeight + 0.2F;
        state.labelFront = state.dragon ? Mth.clamp((float) Math.sqrt(entityRenderDispatcher.distanceToSqr(dummy)) - LONG_DISTANCE, 0, LONG_FRONT) / PIXEL
                : tall ? inFront(state) : 0;

        state.labels.clear();
        state.health = -1;
        state.speech = List.of();
        if (!dummy.isDecoration() && entityRenderDispatcher.distanceToSqr(dummy) < LABEL_DISTANCE * LABEL_DISTANCE) addLabels(dummy, state, partialTick);
    }

    /** The mob has its own shadow, and it is only known after everything else. */
    @Override
    protected float getShadowRadius(TrainingDummyRenderState state) {
        return state.mob == null ? super.getShadowRadius(state) : 0;
    }

    /** From every side before the body, corners included. */
    private static float inFront(TrainingDummyRenderState state) {
        return state.mob == null ? IN_FRONT : Math.max(IN_FRONT, state.boundingBoxWidth * 0.75F / PIXEL);
    }

    /** From the head upwards: health bar, DPS or "Defeated". Then the damage numbers. */
    private static void addLabels(TrainingDummy dummy, TrainingDummyRenderState state, float partialTick) {
        DummyClient.View view = DummyClient.view(dummy.getId());
        boolean small = dummy.isCrowded();
        float y = state.nameTag != null ? -2 * LINE : -LINE; // above the name tag
        if (state.down) {
            String seconds = DummyClient.number(dummy.defeatTicks() / 20.0);
            if (small) {
                label(state, Component.literal(seconds + " s"), y, GOLD, true);
                label(state, Component.translatable("toolleveling.training_dummy.defeated_short"), y - LINE, GOLD, true);
            } else {
                label(state, Component.translatable("toolleveling.training_dummy.back_in", (dummy.ticksDown() + 19) / 20), y, WHITE, false);
                label(state, Component.translatable("toolleveling.training_dummy.defeated", seconds), y - LINE, GOLD, false);
            }
            y -= LINE;
        } else {
            if (dummy.isSimulated()) {
                addHealth(dummy, state, y, small);
                y -= LINE;
            }
            if (view != null && ClientConfig.DUMMY_DPS.get()) {
                if (view.stats.active()) {
                    label(state, Component.translatable("toolleveling.training_dummy.dps", DummyClient.number(view.stats.currentDps())), y, GREEN, small);
                } else if (view.stats.hits() > 0 && dummy.tickCount - view.updated < DummyClient.RESULT_TICKS) {
                    label(state, Component.translatable("toolleveling.training_dummy.average" + (small ? "_short" : ""), DummyClient.number(view.stats.averageDps())), y, GRAY, small);
                }
            }
        }
        if (view != null) addNumbers(view, state, dummy.tickCount + partialTick, small);
        if (view != null && DummyLook.player(dummy) != null) addSpeech(view.speech.current(state.down, dummy.tickCount, () -> DummyClient.linesOf(dummy)), state, y - BUBBLE_TIP - 2, small);
    }

    /** Above all other texts, so the numbers stay readable. */
    private static void addSpeech(String line, TrainingDummyRenderState state, float y, boolean small) {
        if (line == null) return;
        state.speech = Minecraft.getInstance().font.split(Component.literal(line), BUBBLE_WIDTH);
        state.speechY = y;
        state.speechFront = small ? 4 : 0; // before the texts of the dummies next to it
    }

    /** The health in numbers is right of the bar, or on a short bar in the middle. */
    private static void addHealth(TrainingDummy dummy, TrainingDummyRenderState state, float y, boolean small) {
        state.health = Mth.clamp(dummy.getHealth() / dummy.getMaxHealth(), 0, 1);
        state.healthBarY = y;
        state.healthBarWidth = small ? COLUMN : BAR_WIDTH;
        Component number = Component.literal(String.valueOf(Mth.ceil(dummy.getHealth())));
        float x = small ? -width(number) / 2F : BAR_WIDTH / 2F + 4;
        state.labels.add(new TrainingDummyRenderState.Label(number, x, y, 1.5F, 1, WHITE, false));
    }

    private static void label(TrainingDummyRenderState state, Component text, float y, int color, boolean small) {
        float scale = small ? Math.min(1, (float) COLUMN / width(text)) : 1;
        state.labels.add(new TrainingDummyRenderState.Label(text, -width(text) * scale / 2, y, 0, scale, color, true));
    }

    private static int width(Component text) {
        return Minecraft.getInstance().font.width(text);
    }

    /**
     * Your hits on the left and what perks did on the right, moving up. Above the dummy they would leave the screen when you stand close.
     * A dummy alone has them beside it. Between other dummies they are in front of its body, half of its width for each.
     */
    private static void addNumbers(DummyClient.View view, TrainingDummyRenderState state, float now, boolean small) {
        view.numbers.removeIf(number -> now - number.start() >= DummyClient.NUMBER_TICKS);
        for (FloatingNumber number : view.numbers) {
            float age = Mth.clamp((now - number.start()) / DummyClient.NUMBER_TICKS, 0, 1);
            float alpha = age < 0.6F ? 1 : 1 - (age - 0.6F) / 0.4F;
            if (alpha < 0.05F) continue;
            Component text = Component.literal(number.text());
            float y = (state.labelHeight - Math.min(NUMBERS_HEIGHT, state.boundingBoxHeight / 2) - Math.min(1, state.lift)) / PIXEL - NUMBERS_RISE * age;
            float scale = number.big() ? 1.6F : 1.25F;
            float x;
            if (small) {
                scale = Math.min(number.big() ? 1.25F : 1, (COLUMN / 2F - 2) / width(text));
                x = 1;
                y += number.lane() * 9;
            } else {
                x = (state.dragon ? NUMBERS_X : Math.max(NUMBERS_X, state.boundingBoxWidth / 2 / PIXEL + 8)) + number.lane() * LANE_WIDTH;
            }
            if (!number.right()) x = -x - width(text) * scale; // ends at the dummy
            state.labels.add(new TrainingDummyRenderState.Label(text, x, y, small && !state.dragon ? inFront(state) - state.labelFront : 0, scale, ARGB.color(alpha, number.color()), true));
        }
    }

    // ---------------- Drawing ----------------

    /** Null = no dummy: then the mob is drawn in its place. */
    @Override
    protected RenderType getRenderType(TrainingDummyRenderState state, boolean visible, boolean transparent, boolean glowing) {
        return state.mob == null ? super.getRenderType(state, visible, transparent, glowing) : null;
    }

    @Override
    public void submit(TrainingDummyRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        if (state.mob != null) DummyLook.submit(state, entityRenderDispatcher, poseStack, collector, camera);
        if (state.labels.isEmpty() && state.health < 0 && state.speech.isEmpty()) return;
        poseStack.pushPose();
        poseStack.translate(0, state.labelHeight, 0);
        poseStack.rotate(camera.orientation); // always facing you
        poseStack.scale(PIXEL, -PIXEL, PIXEL);
        poseStack.translate(0, 0, state.labelFront);
        if (state.health >= 0) submitHealthBar(state, poseStack, collector);
        for (TrainingDummyRenderState.Label label : state.labels) {
            poseStack.pushPose();
            poseStack.translate(label.x(), label.y(), label.front());
            poseStack.scale(label.scale(), label.scale(), 1);
            collector.submitText(poseStack, 0, 0, label.text().getVisualOrderText(), !label.background(), Font.DisplayMode.NORMAL,
                    LightCoordsUtil.FULL_BRIGHT, label.color(), label.background() ? ARGB.color((int) (BACKGROUND_ALPHA * ARGB.alpha(label.color()) / 255F), 0) : 0, 0);
            poseStack.popPose();
        }
        if (!state.speech.isEmpty()) submitSpeech(state, poseStack, collector);
        poseStack.popPose();
    }

    private static void submitSpeech(TrainingDummyRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        Font font = Minecraft.getInstance().font;
        int width = state.speech.stream().mapToInt(font::width).max().orElse(0) + 2 * BUBBLE_BORDER;
        int height = state.speech.size() * BUBBLE_LINE + 2 * BUBBLE_BORDER - 2;
        float left = -width / 2F;
        float top = state.speechY - height;
        poseStack.pushPose();
        poseStack.translate(0, 0, state.speechFront);
        // The dark edge without its corners, the light part, and the tip that gets narrower.
        rectangle(poseStack, collector, left + 1, top, width - 2, height, 0, BUBBLE_EDGE);
        rectangle(poseStack, collector, left, top + 1, width, height - 2, 0, BUBBLE_EDGE);
        rectangle(poseStack, collector, left + 1, top + 1, width - 2, height - 2, 0.5F, BUBBLE_COLOR);
        for (int i = 0; i < BUBBLE_TIP; i++) {
            rectangle(poseStack, collector, i - BUBBLE_TIP, state.speechY + i, 2 * (BUBBLE_TIP - i), 1, 0, BUBBLE_EDGE);
            if (i < BUBBLE_TIP - 1) rectangle(poseStack, collector, i - BUBBLE_TIP + 1, state.speechY - 1 + i, 2 * (BUBBLE_TIP - 1 - i), 1, 1, BUBBLE_COLOR);
        }
        poseStack.translate(0, 0, 1.5F);
        for (int i = 0; i < state.speech.size(); i++) {
            FormattedCharSequence line = state.speech.get(i);
            collector.submitText(poseStack, -font.width(line) / 2F, top + BUBBLE_BORDER + i * BUBBLE_LINE, line, false, Font.DisplayMode.NORMAL,
                    LightCoordsUtil.FULL_BRIGHT, BUBBLE_TEXT, 0, 0);
        }
        poseStack.popPose();
    }

    private static void submitHealthBar(TrainingDummyRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        int width = state.healthBarWidth;
        float left = -width / 2F;
        rectangle(poseStack, collector, left, state.healthBarY, width, BAR_HEIGHT, 0, 0xFF1C1C1C);
        rectangle(poseStack, collector, left + 1, state.healthBarY + 1, width - 2, BAR_HEIGHT - 2, 0.5F, 0xFF555555);
        rectangle(poseStack, collector, left + 1, state.healthBarY + 1, (width - 2) * state.health, BAR_HEIGHT - 2, 1, 0xFFD8433A);
    }

    /** @param front a little closer to you, or two rectangles in the same place flicker */
    private static void rectangle(PoseStack poseStack, SubmitNodeCollector collector, float x, float y, float width, float height, float front, int color) {
        if (width <= 0) return;
        poseStack.pushPose();
        poseStack.translate(0, 0, front);
        collector.submitTextBackground(poseStack, x, y, x + width, y + height, color, Font.DisplayMode.NORMAL, LightCoordsUtil.FULL_BRIGHT);
        poseStack.popPose();
    }
}
