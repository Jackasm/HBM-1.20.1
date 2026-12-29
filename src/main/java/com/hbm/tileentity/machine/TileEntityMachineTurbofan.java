package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyProvider;
import com.hbm.api.fluid.*;
import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.fluid.*;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.*;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.*;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.client.AuxParticlePacketNT;
import com.hbm.blocks.BlockDummyable;
import com.hbm.util.ModDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import java.util.*;

public class TileEntityMachineTurbofan extends TileEntityMachinePolluting implements IEnergyProvider,
        IFluidStandardTransceiver, com.hbm.tileentity.IFluidCopiable, IUpgradeInfoProvider, IRORValueProvider, net.minecraft.world.MenuProvider {
    @Override public Component getDisplayName() { return Component.translatable("block.hbm.machines.machine_turbofan"); }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerMachineTurbofan(id, inv, worldPosition);
    }
    public static final long maxPower = 1_000_000;
    public long power;
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.KEROSENE.get(), 24000);
    public static final int BLOOD_PER_ENTITY = 50;
    public final FluidTankHBM blood = new FluidTankHBM(Fluids.BLOOD.get(), 24000);
    public int afterburner, output, consumption, momentum;
    public boolean wasOn, showBlood;
    public float spin, lastSpin;
    private com.hbm.sound.AudioWrapper engineAudio;
    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
    private final ItemStackHandler inventory = new ItemStackHandler(5) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return switch (slot) {
                case 0 -> com.hbm.inventory.FluidContainerRegistry.getFluidContent(stack, tank.getTankType()) > 0;
                case 2 -> stack.is(ModItems.FLAME_PONY.get()) || stack.getItem() instanceof ItemMachineUpgrade u && u.type == UpgradeType.AFTERBURN;
                case 3 -> stack.getItem() instanceof com.hbm.api.energy.IBatteryItem;
                case 4 -> stack.getItem() instanceof com.hbm.items.machine.IItemFluidIdentifier;
                default -> false;
            };
        }
    };
    private final net.minecraftforge.common.util.LazyOptional<net.minecraftforge.items.IItemHandler> inventoryCap =
            net.minecraftforge.common.util.LazyOptional.of(() -> inventory);
    public TileEntityMachineTurbofan(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_TURBOFAN.get(), pos, state, 150);
    }
    public ItemStackHandler getItemHandler() { return inventory; }
    @Override public <T> net.minecraftforge.common.util.@NotNull LazyOptional<T> getCapability(
            @NotNull net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        if (cap == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); inventoryCap.invalidate(); }
    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            lastSpin = spin;
            momentum = net.minecraft.util.Mth.clamp(momentum + (wasOn ? 1 : -1), 0, 100);
            spin += momentum / 2;
            if (spin >= 360) { spin -= 360; lastSpin -= 360; }
            updateEngineAudio();
            applyClientAirflow();
            return;
        }
        boolean redstone = false;
        for (Library.PosDir port : getPortConnections()) {
            if (!level.hasChunkAt(port.pos())) continue;
            tryProvide(level, port.pos(), port.dir());
            trySubscribe(tank.getTankType(), level, port.pos(), port.dir());
            sendSmoke(port.pos(), port.dir());
            if (blood.getFill() > 0) sendFluid(blood, level, port.pos(), port.dir());
            if (level.hasNeighborSignal(port.pos().relative(port.dir().getOpposite()))) redstone = true;
        }
        output = consumption = 0;
        ItemStack[] slots = new ItemStack[5];
        for (int i = 0; i < slots.length; i++) slots[i] = inventory.getStackInSlot(i);
        tank.setType(4,4,slots,inventory);
        tank.loadTank(0,1,slots,inventory);
        upgradeManager.checkSlots(this, inventory, 2, 2);
        afterburner = inventory.getStackInSlot(2).is(ModItems.FLAME_PONY.get()) ? 100 : upgradeManager.getLevel(UpgradeType.AFTERBURN);
        wasOn = false;
        int burn = Math.min(1 + afterburner, tank.getFill());
        long burnValue = 0;
        if (!redstone) {
            FT_Combustible trait = tank.getTankType().getTrait(FT_Combustible.class);
            if (trait != null && trait.getGrade() == FT_Combustible.FuelGrade.AERO)
                burnValue = trait.getCombustionEnergy() / 1000;
            if (burn > 0) {
                wasOn = true;
                tank.setFill(tank.getFill() - burn);
                output = (int)(burnValue * burn * (1 + Math.min(afterburner / 3D, 4)));
                power += output;
                consumption = burn;
                if (level.getGameTime() % 20 == 0) pollute(tank.getTankType(), FluidTrait.FluidReleaseType.BURN, burn * 5);
            }
        }
        power = Library.chargeItemsFromTE(inventory,3,power,power);
        if (burnValue > 0 && burn > 0) applyAirflow();
        power = Math.min(power,maxPower);
        networkPackNT(150);
        setChanged();
    }
    private void updateEngineAudio() {
        if (momentum <= 0) {
            stopEngineAudio();
            return;
        }
        if (engineAudio == null || !engineAudio.isPlaying()) {
            stopEngineAudio();
            engineAudio = com.hbm.sound.SoundHelper.createLoopedSound(
                    com.hbm.sound.ModSounds.TURBOFAN_LOOP.get(),
                    worldPosition.getX() + 0.5F, worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F,
                    1F, 50F, 1F, 20);
            if (engineAudio != null) {
                engineAudio.setDoesRepeat(true);
                engineAudio.startSound();
            }
        }
        if (engineAudio != null) {
            engineAudio.updateVolume(getVolume(momentum / 50F));
            engineAudio.updatePitch(momentum / 200F + 0.5F + afterburner * 0.16F);
            engineAudio.keepAlive();
        }
    }

    private void stopEngineAudio() {
        if (engineAudio != null) {
            engineAudio.stopSound();
            engineAudio = null;
        }
    }

    @Override public void onChunkUnloaded() {
        stopEngineAudio();
        super.onChunkUnloaded();
    }

    @Override public void setRemoved() {
        stopEngineAudio();
        super.setRemoved();
    }

    private void applyClientAirflow() {
        if (!wasOn) return;
        Direction dir = getBlockState().getValue(BlockDummyable.FACING).getClockWise();
        for (net.minecraft.world.entity.player.Player player : level.players()) {
            if (!player.isLocalPlayer() || player.isCreative()) continue;
            AABB bounds = player.getBoundingBox();
            if (bounds.intersects(airflowBox(dir, -3.5, -19.5)))
                player.push(-dir.getStepX() * 0.2, 0, -dir.getStepZ() * 0.2);
            if (bounds.intersects(airflowBox(dir, 3.5, 8.5)))
                player.push(-dir.getStepX() * 0.2, 0, -dir.getStepZ() * 0.2);
            if (bounds.intersects(airflowBox(dir, 3.5, 3.75)))
                player.makeStuckInBlock(getBlockState(), new Vec3(0.25, 0.05, 0.25));
        }
    }

    private AABB airflowBox(Direction dir, double start, double end) {
        Direction rot = dir.getClockWise();
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY();
        double z = worldPosition.getZ() + 0.5;
        return new AABB(
                x + dir.getStepX() * start - rot.getStepX() * 1.5, y,
                z + dir.getStepZ() * start - rot.getStepZ() * 1.5,
                x + dir.getStepX() * end + rot.getStepX() * 1.5, y + 3,
                z + dir.getStepZ() * end + rot.getStepZ() * 1.5);
    }

    private void sendEffect(CompoundTag data, double x, double y, double z) {
        PacketDispatcher.sendToAllAround(new AuxParticlePacketNT(data, x, y, z), level, worldPosition, 150);
    }

    private void emitAfterburnerParticles(Direction dir) {
        if (afterburner <= 0) return;
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY();
        double z = worldPosition.getZ() + 0.5;
        for (int i = 0; i < 2; i++) {
            double speed = 2 + level.random.nextDouble() * 3;
            double deviation = level.random.nextGaussian() * 0.2;
            CompoundTag data = new CompoundTag();
            data.putString("type", "gasfire");
            data.putDouble("mX", -dir.getStepX() * speed + deviation);
            data.putDouble("mZ", -dir.getStepZ() * speed + deviation);
            data.putFloat("scale", 8F);
            sendEffect(data, x - dir.getStepX() * (3 - i), y + 1.5, z - dir.getStepZ() * (3 - i));
        }
        if (afterburner > 90 && level.random.nextInt(30) == 0) {
            level.playSound(null, x, y + 1.5, z, com.hbm.sound.ModSounds.TURBOFAN_DAMAGE.get(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 3F, 0.95F + level.random.nextFloat() * 0.2F);
        }
        if (afterburner > 90) {
            Direction rot = dir.getClockWise();
            CompoundTag data = new CompoundTag();
            data.putString("type", "gasfire");
            data.putDouble("mY", 0.1 * level.random.nextDouble());
            data.putFloat("scale", 4F);
            sendEffect(data,
                    x + dir.getStepX() * (level.random.nextDouble() * 4 - 2) + rot.getStepX() * (level.random.nextDouble() * 2 - 1),
                    y + 1 + level.random.nextDouble() * 2,
                    z - dir.getStepZ() * (level.random.nextDouble() * 4 - 2) + rot.getStepZ() * (level.random.nextDouble() * 2 - 1));
        }
    }

    private void applyAirflow() {
        Direction dir = getBlockState().getValue(BlockDummyable.FACING).getClockWise();
        emitAfterburnerParticles(dir);
        for (Entity entity : level.getEntities((Entity) null, airflowBox(dir, -3.5, -19.5))) {
            if (afterburner > 0) {
                entity.setSecondsOnFire(5);
                entity.hurt(level.damageSources().onFire(), 5F);
            }
            entity.push(-dir.getStepX() * 0.2, 0, -dir.getStepZ() * 0.2);
        }
        for (Entity entity : level.getEntities((Entity) null, airflowBox(dir, 3.5, 8.5))) {
            entity.push(-dir.getStepX() * 0.2, 0, -dir.getStepZ() * 0.2);
        }
        for (Entity entity : level.getEntities((Entity) null, airflowBox(dir, 3.5, 3.75))) {
            entity.hurt(ModDamageSource.createDamageSource(ModDamageSource.TURBOFAN, null, null, level), 1000F);
            entity.makeStuckInBlock(getBlockState(), new Vec3(0.25, 0.05, 0.25));
            if (!entity.isAlive() && entity instanceof LivingEntity) {
                CompoundTag effect = new CompoundTag();
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                        net.minecraft.sounds.SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,
                        net.minecraft.sounds.SoundSource.BLOCKS, 2F, 0.95F + level.random.nextFloat() * 0.2F);
                effect.putString("type", "giblets");
                effect.putInt("ent", entity.getId());
                effect.putInt("cDiv", 5);
                sendEffect(effect, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ());
                blood.setFill(Math.min(blood.getMaxFill(), blood.getFill() + BLOOD_PER_ENTITY));
                showBlood = true;
            }
        }
    }

    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void setPower(long value) { power = value; setChanged(); }
    public long getPowerScaled(long scale) { return power * scale / maxPower; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction side) { return true; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tank}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{blood,smoke,smokeLeaded,smokePoison}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{tank,blood,smoke,smokeLeaded,smokePoison}; }
    @Override public FluidTankHBM getTankToPaste() { return tank; }
    @Override public boolean canProvideInfo(UpgradeType type,int level,boolean extendedInfo) { return type == UpgradeType.AFTERBURN; }
    @Override public HashMap<UpgradeType,Integer> getValidUpgrades() {
        HashMap<UpgradeType,Integer> upgrades = new HashMap<>();
        upgrades.put(UpgradeType.AFTERBURN,3);
        return upgrades;
    }
    @Override public void provideInfo(UpgradeType type,int level,List<Component> info,boolean extendedInfo) {
        info.add(IUpgradeInfoProvider.getStandardLabel(com.hbm.blocks.ModBlocks.MACHINE_TURBOFAN.get()));
        if (type == UpgradeType.AFTERBURN) {
            info.add(Component.translatable(KEY_EFFICIENCY,"+"+(int)(level*100*(1+Math.min(level/3D,4D)))+"%").withStyle(net.minecraft.ChatFormatting.GREEN));
            info.add(Component.translatable(KEY_CONSUMPTION,"+"+level*100+"%").withStyle(net.minecraft.ChatFormatting.RED));
        }
    }
    @Override public String[] getFunctionInfo() {
        return new String[]{"VAL:state","VAL:output","VAL:power","VAL:fuel","VAL:blood","VAL:afterburner"};
    }
    @Override public String provideRORValue(String name) {
        return switch(name) {
            case "VAL:state" -> wasOn ? "1" : "0";
            case "VAL:output" -> Integer.toString(output);
            case "VAL:power" -> Long.toString(power);
            case "VAL:fuel" -> Integer.toString(tank.getFill());
            case "VAL:blood" -> Integer.toString(blood.getFill());
            case "VAL:afterburner" -> Integer.toString(afterburner);
            default -> null;
        };
    }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("powerTime",power);
        tank.writeToNBT(tag,"fuel");
        blood.writeToNBT(tag,"blood");
        tag.putBoolean("showBlood",showBlood);
        tag.put("inventory",inventory.serializeNBT());
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("powerTime");
        tank.readFromNBT(tag,"fuel");
        blood.readFromNBT(tag,"blood");
        showBlood = tag.getBoolean("showBlood");
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeByte(afterburner);
        buf.writeBoolean(wasOn);
        buf.writeBoolean(showBlood);
        tank.serialize(buf);
        blood.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        afterburner = buf.readByte();
        wasOn = buf.readBoolean();
        showBlood = buf.readBoolean();
        tank.deserialize(buf);
        blood.deserialize(buf);
    }
}
