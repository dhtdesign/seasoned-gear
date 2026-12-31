package com.dhtdesign.toolleveling.lunchbox;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Everything a Lunch Box remembers, saved on the item as toolleveling:lunch_box.
 * It never changes by itself: every with... method returns a changed copy that must be put back on the item.
 *
 * @param food      the food in each slot
 * @param selected  the slot the player chose (used by the Selected mode)
 * @param mode      how the box picks what to eat
 * @param locks     the locked slots, one bit per slot
 * @param autoEat   automatic eating on or off (Advanced Lunch Box only)
 * @param threshold automatic eating starts at this many hunger points or less. 0 = use the config's number
 * @param eating    the slot being eaten right now, or -1. Chosen when eating starts, so it can't switch halfway
 * @param lastEaten the kind of food eaten last (used by the Variety mode)
 * @param fillToFull continue eating after the threshold is crossed, until hunger is full
 */
public record LunchBoxData(ItemContainerContents food, int selected, Mode mode, int locks, boolean autoEat,
                           int threshold, int eating, Optional<Identifier> lastEaten, boolean fillToFull) {

    /** The most slots a box can have: three rows with the maximum upgrade multiplier. */
    public static final int MAX_SLOTS = 27;

    public enum Mode implements StringRepresentable {
        SELECTED("selected"),
        SEQUENTIAL("sequential"),
        HUNGER("hunger"),
        SATURATION("saturation"),
        VARIETY("variety");

        public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);
        private final String id;

        Mode(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }

        public Component label() {
            return Component.translatable("toolleveling.lunch_box.mode." + id);
        }

        public Component description() {
            return Component.translatable("toolleveling.lunch_box.mode." + id + ".description");
        }

        /** The mode with this number, or SELECTED for a number that doesn't exist. */
        public static Mode byNumber(int number) {
            return number >= 0 && number < values().length ? values()[number] : SELECTED;
        }
    }

    /** A new box: empty, first slot selected, automatic eating on. */
    public static final LunchBoxData EMPTY =
            new LunchBoxData(ItemContainerContents.EMPTY, 0, Mode.SELECTED, 0, true, 0, -1, Optional.empty(), true);

    public static final Codec<LunchBoxData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemContainerContents.CODEC.optionalFieldOf("food", ItemContainerContents.EMPTY).forGetter(LunchBoxData::food),
            Codec.INT.optionalFieldOf("selected", 0).forGetter(LunchBoxData::selected),
            Mode.CODEC.optionalFieldOf("mode", Mode.SELECTED).forGetter(LunchBoxData::mode),
            Codec.INT.optionalFieldOf("locks", 0).forGetter(LunchBoxData::locks),
            Codec.BOOL.optionalFieldOf("auto_eat", true).forGetter(LunchBoxData::autoEat),
            Codec.INT.optionalFieldOf("threshold", 0).forGetter(LunchBoxData::threshold),
            Codec.INT.optionalFieldOf("eating", -1).forGetter(LunchBoxData::eating),
            Identifier.CODEC.optionalFieldOf("last_eaten").forGetter(LunchBoxData::lastEaten),
            Codec.BOOL.optionalFieldOf("fill_to_full", true).forGetter(LunchBoxData::fillToFull)
    ).apply(instance, LunchBoxData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, LunchBoxData> STREAM_CODEC = StreamCodec.composite(
            ItemContainerContents.STREAM_CODEC, LunchBoxData::food,
            ByteBufCodecs.VAR_INT, LunchBoxData::selected,
            ByteBufCodecs.VAR_INT.map(Mode::byNumber, Mode::ordinal), LunchBoxData::mode,
            ByteBufCodecs.VAR_INT, LunchBoxData::locks,
            ByteBufCodecs.BOOL, LunchBoxData::autoEat,
            ByteBufCodecs.VAR_INT, LunchBoxData::threshold,
            ByteBufCodecs.VAR_INT, LunchBoxData::eating,
            ByteBufCodecs.optional(Identifier.STREAM_CODEC), LunchBoxData::lastEaten,
            ByteBufCodecs.BOOL, LunchBoxData::fillToFull,
            LunchBoxData::new);

    // ---------------- Reading ----------------

    /** How many slots are in use, counted up to the last one with food in it. */
    public int usedSlots() {
        return food.getSlots();
    }

    public boolean isEmpty() {
        return usedSlots() == 0;
    }

    /** A copy of the food in this slot. Changing it does not change the box. */
    public ItemStack get(int slot) {
        if (slot < 0 || slot >= food.getSlots()) return ItemStack.EMPTY;
        return food.getTemplateInSlot(slot).map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    public boolean isLocked(int slot) {
        return (locks & 1 << slot) != 0;
    }

    /** How many pieces of food are in the box, all slots together. */
    public int totalCount() {
        int total = 0;
        for (ItemStackTemplate stack : food.nonEmptyItems()) total += stack.count();
        return total;
    }

    /** How many pieces of this kind of food are in the box, all slots together. */
    public int countOf(ItemStack kind) {
        int total = 0;
        for (int slot = 0; slot < usedSlots(); slot++) {
            ItemStack stack = get(slot);
            if (ItemStack.isSameItemSameComponents(stack, kind)) total += stack.getCount();
        }
        return total;
    }

    // ---------------- Changing ----------------

    /** Replaces all food. Eating stops: the slot being eaten may hold something else now. */
    public LunchBoxData withFood(ItemContainerContents newFood) {
        return new LunchBoxData(newFood, selected, mode, locks, autoEat, threshold, -1, lastEaten, fillToFull);
    }

    public LunchBoxData withFood(int slot, ItemStack stack) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < Math.max(usedSlots(), slot + 1); i++) stacks.add(i == slot ? stack : get(i));
        return withFood(ItemContainerContents.fromItems(stacks));
    }

    public LunchBoxData withSelected(int slot) {
        return new LunchBoxData(food, slot, mode, locks, autoEat, threshold, eating, lastEaten, fillToFull);
    }

    public LunchBoxData withMode(Mode newMode) {
        return new LunchBoxData(food, selected, newMode, locks, autoEat, threshold, eating, lastEaten, fillToFull);
    }

    public LunchBoxData withLockSwitched(int slot) {
        return new LunchBoxData(food, selected, mode, locks ^ 1 << slot, autoEat, threshold, eating, lastEaten, fillToFull);
    }

    public LunchBoxData withAutoEat(boolean on) {
        return new LunchBoxData(food, selected, mode, locks, on, threshold, eating, lastEaten, fillToFull);
    }

    public LunchBoxData withFillToFull(boolean on) {
        return new LunchBoxData(food, selected, mode, locks, autoEat, threshold, eating, lastEaten, on);
    }

    public LunchBoxData withThreshold(int hungerPoints) {
        return new LunchBoxData(food, selected, mode, locks, autoEat, hungerPoints, eating, lastEaten, fillToFull);
    }

    public LunchBoxData withEating(int slot) {
        return new LunchBoxData(food, selected, mode, locks, autoEat, threshold, slot, lastEaten, fillToFull);
    }

    public LunchBoxData withLastEaten(Identifier item) {
        return new LunchBoxData(food, selected, mode, locks, autoEat, threshold, eating, Optional.of(item), fillToFull);
    }
}
