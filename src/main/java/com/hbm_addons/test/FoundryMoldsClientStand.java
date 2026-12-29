package com.hbm_addons.test;

import com.google.gson.JsonObject;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Клиентский стенд литейного узла. Запуск:
 * {@code gradlew runClient -Phbm.test.client=foundry_molds -Phbm.test.world=hbm-foundry}.
 *
 * <p>Клиент не должен тикать литейные блоки: охлаждение, перелив и извлечение
 * металла — серверная логика. Иначе клиент сам охлаждает формы и переливает
 * расплав по своим случайным направлениям, и биллеты появляются там, где на
 * сервере их нет. Стенд спрашивает тикер у пяти литейных блоков в настоящем
 * {@code ClientLevel} и сверяет, что на сервере тикеры остались.</p>
 */
@Mod.EventBusSubscriber(modid = "hbm", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class FoundryMoldsClientStand {

    private static final String SCENARIO = "foundry_molds";

    private static int stage;
    private static int ticks;
    private static boolean serverChecked;
    private static boolean serverTickersPresent;
    private static final List<String> failures = new ArrayList<>();
    private static final List<String> checks = new ArrayList<>();

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!SCENARIO.equals(System.getProperty("hbm.test.client"))) return;
        Minecraft mc = Minecraft.getInstance();

        if (stage == 0 && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            stage = 1;
            mc.createWorldOpenFlows().loadLevel(mc.screen,
                    System.getProperty("hbm.test.world", "hbm-foundry"));
            return;
        }
        if (stage == 1 && mc.level != null && mc.getSingleplayerServer() != null) {
            stage = 2;
            ticks = 0;
            var server = mc.getSingleplayerServer();
            server.execute(() -> {
                ServerLevel level = server.overworld();
                serverTickersPresent = hasTicker(ModBlocks.FOUNDRY_BASIN.get(),
                        ModTileEntity.FOUNDRY_BASIN.get(), level)
                        && hasTicker(ModBlocks.FOUNDRY_MOLD.get(), ModTileEntity.FOUNDRY_MOLD.get(), level)
                        && hasTicker(ModBlocks.FOUNDRY_CHANNEL.get(), ModTileEntity.FOUNDRY_CHANNEL.get(), level)
                        && hasTicker(ModBlocks.FOUNDRY_OUTLET.get(), ModTileEntity.FOUNDRY_OUTLET.get(), level)
                        && hasTicker(ModBlocks.FOUNDRY_SLAGTAP.get(), ModTileEntity.FOUNDRY_SLAGTAP.get(), level);
                serverChecked = true;
            });
            return;
        }
        if (stage == 2 && serverChecked && ++ticks >= 5) {
            stage = 3;
            check("client_level", mc.level.isClientSide);
            check("no_client_ticker_basin", !hasTicker(ModBlocks.FOUNDRY_BASIN.get(),
                    ModTileEntity.FOUNDRY_BASIN.get(), mc.level));
            check("no_client_ticker_mold", !hasTicker(ModBlocks.FOUNDRY_MOLD.get(),
                    ModTileEntity.FOUNDRY_MOLD.get(), mc.level));
            check("no_client_ticker_channel", !hasTicker(ModBlocks.FOUNDRY_CHANNEL.get(),
                    ModTileEntity.FOUNDRY_CHANNEL.get(), mc.level));
            check("no_client_ticker_outlet", !hasTicker(ModBlocks.FOUNDRY_OUTLET.get(),
                    ModTileEntity.FOUNDRY_OUTLET.get(), mc.level));
            check("no_client_ticker_slagtap", !hasTicker(ModBlocks.FOUNDRY_SLAGTAP.get(),
                    ModTileEntity.FOUNDRY_SLAGTAP.get(), mc.level));
            check("server_tickers_present", serverTickersPresent);
            writeResult();
            mc.stop();
        }
    }

    private static boolean hasTicker(Block block, BlockEntityType<?> type, net.minecraft.world.level.Level level) {
        BlockState state = block.defaultBlockState();
        return ((EntityBlock) block).getTicker(level, state, type) != null;
    }

    private static void check(String name, boolean pass) {
        checks.add(name + "=" + (pass ? "PASS" : "FAIL"));
        if (!pass) failures.add(name);
        System.out.println("HBM_TEST_INFO: check_" + name + "=" + (pass ? "PASS" : "FAIL"));
    }

    private static void writeResult() {
        try {
            Path dir = Path.of(System.getProperty("hbm.test.output", "test-results"));
            Files.createDirectories(dir);
            JsonObject result = new JsonObject();
            result.addProperty("scenario", "foundry_molds_client");
            result.addProperty("status", failures.isEmpty() ? "PASS" : "FAIL");
            result.addProperty("world", System.getProperty("hbm.test.world", "hbm-foundry"));
            result.addProperty("checks", checks.size());
            result.add("failures", new com.google.gson.Gson().toJsonTree(failures));
            Files.writeString(dir.resolve("foundry_molds-client.json"), result.toString());
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
