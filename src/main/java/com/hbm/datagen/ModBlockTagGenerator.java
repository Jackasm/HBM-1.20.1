package com.hbm.datagen;

import com.hbm.blocks.ModBlockTags;
import com.hbm.blocks.ModBlocks;
import com.hbm.util.RefStrings;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ModBlockTagGenerator extends BlockTagsProvider {
    public ModBlockTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, RefStrings.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {

        for (Map.Entry<RegistryObject<Block>, ToolInfo> entry : ModBlocks.BLOCK_TOOL.entrySet()) {
            Block block = entry.getKey().get();
            ToolInfo tool = entry.getValue();

            switch (tool.getTool()) {
                case PICKAXE -> tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block);
                case AXE -> tag(BlockTags.MINEABLE_WITH_AXE).add(block);
                case SHOVEL -> tag(BlockTags.MINEABLE_WITH_SHOVEL).add(block);
                case NONE -> {}
            }

            switch (tool.getLevel()) {
                case STONE -> tag(BlockTags.NEEDS_STONE_TOOL).add(block);
                case IRON -> tag(BlockTags.NEEDS_IRON_TOOL).add(block);
                case DIAMOND -> tag(BlockTags.NEEDS_DIAMOND_TOOL).add(block);
                case NETHERITE -> {}
                case NONE -> {}
            }
        }

        this.tag(BlockTags.CLIMBABLE)
                .add(
                        ModBlocks.LADDER_STURDY.get(),
                        ModBlocks.LADDER_IRON.get(),
                        ModBlocks.LADDER_GOLD.get(),
                        ModBlocks.LADDER_ALUMINIUM.get(),
                        ModBlocks.LADDER_COPPER.get(),
                        ModBlocks.LADDER_TITANIUM.get(),
                        ModBlocks.LADDER_LEAD.get(),
                        ModBlocks.LADDER_COBALT.get(),
                        ModBlocks.LADDER_STEEL.get(),
                        ModBlocks.LADDER_TUNGSTEN.get()
                );

        this.tag(BlockTags.IMPERMEABLE)
                .add(
                        ModBlocks.REINFORCED_GLASS.get(),
                        ModBlocks.REINFORCED_GLASS_PANE.get(),
                        ModBlocks.REINFORCED_LAMINATE_PANE.get()
                );

        // Тег для добычи лопатой
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(
                        ModBlocks.FALLOUT.get()
                );


        // Стандартные теги добычи для ВСЕХ руд
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(
                        ModBlocks.ORE_BEDROCK.get()


                );


        // Руды, требующие ЖЕЛЕЗНУЮ кирку и выше
        this.tag(BlockTags.NEEDS_IRON_TOOL)
                .add(
                        ModBlocks.ORE_BEDROCK.get()

                );

        // Ванильный RailState соединяет рельсы только через #minecraft:rails
        // (BaseRailBlock.isRail), поэтому без этого тега HBM-рельсы не образуют
        // ни поворотов, ни уклонов.
        this.tag(BlockTags.RAILS)
                .add(
                        ModBlocks.RAIL_WOOD.get(),
                        ModBlocks.RAIL_NARROW.get(),
                        ModBlocks.RAIL_HIGHSPEED.get()
                );

        // OreDictionary oreUranium / oreAsbestos -> Forge BLOCK tags.
        // The item tags with matching names are a different registry and
        // cannot be queried from the drilled BlockState.
        this.tag(ModBlockTags.ORE_URANIUM).add(
                ModBlocks.ORE_URANIUM.get(),
                ModBlocks.ORE_URANIUM_DEEPSLATE.get(),
                ModBlocks.ORE_URANIUM_SCORCHED.get(),
                ModBlocks.ORE_GNEISS_URANIUM.get(),
                ModBlocks.ORE_GNEISS_URANIUM_SCORCHED.get(),
                ModBlocks.ORE_NETHER_URANIUM.get(),
                ModBlocks.ORE_NETHER_URANIUM_SCORCHED.get(),
                ModBlocks.ORE_SELLAFIELD_URANIUM_SCORCHED.get()
        );
        this.tag(ModBlockTags.ORE_ASBESTOS).add(
                ModBlocks.ORE_ASBESTOS.get(),
                ModBlocks.ORE_ASBESTOS_DEEPSLATE.get(),
                ModBlocks.ORE_GNEISS_ASBESTOS.get()
        );
        // BlockOreBasalt encodes mineral TYPE as a blockstate property.
        // Putting the entire basalt block in an asbestos tag would also
        // classify its sulfur, fluorite, gem and molysite variants.

        // Общие теги для совместимости
        this.tag(Tags.Blocks.ORES)
                .addTag(BlockTags.MINEABLE_WITH_PICKAXE);
    }
}