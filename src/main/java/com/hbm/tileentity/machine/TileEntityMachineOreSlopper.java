package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.network.PacketDispatcher;
import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.api.fluid.IFluidStandardSender;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import io.netty.buffer.ByteBuf;
import com.hbm.inventory.container.ContainerOreSlopper;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.api.energy.IBatteryItem;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreGrade;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import static com.hbm.blocks.BlockDummyable.FACING;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Ore Slopper processing core. Machine registration, multiblock, GUI, ports
 * and animation are separate integration work.
 */
public class TileEntityMachineOreSlopper extends TileEntityMachineBase implements IEnergyReceiver, IFluidStandardReceiver, IFluidStandardSender, MenuProvider, IUpgradeInfoProvider {
    public static final long MAX_POWER = 100_000;
    public static final int WATER_PER_ORE = 1_000;
    public static final long BASE_CONSUMPTION = 200;
    public static final int BASE_DURATION = 600;

    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
    public long power;
    public long consumption = BASE_CONSUMPTION;
    public float progress;
    public boolean processing;
    public enum SlopperAnimation { LOWERING, LIFTING, MOVE_SHREDDER, DUMPING, MOVE_BUCKET }
    public SlopperAnimation animation = SlopperAnimation.LOWERING;
    public float slider, prevSlider, bucket, prevBucket, blades, prevBlades, fan, prevFan;
    public int animationDelay;
    public final FluidTankHBM water = new FluidTankHBM(Fluids.WATER.get(), 16_000);
    public final FluidTankHBM slop = new FluidTankHBM(Fluids.SLOP.get(), 16_000);
    public final ItemStackHandler inventory = new ItemStackHandler(11) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return switch (slot) {
                case 0 -> stack.getItem() instanceof IBatteryItem;
                case 1 -> stack.getItem() instanceof IItemFluidIdentifier;
                case 2 -> stack.is(ModItems.BEDROCK_ORE_BASE.get());
                case 9, 10 -> stack.getItem() instanceof ItemMachineUpgrade;
                default -> false;
            };
        }
    };
    private final LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);
    // Preserve fractional yields between operations and server restarts.
    private final Map<String, Double> accumulated = new LinkedHashMap<>();

    public TileEntityMachineOreSlopper(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_ORE_SLOPPER.get(), pos, state);
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return new FluidTankHBM[]{water, slop};
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return (dir != null && type == water.getTankType()) || (dir != null && type == slop.getTankType());
    }

    /** Original Ore Slopper client animation timings. */
    public void clientTick() {
        prevSlider = slider;
        prevBucket = bucket;
        prevBlades = blades;
        prevFan = fan;
        if (!processing) return;
        blades += 15F;
        fan += 35F;
        if (blades >= 360F) { blades -= 360F; prevBlades -= 360F; }
        if (fan >= 360F) { fan -= 360F; prevFan -= 360F; }
        if (animation == SlopperAnimation.DUMPING && level != null
                && level.random.nextInt(3) == 0) {
            Direction facing = getBlockState().getValue(FACING);
            double x = worldPosition.getX() + 0.5D + facing.getStepX()
                    + level.random.nextGaussian() * 0.25D;
            double y = worldPosition.getY() + 4.25D;
            double z = worldPosition.getZ() + 0.5D + facing.getStepZ()
                    + level.random.nextGaussian() * 0.25D;
            level.addParticle(ParticleTypes.POOF, x, y, z, 0D, -0.2D, 0D);
        }
        if (animationDelay > 0) { animationDelay--; return; }
        switch (animation) {
            case LOWERING -> {
                bucket += 1F / 40F;
                if (bucket >= 1F) {
                    bucket = 1F;
                    animation = SlopperAnimation.LIFTING;
                    animationDelay = 20;
                }
            }
            case LIFTING -> {
                bucket -= 1F / 40F;
                if (bucket <= 0F) {
                    bucket = 0F;
                    animation = SlopperAnimation.MOVE_SHREDDER;
                    animationDelay = 10;
                }
            }
            case MOVE_SHREDDER -> {
                slider += 1F / 50F;
                if (slider >= 1F) {
                    slider = 1F;
                    animation = SlopperAnimation.DUMPING;
                    animationDelay = 60;
                }
            }
            case DUMPING -> animation = SlopperAnimation.MOVE_BUCKET;
            case MOVE_BUCKET -> {
                slider -= 1F / 50F;
                if (slider <= 0F) {
                    slider = 0F;
                    animation = SlopperAnimation.LOWERING;
                    animationDelay = 10;
                }
            }
        }
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        updateConnections();
        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);
        // Slot 1 identifies the input fluid; network supplies the water.
        upgradeManager.checkSlots(this, inventory, 9, 10);
        int speed = upgradeManager.getLevel(UpgradeType.SPEED);
        int efficiency = upgradeManager.getLevel(UpgradeType.EFFECT);
        consumption = BASE_CONSUMPTION + BASE_CONSUMPTION * speed / 2 + BASE_CONSUMPTION * efficiency;
        processing = canSlop();
        if (processing) {
            damageEntitiesInShredder();
            power -= consumption;
            progress += 1F / (BASE_DURATION - speed * 150);
            if (progress >= 1F) {
                progress -= 1F;
                consumeOre();
            }
        } else {
            progress = 0;
        }
        flushOutputs();
        networkPackNT(150);
    }

    /** Original machine shreds entities above the cutting blades while running. */
    private void damageEntitiesInShredder() {
        Direction facing = getBlockState().getValue(FACING);
        AABB bounds = new AABB(worldPosition.getX() - 0.5D,
                worldPosition.getY() + 1D, worldPosition.getZ() - 0.5D,
                worldPosition.getX() + 1.5D, worldPosition.getY() + 3D,
                worldPosition.getZ() + 1.5D).move(facing.getStepX(), 0D, facing.getStepZ());
        for (LivingEntity entity : Objects.requireNonNull(level).getEntitiesOfClass(LivingEntity.class, bounds)) {
            if (entity.isAlive() && entity.hurt(level.damageSources().generic(), 1000F) && !entity.isAlive()) {
                CompoundTag effect = new CompoundTag();
                effect.putString("type", "giblets");
                effect.putInt("ent", entity.getId());
                effect.putInt("cDiv", 5);
                PacketDispatcher.sendAuxParticleNT(effect,
                        entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(),
                        level, entity.blockPosition());
                level.playSound(null, entity.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,
                        SoundSource.BLOCKS, 2F, 0.95F + level.random.nextFloat() * 0.2F);
            }
        }
    }

    private void updateConnections() {
        Direction facing = getBlockState().getValue(FACING);
        com.hbm.blocks.machine.MachineOreSlopper machine =
                (com.hbm.blocks.machine.MachineOreSlopper) getBlockState().getBlock();
        // Subscribe/provide at the external neighbours of the eight proxy ports.
        // The old implementation passed the proxy's own position, where no
        // energy/fluid network node exists.
        for (Library.PosDir connection : machine.getPortConnections(worldPosition, facing)) {
            BlockPos neighbour = connection.pos();
            Direction outward = connection.dir();
            trySubscribe(level, neighbour, outward);
            trySubscribe(water.getTankType(), level, neighbour, outward);
            tryProvide(slop, level, neighbour, outward);
        }
    }

    public boolean canSlop() {
        return !inventory.getStackInSlot(2).isEmpty()
                && inventory.getStackInSlot(2).is(ModItems.BEDROCK_ORE_BASE.get())
                && water.getTankType() == Fluids.WATER.get()
                && water.getFill() >= WATER_PER_ORE
                && slop.getFill() + WATER_PER_ORE <= slop.getMaxFill()
                && power >= consumption;
    }

    private void consumeOre() {
        ItemStack input = inventory.getStackInSlot(2);
        if (!input.hasTag()) return;
        CompoundTag tag = input.getTag();
        for (String key : Objects.requireNonNull(tag).getAllKeys()) {
            if (!tag.contains(key, net.minecraft.nbt.Tag.TAG_DOUBLE)) continue;
            double amount = tag.getDouble(key);
            if (amount > 0) accumulated.merge(key, amount * (1D + upgradeManager.getLevel(UpgradeType.EFFECT) * 0.1D), Double::sum);
        }
        inventory.extractItem(2, 1, false);
        water.setFill(water.getFill() - WATER_PER_ORE);
        slop.setFill(slop.getFill() + WATER_PER_ORE);
        setChanged();
    }

    private void flushOutputs() {
        for (Map.Entry<String, Double> entry : accumulated.entrySet()) {
            if (entry.getValue() < 1D) continue;
            ItemStack output = outputFor(entry.getKey());
            if (output.isEmpty()) continue;
            while (entry.getValue() >= 1D) {
                boolean inserted = false;
                for (int i = 3; i <= 8; i++) {
                    ItemStack existing = inventory.getStackInSlot(i);
                    if (!existing.isEmpty() && ItemStack.isSameItemSameTags(existing, output)
                            && existing.getCount() + output.getCount() <= existing.getMaxStackSize()) {
                        ItemStack next = existing.copy();
                        next.grow(output.getCount());
                        inventory.setStackInSlot(i, next);
                        inserted = true;
                        break;
                    }
                }
                if (!inserted) {
                    for (int i = 3; i <= 8; i++) {
                        if (inventory.getStackInSlot(i).isEmpty()) {
                            inventory.setStackInSlot(i, output.copy());
                            inserted = true;
                            break;
                        }
                    }
                }
                if (!inserted) break;
                entry.setValue(entry.getValue() - 1D);
                setChanged();
            }
        }
    }

    public static ItemStack outputFor(String key) {
        for (BedrockOreType type : BedrockOreType.values()) {
            if (type.suffix.equals(key)) {
                return ItemBedrockOreNew.make(BedrockOreGrade.BASE, type);
            }
        }
        return switch (key) {
            case "glowstone" -> new ItemStack(Items.GLOWSTONE_DUST, 4);
            case "phosphorus" -> new ItemStack(ModItems.POWDER_RED_PHOSPHORUS.get(), 4);
            case "quartz" -> new ItemStack(Items.QUARTZ, 4);
            default -> ItemStack.EMPTY;
        };
    }

    @Override public void load(@NotNull CompoundTag nbt) {
        super.load(nbt);
        inventory.deserializeNBT(nbt.getCompound("inventory"));
        power = nbt.getLong("power");
        progress = nbt.getFloat("progress");
        processing = nbt.getBoolean("processing");
        accumulated.clear();
        CompoundTag stored = nbt.getCompound("oreAccumulated");
        for (String key : stored.getAllKeys()) accumulated.put(key, stored.getDouble(key));
        water.readFromNBT(nbt, "waterTank");
        slop.readFromNBT(nbt, "slopTank");
    }

    @Override protected void saveAdditional(@NotNull CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.put("inventory", inventory.serializeNBT());
        nbt.putLong("power", power);
        nbt.putFloat("progress", progress);
        nbt.putBoolean("processing", processing);
        CompoundTag stored = new CompoundTag();
        accumulated.forEach(stored::putDouble);
        nbt.put("oreAccumulated", stored);
        water.writeToNBT(nbt, "waterTank");
        slop.writeToNBT(nbt, "slopTank");
    }

    @Override public long getPower() { return power; }
    @Override public void setPower(long value) { power = value; }
    @Override public long getMaxPower() { return MAX_POWER; }
    @Override public @NotNull Component getDisplayName() {
        return Component.translatable("container.machineOreSlopper");
    }

    @Override @Nullable public AbstractContainerMenu createMenu(int id, @NotNull Inventory player, @NotNull Player owner) {
        return new ContainerOreSlopper(id, player, this);
    }

    @Override public java.util.HashMap<UpgradeType, Integer> getValidUpgrades() {
        java.util.HashMap<UpgradeType, Integer> result = new java.util.HashMap<>();
        result.put(UpgradeType.SPEED, 3);
        result.put(UpgradeType.EFFECT, 3);
        return result;
    }

    @Override public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) {
        return type == UpgradeType.SPEED || type == UpgradeType.EFFECT;
    }

    @Override public void provideInfo(UpgradeType type, int level, java.util.List<Component> info, boolean extendedInfo) {
        info.add(Component.translatable("container.machineOreSlopper"));
    }

    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[] { water }; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[] { slop }; }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeLong(consumption);
        buf.writeFloat(progress);
        buf.writeBoolean(processing);
        water.serialize(buf);
        slop.serialize(buf);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        consumption = buf.readLong();
        progress = buf.readFloat();
        processing = buf.readBoolean();
        water.deserialize(buf);
        slop.deserialize(buf);
    }

    @Override public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCap.invalidate();
    }

}
