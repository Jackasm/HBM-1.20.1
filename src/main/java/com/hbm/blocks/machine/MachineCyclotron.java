package com.hbm.blocks.machine;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.items.tool.ItemTooling;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineCyclotron;
import com.hbm.sound.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MachineCyclotron extends BlockDummyable implements IToolable {

    private static final VoxelShape SHAPE = Shapes.block(); // каждый блок имеет форму куба
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public MachineCyclotron(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DUMMY_STATE, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(DUMMY_STATE, 0);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return new TileEntityMachineCyclotron(pos, state);
        } else if (isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        } else {
            return null; // обычные заглушки без TileEntity
        }
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {

        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && stack.getItem() instanceof ItemTooling) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockPos core = findCore(level, pos);
        if (core == null) return InteractionResult.PASS;

        BlockEntity blockEntity = level.getBlockEntity(core);
        if (!(blockEntity instanceof TileEntityMachineCyclotron press)) {
            return InteractionResult.PASS;
        }

        if (!player.isCrouching()) {
            for (int i = 0; i < 4; i++) {
                if (!press.getPlug(i) && stack.is(TileEntityMachineCyclotron.getItemForPlug(i))) {
                    press.setPlug(i);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                    level.playSound(null, pos, ModSounds.UPGRADE_PLUG.get(), SoundSource.BLOCKS, 1.5F, 1.0F);
                    return InteractionResult.SUCCESS;
                }
            }
            NetworkHooks.openScreen((ServerPlayer) player, press, core);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }


    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_CYCLOTRON.get()) {
            return (level1, pos, state1, blockEntity) -> {
                if (blockEntity instanceof TileEntityMachineCyclotron press) {
                    if (level1.isClientSide) {
                        press.clientTick();
                    } else {
                        TileEntityMachineCyclotron.serverTick(level1, pos, state1, press);
                    }
                }
            };
        }
        return null;
    }

    @Override
    protected void removeAllDummies(Level level, BlockPos corePos, Direction facing) {
        // При удалении заглушки её onRemove() иначе снова удаляет ядро,
        // пока исходный вызов onRemove(core) ещё выполняется.
        boolean previous = safeRem;
        setSafeRem(true);
        try {
            super.removeAllDummies(level, corePos, facing);
        } finally {
            setSafeRem(previous);
        }
    }

    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        // Базовая реализация видит только 9 автоматизированных слотов:
        // батарея (9) и улучшения (10–11) иначе пропадали при демонтаже.
        if (level.isClientSide || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS))
            return;
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof TileEntityMachineCyclotron cyclotron)
            cyclotron.dropInventoryItems(level, pos);
        else
            super.handleDrops(level, pos, state);
    }

    @Override
    public boolean onScrew(Level world, Player player, BlockPos pos, Direction side, float fX, float fY, float fZ, ToolType tool) {

        if (tool != ToolType.HAND_DRILL)
            return false;

        BlockState state = world.getBlockState(pos);
        if (isCore(state))
            return false;

        // Удаление одной заглушки с safeRem оставляло в мире
        // неполный мультиблок и осиротевшие прокси. Демонтируем через ядро:
        // BlockDummyable.onRemove удалит остальные части и вызовет handleDrops.
        if (!world.isClientSide) {
            BlockPos core = findCore(world, pos);
            if (core == null) return false;
            // destroyBlock(..., false) не вызывает playerWillDestroy, поэтому
            // базовый BlockDummyable не выдаёт предмет самой машины.
            // Содержимое 12 слотов при этом выбрасывает handleDrops из onRemove.
            if (!world.destroyBlock(core, false)) return false;
            if (!player.isCreative()
                    && world.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) {
                net.minecraft.world.Containers.dropItemStack(world,
                        core.getX() + 0.5, core.getY() + 0.5, core.getZ() + 0.5,
                        getMachineItem());
            }
        }
        return true;
    }


    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    // Модель целиком рисует BER ядра. Иначе generated cube_all
    // закрывает OBJ непрозрачными кубами каждой заглушки.
    @Override
    public @NotNull net.minecraft.world.level.block.RenderShape getRenderShape(@NotNull BlockState state) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    @Override
    public @NotNull VoxelShape getOcclusionShape(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public @NotNull VoxelShape getVisualShape(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return Shapes.empty();
    }

    public static Block.Properties createProperties() {
        return Block.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion()
                .requiresCorrectToolForDrops()
                .pushReaction(PushReaction.DESTROY);
    }

    @Override
    public int[] getDimensions() {
        return new int[] {2, 0, 2, 2, 2, 2}; // 5×5×3
    }

    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][] {
                {2, 0, 1, Direction.EAST.get3DDataValue()},
                {2, 0, 0, Direction.EAST.get3DDataValue()},
                {2, 0, -1, Direction.EAST.get3DDataValue()},
                {-2, 0, 1, Direction.WEST.get3DDataValue()},
                {-2, 0, 0, Direction.WEST.get3DDataValue()},
                {-2, 0, -1, Direction.WEST.get3DDataValue()},
                {1, 0, 2, Direction.SOUTH.get3DDataValue()},
                {0, 0, 2, Direction.SOUTH.get3DDataValue()},
                {-1, 0, 2, Direction.SOUTH.get3DDataValue()},
                {1, 0, -2, Direction.NORTH.get3DDataValue()},
                {0, 0, -2, Direction.NORTH.get3DDataValue()},
                {-1, 0, -2, Direction.NORTH.get3DDataValue()}
        };
    }

    @Override
    public int getZOffset() {
        return 2; // смещение точки установки относительно ядра
    }

}