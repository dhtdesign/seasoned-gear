package com.dhtdesign.toolleveling.client;

import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingRecipe;
import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.armor.boots.BootsPerk;
import com.dhtdesign.toolleveling.armor.chestplate.ChestplatePerk;
import com.dhtdesign.toolleveling.armor.helmet.Helmet;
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
import com.dhtdesign.toolleveling.tools.hoe.HoePerk;
import com.dhtdesign.toolleveling.tools.pick.PickaxePerk;
import com.dhtdesign.toolleveling.tools.shears.HedgeTrimmer;
import com.dhtdesign.toolleveling.tools.shears.ShearsPerk;
import com.dhtdesign.toolleveling.tools.shield.ShieldPerk;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import com.dhtdesign.toolleveling.tools.sword.SwordPerk;
import com.dhtdesign.toolleveling.tools.trident.TridentPerk;
import com.dhtdesign.toolleveling.upgrade.CardTooltip;
import com.dhtdesign.toolleveling.upgrade.EnchantSwitch;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import com.dhtdesign.toolleveling.upgrade.crashguard.CrashGuard;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import com.dhtdesign.toolleveling.upgrade.magnet.Magnet;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import com.dhtdesign.toolleveling.upgrade.soulbound.Soulbound;
import com.dhtdesign.toolleveling.upgrade.diverslens.DiversLens;
import com.dhtdesign.toolleveling.upgrade.ocean.OceanCard;
import com.dhtdesign.toolleveling.upgrade.stepassist.StepAssist;
import com.dhtdesign.toolleveling.upgrade.magma.MagmaWalker;
import com.dhtdesign.toolleveling.upgrade.torch.TorchPlacer;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilterData;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Tool Settings screen, opened with one key (default V) while holding a tool, or with an empty hand for the armor you wear
 * and the shield in your offhand. It opens for every item with perks, also when none of them can be switched.
 *
 * At the top: the item, its level and XP, and up to two small buttons (Filter, and Hedge Trimmer's mode).
 * Left: a box for every perk of the item, in the order they unlock, next to a bar that shows how far the item is.
 * Right: a box for every upgrade card with a switch, and for enchantments you can swap. Items without perks of their own
 * (crossbows, other mods' tools with a card) have their cards in both columns.
 *
 * With an empty hand there are tabs on the left for the four armor pieces you wear and for a shield in your offhand.
 * All five are always there. The ones with nothing to show are gray, can't be clicked and say why when you point at them.
 * All armor windows have the same size, so nothing moves when you go through the tabs.
 *
 * The color of a box shows its state: green = enabled, red = disabled, blue = always on, gray = locked or not in use.
 * Every box and button explains itself when you point at it. The perk texts are the same as in the tooltip: see description() of each perk.
 * Boxes only ask the server to switch; the screen is made again when the server sends the item back.
 *
 * New perk in one of the perk enums: shows up by itself. New card: add an addCard line to addCards().
 * Built on the 26.3 Screen API (extractRenderState / GuiGraphicsExtractor, checked in the game jar).
 */
public class ToolSettingsScreen extends Screen {

    private static final int PANEL_WIDTH = 288;
    private static final int PADDING = 8;
    /** The dark square with the item in it. */
    private static final int ITEM_BOX = 36;
    private static final int HEADER_TEXT_X = 50;
    private static final int XP_BAR_Y = 36;
    private static final int XP_BAR_WIDTH = 142;
    /** "Perks" and "Cards". */
    private static final int HEADINGS_Y = 49;
    private static final int BOXES_Y = 59;

    /** From the top of one box to the next one. Less when there are many, so the window fits on the smallest screen (240 high). */
    private static final int MAX_SPACING = 26;
    private static final int BOX_GAP = 1;
    private static final int PATH_X = 9;
    private static final int PATH_WIDTH = 5;
    private static final int PERKS_X = 20;
    private static final int PERKS_WIDTH = 132;
    private static final int CARDS_X = 156;
    private static final int CARDS_WIDTH = 124;
    /** Both columns when there are only cards. */
    private static final int WIDE_COLUMN_WIDTH = 134;
    private static final int DONE_HEIGHT = 20;
    private static final int DONE_GAP = 4;

    /** Armor windows and shields always have room for this many boxes in a column: as many as boots have perks. */
    private static final int ARMOR_ROWS = 5;

    /** The tabs of Minecraft's advancements window. They lie a bit over the edge of the window, so the selected one looks attached. */
    private static final int TAB_WIDTH = 32;
    private static final int TAB_HEIGHT = 28;
    private static final int TAB_OVERLAP = 4;
    private static final int TAB_ICON_X = 10;
    private static final int TAB_ICON_Y = 5;
    /** Drawn over the item on a tab that can't be clicked: the color of the tab itself, half see-through. */
    private static final int TAB_FADE_COLOR = 0xA08B8B8B;

    private static final int CORNER_BUTTON_WIDTH = 62;
    private static final int CORNER_BUTTON_HEIGHT = 18;

    /** The perk icons are 9x9: drawn at double size here. Card icons are normal items (16x16). */
    private static final int ICON_SIZE = 18;
    private static final int CARD_ICON_SIZE = 16;
    private static final int ICON_X = 3;
    private static final int TEXT_X = 23;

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

    private static final Identifier XP_BAR_BACKGROUND = Identifier.withDefaultNamespace("hud/experience_bar_background");
    private static final Identifier XP_BAR_PROGRESS = Identifier.withDefaultNamespace("hud/experience_bar_progress");
    private static final int XP_BAR_TEXTURE_WIDTH = 182;
    private static final int XP_BAR_HEIGHT = 5;

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int GRAY_TEXT_COLOR = 0xFF505050;
    private static final int HEADING_COLOR = 0xFF707070;
    private static final int LEVEL_COLOR = 0xFF187A2E;
    private static final int DARK_EDGE_COLOR = 0xFF373737;
    private static final int ITEM_BOX_COLOR = 0xFF1A1A1A;
    private static final int PATH_COLOR = 0xFF7EFC20;
    private static final int PATH_SHADE_COLOR = 0xFF4AA312;
    private static final int PADLOCK_COLOR = 0xFFE0E0E0;
    private static final int PADLOCK_EDGE_COLOR = 0xFF2B2B2B;

    /** What a box looks like: its color, and the color of the word below the name. */
    private enum State {
        ENABLED("Enabled", 0xFFB4D2AE, 0xFF187A2E),
        DISABLED("Disabled", 0xFFD3B4B0, 0xFFA83232),
        ALWAYS_ON("Always on", 0xFFA9BFDC, 0xFF2A4D86),
        /** One of two things is in use: a click swaps them. */
        SWAP("Click to swap", 0xFFB4D2AE, 0xFF505050),
        /** Unlocked, but it can't do anything at the moment. */
        NOT_IN_USE("Not in use", 0xFFA4A4A4, 0xFF505050),
        LOCKED("Locked", 0xFFA4A4A4, 0xFF505050);

        final String text;
        final int boxColor;
        final int textColor;

        State(String text, int boxColor, int textColor) {
            this.text = text;
            this.boxColor = boxColor;
            this.textColor = textColor;
        }

        static State of(boolean on) {
            return on ? ENABLED : DISABLED;
        }
    }

    /** With an empty hand: what you wear or hold in your offhand, in the order of the tabs. */
    private static final List<EquipmentSlot> WORN_SLOTS =
            List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND);
    /** Which of those to show. Remembered until you quit. */
    private static EquipmentSlot shownSlot = EquipmentSlot.HEAD;

    /** The item the boxes were made for. */
    private ItemStack shownStack = ItemStack.EMPTY;

    private final List<PerkBox> perks = new ArrayList<>();
    private final List<SettingBox> cards = new ArrayList<>();
    /** The small buttons in the top right corner, from top to bottom. */
    private final List<Button> cornerButtons = new ArrayList<>();
    private final List<ArmorTab> tabs = new ArrayList<>();

    private int panelLeft;
    private int panelTop;
    private int panelHeight;
    private int spacing;
    private int rows;

    public ToolSettingsScreen() {
        super(Component.literal(isArmor(held()) ? "Gear Settings" : "Tool Settings"));
    }

    /** Armor and shields: their window is called Gear Settings. */
    private static boolean isArmor(ItemStack stack) {
        Player player = Minecraft.getInstance().player;
        return ArmorPiece.of(stack) != null || ToolProgression.isShield(stack) || player != null && player.getMainHandItem().isEmpty();
    }

    // ---------------- Which item is this about? ----------------

    /** True if this item has a box here (locked ones count). The key does nothing for other items. */
    public static boolean hasSettings(ItemStack stack) {
        return ToolProgression.isPickaxe(stack) || ToolProgression.isAxe(stack) || ToolProgression.isShovel(stack)
                || ToolProgression.isHoe(stack) || ToolProgression.isShears(stack) || ToolProgression.isMeleeWeapon(stack)
                || ToolProgression.isFishingRod(stack) || ToolProgression.isBrush(stack) || ToolProgression.isTrident(stack)
                || ToolProgression.isBow(stack) || ToolProgression.isShield(stack) || ArmorPiece.of(stack) != null
                || AreaMiner.hasUpgrade(stack) || AutoSmelt.hasUpgrade(stack)
                || VoidFilter.hasUpgrade(stack) || Magnet.hasUpgrade(stack) || StepAssist.hasUpgrade(stack) || DiversLens.hasUpgrade(stack)
                || Sniper.canSwitch(stack) || ChestplatePerk.hasSettings(stack) || MagmaWalker.fits(stack);
    }

    /**
     * The item this screen is about: the one in the main hand, or when that hand is empty an armor piece you wear or your offhand shield.
     * The server finds the same one: chestplate boxes look at the worn chestplate, boots boxes at the worn boots, and so on.
     */
    public static ItemStack settingsItem(Player player) {
        if (!player.getMainHandItem().isEmpty()) return player.getMainHandItem();
        List<EquipmentSlot> slots = wornSlots(player);
        if (slots.isEmpty()) return ItemStack.EMPTY;
        return player.getItemBySlot(selectedSlot(slots));
    }

    /** The remembered tab, or the first one when that slot is empty now. */
    private static EquipmentSlot selectedSlot(List<EquipmentSlot> slots) {
        return slots.contains(shownSlot) ? shownSlot : slots.getFirst();
    }

    /** The slots with an item this screen can show. */
    private static List<EquipmentSlot> wornSlots(Player player) {
        return WORN_SLOTS.stream().filter(slot -> {
            ItemStack stack = player.getItemBySlot(slot);
            // Tools in the offhand can only be switched in the main hand.
            return slot == EquipmentSlot.OFFHAND ? ToolProgression.isShield(stack) : hasSettings(stack);
        }).toList();
    }

    private static ItemStack held() {
        Player player = Minecraft.getInstance().player;
        return player == null ? ItemStack.EMPTY : settingsItem(player);
    }

    // ---------------- Making the boxes ----------------

    @Override
    protected void init() {
        ItemStack stack = held();
        shownStack = stack;
        perks.clear();
        cards.clear();
        cornerButtons.clear();
        tabs.clear();

        addPerks(stack);
        // In the order they unlock. Perks without a level (Lifesteal) come last.
        perks.sort(Comparator.comparingInt(box -> box.level < 0 ? Integer.MAX_VALUE : box.level));
        addCards(stack);
        addCornerButtons(stack);
        addTabs();
        placeWidgets();
    }

    private void addPerks(ItemStack stack) {
        int level = ToolProgression.getLevel(stack);
        if (ToolProgression.isPickaxe(stack)) {
            for (PickaxePerk perk : PickaxePerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(shownLevel(level, perk.unlockLevel())), ToolSettingPayload.pickaxePerk(perk),
                        perk == PickaxePerk.PROSPECTOR ? ClientEvents.PROSPECTING_KEY : null);
            }
            int unlock = ToolConfig.VEIN_MINER_UNLOCK_LEVEL.get();
            addVeinMiner(stack, unlock, ToolConfig.VEIN_MINER_ENABLED.get());
        } else if (ToolProgression.isShovel(stack)) {
            addPerk("Column Clearer", "column_clearer", ToolProgression.columnClearerLevel(), ToolConfig.COLUMN_CLEARER_ENABLED.get(), true,
                    ToolProgression.columnClearerActive(stack), "brings down natural sand and gravel columns", ToolSettingPayload.COLUMN_CLEARER, null);
            addVeinMiner(stack, ToolConfig.SHOVEL_VEIN_MINER_LEVEL.get(), ToolConfig.SHOVEL_VEIN_MINER_ENABLED.get());
        } else if (ToolProgression.isAxe(stack)) {
            for (AxePerk perk : AxePerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(shownLevel(level, perk.unlockLevel())), ToolSettingPayload.axePerk(perk), null);
            }
            addPerk("Bark Stripper", "bark_stripper", ToolProgression.barkStripperLevel(), ToolConfig.BARK_STRIPPER_ENABLED.get(), true,
                    ToolProgression.barkStripperActive(stack), "sneak + right-click strips "
                            + (ToolProgression.hasBarkStripper(stack) ? "up to " + ToolProgression.barkStripperSize(stack) + " " : "") + "connected logs",
                    ToolSettingPayload.BARK_STRIPPER, null);
            addPerk("Lumberjack", "lumberjack", ToolProgression.lumberjackLevel(), ToolConfig.LUMBERJACK_ENABLED.get(), true,
                    ToolProgression.lumberjackActive(stack), "fells whole natural trees", ToolSettingPayload.LUMBERJACK, null);
        } else if (ToolProgression.isHoe(stack)) {
            int size = ToolProgression.harvestSize(stack);
            addPerk("Area Harvest", "harvest", ToolProgression.areaHarvestLevel(), ToolConfig.HOE_HARVEST_ENABLED.get(), true,
                    ToolProgression.areaHarvestActive(stack), "right-click a ripe crop to harvest "
                            + (size > 1 ? size + "x" + size + " crops" : "a square of crops"), ToolSettingPayload.AREA_HARVEST, null);
            addPassivePerk(stack, new ArmorPiece.PassivePerk("Green Thumb", "green_thumb", ToolConfig.GREEN_THUMB_LEVEL.get(),
                    ToolConfig.GREEN_THUMB_ENABLED.get() && ToolConfig.GREEN_THUMB_CHANCE.get() > 0,
                    ToolProgression.percent(ToolConfig.GREEN_THUMB_CHANCE.get()) + " chance per harvested crop to make a nearby crop grow"));
            for (HoePerk perk : HoePerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(shownLevel(level, perk.unlockLevel())), ToolSettingPayload.hoePerk(perk), null);
            }
        } else if (ToolProgression.isShears(stack)) {
            for (ShearsPerk perk : ShearsPerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(stack, shownLevel(level, perk.unlockLevel())), ToolSettingPayload.shearsPerk(perk), null);
            }
        } else if (ToolProgression.isSword(stack)) {
            for (SwordPerk perk : SwordPerk.values()) {
                boolean needsNetherite = perk == SwordPerk.LIFESTEAL; // no level, only a netherite sword
                perks.add(perkBox(perk.displayName, perk.displayName, perk.icon, needsNetherite ? -1 : perk.unlockLevel(), needsNetherite ? "Netherite" : null,
                        perk.isUnlocked(stack), perk.allowed(), true, perk.isOn(stack),
                        perk.description(shownLevel(level, perk.unlockLevel())), perk.lockedHint(), ToolSettingPayload.swordPerk(perk), null));
            }
        } else if (ToolProgression.isSpear(stack)) {
            for (SpearPerk perk : SpearPerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), true, perk.isOn(stack),
                        perk.description(shownLevel(level, perk.unlockLevel())), ToolSettingPayload.spearPerk(perk), null);
            }
        } else if (ToolProgression.isTrident(stack)) {
            for (TridentPerk perk : TridentPerk.values()) {
                // Unlocked, but without Loyalty or Riptide it does nothing now: gray, like its icon in the tooltip.
                String missing = perk.missing(stack);
                if (perk.isUnlocked(stack) && !missing.isEmpty()) {
                    State state = State.NOT_IN_USE;
                    perks.add(new PerkBox(perk.displayName, state, state.text, hover(perk.displayName, perk.description(level), "", sentence(missing), state),
                            -1, perk.icon, perk.unlockLevel(), "Lv. " + perk.unlockLevel()));
                } else {
                    addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), false, true,
                            perk.description(shownLevel(level, perk.unlockLevel())), -1, null);
                }
            }
        } else if (ToolProgression.isNormalBow(stack)) {
            for (BowPerk perk : BowPerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(shownLevel(level, perk.unlockLevel())), ToolSettingPayload.bowPerk(perk), null);
            }
        } else if (ToolProgression.isFishingRod(stack)) {
            for (FishingPerk perk : FishingPerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(stack, shownLevel(level, perk.unlockLevel())), ToolSettingPayload.fishingPerk(perk), null);
            }
        } else if (ToolProgression.isBrush(stack)) {
            for (BrushPerk perk : BrushPerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(shownLevel(level, perk.unlockLevel())), ToolSettingPayload.brushPerk(perk), null);
            }
        } else if (ToolProgression.isShield(stack)) {
            for (ShieldPerk perk : ShieldPerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(), ToolSettingPayload.shieldPerk(perk), null);
            }
        } else if (ChestplatePerk.isChestplate(stack)) {
            for (ChestplatePerk perk : ChestplatePerk.values()) {
                int shown = shownLevel(level, perk.unlockLevel());
                String extra = perk.extraDescription(shown);
                perks.add(perkBox(perk.shortName, perk.displayName, perk.icon, perk.unlockLevel(), null, perk.isUnlocked(stack), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(shown) + (extra.isEmpty() ? "" : ". " + extra), "Unlocks at level " + perk.unlockLevel() + ".",
                        ToolSettingPayload.chestplatePerk(perk), null));
            }
        } else if (BootsPerk.isBoots(stack)) {
            for (BootsPerk perk : BootsPerk.values()) {
                addPerk(perk.displayName, perk.icon, perk.unlockLevel(), perk.allowed(), perk.canSwitch(), perk.isOn(stack),
                        perk.description(shownLevel(level, perk.unlockLevel())), ToolSettingPayload.bootsPerk(perk), null);
            }
        }

        ArmorPiece piece = ArmorPiece.of(stack);
        if (piece != null) {
            for (ArmorPiece.PassivePerk perk : piece.passivePerks()) addPassivePerk(stack, perk);
            for (ArmorPiece.SwitchPerk perk : piece.switchPerks()) {
                addPerk(perk.name(), perk.icon(), perk.level().get(), perk.allowed().get(), true, piece.isOn(stack, perk), perk.description().get(),
                        perk == Helmet.DANGER_SENSE ? ToolSettingPayload.DANGER_SENSE : ToolSettingPayload.SWIFT_STRIDE, null);
            }
        }
        if (piece == Helmet.INSTANCE) {
            addPerk("Night Vision", "night_vision", ToolConfig.HELMET_NIGHT_VISION_LEVEL.get(), ToolConfig.NIGHT_VISION_ENABLED.get(), true,
                    Helmet.INSTANCE.hasNightVision(stack) && !ToolProgression.getProgress(stack).abilityOff(),
                    "you see in the dark while you wear it", ToolSettingPayload.NIGHT_VISION, ClientEvents.TOGGLE_NIGHT_VISION_KEY);
        }
    }

    /** A locked perk explains what it does at the level that unlocks it. */
    private static int shownLevel(int level, int unlockLevel) {
        return Math.max(level, unlockLevel);
    }

    private void addVeinMiner(ItemStack stack, int unlockLevel, boolean allowed) {
        int blocks = ToolProgression.veinSizeAt(shownLevel(ToolProgression.getLevel(stack), unlockLevel));
        boolean allBlocks = ToolProgression.isShovel(stack) || ToolProgression.veinMinesAllBlocks(stack);
        addPerk("Vein Miner", "vein_miner", unlockLevel, allowed, true, ToolProgression.veinMinerOn(stack) && ToolProgression.veinSize(stack) > 1,
                "mines up to " + blocks + " connected " + (allBlocks ? "blocks" : "ores") + " while you hold the key",
                ToolSettingPayload.VEIN_MINER, veinKey());
    }

    /** Vein Miner's own key, or Sneak when that one is not set. */
    private static KeyMapping veinKey() {
        return ClientEvents.VEIN_MINER_KEY.isUnbound() ? Minecraft.getInstance().options.keyShift : ClientEvents.VEIN_MINER_KEY;
    }

    /** A perk that is always active once it is unlocked. */
    private void addPassivePerk(ItemStack stack, ArmorPiece.PassivePerk perk) {
        addPerk(perk.name(), perk.icon(), perk.level(), perk.allowed(), false, true, perk.description(), -1, null);
    }

    /** A perk that unlocks at a level of the shown item. setting: what a click sends to the server. key: the key that uses it, or null. */
    private void addPerk(String name, String icon, int unlockLevel, boolean allowed, boolean canSwitch, boolean on, String what, int setting, KeyMapping key) {
        boolean unlocked = allowed && ToolProgression.getLevel(shownStack) >= unlockLevel;
        perks.add(perkBox(name, name, icon, unlockLevel, null, unlocked, allowed, canSwitch, on, what, "Unlocks at level " + unlockLevel + ".", setting, key));
    }

    /** name is on the box, fullName in the hover text. need: what it needs instead of a level, or null. */
    private PerkBox perkBox(String name, String fullName, String icon, int level, String need, boolean unlocked, boolean allowed, boolean canSwitch, boolean on,
                            String what, String lockedHint, int setting, KeyMapping key) {
        State state = !allowed || !unlocked ? State.LOCKED : !canSwitch ? State.ALWAYS_ON : State.of(on);
        String action = !allowed ? "Turned off on this server." : !unlocked ? lockedHint
                : !canSwitch ? "Always active, it has no switch." : on ? "Click to disable." : "Click to enable.";
        MutableComponent hover = hover(fullName, what, key == null || key.isUnbound() ? "" : "Key: " + key.getTranslatedKeyMessage().getString(), action, state);
        return new PerkBox(name, state, allowed ? state.text : "Turned off", hover, setting, icon, level, need != null ? need : "Lv. " + level);
    }

    /** One box for every card with a switch that fits this item. Without the card it is locked, so players learn that it exists. */
    private void addCards(ItemStack stack) {
        boolean pickaxe = ToolProgression.isPickaxe(stack);
        boolean shovel = ToolProgression.isShovel(stack);
        boolean hoe = ToolProgression.isHoe(stack);
        boolean shears = ToolProgression.isShears(stack);

        if (AreaMiner.has5x5Upgrade(stack)) {
            addAreaMiningChoice(stack);
        } else if (AreaMiner.hasUpgrade(stack) || pickaxe || shovel || hoe || shears) {
            String what = stack.is(ItemTags.HOES) ? "tills and mines a 3x3 square at once"
                    : stack.getItem() instanceof ShearsItem ? "cuts a 3x3 square at once" : "mines a 3x3 square at once";
            addCard("3x3 Mining", ModItems.AREA_MINING_CARD.get(), "area_mining", AreaMiner.hasUpgrade(stack), ToolConfig.AREA_MINING_ENABLED.get(),
                    AreaMiningMode.of(stack) != AreaMiningMode.ONE, what, "Needs the 3x3 Mining Card (smithing table).",
                    ToolSettingPayload.AREA_MINING, ClientEvents.AREA_MINING_KEY);
        }
        if (AutoSmelt.hasUpgrade(stack) && ToolConfig.AUTO_SMELT_ENABLED.get() && AutoSmelt.isOn(stack) && hasSilkTouch(stack)) {
            // Switched on, but Silk Touch wins: nothing is smelted.
            State state = State.NOT_IN_USE;
            cards.add(new CardBox("Auto Smelt", state, state.text, hover("Auto Smelt", "smelts what you mine", "",
                    "Does not work with Silk Touch." + (EnchantSwitch.isSpare(stack, Enchantments.FORTUNE) ? " Swap to Fortune to use it." : " Switch Silk Touch off to use it."), state),
                    -1, ModItems.AUTO_SMELT_CARD.get(), "auto_smelt"));
        } else if (AutoSmelt.hasUpgrade(stack) || pickaxe || shovel) {
            addCard("Auto Smelt", ModItems.AUTO_SMELT_CARD.get(), "auto_smelt", AutoSmelt.hasUpgrade(stack), ToolConfig.AUTO_SMELT_ENABLED.get(),
                    AutoSmelt.isOn(stack), "smelts what you mine. Does not work with Silk Touch", "Needs the Auto Smelt Card (found in bastion chests).",
                    ToolSettingPayload.AUTO_SMELT, null);
        }
        if (VoidFilter.hasUpgrade(stack) || pickaxe || shovel || hoe || shears || ToolProgression.isAxe(stack) || ToolProgression.isSword(stack)
                || ToolProgression.isBow(stack) || ToolProgression.isFishingRod(stack)) {
            boolean installed = VoidFilter.hasUpgrade(stack);
            addCard("Void Filter", ModItems.VOID_FILTER_CARD.get(), "void_filter", installed, ToolConfig.VOID_FILTER_ENABLED.get(), VoidFilter.isOn(stack),
                    "destroys the drops you chose" + (installed ? ". The Filter button at the top chooses them (" + filterCount(stack) + ")" : ""),
                    "Needs the Void Filter Card (found in stronghold and End City chests).", ToolSettingPayload.VOID_FILTER, null);
        }
        if (Magnet.hasUpgrade(stack) || pickaxe || shovel || hoe || shears || ToolProgression.isAxe(stack) || ToolProgression.isSword(stack)
                || ToolProgression.isBow(stack) || ToolProgression.isTrident(stack)) {
            addCard("Magnet", ModItems.MAGNET_CARD.get(), "magnet", Magnet.hasUpgrade(stack), ToolConfig.MAGNET_ENABLED.get(), Magnet.isOn(stack),
                    CardTooltip.magnetText(stack), "Needs the Magnet Card (smithing table).", ToolSettingPayload.MAGNET, null);
        }
        if (ChestplatePerk.hasSettings(stack)) {
            addCard("Elytra Flight", ModItems.FLIGHT_CARD.get(), "flight", FlightEvents.hasFlight(stack), ToolConfig.FLIGHT_ENABLED.get(),
                    FlightEvents.isOn(stack), "switches all flying with this chestplate on or off",
                    "Needs the Elytra Flight Card (smithing table, diamond or netherite chestplate).", ToolSettingPayload.FLIGHT, null);
            addFlightMode(stack);
        }
        if (stack.is(ItemTags.HEAD_ARMOR)) {
            addPassiveCard(CrashGuard.isAdvanced(stack) ? "Adv. Crash Guard" : "Crash Guard", // the full name doesn't fit
                    CrashGuard.isAdvanced(stack) ? ModItems.ADVANCED_CRASH_GUARD_CARD.get() : ModItems.CRASH_GUARD_CARD.get(),
                    CrashGuard.icon(stack), CrashGuard.hasUpgrade(stack), ToolConfig.CRASH_GUARD_ENABLED.get(), CrashGuard.text(stack),
                    "Needs the Crash Guard Card (smithing table).");
            addPassiveCard("Ocean Card", ModItems.OCEAN_CARD.get(), "ocean", OceanCard.hasUpgrade(stack), ToolConfig.OCEAN_CARD_ENABLED.get(),
                    OceanCard.text(), "Needs the Ocean Card (smithing table).");
            addCard("Diver's Lens", ModItems.DIVERS_LENS.get(), "divers_lens", DiversLens.hasUpgrade(stack), ToolConfig.DIVERS_LENS_ENABLED.get(),
                    DiversLens.isOn(stack), DiversLens.TEXT, "Needs the Diver's Lens (smithing table).", ToolSettingPayload.DIVERS_LENS, null);
        }
        if (MagmaWalker.fits(stack)) {
            boolean enchanted = MagmaWalker.frostLevel(stack) > 0;
            if (enchanted) {
                State state = State.of(MagmaWalker.frostOn(stack));
                cards.add(new CardBox("Frost Walker", state, state.text,
                        hover("Frost Walker", "freezes water while walking", "", state == State.ENABLED ? "Click to disable." : "Click to enable.", state),
                        ToolSettingPayload.FROST_WALKER, Items.ENCHANTED_BOOK, null));
            }
            boolean installed = MagmaWalker.installed(stack);
            if (installed && !enchanted) {
                cards.add(new CardBox("Magma Walker", State.LOCKED, "Needs enchantment",
                        hover("Magma Walker", "forms temporary lava crust", "", "Requires Frost Walker on these boots.", State.LOCKED),
                        -1, ModItems.MAGMA_WALKER_CARD.get(), "magma_walker"));
            } else {
                addCard("Magma Walker", ModItems.MAGMA_WALKER_CARD.get(), "magma_walker", installed,
                        ToolConfig.MAGMA_WALKER_ENABLED.get(), MagmaWalker.isOn(stack),
                        "forms temporary lava crust independently of Frost Walker", "Needs the Magma Walker Card and Frost Walker.",
                        ToolSettingPayload.MAGMA_WALKER, null);
            }
        }
        if (StepAssist.hasUpgrade(stack) || BootsPerk.isBoots(stack)) {
            addCard("Step Assist", ModItems.STEP_ASSIST_CARD.get(), "step_assist", StepAssist.hasUpgrade(stack), ToolConfig.STEP_ASSIST_ENABLED.get(),
                    StepAssist.isOn(stack), "walk up full blocks without jumping", "Needs the Step Assist Card (smithing table).",
                    ToolSettingPayload.STEP_ASSIST, ClientEvents.TOGGLE_STEP_ASSIST_KEY);
        }
        if (Sniper.hasUpgrade(stack) || ToolProgression.isBow(stack) && !ToolProgression.isNormalBow(stack)) addSniper(stack);
        if (pickaxe || shovel || ToolProgression.isTrident(stack)) addEnchantSwitch(stack);

        if (ToolProgression.isShears(stack)) {
            addPassiveCard("Unraveling", ModItems.UNRAVELING_CARD.get(), "unraveling",
                    UnravelingRecipe.installed(stack), ToolConfig.UNRAVELING_ENABLED.get(),
                    "recycle textiles in the crafting grid", "Install an Unraveling Card at a smithing table.");
        }
        // Has no switch, and is only shown when it is installed.
        if (TorchPlacer.hasUpgrade(stack)) {
            addPassiveCard("Torch", ModItems.TORCH_CARD.get(), "torch", true, ToolConfig.TORCH_ENABLED.get(),
                    stack.is(net.minecraft.world.item.Items.BOW) ? "Select torches in the ammo wheel and shoot to place one" : "right-click places a torch for " + ToolConfig.TORCH_DURABILITY_COST.get() + " durability. Sneak if your offhand holds a shield, food or a bucket", "");
        }
        // Soulbound fits everything, so every item shows it.
        addPassiveCard("Soulbound", ModItems.SOULBOUND_CARD.get(), "soulbound", Soulbound.hasUpgrade(stack), ToolConfig.SOULBOUND_ENABLED.get(),
                "stays with you when you die", "Needs the Soulbound Card (smithing table, or found in ancient city chests).");
    }

    /** Is Silk Touch the active enchantment, not the one that is switched out? */
    private static boolean hasSilkTouch(ItemStack stack) {
        return stack.getEnchantments().keySet().stream().anyMatch(enchantment -> enchantment.is(Enchantments.SILK_TOUCH));
    }

    private static String filterCount(ItemStack stack) {
        return VoidFilter.data(stack).items().size() + "/" + VoidFilterData.MAX_ITEMS;
    }

    private void addCard(String name, Item card, String icon, boolean installed, boolean allowed, boolean on, String what, String lockedHint,
                         int setting, KeyMapping key) {
        State state = !allowed || !installed ? State.LOCKED : State.of(on);
        String action = !allowed ? "Turned off on this server." : !installed ? lockedHint : on ? "Click to disable." : "Click to enable.";
        String keyText = key == null || key.isUnbound() ? "" : "Key: " + key.getTranslatedKeyMessage().getString();
        cards.add(new CardBox(name, state, !allowed ? "Turned off" : installed ? state.text : "No card",
                hover(name, what, keyText, action, state), setting, card, icon));
    }

    private void addPassiveCard(String name, Item card, String icon, boolean installed, boolean allowed, String what, String lockedHint) {
        State state = allowed && installed ? State.ALWAYS_ON : State.LOCKED;
        String action = !allowed ? "Turned off on this server." : installed ? "Always active, it has no switch." : lockedHint;
        cards.add(new CardBox(name, state, !allowed ? "Turned off" : installed ? state.text : "No card", hover(name, what, "", action, state), -1, card, icon));
    }

    /** Tools with the 5x5 Mining card: the name shows the chosen pattern, and a click opens AreaMiningScreen. */
    private void addAreaMiningChoice(ItemStack stack) {
        AreaMiningMode mode = AreaMiningMode.of(stack);
        State state = State.of(mode != AreaMiningMode.ONE);
        String name = "Mining: " + mode.label();
        KeyMapping key = ClientEvents.AREA_MINING_KEY;
        cards.add(new CardBox(name, state, state.text, hover(name, "breaks a square of blocks at once: 1x1, 3x3 or " + AreaMiningMode.FIVE.label(),
                key.isUnbound() ? "" : "Key: " + key.getTranslatedKeyMessage().getString(), "Click to choose the size.", state),
                ToolSettingPayload.AREA_MINING, ModItems.AREA_MINING_5X5_CARD.get(), "area_mining_5x5") {
            @Override
            public void onPress(InputWithModifiers input) {
                Minecraft.getInstance().gui.setScreen(new AreaMiningScreen());
            }
        });
    }

    /** Elytra or creative flight: the name and the icon show the one in use. Locked without the Creative Flight card. */
    private void addFlightMode(ItemStack stack) {
        boolean canSwitch = FlightEvents.canSwitchMode(stack);
        boolean creative = FlightEvents.isCreativeMode(stack);
        boolean allowed = ToolConfig.FLIGHT_ENABLED.get() && ToolConfig.CREATIVE_FLIGHT_ENABLED.get();
        String name = !canSwitch ? "Creative Flight" : creative ? "Mode: Creative" : "Mode: Elytra";
        State state = canSwitch ? State.SWAP : State.LOCKED;
        String what = canSwitch && !creative ? "glide like an elytra" : "double-tap jump to fly like in creative mode";
        String action = canSwitch ? "Click to change to " + (creative ? "elytra" : "creative") + " flight."
                : !allowed ? "Turned off on this server." : "Needs the Creative Flight Card (smithing table, chestplate with Elytra Flight).";
        cards.add(new CardBox(name, state, canSwitch ? state.text : allowed ? "No card" : "Turned off", hover(name, what, "", action, state),
                ToolSettingPayload.FLIGHT_MODE, canSwitch && !creative ? ModItems.FLIGHT_CARD.get() : ModItems.CREATIVE_FLIGHT_CARD.get(), "creative_flight"));
    }

    /** Sniper is always active, except on a crossbow with Multishot: then a click swaps the two. */
    private void addSniper(ItemStack stack) {
        String what = "arrows fly straight. When loaded, left-click shoots and right-click zooms";
        if (!Sniper.canSwitch(stack)) {
            addPassiveCard("Sniper", ModItems.SNIPER_CARD.get(), "sniper", Sniper.hasUpgrade(stack), ToolConfig.SNIPER_ENABLED.get(), what,
                    "Needs the Sniper Card (smithing table, or found in ancient city chests).");
            return;
        }
        boolean sniper = Sniper.isActive(stack);
        String name = sniper ? "Sniper" : "Multishot";
        cards.add(new CardBox(name, State.SWAP, State.SWAP.text, hover(name, sniper ? what : "shoots three arrows at once", "",
                "Click to change to " + (sniper ? "Multishot" : "Sniper") + ". Only one works at a time.", State.SWAP),
                ToolSettingPayload.SNIPER_SWITCH, sniper ? ModItems.SNIPER_CARD.get() : Items.ENCHANTED_BOOK, "sniper"));
    }

    /** Silk Touch / Fortune on a pickaxe or shovel, Riptide / Loyalty on a trident. Never off: the name shows the one in use. */
    private void addEnchantSwitch(ItemStack stack) {
        if (EnchantSwitch.hasOnlySilkTouch(stack)) {
            boolean on = hasSilkTouch(stack);
            State state = State.of(on);
            cards.add(new CardBox("Silk Touch", state, state.text, hover("Silk Touch",
                    "blocks drop themselves. Add a Fortune book in an anvil to swap between the two", "", on ? "Click to disable." : "Click to enable.", state),
                    ToolSettingPayload.ENCHANT_SWITCH, on ? Items.ENCHANTED_BOOK : Items.BOOK, null));
            return;
        }
        boolean trident = ToolProgression.isTrident(stack);
        boolean unlocked = EnchantSwitch.canSwitch(stack);
        String both = trident ? "Riptide and Loyalty" : "Silk Touch and Fortune";
        String name = unlocked ? EnchantSwitch.activeName(stack).getString() : "Enchant";
        String item = trident ? "trident" : ToolProgression.isShovel(stack) ? "shovel" : "pickaxe";
        State state = unlocked ? State.SWAP : State.LOCKED;
        String what = "this " + item + " can hold both " + both + ", and only one works at a time" + (trident ? ". Channeling goes with Loyalty" : "");
        String action = unlocked ? "Click to swap them." : "Enchant the " + item + " with one, then add a book with the other in an anvil.";
        cards.add(new CardBox(name, state, state.text, hover(unlocked ? name : both, what, "", action, state),
                ToolSettingPayload.ENCHANT_SWITCH, unlocked ? Items.ENCHANTED_BOOK : Items.BOOK, null));
    }

    private void addCornerButtons(ItemStack stack) {
        if (VoidFilter.hasUpgrade(stack) && ToolConfig.VOID_FILTER_ENABLED.get()) {
            addCornerButton("Filter", "Choose which items the Void Filter destroys (" + filterCount(stack) + ").",
                    () -> Minecraft.getInstance().gui.setScreen(new VoidFilterScreen()));
        }
        if (ShearsPerk.HEDGE_TRIMMER.isUnlocked(stack)) {
            Runnable next = () -> ClientPacketDistributor.sendToServer(new ToolSettingPayload(ToolSettingPayload.HEDGE_TRIMMER_MODE));
            switch (HedgeTrimmer.mode(stack)) {
                case SHEAR -> addCornerButton("Shear",
                        "Hedge Trimmer shears: plants and leaves drop themselves. Click to break them normally instead, for seeds and saplings.", next);
                case BREAK -> addCornerButton("Break",
                        "Hedge Trimmer breaks plants normally: seeds from grass, saplings from leaves. Click to "
                                + (HedgeTrimmer.canVoidDrops(stack) ? "destroy the drops instead: up to " + ToolConfig.HEDGE_TRIMMER_VOID_MAX_BLOCKS.get()
                                + " blocks at once, and extra blocks cost hunger." : "shear them again."), next);
                case VOID -> addCornerButton("Void",
                        "Everything Hedge Trimmer cuts is destroyed. Extra blocks cost hunger. Click to shear again.", next);
            }
        }
    }

    /** Empty hand: always the same five tabs. The ones without anything to show can't be clicked. */
    private void addTabs() {
        Player player = Minecraft.getInstance().player;
        if (player == null || !player.getMainHandItem().isEmpty()) return;
        List<EquipmentSlot> slots = wornSlots(player);
        for (EquipmentSlot slot : WORN_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            // Whatever else you have in your offhand has nothing to do with the shield tab.
            if (slot == EquipmentSlot.OFFHAND && !ToolProgression.isShield(stack)) stack = ItemStack.EMPTY;
            tabs.add(new ArmorTab(slot, stack, slots.contains(slot), slot == selectedSlot(slots)));
        }
    }

    private void addCornerButton(String text, String hint, Runnable onClick) {
        Button button = Button.builder(Component.literal(text), clicked -> onClick.run()).size(CORNER_BUTTON_WIDTH, CORNER_BUTTON_HEIGHT).build();
        button.setTooltip(Tooltip.create(Component.literal(hint)));
        cornerButtons.add(button);
    }

    /** The hover text: the name, what it does, its key if it has one, and what a click does or what is still needed. */
    private static MutableComponent hover(String name, String what, String key, String action, State state) {
        MutableComponent text = Component.literal(name).withStyle(ChatFormatting.WHITE);
        text.append(Component.literal("\n" + sentence(what)).withStyle(ChatFormatting.GRAY));
        if (!key.isEmpty()) text.append(Component.literal("\n" + key).withStyle(ChatFormatting.GRAY));
        ChatFormatting color = state == State.LOCKED || state == State.NOT_IN_USE ? ChatFormatting.RED : state == State.ALWAYS_ON ? ChatFormatting.AQUA : ChatFormatting.YELLOW;
        return text.append(Component.literal("\n" + action).withStyle(color));
    }

    /** "mines more" -> "Mines more." */
    private static String sentence(String text) {
        return Character.toUpperCase(text.charAt(0)) + text.substring(1) + ".";
    }

    // ---------------- Placing them ----------------

    private void placeWidgets() {
        boolean onlyCards = perks.isEmpty();
        // Done takes the last place in the right column. With only cards it goes below both columns.
        rows = onlyCards ? (cards.size() + 1) / 2 : Math.max(perks.size(), cards.size() + 1);
        int below = PADDING + (onlyCards ? DONE_GAP + DONE_HEIGHT : 0);
        if (isArmor(shownStack)) {
            rows = Math.max(rows, ARMOR_ROWS - (onlyCards ? 1 : 0)); // with only cards, Done is a row of its own
        }
        spacing = Math.min(MAX_SPACING, (height - 4 - BOXES_Y - below) / rows);
        panelHeight = BOXES_Y + rows * spacing - BOX_GAP + below;
        if (!tabs.isEmpty()) panelHeight = Math.max(panelHeight, BOXES_Y + ARMOR_ROWS * spacing - BOX_GAP + PADDING);
        panelLeft = (width - PANEL_WIDTH) / 2;
        panelTop = (height - panelHeight) / 2;

        int boxesTop = panelTop + BOXES_Y;
        int boxHeight = spacing - BOX_GAP;
        for (int i = 0; i < perks.size(); i++) {
            place(perks.get(i), panelLeft + PERKS_X, boxesTop + i * spacing, PERKS_WIDTH, boxHeight);
        }
        for (int i = 0; i < cards.size(); i++) {
            if (onlyCards) {
                int x = i % 2 == 0 ? PADDING : PANEL_WIDTH - PADDING - WIDE_COLUMN_WIDTH;
                place(cards.get(i), panelLeft + x, boxesTop + i / 2 * spacing, WIDE_COLUMN_WIDTH, boxHeight);
            } else {
                place(cards.get(i), panelLeft + CARDS_X, boxesTop + i * spacing, CARDS_WIDTH, boxHeight);
            }
        }
        for (int i = 0; i < cornerButtons.size(); i++) {
            Button button = cornerButtons.get(i);
            button.setPosition(panelLeft + PANEL_WIDTH - PADDING - CORNER_BUTTON_WIDTH, panelTop + PADDING + i * (CORNER_BUTTON_HEIGHT + 1));
            addRenderableWidget(button);
        }

        for (int i = 0; i < tabs.size(); i++) {
            // On a very narrow screen the left part of the tabs is outside of it.
            int left = Math.max(0, panelLeft - TAB_WIDTH + TAB_OVERLAP);
            tabs.get(i).setPosition(left, panelTop + i * TAB_HEIGHT);
            tabs.get(i).setSize(panelLeft + TAB_OVERLAP - left, TAB_HEIGHT);
            addRenderableWidget(tabs.get(i));
        }

        Button.Builder done = Button.builder(Component.literal("Done"), button -> onClose())
                .tooltip(Tooltip.create(Component.literal("Close this window. Your settings are already saved on the item.")));
        if (onlyCards) done.bounds(panelLeft + PADDING, panelTop + panelHeight - PADDING - DONE_HEIGHT, PANEL_WIDTH - 2 * PADDING, DONE_HEIGHT);
        else done.bounds(panelLeft + CARDS_X, boxesTop + (rows - 1) * spacing + (boxHeight - Math.min(boxHeight, DONE_HEIGHT)), CARDS_WIDTH, Math.min(boxHeight, DONE_HEIGHT));
        addRenderableWidget(done.build());
    }

    private void place(SettingBox box, int x, int y, int boxWidth, int boxHeight) {
        box.setPosition(x, y);
        box.setSize(boxWidth, boxHeight);
        addRenderableWidget(box);
    }

    @Override
    public void tick() {
        // Make the boxes again when the server sends the item back, or when the player switched to another item.
        if (held() != shownStack) {
            if (hasSettings(held())) rebuildWidgets();
            else onClose();
        }
    }

    // ---------------- Drawing the window ----------------

    /** Everything behind the boxes: the normal Minecraft window, the item with its level, the headings and the level path. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int bottomEdge = panelTop + panelHeight - EDGE_BOTTOM;
        drawPanelPart(graphics, panelTop, 0, EDGE_TOP);
        for (int y = panelTop + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawPanelPart(graphics, y, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawPanelPart(graphics, bottomEdge, EDGE_BOTTOM_Y, EDGE_BOTTOM);

        drawHeader(graphics);
        int headingsY = panelTop + HEADINGS_Y;
        if (perks.isEmpty()) {
            graphics.text(font, "Cards", panelLeft + PADDING, headingsY, HEADING_COLOR, false);
        } else {
            graphics.text(font, "Perks", panelLeft + PERKS_X, headingsY, HEADING_COLOR, false);
            graphics.text(font, "Cards", panelLeft + CARDS_X, headingsY, HEADING_COLOR, false);
            drawPath(graphics);
        }
    }

    private void drawHeader(GuiGraphicsExtractor graphics) {
        int x = panelLeft + PADDING;
        int y = panelTop + PADDING;
        graphics.fill(x, y, x + ITEM_BOX, y + ITEM_BOX, 0xFFFFFFFF);
        graphics.fill(x, y, x + ITEM_BOX - 1, y + ITEM_BOX - 1, DARK_EDGE_COLOR);
        graphics.fill(x + 1, y + 1, x + ITEM_BOX - 1, y + ITEM_BOX - 1, ITEM_BOX_COLOR);
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + 2, y + 2);
        graphics.pose().scale(2, 2);
        graphics.item(shownStack, 0, 0);
        graphics.pose().popMatrix();

        // A very long (renamed) name is cut off before the buttons.
        int textX = panelLeft + HEADER_TEXT_X;
        int textWidth = PANEL_WIDTH - HEADER_TEXT_X - PADDING - (cornerButtons.isEmpty() ? 0 : CORNER_BUTTON_WIDTH + 4);
        String name = font.plainSubstrByWidth(shownStack.getHoverName().getString(), textWidth);
        // Items that only have a card and never level up show just their name.
        if (!ToolProgression.isLevelingTool(shownStack)) {
            graphics.text(font, name, textX, y + ITEM_BOX / 2 - 4, TEXT_COLOR, false);
            return;
        }
        int level = ToolProgression.getLevel(shownStack);
        graphics.text(font, name, textX, y + 3, TEXT_COLOR, false);
        graphics.text(font, "Level " + level, textX, y + 15, LEVEL_COLOR, false);
        boolean full = level >= ToolProgression.tierMaxLevel(shownStack.getItem());
        float progress = full ? 1 : Math.clamp((float) ToolProgression.getProgress(shownStack).xp() / ToolProgression.xpForNextLevel(shownStack, level), 0, 1);
        drawXpBar(graphics, XP_BAR_BACKGROUND, textX, panelTop + XP_BAR_Y, XP_BAR_WIDTH);
        drawXpBar(graphics, XP_BAR_PROGRESS, textX, panelTop + XP_BAR_Y, Math.round(progress * XP_BAR_WIDTH));
    }

    /** Minecraft's XP bar, made shorter: its left part, and its last pixels as the right end. */
    private static void drawXpBar(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int barWidth) {
        int end = 4;
        int middle = Math.min(barWidth, XP_BAR_WIDTH - end);
        if (middle > 0) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, XP_BAR_TEXTURE_WIDTH, XP_BAR_HEIGHT, 0, 0, x, y, middle, XP_BAR_HEIGHT);
        if (barWidth > middle) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, XP_BAR_TEXTURE_WIDTH, XP_BAR_HEIGHT, XP_BAR_TEXTURE_WIDTH - end, 0,
                    x + middle, y, barWidth - middle, XP_BAR_HEIGHT);
        }
    }

    /** The bar next to the perks. Every perk has a line to it, and it is filled up to the level of the item. */
    private void drawPath(GuiGraphicsExtractor graphics) {
        int x = panelLeft + PATH_X;
        int top = panelTop + BOXES_Y;
        int bottom = top + perks.size() * spacing - BOX_GAP;
        graphics.fill(x, top, x + PATH_WIDTH, bottom, DARK_EDGE_COLOR);
        int filled = pathEnd(top + 1, bottom - 1);
        graphics.fill(x + 1, top + 1, x + PATH_WIDTH - 1, filled, PATH_COLOR);
        graphics.fill(x + PATH_WIDTH - 2, top + 1, x + PATH_WIDTH - 1, filled, PATH_SHADE_COLOR);
        for (int i = 0; i < perks.size(); i++) {
            int y = middleOf(i);
            graphics.fill(x - 1, y, panelLeft + PERKS_X, y + 1, perks.get(i).state == State.LOCKED ? DARK_EDGE_COLOR : 0xFFFFFFFF);
        }
    }

    private int middleOf(int perk) {
        return panelTop + BOXES_Y + perk * spacing + (spacing - BOX_GAP) / 2;
    }

    /** Where the filled part ends: between the last perk whose level is reached and the next one, as far as the item is on its way there. */
    private int pathEnd(int top, int bottom) {
        int level = ToolProgression.getLevel(shownStack);
        int fromY = top;
        int fromLevel = 0;
        for (int i = 0; i < perks.size() && perks.get(i).level >= 0; i++) {
            int toLevel = perks.get(i).level;
            if (level < toLevel) return fromY + (middleOf(i) - fromY) * (level - fromLevel) / (toLevel - fromLevel);
            fromLevel = toLevel;
            fromY = middleOf(i) + 1;
        }
        return bottom; // every perk with a level is reached
    }

    /** One horizontal strip of the window: left edge, the middle repeated as often as needed, right edge. */
    private void drawPanelPart(GuiGraphicsExtractor graphics, int y, int textureY, int partHeight) {
        int rightEdge = panelLeft + PANEL_WIDTH - EDGE_SIDE;
        blitPanel(graphics, panelLeft, y, 0, textureY, EDGE_SIDE, partHeight);
        int middleWidth = CHEST_WIDTH - 2 * EDGE_SIDE;
        for (int x = panelLeft + EDGE_SIDE; x < rightEdge; x += middleWidth) {
            blitPanel(graphics, x, y, EDGE_SIDE, textureY, Math.min(middleWidth, rightEdge - x), partHeight);
        }
        blitPanel(graphics, rightEdge, y, CHEST_WIDTH - EDGE_SIDE, textureY, EDGE_SIDE, partHeight);
    }

    private static void blitPanel(GuiGraphicsExtractor graphics, int x, int y, int textureX, int textureY, int partWidth, int partHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y, textureX, textureY,
                partWidth, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    // ---------------- The tabs ----------------

    /** One armor slot, or the shield. A click shows it: tick() sees that another item is shown, and makes the new boxes. */
    private class ArmorTab extends AbstractButton {

        private final EquipmentSlot slot;
        private final ItemStack stack;
        private final Identifier sprite;

        /** stack: what is in the slot, may be empty. hasSettings: false = nothing to show, so it can't be clicked. */
        ArmorTab(EquipmentSlot slot, ItemStack stack, boolean hasSettings, boolean selected) {
            super(0, 0, 0, 0, stack.isEmpty() ? Component.literal(emptyName(slot)) : stack.getHoverName()); // placeWidgets() sets its place and size
            this.slot = slot;
            this.stack = stack;
            active = hasSettings;
            sprite = Identifier.withDefaultNamespace("advancements/tab_left_" + (slot == WORN_SLOTS.getFirst() ? "top" : "middle") + (selected ? "_selected" : ""));
            String hint = stack.isEmpty() ? slot == EquipmentSlot.OFFHAND ? "Hold a shield in your offhand to see its perks." : "Wear one to see its perks."
                    : !hasSettings ? "This gear piece has no perks."
                    : selected ? "You are looking at this one." : "Click to see its perks and cards.";
            // The name again instead of getMessage(), which turns light gray on a tab that can't be clicked.
            Component name = stack.isEmpty() ? Component.literal(emptyName(slot)) : stack.getHoverName();
            setTooltip(Tooltip.create(Component.empty().append(name)
                    .append(Component.literal("\n" + hint).withStyle(hasSettings && !selected ? ChatFormatting.YELLOW : ChatFormatting.GRAY))));
        }

        private static String emptyName(EquipmentSlot slot) {
            return switch (slot) {
                case HEAD -> "No helmet";
                case CHEST -> "No chestplate";
                case LEGS -> "No leggings";
                case FEET -> "No boots";
                default -> "No shield";
            };
        }

        /** Minecraft's own outline for an empty slot in the inventory. */
        private static Identifier emptyIcon(EquipmentSlot slot) {
            return Identifier.withDefaultNamespace("container/slot/" + switch (slot) {
                case HEAD -> "helmet";
                case CHEST -> "chestplate";
                case LEGS -> "leggings";
                case FEET -> "boots";
                default -> "shield";
            });
        }

        @Override
        public void onPress(InputWithModifiers input) {
            shownSlot = slot;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int left = panelLeft - TAB_WIDTH + TAB_OVERLAP;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, left, getY(), TAB_WIDTH, TAB_HEIGHT);
            int iconX = Math.max(0, left + TAB_ICON_X);
            int iconY = getY() + TAB_ICON_Y;
            if (stack.isEmpty()) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, emptyIcon(slot), iconX, iconY, 16, 16);
                return;
            }
            graphics.item(stack, iconX, iconY);
            if (!active) graphics.fill(iconX, iconY, iconX + 16, iconY + 16, TAB_FADE_COLOR);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    // ---------------- The boxes ----------------

    /** A colored box with an icon, a name and its state. Click anywhere on it to switch. */
    private abstract class SettingBox extends AbstractButton {

        /** Kept here because getMessage() turns light gray on a box that can't be clicked, which is hard to read. */
        private final String name;
        final State state;
        private final String stateText;
        private final int setting;

        SettingBox(String name, State state, String stateText, Component hover, int setting) {
            super(0, 0, 0, 0, Component.literal(name)); // placeWidgets() sets its place and size
            this.name = name;
            this.state = state;
            this.stateText = stateText;
            this.setting = setting;
            active = state == State.ENABLED || state == State.DISABLED || state == State.SWAP;
            setTooltip(Tooltip.create(hover));
        }

        abstract void drawIcon(GuiGraphicsExtractor graphics, int x, int middleY);

        /** Text at the right end of the second line, or nothing. */
        String sideText() {
            return "";
        }

        @Override
        public void onPress(InputWithModifiers input) {
            ClientPacketDistributor.sendToServer(new ToolSettingPayload(setting));
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int left = getX();
            int top = getY();
            int right = getRight();
            int bottom = getBottom();
            // The edge turns white when you point at a box you can click. Inside it: a light and a dark side, like Minecraft's buttons.
            graphics.fill(left, top, right, bottom, active && isHoveredOrFocused() ? 0xFFFFFFFF : 0xFF000000);
            graphics.fill(left + 1, top + 1, right - 1, bottom - 1, 0xFFE6E6E6);
            graphics.fill(left + 2, top + 2, right - 1, bottom - 1, 0xFF8F8F8F);
            graphics.fill(left + 2, top + 2, right - 2, bottom - 2, state.boxColor);

            int middle = top + getHeight() / 2;
            drawIcon(graphics, left + ICON_X, middle);
            if (state == State.LOCKED) drawPadlock(graphics, left + ICON_X + ICON_SIZE - 8, middle + 1);
            // Two lines of text, closer together in a low box.
            int lineHeight = getHeight() >= 24 ? 10 : getHeight() >= 22 ? 9 : 8;
            int textY = middle - 8;
            graphics.text(font, name, left + TEXT_X, textY, state == State.LOCKED ? GRAY_TEXT_COLOR : TEXT_COLOR, false);
            graphics.text(font, stateText, left + TEXT_X, textY + lineHeight, state.textColor, false);
            String side = sideText();
            graphics.text(font, side, right - 4 - font.width(side), textY + lineHeight, GRAY_TEXT_COLOR, false);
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
            return wrapDefaultNarrationMessage(getMessage().copy().append(": " + stateText));
        }
    }

    /** A perk. Its icon is icon_on or icon_off in textures/gui/sprites/tooltip (always active ones may have just "icon"). */
    private class PerkBox extends SettingBox {

        /** The level that unlocks it, or -1. */
        private final int level;
        private final String sideText;
        private final String icon;
        private final boolean colored;

        PerkBox(String name, State state, String stateText, Component hover, int setting, String icon, int level, String sideText) {
            super(name, state, stateText, hover, setting);
            this.icon = icon;
            this.level = level;
            this.sideText = sideText;
            colored = state == State.ENABLED || state == State.ALWAYS_ON;
        }

        @Override
        String sideText() {
            return sideText;
        }

        @Override
        void drawIcon(GuiGraphicsExtractor graphics, int x, int middleY) {
            boolean oneIcon = ONE_ICON.contains(icon);
            Identifier sprite = Identifier.fromNamespaceAndPath("toolleveling", "tooltip/" + icon + (!colored ? "_off" : oneIcon ? "" : "_on"));
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, middleY - ICON_SIZE / 2, ICON_SIZE, ICON_SIZE);
        }
    }

    /** Perks whose colored icon has no "_on" in its name, because the tooltip only shows it once it is unlocked. */
    private static final List<String> ONE_ICON =
            List.of("helmet_breath", "clear_sight", "sprint_hunger", "leggings_speed", "slowdown", "green_thumb",
                    "quick_learner", "quick_climb", "quick_recovery");

    /** An upgrade card or enchantment. In color it is the item itself, in gray icon_off in textures/gui/sprites/card. */
    private class CardBox extends SettingBox {

        private final ItemStack item;
        private final String icon;

        /** icon: null when the item has no gray picture (a book). */
        CardBox(String name, State state, String stateText, Component hover, int setting, Item item, String icon) {
            super(name, state, stateText, hover, setting);
            this.item = new ItemStack(item);
            this.icon = icon;
        }

        @Override
        void drawIcon(GuiGraphicsExtractor graphics, int x, int middleY) {
            int top = middleY - CARD_ICON_SIZE / 2;
            if (icon == null || state == State.ENABLED || state == State.ALWAYS_ON || state == State.SWAP) {
                graphics.item(item, x + 1, top);
            } else {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("toolleveling", "card/" + icon + "_off"),
                        x + 1, top, CARD_ICON_SIZE, CARD_ICON_SIZE);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
