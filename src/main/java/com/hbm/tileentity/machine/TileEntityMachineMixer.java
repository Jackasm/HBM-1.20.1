package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.energy.IBatteryItem;
import com.hbm.items.ModItems;
import net.minecraft.ChatFormatting;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.api.fluid.IFluidCopiable;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.MixerRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import java.util.HashMap;
import java.util.List;

public class TileEntityMachineMixer extends TileEntityMachineBase implements IEnergyReceiver,
        IFluidStandardTransceiver, IFluidCopiable, IUpgradeInfoProvider, MenuProvider, com.hbm.interfaces.IControlReceiver {
    public static final long maxPower = 10_000;
    public long power;
    public int progress, processTime, recipeIndex, consumption = 50;
    public float rotation, prevRotation;
    public boolean wasOn;
    public final FluidTankHBM[] tanks = {
        new FluidTankHBM(Fluids.NONE.get(), 16_000), new FluidTankHBM(Fluids.NONE.get(), 16_000),
        new FluidTankHBM(Fluids.NONE.get(), 24_000)
    };
    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
    public final ItemStackHandler inventory = new ItemStackHandler(5) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            var recipe = getRecipe();
            return switch (slot) {
                case 0 -> stack.getItem() instanceof IBatteryItem || stack.is(ModItems.BATTERY_CREATIVE.get());
                case 1 -> recipe != null && recipe.solidInput != null && recipe.solidInput.matchesRecipe(stack, true);
                case 2 -> stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier;
                case 3, 4 -> stack.getItem() instanceof ItemMachineUpgrade;
                default -> false;
            };
        }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.of(() -> new RangedWrapper(inventory, 1, 2));
    public TileEntityMachineMixer(BlockPos pos, BlockState state) { super(ModTileEntity.MACHINE_MIXER.get(), pos, state); }
    public ItemStackHandler getItemHandler() { return inventory; }
    public MixerRecipes.MixerRecipe getRecipe() {
        var recipes = MixerRecipes.getOutput(tanks[2].getTankType());
        return recipes.length == 0 ? null : recipes[Math.floorMod(recipeIndex, recipes.length)];
    }
    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            prevRotation = rotation;
            if (wasOn) rotation += 20F;
            if (rotation >= 360) { rotation -= 360; prevRotation -= 360; }
            return;
        }
        // Старые установленные миксеры получили верхнюю заглушку без порта.
        BlockPos top = worldPosition.above(2);
        if (getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachineMixer block
                && level.getBlockState(top).is(block)
                && level.getBlockState(top).getValue(com.hbm.blocks.BlockDummyable.DUMMY_STATE) == 0
                && worldPosition.equals(block.findCore(level, top))) {
            block.makeExtra(level, top);
        }
        power = Library.chargeTEFromItems(inventory, 0, power, maxPower);
        ItemStack id = inventory.getStackInSlot(2);
        if (id.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier identifier) {
            var type = identifier.getType(level, worldPosition, id);
            if (type != null && type != tanks[2].getTankType()) {
                tanks[2].setType(type);
                progress = recipeIndex = 0;
            }
        }
        var recipes = MixerRecipes.getOutput(tanks[2].getTankType());
        recipeIndex = recipes.length == 0 ? 0 : Math.floorMod(recipeIndex, recipes.length);
        var recipe = getRecipe();
        tanks[0].setType(recipe == null || recipe.input1 == null ? Fluids.NONE.get() : recipe.input1.type);
        tanks[1].setType(recipe == null || recipe.input2 == null ? Fluids.NONE.get() : recipe.input2.type);
        for (var port : getPortConnections()) {
            trySubscribe(level, port.pos(), port.dir());
            for (var tank : getReceivingTanks()) if (tank.getTankType() != Fluids.NONE.get())
                trySubscribe(tank.getTankType(), level, port.pos(), port.dir());
            if (tanks[2].getFill() > 0) sendFluid(tanks[2], level, port.pos(), port.dir());
        }
        upgradeManager.checkSlots(this, inventory, 3, 4);
        int speed = upgradeManager.getLevel(UpgradeType.SPEED);
        int efficiency = upgradeManager.getLevel(UpgradeType.POWER);
        int over = upgradeManager.getLevel(UpgradeType.OVERDRIVE);
        consumption = 50 + speed * 150;
        consumption -= consumption * efficiency / 4;
        consumption *= over * 3 + 1;
        wasOn = recipe != null && power >= consumption
            && (recipe.input1 == null || tanks[0].getFill() >= recipe.input1.fill)
            && (recipe.input2 == null || tanks[1].getFill() >= recipe.input2.fill)
            && recipe.output <= tanks[2].getMaxFill() - tanks[2].getFill()
            && (recipe.solidInput == null || recipe.solidInput.matchesRecipe(inventory.getStackInSlot(1), false));
        if (wasOn) {
            processTime = Math.max(1, (recipe.processTime - recipe.processTime * speed / 4) / (over + 1));
            power -= consumption;
            if (++progress >= processTime) {
                if (recipe.input1 != null) tanks[0].setFill(tanks[0].getFill() - recipe.input1.fill);
                if (recipe.input2 != null) tanks[1].setFill(tanks[1].getFill() - recipe.input2.fill);
                if (recipe.solidInput != null) inventory.extractItem(1, recipe.solidInput.getStackSize(), false);
                tanks[2].setFill(tanks[2].getFill() + recipe.output);
                progress = 0;
            }
        } else progress = 0;
        networkPackNT(50);
        setChanged();
    }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void setPower(long value) { power = value; }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tanks[0], tanks[1]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tanks[2]}; }
    @Override public FluidTankHBM getTankToPaste() { return tanks[2]; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) {
        if (dir == null || type == Fluids.NONE.get()) return false;
        for (var tank : tanks) if (tank.getTankType() == type) return true;
        return false;
    }
    @Override public boolean hasPermission(Player player) { return isUsableByPlayer(player); }
    @Override public void receiveControl(CompoundTag data) {
        if (!data.getBoolean("toggle")) return;
        int n = MixerRecipes.getOutput(tanks[2].getTankType()).length;
        if (n > 1) { recipeIndex = (recipeIndex + 1) % n; progress = 0; setChanged(); }
    }
    @Override public HashMap<UpgradeType, Integer> getValidUpgrades() {
        var map = new HashMap<UpgradeType, Integer>();
        map.put(UpgradeType.SPEED, 3); map.put(UpgradeType.POWER, 3); map.put(UpgradeType.OVERDRIVE, 6);
        return map;
    }
    @Override public boolean canProvideInfo(UpgradeType type, int tier, boolean extended) { return getValidUpgrades().containsKey(type); }
    @Override public void provideInfo(UpgradeType type, int tier, List<Component> info, boolean extended) {
        info.add(IUpgradeInfoProvider.getStandardLabel(com.hbm.blocks.ModBlocks.MACHINE_MIXER.get()));
        if (type == UpgradeType.SPEED) {
            info.add(Component.translatable(KEY_DELAY, "-" + tier * 25 + "%").withStyle(ChatFormatting.GREEN));
            info.add(Component.translatable(KEY_CONSUMPTION, "+" + tier * 300 + "%").withStyle(ChatFormatting.RED));
        } else if (type == UpgradeType.POWER) {
            info.add(Component.translatable(KEY_CONSUMPTION, "-" + tier * 25 + "%").withStyle(ChatFormatting.GREEN));
        } else if (type == UpgradeType.OVERDRIVE) info.add(Component.literal("YES").withStyle(ChatFormatting.RED));
    }
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
        if (!isRemoved() && cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); itemCap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); itemCap = LazyOptional.of(() -> new RangedWrapper(inventory, 1, 2)); }
    @Override public @NotNull Component getDisplayName() { return Component.translatable("container.machineMixer"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new com.hbm.inventory.container.ContainerMixer(id, inv, this);
    }
    @Override public @NotNull AABB getRenderBoundingBox() { return new AABB(0, 0, 0, 1, 3, 1).move(worldPosition); }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power); tag.putInt("progress", progress); tag.putInt("processTime", processTime);
        tag.putInt("recipe", recipeIndex); tag.put("inventory", inventory.serializeNBT());
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(tag, "" + i);
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power"); progress = tag.getInt("progress"); processTime = tag.getInt("processTime");
        recipeIndex = tag.getInt("recipe");
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
        for (int i = 0; i < tanks.length; i++) tanks[i].readFromNBT(tag, "" + i);
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf); buf.writeLong(power); buf.writeInt(progress); buf.writeInt(processTime);
        buf.writeInt(recipeIndex); buf.writeBoolean(wasOn);
        for (var tank : tanks) tank.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf); power = buf.readLong(); progress = buf.readInt(); processTime = buf.readInt();
        recipeIndex = buf.readInt(); wasOn = buf.readBoolean();
        for (var tank : tanks) tank.deserialize(buf);
    }
}
