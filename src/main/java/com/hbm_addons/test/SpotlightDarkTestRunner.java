package com.hbm_addons.test;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.blocks.machine.BlockSpotlight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LightLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * #460: датчик освещённости у ламп.
 *
 * Открытая лампа днём не горит, ночью горит; лампа под крышей горит и днём;
 * ручной режим (AUTO=false) игнорирует датчик. Проверяется и свет, и состояние.
 */
public final class SpotlightDarkTestRunner extends TestRunner {

    private static final int Y = 250;
    private static final BlockPos OPEN = new BlockPos(10, Y, 10);
    private static final BlockPos ROOFED = new BlockPos(40, Y, 10);

    private int stage;
    private int ticks;

    public SpotlightDarkTestRunner(ServerLevel level, String scenarioName) {
        super(level, scenarioName);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        switch (stage) {
            case 0 -> {
                server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
                build();
                stage = 1;
            }
            case 1 -> {
                if (!wait(11)) return false;
                level.setDayTime(6000L);
                level.updateSkyBrightness();
                stage = 2;
            }
            case 2 -> {
                if (!wait(120)) return false;
                check("day_open_off", !isLit(OPEN));
                check("day_roofed_on", isLit(ROOFED));
                check("day_roofed_light", lightAt(ROOFED) == 15);
                level.setDayTime(18000L);
                level.updateSkyBrightness();
                stage = 3;
            }
            case 3 -> {
                if (!wait(120)) return false;
                check("night_open_on", isLit(OPEN));
                check("night_open_light", lightAt(OPEN) == 15);
                level.setDayTime(6000L);
                level.updateSkyBrightness();
                stage = 4;
            }
            case 4 -> {
                if (!wait(120)) return false;
                check("day_again_off", !isLit(OPEN));
                level.setDayTime(13000L);
                level.updateSkyBrightness();
                stage = 5;
            }
            case 5 -> {
                // 13000 — сумерки: darken 6, небо 9. Лампа должна уже гореть, а не ждать 14000.
                if (!wait(120)) return false;
                check("dusk_on", isLit(OPEN));
                check("dusk_light", lightAt(OPEN) == 15);
                BlockState manual = level.getBlockState(OPEN).setValue(BlockSpotlight.AUTO, false);
                level.setBlock(OPEN, manual, 3);
                stage = 6;
            }
            case 6 -> {
                if (!wait(20)) return false;
                check("manual_always_on", isLit(OPEN));
                screw();                     // отвёртка: обратно на датчик
                level.setDayTime(6000L);
                level.updateSkyBrightness();
                stage = 7;
            }
            case 7 -> {
                if (!wait(120)) return false;
                check("screw_auto_day_off", !isLit(OPEN));
                screw();                     // отвёртка: снова ручной режим
                stage = 8;
            }
            case 8 -> {
                if (!wait(20)) return false;
                check("screw_manual_on", isLit(OPEN));
                List<Component> tooltip = new ItemStack(ModItems.SPOTLIGHT_INCANDESCENT_ITEM.get())
                        .getTooltipLines(null, TooltipFlag.Default.NORMAL);
                check("tooltip_screwdriver", tooltip.stream()
                        .anyMatch(line -> line.getString().contains("Screwdriver")));
                for (long time : new long[]{12000L, 12600L, 13000L, 13200L, 13400L, 13600L, 14000L, 22600L, 23000L, 23400L}) {
                    level.setDayTime(time);
                    level.updateSkyBrightness();
                    metric("darken_" + time, level.getSkyDarken());
                }
                checkExtensionsOff();
                finish(checks.stream().allMatch(c -> c.pass));
                return true;
            }
            default -> {
                return true;
            }
        }
        return false;
    }

    private void checkExtensionsOff() {
        var lamp = (BlockSpotlight) ModBlocks.SPOTLIGHT_INCANDESCENT.get();
        boolean old = com.hbm_addons.config.AddonConfig.enableSpotlightExtensions;
        try {
            level.setDayTime(6000L);
            level.updateSkyBrightness();
            level.setBlock(OPEN, level.getBlockState(OPEN).setValue(BlockSpotlight.AUTO, true)
                    .setValue(BlockSpotlight.DARK, false), 3);
            com.hbm_addons.config.AddonConfig.enableSpotlightExtensions = false;
            lamp.tick(level.getBlockState(OPEN), level, OPEN, level.getRandom());
            check("extensions_off_base_light", isLit(OPEN));
            check("extensions_off_keeps_auto_setting", level.getBlockState(OPEN).getValue(BlockSpotlight.AUTO));
            check("extensions_off_screwdriver", !lamp.onScrew(level, null, OPEN, Direction.UP,
                    0F, 0F, 0F, IToolable.ToolType.SCREWDRIVER));
            check("extensions_off_original_beam",
                    level.getBlockState(OPEN.above()).is(ModBlocks.SPOTLIGHT_BEAM.get()));
            com.hbm_addons.config.AddonConfig.enableSpotlightExtensions = true;
            lamp.tick(level.getBlockState(OPEN), level, OPEN, level.getRandom());
            check("extensions_on_restores_auto", !isLit(OPEN));
            check("extensions_on_removes_old_beam",
                    !level.getBlockState(OPEN.above()).is(ModBlocks.SPOTLIGHT_BEAM.get()));
        } finally {
            com.hbm_addons.config.AddonConfig.enableSpotlightExtensions = old;
        }
    }

    private void screw() {
        var lamp = (BlockSpotlight) ModBlocks.SPOTLIGHT_INCANDESCENT.get();
        lamp.onScrew(level, null, OPEN, Direction.UP, 0F, 0F, 0F, IToolable.ToolType.SCREWDRIVER);
    }

    private boolean wait(int target) {
        if (++ticks < target) return false;
        ticks = 0;
        return true;
    }

    private void build() {
        level.setBlock(OPEN.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(OPEN, lamp(Direction.DOWN), 3);

        // Комната 3x3x3 вокруг лампы: пол, потолок и стены глухие.
        for (int x = ROOFED.getX() - 1; x <= ROOFED.getX() + 1; x++) {
            for (int y = ROOFED.getY() - 1; y <= ROOFED.getY() + 2; y++) {
                for (int z = ROOFED.getZ() - 1; z <= ROOFED.getZ() + 1; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    boolean shell = x != ROOFED.getX() || z != ROOFED.getZ();
                    if (y == ROOFED.getY() - 1 || y == ROOFED.getY() + 2 || shell) {
                        level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
                    }
                }
            }
        }
        level.setBlock(ROOFED.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(ROOFED, lamp(Direction.DOWN), 3);
        metric("open_sky_day", skyAt(OPEN));
        metric("roofed_sky", skyAt(ROOFED));
    }

    private BlockState lamp(Direction facing) {
        var block = (BlockSpotlight) ModBlocks.SPOTLIGHT_INCANDESCENT.get();
        return block.defaultBlockState()
                .setValue(BlockSpotlight.FACING, facing)
                .setValue(BlockSpotlight.POWERED, false)
                .setValue(BlockSpotlight.BROKEN, false);
    }

    private boolean isLit(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(ModBlocks.SPOTLIGHT_INCANDESCENT.get()) && state.getLightEmission(level, pos) > 0;
    }

    private int lightAt(BlockPos pos) {
        return level.getBrightness(LightLayer.BLOCK, pos);
    }

    private int skyAt(BlockPos pos) {
        return level.getBrightness(LightLayer.SKY, pos.relative(Direction.UP));
    }
}
