package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings.Preset;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * The tooltip of a Training Dummy that was set up before: who it looks like, whether it is a decoration, its pose, and a picture that turns.
 * A new dummy has nothing of this.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public final class DummyTooltip {

    private static final int WIDTH = 70;
    private static final int HEIGHT = 74;
    /** Where the floor of the picture starts, like in the window. */
    private static final int FLOOR = 59;
    /** One time around, in milliseconds. */
    private static final int TURN = 9000;
    /** After this long without a tooltip, in milliseconds, the next one starts from the front again. */
    private static final int PAUSE = 200;

    private static DummyPreview preview = new DummyPreview();
    private static DummySettings shown;
    private static long started;
    private static long lastDrawn;

    private DummyTooltip() {
    }

    @SubscribeEvent
    public static void registerPicture(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(Picture.class, PictureDrawing::new);
    }

    /** The picture keeps a dummy of the world it was drawn in. */
    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        preview = new DummyPreview();
        shown = null;
    }

    /** Right below the name. */
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        DummySettings settings = settings(event.getItemStack());
        if (settings == null) return;
        List<Component> tooltip = event.getToolTip();
        tooltip.addAll(Math.min(1, tooltip.size()), lines(settings));
    }

    /** Below all texts, also those of other mods. */
    @SubscribeEvent
    public static void onGather(RenderTooltipEvent.GatherComponents event) {
        DummySettings settings = settings(event.getItemStack());
        if (settings != null && !lines(settings).isEmpty()) event.getTooltipElements().add(Either.right(new Picture(settings, event.getItemStack().get(DataComponents.CUSTOM_NAME))));
    }

    /** Null for other items and for a dummy that nobody changed. */
    private static DummySettings settings(ItemStack stack) {
        return stack.get(ModComponents.TRAINING_DUMMY.get());
    }

    /** Empty if only things changed that say nothing about how it looks or how strong it is, such as who may use it. */
    static List<Component> lines(DummySettings settings) {
        List<Component> lines = new ArrayList<>();
        Preset preset = settings.preset();
        boolean wearsSet = !settings.worn().isEmpty() || preset != null && preset.isSet();
        boolean isPlayer = settings.player().isPresent();
        EntityType<?> mob = DummyPreview.mobOf(settings);
        if (isPlayer) lines.add(text("like_player", settings.player().get()).withStyle(ChatFormatting.AQUA));
        else if (mob != null || wearsSet) lines.add(text("like_mob", (mob == null ? EntityTypes.ZOMBIE : mob).getDescription()).withStyle(ChatFormatting.AQUA));

        if (wearsSet) {
            gray(lines, text("tooltip.armor", text("preset." + (preset == null ? "custom" : preset.key))));
        } else if (preset == null && (mob == null || isPlayer) && settings.armor() + settings.toughness() > 0) {
            gray(lines, text("armor_toughness", TrainingDummyScreen.shorten(settings.armor()), TrainingDummyScreen.shorten(settings.toughness())));
        }
        if (settings.decoration()) {
            gray(lines, settings.size() == DummySettings.DEFAULT.size() ? text("decoration") : text("tooltip.decoration_size", settings.size()));
            if (isPlayer && settings.lookLikeMob()) gray(lines, text("tooltip.pose", text("pose." + settings.shownPose().getSerializedName())));
        } else if (settings.simulated()) {
            gray(lines, text("tooltip.health", settings.health()));
        } else if (!lines.isEmpty()) {
            gray(lines, text("tooltip.unlimited"));
        }
        return lines;
    }

    private static void gray(List<Component> lines, MutableComponent line) {
        lines.add(line.withStyle(ChatFormatting.GRAY));
    }

    private static MutableComponent text(String key, Object... values) {
        return Component.translatable("toolleveling.training_dummy." + key, values);
    }

    private record Picture(DummySettings settings, Component name) implements TooltipComponent {}

    private record PictureDrawing(Picture picture) implements ClientTooltipComponent {

        @Override
        public int getHeight(Font font) {
            return HEIGHT + 3;
        }

        @Override
        public int getWidth(Font font) {
            return WIDTH;
        }

        @Override
        public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
            y++;
            Steel.rect(graphics, x, y, WIDTH, HEIGHT, Steel.OUTLINE);
            Steel.rect(graphics, x + 1, y + 1, WIDTH - 2, HEIGHT - 2, Steel.DARKER);
            Steel.rect(graphics, x + 1, y + FLOOR, WIDTH - 2, HEIGHT - FLOOR - 1, Steel.DARK);
            Steel.rect(graphics, x + 1, y + FLOOR, WIDTH - 2, 1, Steel.SLOT_LOW);
            if (Minecraft.getInstance().level == null) return;
            long now = Util.getMillis();
            if (now - lastDrawn > PAUSE || !picture.settings.equals(shown)) started = now;
            lastDrawn = now;
            shown = picture.settings;
            preview.setName(picture.name);
            preview.drawTurning(graphics, Minecraft.getInstance().level, shown, now - started, (now - started) % TURN * 360F / TURN, x + 1, y + 1, WIDTH - 2, HEIGHT - 2);
        }
    }
}
