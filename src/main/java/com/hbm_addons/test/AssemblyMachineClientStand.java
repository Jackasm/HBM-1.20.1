package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineAssemblyMachine;
import com.hbm.inventory.gui.GUIMachineAssemblyMachine;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyMachine;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Изолированный клиентский стенд; включается только через hbm.test.client=assembly_machine. */
@Mod.EventBusSubscriber(modid="hbm", bus=Mod.EventBusSubscriber.Bus.FORGE, value=Dist.CLIENT)
public final class AssemblyMachineClientStand {
    private static int stage;
    private static int ticks;
    private static long guiPower;
    private static String guiSelectedRecipe = "";
    private static volatile boolean ready;
    private static final List<String> failures = new ArrayList<>();
    private static final BlockPos CORE = new BlockPos(3, 240, 15);
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !"assembly_machine".equals(System.getProperty("hbm.test.client"))) return;
        Minecraft mc = Minecraft.getInstance();
        if (stage == 0 && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            stage = 1;
            mc.getWindow().setWindowed(1280, 900);
            mc.options.hideGui = true;
            mc.createWorldOpenFlows().loadLevel(mc.screen, System.getProperty("hbm.test.world", "assembly-247-preview"));
        } else if (stage == 1 && mc.level != null && mc.player != null && mc.getSingleplayerServer() != null) {
            stage = 2; ticks = 0;
            var model = mc.getItemRenderer().getModel(new ItemStack(ModItems.MACHINE_ASSEMBLY_MACHINE.get()), mc.level, mc.player, 0);
            if (!model.isCustomRenderer()) failures.add("item_not_custom_renderer");
            for (String resource : new String[]{"models/block/machines/machine_assembly_machine.obj",
                    "textures/block/machines/machine_assembly_machine.png", "textures/gui/processing/gui_assembler.png"})
                if (mc.getResourceManager().getResource(ResLocation.ResLocation(resource)).isEmpty())
                    failures.add("missing_resource:" + resource);
            for (var state : ModBlocks.MACHINE_ASSEMBLY_MACHINE.get().getStateDefinition().getPossibleStates())
                if (mc.getBlockRenderer().getBlockModel(state) == mc.getModelManager().getMissingModel()) failures.add("missing_state:" + state);
            mc.getSingleplayerServer().execute(() -> setup(mc));
        } else if (stage == 2 && ready && ++ticks > 160) {
            stage = 3;
            screenshot("assembly-247-world.png", () -> {
                stage = 4; ticks = 0;
                mc.options.hideGui = false;
                mc.getSingleplayerServer().execute(() -> {
                    var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                    var level = player.serverLevel();
                    player.teleportTo(level, CORE.getX() + 0.5, 241, 19.5, 180, 15);
                    BlockPos port = CORE.north().west();
                    var state = level.getBlockState(port);
                    state.getBlock().use(state, level, port, player, net.minecraft.world.InteractionHand.MAIN_HAND,
                            new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(port),
                                    Direction.SOUTH, port, false));
                });
            });
        } else if (stage == 4 && mc.screen instanceof GUIMachineAssemblyMachine screen && ++ticks > 30) {
            guiPower = screen.getMenu().getMachine().getPower();
            if (guiPower != 50_000) failures.add("gui_energy_sync:" + guiPower);
            if (screen.getMenu().slots.size() != 53) failures.add("gui_slot_count");
            stage = 5;
            screenshot("assembly-247-gui.png", () -> {
                int left = (screen.width - 176) / 2, top = (screen.height - 256) / 2;
                screen.mouseClicked(left + 12, top + 130, 0);
                stage = 7; ticks = 0;
            });
        } else if (stage == 7 && mc.screen instanceof GUIMachineAssemblyMachine screen && ++ticks > 12) {
            stage = 8;
            screenshot("assembly-247-selector.png", () -> {
                int left = (screen.width - 176) / 2, top = (screen.height - 132) / 2;
                screen.mouseClicked(left + 30, top + 115, 0);
                var recipe = com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.recipeNameMap.get("ass.capacitorspark");
                for (char c : recipe.getLocalizedName().toCharArray()) screen.charTyped(c, 0);
                stage = 9; ticks = 0;
            });
        } else if (stage == 9 && mc.screen instanceof GUIMachineAssemblyMachine screen && ++ticks > 12) {
            stage = 10;
            screenshot("assembly-247-selector-search.png", () -> {
                int left = (screen.width - 176) / 2, top = (screen.height - 132) / 2;
                screen.mouseClicked(left + 9, top + 19, 0);
                screen.mouseClicked(left + 160, top + 98, 0);
                stage = 11; ticks = 0;
            });
        } else if (stage == 11 && mc.screen instanceof GUIMachineAssemblyMachine screen && ++ticks > 40) {
            guiSelectedRecipe = screen.getMenu().getMachine().selectedRecipe;
            if (!guiSelectedRecipe.equals("ass.capacitorspark")) failures.add("gui_recipe_control:" + guiSelectedRecipe);
            if (screen.getMenu().getMachine().inputTank.getCapacity() < 8000) failures.add("gui_tank_sync");
            if (screen.getMenu().slots.subList(4, 17).stream().anyMatch(slot -> slot.hasItem())) failures.add("ghost_created_item");
            stage = 12;
            screenshot("assembly-247-recipe-gui.png", () -> {
                stage = 13; ticks = 0;
                org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getWindow().getWindow(), 30, 30);
                mc.getSingleplayerServer().execute(() -> {
                    var machine = (TileEntityMachineAssemblyMachine) mc.getSingleplayerServer().overworld().getBlockEntity(CORE);
                    var recipe = machine.getRecipe();
                    machine.setItem(2, ItemStack.EMPTY);
                    for (int i = 0; i < recipe.inputItem.length; i++) {
                        var stack = recipe.inputItem[i].extractForNEI().get(0).copy();
                        stack.setCount(recipe.inputItem[i].getStackSize()); machine.setItem(4 + i, stack);
                    }
                    machine.inputTank.setFill(recipe.inputFluid[0].fill);
                    machine.setPower(machine.getMaxPower());
                });
            });
        } else if (stage == 13 && mc.screen instanceof GUIMachineAssemblyMachine screen && ++ticks > 25) {
            var machine = screen.getMenu().getMachine();
            if (!machine.didProcess || machine.progress <= 0 || machine.getActivityIndicator() != 2) failures.add("production_not_running");
            if (java.util.Arrays.stream(machine.animation.arms).allMatch(arm -> java.util.Arrays.stream(arm.angles).allMatch(angle -> angle == 0)))
                failures.add("animation_not_moving");
            for (String path : new String[]{"block/assemblerstrike1", "block/assemblerstrike2", "block/assemblerstart", "block/assemblerstop", "block/motor"})
                if (mc.getResourceManager().getResource(ResLocation.ResLocation("sounds/" + path + ".ogg")).isEmpty())
                    failures.add("missing_sound:" + path);
            stage = 14; ticks = 0;
            screenshot("assembly-247-production.png", () -> {});
        } else if (stage == 14 && mc.screen instanceof GUIMachineAssemblyMachine screen && ++ticks > 150) {
            var machine = screen.getMenu().getMachine();
            if (!machine.getItem(16).is(ModItems.BATTERY_PACK_CAPACITOR_SPARK.get()) || machine.getItem(16).getCount() != 1)
                failures.add("production_output");
            if (machine.inputTank.getFill() != 0 || machine.outputTank.getFill() != 8000) failures.add("production_fluids");
            if (java.util.Arrays.stream(machine.animation.arms).anyMatch(arm -> java.util.Arrays.stream(arm.angles).anyMatch(angle -> angle != 0)))
                failures.add("animation_not_stopped");
            stage = 15;
            screenshot("assembly-247-production-complete.png", () -> { stage = 6; mc.setScreen(new ItemStand()); });
        }
    }
    private static void setup(Minecraft mc) {
        var server = mc.getSingleplayerServer();
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        var level = player.serverLevel();
        player.setGameMode(GameType.CREATIVE);
        player.getAbilities().flying = true; player.onUpdateAbilities();
        level.setDayTime(6000); level.setWeatherParameters(6000, 0, false, false);
        boolean previousSafeRem = BlockDummyable.safeRem;
        BlockDummyable.setSafeRem(true);
        try {
            for (int x = -2; x <= 32; x++) for (int z = 8; z <= 25; z++) for (int y = 239; y <= 247; y++) {
                BlockPos pos = new BlockPos(x, y, z);
                level.setBlock(pos, (y == 239 ? Blocks.SMOOTH_STONE : Blocks.AIR).defaultBlockState(), 2);
                if (y != 239) level.removeBlockEntity(pos);
            }
        } finally { BlockDummyable.setSafeRem(previousSafeRem); }
        var block = (MachineAssemblyMachine) ModBlocks.MACHINE_ASSEMBLY_MACHINE.get();
        Direction[] directions = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        for (int i = 0; i < 4; i++) {
            BlockPos core = CORE.offset(i * 8, 0, 0);
            level.setBlock(core, block.getCoreState(directions[i]), 3);
            block.placeMultiblock(level, core, directions[i]);
            var machine = (TileEntityMachineAssemblyMachine) level.getBlockEntity(core);
            machine.setPower(50_000);
            if (i == 3) level.setBlock(core.above(3), Blocks.STONE.defaultBlockState(), 3);
            if (i == 0) {
                machine.setItem(0, new ItemStack(ModItems.BATTERY_PACK_BATTERY_REDSTONE.get()));
                machine.setItem(1, com.hbm.items.machine.ItemBlueprints.make("alt.plates"));
                machine.setItem(2, new ItemStack(ModItems.UPGRADE_SPEED_1.get()));
                for (int slot = 4; slot <= 16; slot++) machine.setItem(slot, ItemStack.EMPTY);
                machine.setChanged();
            }
        }
        player.getInventory().clearContent();
        player.getInventory().setItem(0, new ItemStack(ModItems.MACHINE_ASSEMBLY_MACHINE.get()));
        player.teleportTo(level, 15.5, 246, 36.5, 180, 14);
        ready = true;
    }
    private static void screenshot(String name, Runnable next) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(new File(System.getProperty("hbm.test.output", "test-results")), name,
                mc.getMainRenderTarget(), message -> mc.execute(next));
    }
    private static final class ItemStand extends Screen {
        private int frames;
        ItemStand() { super(Component.literal("Assembly Machine — предмет")); }
        @Override public boolean isPauseScreen() { return false; }
        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.fill(0, 0, width, height, 0xFF20262D);
            graphics.drawCenteredString(font, title, width / 2, 22, 0xFFFFFF);
            graphics.drawCenteredString(font, Component.literal("Оригинальная модель: крупный вид и размер ячейки инвентаря"), width / 2, 42, 0xCAD4DD);
            ItemStack stack = new ItemStack(ModItems.MACHINE_ASSEMBLY_MACHINE.get());
            graphics.pose().pushPose();
            graphics.pose().translate(width / 2F - 104, 75, 0); graphics.pose().scale(8, 8, 1);
            graphics.renderItem(stack, 0, 0); graphics.pose().popPose();
            graphics.fill(width / 2 + 60, 112, width / 2 + 80, 132, 0xFF8B8B8B);
            graphics.renderItem(stack, width / 2 + 62, 114);
            if (++frames == 50) {
                screenshot("assembly-247-item.png", () -> {
                    try {
                        Path dir = Path.of(System.getProperty("hbm.test.output", "test-results"));
                        Files.createDirectories(dir);
                        var result = new com.google.gson.JsonObject();
                        result.addProperty("scenario", "assembly_machine_client");
                        result.addProperty("status", failures.isEmpty() ? "PASS" : "FAIL");
                        result.addProperty("world_machines", 4);
                        result.addProperty("screenshots", 8);
                        result.addProperty("production_checked", true);
                        result.addProperty("selected_recipe", guiSelectedRecipe);
                        result.addProperty("gui_power_he", guiPower);
                        result.add("failures", new com.google.gson.Gson().toJsonTree(failures));
                        Files.writeString(dir.resolve("assembly-247-client.json"), result.toString());
                    } catch (Exception ex) { throw new RuntimeException(ex); }
                    minecraft.stop();
                });
            }
        }
    }
}
