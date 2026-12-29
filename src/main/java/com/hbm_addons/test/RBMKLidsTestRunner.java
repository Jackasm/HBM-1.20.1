package com.hbm_addons.test;


import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.handler.radiation.RadiationEvents;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

public final class RBMKLidsTestRunner extends TestRunner {
    private static final BlockPos SOURCE = new BlockPos(2, 200, 2);
    private static final BlockPos RECEIVER = SOURCE.east(4);
    private static final BlockPos CONTROL = SOURCE.south(6);
    private final FakePlayer player;
    private TileEntityRBMKColumn receiver;
    private float openRadiation;
    private double remainingAtSeal;

    public RBMKLidsTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "rbmk_lids"));
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        BlockPos top = RECEIVER.above(RBMKColumn.COLUMN_HEIGHT);
        RBMKColumn rod = (RBMKColumn) ModBlocks.RBMK_ROD.get();
        if (tickCount == 1) {
            clearArea(SOURCE, 10, 8, 10);
            TileEntityRBMKColumn source = place(rod, SOURCE);
            receiver = place(rod, RECEIVER);
            TileEntityRBMKColumn control = place(ModBlocks.RBMK_CONTROL.get(), CONTROL);
            if (source == null || receiver == null || control == null) {
                check("columns_formed", false);
                finish(false);
                return true;
            }
            check("columns_formed", true);
            check("control_uses_permanent_lid", ((RBMKColumn) control.getBlockState().getBlock()).hasLid(level, CONTROL)
                    && !install(CONTROL, new ItemStack(ModItems.RBMK_LID.get())));
            for (Direction side : new Direction[] {Direction.NORTH, Direction.WEST, Direction.SOUTH}) {
                for (int height = 0; height <= RBMKColumn.COLUMN_HEIGHT; height++) {
                    level.setBlockAndUpdate(SOURCE.relative(side).above(height), Blocks.STONE.defaultBlockState());
                }
            }
            load(source, new ItemStack(ModItems.RBMK_FUEL_PO210BE.get()));
            load(receiver, new ItemStack(ModItems.RBMK_FUEL_UEU.get()));
            RadiationEvents.setRadiation(level, SOURCE, 0);
            RadiationEvents.setRadiation(level, RECEIVER, 0);
        }
        if (tickCount == 8) {
            openRadiation = RadiationEvents.getRadiation(level, RECEIVER);
            check("open_column_emits_radiation", openRadiation > 0);
            remainingAtSeal = remaining();
            ItemStack glass = new ItemStack(ModItems.RBMK_LID_GLASS.get());
            check("glass_lid_installed_and_consumed", install(RECEIVER, glass) && glass.isEmpty());
            check("lid_persisted_in_top_state", level.getBlockState(top).getValue(RBMKColumn.LID) == RBMKColumn.Lid.GLASS);
            check("cover_raises_collision_by_quarter_block",
                    level.getBlockState(top).getCollisionShape(level, top).bounds().maxY == 1.25);
            check("second_lid_rejected", !install(RECEIVER, new ItemStack(ModItems.RBMK_LID.get())));
            RadiationEvents.setRadiation(level, SOURCE, 0);
            RadiationEvents.setRadiation(level, RECEIVER, 0);
        }
        if (tickCount == 15) {
            check("covered_column_reduces_local_radiation", RadiationEvents.getRadiation(level, RECEIVER) < openRadiation);
            check("shielding_does_not_stop_fuel_burnup", remaining() < remainingAtSeal);
            ItemStack screwdriver = new ItemStack(ModItems.SCREWDRIVER.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, screwdriver);
            var hit = new BlockHitResult(Vec3.atCenterOf(top), Direction.UP, top, false);
            var context = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
            check("screwdriver_removes_glass_lid",
                    screwdriver.getItem().useOn(context).consumesAction()
                            && !rod.hasLid(level, RECEIVER));
            check("removed_glass_lid_drops_once", dropCount(top, ModItems.RBMK_LID_GLASS.get()) == 1);
            check("opaque_lid_can_be_installed_after_removal",
                    install(top, new ItemStack(ModItems.RBMK_LID.get())));
            level.destroyBlock(top, false);
            check("breaking_column_drops_opaque_lid_once", dropCount(top, ModItems.RBMK_LID.get()) == 1);
            check("top_break_dismantles_column", level.getBlockState(RECEIVER).isAir());
            finish(checks.stream().allMatch(check -> check.pass));
            return true;
        }
        return false;
    }

    private boolean install(BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        boolean handled = stack.getItem().onItemUseFirst(stack, context).consumesAction();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        return handled;
    }

    private int dropCount(BlockPos pos, net.minecraft.world.item.Item item) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2), entity -> entity.getItem().is(item))
                .stream().mapToInt(entity -> entity.getItem().getCount()).sum();
    }

    private double remaining() {
        return receiver.saveWithoutMetadata().getCompound("fuel").getCompound("tag").getDouble("yield");
    }

    private TileEntityRBMKColumn place(Block block, BlockPos pos) {
        RBMKColumn column = (RBMKColumn) block;
        column.setPlacedBy(level, pos, column.defaultBlockState(), player, new ItemStack(column));
        return level.getBlockEntity(pos) instanceof TileEntityRBMKColumn placed ? placed : null;
    }

    private void load(TileEntityRBMKColumn channel, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        channel.interact(player, InteractionHand.MAIN_HAND);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }
}
