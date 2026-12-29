package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerRBMKControl;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.RBMKControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public final class GUIRBMKControl extends AbstractContainerScreen<ContainerRBMKControl> {
    private static final int GRID_X = 10;
    private static final int GRID_Y = 24;
    private static final int CELL_SIZE = 8;
    private static final int[] TYPES = {0xFF202527, 0xFFA8B5C4, 0xFF7CBAB7, 0xFF6D9945,
            0xFF76A2BD, 0xFFBD9668, 0xFF888984, 0xFF535A60};
    private static final int[] GROUPS = {0xFFDE5555, 0xFFD8B751, 0xFF60A862, 0xFF588AD9, 0xFFAB6ED2};
    private static final String[] AUTO_FIELDS = {"heat_low", "heat_high", "level_low", "level_high"};
    private final EditBox[] autoFields = new EditBox[AUTO_FIELDS.length];
    private int group;
    private int curve;
    private Button curveButton;
    private Button monitorCycle;
    private Button monitorAssign;
    private Button monitorClose;
    private final Button[] monitorSelectors = new Button[TileEntityRBMKConsole.SCREEN_COUNT];
    private final int[] synchronizedSettings = new int[5];

    public GUIRBMKControl(ContainerRBMKControl menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 350;
        imageHeight = menu.isAutomatic() ? 160 : 224;
    }

    @Override
    protected void init() {
        super.init();
        if (menu.isAutomatic()) {
            for (int i = 0; i < autoFields.length; i++) {
                synchronizedSettings[i] = menu.value(i);
                autoFields[i] = number(232, 28 + i * 22, 104, i < 2 ? 5 : 3, synchronizedSettings[i]);
            }
            curve = synchronizedSettings[4] = menu.value(4);
            curveButton = addRenderableWidget(Button.builder(curveLabel(), button -> {
                curve = (curve + 1) % 3;
                button.setMessage(curveLabel());
            }).bounds(leftPos + 10, topPos + 122, 216, 18).build());
            button("apply", 232, 122, 104, this::applyAutomatic);
            return;
        }

        button("select_all", 140, 24, 98, () -> send(ContainerRBMKControl.SELECT_ALL));
        button("clear", 242, 24, 98, () -> send(ContainerRBMKControl.CLEAR));
        addRenderableWidget(Button.builder(groupLabel(), button -> {
            group = (group + 1) % 6;
            button.setMessage(groupLabel());
        }).bounds(leftPos + 140, topPos + 48, 98, 18).build());
        button("select_group", 242, 48, 98, () -> {
            if (group < 5) send(ContainerRBMKControl.SELECT_GROUP + group);
        });
        button("assign_group", 140, 72, 98, () -> send(ContainerRBMKControl.ASSIGN_GROUP + (group + 1) % 6));
        button("rotate", 242, 72, 98, () -> send(ContainerRBMKControl.ROTATE));
        EditBox opening = number(140, 98, 64, 3, 0);
        button("apply", 210, 96, 130, () -> {
            int value = parse(opening, 100);
            if (value >= 0) send(ContainerRBMKControl.OPENING + value);
        });
        button("scram", 140, 122, 200, () -> send(ContainerRBMKControl.SCRAM));
        for (int i = 0; i < TileEntityRBMKConsole.SCREEN_COUNT; i++) {
            int screen = i;
            monitorSelectors[i] = addRenderableWidget(Button.builder(Component.literal(Integer.toString(i + 1)),
                    ignored -> send(ContainerRBMKControl.MONITOR_SELECT + screen))
                    .bounds(leftPos + 140 + i * 33, topPos + 149, 30, 18).build());
        }
        monitorCycle = button("monitor_cycle", 10, 177, 105, () -> send(ContainerRBMKControl.MONITOR_CYCLE));
        monitorAssign = button("monitor_assign", 122, 177, 105, () -> send(ContainerRBMKControl.MONITOR_ASSIGN));
        monitorClose = button("monitor_close", 234, 177, 105, () -> send(ContainerRBMKControl.MONITOR_CLOSE));
        refreshMonitorButtons();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (!menu.isAutomatic()) refreshMonitorButtons();
        if (menu.isAutomatic()) {
            for (int i = 0; i < autoFields.length; i++) {
                int value = menu.value(i);
                if (value != synchronizedSettings[i]) {
                    synchronizedSettings[i] = value;
                    autoFields[i].setValue(Integer.toString(value));
                }
            }
            int value = menu.value(4);
            if (value != synchronizedSettings[4]) {
                synchronizedSettings[4] = value;
                curve = value;
                curveButton.setMessage(curveLabel());
            }
        }
    }

    private void refreshMonitorButtons() {
        boolean editing = menu.activeMonitor() >= 0;
        monitorCycle.active = editing;
        monitorAssign.active = editing;
        monitorClose.active = editing;
        for (int i = 0; i < monitorSelectors.length; i++) {
            monitorSelectors[i].active = menu.isLinked() && i != menu.activeMonitor();
        }
    }

    private void applyAutomatic() {
        int[] values = new int[autoFields.length];
        for (int i = 0; i < values.length; i++) {
            values[i] = parse(autoFields[i], i < 2 ? 10_000 : 100);
            if (values[i] < 0) return;
        }
        for (int i = 0; i < values.length; i++) {
            send(i * ContainerRBMKControl.AUTO_SETTING_STRIDE + values[i]);
        }
        send(4 * ContainerRBMKControl.AUTO_SETTING_STRIDE + curve);
    }

    private Component curveLabel() { return Component.translatable("gui.hbm.rbmk.curve_" + curve); }

    private Component groupLabel() {
        return group == 5 ? Component.translatable("gui.hbm.rbmk.no_group")
                : Component.translatable("gui.hbm.rbmk.group", group + 1);
    }

    private Button button(String text, int x, int y, int width, Runnable action) {
        return addRenderableWidget(Button.builder(Component.translatable("gui.hbm.rbmk." + text), button -> action.run())
                .bounds(leftPos + x, topPos + y, width, 18).build());
    }

    private EditBox number(int x, int y, int width, int length, int value) {
        EditBox box = new EditBox(font, leftPos + x, topPos + y, width, 16, Component.empty());
        box.setMaxLength(length);
        box.setFilter(text -> text.chars().allMatch(c -> c >= '0' && c <= '9'));
        box.setValue(Integer.toString(value));
        return addRenderableWidget(box);
    }

    private static int parse(EditBox box, int maximum) {
        if (box.getValue().isEmpty()) return -1;
        int value = Integer.parseInt(box.getValue());
        return value <= maximum ? value : -1;
    }

    private void send(int action) {
        PacketDispatcher.sendToServer(new RBMKControlPacket(menu.containerId, action));
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int cell = cellAt(x, y);
        int type = cell < 0 ? 0 : menu.value(cell) & 7;
        if (button == 0 && (type == 1 || (type != 0 && menu.activeMonitor() >= 0))) {
            send(cell);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    private int cellAt(double x, double y) {
        if (menu.isAutomatic()) return -1;
        double dx = x - leftPos - GRID_X;
        double dy = y - topPos - GRID_Y;
        int grid = TileEntityRBMKConsole.GRID_SIZE;
        return dx >= 0 && dy >= 0 && dx < grid * CELL_SIZE && dy < grid * CELL_SIZE
                ? ((int) dy / CELL_SIZE) * grid + (int) dx / CELL_SIZE : -1;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF25292C);
        if (menu.isAutomatic()) return;
        int grid = TileEntityRBMKConsole.GRID_SIZE;
        for (int i = 0; i < TileEntityRBMKConsole.CELL_COUNT; i++) {
            int x = leftPos + GRID_X + (i % grid) * CELL_SIZE;
            int y = topPos + GRID_Y + (i / grid) * CELL_SIZE;
            int packed = menu.value(i);
            int type = packed & 7;
            int color = TYPES[type];
            int channelGroup = (packed >> 10 & 7) - 1;
            if (type == 1 && channelGroup >= 0 && channelGroup < GROUPS.length) {
                color = GROUPS[channelGroup];
            }
            graphics.fill(x, y, x + CELL_SIZE - 1, y + CELL_SIZE - 1, color);
            if (menu.selected(i)) {
                graphics.renderOutline(x, y, CELL_SIZE, CELL_SIZE, 0xFFFFFFFF);
            }
        }
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 8, 0xFFFFFF, false);
        if (menu.isAutomatic()) {
            for (int i = 0; i < AUTO_FIELDS.length; i++) {
                graphics.drawString(font, Component.translatable("gui.hbm.rbmk." + AUTO_FIELDS[i]),
                        10, 32 + i * 22, 0xE2E5E8, false);
            }
        } else if (!menu.isLinked()) {
            graphics.drawString(font, Component.translatable("gui.hbm.rbmk.unlinked"), 10, 148, 0xE2E5E8, false);
        } else {
            graphics.drawString(font, Component.translatable("gui.hbm.rbmk.monitors"), 10, 154, 0xE2E5E8, false);
            int screen = menu.activeMonitor();
            if (screen >= 0) {
                graphics.drawString(font, Component.translatable("gui.hbm.rbmk.monitor_preview",
                        screen + 1, menu.monitorText(screen)), 10, 204, 0x9EFFB3, false);
            }
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int x, int y, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, x, y, partialTick);
        int cell = cellAt(x, y);
        if (cell >= 0) {
            int packed = menu.value(cell);
            int type = packed & 7;
            if (type != 0) {
                int value = type <= 2 ? packed >> 3 & 127 : packed >> 3;
                graphics.renderTooltip(font, Component.translatable("gui.hbm.rbmk.cell_" + type, value), x, y);
            }
        }
    }
}
