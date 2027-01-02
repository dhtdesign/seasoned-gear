package com.dhtdesign.toolleveling.upgrade.magma;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Temporary lava surface. Its saved age and scheduled ticks survive chunk unloads. */
public final class CrustedLavaBlock extends Block {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    public CrustedLavaBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!level.isClientSide() && !old.is(this)) {
            level.scheduleTick(pos, this, Mth.nextInt(level.getRandom(), 60, 120));
        }
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age >= 3) {
            level.setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
        } else {
            level.setBlockAndUpdate(pos, state.setValue(AGE, age + 1));
            level.scheduleTick(pos, this, Mth.nextInt(random, 20, 40));
        }
    }
}
