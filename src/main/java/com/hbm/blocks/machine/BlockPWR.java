package com.hbm.blocks.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockCTBase;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.pwr.TileEntityPWRPart;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

/** Сформированный корпус PWR; бывший блок хранится в связанной блок-сущности. */
public class BlockPWR extends BlockCTBase {
    public static final BooleanProperty PORT = BooleanProperty.create("port");

    public BlockPWR() {
        super(Properties.of().mapColor(MapColor.METAL).strength(15F, 10F)
                .sound(SoundType.METAL).pushReaction(PushReaction.BLOCK)
                .requiresCorrectToolForDrops().noLootTable());
        registerDefaultState(stateDefinition.any().setValue(PORT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PORT);
    }

    @Override
    public boolean connectsTo(BlockState self, BlockState other) {
        return other.is(this) || other.is(ModBlocks.PWR_CONTROLLER.get());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityPWRPart(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModTileEntity.PWR_PART.get()) return null;
        return (world, pos, current, tile) -> {
            if (tile instanceof TileEntityPWRPart part) part.serverTick();
        };
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TileEntityPWRPart part
                && part.getOriginal() != null) {
            BlockState original = part.getOriginal();
            return original.getDrops(builder.withParameter(LootContextParams.BLOCK_STATE, original));
        }
        return List.of();
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof TileEntityPWRPart part)
            part.removedFromStructure();
        super.onRemove(state, level, pos, replacement, moving);
    }
}
