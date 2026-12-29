package com.hbm.render.model;

import com.hbm.handler.ArmorModHandler;
import com.hbm.items.armor.IRenderableMod;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.vertex.PoseStack;
import com.hbm.util.ResLocation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Render attachments independently of the equipped armor item's model extension. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ArmorAttachmentLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private ArmorAttachmentLayer(RenderLayerParent<T, M> parent) { super(parent); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity,
                       float limbSwing, float limbAmount, float partialTick, float age, float yaw, float pitch) {
        if (entity.isInvisible()) return;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST}) {
            ItemStack armor = entity.getItemBySlot(slot);
            for (int i = 0; i < ArmorModHandler.MOD_SLOTS; i++) {
                ItemStack mod = ArmorModHandler.pryMod(armor, i);
                HumanoidModel<?> model;
                net.minecraft.resources.ResourceLocation texture;
                if (mod.getItem() instanceof com.hbm.items.armor.JetpackBase pack) {
                    model = net.minecraftforge.client.extensions.common.IClientItemExtensions.of(mod)
                            .getHumanoidArmorModel(entity, mod, EquipmentSlot.CHEST, getParentModel());
                    texture = ResLocation.parse(pack.getArmorTexture(mod, entity, EquipmentSlot.CHEST, null));
                } else if (mod.getItem() instanceof IRenderableMod renderable) {
                    model = renderable.getRenderModel(mod, entity);
                    texture = renderable.getRenderTexture(mod, entity);
                } else continue;
                if (model == null || texture == null) continue;
                pose.pushPose();
                if (model instanceof ModelBackTesla) {
                    if (entity.isBaby()) {
                        pose.scale(0.5F, 0.5F, 0.5F);
                        pose.translate(0, 24F / 16F, 0);
                    }
                    getParentModel().body.translateAndRotate(pose);
                    pose.scale(0.0625F, 0.0625F, 0.0625F);
                }
                model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)),
                        light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
                pose.popPose();
            }
        }
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            var renderer = event.getSkin(skin);
            if (renderer != null) attach(renderer);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void attach(LivingEntityRenderer renderer) {
        if (renderer.getModel() instanceof HumanoidModel) {
            renderer.addLayer(new ArmorAttachmentLayer(renderer));
        }
    }
}
