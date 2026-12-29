package com.hbm.tileentity.machine;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.potion.HbmPotion;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class TileEntityDecon extends BlockEntity {
    private final AABB area;

    public TileEntityDecon(BlockPos pos, BlockState state) {
        super(ModTileEntity.DECON.get(), pos, state);
        area = new AABB(pos).inflate(0.5, 0, 0.5).expandTowards(0, 1, 0);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileEntityDecon tile) {
        if (level.isClientSide) {
            level.addParticle(ParticleTypes.MYCELIUM, pos.getX() + 0.125 + level.random.nextDouble() * 0.75,
                    pos.getY() + 1.1, pos.getZ() + 0.125 + level.random.nextDouble() * 0.75, 0, 0.04, 0);
            return;
        }
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, tile.area)) {
            HbmLivingProps.incrementRadiation(entity, -0.5F);
            entity.removeEffect(HbmPotion.RADIATION.get());
            HbmLivingProps.getCont(entity).clear();
        }
    }
}
