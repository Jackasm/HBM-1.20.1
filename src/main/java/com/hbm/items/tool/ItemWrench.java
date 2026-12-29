package com.hbm.items.tool;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.network.TileEntityPipelineBase;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class ItemWrench extends ModSword {

    public ItemWrench(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockPos pos = context.getClickedPos();
        InteractionHand hand = context.getHand();

        if (player == null) return InteractionResult.PASS;

        if (world.getBlockEntity(pos) instanceof com.hbm.tileentity.network.PipeAnchor anchor) {
            if (!world.isClientSide) {
                if (player.isShiftKeyDown()) {
                    anchor.disconnectAll();
                    stack.getOrCreateTag().remove("pneumaticAnchor");
                } else {
                    var tag = stack.getOrCreateTag();
                    if (!tag.contains("pneumaticAnchor")) {
                        var selection = new net.minecraft.nbt.CompoundTag();
                        selection.putLong("pos", pos.asLong());
                        selection.putString("dimension", world.dimension().location().toString());
                        tag.put("pneumaticAnchor", selection);
                        player.displayClientMessage(Component.translatable("hbm.text.pipe_start"), true);
                    } else {
                        var selection = tag.getCompound("pneumaticAnchor");
                        BlockPos firstPos = BlockPos.of(selection.getLong("pos"));
                        boolean connected = selection.getString("dimension").equals(world.dimension().location().toString())
                                && world.hasChunkAt(firstPos)
                                && world.getBlockEntity(firstPos) instanceof com.hbm.tileentity.network.PipeAnchor first
                                && first.connect(anchor);
                        player.displayClientMessage(Component.translatable(connected ? "hbm.text.pipe_end" : "hbm.text.pipe_error"), true);
                        tag.remove("pneumaticAnchor");
                    }
                }
            }
            if (!world.isClientSide && stack.hasTag() && stack.getTag().isEmpty()) stack.setTag(null);
            return InteractionResult.sidedSuccess(world.isClientSide);
        }

        if (!player.isShiftKeyDown()) {
            Block b = world.getBlockState(pos).getBlock();

            if (b instanceof BlockDummyable dummyable) {
                BlockPos core = dummyable.findCore(world, pos);
                if (core != null) {
                    pos = core;
                }
            }

            BlockEntity te = world.getBlockEntity(pos);

            if (te != null && te instanceof TileEntityPipelineBase pipeline) {

                if (stack.getTag() == null) {
                    stack.getOrCreateTag().putInt("x", pos.getX());
                    stack.getOrCreateTag().putInt("y", pos.getY());
                    stack.getOrCreateTag().putInt("z", pos.getZ());

                    if (!world.isClientSide) {
                        player.displayClientMessage(Component.translatable("hbm.text.pipe_start"), true);
                    }
                } else if (!world.isClientSide) {
                    int x1 = stack.getTag().getInt("x");
                    int y1 = stack.getTag().getInt("y");
                    int z1 = stack.getTag().getInt("z");

                    BlockEntity teFirst = world.getBlockEntity(new BlockPos(x1, y1, z1));
                    if (teFirst instanceof TileEntityPipelineBase first) {

                        switch (TileEntityPipelineBase.canConnect(first, pipeline)) {
                            case 0:
                                first.addConnection(pos.getX(), pos.getY(), pos.getZ());
                                pipeline.addConnection(x1, y1, z1);
                                player.displayClientMessage(Component.translatable("hbm.text.pipe_end"), true);
                                break;
                            case 1:
                                player.displayClientMessage(Component.translatable("hbm.text.pipe_error_pipes_are_not_the_same_type"), true);
                                break;
                            case 2:
                                player.displayClientMessage(Component.translatable("hbm.text.pipe_error_cannot_connect_to_the_same_pipe_ancho"), true);
                                break;
                            case 3:
                                player.displayClientMessage(Component.translatable("hbm.text.pipe_error_pipe_anchor_is_too_far_away"), true);
                                break;
                            case 4:
                                player.displayClientMessage(Component.translatable("hbm.text.pipe_error_pipe_anchor_fluid_types_do_not_match"), true);
                                break;
                        }

                    } else {
                        player.displayClientMessage(Component.translatable("hbm.text.pipe_error"), true);
                    }
                    stack.getTag().remove("x");
                    stack.getTag().remove("y");
                    stack.getTag().remove("z");
                    if (stack.getTag().isEmpty()) {
                        stack.setTag(null);
                    }
                }

                player.swing(hand);
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        Level world = target.level();
        Vec3 look = attacker.getLookAngle();

        double dX = look.x * 0.5;
        double dY = look.y * 0.5;
        double dZ = look.z * 0.5;

        target.setDeltaMovement(target.getDeltaMovement().add(dX, dY, dZ));
        world.playSound(null, target.getX(), target.getY(), target.getZ(),
                net.minecraft.sounds.SoundEvents.ANVIL_LAND, target.getSoundSource(),
                3.0F, 0.75F);

        return false;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        if (stack.hasTag() && Objects.requireNonNull(stack.getTag()).contains("x")) {
            tooltip.add(Component.translatable("hbm.text.pipe_start_x", stack.getTag().getInt("x"))
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("hbm.text.pipe_start_y", stack.getTag().getInt("y"))
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("hbm.text.pipe_start_z", stack.getTag().getInt("z"))
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("item.wrench.tooltip")
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level,
                              @NotNull Entity entity, int slot, boolean selected) {
        if (level.isClientSide && stack.hasTag() && Objects.requireNonNull(stack.getTag()).contains("x")) {
            Vec3 vec = new Vec3(
                    entity.getX() - stack.getTag().getInt("x"),
                    entity.getY() - stack.getTag().getInt("y"),
                    entity.getZ() - stack.getTag().getInt("z")
            );

            double distance = vec.length();
            String text = stack.getHoverName().getString() + ": " + (int) distance + "m";

            // Отображаем тултип (нужен свой способ)
            // В 1.20.1 нет прямого аналога MainRegistry.proxy.displayTooltip
            // Можно использовать событие RenderGameOverlayEvent для отображения
            // Или сохранить в NBT и отобразить через HUD
        }
    }
}