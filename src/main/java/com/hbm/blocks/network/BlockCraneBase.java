package com.hbm.blocks.network;

import com.hbm.api.block.IToolable;
import com.hbm.items.tool.ItemTooling;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import com.hbm.tileentity.network.TileEntityCraneBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Shared crane block behavior. Direction settings live in the block entity
 * so both horizontal and vertical ports are supported.
 */
public abstract class BlockCraneBase extends BaseEntityBlock implements IToolable {
    protected BlockCraneBase() {
        super(Properties.of().strength(5.0F, 10.0F).sound(SoundType.METAL).noOcclusion());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer != null
                && level.getBlockEntity(pos) instanceof TileEntityCraneBase crane) {
            crane.directions().setPlacementFacing(placer.getDirection().getOpposite());
            crane.notifyDirectionChanged();
        }
    }

    protected static boolean isScrewdriver(ItemStack stack) {
        return stack.getItem() instanceof ItemTooling tool && tool.getToolType() == ToolType.SCREWDRIVER;
    }

    protected static void appendScrewdriverHints(java.util.List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.hbm.crane.screwdriver.input").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.hbm.crane.screwdriver.output").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float hitX, float hitY, float hitZ, ToolType tool) {
        if (tool != ToolType.SCREWDRIVER) return false;
        if (level.isClientSide) return true;
        if (!(level.getBlockEntity(pos) instanceof TileEntityCraneBase crane)) return false;
        if (player.isShiftKeyDown()) crane.directions().setOutput(side);
        else crane.directions().setInput(side);
        crane.notifyDirectionChanged();
        return true;
    }

    @Override
    public abstract BlockEntity newBlockEntity(BlockPos pos, BlockState state);
}
