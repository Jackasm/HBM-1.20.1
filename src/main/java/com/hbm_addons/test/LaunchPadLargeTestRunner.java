package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemMissile;
import com.hbm.tileentity.bomb.TileEntityLaunchPadLarge;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

/**
 * Большая пусковая площадка: тикер, заряд, топливо и отсечение.
 *
 * <p>Стенд поймал бы ровно те три дефекта, что видел владелец в игре: у блока не было
 * {@code getTicker}, поэтому {@code tick()} не вызывался — аккумулятор не заряжал,
 * баки не переключались под топливо ракеты, а ракета не уезжала на клиент для рендера.
 * Четвёртая проверка — форма отсечения: пустая, иначе соседние блоки прячут грани.
 */
public class LaunchPadLargeTestRunner extends TestRunner {

    private static final Direction FACING = Direction.NORTH;

    private final FakePlayer player;
    private TileEntityLaunchPadLarge pad;
    private int phase = 0;
    private int phaseTicks = 0;

    public LaunchPadLargeTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
        this.player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "launch_pad_large"));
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
        if (tickCount < 5) {
            return false;
        }

        if (phase == 0) {
            place();
            phase = 1;
            return false;
        }

        phaseTicks++;
        switch (phase) {
            case 1 -> {
                // Аккумулятор: тикер должен зарядить площадку из слота 2.
                pad.getInventory().setStackInSlot(2, new ItemStack(ModItems.BATTERY_CREATIVE.get()));
                phase = 2;
                phaseTicks = 0;
                return false;
            }
            case 2 -> {
                if (phaseTicks < 5) {
                    return false;
                }
                check("battery_charges_pad", pad.getPower() > 0);
                metric("power_after_battery", pad.getPower());

                // Ракета: форм-фактор и тип топлива должны обновиться в тике.
                pad.getInventory().setStackInSlot(0, new ItemStack(ModItems.MISSILE_NUCLEAR.get()));
                phase = 3;
                phaseTicks = 0;
                return false;
            }
            case 3 -> {
                if (phaseTicks < 5) {
                    return false;
                }
                check("missile_sets_form_factor",
                        pad.formFactor == ItemMissile.MissileFormFactor.ATLAS.ordinal());
                check("missile_sets_oxidizer_tank",
                        pad.tanks[1].getTankType() == Fluids.OXYGEN.get());
                check("missile_sets_fuel_tank",
                        pad.tanks[0].getTankType() == Fluids.KEROSENE_REFORM.get());
                check("missile_kept_in_slot", !pad.getInventory().getStackInSlot(0).isEmpty());
                metric("form_factor", pad.formFactor);
                metric("tank0", pad.tanks[0].getTankType().getName());
                metric("tank1", pad.tanks[1].getTankType().getName());
                boolean pass = true;
                for (CheckResult result : checks) {
                    if (!result.pass) {
                        pass = false;
                        break;
                    }
                }
                finish(pass);
                return true;
            }
            default -> {
                return true;
            }
        }
    }

    private void place() {
        BlockDummyable block = (BlockDummyable) ModBlocks.LAUNCH_PAD_LARGE.get();
        BlockPos clicked = new BlockPos(8, 200, 24);

        clearArea(clicked, 12, 4, 12);
        player.setYRot(yawFor(FACING));
        player.setXRot(0.0F);

        block.setPlacedBy(level, clicked, block.defaultBlockState(), player,
                new ItemStack(ModBlocks.LAUNCH_PAD_LARGE.get()));

        BlockPos core = block.findCore(level, clicked);
        check("pad_placed", core != null);
        if (core == null) {
            finish(false);
            return;
        }
        var be = level.getBlockEntity(core);
        check("block_entity_present", be instanceof TileEntityLaunchPadLarge);
        if (!(be instanceof TileEntityLaunchPadLarge launchPad)) {
            finish(false);
            return;
        }
        this.pad = launchPad;

        BlockState state = level.getBlockState(core);
        check("core_state", state.getValue(BlockDummyable.DUMMY_STATE) == 2);
        check("occlusion_shape_empty",
                block.getOcclusionShape(state, level, core).isEmpty());
        check("ticker_registered", block.getTicker(level, state,
                com.hbm.tileentity.ModTileEntity.LAUNCH_PAD_LARGE.get()) != null);
    }
}
