package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The repair kit. It stores durability (toolleveling:stored_durability), shown as a bar under the item.
 * 1 stored durability repairs exactly 1 durability.
 * - Charge it in a crafting grid: kit + ingots/gems (RepairKitChargeRecipe). Durability per item: repairKitMaterials in the config.
 *   Their storage blocks work too and give 9 times as much (STORAGE_BLOCKS).
 * - Tools (any damaged item): pick up the kit and right-click it onto the item in your inventory, or pick up the
 *   item and right-click it onto the kit. Repairs as much as is stored.
 * - Armor: while the kit is anywhere in your inventory, worn armor that gets low is repaired (RepairKitEvents).
 * - In the accessory slot of a Tool Belt it also auto-repairs held items and items in Curios slots that get low.
 *
 * There are three tiers of the same item class (Tier):
 * - CRUDE holds less (crudeRepairKitCapacity, 1,000) and only works by hand. RepairKitEvents skips it, and it doesn't
 *   fit the Tool Belt, so it never repairs anything by itself.
 * - NORMAL is everything above.
 * - ADVANCED holds more (advancedRepairKitCapacity, 25,000) and has settings for automatic repairs (RepairKitSettings).
 *   Sneak + right-click opens its window (RepairKitMenu), where it can also be charged. So does a right-click on it in the
 *   window of a Tool Belt.
 */
public class RepairKitItem extends Item {

    /** Storage block -> the item it is made of. A block gives 9 times that item's durability, so this follows the config. */
    private static final Map<String, String> STORAGE_BLOCKS = Map.of(
            "minecraft:copper_block", "minecraft:copper_ingot",
            "minecraft:waxed_copper_block", "minecraft:copper_ingot",
            "minecraft:iron_block", "minecraft:iron_ingot",
            "minecraft:gold_block", "minecraft:gold_ingot",
            "minecraft:emerald_block", "minecraft:emerald",
            "minecraft:diamond_block", "minecraft:diamond",
            "minecraft:netherite_block", "minecraft:netherite_ingot");
    private static final int ITEMS_PER_BLOCK = 9;

    /** What one repair point of an old kit is worth. Fixed: it was the default before repair points were removed. */
    private static final int DURABILITY_PER_OLD_POINT = 25;

    public enum Tier {
        CRUDE, NORMAL, ADVANCED
    }

    private final Tier tier;

    public RepairKitItem(Properties properties, Tier tier) {
        super(properties);
        this.tier = tier;
    }

    /** True for the Crude Repair Kit. */
    public static boolean isCrude(ItemStack kit) {
        return isTier(kit, Tier.CRUDE);
    }

    /** True for the Advanced Repair Kit. */
    public static boolean isAdvanced(ItemStack kit) {
        return isTier(kit, Tier.ADVANCED);
    }

    private static boolean isTier(ItemStack kit, Tier tier) {
        return kit.getItem() instanceof RepairKitItem item && item.tier == tier;
    }

    /** True for kits that repair by themselves and fit in a Tool Belt: all but the crude one. */
    public static boolean isAutomatic(ItemStack kit) {
        return kit.getItem() instanceof RepairKitItem && !isCrude(kit);
    }

    // ---------------- Stored durability ----------------

    /**
     * The durability stored in this kit. A kit from before the switch to stored durability still has repair points:
     * they count as 25 durability each. The first repair or charge saves the kit the new way (setStored).
     */
    public static int getStored(ItemStack kit) {
        Integer stored = kit.get(ModComponents.STORED_DURABILITY.get());
        if (stored != null) return stored;
        return kit.getOrDefault(ModComponents.OLD_REPAIR_POINTS.get(), 0) * DURABILITY_PER_OLD_POINT;
    }

    /** Not limited to the capacity: a kit converted from repair points may hold more, until that is used up. */
    public static void setStored(ItemStack kit, int durability) {
        kit.set(ModComponents.STORED_DURABILITY.get(), Math.max(0, durability));
        kit.remove(ModComponents.OLD_REPAIR_POINTS.get());
    }

    /** Most durability this kit can be charged to: crude 1,000, normal 10,000, advanced 25,000 (all in the config). */
    public static int capacity(ItemStack kit) {
        if (isAdvanced(kit)) return ToolConfig.isLoaded() ? ToolConfig.ADVANCED_REPAIR_KIT_CAPACITY.get() : 25000;
        if (isCrude(kit)) return ToolConfig.isLoaded() ? ToolConfig.CRUDE_REPAIR_KIT_CAPACITY.get() : 1000;
        return ToolConfig.isLoaded() ? ToolConfig.REPAIR_KIT_CAPACITY.get() : 10000;
    }

    /**
     * Durability one item gives when charging (0 = can't be used). Storage blocks give 9 times their item's durability,
     * unless the block has its own entry in the repairKitMaterials list.
     */
    public static int durabilityFor(ItemStack stack) {
        if (stack.isEmpty() || !ToolConfig.isLoaded()) return 0;
        Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String id = key.toString();
        int durability = configuredDurability(id);
        if (durability >= 0) return durability;
        String madeOf = STORAGE_BLOCKS.get(id);
        return madeOf == null ? 0 : Math.max(0, configuredDurability(madeOf)) * ITEMS_PER_BLOCK;
    }

    /** Looks an item ID up in the repairKitMaterials list, e.g. "minecraft:diamond=200". Returns -1 if it isn't listed. */
    private static int configuredDurability(String id) {
        for (String entry : ToolConfig.REPAIR_KIT_MATERIALS.get()) {
            int split = entry.lastIndexOf('=');
            if (split <= 0) continue;
            if (!entry.substring(0, split).trim().equals(id)) continue;
            try {
                return Mth.clamp(Integer.parseInt(entry.substring(split + 1).trim()), 0, ToolConfig.MAX_REPAIR_KIT_CAPACITY);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return -1;
    }

    /** Repairs as much of the item's damage as the kits can, 1 stored durability for 1 durability. Returns the durability restored. */
    public static int repair(ItemStack gear, List<ItemStack> kits) {
        if (!gear.isDamageableItem() || !gear.isDamaged()) return 0;
        int damage = gear.getDamageValue();
        int restored = 0;
        for (ItemStack kit : kits) {
            int take = Math.min(getStored(kit), damage - restored);
            if (take <= 0) continue;
            setStored(kit, getStored(kit) - take);
            restored += take;
        }
        if (restored > 0) gear.setDamageValue(damage - restored);
        return restored;
    }

    /**
     * Repairs one item until it has this share of its durability (1.0 = all of it), but uses no more than budget.
     * For the Advanced Repair Kit. Returns the durability restored.
     */
    static int repairUpTo(ItemStack gear, ItemStack kit, double share, int budget) {
        if (!gear.isDamageableItem() || !gear.isDamaged()) return 0;
        int max = gear.getMaxDamage();
        int left = max - gear.getDamageValue();
        int target = Math.min(max, (int) Math.ceil(max * share));
        int restored = Math.min(target - left, Math.min(budget, getStored(kit)));
        if (restored <= 0) return 0;
        setStored(kit, getStored(kit) - restored);
        gear.setDamageValue(gear.getDamageValue() - restored);
        return restored;
    }

    // ---------------- The settings of the Advanced Repair Kit ----------------

    /** What the player chose for this kit, or the defaults from the config. */
    public static RepairKitSettings settings(ItemStack kit) {
        RepairKitSettings saved = kit.get(ModComponents.REPAIR_KIT_SETTINGS.get());
        return saved != null ? saved : RepairKitSettings.defaults();
    }

    public static void setSettings(ItemStack kit, RepairKitSettings settings) {
        kit.set(ModComponents.REPAIR_KIT_SETTINGS.get(), settings);
    }

    /** Seconds between two automatic repairs: "10", or "2.5" if the config says 50 ticks. */
    public static String intervalSeconds(ItemStack kit, boolean inToolBelt) {
        if (inToolBelt && isAdvanced(kit)) {
            int ticks = ToolConfig.isLoaded() ? ToolConfig.ADVANCED_REPAIR_KIT_INTERVAL_TICKS.get() : 200;
            return ticks % 20 == 0 ? String.valueOf(ticks / 20) : String.valueOf(ticks / 20.0);
        }
        if (!ToolConfig.isLoaded()) return "30";
        return String.valueOf(inToolBelt ? ToolConfig.REPAIR_KIT_CURIOS_CHECK_SECONDS.get() : ToolConfig.REPAIR_KIT_CHECK_SECONDS.get());
    }

    /** Sneak + right-click with the Advanced Repair Kit in the hand opens its window. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (tier != Tier.ADVANCED || !player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer serverPlayer) RepairKitMenu.open(serverPlayer, hand);
        return InteractionResult.SUCCESS;
    }

    /** Repairs change the kit. That must not play the "new item in hand" animation. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    // ---------------- Manual repair in the inventory ----------------

    /** Holding the kit on the cursor and right-clicking an item in a slot repairs that item. */
    @Override
    public boolean overrideStackedOnOther(ItemStack kit, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) return false;
        return manualRepair(kit, slot.getItem(), player);
    }

    /** Holding an item on the cursor and right-clicking the kit repairs the held item. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack kit, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess carried) {
        if (action != ClickAction.SECONDARY) return false;
        return manualRepair(kit, other, player);
    }

    private static boolean manualRepair(ItemStack kit, ItemStack gear, Player player) {
        if (gear.isEmpty() || !gear.isDamageableItem() || !gear.isDamaged() || getStored(kit) <= 0) return false;
        if (repair(gear, List.of(kit)) > 0) {
            player.playSound(SoundEvents.ANVIL_USE, 0.4f, 1.4f);
        }
        return true;
    }

    // ---------------- Bar under the item ----------------

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(MAX_BAR_WIDTH * Math.min(1f, getStored(stack) / (float) capacity(stack)));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x55CCFF; // light blue, so it doesn't look like durability
    }

    // ---------------- Tooltip ----------------

    /** "Stored Durability: 7,250 / 10,000". The bar is drawn right under this line, see client/RepairKitBar. */
    public static Component storedLine(ItemStack kit) {
        return Component.literal("Stored Durability: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(number(getStored(kit)) + " / " + number(capacity(kit))).withStyle(ChatFormatting.GREEN));
    }

    /**
     * The kit's tooltip lines. Called from ClientEvents (ItemTooltipEvent) instead of overriding
     * Item.appendHoverText, which Minecraft marks as deprecated.
     * inToolBelt = the kit is in its slot in the Tool Belt, where it has another repair interval.
     */
    public static void addTooltip(ItemStack stack, Consumer<Component> tooltip, boolean ctrl, boolean inToolBelt) {
        tooltip.accept(storedLine(stack));
        if (getStored(stack) > capacity(stack)) {
            tooltip.accept(Component.literal("Over capacity: can't be charged until it is below " + number(capacity(stack)))
                    .withStyle(ChatFormatting.GOLD));
        }
        String beltSeconds = intervalSeconds(stack, true);
        String inventorySeconds = intervalSeconds(stack, false);
        if (isCrude(stack)) {
            tooltip.accept(gray("Manual repairs only"));
        } else if (isAdvanced(stack)) {
            RepairKitSettings settings = settings(stack);
            tooltip.accept(gray("Automatic Repair: ").append(settings.auto()
                    ? Component.literal("Enabled").withStyle(ChatFormatting.GREEN)
                    : Component.literal("Disabled").withStyle(ChatFormatting.RED)));
            tooltip.accept(gray("Repair Mode: ").append(settings.mode().label()));
            if (settings.reserve() > 0) tooltip.accept(gray("Emergency Reserve: " + number(settings.reserve())));
            tooltip.accept(gray("Repair Interval: " + (inToolBelt ? beltSeconds : inventorySeconds) + "s"));
        } else {
            int percent = ToolConfig.isLoaded() ? (int) Math.round(ToolConfig.REPAIR_KIT_THRESHOLD.get() * 100) : 10;
            tooltip.accept(gray("Automatic Repair: ").append(Component.literal("Enabled").withStyle(ChatFormatting.GREEN)));
            tooltip.accept(gray("Repair Threshold: " + percent + "%"));
            tooltip.accept(gray("Repair Interval: " + (inToolBelt ? beltSeconds : inventorySeconds) + "s"));
        }
        if (!ctrl) {
            tooltip.accept(Component.literal("Hold Ctrl for more information")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            return;
        }
        if (isAdvanced(stack)) {
            int place = 1;
            for (RepairKitSettings.Rule rule : settings(stack).rules()) {
                tooltip.accept(gray(place++ + ". ").append(rule.category().label()).append(": ").append(rule.on()
                        ? Component.literal(rule.threshold() + "%").withStyle(ChatFormatting.WHITE)
                        : Component.literal("off").withStyle(ChatFormatting.DARK_GRAY)));
            }
            tooltip.accept(gray("Sneak + right-click to open"));
        }
        tooltip.accept(gray("Right-click it onto tools or armor in your inventory"));
        if (!isCrude(stack)) {
            boolean beltTools = !ToolConfig.isLoaded() || ToolConfig.TOOL_BELT_REPAIR_STORED.get();
            tooltip.accept(gray("In your inventory: repairs worn armor" + (beltTools ? " and Tool Belt tools" : "")
                    + " every " + inventorySeconds + "s"));
            tooltip.accept(gray("In a Tool Belt: also held items, every " + beltSeconds + "s"));
        }
        tooltip.accept(gray("Charge: craft with ingots, gems or their blocks"));
        tooltip.accept(gray("Only takes what fits, so nothing is wasted"));
    }

    private static MutableComponent gray(String text) {
        return Component.literal(text).withStyle(ChatFormatting.GRAY);
    }

    /** 7250 becomes "7,250". */
    public static String number(int value) {
        return String.format(Locale.ROOT, "%,d", value);
    }
}
