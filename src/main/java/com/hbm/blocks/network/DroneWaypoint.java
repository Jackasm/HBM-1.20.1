package com.hbm.blocks.network;

import com.hbm.items.tool.ItemDroneLinker;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityDroneWaypoint;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class DroneWaypoint extends RadioTorchBase {
    private final boolean request;

    public DroneWaypoint() {
        this(false);
    }

    public DroneWaypoint(boolean request) {
        super(createProperties(), request ? "drone_waypoint_request" : "drone_waypoint", null);
        this.request = request;
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (request) return new com.hbm.tileentity.network.TileEntityDroneStation(pos, state);
        return new TileEntityDroneWaypoint(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (request)
            return createTickerHelper(
                    type, ModTileEntity.DRONE_STATION.get(), (l, p, s, t) -> t.tick());
        return createTickerHelper(
                type, ModTileEntity.DRONE_WAYPOINT.get(), (l, p, s, t) -> t.tick());
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (player.getItemInHand(hand).getItem() instanceof ItemDroneLinker)
            return InteractionResult.PASS;
        if (!level.isClientSide
                && level.getBlockEntity(pos) instanceof TileEntityDroneWaypoint tile)
            player.displayClientMessage(
                    Component.translatable(
                            "hbm.drone.distance", tile.adjust(player.isShiftKeyDown() ? -1 : 1)),
                    true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
