package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineHeatBoiler;
import com.hbm.blocks.machine.MachineIntake;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.fluid.ItemFluidID;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityHeatBoiler;
import com.hbm.tileentity.machine.TileEntityMachineIntake;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;

public final class IntakeTestRunner extends TestRunner {
    public IntakeTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        var block = (MachineIntake) ModBlocks.MACHINE_INTAKE.get();
        BlockPos core = new BlockPos(8, 170, 8);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            clearArea(core, 3, 1, 3);
            placeCore(core, block.getCoreState(facing));
            boolean placed = block.placeMultiblock(level, core, facing);
            var footprint = block.getFilledPositions(core, facing);
            var ports = block.getPortConnections(core, facing);
            check("ports_" + facing, placed && footprint.size() == 3 && ports.size() == 8
                    && ports.stream().allMatch(port -> {
                        BlockPos face = port.pos().relative(port.dir().getOpposite());
                        return !port.pos().equals(core) && !footprint.contains(port.pos())
                                && (face.equals(core) || footprint.contains(face));
                    })
                    && footprint.stream().allMatch(pos -> level.getBlockEntity(pos) instanceof TileEntityProxyCombo
                            && core.equals(block.findCore(level, pos))));
            if (level.getBlockEntity(core) instanceof TileEntityMachineIntake machine) {
                check("vertical_power_disconnected_" + facing,
                        !machine.canConnect(Direction.UP) && !machine.canConnect(Direction.DOWN)
                                && footprint.stream().allMatch(pos ->
                                level.getBlockEntity(pos) instanceof TileEntityProxyCombo proxy
                                        && !proxy.canConnect(Direction.UP) && !proxy.canConnect(Direction.DOWN)));
                int index = 0;
                for (var port : ports) {
                    machine.setPower(0);
                    machine.getAirTank().setFill(0);
                    check("cable_connect_" + facing + "_" + index,
                            com.hbm.util.Library.canConnect(level,
                                    port.pos().relative(port.dir().getOpposite()), port.dir().getOpposite()));
                    level.setBlockAndUpdate(port.pos(), ModBlocks.RED_CABLE_BOX.get().defaultBlockState());
                    if (level.getBlockEntity(port.pos()) instanceof com.hbm.tileentity.network.TileEntityCableBaseNT cable) {
                        cable.tick();
                        com.hbm.uninos.UniNodespace.tick();
                        machine.tick();
                        var node = com.hbm.uninos.EnergyNodespace.getNode(level, port.pos());
                        var net = node == null ? null : node.getNet();
                        boolean received = net != null && net.getReceivers().containsKey(machine)
                                && net.sendPowerDiode(machine.getMaxPower()) == 0
                                && machine.getPower() == machine.getMaxPower();
                        machine.tick();
                        check("cable_power_" + facing + "_" + index, received
                                && machine.getPower() == 1_900 && machine.getAirTank().getFill() == 1_000);
                    } else {
                        check("cable_power_" + facing + "_" + index, false);
                    }
                    level.removeBlock(port.pos(), false);
                    index++;
                }
                machine.setPower(0);
                machine.getAirTank().setFill(0);
            } else {
                check("energy_core_" + facing, false);
            }
        }
        if (!(level.getBlockEntity(core) instanceof TileEntityMachineIntake intake)) {
            check("core", false);
            finish(false);
            return true;
        }

        intake.setPower(TileEntityMachineIntake.POWER_PER_TICK - 1);
        intake.tick();
        check("no_air_without_power", intake.getAirTank().getFill() == 0);
        intake.setPower(intake.getMaxPower());
        intake.tick();
        check("produces_air_and_consumes_power", intake.getPower() == 1_900
                && intake.getFluidAvailable(Fluids.AIR.get(), 0) == 1_000);
        check("air_only_on_horizontal_sides", intake.canConnect(Fluids.AIR.get(), Direction.NORTH)
                && !intake.canConnect(Fluids.AIR.get(), Direction.UP)
                && !intake.canConnect(Fluids.AIRBLAST.get(), Direction.NORTH));

        var restored = new TileEntityMachineIntake(core, intake.getBlockState());
        restored.load(intake.saveWithoutMetadata());
        check("air_and_power_persist", restored.getPower() == 1_900
                && restored.getFluidAvailable(Fluids.AIR.get(), 0) == 1_000);
        var outlet = block.getPortConnections(core, intake.getBlockState().getValue(MachineIntake.FACING)).get(0);
        var compressorBlock = (com.hbm.blocks.BlockDummyable) ModBlocks.MACHINE_COMPRESSOR.get();
        placeCore(outlet.pos(), compressorBlock.getCoreState(Direction.SOUTH));
        if (level.getBlockEntity(outlet.pos()) instanceof com.hbm.tileentity.machine.TileEntityMachineCompressorBase compressor) {
            var inlet = compressor.getReceivingTanks()[0];
            inlet.setType(Fluids.AIR.get());
            intake.setPower(0);
            intake.tick();
            check("sends_air_to_adjacent_compressor", inlet.getFill() == 1_000 && intake.getAirTank().getFill() == 0);
        } else {
            check("sends_air_to_adjacent_compressor", false);
        }
        checkBoiler(core.offset(5, 0, 0));
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }

    private void checkBoiler(BlockPos core) {
        clearArea(core, 1, 1, 1);
        var block = (MachineHeatBoiler) ModBlocks.MACHINE_HEAT_BOILER.get();
        placeCore(core, block.getCoreState(Direction.SOUTH));
        if (!(level.getBlockEntity(core) instanceof TileEntityHeatBoiler boiler)) {
            check("boiler_core", false);
            return;
        }

        var player = FakePlayerFactory.getMinecraft(level);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemFluidID.createForFluid(Fluids.AIR.get()));
        var hit = new BlockHitResult(Vec3.atCenterOf(core), Direction.NORTH, core, false);
        var result = block.use(boiler.getBlockState(), level, core, player, InteractionHand.MAIN_HAND, hit);
        check("boiler_selects_air_with_identifier", result.consumesAction()
                && boiler.tanks[0].getTankType() == Fluids.AIR.get());
        check("boiler_accepts_air", boiler.transferFluid(Fluids.AIR.get(), 0, 2) == 0);

        boiler.heat = 6;
        boiler.tick();
        check("boiler_heats_air_one_to_one", boiler.tanks[0].getFill() == 1
                && boiler.tanks[1].getTankType() == Fluids.AIRBLAST.get()
                && boiler.tanks[1].getFill() == 1 && boiler.heat == 0);
    }
}
