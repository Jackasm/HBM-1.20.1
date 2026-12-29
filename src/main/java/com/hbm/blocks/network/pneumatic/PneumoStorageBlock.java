package com.hbm.blocks.network.pneumatic;

import com.hbm.config.ServerConfig;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageClutter;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageMono;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PneumoStorageBlock extends BaseEntityBlock {
    private final boolean mono;

    public PneumoStorageBlock(Properties properties, boolean mono) {
        super(properties);
        this.mono = mono;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return mono ? new TileEntityPneumoStorageMono(ModTileEntity.PNEUMATIC_STORAGE_MONO.get(), pos, state)
                : new TileEntityPneumoStorageClutter(ModTileEntity.PNEUMATIC_STORAGE_CLUTTER.get(), pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return mono ? createTickerHelper(type, ModTileEntity.PNEUMATIC_STORAGE_MONO.get(), (w,p,s,t) -> t.tick())
                : createTickerHelper(type, ModTileEntity.PNEUMATIC_STORAGE_CLUTTER.get(), (w,p,s,t) -> t.tick());
    }

    @Override public @NotNull RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override public net.minecraft.world.InteractionResult use(BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (player.isShiftKeyDown()) return net.minecraft.world.InteractionResult.PASS;
        if (level.getBlockEntity(pos) instanceof com.hbm.tileentity.network.pneumatic.TileEntityPneumaticStorageBase storage) {
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, storage, pos);
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        return net.minecraft.world.InteractionResult.PASS;
    }

    @Override public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = super.getDrops(state, builder);
        if (!mono && !ServerConfig.CRATE_KEEP_CONTENTS) return drops;
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        CompoundTag contents;
        if (be instanceof TileEntityPneumoStorageMono storage) contents = storage.saveContents();
        else if (be instanceof TileEntityPneumoStorageClutter storage) contents = storage.saveContents();
        else return drops;
        // Сохраняем только физическое содержимое, не воздух, владельца или состояние сети.
        for (ItemStack drop : drops) {
            if (drop.is(asItem())) {
                if (!contents.isEmpty()) drop.addTagElement("PneumaticContents", contents);
                break;
            }
        }
        return drops;
    }

    @Override public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
                                      @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) return;
        CompoundTag contents = stack.getTagElement("PneumaticContents");
        if (contents == null) return;
        if (level.getBlockEntity(pos) instanceof TileEntityPneumoStorageMono storage) storage.loadContents(contents);
        else if (level.getBlockEntity(pos) instanceof TileEntityPneumoStorageClutter storage) storage.loadContents(contents);
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !state.is(next.getBlock()) && !mono && !ServerConfig.CRATE_KEEP_CONTENTS
                && level.getBlockEntity(pos) instanceof TileEntityPneumoStorageClutter storage) {
            Containers.dropContents(level, pos, storage);
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
