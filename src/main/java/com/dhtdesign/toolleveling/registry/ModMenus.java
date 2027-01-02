package com.dhtdesign.toolleveling.registry;

import com.dhtdesign.toolleveling.cardstation.CardStationMenu;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxMenu;
import com.dhtdesign.toolleveling.repair.RepairKitMenu;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltMenu;
import com.dhtdesign.toolleveling.toolkit.ToolkitAnvilMenu;
import com.dhtdesign.toolleveling.toolkit.ToolkitSmithingMenu;
import com.dhtdesign.toolleveling.toolkit.TrashCanMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Windows with real item slots. Registers itself, so nothing has to be added to the main class.
 * What they look like is in client/lunchbox/LunchBoxScreen, client/toolbelt/ToolBeltScreen,
 * client/toolkit/TrashCanScreen, client/toolkit/ToolkitSmithingScreen, client/toolkit/ToolkitAnvilScreen,
 * client/repair/RepairKitScreen and client/cardstation/CardStationScreen.
 */
@EventBusSubscriber(modid = "toolleveling")
public class ModMenus {
    public static final MenuType<com.dhtdesign.toolleveling.fletching.FletchingMenu> FLETCHING = new MenuType<>(com.dhtdesign.toolleveling.fletching.FletchingMenu::new, FeatureFlags.DEFAULT_FLAGS);

    /** toolleveling:lunch_box, the inside of both Lunch Boxes. */
    public static final MenuType<LunchBoxMenu> LUNCH_BOX = IMenuTypeExtension.create(LunchBoxMenu::new);

    /** toolleveling:tool_belt, the inside of the Tool Belt. */
    public static final MenuType<ToolBeltMenu> TOOL_BELT = IMenuTypeExtension.create(ToolBeltMenu::new);

    /** toolleveling:trash_can, the Trash Can of the Utility Toolkit. */
    public static final MenuType<TrashCanMenu> TRASH_CAN = IMenuTypeExtension.create(TrashCanMenu::new);

    /** toolleveling:toolkit_smithing, the Smithing Table of the Utility Toolkit with armor slots and template storage. */
    public static final MenuType<SmithingMenu> TOOLKIT_SMITHING = new MenuType<>(ToolkitSmithingMenu::new, FeatureFlags.DEFAULT_FLAGS);

    /** toolleveling:toolkit_anvil, the Anvil of the Utility Toolkit with armor slots. */
    public static final MenuType<AnvilMenu> TOOLKIT_ANVIL = new MenuType<>(ToolkitAnvilMenu::new, FeatureFlags.DEFAULT_FLAGS);

    /** toolleveling:repair_kit, the settings and charging slots of the Advanced Repair Kit. */
    public static final MenuType<RepairKitMenu> REPAIR_KIT = IMenuTypeExtension.create(RepairKitMenu::new);

    /** toolleveling:card_station, takes upgrade cards off gear. */
    public static final MenuType<CardStationMenu> CARD_STATION = new MenuType<>(CardStationMenu::new, FeatureFlags.DEFAULT_FLAGS);

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.MENU, Identifier.fromNamespaceAndPath("toolleveling", "fletching"), () -> FLETCHING);
        event.register(Registries.MENU, Identifier.fromNamespaceAndPath("toolleveling", "lunch_box"), () -> LUNCH_BOX);
        event.register(Registries.MENU, Identifier.fromNamespaceAndPath("toolleveling", "tool_belt"), () -> TOOL_BELT);
        event.register(Registries.MENU, Identifier.fromNamespaceAndPath("toolleveling", "trash_can"), () -> TRASH_CAN);
        event.register(Registries.MENU, Identifier.fromNamespaceAndPath("toolleveling", "toolkit_smithing"), () -> TOOLKIT_SMITHING);
        event.register(Registries.MENU, Identifier.fromNamespaceAndPath("toolleveling", "toolkit_anvil"), () -> TOOLKIT_ANVIL);
        event.register(Registries.MENU, Identifier.fromNamespaceAndPath("toolleveling", "repair_kit"), () -> REPAIR_KIT);
        event.register(Registries.MENU, Identifier.fromNamespaceAndPath("toolleveling", "card_station"), () -> CARD_STATION);
    }
}
