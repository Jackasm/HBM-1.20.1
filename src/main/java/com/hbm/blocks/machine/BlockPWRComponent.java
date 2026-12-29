package com.hbm.blocks.machine;

import com.hbm.blocks.ITooltipProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

/** Несформированные конструктивные элементы игровой многоблочной машины PWR. */
public class BlockPWRComponent extends Block implements ITooltipProvider {
    public BlockPWRComponent(Properties properties) {
        super(properties);
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL)
                .strength(5.0F, 10.0F).requiresCorrectToolForDrops();
    }
}
