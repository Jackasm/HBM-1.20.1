package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineWoodBurner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

public class MachineWoodBurner extends BlockDummyable {
    public MachineWoodBurner(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{1, 0, 1, 0, 1, 0}; }
    @Override public int getZOffset() { return 0; }
    @Override
    protected int getPlacementLateralOffset() {
        return -1;
    }
    @Override
    protected Direction getDirModified(Direction direction) {
        return direction.getOpposite();
    }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][] {
            {0,0,-1,Direction.NORTH.ordinal()}, {-1,0,-1,Direction.NORTH.ordinal()}
        };
    }

    @Override public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineWoodBurner(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        return null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityMachineWoodBurner engine) engine.tick();
        };
    }

    @Override protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) return;
        if (level.getBlockEntity(pos) instanceof TileEntityMachineWoodBurner burner) {
            var inventory = burner.getItemHandler();
            for (int i=0;i<inventory.getSlots();i++) {
                net.minecraft.world.Containers.dropItemStack(level,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,inventory.getStackInSlot(i));
                inventory.setStackInSlot(i,net.minecraft.world.item.ItemStack.EMPTY);
            }
        }
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().noLootTable();
    }
}
