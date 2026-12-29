package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

public final class RBMKCoreTestRunner extends TestRunner {
    private static final BlockPos SOURCE = new BlockPos(4, 200, 4);
    private static final BlockPos CONTROL = SOURCE.east();
    private static final BlockPos RECEIVER = CONTROL.east();
    private static final BlockPos ABSORBER = SOURCE.south();
    private static final double FRESH_UEU_YIELD = 100_000_000;
    private final FakePlayer player;
    private TileEntityRBMKColumn source;
    private TileEntityRBMKColumn receiver;
    private TileEntityRBMKColumn control;
    private TileEntityRBMKColumn absorber;

    public RBMKCoreTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "rbmk_core"));
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            clearArea(SOURCE, 7, 5, 7);
            source = place(ModBlocks.RBMK_ROD.get(), SOURCE);
            receiver = place(ModBlocks.RBMK_ROD_MOD.get(), RECEIVER);
            control = place(ModBlocks.RBMK_CONTROL.get(), CONTROL);
            absorber = place(ModBlocks.RBMK_ABSORBER.get(), ABSORBER);
            if (source == null || receiver == null || control == null || absorber == null) {
                check("columns_formed", false);
                finish(false);
                return true;
            }
            check("columns_formed", true);
            load(source, new ItemStack(ModItems.RBMK_FUEL_PO210BE.get()));
            load(receiver, new ItemStack(ModItems.RBMK_FUEL_UEU.get()));
        }
        if (tickCount == 40) {
            check("closed_control_blocks_flux", remaining(receiver) == FRESH_UEU_YIELD);
            check("source_heats_absorber", absorber.saveWithoutMetadata().getDouble("heat") > 20);
            control.interact(player, InteractionHand.MAIN_HAND);
        }
        if (tickCount == 410) {
            check("control_fully_open", control.saveWithoutMetadata().getDouble("controlPosition") > 0.99);
            check("receiver_consumes_fuel", remaining(receiver) < FRESH_UEU_YIELD);
            CompoundTag previous = receiver.saveWithoutMetadata();
            TileEntityRBMKColumn restored = new TileEntityRBMKColumn(RECEIVER, receiver.getBlockState());
            restored.load(previous);
            check("fuel_state_round_trip", previous.equals(restored.saveWithoutMetadata()));
            finish(checks.stream().allMatch(check -> check.pass));
            return true;
        }
        return false;
    }

    private TileEntityRBMKColumn place(Block block, BlockPos pos) {
        RBMKColumn column = (RBMKColumn) block;
        column.setPlacedBy(level, pos, column.defaultBlockState(), player, new ItemStack(block));
        if (level.getBlockEntity(pos) instanceof TileEntityRBMKColumn placed) {
            return placed;
        }
        return null;
    }

    private void load(TileEntityRBMKColumn channel, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        channel.interact(player, InteractionHand.MAIN_HAND);
        check(channel == source ? "source_loaded" : "receiver_loaded", stack.isEmpty());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static double remaining(TileEntityRBMKColumn column) {
        return column.saveWithoutMetadata().getCompound("fuel").getCompound("tag").getDouble("yield");
    }
}
