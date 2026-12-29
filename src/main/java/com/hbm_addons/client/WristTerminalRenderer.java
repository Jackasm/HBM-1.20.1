package com.hbm_addons.client;

import com.hbm.util.RefStrings;
import com.hbm_addons.config.AddonConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Наручный корпус отдельно от костюма: геометрию можно заменить на OBJ. */
public final class WristTerminalRenderer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/addons/wrist_terminal.png");
    private final ModelPart shell = createModel();

    public WristTerminalRenderer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    private static ModelPart createModel() {
        MeshDefinition mesh = new MeshDefinition();
        // Координаты относительно центра запястья; запас под рукава брони.
        mesh.getRoot().addOrReplaceChild("case", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, 3, -4.7F, 4, 8, 1.3F)
                .texOffs(32, 0).addBox(2, 6, -4.4F, 0.8F, 1.5F, 1), PartPose.ZERO);
        // Два поперечных ремня держат продольный корпус на предплечье.
        for (int i = 0; i < 2; i++) {
            float y = i == 0 ? 4 : 9;
            mesh.getRoot().addOrReplaceChild("strap_" + i, CubeListBuilder.create()
                    .texOffs(0, 16).addBox(-4.1F, y, 3.4F, 8.6F, 1.2F, 0.6F)
                    .texOffs(0, 16).addBox(-4.1F, y, -4, 8.6F, 1.2F, 0.6F)
                    .texOffs(0, 24).addBox(-4.1F, y, -3.4F, 0.6F, 1.2F, 6.8F)
                    .texOffs(0, 24).addBox(3.9F, y, -3.4F, 0.6F, 1.2F, 6.8F), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    private static boolean visible(AbstractClientPlayer player) {
        return AddonConfig.enableQuests && IntroClientState.terminalInstalled()
                && Minecraft.getInstance().player != null
                && player.getUUID().equals(Minecraft.getInstance().player.getUUID())
                && !player.isInvisible() && !player.isSpectator();
    }

    private static HumanoidArm wrist(AbstractClientPlayer player) { return player.getMainArm().getOpposite(); }

    private static float size(AbstractClientPlayer player) {
        return player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem() instanceof net.minecraft.world.item.ArmorItem ? 1F : 0.6F;
    }

    private static void draw(ModelPart shell, PoseStack pose, MultiBufferSource buffers, int light, float size) {
        pose.scale(size, 1, size);
        shell.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        // Светящийся дисплей — отдельная плоскость, погашенный терминал остаётся на руке.
        boolean active = IntroClientState.hasTerminal();
        var consumer = buffers.getBuffer(active ? RenderType.entityTranslucentEmissive(TEXTURE)
                : RenderType.entityCutoutNoCull(TEXTURE));
        var matrix = pose.last().pose();
        var normal = pose.last().normal();
        float z = -4.71F / 16;
        float top = active ? 0.5F : 0.75F;
        int screenLight = active ? LightTexture.FULL_BRIGHT : light;
        // Длинная сторона изображения, как и корпуса, направлена вдоль руки.
        screenVertex(consumer, matrix, normal, -1.5F, 3.7F, z, 0.5F, top + 0.25F, screenLight);
        screenVertex(consumer, matrix, normal, -1.5F, 10.3F, z, 1, top + 0.25F, screenLight);
        screenVertex(consumer, matrix, normal, 1.5F, 10.3F, z, 1, top, screenLight);
        screenVertex(consumer, matrix, normal, 1.5F, 3.7F, z, 0.5F, top, screenLight);
    }

    private static void screenVertex(com.mojang.blaze3d.vertex.VertexConsumer consumer, org.joml.Matrix4f matrix,
            org.joml.Matrix3f normal, float x, float y, float z, float u, float v, int light) {
        consumer.vertex(matrix, x / 16, y / 16, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0, 0, -1).endVertex();
    }

    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
            float limbSwing, float limbAmount, float partialTick, float age, float yaw, float pitch) {
        if (!visible(player)) return;
        HumanoidArm arm = wrist(player);
        pose.pushPose();
        (arm == HumanoidArm.LEFT ? getParentModel().leftArm : getParentModel().rightArm).translateAndRotate(pose);
        float center = "slim".equals(player.getModelName()) ? 0.5F : 1F;
        pose.translate((arm == HumanoidArm.LEFT ? center : -center)/16, 0, 0);
        draw(shell, pose, buffers, light, size(player));
        pose.popPose();
    }

    @Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void layers(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                var renderer = event.<net.minecraft.client.renderer.entity.player.PlayerRenderer>getSkin(skin);
                if (renderer != null) renderer.addLayer(new WristTerminalRenderer(renderer));
            }
        }
    }

    @Mod.EventBusSubscriber(modid = RefStrings.MODID, value = Dist.CLIENT)
    public static final class Hands {
        private static final ModelPart MODEL = createModel();

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void arm(RenderArmEvent event) {
            if (!visible(event.getPlayer()) || event.getArm() != wrist(event.getPlayer())) return;
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            // Ванильная кисть первого лица сбрасывает вращение руки перед отрисовкой.
            boolean left = event.getArm() == HumanoidArm.LEFT;
            boolean slim = "slim".equals(event.getPlayer().getModelName());
            pose.translate((left ? 5F : -5F)/16, (slim ? 2.5F : 2F)/16, 0);
            pose.mulPose(Axis.ZP.rotation(left ? -0.1F : 0.1F));
            pose.translate((left ? 1 : -1) * (slim ? 0.5F : 1F)/16, 0, 0);
            draw(MODEL, pose, event.getMultiBufferSource(), event.getPackedLight(), size(event.getPlayer()));
            pose.popPose();
        }

    }
}
