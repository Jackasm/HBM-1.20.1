package com.hbm.tileentity.machine.pile;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.CTBlockEntity;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/** Связь элемента поленницы с контроллером, без принудительной загрузки чанков. */
public class TileEntityPileBaseMK2 extends CTBlockEntity {
    private BlockPos corePos;
    private UUID assemblyId;

    public TileEntityPileBaseMK2(BlockPos pos, BlockState state) {
        this(ModTileEntity.PILE_MK2_PART.get(), pos, state);
    }

    protected TileEntityPileBaseMK2(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void bind(BlockPos core, UUID id) {
        corePos = core.immutable();
        assemblyId = id;
        setChanged();
    }

    public boolean belongsTo(BlockPos core, UUID id) {
        return id != null && id.equals(assemblyId) && core.equals(corePos);
    }

    public TileEntityPileCore findCore() {
        if (level == null || corePos == null || assemblyId == null || !level.hasChunkAt(corePos))
            return null;
        if (level.getBlockEntity(corePos) instanceof TileEntityPileCore core
                && core.belongsTo(corePos, assemblyId))
            return core;
        return null;
    }

    public void removedFromStructure() {
        TileEntityPileCore core = findCore();
        if (core != null) core.disassemble(worldPosition);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityPileBaseMK2 part) {
        if (Math.floorMod(level.getGameTime() + pos.asLong(), 40) != 0) return;
        // Если контроллер выгружен, ждём его загрузки. Не разрушаем исправную структуру.
        if (part.corePos != null && !level.hasChunkAt(part.corePos)) return;
        if (part.findCore() == null)
            level.setBlock(pos, ModBlocks.PILE_BRICK.get().defaultBlockState(), Block.UPDATE_ALL);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (corePos != null && assemblyId != null) {
            tag.putLong("CorePos", corePos.asLong());
            tag.putUUID("AssemblyId", assemblyId);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        corePos = null;
        assemblyId = null;
        if (tag.contains("CorePos", Tag.TAG_LONG) && tag.hasUUID("AssemblyId")) {
            corePos = BlockPos.of(tag.getLong("CorePos"));
            assemblyId = tag.getUUID("AssemblyId");
        }
    }
}
