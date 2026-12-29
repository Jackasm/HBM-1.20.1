package com.hbm_addons.carry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "hbm", value = Dist.CLIENT)
public final class CarryClient {
    private static final Map<UUID, ItemStack> VISUALS = new HashMap<>();

    private static int lockedSlot = -1;
    private static boolean localCarrying() {
        var player = Minecraft.getInstance().player;
        return player != null && VISUALS.containsKey(player.getUUID());
    }

    private CarryClient() {}

    public static void sync(UUID player, ItemStack visual) {
        if (visual.isEmpty()) VISUALS.remove(player);
        else VISUALS.put(player, visual);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        VISUALS.clear();
        lockedSlot = -1;
    }

    @SubscribeEvent public static void scroll(net.minecraftforge.client.event.InputEvent.MouseScrollingEvent event) {
        if (localCarrying()) event.setCanceled(true);
    }

    @SubscribeEvent public static void screen(net.minecraftforge.client.event.ScreenEvent.Opening event) {
        if (localCarrying() && event.getNewScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)
            event.setCanceled(true);
    }

    @SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        var mc = Minecraft.getInstance();
        if (!localCarrying()) { lockedSlot = -1; return; }
        if (lockedSlot < 0) lockedSlot = mc.player.getInventory().selected;
        mc.player.getInventory().selected = lockedSlot;
        for (var key : mc.options.keyHotbarSlots) while (key.consumeClick()) {}
        while (mc.options.keySwapOffhand.consumeClick()) {}
        if (mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) mc.player.closeContainer();
    }

    @SubscribeEvent public static void posePlayer(RenderPlayerEvent.Pre event) {
        if (!VISUALS.containsKey(event.getEntity().getUUID())) return;
        var model = event.getRenderer().getModel();
        if (event.getEntity().getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT)
            model.rightArmPose = net.minecraft.client.model.HumanoidModel.ArmPose.CROSSBOW_HOLD;
        else model.leftArmPose = net.minecraft.client.model.HumanoidModel.ArmPose.CROSSBOW_HOLD;
    }

    private static void renderBlock(ItemStack stack, PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffer, int light) {
        var mc = Minecraft.getInstance();
        if (stack.getItem() instanceof net.minecraft.world.item.BlockItem item) {
            pose.pushPose();
            pose.translate(-.5, -.5, -.5);
            mc.getBlockRenderer().renderSingleBlock(item.getBlock().defaultBlockState(), pose, buffer, light,
                    net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    @SubscribeEvent public static void hand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ItemStack stack = VISUALS.get(mc.player.getUUID());
        if (stack == null) return;
        event.setCanceled(true);
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0, -.45, -.85);
        pose.scale(.85F, .85F, .85F);
        renderBlock(stack, pose, event.getMultiBufferSource(), event.getPackedLight());
        pose.popPose();
    }

    @SubscribeEvent public static void player(RenderPlayerEvent.Post event) {
        var entity = event.getEntity();
        ItemStack stack = VISUALS.get(entity.getUUID());
        if (stack == null) return;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180F - entity.yBodyRot));
        pose.translate(0, 1.05, -.55);
        pose.scale(.8F, .8F, .8F);
        renderBlock(stack, pose, event.getMultiBufferSource(), event.getPackedLight());
        pose.popPose();
    }
}
