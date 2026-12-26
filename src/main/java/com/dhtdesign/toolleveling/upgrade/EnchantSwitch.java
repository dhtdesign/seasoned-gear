package com.dhtdesign.toolleveling.upgrade;

import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.tome.AncientTome;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.GrindstoneEvent;

/**
 * Enchantments that Minecraft doesn't allow together, on one item: Silk Touch and Fortune on a pickaxe or shovel, Riptide and Loyalty on a trident.
 * Only one side is ever active: the other one waits in toolleveling:spare_enchant, and the Tool Settings screen swaps them.
 * Channeling belongs to Loyalty's side, because Minecraft doesn't allow it with Riptide either.
 *
 * Getting both: anvil with an item that has one side (left) and an enchanted book with the other (right).
 * The book's enchantment is stored as the spare. Costs ANVIL_XP_COST levels (a guess), plus the normal price of the book's other
 * enchantments, and uses up the book. A grindstone takes off both sides.
 */
@EventBusSubscriber(modid = "toolleveling")
public class EnchantSwitch {

    private static final int ANVIL_XP_COST = 5;
    /** At 40 levels the anvil says "Too Expensive!". */
    private static final int MAX_ANVIL_COST = 39;

    /** Which side of this item's switch an enchantment is on: 1 or 2, or 0 when it has nothing to do with the switch. */
    private static int side(ItemStack stack, Holder<Enchantment> enchant) {
        if (ToolProgression.isTrident(stack)) {
            return enchant.is(Enchantments.RIPTIDE) ? 1 : enchant.is(Enchantments.LOYALTY) || enchant.is(Enchantments.CHANNELING) ? 2 : 0;
        }
        return enchant.is(Enchantments.SILK_TOUCH) ? 1 : enchant.is(Enchantments.FORTUNE) ? 2 : 0;
    }

    /** The active enchantments of the switch: Silk Touch or Fortune, Riptide, or Loyalty and Channeling. */
    private static ItemEnchantments active(ItemStack stack) {
        ItemEnchantments.Mutable found = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getTagEnchantments().entrySet()) {
            if (side(stack, entry.getKey()) != 0) found.set(entry.getKey(), entry.getIntValue());
        }
        return found.toImmutable();
    }

    private static ItemEnchantments spare(ItemStack stack) {
        return stack.getOrDefault(ModComponents.SPARE_ENCHANT.get(), ItemEnchantments.EMPTY);
    }

    /** True when the item has both sides: one active and one spare. The switch button is locked otherwise. */
    public static boolean canSwitch(ItemStack stack) {
        return hasSpare(stack) && !active(stack).isEmpty();
    }

    /** "Fortune III", or "Loyalty III, Channeling". */
    private static Component names(ItemEnchantments enchantments) {
        MutableComponent names = Component.empty();
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (!names.getSiblings().isEmpty()) names.append(", ");
            names.append(Component.literal(Enchantment.getFullname(entry.getKey(), entry.getIntValue()).getString()));
        }
        return names;
    }

    /** Name of the active one for the button, e.g. "Fortune III". Loyalty goes before Channeling: there is room for one. */
    public static Component activeName(ItemStack stack) {
        Object2IntMap.Entry<Holder<Enchantment>> shown = null;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : active(stack).entrySet()) {
            if (shown == null || shown.getKey().is(Enchantments.CHANNELING)) shown = entry;
        }
        return shown == null ? Component.literal("none") : Enchantment.getFullname(shown.getKey(), shown.getIntValue());
    }

    /** Tooltip line for the spare side, e.g. "Switch to: Silk Touch". */
    public static Component spareLine(ItemStack stack) {
        return Component.literal("Switch to: ").append(names(spare(stack))).withStyle(ChatFormatting.DARK_PURPLE);
    }

    public static boolean hasSpare(ItemStack stack) {
        return !spare(stack).isEmpty();
    }

    /** Does the item have this enchantment, but switched out right now? */
    public static boolean isSpare(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        return spare(stack).keySet().stream().anyMatch(enchant -> enchant.is(enchantment));
    }

    /** Called from the Tool Settings screen: swaps the active and spare enchantments on the held item. */
    public static void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!canSwitch(stack)) return;
        ItemEnchantments oldActive = active(stack);
        ItemEnchantments oldSpare = spare(stack);
        EnchantmentHelper.updateEnchantments(stack, mutable -> {
            mutable.removeIf(enchant -> side(stack, enchant) != 0);
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : oldSpare.entrySet()) mutable.set(entry.getKey(), entry.getIntValue());
        });
        stack.set(ModComponents.SPARE_ENCHANT.get(), oldActive);

        player.sendSystemMessage(Component.literal("Now using ").append(names(oldSpare))
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    /** Only pickaxes, shovels and tridents have the switch. (Hoes can have the 3x3 card too, but no switch.) */
    private static boolean fits(ItemStack stack) {
        if (ToolProgression.isTrident(stack) || ToolProgression.isPickaxe(stack) || ToolProgression.isShovel(stack)) return true;
        return AreaMiner.hasUpgrade(stack) && !stack.is(ItemTags.HOES);
    }

    /** True for an item with one side active, when this enchantment is on the other side. */
    public static boolean isSecondEnchantment(ItemStack stack, Holder<Enchantment> enchant) {
        int side = fits(stack) ? side(stack, enchant) : 0;
        return side != 0 && active(stack).keySet().stream().anyMatch(other -> side(stack, other) != side);
    }

    /** A copy of the item with this enchantment added to its spare side. Empty if its spare already has this level or more. */
    public static ItemStack withSpare(ItemStack stack, Holder<Enchantment> enchant, int level) {
        if (spare(stack).getLevel(enchant) >= level) return ItemStack.EMPTY;
        ItemEnchantments.Mutable spare = new ItemEnchantments.Mutable(spare(stack));
        spare.removeIf(other -> side(stack, other) != side(stack, enchant)); // never both sides, also after a grindstone
        spare.set(enchant, level);
        ItemStack result = stack.copy();
        result.set(ModComponents.SPARE_ENCHANT.get(), spare.toImmutable());
        return result;
    }

    /** Anvil: pickaxe or shovel with Silk Touch + book with Fortune, trident with Loyalty + book with Riptide (or the other way round). */
    @SubscribeEvent
    public static void onAnvil(AnvilUpdateEvent event) {
        ItemStack item = event.getLeft();
        ItemStack book = event.getRight();
        if (book.is(ModItems.ANCIENT_TOME.get())) return; // see tome/AncientTome
        // A pickaxe or shovel that already holds both is done. A trident can still get Channeling next to a spare Loyalty.
        if (hasSpare(item) && !ToolProgression.isTrident(item)) return;

        ItemEnchantments bookEnchants = book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemStack result = ItemStack.EMPTY;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : bookEnchants.entrySet()) {
            // The book must hold the OTHER side (Silk Touch if the tool has Fortune, and the other way round).
            if (!isSecondEnchantment(item, entry.getKey())) continue;
            ItemStack next = withSpare(result.isEmpty() ? item : result, entry.getKey(), entry.getIntValue());
            if (!next.isEmpty()) result = next;
        }
        if (result.isEmpty()) return;
        int cost = ANVIL_XP_COST + addOtherEnchantments(result, bookEnchants);
        AncientTome.rename(result, event.getName());
        event.setOutput(result);
        event.setXpCost(Math.min(cost, MAX_ANVIL_COST));
        event.setMaterialCost(1);
    }

    /** The rest of the book, by Minecraft's own rules: two of the same level make one level more. Returns the extra experience levels. */
    private static int addOtherEnchantments(ItemStack result, ItemEnchantments bookEnchants) {
        int cost = 0;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : bookEnchants.entrySet()) {
            Holder<Enchantment> enchant = entry.getKey();
            if (side(result, enchant) != 0 || !result.supportsEnchantment(enchant)) continue;
            ItemEnchantments now = result.getTagEnchantments();
            if (now.keySet().stream().anyMatch(other -> !other.equals(enchant) && !Enchantment.areCompatible(enchant, other))) continue;
            int old = now.getLevel(enchant);
            int level = Math.min(old == entry.getIntValue() ? old + 1 : entry.getIntValue(), enchant.value().getMaxLevel());
            if (level <= old) continue; // the item's own is as good or better
            EnchantmentHelper.updateEnchantments(result, enchantments -> enchantments.set(enchant, level));
            cost += Math.max(1, enchant.value().getAnvilCost() / 2) * level; // books cost half
        }
        return cost;
    }

    // ---------------- Grindstone ----------------

    /**
     * Minecraft's grindstone only knows the active enchantments. With one switched out on the item we make the result ourselves,
     * the same way but without that one. And with two items, the one with the highest level is the one you keep.
     */
    @SubscribeEvent
    public static void onGrindstone(GrindstoneEvent.OnPlaceItem event) {
        ItemStack top = event.getTopItem();
        ItemStack bottom = event.getBottomItem();
        if (top.getCount() > 1 || bottom.getCount() > 1 || !event.getOutput().isEmpty()) return;
        if (top.isEmpty() || bottom.isEmpty()) {
            ItemStack only = top.isEmpty() ? bottom : top;
            if (hasSpare(only)) event.setOutput(ground(only.copy()));
            return;
        }
        if (!ItemStack.isSameItem(top, bottom) || !top.isDamageableItem() || !top.isCombineRepairable()) return;
        boolean bottomIsBetter = ToolProgression.isLevelingTool(top) && ToolProgression.getLevel(bottom) > ToolProgression.getLevel(top);
        if (!bottomIsBetter && !hasSpare(top) && !hasSpare(bottom)) return;

        ItemStack kept = bottomIsBetter ? bottom : top;
        ItemStack used = bottomIsBetter ? top : bottom;
        ItemStack result = kept.copy();
        // Minecraft's own sum: the durability of both together, and 5% more.
        int max = Math.max(kept.getMaxDamage(), used.getMaxDamage());
        int left = kept.getMaxDamage() - kept.getDamageValue() + used.getMaxDamage() - used.getDamageValue() + max * 5 / 100;
        result.set(DataComponents.MAX_DAMAGE, max);
        result.setDamageValue(Math.max(max - left, 0));
        EnchantmentHelper.updateEnchantments(result, enchantments -> { // curses of both stay
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : used.getTagEnchantments().entrySet()) {
                if (entry.getKey().is(EnchantmentTags.CURSE)) enchantments.upgrade(entry.getKey(), entry.getIntValue());
            }
        });
        event.setOutput(ground(result));
    }

    /** Takes off every enchantment except curses, also the one that is switched out. */
    private static ItemStack ground(ItemStack item) {
        EnchantmentHelper.updateEnchantments(item, enchantments -> enchantments.removeIf(enchant -> !enchant.is(EnchantmentTags.CURSE)));
        item.remove(ModComponents.SPARE_ENCHANT.get());
        int repairCost = 0;
        for (int i = 0; i < item.getTagEnchantments().size(); i++) repairCost = AnvilMenu.calculateIncreasedRepairCost(repairCost);
        item.set(DataComponents.REPAIR_COST, repairCost);
        return item;
    }
}
