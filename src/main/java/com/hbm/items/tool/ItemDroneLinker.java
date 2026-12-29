package com.hbm.items.tool;

import com.hbm.tileentity.network.TileEntityDroneWaypoint;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

public class ItemDroneLinker extends Item {
    public ItemDroneLinker() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        var level = ctx.getLevel();
        var player = ctx.getPlayer();
        var pos = ctx.getClickedPos();
        if (level.getBlockEntity(pos) instanceof com.hbm.tileentity.network.TileEntityDroneStation
                || player == null
                || !(level.getBlockEntity(pos) instanceof TileEntityDroneWaypoint point))
            return InteractionResult.PASS;
        if (!level.mayInteract(player, pos) || !player.mayBuild()) return InteractionResult.FAIL;
        if (!level.isClientSide) {
            var tag = ctx.getItemInHand().getOrCreateTag();
            String dimension = level.dimension().location().toString();
            String message = "start";
            if (tag.contains("Previous")) {
                var prev = BlockPos.of(tag.getLong("Previous"));
                if (dimension.equals(tag.getString("Dimension"))
                        && level.hasChunkAt(prev)
                        && level.mayInteract(player, prev)
                        && level.getBlockEntity(prev) instanceof TileEntityDroneWaypoint source
                        && !(source instanceof com.hbm.tileentity.network.TileEntityDroneStation)) {
                    source.setNext(point.point());
                    message = "linked";
                } else message = "lost";
            }
            tag.putLong("Previous", pos.asLong());
            tag.putString("Dimension", dimension);
            player.displayClientMessage(Component.translatable("hbm.drone." + message), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            stack.removeTagKey("Previous");
            stack.removeTagKey("Dimension");
            player.displayClientMessage(Component.translatable("hbm.drone.clear"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("hbm.drone.link"));
        if (stack.hasTag() && stack.getTag().contains("Previous"))
            lines.add(
                    Component.literal(
                            BlockPos.of(stack.getTag().getLong("Previous")).toShortString()));
    }
}
