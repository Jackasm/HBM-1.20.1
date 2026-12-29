package com.hbm.tileentity.deco;

import com.hbm.api.block.IToolable.ToolType;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

public class TileEntityDecoEmitter extends TileEntityLoadedBase {
    private static final int RANGE = 100;
    private int color, effect, beam;
    private float girth = 0.5F;

    public TileEntityDecoEmitter(BlockPos pos, BlockState state) {
        super(ModTileEntity.DECO_EMITTER.get(), pos, state);
    }

    public Direction direction() { return getBlockState().getValue(BlockStateProperties.FACING); }
    public int length() { return Math.max(0, beam - 1); }
    public float girth() { return girth; }
    public int effect() { return effect; }
    public int color() {
        return color == 0 ? Mth.hsvToRgb((level.getGameTime() % 50) / 50F, 0.5F, 0.25F) : color;
    }

    public void dye(int rgb) {
        color = rgb;
        sync();
    }

    public boolean adjust(ToolType tool) {
        if (tool != ToolType.SCREWDRIVER && tool != ToolType.DEFUSER && tool != ToolType.HAND_DRILL) return false;
        if (level.isClientSide) return true;
        switch (tool) {
            case SCREWDRIVER -> girth += 0.125F;
            case DEFUSER -> girth = Math.max(0.125F, girth - 0.125F);
            case HAND_DRILL -> effect = (effect + 1) % 5;
        }
        sync();
        return true;
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    public void tick() {
        long time = level.getGameTime();
        if (level.isClientSide) {
            if (effect == 4 && beam > 0 && time % 5 == 0) plasma(time);
        } else if (beam == 0 || time % 20 == 0) {
            scan();
        }
    }

    public void scan() {
        Direction dir = direction();
        int distance = 1;
        for (; distance < RANGE; distance++) {
            BlockPos pos = worldPosition.relative(dir, distance);
            if (!level.hasChunkAt(pos) || level.getBlockState(pos).isFaceSturdy(level, pos, dir.getOpposite())) break;
        }
        if (beam != distance) {
            beam = distance;
            sync();
        }
    }

    private void plasma(long time) {
        Direction dir = direction();
        BlockPos pos = worldPosition.relative(dir, (int) (time / 5 % beam));
        int rgb = color();
        CompoundTag tag = new CompoundTag();
        tag.putString("type", "plasmablast");
        tag.putDouble("posX", pos.getX() + 0.5);
        tag.putDouble("posY", pos.getY() + 0.5);
        tag.putDouble("posZ", pos.getZ() + 0.5);
        tag.putFloat("r", (rgb >> 16 & 255) / 256F);
        tag.putFloat("g", (rgb >> 8 & 255) / 256F);
        tag.putFloat("b", (rgb & 255) / 256F);
        tag.putFloat("scale", girth * 5);
        tag.putFloat("pitch", -90F * (dir.getStepX() + dir.getStepZ()));
        tag.putFloat("yaw", 90F * Math.abs(dir.getStepX()));
        MainRegistry.proxy.effectNT(tag);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("color", color);
        tag.putFloat("girth", girth);
        tag.putInt("effect", effect);
    }

    @Override public CompoundTag getUpdateTag() {
        CompoundTag tag = saveWithoutMetadata();
        tag.putInt("beam", beam);
        return tag;
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        color = tag.getInt("color") & 0xFFFFFF;
        girth = tag.contains("girth") ? Math.max(0.125F, tag.getFloat("girth")) : 0.5F;
        effect = Mth.clamp(tag.getInt("effect"), 0, 4);
        beam = Mth.clamp(tag.getInt("beam"), 0, RANGE);
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).minmax(new AABB(worldPosition.relative(direction(), length()))).inflate(girth * 3);
    }
}
