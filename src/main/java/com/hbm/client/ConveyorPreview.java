package com.hbm.client;

import com.hbm.blocks.network.BlockConveyor;
import com.hbm.items.tool.ConveyorRoute;
import com.hbm.items.tool.ItemConveyorWand;
import com.hbm.util.RefStrings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Сервер и превью используют один планировщик; клиент не ставит блоки. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID, value = Dist.CLIENT)
public final class ConveyorPreview {
    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;
        ItemStack held = mc.player.getMainHandItem();
        if (!(held.getItem() instanceof ItemConveyorWand) || !ItemConveyorWand.selected(held)) held = mc.player.getOffhandItem();
        if (!(held.getItem() instanceof ItemConveyorWand wand) || !ItemConveyorWand.selected(held)) return;
        var tag = held.getTag().getCompound(ItemConveyorWand.ROUTE);
        if (!tag.getString("Dimension").equals(mc.level.dimension().location().toString())) return;
        var end = ItemConveyorWand.endpoint(mc.level, hit.getBlockPos(), hit.getDirection(), true);
        BlockPos start = BlockPos.of(tag.getLong("Pos"));
        var plan = ConveyorRoute.plan(mc.level, wand.kind, start, Direction.from3DDataValue(tag.getInt("Side")),
                end.pos(), end.side(), mc.player.getDirection(), ItemConveyorWand.count(mc.player, wand));
        boolean valid = plan.valid();
        if (plan.error().equals("shortage")) plan = ConveyorRoute.plan(mc.level, wand.kind, start,
                Direction.from3DDataValue(tag.getInt("Side")), end.pos(), end.side(), mc.player.getDirection(), ConveyorRoute.LIMIT);
        var pose = event.getPoseStack();
        pose.pushPose();
        var camera = event.getCamera().getPosition();
        pose.translate(-camera.x, -camera.y, -camera.z);
        var buffers = mc.renderBuffers().bufferSource();
        var lines = buffers.getBuffer(RenderType.lines());
        float red = valid ? 0.15F : 1, green = valid ? 1 : 0.15F;
        for (var block : plan.blocks()) {
            boolean vertical = ((BlockConveyor) block.state().getBlock()).vertical();
            AABB box = new AABB(block.pos()).setMaxY(block.pos().getY() + (vertical ? 1 : 0.25)).inflate(0.002);
            LevelRenderer.renderLineBox(pose, lines, box, red, green, 0.15F, 0.8F);
        }
        if (plan.blocks().isEmpty()) LevelRenderer.renderLineBox(pose, lines, new AABB(hit.getBlockPos().relative(hit.getDirection())).inflate(0.002), red, green, 0.15F, 0.8F);
        buffers.endBatch(RenderType.lines());
        pose.popPose();
    }
}
