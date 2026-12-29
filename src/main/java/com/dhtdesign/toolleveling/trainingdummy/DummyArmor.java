package com.dhtdesign.toolleveling.trainingdummy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;

/**
 * The custom armor of a Training Dummy: copies of four real pieces with everything that is on them, such as their level, enchantments and the
 * data of other mods. They are not items anyone can get: the dummy never drops them, and its window only shows them.
 */
public final class DummyArmor {

    /** In the order of the window. */
    public static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    public static final DummyArmor EMPTY = new DummyArmor(List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY));

    /** A piece whose mod is gone is left out, and the others stay. */
    public static final Codec<DummyArmor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.lenientOptionalFieldOf("head").forGetter(armor -> armor.pieces.get(0)),
            ItemStack.lenientOptionalFieldOf("chest").forGetter(armor -> armor.pieces.get(1)),
            ItemStack.lenientOptionalFieldOf("legs").forGetter(armor -> armor.pieces.get(2)),
            ItemStack.lenientOptionalFieldOf("feet").forGetter(armor -> armor.pieces.get(3))
    ).apply(instance, (head, chest, legs, feet) -> new DummyArmor(List.of(head, chest, legs, feet))));

    public static final StreamCodec<RegistryFriendlyByteBuf, DummyArmor> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, armor -> armor.pieces.get(0),
            ItemStack.OPTIONAL_STREAM_CODEC, armor -> armor.pieces.get(1),
            ItemStack.OPTIONAL_STREAM_CODEC, armor -> armor.pieces.get(2),
            ItemStack.OPTIONAL_STREAM_CODEC, armor -> armor.pieces.get(3),
            (head, chest, legs, feet) -> new DummyArmor(List.of(head, chest, legs, feet)));

    /** Never changed after this. */
    private final List<ItemStack> pieces;

    private DummyArmor(List<ItemStack> pieces) {
        this.pieces = pieces;
    }

    public boolean isEmpty() {
        return pieces.stream().allMatch(ItemStack::isEmpty);
    }

    /** Only for looking at. Whoever wears it needs a copy: an energy shield, for example, changes the piece. */
    public ItemStack piece(EquipmentSlot slot) {
        return pieces.get(SLOTS.indexOf(slot));
    }

    /** With a copy of this piece where it belongs. Something that isn't worn changes nothing. */
    public DummyArmor with(ItemStack piece) {
        EquipmentSlot slot = slotOf(piece);
        return slot == null ? this : with(slot, piece.copyWithCount(1));
    }

    public DummyArmor without(EquipmentSlot slot) {
        return with(slot, ItemStack.EMPTY);
    }

    private DummyArmor with(EquipmentSlot slot, ItemStack piece) {
        List<ItemStack> changed = new ArrayList<>(pieces);
        changed.set(SLOTS.indexOf(slot), piece);
        return new DummyArmor(List.copyOf(changed));
    }

    /** Where this is worn: armor, also from other mods, and things like an elytra or a pumpkin. Null = nowhere. */
    public static EquipmentSlot slotOf(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && SLOTS.contains(equippable.slot()) ? equippable.slot() : null;
    }

    /** What an attribute such as armor becomes with these pieces on, by Minecraft's own rules and limits. */
    public double total(Holder<Attribute> attribute, double own) {
        AttributeInstance instance = new AttributeInstance(attribute, changed -> { });
        instance.setBaseValue(own);
        for (EquipmentSlot slot : SLOTS) add(instance, slot);
        return instance.getValue();
    }

    /** What one piece gives by itself. */
    public double of(EquipmentSlot slot, Holder<Attribute> attribute) {
        AttributeInstance instance = new AttributeInstance(attribute, changed -> { });
        instance.setBaseValue(0);
        add(instance, slot);
        return instance.getValue();
    }

    private void add(AttributeInstance instance, EquipmentSlot slot) {
        ItemStack piece = piece(slot);
        if (piece.isEmpty() || piece.isBroken()) return;
        piece.forEachModifier(slot, (attribute, modifier) -> {
            if (attribute.equals(instance.getAttribute())) instance.addOrUpdateTransientModifier(modifier);
        });
    }

    /** Levels of the Protection enchantment on one piece. */
    public int protection(EquipmentSlot slot, HolderLookup.Provider registries) {
        return registries.lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.PROTECTION).map(protection -> piece(slot).getEnchantmentLevel(protection)).orElse(0);
    }

    public int protection(HolderLookup.Provider registries) {
        return SLOTS.stream().mapToInt(slot -> protection(slot, registries)).sum();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof DummyArmor armor)) return false;
        for (int i = 0; i < pieces.size(); i++) {
            if (!ItemStack.matches(pieces.get(i), armor.pieces.get(i))) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (ItemStack piece : pieces) hash = 31 * hash + ItemStack.hashItemAndComponents(piece);
        return hash;
    }

    @Override
    public String toString() {
        return pieces.toString();
    }
}
