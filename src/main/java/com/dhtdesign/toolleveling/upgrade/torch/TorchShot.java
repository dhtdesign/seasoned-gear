package com.dhtdesign.toolleveling.upgrade.torch;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;

@EventBusSubscriber(modid = ToolLeveling.MODID)
public final class TorchShot {
    private static final String MARK = "toolleveling:torch_shot";
    private TorchShot() {}

    public static boolean supported(ItemStack bow) {
        return bow.getItem() instanceof BowItem && TorchPlacer.hasUpgrade(bow)
                && ToolConfig.isLoaded() && ToolConfig.TORCH_ENABLED.get();
    }

    public static boolean selected(ItemStack bow) {
        return supported(bow) && bow.has(ModComponents.TORCH_MODE.get());
    }

    public static ItemStack choice(Player player) {
        ItemStack bow = player.getMainHandItem();
        if (!supported(bow)) return ItemStack.EMPTY;
        int count = 0;
        for (var stack : player.getInventory().getNonEquipmentItems()) if (stack.is(Items.TORCH)) count += stack.getCount();
        if (player.getOffhandItem().is(Items.TORCH)) count += player.getOffhandItem().getCount();
        if (count == 0 && !selected(bow) && !player.hasInfiniteMaterials()) return ItemStack.EMPTY;
        return new ItemStack(Items.TORCH, Math.max(1, count));
    }

    public static boolean choose(Player player, ItemStack kind) {
        ItemStack bow = player.getMainHandItem();
        if (kind.is(Items.TORCH) && supported(bow)) {
            if (selected(bow)) bow.remove(ModComponents.TORCH_MODE.get());
            else bow.set(ModComponents.TORCH_MODE.get(), Unit.INSTANCE);
            return true;
        }
        if (selected(bow)) bow.remove(ModComponents.TORCH_MODE.get());
        return false;
    }

    private static ItemStack supply(Player player) {
        if (player.getOffhandItem().is(Items.TORCH)) return player.getOffhandItem();
        for (var stack : player.getInventory().getNonEquipmentItems()) if (stack.is(Items.TORCH)) return stack;
        return player.hasInfiniteMaterials() ? new ItemStack(Items.TORCH) : ItemStack.EMPTY;
    }

    public static ItemStack projectile(Player player) {
        return supply(player).isEmpty() ? ItemStack.EMPTY : new ItemStack(Items.ARROW);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void release(ArrowLooseEvent event) {
        ItemStack bow = event.getBow();
        if (!selected(bow)) return;
        event.setCanceled(true);
        if (!(event.getEntity() instanceof ServerPlayer player) || ToolProgression.isBroken(bow)) return;
        ItemStack torch = supply(player);
        float strength = BowItem.getPowerForTime(player.getTicksUsingItem());
        if (torch.isEmpty() || strength < 0.1F) return;
        var level = player.level();
        Arrow shot = new Arrow(level, player, torch.copyWithCount(1), null);
        shot.pickup = AbstractArrow.Pickup.DISALLOWED;
        shot.setBaseDamage(0);
        shot.getPersistentData().putBoolean(MARK, !player.hasInfiniteMaterials());
        shot.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, strength * 3, 1);
        if (!level.addFreshEntity(shot)) return;
        if (!player.hasInfiniteMaterials()) {
            torch.shrink(1);
            bow.hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1, 1);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void impact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof Arrow shot) || !(shot.level() instanceof ServerLevel level)
                || !shot.getPersistentData().contains(MARK) || shot.isRemoved()) return;
        event.setCanceled(true);
        ItemStack torch = shot.getPickupItemStackOrigin().copyWithCount(1);
        boolean paid = shot.getPersistentData().getBooleanOr(MARK, false);
        var hit = event.getRayTraceResult();
        var point = hit.getLocation();
        var owner = shot.getOwner();
        shot.discard();
        if (owner instanceof ServerPlayer player && player.level() == level && player.isAlive() && !player.isSpectator()
                && hit instanceof BlockHitResult block && place(level, player, block, torch)) return;
        if (paid) level.addFreshEntity(new ItemEntity(level, point.x, point.y, point.z, torch));
    }

    private static boolean place(ServerLevel level, ServerPlayer player, BlockHitResult hit, ItemStack torch) {
        if (hit.getDirection() == Direction.DOWN) {
            var floor = hit.getBlockPos().below();
            while (floor.getY() > level.getMinY() && level.isEmptyBlock(floor)) floor = floor.below();
            hit = new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
        }
        var support = hit.getBlockPos();
        var target = support.relative(hit.getDirection());
        if (!level.mayInteract(player, support) || !level.mayInteract(player, target)
                || !level.isEmptyBlock(target) || level.getBlockState(support).canBeReplaced()
                || !player.mayUseItemAt(target, hit.getDirection(), torch)) return false;
        var permission = CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, support, hit);
        if (permission.isCanceled() || permission.getUseItem().isFalse() || permission.getUseBlock().isFalse()) return false;
        ItemStack placing = torch.copy();
        return placing.useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, placing, hit)).consumesAction();
    }
}
