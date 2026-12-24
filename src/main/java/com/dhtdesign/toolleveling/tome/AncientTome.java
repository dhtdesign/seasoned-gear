package com.dhtdesign.toolleveling.tome;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.upgrade.EnchantSwitch;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

/**
 * Ancient Tomes: one item for all enchantments. Each tome stores one enchantment, like an enchanted book does,
 * at one level above its normal maximum (Fortune III becomes Fortune IV).
 * - Only enchantments that have levels get a tome, also those from other mods. A data pack can leave some out with the tag
 *   data/toolleveling/tags/enchantment/no_ancient_tome.json (curses are in it).
 * - Found only by brushing suspicious blocks, see tools/brush/BrushEvents.
 * - Used in an anvil: item + tome. The item doesn't need to have the enchantment yet.
 */
@EventBusSubscriber(modid = "toolleveling")
public class AncientTome {

    private static final TagKey<Enchantment> NO_TOME = TagKey.create(Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath("toolleveling", "no_ancient_tome"));

    // ---------------- Making tomes ----------------

    /** Every enchantment that gets a tome, in alphabetical order of its id. */
    private static List<Holder.Reference<Enchantment>> enchantments(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .filter(enchantment -> enchantment.value().getMaxLevel() > 1 && !enchantment.is(NO_TOME))
                .sorted(Comparator.comparing(enchantment -> enchantment.key().identifier().getPath()))
                .toList();
    }

    /** One tome of each kind, for the creative tab. */
    public static List<ItemStack> all(HolderLookup.Provider registries) {
        return enchantments(registries).stream().map(AncientTome::create).toList();
    }

    /** A tome with a random enchantment, all equally likely. Empty if no enchantment has levels. */
    public static ItemStack random(HolderLookup.Provider registries, RandomSource random) {
        List<Holder.Reference<Enchantment>> choices = enchantments(registries);
        return choices.isEmpty() ? ItemStack.EMPTY : create(choices.get(random.nextInt(choices.size())));
    }

    private static ItemStack create(Holder<Enchantment> enchantment) {
        ItemEnchantments.Mutable stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        stored.set(enchantment, enchantment.value().getMaxLevel() + 1);
        ItemStack tome = new ItemStack(ModItems.ANCIENT_TOME.get());
        tome.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
        return tome;
    }

    /** The enchantment in a tome, or null for a tome without one (only possible with commands). */
    private static Object2IntMap.Entry<Holder<Enchantment>> stored(ItemStack tome) {
        var entries = tome.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet();
        return entries.isEmpty() ? null : entries.iterator().next();
    }

    /** Name of the enchantment in a tome, e.g. "Fortune IV". */
    public static Component enchantmentName(ItemStack tome) {
        var entry = stored(tome);
        return entry == null ? tome.getHoverName() : Enchantment.getFullname(entry.getKey(), entry.getIntValue());
    }

    // ---------------- Using them in an anvil ----------------

    /** Item + tome. Minecraft's own anvil never goes above the normal maximum, so we make the result ourselves. */
    @SubscribeEvent
    public static void onAnvil(AnvilUpdateEvent event) {
        ItemStack tome = event.getRight();
        if (!tome.is(ModItems.ANCIENT_TOME.get())) return;
        ItemStack result = ToolConfig.isLoaded() && ToolConfig.ANCIENT_TOME_ENABLED.get() ? apply(event.getLeft(), tome) : ItemStack.EMPTY;
        if (result.isEmpty()) {
            event.setCanceled(true); // no result
            return;
        }
        rename(result, event.getName());
        event.setOutput(result);
        event.setXpCost(ToolConfig.ANCIENT_TOME_XP_COST.get());
        event.setMaterialCost(1); // not 0: then a tome would not be used up when the item is renamed at the same time
    }

    /** The item with the tome's enchantment, or an empty stack if they don't go together. */
    private static ItemStack apply(ItemStack item, ItemStack tome) {
        var entry = stored(tome);
        if (entry == null || item.getCount() != 1 || item.is(Items.ENCHANTED_BOOK)) return ItemStack.EMPTY;
        Holder<Enchantment> enchantment = entry.getKey();
        int level = entry.getIntValue();
        if (!item.supportsEnchantment(enchantment)) return ItemStack.EMPTY;
        // A Silk Touch pickaxe takes a Fortune tome as its second enchantment, like it does with a Fortune book.
        if (EnchantSwitch.isSecondEnchantment(item, enchantment)) return EnchantSwitch.withSpare(item, enchantment, level);

        ItemEnchantments current = item.getTagEnchantments();
        if (current.getLevel(enchantment) >= level) return ItemStack.EMPTY;
        for (Holder<Enchantment> other : current.keySet()) {
            if (!other.equals(enchantment) && !Enchantment.areCompatible(enchantment, other)) return ItemStack.EMPTY;
        }
        ItemStack result = item.copy();
        EnchantmentHelper.updateEnchantments(result, enchantments -> enchantments.set(enchantment, level));
        return result;
    }

    /** The name typed in the anvil, the same way Minecraft does it. null = nothing typed yet. */
    public static void rename(ItemStack result, String name) {
        if (name == null) return;
        if (name.isBlank()) {
            result.remove(DataComponents.CUSTOM_NAME);
        } else if (!name.equals(result.getHoverName().getString())) {
            result.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        }
    }

    // ---------------- Keeping the extra level ----------------

    /**
     * Minecraft's anvil lowers an enchantment to its normal maximum when the other item or book has the same one:
     * Fortune IV + a Fortune III book would become Fortune III. This puts the higher level back. Runs after all other changes.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void keepExtraLevels(AnvilUpdateEvent event) {
        ItemStack result = event.getOutput();
        ItemStack left = event.getLeft();
        if (result.isEmpty() || !result.is(left.getItem()) || result.is(Items.ENCHANTED_BOOK)) return;
        keepLevels(result, left);
        if (event.getRight().is(left.getItem())) keepLevels(result, event.getRight());
    }

    private static void keepLevels(ItemStack result, ItemStack source) {
        for (var entry : source.getTagEnchantments().entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();
            int level = entry.getIntValue();
            int now = result.getTagEnchantments().getLevel(enchantment);
            // 0 = this enchantment was refused or removed on purpose
            if (level <= enchantment.value().getMaxLevel() || now == 0 || now >= level) continue;
            EnchantmentHelper.updateEnchantments(result, enchantments -> enchantments.set(enchantment, level));
        }
    }
}
