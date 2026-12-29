package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * #341: технические порты большой дуговой печи.
 *
 * <p>Для каждого из четырёх {@code FACING} машина ставится целиком, затем
 * проверяется: шесть портов, все клетки — {@code extra}-заглушки с
 * {@link TileEntityProxyCombo}, снаружи порта воздух, доступ к инвентарю ядра
 * (30 слотов) и к энергии ядра, а также поворот набора портов вместе с машиной.</p>
 */
public class ArcFurnacePortsTestRunner extends TestRunner {

    private static final Direction[] FACINGS = {
            Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private final FakePlayer player;
    private final BlockDummyable machine = (BlockDummyable) ModBlocks.MACHINE_ARC_FURNACE_LARGE.get();
    private final BlockPos base = new BlockPos(8, 200, 8);

    private int facingIndex = 0;
    private int cooldown = 0;
    private final List<Set<BlockPos>> portSets = new ArrayList<>();

    public ArcFurnacePortsTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
        this.player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "arc_ports"));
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

        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        if (facingIndex >= FACINGS.length) {
            return finishRun();
        }

        checkFacing(FACINGS[facingIndex]);
        facingIndex++;
        cooldown = 2;
        return false;
    }

    private void checkFacing(Direction facing) {
        clearArea(base, 14, 8, 14);
        BlockState state = machine.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, facing);
        player.setYRot(yawFor(facing));
        player.setXRot(0.0F);
        level.setBlock(base, state, 3);
        machine.setPlacedBy(level, base, state, player, new ItemStack(machine));

        BlockPos core = coreFor(facing);
        String tag = facing.getName() + ":";
        check(tag + "core_placed", level.getBlockState(core).is(machine)
                && level.getBlockState(core).getValue(BlockDummyable.DUMMY_STATE) == 2);
        if (!(level.getBlockEntity(core) instanceof TileEntityMachineArcFurnaceLarge furnace)) {
            check(tag + "core_has_tile", false);
            return;
        }
        check(tag + "core_has_tile", true);

        List<BlockPos> ports = machine.getPortPositions(core, facing);
        Set<BlockPos> relative = new HashSet<>();
        for (BlockPos port : ports) relative.add(port.subtract(core));
        portSets.add(relative);
        check(tag + "portal_count_six", ports.size() == 6);
        check(tag + "ports_unique", new HashSet<>(ports).size() == ports.size());

        Set<BlockPos> cells = new HashSet<>(machine.getFilledPositions(core, facing));
        boolean allInForm = true;
        boolean allExtras = true;
        boolean inventoryReachesCore = true;
        boolean powerReachesCore = true;
        boolean outerAir = true;

        for (BlockPos port : ports) {
            if (!cells.contains(port)) allInForm = false;

            BlockState portState = level.getBlockState(port);
            if (!portState.is(machine) || portState.getValue(BlockDummyable.DUMMY_STATE) != 1) {
                allExtras = false;
            }

            BlockEntity be = level.getBlockEntity(port);
            if (!(be instanceof TileEntityProxyCombo proxy)) {
                allExtras = false;
                continue;
            }

            IItemHandler handler = proxy.getCapability(ForgeCapabilities.ITEM_HANDLER, null)
                    .resolve().orElse(null);
            if (handler == null || handler.getSlots() != furnace.getInventory().getSlots()) {
                inventoryReachesCore = false;
            }

            long before = furnace.getPower();
            proxy.setPower(before + 1000L);
            if (furnace.getPower() != before + 1000L) powerReachesCore = false;
            furnace.setPower(before);
        }

        for (var connection : machine.getPortConnections(core, facing)) {
            if (!level.getBlockState(connection.pos()).isAir()) outerAir = false;
        }

        check(tag + "ports_inside_form", allInForm);
        check(tag + "ports_are_extras", allExtras);
        check(tag + "port_inventory_reaches_core", inventoryReachesCore);
        check(tag + "port_power_reaches_core", powerReachesCore);
        check(tag + "port_outer_face_air", outerAir);

        metric(tag + "ports", ports.size());
    }

    private boolean finishRun() {
        // Поворот: набор портов при NORTH, повёрнутый на 90°, должен совпасть с EAST.
        if (portSets.size() == 4) {
            Set<BlockPos> north = portSets.get(0);
            Set<BlockPos> east = portSets.get(3);
            Set<BlockPos> rotated = new HashSet<>();
            for (BlockPos rel : north) {
                // Поворот вокруг оси Y: (x, z) -> (-z, x).
                rotated.add(new BlockPos(-rel.getZ(), rel.getY(), rel.getX()));
            }
            metric("north_rel", describe(north));
            metric("east_rel", describe(east));
            metric("rotated_rel", describe(rotated));
            check("ports_rotate_with_facing", rotated.equals(east));
        }

        boolean ok = true;
        for (CheckResult result : checks) {
            if (!result.pass) { ok = false; break; }
        }
        metric("facings", FACINGS.length);
        finish(ok);
        return true;
    }

    private static String describe(Set<BlockPos> set) {
        List<String> parts = new ArrayList<>();
        for (BlockPos pos : set) parts.add(pos.toShortString());
        parts.sort(String::compareTo);
        return String.join(" ", parts);
    }

    private BlockPos coreFor(Direction facing) {
        return base.relative(facing, -machine.getZOffset()).above(machine.getHeightOffset());
    }
}
