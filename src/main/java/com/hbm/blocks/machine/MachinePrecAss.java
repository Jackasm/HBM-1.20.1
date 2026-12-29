package com.hbm.blocks.machine;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachinePrecAss;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Precision assembler: same footprint and ports as the standard assembler. */
public class MachinePrecAss extends MachineAssemblyMachine implements com.hbm.blocks.ILookOverlay {
    public MachinePrecAss(BlockBehaviour.Properties properties) { super(properties); }
    public static BlockBehaviour.Properties createProperties() { return MachineAssemblyMachine.createProperties(); }

    @Override @Nullable public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachinePrecAss(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        return null;
    }

    @Override @Nullable public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
            @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (isCore(state) && type == ModTileEntity.MACHINE_PRECASS.get())
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachinePrecAss machine) machine.tick();
            };
        return null;
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public java.util.List<com.hbm.render.overlay.OverlaySection> getSections(Level level, BlockPos pos,
            com.hbm.render.overlay.OverlayContext context) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityMachinePrecAss machine))
            return java.util.List.of();
        var section = new com.hbm.render.overlay.OverlaySection(com.hbm.render.overlay.OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(getMachineItem());
        section.addLine(net.minecraft.network.chat.Component.translatable(getDescriptionId()).withStyle(net.minecraft.ChatFormatting.YELLOW));
        section.addLine(net.minecraft.network.chat.Component.literal(machine.getPower() + " / " + machine.getMaxPower() + " HE").withStyle(net.minecraft.ChatFormatting.GREEN));
        for (var tank : machine.inputTanks) {
            if (tank.getTankType() != com.hbm.inventory.fluid.Fluids.NONE.get())
                section.addLine(net.minecraft.network.chat.Component.literal("-> " + tank.getTankType().getLocalizedName() + ": " + tank.getFill() + " / " + tank.getCapacity() + " mB").withStyle(net.minecraft.ChatFormatting.GREEN));
        }
        for (var tank : machine.outputTanks) {
            if (tank.getTankType() != com.hbm.inventory.fluid.Fluids.NONE.get())
                section.addLine(net.minecraft.network.chat.Component.literal("<- " + tank.getTankType().getLocalizedName() + ": " + tank.getFill() + " / " + tank.getCapacity() + " mB").withStyle(net.minecraft.ChatFormatting.RED));
        }
        var recipe = machine.getRecipe();
        if (recipe != null) {
            section.addLine(net.minecraft.network.chat.Component.literal(recipe.getLocalizedName()));
            section.addLine(net.minecraft.network.chat.Component.literal(String.format(java.util.Locale.ROOT, "%.0f%%", Math.min(100D, 100D * machine.progress / Math.max(1, recipe.duration)))));
        }
        return java.util.List.of(section);
    }

    @Override protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS))
            return;
        if (!(level.getBlockEntity(pos) instanceof TileEntityMachinePrecAss machine)) return;
        for (int slot = 0; slot < machine.inventory.getSlots(); slot++) {
            var stack = machine.inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5,
                    pos.getZ() + 0.5, stack.copy());
            machine.inventory.setStackInSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
        }
    }

    @Override protected boolean standardOpenBehavior(Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, int guiId) {
        // Call BlockDummyable's menu behavior without invoking the standard
        // assembler's catalog packet. Its MenuProvider is the precision core.
        if (level.isClientSide) return true;
        if (!player.isShiftKeyDown()) {
            BlockPos core = findCore(level, pos);
            if (core == null) return false;
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                    && level.getBlockEntity(core) instanceof TileEntityMachinePrecAss machine) {
                com.hbm.network.PacketHandler.sendToPlayer(new com.hbm.network.client.PrecAssCatalogPacket(
                        com.hbm.inventory.recipes.PrecAssRecipes.INSTANCE.serializeCatalog()),
                        serverPlayer);
                openMachineScreen(serverPlayer, machine, core);
                return true;
            }
            return false;
        }
        return true;
    }
}
