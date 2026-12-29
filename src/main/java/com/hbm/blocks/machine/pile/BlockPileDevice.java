package com.hbm.blocks.machine.pile;

import com.hbm.api.block.IToolable;
import com.hbm.items.machine.ItemPileRodMK2;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.machine.pile.TileEntityPileCore;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.pile.TileEntityPileControl;
import com.hbm.tileentity.machine.pile.TileEntityPileLoader;
import com.hbm.tileentity.machine.pile.TileEntityPileVent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SoundType;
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

/** Три зарегистрированных варианта устройства вместо метаданных 1.7.10. */
public class BlockPileDevice extends BaseEntityBlock implements IToolable, ILookOverlay {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final PileDeviceKind kind;

    public BlockPileDevice(PileDeviceKind kind) {
        super(Properties.of().mapColor(MapColor.METAL).strength(5, 10).sound(SoundType.METAL)
                .pushReaction(PushReaction.BLOCK).noOcclusion()
                .isRedstoneConductor((state, level, pos) -> false));
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction side = context.getClickedFace();
        if (kind == PileDeviceKind.CONTROL && side != Direction.UP) return null;
        Direction facing = kind == PileDeviceKind.CONTROL || !side.getAxis().isHorizontal()
                ? context.getHorizontalDirection().getOpposite() : side;
        return defaultBlockState().setValue(FACING, facing);
    }

    // Только наружная грань загрузчика и привода поддерживает соседние блоки.
    // Вентилятор не предоставляет прочных граней; коллизия при этом остаётся полной.
    private static final VoxelShape NORTH_SUPPORT = Block.box(0, 0, 0, 16, 16, 1);
    private static final VoxelShape SOUTH_SUPPORT = Block.box(0, 0, 15, 16, 16, 16);
    private static final VoxelShape WEST_SUPPORT = Block.box(0, 0, 0, 1, 16, 16);
    private static final VoxelShape EAST_SUPPORT = Block.box(15, 0, 0, 16, 16, 16);

    @Override public VoxelShape getBlockSupportShape(BlockState state, BlockGetter world, BlockPos pos) {
        if (kind == PileDeviceKind.VENT) return Shapes.empty();
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH_SUPPORT;
            case SOUTH -> SOUTH_SUPPORT;
            case WEST -> WEST_SUPPORT;
            case EAST -> EAST_SUPPORT;
            default -> Shapes.empty();
        };
    }

    /** Пыль должна соединяться с входом, даже если трасса поворачивает у устройства. */
    @Override public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        // Forge передаёт направление от пыли к соседнему блоку.
        return (kind == PileDeviceKind.CONTROL || kind == PileDeviceKind.LOADER)
                && direction != null && direction.getOpposite() == state.getValue(FACING);
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }

    @Override public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override public BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (kind) {
            case LOADER -> new TileEntityPileLoader(pos, state);
            case VENT -> new TileEntityPileVent(pos, state);
            case CONTROL -> new TileEntityPileControl(pos, state);
        };
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return switch (kind) {
            case LOADER -> createTickerHelper(type, ModTileEntity.PILE_MK2_LOADER.get(), (l, p, s, tile) -> tile.tick());
            case VENT -> createTickerHelper(type, ModTileEntity.PILE_MK2_VENT.get(), (l, p, s, tile) -> tile.tick());
            case CONTROL -> createTickerHelper(type, ModTileEntity.PILE_MK2_CONTROL.get(), (l, p, s, tile) -> tile.tick());
        };
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        if (kind != PileDeviceKind.LOADER || player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TileEntityPileLoader loader)
            loader.interact(player, hand);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        OverlaySection section = new OverlaySection(OverlaySection.Type.TILE_ENTITY);
        if (level.getBlockEntity(pos) instanceof TileEntityPileLoader loader) {
            if (loader.getChannelNumber() < 0)
                section.addLine(Component.translatable("hbm.pile.error.channel"));
            else section.addLine(Component.literal("#" + (loader.getChannelNumber() + 1)
                    + " — " + loader.getLoadedRods() + "/" + loader.getChannelCapacity()));
            section.addLine(Component.translatable("hbm.pile.temperature",
                    Math.round(loader.getChannelTemp()), TileEntityPileCore.MAX_HEAT));
            if (!loader.getVisibleRod().isEmpty())
                section.addLine(Component.translatable("hbm.pile.loading", loader.getVisibleRod().getHoverName()));
            var rods = loader.getChannelRods();
            for (int i = 0; i < rods.size(); i++) {
                var rod = rods.get(i);
                if (rod.isEmpty()) continue;
                var line = Component.literal((i + 1) + ": ").append(rod.getHoverName());
                if (rod.getItem() instanceof ItemPileRodMK2 pileRod && pileRod.getKind().lifetime > 0)
                    line.append(" — ").append(Component.translatable("hbm.pile.depletion",
                            ItemPileRodMK2.formatDepletion(ItemPileRodMK2.getDepletionPercent(rod))));
                section.addLine(line);
            }
        } else if (level.getBlockEntity(pos) instanceof TileEntityPileControl control) {
            section.addLine(Component.translatable("hbm.pile.extraction", Math.round(control.extraction * 100)));
        }
        return section.isEmpty() ? List.of() : List.of(section);
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof TileEntityPileLoader loader)
            loader.dropStoredRod();
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                                     float x, float y, float z, ToolType tool) {
        if (tool != ToolType.HAND_DRILL) return false;
        Direction outward = kind == PileDeviceKind.CONTROL ? Direction.UP : level.getBlockState(pos).getValue(FACING);
        BlockPos channel = pos.relative(outward.getOpposite());
        if (!level.hasChunkAt(channel)) return false;
        if (level.getBlockState(channel).getBlock() instanceof BlockPile pile)
            return pile.onScrew(level, player, channel, outward, x, y, z, tool);
        return false;
    }
}
