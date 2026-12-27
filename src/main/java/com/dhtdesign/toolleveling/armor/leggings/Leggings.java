package com.dhtdesign.toolleveling.armor.leggings;

import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.StatAwardEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Leveling leggings. Gets the shared armor rules from ArmorPiece / ArmorEvents, plus its own perks:
 * - Level 5: Quick Climb, you climb ladders and vines faster (the climbing is in client/leggings/QuickClimb).
 * - Level 15: sprinting and sprint-jumping cost less hunger.
 * - Level 30: Swift Stride, you move faster. With a switch.
 * - Level 40: Quick Recovery, Slowness and Weakness end sooner (see ShorterEffects).
 * - Level 50: cobwebs, soul sand, honey, sweet berry bushes and powder snow slow you less.
 */
@EventBusSubscriber(modid = "toolleveling")
public class Leggings extends ArmorPiece {

    public static final Leggings INSTANCE = new Leggings();

    /** The ids of our attribute bonuses (StatsTooltip hides their text lines, the Ctrl text explains them). */
    public static final Identifier SPEED_ID = Identifier.fromNamespaceAndPath("toolleveling", "leggings_speed");
    public static final Identifier SLOWDOWN_ID = Identifier.fromNamespaceAndPath("toolleveling", "leggings_slowdown");

    /** Its icon has no "_on" in the name: it is older than the switch. */
    public static final SwitchPerk SWIFT_STRIDE = new SwitchPerk("Swift Stride", "leggings_speed", ModComponents.SWIFT_STRIDE,
            ToolConfig.LEGGINGS_SPEED_LEVEL, () -> ToolConfig.LEGGINGS_SPEED_BONUS.get() > 0,
            () -> "+" + ToolProgression.percent(ToolConfig.LEGGINGS_SPEED_BONUS.get()) + " movement speed");

    /** What Minecraft charges: hunger exhaustion per centimeter sprinted, and per sprint-jump. */
    private static final float SPRINT_COST_PER_CM = 0.001f;
    private static final float SPRINT_JUMP_COST = 0.2f;

    private static final List<Item> TIERS = List.of(
            Items.LEATHER_LEGGINGS, Items.COPPER_LEGGINGS, Items.IRON_LEGGINGS, Items.DIAMOND_LEGGINGS, Items.NETHERITE_LEGGINGS);

    @Override
    public List<Item> tiers() {
        return TIERS;
    }

    @Override
    public EquipmentSlot slot() {
        return EquipmentSlot.LEGS;
    }

    @Override
    public String name() {
        return "leggings";
    }

    @Override
    public List<SwitchPerk> switchPerks() {
        return List.of(SWIFT_STRIDE);
    }

    // ---------- Level 5: Quick Climb ----------

    private static boolean quickClimbAllowed() {
        return ToolConfig.QUICK_CLIMB_ENABLED.get() && ToolConfig.QUICK_CLIMB_BONUS.get() > 0;
    }

    /** Is the player wearing leggings with Quick Climb, not broken? */
    public static boolean hasQuickClimb(Player player) {
        return quickClimbAllowed() && INSTANCE.perkWorks(player, ToolConfig.QUICK_CLIMB_LEVEL.get());
    }

    // ---------- Level 40: Quick Recovery ----------

    private static boolean quickRecoveryAllowed() {
        return ToolConfig.QUICK_RECOVERY_ENABLED.get() && ToolConfig.QUICK_RECOVERY_REDUCTION.get() > 0;
    }

    /** Is the player wearing leggings with Quick Recovery, not broken? */
    public static boolean hasQuickRecovery(Player player) {
        return quickRecoveryAllowed() && INSTANCE.perkWorks(player, ToolConfig.QUICK_RECOVERY_LEVEL.get());
    }

    // ---------- Level 15: cheaper sprinting ----------

    /**
     * Minecraft counts sprinted distance and jumps for the statistics screen right before it charges the hunger for them.
     * That is the moment we give part of that hunger back, so it always matches what is charged.
     */
    @SubscribeEvent
    public static void onStatAward(StatAwardEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isSprinting()) return;
        float charged;
        if (event.getStat().equals(Stats.CUSTOM.get(Stats.SPRINT_ONE_CM))) {
            charged = event.getValue() * SPRINT_COST_PER_CM;
        } else if (event.getStat().equals(Stats.CUSTOM.get(Stats.JUMP))) {
            charged = SPRINT_JUMP_COST;
        } else {
            return;
        }
        if (!ToolConfig.isLoaded() || !INSTANCE.perkWorks(player, ToolConfig.LEGGINGS_SPRINT_LEVEL.get())) return;
        player.causeFoodExhaustion(-charged * ToolConfig.LEGGINGS_SPRINT_SAVING.get().floatValue());
    }

    // ---------- Level 30: faster, level 50: soul sand and honey ----------

    /** ArmorEvents only calls this while the leggings aren't broken. */
    @Override
    public void addSpecialModifiers(ItemAttributeModifierEvent event, ItemStack stack, ToolProgress progress) {
        double speed = ToolConfig.LEGGINGS_SPEED_BONUS.get();
        if (speed > 0 && isOn(stack, SWIFT_STRIDE)) {
            event.addModifier(Attributes.MOVEMENT_SPEED,
                    new AttributeModifier(SPEED_ID, speed, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                    EquipmentSlotGroup.LEGS);
        }
        // Soul sand and honey: Minecraft's own attribute for this (Soul Speed uses it too). 0 = full slowdown, 1 = none.
        double reduction = ToolConfig.LEGGINGS_SLOWDOWN_REDUCTION.get();
        if (reduction > 0 && unlocked(stack, ToolConfig.LEGGINGS_SLOWDOWN_LEVEL.get())) {
            event.addModifier(Attributes.MOVEMENT_EFFICIENCY,
                    new AttributeModifier(SLOWDOWN_ID, reduction, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.LEGS);
        }
    }

    // ---------- Level 50: cobwebs, sweet berry bushes and powder snow ----------

    /**
     * These blocks set a "stuck" speed on you every tick, which counts for your next step. After the tick we replace it
     * with a weaker one. This runs on the client and the server, so both agree on where you are.
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!ToolConfig.isLoaded() || player.isSpectator() || player.isPassenger() || player.getAbilities().flying) return;
        double reduction = ToolConfig.LEGGINGS_SLOWDOWN_REDUCTION.get();
        if (reduction <= 0 || !INSTANCE.perkWorks(player, ToolConfig.LEGGINGS_SLOWDOWN_LEVEL.get())) return;

        BlockState slowest = null;
        Vec3 slowestSpeed = null;
        AABB box = player.getBoundingBox().deflate(1.0E-5);
        for (BlockPos pos : BlockPos.betweenClosed(box)) {
            BlockState state = player.level().getBlockState(pos);
            Vec3 speed = stuckSpeed(player, state);
            if (speed != null && (slowestSpeed == null || speed.x < slowestSpeed.x)) {
                slowest = state;
                slowestSpeed = speed;
            }
        }
        if (slowest == null) return;
        // Vec3.ZERO is how Minecraft says "not stuck".
        player.makeStuckInBlock(slowest, reduction >= 1 ? Vec3.ZERO : new Vec3(
                ease(slowestSpeed.x, reduction), ease(slowestSpeed.y, reduction), ease(slowestSpeed.z, reduction)));
    }

    /** The speed Minecraft gives you inside this block (1 = normal), or null if it doesn't slow you. */
    private static Vec3 stuckSpeed(Player player, BlockState state) {
        if (state.getBlock() instanceof WebBlock) {
            return player.hasEffect(MobEffects.WEAVING) ? new Vec3(0.5, 0.25, 0.5) : new Vec3(0.25, 0.05, 0.25);
        }
        if (state.getBlock() instanceof SweetBerryBushBlock) return new Vec3(0.8, 0.75, 0.8);
        // Powder snow only slows you when your feet are in it.
        if (state.getBlock() instanceof PowderSnowBlock && player.getInBlockState().is(state.getBlock())) {
            return new Vec3(0.9, 1.5, 0.9);
        }
        return null;
    }

    /** Takes away part of the slowdown: 0.25 with a reduction of 0.5 becomes 0.625. Speeds above 1 stay as they are. */
    private static double ease(double speed, double reduction) {
        return speed >= 1 ? speed : speed + (1 - speed) * reduction;
    }

    // ---------- Texts ----------

    /** Swift Stride is not here: it has a switch. */
    @Override
    public List<PassivePerk> passivePerks() {
        return List.of(
                new PassivePerk("Quick Climb", "quick_climb", ToolConfig.QUICK_CLIMB_LEVEL.get(), quickClimbAllowed(), quickClimbText()),
                new PassivePerk("Light Sprint", "sprint_hunger", ToolConfig.LEGGINGS_SPRINT_LEVEL.get(), ToolConfig.LEGGINGS_SPRINT_SAVING.get() > 0,
                        "sprinting costs " + ToolProgression.percent(ToolConfig.LEGGINGS_SPRINT_SAVING.get()) + " less hunger"),
                new PassivePerk("Quick Recovery", "quick_recovery", ToolConfig.QUICK_RECOVERY_LEVEL.get(), quickRecoveryAllowed(), quickRecoveryText()),
                new PassivePerk("Unhindered", "slowdown", ToolConfig.LEGGINGS_SLOWDOWN_LEVEL.get(), ToolConfig.LEGGINGS_SLOWDOWN_REDUCTION.get() > 0,
                        "cobwebs, soul sand and similar blocks slow you " + ToolProgression.percent(ToolConfig.LEGGINGS_SLOWDOWN_REDUCTION.get()) + " less"));
    }

    private static String quickClimbText() {
        return "climb ladders and vines " + ToolProgression.percent(ToolConfig.QUICK_CLIMB_BONUS.get()) + " faster";
    }

    private static String quickRecoveryText() {
        return "Slowness and Weakness end " + ToolProgression.percent(ToolConfig.QUICK_RECOVERY_REDUCTION.get()) + " sooner";
    }

    @Override
    public void addPerkIcons(ItemStack stack, BiConsumer<String, String> icons) {
        if (quickClimbAllowed() && unlocked(stack, ToolConfig.QUICK_CLIMB_LEVEL.get())) icons.accept("quick_climb", "");
        if (ToolConfig.LEGGINGS_SPRINT_SAVING.get() > 0 && unlocked(stack, ToolConfig.LEGGINGS_SPRINT_LEVEL.get())) {
            icons.accept("sprint_hunger", "-" + ToolProgression.percent(ToolConfig.LEGGINGS_SPRINT_SAVING.get()));
        }
        if (isUnlocked(stack, SWIFT_STRIDE)) icons.accept(isOn(stack, SWIFT_STRIDE) ? "leggings_speed" : "leggings_speed_off", "");
        if (quickRecoveryAllowed() && unlocked(stack, ToolConfig.QUICK_RECOVERY_LEVEL.get())) icons.accept("quick_recovery", "");
        if (ToolConfig.LEGGINGS_SLOWDOWN_REDUCTION.get() > 0 && unlocked(stack, ToolConfig.LEGGINGS_SLOWDOWN_LEVEL.get())) {
            icons.accept("slowdown", "-" + ToolProgression.percent(ToolConfig.LEGGINGS_SLOWDOWN_REDUCTION.get()));
        }
    }

    @Override
    public void addSpecialTooltip(ItemStack stack, ToolProgress progress, List<Component> lines) {
        if (quickClimbAllowed() && unlocked(stack, ToolConfig.QUICK_CLIMB_LEVEL.get())) {
            lines.add(Component.literal("Quick Climb: " + quickClimbText()).withStyle(ChatFormatting.GREEN));
        }
        if (ToolConfig.LEGGINGS_SPRINT_SAVING.get() > 0 && unlocked(stack, ToolConfig.LEGGINGS_SPRINT_LEVEL.get())) {
            lines.add(Component.literal("Light Sprint: sprinting costs " + Math.round(ToolConfig.LEGGINGS_SPRINT_SAVING.get() * 100)
                    + "% less hunger").withStyle(ChatFormatting.GREEN));
        }
        addLine(stack, SWIFT_STRIDE, lines);
        if (quickRecoveryAllowed() && unlocked(stack, ToolConfig.QUICK_RECOVERY_LEVEL.get())) {
            lines.add(Component.literal("Quick Recovery: " + quickRecoveryText()).withStyle(ChatFormatting.GREEN));
        }
        if (ToolConfig.LEGGINGS_SLOWDOWN_REDUCTION.get() > 0 && unlocked(stack, ToolConfig.LEGGINGS_SLOWDOWN_LEVEL.get())) {
            lines.add(Component.literal("Unhindered: cobwebs, soul sand and similar blocks slow you "
                    + Math.round(ToolConfig.LEGGINGS_SLOWDOWN_REDUCTION.get() * 100) + "% less").withStyle(ChatFormatting.GREEN));
        }
    }

    @Override
    public String specialLevelUpMessage(ItemStack stack, int oldLevel, int newLevel) {
        String message = "";
        if (quickClimbAllowed() && justReached(ToolConfig.QUICK_CLIMB_LEVEL.get(), oldLevel, newLevel)) {
            message += " Quick Climb unlocked!";
        }
        if (ToolConfig.LEGGINGS_SPRINT_SAVING.get() > 0
                && justReached(ToolConfig.LEGGINGS_SPRINT_LEVEL.get(), oldLevel, newLevel)) {
            message += " Sprinting costs less hunger!";
        }
        if (ToolConfig.LEGGINGS_SPEED_BONUS.get() > 0
                && justReached(ToolConfig.LEGGINGS_SPEED_LEVEL.get(), oldLevel, newLevel)) {
            message += " Movement speed increased!";
        }
        if (quickRecoveryAllowed() && justReached(ToolConfig.QUICK_RECOVERY_LEVEL.get(), oldLevel, newLevel)) {
            message += " Quick Recovery unlocked!";
        }
        if (ToolConfig.LEGGINGS_SLOWDOWN_REDUCTION.get() > 0
                && justReached(ToolConfig.LEGGINGS_SLOWDOWN_LEVEL.get(), oldLevel, newLevel)) {
            message += " Cobwebs and soul sand slow you less!";
        }
        return message;
    }
}
