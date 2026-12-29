package com.hbm.tileentity.machine;

import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.api.tile.IHeatSource;
import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.HeaterHeatex;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerHeaterHeatex;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.inventory.fluid.trait.FT_Coolable.CoolingType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class TileEntityHeaterHeatex extends TileEntityLoadedBase implements IFluidStandardTransceiver,
        IHeatSource, IFluidCopiable, IControlReceiver, IRORValueProvider, MenuProvider {

    public static final int CAPACITY = 24_000;
    public final FluidTankHBM[] tanks = {
            new FluidTankHBM(Fluids.COOLANT_HOT.get(), CAPACITY),
            new FluidTankHBM(Fluids.COOLANT.get(), CAPACITY)
    };
    public int amountToCool = CAPACITY;
    public int tickDelay = 1;
    public int heatEnergy;
    private final ItemStackHandler items = new ItemStackHandler(1) {
        @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return stack.getItem() instanceof IItemFluidIdentifier;
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private final LazyOptional<ItemStackHandler> itemCap = LazyOptional.of(() -> items);

    public TileEntityHeaterHeatex(BlockPos pos, BlockState state) {
        super(ModTileEntity.HEATER_HEATEX.get(), pos, state);
    }

    public ItemStackHandler getItemHandler() { return items; }

    public boolean selectFluid(FluidTypeHBM type) {
        if (type == null || !type.hasTrait(FT_Coolable.class)) return false;
        FT_Coolable trait = type.getTrait(FT_Coolable.class);
        if (trait.getEfficiency(CoolingType.HEATEXCHANGER) <= 0 || trait.coolsTo == null) return false;
        // Не уничтожаем накопленные жидкости при смене типа.
        if (tanks[0].getTankType() != type && tanks[0].getFill() > 0) return false;
        if (tanks[1].getTankType() != trait.coolsTo && tanks[1].getFill() > 0) return false;
        tanks[0].setType(type);
        tanks[1].setType(trait.coolsTo);
        setChanged();
        return true;
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        ItemStack identifier = items.getStackInSlot(0);
        if (identifier.getItem() instanceof IItemFluidIdentifier id) {
            FluidTypeHBM type = id.getType(level, worldPosition, identifier);
            if (type != tanks[0].getTankType()) selectFluid(type);
        }
        heatEnergy = (int) (heatEnergy * 0.999D);
        if (level.getGameTime() % tickDelay == 0) tryConvert();
        if (getBlockState().getBlock() instanceof HeaterHeatex block) {
            for (var port : block.getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING))) {
                trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
                if (tanks[1].getFill() > 0) tryProvide(tanks[1], level, port.pos(), port.dir());
            }
        }
        setChanged();
        networkPackNT(25);
    }

    private void tryConvert() {
        FluidTypeHBM type = tanks[0].getTankType();
        if (!type.hasTrait(FT_Coolable.class)) return;
        FT_Coolable trait = type.getTrait(FT_Coolable.class);
        double efficiency = trait.getEfficiency(CoolingType.HEATEXCHANGER);
        if (efficiency <= 0 || trait.amountReq <= 0 || trait.amountProduced <= 0
                || tanks[1].getTankType() != trait.coolsTo) return;
        int ops = Math.min(amountToCool, Math.min(tanks[0].getFill() / trait.amountReq,
                (CAPACITY - tanks[1].getFill()) / trait.amountProduced));
        double perOp = trait.heatEnergy * efficiency;
        if (perOp > 0) ops = Math.min(ops, (int) Math.min(Integer.MAX_VALUE, (Integer.MAX_VALUE - (double) heatEnergy) / perOp));
        if (ops <= 0) return;
        tanks[0].setFill(tanks[0].getFill() - ops * trait.amountReq);
        tanks[1].setFill(tanks[1].getFill() + ops * trait.amountProduced);
        heatEnergy += (int) (perOp * ops);
    }

    @Override public int getHeatStored() { return heatEnergy; }
    @Override public void useUpHeat(int heat) {
        heatEnergy = Math.max(0, heatEnergy - Math.max(0, heat));
        setChanged();
    }
    @Override public FluidTankHBM[] getAllTanks() { return tanks; }
    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{tanks[0]}; }
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tanks[1]}; }
    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) {
        Direction facing = getBlockState().getValue(BlockDummyable.FACING);
        return (dir == facing || dir == facing.getOpposite())
                && (type == tanks[0].getTankType() || type == tanks[1].getTankType());
    }
    @Override public Component getDisplayName() { return Component.translatable("container.heaterHeatex"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerHeaterHeatex(id, inv, this);
    }
    @Override public boolean hasPermission(Player player) {
        return player.containerMenu instanceof ContainerHeaterHeatex menu && menu.getHeater() == this
                && player.distanceToSqr(worldPosition.getX()+0.5, worldPosition.getY()+0.5, worldPosition.getZ()+0.5) <= 256;
    }
    @Override public void receiveControl(CompoundTag data) {
        if (data.contains("toCool")) amountToCool = Math.max(1, Math.min(CAPACITY, data.getInt("toCool")));
        if (data.contains("delay")) tickDelay = Math.max(1, data.getInt("delay"));
        setChanged();
    }
    @Override public CompoundTag getSettings(Level world, BlockPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("fluidID", new int[]{Fluids.getID(tanks[0].getTankType())});
        tag.putInt("toCool", amountToCool);
        tag.putInt("delay", tickDelay);
        return tag;
    }
    @Override public void pasteSettings(CompoundTag tag, int index, Level world, Player player, BlockPos pos) {
        int[] ids = tag.getIntArray("fluidID");
        if (index >= 0 && index < ids.length) selectFluid(Fluids.fromID(ids[index]));
        receiveControl(tag);
    }
    @Override public String[] getFunctionInfo() {
        return new String[]{PREFIX_VALUE+"hotfluid", PREFIX_VALUE+"coldfluid", PREFIX_VALUE+"heat"};
    }
    @Override public String provideRORValue(String name) {
        return switch (name) {
            case PREFIX_VALUE+"hotfluid" -> String.valueOf(tanks[0].getFill());
            case PREFIX_VALUE+"coldfluid" -> String.valueOf(tanks[1].getFill());
            case PREFIX_VALUE+"heat" -> String.valueOf(heatEnergy);
            default -> null;
        };
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        tanks[0].serialize(buf); tanks[1].serialize(buf);
        buf.writeInt(heatEnergy); buf.writeInt(amountToCool); buf.writeInt(tickDelay);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        tanks[0].deserialize(buf); tanks[1].deserialize(buf);
        heatEnergy = buf.readInt(); amountToCool = buf.readInt(); tickDelay = buf.readInt();
    }
    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("inventory"));
        tanks[0].readFromNBT(tag,"hot"); tanks[1].readFromNBT(tag,"cold");
        heatEnergy = Math.max(0,tag.getInt("heatEnergy"));
        if (tag.contains("toCool")) amountToCool = Math.max(1,Math.min(CAPACITY,tag.getInt("toCool")));
        if (tag.contains("delay")) tickDelay = Math.max(1,tag.getInt("delay"));
    }
    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory",items.serializeNBT());
        tanks[0].writeToNBT(tag,"hot"); tanks[1].writeToNBT(tag,"cold");
        tag.putInt("heatEnergy",heatEnergy); tag.putInt("toCool",amountToCool); tag.putInt("delay",tickDelay);
    }
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(cap,side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); itemCap.invalidate(); }
    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-1,0,-1),worldPosition.offset(2,1,2));
    }
}
