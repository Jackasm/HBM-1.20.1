package com.hbm.items.machine;

import com.hbm.blocks.machine.rbmk.RBMKColumn;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public final class ItemRBMKLid extends Item {
    private final RBMKColumn.Lid lid;

    public ItemRBMKLid(Properties properties, RBMKColumn.Lid lid) {
        super(properties);
        this.lid = lid;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        var pos = context.getClickedPos();
        if (player == null || !(level.getBlockState(pos).getBlock() instanceof RBMKColumn column)
                || !column.installLid(level, pos, lid)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
