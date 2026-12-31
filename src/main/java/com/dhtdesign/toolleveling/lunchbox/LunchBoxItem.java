package com.dhtdesign.toolleveling.lunchbox;

import com.dhtdesign.toolleveling.utilityupgrade.Restocking;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

/**
 * The Lunch Box (3 slots) and the Advanced Lunch Box (9 slots, automatic eating): carry food and eat straight from it.
 * - Hold right-click to eat, sneak + right-click to open it (LunchBoxMenu).
 * - In the inventory, right-click food onto the box (or the box onto food) to put it in.
 * - FoodRules decides which food is next. LunchBoxEvents does the automatic eating.
 *
 * The food eats itself: the box hands one piece to the food's own eating code, so hunger, effects, sounds, bowls,
 * advancements and special food from other mods all work as if you ate it from your hand.
 */
public class LunchBoxItem extends Item {

    private final boolean advanced;

    public LunchBoxItem(Properties properties, boolean advanced) {
        super(properties);
        this.advanced = advanced;
    }

    public static boolean isLunchBox(ItemStack stack) {
        return stack.getItem() instanceof LunchBoxItem;
    }

    public static boolean isAdvanced(ItemStack stack) {
        return stack.getItem() instanceof LunchBoxItem box && box.advanced;
    }

    // ---------------- Data ----------------

    public static LunchBoxData data(ItemStack box) {
        return box.getOrDefault(ModComponents.LUNCH_BOX.get(), LunchBoxData.EMPTY);
    }

    public static void setData(ItemStack box, LunchBoxData data) {
        Restocking.rememberSelected(box, LunchBoxItem.data(box).get(LunchBoxItem.data(box).selected()));
        box.set(ModComponents.LUNCH_BOX.get(), data);
        Restocking.rememberSelected(box, data.get(data.selected()));
        for (int i = 0; i < data.usedSlots(); i++) UtilityUpgrades.remember(box, data.get(i));
    }

    /** How many slots take food: 3, or 9 for the advanced one (both in the config). */
    public static int openSlots(ItemStack box) {
        if (isAdvanced(box)) return UtilityUpgrades.capacity(box, ToolConfig.isLoaded() ? ToolConfig.ADVANCED_LUNCH_BOX_SLOTS.get() : 9);
        return ToolConfig.isLoaded() ? ToolConfig.LUNCH_BOX_SLOTS.get() : 3;
    }

    /** How many slots to show. More than openSlots if the config was lowered while there was still food in the last ones. */
    public static int shownSlots(ItemStack box) {
        return Math.min(LunchBoxData.MAX_SLOTS, Math.max(openSlots(box), data(box).usedSlots()));
    }

    /** Automatic eating starts at this many hunger points or less. */
    public static int threshold(ItemStack box) {
        int own = data(box).threshold();
        if (own > 0) return own;
        return ToolConfig.isLoaded() ? ToolConfig.LUNCH_BOX_AUTO_EAT_THRESHOLD.get() : 14;
    }

    // ---------------- Settings ----------------

    public static final int SELECT_SLOT = 0;
    public static final int SET_MODE = 1;
    public static final int SWITCH_LOCK = 2;
    public static final int SET_AUTO_EAT = 3;
    public static final int SET_THRESHOLD = 4;
    public static final int SET_FILL_TO_FULL = 5;
    public static final int RESTOCK_SETTING = 6;

    /** Changes one setting. Values that make no sense are ignored: they come from the player's game. */
    public static void change(ItemStack box, int setting, int value) {
        if (!isLunchBox(box)) return;
        LunchBoxData data = data(box);
        boolean isSlot = value >= 0 && value < shownSlots(box);
        switch (setting) {
            // Choosing a food only makes sense in the Selected mode, so this also switches to it.
            case SELECT_SLOT -> {
                if (isSlot) setData(box, data.withSelected(value).withMode(LunchBoxData.Mode.SELECTED));
            }
            case SET_MODE -> setData(box, data.withMode(LunchBoxData.Mode.byNumber(value)));
            case SWITCH_LOCK -> {
                if (isSlot) setData(box, data.withLockSwitched(value));
            }
            case SET_AUTO_EAT -> {
                if (isAdvanced(box)) setData(box, data.withAutoEat(value != 0));
            }
            case SET_THRESHOLD -> {
                if (isAdvanced(box) && value >= 1 && value <= 19) setData(box, data.withThreshold(value));
            }
            case SET_FILL_TO_FULL -> {
                if (isAdvanced(box) && (value == 0 || value == 1)) setData(box, data.withFillToFull(value == 1));
            }
            case RESTOCK_SETTING -> UtilityUpgrades.change(box, value);
            default -> { }
        }
    }

    // ---------------- Putting food in ----------------

    /** Puts as much of this food in the box as fits, and shrinks the given stack by that number. Returns that number. */
    public static int insert(ItemStack box, ItemStack stack) {
        if (box.getCount() != 1 || !FoodRules.canStore(stack)) return 0;
        LunchBoxData data = data(box);
        if (data.usedSlots() > openSlots(box)) return 0;
        int before = stack.getCount();
        // First fill up stacks of the same food, then the empty slots.
        for (boolean emptySlots : new boolean[] {false, true}) {
            for (int slot = 0; slot < openSlots(box) && !stack.isEmpty(); slot++) {
                ItemStack inside = data.get(slot);
                if (inside.isEmpty() != emptySlots) continue;
                if (!emptySlots && !ItemStack.isSameItemSameComponents(inside, stack)) continue;
                int moved = Math.min(stack.getCount(), stack.getMaxStackSize() - inside.getCount());
                if (moved <= 0) continue;
                data = data.withFood(slot, stack.copyWithCount(inside.getCount() + moved));
                stack.shrink(moved);
            }
        }
        int inserted = before - stack.getCount();
        if (inserted > 0) setData(box, data);
        return inserted;
    }

    /** Box on the cursor, right-clicked on food in a slot. */
    @Override
    public boolean overrideStackedOnOther(ItemStack box, Slot slot, ClickAction action, Player player) {
        ItemStack other = slot.getItem();
        if (action != ClickAction.SECONDARY || !FoodRules.canStore(other) || !slot.allowModification(player)) return false;
        // Try it on a copy first, so we only take out of the slot what really fits.
        int fits = insert(box.copy(), other.copy());
        if (fits > 0) insert(box, slot.safeTake(fits, fits, player));
        finishClick(player, fits > 0);
        return true;
    }

    /** Food on the cursor, right-clicked on the box. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack box, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess carried) {
        if (action != ClickAction.SECONDARY || !FoodRules.canStore(other)) return false;
        if (!slot.allowModification(player)) return false; // a crafting result, or the box that is open right now
        boolean inserted = insert(box, other) > 0;
        // Curios slots hand out a copy of their item, so the changed box must be put back or food would be lost.
        if (inserted) slot.set(box);
        finishClick(player, inserted);
        return true;
    }

    private static void finishClick(Player player, boolean inserted) {
        SoundEvent sound = inserted ? SoundEvents.BUNDLE_INSERT : SoundEvents.BUNDLE_INSERT_FAIL;
        player.playSound(sound, 0.8f, 0.8f + player.getRandom().nextFloat() * 0.4f);
        player.containerMenu.slotsChanged(player.getInventory());
    }

    /** Lava, cactus and so on: the food falls out, like with a bundle. */
    @Override
    public void onDestroyed(ItemEntity entity, DamageSource damageSource) {
        LunchBoxData data = data(entity.getItem());
        if (data.isEmpty()) return;
        setData(entity.getItem(), data.withFood(ItemContainerContents.EMPTY));
        ItemUtils.onContainerDestroyed(entity, data.food().nonEmptyItemCopyStream());
    }

    // ---------------- Eating ----------------

    /** Would a right-click start eating something from this box? */
    public static boolean canEatFrom(ItemStack box, Player player) {
        LunchBoxData data = data(box);
        int slot = FoodRules.nextSlot(data, player, false);
        return slot >= 0 && FoodRules.canEatNow(player, data.get(slot));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack box = player.getItemInHand(hand);
        if (player.isSecondaryUseActive()) {
            if (player instanceof ServerPlayer serverPlayer) LunchBoxMenu.open(serverPlayer, hand);
            return InteractionResult.SUCCESS;
        }
        LunchBoxData data = data(box);
        int slot = FoodRules.nextSlot(data, player, false);
        if (slot < 0) {
            if (player instanceof ServerPlayer serverPlayer) serverPlayer.sendSystemMessage(nothingToEat(data), true);
            return InteractionResult.FAIL;
        }
        if (!FoodRules.canEatNow(player, data.get(slot))) return InteractionResult.FAIL;

        setData(box, data.withEating(slot)); // from here on the box behaves like this food
        if (box.getUseDuration(player) <= 0) {
            eat(box, slot, level, player); // food without an eating time
        } else {
            player.startUsingItem(hand);
        }
        return InteractionResult.CONSUME;
    }

    private static Component nothingToEat(LunchBoxData data) {
        String reason;
        if (data.isEmpty()) reason = "empty";
        else if (data.mode() == LunchBoxData.Mode.SELECTED) reason = "slot_empty";
        else reason = "all_kept";
        return Component.translatable("toolleveling.lunch_box.message." + reason).withStyle(ChatFormatting.YELLOW);
    }

    /** The food being eaten from this box, or EMPTY. */
    private static ItemStack eatingFood(ItemStack box) {
        LunchBoxData data = data(box);
        return data.get(data.eating());
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack box) {
        ItemStack food = eatingFood(box);
        return food.isEmpty() ? ItemUseAnimation.NONE : food.getUseAnimation();
    }

    @Override
    public int getUseDuration(ItemStack box, LivingEntity user) {
        ItemStack food = eatingFood(box);
        return food.isEmpty() ? 0 : food.getUseDuration(user);
    }

    /** Eating sounds and crumbs of the food itself. */
    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack box, int ticksRemaining) {
        ItemStack food = eatingFood(box);
        if (!food.isEmpty()) food.onUseTick(level, user, ticksRemaining);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack box, Level level, LivingEntity user) {
        LunchBoxData data = data(box);
        if (user instanceof Player player && !data.get(data.eating()).isEmpty()) eat(box, data.eating(), level, player);
        return box; // the box always stays in the hand
    }

    /** Eats one piece of the food in this slot. Also used by automatic eating. */
    static void eat(ItemStack box, int slot, Level level, Player player) {
        ItemStack kind = data(box).get(slot).copyWithCount(1);
        ItemStack piece = kind.copy();
        ItemStack leftover = piece.finishUsingItem(level, player); // the food's own code: hunger, effects, bowl ...
        // Other mods listen for this to see what a player ate.
        leftover = EventHooks.onItemUseFinish(player, kind.copy(), 0, leftover);
        if (level.isClientSide()) return; // the server decides what is left in the box and sends it

        LunchBoxData data = data(box);
        if (!player.hasInfiniteMaterials()) { // free in Creative, like eating from your hand
            ItemStack rest = data.get(slot);
            rest.shrink(1);
            if (rest.isEmpty() && FoodRules.canStore(leftover)) {
                rest = leftover; // food that is eaten in several bites stays in its slot
                leftover = ItemStack.EMPTY;
            }
            data = data.withFood(slot, rest);
        } else {
            leftover = ItemStack.EMPTY;
        }
        setData(box, data.withEating(-1).withLastEaten(BuiltInRegistries.ITEM.getKey(kind.getItem())));
        if (!leftover.isEmpty()) player.handleExtraItemsCreatedOnUse(leftover); // to the inventory, or dropped if it is full
    }

    /** Swapping to another box while eating only goes on if that one is eating the same food. */
    @Override
    public boolean canContinueUsing(ItemStack oldStack, ItemStack newStack) {
        if (oldStack == newStack) return true;
        return ItemStack.isSameItem(oldStack, newStack)
                && ItemStack.isSameItemSameComponents(eatingFood(oldStack), eatingFood(newStack));
    }

    /** The box changes with every bite. That must not play the "new item in hand" animation. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    // ---------------- Bar under the item, picture in the tooltip ----------------

    private static float fullness(ItemStack box) {
        LunchBoxData data = data(box);
        float full = 0;
        for (int slot = 0; slot < data.usedSlots(); slot++) {
            ItemStack stack = data.get(slot);
            if (!stack.isEmpty()) full += stack.getCount() / (float) stack.getMaxStackSize();
        }
        return Math.min(1f, full / shownSlots(box));
    }

    @Override
    public boolean isBarVisible(ItemStack box) {
        return !data(box).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack box) {
        return Math.max(1, Math.round(MAX_BAR_WIDTH * fullness(box)));
    }

    @Override
    public int getBarColor(ItemStack box) {
        return 0xFF7087FF; // blue, like a bundle and the quiver
    }

    /** What the tooltip draws: see client/lunchbox/LunchBoxClient. */
    public record Tooltip(ItemStack box) implements TooltipComponent {
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack box) {
        return data(box).isEmpty() ? Optional.empty() : Optional.of(new Tooltip(box.copy()));
    }
}
