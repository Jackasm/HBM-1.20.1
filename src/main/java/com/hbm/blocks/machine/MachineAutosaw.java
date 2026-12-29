package com.hbm.blocks.machine;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityMachineAutosaw;
import com.hbm.tileentity.machine.TileEntityFieldHarvester;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MachineAutosaw extends BaseEntityBlock implements ILookOverlay, ITooltipProvider, IToolable {

    public MachineAutosaw(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new TileEntityMachineAutosaw(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.AUTOSAW.get()) {
            return (level1, pos, state1, blockEntity) -> {
                if (blockEntity instanceof TileEntityMachineAutosaw saw) {
                    saw.tick();
                }
            };
        }
        return null;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (!player.isShiftKeyDown() && !(heldItem.getItem() instanceof IItemFluidIdentifier)
                && !(heldItem.getItem() instanceof com.hbm.items.tool.ItemTooling)
                && level.getBlockEntity(pos) instanceof TileEntityFieldHarvester tile) {
            if (player instanceof ServerPlayer server) NetworkHooks.openScreen(server, tile, pos);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (player.isShiftKeyDown() || !(heldItem.getItem() instanceof IItemFluidIdentifier identifier)
                || !(level.getBlockEntity(pos) instanceof IFluidCopiable machine)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        FluidTypeHBM type = identifier.getType(level, pos, heldItem);
        if (!TileEntityMachineAutosaw.acceptedFuels.contains(type)) return InteractionResult.PASS;
        machine.getTankToPaste().setType(type);
        level.getBlockEntity(pos).setChanged();
        player.sendSystemMessage(Component.translatable("hbm.text.changed_type_to")
                .append(Component.translatable(type.getDescriptionId())).append(Component.literal("!")));
        return InteractionResult.CONSUME;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer != null && level.getBlockEntity(pos) instanceof TileEntityMachineAutosaw saw) {
            saw.rear = placer.getDirection().getOpposite();
            saw.setChanged();
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!level.isClientSide && !state.is(replacement.getBlock())
                && level.getBlockEntity(pos) instanceof TileEntityFieldHarvester tile) {
            for (int slot = 0; slot < tile.storage.getSlots(); slot++) {
                Block.popResource(level, pos, tile.storage.getStackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    public static Block.Properties createProperties() {
        return Block.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion()
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();

        BlockEntity te = level.getBlockEntity(pos);
        if (!(te instanceof IFluidCopiable machine)) return sections;
        var tank = machine.getTankToPaste();

        OverlaySection mainSection = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        mainSection.setIcon(new ItemStack(this));

        String tankName = Component.translatable(this.getDescriptionId()).getString();
        mainSection.addLine(Component.literal(tankName).withStyle(style -> style.withColor(0xFFD700)));

        // Информация о жидкости
        mainSection.addLine(Component.literal(tank.getTankType().getLocalizedName() + ": " +
                tank.getFill() + "/" + tank.getMaxFill() + " mB"));

        if (isSuspended(te)) {
            mainSection.addLine(Component.literal("§c! " + Component.translatable(this.getDescriptionId() + ".suspended").getString() + " !"));
        }

        sections.add(mainSection);

        return sections;
    }

    protected boolean isSuspended(BlockEntity tile) {
        return tile instanceof TileEntityMachineAutosaw saw && saw.isSuspended;
    }

    protected void toggleSuspended(BlockEntity tile) {
        if (tile instanceof TileEntityMachineAutosaw saw) saw.isSuspended = !saw.isSuspended;
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float x, float y, float z, ToolType tool) {
        BlockEntity tile = level.getBlockEntity(pos);
        if (tool != ToolType.SCREWDRIVER || !(tile instanceof IFluidCopiable)) return false;
        if (!level.isClientSide) {
            toggleSuspended(tile);
            tile.setChanged();
        }
        return true;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean shouldRender(Level level, BlockPos pos) {
        return true;
    }

}