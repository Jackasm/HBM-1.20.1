package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.ModEntities;
import com.hbm.entity.mob.glyphid.EntityGlyphid;
import com.hbm.tileentity.block.TileEntityGlyphidSpawner;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * Точка спавна глифидов из улья: не первый воздух над спавнером, а место,
 * где есть опора и два свободных блока.
 *
 * <p>Симптом: глифиды появляются в щели внутри улья или грунта, не могут выйти
 * и погибают. Спавнер стоит внутри улья, поэтому поиск идёт вверх до вершины;
 * щель высотой в один блок (глифид как раз проходит по хитбоксу) отбрасывается.</p>
 */
public class GlyphidSpawnTestRunner extends TestRunner {

    private static final BlockPos BASE = new BlockPos(208, 200, 208);
    private static final BlockPos SPAWNER = BASE.offset(9, 0, 0);

    public GlyphidSpawnTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        prepare();

        BlockPos pocket = TileEntityGlyphidSpawner.findSpawnPos(
                level, BASE, BASE.getX(), BASE.getZ());
        BlockPos open = TileEntityGlyphidSpawner.findSpawnPos(
                level, BASE, BASE.getX() + 3, BASE.getZ());
        BlockPos unsupported = TileEntityGlyphidSpawner.findSpawnPos(
                level, BASE, BASE.getX() + 6, BASE.getZ());

        boolean ok = true;
        ok &= expect("one_block_pocket_skipped",
                pocket != null && pocket.getY() == BASE.getY() + 5);
        ok &= expect("open_surface_found",
                open != null && open.getY() == BASE.getY() + 2);
        ok &= expect("no_surface_no_spawn", unsupported == null);

        info("pocket", pocket);
        info("open", open);
        info("unsupported", unsupported);

        if (open != null) {
            EntityGlyphid glyphid = ModEntities.GLYPHID.get().create(level);
            glyphid.moveTo(open.getX() + 0.5, open.getY(), open.getZ() + 0.5, 0.0F, 0.0F);
            info("glyphid_box", glyphid.getBoundingBox());
            info("glyphid_can", glyphid.canSpawnHere(level));
            info("glyphid_rules", glyphid.checkSpawnRules(level, MobSpawnType.SPAWNER));
            info("glyphid_obstruction", glyphid.checkSpawnObstruction(level));
            info("difficulty", level.getDifficulty());
        }

        // Спавнер, накрытый плитой: точка спавна — над плитой, днём и при свете.
        // Несколько попыток: рой и гауссовы смещения случайны, одна попытка
        // может не дать ни одного удачного места.
        int spawned = 0;
        for (int attempt = 0; attempt < 8 && spawned == 0; attempt++) {
            level.setBlock(SPAWNER, Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(SPAWNER, ModBlocks.GLYPHID_SPAWNER.get().defaultBlockState(), 3);
            if (level.getBlockEntity(SPAWNER) instanceof TileEntityGlyphidSpawner spawner) {
                spawner.tick();
            }
            spawned = level.getEntitiesOfClass(EntityGlyphid.class,
                    new AABB(SPAWNER.getX() - 16, SPAWNER.getY() - 8, SPAWNER.getZ() - 16,
                            SPAWNER.getX() + 17, SPAWNER.getY() + 24, SPAWNER.getZ() + 17)).size();
        }
        ok &= expect("spawner_spawned", spawned > 0);
        info("spawned", spawned);

        metric("pocket_y", pocket == null ? -1 : pocket.getY());
        metric("open_y", open == null ? -1 : open.getY());
        metric("spawned", spawned);
        finish(ok);
        return true;
    }

    /**
     * Колонка A: камень 0..2, воздух 3, камень 4 (щель в один блок), воздух 5+.
     * Колонка B: камень 0..1, дальше открыто. Колонка C: опоры нет.
     */
    private void prepare() {
        for (int dx = -2; dx <= 9; dx++) {
            for (int dy = -1; dy <= 9; dy++) {
                for (int dz = -2; dz <= 3; dz++) {
                    level.setBlock(BASE.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        for (int dy = 0; dy <= 2; dy++) {
            level.setBlock(BASE.above(dy), Blocks.STONE.defaultBlockState(), 2);
        }
        level.setBlock(BASE.above(4), Blocks.STONE.defaultBlockState(), 2);

        level.setBlock(BASE.offset(3, 0, 0), Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(BASE.offset(3, 1, 0), Blocks.STONE.defaultBlockState(), 2);

        // Спавнер под каменной плитой: findSpawnPos обязан найти точку над ней.
        level.setBlock(SPAWNER, ModBlocks.GLYPHID_SPAWNER.get().defaultBlockState(), 3);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(SPAWNER.offset(dx, 2, dz), Blocks.STONE.defaultBlockState(), 2);
            }
        }
    }

    private boolean expect(String name, boolean pass) {
        check(name, pass);
        return pass;
    }
}
