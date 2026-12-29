package com.hbm.blocks.generic;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.storage.TileEntityCrateBase;
import com.hbm.tileentity.storage.TileEntityMassStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class MassStorage extends BlockStorageCrate {
    public final int capacity;

    public MassStorage(int capacity) {
        super(createPropertiesMetal().noLootTable());
        this.capacity = capacity;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityMassStorage(pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModTileEntity.MASS_STORAGE.get(),
                (world, pos, block, storage) -> storage.tick());
    }

    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TileEntityMassStorage storage ? storage.count() * 15 / capacity : 0;
    }

    @Override protected void saveExtraContents(TileEntityCrateBase crate, CompoundTag tag) {
        ((TileEntityMassStorage) crate).writeStock(tag);
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && stack.hasTag() && level.getBlockEntity(pos) instanceof TileEntityMassStorage storage) {
            storage.readStock(stack.getTag());
            storage.setChanged();
        }
    }

    @Override public void appendHoverText(ItemStack stack, BlockGetter level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("hbm.mass_storage.capacity", capacity));
        if (stack.hasTag() && stack.getTag().contains("filter")) {
            ItemStack filter = ItemStack.of(stack.getTag().getCompound("filter"));
            lines.add(filter.getHoverName().copy().append(" × " + stack.getTag().getInt("stock")));
        }
    }
}
