package com.hbm.items.machine;

import com.hbm.inventory.container.ContainerPWRPrinter;
import com.hbm.inventory.container.PWRPrintData;
import com.hbm.tileentity.machine.pwr.TileEntityPWRController;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

import java.io.IOException;
import java.util.List;

public class ItemPWRPrinter extends Item {
    public ItemPWRPrinter(Properties properties) { super(properties); }

    @Override public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof TileEntityPWRController core))
            return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(context.getPlayer() instanceof ServerPlayer player)) return InteractionResult.PASS;
        PWRPrintData data = PWRPrintData.capture(core);
        if (data == null) {
            player.displayClientMessage(Component.translatable("hbm.pwr.printer.not_ready"), true);
            return InteractionResult.FAIL;
        }
        try {
            byte[] bytes = data.encode();
            NetworkHooks.openScreen(player, new SimpleMenuProvider(
                    (id, inv, user) -> new ContainerPWRPrinter(id, inv, data),
                    Component.translatable("item.hbm.pwr_printer")),
                    buf -> buf.writeByteArray(bytes));
        } catch (IOException ex) {
            player.displayClientMessage(Component.translatable("hbm.pwr.printer.too_large"), true);
            return InteractionResult.FAIL;
        }
        return InteractionResult.CONSUME;
    }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.pwr_printer.desc"));
    }
}
