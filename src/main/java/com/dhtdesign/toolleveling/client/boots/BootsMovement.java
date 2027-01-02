package com.dhtdesign.toolleveling.client.boots;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.boots.BootsPerk;
import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.boots.BootsMovePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.ClientInput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForgeMod;

/**
 * The moving part of the boots perks Air Step (second jump) and Windrunner (dash, or a boost while gliding). The server's part is armor/boots/BootsMoves.
 *
 * Three things listen to the jump key in the air, and they share it like this:
 * - Air Step takes the first press after leaving the ground.
 * - Elytra (also the Elytra Flight card): the press after that opens it. When Air Step is off or used up, the first press does.
 * - Creative flight: two quick presses still switch it on or off. Air Step ignores a press that comes that quickly.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class BootsMovement {

    /** Minecraft's own limit: a second jump press within this many ticks switches creative flight. */
    private static final int DOUBLE_TAP_TICKS = 7;
    /** How long a dash takes. 5 ticks = a quarter of a second. */
    private static final int DASH_TICKS = 5;

    // ---------- Air Step ----------

    /** Was the jump key down in the last tick? */
    private static boolean jumpWasDown = false;
    /** Ticks since the jump key was last pressed. */
    private static int sinceJumpPress = DOUBLE_TAP_TICKS;
    /** One Air Step for each time you leave the ground. */
    private static boolean airStepUsed = false;
    /** True from an Air Step until you let go of the jump key: that press may not open the elytra as well. */
    private static boolean hideJump = false;

    // ---------- Windrunner ----------

    private static int dashTicks = 0;
    private static int dashCooldown = 0;
    private static Vec3 dashStep = Vec3.ZERO;
    /** What the dash leaves you with: the speed you had before it, in the direction of the dash. */
    private static Vec3 speedAfterDash = Vec3.ZERO;

    /** While gliding with an elytra, Windrunner pulls you along like a firework rocket for this many more ticks. */
    private static int glideBoostTicks = 0;

    /** Runs every tick, right after Minecraft reads the movement keys and before the player moves. */
    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        Player player = event.getEntity();
        ClientInput input = event.getInput();
        if (dashCooldown > 0) dashCooldown--;
        if (!ToolConfig.isLoaded()) return;
        handleAirStep(player, input);
        handleDash(player, input);
    }

    /** Not standing, swimming, climbing, riding, gliding or flying. */
    private static boolean isInAir(Player player) {
        return !hasLanded(player) && player.isAlive() && !player.isSpectator() && !player.isFallFlying()
                && !player.getAbilities().flying && !player.isAutoSpinAttack() && !player.hasEffect(MobEffects.LEVITATION);
    }

    /** Everything that gives you your Air Step back. */
    private static boolean hasLanded(Player player) {
        return player.onGround() || player.isInWater() || player.isInLava() || player.onClimbable() || player.isPassenger();
    }

    private static void handleAirStep(Player player, ClientInput input) {
        boolean jumpDown = input.keyPresses.jump();
        boolean pressed = jumpDown && !jumpWasDown;
        jumpWasDown = jumpDown;
        if (sinceJumpPress < DOUBLE_TAP_TICKS) sinceJumpPress++;
        boolean doubleTap = pressed && sinceJumpPress < DOUBLE_TAP_TICKS;
        if (pressed) sinceJumpPress = 0;

        boolean landed = hasLanded(player);
        if (landed) airStepUsed = false;
        if (!jumpDown || landed) hideJump = false;

        if (pressed && !airStepUsed && isInAir(player) && !(player.mayFly() && doubleTap)
                && BootsPerk.AIR_STEP.worksFor(player)) {
            airStepUsed = true;
            dashTicks = 0; // jumping out of a dash ends it
            player.jumpFromGround(); // a normal jump, so Lightfoot, Jump Boost and sprinting count
            ClientPacketDistributor.sendToServer(new BootsMovePayload(false));
            // With creative flight and no elytra, Minecraft has to see this press: it can be the first of the two quick ones.
            hideJump = !player.mayFly() || player.getAttributeValue(NeoForgeMod.GLIDING_FLIGHT) > 0;
        }
        if (hideJump) {
            Input keys = input.keyPresses;
            input.keyPresses = new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), false, keys.shift(), keys.sprint());
        }
    }

    private static void handleDash(Player player, ClientInput input) {
        boolean pressed = false;
        while (ClientEvents.WINDRUNNER_KEY.consumeClick()) pressed = true;
        if (pressed && dashTicks == 0 && BootsPerk.WINDRUNNER.worksFor(player)) startDash(player, input);
        handleGlideBoost(player);
        if (dashTicks == 0) return;

        if (!isInAir(player) || player.horizontalCollision) {
            dashTicks = 0;
            return;
        }
        dashTicks--;
        // The last tick only takes the speed away again. No height is lost during the dash.
        player.setDeltaMovement(dashTicks > 0 ? dashStep : speedAfterDash);
    }

    /** The same pull as Minecraft's firework rockets: every tick your speed goes halfway to 1.5 blocks per tick in the direction you look. */
    private static void handleGlideBoost(Player player) {
        if (!player.isFallFlying()) glideBoostTicks = 0;
        if (glideBoostTicks == 0) return;
        glideBoostTicks--;
        Vec3 look = player.getLookAngle();
        Vec3 speed = player.getDeltaMovement();
        player.setDeltaMovement(speed.add(look.scale(0.1)).add(look.scale(1.5).subtract(speed).scale(0.5)));
    }

    private static void startDash(Player player, ClientInput input) {
        boolean gliding = player.isFallFlying();
        if (!gliding && !isInAir(player)) {
            if (player.onGround()) message(player, "Windrunner only works in the air.");
            return;
        }
        if (dashCooldown > 0) {
            message(player, "Windrunner is ready in " + (dashCooldown + 19) / 20 + "s");
            return;
        }
        dashCooldown = ToolConfig.WINDRUNNER_COOLDOWN.get() * 20;
        ClientPacketDistributor.sendToServer(new BootsMovePayload(true));
        if (gliding) {
            glideBoostTicks = (int) Math.round(ToolConfig.WINDRUNNER_GLIDE_BOOST_TIME.get() * 20);
            return;
        }
        // The direction of your movement keys, or straight ahead when you press none. x = left, y = forward.
        Vec2 keys = input.getMoveVector();
        if (keys.lengthSquared() < 1.0E-4f) keys = new Vec2(0, 1);
        float angle = player.getYRot() * Mth.DEG_TO_RAD;
        Vec3 direction = new Vec3(keys.x * Mth.cos(angle) - keys.y * Mth.sin(angle), 0,
                keys.y * Mth.cos(angle) + keys.x * Mth.sin(angle)).normalize();

        dashStep = direction.scale(ToolConfig.WINDRUNNER_DISTANCE.get() / DASH_TICKS);
        speedAfterDash = direction.scale(player.getDeltaMovement().horizontalDistance());
        dashTicks = DASH_TICKS + 1; // and one to slow down
    }

    private static void message(Player player, String text) {
        player.sendOverlayMessage(Component.literal(text).withStyle(ChatFormatting.GRAY));
    }
}
