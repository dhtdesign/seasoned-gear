package com.dhtdesign.toolleveling.armor.helmet;

import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Leveling helmet. Gets the shared armor rules from ArmorPiece / ArmorEvents, plus its own perks:
 * - Level 15: your breath lasts longer underwater. Uses the same attribute as Respiration, so the two add up.
 * - Level 30: Night Vision, switched with the Night Vision key (B). The setting is stored on the helmet.
 *   It only changes what the wearer sees (see client/helmet/NightVisionClient) and isn't a potion effect,
 *   so it never flickers and never touches a real Night Vision potion.
 * - Level 50: immune to Blindness and Darkness.
 */
@EventBusSubscriber(modid = "toolleveling")
public class Helmet extends ArmorPiece {

    public static final Helmet INSTANCE = new Helmet();

    /** The id of the breath bonus (StatsTooltip hides its text line, the Ctrl text explains it). */
    public static final Identifier BREATH_ID = Identifier.fromNamespaceAndPath("toolleveling", "helmet_breath");

    private static final List<Item> TIERS = List.of(
            Items.LEATHER_HELMET, Items.COPPER_HELMET, Items.IRON_HELMET, Items.DIAMOND_HELMET, Items.NETHERITE_HELMET);

    @Override
    public List<Item> tiers() {
        return TIERS;
    }

    @Override
    public EquipmentSlot slot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public String name() {
        return "helmet";
    }

    // ---------- Level 15: longer breath ----------

    private boolean hasBreath(ItemStack stack) {
        return unlocked(stack, ToolConfig.HELMET_BREATH_LEVEL.get()) && ToolConfig.HELMET_BREATH_BONUS.get() > 0;
    }

    /** ArmorEvents only calls this while the helmet isn't broken. */
    @Override
    public void addSpecialModifiers(ItemAttributeModifierEvent event, ItemStack stack, ToolProgress progress) {
        if (!hasBreath(stack)) return;
        event.addModifier(Attributes.OXYGEN_BONUS,
                new AttributeModifier(BREATH_ID, ToolConfig.HELMET_BREATH_BONUS.get(), AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.HEAD);
    }

    // ---------- Level 30: Night Vision ----------

    /** Unlocked on this helmet and allowed by the config. */
    public boolean hasNightVision(ItemStack stack) {
        return unlocked(stack, ToolConfig.HELMET_NIGHT_VISION_LEVEL.get()) && ToolConfig.NIGHT_VISION_ENABLED.get();
    }

    /** Is the player wearing a helmet with Night Vision, not broken and switched on? */
    public static boolean nightVisionActive(Player player) {
        ItemStack worn = player.getItemBySlot(EquipmentSlot.HEAD);
        return INSTANCE.hasNightVision(worn) && !ToolProgression.isBroken(worn)
                && !ToolProgression.getProgress(worn).abilityOff();
    }

    /** Called by the Night Vision key (see ToggleNightVisionPayload): turns it on/off on the worn helmet. */
    public static void toggleNightVision(ServerPlayer player) {
        toggleNightVision(player, player.getItemBySlot(EquipmentSlot.HEAD));
    }

    /** Called from the Tool Settings screen: the helmet in your hand, or the worn one when that hand is empty. */
    public static void toggleNightVisionSetting(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        toggleNightVision(player, held.isEmpty() ? player.getItemBySlot(EquipmentSlot.HEAD) : held);
    }

    private static void toggleNightVision(ServerPlayer player, ItemStack helmet) {
        if (!ToolConfig.NIGHT_VISION_ENABLED.get()) {
            player.sendSystemMessage(Component.literal("Helmet Night Vision is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (!INSTANCE.hasNightVision(helmet)) {
            player.sendSystemMessage(Component.literal("Wear a helmet of level " + ToolConfig.HELMET_NIGHT_VISION_LEVEL.get()
                    + " or higher to use Night Vision.").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        ToolProgress progress = ToolProgression.getProgress(helmet);
        boolean nowOff = !progress.abilityOff();
        helmet.set(ModComponents.TOOL_PROGRESS.get(), progress.withAbilityOff(nowOff));
        player.sendSystemMessage(Component.literal("Night Vision: " + (nowOff ? "OFF" : "ON"))
                .withStyle(nowOff ? ChatFormatting.RED : ChatFormatting.GREEN), true);
    }

    // ---------- Level 50: immune to Blindness and Darkness ----------

    private static boolean isImmune(Player player) {
        return ToolConfig.isLoaded() && ToolConfig.HELMET_IMMUNITY_ENABLED.get()
                && INSTANCE.perkWorks(player, ToolConfig.HELMET_IMMUNITY_LEVEL.get());
    }

    /** New Blindness or Darkness never starts. */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof Player player) || event.getEffectInstance() == null) return;
        Holder<MobEffect> effect = event.getEffectInstance().getEffect();
        if (!effect.equals(MobEffects.BLINDNESS) && !effect.equals(MobEffects.DARKNESS)) return;
        if (isImmune(player)) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** Blindness or Darkness you already had ends when you put the helmet on (or when it reaches the level). */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        boolean blind = player.hasEffect(MobEffects.BLINDNESS);
        boolean dark = player.hasEffect(MobEffects.DARKNESS);
        if ((!blind && !dark) || !isImmune(player)) return;
        if (blind) player.removeEffect(MobEffects.BLINDNESS);
        if (dark) player.removeEffect(MobEffects.DARKNESS);
    }

    // ---------- Texts ----------

    /** Night Vision is not here: it has a switch. */
    @Override
    public List<PassivePerk> passivePerks() {
        return List.of(
                new PassivePerk("Longer Breath", "helmet_breath", ToolConfig.HELMET_BREATH_LEVEL.get(), ToolConfig.HELMET_BREATH_BONUS.get() > 0,
                        "your breath lasts " + ToolProgression.percent(ToolConfig.HELMET_BREATH_BONUS.get()) + " longer underwater"),
                new PassivePerk("Clear Sight", "clear_sight", ToolConfig.HELMET_IMMUNITY_LEVEL.get(), ToolConfig.HELMET_IMMUNITY_ENABLED.get(),
                        "immune to Blindness and Darkness"));
    }

    @Override
    public void addPerkIcons(ItemStack stack, BiConsumer<String, String> icons) {
        if (hasBreath(stack)) icons.accept("helmet_breath", "+" + ToolProgression.percent(ToolConfig.HELMET_BREATH_BONUS.get()));
        if (hasNightVision(stack)) {
            icons.accept(ToolProgression.getProgress(stack).abilityOff() ? "night_vision_off" : "night_vision_on", "");
        }
        if (unlocked(stack, ToolConfig.HELMET_IMMUNITY_LEVEL.get()) && ToolConfig.HELMET_IMMUNITY_ENABLED.get()) {
            icons.accept("clear_sight", "");
        }
    }

    @Override
    public void addSpecialTooltip(ItemStack stack, ToolProgress progress, List<Component> lines) {
        if (hasBreath(stack)) {
            lines.add(Component.literal("Longer Breath: lasts " + Math.round(ToolConfig.HELMET_BREATH_BONUS.get() * 100)
                    + "% longer underwater").withStyle(ChatFormatting.GREEN));
        }
        if (hasNightVision(stack)) {
            boolean off = progress.abilityOff();
            lines.add(Component.literal("Night Vision " + (off ? "(OFF)" : "(ON)") + " - press ")
                    .append(Component.keybind("key.toolleveling.toggle_night_vision"))
                    .append(" while wearing it to switch")
                    .withStyle(off ? ChatFormatting.DARK_GRAY : ChatFormatting.GREEN));
        }
        if (unlocked(stack, ToolConfig.HELMET_IMMUNITY_LEVEL.get()) && ToolConfig.HELMET_IMMUNITY_ENABLED.get()) {
            lines.add(Component.literal("Clear Sight: immune to Blindness and Darkness").withStyle(ChatFormatting.GREEN));
        }
    }

    @Override
    public String specialLevelUpMessage(ItemStack stack, int oldLevel, int newLevel) {
        String message = "";
        if (hasBreath(stack) && justReached(ToolConfig.HELMET_BREATH_LEVEL.get(), oldLevel, newLevel)) {
            message += " Longer breath underwater!";
        }
        if (hasNightVision(stack) && justReached(ToolConfig.HELMET_NIGHT_VISION_LEVEL.get(), oldLevel, newLevel)) {
            message += " Night Vision unlocked! (Night Vision key to toggle)";
        }
        if (ToolConfig.HELMET_IMMUNITY_ENABLED.get()
                && justReached(ToolConfig.HELMET_IMMUNITY_LEVEL.get(), oldLevel, newLevel)) {
            message += " Immune to Blindness and Darkness!";
        }
        return message;
    }
}
