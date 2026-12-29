package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.impl.ItemGunDrill;
import com.hbm.util.RefStrings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client preview of the same cubic excavation area used by the server. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID, value = Dist.CLIENT)
public final class DrillHighlight {
    private DrillHighlight() {}

    @SubscribeEvent
    public static void onBlockHighlight(RenderHighlightEvent.Block event) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        var stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof ItemGunDrill drill)) return;

        int radius = player.isShiftKeyDown() ? 0 : Math.max(0, Math.min(3, drill.radius(stack)));
        var pos = event.getTarget().getBlockPos();
        var camera = event.getCamera().getPosition();
        var box = new AABB(pos).inflate(radius + 0.002D).move(-camera.x, -camera.y, -camera.z);
        LevelRenderer.renderLineBox(event.getPoseStack(), event.getMultiBufferSource().getBuffer(RenderType.lines()),
                box, 0.65F, 0.15F, 0.1F, 0.85F);
        if (radius == 0) event.setCanceled(true);
    }
}
