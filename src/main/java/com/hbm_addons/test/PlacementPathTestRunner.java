package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;
import java.util.UUID;

/**
 * Обычная установка игроком (#250, аудит H4): путь setPlacedBy, а не прямой
 * placeMultiblock, плюс отказ при занятой позиции.
 */
public class PlacementPathTestRunner extends TestRunner {

    private final FakePlayer player;

    private record Case(String name, Block block, BlockEntityType<?> type, int x, int z) {}

    private static final Case[] CASES = {
            new Case("pumpjack", ModBlocks.MACHINE_PUMPJACK.get(),
                    com.hbm.tileentity.ModTileEntity.MACHINE_PUMPJACK.get(), 8, 8),
            new Case("oil_well", ModBlocks.MACHINE_OIL_WELL.get(),
                    com.hbm.tileentity.ModTileEntity.MACHINE_OIL_WELL.get(), 40, 8),
            new Case("hydrotreater", ModBlocks.MACHINE_HYDROTREATER.get(),
                    com.hbm.tileentity.ModTileEntity.MACHINE_HYDROTREATER.get(), 72, 8),
            new Case("vacuum", ModBlocks.MACHINE_VACUUM_DISTILL.get(),
                    com.hbm.tileentity.ModTileEntity.MACHINE_VACUUM_DISTILL.get(), 104, 8),
            new Case("reformer", ModBlocks.MACHINE_CATALYTIC_REFORMER.get(),
                    com.hbm.tileentity.ModTileEntity.MACHINE_CATALYTIC_REFORMER.get(), 136, 8),
    };

    private int index;
    private int phase;

    public PlacementPathTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        this.player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "placement_test"));
        this.player.setYRot(180.0F);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            flowerChecks();
            standardTurretChecks();
        }

        if (index >= CASES.length) {
            finish(checks.stream().allMatch(c -> c.pass));
            return true;
        }

        Case c = CASES[index];
        BlockDummyable block = (BlockDummyable) c.block();
        BlockPos clicked = new BlockPos(c.x(), 200, c.z());
        Direction dir = Direction.fromYRot(player.getYRot());
        BlockPos core = clicked.relative(dir, -block.getZOffset());

        if (phase == 0) {
            clearArea(clicked, 6, 16, 6);
            ItemStack stack = new ItemStack(c.block());
            block.setPlacedBy(level, clicked, block.defaultBlockState(), player, stack);

            var be = level.getBlockEntity(core);
            check(c.name() + "_formed_by_setPlacedBy", be != null && be.getType() == c.type());

            List<BlockPos> manifest = block.getPlacementPositions(core, dir);
            int missing = 0;
            for (BlockPos pos : manifest) {
                if (!level.getBlockState(pos).is(block)) missing++;
            }
            check(c.name() + "_manifest_placed", missing == 0);
            check(c.name() + "_clicked_block_is_not_leftover",
                    level.getBlockState(clicked).is(block));

            level.destroyBlock(core, false);
            int left = 0;
            for (BlockPos pos : manifest) {
                if (level.getBlockState(pos).is(block)) left++;
            }
            check(c.name() + "_removed_after_break", left == 0);
            phase = 1;
            return false;
        }

        clearArea(clicked, 6, 16, 6);
        BlockState coreState = block.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 2)
                .setValue(BlockDummyable.FACING, dir);
        List<BlockPos> manifest = block.getPlacementPositions(core, dir);
        BlockPos far = manifest.get(manifest.size() - 1);
        level.setBlock(far, Blocks.STONE.defaultBlockState(), 3);
        placeCore(core, coreState);
        boolean placed = block.placeMultiblock(level, core, dir);
        check(c.name() + "_occupied_rejected", !placed);
        check(c.name() + "_foreign_block_kept", level.getBlockState(far).is(Blocks.STONE));

        // Отдельный прогон: чистая площадка, занята только дальняя позиция.
        clearArea(clicked, 6, 16, 6);
        level.setBlock(far, Blocks.STONE.defaultBlockState(), 3);
        placeCore(clicked, block.defaultBlockState());
        block.setPlacedBy(level, clicked, block.defaultBlockState(), player, new ItemStack(c.block()));
        check(c.name() + "_setPlacedBy_rejected", level.getBlockEntity(core) == null
                || level.getBlockEntity(core).getType() != c.type());

        clearArea(clicked, 6, 16, 6);
        phase = 0;
        index++;
        return false;
    }
    private void standardTurretChecks() {
        BlockPos pos = new BlockPos(8, 200, 8);
        for (var entry : List.of(ModBlocks.TURRET_CHEKHOV, ModBlocks.TURRET_FRIENDLY, ModBlocks.TURRET_JEREMY,
                ModBlocks.TURRET_TAUON, ModBlocks.TURRET_RICHARD, ModBlocks.TURRET_MAXWELL, ModBlocks.TURRET_FRITZ,
                ModBlocks.TURRET_ARTY, ModBlocks.TURRET_HIMARS)) {
            var block = (com.hbm.blocks.turret.StandardTurretBlock) entry.get();
            String id = block.turret.name().toLowerCase(java.util.Locale.ROOT);
            boolean artillery = block instanceof com.hbm.blocks.turret.ArtilleryTurretBlock;
            var expectedType = artillery ? com.hbm.tileentity.ModTileEntity.TURRET_ARTILLERY.get()
                    : com.hbm.tileentity.ModTileEntity.TURRET_STANDARD.get();
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                clearArea(pos, 3, 2, 3);
                String name = id + "_" + facing.getName();
                player.setYRot(facing.toYRot());
                var preview = block.defaultBlockState().setValue(BlockDummyable.DUMMY_STATE, 0)
                        .setValue(BlockDummyable.FACING, facing);
                level.setBlockAndUpdate(pos, preview);
                check(name + "_preview_has_no_proxy", level.getBlockEntity(pos) == null);
                // Та же последовательность состояний, которую видит клиент при обычной установке.
                level.setBlockAndUpdate(pos, block.getCoreState(facing));
                var previewCore = level.getBlockEntity(pos);
                check(name + "_preview_updates_to_core", previewCore != null && previewCore.getType() == expectedType);
                clearArea(pos, 3, 2, 3);

                level.setBlockAndUpdate(pos, preview);
                block.setPlacedBy(level, pos, preview, player, new ItemStack(block));
                BlockPos core = block.findCore(level, pos);
                var tile = core == null ? null : level.getBlockEntity(core);
                var right = facing.getClockWise();
                var footprint = core == null ? List.<BlockPos>of() : block.getPlacementPositions(core, facing);
                int width = artillery ? 4 : 2;
                int left = artillery ? -1 : 0;
                var expectedFootprint = new java.util.HashSet<BlockPos>();
                for (int forward = 0; forward < width; forward++) {
                    for (int lateral = left; lateral < left + width; lateral++) {
                        expectedFootprint.add(pos.relative(facing, forward).relative(right, lateral));
                    }
                }
                check(name + "_adr35", core != null && java.util.Set.copyOf(
                        java.util.stream.Stream.concat(footprint.stream().filter(cell -> cell.getY() == pos.getY()),
                                java.util.stream.Stream.of(core)).toList()).equals(expectedFootprint));
                if (tile instanceof net.minecraft.world.MenuProvider provider) {
                    check(name + "_registered_core", tile.getType() == expectedType);
                    var center = net.minecraft.world.phys.Vec3.atLowerCornerOf(core).add(block.getModelOffset(facing));
                    var expected = net.minecraft.world.phys.Vec3.atCenterOf(pos)
                            .add(right.getStepX() * 0.5 + facing.getStepX() * (width - 1) * 0.5, -0.5,
                                    right.getStepZ() * 0.5 + facing.getStepZ() * (width - 1) * 0.5);
                    check(name + "_model_center", center.equals(expected));
                    check(name + "_menu", provider.createMenu(1, player.getInventory(), player)
                            instanceof com.hbm.inventory.container.ContainerTurretSentry);
                    if (tile instanceof com.hbm.tileentity.turret.TileEntityTurretBaseNT turret) {
                        var direction = net.minecraft.world.phys.Vec3.atLowerCornerOf(facing.getNormal());
                        double yaw = -Math.atan2(direction.x, direction.z);
                        turret.rotationYaw = yaw;
                        turret.turnTowards(turret.getTurretPos().add(direction.scale(10)));
                        check(name + "_aligned", turret.aligned);
                        turret.turnTowards(turret.getTurretPos().subtract(direction.scale(10)));
                        check(name + "_alignment_reset", !turret.aligned);
                        check(name + "_ammo_registered", turret.getAmmoList().stream().allMatch(ammoId -> {
                            var config = com.hbm.items.weapon.sedna.BulletConfig.configs.get(ammoId);
                            return config != null && config.ammo != null && !config.ammo.isEmpty();
                        }));
                    }
                    double height = level.getBlockState(core).getCollisionShape(level, core).max(Direction.Axis.Y);
                    check(name + "_collision_height", height == (artillery ? 1.0 : 0.5));
                } else {
                    check(name + "_registered_core", false);
                }
                check(name + "_ports_resolve_core", core != null && footprint.stream()
                        .allMatch(port -> core.equals(block.findCore(level, port))
                                && level.getBlockEntity(port) instanceof com.hbm.tileentity.TileEntityProxyCombo));
            }
        }
        clearArea(pos, 3, 2, 3);
        player.setYRot(180.0F);
    }

    /** Цветы и листва заменяются только внутри формы; ствол и сундук остаются препятствиями. */
    private void flowerChecks() {
        BlockDummyable block = (BlockDummyable) ModBlocks.MACHINE_CATALYTIC_REFORMER.get();
        BlockPos clicked = new BlockPos(8, 200, 8);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            clearArea(clicked, 6, 16, 6);
            BlockPos core = clicked.relative(facing, -block.getZOffset());
            BlockPos flower = core.relative(facing.getClockWise());
            level.setBlock(core.below(), Blocks.DIRT.defaultBlockState(), 3);
            level.setBlock(flower.below(), Blocks.DIRT.defaultBlockState(), 3);
            level.setBlock(core, Blocks.DANDELION.defaultBlockState(), 3);
            level.setBlock(flower, Blocks.ROSE_BUSH.defaultBlockState(), 3);
            level.setBlock(flower.above(), Blocks.ROSE_BUSH.defaultBlockState()
                    .setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 3);
            level.setBlock(core.above(), Blocks.OAK_LEAVES.defaultBlockState()
                    .setValue(LeavesBlock.PERSISTENT, true), 3);
            level.setBlock(core.above(2), Blocks.BIRCH_LEAVES.defaultBlockState()
                    .setValue(LeavesBlock.PERSISTENT, true), 3);
            BlockPos outside = core.relative(facing, 4);
            level.setBlock(outside, Blocks.OAK_LEAVES.defaultBlockState()
                    .setValue(LeavesBlock.PERSISTENT, true), 3);
            check("flowers_present_" + facing.getName(), level.getBlockState(core).is(Blocks.DANDELION)
                    && level.getBlockState(flower.above()).is(Blocks.ROSE_BUSH));
            check("flowers_legacy_check_" + facing.getName(),
                    com.hbm.blocks.MultiblockUtil.checkSpace(level, core,
                            new int[]{2, 0, 1, 1, 2, 2}, clicked, facing));
            player.setYRot(facing.toYRot());
            placeCore(clicked, block.defaultBlockState());
            block.setPlacedBy(level, clicked, block.defaultBlockState(), player, new ItemStack(block));
            check("flowers_placement_" + facing.getName(),
                    level.getBlockEntity(core) instanceof com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer
                            && level.getBlockState(flower).is(block)
                            && level.getBlockState(flower.above()).is(block));
            check("leaves_placement_" + facing.getName(), level.getBlockState(core.above()).is(block)
                    && level.getBlockState(core.above(2)).is(block));
            check("leaves_outside_kept_" + facing.getName(), level.getBlockState(outside).is(Blocks.OAK_LEAVES));
            clearArea(clicked, 6, 16, 6);
            level.setBlock(core, Blocks.OAK_LOG.defaultBlockState(), 3);
            check("leaves_keep_trunk_" + facing.getName(),
                    !block.checkRequirement(level, clicked, core, facing)
                            && level.getBlockState(core).is(Blocks.OAK_LOG));
            clearArea(clicked, 6, 16, 6);
            level.setBlock(core, Blocks.CHEST.defaultBlockState(), 3);
            var chest = level.getBlockEntity(core);
            check("flowers_keep_chest_" + facing.getName(),
                    !block.checkRequirement(level, clicked, core, facing)
                            && level.getBlockEntity(core) == chest);
        }
        clearArea(clicked, 6, 16, 6);
        player.setYRot(180F);
    }
}
