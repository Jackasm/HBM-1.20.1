package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineChemicalFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Химическая фабрика: основание 5×5, высота три блока, порты по периметру. */
public class MachineChemicalFactory extends BlockDummyable implements com.hbm.blocks.ILookOverlay {
    public MachineChemicalFactory(Properties properties) { super(properties); }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).noOcclusion().noLootTable();
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DUMMY_STATE, FACING);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection()).setValue(DUMMY_STATE, 0);
    }

    @Override public int[] getDimensions() { return new int[] {2, 0, 2, 2, 2, 2}; }
    @Override public int getZOffset() { return -2; }

    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][] {
            {-2,0,-2,Direction.WEST.ordinal()}, {-2,0,-2,Direction.NORTH.ordinal()},
            {-1,0,-2,Direction.NORTH.ordinal()}, {0,0,-2,Direction.NORTH.ordinal()},
            {1,0,-2,Direction.NORTH.ordinal()}, {2,0,-2,Direction.NORTH.ordinal()},
            {2,0,-2,Direction.EAST.ordinal()}, {-2,0,-1,Direction.WEST.ordinal()},
            {2,0,-1,Direction.EAST.ordinal()}, {-2,0,0,Direction.WEST.ordinal()},
            {2,0,0,Direction.EAST.ordinal()}, {-2,0,1,Direction.WEST.ordinal()},
            {2,0,1,Direction.EAST.ordinal()}, {-2,0,2,Direction.WEST.ordinal()},
            {-2,0,2,Direction.SOUTH.ordinal()}, {-1,0,2,Direction.SOUTH.ordinal()},
            {0,0,2,Direction.SOUTH.ordinal()}, {1,0,2,Direction.SOUTH.ordinal()},
            {2,0,2,Direction.SOUTH.ordinal()}, {2,0,2,Direction.EAST.ordinal()},
            {-2,2,-2,Direction.UP.ordinal()},
            {-2,2,-1,Direction.UP.ordinal()},
            {-2,2,0,Direction.UP.ordinal()},
            {-2,2,1,Direction.UP.ordinal()},
            {-2,2,2,Direction.UP.ordinal()},
            {2,2,-2,Direction.UP.ordinal()},
            {2,2,-1,Direction.UP.ordinal()},
            {2,2,0,Direction.UP.ordinal()},
            {2,2,1,Direction.UP.ordinal()},
            {2,2,2,Direction.UP.ordinal()}
        };
    }

    @Override @Nullable
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineChemicalFactory(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        return null;
    }

    @Override @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
            @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (isCore(state))
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineChemicalFactory machine) machine.tick();
            };
        return null;
    }

    /** При демонтаже возвращаем также батарею и чертёж, скрытые от автоматики. */
    @Override protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) return;
        if (!(level.getBlockEntity(pos) instanceof TileEntityMachineChemicalFactory machine)) return;
        var inventory = machine.getItemHandler();
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            var stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5,
                        pos.getZ() + 0.5, stack.copy());
                inventory.setStackInSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
            }
        }
    }

    @Override protected boolean standardOpenBehavior(Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, int guiId) {
        if (!level.isClientSide && !player.isShiftKeyDown()) {
            BlockPos core = findCore(level, pos);
            if (core != null && level.getBlockEntity(core) instanceof TileEntityMachineChemicalFactory)
                com.hbm.network.PacketHandler.sendToPlayer(new com.hbm.network.client.ChemicalPlantCatalogPacket(
                        com.hbm.inventory.recipes.ChemicalPlantRecipes.INSTANCE.serializeCatalog()),
                        (net.minecraft.server.level.ServerPlayer) player);
        }
        return super.standardOpenBehavior(level, pos, player, guiId);
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public java.util.List<com.hbm.render.overlay.OverlaySection> getSections(Level level, BlockPos pos,
            com.hbm.render.overlay.OverlayContext context) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityMachineChemicalFactory machine))
            return java.util.List.of();
        int port = machine.portIndex(pos);
        if (port == -1) return java.util.List.of();
        var section = new com.hbm.render.overlay.OverlaySection(com.hbm.render.overlay.OverlaySection.Type.CUSTOM);
        var title = net.minecraft.network.chat.Component.translatable(getDescriptionId());
        section.addLine(title.withStyle(net.minecraft.ChatFormatting.YELLOW));
        if (port == -2) {
            section.addLine(net.minecraft.network.chat.Component.literal("-> ").withStyle(net.minecraft.ChatFormatting.GREEN)
                    .append(net.minecraft.network.chat.Component.literal(machine.core.water.getTankType().getLocalizedName()).withStyle(net.minecraft.ChatFormatting.RESET)));
            section.addLine(net.minecraft.network.chat.Component.literal("<- ").withStyle(net.minecraft.ChatFormatting.RED)
                    .append(net.minecraft.network.chat.Component.literal(machine.core.lps.getTankType().getLocalizedName()).withStyle(net.minecraft.ChatFormatting.RESET)));
        } else {
            section.addLine(net.minecraft.network.chat.Component.literal("-> ").withStyle(net.minecraft.ChatFormatting.YELLOW)
                    .append(net.minecraft.network.chat.Component.literal("Recipe field [" + (port + 1) + "]").withStyle(net.minecraft.ChatFormatting.RESET)));
        }
        return java.util.List.of(section);
    }
}
