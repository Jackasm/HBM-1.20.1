package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockSlag;
import com.hbm.entity.ModEntities;
import com.hbm.entity.mob.EntityCreeperVolatile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.ExplosionEvent;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public final class VolatileCreeperTestRunner extends TestRunner {
    public VolatileCreeperTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        BlockPos center = new BlockPos(8, 290, 8);
        clearArea(center, 8, 8, 8);
        BlockPos inner = center.below();
        BlockPos rim = center.offset(7, -1, 0);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -1, -6), center.offset(7, -1, 6))) {
            level.setBlockAndUpdate(pos, Blocks.OAK_PLANKS.defaultBlockState());
        }

        var victim = new Zombie(EntityType.ZOMBIE, level) {
            @Override
            public void die(DamageSource source) {
                super.die(source);
                spawnAtLocation(new ItemStack(Items.DIAMOND, 7));
            }
        };
        victim.setHealth(1);
        victim.moveTo(8.5, 293, 8.5);
        level.addFreshEntity(victim);
        var outsideBlast = new ItemEntity(level, 14.5, 294, 14.5, new ItemStack(Items.EMERALD));
        level.addFreshEntity(outsideBlast);

        var creeper = ModEntities.CREEPER_VOLATILE.get().create(level);
        creeper.moveTo(8.5, 290.5, 8.5);
        creeper.setNoGravity(true);
        creeper.setNoAi(true);
        level.addFreshEntity(creeper);
        AtomicInteger detonations = new AtomicInteger();
        Consumer<ExplosionEvent.Detonate> listener = event -> {
            if (event.getExplosion().getDirectSourceEntity() instanceof EntityCreeperVolatile) detonations.incrementAndGet();
        };
        var griefing = level.getGameRules().getRule(GameRules.RULE_MOBGRIEFING);
        boolean previousGriefing = griefing.get();
        MinecraftForge.EVENT_BUS.addListener(listener);
        try {
            griefing.set(true, server);
            ignite(creeper);
            check("one_detonation", detonations.get() == 1 && creeper.isRemoved());
            check("victim_killed", victim.isDeadOrDying());
            var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(center).inflate(10));
            check("death_drops_survive", drops.stream().anyMatch(item -> item.getItem().is(Items.DIAMOND)
                    && item.getItem().getCount() == 7));
            check("loose_item_outside_blast_survives", outsideBlast.isAlive());
            check("crater_center_is_air", level.getBlockState(inner).isAir());
            check("broken_slag_at_rim", level.getBlockState(rim).is(ModBlocks.BLOCK_SLAG.get())
                    && level.getBlockState(rim).getValue(BlockSlag.META) == 1);
            check("blocks_drop_items", drops.stream().anyMatch(item -> item.getItem().is(Items.OAK_PLANKS)));

            level.setBlockAndUpdate(inner, Blocks.OAK_PLANKS.defaultBlockState());
            var noGrief = ModEntities.CREEPER_VOLATILE.get().create(level);
            noGrief.moveTo(8.5, 290.5, 8.5);
            noGrief.setNoGravity(true);
            noGrief.setNoAi(true);
            level.addFreshEntity(noGrief);
            griefing.set(false, server);
            ignite(noGrief);
            check("mob_griefing_off_keeps_blocks", detonations.get() == 2 && level.getBlockState(inner).is(Blocks.OAK_PLANKS));
        } finally {
            MinecraftForge.EVENT_BUS.unregister(listener);
            griefing.set(previousGriefing, server);
        }
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }

    private static void ignite(EntityCreeperVolatile creeper) {
        creeper.ignite();
        for (int i = 0; i < 40 && !creeper.isRemoved(); i++) creeper.tick();
    }
}
