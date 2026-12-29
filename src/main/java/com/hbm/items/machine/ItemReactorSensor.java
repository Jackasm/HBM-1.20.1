package com.hbm.items.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.sound.ModSounds;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

public final class ItemReactorSensor extends Item {
    public ItemReactorSensor() {
        super(new Properties().stacksTo(1));
    }

    // Bind before the reactor can consume the click to open its menu.
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        var pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(ModBlocks.REACTOR_ZIRNOX.get()))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            var tag = stack.getOrCreateTag();
            tag.putInt("x", pos.getX());
            tag.putInt("y", pos.getY());
            tag.putInt("z", pos.getZ());
            tag.putString("dimension", level.dimension().location().toString());
            if (context.getPlayer() != null)
                context.getPlayer()
                        .displayClientMessage(
                                Component.translatable("item.hbm.reactor_sensor.bound"), true);
            level.playSound(null, pos, ModSounds.TECH_BOOP.get(), SoundSource.PLAYERS, 1, 1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        var tag = stack.getTag();
        if (tag == null || !tag.contains("x") || !tag.contains("y") || !tag.contains("z")) {
            lines.add(Component.translatable("item.hbm.reactor_sensor.empty"));
            return;
        }
        lines.add(
                Component.literal(
                        tag.getString("dimension")
                                + " ["
                                + tag.getInt("x")
                                + ", "
                                + tag.getInt("y")
                                + ", "
                                + tag.getInt("z")
                                + "]"));
    }
}
