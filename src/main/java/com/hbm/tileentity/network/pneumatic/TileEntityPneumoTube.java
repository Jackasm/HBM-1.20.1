package com.hbm.tileentity.network.pneumatic;

import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.api.pneumatic.PneumaticInventoryTransfer;
import com.hbm.api.pneumatic.PneumaticNetwork;
import com.hbm.api.pneumatic.PneumaticNode;
import com.hbm.api.pneumatic.PneumaticTransport;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.interfaces.ICopiable;
import com.hbm.blocks.ModBlocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.UniNodespace;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

/** Труба, одновременно способная работать как отправитель и приёмник. */
public class TileEntityPneumoTube extends TileEntityMachineBase implements IFluidStandardReceiver, ICopiable, net.minecraft.world.MenuProvider {
    public final FluidTankHBM compair = new FluidTankHBM(Fluids.AIR.get(), PneumaticTransport.AIR_CAPACITY).withPressure(1);
    public final ModulePatternMatcher pattern = new ModulePatternMatcher(15);
    private final NonNullList<ItemStack> filters = NonNullList.withSize(15, ItemStack.EMPTY);
    private PneumaticNode node;
    private BlockState paint;
    private boolean hideOverlay;

    public BlockState getPaint() { return paint; }
    public boolean isOverlayHidden() { return hideOverlay; }

    public void setPaint(BlockState paint) {
        if (level != null && level.isClientSide) return;
        this.paint = paint;
        syncAppearance();
    }

    public void toggleOverlay() {
        if (level != null && level.isClientSide) return;
        hideOverlay = !hideOverlay;
        syncAppearance();
    }

    private void syncAppearance() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    private Direction insertionDir;
    private Direction ejectionDir;
    private boolean whitelist;
    private boolean redstone;
    private PneumaticInventoryTransfer.SendOrder sendOrder = PneumaticInventoryTransfer.SendOrder.FIRST;
    private PneumaticNetwork.ReceiveOrder receiveOrder = PneumaticNetwork.ReceiveOrder.ROUND_ROBIN;
    private int sendCounter;
    private int soundDelay;

    public TileEntityPneumoTube(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override public @NotNull net.minecraft.network.chat.Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
            @NotNull net.minecraft.world.entity.player.Inventory inv, @NotNull Player player) {
        return new com.hbm.inventory.container.ContainerPneumoTube(id, inv, this);
    }

    public Direction getInsertionDir() { return insertionDir; }
    public Direction getEjectionDir() { return ejectionDir; }
    public boolean isCompressor() { return insertionDir != null; }
    public boolean isEndpoint() { return ejectionDir != null; }
    public boolean isWhitelist() { return whitelist; }
    public boolean isRedstone() { return redstone; }
    public PneumaticInventoryTransfer.SendOrder getSendOrder() { return sendOrder; }
    public PneumaticNetwork.ReceiveOrder getReceiveOrder() { return receiveOrder; }
    public ItemStack getFilter(int slot) { return filters.get(slot).copy(); }

    public void setDirections(Direction insertion, Direction ejection) {
        if (level != null && level.isClientSide) return;
        if (insertionDir == insertion && ejectionDir == ejection) return;
        insertionDir = insertion;
        ejectionDir = ejection;
        detachNode();
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public void setFilter(int slot, ItemStack stack) {
        if (slot < 0 || slot >= filters.size() || level != null && level.isClientSide) return;
        ItemStack copy = stack.copy();
        if (!copy.isEmpty()) copy.setCount(1);
        filters.set(slot, copy);
        pattern.initPatternSmart(level, copy, slot);
        syncAppearance();
    }

    public void nextFilterMode(int slot) {
        if (slot < 0 || slot >= filters.size() || level != null && level.isClientSide) return;
        pattern.nextMode(level, filters.get(slot), slot);
        syncAppearance();
    }

    public void configure(boolean whitelist, boolean redstone, int pressure,
                          PneumaticInventoryTransfer.SendOrder sendOrder, PneumaticNetwork.ReceiveOrder receiveOrder) {
        if (level != null && level.isClientSide) return;
        this.whitelist = whitelist;
        this.redstone = redstone;
        if (pressure >= 1 && pressure <= 5 && compair.getPressure() != pressure) {
            // Не превращаем уже накопленный воздух в воздух более высокого давления.
            compair.setFill(0);
            compair.withPressure(pressure);
        }
        this.sendOrder = sendOrder;
        this.receiveOrder = receiveOrder;
        syncAppearance();
    }

    @Override public CompoundTag getSettings(Level world, BlockPos pos) {
        CompoundTag settings = new CompoundTag();
        CompoundTag data = new CompoundTag();
        data.putBoolean("whitelist", whitelist);
        data.putBoolean("redstone", redstone);
        data.putInt("pressure", compair.getPressure());
        data.putInt("sendOrder", sendOrder.ordinal());
        data.putInt("receiveOrder", receiveOrder.ordinal());
        ContainerHelper.saveAllItems(data, filters);
        pattern.writeToNBT(data);
        if (getBlockState().is(ModBlocks.PNEUMATIC_TUBE_PAINTABLE.get())) {
            data.putBoolean("paintable", true);
            data.putBoolean("hideOverlay", hideOverlay);
            if (paint != null) data.put("paint", net.minecraft.nbt.NbtUtils.writeBlockState(paint));
        }
        settings.put("pneumaticSettings", data);
        return settings;
    }

    @Override public void pasteSettings(CompoundTag settings, int index, Level world, Player player, BlockPos pos) {
        if (world.isClientSide || !settings.contains("pneumaticSettings", 10)) return;
        CompoundTag data = settings.getCompound("pneumaticSettings");
        // Копируем только конфигурацию: направления привязаны к соседним блокам,
        // содержимое бака, счётчик отправок и сетевой узел не переносятся.
        configure(data.getBoolean("whitelist"), data.getBoolean("redstone"), data.getInt("pressure"),
                PneumaticInventoryTransfer.SendOrder.values()[Math.floorMod(data.getInt("sendOrder"), PneumaticInventoryTransfer.SendOrder.values().length)],
                PneumaticNetwork.ReceiveOrder.values()[Math.floorMod(data.getInt("receiveOrder"), PneumaticNetwork.ReceiveOrder.values().length)]);
        filters.clear();
        ContainerHelper.loadAllItems(data, filters);
        for (ItemStack filter : filters) if (!filter.isEmpty()) filter.setCount(1);
        pattern.readFromNBT(data);
        if (data.getBoolean("paintable") && getBlockState().is(ModBlocks.PNEUMATIC_TUBE_PAINTABLE.get())) {
            BlockState candidate = data.contains("paint", 10) ? net.minecraft.nbt.NbtUtils.readBlockState(
                    net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), data.getCompound("paint")) : null;
            paint = candidate != null && !candidate.isAir() && !candidate.hasBlockEntity()
                    && candidate.isCollisionShapeFullBlock(world, pos)
                    && candidate.getRenderShape() == net.minecraft.world.level.block.RenderShape.MODEL ? candidate : null;
            hideOverlay = data.getBoolean("hideOverlay");
        }
        syncAppearance();
    }

    private boolean accepts(ItemStack stack) {
        boolean matches = false;
        for (int i = 0; i < filters.size(); i++) {
            if (pattern.isValidForFilter(filters.get(i), i, stack)) {
                matches = true;
                break;
            }
        }
        return matches == whitelist;
    }

    private PneumaticNetwork.Endpoint endpoint(ServerLevel server, Direction direction) {
        return new PneumaticNetwork.Endpoint(node, server, worldPosition.relative(direction),
                worldPosition, direction.getOpposite(), this::accepts, PneumaticTransport.ITEMS_PER_TRANSFER);
    }

    public void tick() {
        if (!(level instanceof ServerLevel server)) return;
        if (soundDelay > 0) soundDelay--;
        if (node == null || node.isExpired()) {
            node = PneumaticNode.pipe(worldPosition, Arrays.asList(Direction.values()));
            UniNodespace.createNode(server, node);
        }
        long time = server.getGameTime();
        if (isCompressor()) {
            for (Direction side : Direction.values()) {
                if (side == insertionDir || side == ejectionDir) continue;
                BlockPos neighbor = worldPosition.relative(side);
                if (server.hasChunkAt(neighbor)) trySubscribe(Fluids.AIR.get(), server, neighbor, side);
            }
        }
        if (node.hasValidNet()) {
            PneumaticNetwork net = node.getNet();
            if (isEndpoint() && time % 10 == 0) net.registerReceiver(endpoint(server, ejectionDir));
            if (isCompressor() && server.hasNeighborSignal(worldPosition) == redstone
                    && Math.floorMod(time + worldPosition.asLong(), PneumaticTransport.TRANSFER_INTERVAL) == 0
                    && compair.getFill() >= PneumaticTransport.AIR_COST) {
                int moved = net.send(endpoint(server, insertionDir), compair.getPressure(),
                        sendOrder, receiveOrder, sendCounter++);
                if (moved > 0) {
                    compair.setFill(compair.getFill() - PneumaticTransport.AIR_COST);
                    if (soundDelay == 0 && !muffled) {
                        server.playSound(null, worldPosition, com.hbm.sound.ModSounds.PNEUMATIC_TRANSFER.get(),
                                SoundSource.BLOCKS, 0.25F, 0.9F + server.random.nextFloat() * 0.2F);
                        soundDelay = 20;
                    }
                }
                setChanged();
            }
        }
        if (isCompressor() || isEndpoint()) networkPackNT(15);
    }

    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return isCompressor() && type == Fluids.AIR.get() && dir != insertionDir && dir != ejectionDir;
    }
    @Override public FluidTankHBM[] getReceivingTanks() { return isCompressor() ? new FluidTankHBM[]{compair} : new FluidTankHBM[0]; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{compair}; }
    @Override public long getReceiverSpeed(FluidTypeHBM type, int pressure) {
        return Math.max(1, Math.min(100, (compair.getMaxFill() - compair.getFill()) / 25));
    }
    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        long remaining = IFluidStandardReceiver.super.transferFluid(type, pressure, amount);
        if (remaining != amount) setChanged();
        return remaining;
    }

    private void detachNode() {
        if (level instanceof ServerLevel && node != null) UniNodespace.destroyNode(level, node);
        node = null;
    }
    @Override public void setRemoved() { detachNode(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { detachNode(); super.onChunkUnloaded(); }

    private static int directionId(Direction direction) { return direction == null ? -1 : direction.ordinal(); }
    private static Direction readDirection(int id) { return id >= 0 && id < Direction.values().length ? Direction.values()[id] : null; }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        if (paint != null) tag.put("paint", net.minecraft.nbt.NbtUtils.writeBlockState(paint));
        tag.putBoolean("hideOverlay", hideOverlay);
        tag.putInt("insertionDir", directionId(insertionDir));
        tag.putInt("ejectionDir", directionId(ejectionDir));
        tag.putBoolean("whitelist", whitelist);
        tag.putBoolean("redstone", redstone);
        tag.putInt("sendOrder", sendOrder.ordinal());
        tag.putInt("receiveOrder", receiveOrder.ordinal());
        tag.putInt("sendCounter", sendCounter);
        compair.writeToNBT(tag, "tank");
        ContainerHelper.saveAllItems(tag, filters);
        pattern.writeToNBT(tag);
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        paint = tag.contains("paint", 10) ? net.minecraft.nbt.NbtUtils.readBlockState(
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("paint")) : null;
        if (paint != null && paint.isAir()) paint = null;
        hideOverlay = tag.getBoolean("hideOverlay");
        insertionDir = tag.contains("insertionDir") ? readDirection(tag.getInt("insertionDir")) : null;
        ejectionDir = tag.contains("ejectionDir") ? readDirection(tag.getInt("ejectionDir")) : null;
        whitelist = tag.getBoolean("whitelist");
        redstone = tag.getBoolean("redstone");
        sendOrder = PneumaticInventoryTransfer.SendOrder.values()[Math.floorMod(tag.getInt("sendOrder"), 3)];
        receiveOrder = PneumaticNetwork.ReceiveOrder.values()[Math.floorMod(tag.getInt("receiveOrder"), 2)];
        sendCounter = tag.getInt("sendCounter");
        compair.readFromNBT(tag, "tank");
        filters.clear();
        ContainerHelper.loadAllItems(tag, filters);
        pattern.readFromNBT(tag);
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeByte(directionId(insertionDir));
        buf.writeByte(directionId(ejectionDir));
        buf.writeBoolean(whitelist);
        buf.writeBoolean(redstone);
        buf.writeByte(sendOrder.ordinal());
        buf.writeByte(receiveOrder.ordinal());
        pattern.serialize(buf);
        compair.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        insertionDir = readDirection(buf.readByte());
        ejectionDir = readDirection(buf.readByte());
        whitelist = buf.readBoolean();
        redstone = buf.readBoolean();
        sendOrder = PneumaticInventoryTransfer.SendOrder.values()[Math.floorMod(buf.readByte(), 3)];
        receiveOrder = PneumaticNetwork.ReceiveOrder.values()[Math.floorMod(buf.readByte(), 2)];
        pattern.deserialize(buf);
        compair.deserialize(buf);
    }
    @Override public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }
}
