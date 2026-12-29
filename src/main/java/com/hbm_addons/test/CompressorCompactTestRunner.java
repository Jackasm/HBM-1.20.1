package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerCompressor;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.machine.TileEntityMachineCompressorBase;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

/**
 * Компактный компрессор в мире: собирается, тикает, поднимает давление (#111).
 *
 * <p>Проверяет то, чего не может проверить таблица рецептов: мультиблок
 * 3×3×7 ставится целиком, ядро получает ТЕ, энергия принимается, вход
 * уходит на выход при давлении на единицу выше, а запись рецепта
 * перебивает общее правило (PETROLEUM 1 → LPG 0).</p>
 */
public class CompressorCompactTestRunner extends TestRunner {

    private static final BlockPos CORE = new BlockPos(8, 250, 8);

    public CompressorCompactTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        MachineCompressorSetup setup = place();
        if (setup == null) {
            check("multiblock_placed", false);
            finish(false);
            return true;
        }

        check("multiblock_placed", true);
        TileEntityMachineCompressorBase te = setup.te();
        var machineBlock = (BlockDummyable) ModBlocks.MACHINE_COMPRESSOR_COMPACT.get();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            check("ports_" + facing.getName(), machineBlock.getPortPositions(CORE, facing).size() == 6);
        }
        check("placed_shape", machineBlock.getFilledPositions(CORE, Direction.NORTH).stream()
                .allMatch(pos -> level.getBlockState(pos).is(machineBlock)));
        check("two_tanks", te.tanks.length == 2);
        check("output_pressure_default", te.tanks[1].getPressure() == 1);

        // Питание: 50 000 из 100 000, хватает на 20 тиков.
        te.transferPower(50_000);
        check("power_accepted", te.getPower() == 50_000);

        // Первый цикл: PETROLEUM 0 → PETROLEUM 1.
        te.tanks[0].setType(Fluids.PETROLEUM.get());
        te.tanks[0].withPressure(0);
        te.tanks[0].setFill(5_000);
        te.setupTanks();

        tickTimes(te, 20, true);

        info("after_first_cycle", "in=" + te.tanks[0].getFill()
                + " out=" + te.tanks[1].getFill()
                + " progress=" + te.progress
                + " power=" + te.getPower()
                + " outType=" + te.tanks[1].getTankType().getLocalizedName());

        check("generic_input_consumed", te.tanks[0].getFill() == 3_000);
        check("generic_output_type", te.tanks[1].getTankType() == Fluids.PETROLEUM.get());
        check("generic_output_pressure", te.tanks[1].getPressure() == 1);
        check("generic_output_fill", te.tanks[1].getFill() == 2_000);

        // Мощность тратится: один тик без подпитки снимает ровно POWER_PER_TICK.
        te.setPower(50_000);
        te.tick();
        check("power_spent", te.getPower() == 50_000 - TileEntityMachineCompressorBase.POWER_PER_TICK);

        te.progress = 0;
        // Второй цикл: PETROLEUM 1 → LPG 0 по записи рецепта.
        te.tanks[0].setType(Fluids.PETROLEUM.get());
        te.tanks[0].withPressure(1);
        te.tanks[0].setFill(5_000);
        te.tanks[1].setFill(0);
        te.setupTanks();
        check("recipe_output_type", te.tanks[1].getTankType() == Fluids.LPG.get());
        check("recipe_output_pressure", te.tanks[1].getPressure() == 0);

        tickTimes(te, 20, true);

        check("recipe_input_consumed", te.tanks[0].getFill() == 3_000);
        check("recipe_output_fill", te.tanks[1].getFill() == 1_000);

        // Без питания прогресса нет.
        te.setPower(0);
        int before = te.tanks[0].getFill();
        tickTimes(te, 100, false);
        check("no_power_no_process", te.tanks[0].getFill() == before && !te.isOn);

        // ГУИ: кнопка давления 0..4 — тот же путь, что у слайдера в эталоне.
        FakePlayer player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "compressor_test"));
        ContainerCompressor menu = new ContainerCompressor(0, player.getInventory(), te);
        check("menu_created", menu.getTile() == te);
        check("menu_slots", menu.slots.size() == 4 + 36);
        check("button_sets_input_pressure", menu.clickMenuButton(player, 3)
                && te.tanks[0].getPressure() == 3);
        check("button_recomputes_output", te.tanks[1].getPressure() == 4);
        menu.clickMenuButton(player, 4);
        check("button_max", te.tanks[0].getPressure() == 4 && te.tanks[1].getPressure() == 5);
        check("button_rejects_out_of_range", !menu.clickMenuButton(player, 9) && te.tanks[0].getPressure() == 4);

        // Слот идентификатора задаёт тип входа сам, без клика по машине.
        te.tanks[0].setType(Fluids.NONE.get());
        te.tanks[0].withPressure(0);
        te.getItemHandler().insertItem(0,
                com.hbm.items.fluid.ItemFluidID.createForFluid(Fluids.PETROLEUM.get()), false);
        te.tick();
        check("id_slot_sets_type", te.tanks[0].getTankType() == Fluids.PETROLEUM.get());

        // Креативная батарея в слоте 1 заряжает буфер до потолка.
        te.setPower(0);
        te.getItemHandler().insertItem(1,
                new ItemStack(com.hbm.items.ModItems.BATTERY_CREATIVE.get()), false);
        te.tick();
        check("battery_slot_charges", te.getPower() == TileEntityMachineCompressorBase.MAX_POWER);

        var saved = te.saveWithoutMetadata();
        long savedPower = te.getPower();
        int savedPressure = te.tanks[0].getPressure();
        te.setPower(0);
        te.tanks[0].withPressure(2);
        te.load(saved);
        check("nbt_power", te.getPower() == savedPower);
        check("nbt_pressure", te.tanks[0].getPressure() == savedPressure);

        metric("output_pressure", te.tanks[1].getPressure());
        metric("power", te.getPower());

        clear();
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private record MachineCompressorSetup(TileEntityMachineCompressorBase te) {}

    private MachineCompressorSetup place() {
        var block = ModBlocks.MACHINE_COMPRESSOR_COMPACT.get();
        BlockState core = block.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 2)
                .setValue(BlockDummyable.FACING, Direction.NORTH);
        level.setBlock(CORE, core, 3);
        ((BlockDummyable) block).placeMultiblock(level, CORE, Direction.NORTH);

        BlockEntity be = level.getBlockEntity(CORE);
        if (!(be instanceof com.hbm.tileentity.machine.TileEntityMachineCompressorCompact compressor)) return null;
        return new MachineCompressorSetup(compressor);
    }

    private void clear() {
        var block = (BlockDummyable) ModBlocks.MACHINE_COMPRESSOR_COMPACT.get();
        for (BlockPos pos : block.getFilledPositions(CORE, Direction.NORTH)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(CORE, Blocks.AIR.defaultBlockState(), 3);
    }

    /** Тик машины; feed — подпитка энергией, как её каждый тик даёт сеть. */
    private void tickTimes(TileEntityMachineCompressorBase te, int times, boolean feed) {
        for (int i = 0; i < times; i++) {
            if (feed) te.transferPower(TileEntityMachineCompressorBase.POWER_PER_TICK);
            te.tick();
        }
    }
}
