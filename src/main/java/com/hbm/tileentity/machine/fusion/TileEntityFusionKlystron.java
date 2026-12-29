package com.hbm.tileentity.machine.fusion;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.KlystronNetwork;
import com.hbm.uninos.networkproviders.KlystronNetworkProvider;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public final class TileEntityFusionKlystron extends TileEntityMachineBase implements IEnergyReceiver, IFluidReceiver, MenuProvider, com.hbm.interfaces.IControlReceiver {
    private final FusionLoopSound loopSound=new FusionLoopSound();
    public static final long MAX_OUTPUT = 1_000_000L;
    public static final int AIR_CONSUMPTION = 2500;
    public final FluidTankHBM compair = new FluidTankHBM(Fluids.AIR.get(), AIR_CONSUMPTION * 60);
    private long power;
    public long outputTarget;
    public long output;
    private GenNode<KlystronNetwork> node;
    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.getItem() instanceof IBatteryItem; }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    public TileEntityFusionKlystron(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }

    public ItemStackHandler getInventory() { return inventory; }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return Math.max(1_000_000L, outputTarget * 100L); }
    @Override public void setPower(long amount) {
        long next = Math.max(0, Math.min(getMaxPower(), amount));
        if (power != next) { power = next; setChanged(); }
    }
    @Override public boolean hasPermission(net.minecraft.world.entity.player.Player player) {
        return player.containerMenu instanceof com.hbm.inventory.container.ContainerFusionKlystron menu
                && menu.getMachine()==this && menu.stillValid(player);
    }
    @Override public void receiveControl(CompoundTag data) {
        if(level!=null&&!level.isClientSide&&data.contains("amount",net.minecraft.nbt.Tag.TAG_LONG))
            setOutputTarget(data.getLong("amount"));
    }
    public void setOutputTarget(long amount) {
        outputTarget = Math.max(0L, Math.min(MAX_OUTPUT, amount));
        setPower(power);
        setChanged();
    }

    public void tick() {
        if(level!=null&&level.isClientSide){loopSound.tick(this,com.hbm.sound.ModSounds.FEL.get(),output>0?Math.min(1F,(float)output/Math.max(1L,outputTarget)):0F,.02F,2.5F,15F,30F);return;}
        if (level == null || level.isClientSide || !isLoaded() || isRemoved()) return;
        for (var port : getPortConnections()) {
            if (!level.hasChunkAt(port.pos())) continue;
            trySubscribe(level, port.pos(), port.dir());
            trySubscribe(Fluids.AIR.get(), level, port.pos(), port.dir());
        }
        setPower(Library.chargeTEFromItems(inventory, 0, power, getMaxPower()));
        output = 0;
        double factor = Math.min(FusionPowerMath.speedFactor(getMaxPower(), power),
                FusionPowerMath.speedFactor(compair.getMaxFill(), compair.getFill()));
        long cost = (long) Math.ceil(outputTarget * factor);
        int air = (int) Math.ceil(AIR_CONSUMPTION * factor);
        if (outputTarget > 0 && cost > 0 && power >= cost && compair.getFill() >= air) {
            output = cost;
            setPower(power - cost);
            compair.setFill(compair.getFill() - air);
            setChanged();
        }
        if (output < outputTarget / 50) output = 0;
        updateNode();
        if (node != null && node.hasValidNet()) {
            node.getNet().addProvider(this);
            node.getNet().provide(output);
        }
        networkPackNT(100);
    }

    private void updateNode() {
        Direction side = getBlockState().getValue(BlockDummyable.FACING).getOpposite();
        BlockPos port = worldPosition.above(2).relative(side, 4);
        if (!level.hasChunkAt(port)) { detach(); return; }
        if (node != null && !node.isExpired()) return;
        if (UniNodespace.getNode(level, port, KlystronNetworkProvider.INSTANCE) != null) return;
        node = new GenNode<>(KlystronNetworkProvider.INSTANCE, port);
        node.addConnection(port.relative(side), side);
        UniNodespace.createNode(level, node);
    }

    private void detach() {
        if (node != null && !node.isExpired() && level != null && !level.isClientSide) UniNodespace.destroyNode(level, node);
        node = null;
    }
    @Override public void onChunkUnloaded() { loopSound.stop(); detach(); super.onChunkUnloaded(); }
    @Override public void setRemoved() { loopSound.stop(); detach(); super.setRemoved(); }

    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{compair}; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction direction) { return type == Fluids.AIR.get(); }
    @Override public long getDemand(FluidTypeHBM type, int pressure) {
        return type == Fluids.AIR.get() && pressure == 0 ? Math.max(0, compair.getMaxFill() - compair.getFill()) : 0;
    }
    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return amount;
        int accepted = (int) Math.min(amount, getDemand(type, pressure));
        compair.setFill(compair.getFill() + accepted);
        if (accepted > 0) setChanged();
        return amount - accepted;
    }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new com.hbm.inventory.container.ContainerFusionKlystron(id, inv, this);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putLong("outputTarget", outputTarget);
        tag.put("inventory", inventory.serializeNBT());
        compair.writeToNBT(tag, "air");
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        outputTarget = Math.max(0, Math.min(MAX_OUTPUT, tag.getLong("outputTarget")));
        power = Math.max(0, Math.min(getMaxPower(), tag.getLong("power")));
        CompoundTag inv = tag.getCompound("inventory").copy();
        inv.putInt("Size", 1);
        inventory.deserializeNBT(inv);
        if (tag.contains("air_type")) compair.readFromNBT(tag, "air");
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power); buf.writeLong(outputTarget); buf.writeLong(output);
        compair.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong(); outputTarget = buf.readLong(); output = buf.readLong();
        compair.deserialize(buf);
    }
}
