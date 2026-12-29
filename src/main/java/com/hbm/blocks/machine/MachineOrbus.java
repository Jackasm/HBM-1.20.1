package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.storage.TileEntityMachineOrbus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

public class MachineOrbus extends BlockDummyable {
    public MachineOrbus(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{4, 0, 2, 1, 2, 1}; }
    @Override public int getZOffset() { return -2; }

    @Override public int[][] getAllPorts(Direction dir) {
        // Центр модели SOUTH находится на углу ядра (x=0, z=0).
        // Четыре порта каждого торца занимают центральные клетки 2x2.
        return new int[][] {
            {-1, 0, -1, Direction.DOWN.ordinal()}, {-1, 0, 0, Direction.DOWN.ordinal()},
            {0, 0, -1, Direction.DOWN.ordinal()}, {0, 0, 0, Direction.DOWN.ordinal()},
            {-1, 4, -1, Direction.UP.ordinal()}, {-1, 4, 0, Direction.UP.ordinal()},
            {0, 4, -1, Direction.UP.ordinal()}, {0, 4, 0, Direction.UP.ordinal()}
        };
    }

    @Override public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineOrbus(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid();
        return null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityMachineOrbus orbus) orbus.tick();
        };
    }

    @Override public net.minecraft.world.@NotNull InteractionResult use(@NotNull BlockState state, Level level, @NotNull BlockPos pos,
                                                                        net.minecraft.world.entity.player.Player player, net.minecraft.world.@NotNull InteractionHand hand,
                                                                        net.minecraft.world.phys.@NotNull BlockHitResult hit) {
        if (!player.isShiftKeyDown()) return super.use(state, level, pos, player, hand, hit);
        if (level.isClientSide) return net.minecraft.world.InteractionResult.SUCCESS;
        BlockPos core = findCore(level, pos);
        if (core == null) return net.minecraft.world.InteractionResult.PASS;
        var stack = player.getItemInHand(hand);
        if (level.getBlockEntity(core) instanceof TileEntityMachineOrbus orbus
                && stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier identifier) {
            var type = identifier.getType(level, core, stack);
            orbus.tank.setType(type);
            orbus.setChanged();
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Changed type to ")
                    .append(type.getDescription()).append("!")
                    .withStyle(net.minecraft.ChatFormatting.YELLOW));
        }
        return net.minecraft.world.InteractionResult.CONSUME;
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().noLootTable();
    }
}
