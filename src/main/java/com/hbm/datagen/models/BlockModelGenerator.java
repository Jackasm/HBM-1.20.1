package com.hbm.datagen.models;

import com.hbm.items.machine.OilMachineBlockItem;
import com.hbm.items.machine.ItemMachineFractionTower;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hbm.util.EnumUtil;
import com.hbm.blocks.generic.BlockReeds;
import com.hbm.blocks.machine.pile.PilePart;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BlockModelGenerator {

    private final PackOutput packOutput;
    private final List<JsonEntry> entries = new ArrayList<>();

    public record JsonEntry(JsonObject json, Path path) {}

    public BlockModelGenerator(PackOutput packOutput) {
        this.packOutput = packOutput;
    }

    public List<JsonEntry> getEntries() {
        return entries;
    }

    public void generateObjBlocksFullDirections(Object[][] blocks) {
        String[] directions = {"north", "east", "south", "west", "up", "down"};
        int[] yRot = {0, 90, 180, 270, 0, 0};
        int[] xRot = {0, 0, 0, 0, 270, 90};

        for (Object[] pair : blocks) {
            Block block = (Block) pair[0];
            String objName = (String) pair[1];
            String name = getRegistryName(block);
            // Третий параметр - текстура для particle (если есть, иначе используем имя блока)
            String textureName = pair.length > 2 ? (String) pair[2] : name;

            // Blockstate с учётом facing
            JsonObject blockstate = new JsonObject();
            JsonObject variants = new JsonObject();

            for (int i = 0; i < directions.length; i++) {
                String dir = directions[i];
                JsonObject variant = new JsonObject();
                variant.addProperty("model", "hbm:block/" + name);
                if (yRot[i] != 0) variant.addProperty("y", yRot[i]);
                if (xRot[i] != 0) variant.addProperty("x", xRot[i]);
                variants.add("facing=" + dir, variant);
            }
            blockstate.add("variants", variants);
            saveBlockstate(block, blockstate);

            // Block model (заглушка с particle)
            JsonObject blockModel = new JsonObject();
            JsonObject textures = new JsonObject();
            textures.addProperty("particle", "hbm:block/" + textureName); // используем textureName
            if (name.endsWith("machine_hephaestus")) {
                // У «Гефеста» OBJ рисует BER; куб-заглушка закрывал стеклянную
                // часть и подменял Core текстурой машины.
                blockModel.add("textures", textures);
                blockModel.add("elements", new JsonArray());
            } else {
                blockModel.addProperty("parent", "block/cube_all");
                blockModel.add("textures", textures);
            }
            saveBlockModel(block, blockModel);

            // Item model (OBJ)
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("loader", "hbm:hfr_obj");
            itemModel.addProperty("model", "models/block/" + objName + ".obj");
            saveItemModel(name, itemModel);
        }
    }



    public void generateGrate(Block block, String objPath) {
        String name = getRegistryName(block);

        // Particle модель
        JsonObject particleModel = new JsonObject();
        particleModel.addProperty("parent", "block/cube_all");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + objPath);
        particleModel.add("textures", textures);
        saveBlockModel(block, particleModel);

        // OBJ модель
        JsonObject objModel = new JsonObject();
        objModel.addProperty("loader", "hbm:hfr_obj");
        objModel.addProperty("model", "models/block/" + objPath + ".obj");
        saveBlockModel(block, objModel, "_obj");

        // Blockstate с layer от 0 до 7
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        for (int layer = 0; layer <= 7; layer++) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name);
            variants.add("layer=" + layer, variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Item модель
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("loader", "hbm:hfr_obj");
        itemModel.addProperty("model", "models/block/" + objPath + ".obj");
        saveItemModel(name, itemModel);
    }

    public void generateObjBlocksHorizontalDirections(Object[][] blocks) {
        String[] directions = {"north", "south", "west", "east"};  // только горизонтальные
        int[] yRot = {0, 180, 270, 90};
        int[] xRot = {0, 0, 0, 0};

        for (Object[] pair : blocks) {
            Block block = (Block) pair[0];
            String objName = (String) pair[1];
            String name = getRegistryName(block);
            String textureName = pair.length > 2 ? (String) pair[2] : name;

            // Blockstate с учётом facing (только горизонтальные направления)
            JsonObject blockstate = new JsonObject();
            JsonObject variants = new JsonObject();

            for (int i = 0; i < directions.length; i++) {
                String dir = directions[i];
                JsonObject variant = new JsonObject();
                variant.addProperty("model", "hbm:block/" + name);
                if (yRot[i] != 0) variant.addProperty("y", yRot[i]);
                if (xRot[i] != 0) variant.addProperty("x", xRot[i]);
                variants.add("facing=" + dir, variant);
            }
            blockstate.add("variants", variants);
            saveBlockstate(block, blockstate);

            // Block model (заглушка)
            JsonObject blockModel = new JsonObject();
            blockModel.addProperty("parent", "block/cube_all");
            JsonObject textures = new JsonObject();
            textures.addProperty("particle", "hbm:block/" + textureName);
            blockModel.add("textures", textures);
            saveBlockModel(block, blockModel);

            // Item model (OBJ)
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "builtin/entity");
            saveItemModel(name, itemModel);
        }
    }

    /**
     * Two-block splitter: each half shares the OBJ model but has a separate
     * blockstate variant. Keep the item model in the existing OBJ pipeline.
     */
    public void generateHorizontalObjSplitter(Block block, String objName, String textureName) {
        // Do not call generateObjBlocksHorizontalDirections here: it would
        // register a second blockstate at the same output path.
        String name = getRegistryName(block);
        JsonObject blockModel = new JsonObject();
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + textureName);
        blockModel.add("textures", textures);
        blockModel.addProperty("parent", "block/cube_all");
        saveBlockModel(block, blockModel);

        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "builtin/entity");
        saveItemModel(name, itemModel);

        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        String[] directions = {"north", "south", "west", "east"};
        int[] yRot = {0, 180, 270, 90};
        for (int i = 0; i < directions.length; i++) {
            for (boolean right : new boolean[]{false, true}) {
                JsonObject variant = new JsonObject();
                variant.addProperty("model", "hbm:block/" + getRegistryName(block));
                if (yRot[i] != 0) variant.addProperty("y", yRot[i]);
                variants.add("facing=" + directions[i] + ",right_half=" + right, variant);
            }
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);
    }

    public void generateStaticObjBlock(Block block, String objName, String particleTexture) {
        String name = getRegistryName(block);

        // Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        JsonObject variant = new JsonObject();
        variant.addProperty("model", "hbm:block/" + name);
        variants.add("", variant);
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Block model (заглушка)
        JsonObject blockModel = new JsonObject();
        blockModel.addProperty("parent", "block/cube_all");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + particleTexture);
        blockModel.add("textures", textures);
        saveBlockModel(block, blockModel);

        // Item model (OBJ)
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("loader", "hbm:hfr_obj");
        itemModel.addProperty("model", "models/block/" + objName + ".obj");
        saveItemModel(name, itemModel);
    }

    public void generateEnumObj(Block block, String objPrefix, Class<? extends Enum<?>> enumClass) {
        String name = getRegistryName(block);
        String[] types = EnumUtil.getEnumNames(enumClass);

        // Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        for (String type : types) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name + "_" + type);
            variants.add("type=" + type, variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Для каждого типа генерируем OBJ модель
        for (String type : types) {
            // Block model (заглушка с particle)
            JsonObject blockModel = new JsonObject();
            blockModel.addProperty("parent", "block/cube_all");
            JsonObject textures = new JsonObject();
            textures.addProperty("particle", "hbm:block/" + objPrefix + "_" + type);
            blockModel.add("textures", textures);
            saveBlockModel(block, blockModel, "_" + type);

            // Item model (OBJ)
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("loader", "hbm:hfr_obj");
            itemModel.addProperty("model", "models/block/" + objPrefix + "_" + type + ".obj");
            saveItemModel(name + "_" + type, itemModel);
        }

        // Главный item model с overrides
        JsonObject mainItemModel = new JsonObject();
        mainItemModel.addProperty("parent", "item/generated");
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", "hbm:block/" + objPrefix + "_" + types[0]);
        mainItemModel.add("textures", textures);

        JsonArray overrides = new JsonArray();
        for (int i = 0; i < types.length; i++) {
            JsonObject override = new JsonObject();
            JsonObject predicate = new JsonObject();
            predicate.addProperty("custom_model_data", i);
            override.add("predicate", predicate);
            override.addProperty("model", "hbm:item/" + name + "_" + types[i]);
            overrides.add(override);
        }
        mainItemModel.add("overrides", overrides);
        saveItemModel(name, mainItemModel);
    }

    // Перегрузка для сохранения произвольной item-модели
    public void saveItemModel(String itemName, JsonObject model) {
        Path path = packOutput.getOutputFolder()
                .resolve("assets/hbm/models/item/" + itemName + ".json");
        saveJson(path, model);
    }

    /** Предметная модель прямой трубы: сечение 6×6, торцы и боковины раздельно. */
    public void generatePneumaticTube(Block block, String texture) {
        String name = getRegistryName(block);
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + texture);
        textures.addProperty("side", "hbm:block/" + texture + "_straight");
        textures.addProperty("end", "hbm:block/" + texture + "_connector");
        model.add("textures", textures);
        JsonObject element = new JsonObject();
        JsonArray from = new JsonArray(), to = new JsonArray();
        for (int v : new int[]{5, 5, 0}) from.add(v);
        for (int v : new int[]{11, 11, 16}) to.add(v);
        element.add("from", from);
        element.add("to", to);
        JsonObject faces = new JsonObject();
        for (Direction side : Direction.values()) {
            JsonObject face = new JsonObject();
            boolean end = side.getAxis() == Direction.Axis.Z;
            face.addProperty("texture", end ? "#end" : "#side");
            JsonArray uv = new JsonArray();
            for (int v : end ? new int[]{5, 5, 11, 11} : new int[]{0, 5, 16, 11}) uv.add(v);
            face.add("uv", uv);
            if (side.getAxis() == Direction.Axis.Y) face.addProperty("rotation", side == Direction.UP ? 180 : 90);
            faces.add(side.getName(), face);
        }
        element.add("faces", faces);
        JsonArray elements = new JsonArray();
        elements.add(element);
        model.add("elements", elements);
        saveBlockModel(block, model);
        saveItemModel(name, "hbm:block/" + name);
        saveSimpleBlockstate(block);
    }

    public void generateCubeAll(Object[][] blocks) {
        for (Object[] pair : blocks) {
            Block block = (Block) pair[0];
            String textureName = (String) pair[1];

            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:block/cube_all");

            JsonObject textures = new JsonObject();
            textures.addProperty("all", "hbm:block/" + textureName);
            model.add("textures", textures);

            saveBlockModel(block, model);
            saveItemModel(getRegistryName(block), "hbm:block/" + getRegistryName(block));
            saveSimpleBlockstate(block);
        }
    }

    public void generateCubeFrontSideHorizontal(Block block, String frontTex, String sideTex, String topTex, String bottomTex) {
        String name = getRegistryName(block);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube");

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + frontTex);
        textures.addProperty("down", "hbm:block/" + bottomTex);
        textures.addProperty("up", "hbm:block/" + topTex);
        textures.addProperty("north", "hbm:block/" + frontTex);
        textures.addProperty("south", "hbm:block/" + sideTex);
        textures.addProperty("east", "hbm:block/" + sideTex);
        textures.addProperty("west", "hbm:block/" + sideTex);
        model.add("textures", textures);

        saveBlockModel(block, model);
        saveItemModel(name, "hbm:block/" + name);

        // Blockstate только с 4 горизонтальными
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        String[] directions = {"north", "south", "west", "east"};
        int[] yRot = {0, 180, 270, 90};

        for (int i = 0; i < directions.length; i++) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name);
            if (yRot[i] != 0) variant.addProperty("y", yRot[i]);
            variants.add("facing=" + directions[i], variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);
    }

    public void generateCubeFrontSide(Block block, String frontTex, String sideTex, String topTex, String bottomTex) {
        String name = getRegistryName(block);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube");

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + frontTex);
        textures.addProperty("down", "hbm:block/" + bottomTex);
        textures.addProperty("up", "hbm:block/" + topTex);
        textures.addProperty("north", "hbm:block/" + frontTex);
        textures.addProperty("south", "hbm:block/" + sideTex);  // задняя сторона
        textures.addProperty("east", "hbm:block/" + sideTex);
        textures.addProperty("west", "hbm:block/" + sideTex);
        model.add("textures", textures);

        saveBlockModel(block, model);
        saveItemModel(name, "hbm:block/" + name);
        saveBlockstateFacing(block);
    }

    private void saveBlockstateFacing(Block block) {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        // Все 6 направлений
        String[] directions = {"north", "south", "west", "east", "up", "down"};
        int[] yRot = {0, 180, 270, 90, 0, 0};
        int[] xRot = {0, 0, 0, 0, 270, 90};

        for (int i = 0; i < directions.length; i++) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + getRegistryName(block));
            if (yRot[i] != 0) variant.addProperty("y", yRot[i]);
            if (xRot[i] != 0) variant.addProperty("x", xRot[i]);
            variants.add("facing=" + directions[i], variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);
    }

    public void generateCubeAllTranslucent(Object[][] blocks) {
        for (Object[] pair : blocks) {
            Block block = (Block) pair[0];
            String textureName = (String) pair[1];

            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:block/cube_all");
            model.addProperty("render_type", "translucent"); // Добавляем для стекла

            JsonObject textures = new JsonObject();
            textures.addProperty("all", "hbm:block/" + textureName);
            model.add("textures", textures);

            saveBlockModel(block, model);
            saveItemModel(getRegistryName(block), "hbm:block/" + getRegistryName(block));
            saveSimpleBlockstate(block);
        }
    }

    public void generatePane(Block block, String paneTexture, String edgeTexture, String renderType) {
        String name = getRegistryName(block);

        JsonObject blockstate = new JsonObject();
        JsonArray multipart = new JsonArray();

        multipart.add(applyOnly("hbm:block/" + name + "_post", null));

        multipart.add(applyWhen("hbm:block/" + name + "_side",     "north", true,  null));
        multipart.add(applyWhen("hbm:block/" + name + "_side",     "east",  true,  90));
        multipart.add(applyWhen("hbm:block/" + name + "_side_alt", "south", true,  null));
        multipart.add(applyWhen("hbm:block/" + name + "_side_alt", "west",  true,  90));

        multipart.add(applyWhen("hbm:block/" + name + "_noside",     "north", false, null));
        multipart.add(applyWhen("hbm:block/" + name + "_noside_alt", "east",  false, null));
        multipart.add(applyWhen("hbm:block/" + name + "_noside_alt", "south", false, 90));
        multipart.add(applyWhen("hbm:block/" + name + "_noside",     "west",  false, 270));

        blockstate.add("multipart", multipart);
        saveBlockstate(block, blockstate);

        JsonObject textures = new JsonObject();
        textures.addProperty("pane", "hbm:block/" + paneTexture);
        textures.addProperty("edge", "hbm:block/" + edgeTexture);

        String[] parentTypes = {"post", "side", "side_alt", "noside", "noside_alt"};
        for (String type : parentTypes) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:block/template_glass_pane_" + type);
            if (renderType != null) {
                model.addProperty("render_type", renderType);
            }
            model.add("textures", textures);
            saveBlockModel(block, model, "_" + type);
        }

        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");
        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:block/" + paneTexture);
        itemModel.add("textures", itemTextures);
        saveItemModel(name, itemModel);
    }

// --- helpers ---

    private JsonObject applyOnly(String model, Integer yRot) {
        JsonObject part = new JsonObject();
        JsonObject apply = new JsonObject();
        apply.addProperty("model", model);
        if (yRot != null && yRot != 0) apply.addProperty("y", yRot);
        part.add("apply", apply);
        return part;
    }

    private JsonObject applyWhen(String model, String prop, boolean value, Integer yRot) {
        JsonObject part = new JsonObject();
        JsonObject when = new JsonObject();
        when.addProperty(prop, String.valueOf(value));
        part.add("when", when);

        JsonObject apply = new JsonObject();
        apply.addProperty("model", model);
        if (yRot != null && yRot != 0) apply.addProperty("y", yRot);
        part.add("apply", apply);
        return part;
    }

    private JsonObject variant(String model) {
        JsonObject v = new JsonObject();
        v.addProperty("model", model);
        return v;
    }

    public void generateSlag(Block block) {
        String name = getRegistryName(block);
        JsonObject variants = new JsonObject();
        for (int meta = 0; meta <= 1; meta++) {
            String suffix = meta == 0 ? "" : "_broken";
            String texture = "hbm:block/" + name + suffix;
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:block/cube_all");
            JsonObject textures = new JsonObject();
            textures.addProperty("all", texture);
            model.add("textures", textures);
            saveBlockModel(block, model, suffix);
            variants.add("meta=" + meta, variant(texture));
        }
        JsonObject blockstate = new JsonObject();
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);
        saveItemModel(name, "hbm:block/" + name);
    }

    public void generateCubeAllSwitch(Block block, String offTexture, String onTexture) {
        String name = getRegistryName(block);

        // Модель для выключенного состояния
        JsonObject offModel = new JsonObject();
        offModel.addProperty("parent", "minecraft:block/cube_all");
        JsonObject offTextures = new JsonObject();
        offTextures.addProperty("all", "hbm:block/" + offTexture);
        offModel.add("textures", offTextures);
        saveBlockModel(block, offModel, "_off");

        // Модель для включённого состояния
        JsonObject onModel = new JsonObject();
        onModel.addProperty("parent", "minecraft:block/cube_all");
        JsonObject onTextures = new JsonObject();
        onTextures.addProperty("all", "hbm:block/" + onTexture);
        onModel.add("textures", onTextures);
        saveBlockModel(block, onModel, "_on");

        // Blockstate с вариантами
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        JsonObject offVariant = new JsonObject();
        offVariant.addProperty("model", "hbm:block/" + name + "_off");
        variants.add("powered=false", offVariant);

        JsonObject onVariant = new JsonObject();
        onVariant.addProperty("model", "hbm:block/" + name + "_on");
        variants.add("powered=true", onVariant);

        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Item модель (используем off)
        saveItemModel(name, "hbm:block/" + name + "_off");
    }

    public void generateBlastFurnace(Block block, String sideTex, String topOffTex, String frontOffTex, String topOnTex, String frontOnTex) {
        generateHorizontalFurnace(block, "lit",
                cubeModel(sideTex, topOffTex, frontOffTex, sideTex, sideTex),
                cubeModel(sideTex, topOnTex, frontOnTex, sideTex, sideTex), false);
    }

    public void generateFurnace(Block block, String property) {
        String name = getRegistryName(block);
        String side = name + "_side";
        String top = name + "_top";
        String bottom = name + "_bottom";
        generateHorizontalFurnace(block, property,
                cubeModel(side, top, name + "_front_off", bottom, side),
                cubeModel(side, top, name + "_front_on", bottom, side), true);
    }

    private void generateHorizontalFurnace(Block block, String property, JsonObject offModel, JsonObject onModel,
                                            boolean lockUV) {
        String name = getRegistryName(block);
        String onSuffix = "_" + property;
        saveBlockModel(block, offModel, "");
        saveBlockModel(block, onModel, onSuffix);

        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int yRot = getYRotation(dir);
            for (boolean active : new boolean[]{false, true}) {
                String key = "facing=" + dir.getSerializedName() + "," + property + "=" + active;
                JsonObject variant = new JsonObject();
                variant.addProperty("model", "hbm:block/" + name + (active ? onSuffix : ""));
                if (yRot != 0) {
                    variant.addProperty("y", yRot);
                    if (lockUV) variant.addProperty("uvlock", true);
                }
                variants.add(key, variant);
            }
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);
        // Item модель
        saveItemModel(name, "hbm:block/" + name);
    }

    private int getYRotation(Direction dir) {
        return switch (dir) {
            case SOUTH -> 180;
            case WEST -> 270;
            case EAST -> 90;
            default -> 0;
        };
    }

    private JsonObject cubeModel(String side, String top, String front, String bottom, String back) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "block/cube");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + side);
        textures.addProperty("down", "hbm:block/" + bottom);
        textures.addProperty("up", "hbm:block/" + top);
        textures.addProperty("north", "hbm:block/" + front);
        textures.addProperty("south", "hbm:block/" + back);
        textures.addProperty("east", "hbm:block/" + side);
        textures.addProperty("west", "hbm:block/" + side);
        model.add("textures", textures);
        return model;
    }

    /**
     * Генерирует модель для блока со слоями (LAYERS property).
     * Создаёт:
     * - blockstate с вариантами layers=1..8, каждый ведёт на отдельную модель
     * - модели для каждого слоя (block/{name}_layer{1..8}.json)
     * - item модель (ссылается на модель слоя 1)
     * @param block блок (должен иметь LAYERS свойство)
     * @param textureName имя текстуры (без расширения), будет использована для всех слоёв
     */
    public void generateLayeredBlock(Block block, String textureName) {
        String name = getRegistryName(block);

        // 1. Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        for (int layer = 1; layer <= 8; layer++) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name + "_layer" + layer);
            variants.add("layers=" + layer, variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // 2. Модели для каждого слоя
        for (int layer = 1; layer <= 8; layer++) {
            float height = layer / 16.0f; // высота в блоках (от 1/16 до 1)
            int pixelHeight = layer * 2;   // высота в пикселях (1 слой = 2 пикселя? но у нас в BlockLayering SHAPES = i/16.0, а i от 1 до 8, т.е. 1/16 блока, 2/16... 8/16. Однако оригинальный fallout использовал от 2 до 16 пикселей, но у нас в BlockLayering SHAPES: i/16.0, где i = layers. Значит для layers=1 высота 1/16 блока = 1 пиксель. Это очень тонко. Лучше использовать такую же логику, как в fallout: height = layers * 2 / 16 = layers / 8. Но у нас SHAPES = i/16.0, поэтому нужно либо изменить SHAPES в BlockLayering на i*2/16, либо модели делать соответственно. Проще использовать SHAPES как есть (1/16..8/16). Тогда модель должна иметь высоту = layers/16 блока. Для 8 слоёв - полный блок.
            // Для простоты делаем модель с высотой = layers / 16 блока (т.е. layers пикселей).
            // В JSON элементы задаются в 1/16 единицах, поэтому высота = layers.
            // высота в 1/16 блока

            JsonObject model = new JsonObject();
            model.addProperty("parent", "block/block");

            JsonObject textures = new JsonObject();
            textures.addProperty("all", "hbm:block/" + textureName);
            textures.addProperty("particle", "hbm:block/" + textureName);
            model.add("textures", textures);

            JsonArray elements = new JsonArray();
            JsonObject element = new JsonObject();
            element.add("from", jsonArray(0, 0, 0));
            element.add("to", jsonArray(16, layer, 16));
            JsonObject faces = new JsonObject();
            for (String dir : new String[]{"down", "up", "north", "south", "west", "east"}) {
                JsonObject face = new JsonObject();
                face.addProperty("texture", "#all");
                if (dir.equals("up")) {
                    // верхняя грань на всю площадь
                    face.add("uv", jsonArray(0, 0, 16, 16));
                } else if (dir.equals("down")) {
                    // нижняя грань (невидима) – можно тоже на всю площадь
                    face.add("uv", jsonArray(0, 0, 16, 16));
                } else {
                    // боковые грани – только видимая часть по высоте
                    // UV: текстура растягивается по высоте от 0 до 16, но мы берём только нижнюю часть
                    // Для простоты используем UV от 0 до 16 по Y, но при рендеринге текстура сожмётся? Лучше использовать UV от 0 до topY*16/16? Не критично, можно оставить 0..16.
                    face.add("uv", jsonArray(0, 0, 16, 16));
                }
                faces.add(dir, face);
            }
            element.add("faces", faces);
            elements.add(element);
            model.add("elements", elements);

            saveBlockModel(block, model, "_layer" + layer);
        }

        // 3. Item модель – используем модель для первого слоя
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "hbm:block/" + name + "_layer1");
        saveItemModel(name, itemModel);
    }

    public void generateCubeTopBottom(Block block, String sideTexture, String topTexture, String bottomTexture) {
        String name = getRegistryName(block);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube_bottom_top");

        JsonObject textures = new JsonObject();
        textures.addProperty("side", "hbm:block/" + sideTexture);
        textures.addProperty("top", "hbm:block/" + topTexture);
        textures.addProperty("bottom", "hbm:block/" + bottomTexture);
        model.add("textures", textures);

        saveBlockModel(block, model);
        saveItemModel(name, "hbm:block/" + name);
        if (block instanceof RBMKColumn column && column.supportsRemovableLid()) {
            saveRbmkLidModels(block, topTexture);
        } else {
            saveSimpleBlockstate(block);
        }
    }

    private void saveRbmkLidModels(Block block, String topTexture) {
        String name = getRegistryName(block);
        String textureBase = topTexture.substring(0, topTexture.length() - "_top".length());
        JsonArray multipart = new JsonArray();
        JsonObject base = new JsonObject();
        base.add("apply", createVariant("hbm:block/" + name));
        multipart.add(base);

        for (String lid : new String[] {"opaque", "glass"}) {
            boolean glass = lid.equals("glass");
            String texture = textureBase + (glass ? "_glass" : "_cover");
            String suffix = "_lid_" + lid;
            JsonObject model = new JsonObject();
            if (glass) {
                model.addProperty("render_type", "minecraft:translucent");
            }
            JsonObject textures = new JsonObject();
            textures.addProperty("particle", "hbm:block/" + texture + "_side");
            textures.addProperty("side", "hbm:block/" + texture + "_side");
            textures.addProperty("top", "hbm:block/" + texture + "_top");
            model.add("textures", textures);

            JsonObject cover = new JsonObject();
            cover.add("from", jsonArray(0, 16, 0));
            cover.add("to", jsonArray(16, 20, 16));
            JsonObject faces = new JsonObject();
            for (String direction : new String[] {"north", "south", "east", "west", "up", "down"}) {
                JsonObject face = new JsonObject();
                boolean horizontal = direction.equals("up") || direction.equals("down");
                face.addProperty("texture", horizontal ? "#top" : "#side");
                face.add("uv", horizontal ? jsonArray(0, 0, 16, 16) : jsonArray(0, 0, 16, 4));
                faces.add(direction, face);
            }
            cover.add("faces", faces);
            JsonArray elements = new JsonArray();
            elements.add(cover);
            model.add("elements", elements);
            saveBlockModel(block, model, suffix);

            JsonObject condition = new JsonObject();
            condition.addProperty("lid", lid);
            JsonObject part = new JsonObject();
            part.add("when", condition);
            part.add("apply", createVariant("hbm:block/" + name + suffix));
            multipart.add(part);
        }

        JsonObject blockstate = new JsonObject();
        blockstate.add("multipart", multipart);
        saveBlockstate(block, blockstate);
    }

    public void generateOre(Block block, String oreTexture, String baseTexture) {
        String name = getRegistryName(block);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        model.addProperty("render_type", "cutout");

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + oreTexture);
        if (baseTexture.contains(":")) {
            textures.addProperty("base", baseTexture);
        } else if (baseTexture.equals("stone") || baseTexture.equals("deepslate") || baseTexture.equals("netherrack")) {
            textures.addProperty("base", "minecraft:block/" + baseTexture);
        } else {
            textures.addProperty("base", "hbm:block/" + baseTexture);
        }
        textures.addProperty("overlay", "hbm:block/" + oreTexture);
        model.add("textures", textures);

        JsonArray elements = new JsonArray();

        // Базовый слой (камень)
        JsonObject baseElement = new JsonObject();
        baseElement.add("from", jsonArray(0, 0, 0));
        baseElement.add("to", jsonArray(16, 16, 16));
        JsonObject baseFaces = new JsonObject();
        for (String dir : new String[]{"down", "up", "north", "south", "west", "east"}) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", "#base");
            face.addProperty("cullface", dir);
            baseFaces.add(dir, face);
        }
        baseElement.add("faces", baseFaces);
        elements.add(baseElement);

        // Оверлей руды
        JsonObject overlayElement = new JsonObject();
        overlayElement.add("from", jsonArray(0, 0, 0));
        overlayElement.add("to", jsonArray(16, 16, 16));
        JsonObject overlayFaces = new JsonObject();
        for (String dir : new String[]{"down", "up", "north", "south", "west", "east"}) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", "#overlay");
            overlayFaces.add(dir, face);
        }
        overlayElement.add("faces", overlayFaces);
        elements.add(overlayElement);

        model.add("elements", elements);

        saveBlockModel(block, model);
        saveItemModel(name, "hbm:block/" + name);
        saveSimpleBlockstate(block);
    }

    public void generateModelItem(Block block, String particleTexture) {
        String name = getRegistryName(block);

        // Блок модель (пустая, только particle)
        JsonObject blockModel = new JsonObject();
        blockModel.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:item/" + particleTexture);
        blockModel.add("textures", textures);
        blockModel.add("elements", new JsonArray());

        saveBlockModel(block, blockModel);

        // Blockstate с facing
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        String[] directions = {"north", "south", "west", "east"};
        int[] yRot = {0, 180, 270, 90};

        for (int i = 0; i < directions.length; i++) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name);
            if (yRot[i] != 0) variant.addProperty("y", yRot[i]);
            variants.add("facing=" + directions[i], variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Item модель (generated)
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");

        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:item/" + particleTexture);
        itemModel.add("textures", itemTextures);

        saveItemModel(name, itemModel);
    }

    public void generateEntityBlockAnimatedEnum(Block block, String particleTexture, Class<? extends Enum<?>> enumClass) {
        String name = getRegistryName(block);
        String[] types = EnumUtil.getEnumNames(enumClass);

        // Пустая block-модель (для BER)
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + particleTexture);
        model.add("textures", textures);
        model.add("elements", new JsonArray());
        saveBlockModel(block, model);

        // Blockstate со всеми типами
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        for (String type : types) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name);
            variants.add("type=" + type, variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Item-модель — generated, чтобы в инвентаре хоть что-то было
        // (BE-рендер подхватится через getCustomRenderer)
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");
        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:block/" + particleTexture);
        itemModel.add("textures", itemTextures);
        saveItemModel(name, itemModel);
    }

    public void generateEntityBlockAnimated(Block block, String particleTexture) {
        String name = getRegistryName(block);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + particleTexture);
        model.add("textures", textures);
        model.add("elements", new JsonArray());

        saveBlockModel(block, model);

        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        JsonObject variant = new JsonObject();
        variant.addProperty("model", "hbm:block/" + name);
        variants.add("", variant);
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        if (block.asItem() instanceof com.hbm.items.machine.ItemPipeAnchor
                || block.asItem() instanceof com.hbm.items.block.EnergyNetworkItem
                || block.asItem() instanceof com.hbm.items.block.ItemConnectorRedWire) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "builtin/entity");
            saveItemModel(name, itemModel);
        }

        if (name.startsWith("crane_")) {
            // Animated BlockEntity renderers only draw placed blocks. Give their BlockItems
            // a visible inventory/hand model instead of relying on an absent BEWLR.
            JsonObject itemModel = new JsonObject();
            if (block.asItem() instanceof com.hbm.items.machine.ItemCraneUnboxer
                    || block.asItem() instanceof com.hbm.items.machine.ItemCraneBoxer
                    || block.asItem() instanceof com.hbm.items.machine.ItemCraneRouter
                    || block.asItem() instanceof com.hbm.items.machine.ItemCraneGrabber
                    || block.asItem() instanceof com.hbm.items.machine.ItemCraneInserter
                    || block.asItem() instanceof com.hbm.items.machine.ItemCraneExtractor) {
                itemModel.addProperty("parent", "builtin/entity");
            } else {
                itemModel.addProperty("parent", "minecraft:item/generated");
                JsonObject itemTextures = new JsonObject();
                itemTextures.addProperty("layer0", "hbm:block/" + particleTexture);
                itemModel.add("textures", itemTextures);
            }
            saveItemModel(name, itemModel);
        }
    }

    public void generateModelItemStatic(Block block, String particleTexture) {
        String name = getRegistryName(block);

        // Блок модель (пустая, только particle)
        JsonObject blockModel = new JsonObject();
        blockModel.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:item/" + particleTexture);
        blockModel.add("textures", textures);
        blockModel.add("elements", new JsonArray());

        saveBlockModel(block, blockModel);

        // Blockstate (простой, без facing)
        saveSimpleBlockstate(block);

        // Item модель (generated)
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");

        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:item/" + particleTexture);
        itemModel.add("textures", itemTextures);

        saveItemModel(name, itemModel);
    }

    public void generateChain(Block block, String textureName) {
        String name = getRegistryName(block);

        // Blockstate: 5 вариантов по orientation
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        String[] orientations = {"vertical", "wall_north", "wall_south", "wall_east", "wall_west"};
        for (String o : orientations) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name);
            variants.add("orientation=" + o, variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Block-модель: пустая, только particle (рендер через BER)
        JsonObject blockModel = new JsonObject();
        blockModel.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + textureName);
        blockModel.add("textures", textures);
        blockModel.add("elements", new JsonArray());

        saveBlockModel(block, blockModel);
    }

    public void generateTrapdoor(Block block, String textureName) {
        String name = getRegistryName(block);

        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        String[] facings = {"north", "south", "west", "east"};
        int[] yRot = {0, 180, 270, 90};

        for (int i = 0; i < facings.length; i++) {
            String f = facings[i];
            int y = yRot[i];

            // closed bottom
            variants.add("facing=" + f + ",half=bottom,open=false",
                    trapdoorVariant("hbm:block/" + name + "_bottom", y));
            // closed top
            variants.add("facing=" + f + ",half=top,open=false",
                    trapdoorVariant("hbm:block/" + name + "_top", y));
            // open bottom
            variants.add("facing=" + f + ",half=bottom,open=true",
                    trapdoorVariant("hbm:block/" + name + "_open", y));
            // open top
            variants.add("facing=" + f + ",half=top,open=true",
                    trapdoorVariant("hbm:block/" + name + "_top_open", y));
        }

        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Модели
        saveTrapdoorModel(block, name, textureName, "bottom",   "minecraft:block/template_orientable_trapdoor_bottom", 0);
        saveTrapdoorModel(block, name, textureName, "top",      "minecraft:block/template_orientable_trapdoor_top", 0);
        saveTrapdoorModel(block, name, textureName, "open",     "minecraft:block/template_orientable_trapdoor_open", 0);
        saveTrapdoorModel(block, name, textureName, "top_open", "minecraft:block/template_orientable_trapdoor_open", 180);
        // Item-модель
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "hbm:block/" + name + "_bottom");
        saveItemModel(name, itemModel);
    }

    private JsonObject trapdoorVariant(String model, int yRot) {
        JsonObject v = new JsonObject();
        v.addProperty("model", model);
        if (yRot != 0) v.addProperty("y", yRot);
        return v;
    }

    private void saveTrapdoorModel(Block block, String name, String textureName, String suffix, String parent, int xRot) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);

        JsonObject textures = new JsonObject();
        textures.addProperty("texture", "hbm:block/" + textureName);
        model.add("textures", textures);

        if (xRot != 0) {
            model.addProperty("x", xRot);
        }

        saveBlockModel(block, model, "_" + suffix);
    }

    public void generateAir(Block block) {
        // Модель блока
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        model.add("elements", new JsonArray());
        saveBlockModel(block, model);

        // Blockstate с одним вариантом
        saveSimpleBlockstate(block);
    }

    public void generateMultiblock(Block block, String objPath, String texturePath) {
        generateMultiblock(block, objPath, texturePath, false);
    }

    public void generateMultiblock(Block block, String objPath, String texturePath, boolean noItem) {
        String name = getRegistryName(block);

        // Блок модель (заглушка для particle)
        JsonObject blockModel = new JsonObject();
        blockModel.addProperty("parent", "block/cube_all");
        JsonObject textures = new JsonObject();
        textures.addProperty("all", "hbm:block/" + texturePath);
        blockModel.add("textures", textures);
        saveBlockModel(block, blockModel);

        // Blockstate с dummy_state и facing
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        String[] directions = {"down", "up", "north", "south", "west", "east"};
        int[] yRot = {0, 0, 90, 270, 180, 0};

        for (int state = 0; state <= 2; state++) {
            for (int i = 0; i < directions.length; i++) {
                String dir = directions[i];
                JsonObject variant = new JsonObject();
                variant.addProperty("model", "hbm:block/" + name);
                if (yRot[i] != 0) variant.addProperty("y", yRot[i]);
                variants.add("dummy_state=" + state + ",facing=" + dir, variant);
            }
        }

        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Item model and world block model are different render paths.
        // BlockItems with a BEWLR require the builtin/entity marker;
        // the hfr_obj loader alone does not invoke initializeClient's renderer.
        // Keep hfr_obj for all other multiblocks (no global change).
        if (!noItem) {
            JsonObject itemModel = new JsonObject();
            if (block.asItem() instanceof com.hbm.items.machine.ParticleAcceleratorItem
                    || block.asItem() instanceof com.hbm.items.machine.MachineCyclotronItem
                    || block.asItem() instanceof com.hbm.items.machine.MachineIndustrialTurbineItem
                    || block.asItem() instanceof com.hbm.items.machine.MachineTurbofanItem
                    || block.asItem() instanceof com.hbm.items.machine.MachineLargeTurbineItem
                    || block.asItem() instanceof com.hbm.items.machine.MachineTurbineGasItem
                    || block.asItem() instanceof com.hbm.items.machine.MachineAssemblyMachineItem
                    || block.asItem() instanceof com.hbm.items.machine.MachineAssemblyFactoryItem || block.asItem() instanceof com.hbm.items.machine.MachineChemicalFactoryItem
                    || block.asItem() instanceof com.hbm.items.block.EnergyNetworkItem
                    || block.asItem() instanceof OilMachineBlockItem
                    || block.asItem() instanceof com.hbm.items.machine.StandardTurretItem
                    || block.asItem() instanceof ItemMachineFractionTower) {
                itemModel.addProperty("parent", "builtin/entity");
            } else {
                itemModel.addProperty("loader", "hbm:hfr_obj");
                itemModel.addProperty("model", "models/block/" + objPath + ".obj");
            }
            saveItemModel(name, itemModel);
        }
    }

    private JsonArray jsonArray(int... values) {
        JsonArray array = new JsonArray();
        for (int v : values) array.add(v);
        return array;
    }

    private JsonArray jsonArray(double... values) {
        JsonArray array = new JsonArray();
        for (double v : values) array.add(v);
        return array;
    }

    public void generateCross(Block block, String textureName) {
        String name = getRegistryName(block);

        // Модель блока
        JsonObject blockModel = new JsonObject();
        // Reeds follow biome grass colors; the other cross blocks keep
        // their original un-tinted models and appearance.
        blockModel.addProperty("parent", block instanceof BlockReeds
                ? "minecraft:block/tinted_cross"
                : "minecraft:block/cross");
        blockModel.addProperty("render_type", "cutout");

        JsonObject textures = new JsonObject();
        textures.addProperty("cross", "hbm:block/" + textureName);
        blockModel.add("textures", textures);

        saveBlockModel(block, blockModel);

        // Модель предмета (для инвентаря) - используем generated
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");

        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:block/" + textureName);
        itemModel.add("textures", itemTextures);

        saveItemModel(name, itemModel);

        saveSimpleBlockstate(block);
    }

    public void generateCT(Block block, String textureName) {
        generateCT(block, textureName, false);
    }

    public void generateCT(Block block, String textureName, boolean translucent) {
        String name = getRegistryName(block);

        // Блок модель с кастомным лоадером
        JsonObject blockModel = new JsonObject();
        blockModel.addProperty("loader", "hbm:ct_geometry");
        if (translucent) {
            blockModel.addProperty("render_type", "translucent");
        }

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + textureName);
        textures.addProperty("texture", "hbm:block/" + textureName);
        blockModel.add("textures", textures);

        saveBlockModel(block, blockModel);

        // Item модель
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "hbm:block/" + name);

        JsonObject display = new JsonObject();

        JsonObject ground = new JsonObject();
        ground.add("rotation", jsonArray(0, 0, 0));
        ground.add("translation", jsonArray(0, 3, 0));
        ground.add("scale", jsonArray(0.25, 0.25, 0.25));
        display.add("ground", ground);

        JsonObject thirdpersonR = new JsonObject();
        thirdpersonR.add("rotation", jsonArray(-15, 0, 45));
        thirdpersonR.add("translation", jsonArray(0, 2, 0));
        thirdpersonR.add("scale", jsonArray(0.4, 0.4, 0.4));
        display.add("thirdperson_righthand", thirdpersonR);

        JsonObject thirdpersonL = new JsonObject();
        thirdpersonL.add("rotation", jsonArray(-15, 0, 45));
        thirdpersonL.add("translation", jsonArray(0, 2, 0));
        thirdpersonL.add("scale", jsonArray(0.4, 0.4, 0.4));
        display.add("thirdperson_lefthand", thirdpersonL);

        JsonObject firstpersonR = new JsonObject();
        firstpersonR.add("rotation", jsonArray(0, 45, 0));
        firstpersonR.add("translation", jsonArray(0, 0, 0));
        firstpersonR.add("scale", jsonArray(0.4, 0.4, 0.4));
        display.add("firstperson_righthand", firstpersonR);

        JsonObject firstpersonL = new JsonObject();
        firstpersonL.add("rotation", jsonArray(0, 45, 0));
        firstpersonL.add("translation", jsonArray(0, 0, 0));
        firstpersonL.add("scale", jsonArray(0.4, 0.4, 0.4));
        display.add("firstperson_lefthand", firstpersonL);

        JsonObject gui = new JsonObject();
        gui.add("rotation", jsonArray(30, 225, 0));
        gui.add("translation", jsonArray(0, 0, 0));
        gui.add("scale", jsonArray(0.65, 0.65, 0.65));
        display.add("gui", gui);

        itemModel.add("display", display);

        saveItemModel(name, itemModel);

        saveSimpleBlockstate(block);
    }

    /**
     * Поленница использует общий CT-лоадер. Выбор пары атласов определяется
     * состоянием части; геометрия поверхности и индексы фрагментов общие для CT.
     */
    public void generatePWRCT(Block block) {
        String name = getRegistryName(block);
        JsonObject variants = new JsonObject();
        for (boolean port : new boolean[]{false, true}) {
            String suffix = port ? "_port" : "";
            String texture = port ? "pwr_casing_port_ct" : "pwr_block_ct";
            JsonObject model = new JsonObject();
            model.addProperty("loader", "hbm:ct_geometry");
            JsonObject textures = new JsonObject();
            textures.addProperty("texture", "hbm:block/" + texture);
            textures.addProperty("particle", "hbm:block/pwr_casing_blank");
            textures.addProperty("fallback", "hbm:block/pwr_casing_blank");
            model.add("textures", textures);
            saveBlockModel(block, model, suffix);
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name + suffix);
            variants.add("port=" + port, variant);
        }
        JsonObject blockstate = new JsonObject();
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);
    }

    public void generatePileCT(Block block) {
        String name = getRegistryName(block);
        savePileCTModel(block, "", "pile_block", "pile_block_top");
        savePileCTModel(block, "_core", "pile_block_core", "pile_block_top");
        savePileCTModel(block, "_in", "pile_block_input", "pile_block_top");
        savePileCTModel(block, "_out", "pile_block_output", "pile_block_top");
        savePileCTModel(block, "_control", "pile_block", "pile_block_control_top");

        JsonObject variants = new JsonObject();
        for (PilePart part : PilePart.values()) {
            String suffix = switch (part) {
                case CORE -> "_core";
                case FUEL_IN, AIR_IN -> "_in";
                case FUEL_OUT, AIR_OUT -> "_out";
                case CONTROL -> "_control";
                case DUMMY, CHANNEL, EDGE, CONTROL_END -> "";
            };
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name + suffix);
            variants.add("part=" + part.getSerializedName(), variant);
        }
        JsonObject blockstate = new JsonObject();
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);
        // Сформированный блок не имеет BlockItem.
    }

    private void savePileCTModel(Block block, String suffix, String side, String top) {
        JsonObject model = new JsonObject();
        model.addProperty("loader", "hbm:ct_geometry");
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", "hbm:block/" + side);
        textures.addProperty("top", "hbm:block/" + top);
        textures.addProperty("bottom", "hbm:block/" + top);
        textures.addProperty("particle", "hbm:block/" + side);
        textures.addProperty("fallback", "hbm:block/block_graphite");
        model.add("textures", textures);
        saveBlockModel(block, model, suffix);
    }

    /** Куб с фиксированными текстурами вдоль X, Y и Z, без свойства поворота. */
    public void generateCubeAxisTextures(Block block, String x, String y, String z) {
        String name = getRegistryName(block);
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + z);
        textures.addProperty("west", "hbm:block/" + x);
        textures.addProperty("east", "hbm:block/" + x);
        textures.addProperty("up", "hbm:block/" + y);
        textures.addProperty("down", "hbm:block/" + y);
        textures.addProperty("north", "hbm:block/" + z);
        textures.addProperty("south", "hbm:block/" + z);
        model.add("textures", textures);
        saveBlockModel(block, model);
        saveSimpleBlockstate(block);
        saveItemModel(name, "hbm:block/" + name);
    }

    public void generateRail(Block block, String textureName) {
        String name = getRegistryName(block);

        // blockstate с multipart по shape
        JsonObject blockstate = new JsonObject();
        JsonArray multipart = new JsonArray();

        multipart.add(railPart("north_south", "hbm:block/" + name, null));
        multipart.add(railPart("east_west",  "hbm:block/" + name, 90));

        multipart.add(railPart("ascending_east",  "hbm:block/" + name + "_raised_ne", 90));
        multipart.add(railPart("ascending_west",  "hbm:block/" + name + "_raised_sw", 90));
        multipart.add(railPart("ascending_north", "hbm:block/" + name + "_raised_ne", null));
        multipart.add(railPart("ascending_south", "hbm:block/" + name + "_raised_sw", null));

        multipart.add(railPart("south_east", "hbm:block/" + name + "_corner", null));
        multipart.add(railPart("south_west", "hbm:block/" + name + "_corner", 90));
        multipart.add(railPart("north_west", "hbm:block/" + name + "_corner", 180));
        multipart.add(railPart("north_east", "hbm:block/" + name + "_corner", 270));

        blockstate.add("multipart", multipart);
        saveBlockstate(block, blockstate);

        // Общие текстуры
        JsonObject textures = new JsonObject();
        textures.addProperty("rail", "hbm:block/" + textureName);
        textures.addProperty("particle", "hbm:block/" + textureName);

        // flat
        saveRailModel(block, "minecraft:block/rail_flat", textures, "");

        // raised_ne
        saveRailModel(block, "minecraft:block/template_rail_raised_ne", textures, "_raised_ne");

        // raised_sw
        saveRailModel(block, "minecraft:block/template_rail_raised_sw", textures, "_raised_sw");

        // corner
        saveRailModel(block, "minecraft:block/rail_corner", textures, "_corner");

        // Item-модель — плоский спрайт из блочной текстуры (как у лестниц и панелей):
        // блочная rail-модель в GUI почти не видна, поэтому используем item/generated.
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");
        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:block/" + textureName);
        itemModel.add("textures", itemTextures);
        saveItemModel(name, itemModel);
    }

    private void saveRailModel(Block block, String parent, JsonObject textures, String suffix) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        model.addProperty("render_type", "minecraft:cutout");
        model.add("textures", textures);
        saveBlockModel(block, model, suffix);
    }

    private JsonObject railPart(String shape, String model, Integer yRot) {
        JsonObject part = new JsonObject();
        JsonObject when = new JsonObject();
        when.addProperty("shape", shape);
        part.add("when", when);

        JsonObject apply = new JsonObject();
        apply.addProperty("model", model);
        if (yRot != null && yRot != 0) apply.addProperty("y", yRot);
        part.add("apply", apply);
        return part;
    }

    public void generateLadder(Block block, String textureName) {
        String name = getRegistryName(block);

        // 1. Block model
        JsonObject model = new JsonObject();
        model.addProperty("ambientocclusion", false);
        model.addProperty("render_type", "cutout");

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "hbm:block/" + textureName);
        textures.addProperty("texture", "hbm:block/" + textureName);
        model.add("textures", textures);

        JsonArray elements = new JsonArray();
        JsonObject element = new JsonObject();
        element.add("from", jsonArray(0, 0, 15.2));
        element.add("to", jsonArray(16, 16, 15.2));
        element.addProperty("shade", false);

        JsonObject faces = new JsonObject();

        JsonObject northFace = new JsonObject();
        northFace.add("uv", jsonArray(0, 0, 16, 16));
        northFace.addProperty("texture", "#texture");
        faces.add("north", northFace);

        JsonObject southFace = new JsonObject();
        southFace.add("uv", jsonArray(16, 0, 0, 16));
        southFace.addProperty("texture", "#texture");
        faces.add("south", southFace);

        element.add("faces", faces);
        elements.add(element);
        model.add("elements", elements);

        saveBlockModel(block, model);

        // 2. Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        String[] directions = {"north", "south", "west", "east"};
        int[] yRot = {0, 180, 270, 90};

        for (int i = 0; i < directions.length; i++) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name);
            if (yRot[i] != 0) variant.addProperty("y", yRot[i]);
            variants.add("facing=" + directions[i], variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // 3. Item model
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");
        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:block/" + textureName);
        itemModel.add("textures", itemTextures);
        saveItemModel(name, itemModel);
    }

    public void generateDoor(Block block, String textureName) {
        String name = getRegistryName(block);

        // 1. Правильные родительские модели
        String[][] modelParents = {
                {"lower_left",       "minecraft:block/door_bottom_left"},
                {"lower_left_open",  "minecraft:block/door_bottom_left_open"},
                {"lower_right",      "minecraft:block/door_bottom_right"},
                {"lower_right_open", "minecraft:block/door_bottom_right_open"},
                {"upper_left",       "minecraft:block/door_top_left"},
                {"upper_left_open",  "minecraft:block/door_top_left_open"},
                {"upper_right",      "minecraft:block/door_top_right"},
                {"upper_right_open", "minecraft:block/door_top_right_open"}
        };

        for (String[] data : modelParents) {
            String variant = data[0];
            String parent = data[1];

            JsonObject model = new JsonObject();
            model.addProperty("parent", parent);

            JsonObject textures = new JsonObject();
            textures.addProperty("bottom", "hbm:block/doors/" + textureName + "_bottom");
            textures.addProperty("top", "hbm:block/doors/" + textureName + "_top");
            model.add("textures", textures);

            Path path = packOutput.getOutputFolder()
                    .resolve("assets/hbm/models/block/" + name + "_" + variant + ".json");
            saveJson(path, model);
        }

        // 2. Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variantsObj = new JsonObject();

        // Значения из ванильного acacia_door.json
        String[] directions = {"east", "north", "south", "west"};
        int[] yClosed = {0, 270, 90, 180};               // для hinge=left и hinge=right, open=false
        int[] yOpenLeft = {90, 0, 180, 270};             // для hinge=left, open=true
        int[] yOpenRight = {270, 180, 0, 90};            // для hinge=right, open=true

        for (int i = 0; i < directions.length; i++) {
            String facing = directions[i];
            for (String half : new String[]{"lower", "upper"}) {
                for (String hinge : new String[]{"left", "right"}) {
                    for (String open : new String[]{"false", "true"}) {
                        String key = "facing=" + facing + ",half=" + half + ",hinge=" + hinge + ",open=" + open;
                        String modelName = name + "_" + half + "_" + hinge + (open.equals("true") ? "_open" : "");

                        JsonObject variant = new JsonObject();
                        variant.addProperty("model", "hbm:block/" + modelName);

                        int y;
                        if (open.equals("false")) {
                            y = yClosed[i];
                        } else {
                            y = hinge.equals("left") ? yOpenLeft[i] : yOpenRight[i];
                        }

                        if (y != 0) {
                            variant.addProperty("y", y);
                        }
                        variantsObj.add(key, variant);
                    }
                }
            }
        }
        blockstate.add("variants", variantsObj);
        saveBlockstate(block, blockstate);

        // 3. Item-модель
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");

        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:item/doors/" + textureName);
        itemModel.add("textures", itemTextures);

        Path itemPath = packOutput.getOutputFolder()
                .resolve("assets/hbm/models/item/" + name + ".json");
        saveJson(itemPath, itemModel);
    }

    public void generateEnumBlockWithItems(Block block, String texturePrefix, Class<? extends Enum<?>> enumClass) {
        String name = getRegistryName(block);
        String[] types = EnumUtil.getEnumNames(enumClass);

        // Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        for (String type : types) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name + "_" + type);
            variants.add("type=" + type, variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Block models и item models для каждого типа
        for (String type : types) {
            // Block model (cube_all)
            JsonObject blockModel = new JsonObject();
            blockModel.addProperty("parent", "minecraft:block/cube_all");
            JsonObject textures = new JsonObject();
            textures.addProperty("all", "hbm:block/" + texturePrefix + "_" + type);
            blockModel.add("textures", textures);
            saveBlockModel(block, blockModel, "_" + type);

            // Item model (ссылается на блок модель)
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "hbm:block/" + name + "_" + type);
            saveItemModel(name + "_" + type, itemModel);
        }

        // Главный item model с overrides
        JsonObject mainItemModel = new JsonObject();
        mainItemModel.addProperty("parent", "item/generated");

        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", "hbm:block/" + name + "_" + types[0]);
        mainItemModel.add("textures", textures);

        JsonArray overrides = new JsonArray();
        for (int i = 0; i < types.length; i++) {
            JsonObject override = new JsonObject();
            JsonObject predicate = new JsonObject();
            predicate.addProperty("custom_model_data", i);
            override.add("predicate", predicate);
            override.addProperty("model", "hbm:item/" + name + "_" + types[i]);
            overrides.add(override);
        }
        mainItemModel.add("overrides", overrides);

        saveItemModel(name, mainItemModel);
    }

    /**
     * Генерирует модель для одного цветка (крестовая модель)
     */
    public void generatePlant(Block block, String textureName) {
        String name = getRegistryName(block);

        // Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        JsonObject variant = new JsonObject();
        variant.addProperty("model", "hbm:block/" + name);
        variants.add("", variant);
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Блок модель
        JsonObject model = new JsonObject();
        model.addProperty("parent", "block/block");
        model.addProperty("render_type", "cutout");

        JsonObject textures = new JsonObject();
        textures.addProperty("cross", "hbm:block/" + textureName);
        textures.addProperty("particle", "hbm:block/" + textureName);
        model.add("textures", textures);

        JsonArray elements = new JsonArray();

        // Плоскость 1 (толщина по Z)
        JsonObject elem1 = new JsonObject();
        elem1.add("from", jsonArray(0, 0, 7.5));
        elem1.add("to", jsonArray(16, 16, 8.5));
        JsonObject faces1 = new JsonObject();
        for (String dir : new String[]{"north", "south"}) {
            JsonObject face = new JsonObject();
            face.add("uv", jsonArray(0, 0, 16, 16));
            face.addProperty("texture", "#cross");
            face.addProperty("tintindex", 0);
            faces1.add(dir, face);
        }
        elem1.add("faces", faces1);
        elements.add(elem1);

        // Плоскость 2 (толщина по X)
        JsonObject elem2 = new JsonObject();
        elem2.add("from", jsonArray(7.5, 0, 0));
        elem2.add("to", jsonArray(8.5, 16, 16));
        JsonObject faces2 = new JsonObject();
        for (String dir : new String[]{"east", "west"}) {
            JsonObject face = new JsonObject();
            face.add("uv", jsonArray(0, 0, 16, 16));
            face.addProperty("texture", "#cross");
            face.addProperty("tintindex", 0);
            faces2.add(dir, face);
        }
        elem2.add("faces", faces2);
        elements.add(elem2);

        model.add("elements", elements);
        saveBlockModel(block, model, "");

        // Item модель
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");
        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:block/" + textureName);
        itemModel.add("textures", itemTextures);
        saveItemModel(name, itemModel);
    }

    /**
     * Генерирует модель для одного высокого растения (верхняя и нижняя часть)
     */
    public void generateTallPlant(Block block, String textureName) {
        String name = getRegistryName(block);

        // Blockstate с half
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        JsonObject lowerVariant = new JsonObject();
        lowerVariant.addProperty("model", "hbm:block/" + name + "_lower");
        variants.add("half=lower", lowerVariant);

        JsonObject upperVariant = new JsonObject();
        upperVariant.addProperty("model", "hbm:block/" + name + "_upper");
        variants.add("half=upper", upperVariant);

        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Нижняя часть
        JsonObject lowerModel = new JsonObject();
        lowerModel.addProperty("parent", "block/block");
        lowerModel.addProperty("render_type", "cutout");

        JsonObject lowerTextures = new JsonObject();
        lowerTextures.addProperty("cross", "hbm:block/" + textureName + "_lower");
        lowerTextures.addProperty("particle", "hbm:block/" + textureName + "_lower");
        lowerModel.add("textures", lowerTextures);

        JsonArray lowerElements = new JsonArray();

        JsonObject lowerElem1 = new JsonObject();
        lowerElem1.add("from", jsonArray(0, 0, 7.5));
        lowerElem1.add("to", jsonArray(16, 16, 8.5));
        JsonObject lowerFaces1 = new JsonObject();
        for (String dir : new String[]{"north", "south"}) {
            JsonObject face = new JsonObject();
            face.add("uv", jsonArray(0, 0, 16, 16));
            face.addProperty("texture", "#cross");
            face.addProperty("tintindex", 0);
            lowerFaces1.add(dir, face);
        }
        lowerElem1.add("faces", lowerFaces1);
        lowerElements.add(lowerElem1);

        JsonObject lowerElem2 = new JsonObject();
        lowerElem2.add("from", jsonArray(7.5, 0, 0));
        lowerElem2.add("to", jsonArray(8.5, 16, 16));
        JsonObject lowerFaces2 = new JsonObject();
        for (String dir : new String[]{"east", "west"}) {
            JsonObject face = new JsonObject();
            face.add("uv", jsonArray(0, 0, 16, 16));
            face.addProperty("texture", "#cross");
            face.addProperty("tintindex", 0);
            lowerFaces2.add(dir, face);
        }
        lowerElem2.add("faces", lowerFaces2);
        lowerElements.add(lowerElem2);

        lowerModel.add("elements", lowerElements);
        saveBlockModel(block, lowerModel, "_lower");

        // Верхняя часть
        JsonObject upperModel = new JsonObject();
        upperModel.addProperty("parent", "block/block");
        upperModel.addProperty("render_type", "cutout");

        JsonObject upperTextures = new JsonObject();
        upperTextures.addProperty("cross", "hbm:block/" + textureName + "_upper");
        upperTextures.addProperty("particle", "hbm:block/" + textureName + "_upper");
        upperModel.add("textures", upperTextures);

        JsonArray upperElements = new JsonArray();

        JsonObject upperElem1 = new JsonObject();
        upperElem1.add("from", jsonArray(0, 0, 7.5));
        upperElem1.add("to", jsonArray(16, 16, 8.5));
        JsonObject upperFaces1 = new JsonObject();
        for (String dir : new String[]{"north", "south"}) {
            JsonObject face = new JsonObject();
            face.add("uv", jsonArray(0, 0, 16, 16));
            face.addProperty("texture", "#cross");
            face.addProperty("tintindex", 0);
            upperFaces1.add(dir, face);
        }
        upperElem1.add("faces", upperFaces1);
        upperElements.add(upperElem1);

        JsonObject upperElem2 = new JsonObject();
        upperElem2.add("from", jsonArray(7.5, 0, 0));
        upperElem2.add("to", jsonArray(8.5, 16, 16));
        JsonObject upperFaces2 = new JsonObject();
        for (String dir : new String[]{"east", "west"}) {
            JsonObject face = new JsonObject();
            face.add("uv", jsonArray(0, 0, 16, 16));
            face.addProperty("texture", "#cross");
            face.addProperty("tintindex", 0);
            upperFaces2.add(dir, face);
        }
        upperElem2.add("faces", upperFaces2);
        upperElements.add(upperElem2);

        upperModel.add("elements", upperElements);
        saveBlockModel(block, upperModel, "_upper");

        // Item модель (используем нижнюю часть)
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");
        JsonObject itemTextures = new JsonObject();
        itemTextures.addProperty("layer0", "hbm:block/" + textureName + "_lower");
        itemModel.add("textures", itemTextures);
        saveItemModel(name, itemModel);
    }

    public void generateEnumColumnWithItems(Block block, String texturePrefix, String[] types) {
        String name = getRegistryName(block);

        // Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        for (String type : types) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name + "_" + type);
            variants.add("type=" + type, variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // Block models (pillar) и item models для каждого типа
        for (String type : types) {
            // Block model (cube_column)
            JsonObject blockModel = new JsonObject();
            blockModel.addProperty("parent", "minecraft:block/cube_column");
            JsonObject textures = new JsonObject();
            textures.addProperty("side", "hbm:block/" + texturePrefix + "_" + type);
            textures.addProperty("end", "hbm:block/" + texturePrefix + "_" + type + "_top");
            blockModel.add("textures", textures);
            saveBlockModel(block, blockModel, "_" + type);

            // Горизонтальная модель (для pillar)
            JsonObject blockModelHorizontal = new JsonObject();
            blockModelHorizontal.addProperty("parent", "minecraft:block/cube_column_horizontal");
            blockModelHorizontal.add("textures", textures);
            saveBlockModel(block, blockModelHorizontal, "_" + type + "_horizontal");

            // Item model (ссылается на блок модель)
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "hbm:block/" + name + "_" + type);
            saveItemModel(name + "_" + type, itemModel);
        }

        // Главный item model с overrides
        JsonObject mainItemModel = new JsonObject();
        mainItemModel.addProperty("parent", "item/generated");

        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", "hbm:block/" + name + "_" + types[0]);
        mainItemModel.add("textures", textures);

        JsonArray overrides = new JsonArray();
        for (int i = 0; i < types.length; i++) {
            JsonObject override = new JsonObject();
            JsonObject predicate = new JsonObject();
            predicate.addProperty("custom_model_data", i);
            override.add("predicate", predicate);
            override.addProperty("model", "hbm:item/" + name + "_" + types[i]);
            overrides.add(override);
        }
        mainItemModel.add("overrides", overrides);

        saveItemModel(name, mainItemModel);
    }

    public void generateBedrockOre(Block block, String baseTexture, String overlayPrefix) {
        String name = getRegistryName(block);

        // 1. Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        for (int shape = 0; shape <= 9; shape++) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name + "_shape" + shape);
            variants.add("shape=" + shape, variant);
        }
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        // 2. Модели для каждого shape
        for (int shape = 0; shape <= 9; shape++) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:block/block");
            model.addProperty("render_type", "cutout"); // для прозрачности оверлея

            JsonObject textures = new JsonObject();
            // базовая текстура (bedrock)
            if (baseTexture.contains(":")) {
                textures.addProperty("base", baseTexture);
            } else {
                textures.addProperty("base", "hbm:block/" + baseTexture);
            }
            // оверлей (случайная текстура из набора)
            textures.addProperty("overlay", "hbm:block/" + overlayPrefix + (shape+1));
            model.add("textures", textures);

            JsonArray elements = new JsonArray();

            // Базовый слой (bedrock)
            JsonObject baseElement = new JsonObject();
            baseElement.add("from", jsonArray(0, 0, 0));
            baseElement.add("to", jsonArray(16, 16, 16));
            JsonObject baseFaces = new JsonObject();
            for (String dir : new String[]{"down", "up", "north", "south", "west", "east"}) {
                JsonObject face = new JsonObject();
                face.addProperty("texture", "#base");
                face.addProperty("cullface", dir);
                baseFaces.add(dir, face);
            }
            baseElement.add("faces", baseFaces);
            elements.add(baseElement);

            // Оверлей (окрашиваемый)
            JsonObject overlayElement = new JsonObject();
            overlayElement.add("from", jsonArray(0, 0, 0));
            overlayElement.add("to", jsonArray(16, 16, 16));
            JsonObject overlayFaces = new JsonObject();
            for (String dir : new String[]{"down", "up", "north", "south", "west", "east"}) {
                JsonObject face = new JsonObject();
                face.addProperty("texture", "#overlay");
                face.addProperty("tintindex", 0);
                face.addProperty("cullface", dir);
                overlayFaces.add(dir, face);
            }
            overlayElement.add("faces", overlayFaces);
            elements.add(overlayElement);

            model.add("elements", elements);
            saveBlockModel(block, model, "_shape" + shape);
        }

        // 3. Item модель (простая, используем первый оверлей как иконку)
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "minecraft:item/generated");
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", "hbm:block/" + overlayPrefix + "1");
        itemModel.add("textures", textures);
        saveItemModel(name, itemModel);
    }

    /** Геометрия классического кабеля и UV из RenderCableClassic эталона. */
    /** Box cable variants follow upstream RenderBoxDuct and PowerCableBox.getIcon. */
    public void generateClassicCable(Block block) {
        if (!(block instanceof com.hbm.blocks.network.PowerCableBox cable)) return;
        int size = cable.getSize();
        String name = getRegistryName(block);
        JsonObject variants = new JsonObject();
        for (int mask = 0; mask < 64; mask++) {
            StringBuilder key = new StringBuilder();
            for (Direction direction : Direction.values()) {
                if (key.length() > 0) key.append(',');
                key.append(direction.getSerializedName()).append('=').append(boxConnected(mask, direction));
            }
            String suffix = mask == 0 ? "" : "_mask_" + mask;
            saveBlockModel(block, boxCableModel(size, mask), suffix);
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name + suffix);
            variants.add(key.toString(), variant);
        }
        JsonObject state = new JsonObject();
        state.add("variants", variants);
        saveBlockstate(block, state);
        JsonObject item = boxCableModel(size, (1 << Direction.NORTH.ordinal()) | (1 << Direction.SOUTH.ordinal()));
        item.addProperty("parent", "minecraft:block/block");
        saveItemModel(name, item);
    }

    private static boolean boxConnected(int mask, Direction direction) {
        return (mask & (1 << direction.ordinal())) != 0;
    }

    private JsonObject boxCableModel(int size, int mask) {
        double min = 2 + size, max = 16 - min;
        JsonObject model = new JsonObject();
        JsonObject textures = new JsonObject();
        String prefix = "hbm:block/boxduct_cable_";
        textures.addProperty("particle", prefix + "junction");
        textures.addProperty("junction", prefix + "junction");
        textures.addProperty("straight", prefix + "straight");
        textures.addProperty("end", prefix + "end_" + size);
        for (String corner : new String[]{"tl", "tr", "bl", "br"})
            textures.addProperty(corner, prefix + "curve_" + corner);
        model.add("textures", textures);
        JsonArray elements = new JsonArray();
        Direction.Axis axis = null;
        for (Direction direction : Direction.values()) {
            if (!boxConnected(mask, direction)) continue;
            if (axis == null) axis = direction.getAxis();
            else if (axis != direction.getAxis()) { axis = null; break; }
        }
        if (axis != null) {
            double[] lo = {min, min, min}, hi = {max, max, max};
            int index = axis == Direction.Axis.X ? 0 : axis == Direction.Axis.Y ? 1 : 2;
            lo[index] = 0; hi[index] = 16;
            elements.add(boxCableElement(lo, hi, mask, axis, null, false));
        } else {
            // At a six-way junction all central faces are internal; vanilla rejects an element with no faces.
            if (mask != 63) {
                elements.add(boxCableElement(new double[]{min,min,min}, new double[]{max,max,max}, mask, null, null, true));
            }
            for (Direction direction : Direction.values()) {
                if (!boxConnected(mask, direction)) continue;
                double[] lo = {min,min,min}, hi = {max,max,max};
                int index = direction.getAxis() == Direction.Axis.X ? 0 : direction.getAxis() == Direction.Axis.Y ? 1 : 2;
                if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) { lo[index] = max; hi[index] = 16; }
                else { lo[index] = 0; hi[index] = min; }
                elements.add(boxCableElement(lo, hi, mask, null, direction, false));
            }
        }
        model.add("elements", elements);
        return model;
    }

    private JsonObject boxCableElement(double[] lo, double[] hi, int mask, Direction.Axis axis,
                                       Direction arm, boolean center) {
        JsonObject element = new JsonObject();
        JsonArray from = new JsonArray(), to = new JsonArray();
        for (int i = 0; i < 3; i++) { from.add(lo[i]); to.add(hi[i]); }
        element.add("from", from); element.add("to", to);
        JsonObject faces = new JsonObject();
        for (Direction side : Direction.values()) {
            if (center && boxConnected(mask, side) || arm != null && side == arm.getOpposite()) continue;
            JsonObject face = new JsonObject();
            String texture = boxFaceTexture(mask, axis, side);
            face.addProperty("texture", "#" + texture);
            // Vanilla's implicit UV uses coordinates within the 16-pixel block,
            // so adjoining elbow pieces sample a continuous corner texture.
            boolean horizontal = side.getAxis() == Direction.Axis.Y;
            if ("straight".equals(texture)) {
                // The straight sprite has black borders on U, not V.
                // Map U across the cable width and V along its length, cropping
                // the border pixels for narrow cable sizes before rotating.
                Direction.Axis run = axis;
                if (run == null) {
                    for (Direction direction : Direction.values()) {
                        if (boxConnected(mask, direction) && direction.getAxis() != side.getAxis()) {
                            run = direction.getAxis();
                            break;
                        }
                    }
                }
                boolean rotate = run == Direction.Axis.X
                        || run == Direction.Axis.Z && side.getAxis() == Direction.Axis.X;
                if (rotate) {
                    double[] uv = switch (side) {
                        case DOWN -> new double[]{lo[0], 16-hi[2], hi[0], 16-lo[2]};
                        case UP -> new double[]{lo[0], lo[2], hi[0], hi[2]};
                        case NORTH -> new double[]{16-hi[0], 16-hi[1], 16-lo[0], 16-lo[1]};
                        case SOUTH -> new double[]{lo[0], 16-hi[1], hi[0], 16-lo[1]};
                        case WEST -> new double[]{lo[2], 16-hi[1], hi[2], 16-lo[1]};
                        case EAST -> new double[]{16-hi[2], 16-hi[1], 16-lo[2], 16-lo[1]};
                    };
                    face.add("uv", jsonArray(uv[1], uv[0], uv[3], uv[2]));
                    face.addProperty("rotation", 90);
                }
            } else if (axis == null && Integer.bitCount(mask) == 2 && horizontal
                    && (boxConnected(mask, Direction.UP) || boxConnected(mask, Direction.DOWN))
                    && (boxConnected(mask, Direction.EAST) || boxConnected(mask, Direction.WEST))) {
                face.addProperty("rotation", 90);
            }
            faces.add(side.getSerializedName(), face);
        }
        element.add("faces", faces);
        return element;
    }

    private static String boxFaceTexture(int mask, Direction.Axis axis, Direction side) {
        if (axis != null) return side.getAxis() == axis ? "end" : "straight";
        if (boxConnected(mask, side)) return "end";
        if (Integer.bitCount(mask) != 2) return "junction";
        if (boxConnected(mask, side.getOpposite())) return "straight";
        boolean ny = boxConnected(mask, Direction.DOWN), py = boxConnected(mask, Direction.UP);
        boolean nz = boxConnected(mask, Direction.NORTH), pz = boxConnected(mask, Direction.SOUTH);
        boolean nx = boxConnected(mask, Direction.WEST), px = boxConnected(mask, Direction.EAST);
        if (ny && pz) return side == Direction.WEST ? "br" : "bl";
        if (ny && nz) return side == Direction.EAST ? "br" : "bl";
        if (ny && px) return side == Direction.SOUTH ? "br" : "bl";
        if (ny && nx) return side == Direction.NORTH ? "br" : "bl";
        if (py && pz) return side == Direction.WEST ? "tr" : "tl";
        if (py && nz) return side == Direction.EAST ? "tr" : "tl";
        if (py && px) return side == Direction.SOUTH ? "tr" : "tl";
        if (py && nx) return side == Direction.NORTH ? "tr" : "tl";
        if (px && nz) return "tr";
        if (px && pz) return "br";
        if (nx && nz) return "tl";
        if (nx && pz) return "bl";
        return "junction";
    }

    public void generateCubeColumn(Block block, String sideTexture, String endTexture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube_column");

        JsonObject textures = new JsonObject();
        textures.addProperty("side", "hbm:block/" + sideTexture);
        textures.addProperty("end", "hbm:block/" + endTexture);
        model.add("textures", textures);

        saveBlockModel(block, model);
        saveBlockModel(block, model, "_horizontal");
        saveItemModel(getRegistryName(block), "hbm:block/" + getRegistryName(block));
        saveBlockstatePillar(block);
    }

    public void generateConcreteSuper(Block block) {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        for (int i = 0; i <= 9; i++) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + getRegistryName(block));
            variants.add("damage=" + i, variant);
        }

        variants.add("damage=10", createVariant("hbm:block/" + getRegistryName(block) + "_m0"));
        variants.add("damage=11", createVariant("hbm:block/" + getRegistryName(block) + "_m0"));
        variants.add("damage=12", createVariant("hbm:block/" + getRegistryName(block) + "_m1"));
        variants.add("damage=13", createVariant("hbm:block/" + getRegistryName(block) + "_m1"));
        variants.add("damage=14", createVariant("hbm:block/" + getRegistryName(block) + "_m2"));
        variants.add("damage=15", createVariant("hbm:block/" + getRegistryName(block) + "_m3"));

        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);

        for (int i = 0; i <= 3; i++) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:block/cube_all");
            JsonObject textures = new JsonObject();
            textures.addProperty("all", "hbm:block/" + getRegistryName(block) + "_m" + i);
            model.add("textures", textures);
            saveBlockModel(block, model, "_m" + i);
        }

        JsonObject mainModel = new JsonObject();
        mainModel.addProperty("parent", "minecraft:block/cube_all");
        JsonObject textures = new JsonObject();
        textures.addProperty("all", "hbm:block/" + getRegistryName(block));
        mainModel.add("textures", textures);
        saveBlockModel(block, mainModel, "");

        saveItemModel(getRegistryName(block), "hbm:block/" + getRegistryName(block));
    }

    public void generateSlab(Block block, String textureName) {
        String name = getRegistryName(block);

        // Верхняя, нижняя и двойная модель
        String[] variants = {"bottom", "top", "double"};

        for (String variant : variants) {
            JsonObject model = new JsonObject();
            JsonObject textures = new JsonObject();

            switch (variant) {
                case "double" -> {
                    model.addProperty("parent", "minecraft:block/cube_all");
                    textures.addProperty("all", "hbm:block/" + textureName);
                }
                case "top" -> {
                    model.addProperty("parent", "minecraft:block/slab_top");
                    textures.addProperty("bottom", "hbm:block/" + textureName);
                    textures.addProperty("top", "hbm:block/" + textureName);
                    textures.addProperty("side", "hbm:block/" + textureName);
                }
                default -> { // bottom
                    model.addProperty("parent", "minecraft:block/slab");
                    textures.addProperty("bottom", "hbm:block/" + textureName);
                    textures.addProperty("top", "hbm:block/" + textureName);
                    textures.addProperty("side", "hbm:block/" + textureName);
                }
            }

            model.add("textures", textures);
            saveBlockModel(block, model, "_" + variant);
        }

        // Blockstate с type
        JsonObject blockstate = new JsonObject();
        JsonObject variantsObj = new JsonObject();

        String[] types = {"bottom", "top", "double"};
        for (String type : types) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "hbm:block/" + name + "_" + type);
            variantsObj.add("type=" + type, variant);
        }
        blockstate.add("variants", variantsObj);
        saveBlockstate(block, blockstate);

        // Item модель (ссылается на bottom)
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "hbm:block/" + name + "_bottom");
        saveItemModel(name, itemModel);
    }

    /**
     * Генерирует модели для ступеней (stairs)
     * Создает:
     * - blockstate с facing, half, shape
     * - модели для всех вариантов (straight, inner, outer)
     * - item модель
     * @param block блок ступеней
     * @param textureName имя текстуры (без расширения)
     */
    public void generateStairs(Block block, String textureName) {
        String name = getRegistryName(block);

        // 1. Модели
        JsonObject textures = new JsonObject();
        textures.addProperty("bottom", "hbm:block/" + textureName);
        textures.addProperty("top", "hbm:block/" + textureName);
        textures.addProperty("side", "hbm:block/" + textureName);

        JsonObject straightModel = new JsonObject();
        straightModel.addProperty("parent", "minecraft:block/stairs");
        straightModel.add("textures", textures);
        saveBlockModel(block, straightModel, "_straight");

        JsonObject innerModel = new JsonObject();
        innerModel.addProperty("parent", "minecraft:block/inner_stairs");
        innerModel.add("textures", textures);
        saveBlockModel(block, innerModel, "_inner");

        JsonObject outerModel = new JsonObject();
        outerModel.addProperty("parent", "minecraft:block/outer_stairs");
        outerModel.add("textures", textures);
        saveBlockModel(block, outerModel, "_outer");

        // 2. Blockstate
        JsonObject blockstate = new JsonObject();
        JsonObject variantsObj = new JsonObject();

        String[] directions = {"north", "south", "west", "east"};
        String[] halves = {"bottom", "top"};
        String[] shapes = {"straight", "inner_right", "inner_left", "outer_right", "outer_left"};

        for (String facing : directions) {
            for (String half : halves) {
                for (String shape : shapes) {
                    String key = "facing=" + facing + ",half=" + half + ",shape=" + shape;

                    String modelName;
                    if (shape.equals("straight")) {
                        modelName = name + "_straight";
                    } else if (shape.startsWith("inner")) {
                        modelName = name + "_inner";
                    } else {
                        modelName = name + "_outer";
                    }

                    JsonObject variant = new JsonObject();
                    variant.addProperty("model", "hbm:block/" + modelName);

                    int yRot;
                    if (half.equals("top")) {
                        // Для верхней половины
                        yRot = switch (facing) {
                            case "south" -> 90;
                            case "west" -> 180;
                            case "east" -> 0;
                            default -> 270;
                        };
                        int shapeRotTop = switch (shape) {
                            case "inner_left" -> 0;
                            case "outer_left" -> 0;
                            case "inner_right" -> 90;
                            case "outer_right" -> 90;
                            default -> 0;
                        };
                        yRot = (yRot + shapeRotTop) % 360;
                    } else {
                        // Для нижней половины
                        yRot = switch (facing) {
                            case "south" -> 90;
                            case "west" -> 180;
                            case "east" -> 0;
                            default -> 270;
                        };
                        int shapeRot = switch (shape) {
                            case "inner_left" -> 270;
                            case "outer_left" -> 270;
                            case "inner_right" -> 0;
                            case "outer_right" -> 0;
                            default -> 0;
                        };
                        yRot = (yRot + shapeRot) % 360;
                    }

                    if (yRot != 0) variant.addProperty("y", yRot);
                    if (half.equals("top")) variant.addProperty("x", 180);

                    variantsObj.add(key, variant);
                }
            }
        }
        blockstate.add("variants", variantsObj);
        saveBlockstate(block, blockstate);

        // 3. Item модель
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", "hbm:block/" + name + "_straight");
        saveItemModel(name, itemModel);
    }

    private JsonObject createVariant(String model) {
        JsonObject variant = new JsonObject();
        variant.addProperty("model", model);
        return variant;
    }

    private void saveBlockModel(Block block, JsonObject model) {
        saveBlockModel(block, model, "");
    }

    private void saveBlockModel(Block block, JsonObject model, String suffix) {
        String name = getRegistryName(block);
        Path path = packOutput.getOutputFolder()
                .resolve("assets/hbm/models/block/" + name + suffix + ".json");
        saveJson(path, model);
    }

    public void saveItemModel(String itemName, String parentModel) {
        JsonObject itemModel = new JsonObject();
        itemModel.addProperty("parent", parentModel);
        Path path = packOutput.getOutputFolder()
                .resolve("assets/hbm/models/item/" + itemName + ".json");
        saveJson(path, itemModel);
    }

    public void saveSimpleBlockstate(Block block) {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        JsonObject variant = new JsonObject();
        variant.addProperty("model", "hbm:block/" + getRegistryName(block));
        variants.add("", variant);
        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);
    }

    private void saveBlockstatePillar(Block block) {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();

        String modelName = "hbm:block/" + getRegistryName(block);
        String modelNameHorizontal = modelName + "_horizontal";

        JsonObject axisY = new JsonObject();
        axisY.addProperty("model", modelName);
        variants.add("axis=y", axisY);

        JsonObject axisX = new JsonObject();
        axisX.addProperty("model", modelNameHorizontal);
        axisX.addProperty("x", 90);
        axisX.addProperty("y", 90);
        variants.add("axis=x", axisX);

        JsonObject axisZ = new JsonObject();
        axisZ.addProperty("model", modelNameHorizontal);
        axisZ.addProperty("x", 90);
        variants.add("axis=z", axisZ);

        blockstate.add("variants", variants);
        saveBlockstate(block, blockstate);
    }

    private void saveBlockstate(Block block, JsonObject blockstate) {
        String name = getRegistryName(block);
        Path path = packOutput.getOutputFolder()
                .resolve("assets/hbm/blockstates/" + name + ".json");
        saveJson(path, blockstate);
    }

    private void saveJson(Path path, JsonObject json) {
        entries.add(new JsonEntry(json, path));
    }

    public String getRegistryName(Block block) {
        return Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(block)).getPath();
    }
}