package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityHeatBoiler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MachineHeatBoiler extends BlockDummyable implements ILookOverlay, ITooltipProvider {

    public MachineHeatBoiler(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return new TileEntityHeatBoiler(pos, state);
        } else if (isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setFluid();
        } else {
            return null;
        }
    }

    /**
     * Демонтаж: целый котёл отдаёт себя, разбитый {@code hasExploded} — запчасти
     * вместо машины. Результат выбирается по состоянию BE на момент сноса.
     */
    @Override
    public List<ItemStack> getMachineDrops(Level level, BlockPos corePos, BlockState coreState, @Nullable BlockEntity coreBe) {
        if (coreBe instanceof TileEntityHeatBoiler boiler && boiler.hasExploded) {
            return List.of(new ItemStack(ModItems.INGOT_STEEL.get(), 4),
                    new ItemStack(ModItems.PLATE_COPPER.get(), 8));
        }
        return List.of(new ItemStack(ModItems.MACHINE_HEAT_BOILER.get()));
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.HEAT_BOILER.get()) {
            return (level1, pos, state1, blockEntity) -> {
                if (blockEntity instanceof TileEntityHeatBoiler boiler) {
                    boiler.tick();
                }
            };
        }
        return null;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockPos core = findCore(level, pos);
        if (core == null) return InteractionResult.PASS;

        BlockEntity be = level.getBlockEntity(core);
        if (!(be instanceof TileEntityHeatBoiler boiler)) {
            return InteractionResult.PASS;
        }

        // Проверка на идентификатор жидкости
        ItemStack heldItem = player.getItemInHand(hand);
        if (!heldItem.isEmpty() && heldItem.getItem() instanceof IItemFluidIdentifier identifier) {
            FluidTypeHBM type = identifier.getType(level, core, heldItem);

            if (type.hasTrait(FT_Heatable.class) && type.getTrait(FT_Heatable.class).getEfficiency(FT_Heatable.HeatingType.BOILER) > 0) {
                boiler.tanks[0].setType(type);
                boiler.setChanged();
                player.sendSystemMessage(Component.translatable("hbm.text.changed_type_to")
                        .append(Component.translatable(type.getDescriptionId()))
                        .append(Component.literal("!"))
                        .withStyle(Style.EMPTY.withColor(0xFFFF55)));
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
                            @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (stack.getDamageValue() == 1) {
            BlockPos core = findCore(level, pos);
            if (core != null && level.getBlockEntity(core) instanceof TileEntityHeatBoiler boiler) {
                boiler.hasExploded = true;
            }
        }
    }


    @Override
    public int[] getDimensions() {
        return new int[] {3, 0, 1, 1, 1, 1}; // up, down, north, south, west, east
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    @Override
    public int[][] getAllPorts(Direction facing) {
        return new int[][] {
                {1, 0, 0, Direction.EAST.get3DDataValue()},
                {-1, 0, 0, Direction.WEST.get3DDataValue()},
                {0, 3, 0, Direction.UP.get3DDataValue()}
        };
    }

    public static Block.Properties createProperties() {
        return Block.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion()
                .sound(SoundType.METAL)
                .pushReaction(PushReaction.DESTROY)
                .requiresCorrectToolForDrops();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();

        BlockPos core = findCore(level, pos);
        if (core == null) return sections;

        BlockEntity be = level.getBlockEntity(core);
        if (!(be instanceof TileEntityHeatBoiler boiler)) return sections;

        if (boiler.hasExploded) return sections;

        // Основная секция с информацией о котле
        OverlaySection mainSection = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        mainSection.setIcon(getMachineItem());

        // Название котла
        String boilerName = Component.translatable(this.getDescriptionId()).getString();
        mainSection.addLine(Component.literal(boilerName).withStyle(style -> style.withColor(0xFFD700)));

        // Входная жидкость
        if (boiler.tanks[0].getTankType() != null && boiler.tanks[0].getTankType() != Fluids.NONE.get()) {
            String inputAmount = String.format(Locale.US, "%,d", boiler.tanks[0].getFill()) + " / " +
                    String.format(Locale.US, "%,d", boiler.tanks[0].getMaxFill()) + " mB";
            mainSection.addLine(Component.literal("§a-> §r")
                    .append(Component.translatable("overlay.boiler.input"))
                    .append(Component.literal(": "))
                    .append(boiler.tanks[0].getTankType().getLocalizedName())
                    .append(Component.literal(" (" + inputAmount + ")")));
        }

        // Выходная жидкость
        if (boiler.tanks[1].getTankType() != null && boiler.tanks[1].getTankType() != Fluids.NONE.get()) {
            String outputAmount = String.format(Locale.US, "%,d", boiler.tanks[1].getFill()) + " / " +
                    String.format(Locale.US, "%,d", boiler.tanks[1].getMaxFill()) + " mB";
            mainSection.addLine(Component.literal("§c<- §r")
                    .append(Component.translatable("overlay.boiler.output"))
                    .append(Component.literal(": "))
                    .append(boiler.tanks[1].getTankType().getLocalizedName())
                    .append(Component.literal(" (" + outputAmount + ")")));
        }

        sections.add(mainSection);

        return sections;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean shouldRender(Level level, BlockPos pos) {
        BlockPos core = findCore(level, pos);
        if (core == null) return false;
        return level.getBlockEntity(core) instanceof TileEntityHeatBoiler;
    }
}