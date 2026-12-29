package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineHephaestus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * «Гефест»: башня 3×3×12, греет нефть теплом снизу. Порты — по четыре
 * у основания и вверху, как в 1.7.10 {@code MachineHephaestus}.
 */
public class MachineHephaestus extends BlockDummyable implements ILookOverlay {

    public MachineHephaestus(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineHephaestus(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid();
        return null;
    }

    /** U D N S W E: 12 в высоту, 3×3 в основании. */
    @Override
    public int[] getDimensions() {
        return new int[]{11, 0, 1, 1, 1, 1};
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    /** Восемь портов эталона: четыре у основания и четыре на высоте 11. */
    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][]{
                {1, 0, 0, Direction.EAST.ordinal()},
                {-1, 0, 0, Direction.WEST.ordinal()},
                {0, 0, 1, Direction.SOUTH.ordinal()},
                {0, 0, -1, Direction.NORTH.ordinal()},
                {1, 11, 0, Direction.EAST.ordinal()},
                {-1, 11, 0, Direction.WEST.ordinal()},
                {0, 11, 1, Direction.SOUTH.ordinal()},
                {0, 11, -1, Direction.NORTH.ordinal()},
        };
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_HEPHAESTUS.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineHephaestus hephaestus) hephaestus.tick();
            };
        }
        return null;
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();

        // Находим ядро мультиблока (на случай, если навели на extra-заглушку)
        BlockPos core = findCore(level, pos);
        if (core == null) return sections;

        BlockEntity be = level.getBlockEntity(core);
        if (!(be instanceof TileEntityMachineHephaestus hephaestus)) return sections;

        // Основная секция
        OverlaySection mainSection = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        mainSection.setIcon(getMachineItem());

        // Название
        String name = Component.translatable(this.getDescriptionId()).getString();
        mainSection.addLine(Component.literal(name).withStyle(style -> style.withColor(0xFFD700)));

        // === Информация о тепле ===
        int totalHeat = hephaestus.bufferedHeat;

        // Если общее тепло > 0, значит под машиной есть источник (лава)
        if (totalHeat > 0) {
            mainSection.addLine(Component.literal("§e🔥 Heat: §r" + totalHeat + " HU/t"));
        } else {
            mainSection.addLine(Component.literal("§c🔥 Heat: §r0 HU/t (No lava below!)"));
        }

        // === Информация о баках ===
        // Вход (Нефть)
        if (hephaestus.input.getTankType() != null && hephaestus.input.getTankType() != com.hbm.inventory.fluid.Fluids.NONE.get()) {
            String inputAmount = String.format(Locale.US, "%,d", hephaestus.input.getFill()) + " / " +
                    String.format(Locale.US, "%,d", hephaestus.input.getMaxFill()) + " mB";
            mainSection.addLine(Component.literal("§a-> §r")
                    .append(Component.translatable("overlay.boiler.input"))
                    .append(Component.literal(": "))
                    .append(hephaestus.input.getTankType().getLocalizedName())
                    .append(Component.literal(" (" + inputAmount + ")")));
        }

        // Выход (Горячая нефть)
        if (hephaestus.output.getTankType() != null && hephaestus.output.getTankType() != com.hbm.inventory.fluid.Fluids.NONE.get()) {
            String outputAmount = String.format(Locale.US, "%,d", hephaestus.output.getFill()) + " / " +
                    String.format(Locale.US, "%,d", hephaestus.output.getMaxFill()) + " mB";
            mainSection.addLine(Component.literal("§c<- §r")
                    .append(Component.translatable("overlay.boiler.output"))
                    .append(Component.literal(": "))
                    .append(hephaestus.output.getTankType().getLocalizedName())
                    .append(Component.literal(" (" + outputAmount + ")")));
        }

        sections.add(mainSection);
        return sections;
    }
}
