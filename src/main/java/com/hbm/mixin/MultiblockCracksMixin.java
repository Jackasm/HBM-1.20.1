package com.hbm.mixin;

import com.hbm.blocks.BlockDummyable;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.SortedSet;
import java.util.TreeSet;

@Mixin(LevelRenderer.class)
abstract class MultiblockCracksMixin {
    @Shadow private ClientLevel level;
    @Shadow @Final private RenderBuffers renderBuffers;
    @Shadow @Final private Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;

    @Unique
    private final Long2ObjectMap<BlockDestructionProgress> hbm$multiblockProgress = new Long2ObjectOpenHashMap<>();

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void hbm$collectMultiblockProgress(CallbackInfo ci) {
        hbm$multiblockProgress.clear();
        if (level == null) return;

        // Используем только записи Minecraft. Отмена удара и истечение срока работают штатно.
        for (var entry : destructionProgress.long2ObjectEntrySet()) {
            if (entry.getValue().isEmpty()) continue;
            BlockPos hit = BlockPos.of(entry.getLongKey());
            if (!level.hasChunkAt(hit)) continue;
            BlockState state = level.getBlockState(hit);
            if (!(state.getBlock() instanceof BlockDummyable multiblock)) continue;
            BlockPos core = multiblock.findCore(level, hit);
            if (core == null || !level.hasChunkAt(core)) continue;
            BlockState coreState = level.getBlockState(core);
            if (!coreState.is(multiblock) || !multiblock.isCore(coreState)) continue;
            var progress = entry.getValue().last();
            var previous = hbm$multiblockProgress.get(core.asLong());
            if (previous == null || progress.getProgress() > previous.getProgress()) {
                hbm$multiblockProgress.put(core.asLong(), progress);
            }
        }
    }

    @Redirect(method = "renderLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;render(Lnet/minecraft/world/level/block/entity/BlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"))
    private void hbm$renderMultiblockCracks(BlockEntityRenderDispatcher dispatcher, BlockEntity entity,
                                           float partialTick, PoseStack poseStack, MultiBufferSource buffers) {
        var progress = hbm$multiblockProgress.get(entity.getBlockPos().asLong());
        if (progress != null && entity.getBlockState().getBlock() instanceof BlockDummyable) {
            var pose = poseStack.last();
            var decal = new SheetedDecalTextureGenerator(
                    renderBuffers.crumblingBufferSource().getBuffer(ModelBakery.DESTROY_TYPES.get(progress.getProgress())),
                    pose.pose(), pose.normal(), 1);
            // У ядра уже может быть ванильный слой от прямого удара. Рисуем только выбранную стадию.
            var base = renderBuffers.bufferSource();
            buffers = type -> {
                var consumer = base.getBuffer(type);
                return type.affectsCrumbling() ? VertexMultiConsumer.create(decal, consumer) : consumer;
            };
        }
        dispatcher.render(entity, partialTick, poseStack, buffers);
    }

    @Redirect(method = "renderLevel", at = @At(value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/longs/Long2ObjectMap;long2ObjectEntrySet()Lit/unimi/dsi/fastutil/objects/ObjectSet;",
            remap = false))
    private ObjectSet<Long2ObjectMap.Entry<SortedSet<BlockDestructionProgress>>> hbm$expandBakedCracks(
            Long2ObjectMap<SortedSet<BlockDestructionProgress>> vanilla) {
        if (hbm$multiblockProgress.isEmpty()) return vanilla.long2ObjectEntrySet();
        Long2ObjectMap<SortedSet<BlockDestructionProgress>> expanded = new Long2ObjectOpenHashMap<>(vanilla);
        for (var entry : hbm$multiblockProgress.long2ObjectEntrySet()) {
            BlockPos core = BlockPos.of(entry.getLongKey());
            BlockState state = level.getBlockState(core);
            if (!(state.getBlock() instanceof BlockDummyable multiblock)) continue;
            var progress = entry.getValue();
            hbm$addBakedCracks(expanded, core, multiblock, progress);
            for (BlockPos part : multiblock.getFilledPositions(core, state.getValue(BlockDummyable.FACING))) {
                if (!part.equals(core)) hbm$addBakedCracks(expanded, part, multiblock, progress);
            }
        }
        return expanded.long2ObjectEntrySet();
    }

    @Unique
    private void hbm$addBakedCracks(Long2ObjectMap<SortedSet<BlockDestructionProgress>> expanded,
                                   BlockPos pos, BlockDummyable multiblock, BlockDestructionProgress progress) {
        if (!level.hasChunkAt(pos)) return;
        BlockState state = level.getBlockState(pos);
        if (!state.is(multiblock) || state.getRenderShape() != RenderShape.MODEL) return;
        var existing = expanded.get(pos.asLong());
        if (existing != null && !existing.isEmpty() && existing.last().getProgress() >= progress.getProgress()) return;
        var stage = new BlockDestructionProgress(progress.getId(), pos);
        stage.setProgress(progress.getProgress());
        var stages = new TreeSet<BlockDestructionProgress>();
        stages.add(stage);
        expanded.put(pos.asLong(), stages);
    }
}
