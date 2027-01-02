package com.dhtdesign.toolleveling.upgrade.unraveling;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** A batch consumes one item from each occupied material slot. The tool is a recipe-local remainder. */
public final class UnravelingRecipe extends CustomRecipe {
    private static final MapCodec<UnravelingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(r -> r.ingredient),
            Codec.intRange(1, 8).optionalFieldOf("count", 1).forGetter(r -> r.count),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.result),
            Codec.intRange(0, 100000).optionalFieldOf("durability_cost", 1).forGetter(r -> r.cost),
            Codec.STRING.optionalFieldOf("group", "textile").forGetter(r -> r.group),
            Codec.BOOL.optionalFieldOf("allow_damaged", false).forGetter(r -> r.damaged),
            Codec.BOOL.optionalFieldOf("allow_enchanted", false).forGetter(r -> r.enchanted),
            Codec.BOOL.optionalFieldOf("allow_leveled", false).forGetter(r -> r.leveled),
            Codec.BOOL.optionalFieldOf("allow_custom_name", false).forGetter(r -> r.named),
            Codec.BOOL.optionalFieldOf("require_empty", true).forGetter(r -> r.empty)
    ).apply(i, UnravelingRecipe::new));
    public static final RecipeSerializer<UnravelingRecipe> SERIALIZER =
            new RecipeSerializer<>(CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));

    private final Ingredient ingredient;
    private final ItemStackTemplate result;
    private final int count, cost;
    private final String group;
    private final boolean damaged, enchanted, leveled, named, empty;

    private UnravelingRecipe(Ingredient ingredient, int count, ItemStackTemplate result, int cost,
                             String group, boolean damaged, boolean enchanted, boolean leveled, boolean named, boolean empty) {
        this.ingredient = ingredient;
        this.count = count;
        this.result = result;
        this.cost = cost;
        this.group = group;
        this.damaged = damaged;
        this.enchanted = enchanted;
        this.leveled = leveled;
        this.named = named;
        this.empty = empty;
    }

    public static boolean installed(ItemStack stack) {
        return stack.has(ModComponents.UNRAVELING.get()) && ToolProgression.isShears(stack);
    }

    public static ItemStack shears() {
        var stack = new ItemStack(net.minecraft.world.item.Items.SHEARS);
        stack.set(ModComponents.UNRAVELING.get(), net.minecraft.util.Unit.INSTANCE);
        return stack;
    }

    public boolean enabled() {
        if (!ToolConfig.isLoaded() || !ToolConfig.UNRAVELING_ENABLED.get()) return false;
        return switch (group) {
            case "textile" -> ToolConfig.UNRAVELING_TEXTILES.get();
            case "equipment" -> ToolConfig.UNRAVELING_EQUIPMENT.get();
            case "decorative" -> ToolConfig.UNRAVELING_DECORATIVE.get();
            default -> false;
        };
    }

    private boolean safe(ItemStack stack) {
        if (!damaged && stack.isDamaged() || !named && stack.has(DataComponents.CUSTOM_NAME)) return false;
        var stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
        if (!enchanted && (stack.isEnchanted() || stored != null && !stored.isEmpty())) return false;
        var progress = ToolProgression.getProgress(stack);
        if (!leveled && (progress.level() > 0 || progress.xp() > 0)) return false;
        if (!UpgradeCards.installed(stack).isEmpty()) return false;
        if (!empty) return true;
        var bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        var container = stack.get(DataComponents.CONTAINER);
        var projectiles = stack.get(DataComponents.CHARGED_PROJECTILES);
        return (bundle == null || bundle.isEmpty())
                && (container == null || !container.nonEmptyItems().iterator().hasNext())
                && (projectiles == null || projectiles.isEmpty())
                && !stack.has(DataComponents.CONTAINER_LOOT);
    }

    public int count() { return count; }
    public int wear(int batches) {
        return (int) Math.ceil(cost * (double) batches * ToolConfig.UNRAVELING_MULTIPLIER.get());
    }

    public List<ItemStack> examples() {
        if (!enabled()) return List.of();
        return ingredient.items().map(h -> h.value().getDefaultInstance())
                .filter(s -> !s.isEmpty() && !installed(s) && ingredient.test(s) && safe(s)).toList();
    }

    public ItemStack output() { return result.create(); }

    private record Plan(int slot, int batches) {}

    private Plan plan(CraftingInput input) {
        if (!enabled() || input.ingredientCount() < count + 1 || input.ingredientCount() > 9) return null;
        int materials = input.ingredientCount() - 1;
        if (materials % count != 0) return null;
        int batches = materials / count;
        int slot = -1;
        for (int i = 0; i < input.size(); i++) {
            var stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (installed(stack)) {
                if (slot != -1 || stack.getCount() != 1 || ToolProgression.isBroken(stack)) return null;
                if (stack.isDamageableItem() && ToolProgression.usesLeft(stack) - wear(batches)
                        < Math.max(1, ToolProgression.brokenAt(stack))) return null;
                slot = i;
            } else if (!ingredient.test(stack) || !safe(stack)) return null;
        }
        if (slot < 0) return null;
        var out = output();
        return out.isEmpty() || out.getCount() > out.getMaxStackSize() / batches ? null : new Plan(slot, batches);
    }

    @Override public boolean matches(CraftingInput input, Level level) { return plan(input) != null; }

    @Override public ItemStack assemble(CraftingInput input) {
        var plan = plan(input);
        if (plan == null) return ItemStack.EMPTY;
        var out = output();
        out.setCount(out.getCount() * plan.batches());
        return out;
    }

    @Override public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remainders = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        var plan = plan(input);
        if (plan == null) return remainders;
        var tool = input.getItem(plan.slot()).copy();
        int damage = wear(plan.batches());
        if (tool.isDamageableItem() && damage > 0) {
            var server = ServerLifecycleHooks.getCurrentServer();
            if (server != null && server.isSameThread())
                damage = EnchantmentHelper.processDurabilityChange(server.overworld(), tool, damage);
            int limit = tool.getMaxDamage() - Math.max(1, ToolProgression.brokenAt(tool));
            tool.setDamageValue(Math.min(limit, tool.getDamageValue() + Math.max(0, damage)));
        }
        remainders.set(plan.slot(), tool);
        return remainders;
    }

    @Override public RecipeSerializer<UnravelingRecipe> getSerializer() { return SERIALIZER; }
}
