package com.hbm.inventory.container;

import com.hbm.blocks.machine.MachinePWRController;
import com.hbm.tileentity.machine.pwr.PWRStructure;
import com.hbm.tileentity.machine.pwr.TileEntityPWRController;
import com.hbm.tileentity.machine.pwr.TileEntityPWRPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

/** Снимок только одной игровой структуры; передаётся запросившему игроку, без глобального буфера. */
public record PWRPrintData(BlockPos controller, Direction direction, Map<BlockPos, BlockState> cells) {
    public static final int MAX_PACKET = 30_000;

    public PWRPrintData {
        cells = Map.copyOf(cells);
    }

    public static PWRPrintData capture(TileEntityPWRController core) {
        Level level = core.getLevel();
        if (level == null || !core.isFullyLoaded()) return null;
        Map<BlockPos, BlockState> data = new LinkedHashMap<>();
        BlockPos pos = core.getBlockPos();
        data.put(pos, core.getBlockState());
        for (BlockPos partPos : core.getParts()) {
            if (!level.hasChunkAt(partPos)
                    || !(level.getBlockEntity(partPos) instanceof TileEntityPWRPart part)
                    || part.findCore() != core || part.getOriginal() == null) return null;
            data.put(partPos, part.getOriginal());
        }
        return new PWRPrintData(pos, core.getBlockState().getValue(MachinePWRController.FACING).getOpposite(), data);
    }

    public byte[] encode() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(new DeflaterOutputStream(bytes))) {
            out.writeLong(controller.asLong());
            out.writeByte(direction.ordinal());
            out.writeShort(cells.size());
            for (var entry : cells.entrySet()) {
                out.writeLong(entry.getKey().asLong());
                out.writeInt(Block.getId(entry.getValue()));
            }
        }
        if (bytes.size() > MAX_PACKET) throw new IOException("PWR print data too large");
        return bytes.toByteArray();
    }

    public static PWRPrintData read(FriendlyByteBuf buf) {
        byte[] bytes = buf.readByteArray(MAX_PACKET);
        try (DataInputStream in = new DataInputStream(new InflaterInputStream(new ByteArrayInputStream(bytes)))) {
            BlockPos core = BlockPos.of(in.readLong());
            int dir = in.readUnsignedByte();
            int size = in.readUnsignedShort();
            if (dir >= Direction.values().length || size < 1 || size > PWRStructure.MAX_PARTS)
                throw new IOException("Invalid PWR print header");
            Direction direction = Direction.values()[dir];
            if (!direction.getAxis().isHorizontal()) throw new IOException("Invalid PWR direction");
            Map<BlockPos, BlockState> entries = new LinkedHashMap<>();
            for (int i = 0; i < size; i++) {
                BlockPos pos = BlockPos.of(in.readLong());
                BlockState state = Block.stateById(in.readInt());
                if (entries.put(pos, state) != null || state.isAir()) throw new IOException("Invalid PWR cell");
            }
            if (!entries.containsKey(core) || in.read() != -1) throw new IOException("Invalid PWR snapshot");
            return new PWRPrintData(core, direction, entries);
        } catch (IOException ex) {
            throw new IllegalArgumentException("Invalid PWR print data", ex);
        }
    }
}
