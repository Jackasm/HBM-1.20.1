package com.hbm.blocks.machine.pile;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.generic.BlockCTBase;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.pile.TileEntityPileBaseMK2;
import com.hbm.tileentity.machine.pile.TileEntityPileCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Сформированная поленница: контроллер или связанный элемент. */
public class BlockPile extends BlockCTBase implements IToolable, ILookOverlay {
    public static final EnumProperty<PilePart> PART = EnumProperty.create("part", PilePart.class);

    public BlockPile() {
        super(Properties.of().mapColor(MapColor.METAL).strength(15F, 10F)
                .sound(SoundType.METAL).pushReaction(PushReaction.BLOCK));
        registerDefaultState(stateDefinition.any().setValue(PART, PilePart.DUMMY));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == PilePart.CORE
                ? new TileEntityPileCore(pos, state) : new TileEntityPileBaseMK2(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        boolean isCore = state.getValue(PART) == PilePart.CORE;
        BlockEntityType<?> expected = isCore ? ModTileEntity.PILE_MK2_CORE.get() : ModTileEntity.PILE_MK2_PART.get();
        if (type != expected) return null;
        if (isCore) {
            return (world, pos, current, tile) -> {
                if (tile instanceof TileEntityPileCore core)
                    TileEntityPileCore.serverTick(world, pos, current, core);
            };
        }
        return (world, pos, current, tile) -> {
            if (tile instanceof TileEntityPileBaseMK2 part && !(part instanceof TileEntityPileCore))
                TileEntityPileBaseMK2.serverTick(world, pos, current, part);
        };
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float hitX, float hitY, float hitZ, ToolType tool) {
        if (tool != ToolType.HAND_DRILL) return false;
        if (level.getBlockState(pos).getValue(PART) == PilePart.CORE) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("hbm.pile.error.core"), true);
            return false;
        }
        if (level.isClientSide) return true;
        TileEntityPileCore core = level.getBlockEntity(pos) instanceof TileEntityPileBaseMK2 part
                ? part.findCore() : null;
        if (core == null) {
            player.displayClientMessage(Component.translatable("hbm.pile.error.no_core"), true);
            return false;
        }
        boolean success = core.drillChannel(pos, side.getOpposite());
        if (!success) player.displayClientMessage(Component.translatable("hbm.pile.error.channel"), true);
        return success;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        PilePart part = level.getBlockState(pos).getValue(PART);
        OverlaySection section = new OverlaySection(OverlaySection.Type.TILE_ENTITY);
        if (part == PilePart.CORE && level.getBlockEntity(pos) instanceof TileEntityPileCore core) {
            section.addLine(Component.translatable("hbm.pile.heat",
                    Math.round(core.getHighestHeat()), TileEntityPileCore.MAX_HEAT));
        } else if (part == PilePart.FUEL_IN || part == PilePart.FUEL_OUT
                || part == PilePart.AIR_IN || part == PilePart.AIR_OUT || part == PilePart.CONTROL) {
            section.addLine(Component.translatable("hbm.pile.part." + part.getSerializedName()));
        }
        return section.isEmpty() ? List.of() : List.of(section);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof TileEntityPileBaseMK2 part)
            part.removedFromStructure();
        super.onRemove(state, level, pos, replacement, moving);
    }
}
