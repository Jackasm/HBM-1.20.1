package com.hbm.blocks.network;

import com.hbm.blocks.ILookOverlay;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.TileEntityFluidValve;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

public final class FluidValve extends FluidDuctBase implements ILookOverlay {
    public enum Control { MANUAL, REDSTONE, COUNTER }
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private final Control control;

    public FluidValve(Control control) {
        super(Properties.of().strength(5, 10).requiresCorrectToolForDrops());
        this.control = control;
        registerDefaultState(defaultBlockState().setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityFluidValve(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModTileEntity.FLUID_VALVE.get(), (world, pos, current, valve) -> valve.tick());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(OPEN, control == Control.REDSTONE
                && context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (control == Control.REDSTONE && !level.isClientSide && level.getBlockEntity(pos) instanceof TileEntityFluidValve valve) {
            valve.setOpen(level.hasNeighborSignal(pos));
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.getItemInHand(hand).getItem() instanceof IItemFluidIdentifier) {
            return super.use(state, level, pos, player, hand, hit);
        }
        if (control != Control.MANUAL || player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TileEntityFluidValve valve) {
            valve.setOpen(!state.getValue(OPEN));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityFluidValve valve)) return List.of();
        var fluid = valve.getFluidType();
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(fluid.getLocalizedName()).withStyle(style -> style.withColor(fluid.getColor())));
        if (control == Control.COUNTER) lines.add(Component.literal(valve.getCounter() + " mB"));
        var section = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        ILookOverlay.printGeneric(section, getName().getString(), 0xffff00, lines);
        return List.of(section);
    }
}
