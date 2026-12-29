package com.hbm.blocks.machine.pile;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.generic.BlockFlammable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Кирпич для сборки новой поленницы. */
public class BlockPileBrick extends BlockFlammable implements IToolable {
    public BlockPileBrick(Properties properties) {
        super(properties, 30, 5);
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float hitX, float hitY, float hitZ, ToolType tool) {
        if (tool != ToolType.HAND_DRILL || !side.getAxis().isHorizontal()) return false;
        if (level.isClientSide) return true;
        if (!PileFormation.form(level, pos, side.getOpposite()))
            player.displayClientMessage(Component.translatable("hbm.pile.error.formation"), true);
        return true;
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.STONE)
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .pushReaction(PushReaction.BLOCK);
    }
}
