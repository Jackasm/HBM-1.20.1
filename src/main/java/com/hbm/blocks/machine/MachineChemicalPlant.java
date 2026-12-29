package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineChemicalPlant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Химический завод: основание 3×3, высота три блока, порты по периметру. */
public class MachineChemicalPlant extends BlockDummyable {
    public MachineChemicalPlant(Properties properties) { super(properties); }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().noLootTable();
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DUMMY_STATE, FACING);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection()).setValue(DUMMY_STATE, 0);
    }

    @Override public int[] getDimensions() { return new int[] {2, 0, 1, 1, 1, 1}; }
    @Override public int getZOffset() { return -1; }

    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][] {
                {-1,0,-1,Direction.WEST.ordinal()}, {-1,0,-1,Direction.NORTH.ordinal()},
                {-1,0,0,Direction.WEST.ordinal()}, {-1,0,1,Direction.WEST.ordinal()},
                {-1,0,1,Direction.SOUTH.ordinal()}, {0,0,-1,Direction.NORTH.ordinal()},
                {0,0,1,Direction.SOUTH.ordinal()}, {1,0,-1,Direction.EAST.ordinal()},
                {1,0,-1,Direction.NORTH.ordinal()}, {1,0,0,Direction.EAST.ordinal()},
                {1,0,1,Direction.EAST.ordinal()}, {1,0,1,Direction.SOUTH.ordinal()}
        };
    }

    @Override @Nullable
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineChemicalPlant(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        return null;
    }

    @Override @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
            @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (isCore(state))
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineChemicalPlant chem) chem.tick();
            };
        return null;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, Level level, @NotNull BlockPos pos,
            @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos core = findCore(level, pos);
        if (core != null && level.getBlockEntity(core) instanceof TileEntityMachineChemicalPlant chem) {
            com.hbm.network.PacketHandler.sendToPlayer(new com.hbm.network.client.ChemicalPlantCatalogPacket(
                    com.hbm.inventory.recipes.ChemicalPlantRecipes.INSTANCE.serializeCatalog()), (ServerPlayer) player);
            NetworkHooks.openScreen((ServerPlayer) player, chem, core);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
