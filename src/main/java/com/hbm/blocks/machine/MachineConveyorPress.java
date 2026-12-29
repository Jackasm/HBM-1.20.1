package com.hbm.blocks.machine;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.network.BlockConveyor;
import com.hbm.items.machine.ItemStamp;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityConveyorPress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;

import java.util.List;

public final class MachineConveyorPress extends BlockDummyable implements IToolable, ILookOverlay {
    public MachineConveyorPress() {
        super(Properties.of().strength(5, 10).sound(SoundType.METAL).noOcclusion().noLootTable());
    }

    @Override public int[] getDimensions() { return new int[]{2, 0, 0, 0, 0, 0}; }
    @Override public int getZOffset() { return 0; }
    @Override public RenderShape getRenderShape(BlockState state) {
        return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new TileEntityConveyorPress(pos, state) : null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return isCore(state) ? createTickerHelper(type, ModTileEntity.MACHINE_CONVEYOR_PRESS.get(), TileEntityConveyorPress::tick) : null;
    }

    // Only the middle section behaves like a straight belt.
    public BlockState beltState(Level level, BlockPos pos) {
        var base = level.getBlockState(pos.below());
        if (!base.is(this) || !isCore(base)) return null;
        Direction output = base.getValue(FACING).getClockWise();
        return BlockConveyor.of(BlockConveyor.Kind.REGULAR).defaultBlockState().setValue(BlockConveyor.PATH, output.get3DDataValue());
    }

    @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        var belt = beltState(level, pos);
        if (belt != null) belt.getBlock().entityInside(belt, level, pos, entity);
    }

    private TileEntityConveyorPress press(Level level, BlockPos pos) {
        var core = findCore(level, pos);
        return core != null && level.getBlockEntity(core) instanceof TileEntityConveyorPress tile ? tile : null;
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                            InteractionHand hand, BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        var tile = press(level, pos);
        if (!(stack.getItem() instanceof ItemStamp) || tile == null || !tile.stamp().isEmpty()
                || !player.mayBuild() || !level.mayInteract(player, pos)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            tile.install(stack.split(1));
            level.playSound(null, pos, ModSounds.UPGRADE_PLUG.get(), SoundSource.BLOCKS, 1, 1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public boolean onScrew(Level level, Player player, BlockPos pos, Direction side, float x, float y, float z, ToolType tool) {
        if (tool != ToolType.SCREWDRIVER || !player.mayBuild() || !level.mayInteract(player, pos)) return false;
        var tile = press(level, pos);
        if (tile == null || tile.stamp().isEmpty()) return false;
        if (!level.isClientSide) player.getInventory().placeItemBackInInventory(tile.removeStamp());
        return true;
    }


    @Override public void appendHoverText(ItemStack stack, BlockGetter level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("block.hbm.machine_conveyor_press.belt"));
        lines.add(Component.translatable("block.hbm.machine_conveyor_press.stamp"));
    }

    @Override @OnlyIn(Dist.CLIENT)
    public void printHook(RenderGuiOverlayEvent.Pre event, Level level, BlockPos pos) {
        var tile = press(level, pos);
        if (tile != null) ILookOverlay.printGeneric(event, getName().getString(), 0xffff00, 0x404000,
                List.of(Component.literal(tile.getPower() + " / " + tile.getMaxPower() + " HE"),
                        tile.stamp().isEmpty() ? Component.literal("—") : tile.stamp().getHoverName()));
    }
}
