package com.dhtdesign.toolleveling.fletching;

import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * One recipe of the Fletching Table for JEI, EMI and their "+" button, made on the server from the loaded recipes.
 * parts: two places for the Modify tab, three for the Craft tab. Each has every item that fits there, with the amount for one batch.
 */
public record FletchingEntry(Identifier id, List<List<ItemStack>> parts, ItemStack result) {

    public static final StreamCodec<RegistryFriendlyByteBuf, FletchingEntry> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, FletchingEntry::id,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs.list(3)), FletchingEntry::parts,
            ItemStack.STREAM_CODEC, FletchingEntry::result,
            FletchingEntry::new);

    public boolean modify() {
        return parts.size() == 2;
    }

    /** How many items of this place one batch uses. */
    public int amount(int part) {
        return parts.get(part).getFirst().getCount();
    }

    /** Whether this item can go in this place. Both sides use this; the server also checks the real recipe. */
    public boolean fits(int part, ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (ItemStack example : parts.get(part)) {
            if (stack.is(example.getItem()) && sameDetails(example, stack)) return true;
        }
        return false;
    }

    /** Only what the example asks for, such as its potion. A name or anything else extra on the player's item is fine. */
    private static boolean sameDetails(ItemStack example, ItemStack stack) {
        if (example.getItem() instanceof PotionFlaskItem) {
            return PotionFlaskItem.hasDrink(stack)
                    && Objects.equals(example.get(DataComponents.POTION_CONTENTS), stack.get(DataComponents.POTION_CONTENTS));
        }
        for (var type : example.getComponentsPatch().keySet()) {
            if (!Objects.equals(example.get(type), stack.get(type))) return false;
        }
        return true;
    }

    /** "Missing: 4 Glowstone Dust, Arrow" for the gray "+" button. */
    public Component missingText(FletchingFill.Plan plan) {
        MutableComponent list = Component.empty();
        boolean first = true;
        for (int part : plan.missing()) {
            if (!first) list.append(", ");
            first = false;
            ItemStack example = parts.get(part).getFirst();
            Component name = example.getHoverName();
            if (parts.get(part).size() > 1) name = Component.translatable("toolleveling.fletching.missing_similar", name);
            list.append(example.getCount() > 1 ? Component.translatable("toolleveling.fletching.needs_count", example.getCount(), name) : name);
        }
        return Component.translatable("toolleveling.fletching.missing", list);
    }
}
