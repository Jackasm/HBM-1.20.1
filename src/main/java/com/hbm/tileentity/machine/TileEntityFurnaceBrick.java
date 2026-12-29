package com.hbm.tileentity.machine;

import com.hbm.inventory.container.ContainerFurnaceBrick;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.util.HBMEnums.EnumAshType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;

public final class TileEntityFurnaceBrick extends AbstractFurnaceBlockEntity {
    private static final int ASH = 3;
    private static final int[] BOTTOM = {SLOT_RESULT, SLOT_FUEL, ASH};
    public static final int ASH_THRESHOLD = 2000;
    private final EnumMap<EnumAshType, Integer> ash = new EnumMap<>(EnumAshType.class);

    public TileEntityFurnaceBrick(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_FURNACE_BRICK.get(), pos, state, RecipeType.SMELTING);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
    }

    @Override public int getContainerSize() { return 4; }
    @Override public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? BOTTOM : super.getSlotsForFace(side);
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == SLOT_RESULT || slot == ASH;
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_INPUT || slot == SLOT_FUEL && getBurnDuration(stack) > 0;
    }

    private int cookTime() {
        ItemStack input = getItem(SLOT_INPUT);
        if (input.is(Items.CLAY_BALL) || input.is(ModItems.BALL_FIRECLAY.get()) || input.is(Items.NETHERRACK)) return 50;
        if (input.is(Items.COBBLESTONE) || input.is(ItemTags.SAND) || input.is(ItemTags.LOGS_THAT_BURN)) return 100;
        return 200;
    }

    public static EnumAshType getAshType(ItemStack fuel) {
        return fuel.is(Items.CHARCOAL) || fuel.is(ItemTags.LOGS_THAT_BURN)
                || fuel.is(ItemTags.PLANKS) || fuel.is(ItemTags.SAPLINGS) ? EnumAshType.WOOD
                : fuel.is(Items.COAL) || fuel.is(Items.COAL_BLOCK) ? EnumAshType.COAL
                : TileEntityFireboxBase.getAshFromFuel(fuel);
    }

    public void tick() {
        int before = dataAccess.get(DATA_LIT_TIME);
        ItemStack fuel = before <= 1 && !getItem(SLOT_INPUT).isEmpty() ? getItem(SLOT_FUEL).copy() : ItemStack.EMPTY;
        dataAccess.set(DATA_COOKING_TOTAL_TIME, cookTime());
        serverTick(level, worldPosition, getBlockState(), this);
        int remaining = dataAccess.get(DATA_LIT_TIME);
        if (!fuel.isEmpty() && remaining > Math.max(0, before - 1)) {
            ash.merge(getAshType(fuel), remaining, Integer::sum);
            setChanged();
        }
        // Keep credit for other ash types until the output is cleared.
        for (var entry : ash.entrySet()) {
            if (entry.getValue() < ASH_THRESHOLD) continue;
            ItemStack powder = ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), entry.getKey());
            ItemStack out = getItem(ASH);
            if (!out.isEmpty() && (!ItemStack.isSameItemSameTags(out, powder) || out.getCount() >= out.getMaxStackSize())) continue;
            setItem(ASH, powder.copyWithCount(out.getCount() + 1));
            entry.setValue(entry.getValue() - ASH_THRESHOLD);
            setChanged();
            break;
        }
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("FuelDuration", dataAccess.get(DATA_LIT_DURATION));
        ash.forEach((type, ticks) -> tag.putInt("Ash" + type.name(), ticks));
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        dataAccess.set(DATA_LIT_DURATION, tag.getInt("FuelDuration"));
        ash.clear();
        for (var type : EnumAshType.values()) {
            int ticks = tag.getInt("Ash" + type.name());
            if (ticks > 0) ash.put(type, ticks);
        }
    }

    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) {
        return new ContainerFurnaceBrick(id, inv, this, dataAccess);
    }
}
