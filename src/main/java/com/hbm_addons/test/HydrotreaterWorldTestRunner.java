package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineHydrotreater;
import com.hbm.tileentity.storage.TileEntityBarrel;
import com.hbm.util.Library;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Гидроочистка в мире (#246, P7): форма, порты, работа. */
public class HydrotreaterWorldTestRunner extends TestRunner {

    private static final BlockPos CORE = new BlockPos(60, 250, 60);

    private TileEntityMachineHydrotreater hydro;
    private BlockPos receiverPos;
    private int runTicks;

    public HydrotreaterWorldTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        if (hydro == null) {
            var block = ModBlocks.MACHINE_HYDROTREATER.get();
            BlockState state = block.defaultBlockState()
                    .setValue(BlockDummyable.DUMMY_STATE, 2)
                    .setValue(BlockDummyable.FACING, Direction.NORTH);
            clearArea(CORE, 4, 9, 4);
            placeCore(CORE, state);
            check("manifest_62", ((BlockDummyable) block).getFilledPositions(CORE, Direction.NORTH).size() == 62);
            check("form_not_blocked", ((BlockDummyable) block).placeMultiblock(level, CORE, Direction.NORTH));

            BlockEntity be = level.getBlockEntity(CORE);
            if (!(be instanceof TileEntityMachineHydrotreater tile)) {
                check("multiblock_placed", false);
                clearArea(CORE, 4, 9, 4);
                finish(false);
                return true;
            }
            hydro = tile;
            check("multiblock_placed", true);

            int dummies = 0;
            int lost = 0;
            int extras = 0;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dy = -1; dy <= 8; dy++) {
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
            check("dummies_placed", dummies == 62);
            check("ports_placed", extras == 4);
            check("every_dummy_knows_core", lost == 0);

            List<Library.PosDir> ports = ((BlockDummyable) block).getPortConnections(CORE, Direction.NORTH);
            int valid = 0;
            for (Library.PosDir port : ports) {
                BlockEntity proxy = level.getBlockEntity(port.pos().relative(port.dir().getOpposite()));
                if (proxy instanceof TileEntityProxyCombo combo
                        && combo.getTE() == hydro
                        && ModTileEntity.PROXY_COMBO.get().isValid(combo.getBlockState())
                        && level.getBlockState(port.pos()).isAir()) valid++;
            }
            check("eight_port_faces_with_valid_proxies", ports.size() == 8 && valid == 8);

            // Recipe input is isolated; power and product flow through real external ports.
            hydro.tanks[0].setType(Fluids.OIL.get());
            hydro.tanks[0].setFill(1_000);
            hydro.tanks[1].setType(Fluids.HYDROGEN.get());
            hydro.tanks[1].setFill(100);
            hydro.getItemHandler().setStackInSlot(10, new ItemStack(ModItems.CATALYTIC_CONVERTER.get()));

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
                barrel.tank.setType(Fluids.OIL_DS.get());
                barrel.tank.setFill(0);
            }
            return false;
        }

        // The registered server ticker drives actual processing.
        if (runTicks++ < 80) return false;

        info("oil_left", hydro.tanks[0].getFill());
        info("h2_left", hydro.tanks[1].getFill());
        info("power", hydro.getPower());
        TileEntityBarrel barrel = level.getBlockEntity(receiverPos) instanceof TileEntityBarrel b ? b : null;
        check("power_from_external_port", hydro.getPower() > 0);
        check("input_consumed", hydro.tanks[0].getFill() < 1_000);
        check("oil_ds_out", hydro.tanks[2].getFill() > 0
                || (barrel != null && barrel.tank.getFill() > 0));
        check("oil_ds_delivered_at_port", barrel != null && barrel.tank.getFill() > 0);
        check("sourgas_out", hydro.tanks[3].getFill() > 0);
        info("oil_ds", hydro.tanks[2].getFill());
        info("sourgas", hydro.tanks[3].getFill());

        // Real machine item NBT: energy, pressurized H2 and all products.
        hydro.setPower(50_000);
        hydro.tanks[0].setFill(700);
        hydro.tanks[1].setFill(30);
        hydro.tanks[2].setFill(80);
        CompoundTag itemTag = new CompoundTag();
        hydro.writeNBT(itemTag);
        TileEntityMachineHydrotreater restored =
                new TileEntityMachineHydrotreater(CORE, level.getBlockState(CORE));
        restored.readNBT(itemTag);
        check("item_nbt_restores_tanks_and_hydrogen_pressure",
                restored.getPower() == 50_000 && restored.tanks[0].getFill() == 700
                        && restored.tanks[1].getFill() == 30
                        && restored.tanks[1].getPressure() == 1 && restored.tanks[2].getFill() == 80);

        CompoundTag forged = itemTag.copy();
        CompoundTag data = forged.getCompound("persistent");
        data.putLong("power", Long.MAX_VALUE);
        data.putString("t1_type", Fluids.OIL.get().getName());
        data.putInt("t1_fill", 64_000);
        data.putInt("t0_capacity", Integer.MAX_VALUE);
        forged.put("persistent", data);
        TileEntityMachineHydrotreater guarded =
                new TileEntityMachineHydrotreater(CORE, level.getBlockState(CORE));
        guarded.readNBT(forged);
        check("item_nbt_caps_power_and_capacity",
                guarded.getPower() == TileEntityMachineHydrotreater.MAX_POWER
                        && guarded.tanks[0].getMaxFill() == 64_000);
        check("item_nbt_rejects_wrong_hydrogen_type",
                guarded.tanks[1].getTankType() == Fluids.HYDROGEN.get()
                        && guarded.tanks[1].getFill() == 0 && guarded.tanks[1].getPressure() == 1);

        metric("barrel", barrel == null ? -1 : barrel.tank.getFill());
        clearArea(CORE, 8, 10, 8);
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
}