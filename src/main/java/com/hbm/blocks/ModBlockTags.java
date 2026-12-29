package com.hbm.blocks;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import static com.hbm.util.ResLocation.ResLocation;

/**
 * Forge block tags for in-world ore checks. These are separate from item
 * OreDictionary-equivalent tags: drilling examines BlockState, not ItemStack.
 */
public final class ModBlockTags {
    public static final TagKey<Block> ORE_URANIUM = BlockTags.create(ResLocation("forge", "ores/uranium"));
    public static final TagKey<Block> ORE_ASBESTOS = BlockTags.create(ResLocation("forge", "ores/asbestos"));

    private ModBlockTags() { }
}
