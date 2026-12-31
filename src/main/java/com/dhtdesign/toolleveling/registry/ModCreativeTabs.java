package com.dhtdesign.toolleveling.registry;

import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.tome.AncientTome;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.toolkit.Workstation;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The mod's own creative tab, "Seasoned Gear", with the repair kit as its icon.
 * Replaces the example tab from the mod generator. Register it in the main class constructor:
 *   ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
 * New items: add an output.accept(...) line below.
 */
public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "toolleveling");

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TOOL_LEVELING_TAB =
            CREATIVE_MODE_TABS.register("toolleveling", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.toolleveling"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> new ItemStack(ModItems.REPAIR_KIT.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.CRUDE_REPAIR_KIT.get());
                        output.accept(fullKit(ModItems.CRUDE_REPAIR_KIT.get())); // handy for testing
                        output.accept(ModItems.REPAIR_KIT.get());
                        output.accept(fullKit(ModItems.REPAIR_KIT.get())); // handy for testing
                        output.accept(ModItems.ADVANCED_REPAIR_KIT.get());
                        output.accept(fullKit(ModItems.ADVANCED_REPAIR_KIT.get())); // handy for testing
                        output.accept(ModItems.TOOL_BELT.get());
                        output.accept(ModItems.UTILITY_TOOLKIT.get());
                        output.accept(fullToolkit()); // handy for testing
                        output.accept(ModItems.QUIVER.get());
                        output.accept(ModItems.ROCKET_POUCH.get());
                        output.accept(ModItems.LUNCH_BOX.get());
                        output.accept(ModItems.ADVANCED_LUNCH_BOX.get());
                        output.accept(ModItems.POTION_VIAL.get());
                        output.accept(ModItems.ELIXIR.get());
                        output.accept(ModItems.BLANK_MASTERY_TOME.get());
                        output.accept(ModItems.MASTERY_TOME.get());
                        output.accept(ModItems.UPGRADE_TEMPLATE.get());
                        output.accept(ModItems.CARD_STATION.get());
                        output.accept(ModItems.TRAINING_DUMMY.get());
                        output.accept(ModItems.AREA_MINING_CARD.get());
                        output.accept(ModItems.AREA_MINING_5X5_CARD.get());
                        output.accept(ModItems.TORCH_CARD.get());
                        output.accept(ModItems.AUTO_SMELT_CARD.get());
                        output.accept(ModItems.VOID_FILTER_CARD.get());
                        output.accept(ModItems.MAGNET_CARD.get());
                        output.accept(ModItems.FLIGHT_CARD.get());
                        output.accept(ModItems.SKYBOUND_CORE.get());
                        output.accept(ModItems.CREATIVE_FLIGHT_CARD.get());
                        output.accept(ModItems.CRASH_GUARD_CARD.get());
                        output.accept(ModItems.ADVANCED_CRASH_GUARD_CARD.get());
                        output.accept(ModItems.OCEAN_CARD.get());
                        output.accept(ModItems.DIVERS_LENS.get());
                        output.accept(ModItems.STEP_ASSIST_CARD.get());
                        output.accept(ModItems.SNIPER_CARD.get());
                        output.accept(ModItems.SOULBOUND_CARD.get());
                        // One Ancient Tome for each enchantment that has levels, last because there are more than 30.
                        AncientTome.all(parameters.holders()).forEach(output::accept);
                    })
                    .build());

    /** A Utility Toolkit with every workstation installed. */
    private static ItemStack fullToolkit() {
        ItemStack toolkit = new ItemStack(ModItems.UTILITY_TOOLKIT.get());
        for (Workstation station : Workstation.values()) UtilityToolkitItem.install(toolkit, station);
        return toolkit;
    }

    /** A repair kit (any of the three) already filled to its max. */
    private static ItemStack fullKit(RepairKitItem item) {
        ItemStack kit = new ItemStack(item);
        RepairKitItem.setStored(kit, RepairKitItem.capacity(kit));
        return kit;
    }
}
