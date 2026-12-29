package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCatalog;
import com.hbm.items.BobmazonOfferFactory;
import com.hbm.items.BobmazonOffer.Offer;
import com.hbm.items.BobmazonOffer.Requirement;
import com.hbm.items.ModItems;

import com.hbm.network.PacketDispatcher;
import com.hbm.network.server.ItemBobmazonPacket;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.hbm.util.ResLocation;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

import static com.hbm.util.ResLocation.ResLocation;

@OnlyIn(Dist.CLIENT)
public class GUIScreenBobmazon extends AbstractContainerScreen<ContainerCatalog> {

    protected static final ResourceLocation TEXTURE = ResLocation(RefStrings.MODID, "textures/gui/book/gui_bobmazon.png");
    int currentPage = 0;
    List<Offer> offers = new ArrayList<>();
    List<FolderButton> buttons = new ArrayList<>();
    private final Player player;

    public GUIScreenBobmazon(ContainerCatalog menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176 + 41;
        this.imageHeight = 229;
        this.player = Minecraft.getInstance().player;
        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;

        // Загружаем offers на клиенте
        if (player != null) {
            List<Offer> loaded = BobmazonOfferFactory.getOffers(menu.getCatalog());
            if (loaded != null) this.offers = loaded;
        }
    }

    int getPageCount() {
        return Math.max(0, (offers.size() - 1) / 3);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (currentPage < 0) currentPage = 0;
        if (currentPage > getPageCount()) currentPage = getPageCount();

    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        renderCatalogOverlay(graphics, mouseX, mouseY);
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        updateButtons();
    }

    protected void updateButtons() {
        if (!buttons.isEmpty()) buttons.clear();

        for (int i = currentPage * 3; i < Math.min(currentPage * 3 + 3, offers.size()); i++) {
            buttons.add(new FolderButton(leftPos + 34, topPos + 35 + (54 * (int) Math.floor(i)) - currentPage * 3 * 54, offers.get(i)));
        }

        if (currentPage != 0) {
            buttons.add(new FolderButton(leftPos + 25 - 18, topPos + 26 + (27 * 3), 1, "gui.previous"));
        }
        if (currentPage != getPageCount()) {
            buttons.add(new FolderButton(leftPos + 25 + (27 * 4) + 18 + 41, topPos + 26 + (27 * 3), 2, "gui.next"));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            for (FolderButton b : buttons) {
                if (b.isMouseOnButton((int) mouseX, (int) mouseY)) {
                    b.executeAction();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {}

    private void renderCatalogOverlay(GuiGraphics graphics, int mouseX, int mouseY) {
        String page = (currentPage + 1) + "/" + (getPageCount() + 1);
        graphics.drawString(font, page, leftPos + this.imageWidth / 2 - font.width(page) / 2, topPos + 205, 0x404040, false);

        for (FolderButton b : buttons) {
            if (b.isMouseOnButton(mouseX, mouseY)) {
                b.drawString(graphics, mouseX, mouseY);
                return;
            }
        }
        for (int i = currentPage * 3; i < Math.min(currentPage * 3 + 3, offers.size()); i++) {
            int x = leftPos + 35;
            int y = topPos + 54 + (i % 3) * 54;
            if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                Requirement requirement = offers.get(i).requirement;
                boolean unlocked = menu.isUnlocked(requirement);
                var tooltip = new ArrayList<Component>();
                tooltip.add(Component.translatable(unlocked ? "gui.bobmazon.available" : "gui.bobmazon.locked")
                        .withStyle(unlocked ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.RED));
                if (requirement != Requirement.NONE) {
                    tooltip.add(Component.translatable(requirement == Requirement.HIDDEN
                            ? "gui.bobmazon.requires_secret" : "gui.bobmazon.requires", requirement.icon.getHoverName()));
                }
                graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
                return;
            }
        }
    }

    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        for (FolderButton b : buttons) {
            b.drawButton(graphics, b.isMouseOnButton(mouseX, mouseY));
        }
        for (FolderButton b : buttons) {
            b.drawIcon(graphics, b.isMouseOnButton(mouseX, mouseY));
        }

        for (int d = currentPage * 3; d < Math.min(currentPage * 3 + 3, offers.size()); d++) {
            drawRequirement(offers.get(d), graphics, this, leftPos + 34, topPos + 53 + (54 * (int) Math.floor(d)) - currentPage * 3 * 54);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == Minecraft.getInstance().options.keyInventory.getKey().getValue()) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    class FolderButton {

        int xPos;
        int yPos;
        int type;
        String info;
        Offer offer;

        public FolderButton(int x, int y, int t, String i) {
            xPos = x;
            yPos = y;
            type = t;
            info = i;
        }

        public FolderButton(int x, int y, Offer offer) {
            xPos = x;
            yPos = y;
            type = 0;
            this.offer = offer;
        }

        public boolean isMouseOnButton(int mouseX, int mouseY) {
            return xPos <= mouseX && xPos + 18 > mouseX && yPos < mouseY && yPos + 18 >= mouseY;
        }

        public void drawButton(GuiGraphics graphics, boolean hovered) {
            graphics.blit(TEXTURE, xPos, yPos, hovered ? 176 + 41 + 18 : 176 + 41, type == 1 ? 18 : (type == 2 ? 36 : 0), 18, 18);
        }

        public void drawIcon(GuiGraphics graphics, boolean hovered) {
            if (offer != null) {
                graphics.renderFakeItem(offer.offer, xPos + 1, yPos + 1);
            }
        }

        public void drawString(GuiGraphics graphics, int x, int y) {
            if (offer != null) graphics.renderTooltip(font, offer.offer, x, y);
            else if (info != null && !info.isEmpty()) graphics.renderTooltip(font, Component.translatable(info), x, y);
        }

        public void executeAction() {
            Minecraft.getInstance().getSoundManager().play(
                    SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
            if (type == 0) {
                PacketDispatcher.sendToServer(new ItemBobmazonPacket(player, offer));
            } else if (type == 1) {
                if (currentPage > 0) currentPage--;
                updateButtons();
            } else if (type == 2) {
                if (currentPage < getPageCount()) currentPage++;
                updateButtons();
            }
        }
    }

    private void drawRequirement(Offer entry, GuiGraphics graphics, GUIScreenBobmazon gui, int x, int y) {
            graphics.blit(TEXTURE, x + 19, y - 4, 176 + 41, 62, 39, 8);
            if (entry.rating > 0) graphics.blit(TEXTURE, x + 19, y - 4, 176 + 41, 54, Math.min(39, entry.rating), 8);

            String count = "";
            if (entry.offer.getCount() > 1) count = " x" + entry.offer.getCount();

            PoseStack poseStack = graphics.pose();
            poseStack.pushPose();
            float scale = 0.5F;
            poseStack.scale(scale, scale, scale);
            graphics.drawString(gui.font, entry.offer.getHoverName().getString() + count, (int) ((x + 20) / scale), (int) ((y - 12) / scale), 0x404040, false);
            poseStack.popPose();

            graphics.renderFakeItem(new ItemStack(ModItems.BOTTLE_CAP.get()), x + 60, y - 6);
            graphics.drawString(gui.font, Integer.toString(entry.cost), x + 78, y - 3, 0x404040, false);

            poseStack.pushPose();
            poseStack.scale(0.5F, 0.5F, 0.5F);

            if (!entry.author.isEmpty()) {
                graphics.drawString(gui.font, "- " + entry.author, (x + 20) * 2, (y + 18) * 2, 0x222222, false);
            }
            graphics.drawString(gui.font, "No Ratings".equals(entry.comment) ? Component.translatable("gui.bobmazon.no_ratings") : Component.literal(entry.comment), (x + 20) * 2, (y + 8) * 2, 0x222222, false);

            poseStack.popPose();

            boolean unlocked = menu.isUnlocked(entry.requirement);
            if (entry.requirement != Requirement.NONE) {
                graphics.renderFakeItem(entry.requirement.icon, x + 1, y + 1);
                // Статус поверх предмета, выше слоя отрисовки его модели.
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 300);
                drawAccessMark(graphics, x + 10, y + 10, unlocked);
                graphics.pose().popPose();
            } else {
                drawAccessMark(graphics, x + 5, y + 5, true);
            }
        }
    private static void drawAccessMark(GuiGraphics graphics, int x, int y, boolean unlocked) {
        graphics.fill(x - 1, y - 1, x + 9, y + 9, 0xff303030);
        int color = unlocked ? 0xff65e56b : 0xffff6666;
        if (unlocked) {
            graphics.fill(x, y + 4, x + 2, y + 6, color);
            graphics.fill(x + 2, y + 6, x + 4, y + 8, color);
            for (int i = 0; i < 5; i++) graphics.fill(x + 3 + i, y + 5 - i, x + 5 + i, y + 7 - i, color);
        } else {
            graphics.fill(x + 2, y, x + 6, y + 1, color);
            graphics.fill(x + 1, y + 1, x + 2, y + 4, color);
            graphics.fill(x + 6, y + 1, x + 7, y + 4, color);
            graphics.fill(x, y + 3, x + 8, y + 8, color);
            graphics.fill(x + 3, y + 5, x + 5, y + 7, 0xff303030);
        }
    }
}
