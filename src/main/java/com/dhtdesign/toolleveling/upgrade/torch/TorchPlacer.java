package com.dhtdesign.toolleveling.upgrade.torch;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/**
 * Torch card (any pickaxe): right-click a block to place a torch on it. It uses no torches from your inventory,
 * it costs the pickaxe torchDurabilityCost durability instead (always in full, Unbreaking doesn't reduce it).
 *
 * The torch is placed by Minecraft's own torch item, so all the normal rules count: it needs a solid side, it can't
 * replace a block, and claim/protection mods can still say no.
 *
 * These go before the torch:
 * - blocks you can use (chests, doors, crafting tables): they open. Sneak to put a torch on them;
 * - a block in your offhand: that one is placed;
 * - something else in your offhand with its own right-click, such as a shield, food or a bucket. Sneak to place a torch anyway;
 * - upgrading the pickaxe (sneak + right-click with the upgrade material in your offhand).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class TorchPlacer {

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.TORCH_PLACING.get());
    }

    /** True if the card is on it and the server allows it. */
    private static boolean isActive(ItemStack stack) {
        return hasUpgrade(stack) && ToolConfig.isLoaded() && ToolConfig.TORCH_ENABLED.get();
    }

    /**
     * Runs when the pickaxe is used on a block, after the block itself had its turn (so chests and doors open first).
     * Runs on your own game too, so the torch shows up right away.
     */
    @SubscribeEvent
    public static void onUseOnBlock(UseItemOnBlockEvent event) {
        if (event.isCanceled() || event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        Player player = event.getPlayer();
        ItemStack pickaxe = event.getItemStack();
        if (player == null || pickaxe.getItem() instanceof net.minecraft.world.item.BowItem || !isActive(pickaxe)) return;

        ItemStack offhand = player.getOffhandItem();
        if (offhand.getItem() instanceof BlockItem) return;
        if (isUpgrading(player, pickaxe, offhand)) return;
        if (!player.isSecondaryUseActive() && offhandGoesFirst(player, offhand)) return;

        boolean free = player.hasInfiniteMaterials() || !pickaxe.isDamageableItem();
        if (!free && !hasEnoughDurability(pickaxe)) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.literal(ToolProgression.isBroken(pickaxe)
                                ? "Your tool is broken. Repair it first."
                                : "Not enough durability left to place a torch.")
                        .withStyle(ChatFormatting.RED), true);
            }
            return;
        }

        // Let a real torch item do the placing. 2 in the stack, so it never runs out (that would fire a "used up" event).
        UseOnContext click = event.getUseOnContext();
        BlockHitResult hit = new BlockHitResult(click.getClickLocation(), click.getClickedFace(),
                click.getClickedPos(), click.isInside());
        ItemStack torch = new ItemStack(Items.TORCH, 2);
        InteractionResult result = torch.useOn(new UseOnContext(event.getLevel(), player, event.getHand(), torch, hit));
        if (!result.consumesAction()) return; // no room for a torch here: nothing happens and nothing is charged

        if (!free && player instanceof ServerPlayer serverPlayer) {
            chargeDurability(serverPlayer, pickaxe);
        }
        // Not "result" itself: that one would put the torch in your hand.
        event.cancelWithResult(InteractionResult.SUCCESS);
    }

    /** Can the item in the offhand do something of its own with this click? Food only while you can eat it, so with a full stomach you get the torch. */
    private static boolean offhandGoesFirst(Player player, ItemStack offhand) {
        if (offhand.getItem() instanceof BucketItem) return true;
        if (offhand.getItem() instanceof PotionFlaskItem) return PotionFlaskItem.hasDrink(offhand);
        if (offhand.getItem() instanceof LunchBoxItem) return LunchBoxItem.canEatFrom(offhand, player);
        Consumable food = offhand.get(DataComponents.CONSUMABLE);
        if (food != null) return food.canConsume(player, offhand);
        // Shields, bows, crossbows, tridents, spyglasses ... Not a bundle or quiver: that would throw out what is inside.
        ItemUseAnimation use = offhand.getUseAnimation();
        return use != ItemUseAnimation.NONE && use != ItemUseAnimation.BUNDLE;
    }

    /** (Also used by HoeEvents.) Sneaking with a maxed tool and its upgrade material in the offhand: that click is for upgrading (see ToolEvents). */
    public static boolean isUpgrading(Player player, ItemStack pickaxe, ItemStack offhand) {
        if (!player.isShiftKeyDown() || !ToolProgression.canUpgrade(pickaxe)) return false;
        Item next = ToolProgression.nextTier(pickaxe.getItem());
        return offhand.is(ToolProgression.upgradeMaterial(ToolProgression.tierIndex(next)));
    }

    /** Leveling pickaxes work until their broken point. Others (wood, stone, gold) must survive the cost, a torch never destroys them. */
    private static boolean hasEnoughDurability(ItemStack pickaxe) {
        if (ToolProgression.isLevelingTool(pickaxe)) return !ToolProgression.isBroken(pickaxe);
        return ToolProgression.usesLeft(pickaxe) > ToolConfig.TORCH_DURABILITY_COST.get();
    }

    private static void chargeDurability(ServerPlayer player, ItemStack pickaxe) {
        int cost = ToolConfig.TORCH_DURABILITY_COST.get();
        if (cost <= 0) return;
        int lowestUsesLeft = 1;
        if (ToolProgression.isLevelingTool(pickaxe)) {
            lowestUsesLeft = ToolProgression.brokenAt();
            ToolProgression.checkDurabilityWarnings(player, pickaxe, cost);
        }
        int maxDamage = pickaxe.getMaxDamage() - lowestUsesLeft;
        pickaxe.setDamageValue(Math.min(maxDamage, pickaxe.getDamageValue() + cost));
    }
}
