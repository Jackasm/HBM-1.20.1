package com.hbm.render.item;

import com.hbm.render.model.FoundryTankModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import java.util.Set;

/** Предмет и установленный бак используют одну геометрию; позы задаёт item JSON. */
public final class RenderFoundryTankItem extends BlockEntityWithoutLevelRenderer {
    public RenderFoundryTankItem(){super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels());}
    @Override public void renderByItem(@NotNull ItemStack stack,@NotNull ItemDisplayContext context,@NotNull PoseStack pose,
                                      @NotNull MultiBufferSource buffers,int light,int overlay){
        FoundryTankModel.shell(pose,buffers,light,overlay,Set.of(),Set.of());
    }
}
