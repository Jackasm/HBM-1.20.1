package com.hbm.blocks.fluid;

import com.hbm.blocks.ModBlocks;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ModDamageSource;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.NotNull;

public class CoriumBlock extends LiquidBlock {

    public CoriumBlock(
            FlowingFluid fluid,
            Properties properties
    ) {
        super(fluid, properties);
    }

    @Override
    public void entityInside(
            @NotNull BlockState state,
            @NotNull Level level,
            @NotNull BlockPos pos,
            @NotNull Entity entity
    ) {
        entity.makeStuckInBlock(
                state,
                new Vec3(0.25D, 0.05D, 0.25D)
        );

        if (level.isClientSide) {
            return;
        }

        entity.setSecondsOnFire(3);
        entity.hurt(ModDamageSource.causeRadiation(level, null, null), 2F);

        if (entity instanceof LivingEntity living) {
            ContaminationUtil.contaminate(
                    living,
                    HazardType.RADIATION,
                    ContaminationType.CREATIVE,
                    1.0F
            );
        }
    }

    protected void onSolidify(
            ServerLevel level,
            BlockPos pos,
            RandomSource random
    ) {
        level.setBlockAndUpdate(
                pos,
                (random.nextInt(3) == 0 ? ModBlocks.BLOCK_CORIUM : ModBlocks.BLOCK_CORIUM_COBBLE)
                        .get().defaultBlockState()
        );
    }

    public static BlockBehaviour.Properties
            createProperties() {

        return BlockBehaviour.Properties.of()
                .noCollission()
                .strength(500.0F)
                .lightLevel(state -> 10)
                .noLootTable()
                .liquid();
    }
}
