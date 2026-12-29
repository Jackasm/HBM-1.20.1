package com.hbm.blocks.bomb;

import com.hbm.explosion.ExplosionThermo;
import com.hbm.interfaces.IBomb;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;

public class BombThermo extends Block implements IBomb {

    private final boolean endothermic;

    public BombThermo(boolean endothermic) {
        super(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 200.0F)
                .sound(SoundType.METAL).requiresCorrectToolForDrops());
        this.endothermic = endothermic;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) {
            explode(level, pos);
        }
    }

    @Override
    public BombReturnCode explode(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return BombReturnCode.UNDEFINED;
        if (!serverLevel.getBlockState(pos).is(this)) return BombReturnCode.ERROR_NO_BOMB;
        if (!serverLevel.removeBlock(pos, false)) return BombReturnCode.ERROR_NO_BOMB;

        if (endothermic) {
            ExplosionThermo.freeze(serverLevel, pos, 15);
            ExplosionThermo.freezer(serverLevel, pos, 20);
        } else {
            ExplosionThermo.scorch(serverLevel, pos, 15);
            ExplosionThermo.setEntitiesOnFire(serverLevel, pos, 20);
        }
        Vec3 center = Vec3.atCenterOf(pos);
        serverLevel.explode(null, center.x, center.y, center.z, 5.0F, true, Level.ExplosionInteraction.TNT);
        return BombReturnCode.DETONATED;
    }
}
