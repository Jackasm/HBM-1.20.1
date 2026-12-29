package com.hbm.items.tool;

import com.hbm.inventory.gui.GUISatCoord;
import com.hbm.items.ISatChip;
import com.hbm.items.machine.ItemSatChip;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.Satellite;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class ItemSatInterface extends ItemSatChip {
    public ItemSatInterface(Properties properties) { super(properties); }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (level.isClientSide) GUISatCoord.open(hand, ISatChip.getFreq(stack));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static Satellite linked(Level level, ItemStack stack) {
        Satellite sat = SatelliteSavedData.getData(level).getSatFromFreq(ISatChip.getFreq(stack));
        return sat != null && sat.satIface == Satellite.Interfaces.SAT_COORD ? sat : null;
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayer player && (selected || player.getOffhandItem() == stack)) {
            boolean connected = linked(level, stack) != null;
            if (stack.getOrCreateTag().getBoolean("connected") != connected)
                stack.getOrCreateTag().putBoolean("connected", connected);
        }
    }

    public static boolean sendCoordinates(ServerPlayer player, InteractionHand hand, int frequency, BlockPos target) {
        ItemStack held = player.getItemInHand(hand);
        var level = player.serverLevel();
        if (player.isSpectator() || !(held.getItem() instanceof ItemSatInterface) || ISatChip.getFreq(held) != frequency
                || !level.getWorldBorder().isWithinBounds(target)
                || (target.getY() != -1 && level.isOutsideBuildHeight(target))) return false;
        Satellite sat = linked(level, held);
        if (sat == null) return false;
        sat.onCoordAction(level, player, target.getX(), target.getY(), target.getZ());
        return true;
    }
}
