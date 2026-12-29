package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.network.PacketDispatcher;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityZirnoxDestroyed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ZirnoxDestroyed extends BlockDummyable {

    public ZirnoxDestroyed(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DUMMY_STATE, FACING);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return new TileEntityZirnoxDestroyed(pos, state);
        } else if (isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        }
        return null;
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (level.isClientSide || !isCore(state) || type != com.hbm.tileentity.ModTileEntity.ZIRNOX_DESTROYED.get()) return null;
        return (world, pos, placed, tile) -> ((TileEntityZirnoxDestroyed) tile).tick();
    }

    @Override
    public void tick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        Block blockAbove = level.getBlockState(pos.above()).getBlock();

        if (blockAbove == net.minecraft.world.level.block.Blocks.AIR) {
            if (random.nextInt(10) == 0) {
                level.setBlock(pos.above(), ModBlocks.GAS_MELTDOWN.get().defaultBlockState(), 3);
            }
        } else if (blockAbove == ModBlocks.FOAM_LAYER.get() || blockAbove == ModBlocks.BLOCK_FOAM.get()) {
            if (random.nextInt(25) == 0) {
                BlockPos core = findCore(level, pos);
                if (core != null) {
                    BlockEntity te = level.getBlockEntity(core);
                    if (te instanceof TileEntityZirnoxDestroyed destroyed) {
                        destroyed.extinguish();
                    }
                }
            }
        }

        if (random.nextInt(10) == 0 && level.getBlockState(pos.above()).getBlock() == net.minecraft.world.level.block.Blocks.AIR) {
            level.setBlock(pos.above(), ModBlocks.GAS_MELTDOWN.get().defaultBlockState(), 3);
        }

        level.scheduleTick(pos, this, getTickRate(level, pos));
    }

    public int getTickRate(Level level, BlockPos pos) {
        return 100 + level.random.nextInt(20);
    }

    @Override
    public void onPlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);

        if (!level.isClientSide && level.random.nextInt(4) == 0) {
            CompoundTag data = new CompoundTag();
            data.putString("type", "rbmkflame");
            data.putInt("maxAge", 90);
            PacketDispatcher.sendAuxParticleNT(data,
                    pos.getX() + 0.25 + level.random.nextDouble() * 0.5,
                    pos.getY() + 1.75,
                    pos.getZ() + 0.25 + level.random.nextDouble() * 0.5,
                    level,
                    pos
            );

            level.playSound(null, pos.getX() + 0.5F, pos.getY() + 0.5, pos.getZ() + 0.5,
                    SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS,
                    1.0F + level.random.nextFloat(),
                    level.random.nextFloat() * 0.7F + 0.3F
            );
        }

        level.scheduleTick(pos, this, getTickRate(level, pos));
    }

    @Override
    public void wasExploded(@NotNull Level level, @NotNull BlockPos pos, net.minecraft.world.level.@NotNull Explosion explosion) {
        // Ничего не делаем
    }

    @Override
    public void onRemove(BlockState state, @NotNull Level level, @NotNull BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            // Проверяем, что это ядро мультиблока, чтобы не дублировать дроп
            if (isCore(state)) {
                // Дропаем предметы
                List<ItemStack> drops = getDrops();
                for (ItemStack stack : drops) {
                    popResource(level, pos, stack);
                }
            }

            // Вызываем супер, чтобы удалить TileEntity
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    private List<ItemStack> getDrops() {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(ModBlocks.CONCRETE_SMOOTH.get(), 6));
        drops.add(new ItemStack(ModItems.PIPE_STEEL.get(), 4));
        drops.add(new ItemStack(ModBlocks.STEEL_GRATE.get(), 2));
        drops.add(new ItemStack(ModItems.DEBRIS_METAL.get(), 6));
        drops.add(new ItemStack(ModItems.DEBRIS_GRAPHITE.get(), 2));
        drops.add(new ItemStack(ModItems.FALLOUT.get(), 4));
        return drops;
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(100.0F, 800.0F)
                .noOcclusion()
                .noLootTable()
                .requiresCorrectToolForDrops();
    }

    @Override
    public int[] getDimensions() {
        return new int[] {1, 0, 2, 2, 2, 2};
    }

    @Override
    public int getZOffset() {
        return -1;
    }

}