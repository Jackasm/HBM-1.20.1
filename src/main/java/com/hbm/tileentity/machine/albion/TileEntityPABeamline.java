package com.hbm.tileentity.machine.albion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityLoadedBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileEntityPABeamline extends TileEntityLoadedBase implements IParticleUser {
    public boolean window;
    public float light, prevLight;
    private int passageSequence;
    private int clientSequence;

    public TileEntityPABeamline(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            prevLight = light;
            light = Math.max(0F, light - 0.25F);
        } else {
            networkPackNT(150);
        }
    }

    public void toggleWindow() {
        if (level == null || level.isClientSide) return;
        window = !window;
        setChanged();
        networkPackNT(150);
    }

    private Direction beamDirection() {
        return getBlockState().getValue(BlockDummyable.FACING).getClockWise();
    }

    @Override public boolean canParticleEnter(PAParticle particle, Direction direction, BlockPos entry) {
        Direction beam = beamDirection();
        return direction == beam && worldPosition.relative(beam, -1).equals(entry);
    }

    @Override public void onEnter(PAParticle particle, Direction direction) {
        particle.addDistance(3);
        passageSequence++;
    }

    @Override public BlockPos getExitPos(PAParticle particle) {
        return worldPosition.relative(beamDirection(), 2);
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeBoolean(window);
        buf.writeInt(passageSequence);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        window = buf.readBoolean();
        int sequence = buf.readInt();
        if (sequence != clientSequence) {
            light = prevLight = 2F;
            clientSequence = sequence;
        }
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        window = tag.getBoolean("window");
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("window", window);
    }
}
