package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntitySolarBoiler;
import com.hbm.util.BobMathUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MachineSolarBoiler extends BlockDummyable implements ILookOverlay {

    public MachineSolarBoiler(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return new TileEntitySolarBoiler(pos, state);
        } else if (isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setFluid();
        }
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.SOLAR_BOILER.get()) {
            return (level1, pos, state1, blockEntity) -> {
                if (blockEntity instanceof TileEntitySolarBoiler boiler) {
                    boiler.tick();
                }
            };
        }
        return null;
    }

    @Override
    public int[] getDimensions() {
        return new int[]{2, 0, 1, 1, 1, 1};
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    @Override
    protected void fillSpace(LevelAccessor level, BlockPos pos, BlockPos corePos, Direction dir) {
        super.fillSpace(level, pos, corePos, dir);

        // Добавляем extra блок на 2 блока выше
        this.makeExtra(level, corePos.above(2));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntitySolarBoiler boiler)) {
            return List.of();
        }

        OverlaySection section = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new ItemStack(this));
        section.addLine(Component.translatable(getDescriptionId()).withStyle(ChatFormatting.YELLOW));

        FluidTankHBM[] tanks = boiler.getAllTanks();
        for (int i = 0; i < tanks.length; i++) {
            FluidTankHBM tank = tanks[i];
            String arrow = i == 0 ? ChatFormatting.GREEN + "-> " : ChatFormatting.RED + "<- ";
            section.addLine(Component.literal(arrow + ChatFormatting.RESET + tank.getTankType().getLocalizedName()
                    + ": " + tank.getFill() + "/" + tank.getMaxFill() + " mB"));
        }

        if (boiler.activeMirrors >= 0) {
            section.addLine(Component.translatable("overlay.hbm.solar_boiler.mirrors", boiler.activeMirrors));
            section.addLine(Component.translatable("overlay.hbm.solar_boiler.heat", boiler.lastHeat, TileEntitySolarBoiler.HEAT_PER_MB));
            section.addLine(Component.translatable("overlay.hbm.solar_boiler.steam", boiler.steamProduced));
        }
        if (boiler.lastHeat < TileEntitySolarBoiler.HEAT_PER_MB) {
            section.addLine(Component.translatable("hbm.text.too_cold")
                    .withStyle(BobMathUtil.getBlink() ? ChatFormatting.RED : ChatFormatting.YELLOW));
        }
        return List.of(section);
    }

    public static Properties createProperties() {
        return Properties.of()
                .strength(5.0F, 10.0F)
                .noOcclusion()
                .requiresCorrectToolForDrops();
    }


}