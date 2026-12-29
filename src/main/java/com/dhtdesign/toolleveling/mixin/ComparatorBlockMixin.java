package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.trainingdummy.DummySignal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A comparator also reads the signal of a Training Dummy from the solid block it faces. If that block is something a comparator
 * reads anyway, such as a barrel, nothing changes.
 */
@Mixin(ComparatorBlock.class)
public abstract class ComparatorBlockMixin {

    @Inject(method = "getInputSignal", at = @At("RETURN"), cancellable = true)
    private void toolleveling$readDummy(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Integer> input) {
        BlockPos target = pos.relative(state.getValue(ComparatorBlock.FACING));
        int signal = DummySignal.at(level, target);
        if (signal <= input.getReturnValueI()) return;
        BlockState block = level.getBlockState(target);
        if (!block.hasAnalogOutputSignal() && block.isRedstoneConductor(level, target)) input.setReturnValue(signal);
    }
}
