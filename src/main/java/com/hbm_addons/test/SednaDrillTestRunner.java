package com.hbm_addons.test;

import com.hbm.items.ModGunItems;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.weapon.sedna.impl.DrillMining;
import com.hbm.items.weapon.sedna.impl.DrillPower;
import com.hbm.items.weapon.sedna.impl.ItemGunDrill;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import java.util.HashSet;

public final class SednaDrillTestRunner extends TestRunner {
    public SednaDrillTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        if (++tickCount != 1) return true;
        try {
            ItemStack stack = new ItemStack(ModGunItems.GUN_DRILL.get());
            var drill = (ItemGunDrill) stack.getItem();
            var gasoline = Fluids.GASOLINE.get();
            var diesel = Fluids.DIESEL.get();
            var motor = drill.motor(stack);
            check("default_motor", !motor.electric() && motor.fuel() == gasoline && motor.cost() == 10);
            check("default_empty", drill.getFill(stack) == 0 && drill.getCharge(stack) == 0);
            check("reject_diesel", !drill.acceptsFluid(diesel, stack) && drill.tryFill(diesel, 100, stack) == 100);
            check("accept_gasoline", drill.acceptsFluid(gasoline, stack));
            check("accept_leaded", motor.accepts(Fluids.GASOLINE_LEADED.get()));
            check("tank_capacity", drill.tryFill(gasoline, 4500, stack) == 500 && drill.getFill(stack) == 4000 && drill.isFull(stack));
            check("full_rejects_more", drill.tryFill(gasoline, 10, stack) == 10);
            check("wrong_type_drain", drill.tryEmpty(diesel, 20, stack) == 0);
            check("consume_fuel", DrillPower.consume(stack, gasoline, 10, false) && drill.getFill(stack) == 3990);
            DrillPower.charge(stack, 1500, 1000);
            check("battery_capacity", DrillPower.energy(stack) == 1000);
            check("separate_reservoirs", DrillPower.consume(stack, null, 400, true)
                    && DrillPower.energy(stack) == 600 && drill.getFill(stack) == 3990);
            check("insufficient_energy", !DrillPower.consume(stack, null, 601, true) && DrillPower.energy(stack) == 600);
            ItemStack saved = ItemStack.of(stack.save(new CompoundTag()));
            check("nbt_roundtrip", DrillPower.fuel(saved) == 3990 && DrillPower.fuelType(saved) == gasoline && DrillPower.energy(saved) == 600);
            check("drain_all", drill.tryEmpty(gasoline, 5000, stack) == 3990 && DrillPower.fuelType(stack) == null);
            check("dry_fuel", !DrillPower.consume(stack, gasoline, 10, false));
            check("stone_harvest", drill.isCorrectToolForDrops(stack, Blocks.STONE.defaultBlockState()));
            check("diamond_tier_required", !drill.isCorrectToolForDrops(stack, Blocks.OBSIDIAN.defaultBlockState()));
            check("reject_non_pickaxe", !drill.isCorrectToolForDrops(stack, Blocks.DIRT.defaultBlockState()));

            BlockPos center = new BlockPos(10, 100, 10);
            var hit = new BlockHitResult(Vec3.atCenterOf(center), Direction.UP, center, false);
            for (int radius = 0; radius <= 3; radius++) {
                var targets = DrillMining.targets(hit, radius);
                int width = 2 * radius + 1;
                check("geometry_" + radius, targets.size() == width * width * width
                        && new HashSet<>(targets).size() == targets.size() && targets.get(0).equals(center));
            }
            check("radius_clamped", DrillMining.targets(hit, 99).size() == 343);
            check("miss_empty", DrillMining.targets(BlockHitResult.miss(Vec3.ZERO, Direction.UP, center), 1).isEmpty());
            metric("checks", checks.size());
            finish(checks.stream().allMatch(c -> c.pass));
        } catch (Exception ex) {
            ex.printStackTrace();
            check("exception_" + ex.getClass().getSimpleName(), false);
            finish(false);
        }
        return true;
    }
}
