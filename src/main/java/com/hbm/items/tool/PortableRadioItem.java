package com.hbm.items.tool;

import com.hbm.inventory.gui.PortableRadioScreen;
import com.hbm.tileentity.network.RTTYSystem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public final class PortableRadioItem extends Item {
    public static final String CHANNEL = "chan";
    public static final int MAX_LENGTH = 15;
    public enum Mode { PAGER, DESIGNATOR }
    private final Mode mode;

    public PortableRadioItem(Mode mode) {
        super(new Properties().stacksTo(1));
        this.mode = mode;
    }

    private static String channel(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getString(CHANNEL) : "";
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hbm.radio.channel", channel(stack)));
        tooltip.add(Component.translatable(getDescriptionId() + ".hint"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String channel = channel(stack);
        if (mode == Mode.PAGER || player.isShiftKeyDown() || channel.isEmpty()) {
            if (level.isClientSide) PortableRadioScreen.open(hand, channel);
        } else if (!level.isClientSide) {
            HitResult hit = player.pick(300, 1, false);
            if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
                var pos = block.getBlockPos().relative(block.getDirection());
                RTTYSystem.broadcast(level, channel, pos.getX() + ":" + pos.getY() + ":" + pos.getZ());
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (mode != Mode.PAGER || !(entity instanceof ServerPlayer player)) return;
        String channel = channel(stack);
        if (channel.isEmpty()) return;
        var message = RTTYSystem.listen(level, channel);
        if (message == null || message.timeStamp < level.getGameTime() - 1 || message.timeStamp < 0) return;
        if ("selfdestruct".equals(String.valueOf(message.signal))) {
            stack.shrink(1);
            level.explode(null, player.getX(), player.getY(0.5), player.getZ(), 5, Level.ExplosionInteraction.NONE);
            return;
        }
        player.displayClientMessage(Component.literal("[ " + channel + " (" + player.tickCount % 1000 + ") ] " + message.signal), true);
    }
}
