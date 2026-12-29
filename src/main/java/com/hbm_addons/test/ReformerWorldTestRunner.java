package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer;
import com.hbm.tileentity.storage.TileEntityBarrel;
import com.hbm.util.Library;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Reformer regression: original 3-region 7-layer shape, six external ports,
 * actual player placement, four facings, obstruction/teardown and real
 * HE and REFORMATE delivered through the external port network.
 */
public class ReformerWorldTestRunner extends TestRunner {
    private static final BlockPos CLICKED = new BlockPos(100, 250, 100);
    private static final float[] YAWS = {0F, 90F, 180F, 270F};
    private static final int RUN_TICKS = 80;

    private final FakePlayer player;
    private TileEntityMachineCatalyticReformer reformer;
    private BlockPos core;
    private BlockPos receiverPos;
    private int stage;
    private int runTicks;

    public ReformerWorldTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "reformer_test"));
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        switch (stage) {
            case 0 -> {
                shapeChecks();
                stage++;
                return false;
            }
            case 1 -> {
                clearArea(CLICKED, 8, 10, 8);
                if (!place(0F) || !(level.getBlockEntity(core) instanceof TileEntityMachineCatalyticReformer be)) {
                    check("real_machine_placed", false);
                    finish(false);
                    return true;
                }
                reformer = be;
                check("real_machine_placed", true);
                setupExternalNetwork();
                stage++;
                return false;
            }
            case 2 -> {
                if (runTicks++ < RUN_TICKS) return false;
                TileEntityBarrel barrel = level.getBlockEntity(receiverPos) instanceof TileEntityBarrel b ? b : null;
                check("powered_via_port", reformer.getPower() > 0);
                check("input_consumed", reformer.tanks[0].getFill() < 1_000);
                check("reformate_delivered_via_port", barrel != null && barrel.tank.getFill() > 0);
                check("other_products_created", reformer.tanks[2].getFill() > 0 && reformer.tanks[3].getFill() > 0);

                CompoundTag saved = reformer.saveWithoutMetadata();
                TileEntityMachineCatalyticReformer loaded =
                        new TileEntityMachineCatalyticReformer(core, level.getBlockState(core));
                loaded.load(saved);
                check("save_reload_power", loaded.getPower() == reformer.getPower());
                check("save_reload_tanks",
                        loaded.tanks[0].getFill() == reformer.tanks[0].getFill()
                                && loaded.tanks[3].getFill() == reformer.tanks[3].getFill());

                reformer.setPower(50_000);
                reformer.tanks[0].setFill(700);
                reformer.tanks[3].setFill(40);
                CompoundTag itemNbt = new CompoundTag();
                reformer.writeNBT(itemNbt);
                TileEntityMachineCatalyticReformer itemRestored =
                        new TileEntityMachineCatalyticReformer(core, level.getBlockState(core));
                itemRestored.readNBT(itemNbt);
                check("item_nbt_preserves_power_and_four_tanks",
                        itemRestored.getPower() == 50_000 && itemRestored.tanks[0].getFill() == 700
                                && itemRestored.tanks[3].getFill() == 40);

                CompoundTag forged = itemNbt.copy();
                CompoundTag data = forged.getCompound("persistent");
                data.putLong("power", Long.MAX_VALUE);
                data.putInt("t0_capacity", Integer.MAX_VALUE);
                data.putString("t1_type", Fluids.OIL.get().getName());
                data.putInt("t1_fill", 24_000);
                forged.put("persistent", data);
                TileEntityMachineCatalyticReformer guarded =
                        new TileEntityMachineCatalyticReformer(core, level.getBlockState(core));
                guarded.readNBT(forged);
                check("item_nbt_caps_power_and_capacity",
                        guarded.getPower() == TileEntityMachineCatalyticReformer.MAX_POWER
                                && guarded.tanks[0].getMaxFill() == 64_000);
                check("item_nbt_rejects_forged_product",
                        guarded.tanks[1].getTankType() == Fluids.REFORMATE.get()
                                && guarded.tanks[1].getFill() == 0);

                // Break an upper dummy in Survival: exactly one machine item
                // retains fluids and HE, while the catalyst drops separately.
                BlockPos breakPos = core.above(6);
                block().playerWillDestroy(level, breakPos, level.getBlockState(breakPos), player);
                level.removeBlock(breakPos, false);
                AABB dropsArea = new AABB(core.getX() - 6, core.getY() - 3, core.getZ() - 6,
                        core.getX() + 7, core.getY() + 10, core.getZ() + 7);
                List<ItemEntity> entities = level.getEntitiesOfClass(ItemEntity.class, dropsArea);
                int machineCount = 0, catalysts = 0;
                ItemStack machineDrop = ItemStack.EMPTY;
                for (ItemEntity e : entities) {
                    ItemStack stack = e.getItem();
                    if (stack.is(block().asItem())) {
                        machineCount++;
                        machineDrop = stack.copy();
                    }
                    if (stack.is(ModItems.CATALYTIC_CONVERTER.get())) catalysts++;
                    e.discard();
                }
                check("upper_dummy_break_removes_all",
                        level.getBlockState(core).isAir()
                                && block().getFilledPositions(core, Direction.SOUTH).stream()
                                .noneMatch(p -> level.getBlockState(p).is(block())));
                info("items", machineCount + "/" + catalysts);
                check("break_machine_item_once", machineCount == 1);
                check("break_drops_catalyst_separately", catalysts == 1);
                CompoundTag persistent = machineDrop.getTag() == null ? new CompoundTag()
                        : machineDrop.getTag().getCompound("persistent");
                check("break_item_keeps_energy_and_liquids",
                        persistent.getLong("power") == 50_000
                                && persistent.getInt("t0_fill") == 700
                                && persistent.getInt("t3_fill") == 40);
                metric("dummies", block().getFilledPositions(core, Direction.SOUTH).size());
                metric("barrel", barrel == null ? -1 : barrel.tank.getFill());
                clearArea(CLICKED, 8, 10, 8);
                finish(checks.stream().allMatch(c -> c.pass));
                return true;
            }
            default -> {
                return true;
            }
        }
    }

    private void shapeChecks() {
        int placed = 0, shapeCorrect = 0, linked = 0, portsValid = 0, extrasCorrect = 0;
        int tornDown = 0, refused = 0, preserved = 0, noPartial = 0;

        for (float yaw : YAWS) {
            clearArea(CLICKED, 8, 10, 8);
            Direction facing = Direction.fromYRot(yaw);
            core = CLICKED.relative(facing, -block().getZOffset());
            var shape = block().getFilledPositions(core, facing);
            // Независимый набор клеток после разворота на 180° вокруг ядра.
            Set<BlockPos> expected = new HashSet<>();
            Direction localX = facing.getCounterClockWise();
            for (int x = -2; x <= 2; x++) {
                for (int z = -1; z <= 1; z++) {
                    for (int y = 0; y <= 6; y++) {
                        if (y <= 2 || x >= 0 || (y == 3 && z >= 0)) {
                            expected.add(core.relative(localX, x).relative(facing, z).above(y));
                        }
                    }
                }
            }
            expected.remove(core);
            check("turned_shape_" + facing.getName(), shape.equals(expected));
            Set<String> portsBefore = new HashSet<>(), portsAfter = new HashSet<>();
            for (var port : block().getPortConnections(core, facing)) {
                portsBefore.add(port.pos().asLong() + ":" + port.dir().getName());
            }
            for (var port : block().getPortConnections(core, facing.getOpposite())) {
                portsAfter.add(port.pos().asLong() + ":" + port.dir().getName());
            }
            check("turned_ports_" + facing.getName(), portsBefore.size() == 6
                    && portsBefore.equals(portsAfter));

            if (shape.size() == 84 && shape.contains(core.above(6))) shapeCorrect++;
            if (place(yaw) && level.getBlockEntity(core) instanceof TileEntityMachineCatalyticReformer be) {
                placed++;
                int goodLinks = 0, extraCount = 0, goodPorts = 0;
                for (BlockPos p : shape) {
                    if (core.equals(block().findCore(level, p))) goodLinks++;
                    BlockState state = level.getBlockState(p);
                    if (state.is(block()) && state.getValue(BlockDummyable.DUMMY_STATE) == 1) extraCount++;
                }
                if (goodLinks == shape.size()) linked++;
                if (extraCount == 6) extrasCorrect++;

                List<Library.PosDir> ports = block().getPortConnections(core, facing);
                for (Library.PosDir p : ports) {
                    BlockPos proxyPos = p.pos().relative(p.dir().getOpposite());
                    BlockEntity proxy = level.getBlockEntity(proxyPos);
                    if (proxy instanceof TileEntityProxyCombo combo && combo.getTE() == be
                            && ModTileEntity.PROXY_COMBO.get().isValid(combo.getBlockState())
                            && level.getBlockState(p.pos()).isAir()) {
                        goodPorts++;
                    }
                }
                if (ports.size() == 6 && goodPorts == 6) portsValid++;

                level.destroyBlock(core, false);
                boolean complete = level.getBlockState(core).isAir();
                for (BlockPos p : shape) {
                    if (level.getBlockState(p).is(block())) complete = false;
                }
                if (complete) tornDown++;
            }

            // A remote y=6 upper section must be part of the occupied-cell
            // check, not merely part of the region drawn after placement.
            clearArea(CLICKED, 8, 10, 8);
            BlockPos far = core.above(6);
            level.setBlock(far, Blocks.STONE.defaultBlockState(), 3);
            if (!place(yaw) && level.getBlockState(core).isAir()) refused++;
            if (level.getBlockState(far).is(Blocks.STONE)) preserved++;
            boolean noDummies = true;
            for (BlockPos p : shape) {
                if (level.getBlockState(p).is(block())) noDummies = false;
            }
            if (noDummies) noPartial++;
        }

        check("all_facings_place", placed == YAWS.length);
        check("original_84_dummies_and_upper_section", shapeCorrect == YAWS.length);
        check("every_dummy_finds_core", linked == YAWS.length);
        check("six_original_extra_ports", extrasCorrect == YAWS.length);
        check("all_proxy_types_and_faces_valid", portsValid == YAWS.length);
        check("teardown_all_facings", tornDown == YAWS.length);
        check("upper_section_obstruction_rejected", refused == YAWS.length);
        check("upper_section_foreign_block_preserved", preserved == YAWS.length);
        check("obstruction_leaves_no_dummies", noPartial == YAWS.length);
        clearArea(CLICKED, 8, 10, 8);
    }

    private void setupExternalNetwork() {
        reformer.getItemHandler().setStackInSlot(10, new ItemStack(ModItems.CATALYTIC_CONVERTER.get()));
        reformer.tanks[0].setType(Fluids.NAPHTHA.get());
        reformer.tanks[0].setFill(1_000);

        Direction facing = level.getBlockState(core).getValue(BlockDummyable.FACING);
        List<Library.PosDir> ports = block().getPortConnections(core, facing);
        Library.PosDir energy = ports.get(0);
        level.setBlock(energy.pos(), ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
        BlockPos cable2 = energy.pos().relative(energy.dir());
        level.setBlock(cable2, ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
        BlockPos batteryPos = cable2.relative(energy.dir());
        TestBatterySocket.source(level, batteryPos, energy.dir().getOpposite(), 1_000_000);

        Library.PosDir output = ports.get(2);
        receiverPos = output.pos();
        level.setBlock(receiverPos, ModBlocks.BARREL_STEEL.get().defaultBlockState(), 3);
        if (level.getBlockEntity(receiverPos) instanceof TileEntityBarrel barrel) {
            barrel.tank.setType(Fluids.REFORMATE.get());
            barrel.tank.setFill(0);
        }
    }

    private BlockDummyable block() {
        return (BlockDummyable) ModBlocks.MACHINE_CATALYTIC_REFORMER.get();
    }

    private boolean place(float yaw) {
        player.setYRot(yaw);
        player.setXRot(0F);
        Direction facing = Direction.fromYRot(yaw);
        core = CLICKED.relative(facing, -block().getZOffset());

        BlockState placed = block().defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, Direction.SOUTH);
        level.setBlock(CLICKED, placed, 3);
        block().setPlacedBy(level, CLICKED, placed, player, new ItemStack(block()));
        return level.getBlockEntity(core) instanceof TileEntityMachineCatalyticReformer;
    }
}
