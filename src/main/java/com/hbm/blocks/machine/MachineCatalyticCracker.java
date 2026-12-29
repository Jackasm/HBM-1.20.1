package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticCracker;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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
import java.util.Locale;

public class MachineCatalyticCracker extends BlockDummyable implements ILookOverlay {

    /**
     * Контур для SOUTH в координатах ядра: {up, down, north, south, west, east}.
     * Те же пять областей используются BlockDummyable для проверки места,
     * размещения, разборки и подсветки. Границы включительные.
     */
    private static final int[][] REGIONS = {
            {0, 0, 2, 3, 3, 3},       // фундамент, y=0
            {8, -1, 2, 0, -1, 3},     // правая колонна, y=1..8
            {13, -1, 2, 1, 3, 0},     // левая колонна, y=1..13
            {14, -1, 1, 0, 2, -1},    // верхняя башня, y=1..14
            {4, -1, -1, 3, 3, 2},     // боковой блок, y=1..4
    };

    public MachineCatalyticCracker(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineCatalyticCracker(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid();
        return null;
    }

    @Override
    public int[] getDimensions() {
        // Общий габарит пяти REGIONS для SOUTH; нижняя плита начинается на y=0.
        return new int[]{14, 0, 2, 3, 3, 3};
    }

    @Override
    public int[][] getAllDimensions() {
        return REGIONS;
    }

    @Override
    public int getZOffset() {
        return -2;
    }

    /**
     * Восемь портов эталона на нижней плите: по два на каждой стороне. Клетки
     * лежат на корпусе, а внешний сосед каждой — уже вне машины, поэтому труба
     * снаружи дотягивается до прокси. Плита SOUTH: x=-3..3, z=-2..3.
     */
    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][]{
                {-2, 0, 3, Direction.SOUTH.ordinal()},
                {2, 0, 3, Direction.SOUTH.ordinal()},
                {-2, 0, -2, Direction.NORTH.ordinal()},
                {2, 0, -2, Direction.NORTH.ordinal()},
                {-3, 0, 2, Direction.WEST.ordinal()},
                {-3, 0, -1, Direction.WEST.ordinal()},
                {3, 0, 2, Direction.EAST.ordinal()},
                {3, 0, -1, Direction.EAST.ordinal()},
        };
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_CATALYTIC_CRACKER.get()) {
            return (lvl, pos, st, tile) -> {
                if (tile instanceof TileEntityMachineCatalyticCracker cracker) cracker.tick();
            };
        }
        return null;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand,
                                          @NotNull BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || !(held.getItem() instanceof IItemFluidIdentifier identifier)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityMachineCatalyticCracker cracker)) {
            return InteractionResult.PASS;
        }

        // Как в эталоне: тип входного бака определяет рецепт, выходы обновляются на серверном тике.
        FluidTypeHBM type = identifier.getType(level, core, held);
        cracker.tanks[0].setType(type);
        cracker.setChanged();
        player.displayClientMessage(
                Component.translatable("hbm.text.changed_type_to")
                        .withStyle(ChatFormatting.YELLOW)
                        .append(Component.literal(type.getLocalizedName()))
                        .append(Component.literal("!")), false);
        return InteractionResult.CONSUME;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();

        BlockPos core = findCore(level, pos);
        if (core == null) return sections;

        BlockEntity be = level.getBlockEntity(core);
        if (!(be instanceof TileEntityMachineCatalyticCracker cracker)) return sections;

        OverlaySection mainSection = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        mainSection.setIcon(getMachineItem());

        // Название
        String name = Component.translatable(this.getDescriptionId()).getString();
        mainSection.addLine(Component.literal(name).withStyle(style -> style.withColor(0xFFD700)));

        // Бак 0: Основной вход (Битум)
        addTankLine(mainSection, cracker.tanks[0], "§a-> §r", "overlay.cracker.input");

        // Бак 1: Пар (вход)
        addTankLine(mainSection, cracker.tanks[1], "§a-> §r", "overlay.cracker.steam");

        // Бак 2: Выход 1 (Нефть)
        addTankLine(mainSection, cracker.tanks[2], "§c<- §r", "overlay.cracker.output1");

        // Бак 3: Выход 2 (Петролей)
        addTankLine(mainSection, cracker.tanks[3], "§c<- §r", "overlay.cracker.output2");

        // Бак 4: Отработанный пар
        addTankLine(mainSection, cracker.tanks[4], "§c<- §r", "overlay.cracker.spent_steam");

        sections.add(mainSection);
        return sections;
    }

    // Вспомогательный метод, чтобы не дублировать код для каждого бака
    private void addTankLine(OverlaySection section, com.hbm.inventory.fluid.tank.FluidTankHBM tank, String arrow, String langKey) {
        if (tank.getTankType() != null && tank.getTankType() != com.hbm.inventory.fluid.Fluids.NONE.get()) {
            String amount = String.format(Locale.US, "%,d", tank.getFill()) + " / " +
                    String.format(Locale.US, "%,d", tank.getMaxFill()) + " mB";
            section.addLine(Component.literal(arrow)
                    .append(Component.translatable(langKey))
                    .append(Component.literal(": "))
                    .append(tank.getTankType().getLocalizedName())
                    .append(Component.literal(" (" + amount + ")")));
        }
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion();
    }
}