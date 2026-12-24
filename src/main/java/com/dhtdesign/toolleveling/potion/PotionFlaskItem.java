package com.dhtdesign.toolleveling.potion;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

/**
 * The Potion Vial (8 charges) and the Elixir (16 charges): a potion you can drink more than once.
 * - Charge it in a crafting grid with drinkable potions, 1 charge each (PotionChargeRecipe). All must be the same potion.
 * - It stores the potion the way a normal potion does (minecraft:potion_contents), so the game itself gives the
 *   effects, the color and the effect lines in the tooltip.
 * - Timed effects last 50% longer from an Elixir (elixirDurationBonus in the config). Instant ones stay the same.
 * - Each drink uses one charge. After the last one it is empty again and can take any potion.
 */
public class PotionFlaskItem extends Item {

    private final boolean elixir;

    public PotionFlaskItem(Properties properties, boolean elixir) {
        super(properties);
        this.elixir = elixir;
    }

    // ---------------- Charges ----------------

    public static int getCharges(ItemStack flask) {
        return flask.has(DataComponents.POTION_CONTENTS) ? flask.getOrDefault(ModComponents.POTION_CHARGES.get(), 0) : 0;
    }

    /** Most charges this one can hold: 8 for the vial, 16 for the elixir (both in the config). */
    public static int maxCharges(ItemStack flask) {
        boolean elixir = flask.getItem() instanceof PotionFlaskItem item && item.elixir;
        if (elixir) return ToolConfig.isLoaded() ? ToolConfig.ELIXIR_CHARGES.get() : 16;
        return ToolConfig.isLoaded() ? ToolConfig.POTION_VIAL_CHARGES.get() : 8;
    }

    /** Fills the flask with this potion. 0 charges empties it, so it forgets the potion. */
    public static void setCharges(ItemStack flask, PotionContents potion, int charges) {
        if (charges <= 0) {
            flask.remove(DataComponents.POTION_CONTENTS);
            flask.remove(ModComponents.POTION_CHARGES.get());
        } else {
            flask.set(DataComponents.POTION_CONTENTS, potion);
            flask.set(ModComponents.POTION_CHARGES.get(), charges);
            applyDurationBonus(flask);
        }
    }

    /** Elixir only: stores how much longer its effects last. The game uses it for the effects and the times in the tooltip. */
    private static void applyDurationBonus(ItemStack flask) {
        if (flask.getItem() instanceof PotionFlaskItem item && item.elixir && ToolConfig.isLoaded()) {
            flask.set(DataComponents.POTION_DURATION_SCALE, 1f + ToolConfig.ELIXIR_DURATION_BONUS.get().floatValue());
        }
    }

    /** True for drinkable potions that do something. Water, awkward, splash and lingering potions can't charge it. */
    public static boolean canCharge(ItemStack stack) {
        return stack.is(Items.POTION) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects();
    }

    // ---------------- Drinking ----------------

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (getCharges(player.getItemInHand(hand)) <= 0) return InteractionResult.PASS; // nothing to drink
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack flask, Level level, LivingEntity entity) {
        int charges = getCharges(flask);
        if (charges <= 0) return flask;
        PotionContents potion = flask.get(DataComponents.POTION_CONTENTS);
        applyDurationBonus(flask); // in case the config changed since it was charged
        // The game uses up the item it drinks, so let it drink a copy. The real one only loses a charge.
        super.finishUsingItem(flask.copy(), level, entity);
        if (!entity.hasInfiniteMaterials()) setCharges(flask, potion, charges - 1); // free in Creative, like potions
        return flask;
    }

    // ---------------- Name: "Vial of Regeneration" ----------------

    @Override
    public Component getName(ItemStack flask) {
        PotionContents potion = flask.get(DataComponents.POTION_CONTENTS);
        if (potion == null || !potion.hasEffects()) return super.getName(flask);
        return Component.translatable(this.descriptionId + ".filled", potionName(potion));
    }

    /** "Regeneration", "the Turtle Master" ... Potions from other mods use the name of their first effect. */
    private static Component potionName(PotionContents contents) {
        if (contents.potion().isPresent()) {
            Holder<Potion> potion = contents.potion().get();
            boolean vanilla = potion.unwrapKey().map(key -> key.identifier().getNamespace().equals("minecraft")).orElse(false);
            if (vanilla && !potion.value().getEffects().isEmpty()) {
                return Component.translatable("toolleveling.potion_name." + potion.value().name());
            }
        }
        return Component.translatable(contents.getAllEffects().iterator().next().getEffect().value().getDescriptionId());
    }

    // ---------------- Bar under the item ----------------

    @Override
    public boolean isBarVisible(ItemStack flask) {
        return getCharges(flask) > 0;
    }

    @Override
    public int getBarWidth(ItemStack flask) {
        return Math.max(1, Math.round(MAX_BAR_WIDTH * Math.min(1f, getCharges(flask) / (float) maxCharges(flask))));
    }

    @Override
    public int getBarColor(ItemStack flask) {
        return flask.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor() & 0xFFFFFF;
    }

    // ---------------- Tooltip ----------------

    /** Called from ClientEvents, like the repair kit's lines. The game adds the potion's effects by itself. */
    public static void addTooltip(ItemStack flask, Consumer<Component> tooltip) {
        int charges = getCharges(flask);
        tooltip.accept(Component.translatable("item.toolleveling.potion_flask.charges", charges, maxCharges(flask))
                .withStyle(ChatFormatting.AQUA));
        tooltip.accept(Component.translatable(charges > 0
                        ? "item.toolleveling.potion_flask.hint_same" : "item.toolleveling.potion_flask.hint_empty")
                .withStyle(ChatFormatting.DARK_GRAY));
        if (charges > 0) {
            tooltip.accept(Component.translatable("item.toolleveling.potion_flask.hint_clear").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
