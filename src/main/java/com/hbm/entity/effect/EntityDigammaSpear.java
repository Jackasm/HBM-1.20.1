package com.hbm.entity.effect;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.ExplosionVNT.ExAttrib;
import com.hbm.explosion.vanillant.interfaces.IBlockMutator;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.client.AuxParticlePacketNT;
import com.hbm.sound.ModSounds;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.network.NetworkHooks;

public final class EntityDigammaSpear extends Entity {
    private int groundedTicks;

    public EntityDigammaSpear(EntityType<? extends EntityDigammaSpear> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (getY() <= level.getMinBuildHeight() || !level.isEmptyBlock(blockPosition().below())) {
            if (++groundedTicks > 100) discharge(level);
            return;
        }

        groundedTicks = 0;
        setPos(getX(), getY() - 0.2, getZ());
        double x = getX() + random.nextGaussian() * 25;
        double z = getZ() + random.nextGaussian() * 25;
        BlockPos target = BlockPos.containing(x, getY(), z);
        if (level.hasChunkAt(target)) {
            double y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, target.getX(), target.getZ()) + 2;
            boolean circuit = target.distToLowCornerSqr(getX(), target.getY(), getZ()) < 400;
            var explosion = new ExplosionVNT(level, x, y, z, 7.5F, this).makeStandard()
                    .addAllAttrib(ExAttrib.NOHURT, ExAttrib.NOPARTICLE, ExAttrib.NOSOUND);
            explosion.setBlockProcessor(new BlockProcessorStandard().setNoDrop()
                    .withBlockEffect(new DigammaConversion(circuit)));
            explosion.explodeWithProcessors();
        }

        for (var player : level.players()) {
            ContaminationUtil.contaminate(player, HazardType.DIGAMMA, ContaminationType.DIGAMMA, 0.05F);
        }
        double surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPosition().getX(), blockPosition().getZ());
        smoke(level, surface + 2, 5);
    }

    private void discharge(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living) {
                ContaminationUtil.contaminate(living, HazardType.DIGAMMA, ContaminationType.DIGAMMA2, 10F);
            }
        }
        level.playSound(null, blockPosition(), ModSounds.RBMK_DIGAMMA_FLASH.get(), SoundSource.BLOCKS, 25000F, 1F);
        smoke(level, getY() + 7, 100);
        discard();
    }

    private void smoke(ServerLevel level, double y, int count) {
        var tag = new CompoundTag();
        tag.putString("type", "smoke");
        tag.putString("mode", "radialDigamma");
        tag.putInt("count", count);
        tag.putDouble("posX", getX());
        tag.putDouble("posY", y);
        tag.putDouble("posZ", getZ());
        PacketDispatcher.sendToAllAround(new AuxParticlePacketNT(tag, getX(), y, getZ()),
                level, BlockPos.containing(getX(), y, getZ()), 160);
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        groundedTicks = Math.max(0, tag.getInt("GroundedTicks"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("GroundedTicks", groundedTicks);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    private record DigammaConversion(boolean circuit) implements IBlockMutator {
        @Override
        public void mutatePre(ExplosionVNT explosion, Block block, int meta, BlockPos pos) {}

        @Override
        public void mutatePre(ExplosionVNT explosion, BlockState state, BlockPos pos) {
            Level level = explosion.world;
            if (!level.isEmptyBlock(pos) || !state.isCollisionShapeFullBlock(level, pos)) return;
            boolean xLine = pos.getX() % 3 == 0;
            boolean zLine = pos.getZ() % 3 == 0;
            if (circuit && ((xLine && zLine) || ((xLine || zLine) && level.random.nextBoolean()))) {
                level.setBlockAndUpdate(pos, ModBlocks.PRIBRIS_DIGAMMA.get().defaultBlockState());
            } else {
                level.setBlockAndUpdate(pos, ModBlocks.ASH_DIGAMMA.get().defaultBlockState());
                if (level.random.nextInt(5) == 0 && level.isEmptyBlock(pos.above())) {
                    level.setBlockAndUpdate(pos.above(), ModBlocks.FIRE_DIGAMMA.get().defaultBlockState());
                }
            }
        }

        @Override
        public void mutatePost(ExplosionVNT explosion, BlockPos pos) {}
    }
}