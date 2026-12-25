package com.dhtdesign.toolleveling.client;

import com.dhtdesign.toolleveling.armor.boots.BootsPerk;
import com.dhtdesign.toolleveling.armor.chestplate.ChestplatePerk;
import com.dhtdesign.toolleveling.client.areamining.AreaMiningScreen;
import com.dhtdesign.toolleveling.client.voidfilter.VoidFilterScreen;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.ToolSettingPayload;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.axe.AxePerk;
import com.dhtdesign.toolleveling.tools.bow.BowPerk;
import com.dhtdesign.toolleveling.tools.brush.BrushPerk;
import com.dhtdesign.toolleveling.tools.fishingrod.FishingPerk;
import com.dhtdesign.toolleveling.tools.pick.PickaxePerk;
import com.dhtdesign.toolleveling.tools.shears.HedgeTrimmer;
import com.dhtdesign.toolleveling.tools.shears.ShearsPerk;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import com.dhtdesign.toolleveling.tools.trident.TridentPerk;
import com.dhtdesign.toolleveling.tools.sword.SwordPerk;
import com.dhtdesign.toolleveling.upgrade.EnchantSwitch;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import com.dhtdesign.toolleveling.upgrade.magnet.Magnet;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilterData;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Tool Settings screen, opened with one key (default V) while holding a tool, or with an empty hand for the chestplate or boots you wear.
 * A light window with the title, the held tool and its name, a Done button, and one cell for each ability the tool has: icon and name.
 * The cells are in two columns, filled from top to bottom. Click a cell to switch.
 *   pickaxe: Stone Saver, Prospector, Vein Miner, Mineral Recovery, Deep Miner, Motherlode, 3x3 Mining (with the upgrade), Silk Touch / Fortune switch
 *   axe: Timber Saver, Bark Stripper, Seed Collector, Lumberjack, Reforestation, Timber Master
 *   shovel: Column Clearer, 3x3 Mining (with the upgrade)
 *   hoe: 3x3 Mining (with the upgrade, also tills 3x3)
 *   shears: Mass Shearing, Hedge Trimmer, Gentle Harvest, Master Shearer, 3x3 Mining (with the upgrade)
 *           Hedge Trimmer also has a Shear / Break / Void button for its drops (Void only with the Void Filter card)
 *   sword: Wide Sweep, Executioner, Battle Frenzy, Finishing Blow, Lifesteal
 *   spear: Extended Reach, Impale, Armor Piercer, Relentless Charge
 *   trident: Tidal Thrust, Storm Channel, Swift Return, Aqua Affinity, Riptide Mastery, Riptide / Loyalty switch
 *   bow: Steady Aim, Mobile Archer, Longshot, Hunter's Mark, Quick Nock, Ricochet
 *   fishing rod: Quick Cast, Bountiful Catch, Lure Master, Deep Angler, Treasure Sense, Shipwreck Treasure
 *   brush: Careful Excavation, Archaeologist's Eye, Hidden Relics, Artifact Hunter, Ancient Discovery
 *   chestplate: Environmental Protection, Guardian, Last Stand, Elytra Flight (with the card), elytra or creative flight (with the Creative Flight card)
 *   boots: Soft Landing, Lightfoot, Steady Footing, Air Step, Windrunner
 *           wearing both, a button in the top left corner goes from the chestplate to the boots and back
 *   any pickaxe or shovel with the Auto Smelt card: Auto Smelt
 *   any tool with the Void Filter card: Void Filter, and a button that opens its item list (VoidFilterScreen)
 *   any tool with the Magnet card: Magnet
 *   a crossbow with the Sniper card and Multishot: Sniper / Multishot switch
 *   any tool with the 5x5 Mining card: "Mining: 5x5" in place of 3x3 Mining, opens a window to choose 1x1, 3x3 or 5x5 (AreaMiningScreen)
 * Icons are the same as in the tooltip: colored = on, gray = off.
 * Abilities that aren't unlocked yet are gray with a small padlock on the icon, and show a hint when you point at them.
 * Cells only ask the server to switch; the icon changes when the server sends the tool back.
 * Built on the 26.3 Screen API (extractRenderState / GuiGraphicsExtractor, checked in the game jar).
 */
public class ToolSettingsScreen extends Screen {

    /** The window, and the narrower one for an item with just one ability (as wide as Minecraft's own windows). */
    private static final int PANEL_WIDTH = 284;
    private static final int NARROW_PANEL_WIDTH = 176;
    private static final int PADDING = 8;
    /** Space above the cells for the title, the tool's icon and its name. */
    private static final int HEADER_HEIGHT = 44;
    /** Space between the last cells and the Done button. */
    private static final int DONE_GAP = 6;
    private static final int DONE_HEIGHT = 20;
    private static final int CELL_HEIGHT = 20;
    /** From the top of one cell to the top of the next one below it. */
    private static final int SPACING = 22;
    /** The tooltip icons are 9x9: drawn at double size here. */
    private static final int ICON_SIZE = 18;
    /** Where the icon and the name start, counted from the left of the cell, and the space after the name. */
    private static final int ICON_X = 1;
    private static final int NAME_X = 23;
    private static final int NAME_END = 2;
    /** The small buttons in the top corners: Filter on the right, Hedge Trimmer's Shear / Break / Void, or Boots / Chest, on the left. */
    private static final int CORNER_BUTTON_WIDTH = 36;
    private static final int CORNER_BUTTON_HEIGHT = 16;
    private static final int CORNER_BUTTON_MARGIN = 7;

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    private static final int CHEST_WIDTH = 176;
    /** The left and right edge of the picture with the borders and corners. What is between them is repeated to fill the width. */
    private static final int EDGE_SIDE = 8;
    /** The top edge with the rounded corners. */
    private static final int EDGE_TOP = 4;
    /** A part below it with only the side borders and the plain background: repeated to fill the height. */
    private static final int MIDDLE_HEIGHT = 12;
    /** The bottom edge of the picture. */
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int LOCKED_TEXT_COLOR = 0xFF666666;
    /** Behind the cell you point at. */
    private static final int HIGHLIGHT_COLOR = 0x60FFFFFF;
    private static final int PADLOCK_COLOR = 0xFFE0E0E0;
    private static final int PADLOCK_EDGE_COLOR = 0xFF2B2B2B;

    /** With an empty hand, while you wear both a chestplate and boots with settings: which of the two to show. Remembered until you quit. */
    private static EquipmentSlot shownArmor = EquipmentSlot.CHEST;

    /** The item the cells were made for. */
    private ItemStack shownStack = ItemStack.EMPTY;

    /** The abilities in the order they are added: down the left column first, then down the right one. */
    private final List<SettingCell> cells = new ArrayList<>();
    /** The small buttons in the top corners of the window, or null. */
    private Button leftCornerButton;
    private Button rightCornerButton;

    private int panelWidth;
    private int panelTop;
    private int panelHeight;

    public ToolSettingsScreen() {
        super(Component.literal("Tool Settings"));
    }

    /** True if this item has at least one cell here (locked ones count). The key does nothing for other items. */
    public static boolean hasSettings(ItemStack stack) {
        return ToolProgression.isPickaxe(stack) || ToolProgression.isAxe(stack) || ToolProgression.isShovel(stack)
                || ToolProgression.isHoe(stack) || ToolProgression.isShears(stack) || ToolProgression.isMeleeWeapon(stack)
                || ToolProgression.isFishingRod(stack) || ToolProgression.isBrush(stack) || ToolProgression.isTrident(stack)
                || ToolProgression.isNormalBow(stack)
                || AreaMiner.hasUpgrade(stack) || AutoSmelt.hasUpgrade(stack)
                || VoidFilter.hasUpgrade(stack) || Magnet.hasUpgrade(stack)
                || Sniper.canSwitch(stack) || ChestplatePerk.hasSettings(stack) || BootsPerk.isBoots(stack);
    }

    /**
     * The item this screen is about: the one in the main hand, or a worn armor piece when that hand is empty.
     * The server finds the same one: chestplate cells look at the worn chestplate, boots cells at the worn boots.
     */
    public static ItemStack settingsItem(Player player) {
        if (!player.getMainHandItem().isEmpty()) return player.getMainHandItem();
        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (!BootsPerk.isBoots(boots)) return chestplate;
        return shownArmor == EquipmentSlot.FEET || !ChestplatePerk.hasSettings(chestplate) ? boots : chestplate;
    }

    private static ItemStack held() {
        Player player = Minecraft.getInstance().player;
        return player == null ? ItemStack.EMPTY : settingsItem(player);
    }

    /** Empty hand, and both the worn chestplate and the worn boots have settings. */
    private static boolean canSwitchArmor() {
        Player player = Minecraft.getInstance().player;
        return player != null && player.getMainHandItem().isEmpty()
                && ChestplatePerk.hasSettings(player.getItemBySlot(EquipmentSlot.CHEST))
                && BootsPerk.isBoots(player.getItemBySlot(EquipmentSlot.FEET));
    }

    @Override
    protected void init() {
        ItemStack stack = held();
        shownStack = stack;
        cells.clear();
        leftCornerButton = null;
        rightCornerButton = null;

        if (ToolProgression.isShovel(stack) || (stack.is(ItemTags.SHOVELS) && AreaMiner.hasUpgrade(stack))) {
            if (ToolProgression.isShovel(stack)) {
                addCell("Column Clearer", "column_clearer", ToolSettingPayload.COLUMN_CLEARER,
                        () -> ToolProgression.columnClearerActive(held()),
                        ToolProgression.hasColumnClearer(stack),
                        !ToolConfig.COLUMN_CLEARER_ENABLED.get() ? "Turned off on this server."
                                : "Unlocks at shovel level " + ToolProgression.columnClearerLevel() + ".");
                addCell("Vein Miner", "vein_miner", ToolSettingPayload.VEIN_MINER,
                        () -> ToolProgression.veinMinerOn(held()),
                        ToolProgression.veinSize(stack) > 1,
                        !ToolConfig.SHOVEL_VEIN_MINER_ENABLED.get() ? "Turned off on this server."
                                : "Unlocks at shovel level " + ToolConfig.SHOVEL_VEIN_MINER_LEVEL.get() + ".");
            }
            addAreaMiningCell(stack);
        } else if (ToolProgression.isHoe(stack) || (stack.is(ItemTags.HOES) && AreaMiner.hasUpgrade(stack))) {
            addAreaMiningCell(stack);
        } else if (ToolProgression.isShears(stack)) {
            for (ShearsPerk perk : ShearsPerk.values()) {
                addCell(perk.displayName, perk.icon, ToolSettingPayload.shearsPerk(perk),
                        () -> perk.isOn(held()),
                        perk.isUnlocked(stack),
                        !perk.allowed() ? "Turned off on this server." : "Unlocks at shears level " + perk.unlockLevel() + ".");
                if (perk == ShearsPerk.HEDGE_TRIMMER && perk.isUnlocked(stack)) {
                    Runnable next = () -> ClientPacketDistributor.sendToServer(new ToolSettingPayload(ToolSettingPayload.HEDGE_TRIMMER_MODE));
                    leftCornerButton = switch (HedgeTrimmer.mode(stack)) {
                        case SHEAR -> cornerButton("Shear",
                                "Hedge Trimmer shears: plants and leaves drop themselves. Click to break them normally instead, for seeds and saplings.", next);
                        case BREAK -> cornerButton("Break",
                                "Hedge Trimmer breaks plants normally: seeds from grass, saplings from leaves. Click to "
                                        + (HedgeTrimmer.canVoidDrops(stack) ? "destroy the drops instead: up to " + ToolConfig.HEDGE_TRIMMER_VOID_MAX_BLOCKS.get()
                                        + " blocks at once, and extra blocks cost hunger." : "shear them again."), next);
                        case VOID -> cornerButton("Void",
                                "Everything Hedge Trimmer cuts is destroyed. Extra blocks cost hunger. Click to shear again.", next);
                    };
                }
            }
            addAreaMiningCell(stack);
        } else if (ToolProgression.isSword(stack)) {
            for (SwordPerk perk : SwordPerk.values()) {
                addCell(perk.displayName, perk.icon, ToolSettingPayload.swordPerk(perk),
                        () -> perk.isOn(held()), perk.isUnlocked(stack), perk.lockedHint());
            }
        } else if (ToolProgression.isSpear(stack)) {
            for (SpearPerk perk : SpearPerk.values()) {
                addCell(perk.displayName, perk.icon, ToolSettingPayload.spearPerk(perk),
                        () -> perk.isOn(held()),
                        perk.isUnlocked(stack),
                        !perk.allowed() ? "Turned off on this server." : "Unlocks at spear level " + perk.unlockLevel() + ".");
            }
        } else if (ToolProgression.isTrident(stack)) {
            for (TridentPerk perk : TridentPerk.values()) {
                // Swift Return and Riptide Mastery are locked while their enchantment is missing or switched out, so only one of them can be on.
                String missing = perk.missing(stack);
                String need = missing.isEmpty() ? "" : missing.startsWith("switch") ? "Works with the other enchantment: click the enchanted book to " + missing + "."
                        : "This perk " + missing + ".";
                addCell(perk.displayName, perk.icon, ToolSettingPayload.tridentPerk(perk),
                        () -> perk.isOn(held()), perk.isUnlocked(stack) && missing.isEmpty(),
                        !perk.allowed() ? "Turned off on this server."
                                : perk.isUnlocked(stack) ? need : ("Unlocks at trident level " + perk.unlockLevel() + ". " + need).trim());
            }
            // Riptide / Loyalty: locked unless the trident holds both.
            cells.add(new EnchantCell(EnchantSwitch.canSwitch(stack)));
        } else if (ToolProgression.isNormalBow(stack)) {
            for (BowPerk perk : BowPerk.values()) {
                addCell(perk.displayName, perk.icon, ToolSettingPayload.bowPerk(perk),
                        () -> perk.isOn(held()),
                        perk.isUnlocked(stack),
                        !perk.allowed() ? "Turned off on this server." : "Unlocks at bow level " + perk.unlockLevel() + ".");
            }
        } else if (ToolProgression.isFishingRod(stack)) {
            for (FishingPerk perk : FishingPerk.values()) {
                addCell(perk.displayName, perk.icon, ToolSettingPayload.fishingPerk(perk),
                        () -> perk.isOn(held()),
                        perk.isUnlocked(stack),
                        !perk.allowed() ? "Turned off on this server." : "Unlocks at fishing rod level " + perk.unlockLevel() + ".");
            }
        } else if (ToolProgression.isBrush(stack)) {
            for (BrushPerk perk : BrushPerk.values()) {
                addCell(perk.displayName, perk.icon, ToolSettingPayload.brushPerk(perk),
                        () -> perk.isOn(held()),
                        perk.isUnlocked(stack),
                        !perk.allowed() ? "Turned off on this server." : "Unlocks at brush level " + perk.unlockLevel() + ".");
            }
        } else if (ToolProgression.isPickaxe(stack) || AreaMiner.hasUpgrade(stack)) {
            // The perks fill the left column, the cards get the right one.
            addPickaxePerkCell(stack, PickaxePerk.STONE_SAVER);
            addPickaxePerkCell(stack, PickaxePerk.PROSPECTOR);
            boolean veinUnlocked = ToolProgression.veinSize(stack) > 1;
            addCell("Vein Miner", "vein_miner", ToolSettingPayload.VEIN_MINER,
                    () -> ToolProgression.veinMinerOn(held()),
                    veinUnlocked && ToolConfig.VEIN_MINER_ENABLED.get(),
                    !ToolConfig.VEIN_MINER_ENABLED.get() ? "Turned off on this server."
                            : "Unlocks at pickaxe level " + ToolConfig.VEIN_MINER_UNLOCK_LEVEL.get() + ".");
            addPickaxePerkCell(stack, PickaxePerk.MINERAL_RECOVERY);
            addPickaxePerkCell(stack, PickaxePerk.DEEP_MINER);
            addPickaxePerkCell(stack, PickaxePerk.MOTHERLODE);
            addAreaMiningCell(stack);
            // Silk Touch / Fortune: locked unless the pickaxe holds both.
            cells.add(new EnchantCell(EnchantSwitch.canSwitch(stack)));
        } else if (ToolProgression.isAxe(stack)) {
            // In the order they unlock.
            addAxePerkCell(stack, AxePerk.TIMBER_SAVER);
            addCell("Bark Stripper", "bark_stripper", ToolSettingPayload.BARK_STRIPPER,
                    () -> ToolProgression.barkStripperActive(held()),
                    ToolProgression.hasBarkStripper(stack),
                    !ToolConfig.BARK_STRIPPER_ENABLED.get() ? "Turned off on this server."
                            : "Unlocks at axe level " + ToolProgression.barkStripperLevel() + ".");
            addAxePerkCell(stack, AxePerk.SEED_COLLECTOR);
            addCell("Lumberjack", "lumberjack", ToolSettingPayload.LUMBERJACK,
                    () -> ToolProgression.lumberjackActive(held()),
                    ToolProgression.hasLumberjack(stack) && ToolConfig.LUMBERJACK_ENABLED.get(),
                    !ToolConfig.LUMBERJACK_ENABLED.get() ? "Turned off on this server."
                            : "Unlocks at axe level " + ToolProgression.lumberjackLevel() + ".");
            addAxePerkCell(stack, AxePerk.REFORESTATION);
            addAxePerkCell(stack, AxePerk.TIMBER_MASTER);
        }

        // Chestplate: its three perks, and Elytra Flight, locked without the card so players learn it exists.
        if (ChestplatePerk.hasSettings(stack)) {
            for (ChestplatePerk perk : ChestplatePerk.values()) {
                addCell(perk.shortName, perk.icon, ToolSettingPayload.chestplatePerk(perk),
                        () -> perk.isOn(held()),
                        perk.isUnlocked(stack),
                        !perk.allowed() ? "Turned off on this server." : "Unlocks at chestplate level " + perk.unlockLevel() + ".");
            }
            addCell("Elytra Flight", "flight", ToolSettingPayload.FLIGHT,
                    () -> FlightEvents.isOn(held()),
                    FlightEvents.hasFlight(stack) && ToolConfig.FLIGHT_ENABLED.get(),
                    !ToolConfig.FLIGHT_ENABLED.get() ? "Turned off on this server."
                            : "Needs the Elytra Flight Card (smithing table, diamond or netherite chestplate).");
            cells.add(new FlightModeCell(stack));
        }

        if (BootsPerk.isBoots(stack)) {
            for (BootsPerk perk : BootsPerk.values()) {
                addCell(perk.displayName, perk.icon, ToolSettingPayload.bootsPerk(perk),
                        () -> perk.isOn(held()),
                        perk.isUnlocked(stack),
                        !perk.allowed() ? "Turned off on this server." : "Unlocks at boots level " + perk.unlockLevel() + ".");
            }
        }
        if (canSwitchArmor()) {
            // Top left: go to the other piece. tick() sees that another item is shown, and makes the new cells.
            boolean boots = BootsPerk.isBoots(stack);
            leftCornerButton = cornerButton(boots ? "Chest" : "Boots",
                    boots ? "Show the settings of your chestplate." : "Show the settings of your boots.",
                    () -> shownArmor = boots ? EquipmentSlot.CHEST : EquipmentSlot.FEET);
        }

        // Sniper / Multishot: a crossbow that has both.
        if (Sniper.canSwitch(stack)) {
            cells.add(new SniperCell(Sniper.isActive(stack)));
        }

        // Auto Smelt: any pickaxe or shovel with the card, and shown locked on leveling ones so players learn it exists.
        if (AutoSmelt.hasUpgrade(stack) || ToolProgression.isPickaxe(stack) || ToolProgression.isShovel(stack)) {
            addCell("Auto Smelt", "auto_smelt", ToolSettingPayload.AUTO_SMELT,
                    () -> AutoSmelt.isOn(held()),
                    AutoSmelt.hasUpgrade(stack) && ToolConfig.AUTO_SMELT_ENABLED.get(),
                    !ToolConfig.AUTO_SMELT_ENABLED.get() ? "Turned off on this server."
                            : "Needs the Auto Smelt Card (found in bastion chests).");
        }

        // Void Filter: any tool with the card, and shown locked on leveling pickaxes, axes, shovels, hoes, shears, swords, bows and fishing rods.
        if (VoidFilter.hasUpgrade(stack) || ToolProgression.isPickaxe(stack) || ToolProgression.isAxe(stack)
                || ToolProgression.isShovel(stack) || ToolProgression.isHoe(stack)
                || ToolProgression.isShears(stack) || ToolProgression.isSword(stack) || ToolProgression.isNormalBow(stack)
                || ToolProgression.isFishingRod(stack)) {
            boolean unlocked = VoidFilter.hasUpgrade(stack) && ToolConfig.VOID_FILTER_ENABLED.get();
            addCell("Void Filter", "void_filter", ToolSettingPayload.VOID_FILTER,
                    () -> VoidFilter.isOn(held()), unlocked,
                    !ToolConfig.VOID_FILTER_ENABLED.get() ? "Turned off on this server."
                            : "Needs the Void Filter Card (found in stronghold and End City chests).");
            if (unlocked) {
                // Top right: choose which items to destroy.
                rightCornerButton = cornerButton("Filter",
                        "Choose what to destroy (" + VoidFilter.data(stack).items().size() + "/" + VoidFilterData.MAX_ITEMS + ")",
                        () -> Minecraft.getInstance().gui.setScreen(new VoidFilterScreen()));
            }
        }

        // Magnet: any tool with the card, and shown locked on pickaxes, axes, shovels, hoes, shears, swords, bows and tridents so players learn it exists.
        if (Magnet.hasUpgrade(stack) || ToolProgression.isPickaxe(stack) || ToolProgression.isAxe(stack)
                || ToolProgression.isShovel(stack) || ToolProgression.isHoe(stack)
                || ToolProgression.isShears(stack) || ToolProgression.isSword(stack)
                || ToolProgression.isNormalBow(stack) || ToolProgression.isTrident(stack)) {
            addCell("Magnet", "magnet", ToolSettingPayload.MAGNET,
                    () -> Magnet.isOn(held()),
                    Magnet.hasUpgrade(stack) && ToolConfig.MAGNET_ENABLED.get(),
                    !ToolConfig.MAGNET_ENABLED.get() ? "Turned off on this server."
                            : "Needs the Magnet Card (smithing table).");
        }

        placeCells();
    }

    /**
     * Puts the cells in two columns. A column is as wide as its longest name, and the space left over is shared out evenly:
     * left of, between and right of the columns. One ability gets a single column in the middle of a narrow window.
     */
    private void placeCells() {
        int columns = Math.min(2, cells.size());
        int rows = (cells.size() + 1) / 2; // rounded up: with an odd number the left column has one more
        panelWidth = columns == 1 ? NARROW_PANEL_WIDTH : PANEL_WIDTH;
        int cellsHeight = rows * SPACING - (SPACING - CELL_HEIGHT);
        panelHeight = PADDING + HEADER_HEIGHT + cellsHeight + DONE_GAP + DONE_HEIGHT + PADDING;
        int panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        int[] columnWidths = new int[columns];
        int space = panelWidth;
        for (int column = 0; column < columns; column++) {
            for (int i = column * rows; i < Math.min(cells.size(), (column + 1) * rows); i++) {
                columnWidths[column] = Math.max(columnWidths[column], NAME_X + font.width(cells.get(i).name) + NAME_END);
            }
            space -= columnWidths[column];
        }
        int gap = space / (columns + 1);

        int top = panelTop + PADDING + HEADER_HEIGHT;
        int x = panelLeft + gap;
        for (int column = 0; column < columns; column++) {
            for (int i = column * rows; i < Math.min(cells.size(), (column + 1) * rows); i++) {
                SettingCell cell = cells.get(i);
                cell.setWidth(columnWidths[column]);
                cell.setX(x);
                cell.setY(top + i % rows * SPACING);
                addRenderableWidget(cell);
            }
            x += columnWidths[column] + gap;
        }

        if (leftCornerButton != null) {
            leftCornerButton.setPosition(panelLeft + CORNER_BUTTON_MARGIN, panelTop + CORNER_BUTTON_MARGIN);
            addRenderableWidget(leftCornerButton);
        }
        if (rightCornerButton != null) {
            rightCornerButton.setPosition(panelLeft + panelWidth - CORNER_BUTTON_MARGIN - CORNER_BUTTON_WIDTH, panelTop + CORNER_BUTTON_MARGIN);
            addRenderableWidget(rightCornerButton);
        }
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(panelLeft + PADDING, top + cellsHeight + DONE_GAP, panelWidth - 2 * PADDING, DONE_HEIGHT).build());
    }

    /** Only for leveling pickaxes: other mods' pickaxes with a card can't unlock these. */
    private void addPickaxePerkCell(ItemStack stack, PickaxePerk perk) {
        if (!ToolProgression.isPickaxe(stack)) return;
        addCell(perk.displayName, perk.icon, ToolSettingPayload.pickaxePerk(perk),
                () -> perk.isOn(held()),
                perk.isUnlocked(stack),
                !perk.allowed() ? "Turned off on this server." : "Unlocks at pickaxe level " + perk.unlockLevel() + ".");
    }

    private void addAxePerkCell(ItemStack stack, AxePerk perk) {
        addCell(perk.displayName, perk.icon, ToolSettingPayload.axePerk(perk),
                () -> perk.isOn(held()),
                perk.isUnlocked(stack),
                !perk.allowed() ? "Turned off on this server." : "Unlocks at axe level " + perk.unlockLevel() + ".");
    }

    private void addAreaMiningCell(ItemStack stack) {
        // With the 5x5 card there are three patterns to choose from: the cell opens a window for that.
        if (AreaMiner.has5x5Upgrade(stack)) {
            cells.add(new AreaMiningCell(stack));
            return;
        }
        addCell("3x3 Mining", "area_mining", ToolSettingPayload.AREA_MINING,
                () -> AreaMiningMode.of(held()) != AreaMiningMode.ONE,
                AreaMiner.hasUpgrade(stack) && ToolConfig.AREA_MINING_ENABLED.get(),
                !ToolConfig.AREA_MINING_ENABLED.get() ? "Turned off on this server."
                        : "Needs the 3x3 Mining Card (smithing table).");
    }

    /** A small button for a top corner of the window. placeCells() puts it in its place. */
    private static Button cornerButton(String text, String hint, Runnable onClick) {
        Button button = Button.builder(Component.literal(text), clicked -> onClick.run())
                .size(CORNER_BUTTON_WIDTH, CORNER_BUTTON_HEIGHT).build();
        button.setTooltip(Tooltip.create(Component.literal(hint)));
        return button;
    }

    private void addCell(String name, String icon, int setting, BooleanSupplier on, boolean unlocked, String lockedHint) {
        cells.add(new AbilityCell(name, icon, setting, on, unlocked, lockedHint));
    }

    @Override
    public void tick() {
        // Rebuild the cells when the server sends the tool back, or when the player switched to another item.
        if (held() != shownStack) {
            if (hasSettings(held())) rebuildWidgets();
            else onClose();
        }
    }

    /** The normal Minecraft window, behind the cells: rounded corners, light edge at the top left, dark edge at the bottom right. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int bottomEdge = panelTop + panelHeight - EDGE_BOTTOM;
        drawPanelPart(graphics, panelTop, 0, EDGE_TOP);
        for (int y = panelTop + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawPanelPart(graphics, y, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawPanelPart(graphics, bottomEdge, EDGE_BOTTOM_Y, EDGE_BOTTOM);

        ItemStack stack = held();
        boolean rod = ToolProgression.isFishingRod(stack);
        boolean trident = ToolProgression.isTrident(stack);
        boolean bow = ToolProgression.isNormalBow(stack);
        boolean pickaxe = ToolProgression.isPickaxe(stack);
        drawCentered(graphics, ChestplatePerk.hasSettings(stack) ? "Chestplate Settings"
                        : BootsPerk.isBoots(stack) ? "Boots Settings" : rod ? "Fishing Rod Settings" : trident ? "Trident Settings" : bow ? "Bow Settings" : pickaxe ? "Pickaxe Settings" : title.getString(),
                panelTop + PADDING);
        graphics.item(stack, width / 2 - 8, panelTop + PADDING + 11);
        // A very long (renamed) tool name is cut off at the edge of the window.
        String level = rod || trident || bow || pickaxe ? " \u00b7 Level " + ToolProgression.getLevel(stack) : "";
        drawCentered(graphics, font.plainSubstrByWidth(stack.getHoverName().getString(), panelWidth - 2 * PADDING - font.width(level)) + level,
                panelTop + PADDING + 30);
    }

    /** Dark text without a shadow, like the titles in Minecraft's own windows. */
    private void drawCentered(GuiGraphicsExtractor graphics, String text, int y) {
        graphics.text(font, text, (width - font.width(text)) / 2, y, TEXT_COLOR, false);
    }

    /** One horizontal strip of the window: left edge, the middle repeated as often as needed, right edge. */
    private void drawPanelPart(GuiGraphicsExtractor graphics, int y, int textureY, int partHeight) {
        int left = (width - panelWidth) / 2;
        int rightEdge = left + panelWidth - EDGE_SIDE;
        blitPanel(graphics, left, y, 0, textureY, EDGE_SIDE, partHeight);
        int middleWidth = CHEST_WIDTH - 2 * EDGE_SIDE;
        for (int x = left + EDGE_SIDE; x < rightEdge; x += middleWidth) {
            blitPanel(graphics, x, y, EDGE_SIDE, textureY, Math.min(middleWidth, rightEdge - x), partHeight);
        }
        blitPanel(graphics, rightEdge, y, CHEST_WIDTH - EDGE_SIDE, textureY, EDGE_SIDE, partHeight);
    }

    private static void blitPanel(GuiGraphicsExtractor graphics, int x, int y, int textureX, int textureY, int partWidth, int partHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y, textureX, textureY,
                partWidth, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    /** One ability in the window: icon and name. Click anywhere on it to switch. active = unlocked. */
    private abstract class SettingCell extends AbstractButton {

        /** Kept here because getMessage() turns light gray on a locked cell, which is hard to read on the light window. */
        private final Component name;
        private final int setting;

        SettingCell(Component name, int setting, boolean unlocked, String hint) {
            super(0, 0, 0, CELL_HEIGHT, name); // placeCells() sets its place and width
            this.name = name;
            this.setting = setting;
            active = unlocked;
            if (!hint.isEmpty()) setTooltip(Tooltip.create(Component.literal(hint)));
        }

        /** Draws the icon in its state, 18x18 pixels from x, y. */
        abstract void drawIcon(GuiGraphicsExtractor graphics, int x, int y);

        /** What the narrator says after the name. */
        abstract String stateText();

        @Override
        public void onPress(InputWithModifiers input) {
            ClientPacketDistributor.sendToServer(new ToolSettingPayload(setting));
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            if (active && (isFocused() || isMouseOver(mouseX, mouseY))) {
                graphics.fill(getX(), getY(), getRight(), getBottom(), HIGHLIGHT_COLOR);
            }
            drawIcon(graphics, getX() + ICON_X, getY() + 1);
            if (!active) drawPadlock(graphics, getX() + ICON_X + ICON_SIZE - 8, getY() + CELL_HEIGHT - 10);
            graphics.text(font, name, getX() + NAME_X, getY() + 6, active ? TEXT_COLOR : LOCKED_TEXT_COLOR, false);
        }

        /** 9x10 pixels, on the corner of the icon: a dark edge, and in it the shackle and the body with a keyhole. */
        private void drawPadlock(GuiGraphicsExtractor graphics, int x, int y) {
            graphics.fill(x + 1, y, x + 8, y + 5, PADLOCK_EDGE_COLOR);
            graphics.fill(x, y + 4, x + 9, y + 10, PADLOCK_EDGE_COLOR);
            graphics.fill(x + 3, y + 1, x + 6, y + 2, PADLOCK_COLOR);
            graphics.fill(x + 2, y + 2, x + 3, y + 5, PADLOCK_COLOR);
            graphics.fill(x + 6, y + 2, x + 7, y + 5, PADLOCK_COLOR);
            graphics.fill(x + 1, y + 5, x + 8, y + 9, PADLOCK_COLOR);
            graphics.fill(x + 4, y + 6, x + 5, y + 8, PADLOCK_EDGE_COLOR);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }

        @Override
        protected MutableComponent createNarrationMessage() {
            return wrapDefaultNarrationMessage(getMessage().copy().append(": " + (active ? stateText() : "locked")));
        }
    }

    /** An ability that is on or off. Its icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    private class AbilityCell extends SettingCell {

        private final String icon;
        private final BooleanSupplier on;

        AbilityCell(String name, String icon, int setting, BooleanSupplier on, boolean unlocked, String lockedHint) {
            super(Component.literal(name), setting, unlocked, unlocked ? "" : lockedHint);
            this.icon = icon;
            this.on = on;
        }

        @Override
        void drawIcon(GuiGraphicsExtractor graphics, int x, int y) {
            Identifier sprite = Identifier.fromNamespaceAndPath("toolleveling",
                    "tooltip/" + icon + (active && on.getAsBoolean() ? "_on" : "_off"));
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, ICON_SIZE, ICON_SIZE);
        }

        @Override
        String stateText() {
            return on.getAsBoolean() ? "on" : "off";
        }
    }

    /** Hover text of the enchantment switch, for a pickaxe or a trident. */
    private static String enchantHint(boolean unlocked) {
        if (ToolProgression.isTrident(held())) {
            return unlocked ? "Click to swap Riptide and Loyalty. Channeling goes with Loyalty."
                    : "Needs Riptide and Loyalty: enchant the trident with one, then add a book with the other in an anvil.";
        }
        return unlocked ? "Click to swap Silk Touch and Fortune."
                : "Needs Silk Touch and Fortune: enchant the pickaxe with one, then add a book with the other in an anvil.";
    }

    /** Silk Touch / Fortune on a pickaxe, Riptide / Loyalty on a trident. Never off: the name shows the one in use. */
    private class EnchantCell extends SettingCell {

        EnchantCell(boolean unlocked) {
            super(unlocked ? Component.literal(EnchantSwitch.activeName(held()).getString()) : Component.literal("Enchant"),
                    ToolSettingPayload.ENCHANT_SWITCH, unlocked,
                    enchantHint(unlocked));
        }

        @Override
        void drawIcon(GuiGraphicsExtractor graphics, int x, int y) {
            graphics.item(new ItemStack(active ? Items.ENCHANTED_BOOK : Items.BOOK), x + 1, y + 1);
        }

        @Override
        String stateText() {
            return "in use";
        }
    }

    /** Tools with the 5x5 Mining card: the name and the icon show the chosen pattern. A click opens AreaMiningScreen. */
    private class AreaMiningCell extends SettingCell {

        private final boolean on;
        private final Identifier icon;

        AreaMiningCell(ItemStack stack) {
            super(Component.literal("Mining: " + AreaMiningMode.of(stack).label()), ToolSettingPayload.AREA_MINING, true,
                    "Click to choose 1x1, 3x3 or " + AreaMiningMode.FIVE.label() + "."
                            + (ClientEvents.AREA_MINING_KEY.isUnbound() ? "" : " Quicker: press " + ClientEvents.AREA_MINING_KEY.getTranslatedKeyMessage().getString() + " while you play."));
            on = AreaMiningMode.of(stack) != AreaMiningMode.ONE;
            icon = Identifier.fromNamespaceAndPath("toolleveling", "tooltip/" + AreaMiner.iconName(stack) + (on ? "_on" : "_off"));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            Minecraft.getInstance().gui.setScreen(new AreaMiningScreen());
        }

        @Override
        void drawIcon(GuiGraphicsExtractor graphics, int x, int y) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, icon, x, y, ICON_SIZE, ICON_SIZE);
        }

        @Override
        String stateText() {
            return on ? "on" : "off";
        }
    }

    /** Elytra or creative flight: the name and the icon show the one in use. Locked without the card. */
    private class FlightModeCell extends SettingCell {

        private final boolean creative;

        FlightModeCell(ItemStack stack) {
            super(Component.literal(!FlightEvents.canSwitchMode(stack) ? "Creative Flight"
                            : FlightEvents.isCreativeMode(stack) ? "Mode: Creative" : "Mode: Elytra"),
                    ToolSettingPayload.FLIGHT_MODE, FlightEvents.canSwitchMode(stack),
                    FlightEvents.canSwitchMode(stack) ? "Click to switch between elytra and creative flight."
                            : !ToolConfig.FLIGHT_ENABLED.get() || !ToolConfig.CREATIVE_FLIGHT_ENABLED.get() ? "Turned off on this server."
                            : "Needs the Creative Flight Card (smithing table, chestplate with Elytra Flight).");
            creative = FlightEvents.isCreativeMode(stack);
        }

        @Override
        void drawIcon(GuiGraphicsExtractor graphics, int x, int y) {
            graphics.item(new ItemStack(creative || !active ? ModItems.CREATIVE_FLIGHT_CARD.get() : ModItems.FLIGHT_CARD.get()),
                    x + 1, y + 1);
        }

        @Override
        String stateText() {
            return "in use";
        }
    }

    /** Sniper / Multishot works the same way: the name and the icon show the one in use. */
    private class SniperCell extends SettingCell {

        private final boolean sniper;

        SniperCell(boolean sniper) {
            super(Component.literal(sniper ? "Sniper" : "Multishot"), ToolSettingPayload.SNIPER_SWITCH, true,
                    "Click to switch between Sniper and Multishot. Only one works at a time.");
            this.sniper = sniper;
        }

        @Override
        void drawIcon(GuiGraphicsExtractor graphics, int x, int y) {
            if (sniper) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("toolleveling", "tooltip/sniper"),
                        x, y, ICON_SIZE, ICON_SIZE);
            } else {
                graphics.item(new ItemStack(Items.ENCHANTED_BOOK), x + 1, y + 1);
            }
        }

        @Override
        String stateText() {
            return "in use";
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
