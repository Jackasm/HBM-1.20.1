package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineGasFlare;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.oil.TileEntityMachineGasFlare;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

import java.util.ArrayList;
import java.util.UUID;

/** Проверяет рецепт, серверную работу и сохранение газового факела. */
public final class GasFlareTestRunner extends TestRunner {
    public GasFlareTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        BlockPos core = new BlockPos(8, 170, 8);
        for (BlockPos floor : BlockPos.betweenClosed(core.offset(-1, -1, -1), core.offset(1, -1, 1))) {
            level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        }
        var block = (MachineGasFlare) ModBlocks.MACHINE_FLARE.get();
        var operator = new FakePlayer(level, new com.mojang.authlib.GameProfile(UUID.randomUUID(), "flare_test"));
        operator.setYRot(0);
        var stack = new ItemStack(ModItems.MACHINE_FLARE.get());
        operator.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos placement = core.relative(Direction.SOUTH, block.getZOffset());
        operator.setPos(placement.getX() + 0.5, placement.getY(), placement.getZ() - 1.5);
        BlockPos clicked = placement.below();
        var hit = new BlockHitResult(Vec3.atCenterOf(clicked).add(0, 0.5, 0), Direction.UP, clicked, false);
        stack.getItem().useOn(new UseOnContext(operator, InteractionHand.MAIN_HAND, hit));
        if (!(level.getBlockEntity(core) instanceof TileEntityMachineGasFlare flare)) {
            check("flare_core_registered", false);
            finish(false);
            return true;
        }
        var packets = new ArrayList<Packet<?>>();
        var connection = new Connection(PacketFlow.SERVERBOUND) {
            @Override public void send(Packet<?> packet, PacketSendListener listener) {
                packets.add(packet);
            }
        };
        operator.connection = new ServerGamePacketListenerImpl(server, connection, operator);
        var click = new BlockHitResult(Vec3.atCenterOf(placement), Direction.NORTH, placement, false);
        var opened = block.use(level.getBlockState(placement), level, placement, operator, InteractionHand.MAIN_HAND, click);
        check("flare_opens_menu_on_first_click", opened.consumesAction()
                && operator.containerMenu instanceof com.hbm.inventory.container.ContainerMachineGasFlare menu
                && menu.getFlare() == flare && menu.stillValid(operator));
        int coreUpdate = -1;
        int menuPayload = -1;
        for (int i = 0; i < packets.size(); i++) {
            if (packets.get(i) instanceof ClientboundBlockUpdatePacket update && update.getPos().equals(core)
                    && block.isCore(update.getBlockState())) coreUpdate = i;
            if (packets.get(i) instanceof ClientboundCustomPayloadPacket && menuPayload < 0) menuPayload = i;
        }
        check("flare_sends_core_before_first_menu", coreUpdate >= 0 && menuPayload > coreUpdate);
        var recipe = AssemblyMachineRecipes.INSTANCE.recipeNameMap.get("ass.flarestack");
        check("flare_has_assembly_recipe", recipe != null && recipe.outputItem[0].getSingle().is(ModItems.MACHINE_FLARE.get()));
        var ports = block.getPortPositions(core, flare.getBlockState().getValue(MachineGasFlare.FACING));
        check("flare_has_four_ports", ports.size() == 4 && ports.stream()
                .allMatch(pos -> level.getBlockEntity(pos) instanceof com.hbm.tileentity.TileEntityProxyCombo));
        check("flare_has_full_render_bounds", flare.getRenderBoundingBox().maxY >= core.getY() + 12);
        flare.tank.setFill(100);
        flare.tick();
        check("closed_valve_keeps_fuel", flare.tank.getFill() == 100 && flare.output == 0);
        var controls = new CompoundTag();
        controls.putBoolean("valve", true);
        flare.receiveControl(controls);
        flare.tick();
        check("vent_releases_fifty_without_power", flare.fluidUsed == 50 && flare.tank.getFill() == 50 && flare.power == 0);
        controls = new CompoundTag();
        controls.putBoolean("dial", true);
        flare.receiveControl(controls);
        flare.tick();
        long expected = Fluids.GAS.get().getTrait(FT_Flammable.class).getHeatEnergy() * 10 / 1_000 / 5;
        check("burn_consumes_ten_and_produces_power", flare.fluidUsed == 10 && flare.tank.getFill() == 40
                && expected > 0 && flare.power == expected && flare.output == expected);
        var restored = new TileEntityMachineGasFlare(core, flare.getBlockState());
        restored.load(flare.saveWithoutMetadata());
        check("flare_state_survives_save", restored.isOn && restored.doesBurn && restored.power == expected
                && restored.tank.getFill() == 40 && restored.tank.getTankType() == Fluids.GAS.get());
        var sync = io.netty.buffer.Unpooled.buffer();
        try {
            flare.serialize(sync);
            restored.deserialize(sync);
            check("flare_syncs_output", restored.output == expected && restored.fluidUsed == 10 && !sync.isReadable());
        } finally {
            sync.release();
        }
        for (String path : new String[]{"models/block/machines/flare_stack.obj",
                "textures/block/machines/flare_stack.png", "textures/gui/generators/gui_flare_stack.png"}) {
            check("flare_asset_" + path, getClass().getResource("/assets/hbm/" + path) != null);
        }
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}
