package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModArmorItems;
import com.hbm.items.armor.ArmorNo9;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;

public class TemporaryLightTestRunner extends TestRunner {
    private final BlockPos pos;

    public TemporaryLightTestRunner(ServerLevel level, String scenarioName) {
        super(level, scenarioName);
        pos = new net.minecraft.world.level.ChunkPos(level.getSharedSpawnPos()).getMiddleBlockPosition(280);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount == 0 && level.getGameTime() % ArmorNo9.MOB_LIGHT_INTERVAL != 0) return false;
        if (++tickCount == 1) {
            clearArea(pos, 2, 2, 2);
            Zombie mob = new Zombie(level);
            mob.moveTo(pos.getX() + 0.5, pos.getY() - 1, pos.getZ() + 0.1, 0, 0);
            ArmorNo9.handleMobLight(level, mob, ModArmorItems.NO9.get().getDefaultInstance(), level.getGameTime());
            check("mob_light", level.getBlockState(pos).is(ModBlocks.TEMPORARY_LIGHT.get()));
            level.setBlockAndUpdate(pos.east(), ModBlocks.TEMPORARY_LIGHT.get().defaultBlockState());
            level.setBlockAndUpdate(pos.west(), Blocks.LIGHT.defaultBlockState());
        }
        if (tickCount == 26) {
            check("orphan_removed", level.isEmptyBlock(pos.east()));
            check("active_preserved", level.getBlockState(pos).is(ModBlocks.TEMPORARY_LIGHT.get()));
        }
        if (tickCount < 55) return false;
        check("expired_removed", level.isEmptyBlock(pos));
        check("vanilla_preserved", level.getBlockState(pos.west()).is(Blocks.LIGHT));
        var source = server.createCommandSourceStack().withLevel(level).withPosition(pos.getCenter());
        var commands = server.getCommands().getDispatcher();
        try {
            check("preview", commands.execute("hbm legacy_light 0", source) >= 1 && level.getBlockState(pos.west()).is(Blocks.LIGHT));
            check("remove", commands.execute("hbm legacy_light 0 remove", source) >= 1 && level.isEmptyBlock(pos.west()));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException ex) {
            check("command", false);
        }
        clearArea(pos, 2, 2, 2);
        finish(checks.stream().allMatch(result -> result.pass));
        return true;
    }
}
