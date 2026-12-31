package com.dhtdesign.toolleveling.potion;

import net.minecraft.util.Unit;
import com.dhtdesign.toolleveling.utilityupgrade.Restocking;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.oil.OilType;
import com.dhtdesign.toolleveling.oil.WeaponOilItem;
import com.dhtdesign.toolleveling.oil.WeaponOils;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.component.Consumables;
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
 * Alchemical Vial (8 charges) and Flask (16 charges): store one potion or finished weapon oil type.
 * Potions use vanilla potion contents and drinking; oils use a separate component and inventory application.
 * Only timed potion effects receive the Flask duration bonus. One drink or oil application spends one charge.
 */
public class PotionFlaskItem extends Item {

    private final boolean elixir;

    public PotionFlaskItem(Properties properties, boolean elixir) {
        super(properties);
        this.elixir = elixir;
    }

    // ---------------- Charges ----------------

    public static int getCharges(ItemStack flask) {
        return flask.has(DataComponents.POTION_CONTENTS) || flask.has(ModComponents.FLASK_OIL.get())
                ? flask.getOrDefault(ModComponents.POTION_CHARGES.get(), 0) : 0;
    }

    public static OilType oil(ItemStack flask) {
        return flask.get(ModComponents.FLASK_OIL.get());
    }

    public static boolean concentrated(ItemStack flask) { return flask.has(ModComponents.FLASK_CONCENTRATED.get()); }

    public static boolean bottleConcentrated(ItemStack stack) {
        return stack.getItem() instanceof WeaponOilItem item && item.concentrated();
    }

    public static boolean hasDrink(ItemStack flask) {
        return oil(flask) == null && getCharges(flask) > 0 && flask.has(DataComponents.POTION_CONTENTS);
    }

    /** Most charges this one can hold: 8 for the vial, 16 for the elixir (both in the config). */
    public static int maxCharges(ItemStack flask) {
        boolean elixir = flask.getItem() instanceof PotionFlaskItem item && item.elixir;
        if (elixir) return ToolConfig.isLoaded() ? ToolConfig.ELIXIR_CHARGES.get() : 16;
        return ToolConfig.isLoaded() ? ToolConfig.POTION_VIAL_CHARGES.get() : 8;
    }

    /** A zero count clears both kinds of content and restores the ordinary drink component. */
    public static void clear(ItemStack flask) {
        Restocking.observe(flask);
        flask.remove(DataComponents.POTION_CONTENTS);
        flask.remove(ModComponents.FLASK_OIL.get());
        flask.remove(ModComponents.FLASK_CONCENTRATED.get());
        flask.remove(ModComponents.POTION_CHARGES.get());
        flask.set(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK);
        applyDurationBonus(flask);
    }

    public static void setCharges(ItemStack flask, PotionContents potion, int charges) {
        if (charges <= 0) { clear(flask); return; }
        flask.remove(ModComponents.FLASK_OIL.get());
        flask.remove(ModComponents.FLASK_CONCENTRATED.get());
        flask.set(DataComponents.POTION_CONTENTS, potion);
        flask.set(ModComponents.POTION_CHARGES.get(), charges);
        flask.set(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK);
        applyDurationBonus(flask);
        Restocking.observe(flask);
    }

    public static void setOil(ItemStack flask, OilType oil, int charges) { setOil(flask, oil, false, charges); }

    public static void setOil(ItemStack flask, OilType oil, boolean concentrated, int charges) {
        if (charges <= 0) { clear(flask); return; }
        flask.remove(DataComponents.POTION_CONTENTS);
        flask.remove(DataComponents.POTION_DURATION_SCALE);
        flask.remove(DataComponents.CONSUMABLE);
        flask.set(ModComponents.FLASK_OIL.get(), oil);
        if (concentrated) flask.set(ModComponents.FLASK_CONCENTRATED.get(), Unit.INSTANCE);
        else flask.remove(ModComponents.FLASK_CONCENTRATED.get());
        flask.set(ModComponents.POTION_CHARGES.get(), charges);
        Restocking.observe(flask);
    }

    /** Restore the ordinary Flask potion bonus; oil-filled containers never call this. */
    private static void applyDurationBonus(ItemStack flask) {
        if (flask.getItem() instanceof PotionFlaskItem item && item.elixir) {
            flask.set(DataComponents.POTION_DURATION_SCALE, ToolConfig.isLoaded() ? 1f + ToolConfig.ELIXIR_DURATION_BONUS.get().floatValue() : 1.5F);
        }
    }

    public static OilType bottleOil(ItemStack stack) {
        return stack.getItem() instanceof WeaponOilItem item ? item.oil() : null;
    }

    /** True for drinkable potions that do something. Water, awkward, splash and lingering potions can't charge it. */
    public static boolean canCharge(ItemStack stack) {
        return stack.is(Items.POTION) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects();
    }

    // ---------------- Drinking ----------------

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!hasDrink(player.getItemInHand(hand))) return InteractionResult.PASS; // nothing to drink
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack flask, Level level, LivingEntity entity) {
        int charges = getCharges(flask);
        if (!hasDrink(flask)) return flask;
        PotionContents potion = flask.get(DataComponents.POTION_CONTENTS);
        applyDurationBonus(flask); // in case the config changed since it was charged
        // The game uses up the item it drinks, so let it drink a copy. The real one only loses a charge.
        super.finishUsingItem(flask.copy(), level, entity);
        if (!entity.hasInfiniteMaterials()) setCharges(flask, potion, charges - 1); // free in Creative, like potions
        return flask;
    }

    // ---------------- Oil applications (inventory only) ----------------

    @Override
    public boolean overrideStackedOnOther(ItemStack flask, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        ItemStack weapon = slot.getItem();
        if (!apply(flask, weapon, player)) return false;
        slot.set(weapon);
        player.containerMenu.slotsChanged(player.getInventory());
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack flask, ItemStack weapon, Slot slot, ClickAction action,
                                            Player player, SlotAccess carried) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player) || !apply(flask, weapon, player)) return false;
        slot.set(flask);
        carried.set(weapon);
        player.containerMenu.slotsChanged(player.getInventory());
        return true;
    }

    private static boolean apply(ItemStack flask, ItemStack weapon, Player player) {
        OilType oil = oil(flask);
        int charges = getCharges(flask);
        if (oil == null || charges <= 0 || flask.getCount() != 1) return false;
        WeaponOilItem.Application result = WeaponOilItem.applyOil(oil, concentrated(flask), weapon, player);
        if (result == WeaponOilItem.Application.APPLIED && !player.hasInfiniteMaterials()) setOil(flask, oil, concentrated(flask), charges - 1);
        return result != WeaponOilItem.Application.NOT_APPLICABLE;
    }

    // ---------------- Name: "Vial of Regeneration" ----------------

    @Override
    public Component getName(ItemStack flask) {
        OilType oil = oil(flask);
        if (oil != null && getCharges(flask) > 0) return Component.translatable(this.descriptionId + ".filled", oil.title(concentrated(flask)));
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
        OilType oil = oil(flask);
        return oil != null ? oil.color() : flask.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor() & 0xFFFFFF;
    }

    // ---------------- Tooltip ----------------

    /** Called from ClientEvents, like the repair kit's lines. The game adds the potion's effects by itself. */
    public static void addTooltip(ItemStack flask, Consumer<Component> tooltip) {
        int charges = getCharges(flask);
        OilType oil = oil(flask);
        if (oil != null && charges > 0) {
            tooltip.accept(oil.effect().copy().withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.translatable("item.toolleveling.potion_flask.applications", charges, maxCharges(flask)).withStyle(ChatFormatting.AQUA));
            tooltip.accept(Component.translatable("item.toolleveling.potion_flask.charges_per_application", WeaponOils.capacity(concentrated(flask))).withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.translatable("toolleveling.oil.activation", Math.round(WeaponOils.chance() * 100)).withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.translatable("toolleveling.oil.apply_info").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            if (charges > 0) {
                tooltip.accept(Component.translatable("item.toolleveling.potion_flask.charges", charges, maxCharges(flask)).withStyle(ChatFormatting.AQUA));
            } else {
                tooltip.accept(Component.translatable("item.toolleveling.potion_flask.empty").withStyle(ChatFormatting.GRAY));
                tooltip.accept(Component.translatable("item.toolleveling.potion_flask.capacity", maxCharges(flask)).withStyle(ChatFormatting.AQUA));
            }
            if (flask.getItem() instanceof PotionFlaskItem item && item.elixir)
                tooltip.accept(Component.translatable("item.toolleveling.potion_flask.potion_bonus",
                        Math.round((ToolConfig.isLoaded() ? ToolConfig.ELIXIR_DURATION_BONUS.get() : 0.5) * 100)).withStyle(ChatFormatting.GREEN));
        }
        tooltip.accept(Component.translatable(charges > 0
                        ? "item.toolleveling.potion_flask.hint_same" : "item.toolleveling.potion_flask.hint_empty")
                .withStyle(ChatFormatting.DARK_GRAY));
        if (charges > 0) tooltip.accept(Component.translatable("item.toolleveling.potion_flask.hint_clear").withStyle(ChatFormatting.DARK_GRAY));
    }
}
