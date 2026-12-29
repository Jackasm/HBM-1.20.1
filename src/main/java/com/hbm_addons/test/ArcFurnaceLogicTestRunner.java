package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.inventory.recipes.ArcFurnaceRecipes.ArcFurnaceRecipe;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemArcElectrode;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;
import java.util.UUID;

/**
 * #341: рабочая логика большой дуговой печи.
 *
 * <p>Стенд сам регистрирует пару рецептов (наборы рецептов переносятся отдельным
 * этапом), ставит машину и проверяет: нагрев идёт только с электродами и
 * энергией, прогресс растёт, твёрдый выход появляется, энергия тратится,
 * электроды изнашиваются, жидкий режим собирает расплав, NBT переживает
 * перезагрузку.</p>
 */
public class ArcFurnaceLogicTestRunner extends TestRunner {

    private final FakePlayer player;
    private final BlockDummyable machine = (BlockDummyable) ModBlocks.MACHINE_ARC_FURNACE_LARGE.get();
    private final BlockPos base = new BlockPos(8, 200, 8);

    private boolean recipesRegistered = false;

    public ArcFurnaceLogicTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
        this.player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "arc_logic"));
    }

    private static float yawFor(Direction dir) {
        return switch (dir) {
            case SOUTH -> 0.0F;
            case WEST -> 90.0F;
            case NORTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        };
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount < 5) return false;

        if (!recipesRegistered) {
            registerTestRecipes();
            recipesRegistered = true;
            return false;
        }

        testSolidMode();
        testLiquidMode();
        testNbtRoundtrip();

        boolean ok = true;
        for (CheckResult result : checks) {
            if (!result.pass) { ok = false; break; }
        }
        ArcFurnaceRecipes.clearForTest();
        finish(ok);
        return true;
    }

    private void registerTestRecipes() {
        ArcFurnaceRecipes.clearForTest();
        ArcFurnaceRecipes.register(AStack.of(Items.SAND, 1),
                ArcFurnaceRecipe.both(new ItemStack(ModItems.NUGGET_SILICON.get(), 2),
                        new MaterialStack(Mats.MAT_IRON, 10)));
        metric("recipes", ArcFurnaceRecipes.size());
    }

    private TileEntityMachineArcFurnaceLarge placeAndFill() {
        clearArea(base, 14, 8, 14);
        BlockState state = machine.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, Direction.NORTH);
        player.setYRot(yawFor(Direction.NORTH));
        player.setXRot(0.0F);
        level.setBlock(base, state, 3);
        machine.setPlacedBy(level, base, state, player, new ItemStack(machine));

        BlockPos core = base.relative(Direction.NORTH, -machine.getZOffset()).above(machine.getHeightOffset());
        if (!(level.getBlockEntity(core) instanceof TileEntityMachineArcFurnaceLarge furnace)) return null;

        for (int i = 0; i < 3; i++) {
            furnace.getInventory().insertItem(i,
                    new ItemStack(ModItems.ARC_ELECTRODE_GRAPHITE.get()), false);
        }
        furnace.setPower(1_000_000L);
        furnace.getInventory().insertItem(5, new ItemStack(Items.SAND, 4), false);
        return furnace;
    }

    private void testSolidMode() {
        TileEntityMachineArcFurnaceLarge furnace = placeAndFill();
        check("solid:placed", furnace != null);
        if (furnace == null) return;

        long powerBefore = furnace.getPower();
        for (int i = 0; i < 30; i++) furnace.tick();
        check("solid:lid_closed", furnace.lid < 1F);
        check("solid:progress_started", furnace.progress > 0F);
        check("solid:power_consumed", furnace.getPower() < powerBefore);

        for (int i = 0; i < 600; i++) furnace.tick();

        ItemStack output = furnace.getInventory().getStackInSlot(5);
        check("solid:output_produced", !output.isEmpty() && output.is(ModItems.NUGGET_SILICON.get()));
        // Без улучшения слот входа держит один предмет, значит на выходе 2 слитка.

        ItemStack electrode = furnace.getInventory().getStackInSlot(0);
        boolean worn = electrode.getItem() instanceof ItemArcElectrode arc
                ? arc.getDurability(electrode) > 0
                : electrode.is(ModItems.ARC_ELECTRODE_BURNT_GRAPHITE.get());
        check("solid:electrode_worn", worn);

        metric("solid:power", furnace.getPower());
        metric("solid:progress", furnace.progress);
        metric("solid:lid", furnace.lid);
    }

    private void testLiquidMode() {
        TileEntityMachineArcFurnaceLarge furnace = placeAndFill();
        check("liquid:placed", furnace != null);
        if (furnace == null) return;

        CompoundTag control = new CompoundTag();
        control.putBoolean("liquid", true);
        furnace.receiveControl(control);
        check("liquid:mode_on", furnace.liquidMode);

        long powerBefore = furnace.getPower();
        for (int i = 0; i < 600; i++) furnace.tick();

        int amount = 0;
        for (MaterialStack stack : furnace.liquids) amount += stack.amount;
        check("liquid:collected", amount > 0);
        check("liquid:mode_stays", furnace.liquidMode);
        check("liquid:power_consumed", furnace.getPower() < powerBefore);
        metric("liquid:amount", amount);
    }

    private void testNbtRoundtrip() {
        TileEntityMachineArcFurnaceLarge furnace = placeAndFill();
        if (furnace == null) {
            check("nbt:placed", false);
            return;
        }
        CompoundTag control = new CompoundTag();
        control.putBoolean("liquid", true);
        furnace.receiveControl(control);
        for (int i = 0; i < 600; i++) furnace.tick();

        CompoundTag tag = furnace.saveWithFullMetadata();

        TileEntityMachineArcFurnaceLarge restored = new TileEntityMachineArcFurnaceLarge(
                furnace.getBlockPos(), furnace.getBlockState());
        restored.load(tag);

        check("nbt:power", restored.getPower() == furnace.getPower());
        check("nbt:liquid_mode", restored.liquidMode == furnace.liquidMode);
        check("nbt:liquids", restored.liquids.size() == furnace.liquids.size());
        check("nbt:liquids_present", !restored.liquids.isEmpty());
        metric("nbt:power_value", restored.getPower());
        metric("nbt:liquid_stacks", restored.liquids.size());
    }
}
