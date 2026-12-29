package com.hbm.render.overlay;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.generic.BlockResourceStone;
import com.hbm.blocks.generic.BlockTallPlant;
import com.hbm.blocks.machine.BlockSpotlight;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.Tags;

import java.util.ArrayList;
import java.util.List;

public class BlockOverlayProvider implements IOverlayProvider {

    @Override
    public boolean shouldRender(OverlayContext context) {
        return context.mc().level != null && context.mc().hitResult != null &&
                context.mc().hitResult.getType() == HitResult.Type.BLOCK;
    }

    @Override
    public List<OverlaySection> getSections(OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();

        BlockHitResult blockHit = (BlockHitResult) context.mc().hitResult;
        assert blockHit != null;
        BlockPos pos = blockHit.getBlockPos();
        Level level = context.mc().level;

        if (level == null) return sections;

        BlockState blockState = level.getBlockState(pos);
        Block block = blockState.getBlock();

        if (block instanceof ILookOverlay overlay) {
            sections.addAll(overlay.getSections(context));
        } else {
            OverlaySection mainSection = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);

            ItemStack stack = getDisplayStack(block, blockState);

            mainSection.setIcon(stack);

            Component name = block instanceof BlockResourceStone
                    ? stack.getHoverName()
                    : Component.translatable(block.getDescriptionId());
            mainSection.addLine(name.copy().withStyle(style -> style.withColor(0xffff00)));

            addPlantGrowth(mainSection, blockState);
            addLampStatus(mainSection, blockState);
            addMiningInfo(mainSection, context, blockState, pos);

            sections.add(mainSection);
        }
        return sections;
    }

    private ItemStack getDisplayStack(Block block, BlockState state) {
        ItemStack stack = new ItemStack(block.asItem());

        for (var prop : state.getProperties()) {
            if (prop instanceof EnumProperty<?> enumProp && prop.getName().equals("type")) {
                var value = state.getValue(enumProp);
                stack.getOrCreateTag().putInt("CustomModelData", value.ordinal());
                break;
            }
        }

        return stack;
    }

    private void addLampStatus(OverlaySection section, BlockState state) {
        if (!(state.getBlock() instanceof BlockSpotlight lamp)) return;
        if (state.getValue(BlockSpotlight.BROKEN)) {
            section.addLine(Component.translatable("hbm.overlay.lamp.broken").withStyle(ChatFormatting.RED));
            return;
        }
        boolean on = lamp.isOn(state);
        boolean auto = state.getValue(BlockSpotlight.AUTO);
        section.addLine(Component.translatable(on ? "hbm.overlay.lamp.on" : "hbm.overlay.lamp.off")
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED)
                .append(Component.literal(" · ").withStyle(ChatFormatting.GRAY))
                .append(Component.translatable(auto ? "hbm.overlay.lamp.auto" : "hbm.overlay.lamp.manual")
                        .withStyle(auto ? ChatFormatting.AQUA : ChatFormatting.YELLOW)));
    }

    private void addPlantGrowth(OverlaySection section, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof CropBlock crop) {
            addGrowthStage(section, crop.getAge(state), crop.getMaxAge(), crop.isMaxAge(state));
        } else if (state.is(Blocks.NETHER_WART)) {
            int age = state.getValue(NetherWartBlock.AGE);
            addGrowthStage(section, age, 3, age == 3);
        } else if (state.is(Blocks.COCOA)) {
            int age = state.getValue(CocoaBlock.AGE);
            addGrowthStage(section, age, 2, age == 2);
        } else if (state.is(Blocks.SWEET_BERRY_BUSH)) {
            int age = state.getValue(SweetBerryBushBlock.AGE);
            addGrowthStage(section, age, 3, age >= 2);
        } else if (state.is(Blocks.PITCHER_CROP)) {
            int age = state.getValue(PitcherCropBlock.AGE);
            addGrowthStage(section, age, 4, age == 4);
        } else if (block instanceof StemBlock) {
            int age = state.getValue(StemBlock.AGE);
            if (age == 7) section.addLine(Component.translatable("hbm.text.overlay_plant_waiting_fruit").withStyle(ChatFormatting.YELLOW));
            else addGrowthStage(section, age, 7, false);
        } else if (state.hasProperty(BlockStateProperties.BERRIES)) {
            addHarvestStatus(section, state.getValue(BlockStateProperties.BERRIES));
        } else if (block instanceof BlockTallPlant tall) {
            switch (tall.getVariant()) {
                case CD2 -> addGrowthStage(section, 1, 3, false);
                case CD3 -> addGrowthStage(section, 2, 3, false);
                case CD4 -> addGrowthStage(section, 3, 3, true);
                case WEED -> addHarvestStatus(section, true);
            }
        } else if (block instanceof AttachedStemBlock || state.is(Blocks.PUMPKIN)
                || state.is(Blocks.MELON) || state.is(Blocks.TORCHFLOWER)) {
            addHarvestStatus(section, true);
        }
    }

    private void addGrowthStage(OverlaySection section, int age, int maxAge, boolean harvestable) {
        String key = harvestable ? "hbm.text.overlay_plant_ripe_stage" : "hbm.text.overlay_plant_growth";
        section.addLine(Component.translatable(key, age, maxAge)
                .withStyle(harvestable ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
    }

    private void addHarvestStatus(OverlaySection section, boolean harvestable) {
        String key = harvestable ? "hbm.text.overlay_plant_ripe" : "hbm.text.overlay_plant_no_berries";
        section.addLine(Component.translatable(key).withStyle(harvestable ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
    }

    private void addMiningInfo(OverlaySection section, OverlayContext context, BlockState state, BlockPos pos) {

        Player player = context.mc().player;
        if (player == null) return;

        float hardness = state.getBlock().defaultDestroyTime();

        if (hardness >= 0) {
            // Иконка и информация об инструментах
            ItemStack toolIcon = getRequiredToolIcon(state);
            if (toolIcon != null) {
                boolean canHarvest = state.getBlock().canHarvestBlock(state, context.mc().level, pos, player);
                section.setToolIcon(toolIcon, canHarvest);
            }
        } else {
            // Нерушимые блоки
            section.addLine(Component.translatable("hbm.text.overlay_indestructible")
                    .withStyle(style -> style.withColor(0xFF0000)));
        }
    }

    private ItemStack getRequiredToolIcon(BlockState state) {
        // Сначала проверяем тип инструмента для добычи
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            // Кирки
            if (state.is(Tags.Blocks.NEEDS_NETHERITE_TOOL)) {
                return new ItemStack(Items.NETHERITE_PICKAXE);
            } else if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
                return new ItemStack(Items.DIAMOND_PICKAXE);
            } else if (state.is(BlockTags.NEEDS_IRON_TOOL)) {
                return new ItemStack(Items.IRON_PICKAXE);
            } else if (state.is(BlockTags.NEEDS_STONE_TOOL)) {
                return new ItemStack(Items.STONE_PICKAXE);
            } else {
                // Для блоков, которые можно добыть киркой, но без требований к материалу
                return new ItemStack(Items.WOODEN_PICKAXE);
            }
        }
        else if (state.is(BlockTags.MINEABLE_WITH_AXE)) {
            // Топоры
            if (state.is(Tags.Blocks.NEEDS_NETHERITE_TOOL)) {
                return new ItemStack(Items.NETHERITE_AXE);
            } else if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
                return new ItemStack(Items.DIAMOND_AXE);
            } else if (state.is(BlockTags.NEEDS_IRON_TOOL)) {
                return new ItemStack(Items.IRON_AXE);
            } else if (state.is(BlockTags.NEEDS_STONE_TOOL)) {
                return new ItemStack(Items.STONE_AXE);
            } else {
                return new ItemStack(Items.WOODEN_AXE);
            }
        }
        else if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            // Лопаты
            if (state.is(Tags.Blocks.NEEDS_NETHERITE_TOOL)) {
                return new ItemStack(Items.NETHERITE_SHOVEL);
            } else if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
                return new ItemStack(Items.DIAMOND_SHOVEL);
            } else if (state.is(BlockTags.NEEDS_IRON_TOOL)) {
                return new ItemStack(Items.IRON_SHOVEL);
            } else if (state.is(BlockTags.NEEDS_STONE_TOOL)) {
                return new ItemStack(Items.STONE_SHOVEL);
            } else {
                return new ItemStack(Items.WOODEN_SHOVEL);
            }
        }
        else if (state.is(BlockTags.MINEABLE_WITH_HOE)) {
            // Мотыги
            if (state.is(Tags.Blocks.NEEDS_NETHERITE_TOOL)) {
                return new ItemStack(Items.NETHERITE_HOE);
            } else if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
                return new ItemStack(Items.DIAMOND_HOE);
            } else if (state.is(BlockTags.NEEDS_IRON_TOOL)) {
                return new ItemStack(Items.IRON_HOE);
            } else if (state.is(BlockTags.NEEDS_STONE_TOOL)) {
                return new ItemStack(Items.STONE_HOE);
            } else {
                return new ItemStack(Items.WOODEN_HOE);
            }
        }
        else if (state.requiresCorrectToolForDrops()) {
            // Если требуется инструмент, но не указан тип, показываем общий инструмент
            // Проверяем требования к материалу
            if (state.is(Tags.Blocks.NEEDS_NETHERITE_TOOL)) {
                return new ItemStack(Items.NETHERITE_PICKAXE); // или любой незеритовый
            } else if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
                return new ItemStack(Items.DIAMOND_PICKAXE);
            } else if (state.is(BlockTags.NEEDS_IRON_TOOL)) {
                return new ItemStack(Items.IRON_PICKAXE);
            } else if (state.is(BlockTags.NEEDS_STONE_TOOL)) {
                return new ItemStack(Items.STONE_PICKAXE);
            } else {
                return new ItemStack(Items.WOODEN_PICKAXE);
            }
        }

        return null;
    }
}