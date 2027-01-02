package com.dhtdesign.toolleveling.upgrade;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.DefaultDataComponentsBoundEvent;

/**
 * The universal upgrade recipe for the smithing table:
 *   Upgrade Smithing Template + item + upgrade card = the same item with the card's upgrade.
 * Which cards fit which items is listed in UpgradeCards. The item keeps everything else
 * (level, perks, enchantments, durability). The template and card are used up.
 * Built on the 26.3 SmithingRecipe interface (checked in the game jar).
 * Replaces PickaxeUpgradeRecipe (delete it).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class UpgradeSmithingRecipe implements SmithingRecipe {

    public static final UpgradeSmithingRecipe INSTANCE = new UpgradeSmithingRecipe();
    public static final MapCodec<UpgradeSmithingRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, UpgradeSmithingRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<UpgradeSmithingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    // Made the first time they're needed (items must be registered first).
    private Ingredient template;
    private Ingredient base;
    private Ingredient addition;
    private PlacementInfo placementInfo;

    @Override
    public Optional<Ingredient> templateIngredient() {
        if (template == null) template = Ingredient.of(ModItems.UPGRADE_TEMPLATE.get());
        return Optional.of(template);
    }

    /** Every item any card fits on (the smithing table only lets these into the middle slot). */
    @Override
    public Ingredient baseIngredient() {
        Ingredient result = base;
        if (result == null) {
            result = Ingredient.of(UpgradeCards.allBaseItems());
            base = result;
        }
        return result;
    }

    /** Every card. */
    @Override
    public Optional<Ingredient> additionIngredient() {
        if (addition == null) {
            addition = Ingredient.of(UpgradeCards.ALL.stream().map(card -> card.card().get()).distinct());
        }
        return Optional.of(addition);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        if (!templateIngredient().get().test(input.template())) return false;
        UpgradeCards.Card card = UpgradeCards.forCard(input.addition(), input.base());
        return card != null && !card.alreadyHas().test(input.base());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        UpgradeCards.Card card = UpgradeCards.forCard(input.addition(), input.base());
        if (card == null) return ItemStack.EMPTY;
        ItemStack result = input.base().copyWithCount(1);
        card.apply().accept(result);
        return result;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        PlacementInfo result = placementInfo;
        if (result == null) {
            result = PlacementInfo.createFromOptionals(
                    List.of(templateIngredient(), Optional.of(baseIngredient()), additionIngredient()));
            placementInfo = result;
        }
        return result;
    }

    /** Data was (re)loaded: which items fit a Curios slot may have changed, so work the list out again. */
    @SubscribeEvent
    public static void onDataLoaded(DefaultDataComponentsBoundEvent event) {
        INSTANCE.base = null;
        INSTANCE.placementInfo = null;
    }

    @Override
    public RecipeSerializer<UpgradeSmithingRecipe> getSerializer() {
        return ModItems.UPGRADE_SMITHING.get();
    }
}
