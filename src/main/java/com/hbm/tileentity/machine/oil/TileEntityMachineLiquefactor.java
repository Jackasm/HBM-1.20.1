package com.hbm.tileentity.machine.oil;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.energy.IBatteryItem;
import com.hbm.items.ModItems;
import net.minecraft.ChatFormatting;
import com.hbm.api.fluid.IFluidStandardSender;
import com.hbm.api.fluid.IFluidCopiable;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.LiquefactionRecipes;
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

public class TileEntityMachineLiquefactor extends TileEntityMachineBase implements IEnergyReceiver,
        IFluidStandardSender, IFluidCopiable, IUpgradeInfoProvider, MenuProvider {
    public static final long maxPower = 100_000;
    public static final int usageBase = 250, processTimeBase = 60;
    public long power;
    public int usage = usageBase, progress, processTime = processTimeBase;
    public static final int TANK_CAPACITY = 24_000;
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.NONE.get(), TANK_CAPACITY);
    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
    public final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return switch (slot) {
                case 0 -> LiquefactionRecipes.getOutput(stack) != null;
                case 1 -> stack.getItem() instanceof IBatteryItem || stack.is(ModItems.BATTERY_CREATIVE.get());
                case 2, 3 -> stack.getItem() instanceof ItemMachineUpgrade;
                default -> false;
            };
        }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.of(() -> new RangedWrapper(inventory, 0, 1));

    public TileEntityMachineLiquefactor(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_LIQUEFACTOR.get(), pos, state);
    }
    public ItemStackHandler getItemHandler() { return inventory; }
    public void tick() {
        if (level == null || level.isClientSide) return;
        for (var port : getPortConnections()) {
            trySubscribe(level, port.pos(), port.dir());
            if (tank.getFill() > 0) sendFluid(tank, level, port.pos(), port.dir());
        }
        power = Library.chargeTEFromItems(inventory, 1, power, maxPower);
        upgradeManager.checkSlots(this, inventory, 2, 3);
        int speed = upgradeManager.getLevel(UpgradeType.SPEED);
        int efficiency = upgradeManager.getLevel(UpgradeType.POWER);
        processTime = processTimeBase - processTimeBase / 4 * speed;
        usage = (usageBase + usageBase * speed) / (efficiency + 1);
        var out = LiquefactionRecipes.getOutput(inventory.getStackInSlot(0));
        if (canProcess(out)) {
            power -= usage;
            if (++progress >= processTime) {
                tank.setType(out.type());
                tank.setFill(tank.getFill() + out.fill());
                inventory.extractItem(0, 1, false);
                progress = 0;
            }
        } else progress = 0;
        networkPackNT(50);
        setChanged();
    }
    /** Проверки оригинала: энергия, совместимость жидкости и свободный объём. */
    private boolean canProcess(LiquefactionRecipes.Output out) {
        return power >= usage && out != null
                && (tank.getFill() == 0 || tank.getTankType() == out.type())
                && out.fill() <= tank.getMaxFill() - tank.getFill();
    }

    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void setPower(long value) { power = value; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tank}; }
    @Override public FluidTankHBM[] getAllTanks() { return getSendingTanks(); }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) { return dir != null && type == tank.getTankType(); }
    @Override public HashMap<UpgradeType, Integer> getValidUpgrades() {
        var map = new HashMap<UpgradeType, Integer>();
        map.put(UpgradeType.SPEED, 3);
        map.put(UpgradeType.POWER, 3);
        return map;
    }
    @Override public boolean canProvideInfo(UpgradeType type, int tier, boolean extended) { return getValidUpgrades().containsKey(type); }
    @Override public void provideInfo(UpgradeType type, int tier, List<Component> info, boolean extended) {
        info.add(IUpgradeInfoProvider.getStandardLabel(com.hbm.blocks.ModBlocks.MACHINE_LIQUEFACTOR.get()));
        if (type == UpgradeType.SPEED) {
            info.add(Component.translatable(KEY_DELAY, "-" + tier * 25 + "%").withStyle(ChatFormatting.GREEN));
            info.add(Component.translatable(KEY_CONSUMPTION, "+" + tier * 100 + "%").withStyle(ChatFormatting.RED));
        } else if (type == UpgradeType.POWER) {
            info.add(Component.translatable(KEY_CONSUMPTION, "-" + (100 - 100 / (tier + 1)) + "%").withStyle(ChatFormatting.GREEN));
        }
    }
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
        if (!isRemoved() && cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); itemCap.invalidate(); }
    @Override public void reviveCaps() {
        super.reviveCaps();
        itemCap = LazyOptional.of(() -> new RangedWrapper(inventory, 0, 1));
    }
    @Override public @NotNull Component getDisplayName() { return Component.translatable("container.machineLiquefactor"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new com.hbm.inventory.container.ContainerLiquefactor(id, inv, this);
    }
    @Override public @NotNull AABB getRenderBoundingBox() { return new AABB(-1, 0, -1, 2, 4, 2).move(worldPosition); }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putInt("progress", progress);
        tag.put("inventory", inventory.serializeNBT());
        tank.writeToNBT(tag, "tank");
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
        progress = tag.getInt("progress");
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
        tank.readFromNBT(tag, "tank");
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeInt(progress);
        buf.writeInt(usage);
        buf.writeInt(processTime);
        tank.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        progress = buf.readInt();
        usage = buf.readInt();
        processTime = buf.readInt();
        tank.deserialize(buf);
    }
}
