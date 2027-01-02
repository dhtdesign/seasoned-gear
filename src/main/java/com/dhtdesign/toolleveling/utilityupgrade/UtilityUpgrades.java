package com.dhtdesign.toolleveling.utilityupgrade;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** The permanent modifications, independent of removable upgrade cards. */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public final class UtilityUpgrades {
    private UtilityUpgrades() {}

    public enum Upgrade {
        STORAGE, RESTOCK;

        public static Upgrade of(ItemStack stack) {
            if (stack.is(ModItems.REINFORCED_STORAGE_UPGRADE.get())) return STORAGE;
            return stack.is(ModItems.RESTOCKING_UPGRADE.get()) ? RESTOCK : null;
        }

        public boolean compatible(ItemStack gear) {
            return gear.getItem() instanceof QuiverItem || LunchBoxItem.isAdvanced(gear)
                    || this == RESTOCK && gear.getItem() instanceof PotionFlaskItem;
        }

        public boolean installed(ItemStack gear) {
            return gear.has(this == STORAGE ? ModComponents.REINFORCED_STORAGE.get() : ModComponents.RESTOCK_SETTINGS.get());
        }

        public boolean enabled() {
            return !ToolConfig.isLoaded() || (this == STORAGE ? ToolConfig.REINFORCED_STORAGE_ENABLED.get() : ToolConfig.RESTOCKING_ENABLED.get());
        }

        public Component title() {
            return Component.translatable(this == STORAGE ? "item.toolleveling.reinforced_storage_upgrade" : "item.toolleveling.restocking_upgrade");
        }
    }

    public static boolean supported(ItemStack gear) {
        return Upgrade.RESTOCK.compatible(gear);
    }

    public static boolean install(ItemStack gear, Upgrade upgrade) {
        if (upgrade == null || gear.getCount() != 1 || !upgrade.compatible(gear) || upgrade.installed(gear) || !upgrade.enabled()) return false;
        if (upgrade == Upgrade.STORAGE) gear.set(ModComponents.REINFORCED_STORAGE.get(), Unit.INSTANCE);
        else {
            gear.set(ModComponents.RESTOCK_SETTINGS.get(), RestockSettings.DEFAULT);
            Restocking.observe(gear);
        }
        return true;
    }

    public static int capacity(ItemStack stack, int base) {
        return Upgrade.STORAGE.installed(stack) && Upgrade.STORAGE.enabled()
                ? base * (ToolConfig.isLoaded() ? ToolConfig.REINFORCED_STORAGE_MULTIPLIER.get() : 2) : base;
    }

    public static boolean requiresTemplate() {
        return !ToolConfig.isLoaded() || ToolConfig.UPGRADE_TEMPLATE_REQUIRED.get();
    }

    public static RestockSettings settings(ItemStack stack) {
        return stack.get(ModComponents.RESTOCK_SETTINGS.get());
    }

    public static void remember(ItemStack container, ItemStack kind) {
        RestockSettings settings = settings(container);
        if (settings == null) return;
        RestockSettings changed = settings.remember(kind);
        if (changed != settings) container.set(ModComponents.RESTOCK_SETTINGS.get(), changed);
    }

    /** Actions of the restocking controls: switch on/off, forget, MODE + a mode, RESERVE + a number (0 to 64). */
    public static final int TOGGLE = 0, FORGET = 4, MODE = 5, RESERVE = 10, ACTIONS = RESERVE + 65;

    public static boolean change(ItemStack stack, int action) {
        RestockSettings settings = settings(stack);
        if (settings == null || !supported(stack)) return false;
        RestockSettings next = action >= RESERVE && action < ACTIONS
                ? new RestockSettings(settings.enabled(), settings.mode(), action - RESERVE, settings.known())
                : action >= MODE && action < MODE + 3
                ? new RestockSettings(settings.enabled(), action - MODE, settings.reserve(), settings.known())
                : switch (action) {
            case 0 -> new RestockSettings(!settings.enabled(), settings.mode(), settings.reserve(), settings.known());
            case 1 -> new RestockSettings(settings.enabled(), (settings.mode() + 1) % 3, settings.reserve(), settings.known());
            case 2 -> new RestockSettings(settings.enabled(), settings.mode(), Math.max(0, settings.reserve() - 1), settings.known());
            case 3 -> new RestockSettings(settings.enabled(), settings.mode(), Math.min(64, settings.reserve() + 1), settings.known());
            case 4 -> new RestockSettings(settings.enabled(), settings.mode(), settings.reserve(), List.of());
            default -> null;
        };
        if (next == null) return false;
        stack.set(ModComponents.RESTOCK_SETTINGS.get(), next);
        if (action == 4) {
            stack.remove(ModComponents.RESTOCK_SELECTED.get());
            Restocking.observe(stack);
        }
        return true;
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Upgrade material = Upgrade.of(stack);
        if (material != null) {
            event.getToolTip().add(Component.translatable(material == Upgrade.STORAGE
                    ? "toolleveling.card_station.storage_info" : "toolleveling.card_station.restock_info",
                    ToolConfig.isLoaded() ? ToolConfig.REINFORCED_STORAGE_MULTIPLIER.get() : 2).withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(Component.translatable("toolleveling.utility.install_hint").withStyle(ChatFormatting.DARK_GRAY));
        }
        for (Upgrade upgrade : Upgrade.values()) {
            if (upgrade.compatible(stack) && upgrade.installed(stack)) {
                event.getToolTip().add(Component.translatable(upgrade.enabled() ? "toolleveling.utility.installed" : "toolleveling.utility.installed_disabled",
                        upgrade.title()).withStyle(upgrade.enabled() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            }
        }
        RestockSettings settings = settings(stack);
        if (settings != null) {
            event.getToolTip().add(Component.translatable("toolleveling.utility.restock_summary",
                    Component.translatable("toolleveling.utility.mode." + settings.mode()), settings.reserve()).withStyle(ChatFormatting.GRAY));
            if (!settings.enabled()) event.getToolTip().add(Component.translatable("toolleveling.utility.restock_off").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
