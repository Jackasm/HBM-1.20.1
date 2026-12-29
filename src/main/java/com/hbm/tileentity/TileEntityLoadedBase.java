package com.hbm.tileentity;

import com.hbm.api.tile.ILoadedTile;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.MultiblockUtil;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.client.BufPacket;
import com.hbm.sound.AudioWrapper;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

public class TileEntityLoadedBase extends BlockEntity implements ILoadedTile, IBufPacketReceiver {

    public boolean isLoaded = true;
    public boolean muffled = false;
    public boolean tilted;
    private int tiltBlocksChecked, tiltBlocksValid;

    public enum TiltType { UNAVOIDABLE, CONFIG }

    public void checkTilt(TiltType cfg, boolean extraHeavy) {
        if (level == null || level.isClientSide) return;
        boolean enabled = cfg == TiltType.UNAVOIDABLE ||
                com.hbm.config.GeneralConfig.enableMachineGravity.get() ||
                (com.hbm.config.GeneralConfig.ENABLE_528 && com.hbm.config.GeneralConfig.enable528MachineGravity.get());
        if (!enabled || getFloorCount() <= 0) { tilted = false; return; }
        if ((level.getGameTime() + worldPosition.asLong()) % 20 != 0) return;
        if (tiltBlocksChecked >= getFloorCount()) {
            boolean next = tiltBlocksValid < tiltBlocksChecked * 0.95;
            if (next && !tilted) {
                level.playSound(null, worldPosition, com.hbm.sound.ModSounds.METAL_IMPACT.get(), net.minecraft.sounds.SoundSource.BLOCKS, 3F, 1F);
            }
            tilted = next;
            setChanged();
            tiltBlocksChecked = tiltBlocksValid = 0;
        }
        BlockPos pos = getFloorPosFromIndex(tiltBlocksChecked);
        if (pos == null || !level.hasChunkAt(pos)) return;
        var ground = level.getBlockState(pos);
        tiltBlocksChecked++;
        if (!ground.isFaceSturdy(level, pos, Direction.UP)) return;
        if (ground.is(net.minecraft.tags.BlockTags.SAND)) return;
        if (extraHeavy) {
            if (!ground.isSolidRender(level, pos) || ground.is(net.minecraft.tags.BlockTags.WOOL) || ground.is(net.minecraft.tags.BlockTags.DIRT)) return;
            if (ground.getBlock().getExplosionResistance() < net.minecraft.world.level.block.Blocks.STONE.getExplosionResistance()) return;
        } else {
            if (ground.is(com.hbm.blocks.ModBlocks.DIRT_DEAD.get()) || ground.is(com.hbm.blocks.ModBlocks.DIRT_OILY.get()) || ground.is(com.hbm.blocks.ModBlocks.STONE_CRACKED.get())) return;
        }
        tiltBlocksValid++;
    }

    public int getFloorCount() { return 0; }
    public BlockPos getFloorPosFromIndex(int index) { return null; }
    public BlockPos standardFloor3x3(int index) { return worldPosition.offset(-1 + index / 2 * 2, -1, -1 + index % 2 * 2); }
    public BlockPos standardFloor5x5(int index) { return worldPosition.offset(-2 + index / 3 * 2, -1, -2 + index % 3 * 2); }
    public BlockPos standardFloor7x7(int index) { return worldPosition.offset(-3 + index / 4 * 2, -1, -3 + index % 4 * 2); }


    public TileEntityLoadedBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean isLoaded() {
        return isLoaded;
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        this.isLoaded = false;
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.isLoaded = false;
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        this.isLoaded = true;
    }

    @OnlyIn(Dist.CLIENT)
    public AudioWrapper createAudioLoop() {
        return null;
    }

    @OnlyIn(Dist.CLIENT)
    public AudioWrapper rebootAudio(AudioWrapper wrapper) {
        if (wrapper != null) {
            wrapper.stopSound();
        }
        AudioWrapper audio = createAudioLoop();
        if (audio != null) {
            audio.startSound();
        }
        return audio;
    }

    @Override
    public void load(@NotNull CompoundTag nbt) {
        super.load(nbt);
        this.muffled = nbt.getBoolean("muffled");
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.putBoolean("muffled", muffled);
    }

    public float getVolume(float baseVolume) {
        return muffled ? baseVolume * 0.1F : baseVolume;
    }

    private ByteBuf lastPackedBuf;

    @Override
    public void serialize(ByteBuf buf) {
        buf.writeBoolean(muffled);
        buf.writeBoolean(tilted);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        this.muffled = buf.readBoolean();
        this.tilted = buf.readBoolean();
    }

    /**
     * Sends a sync packet that uses ByteBuf for efficient information-cramming
     */
    public void networkPackNT(int range) {
        if (level == null || level.isClientSide) return;

        ByteBuf buf = Unpooled.buffer();
        this.serialize(buf);

        boolean shouldSend = !buf.equals(lastPackedBuf) || level.getGameTime() % 20 == 0;

        if (shouldSend) {
            this.lastPackedBuf = buf.copy();

            BufPacket packet = new BufPacket(worldPosition, this);
            PacketDispatcher.sendToAllAround(packet, level, worldPosition, range);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) {
            this.load(pkt.getTag());
        }
    }

    @Override
    public AABB getRenderBoundingBox() {
        if (level != null && level.getBlockState(worldPosition).getBlock() instanceof BlockDummyable dummy) {
            // Если это core-блок, возвращаем большой бокс
            if (dummy.isCore(level.getBlockState(worldPosition))) {
                int[] dim = dummy.getDimensions();
                Direction facing = level.getBlockState(worldPosition).getValue(BlockDummyable.FACING);
                int[] rot = MultiblockUtil.rotate(dim, facing);

                double minX = worldPosition.getX() - rot[4];
                double minY = worldPosition.getY() - rot[1];
                double minZ = worldPosition.getZ() - rot[2];
                double maxX = worldPosition.getX() + rot[5] + 1;
                double maxY = worldPosition.getY() + rot[0] + 1;
                double maxZ = worldPosition.getZ() + rot[3] + 1;

                return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
            }
        }
        return super.getRenderBoundingBox();
    }
}