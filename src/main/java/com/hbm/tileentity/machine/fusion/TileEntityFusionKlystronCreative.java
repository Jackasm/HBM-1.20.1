package com.hbm.tileentity.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.recipes.FusionRecipes;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.uninos.networkproviders.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class TileEntityFusionKlystronCreative extends TileEntityLoadedBase {
    private final FusionLoopSound loopSound=new FusionLoopSound();
    private final FusionNodePort<KlystronNetwork> port = new FusionNodePort<>(KlystronNetworkProvider.INSTANCE);
    public boolean isConnected;

    public TileEntityFusionKlystronCreative(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void tick() {
        if(level!=null&&level.isClientSide){loopSound.tick(this,com.hbm.sound.ModSounds.FEL.get(),isConnected?1F:0F,.02F,2.5F,15F,30F);return;}
        if (level == null || level.isClientSide || !isLoaded() || isRemoved()) return;
        Direction side = getBlockState().getValue(BlockDummyable.FACING).getOpposite();
        KlystronNetwork net = port.update(level, worldPosition.above(2).relative(side, 4), side);
        isConnected = false;
        if (net != null) {
            net.addProvider(this);
            long output = FusionRecipes.INSTANCE.recipeOrderedList.stream().mapToLong(r -> r.ignitionTemp).max().orElse(0L);
            isConnected = net.provide(output);
        }
        networkPackNT(100);
    }

    @Override public void onChunkUnloaded() { loopSound.stop(); port.detach(level); super.onChunkUnloaded(); }
    @Override public void setRemoved() { loopSound.stop(); port.detach(level); super.setRemoved(); }
    @Override public void serialize(ByteBuf buf) { super.serialize(buf); buf.writeBoolean(isConnected); }
    @Override public void deserialize(ByteBuf buf) { super.deserialize(buf); isConnected = buf.readBoolean(); }
}
