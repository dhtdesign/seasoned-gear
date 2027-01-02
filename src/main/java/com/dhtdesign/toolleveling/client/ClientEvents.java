package com.dhtdesign.toolleveling.client;

import com.dhtdesign.toolleveling.client.utilityupgrade.RestockSettingsScreen;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import com.dhtdesign.toolleveling.client.toolbelt.ToolBeltScreen;
import com.dhtdesign.toolleveling.client.toolkit.UtilityToolkitClient;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.ToolSettingPayload;
import com.dhtdesign.toolleveling.network.helmet.ToggleNightVisionPayload;
import com.dhtdesign.toolleveling.network.pick.ProspectPayload;
import com.dhtdesign.toolleveling.network.pick.VeinKeyPayload;
import com.dhtdesign.toolleveling.network.stepassist.ToggleStepAssistPayload;
import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.pick.VeinMiner;
import com.dhtdesign.toolleveling.upgrade.CardTooltip;
import com.dhtdesign.toolleveling.upgrade.EnchantSwitch;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import com.dhtdesign.toolleveling.upgrade.soulbound.Soulbound;
import com.dhtdesign.toolleveling.upgrade.crashguard.CrashGuard;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Client-only events (value = Dist.CLIENT): tool tooltips, the "Vein Miner (hold)" key, the Tool Settings key, the Step Assist key, the Night Vision key, the Windrunner key and the Prospecting key.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class ClientEvents {

    /** Our own section in Options > Controls > Key Binds. */
    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath("toolleveling", "main"));

    /**
     * Hold this key while mining an ore to vein mine.
     * It starts UNBOUND: then your Sneak key is used. Bind it in the controls menu to use a different key.
     */
    public static final KeyMapping VEIN_MINER_KEY = new KeyMapping(
            "key.toolleveling.vein_miner",
            KeyConflictContext.IN_GAME,
            InputConstants.UNKNOWN,
            CATEGORY);

    /** Opens the Tool Settings screen for the held tool, or for the worn chestplate or boots if the hand is empty. Does nothing for items without settings. Default key: V. */
    public static final KeyMapping TOOL_SETTINGS_KEY = new KeyMapping(
            "key.toolleveling.tool_settings",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_V,
            CATEGORY);

    /** Press to switch Step Assist on/off on the boots you wear (needs the Step Assist card). Default key: N. */
    public static final KeyMapping TOGGLE_STEP_ASSIST_KEY = new KeyMapping(
            "key.toolleveling.toggle_step_assist",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_N,
            CATEGORY);

    /** Press to switch Night Vision on/off on the helmet you wear (unlocks at helmet level 30). Default key: B. */
    public static final KeyMapping TOGGLE_NIGHT_VISION_KEY = new KeyMapping(
            "key.toolleveling.toggle_night_vision",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_B,
            CATEGORY);

    /** Press in the air to dash (boots level 50, see BootsMovement). Default key: Left Alt, next to the space bar. */
    public static final KeyMapping WINDRUNNER_KEY = new KeyMapping(
            "key.toolleveling.windrunner",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_LALT,
            CATEGORY);

    /** Press with a pickaxe in your hand to detect ores nearby (pickaxe level 15, see Prospector). Default key: H. */
    public static final KeyMapping PROSPECTING_KEY = new KeyMapping(
            "key.toolleveling.prospecting",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_H,
            CATEGORY);

    /** Press to go to the next mining pattern: 1x1, 3x3, 5x5 (tools with the 3x3 or 5x5 Mining card, see AreaMiner). Default key: Z. */
    public static final KeyMapping AREA_MINING_KEY = new KeyMapping(
            "key.toolleveling.area_mining",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_Z,
            CATEGORY);

    private static int ticks = 0;

    /** Counts the client's ticks (20 per second). Things drawn every frame use it to do their slow work only once per tick. */
    public static int ticks() {
        return ticks;
    }

    /** What we last told the server, so we only send a packet when it changes. */
    private static boolean lastSentHeld = false;

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(VEIN_MINER_KEY);
        event.register(TOOL_SETTINGS_KEY);
        event.register(TOGGLE_STEP_ASSIST_KEY);
        event.register(TOGGLE_NIGHT_VISION_KEY);
        event.register(WINDRUNNER_KEY);
        event.register(PROSPECTING_KEY);
        event.register(AREA_MINING_KEY);
    }

    /** True while you hold the Vein Miner key (Sneak, unless you bound another key). */
    public static boolean veinKeyHeld() {
        return VEIN_MINER_KEY.isUnbound() ? Minecraft.getInstance().options.keyShift.isDown() : VEIN_MINER_KEY.isDown();
    }

    /** Every client tick: report the Vein Miner key, and send a toggle when the Lumberjack key is pressed. */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ticks++;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            lastSentHeld = false;
            VeinMiner.setHeldHere(false);
            return;
        }
        boolean held = veinKeyHeld();
        if (held != lastSentHeld) {
            lastSentHeld = held;
            VeinMiner.setHeldHere(held);
            ClientPacketDistributor.sendToServer(new VeinKeyPayload(held));
        }
        while (TOOL_SETTINGS_KEY.consumeClick()) {
            if (mc.gui.screen() != null) continue;
            if (UtilityUpgrades.settings(mc.player.getMainHandItem()) != null)
                mc.gui.setScreen(new RestockSettingsScreen(mc.player.getInventory().getSelectedSlot()));
            else if (ToolSettingsScreen.hasSettings(ToolSettingsScreen.settingsItem(mc.player))) mc.gui.setScreen(new ToolSettingsScreen());
        }
        while (TOGGLE_STEP_ASSIST_KEY.consumeClick()) {
            ClientPacketDistributor.sendToServer(new ToggleStepAssistPayload());
        }
        while (TOGGLE_NIGHT_VISION_KEY.consumeClick()) {
            ClientPacketDistributor.sendToServer(new ToggleNightVisionPayload());
        }
        while (AREA_MINING_KEY.consumeClick()) {
            if (AreaMiner.hasUpgrade(mc.player.getMainHandItem())) ClientPacketDistributor.sendToServer(new ToolSettingPayload(ToolSettingPayload.AREA_MINING_NEXT));
        }
        while (PROSPECTING_KEY.consumeClick()) {
            if (ToolProgression.isPickaxe(mc.player.getMainHandItem())) ClientPacketDistributor.sendToServer(new ProspectPayload());
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (UtilityUpgrades.settings(stack) != null)
            event.getToolTip().add(Component.translatable("toolleveling.utility.settings_hint", TOOL_SETTINGS_KEY.getTranslatedKeyMessage())
                    .withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        if (stack.getItem() instanceof RepairKitItem) {
            RepairKitItem.addTooltip(stack, event.getToolTip()::add, Minecraft.getInstance().hasControlDown(), ToolBeltScreen.isHoveredKit(stack));
        }
        if (stack.getItem() instanceof PotionFlaskItem) {
            PotionFlaskItem.addTooltip(stack, event.getToolTip()::add);
        }
        // The Sniper, Soulbound, Auto Smelt, Void Filter and Advanced Crash Guard cards say where they're found. On items, the upgrade cards are icons: see StatsTooltip.
        if (stack.is(ModItems.UNRAVELING_CARD.get())) {
            event.getToolTip().add(Component.translatable("toolleveling.card_station.info.unraveling_card"));
        }
        if (stack.is(ModItems.SNIPER_CARD.get())) {
            event.getToolTip().add(Sniper.cardHint());
        }
        if (stack.is(ModItems.SOULBOUND_CARD.get())) {
            event.getToolTip().add(Soulbound.cardHint());
        }
        if (stack.is(ModItems.AUTO_SMELT_CARD.get())) {
            event.getToolTip().add(AutoSmelt.cardHint());
        }
        if (stack.is(ModItems.VOID_FILTER_CARD.get())) {
            event.getToolTip().add(VoidFilter.cardHint());
        }
        if (stack.is(ModItems.ADVANCED_CRASH_GUARD_CARD.get())) {
            event.getToolTip().add(CrashGuard.cardHint());
        }
        // Silk Touch / Fortune switch: show the one that is switched out.
        if (EnchantSwitch.hasSpare(stack)) {
            event.getToolTip().add(EnchantSwitch.spareLine(stack));
        }
        // Sniper / Multishot switch: the same.
        if (Sniper.canSwitch(stack)) {
            event.getToolTip().add(Sniper.switchLine(stack));
        }
        boolean ctrl = Minecraft.getInstance().hasControlDown();
        if (UtilityToolkitItem.isToolkit(stack)) { // its own lines, cards included
            UtilityToolkitClient.addTooltip(stack, event.getToolTip(), ctrl);
            return;
        }
        if (ToolProgression.isLevelingTool(stack)) {
            event.getToolTip().addAll(ToolProgression.describe(stack, ctrl));
            return;
        }
        // Items that don't level (golden tools, shovels, backpacks ...) can still have cards: same Ctrl rule.
        List<Component> cards = CardTooltip.lines(stack);
        if (ctrl) {
            event.getToolTip().addAll(cards);
        } else if (!cards.isEmpty()) {
            event.getToolTip().add(ToolProgression.ctrlHint());
        }
        if (stack.isDamageableItem() && !event.getFlags().isAdvanced() && ToolConfig.isLoaded()) {
            // Normal tools, weapons and armor also show their durability, so every tooltip looks the same.
            // (Skipped with advanced tooltips on, F3+H, where Minecraft already shows it.)
            event.getToolTip().add(ToolProgression.durabilityLine(stack));
        }
    }
}
