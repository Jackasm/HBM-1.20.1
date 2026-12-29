package com.hbm.render.overlay;


import com.hbm.api.fluid.IFluidContainer;
import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.machine.fusion.TileEntityFusionBoiler;
import com.hbm.tileentity.machine.fusion.TileEntityFusionMHDT;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import net.minecraft.ChatFormatting;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.network.chat.Component;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;

public class TileEntityOverlayProvider implements IOverlayProvider {

    @Override
    public boolean shouldRender(OverlayContext context) {
        if (context.mc().hitResult == null ||
                context.mc().hitResult.getType() != HitResult.Type.BLOCK) {
            return false;
        }

        BlockPos pos = ((BlockHitResult) context.mc().hitResult).getBlockPos();
        Level level = context.mc().level;

        assert level != null;
        return fusionCore(level, pos) != null || level.getBlockEntity(pos) != null;
    }

    @Override
    public List<OverlaySection> getSections(OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();

        assert context.mc().hitResult != null;
        BlockPos pos = ((BlockHitResult) context.mc().hitResult).getBlockPos();
        Level level = context.mc().level;
        assert level != null;
        BlockEntity fusion = fusionCore(level, pos);
        if (fusion != null) return List.of(fusionSection(fusion));
        BlockEntity tileEntity = level.getBlockEntity(pos);

        if (tileEntity != null) {
            OverlaySection section = new OverlaySection(OverlaySection.Type.TILE_ENTITY);

            // Пример для энергетических систем
            if (tileEntity instanceof IEnergyStorage energy) {
                int stored = energy.getEnergyStored();
                int capacity = energy.getMaxEnergyStored();
                float percentage = capacity > 0 ? (stored * 100f / capacity) : 0;

                section.addLine(Component.translatable("hbm.text.overlay_energy", formatNumber(stored), formatNumber(capacity)));

                String energyBar = createBar(percentage, 20);
                section.addLine(Component.literal(energyBar)
                        .withStyle(style -> style.withColor(getEnergyColor(percentage))));
            }

            // Пример для инвентарей
            if (tileEntity instanceof IItemHandler itemHandler) {
                int slots = itemHandler.getSlots();
                int filled = 0;
                for (int i = 0; i < slots; i++) {
                    if (!itemHandler.getStackInSlot(i).isEmpty()) filled++;
                }

                section.addLine(Component.translatable("hbm.text.text_13", filled, slots));
            }

            // Пример для жидкостей
            if (tileEntity instanceof IFluidContainer fluidContainer) {
                FluidTypeHBM fluid = fluidContainer.getFluidType();
                if (fluid != Fluids.NONE.get()) {

                    long amount = fluidContainer.getFluidAmount(fluid);
                    long capacity = fluidContainer.getCapacity(fluid);
                    float percentage = capacity > 0 ? (amount * 100f / capacity) : 0;

                    section.addLine(Component.literal("💧 " + fluid.getLocalizedName() +
                            ": " + formatNumber((int)amount) + "/" + formatNumber((int)capacity) + " мБ"));

                    String fluidBar = createBar(percentage, 15);
                    section.addLine(Component.literal(fluidBar)
                            .withStyle(style -> style.withColor(0x1E90FF)));
                }
            }

            if (!section.getLines().isEmpty()) {
                sections.add(section);
            }
        }

        return sections;
    }

    private BlockEntity fusionCore(Level level, BlockPos pos) {
        if (!(level.getBlockState(pos).getBlock() instanceof BlockDummyable block)) return null;
        if (!(block instanceof com.hbm.blocks.machine.fusion.MachineFusionBoiler)
                && !(block instanceof com.hbm.blocks.machine.fusion.MachineFusionMHDT)) return null;
        BlockPos core = block.findCore(level, pos);
        if (core == null || !level.hasChunkAt(core)) return null;
        BlockEntity tile = level.getBlockEntity(core);
        return tile instanceof TileEntityFusionBoiler || tile instanceof TileEntityFusionMHDT ? tile : null;
    }

    private OverlaySection fusionSection(BlockEntity tile) {
        OverlaySection section = new OverlaySection(OverlaySection.Type.TILE_ENTITY);
        if (tile instanceof TileEntityFusionBoiler boiler) {
            section.addLine(Component.literal("→ ").withStyle(ChatFormatting.GREEN)
                    .append(Component.literal(formatNumber(boiler.plasmaEnergy) + " TU").withStyle(ChatFormatting.WHITE)));
            addFusionTanks(section, boiler.tanks);
        } else if (tile instanceof TileEntityFusionMHDT turbine) {
            boolean sufficient = turbine.hasMinimumPlasma(), cool = turbine.isCool();
            long output = (long) Math.floor(turbine.plasmaEnergy * TileEntityFusionMHDT.PLASMA_EFFICIENCY);
            if (!sufficient) output /= 2;
            section.addLine(Component.literal("→ ").withStyle(ChatFormatting.GREEN)
                    .append(Component.literal(formatNumber(turbine.plasmaEnergy) + " / "
                            + formatNumber(TileEntityFusionMHDT.MINIMUM_PLASMA) + " TU/t")
                            .withStyle(sufficient ? ChatFormatting.WHITE : ChatFormatting.GOLD)));
            section.addLine(Component.literal("← ").withStyle(ChatFormatting.RED)
                    .append(Component.literal(formatNumber(cool ? output : 0) + " HE/t").withStyle(ChatFormatting.WHITE)));
            addFusionTanks(section, turbine.tanks);
            if (turbine.plasmaEnergy > 0 && !sufficient)
                section.addLine(Component.translatable("overlay.fusion.low_power").withStyle(ChatFormatting.GOLD));
            if (!cool)
                section.addLine(Component.translatable("overlay.fusion.insufficient_cooling").withStyle(ChatFormatting.RED));
        }
        return section;
    }

    private void addFusionTanks(OverlaySection section, FluidTankHBM[] tanks) {
        for (int i = 0; i < tanks.length; i++) {
            FluidTankHBM tank = tanks[i];
            section.addLine(Component.literal(i == 0 ? "→ " : "← ")
                    .withStyle(i == 0 ? ChatFormatting.GREEN : ChatFormatting.RED)
                    .append(Component.literal(tank.getTankType().getLocalizedName() + ": "
                            + tank.getFill() + "/" + tank.getMaxFill() + " mB").withStyle(ChatFormatting.WHITE)));
        }
    }

    private String formatNumber(long number) {
        if (number >= 1000000) {
            return String.format("%.1fM", number / 1000000.0);
        } else if (number >= 1000) {
            return String.format("%.1fk", number / 1000.0);
        }
        return String.valueOf(number);
    }

    private String createBar(float percentage, int length) {
        int filledChars = (int) (percentage / 100 * length);
        StringBuilder bar = new StringBuilder();

        for (int i = 0; i < length; i++) {
            bar.append(i < filledChars ? "█" : "░");
        }

        return String.format("%s %.1f%%", bar, percentage);
    }

    private int getEnergyColor(float percentage) {
        if (percentage > 75) return 0x00FF00;
        if (percentage > 50) return 0xFFFF00;
        if (percentage > 25) return 0xFFA500;
        return 0xFF4500;
    }
}