package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.client.toolbelt.ToolBeltClient;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/**
 * While the custom pose has its two panels, you walk and look around as usual. Minecraft lets go of all keys when a window is open, so the keys are
 * read here. The hotbar and your hand are hidden, or they would be in front of the dummy.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public final class DummyWalk {

    /** How far the player turns for one step of the mouse, from Minecraft's own MouseHandler. */
    private static final double SENSITIVITY = 0.6;
    private static final double LEAST_SENSITIVITY = 0.2;

    /** Minecraft's protected movement direction. Looked up on first use. */
    private static Field moveVector;

    private DummyWalk() {
    }

    private static boolean isOpen() {
        return Minecraft.getInstance().gui.screen() instanceof TrainingDummyScreen screen && screen.isSplit();
    }

    // ---------------- Walking ----------------

    /** First, so that perks of the boots see the keys too. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.getInstance().player || !isOpen()) return;
        Options options = Minecraft.getInstance().options;
        Input keys = new Input(held(options.keyUp), held(options.keyDown), held(options.keyLeft), held(options.keyRight),
                held(options.keyJump), held(options.keyShift), held(options.keySprint));
        event.getInput().keyPresses = keys;
        setDirection(event.getInput(), new Vec2(direction(keys.left(), keys.right()), direction(keys.forward(), keys.backward())).normalized());
    }

    private static boolean held(KeyMapping key) {
        return ToolBeltClient.isHeld(key);
    }

    private static float direction(boolean more, boolean less) {
        return more == less ? 0 : more ? 1 : -1;
    }

    private static void setDirection(ClientInput input, Vec2 direction) {
        try {
            if (moveVector == null) moveVector = ObfuscationReflectionHelper.findField(ClientInput.class, "moveVector");
            moveVector.set(input, direction); // Minecraft works it out again every tick
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Can't walk while the custom pose is open", e);
        }
    }

    /** These keys only walk. Without this, a jump would also press the button you clicked last. */
    static boolean isWalkingKey(KeyEvent event) {
        Options options = Minecraft.getInstance().options;
        return Stream.of(options.keyUp, options.keyDown, options.keyLeft, options.keyRight, options.keyJump, options.keyShift, options.keySprint)
                .anyMatch(key -> key.matches(event));
    }

    // ---------------- Looking ----------------

    /** As far as the mouse turns you without a window. The distances are in pixels of the window. */
    static void look(double x, double y) {
        Minecraft game = Minecraft.getInstance();
        if (game.player == null) return;
        double pixels = (double) game.getWindow().getScreenWidth() / game.getWindow().getGuiScaledWidth();
        double sensitivity = game.options.sensitivity().get() * SENSITIVITY + LEAST_SENSITIVITY;
        double turn = pixels * sensitivity * sensitivity * sensitivity * 8;
        game.player.turn(game.options.invertMouseX().get() ? -x * turn : x * turn, game.options.invertMouseY().get() ? -y * turn : y * turn);
    }

    /** @param aside how far right of the middle of the screen the dummy should be, as a share of half the screen's height */
    static void lookAt(Vec3 place, double aside) {
        Minecraft game = Minecraft.getInstance();
        LocalPlayer player = game.player;
        if (player == null) return;
        Vec3 way = place.subtract(player.getEyePosition());
        double turned = Math.atan(aside * Math.tan(Math.toRadians(game.options.fov().get()) / 2));
        float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z) - turned);
        float pitch = (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()));
        player.setYRot(player.getYRot() + Mth.wrapDegrees(yaw - player.getYRot()));
        player.setXRot(pitch);
    }

    // ---------------- Nothing in front of the dummy ----------------

    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Pre event) {
        if (isOpen()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        if (isOpen()) event.setCanceled(true);
    }
}
