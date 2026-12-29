package com.hbm_addons.test;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.CompressorRecipes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/**
 * Давление в танках: таблица сжатия и сеттер давления (#111).
 *
 * <p>Проверяет ровно то, чего не хватало: давление можно поставить у танка, оно
 * переживает NBT, а правила сжатия совпадают с эталоном 1.7.10 — пять записей и
 * общее правило «та же жидкость, давление +1». Сама машина (компрессор) в этом
 * сценарии не участвует: он проверяется отдельно, когда появится.</p>
 */
public class CompressorPressureTestRunner extends TestRunner {

    public CompressorPressureTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        if (tickCount++ > 0) return true;

        // Пять записей эталона, каждая — с точными числами.
        CompressorRecipes.CompressorRecipe pet0 = CompressorRecipes.get(Fluids.PETROLEUM.get(), 0);
        check("recipe_petroleum_0", pet0 != null
                && pet0.inputAmount() == 2_000
                && pet0.duration() == 20
                && pet0.output().type == Fluids.PETROLEUM.get()
                && pet0.output().fill == 2_000
                && pet0.output().pressure == 1);

        CompressorRecipes.CompressorRecipe pet1 = CompressorRecipes.get(Fluids.PETROLEUM.get(), 1);
        check("recipe_petroleum_1", pet1 != null
                && pet1.inputAmount() == 2_000
                && pet1.output().type == Fluids.LPG.get()
                && pet1.output().fill == 1_000
                && pet1.output().pressure == 0);

        CompressorRecipes.CompressorRecipe blood = CompressorRecipes.get(Fluids.BLOOD.get(), 3);
        check("recipe_blood_3", blood != null
                && blood.inputAmount() == 1_000
                && blood.duration() == 200
                && blood.output().type == Fluids.HEAVYOIL.get()
                && blood.output().fill == 250);

        CompressorRecipes.CompressorRecipe pfm0 = CompressorRecipes.get(Fluids.PERFLUOROMETHYL.get(), 0);
        check("recipe_pfm_0", pfm0 != null
                && pfm0.output().type == Fluids.PERFLUOROMETHYL.get()
                && pfm0.output().pressure == 1);

        CompressorRecipes.CompressorRecipe pfm1 = CompressorRecipes.get(Fluids.PERFLUOROMETHYL.get(), 1);
        check("recipe_pfm_1", pfm1 != null
                && pfm1.output().type == Fluids.PERFLUOROMETHYL_COLD.get()
                && pfm1.output().pressure == 0);

        check("recipe_count", CompressorRecipes.recipes.size() == 5);

        // Общее правило: без записи — та же жидкость, давление +1.
        check("generic_pressure", CompressorRecipes.outputPressure(Fluids.WATER.get(), 0) == 1
                && CompressorRecipes.outputPressure(Fluids.WATER.get(), 4) == 5);
        check("generic_type", CompressorRecipes.outputType(Fluids.WATER.get(), 2) == Fluids.WATER.get());
        check("recipe_wins_over_generic",
                CompressorRecipes.outputPressure(Fluids.PETROLEUM.get(), 0) == 1
                        && CompressorRecipes.outputPressure(Fluids.PETROLEUM.get(), 1) == 0);

        // Танк: сеттер, зажим снизу и переживание NBT.
        FluidTankHBM tank = new FluidTankHBM(Fluids.NONE.get(), 1_000);
        check("tank_default", tank.getPressure() == 0);

        tank.withPressure(3);
        check("tank_with_pressure", tank.getPressure() == 3);

        tank.withPressure(-2);
        check("tank_clamped", tank.getPressure() == 0);

        tank.withPressure(4);
        CompoundTag tag = new CompoundTag();
        tank.writeToNBT(tag, "t");
        FluidTankHBM loaded = new FluidTankHBM(Fluids.NONE.get(), 1_000);
        loaded.readFromNBT(tag, "t");
        check("tank_nbt_roundtrip", loaded.getPressure() == 4);

        // Цепочка: PETROLEUM 0 → PETROLEUM 1 → LPG 0.
        tank.withPressure(0);
        tank.setType(Fluids.PETROLEUM.get());
        int next = CompressorRecipes.outputPressure(tank.getTankType(), tank.getPressure());
        check("chain_first_step", next == 1);
        check("chain_second_step",
                CompressorRecipes.outputType(Fluids.PETROLEUM.get(), next) == Fluids.LPG.get());

        metric("recipes", CompressorRecipes.recipes.size());
        metric("tank_pressure", loaded.getPressure());

        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }
}
