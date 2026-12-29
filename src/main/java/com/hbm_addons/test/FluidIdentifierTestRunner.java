package com.hbm_addons.test;

import com.hbm.inventory.container.ContainerFluidIdentifier;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.fluid.ItemFluidID;
import com.hbm.network.server.FluidIdentifierSelectionPacket;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.common.util.FakePlayerFactory;

import java.util.Arrays;

public final class FluidIdentifierTestRunner extends TestRunner {
    public FluidIdentifierTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        var player = FakePlayerFactory.getMinecraft(level);
        var fluid = Arrays.stream(Fluids.getAllFluids()).filter(type -> Fluids.getID(type) > 127).findFirst().orElseThrow();
        var identifier = ItemFluidID.createEmpty();
        player.setItemInHand(InteractionHand.OFF_HAND, identifier);
        var offHand = new ContainerFluidIdentifier(1, player, InteractionHand.OFF_HAND);
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            int fluidId = Fluids.getID(fluid);
            new FluidIdentifierSelectionPacket(offHand.containerId, fluidId).encode(buffer);
            check("full_fluid_id", buffer.readVarInt() == offHand.containerId && buffer.readVarInt() == fluidId);
            check("off_hand_selection", offHand.selectFluid(player, fluidId) && ItemFluidID.getFluidType(identifier) == fluid);
            check("invalid_id", !offHand.selectFluid(player, Integer.MAX_VALUE) && ItemFluidID.getFluidType(identifier) == fluid);
            check("clear", offHand.selectFluid(player, Fluids.getID(Fluids.NONE.get())) && ItemFluidID.isEmpty(identifier));

            player.setItemInHand(InteractionHand.MAIN_HAND, ItemFluidID.createEmpty());
            var mainHand = new ContainerFluidIdentifier(2, player, InteractionHand.MAIN_HAND);
            var replacement = ItemFluidID.createEmpty();
            player.setItemInHand(InteractionHand.MAIN_HAND, replacement);
            check("replaced_stack", !mainHand.selectFluid(player, fluidId) && ItemFluidID.isEmpty(replacement));
            var newMainHand = new ContainerFluidIdentifier(3, player, InteractionHand.MAIN_HAND);
            check("main_hand_selection", newMainHand.selectFluid(player, fluidId) && ItemFluidID.getFluidType(replacement) == fluid);
        } finally {
            buffer.release();
        }
        // Дизельный генератор принимает идентификатор в слот 3, но не в выходной слот 4.
        var diesel = new com.hbm.tileentity.machine.TileEntityMachineDiesel(
                net.minecraft.core.BlockPos.ZERO, com.hbm.blocks.ModBlocks.MACHINE_DIESEL.get().defaultBlockState());
        var menu = new com.hbm.inventory.container.ContainerMachineDiesel(4, player.getInventory(), diesel);
        var fuelId = ItemFluidID.createForFluid(Fluids.ETHANOL.get());
        check("diesel_identifier_input", menu.getSlot(3).mayPlace(fuelId));
        check("diesel_identifier_output", !menu.getSlot(4).mayPlace(fuelId));
        check("diesel_identifier_reject_non_id", !menu.getSlot(3).mayPlace(
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE)));
        var source = menu.getSlot(5);
        var saved = source.getItem().copy();
        try {
            source.set(fuelId.copy());
            check("diesel_identifier_shift_click", !menu.quickMoveStack(player, 5).isEmpty()
                    && source.getItem().isEmpty()
                    && ItemFluidID.getFluidType(diesel.getItemHandler().getStackInSlot(3)) == Fluids.ETHANOL.get());
            var handler = (net.minecraftforge.items.ItemStackHandler) diesel.getItemHandler();
            var slots = new net.minecraft.world.item.ItemStack[5];
            for (int i = 0; i < slots.length; i++) slots[i] = handler.getStackInSlot(i);
            check("diesel_identifier_select_fuel", diesel.tank.setType(3, 4, slots, handler)
                    && diesel.tank.getTankType() == Fluids.ETHANOL.get()
                    && handler.getStackInSlot(3).isEmpty()
                    && ItemFluidID.getFluidType(handler.getStackInSlot(4)) == Fluids.ETHANOL.get());
        } finally {
            source.set(saved);
        }
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}
