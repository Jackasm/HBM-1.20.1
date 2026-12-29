package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.FoundryOutlet;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.network.TileEntityFoundryOutlet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayerFactory;


/**
 * Что происходит с чужим блоком поверх заглушки мультиблока:
 * у клетки остаётся proxy_combo, и новый блок не работает.
 */
public class FoundryOverlapTestRunner extends TestRunner {

    public FoundryOverlapTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        BlockPos base = new BlockPos(8, 290, 8);
        clearArea(base, 16, 8, 16);
        var machine = (BlockDummyable) ModBlocks.MACHINE_ARC_FURNACE_LARGE.get();
        var player = FakePlayerFactory.getMinecraft(level);
        Direction facing = Direction.NORTH;
        player.setYRot(180.0F);
        player.setXRot(0.0F);
        BlockState state = machine.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, facing);
        level.setBlock(base, state, 3);
        machine.setPlacedBy(level, base, state, player, new ItemStack(machine));
        BlockPos core = null;
        for (BlockPos pos : BlockPos.betweenClosed(base.offset(-12, -2, -12), base.offset(12, 8, 12))) {
            BlockState s = level.getBlockState(pos);
            if (s.is(machine) && s.getValue(BlockDummyable.DUMMY_STATE) == 2) {
                core = pos.immutable();
                break;
            }
        }
        check("core_placed", core != null);

        BlockPos extra = null;
        if (core != null) for (BlockPos pos : machine.getFilledPositions(core, facing)) {
            BlockState s = level.getBlockState(pos);
            if (s.is(machine) && s.getValue(BlockDummyable.DUMMY_STATE) == 1) {
                extra = pos;
                break;
            }
        }
        check("extra_found", extra != null);
        if (extra == null) {
            finish(false);
            return true;
        }
        check("extra_is_proxy", level.getBlockEntity(extra) instanceof TileEntityProxyCombo);

        BlockState outlet = ModBlocks.FOUNDRY_OUTLET.get().defaultBlockState()
                .setValue(FoundryOutlet.FACING, Direction.NORTH);
        level.setBlock(extra, outlet, 3);
        BlockEntity te = level.getBlockEntity(extra);
        metric("te_after_replace", te == null ? "null" : te.getClass().getSimpleName());
        check("replace_creates_outlet_te", te instanceof TileEntityFoundryOutlet);

        finish(checks.stream().allMatch(r -> r.pass));
        return true;
    }
}
