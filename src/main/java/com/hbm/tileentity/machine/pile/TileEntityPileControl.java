package com.hbm.tileentity.machine.pile;

import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.blocks.machine.pile.PileChannelType;
import com.hbm.tileentity.ModTileEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/** Управляющий привод: полный ход занимает 60 игровых тиков. */
public class TileEntityPileControl extends TileEntityPileDeviceBase implements IRORInteractive {
    public static final double SPEED = 1.0 / 60.0;
    public double extraction, lastExtraction;
    private double target;
    private double syncExtraction;
    private int interpolationTicks;
    private boolean wasRedstone;

    public TileEntityPileControl(BlockPos pos, BlockState state) {
        super(ModTileEntity.PILE_MK2_CONTROL.get(), pos, state);
    }

    @Override public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            lastExtraction = extraction;
            if (interpolationTicks > 0) extraction += (syncExtraction - extraction) / interpolationTicks--;
            else extraction = syncExtraction;
            return;
        }
        Connection connection = connect(PileChannelType.CONTROL);
        if (connection != null) {
            connection.channel().setControl(extraction);
            connection.core().setChanged();
            double next = extraction + Mth.clamp(target - extraction, -SPEED, SPEED);
            if (next != extraction) { extraction = next; setChanged(); }
        }
        boolean powered = redstone();
        if (powered != wasRedstone) {
            setTarget(powered ? 1 : 0);
            wasRedstone = powered;
            setChanged();
        }
        networkPackNT(100);
    }

    public void setTarget(double value) {
        if (level != null && level.isClientSide || !Double.isFinite(value)) return;
        double next = Mth.clamp(value, 0, 1);
        if (next != target) { target = next; setChanged(); }
    }

    @Override public String[] getFunctionInfo() {
        return new String[]{"FUN:setrods!percent", "FUN:extendrods!percent"};
    }

    @Override public String runRORFunction(String name, String[] params) {
        if (params == null || params.length == 0 || params[0] == null) return null;
        if ("FUN:setrods".equals(name)) setTarget(IRORInteractive.parseInt(params[0], 0, 100) / 100D);
        if ("FUN:extendrods".equals(name)) setTarget(target + IRORInteractive.parseInt(params[0], -100, 100) / 100D);
        return null;
    }

    @Override public void serialize(ByteBuf buf) { super.serialize(buf); buf.writeDouble(extraction); }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        double next = Mth.clamp(buf.readDouble(), 0, 1);
        if (Double.isFinite(next) && next != syncExtraction) {
            syncExtraction = next;
            interpolationTicks = 2;
        }
    }

    public double getExtraction(float partialTick) {
        return Mth.lerp(partialTick, lastExtraction, extraction);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putDouble("Extraction", extraction);
        tag.putDouble("Target", target);
        tag.putBoolean("WasRedstone", wasRedstone);
    }

    private static double readFraction(CompoundTag tag, String key) {
        double value = tag.getDouble(key);
        return Double.isFinite(value) ? Mth.clamp(value, 0, 1) : 0;
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        extraction = readFraction(tag, "Extraction");
        target = readFraction(tag, "Target");
        syncExtraction = lastExtraction = extraction;
        wasRedstone = tag.getBoolean("WasRedstone");
    }
}
