package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.ModEntities;
import com.hbm.entity.mob.EntityCyberCrab;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

public final class MeteorCrabTestRunner extends TestRunner {
    public MeteorCrabTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        boolean cyber = checkEgg("cyber_crab", ModItems.CYBER_CRAB_SPAWN_EGG.get(), ModEntities.CYBER_CRAB.get());
        boolean tesla = checkEgg("tesla_crab", ModItems.TESLA_CRAB_SPAWN_EGG.get(), ModEntities.TESLA_CRAB.get());
        boolean taint = checkEgg("taint_crab", ModItems.TAINT_CRAB_SPAWN_EGG.get(), ModEntities.TAINT_CRAB.get());
        var state = ModBlocks.METEOR_SPAWNER.get().defaultBlockState();
        var spawner = ModTileEntity.METEOR_SPAWNER.get().create(BlockPos.ZERO, state);
        boolean validSpawner = ModTileEntity.METEOR_SPAWNER.get().isValid(state) && spawner != null
                && spawner.getType() == ModTileEntity.METEOR_SPAWNER.get();
        check("meteor_spawner_block_entity", validSpawner);
        finish(cyber && tesla && taint && validSpawner);
        return true;
    }

    private boolean checkEgg(String name, Item item, EntityType<? extends EntityCyberCrab> expected) {
        boolean matches = item instanceof SpawnEggItem egg
                && egg.getType(new ItemStack(item).getTag()) == expected;
        check(name + "_egg_type", matches);
        EntityCyberCrab crab = expected.create(level);
        boolean created = crab != null && crab.getMaxHealth() > 0;
        check(name + "_entity", created);
        return matches && created;
    }
}
