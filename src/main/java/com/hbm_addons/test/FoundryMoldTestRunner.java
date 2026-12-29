package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.items.ModItems;
import com.hbm.tileentity.network.TileEntityFoundryCastingBase;
import com.hbm.tileentity.network.TileEntityFoundryChannel;
import com.hbm.tileentity.network.TileEntityFoundryMold;
import com.hbm.tileentity.network.TileEntityFoundryOutlet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;

import java.util.List;

/**
 * Три литейные формы под Т-образным желобом. Плавка должна одинаково
 * раскладываться по всем формам, а биллет — извлекаться из любой формы.
 */
public class FoundryMoldTestRunner extends TestRunner {

    private static final BlockPos[] MOLDS = {
            new BlockPos(0, 290, 0),
            new BlockPos(1, 290, 0),
            new BlockPos(2, 290, 0)
    };
    private static final BlockPos[] CHANNELS = {
            new BlockPos(0, 290, 1),
            new BlockPos(1, 290, 1),
            new BlockPos(2, 290, 1)
    };

    public FoundryMoldTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        clearArea(new BlockPos(1, 290, 0), 4, 4, 4);

        Block moldBlock = ModBlocks.FOUNDRY_MOLD.get();
        for (BlockPos pos : MOLDS) {
            level.setBlock(pos, moldBlock.defaultBlockState(), 3);
            if (level.getBlockEntity(pos) instanceof TileEntityFoundryCastingBase cast) {
                cast.inventory.setStackInSlot(0, new ItemStack(ModItems.MOLD_BILLET.get()));
            }
        }
        for (BlockPos pos : CHANNELS) {
            level.setBlock(pos, ModBlocks.FOUNDRY_CHANNEL.get().defaultBlockState(), 3);
        }

        TileEntityFoundryChannel center = (TileEntityFoundryChannel) level.getBlockEntity(CHANNELS[1]);
        TileEntityFoundryChannel.serverTick(level, CHANNELS[1], level.getBlockState(CHANNELS[1]), center);
        var silicon = new MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(9));
        check("channel_accepts_silicon", center.canAcceptPartialPour(level, CHANNELS[1], 0.5, 1.0, 0.5, Direction.UP, silicon));
        center.pour(level, CHANNELS[1], 0.5, 1.0, 0.5, Direction.UP, silicon);

        for (int i = 0; i < 300; i++) {
            for (BlockPos pos : CHANNELS) {
                if (level.getBlockEntity(pos) instanceof TileEntityFoundryChannel channel) {
                    TileEntityFoundryChannel.serverTick(level, pos, level.getBlockState(pos), channel);
                }
            }
            for (BlockPos pos : MOLDS) {
                if (level.getBlockEntity(pos) instanceof TileEntityFoundryMold mold) {
                    TileEntityFoundryMold.serverTick(level, pos, level.getBlockState(pos), mold);
                }
            }
        }

        var player = FakePlayerFactory.getMinecraft(level);
        for (int i = 0; i < MOLDS.length; i++) {
            BlockPos pos = MOLDS[i];
            var mold = (TileEntityFoundryCastingBase) level.getBlockEntity(pos);
            check("mold_" + i + "_has_billet", !mold.inventory.getStackInSlot(1).isEmpty()
                    && mold.inventory.getStackInSlot(1).is(ModItems.BILLET_SILICON.get()));
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            InteractionResult result = level.getBlockState(pos).getBlock()
                    .use(level.getBlockState(pos), level, pos, player, InteractionHand.MAIN_HAND, hit);
            check("mold_" + i + "_billet_extracted",
                    result == InteractionResult.CONSUME
                            && player.getInventory().countItem(ModItems.BILLET_SILICON.get()) == 1
                            && mold.inventory.getStackInSlot(1).isEmpty()
                            && mold.inventory.getStackInSlot(0).is(ModItems.MOLD_BILLET.get()));
        }

        // Разрушение боковой формы с готовым биллетом не должно терять биллет.
        BlockPos broken = MOLDS[2];
        if (level.getBlockEntity(broken) instanceof TileEntityFoundryCastingBase cast) {
            cast.inventory.setStackInSlot(1, new ItemStack(ModItems.BILLET_SILICON.get()));
        }
        AABB box = new AABB(broken).inflate(2);
        int before = level.getEntitiesOfClass(ItemEntity.class, box).size();
        level.destroyBlock(broken, true, player);
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, box);
        boolean billetDropped = drops.stream().anyMatch(e -> e.getItem().is(ModItems.BILLET_SILICON.get()));
        check("broken_mold_drops_billet", drops.size() > before && billetDropped);

        checkOutletLayout();

        finish(checks.stream().allMatch(result -> result.pass));
        return true;
    }

    /**
     * Вариант владельца: желоб на уровень выше, три выпускных блока над формами.
     */
    private void checkOutletLayout() {
        int ox = 6;
        BlockPos[] molds = {
                new BlockPos(ox, 290, 0),
                new BlockPos(ox + 1, 290, 0),
                new BlockPos(ox + 2, 290, 0)
        };
        BlockPos[] outlets = {
                new BlockPos(ox, 291, 0),
                new BlockPos(ox + 1, 291, 0),
                new BlockPos(ox + 2, 291, 0)
        };
        BlockPos[] channels = {
                new BlockPos(ox, 291, 1),
                new BlockPos(ox + 1, 291, 1),
                new BlockPos(ox + 2, 291, 1)
        };
        clearArea(new BlockPos(ox + 1, 291, 0), 4, 5, 4);
        for (BlockPos pos : molds) {
            level.setBlock(pos, ModBlocks.FOUNDRY_MOLD.get().defaultBlockState(), 3);
            if (level.getBlockEntity(pos) instanceof TileEntityFoundryCastingBase cast) {
                cast.inventory.setStackInSlot(0, new ItemStack(ModItems.MOLD_BILLET.get()));
            }
        }
        for (BlockPos pos : outlets) {
            level.setBlock(pos, ModBlocks.FOUNDRY_OUTLET.get().defaultBlockState()
                    .setValue(com.hbm.blocks.network.FoundryOutlet.FACING, Direction.NORTH), 3);
        }
        for (BlockPos pos : channels) {
            level.setBlock(pos, ModBlocks.FOUNDRY_CHANNEL.get().defaultBlockState(), 3);
        }

        BlockPos centerPos = channels[1];
        var center = (TileEntityFoundryChannel) level.getBlockEntity(centerPos);
        TileEntityFoundryChannel.serverTick(level, centerPos, level.getBlockState(centerPos), center);
        var silicon = new MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(9));
        center.pour(level, centerPos, 0.5, 1.0, 0.5, Direction.UP, silicon);

        for (int i = 0; i < 300; i++) {
            for (BlockPos pos : channels) {
                if (level.getBlockEntity(pos) instanceof TileEntityFoundryChannel channel) {
                    TileEntityFoundryChannel.serverTick(level, pos, level.getBlockState(pos), channel);
                }
            }
            for (BlockPos pos : outlets) {
                if (level.getBlockEntity(pos) instanceof TileEntityFoundryOutlet outlet) {
                    TileEntityFoundryOutlet.serverTick(level, pos, level.getBlockState(pos), outlet);
                }
            }
            for (BlockPos pos : molds) {
                if (level.getBlockEntity(pos) instanceof TileEntityFoundryMold mold) {
                    TileEntityFoundryMold.serverTick(level, pos, level.getBlockState(pos), mold);
                }
            }
        }
        for (int i = 0; i < molds.length; i++) {
            var mold = (TileEntityFoundryCastingBase) level.getBlockEntity(molds[i]);
            check("outlet_mold_" + i + "_has_billet", !mold.inventory.getStackInSlot(1).isEmpty()
                    && mold.inventory.getStackInSlot(1).is(ModItems.BILLET_SILICON.get()));
        }
    }
}
