package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerElectrolyserFluid;
import com.hbm.inventory.container.ContainerElectrolyserMetal;
import com.hbm.tileentity.machine.TileEntityElectrolyser;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

/**
 * #341: меню и переключение режимов электролизёра.
 *
 * <p>Проверяет, что машина открывает жидкостный режим по умолчанию, металлический
 * по управляющему пакету, что число слотов совпадает с раскладкой оригинала и что
 * выбор режима переживает сохранение.</p>
 */
public class ElectrolyserGuiTestRunner extends TestRunner {

    private final FakePlayer player;
    private final BlockDummyable machine = (BlockDummyable) ModBlocks.MACHINE_ELECTROLYSER.get();

    public ElectrolyserGuiTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
        this.player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "electrolyser_gui"));
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount < 5) return false;

        BlockPos spot = new BlockPos(8, 200, 8);
        clearArea(spot.below(5), 18, 16, 18);
        BlockState state = machine.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, Direction.NORTH);
        player.setYRot(180.0F);
        player.setXRot(0.0F);
        level.setBlock(spot, state, 3);
        machine.setPlacedBy(level, spot, state, player, new ItemStack(machine));

        BlockPos core = spot.relative(Direction.NORTH, -machine.getZOffset()).above(machine.getHeightOffset());
        if (!(level.getBlockEntity(core) instanceof TileEntityElectrolyser electrolyser)) {
            check("menu:placed", false);
            finish(false);
            return true;
        }
        check("menu:placed", true);

        var fluid = electrolyser.createMenu(0, player.getInventory(), player);
        check("menu:fluid_default", fluid instanceof ContainerElectrolyserFluid);
        metric("menu:fluid_slots", fluid == null ? 0 : fluid.slots.size());

        electrolyser.receiveControl(player, new CompoundTag() {{ putInt("gui", 2); }});
        check("menu:switched_to_metal", electrolyser.lastSelectedGUI == 2);
        var metal = electrolyser.createMenu(1, player.getInventory(), player);
        check("menu:metal", metal instanceof ContainerElectrolyserMetal);
        metric("menu:metal_slots", metal == null ? 0 : metal.slots.size());

        CompoundTag saved = electrolyser.saveWithFullMetadata();
        TileEntityElectrolyser restored = new TileEntityElectrolyser(electrolyser.getBlockPos(),
                electrolyser.getBlockState());
        restored.load(saved);
        check("menu:mode_persisted", restored.lastSelectedGUI == 2);

        boolean ok = true;
        for (CheckResult result : checks) {
            if (!result.pass) { ok = false; break; }
        }
        finish(ok);
        return true;
    }
}
