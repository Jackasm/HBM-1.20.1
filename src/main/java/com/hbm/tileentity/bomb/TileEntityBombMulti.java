package com.hbm.tileentity.bomb;

import com.hbm.inventory.container.ContainerBombMulti;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public final class TileEntityBombMulti extends BlockEntity implements MenuProvider {
    public enum Modifier {
        NONE(-1), POWDER(0), TNT(1), CLUSTER(2), FIRE(3), POISON(4), GAS(5);

        public final int icon;
        Modifier(int icon) { this.icon = icon; }

        public static Modifier of(ItemStack stack) {
            if (stack.is(Items.GUNPOWDER)) return POWDER;
            if (stack.is(Items.TNT)) return TNT;
            if (stack.is(ModItems.PELLET_CLUSTER.get())) return CLUSTER;
            if (stack.is(ModItems.POWDER_RED_PHOSPHORUS.get())) return FIRE;
            if (stack.is(ModItems.POWDER_POISON.get())) return POISON;
            if (stack.is(ModItems.PELLET_GAS.get())) return GAS;
            return NONE;
        }
    }

    public final ItemStackHandler inventory = new ItemStackHandler(6) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    public TileEntityBombMulti(BlockPos pos, BlockState state) {
        super(ModTileEntity.BOMB_MULTI.get(), pos, state);
    }

    public boolean ready() {
        return inventory.getStackInSlot(0).is(Items.TNT) && inventory.getStackInSlot(1).is(Items.TNT)
                && inventory.getStackInSlot(3).is(Items.TNT) && inventory.getStackInSlot(4).is(Items.TNT);
    }

    public int count(Modifier modifier) {
        return (Modifier.of(inventory.getStackInSlot(2)) == modifier ? 1 : 0)
                + (Modifier.of(inventory.getStackInSlot(5)) == modifier ? 1 : 0);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("inventory"));
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerBombMulti(id, inv, this);
    }
}
