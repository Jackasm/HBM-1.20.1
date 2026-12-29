package com.hbm.blocks.network.pneumatic;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.pneumatic.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class PneumoDeviceBlock extends BaseEntityBlock {
    public enum Kind { ACCESS, IMPORTER, EXPORTER }
    private final Kind kind;

    public PneumoDeviceBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (kind) {
            case ACCESS -> new TileEntityPneumoStorageAccess(ModTileEntity.PNEUMATIC_STORAGE_ACCESS.get(), pos, state);
            case IMPORTER -> new TileEntityPneumoStorageImporter(ModTileEntity.PNEUMATIC_STORAGE_IMPORTER.get(), pos, state);
            case EXPORTER -> new TileEntityPneumoStorageExporter(ModTileEntity.PNEUMATIC_STORAGE_EXPORTER.get(), pos, state);
        };
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return switch (kind) {
            case ACCESS -> createTickerHelper(type, ModTileEntity.PNEUMATIC_STORAGE_ACCESS.get(), (w,p,s,t) -> t.tick());
            case IMPORTER -> createTickerHelper(type, ModTileEntity.PNEUMATIC_STORAGE_IMPORTER.get(), (w,p,s,t) -> t.tick());
            case EXPORTER -> createTickerHelper(type, ModTileEntity.PNEUMATIC_STORAGE_EXPORTER.get(), (w,p,s,t) -> t.tick());
        };
    }

    @Override public @NotNull RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override public net.minecraft.world.InteractionResult use(BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (player.isShiftKeyDown()) return net.minecraft.world.InteractionResult.PASS;
        if (level.getBlockEntity(pos) instanceof TileEntityPneumoStorageAccess access) {
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                var provider = new net.minecraft.world.SimpleMenuProvider((id, inv, p) ->
                        new com.hbm.inventory.container.ContainerPneumoStorageAccess(id, inv, access), state.getBlock().getName());
                net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, provider, pos);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.getBlockEntity(pos) instanceof TileEntityPneumaticMachineBase device && device instanceof Container) {
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                var provider = new net.minecraft.world.SimpleMenuProvider((id, inv, p) ->
                        new com.hbm.inventory.container.ContainerPneumoDevice(id, inv, device), state.getBlock().getName());
                net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, provider, pos);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        return net.minecraft.world.InteractionResult.PASS;
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof Container inventory) {
            // Экспортёр предоставляет Container только для реальных выходных слотов.
            Containers.dropContents(level, pos, inventory);
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
