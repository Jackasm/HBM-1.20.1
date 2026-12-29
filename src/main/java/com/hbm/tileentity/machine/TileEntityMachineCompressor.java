package com.hbm.tileentity.machine;

import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TileEntityMachineCompressor extends TileEntityMachineCompressorBase {
    public TileEntityMachineCompressor(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_COMPRESSOR.get(), pos, state);
    }

    public float fanSpin, prevFanSpin, piston, prevPiston;
    private boolean pistonDir;
    private float randSpeed = 0.1F;

    @Override public void tick() {
        super.tick();
        if (level == null || !level.isClientSide) return;
        prevFanSpin = fanSpin;
        prevPiston = piston;
        if (!isOn) return;
        fanSpin += 15F;
        if (fanSpin >= 360F) {
            prevFanSpin -= 360F;
            fanSpin -= 360F;
        }
        if (pistonDir) {
            piston -= randSpeed;
            if (piston <= 0F) {
                level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5, com.hbm.sound.ModSounds.BOLTGUN.get(),
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 0.75F, false);
                pistonDir = false;
            }
        } else {
            piston += 0.05F;
            if (piston >= 1F) {
                randSpeed = 0.085F + level.random.nextFloat() * 0.03F;
                pistonDir = true;
            }
        }
        piston = net.minecraft.util.Mth.clamp(piston, 0F, 1F);
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(-2, 0, -2, 3, 9, 3).move(worldPosition);
    }
}
