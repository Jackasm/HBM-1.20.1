package com.hbm.tileentity.machine;

import com.hbm.inventory.container.ContainerMissileAssembly;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class TileEntityMissileAssembly extends BlockEntity implements MenuProvider {
    public final SimpleContainer inventory = new SimpleContainer(6) {
        @Override public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(TileEntityMissileAssembly.this, player);
        }
    };

    public TileEntityMissileAssembly(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_MISSILE_ASSEMBLY.get(), pos, state);
        inventory.addListener(container -> {
            if (level != null && !level.isClientSide) {
                setChanged();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
            }
        });
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public ContainerMissileAssembly createMenu(int id, Inventory inv, Player player) {
        return new ContainerMissileAssembly(id, inv, inventory);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        var stacks = NonNullList.withSize(6, ItemStack.EMPTY);
        for (int i = 0; i < stacks.size(); i++) stacks.set(i, inventory.getItem(i));
        ContainerHelper.saveAllItems(tag, stacks);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        var stacks = NonNullList.withSize(6, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, stacks);
        for (int i = 0; i < stacks.size(); i++) inventory.setItem(i, stacks.get(i));
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(8, 2, 8); }
}
