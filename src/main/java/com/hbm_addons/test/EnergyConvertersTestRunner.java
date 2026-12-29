package com.hbm_addons.test;

import com.hbm.items.ModItems;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.ElectricHeater;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityElectricHeater;
import com.mojang.authlib.GameProfile;
import net.minecraftforge.common.util.FakePlayer;
import com.hbm.tileentity.machine.TileEntityEnergyConverter;
import com.hbm.blocks.network.BlockNetworkSeparator;
import com.hbm.blocks.network.BlockSubstation;
import com.hbm.tileentity.network.TileEntityCableBaseNT;
import com.hbm.tileentity.network.TileEntityNetworkSeparator;
import com.hbm.tileentity.network.TileEntitySubstation;
import com.hbm.uninos.EnergyNodespace;
import com.hbm.util.ResLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class EnergyConvertersTestRunner extends TestRunner {
    private record IntegrationTarget(BlockPos converter, Direction output) {}

    private final Map<String, IntegrationTarget> integrationTargets = new LinkedHashMap<>();

    public EnergyConvertersTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            BlockPos pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 8);
            testConverters(pos);
            testSeparator(pos.offset(0, -8, 0));
            testSubstation(pos.offset(0, -21, 0));
            testReddStorage(pos.offset(0, -39, 0));
            testElectricHeaters(pos.offset(0, -55, 0));
            prepareIntegration("ae2", "energy_acceptor", pos.offset(0, -1, 0), Direction.EAST);
            prepareIntegration("mekanism", "basic_energy_cube", pos.offset(0, -2, 0), Direction.EAST);
            prepareIntegration("thermal", "machine_furnace", pos.offset(0, -3, 0), Direction.EAST);
            prepareIntegration("immersiveengineering", "capacitor_lv", pos.offset(0, -4, 0), Direction.DOWN);
            if (!integrationTargets.isEmpty()) return false;
        } else if (tickCount < 25) {
            return false;
        }
        integrationTargets.forEach(this::testIntegration);
        metric("checks", checks.size());
        metric("external_mods", integrationTargets.size());
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }

    private void testElectricHeaters(BlockPos origin) {
        var block = (ElectricHeater) ModBlocks.HEATER_ELECTRIC.get();
        var player = new FakePlayer(level, new GameProfile(java.util.UUID.randomUUID(), "heater_test"));

        for (Direction facing : Direction.Plane.HORIZONTAL) {
            String name = facing.getName();
            BlockPos core = origin.below(facing.get2DDataValue() * 3);
            BlockPos clicked = core.relative(facing, block.getZOffset());
            var state = block.defaultBlockState();
            player.setYRot(facing.toYRot());
            level.setBlockAndUpdate(clicked, state);
            block.setPlacedBy(level, clicked, state, player, new ItemStack(block));
            if (!(level.getBlockEntity(core) instanceof TileEntityElectricHeater heater)) {
                check("heater_placement_" + name, false);
                continue;
            }

            BlockPos socket = core.relative(facing, 2);
            BlockPos cable = socket.relative(facing);
            BlockPos nextCable = cable.relative(facing);
            check("heater_socket_" + name, level.getBlockEntity(socket) instanceof TileEntityProxyCombo proxy
                    && proxy.getTE() == heater && proxy.canConnect(facing));
            level.setBlockAndUpdate(cable, ModBlocks.RED_CABLE.get().defaultBlockState());
            level.setBlockAndUpdate(nextCable, ModBlocks.RED_CABLE.get().defaultBlockState());
            ((TileEntityCableBaseNT) level.getBlockEntity(cable)).tick();
            ((TileEntityCableBaseNT) level.getBlockEntity(nextCable)).tick();
            var source = TestBatterySocket.source(level, nextCable.relative(facing), facing.getOpposite(), 50_000);
            com.hbm.uninos.UniNodespace.tick();
            heater.tick();
            check("heater_off_" + name, heater.getSetting() == 0 && heater.getPower() == 0
                    && heater.getHeatStored() == 0);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SCREWDRIVER.get()));
            var hit = new BlockHitResult(Vec3.atCenterOf(socket), facing, socket, false);
            var tool = player.getMainHandItem().getItem();
            check("heater_unmodified_click_reaches_tool_" + name,
                    block.use(level.getBlockState(socket), level, socket, player, InteractionHand.MAIN_HAND, hit)
                            == InteractionResult.PASS
                    && tool.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction()
                    && heater.getSetting() == 1);
            source.tick();
            com.hbm.uninos.UniNodespace.tick();
            heater.tick();
            check("heater_heats_from_cable_" + name, heater.getSetting() == 1
                    && heater.getHeatStored() == heater.getHeatGeneration() && source.getPower() < 50_000);
            player.setShiftKeyDown(true);
            try {
                check("heater_sneaking_click_" + name,
                        tool.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction()
                                && heater.getSetting() == 2);
            } finally {
                player.setShiftKeyDown(false);
            }
        }
    }

    private void prepareIntegration(String mod, String name, BlockPos pos, Direction output) {
        if (!ModList.get().isLoaded(mod)) return;
        var block = ForgeRegistries.BLOCKS.getValue(ResLocation.ResLocation(mod, name));
        if (block == null || block == Blocks.AIR) {
            check("integration_block_" + mod, false);
            return;
        }
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_CONVERTER_HE_RF.get().defaultBlockState());
        level.setBlockAndUpdate(pos.relative(output), block.defaultBlockState());
        integrationTargets.put(mod, new IntegrationTarget(pos, output));
    }

    private void testIntegration(String mod, IntegrationTarget test) {
        var converter = (TileEntityEnergyConverter.HeToFe) level.getBlockEntity(test.converter());
        var target = level.getBlockEntity(test.converter().relative(test.output()));
        var input = target == null ? null : target.getCapability(ForgeCapabilities.ENERGY, test.output().getOpposite()).resolve().orElse(null);
        check("integration_forge_input_" + mod, input != null && input.canReceive());
        Objects.requireNonNull(converter).setPower(100);
        converter.tick();
        var output = converter.getCapability(ForgeCapabilities.ENERGY, Direction.EAST).resolve().orElseThrow();
        check("integration_forge_transfer_" + mod, converter.getPower() == 0 && output.getEnergyStored() < 20);
    }

    private void testConverters(BlockPos pos) {
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_CONVERTER_HE_RF.get().defaultBlockState());
        level.setBlockAndUpdate(pos.east(), ModBlocks.MACHINE_CONVERTER_RF_HE.get().defaultBlockState());

        var export = (TileEntityEnergyConverter.HeToFe) level.getBlockEntity(pos);
        var importFe = (TileEntityEnergyConverter.FeToHe) level.getBlockEntity(pos.east());
        var out = Objects.requireNonNull(export).getCapability(ForgeCapabilities.ENERGY, Direction.EAST).orElseThrow(IllegalStateException::new);
        var in = Objects.requireNonNull(importFe).getCapability(ForgeCapabilities.ENERGY, Direction.WEST).orElseThrow(IllegalStateException::new);
        check("forge_directions", out.canExtract() && !out.canReceive() && in.canReceive() && !in.canExtract());
        check("simulate_receive", in.receiveEnergy(2, true) == 2 && in.getEnergyStored() == 0);
        check("refuse_invalid_receive", in.receiveEnergy(-1, false) == 0 && out.receiveEnergy(1, false) == 0);
        export.setPower(19);
        export.tick();
        check("export_pushes_forge_energy", export.getPower() == 4 && out.getEnergyStored() == 0 && in.getEnergyStored() == 3);
        importFe.tick();
        check("import_supplies_he", importFe.getPower() == 0 && export.getPower() == 9);
        check("import_preserves_remainder", in.getEnergyStored() == 1);
        var tag = importFe.saveWithoutMetadata();
        importFe.load(tag);
        check("buffer_round_trip", in.getEnergyStored() == 1);
        check("capacity_and_direction", in.receiveEnergy(Integer.MAX_VALUE, false) == 999_999
                && in.extractEnergy(1, false) == 0);
    }

    private void testSeparator(BlockPos pos) {
        var separator = (BlockNetworkSeparator) ModBlocks.NETWORK_SEPARATOR.get();
        check("separator_placement", separator.placeMultiblock(level, pos, Direction.SOUTH));
        level.setBlockAndUpdate(pos, separator.getCoreState(Direction.SOUTH));
        var core = (TileEntityNetworkSeparator) level.getBlockEntity(pos);
        Direction output = Objects.requireNonNull(core).outputDirection();
        var input = (TileEntityNetworkSeparator.Port) level.getBlockEntity(pos.relative(output.getOpposite()));
        var out = (TileEntityNetworkSeparator.Port) level.getBlockEntity(pos.relative(output));
        check("separator_ports", Objects.requireNonNull(input).canConnect(output.getOpposite()) && !input.canConnect(output)
                && Objects.requireNonNull(out).canConnect(output) && !out.canConnect(output.getOpposite()));
        check("separator_one_way", Objects.requireNonNull(out).transferPower(1) == 1 && input.getProviderSpeed() == 0);
        check("separator_limit", input.transferPower(1200) == 200 && out.getPower() == 1000);
        out.usePower(1000);
        check("separator_tick_budget", out.getPower() == 0 && out.getProviderSpeed() == 0);
        core.tick();
        check("separator_meter", core.getLastTransfer() == 1000 && core.getSecondTransfer() == 1000);
        level.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        core.tick();
        check("separator_redstone", input.transferPower(1) == 1 && out.getProviderSpeed() == 0);
    }

    private void testSubstation(BlockPos pos) {
        var block = (BlockSubstation) ModBlocks.SUBSTATION.get();
        check("substation_placement", block.placeMultiblock(level, pos, Direction.SOUTH));
        level.setBlockAndUpdate(pos, block.getCoreState(Direction.SOUTH));
        var core = (TileEntitySubstation) level.getBlockEntity(pos);
        core.tick();
        var node = EnergyNodespace.getNode(level, pos);
        var port = EnergyNodespace.getNode(level, pos.offset(1, 0, 1));
        check("substation_aliases", node != null && node == port);
        BlockPos cablePos = pos.offset(1, 0, 2);
        level.setBlockAndUpdate(cablePos, ModBlocks.RED_CABLE_BOX.get().defaultBlockState());
        ((TileEntityCableBaseNT) level.getBlockEntity(cablePos)).tick();
        com.hbm.uninos.UniNodespace.tick();
        var cable = EnergyNodespace.getNode(level, cablePos);
        check("boxed_cable_joins_substation", cable != null && cable.getNet() != null && cable.getNet() == node.getNet());
        check("substation_wire", core.getMountPos().length == 4 && core.getMaxWireLength() == 20);
        BlockPos opposite = pos.offset(10, 0, 0);
        check("substation_remote_placement", block.placeMultiblock(level, opposite, Direction.SOUTH));
        level.setBlockAndUpdate(opposite, block.getCoreState(Direction.SOUTH));
        var remote = (TileEntitySubstation) level.getBlockEntity(opposite);
        remote.tick();
        com.hbm.uninos.UniNodespace.tick();
        check("substation_wire_type", com.hbm.tileentity.network.TileEntityPylonBase.canConnect(core, remote) == 0);
        core.addConnection(opposite.getX(), opposite.getY(), opposite.getZ());
        remote.addConnection(pos.getX(), pos.getY(), pos.getZ());
        com.hbm.uninos.UniNodespace.tick();
        var remoteNode = EnergyNodespace.getNode(level, opposite);
        check("substation_wire_joins_networks", remoteNode.getNet() != null && remoteNode.getNet() == node.getNet());

        var tower = (com.hbm.blocks.network.LargePylon) ModBlocks.RED_PYLON_LARGE.get();
        BlockPos towerPos = pos.offset(0, 0, 10);
        check("large_pylon_placement", tower.placeMultiblock(level, towerPos, Direction.WEST));
        level.setBlockAndUpdate(towerPos, tower.getCoreState(Direction.WEST));
        var pylon = (com.hbm.tileentity.network.TileEntityLargePylon) level.getBlockEntity(towerPos);
        check("large_pylon_top_resolves_core", towerPos.equals(tower.findCore(level, towerPos.above(13))));
        check("large_pylon_wire_geometry", pylon.getMountPos().length == 4 && pylon.getMaxWireLength() == 100
                && pylon.getWireAngle() == 45 && !pylon.canConnect(Direction.NORTH));
        check("large_pylon_connects_to_substation",
                com.hbm.tileentity.network.TileEntityPylonBase.canConnect(core, pylon) == 0);
        pylon.tick();
        core.addConnection(towerPos.getX(), towerPos.getY(), towerPos.getZ());
        pylon.addConnection(pos.getX(), pos.getY(), pos.getZ());
        com.hbm.uninos.UniNodespace.tick();
        var pylonNode = EnergyNodespace.getNode(level, towerPos);
        check("large_pylon_joins_network", pylonNode != null && node.getNet() != null && pylonNode.getNet() == node.getNet());
        level.removeBlock(towerPos.above(13), false);
        check("large_pylon_disconnects_on_removal", level.getBlockEntity(towerPos) == null
                && core.getConnected().stream().noneMatch(wire -> wire[0] == towerPos.getX()
                && wire[1] == towerPos.getY() && wire[2] == towerPos.getZ()));
    }

    private void testReddStorage(BlockPos pos) {
        var block = (com.hbm.blocks.network.MachineBatteryREDD) ModBlocks.MACHINE_BATTERY_REDD.get();
        check("redd_placement", block.placeMultiblock(level, pos, Direction.SOUTH));
        level.setBlockAndUpdate(pos, block.getCoreState(Direction.SOUTH));
        var battery = (com.hbm.tileentity.storage.TileEntityBatteryREDD) level.getBlockEntity(pos);
        battery.transferPower(Long.MAX_VALUE);
        battery.transferPower(Long.MAX_VALUE);
        java.math.BigInteger expected = java.math.BigInteger.valueOf(Long.MAX_VALUE).multiply(java.math.BigInteger.TWO);
        check("redd_stores_more_than_long", battery.getStoredEnergy().equals(expected));
        battery.usePower(2);
        expected = expected.subtract(java.math.BigInteger.TWO);
        var saved = battery.saveWithoutMetadata();
        battery.load(saved);
        check("redd_preserves_full_charge", battery.getStoredEnergy().equals(expected));
        var dropped = block.getMachineDrops(level, pos, level.getBlockState(pos), battery).get(0);
        var replacement = new com.hbm.tileentity.storage.TileEntityBatteryREDD(pos, level.getBlockState(pos));
        replacement.readNBT(dropped.getTag());
        check("redd_preserves_charge_on_pickup", replacement.getStoredEnergy().equals(expected));
        battery.tick();
        var node = EnergyNodespace.getNode(level, pos);
        check("redd_connects_six_ports", node != null && block.getPortPositions(pos, Direction.SOUTH)
                .stream().allMatch(port -> EnergyNodespace.getNode(level, port) == node));
    }
}
