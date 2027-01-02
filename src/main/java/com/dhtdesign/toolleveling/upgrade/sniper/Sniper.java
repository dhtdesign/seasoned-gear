package com.dhtdesign.toolleveling.upgrade.sniper;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Sniper card (any crossbow):
 * - Arrows fly in a straight line to the crosshair: no drop, and none of the small random spread crossbows have.
 * - The mouse buttons of a loaded crossbow in the main hand work like in a shooter: hold right-click to zoom in like a
 *   spyglass, left-click to shoot, zoomed in or not (see client/sniper/SniperZoom). Right-click loads it, as always.
 *   In the offhand it keeps Minecraft's own buttons: right-click shoots.
 * - On a crossbow with Multishot only one of the two works, chosen in Tool Settings (Sniper at first). The enchantment stays
 *   on the crossbow: while Sniper is chosen, Minecraft is told that its level is 0.
 * Arrows still slow down like normal ones. Once an arrow is slow (after about 200 blocks, in water, after hitting something)
 * it falls again, or it would hang in the air forever.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class Sniper {

    /** Marks our arrows. Saved with the arrow, so it also works after the world was closed while one was flying. */
    private static final String ARROW_TAG = "toolleveling.sniper";

    /** Below this speed (blocks per tick) an arrow falls again. A fresh crossbow arrow does 3.15. */
    private static final double FALL_SPEED = 1.0;

    /** How far to look for the block under the crosshair. */
    private static final double AIM_RANGE = 128.0;

    /** Any crossbow, also from other mods. */
    public static boolean fits(ItemStack stack) {
        return stack.getItem() instanceof CrossbowItem;
    }

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.SNIPER.get());
    }

    /** Puts the card on a crossbow (smithing table). */
    public static void install(ItemStack stack) {
        stack.set(ModComponents.SNIPER.get(), Unit.INSTANCE);
        keepOneArrow(stack);
    }

    /** The Card Station takes the card off. */
    public static void takeOff(ItemStack stack) {
        stack.remove(ModComponents.SNIPER.get());
        stack.remove(ModComponents.MULTISHOT_CHOSEN.get());
    }

    /** True if Sniper works right now: the card is there, not turned off in the config, and Multishot isn't chosen instead. */
    public static boolean isActive(ItemStack stack) {
        return hasUpgrade(stack) && ToolConfig.isLoaded() && ToolConfig.SNIPER_ENABLED.get() && !usesMultishot(stack);
    }

    // ---------------- Left-click shoots, right-click zooms ----------------

    /** A loaded crossbow with an active Sniper card in the main hand: the mouse buttons zoom and shoot now. */
    public static boolean isReady(Player player) {
        ItemStack held = player.getMainHandItem();
        return fits(held) && isActive(held) && CrossbowItem.isCharged(held) && !player.isUsingItem() && !player.isSpectator();
    }

    /**
     * Right-click with a loaded crossbow must not shoot. Runs on the client and the server. Doors, chests and
     * villagers were already tried before this, so those still open. CONSUME = done, don't try the offhand item either.
     */
    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !isReady(event.getEntity())) return;
        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
    }

    /** Left-click, sent by the client (SniperShotPayload): shoots the way Minecraft's right-click does. */
    public static void shoot(ServerPlayer player, float yRot, float xRot, boolean scoped) {
        if (!player.isAlive() || !isReady(player) || !Float.isFinite(yRot) || !Float.isFinite(xRot)) return;
        ItemStack crossbow = player.getMainHandItem();
        if (player.getCooldowns().isOnCooldown(crossbow)) return;
        boolean bolt = SpecialBolts.hasLoaded(crossbow);
        if (bolt && !scoped) {
            SpecialBolts.warn(player);
            return;
        }
        player.resetLastActionTime();
        player.absSnapRotationTo(Mth.wrapDegrees(yRot), Mth.wrapDegrees(xRot));
        if (bolt) SpecialBolts.scopedShot(player, () -> crossbow.use(player.level(), player, InteractionHand.MAIN_HAND));
        else crossbow.use(player.level(), player, InteractionHand.MAIN_HAND); // loaded, so this shoots
    }

    // ---------------- Sniper or Multishot ----------------

    /** Is Multishot on the item? Looks at the item itself, so also true while Sniper keeps it from working. */
    private static boolean hasMultishot(ItemStack stack) {
        return stack.getTagEnchantments().keySet().stream().anyMatch(enchant -> enchant.is(Enchantments.MULTISHOT));
    }

    /** True if the player chose Multishot. Without the enchantment that choice means nothing, and Sniper works. */
    private static boolean usesMultishot(ItemStack stack) {
        return stack.has(ModComponents.MULTISHOT_CHOSEN.get()) && hasMultishot(stack);
    }

    /** True if there is something to choose: the card and Multishot are both on this crossbow. */
    public static boolean canSwitch(ItemStack stack) {
        return hasUpgrade(stack) && ToolConfig.isLoaded() && ToolConfig.SNIPER_ENABLED.get() && hasMultishot(stack);
    }

    /** While Sniper is active, Multishot has no effect. */
    @SubscribeEvent
    public static void onEnchantmentLevel(GetEnchantmentLevelEvent event) {
        if (!event.isTargetting(Enchantments.MULTISHOT)) return;
        if (!(event.getStack() instanceof ItemStack stack) || !isActive(stack)) return;
        event.getEnchantments().removeIf(enchant -> enchant.is(Enchantments.MULTISHOT));
    }

    /** Called from the Tool Settings screen: switches the held crossbow between Sniper and Multishot. */
    public static void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!canSwitch(stack)) return;
        if (usesMultishot(stack)) {
            stack.remove(ModComponents.MULTISHOT_CHOSEN.get());
            keepOneArrow(stack);
        } else {
            if (SpecialBolts.hasLoaded(stack)) {
                player.sendOverlayMessage(Component.translatable("toolleveling.sniper.bolt_switch_blocked").withStyle(ChatFormatting.RED));
                return;
            }
            stack.set(ModComponents.MULTISHOT_CHOSEN.get(), Unit.INSTANCE);
        }
        player.sendSystemMessage(Component.literal("Now using " + (isActive(stack) ? "Sniper" : "Multishot"))
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    /** Already loaded with three Multishot arrows: keep the first. The other two are free copies, so no arrows are lost. */
    private static void keepOneArrow(ItemStack stack) {
        ChargedProjectiles loaded = stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        if (loaded.size() > 1) stack.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(loaded.items().getFirst()));
    }

    /** Tooltip line for the one that isn't in use, like the Silk Touch / Fortune switch. */
    public static Component switchLine(ItemStack stack) {
        return Component.literal("Switch to: " + (isActive(stack) ? "Multishot" : "Sniper")).withStyle(ChatFormatting.DARK_PURPLE);
    }

    // ---------------- Straight arrows ----------------

    /** An arrow has just been shot, but nobody has seen it yet: point it exactly at the crosshair and take its gravity away. */
    @SubscribeEvent
    public static void onArrowShot(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow) || !(arrow.getOwner() instanceof ServerPlayer player)) return;
        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null || !fits(weapon) || !isActive(weapon)) return;
        if (!arrow.addTag(ARROW_TAG)) return; // already ours: it only went through a portal

        Vec3 direction = aim(player, arrow);
        arrow.shoot(direction.x, direction.y, direction.z, (float) arrow.getDeltaMovement().length(), 0.0F); // 0 = no random spread
        arrow.setNoGravity(true);
    }

    /** Arrows start a little below your eyes, so aim at the point under the crosshair, not just the same way as you look. */
    private static Vec3 aim(ServerPlayer player, AbstractArrow arrow) {
        Vec3 eyes = player.getEyePosition();
        Vec3 view = player.getViewVector(1.0F);
        Vec3 target = player.level().clip(new ClipContext(eyes, eyes.add(view.scale(AIM_RANGE)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        // Right in front of a wall that point is too close to aim at.
        if (target.distanceTo(eyes) < 2) return view;
        return target.subtract(arrow.position());
    }

    /** A slow arrow falls again (see the top of this file). */
    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow) || arrow.level().isClientSide() || !arrow.isNoGravity()) return;
        if (arrow.getDeltaMovement().lengthSqr() < FALL_SPEED * FALL_SPEED && arrow.entityTags().contains(ARROW_TAG)) {
            arrow.setNoGravity(false);
        }
    }

    /** Tooltip line on the card itself: it can also be found, so say where to look. */
    public static Component cardHint() {
        return Component.literal("Crafted, or found in Ancient City chests").withStyle(ChatFormatting.DARK_AQUA);
    }
}
