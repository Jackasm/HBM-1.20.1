package com.hbm.tileentity.machine.oil;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.inventory.recipes.PyroOvenRecipes;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.inventory.container.ContainerPyroOven;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.pollution.PollutionType;
import com.hbm.util.Library;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.SoundHelper;
import com.hbm.sound.ModSounds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import com.hbm.blocks.BlockDummyable;
import com.hbm.main.MainRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.List;

/** Original Pyro Oven storage, power and upgrade infrastructure; recipes follow last. */
public class TileEntityMachinePyroOven extends TileEntityMachinePolluting
        implements IEnergyReceiver, IFluidStandardReceiver, IUpgradeInfoProvider, MenuProvider {
    public static final long MAX_POWER = 10_000_000L;
    public static final int BASE_CONSUMPTION = 10_000;
    public static final int TANK_CAPACITY = 24_000;

    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
    private final ItemStackHandler inventory = new ItemStackHandler(6) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot == 2) return false;
            if (slot == 4 || slot == 5) return stack.getItem() instanceof ItemMachineUpgrade;
            return true;
        }
    };
    private final LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);
    public final FluidTankHBM[] tanks = {
            new FluidTankHBM(Fluids.NONE.get(), TANK_CAPACITY),
            new FluidTankHBM(Fluids.NONE.get(), TANK_CAPACITY)
    };
    private final LazyOptional<IFluidHandler> inputFluidCap = LazyOptional.of(() -> tanks[0]);
    private final LazyOptional<IFluidHandler> outputFluidCap = LazyOptional.of(() -> tanks[1]);

    public long power;
    public boolean isVenting;
    public boolean isProgressing;
    public float progress;
    private String activeRecipeId = "";
    public int anim;
    public int prevAnim;
    private AudioWrapper operatingAudio;

    public TileEntityMachinePyroOven(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_PYRO_OVEN.get(), pos, state, 50);
    }

    public IItemHandler getItemHandler() { return inventory; }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            prevAnim = anim;
            if (isProgressing) anim++;
            updateOperatingAudio();
            spawnOperatingParticles();
            spawnVentingParticles();
            return;
        }
        // Original HBM smoke outlet: one block opposite the clockwise rotation, two blocks above the core.
        // Export before pollution is produced so the buffer vents only when the outlet cannot keep up.
        Direction facing = getBlockState().getValue(BlockDummyable.FACING);
        Direction right = facing.getClockWise();
        sendSmoke(worldPosition.relative(right.getOpposite()).above(2), Direction.UP);
        upgradeManager.checkSlots(this, inventory, 4, 5);
        // The core is enclosed by the multiblock. Subscribe from its external
        // proxy power ports rather than only from the six core-adjacent cells.
        if (getBlockState().getBlock() instanceof com.hbm.blocks.machine.MachinePyroOven oven) {
            for (Library.PosDir connection : oven.getPortConnections(worldPosition, facing)) {
                trySubscribe(level, connection);
            }
        }
        for (Direction dir : Direction.values()) trySubscribe(level, worldPosition.relative(dir), dir);
        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);
        ItemStack[] items = new ItemStack[inventory.getSlots()];
        for (int i = 0; i < items.length; i++) items[i] = inventory.getStackInSlot(i);
        tanks[0].setType(3, 3, items, inventory);
        if (tanks[0].getTankType() != Fluids.NONE.get() && level.getGameTime() % 20 == 0)
            subscribeToAllAround(tanks[0].getTankType(), this);
        PyroOvenRecipes.Recipe recipe = PyroOvenRecipes.find(
                inventory.getStackInSlot(1), tanks[0].getTankType(), tanks[0].getFill());
        String nextRecipeId = recipe == null ? "" : recipe.id();
        if (!activeRecipeId.equals(nextRecipeId)) {
            progress = 0F;
            activeRecipeId = nextRecipeId;
        }
        int speed = upgradeManager.getLevel(UpgradeType.SPEED);
        int overdrive = upgradeManager.getLevel(UpgradeType.OVERDRIVE);
        int consumption = getOperatingConsumption();
        boolean canRun = recipe != null && power >= consumption;
        if (canRun) {
            canRun = (recipe.inputFluid() == null || (tanks[0].getTankType() == recipe.inputFluid()
                    && tanks[0].getFill() >= recipe.inputAmount()))
                    && inventory.getStackInSlot(1).getCount() >= recipe.inputCount()
                    && (recipe.outputItem().isEmpty() || canOutputItem(recipe.outputItem()))
                    && (recipe.outputFluid() == null
                    || (tanks[1].getFill() + recipe.outputAmount() <= tanks[1].getMaxFill()
                    && (tanks[1].getFill() == 0 || tanks[1].getTankType() == recipe.outputFluid())));
        }
        isProgressing = canRun;
        isVenting = false;
        if (isProgressing) {
            int duration = Math.max((recipe.duration() - speed * (recipe.duration() / 4))
                    / (overdrive * 2 + 1), 1);
            progress += 1F / duration;
            power -= consumption;
            // The original oven emits soot every active tick; overflowing the smoke buffer vents.
            int sootProduced = (int) Math.ceil(PollutionHandler.SOOT_PER_SECOND * 100F);
            isVenting = smoke.getFill() + sootProduced > smoke.getMaxFill();
            pollute(PollutionType.SOOT, PollutionHandler.SOOT_PER_SECOND);
            if (progress >= 1F) {
                progress = 0F;
                if (!recipe.outputItem().isEmpty()) {
                    ItemStack existing = inventory.getStackInSlot(2);
                    if (existing.isEmpty()) inventory.setStackInSlot(2, recipe.outputItem().copy());
                    else {
                        ItemStack updated = existing.copy();
                        updated.grow(recipe.outputItem().getCount());
                        inventory.setStackInSlot(2, updated);
                    }
                }
                inventory.extractItem(1, recipe.inputCount(), false);
                if (recipe.inputFluid() != null)
                    tanks[0].setFill(tanks[0].getFill() - recipe.inputAmount());
                if (recipe.outputFluid() != null) {
                    if (tanks[1].getFill() == 0) tanks[1].setType(recipe.outputFluid());
                    tanks[1].setFill(tanks[1].getFill() + recipe.outputAmount());
                }
                setChanged();
            }
        } else {
            progress = 0F;
        }
        networkPackNT(50);
    }

    private boolean canOutputItem(ItemStack output) {
        ItemStack existing = inventory.getStackInSlot(2);
        int limit = Math.min(output.getMaxStackSize(), inventory.getSlotLimit(2));
        if (output.isEmpty() || output.getCount() > limit) return false;
        return existing.isEmpty() || (ItemStack.isSameItemSameTags(existing, output)
                && existing.getCount() + output.getCount() <= Math.min(existing.getMaxStackSize(), limit));
    }

    /** Four original steam outlets at the top of the oven; coordinates rotate with the core. */
    @OnlyIn(Dist.CLIENT)
    private void spawnOperatingParticles() {
        if (!isProgressing || level == null) return;
        Direction dir = getBlockState().getValue(BlockDummyable.FACING);
        Direction rot = dir.getClockWise();
        double x = worldPosition.getX() + 0.5D - rot.getStepX();
        double y = worldPosition.getY() + 3D;
        double z = worldPosition.getZ() + 0.5D - rot.getStepZ();
        for (double distance : new double[]{-2.375D, -0.875D, 0.875D, 2.375D}) {
            if (level.random.nextInt(20) == 0) {
                level.addParticle(ParticleTypes.CLOUD,
                        x + dir.getStepX() * distance, y,
                        z + dir.getStepZ() * distance,
                        0D, 0.05D, 0D);
            }
        }
    }

    /** Original cooling-tower smoke effect, emitted every second client tick. */
    @OnlyIn(Dist.CLIENT)
    private void spawnVentingParticles() {
        if (!isVenting || level == null || (level.getGameTime() & 1L) != 0L) return;
        Direction dir = getBlockState().getValue(BlockDummyable.FACING);
        Direction rot = dir.getClockWise();
        double x = worldPosition.getX() + 0.5D - rot.getStepX();
        double y = worldPosition.getY() + 3D;
        double z = worldPosition.getZ() + 0.5D - rot.getStepZ();
        CompoundTag fx = new CompoundTag();
        fx.putString("type", "tower");
        fx.putFloat("lift", 10F);
        fx.putFloat("base", 0.25F);
        fx.putFloat("max", 2.5F);
        fx.putInt("life", 100 + level.random.nextInt(20));
        fx.putInt("color", 0x202020);
        fx.putDouble("posX", x);
        fx.putDouble("posY", y);
        fx.putDouble("posZ", z);
        MainRegistry.proxy.effectNT(fx);
    }

    @OnlyIn(Dist.CLIENT)
    private void updateOperatingAudio() {
        if (!isProgressing) {
            stopOperatingAudio();
            return;
        }
        if (operatingAudio == null || !operatingAudio.isPlaying()) {
            operatingAudio = SoundHelper.createLoopedSound(ModSounds.PYRO_OPERATE.get(),
                    worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    1F, 15F, 1F, 20);
            operatingAudio.startSound();
        }
        operatingAudio.keepAlive();
        operatingAudio.updateVolume(1F);
    }

    @OnlyIn(Dist.CLIENT)
    private void stopOperatingAudio() {
        if (operatingAudio != null) {
            operatingAudio.stopSound();
            operatingAudio = null;
        }
    }

    @Override
    public void onChunkUnloaded() {
        if (level != null && level.isClientSide) stopOperatingAudio();
        super.onChunkUnloaded();
    }

    /** The effective speed includes two speed levels per overdrive level, as in 1.7.10. */
    public int getOperatingConsumption() {
        int speed = upgradeManager.getLevel(UpgradeType.SPEED);
        int powerSaving = upgradeManager.getLevel(UpgradeType.POWER);
        int overdrive = upgradeManager.getLevel(UpgradeType.OVERDRIVE);
        return getConsumption(speed + overdrive * 2, powerSaving);
    }

    @Override
    public AABB getRenderBoundingBox() {
        BlockPos p = getBlockPos();
        return new AABB(p.getX() - 3, p.getY(), p.getZ() - 3,
                p.getX() + 4, p.getY() + 3.5, p.getZ() + 4);
    }

    public static int getConsumption(int speed, int powerSaving) {
        return (int) (BASE_CONSUMPTION * Math.pow(speed + 1, 2)) / (powerSaving + 1);
    }

    @Override public @NotNull Component getDisplayName() {
        return Component.translatable("container.machinePyroOven");
    }

    @Override public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new ContainerPyroOven(id, inv, this);
    }

    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tanks[0]}; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return type == tanks[0].getTankType();
    }
    @Override public long getPower() { return power; }
    @Override public void setPower(long value) { power = Math.max(0, Math.min(value, MAX_POWER)); }
    @Override public long getMaxPower() { return MAX_POWER; }

    @Override public HashMap<UpgradeType, Integer> getValidUpgrades() {
        HashMap<UpgradeType, Integer> result = new HashMap<>();
        result.put(UpgradeType.SPEED, 3);
        result.put(UpgradeType.POWER, 3);
        result.put(UpgradeType.OVERDRIVE, 3);
        return result;
    }
    @Override public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) {
        return type == UpgradeType.SPEED || type == UpgradeType.POWER || type == UpgradeType.OVERDRIVE;
    }
    @Override public void provideInfo(UpgradeType type, int level, List<Component> info, boolean extendedInfo) {
        info.add(Component.translatable("container.machinePyroOven"));
        switch (type) {
            case SPEED -> info.add(Component.literal("Speed level: " + level));
            case POWER -> info.add(Component.literal("Energy divisor: " + (level + 1)));
            case OVERDRIVE -> info.add(Component.literal("Overdrive multiplier: " + (level * 2 + 1)));
            default -> { }
        }
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putLong("power", power);
        tag.putBoolean("isVenting", isVenting);
        tag.putBoolean("isProgressing", isProgressing);
        tag.putFloat("progress", progress);
        tag.putString("activeRecipeId", activeRecipeId);
        tag.putInt("anim", anim);
        for (int i = 0; i < 2; i++) {
            tag.putInt("fluidType" + i, Fluids.getID(tanks[i].getTankType()));
            tag.putInt("fluidAmount" + i, tanks[i].getFill());
        }
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
        power = tag.getLong("power");
        isVenting = tag.getBoolean("isVenting");
        isProgressing = tag.getBoolean("isProgressing");
        progress = tag.getFloat("progress");
        activeRecipeId = tag.getString("activeRecipeId");
        anim = tag.getInt("anim");
        for (int i = 0; i < 2; i++) {
            tanks[i].setType(Fluids.fromID(tag.getInt("fluidType" + i)));
            tanks[i].setFill(tag.getInt("fluidAmount" + i));
        }
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeBoolean(isVenting);
        buf.writeBoolean(isProgressing);
        buf.writeFloat(progress);
        for (FluidTankHBM tank : tanks) {
            buf.writeInt(Fluids.getID(tank.getTankType()));
            buf.writeInt(tank.getFill());
        }
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        isVenting = buf.readBoolean();
        isProgressing = buf.readBoolean();
        progress = buf.readFloat();
        for (FluidTankHBM tank : tanks) {
            int id = buf.readInt();
            tank.setType(Fluids.fromID(id));
            tank.setFill(buf.readInt());
        }
    }
    @Override public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER)
            return (side == Direction.UP ? outputFluidCap : inputFluidCap).cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCap.invalidate();
        inputFluidCap.invalidate();
        outputFluidCap.invalidate();
    }
}
