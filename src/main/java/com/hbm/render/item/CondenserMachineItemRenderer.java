package com.hbm.render.item;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

/** OBJ inventory renderer shared by the two cooling towers and powered condenser. */
public class CondenserMachineItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final HFRWavefrontObject model;
    private final ResourceLocation texture;

    public CondenserMachineItemRenderer(String asset) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        model = new HFRWavefrontObject(ResLocation.ResLocation("models/block/machines/" + asset + ".obj"));
        texture = ResLocation.ResLocation("textures/block/machines/" + asset + ".png");
    }

    @Override public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
                                       @NotNull PoseStack pose, @NotNull MultiBufferSource buffer,
                                       int light, int overlay) {
        Item item = stack.getItem();

        pose.pushPose();
        pose.translate(0.5D, 0.5D, 0.5D);
        pose.mulPose(Axis.XP.rotationDegrees(25F));
        pose.mulPose(Axis.YP.rotationDegrees(45F));

        float scale = context == ItemDisplayContext.GUI ? 0.13F : 0.2F;


        if (item == ModBlocks.RED_PYLON_LARGE.get().asItem()) {
            pose.translate(0.0D, -0.4D, 0.0D);
            scale *= 0.45F;
        } else if (item == ModBlocks.CHIMNEY_BRICK.get().asItem() || item == ModBlocks.CHIMNEY_INDUSTRIAL.get().asItem()) {
            pose.translate(0.0D, -0.4D, 0.0D);
            scale *= item == ModBlocks.CHIMNEY_BRICK.get().asItem() ? 0.5F : 0.3F;
        } else if (item == ModBlocks.MACHINE_TOWER_SMALL.get().asItem()){
            pose.translate(0.0D, -0.4D, 0.0D);
            scale *= 0.35F;
        } else if (item == ModBlocks.MACHINE_TOWER_LARGE.get().asItem()) {
            pose.translate(0.0D, -0.3D, 0.0D);
            scale *= 0.4F;
        } else if (item == ModBlocks.MACHINE_CONDENSER_POWERED.get().asItem()){
            pose.translate(0.0D, -0.2D, 0.0D);
            scale *= 1.0F;
        } else if (item == ModBlocks.MACHINE_ROCKMILL.get().asItem()){
            pose.translate(0.0D, -0.2D, 0.0D);
            scale *= 1.0F;
        } else if (item == ModBlocks.HEATER_ELECTRIC.get().asItem()){
            pose.translate(-0.1D, -0.2D, 0.0D);
            scale *= 1.5F;
        }

        if (item == ModBlocks.MACHINE_DEUTERIUM_TOWER.get().asItem()
                || item == ModBlocks.MACHINE_ANNIHILATOR.get().asItem()) {
            pose.translate(0, -0.36, 0);
            scale *= 0.6F;
        }

        pose.scale(scale, scale, scale);



        if (item == ModBlocks.MACHINE_ANNIHILATOR.get().asItem()) {
            model.renderAllExcept(pose, buffer, "Belt", texture, light, overlay);
            model.renderPart(pose, buffer, "Belt", com.hbm.render.tileentity.RenderAnnihilator.BELT, light, overlay);
        } else {
            model.renderAll(pose, buffer, texture, light, overlay);
        }
        pose.popPose();
    }
}
