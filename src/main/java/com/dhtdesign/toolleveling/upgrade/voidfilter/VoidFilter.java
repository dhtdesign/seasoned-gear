package com.dhtdesign.toolleveling.upgrade.voidfilter;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.shears.HedgeTrimmer;
import com.dhtdesign.toolleveling.tools.ToolEvents;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Void Filter card (any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or fishing rod). The player picks items in the
 * Void Filter screen. While it's on, those items are destroyed when they are a new drop from:
 * - blocks broken with the tool, extra blocks from Vein Miner, 3x3 Mining, Lumberjack (leaves too) and so on included;
 * - ripe crops harvested with a hoe, after the seed for replanting was kept back;
 * - sheep, mooshrooms, bogged and beehives sheared with leveling shears (see ShearsEvents);
 * - mobs killed with the tool, or shot with it;
 * - fishing with the rod, extra items from its perks included (see FishingEvents).
 * On shears, Hedge Trimmer can also destroy everything it cuts, whatever is in the list (see HedgeTrimmer.voidsDrops).
 * It never touches items in the inventory or items picked up from the ground. It needs no Magnet card and costs no durability.
 * It looks at the final drop: with Auto Smelt on, cobblestone has already become stone.
 * Never destroyed: items that are enchanted, renamed or have something inside, and what a killed player drops.
 * Tool XP and experience orbs stay the same.
 * Not craftable: it's found in stronghold and End City chests (see VoidFilterLoot).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class VoidFilter {

    /** Purple, for its name in the tooltip. */
    private static final int NAME_COLOR = 0xA855F7;

    /** Which items the card fits on: every pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow and fishing rod, also from other mods. */
    public static boolean fits(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS)
                || stack.is(ItemTags.HOES) || stack.is(ItemTags.SWORDS)
                || stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem
                || stack.getItem() instanceof FishingRodItem || stack.getItem() instanceof ShearsItem;
    }

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.VOID_FILTER.get());
    }

    public static VoidFilterData data(ItemStack stack) {
        return stack.getOrDefault(ModComponents.VOID_FILTER.get(), VoidFilterData.EMPTY);
    }

    public static boolean isOn(ItemStack stack) {
        return hasUpgrade(stack) && data(stack).on() && ToolConfig.VOID_FILTER_ENABLED.get();
    }

    // "Lowest" is also when Magnet collects the drops. So the next two methods don't listen to the events themselves:
    // Magnet calls them first (see Magnet), or it could take an item before the filter destroys it.

    public static void filterBlockDrops(ServerPlayer player, BlockDropsEvent event) {
        ItemStack tool = event.getTool();
        // Lumberjack clears leaves without a tool: use the axe in the player's hand.
        if (tool.isEmpty() && ToolEvents.isChaining()) tool = player.getMainHandItem();
        destroySelected(tool, event.getDrops());
    }

    public static void filterMobDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) return; // never destroy another player's things
        // Not simply the held item: for an arrow this is the bow or crossbow that shot it.
        ItemStack weapon = event.getSource().getWeaponItem();
        // Firework rockets don't remember their crossbow, so look in the player's hand.
        if (weapon == null && event.getSource().getDirectEntity() instanceof FireworkRocketEntity
                && event.getSource().getEntity() instanceof Player shooter
                && shooter.getMainHandItem().getItem() instanceof CrossbowItem) {
            weapon = shooter.getMainHandItem();
        }
        if (weapon != null) destroySelected(weapon, event.getDrops());
    }

    /** For drops that are not in the world yet (wool, honeycomb): the ones that are left. Called by Magnet.dropItems, and for the extra fishing items. */
    public static List<ItemStack> withoutSelected(ItemStack tool, List<ItemStack> drops) {
        if (!isOn(tool)) return drops;
        VoidFilterData filter = data(tool);
        return drops.stream().filter(drop -> !matches(filter, drop)).toList();
    }

    private static void destroySelected(ItemStack tool, Collection<ItemEntity> drops) {
        if (!isOn(tool)) return;
        VoidFilterData filter = data(tool);
        drops.removeIf(drop -> matches(filter, drop.getItem()));
    }

    private static boolean matches(VoidFilterData filter, ItemStack drop) {
        return filter.items().contains(BuiltInRegistries.ITEM.getKey(drop.getItem())) && !isSpecial(drop);
    }

    /** Unwanted fishing catches that are about to be thrown to the player. Emptied at every new catch. */
    private static final List<ItemStack> UNWANTED_CATCH = new ArrayList<>();

    /**
     * Fishing step 1: something was caught. Minecraft only lets us look at the catch here, so remember what to destroy.
     * The rod still gets its XP, and the player the experience orbs. (Extra items from its perks go through withoutSelected instead.)
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCatch(ItemFishedEvent event) {
        UNWANTED_CATCH.clear();
        Player player = event.getEntity();
        // Main hand first, like Minecraft does.
        ItemStack rod = player.getMainHandItem().getItem() instanceof FishingRodItem ? player.getMainHandItem() : player.getOffhandItem();
        if (!isOn(rod)) return;
        for (ItemStack caught : event.getDrops()) {
            if (matches(data(rod), caught)) UNWANTED_CATCH.add(caught);
        }
    }

    /** Fishing step 2: stop exactly those stacks from appearing in the world. */
    @SubscribeEvent
    public static void onItemAppears(EntityJoinLevelEvent event) {
        if (UNWANTED_CATCH.isEmpty() || event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ItemEntity item)) return;
        ItemStack stack = item.getItem();
        // == on purpose: the very same stack, not one that looks the same.
        if (UNWANTED_CATCH.removeIf(unwanted -> unwanted == stack)) event.setCanceled(true);
    }

    /** Items that could be worth something: enchanted, renamed, or with something inside (shulker box, bundle). */
    private static boolean isSpecial(ItemStack stack) {
        return stack.isEnchanted() || stack.has(DataComponents.CUSTOM_NAME)
                || stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems().iterator().hasNext()
                || !stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).isEmpty();
    }

    /** Called from the Tool Settings screen (see ToolSettingPayload). */
    public static void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!hasUpgrade(stack)) return;
        if (!ToolConfig.VOID_FILTER_ENABLED.get()) {
            player.sendSystemMessage(Component.literal("Void Filter is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        boolean nowOn = !data(stack).on();
        stack.set(ModComponents.VOID_FILTER.get(), data(stack).withOn(nowOn));
        player.sendSystemMessage(Component.literal("Void Filter: " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    /** Called from the Void Filter screen (see VoidFilterPayload): puts the item in the filter or takes it out. */
    public static void changeItem(ServerPlayer player, Identifier item, boolean add) {
        ItemStack stack = player.getMainHandItem();
        if (!hasUpgrade(stack)) return;
        // Removing always works, also for an item of a mod that is gone. Adding only works for real items.
        if (add && !BuiltInRegistries.ITEM.containsKey(item)) return;
        stack.set(ModComponents.VOID_FILTER.get(), add ? data(stack).with(item) : data(stack).without(item));
    }

    /** The Ctrl text: what it does and which items are in the filter. Longer than the other cards, so players see what gets destroyed. */
    public static List<Component> tooltip(ItemStack stack) {
        boolean on = isOn(stack);
        List<Identifier> items = data(stack).items();
        List<Component> lines = new ArrayList<>();
        lines.add(on ? Component.literal("Void Filter (Enabled)").withColor(NAME_COLOR)
                : Component.literal("Void Filter (Disabled)").withStyle(ChatFormatting.DARK_GRAY));
        lines.add(Component.literal("Automatically destroys matching drops.").withStyle(ChatFormatting.GRAY));
        lines.add(Component.literal("Filtered items: " + items.size() + "/" + VoidFilterData.MAX_ITEMS).withStyle(ChatFormatting.GRAY));
        for (Identifier id : items) {
            Component name = BuiltInRegistries.ITEM.getOptional(id)
                    .map(item -> new ItemStack(item).getHoverName()).orElse(Component.literal(id.toString()));
            lines.add(Component.literal("\u2022 ").append(name).withStyle(ChatFormatting.GRAY));
        }
        if (HedgeTrimmer.voidsDrops(stack)) {
            lines.add(Component.literal("Destroys everything Hedge Trimmer cuts.").withColor(NAME_COLOR));
        }
        return lines;
    }

    /** Tooltip line on the card itself: it can't be crafted, so say where to look. */
    public static Component cardHint() {
        return Component.literal("Found in Stronghold and End City chests").withStyle(ChatFormatting.DARK_AQUA);
    }
}
