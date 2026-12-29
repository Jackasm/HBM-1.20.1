package com.hbm.items.tool;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.blocks.machine.rbmk.RBMKConsole;
import com.hbm.blocks.machine.rbmk.RBMKCraneConsole;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKCrane;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKDisplay;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public final class ItemRBMKTool extends Item {
    public ItemRBMKTool(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult onItemUseFirst(net.minecraft.world.item.ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        Block block = level.getBlockState(pos).getBlock();
        if (player == null) return InteractionResult.PASS;
        if (level.getBlockEntity(pos) instanceof TileEntityRBMKDisplay display) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            CompoundTag tag = stack.getOrCreateTag();
            boolean linked = tag.contains("rbmkTarget", Tag.TAG_LONG)
                    && level.dimension().location().toString().equals(tag.getString("rbmkDimension"))
                    && display.link(BlockPos.of(tag.getLong("rbmkTarget")));
            player.displayClientMessage(Component.translatable(linked ? "message.hbm.rbmk.tool_linked"
                    : "message.hbm.rbmk.tool_unlinked"), true);
            return InteractionResult.CONSUME;
        }
        if (!(block instanceof BlockDummyable dummy)
                || !(block instanceof RBMKConsole || block instanceof RBMKCraneConsole || block instanceof RBMKColumn column && !column.kind().isStandalone())) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockPos core = dummy.findCore(level, pos);
        if (core == null) {
            return InteractionResult.PASS;
        }
        CompoundTag tag = stack.getOrCreateTag();
        String dimension = level.dimension().location().toString();
        if (block instanceof RBMKColumn) {
            tag.putLong("rbmkTarget", core.asLong());
            tag.putString("rbmkDimension", dimension);
            player.displayClientMessage(Component.translatable("message.hbm.rbmk.tool_target",
                    core.getX(), core.getY(), core.getZ()), true);
        } else {
            var machine = level.getBlockEntity(core);
            boolean linked = false;
            if (tag.contains("rbmkTarget", Tag.TAG_LONG) && dimension.equals(tag.getString("rbmkDimension"))) {
                BlockPos target = BlockPos.of(tag.getLong("rbmkTarget"));
                if (machine instanceof TileEntityRBMKConsole console) linked = console.link(target);
                else if (machine instanceof TileEntityRBMKCrane crane) linked = crane.link(target);
            }
            player.displayClientMessage(Component.translatable(linked ? "message.hbm.rbmk.tool_linked"
                    : "message.hbm.rbmk.tool_unlinked"), true);
        }
        return InteractionResult.CONSUME;
    }
}
