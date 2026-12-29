package com.hbm_addons.test;

import com.hbm.blocks.MultiblockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Стенд для #204: сколько заглушек поставила генерация и сколько тегов
 * {@code DUMMY} осталось после загрузки чанков.
 *
 * <p>Прошлая приёмка ловила «0 предупреждений» на чанках спавна, где мультиблоков
 * нет вовсе, — то есть зелёный результат ничего не доказывал. Здесь две величины
 * считаются вместе: {@code dummies_placed} (работа генерации) и {@code orphan_tags}
 * (осиротевшие теги). Ноль предупреждений при нуле заглушек — не PASS, а
 * провал проверки {@code multiblocks_generated}: регион выбран неудачно.</p>
 *
 * <p>Считаются только предупреждения, пришедшие за время сценария: appender
 * вешается на логгер {@code LevelChunk} перед первым чанком и снимается перед
 * отчётом. Пара строк на одно место сводится к одному событию — вторая строка
 * ({@code Tried to load a block entity for block ... failed}) того же места
 * относится к тому же отказу.</p>
 *
 * <p>Регион задаётся свойствами {@code -Phbm.dbe.cx/cz/size}: на уже
 * сгенерированных чанках предупреждений не будет, поэтому каждый прогон — новый
 * квадрат. Регион проверяется на мультиблоки самим сценарием, а не на глаз.</p>
 */
public class DummyBlockEntityTestRunner extends TestRunner {

    private static final int SIZE = intProperty("hbm.dbe.size", 16);
    private static final int BASE_CX = intProperty("hbm.dbe.cx", 60000);
    private static final int BASE_CZ = intProperty("hbm.dbe.cz", 60000);

    private static final String LOGGER_NAME = "net.minecraft.world.level.chunk.LevelChunk";
    private static final String ORPHAN = "Tried to load a DUMMY block entity";
    private static final String BROKEN = "Tried to load a block entity for block";

    private final List<String> positions = new ArrayList<>();
    private final Map<String, String> blocksByPos = new LinkedHashMap<>();
    private CountingAppender appender;
    private Logger logger;

    private int cursor = 0;
    private int chunks = 0;
    private int orphanTags = 0;
    private int brokenTags = 0;
    private String lastOrphanPos;

    public DummyBlockEntityTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        MultiblockUtil.resetDummiesPlaced();
        appender = new CountingAppender();
        appender.start();
        logger = (Logger) LogManager.getLogger(LOGGER_NAME);
        logger.addAppender(appender);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (cursor < SIZE * SIZE) {
            int cx = BASE_CX + cursor % SIZE;
            int cz = BASE_CZ + cursor / SIZE;
            level.getChunk(cx, cz);
            chunks++;
            cursor++;
            if (cursor % 32 == 0) progress("chunks_" + cursor);
            return false;
        }

        report();
        return true;
    }

    private void report() {
        detach();

        long dummies = MultiblockUtil.dummiesPlaced();
        metric("chunks", chunks);
        metric("dummies_placed", dummies);
        metric("orphan_tags", orphanTags);
        metric("broken_tags", brokenTags);
        metric("unique_positions", positions.size());
        metric("top_positions", topPositions(5));
        metric("seed", level.getSeed());
        metric("sites", sitePalettes(4));
        info("region", BASE_CX + "," + BASE_CZ + " size " + SIZE);

        boolean ok = true;
        ok &= expect("region_generated", chunks == SIZE * SIZE);
        ok &= expect("multiblocks_generated", dummies > 0);
        ok &= expect("orphan_tags_zero", orphanTags == 0);
        finish(ok);
    }

    /**
     * Палитра вокруг осиротевших тегов: сам блок air ничего не говорит, а соседи
     * называют структуру, которая его оставила. Снимок делается в отчёте, когда
     * генерация уже закончена.
     */
    private String sitePalettes(int limit) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(limit, positions.size()); i++) {
            String raw = positions.get(i);
            BlockPos pos = parsePos(raw);
            if (pos == null) continue;
            Map<String, Integer> palette = new LinkedHashMap<>();
            for (int dx = -2; dx <= 2; dx++) {
                for (int dy = -2; dy <= 2; dy++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        BlockState state = level.getBlockState(pos.offset(dx, dy, dz));
                        if (state.isAir()) continue;
                        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
                        palette.merge(id, 1, Integer::sum);
                    }
                }
            }
            if (sb.length() > 0) sb.append('|');
            sb.append(raw).append(':');
            int shown = 0;
            for (Map.Entry<String, Integer> e : palette.entrySet()) {
                if (shown++ >= 4) break;
                sb.append(e.getKey()).append('=').append(e.getValue()).append(',');
            }
        }
        return sb.toString();
    }

    private static BlockPos parsePos(String raw) {
        String[] parts = raw.split(",");
        if (parts.length != 3) return null;
        try {
            return new BlockPos(Integer.parseInt(parts[0].trim()),
                    Integer.parseInt(parts[1].trim()),
                    Integer.parseInt(parts[2].trim()));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private String topPositions(int limit) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(limit, positions.size()); i++) {
            String pos = positions.get(i);
            if (sb.length() > 0) sb.append(';');
            sb.append(pos).append("=").append(blocksByPos.getOrDefault(pos, "?"));
        }
        return sb.toString();
    }

    private void detach() {
        if (logger != null && appender != null) {
            logger.removeAppender(appender);
            appender.stop();
            appender = null;
            logger = null;
        }
    }

    private static int intProperty(String key, int fallback) {
        String raw = System.getProperty(key);
        if (raw == null || raw.isEmpty()) return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /** Считает предупреждения логгера чанков; одна пара строк — одно событие. */
    private final class CountingAppender extends AbstractAppender {
        CountingAppender() {
            super("hbm-dummy-counter", null, null, false, Property.EMPTY_ARRAY);
        }

        @Override
        public void append(LogEvent event) {
            String message = event.getMessage().getFormattedMessage();
            String pos = extract(message, "BlockPos{x=", "}");
            String block = between(message, "Block{", "}");

            if (message.startsWith(ORPHAN)) {
                orphanTags++;
                lastOrphanPos = pos;
                addPosition(pos, block);
            } else if (message.startsWith(BROKEN)) {
                // Парная строка к DUMMY того же места — тот же отказ, не второй.
                if (pos != null && pos.equals(lastOrphanPos)) {
                    lastOrphanPos = null;
                    return;
                }
                brokenTags++;
                addPosition(pos, block);
            }
        }

        private void addPosition(String pos, String block) {
            if (pos == null || positions.contains(pos)) return;
            if (positions.size() >= 200) return;
            positions.add(pos);
            blocksByPos.put(pos, block == null ? "?" : block);
        }
    }

    private static String extract(String text, String from, String to) {
        int start = text.indexOf(from);
        if (start < 0) return null;
        start += from.length();
        int end = text.indexOf(to, start);
        if (end < 0) return null;
        return text.substring(start, end).replace(", y=", ",").replace(", z=", ",");
    }

    private static String between(String text, String from, String to) {
        int start = text.indexOf(from);
        if (start < 0) return null;
        start += from.length();
        int end = text.indexOf(to, start);
        if (end < 0) return null;
        return text.substring(start, end);
    }

    private boolean expect(String name, boolean pass) {
        check(name, pass);
        return pass;
    }
}
