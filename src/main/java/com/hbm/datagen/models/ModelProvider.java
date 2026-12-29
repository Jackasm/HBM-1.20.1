package com.hbm.datagen.models;

import com.google.common.hash.Hashing;
import com.google.gson.JsonObject;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModAmmoItems;
import com.hbm.items.ModArmorItems;
import com.hbm.items.ModGunItems;
import com.hbm.items.ModItems;
import com.hbm.items.ModToolItems;
import com.hbm_addons.main.AddonRegistry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class ModelProvider implements DataProvider {

    private final PackOutput packOutput;

    public ModelProvider(PackOutput packOutput) {
        this.packOutput = packOutput;
    }

    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
        BlockModelGenerator generator = new BlockModelGenerator(packOutput);
        ItemModelGenerator itemGen = new ItemModelGenerator(packOutput);

        for (var entry : ModBlocks.BLOCK_MODELS.entrySet()) {
            RegistryObject<Block> blockReg = entry.getKey();
            Block block = blockReg.get();
            BlockModel type = entry.getValue();
            Object[] data = ModBlocks.MODEL_DATA.getOrDefault(blockReg, new Object[0]);

            switch (type) {
                case AIR -> generator.generateAir(block);
                case RAIL -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateRail(block, texture);
                }
                case LADDER -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateLadder(block, texture);
                }
                case MULTIBLOCK -> {
                    String objPath = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    String texturePath = data.length > 1 ? (String) data[1] : objPath;
                    generator.generateMultiblock(block, objPath, texturePath);
                }
                case MULTIBLOCK_NO_ITEM -> {
                    String objPath = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    String texturePath = data.length > 1 ? (String) data[1] : objPath;
                    generator.generateMultiblock(block, objPath, texturePath, true);
                }
                case MODEL_ITEM -> {
                    String particleTex = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateModelItem(block, particleTex);
                }
                case MODEL_ITEM_STATIC -> {
                    String particleTex = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateModelItemStatic(block, particleTex);
                }
                case CHAIN -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateChain(block, texture);
                }
                case TRAPDOOR -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateTrapdoor(block, texture);
                }
                case ENTITYBLOCK_ANIMATED -> {
                    String texture = data.length > 0 && data[0] instanceof String
                            ? (String) data[0]
                            : Objects.requireNonNull(blockReg.getId()).getPath();

                    Class<? extends Enum<?>> enumClass = null;
                    for (Object o : data) {
                        if (o instanceof Class<?> c && c.isEnum()) {
                            enumClass = (Class<? extends Enum<?>>) c;
                            break;
                        }
                    }

                    if (enumClass != null) {
                        generator.generateEntityBlockAnimatedEnum(block, texture, enumClass);
                    } else {
                        generator.generateEntityBlockAnimated(block, texture);
                    }
                }
                case CLASSIC_CABLE -> generator.generateClassicCable(block);
                case PNEUMATIC_TUBE -> generator.generatePneumaticTube(block, (String) data[0]);
                case CUBE_ALL -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateCubeAll(new Object[][]{{block, texture}});
                }
                case CUBE_FRONT_SIDE -> {
                    String frontTex = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath() + "_front";
                    String sideTex = data.length > 1 ? (String) data[1] : Objects.requireNonNull(blockReg.getId()).getPath() + "_side";
                    String topTex = data.length > 2 ? (String) data[2] : Objects.requireNonNull(blockReg.getId()).getPath() + "_top";
                    String bottomTex = data.length > 3 ? (String) data[3] : sideTex;
                    generator.generateCubeFrontSide(block, frontTex, sideTex, topTex, bottomTex);
                }
                case CUBE_FRONT_SIDE_HORIZONTAL -> {
                    String frontTex = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath() + "_front";
                    String sideTex = data.length > 1 ? (String) data[1] : Objects.requireNonNull(blockReg.getId()).getPath() + "_side";
                    String topTex = data.length > 2 ? (String) data[2] : Objects.requireNonNull(blockReg.getId()).getPath() + "_top";
                    String bottomTex = data.length > 3 ? (String) data[3] : sideTex;
                    generator.generateCubeFrontSideHorizontal(block, frontTex, sideTex, topTex, bottomTex);
                }
                case CUBE_ALL_TRANSLUCENT -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateCubeAllTranslucent(new Object[][]{{block, texture}});
                }
                case SLAG -> generator.generateSlag(block);
                case CUBE_ALL_SWITCH -> {
                    String offTex = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath() + "_off";
                    String onTex = data.length > 1 ? (String) data[1] : Objects.requireNonNull(blockReg.getId()).getPath() + "_on";
                    generator.generateCubeAllSwitch(block, offTex, onTex);
                }
                case PANE -> {
                    String paneTex = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    String edgeTex = data.length > 1 ? (String) data[1] : paneTex + "_edge";
                    String renderType = data.length > 2 ? (String) data[2] : null;
                    generator.generatePane(block, paneTex, edgeTex, renderType);
                }
                case BRICK_FURNACE -> generator.generateFurnace(block, "lit");
                case ELECTRIC_FURNACE -> generator.generateFurnace(block, "active");
                case BLAST_FURNACE -> {
                    String side = data.length > 0 ? (String) data[0] : "blast_furnace_side_alt";
                    String topOff = data.length > 1 ? (String) data[1] : "blast_furnace_top_off_alt";
                    String frontOff = data.length > 2 ? (String) data[2] : "blast_furnace_front_off_alt";
                    String topOn = data.length > 3 ? (String) data[3] : "blast_furnace_top_on_alt";
                    String frontOn = data.length > 4 ? (String) data[4] : "blast_furnace_front_on_alt";
                    generator.generateBlastFurnace(block, side, topOff, frontOff, topOn, frontOn);
                }
                case LAYERED -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateLayeredBlock(block, texture);
                }
                case ORE -> {
                    String oreTex = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    String baseTex = data.length > 1 ? (String) data[1] : "stone";
                    generator.generateOre(block, oreTex, baseTex);
                }
                case CROSS -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateCross(block, texture);
                }
                case DECO_CT, CT -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateCT(block, texture);
                }
                case PWR_CT -> generator.generatePWRCT(block);
                case PILE_CT -> generator.generatePileCT(block);
                case CUBE_AXIS_TEXTURES -> generator.generateCubeAxisTextures(block,
                        (String) data[0], (String) data[1], (String) data[2]);
                case CT_TRANSLUCENT -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateCT(block, texture, true);
                }
                case CUBE_TOP_BOTTOM -> {
                    String sideTex = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath() + "_side";
                    String topTex = data.length > 1 ? (String) data[1] : Objects.requireNonNull(blockReg.getId()).getPath() + "_top";
                    String bottomTex = data.length > 2 ? (String) data[2] : Objects.requireNonNull(blockReg.getId()).getPath() + "_bottom";
                    generator.generateCubeTopBottom(block, sideTex, topTex, bottomTex);
                }
                case OBJ_MODEL_FULL -> {
                    String objName = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    String textureName = data.length > 1 ? (String) data[1] : objName;
                    generator.generateObjBlocksFullDirections(new Object[][]{{block, objName, textureName}});
                }
                case OBJ_MODEL_HORIZONTAL -> {
                    String objName = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    String textureName = data.length > 1 ? (String) data[1] : Objects.requireNonNull(blockReg.getId()).getPath();
                    if (block == ModBlocks.CRANE_SPLITTER.get()) {
                        generator.generateHorizontalObjSplitter(block, objName, textureName);
                    } else {
                        generator.generateObjBlocksHorizontalDirections(new Object[][]{{block, objName, textureName}});
                    }
                }
                case ENUM_OBJ -> {
                    String objPrefix = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    Class<? extends Enum<?>> enumClass;
                    if (data.length > 1 && data[1] instanceof Class<?> clazz && clazz.isEnum()) {
                        enumClass = (Class<? extends Enum<?>>) clazz;
                    } else {
                        enumClass = (Class<? extends Enum<?>>) data[0];
                    }
                    generator.generateEnumObj(block, objPrefix, enumClass);
                }
                case STATIC_OBJ -> {
                    String blockName = Objects.requireNonNull(blockReg.getId()).getPath();
                    String objName = data.length > 0 ? (String) data[0] : blockName;
                    String particleTexture = data.length > 1 ? (String) data[1] : blockName;
                    generator.generateStaticObjBlock(block, objName, particleTexture);
                }
                case DOOR -> {
                    String texName = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateDoor(block, texName);
                }
                case GRATE -> {
                    String objPath = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateGrate(block, objPath);
                }
                case PILLAR -> {
                    String sideTex = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath() + "_side";
                    String endTex = data.length > 1 ? (String) data[1] : Objects.requireNonNull(blockReg.getId()).getPath() + "_top";
                    generator.generateCubeColumn(block, sideTex, endTex);
                }
                case ENUM_BLOCK -> {
                    String texturePrefix = Objects.requireNonNull(blockReg.getId()).getPath();
                    Class<? extends Enum<?>> enumClass;

                    if (data.length >= 2 && data[0] instanceof String str && data[1] instanceof Class<?> clazz && clazz.isEnum()) {
                        texturePrefix = str;
                        enumClass = (Class<? extends Enum<?>>) clazz;
                    } else {
                        enumClass = (Class<? extends Enum<?>>) data[0];
                    }

                    generator.generateEnumBlockWithItems(block, texturePrefix, enumClass);
                }
                case ENUM_PILLAR -> {
                    String texturePrefix = Objects.requireNonNull(blockReg.getId()).getPath();
                    String[] types = new String[]{"default"};

                    if (data.length > 0) {
                        if (data[0] instanceof String) {
                            texturePrefix = (String) data[0];
                        }
                        if (data.length > 1 && data[1] instanceof String[]) {
                            types = (String[]) data[1];
                        }
                    }
                    generator.generateEnumColumnWithItems(block, texturePrefix, types);
                }
                case PLANT -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generatePlant(block, texture);
                }
                case TALL_PLANT -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateTallPlant(block, texture);
                }
                case BEDROCK_ORE -> {
                    String baseTex = data.length > 0 ? (String) data[0] : "minecraft:block/bedrock";
                    String overlayPrefix = data.length > 1 ? (String) data[1] : "ore_random_";
                    generator.generateBedrockOre(block, baseTex, overlayPrefix);
                }
                case CONCRETE_SUPER -> generator.generateConcreteSuper(block);
                case STAIRS -> {
                    String textureName = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateStairs(block, textureName);
                }
                case SLAB -> {
                    String texture = data.length > 0 ? (String) data[0] : Objects.requireNonNull(blockReg.getId()).getPath();
                    generator.generateSlab(block, texture);
                }
                case NONE -> {}
            }
        }

        processItemModels(ModItems.ITEM_MODELS, ModItems.ITEM_MODEL_DATA, itemGen);
        processItemModels(ModAmmoItems.AMMO_MODELS, ModAmmoItems.AMMO_MODEL_DATA, itemGen);
        processItemModels(ModToolItems.TOOLS_MODELS, ModToolItems.TOOLS_MODEL_DATA, itemGen);
        processItemModels(ModArmorItems.ARMOR_MODELS, ModArmorItems.ARMOR_MODEL_DATA, itemGen);
        processItemModels(ModGunItems.GUN_MODELS, ModGunItems.GUN_MODEL_DATA, itemGen);
        processItemModels(AddonRegistry.ADDON_MODELS, AddonRegistry.ADDON_MODEL_DATA, itemGen);

        // Один путь — одна запись. Item-модель исторически перекрывает блочную
        // (например, FALLOUT: блок без BlockItem, а предмету нужна своя иконка).
        // Две item-модели на один путь — ошибка, а не order-dependent overwrite.
        Map<Path, ItemModelGenerator.JsonEntry> models = new LinkedHashMap<>();
        java.util.Set<Path> blockPaths = new java.util.HashSet<>();
        for (BlockModelGenerator.JsonEntry entry : generator.getEntries()) {
            Path path = entry.path().toAbsolutePath().normalize();
            blockPaths.add(path);
            models.put(path, new ItemModelGenerator.JsonEntry(entry.json(), entry.path(), null));
        }
        for (ItemModelGenerator.JsonEntry entry : itemGen.getEntries()) {
            Path path = entry.path().toAbsolutePath().normalize();
            if (models.containsKey(path) && !blockPaths.contains(path)) {
                throw new IllegalStateException("Две item-модели на один путь: " + path);
            }
            if (blockPaths.contains(path)) {
                System.out.println("[HBM][Models] item model overrides block model: " + path);
            }
            models.put(path, entry);
        }

        List<CompletableFuture<?>> futures = new ArrayList<>();
        for (Map.Entry<Path, ItemModelGenerator.JsonEntry> entry : models.entrySet()) {
            ItemModelGenerator.JsonEntry model = entry.getValue();
            if (model.raw() != null) {
                byte[] raw = model.raw();
                try {
                    cache.writeIfNeeded(entry.getKey(), raw, Hashing.sha1().hashBytes(raw));
                } catch (java.io.IOException e) {
                    throw new RuntimeException("Не удалось записать legacy-модель: " + entry.getKey(), e);
                }
                futures.add(CompletableFuture.completedFuture(null));
            } else {
                futures.add(DataProvider.saveStable(cache, model.json(), entry.getKey()));
            }
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    private Class<? extends Enum<?>> getEnumClassFromData(Object[] data) {
        for (Object obj : data) {
            if (obj instanceof Class<?> clazz && clazz.isEnum()) {
                return (Class<? extends Enum<?>>) clazz;
            }
        }
        return null;
    }

    private void processItemModels(Map<RegistryObject<Item>, ItemModelType> itemModels,
                                   Map<RegistryObject<Item>, Object[]> modelData,
                                   ItemModelGenerator itemGen) {
        for (var entry : itemModels.entrySet()) {
            RegistryObject<net.minecraft.world.item.Item> itemReg = entry.getKey();
            String itemName = Objects.requireNonNull(itemReg.getId()).getPath();
            ItemModelType type = entry.getValue();
            Object[] data = modelData.getOrDefault(itemReg, new Object[0]);

            String textureName = itemName;

            String modelPath = itemName;
            int dataOffset = 0;
            ItemModelFormat format = ItemModelFormat.DEFAULT;
            if (data.length > 0 && data[0] instanceof ItemModelFormat f) {
                format = f;
                dataOffset = 1;
            }
            if (data.length > dataOffset && data[dataOffset] instanceof ItemModelGenerator.ModelPath mp) {
                modelPath = mp.path();
                dataOffset++;
            }
            String override = data.length > dataOffset && data[dataOffset] instanceof String s ? s : null;

            if (type == ItemModelType.GENERATED_TINY) {
                if (itemName.startsWith("powder_tiny_")) {
                    textureName = itemName.replace("powder_tiny_", "powder_");
                }
            }

            if (data.length > 0 && data[0] instanceof String) {
                textureName = (String) data[0];
            }

            switch (type) {
                case NONE -> {
                    textureName = itemName;
                    if (data.length > 0 && data[0] instanceof String) {
                        textureName = (String) data[0];
                    }
                    itemGen.generateNoneWithTexture(itemName, textureName);
                }
                case PROPERTY_VARIANTS -> itemGen.generatePropertyVariants(itemName, (String) data[0], (String[]) data[1]);
                case GENERATED -> itemGen.generateGenerated(modelPath, override != null ? override : textureName, format);
                case GENERATED_TINY -> itemGen.generateGeneratedTiny(itemName, textureName);
                case HANDHELD -> itemGen.generateHandheld(modelPath, override != null ? override : textureName, format);
                case HANDHELD_ROD -> itemGen.generateHandheldRod(itemName, textureName);
                case SPAWN_EGG -> itemGen.generateSpawnEgg(itemName);
                case BUILTIN_ENTITY -> {
                    if (format == ItemModelFormat.LEGACY_EXACT) {
                        itemGen.generateBuiltinEntity(modelPath, override != null ? override : modelPath, format);
                    } else {
                        itemGen.generateBuiltinEntity(itemName);
                    }
                }
                case OBJ_ITEM -> {
                    if (format == ItemModelFormat.LEGACY_EXACT) {
                        String objPath = override != null ? override : "models/item/" + modelPath + ".obj";
                        itemGen.generateObjItem(modelPath, objPath, format);
                    } else {
                        String objPath = data.length > dataOffset ? data[dataOffset] + ".obj" : "models/item/missile_part" + itemName + ".obj";
                        itemGen.generateObjItem(itemName, objPath);
                    }
                }
                case ENUM_ITEM -> {
                    if (data.length > 0 && data[0] instanceof Class<?>) {
                        Class<? extends Enum<?>> enumClass = (Class<? extends Enum<?>>) data[0];
                        itemGen.generateEnumItemFromEnum(itemName, enumClass);
                    } else if (data.length > 0 && data[0] instanceof String[] types) {
                        String baseTexture = data.length > 1 && data[1] instanceof String ? (String) data[1] : itemName;
                        itemGen.generateEnumItem(itemName, types, baseTexture);
                    }
                }
                case ENUM_ITEM_TINTED -> {
                    // data[0] - baseTexture (опционально), data[1] - overlayTexture (опционально)
                    String baseTexture = data.length > 0 && data[0] instanceof String ? (String) data[0] : itemName;
                    String overlayTexture = data.length > 1 && data[1] instanceof String ? (String) data[1] : "ore_overlay";
                    itemGen.generateEnumItemTinted(itemName, baseTexture, overlayTexture);
                }
                case BEDROCK_ORE_ITEM -> {
                    String baseTexture = data.length > 0 ? (String) data[0] : "minecraft:block/bedrock";
                    String overlayPrefix = data.length > 1 ? (String) data[1] : "hbm:block/ore_random_";
                    itemGen.generateBedrockOreItem(itemName, baseTexture, overlayPrefix);
                }
                case GENERATED_LAYERED -> {
                    String baseTexture = null;
                    if (data[0] instanceof String) {
                        baseTexture = data.length > 0 ? (String) data[0] : itemName + "_base";
                    }
                    String overlayTexture = data.length > 1 ? (String) data[1] : itemName + "_overlay";
                    itemGen.generateGeneratedLayered(itemName, baseTexture, overlayTexture);
                }
            }
        }
    }

    @Override
    public @NotNull String getName() {
        return "HBM Block Models";
    }
}