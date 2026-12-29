package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.BlockSpotlight;
import com.hbm.items.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * #460: логика светильников и цветных ламп на выделенном сервере.
 *
 * Картинку стенд не судит: цветное поле, модели и шейдеры проверяет клиентский
 * стенд {@link SpotlightClientStand}. Здесь — состояния блоков, лучи, свет,
 * препятствия, выключение, демонтаж, рецепты и сохранение в мире.
 */
public final class SpotlightTestRunner extends TestRunner {

    /** Высота сцены: строим в воздухе, чтобы не зависеть от рельефа. */
    private static final int Y = 100;

    private int stage = 0;
    private int stageTicks = 0;
    private MinecraftServer server;

    public SpotlightTestRunner(net.minecraft.server.level.ServerLevel level, String scenarioName) {
        super(level, scenarioName);
    }

    private static BlockState lamp(BlockSpotlight block, Direction facing) {
        return block.defaultBlockState()
                .setValue(BlockSpotlight.FACING, facing)
                .setValue(BlockSpotlight.POWERED, false)
                .setValue(BlockSpotlight.BROKEN, false)
                .setValue(BlockSpotlight.AUTO, false);
    }

    /** Ждёт указанное число тиков; возвращает true, когда пауза кончилась. */
    private boolean waitTicks(int ticks) {
        if (++stageTicks < ticks) return false;
        stageTicks = 0;
        return true;
    }

    @Override
    public boolean tick(MinecraftServer server) {
        this.server = server;
        switch (stage) {
            case 0 -> {
                level.setDayTime(18000L);
                level.updateSkyBrightness();
                server.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, server);
                buildIncandescent();
                stage = 1;
            }
            case 1 -> {
                if (!waitTicks(15)) return false;
                checkIncandescent();
                buildFluorescent();
                stage = 2;
            }
            case 2 -> {
                if (!waitTicks(15)) return false;
                checkFluorescent();
                buildHalogen();
                stage = 3;
            }
            case 3 -> {
                if (!waitTicks(15)) return false;
                checkHalogen();
                placeObstacle();
                stage = 4;
            }
            case 4 -> {
                if (!waitTicks(5)) return false;
                checkObstacleImmediate();
                stage = 5;
            }
            case 5 -> {
                if (!waitTicks(120)) return false;
                checkObstacleAfterTicks();
                stage = 6;
            }
            case 6 -> {
                if (!waitTicks(60)) return false;
                checkBeamRestored();
                buildCrossing();
                stage = 7;
            }
            case 7 -> {
                if (!waitTicks(15)) return false;
                checkCrossing();
                stage = 8;
            }
            case 8 -> {
                if (!waitTicks(5)) return false;
                checkCrossingAfterRemoval();
                buildPowerCycle();
                stage = 9;
            }
            case 9 -> {
                if (!waitTicks(5)) return false;
                checkPowerOff();
                stage = 10;
            }
            case 10 -> {
                if (!waitTicks(5)) return false;
                checkPowerOn();
                buildColoredLamp();
                stage = 11;
            }
            case 11 -> {
                if (!waitTicks(10)) return false;
                checkColoredLampPlaced();
                level.destroyBlock(new BlockPos(-40, 200, 0), true);
                stage = 12;
            }
            case 12 -> {
                if (!waitTicks(5)) return false;
                checkColoredDrop();
                stage = 13;
            }
            case 13 -> {
                if (!waitTicks(40)) return false;
                checkColoredLightGone();
                checkRecipes();
                buildColoredRow();
                stage = 14;
            }
            case 14 -> {
                if (!waitTicks(15)) return false;
                checkColoredRow();
                recordTickStats("idle");
                buildPerfField();
                stage = 15;
            }
            case 15 -> {
                if (!waitTicks(120)) return false;
                recordTickStats("1024_beams");
                check("perf_beams_1024", countBeams(new BlockPos(1, 220, 0), new BlockPos(32, 220, 31)) == 1024);
                clearPerfField();
                stage = 16;
            }
            case 16 -> {
                if (!waitTicks(150)) return false;
                recordTickStats("cleared");
                finish(checks.stream().allMatch(c -> c.pass));
                return true;
            }
            default -> {
                return true;
            }
        }
        return false;
    }

    // === A. Обычная лампа: пол, потолок, две стены ===
    private void buildIncandescent() {
        var block = (BlockSpotlight) ModBlocks.SPOTLIGHT_INCANDESCENT.get();
        Direction[] facings = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST};
        for (int i = 0; i < facings.length; i++) {
            Direction facing = facings[i];
            BlockPos base = new BlockPos(i * 12, Y, 0);
            level.setBlock(base.relative(facing), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(base, lamp(block, facing), 3);
        }
    }

    private void checkIncandescent() {
        var block = (BlockSpotlight) ModBlocks.SPOTLIGHT_INCANDESCENT.get();
        Direction[] facings = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST};
        int lightOk = 0;

        for (int i = 0; i < facings.length; i++) {
            Direction facing = facings[i];
            BlockPos base = new BlockPos(i * 12, Y, 0);
            BlockState state = level.getBlockState(base);
            check("incandescent_placed_" + facing.getName(), state.is(block) && state.getValue(BlockSpotlight.FACING) == facing);
            if (state.getLightEmission(level, base) == 15) lightOk++;
            check("incandescent_neighbour_light_" + facing.getName(),
                    level.getBrightness(LightLayer.BLOCK, base.relative(facing.getOpposite())) == 14);

            check("incandescent_no_beam_" + facing.getName(),
                    countBeams(base.offset(-1, -1, -1), base.offset(1, 1, 1)) == 0);
        }
        check("incandescent_light_15_all", lightOk == 4);

        metric("incandescent_mounts", 4);
    }

    // === B. Люминесцентная: 8 наружу + по 3 в четыре стороны ===
    private void buildFluorescent() {
        var block = (BlockSpotlight) ModBlocks.SPOTLIGHT_FLUORO.get();
        BlockPos base = new BlockPos(30, Y, 0);
        level.setBlock(base.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(base, lamp(block, Direction.DOWN), 3);

        BlockPos wall = new BlockPos(40, Y, 0);
        level.setBlock(wall.west(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(wall, lamp(block, Direction.WEST), 3);
    }

    private void checkFluorescent() {
        BlockPos base = new BlockPos(30, Y, 0);
        check("fluoro_light", level.getBlockState(base).getLightEmission(level, base) == 15);

        int front = 0;
        for (int i = 1; i <= 8; i++) if (isBeam(base.above(i))) front++;
        check("fluoro_front_8", front == 8);
        check("fluoro_no_beam_beyond_8", !isBeam(base.above(9)));

        int sides = 0;
        for (Direction d : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            for (int i = 1; i <= 3; i++) if (isBeam(base.relative(d, i))) sides++;
        }
        check("fluoro_sides_12", sides == 12);
        metric("fluoro_front", front);
        metric("fluoro_sides", sides);

        BlockPos wall = new BlockPos(40, Y, 0);
        int wallFront = 0;
        for (int i = 1; i <= 8; i++) if (isBeam(wall.east(i))) wallFront++;
        check("fluoro_wall_front_8", wallFront == 8);
        int wallSides = 0;
        for (Direction d : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.UP, Direction.DOWN}) {
            for (int i = 1; i <= 3; i++) if (isBeam(wall.relative(d, i))) wallSides++;
        }
        check("fluoro_wall_sides_12", wallSides == 12);
        metric("fluoro_wall_sides", wallSides);
    }

    // === C. Галогенная: 32 блока, препятствие ===
    private void buildHalogen() {
        var block = (BlockSpotlight) ModBlocks.SPOTLIGHT_HALOGEN.get();
        BlockPos base = new BlockPos(0, 110, 0);
        level.setBlock(base.west(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(base, lamp(block, Direction.WEST), 3);
    }

    private void checkHalogen() {
        BlockPos base = new BlockPos(0, 110, 0);
        check("halogen_light", level.getBlockState(base).getLightEmission(level, base) == 15);
        int len = 0;
        for (int i = 1; i <= 32; i++) if (isBeam(base.east(i))) len++;
        check("halogen_32", len == 32);
        check("halogen_stops_at_32", !isBeam(base.east(33)));
        check("beam_light", level.getBrightness(LightLayer.BLOCK, base.east(20)) == 15);
        metric("halogen_length", len);
    }

    private void placeObstacle() {
        BlockPos base = new BlockPos(0, 110, 0);
        level.setBlock(base.east(10), Blocks.STONE.defaultBlockState(), 3);
    }

    private void checkObstacleImmediate() {
        BlockPos base = new BlockPos(0, 110, 0);
        int after = 0;
        for (int i = 1; i <= 32; i++) if (isBeam(base.east(i))) after++;
        metric("halogen_after_obstacle_immediate", after);
        // Стена должна гасить луч сразу: у лампы нет уведомления о соседе на расстоянии.
        check("halogen_obstacle_immediate_stop", after == 9);
        level.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(200, server);
    }

    private void checkObstacleAfterTicks() {
        BlockPos base = new BlockPos(0, 110, 0);
        int after = 0;
        for (int i = 1; i <= 32; i++) if (isBeam(base.east(i))) after++;
        check("halogen_obstacle_beam_removed", after == 9);
        metric("halogen_after_obstacle_ticks", after);
        if (after != 9) {
            // Проверяем, спасёт ли периодическая сверка: дёргаем randomTick каждого хвоста.
            for (int i = 11; i <= 32; i++) {
                BlockPos pos = base.east(i);
                BlockState state = level.getBlockState(pos);
                if (state.is(ModBlocks.SPOTLIGHT_BEAM.get()))
                    state.randomTick(level, pos, level.random);
            }
            int manual = 0;
            for (int i = 1; i <= 32; i++) if (isBeam(base.east(i))) manual++;
            metric("halogen_after_manual_random_tick", manual);
            check("halogen_obstacle_beam_removed_by_random_tick", manual == 9);
        }
        level.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(3, server);
        level.setBlock(base.east(10), Blocks.AIR.defaultBlockState(), 3);
        level.scheduleTick(base, ModBlocks.SPOTLIGHT_HALOGEN.get(), 1);
    }

    private void checkBeamRestored() {
        BlockPos base = new BlockPos(0, 110, 0);
        int restored = 0;
        for (int i = 1; i <= 32; i++) if (isBeam(base.east(i))) restored++;
        check("halogen_restored_after_obstacle_removed", restored == 32);
        metric("halogen_after_obstacle_removed", restored);
    }

    // === D. Пересечение двух лучей ===
    private void buildCrossing() {
        var block = (BlockSpotlight) ModBlocks.SPOTLIGHT_HALOGEN.get();
        BlockPos a = new BlockPos(0, 120, 0);
        BlockPos b = new BlockPos(10, 120, 5);
        level.setBlock(a.west(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(a, lamp(block, Direction.WEST), 3);
        level.setBlock(b.south(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(b, lamp(block, Direction.SOUTH), 3);
    }

    private void checkCrossing() {
        BlockPos a = new BlockPos(0, 120, 0);
        BlockPos b = new BlockPos(10, 120, 5);
        check("crossing_cell_is_beam", isBeam(new BlockPos(10, 120, 0)));
        int aLen = 0, bLen = 0;
        for (int i = 1; i <= 32; i++) {
            if (isBeam(a.east(i))) aLen++;
            if (isBeam(b.north(i))) bLen++;
        }
        check("crossing_both_intact", aLen == 32 && bLen == 32);
        metric("crossing_a", aLen);
        metric("crossing_b", bLen);
        level.destroyBlock(a, false);
    }

    private void checkCrossingAfterRemoval() {
        BlockPos b = new BlockPos(10, 120, 5);
        BlockPos a = new BlockPos(0, 120, 0);
        check("crossing_shared_cell_kept", isBeam(new BlockPos(10, 120, 0)));
        int aLeft = 0;
        for (int i = 1; i <= 32; i++) if (isBeam(a.east(i))) aLeft++;
        check("crossing_a_beam_removed", aLeft == 1);
        metric("crossing_a_left", aLeft);
        int bLeft = 0;
        for (int i = 1; i <= 32; i++) if (isBeam(b.north(i))) bLeft++;
        check("crossing_b_beam_kept", bLeft == 32);
    }

    // === E. Сигнал: выключение и включение ===
    private void buildPowerCycle() {
        var block = (BlockSpotlight) ModBlocks.SPOTLIGHT_HALOGEN.get();
        BlockPos base = new BlockPos(0, 130, 0);
        level.setBlock(base.west(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(base, lamp(block, Direction.WEST), 3);
        level.setBlock(base.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
    }

    private void checkPowerOff() {
        BlockPos base = new BlockPos(0, 130, 0);
        BlockState off = level.getBlockState(base);
        check("powered_state", off.getValue(BlockSpotlight.POWERED));
        check("powered_light_zero", off.getLightEmission(level, base) == 0);
        int beams = countBeams(base.east(1), base.east(32));
        check("powered_beams_removed", beams == 0);
        metric("powered_beams", beams);
        level.setBlock(base.above(), Blocks.AIR.defaultBlockState(), 3);
    }

    private void checkPowerOn() {
        BlockPos base = new BlockPos(0, 130, 0);
        BlockState on = level.getBlockState(base);
        check("unpowered_state", !on.getValue(BlockSpotlight.POWERED));
        int back = countBeams(base.east(1), base.east(32));
        check("unpowered_beams_restored", back == 32);
        metric("unpowered_beams", back);
    }

    // === F. Демонтаж цветной лампы ===
    private void buildColoredLamp() {
        var red = (BlockSpotlight) ModBlocks.COLORED_LAMPS.get(DyeColor.RED).get();
        BlockPos base = new BlockPos(-40, 200, 0);
        level.setBlock(base.west(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(base, lamp(red, Direction.WEST), 3);
    }

    private void checkColoredLampPlaced() {
        var red = (BlockSpotlight) ModBlocks.COLORED_LAMPS.get(DyeColor.RED).get();
        BlockPos base = new BlockPos(-40, 200, 0);
        check("colored_red_dye", red.getDyeColor() == DyeColor.RED);
        check("colored_red_light", level.getBlockState(base).getLightEmission(level, base) == 15);
    }

    private void checkColoredDrop() {
        BlockPos base = new BlockPos(-40, 200, 0);
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(base).inflate(2.0D));
        boolean redDrop = drops.stream().anyMatch(e -> e.getItem().is(ModItems.COLORED_LAMP_ITEMS.get(DyeColor.RED).get()));
        check("colored_drop_is_colored", redDrop);
        metric("colored_drops", drops.size());
    }

    private void checkColoredLightGone() {
        BlockPos base = new BlockPos(-40, 200, 0);
        check("colored_removed_is_air", level.getBlockState(base).isAir());
        metric("colored_removed_light_value", level.getBrightness(LightLayer.BLOCK, base));
        check("colored_removed_light", level.getBrightness(LightLayer.BLOCK, base) == 0);
    }

    // === G. Рецепты окраски ===
    private void checkRecipes() {
        int found = 0;
        int dyeOk = 0;
        int lampIngredientOk = 0;
        int repaintOk = 0;
        for (CraftingRecipe recipe : server.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            for (DyeColor color : DyeColor.values()) {
                ItemStack result = recipe.getResultItem(level.registryAccess());
                if (!result.is(ModItems.COLORED_LAMP_ITEMS.get(color).get())) continue;
                found++;
                var ingredients = recipe.getIngredients();
                if (ingredients.size() != 2) continue;
                if (ingredients.stream().anyMatch(i -> i.test(new ItemStack(DyeItem.byColor(color))))) dyeOk++;
                boolean acceptsLamp = ingredients.stream().anyMatch(i ->
                        i.test(new ItemStack(ModItems.SPOTLIGHT_INCANDESCENT_ITEM.get())));
                DyeColor other = color == DyeColor.BLUE ? DyeColor.RED : DyeColor.BLUE;
                boolean acceptsOther = ingredients.stream().anyMatch(i ->
                        i.test(new ItemStack(ModItems.COLORED_LAMP_ITEMS.get(other).get())));
                if (acceptsLamp) lampIngredientOk++;
                if (acceptsLamp && acceptsOther) repaintOk++;
                break;
            }
        }
        check("recipes_16", found == 16);
        check("recipes_dye_16", dyeOk == 16);
        check("recipes_lamp_source_16", lampIngredientOk == 16);
        check("recipes_repaint_16", repaintOk == 16);
        metric("recipes_found", found);
        metric("recipes_dye", dyeOk);
        metric("recipes_lamp_source", lampIngredientOk);
        metric("recipes_repaint", repaintOk);
        checkColoredRecipesOff();
    }

    private void checkColoredRecipesOff() {
        var manager = level.getRecipeManager();
        var previous = new java.util.ArrayList<>(manager.getRecipes());
        boolean enabled = com.hbm_addons.config.AddonConfig.enableColoredLighting;
        try {
            com.hbm_addons.config.AddonConfig.enableColoredLighting = true;
            check("colored_recipe_on_keeps_all",
                    com.hbm_addons.handler.AddonRecipeFilter.apply(manager, level.registryAccess()) == 0
                            && manager.getRecipes().size() == previous.size());
            com.hbm_addons.config.AddonConfig.enableColoredLighting = false;
            check("colored_recipe_off_removes_16",
                    com.hbm_addons.handler.AddonRecipeFilter.apply(manager, level.registryAccess()) == 16);
            check("colored_recipe_off_retains_other_recipes",
                    manager.getRecipes().size() == previous.size() - 16
                            && previous.stream().filter(recipe -> ModItems.COLORED_LAMP_ITEMS.values().stream()
                                    .noneMatch(lamp -> recipe.getResultItem(level.registryAccess()).is(lamp.get())))
                            .allMatch(recipe -> manager.byKey(recipe.getId()).isPresent()));
            check("colored_recipe_off_idempotent",
                    com.hbm_addons.handler.AddonRecipeFilter.apply(manager, level.registryAccess()) == 0);
        } finally {
            manager.replaceRecipes(previous);
            com.hbm_addons.config.AddonConfig.enableColoredLighting = enabled;
        }
    }

    // === H. 16 цветных ламп ===
    private void buildColoredRow() {
        for (DyeColor color : DyeColor.values()) {
            var block = (BlockSpotlight) ModBlocks.COLORED_LAMPS.get(color).get();
            BlockPos base = new BlockPos(0, 150, 10 + color.ordinal());
            level.setBlock(base.below(), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(base, lamp(block, Direction.DOWN), 3);
        }
    }

    private void checkColoredRow() {
        int placed = 0;
        int lightOk = 0;
        int named = 0;
        for (DyeColor color : DyeColor.values()) {
            var block = (BlockSpotlight) ModBlocks.COLORED_LAMPS.get(color).get();
            BlockPos base = new BlockPos(0, 150, 10 + color.ordinal());
            BlockState state = level.getBlockState(base);
            if (state.is(block) && block.getDyeColor() == color) placed++;
            if (state.getLightEmission(level, base) == 15) lightOk++;
            var item = ModItems.COLORED_LAMP_ITEMS.get(color).get();
            String itemName = new ItemStack(item).getHoverName().getString();
            if (!itemName.startsWith("item.")) named++;
        }
        check("colored_16_placed", placed == 16);
        check("colored_16_light", lightOk == 16);
        check("colored_16_named", named == 16);
        check("colored_items_16", ModItems.COLORED_LAMP_ITEMS.size() == 16);
        metric("colored_placed", placed);
        metric("colored_light", lightOk);
        metric("colored_named", named);
        boolean enabled = com.hbm_addons.config.AddonConfig.enableColoredLighting;
        try {
            com.hbm_addons.config.AddonConfig.enableColoredLighting = false;
            check("colored_off_existing_lamps_keep_white_light", java.util.Arrays.stream(DyeColor.values()).allMatch(color -> {
                BlockPos base = new BlockPos(0, 150, 10 + color.ordinal());
                BlockState state = level.getBlockState(base);
                return state.is(ModBlocks.COLORED_LAMPS.get(color).get()) && state.getLightEmission(level, base) == 15;
            }));
        } finally {
            com.hbm_addons.config.AddonConfig.enableColoredLighting = enabled;
        }
    }

    // === I. Нагрузка: 32 галогенные лампы по 32 клетки луча ===
    private void buildPerfField() {
        var block = (BlockSpotlight) ModBlocks.SPOTLIGHT_HALOGEN.get();
        for (int z = 0; z < 32; z++) {
            BlockPos base = new BlockPos(0, 220, z);
            level.setBlock(base.west(), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(base, lamp(block, Direction.WEST), 3);
        }
        metric("perf_lamps", 32);
    }

    /** Убирает нагрузочное поле, чтобы снять фон после сцены. */
    private void clearPerfField() {
        for (int x = -1; x <= 32; x++) {
            for (int z = 0; z < 32; z++) {
                BlockPos pos = new BlockPos(x, 220, z);
                if (!level.getBlockState(pos).isAir()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                if (level.getBlockEntity(pos) != null) level.removeBlockEntity(pos);
            }
        }
    }

    /** Среднее и максимальное время тика сервера за последние 100 тиков, мс. */
    private void recordTickStats(String phase) {
        long[] samples = server.tickTimes;
        long sum = 0;
        long max = 0;
        int count = 0;
        for (long sample : samples) {
            if (sample > 0) {
                sum += sample;
                max = Math.max(max, sample);
                count++;
            }
        }
        if (count == 0) {
            metric("tick_avg_ms_" + phase, -1);
            metric("tick_max_ms_" + phase, -1);
            return;
        }
        metric("tick_avg_ms_" + phase, Math.round(sum / (double) count / 10_000.0) / 100.0);
        metric("tick_max_ms_" + phase, Math.round(max / 10_000.0) / 100.0);
    }

    // === helpers ===
    private boolean isBeam(BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.SPOTLIGHT_BEAM.get());
    }

    private int countBeams(BlockPos from, BlockPos to) {
        int minX = Math.min(from.getX(), to.getX()), maxX = Math.max(from.getX(), to.getX());
        int minY = Math.min(from.getY(), to.getY()), maxY = Math.max(from.getY(), to.getY());
        int minZ = Math.min(from.getZ(), to.getZ()), maxZ = Math.max(from.getZ(), to.getZ());
        int count = 0;
        for (int x = minX; x <= maxX; x++)
            for (int y = minY; y <= maxY; y++)
                for (int z = minZ; z <= maxZ; z++)
                    if (isBeam(new BlockPos(x, y, z))) count++;
        return count;
    }
}
