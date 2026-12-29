package com.hbm.tileentity.machine.oil;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.*;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import com.hbm.util.HBMEnums.ConnectionPriority;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class TileEntityMachineGasFlare extends TileEntityMachineBase implements IEnergyProvider, IFluidStandardReceiver, com.hbm.tileentity.IUpgradeInfoProvider, com.hbm.interfaces.IControlReceiver, com.hbm.api.fluid.IFluidCopiable, net.minecraft.world.MenuProvider, com.hbm.api.redstoneoverradio.IRORInteractive, com.hbm.api.redstoneoverradio.IRORValueProvider {
    public static final long maxPower = 100_000;
    public long power;
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.GAS.get(), 64_000);
    public boolean isOn, doesBurn;
    public int fluidUsed, output;
    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
    private final ItemStackHandler inventory = new ItemStackHandler(6) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return switch (slot) {
                case 0 -> stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
                case 1 -> com.hbm.inventory.FluidContainerRegistry.getFluidContent(stack, tank.getTankType()) > 0;
                case 3 -> stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier;
                case 4, 5 -> stack.getItem() instanceof com.hbm.items.machine.ItemMachineUpgrade;
                default -> false;
            };
        }
    };

    private final net.minecraftforge.common.util.LazyOptional<net.minecraftforge.items.IItemHandler> inventoryCap =
            net.minecraftforge.common.util.LazyOptional.of(() -> inventory);

    @Override public <T> net.minecraftforge.common.util.@NotNull LazyOptional<T> getCapability(@NotNull net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        if (cap == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCap.invalidate();
    }

    @Override public String[] getFunctionInfo() {
        return new String[]{"VAL:flowstate", "VAL:ignitionstate", "VAL:output", "VAL:power", "VAL:fluid", "FUN:setflowstate!state", "FUN:setignitionstate!state"};
    }

    @Override public String provideRORValue(String name) {
        return switch (name) {
            case "VAL:flowstate" -> isOn ? "1" : "0";
            case "VAL:ignitionstate" -> doesBurn ? "1" : "0";
            case "VAL:output" -> Integer.toString(output);
            case "VAL:power" -> Long.toString(power);
            case "VAL:fluid" -> Integer.toString(tank.getFill());
            default -> null;
        };
    }

    @Override public String runRORFunction(String name, String[] params) {
        if (params.length != 1) return null;
        if (!name.equals("FUN:setflowstate") && !name.equals("FUN:setignitionstate")) return null;
        boolean state = com.hbm.api.redstoneoverradio.IRORInteractive.parseInt(params[0], 0, 1) == 1;
        if (name.equals("FUN:setflowstate")) isOn = state;
        else doesBurn = state;
        setChanged();
        return null;
    }

    public TileEntityMachineGasFlare(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_FLARE.get(), pos, state);
    }

    @Override public net.minecraft.network.chat.@NotNull Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("container.gasFlare");
    }

    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.@NotNull Inventory inv, net.minecraft.world.entity.player.@NotNull Player player) {
        return new com.hbm.inventory.container.ContainerMachineGasFlare(id, inv, this);
    }

    public ItemStackHandler getItemHandler() { return inventory; }
    @Override public int getFloorCount() { return 4; }
    @Override public BlockPos getFloorPosFromIndex(int index) { return standardFloor3x3(index); }

    @Override public @NotNull AABB getRenderBoundingBox() {
        return new AABB(-3, -1, -3, 4, 13, 4).move(worldPosition);
    }

    public long getPowerScaled(long scale) { return power * scale / maxPower; }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) { tickClient(); return; }
        for (Library.PosDir port : getPortConnections()) {
            tryProvide(level, port.pos(), port.dir());
            trySubscribe(tank.getTankType(), level, port.pos(), port.dir());
        }
        checkTilt(TiltType.CONFIG, false);
        fluidUsed = 0;
        output = 0;
        ItemStack[] slots = new ItemStack[6];
        for (int i = 0; i < slots.length; i++) slots[i] = inventory.getStackInSlot(i);
        tank.setType(3, 3, slots, inventory);
        tank.loadTank(1, 2, slots, inventory);
        if (isOn && tank.getFill() > 0 && !tilted) {
            upgradeManager.checkSlots(this, inventory, 4, 5);
            int speed = upgradeManager.getLevel(UpgradeType.SPEED);
            int yield = upgradeManager.getLevel(UpgradeType.EFFECT);
            FluidTypeHBM type = tank.getTankType();
            boolean gas = type.hasTrait(FT_Gaseous.class) || type.hasTrait(FT_Gaseous_ART.class);
            if (!doesBurn || !type.hasTrait(FT_Flammable.class)) {
                if (gas) {
                    fluidUsed = Math.min(50 * (1 + speed), tank.getFill());
                    tank.setFill(tank.getFill() - fluidUsed);
                    type.onFluidRelease(this, tank, fluidUsed);
                    if (level.getGameTime() % 5 == 0) FT_Polluting.pollute(level, worldPosition, type, FluidTrait.FluidReleaseType.SPILL, fluidUsed * 5);
                    if (level.getGameTime() % 7 == 0) level.playSound(null, worldPosition.above(11), net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.BLOCKS, getVolume(1.5F), 0.5F);
                }
            } else {
                fluidUsed = Math.min(10 * (1 + speed), tank.getFill());
                tank.setFill(tank.getFill() - fluidUsed);
                if (level.getGameTime() % 5 == 0) FT_Polluting.pollute(level, worldPosition, type, FluidTrait.FluidReleaseType.BURN, fluidUsed * 5);
                if (level.getGameTime() % 3 == 0) level.playSound(null, worldPosition.above(11), com.hbm.sound.ModSounds.FLAMETHROWER_SHOOT.get(), net.minecraft.sounds.SoundSource.BLOCKS, getVolume(1.5F), 0.75F);
                long produced = type.getTrait(FT_Flammable.class).getHeatEnergy() * fluidUsed / 1000;
                produced /= gas ? 5 : 10;
                produced += produced * yield / 3;
                output = (int) produced;
                power = Math.min(maxPower, power + produced);
                int x = worldPosition.getX(), y = worldPosition.getY(), z = worldPosition.getZ();
                com.hbm.particle.helper.GasFlameCreator.spawnEffect(level, x + 0.5, y + 11.75, z + 0.5, level.random.nextGaussian() * 0.15, 0.2, level.random.nextGaussian() * 0.15, 6.5F);
                for (var entity : level.getEntities(null, new AABB(x - 1, y + 12, z - 2, x + 2, y + 17, z + 2))) {
                    entity.setSecondsOnFire(5);
                    entity.hurt(level.damageSources().onFire(), 5F);
                }
            }
        }
        power = Library.chargeItemsFromTE(inventory, 0, power, maxPower);
        networkPackNT(50);
        setChanged();
    }

    private void tickClient() {
        if (!isOn || tilted || tank.getFill() <= 0) return;
        FluidTypeHBM type = tank.getTankType();
        int x = worldPosition.getX(), y = worldPosition.getY(), z = worldPosition.getZ();
        CompoundTag data = new CompoundTag();
        if (!doesBurn || !type.hasTrait(FT_Flammable.class)) {
            if (!type.hasTrait(FT_Gaseous.class) && !type.hasTrait(FT_Gaseous_ART.class)) return;
            data.putString("type", "tower");
            data.putFloat("lift", 1F);
            data.putFloat("base", 0.25F);
            data.putFloat("max", 3F);
            data.putInt("life", 150 + Objects.requireNonNull(level).random.nextInt(20));
            data.putInt("color", type.getColor());
            data.putDouble("posX", x + 0.5);
            data.putDouble("posY", y + 11);
            data.putDouble("posZ", z + 0.5);
        } else {
            var player = com.hbm.main.MainRegistry.proxy.me();
            if (player == null || player.distanceToSqr(x, y + 10, z) > 1024) return;
            data.putString("type", "vanillaExt");
            data.putString("mode", "smoke");
            data.putBoolean("noclip", true);
            data.putInt("overrideAge", 50);
            boolean even = Objects.requireNonNull(level).getGameTime() % 2 == 0;
            data.putDouble("posX", x + (even ? 1.5 : 1.125));
            data.putDouble("posY", y + (even ? 10.75 : 11.75));
            data.putDouble("posZ", z + (even ? 1.5 : -0.5));
        }
        com.hbm.main.MainRegistry.proxy.effectNT(data);
    }

    @Override public boolean hasPermission(net.minecraft.world.entity.player.Player player) {
        return player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 256;
    }

    @Override public void receiveControl(CompoundTag data) {
        if (data.contains("valve")) isOn = !isOn;
        if (data.contains("dial")) doesBurn = !doesBurn;
        setChanged();
    }

    @Override public FluidTankHBM getTankToPaste() { return tank; }

    @Override public CompoundTag getSettings(net.minecraft.world.level.Level world, BlockPos pos) {
        CompoundTag tag = com.hbm.api.fluid.IFluidCopiable.super.getSettings(world, pos);
        tag.putBoolean("isOn", isOn);
        tag.putBoolean("doesBurn", doesBurn);
        return tag;
    }

    @Override public void pasteSettings(CompoundTag tag, int index, net.minecraft.world.level.Level world, net.minecraft.world.entity.player.Player player, BlockPos pos) {
        com.hbm.api.fluid.IFluidCopiable.super.pasteSettings(tag, index, world, player, pos);
        if (tag.contains("isOn")) isOn = tag.getBoolean("isOn");
        if (tag.contains("doesBurn")) doesBurn = tag.getBoolean("doesBurn");
        setChanged();
    }

    @Override public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) {
        return type == UpgradeType.SPEED || type == UpgradeType.EFFECT;
    }

    @Override public java.util.HashMap<UpgradeType, Integer> getValidUpgrades() {
        java.util.HashMap<UpgradeType, Integer> upgrades = new java.util.HashMap<>();
        upgrades.put(UpgradeType.SPEED, 3);
        upgrades.put(UpgradeType.EFFECT, 3);
        return upgrades;
    }

    @Override public void provideInfo(UpgradeType type, int level, java.util.List<net.minecraft.network.chat.Component> info, boolean extendedInfo) {
        info.add(com.hbm.tileentity.IUpgradeInfoProvider.getStandardLabel(com.hbm.blocks.ModBlocks.MACHINE_FLARE.get()));
        if (type == UpgradeType.SPEED) info.add(net.minecraft.network.chat.Component.translatable(KEY_CONSUMPTION, "+" + level * 100 + "%").withStyle(net.minecraft.ChatFormatting.GREEN));
        if (type == UpgradeType.EFFECT) info.add(net.minecraft.network.chat.Component.translatable(KEY_EFFICIENCY, "+" + (100 * level / 3) + "%").withStyle(net.minecraft.ChatFormatting.GREEN));
    }

    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void setPower(long value) { power = value; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tank}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{tank}; }
    @Override public ConnectionPriority getFluidPriority() { return ConnectionPriority.LOW; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) { return dir != null && type == tank.getTankType(); }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("powerTime", power);
        tag.putBoolean("isOn", isOn);
        tag.putBoolean("doesBurn", doesBurn);
        tank.writeToNBT(tag, "gas");
        tag.put("inventory", inventory.serializeNBT());
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("powerTime");
        isOn = tag.getBoolean("isOn");
        doesBurn = tag.getBoolean("doesBurn");
        tank.readFromNBT(tag, "gas");
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeBoolean(isOn);
        buf.writeBoolean(doesBurn);
        buf.writeInt(fluidUsed);
        buf.writeInt(output);
        tank.serialize(buf);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        isOn = buf.readBoolean();
        doesBurn = buf.readBoolean();
        fluidUsed = buf.readInt();
        output = buf.readInt();
        tank.deserialize(buf);
    }
}
