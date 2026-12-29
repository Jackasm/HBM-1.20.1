package com.hbm.api.pneumatic;

import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Узел единой пневматической сети, независимой от энергии и жидкостей. */
public final class PneumaticNode extends GenNode<PneumaticNetwork> {
    public static final INetworkProvider<PneumaticNetwork> PROVIDER = PneumaticNetwork::new;

    public PneumaticNode(BlockPos pos) {
        super(PROVIDER, pos);
    }

    public static PneumaticNode pipe(BlockPos pos, Iterable<Direction> sides) {
        PneumaticNode node = new PneumaticNode(pos);
        for (Direction side : sides) {
            node.addConnection(pos.relative(side), side);
        }
        return node;
    }
}
