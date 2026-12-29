package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.BlockSpotlight;
import com.hbm.client.lighting.ColoredLightField;
import com.hbm.client.lighting.ColoredLightManager;
import com.hbm.items.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * #460: клиентский стенд светильников. Запуск:
 * {@code gradlew runClient -Phbm.test.client=spotlight -Phbm.test.world=hbm-lighting}.
 *
 * Стенд строит сцены в одиночном мире, снимает кадры и пишет замеры
 * (цветное поле, FPS) в {@code test-results/spotlight-client.json}.
 * Картинку он не судит — скриншоты прикладываются к PR как доказательство.
 */
@Mod.EventBusSubscriber(modid = "hbm", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SpotlightClientStand {

    private static final String SCENARIO = "spotlight";

    private static int stage;
    private static int ticks;
    private static final List<String> failures = new ArrayList<>();
    private static final Map<String, Object> metrics = new LinkedHashMap<>();
    private static final List<String> screenshots = new ArrayList<>();
    private static final Map<String, Integer> samples = new LinkedHashMap<>();

    private static final List<Step> script = new ArrayList<>();
    private static int scriptIndex;

    private static boolean fpsCounting;
    private static long fpsFrames;
    private static long fpsStart;

    private record Step(int delay, Runnable action) {}

    private SpotlightClientStand() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!SCENARIO.equals(System.getProperty("hbm.test.client"))) return;
        Minecraft mc = Minecraft.getInstance();

        if (stage == 0 && mc.screen != null && mc.getOverlay() == null) {
            stage = 1;
            mc.getWindow().setWindowed(1280, 900);
            org.lwjgl.glfw.GLFW.glfwFocusWindow(mc.getWindow().getWindow());
            mc.options.hideGui = true;
            mc.options.enableVsync().set(false);
            mc.options.framerateLimit().set(260);
            mc.createWorldOpenFlows().loadLevel(mc.screen, System.getProperty("hbm.test.world", "hbm-lighting"));
            return;
        }
        if (stage == 1 && mc.level != null && mc.player != null && mc.getSingleplayerServer() != null) {
            stage = 2;
            ticks = 0;
            mc.getSingleplayerServer().execute(() -> setup(mc));
            return;
        }
        if (stage == 2) {
            if (++ticks < 40) return;
            stage = 3;
            buildScript();
            return;
        }
        if (stage == 3) {
            if (scriptIndex >= script.size()) {
                stage = 4;
                mc.setScreen(new LampIconsScreen());
                return;
            }
            Step step = script.get(scriptIndex);
            if (++ticks < step.delay()) return;
            ticks = 0;
            scriptIndex++;
            try {
                step.action().run();
            } catch (Throwable t) {
                failures.add("step_" + scriptIndex + "_" + t.getClass().getSimpleName());
            }
        }
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        if (fpsCounting) fpsFrames++;
    }

    // === Сцена ===
    private static void setup(Minecraft mc) {
        var server = mc.getSingleplayerServer();
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        var level = player.serverLevel();
        player.setGameMode(GameType.CREATIVE);
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        level.setDayTime(6000);
        level.setWeatherParameters(6000, 0, false, false);
        for (int x = -16; x <= 72; x++) {
            for (int y = 96; y <= 116; y++) {
                for (int z = -16; z <= 72; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).isAir()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    if (level.getBlockEntity(pos) != null) level.removeBlockEntity(pos);
                }
            }
        }
        player.teleportTo(level, 6.5, 104, 8.5, 180, 0);
        metrics.put("world", System.getProperty("hbm.test.world", "hbm-lighting"));
        metrics.put("jei_loaded", ModList.get().isLoaded("jei"));
        metrics.put("embeddium_loaded", ModList.get().isLoaded("embeddium"));
        metrics.put("oculus_loaded", ModList.get().isLoaded("oculus"));
    }

    private static void buildScript() {
        script.clear();
        // 0. Лампа в руке: масштаб, посадка и отсутствие вывернутых граней.
        script.add(new Step(15, () -> {
            Minecraft.getInstance().options.hideGui = false;
            server(() -> {
                var mc = Minecraft.getInstance();
                var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                player.setItemInHand(InteractionHand.MAIN_HAND,
                        new ItemStack(ModItems.SPOTLIGHT_INCANDESCENT_ITEM.get()));
            });
            look(6.5, 104, 8.5, 180, 0);
        }));
        script.add(new Step(25, () -> shot("spotlight-hand")));
        script.add(new Step(5, () -> {
            Minecraft.getInstance().options.hideGui = true;
            server(() -> {
                var mc = Minecraft.getInstance();
                var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            });
        }));
        // 1. Три способа крепления: пол, стена, потолок.
        script.add(new Step(10, () -> {
            server(() -> {
                room(28, 100, 4, 40, 108, 12, Blocks.WHITE_CONCRETE);
                place(ModBlocks.SPOTLIGHT_INCANDESCENT.get(), new BlockPos(30, 101, 8), Direction.DOWN);
                place(ModBlocks.SPOTLIGHT_INCANDESCENT.get(), new BlockPos(29, 104, 8), Direction.WEST);
                place(ModBlocks.SPOTLIGHT_INCANDESCENT.get(), new BlockPos(33, 107, 8), Direction.UP);
            });
            look(39.5, 104.5, 8.5, 90, 5);
        }));
        script.add(new Step(25, () -> shot("spotlight-mounts")));
        // 2. Люминесцентная: вперёд и по бокам.
        script.add(new Step(15, () -> {
            server(() -> {
                room(0, 100, 20, 20, 108, 36, Blocks.SMOOTH_STONE);
                place(ModBlocks.SPOTLIGHT_FLUORO.get(), new BlockPos(10, 104, 21), Direction.NORTH);
            });
            look(10.5, 104.5, 29.5, 180, 10);
        }));
        script.add(new Step(25, () -> shot("spotlight-fluorescent")));
        // 3. Галогенная: луч 32 блока.
        script.add(new Step(15, () -> {
            server(() -> {
                room(0, 100, 44, 36, 106, 52, Blocks.SMOOTH_STONE);
                place(ModBlocks.SPOTLIGHT_HALOGEN.get(), new BlockPos(2, 103, 48), Direction.WEST);
            });
            look(1.5, 103.5, 51.5, 260, 2);
        }));
        script.add(new Step(25, () -> shot("spotlight-halogen-32")));
        // 4. Препятствие в луче.
        script.add(new Step(10, () -> {
            server(() -> level().setBlock(new BlockPos(16, 103, 48), Blocks.STONE.defaultBlockState(), 3));
            look(1.5, 103.5, 51.5, 260, 2);
        }));
        script.add(new Step(20, () -> shot("spotlight-halogen-obstacle")));
        // 5. Пересечение лучей.
        script.add(new Step(15, () -> {
            server(() -> {
                room(0, 100, 56, 36, 110, 66, Blocks.SMOOTH_STONE);
                place(ModBlocks.SPOTLIGHT_HALOGEN.get(), new BlockPos(2, 104, 60), Direction.WEST);
                place(ModBlocks.SPOTLIGHT_HALOGEN.get(), new BlockPos(18, 104, 65), Direction.SOUTH);
            });
            look(10.5, 106.5, 63.5, 250, 22);
        }));
        script.add(new Step(25, () -> shot("spotlight-crossing")));
        // 6. Выключение сигналом.
        script.add(new Step(10, () -> {
            server(() -> level().setBlock(new BlockPos(2, 105, 60), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3));
            look(10.5, 106.5, 63.5, 250, 22);
        }));
        script.add(new Step(20, () -> shot("spotlight-powered-off")));
        // 7. 16 цветов на стене.
        script.add(new Step(15, () -> {
            server(() -> {
                room(0, 100, 0, 18, 106, 12, Blocks.WHITE_CONCRETE);
                for (DyeColor color : DyeColor.values()) {
                    place(ModBlocks.COLORED_LAMPS.get(color).get(),
                            new BlockPos(1 + color.ordinal(), 104, 1), Direction.NORTH);
                }
            });
            look(9.5, 103.5, 10.5, 180, 0);
        }));
        script.add(new Step(30, () -> shot("spotlight-colors-16")));
        // 8. Цветной свет: красная и синяя лампы на одной стене.
        script.add(new Step(15, () -> {
            server(() -> {
                room(40, 100, 20, 52, 108, 32, Blocks.WHITE_CONCRETE);
                place(ModBlocks.COLORED_LAMPS.get(DyeColor.RED).get(), new BlockPos(43, 104, 21), Direction.NORTH);
                place(ModBlocks.COLORED_LAMPS.get(DyeColor.BLUE).get(), new BlockPos(49, 104, 21), Direction.NORTH);
            });
            look(46.5, 103.5, 29.5, 180, 0);
        }));
        script.add(new Step(45, () -> {
            sample("red_near", 44, 104, 22);
            sample("mix_middle", 46, 104, 22);
            sample("blue_near", 48, 104, 22);
            sample("red_floor_air", 44, 101, 26);
            sample("red_ceiling_air", 44, 107, 26);
            shot("spotlight-red-room");
        }));
        // 9. Выключение: остаточного света быть не должно.
        script.add(new Step(10, () -> {
            server(() -> level().setBlock(new BlockPos(43, 105, 21), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3));
            server(() -> level().setBlock(new BlockPos(49, 105, 21), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3));
            look(46.5, 103.5, 29.5, 180, 0);
        }));
        script.add(new Step(50, () -> {
            sample("off_middle", 46, 104, 22);
            metrics.put("field_cells_after_off", countFieldCells(40, 100, 20, 52, 108, 32));
            shot("spotlight-after-off");
        }));
        // 10. FPS: 1, 16 и 32 цветные лампы.
        script.add(new Step(15, () -> {
            server(() -> {
                room(0, 100, 72, 20, 106, 84, Blocks.WHITE_CONCRETE);
                place(ModBlocks.COLORED_LAMPS.get(DyeColor.RED).get(), new BlockPos(4, 104, 73), Direction.NORTH);
            });
            look(9.5, 103.5, 82.5, 180, 0);
        }));
        script.add(new Step(45, SpotlightClientStand::startFps));
        script.add(new Step(150, () -> endFps("fps_1_lamp")));
        script.add(new Step(15, () -> {
            server(() -> {
                for (int i = 1; i < 16; i++) {
                    place(ModBlocks.COLORED_LAMPS.get(DyeColor.values()[i % 16]).get(),
                            new BlockPos(4 + i, 104, 73), Direction.NORTH);
                }
            });
            look(9.5, 103.5, 82.5, 180, 0);
        }));
        script.add(new Step(45, SpotlightClientStand::startFps));
        script.add(new Step(150, () -> endFps("fps_16_lamps")));
        script.add(new Step(15, () -> {
            server(() -> {
                for (int i = 0; i < 16; i++) {
                    place(ModBlocks.COLORED_LAMPS.get(DyeColor.values()[i % 16]).get(),
                            new BlockPos(4 + i, 102, 73), Direction.NORTH);
                }
            });
            look(9.5, 103.5, 82.5, 180, 0);
        }));
        script.add(new Step(45, SpotlightClientStand::startFps));
        script.add(new Step(150, () -> endFps("fps_32_lamps")));
        // 11. JEI: поиск по лампам и список рецептов окраски.
        script.add(new Step(20, SpotlightClientStand::openJeiSearch));
        script.add(new Step(25, () -> shot("spotlight-jei")));
        script.add(new Step(10, () -> {}));
    }

    /** JEI: фильтр по «spotlight», чтобы в списке были видны все 16 цветных ламп. */
    private static void openJeiSearch() {
        if (!ModList.get().isLoaded("jei")) {
            failures.add("jei_absent");
            return;
        }
        try {
            Class<?> internal = Class.forName("mezz.jei.common.Internal");
            Object runtime = internal.getMethod("getJeiRuntime").invoke(null);
            if (runtime == null) {
                failures.add("jei_runtime_absent");
                return;
            }
            Object filter = runtime.getClass().getMethod("getIngredientFilter").invoke(runtime);
            String language = Minecraft.getInstance().options.languageCode;
            String query = language != null && language.startsWith("ru") ? "лампа" : "lamp";
            filter.getClass().getMethod("setFilterText", String.class).invoke(filter, query);
        } catch (ReflectiveOperationException e) {
            failures.add("jei_reflection_" + e.getClass().getSimpleName());
        }
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new InventoryScreen(mc.player));
    }

    private static void startFps() {        fpsCounting = true;
        fpsFrames = 0;
        fpsStart = System.nanoTime();
    }

    private static void endFps(String name) {
        if (!fpsCounting) return;
        fpsCounting = false;
        long elapsed = System.nanoTime() - fpsStart;
        double fps = elapsed <= 0 ? 0 : fpsFrames * 1_000_000_000.0 / elapsed;
        metrics.put(name, Math.round(fps * 10.0) / 10.0);
        metrics.put(name + "_frames", fpsFrames);
    }

    private static void shot(String name) {
        screenshot(name);
    }

    private static void screenshot(String name) {
        Minecraft mc = Minecraft.getInstance();
        screenshots.add(name);
        Screenshot.grab(new File(System.getProperty("hbm.test.output", "test-results")), name + ".png",
                mc.getMainRenderTarget(), message -> {});
    }

    private static void finishScene(Minecraft mc) {
        try {
            Path dir = Path.of(System.getProperty("hbm.test.output", "test-results"));
            Files.createDirectories(dir);
            var result = new com.google.gson.JsonObject();
            result.addProperty("scenario", "spotlight_client");
            result.addProperty("status", failures.isEmpty() ? "PASS" : "FAIL");
            result.add("failures", new com.google.gson.Gson().toJsonTree(failures));
            result.add("screenshots", new com.google.gson.Gson().toJsonTree(screenshots));
            result.add("samples", new com.google.gson.Gson().toJsonTree(samples));
            result.add("metrics", new com.google.gson.Gson().toJsonTree(metrics));
            Files.writeString(dir.resolve("spotlight-client.json"), result.toString());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        mc.stop();
    }

    // === Мир ===
    private static void room(int x0, int y0, int z0, int x1, int y1, int z1, net.minecraft.world.level.block.Block block) {
        var lvl = level();
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    boolean shell = x == x0 || x == x1 || y == y0 || y == y1 || z == z0 || z == z1;
                    BlockPos pos = new BlockPos(x, y, z);
                    lvl.setBlock(pos, shell ? block.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static void place(net.minecraft.world.level.block.Block block, BlockPos pos, Direction facing) {
        var lvl = level();
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(BlockSpotlight.FACING)) state = state.setValue(BlockSpotlight.FACING, facing);
        lvl.setBlock(pos.relative(facing), Blocks.STONE.defaultBlockState(), 2);
        lvl.setBlock(pos, state, 3);
    }

    private static void look(double x, double y, double z, float yaw, float pitch) {
        var mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() == null || mc.player == null) return;
        mc.getSingleplayerServer().execute(() -> {
            var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
            if (player != null) player.teleportTo(player.serverLevel(), x, y, z, yaw, pitch);
        });
    }

    private static void server(Runnable action) {
        var mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) mc.getSingleplayerServer().execute(action);
    }

    private static net.minecraft.server.level.ServerLevel level() {
        var mc = Minecraft.getInstance();
        var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
        return player.serverLevel();
    }

    private static void sample(String name, int x, int y, int z) {
        ColoredLightField field = ColoredLightManager.snapshot();
        int rgb = field.rgb(new ColoredLightField.Cell(x, y, z));
        int packed = (ColoredLightField.red(rgb) << 8) | (ColoredLightField.green(rgb) << 4) | ColoredLightField.blue(rgb);
        samples.put(name, packed);
        samples.put(name + "_r", ColoredLightField.red(rgb));
        samples.put(name + "_g", ColoredLightField.green(rgb));
        samples.put(name + "_b", ColoredLightField.blue(rgb));
    }

    private static int countFieldCells(int x0, int y0, int z0, int x1, int y1, int z1) {
        int count = 0;
        ColoredLightField field = ColoredLightManager.snapshot();
        for (ColoredLightField.Cell cell : field.cells().keySet()) {
            if (cell.x() >= x0 && cell.x() <= x1 && cell.y() >= y0 && cell.y() <= y1
                    && cell.z() >= z0 && cell.z() <= z1) count++;
        }
        return count;
    }

    /** Экран с иконками всех 16 цветных ламп: доказательство предметного рендера. */
    private static final class LampIconsScreen extends Screen {
        private int frames;

        private LampIconsScreen() {
            super(Component.literal("Цветные лампы"));
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.fill(0, 0, width, height, 0xFF20262D);
            graphics.drawCenteredString(font, title, width / 2, 30, 0xFFFFFF);
            graphics.drawCenteredString(font, Component.literal("16 цветов: предмет и блок"),
                    width / 2, 50, 0xCAD4DD);
            DyeColor[] colors = DyeColor.values();
            for (int i = 0; i < colors.length; i++) {
                int x = width / 2 - 8 * 48 + (i % 8) * 48;
                int y = height / 2 - 40 + (i / 8) * 64;
                var pose = graphics.pose();
                pose.pushPose();
                pose.translate(x, y, 0);
                pose.scale(3F, 3F, 1F);
                graphics.renderItem(new ItemStack(ModItems.COLORED_LAMP_ITEMS.get(colors[i]).get()), 0, 0);
                pose.popPose();
            }
            if (++frames == 30) {
                screenshot("spotlight-items");
                finishScene(Minecraft.getInstance());
            }
        }
    }
}
