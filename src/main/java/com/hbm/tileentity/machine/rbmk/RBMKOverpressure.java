package com.hbm.tileentity.machine.rbmk;

import com.hbm.api.fluid.FluidNet;
import com.hbm.api.fluid.FluidNode;
import com.hbm.api.fluid.IFluidPipe;
import com.hbm.api.fluid.IOverpressurable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.uninos.NodeNet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

record RBMKOverpressure(List<FluidNode> links, Set<BlockEntity> receivers) {
    static RBMKOverpressure capture(ServerLevel level, List<TileEntityRBMKColumn> columns) {
        if (!level.getGameRules().getBoolean(MainRegistry.RBMK_MELTDOWN_OVERPRESSURE)) {
            return new RBMKOverpressure(List.of(), Set.of());
        }

        Set<FluidNet> nets = new HashSet<>();
        for (TileEntityRBMKColumn column : columns) {
            if (column instanceof TileEntityRBMKFluidColumn fluid) fluid.forEachSteamNetwork(level, nets::add);
        }

        Set<FluidNode> links = new HashSet<>();
        Set<BlockEntity> receivers = new HashSet<>();
        for (FluidNet net : nets) {
            links.addAll(net.getLinks());
            for (var receiver : net.getReceivers().keySet()) {
                if (!(receiver instanceof BlockEntity tile) || NodeNet.isInvalid(tile)) continue;
                if (tile instanceof TileEntityProxyCombo && tile.getBlockState().getBlock() instanceof BlockDummyable machine) {
                    BlockPos core = machine.findCore(level, tile.getBlockPos());
                    if (core != null && level.hasChunkAt(core)) {
                        BlockEntity host = level.getBlockEntity(core);
                        if (host != null) receivers.add(host);
                    }
                } else {
                    receivers.add(tile);
                }
            }
        }

        return new RBMKOverpressure(new ArrayList<>(links), receivers);
    }

    void rupture(ServerLevel level) {
        int count = Math.min(links.size() / 5, 100);
        for (FluidNode link : links.subList(0, count)) {
            for (BlockPos pos : link.getPositions()) {
                if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof IFluidPipe) {
                    level.removeBlock(pos, false);
                }
            }
        }

        for (BlockEntity receiver : receivers) {
            BlockPos pos = receiver.getBlockPos();
            if (!level.hasChunkAt(pos) || level.getBlockEntity(pos) != receiver) continue;
            if (receiver instanceof IOverpressurable special) {
                special.explode(level, pos.getX(), pos.getY(), pos.getZ());
            } else {
                level.removeBlock(pos, false);
                level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        5F, Level.ExplosionInteraction.NONE);
            }
        }
    }
}