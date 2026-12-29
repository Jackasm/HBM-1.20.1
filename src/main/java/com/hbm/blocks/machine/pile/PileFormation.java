package com.hbm.blocks.machine.pile;

import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.machine.pile.TileEntityPileBaseMK2;
import com.hbm.tileentity.machine.pile.TileEntityPileCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Серверная сборка: сначала проверка полного объёма, затем замена и связывание. */
public final class PileFormation {
    private PileFormation() {}

    public static boolean form(Level level, BlockPos origin, Direction inward) {
        if (level.isClientSide) return false;
        PileBounds bounds = PileGeometry.detect(level, origin, inward, ModBlocks.PILE_BRICK.get()).orElse(null);
        if (bounds == null) return false;
        List<PileLayout.Cell> cells = PileLayout.initial(bounds);
        UUID id = UUID.randomUUID();
        BlockState formed = ModBlocks.PILE.get().defaultBlockState();
        BlockState brick = ModBlocks.PILE_BRICK.get().defaultBlockState();
        List<BlockPos> changed = new ArrayList<>(cells.size());
        boolean complete = false;
        try {
            // Контроллер должен существовать до привязки периферии.
            if (!replace(level, origin, brick, formed.setValue(BlockPile.PART, PilePart.CORE), changed))
                return false;
            if (!(level.getBlockEntity(origin) instanceof TileEntityPileCore core)) return false;
            core.initialize(bounds, id);
            for (PileLayout.Cell cell : cells) {
                if (cell.part() == PilePart.CORE) continue;
                if (!replace(level, cell.pos(), brick, formed.setValue(BlockPile.PART, cell.part()), changed))
                    return false;
                if (!(level.getBlockEntity(cell.pos()) instanceof TileEntityPileBaseMK2 part)) return false;
                part.bind(origin, id);
            }
            complete = true;
            return true;
        } finally {
            if (!complete) {
                // Откат только реально заменённых блоков, без выпадения предметов.
                for (int i = changed.size() - 1; i >= 0; i--) {
                    BlockPos pos = changed.get(i);
                    if (level.hasChunkAt(pos) && level.getBlockState(pos).is(ModBlocks.PILE.get()))
                        level.setBlock(pos, brick, Block.UPDATE_ALL);
                }
            }
        }
    }

    private static boolean replace(Level level, BlockPos pos, BlockState brick, BlockState formed,
                                   List<BlockPos> changed) {
        if (!level.hasChunkAt(pos) || !level.getBlockState(pos).is(brick.getBlock())) return false;
        if (!level.setBlock(pos, formed, Block.UPDATE_ALL)) return false;
        changed.add(pos);
        return true;
    }
}
