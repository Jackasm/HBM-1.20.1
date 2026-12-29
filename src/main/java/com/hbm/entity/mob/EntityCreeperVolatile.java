package com.hbm.entity.mob;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockSlag;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.*;
import com.hbm.items.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class EntityCreeperVolatile extends Creeper {

    public EntityCreeperVolatile(EntityType<? extends Creeper> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Creeper.createAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    public boolean checkSpawnObstruction(@NotNull LevelReader level) {
        BlockPos pos = this.blockPosition();
        BlockState below = level.getBlockState(pos.below());
        BlockState current = level.getBlockState(pos);
        BlockState above = level.getBlockState(pos.above());

        if (this.getY() > 40 || !this.level().dimension().equals(Level.OVERWORLD)) return false;
        if (current.liquid() || below.liquid() || above.liquid()) return false;
        if (!below.isSolid()) return false;
        if (!current.isAir()) return false;
        if (!above.isAir()) return false;
        return level.getBlockState(pos.above(2)).isAir();
    }

    @Override
    public void die(@NotNull DamageSource source) {
        super.die(source);
        this.spawnAtLocation(new ItemStack(ModItems.SULFUR.get(), 2 + random.nextInt(3)));
        this.spawnAtLocation(new ItemStack(ModItems.STICK_TNT.get(), 1 + random.nextInt(2)));
    }

    public void explodeVolatile() {
        if (level().isClientSide || isRemoved()) return;

        boolean griefing = level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        boolean powered = isPowered();
        discard();

        var explosion = new ExplosionVNT(level(), getX(), getY(), getZ(), powered ? 14 : 7, this);
        if (griefing) {
            explosion.setBlockAllocator(new BlockAllocatorBulkie(60, powered ? 32 : 16));
            var slag = ModBlocks.BLOCK_SLAG.get().defaultBlockState().setValue(BlockSlag.META, 1);
            explosion.setBlockProcessor(new BlockProcessorStandard()
                    .withBlockEffect(BlockMutatorBulkie.atCraterRim(slag)));
        }
        explosion.setEntityProcessor(new EntityProcessorStandard().withRangeMod(0.5F).withBlockExposure());
        explosion.setPlayerProcessor((vnt, world, x, y, z, players) ->
                players.keySet().forEach(player -> player.hurtMarked = true));
        explosion.setSFX(new ExplosionEffectStandard(), (vnt, world, x, y, z, size) -> {
            if (world instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0, 0, 0, 0);
            }
        });
        explosion.explodeWithProcessors();
    }
}
