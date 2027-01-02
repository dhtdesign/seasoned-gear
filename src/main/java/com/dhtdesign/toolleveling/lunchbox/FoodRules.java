package com.dhtdesign.toolleveling.lunchbox;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/** Which food a Lunch Box takes, and which food it eats next. */
public class FoodRules {

    /** Food that is never eaten by itself, only when you select it (data/toolleveling/tags/item/protected_food.json). */
    public static final TagKey<Item> PROTECTED_FOOD =
            TagKey.create(Registries.ITEM, ToolLeveling.id("protected_food"));

    // ---------------- What goes in ----------------

    /** Anything that fills hunger and can be eaten or drunk, from any mod. Not blacklisted or turned off in the config. */
    public static boolean canStore(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof LunchBoxItem) return false;
        if (!stack.has(DataComponents.FOOD) || !stack.has(DataComponents.CONSUMABLE)) return false;
        if (!stack.getItem().canFitInsideContainerItems(stack)) return false;
        if (!ToolConfig.isLoaded()) return true;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (ToolConfig.LUNCH_BOX_BLACKLIST.get().contains(id)) return false;
        return ToolConfig.LUNCH_BOX_ALLOW_NEGATIVE_EFFECTS.get() || !hasNegativeEffect(stack);
    }

    private static boolean hasNegativeEffect(ItemStack stack) {
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        boolean harmful = consumable != null && consumable.onConsumeEffects().stream()
                .anyMatch(effect -> effect instanceof ApplyStatusEffectsConsumeEffect apply && apply.effects().stream()
                        .anyMatch(instance -> instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL));
        SuspiciousStewEffects stew = stack.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
        return harmful || stew != null && stew.effects().stream()
                .anyMatch(entry -> entry.effect().value().getCategory() == MobEffectCategory.HARMFUL);
    }

    // ---------------- What is eaten ----------------

    /** Golden apples and other special food, unless the config says the box may eat them by itself. */
    public static boolean isProtected(ItemStack stack) {
        return stack.is(PROTECTED_FOOD) && !(ToolConfig.isLoaded() && ToolConfig.LUNCH_BOX_AUTO_EAT_PROTECTED.get());
    }

    /**
     * The slot to eat from next, or -1.
     * Locked and protected food is only eaten when the player chose it: by hand, in the Selected mode.
     *
     * @param automatic true for automatic eating
     */
    public static int nextSlot(LunchBoxData data, Player player, boolean automatic) {
        boolean chosenByPlayer = data.mode() == LunchBoxData.Mode.SELECTED;
        if (chosenByPlayer) {
            int slot = data.selected();
            return canStore(data.get(slot)) && !(automatic && isKeptBack(data, slot)) ? slot : -1;
        }

        int missing = 20 - player.getFoodData().getFoodLevel();
        int best = -1;
        for (int slot = 0; slot < data.usedSlots(); slot++) {
            if (!canStore(data.get(slot)) || isKeptBack(data, slot)) continue;
            if (best < 0 || isBetter(data, slot, best, missing)) best = slot;
        }
        if (best >= 0 && data.mode() == LunchBoxData.Mode.VARIETY) return nextKind(data, best);
        return best;
    }

    private static boolean isKeptBack(LunchBoxData data, int slot) {
        return data.isLocked(slot) || isProtected(data.get(slot));
    }

    /** Compares two slots for the Hunger and Saturation modes. Equal, or another mode: the first slot wins. */
    private static boolean isBetter(LunchBoxData data, int slot, int best, int missing) {
        FoodProperties food = data.get(slot).get(DataComponents.FOOD);
        FoodProperties bestFood = data.get(best).get(DataComponents.FOOD);
        if (food == null || bestFood == null) return false;
        return switch (data.mode()) {
            case SATURATION -> food.saturation() > bestFood.saturation();
            case HUNGER -> {
                boolean fits = food.nutrition() <= missing;
                boolean bestFits = bestFood.nutrition() <= missing;
                if (fits != bestFits) yield fits;
                // Both fit: the biggest one. Neither fits: the smallest one, so the least is wasted.
                yield fits ? food.nutrition() > bestFood.nutrition() : food.nutrition() < bestFood.nutrition();
            }
            default -> false;
        };
    }

    /** Variety: the first slot after the last eaten kind that holds something else. Only one kind left: keep eating that. */
    private static int nextKind(LunchBoxData data, int first) {
        Optional<Identifier> last = data.lastEaten();
        if (last.isEmpty()) return first;
        int lastSlot = -1;
        for (int slot = 0; slot < data.usedSlots(); slot++) {
            if (isKind(data.get(slot), last.get())) lastSlot = slot;
        }
        for (int step = 1; step <= data.usedSlots(); step++) {
            int slot = (lastSlot + step) % data.usedSlots();
            ItemStack stack = data.get(slot);
            if (canStore(stack) && !isKeptBack(data, slot) && !isKind(stack, last.get())) return slot;
        }
        return first;
    }

    private static boolean isKind(ItemStack stack, Identifier item) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(item);
    }

    /** The same checks as eating it from your hand: hungry enough (or always edible), and not on cooldown. */
    public static boolean canEatNow(Player player, ItemStack food) {
        Consumable consumable = food.get(DataComponents.CONSUMABLE);
        return consumable != null && consumable.canConsume(player, food) && !player.getCooldowns().isOnCooldown(food);
    }
}
