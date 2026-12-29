package com.hbm.items.tool;

import com.hbm.entity.ModEntities;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ItemDrone extends Item {
    private final boolean express, loading;

    public ItemDrone(boolean express, boolean loading) {
        super(new Properties());
        this.express = express;
        this.loading = loading;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (ctx.getClickedFace() != Direction.UP) return InteractionResult.PASS;
        Level level = ctx.getLevel();
        if (!level.isClientSide) {
            var drone = ModEntities.DELIVERY_DRONE.get().create(level);
            if (drone == null) return InteractionResult.FAIL;
            drone.configure(express, loading);
            drone.setPos(Vec3.atBottomCenterOf(ctx.getClickedPos().above()));
            if (!level.noCollision(drone) || !level.addFreshEntity(drone))
                return InteractionResult.FAIL;
            if (ctx.getPlayer() == null || !ctx.getPlayer().isCreative())
                ctx.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("hbm.drone.deploy"));
    }
}
