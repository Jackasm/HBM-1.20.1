package com.hbm.tileentity.machine.pile;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.pile.BlockPile;
import com.hbm.blocks.machine.pile.BlockPileDevice;
import com.hbm.blocks.machine.pile.PileChannelType;
import com.hbm.tileentity.TileEntityLoadedBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Подключение устройства к входу канала без сохранения устаревающих ссылок. */
public abstract class TileEntityPileDeviceBase extends TileEntityLoadedBase {
    private int channelNumber = -1;

    protected TileEntityPileDeviceBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected Direction facing() { return getBlockState().getValue(BlockPileDevice.FACING); }

    protected boolean redstone() {
        BlockPos input = worldPosition.relative(facing());
        return level != null && level.hasChunkAt(input) && level.getSignal(input, facing()) > 0;
    }

    protected record Connection(TileEntityPileCore core, PileChannel channel) {}

    protected Connection connect(PileChannelType type) {
        if (level == null || level.isClientSide) return null;
        channelNumber = -1;
        Direction outward = type == PileChannelType.CONTROL
                ? Direction.UP : facing();
        BlockPos entry = worldPosition.relative(outward.getOpposite());
        if (!level.hasChunkAt(entry) || !level.getBlockState(entry).is(ModBlocks.PILE.get())
                || level.getBlockState(entry).getValue(BlockPile.PART) != type.entryPart()
                || !(level.getBlockEntity(entry) instanceof TileEntityPileBaseMK2 part)) return null;
        TileEntityPileCore core = part.findCore();
        if (core == null) return null;
        PileChannel channel = core.getChannel(type, entry);
        if (channel == null || channel.path().direction() != outward.getOpposite()
                || !core.owns(entry)) return null;
        channelNumber = core.getChannelNumber(channel);
        return new Connection(core, channel);
    }

    public int getChannelNumber() { return channelNumber; }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeInt(channelNumber);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        channelNumber = buf.readInt();
    }

    public abstract void tick();
}
