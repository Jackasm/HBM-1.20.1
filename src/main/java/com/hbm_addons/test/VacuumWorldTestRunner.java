package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill;
import com.hbm.tileentity.storage.TileEntityBarrel;
import com.hbm.util.Library;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Вакуумная переработка в мире (#246, P6): форма, порты, работа. */
public class VacuumWorldTestRunner extends TestRunner {

    private static final BlockPos CORE = new BlockPos(8, 240, 8);

    private TileEntityMachineVacuumDistill vacuum;
    private BlockPos receiverPos;
    private int runTicks;

    public VacuumWorldTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (vacuum == null) {
            var block = ModBlocks.MACHINE_VACUUM_DISTILL.get();
            BlockState state = block.defaultBlockState()
                    .setValue(BlockDummyable.DUMMY_STATE, 2)
                    .setValue(BlockDummyable.FACING, Direction.NORTH);
            clearArea(CORE.offset(0, 0, 0), 5, 14, 5);
            placeCore(CORE, state);
            check("manifest_80", ((BlockDummyable) block).getFilledPositions(CORE, Direction.NORTH).size() == 80);
            boolean formed = ((BlockDummyable) block).placeMultiblock(level, CORE, Direction.NORTH);
            check("form_not_blocked", formed);

            BlockEntity be = level.getBlockEntity(CORE);
            if (!(be instanceof TileEntityMachineVacuumDistill tile)) {
                info("core_state", level.getBlockState(CORE).toString());
                check("multiblock_placed", false);
                clear();
                finish(false);
                return true;
            }
            vacuum = tile;
            check("multiblock_placed", true);

            int dummies = 0;
            int lost = 0;
            int extras = 0;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dy = -1; dy <= 10; dy++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        BlockPos pos = CORE.offset(dx, dy, dz);
                        BlockState st = level.getBlockState(pos);
                        if (!st.is(block)) continue;
                        if (pos.equals(CORE)) continue;
                        dummies++;
                        if (st.getValue(BlockDummyable.DUMMY_STATE) == 1) extras++;
                        if (!CORE.equals(((BlockDummyable) block).findCore(level, pos))) lost++;
                    }
                }
            }
            info("dummies", dummies);
            info("extras", extras);
            info("lost", lost);
            check("dummies_placed", dummies == 80);
            check("ports_placed", extras == 4);
            check("every_dummy_knows_core", lost == 0);

            List<Library.PosDir> ports = ((BlockDummyable) block).getPortConnections(CORE, Direction.NORTH);
            int valid = 0;
            for (Library.PosDir port : ports) {
                BlockEntity proxy = level.getBlockEntity(port.pos().relative(port.dir().getOpposite()));
                if (proxy instanceof TileEntityProxyCombo combo
                        && combo.getTE() == vacuum
                        && ModTileEntity.PROXY_COMBO.get().isValid(combo.getBlockState())
                        && level.getBlockState(port.pos()).isAir()) valid++;
            }
            check("eight_port_faces_with_valid_proxies", ports.size() == 8 && valid == 8);

            // Incoming oil remains an isolated recipe fixture. HE arrives through
            // a cable and the heavy fraction leaves into an exterior barrel.
            vacuum.tanks[0].setType(Fluids.OIL.get());
            vacuum.tanks[0].setFill(1_000);
            Library.PosDir powerPort = ports.get(0);
            level.setBlock(powerPort.pos(), ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
            BlockPos cable2 = powerPort.pos().relative(powerPort.dir());
            level.setBlock(cable2, ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
            BlockPos batteryPos = cable2.relative(powerPort.dir());
            TestBatterySocket.source(level, batteryPos, powerPort.dir().getOpposite(), 1_000_000);

            Library.PosDir outputPort = ports.get(1);
            receiverPos = outputPort.pos();
            level.setBlock(receiverPos, ModBlocks.BARREL_STEEL.get().defaultBlockState(), 3);
            if (level.getBlockEntity(receiverPos) instanceof TileEntityBarrel barrel) {
                barrel.tank.setType(Fluids.HEAVYOIL_VACUUM.get());
                barrel.tank.setFill(0);
            }
            return false;
        }

        // Only the server's BlockEntity ticker runs the machine.
        if (runTicks++ < 80) return false;

        TileEntityBarrel barrel = level.getBlockEntity(receiverPos) instanceof TileEntityBarrel b ? b : null;
        check("power_from_external_port", vacuum.getPower() > 0);
        check("input_consumed", vacuum.tanks[0].getFill() < 1_000);
        check("heavy_out", vacuum.tanks[1].getFill() > 0
                || (barrel != null && barrel.tank.getFill() > 0));
        check("heavy_fraction_delivered_at_port", barrel != null && barrel.tank.getFill() > 0);
        check("sour_out", vacuum.tanks[4].getFill() > 0);
        info("heavy", vacuum.tanks[1].getFill());

        // Machine item must preserve resources, but reject forged product types.
        vacuum.setPower(50_000);
        vacuum.tanks[0].setFill(700);
        vacuum.tanks[1].setFill(20);
        vacuum.tanks[4].setFill(40);
        CompoundTag itemTag = new CompoundTag();
        vacuum.writeNBT(itemTag);
        TileEntityMachineVacuumDistill restored =
                new TileEntityMachineVacuumDistill(CORE, level.getBlockState(CORE));
        restored.readNBT(itemTag);
        check("item_nbt_restores_power_and_five_tanks",
                restored.getPower() == 50_000 && restored.tanks[0].getFill() == 700
                        && restored.tanks[1].getFill() == 20 && restored.tanks[4].getFill() == 40);

        CompoundTag forged = itemTag.copy();
        CompoundTag data = forged.getCompound("persistent");
        data.putLong("power", Long.MAX_VALUE);
        data.putInt("t0_capacity", Integer.MAX_VALUE);
        data.putString("t1_type", Fluids.OIL.get().getName());
        data.putInt("t1_fill", 24_000);
        forged.put("persistent", data);
        TileEntityMachineVacuumDistill guarded =
                new TileEntityMachineVacuumDistill(CORE, level.getBlockState(CORE));
        guarded.readNBT(forged);
        check("item_nbt_caps_power_and_capacity",
                guarded.getPower() == TileEntityMachineVacuumDistill.MAX_POWER
                        && guarded.tanks[0].getMaxFill() == 64_000);
        check("item_nbt_rejects_wrong_output",
                guarded.tanks[1].getTankType() == Fluids.HEAVYOIL_VACUUM.get()
                        && guarded.tanks[1].getFill() == 0);

        metric("barrel", barrel == null ? -1 : barrel.tank.getFill());
        clearArea(CORE, 8, 14, 8);
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private void clear() {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -1; dy <= 11; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    level.setBlock(CORE.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }
}