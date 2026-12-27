package com.dhtdesign.toolleveling.toolbelt;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;

/**
 * The Tool Belt: carries 9 tools and swaps them with the tool you are holding (see ToolBelts).
 * It also has a slot for a Repair Kit, one for a Picnic Basket and one for a Totem of Undying. They keep working from there:
 * RepairKitEvents, LunchBoxEvents and BeltTotem look for them in the belt.
 * - Hold the Tool Belt key (R) for the radial menu: client/toolbelt/ToolBeltRadialScreen.
 * - Sneak + right-click opens it: ToolBeltMenu.
 * - In the inventory, right-click a tool or accessory onto the belt (or the belt onto it) to put it in.
 */
public class ToolBeltItem extends Item {

    /** Extra items that fit in the belt although they have no durability: data/toolleveling/tags/item/tool_belt_items.json. */
    private static final TagKey<Item> EXTRA_ITEMS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("toolleveling", "tool_belt_items"));

    public ToolBeltItem(Properties properties) {
        super(properties);
    }

    public static boolean isBelt(ItemStack stack) {
        return stack.getItem() instanceof ToolBeltItem;
    }

    // ---------------- Data ----------------

    public static ToolBeltData data(ItemStack belt) {
        return belt.getOrDefault(ModComponents.TOOL_BELT.get(), ToolBeltData.EMPTY);
    }

    public static void setData(ItemStack belt, ToolBeltData data) {
        belt.set(ModComponents.TOOL_BELT.get(), data);
    }

    /** How many slots take tools (toolBeltToolSlots in the config). */
    public static int openSlots() {
        return ToolConfig.isLoaded() ? ToolConfig.TOOL_BELT_SLOTS.get() : ToolBeltData.MAX_SLOTS;
    }

    /** How many slots to show. More than openSlots if the config was lowered while there were still tools in the last ones. */
    public static int shownSlots(ItemStack belt) {
        return Math.min(ToolBeltData.MAX_SLOTS, Math.max(openSlots(), data(belt).usedSlots()));
    }

    /** Tools, weapons and other equipment you hold, from any mod. No armor, no stacks, and never another Tool Belt. */
    public static boolean canStore(ItemStack stack) {
        if (stack.isEmpty() || stack.getMaxStackSize() != 1 || isBelt(stack) || !stack.canFitInsideContainerItems()) return false;
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.slot().getType() != EquipmentSlot.Type.HAND) return false; // armor, elytra
        return stack.has(DataComponents.MAX_DAMAGE) || stack.has(DataComponents.TOOL) || stack.has(DataComponents.WEAPON)
                || stack.is(Tags.Items.TOOLS) || stack.is(EXTRA_ITEMS);
    }

    /** The accessory slot this item belongs in (ToolBeltData.REPAIR_KIT, PICNIC_BASKET or TOTEM), or -1. */
    public static int accessorySlot(ItemStack stack) {
        if (RepairKitItem.isAutomatic(stack)) return ToolBeltData.REPAIR_KIT;
        if (LunchBoxItem.isAdvanced(stack)) return ToolBeltData.PICNIC_BASKET;
        if (stack.is(Items.TOTEM_OF_UNDYING)) return ToolBeltData.TOTEM;
        return -1;
    }

    /** The accessories from this mod: they take a Soulbound card and once had Curios slots of their own. A totem doesn't. */
    public static boolean isKitOrBasket(ItemStack stack) {
        int slot = accessorySlot(stack);
        return slot == ToolBeltData.REPAIR_KIT || slot == ToolBeltData.PICNIC_BASKET;
    }

    // ---------------- Putting tools and accessories in ----------------

    /** The first empty tool slot, or -1 if the belt is full. */
    public static int freeSlot(ItemStack belt) {
        ToolBeltData data = data(belt);
        for (int slot = 0; slot < openSlots(); slot++) {
            if (data.get(slot).isEmpty()) return slot;
        }
        return -1;
    }

    /** True if this kind of item goes in the belt at all, also if there is no room for it now. */
    private static boolean belongsInBelt(ItemStack stack) {
        return accessorySlot(stack) >= 0 || canStore(stack);
    }

    private static boolean hasRoomFor(ItemStack belt, ItemStack stack) {
        if (belt.getCount() != 1) return false;
        int accessory = accessorySlot(stack);
        return accessory >= 0 ? data(belt).accessory(accessory).isEmpty() : canStore(stack) && freeSlot(belt) >= 0;
    }

    /** Moves this item into the belt: the given stack ends up empty. Returns false, and changes nothing, if it doesn't fit. */
    private static boolean insert(ItemStack belt, ItemStack stack) {
        if (!hasRoomFor(belt, stack)) return false;
        int accessory = accessorySlot(stack);
        ItemStack moved = clean(stack.split(1));
        setData(belt, accessory >= 0 ? data(belt).withAccessory(accessory, moved) : data(belt).withTool(freeSlot(belt), moved));
        return true;
    }

    /** Removes our own note about its belt slot from a tool that goes into a belt. Everything else stays. */
    static ItemStack clean(ItemStack tool) {
        if (tool.isEmpty()) return tool;
        tool.remove(ModComponents.TOOL_BELT_SLOT.get());
        tool.remove(ModComponents.OLD_TOOL_BELT_ID.get());
        return tool;
    }

    /** Belt on the cursor, right-clicked on a tool or accessory in a slot. */
    @Override
    public boolean overrideStackedOnOther(ItemStack belt, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !belongsInBelt(slot.getItem()) || !slot.allowModification(player)) return false;
        boolean fits = hasRoomFor(belt, slot.getItem());
        if (fits) {
            ItemStack tool = slot.safeTake(1, 1, player);
            if (!insert(belt, tool)) slot.set(tool); // can't happen, but never lose it
        }
        finishClick(player, fits);
        return true;
    }

    /** Tool or accessory on the cursor, right-clicked on the belt. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack belt, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess carried) {
        if (action != ClickAction.SECONDARY || !belongsInBelt(other)) return false;
        if (!slot.allowModification(player)) return false; // a crafting result, or the belt that is open right now
        boolean inserted = insert(belt, other);
        // Curios slots hand out a copy of their item, so the changed belt must be put back or the tool would be lost.
        if (inserted) slot.set(belt);
        finishClick(player, inserted);
        return true;
    }

    private static void finishClick(Player player, boolean inserted) {
        player.playSound(inserted ? SoundEvents.BUNDLE_INSERT : SoundEvents.BUNDLE_INSERT_FAIL,
                0.8f, 0.8f + player.getRandom().nextFloat() * 0.4f);
        player.containerMenu.slotsChanged(player.getInventory());
    }

    // ---------------- Using it ----------------

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer serverPlayer) ToolBeltMenu.open(serverPlayer, player.getItemInHand(hand));
        return InteractionResult.SUCCESS;
    }

    /** The belt itself doesn't burn. If something else destroys it (cactus, an explosion), everything in it falls out. */
    @Override
    public void onDestroyed(ItemEntity entity, DamageSource damageSource) {
        ToolBeltData data = data(entity.getItem());
        if (data.isEmpty()) return;
        setData(entity.getItem(), ToolBeltData.EMPTY);
        ItemUtils.onContainerDestroyed(entity, data.allItems().stream());
    }

    /** Switching tools changes the belt. That must not play the "new item in hand" animation. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    // ---------------- Picture in the tooltip ----------------

    /** What the tooltip draws: see client/toolbelt/ToolBeltClient. */
    public record Tooltip(ItemStack belt) implements TooltipComponent {
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack belt) {
        return data(belt).isEmpty() ? Optional.empty() : Optional.of(new Tooltip(belt.copy()));
    }
}
