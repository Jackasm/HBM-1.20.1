package com.hbm_addons.test;

import com.hbm.items.ModGunItems;
import com.hbm.render.item.weapon.sedna.BaseGunRenderer;
import com.hbm.render.item.weapon.sedna.RegistryGunRender;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Matrix3f;
import java.nio.file.*;
import java.io.File;
import java.util.*;

/** Изолированный клиентский прогон #368: реальные входы BEWLR и численная композиция. */
@Mod.EventBusSubscriber(modid="hbm", bus=Mod.EventBusSubscriber.Bus.FORGE, value=Dist.CLIENT)
public final class SednaTransformClientStand {
    private static int stage, ticks, scenario;
    private static volatile boolean ready;
    private static final List<String> failures = new ArrayList<>();
    private static final List<String> samples = new ArrayList<>();
    private static final List<com.google.gson.JsonObject> cases = new ArrayList<>();
    private static double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
    private static Item[] guns;
    private static int captured;
    private static boolean sampling;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !"sedna_transform".equals(System.getProperty("hbm.test.client"))) return;
        var mc = Minecraft.getInstance();
        if (stage == 0 && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            try { Files.createDirectories(Path.of(System.getProperty("hbm.test.output", "test-results")).resolve("screenshots")); }
            catch (java.io.IOException ex) { throw new IllegalStateException(ex); }
            stage = 1; mc.getWindow().setWindowed(1280, 900);
            mc.createWorldOpenFlows().loadLevel(mc.screen, "sedna-368-preview");
        } else if (stage == 1 && mc.level != null && mc.player != null && mc.getSingleplayerServer() != null) {
            stage = 2; ticks = 0;
            guns = new Item[]{ModGunItems.GUN_PEPPERBOX.get(), ModGunItems.GUN_UZI.get(), ModGunItems.GUN_MAS36.get()};
            for (Item item : guns) RegistryGunRender.registerRenderer(item, new Probe(RegistryGunRender.getRenderer(item)));
            numericalTests();
            mc.getSingleplayerServer().execute(() -> {
                var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                var level = player.serverLevel();
                player.setGameMode(GameType.CREATIVE); player.getAbilities().flying = false; player.onUpdateAbilities();
                player.getInventory().clearContent();
                for (int x = -12; x <= 12; x++) for (int z = 45; z <= 75; z++)
                    level.setBlock(new BlockPos(x, 239, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                for (int x = -12; x <= 12; x++) for (int y = 240; y <= 250; y++)
                    level.setBlock(new BlockPos(x, y, 45), ((x + y) % 2 == 0 ? Blocks.STONE_BRICKS : Blocks.POLISHED_ANDESITE).defaultBlockState(), 2);
                player.teleportTo(level, 0.5, 240, 66.5, 180, 0);
                level.setDayTime(6000); level.setWeatherParameters(6000, 0, false, false);
                ready = true;
            });
        } else if (stage == 2 && ready && ++ticks > 80) { configure(); }
        else if (stage == 3 && ++ticks > 45) {
            // Сначала дожидаемся штатной экипировки; затем измеряем покой с обновляемым NBT.
            stage = 4; ticks = 0; sampling = true;
            int variant = scenario % 10;
            if (variant == 6) { mc.options.keyUp.setDown(true); mc.options.keySprint.setDown(true); }
            if (variant == 8 || variant == 9) mc.getSingleplayerServer().execute(() -> {
                var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                var stack = player.getMainHandItem();
                com.hbm.items.weapon.sedna.GunItem.playAnimation(player, stack,
                        variant == 8 ? com.hbm.render.anim.AnimationEnums.GunAnimation.RELOAD : com.hbm.render.anim.AnimationEnums.GunAnimation.CYCLE,
                        0, variant == 9, System.currentTimeMillis());
            });
            minY = Double.POSITIVE_INFINITY; maxY = Double.NEGATIVE_INFINITY; captured = 0;
        } else if (stage == 4 && ++ticks >= 60) {
            sampling = false; mc.options.keyUp.setDown(false); mc.options.keySprint.setDown(false);
            var row = new com.google.gson.JsonObject();
            row.addProperty("case", scenario); row.addProperty("frames", captured);
            row.addProperty("gun", guns[scenario / 10].toString());
            row.addProperty("variant", scenario % 10);
            if (captured > 0) {
                row.addProperty("min_y", minY); row.addProperty("max_y", maxY);
                row.addProperty("y_span", maxY - minY);
            }
            cases.add(row);
            if (captured == 0) failures.add("no_first_person_frames:" + scenario);
            if (scenario == 0 && maxY - minY > 0.001) failures.add("idle_nbt_y_jump:" + (maxY - minY));
            stage = 5;
            Screenshot.grab(new File(System.getProperty("hbm.test.output", "test-results")), "sedna-368-" + scenario + ".png",
                    mc.getMainRenderTarget(), message -> mc.execute(() -> {
                        if (++scenario >= Integer.getInteger("hbm.test.sedna.cases", 30)) finish(); else configure();
                    }));
        }
    }
    private static void configure() {
        var mc = Minecraft.getInstance();
        int index = scenario / 10, variant = scenario % 10;
        mc.options.fov().set(variant == 0 ? 70 : variant == 1 ? 90 : 110);
        mc.options.bobView().set(variant != 2);
        mc.options.mainHand().set(variant == 3 ? HumanoidArm.LEFT : HumanoidArm.RIGHT);
        mc.options.hideGui = false;
        mc.getSingleplayerServer().execute(() -> {
            var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
            player.getInventory().selected = 0;
            player.teleportTo(player.serverLevel(), 0.5, 240, 66.5, 180, 0);
            player.setItemInHand(InteractionHand.MAIN_HAND, variant == 4 ? ItemStack.EMPTY : new ItemStack(guns[index]));
            player.setItemInHand(InteractionHand.OFF_HAND, variant == 4 || variant == 5 ? new ItemStack(guns[index]) : ItemStack.EMPTY);
            if (variant == 7) com.hbm.items.weapon.sedna.GunItem.setIsAiming(player.getMainHandItem(), true);
        });
        stage = 3; ticks = 0;
    }
    private static void finish() {
        try {
            Path dir = Path.of(System.getProperty("hbm.test.output", "test-results")); Files.createDirectories(dir);
            var report = new com.google.gson.JsonObject();
            report.addProperty("scenario", "sedna_transform_client");
            report.addProperty("status", failures.isEmpty() ? "PASS" : "FAIL");
            report.add("failures", new com.google.gson.Gson().toJsonTree(failures));
            report.add("cases", new com.google.gson.Gson().toJsonTree(cases));
            Files.writeString(dir.resolve("sedna-368-client.json"), report.toString());
            Files.write(dir.resolve("sedna-368-matrices.tsv"), samples);
        } catch (Exception ex) { throw new RuntimeException(ex); }
        Minecraft.getInstance().stop();
    }
    private static void numericalTests() {
        var capture = new Capture();
        Matrix4f[] inputs = {
            new Matrix4f().translation(1, 2, 3).rotateZ((float)Math.PI / 2).scale(2),
            new Matrix4f().translation(-1, 0.4F, -2).rotateXYZ(0.2F, 0.3F, 0.4F).scale(2, 3, 4),
            new Matrix4f().scaling(-1, 1, 1), new Matrix4f().translation(0, -0.72F, -1)};
        for (int i = 0; i < inputs.length; i++) {
            var pose = new PoseStack(); pose.last().pose().set(inputs[i]);
            pose.last().normal().set(new Matrix3f(inputs[i]).invert().transpose());
            Matrix3f originalNormal = new Matrix3f(pose.last().normal());
            capture.renderFirstPerson(ItemStack.EMPTY, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, pose, null, 0, 0, 0);
            Matrix4f expected = new Matrix4f(inputs[i]).translate(0, 0.52F + 0.5F, 0).translate(0.2F, 0.3F, 0.4F).scale(2, 3, 4);
            if (!expected.equals(capture.pose, 0.00001F)) failures.add("composition:" + i);
            Matrix3f expectedNormal = new Matrix3f(expected).invert().transpose();
            // PoseStack использует нормализацию длины иначе; проверяем направления нормалей.
            for (var axis : new org.joml.Vector3f[]{new org.joml.Vector3f(1,0,0), new org.joml.Vector3f(0,1,0), new org.joml.Vector3f(0,0,1)}) {
                var a = capture.normal.transform(new org.joml.Vector3f(axis)).normalize();
                var b = expectedNormal.transform(new org.joml.Vector3f(axis)).normalize();
                if (a.distance(b) > 0.0001F) failures.add("normal:" + i);
            }
            if (!pose.last().pose().equals(inputs[i]) || !pose.last().normal().equals(originalNormal)) failures.add("caller_pose_modified:" + i);
        }
        var item = ModGunItems.GUN_PEPPERBOX.get(); var oldStack = new ItemStack(item); var changed = oldStack.copy();
        changed.getOrCreateTag().putInt("animTimer0", 900);
        if (item.shouldCauseReequipAnimation(oldStack, changed, false)) failures.add("nbt_reequip");
        if (!item.shouldCauseReequipAnimation(oldStack, changed, true)) failures.add("slot_reequip_missing");
        if (!item.shouldCauseReequipAnimation(oldStack, new ItemStack(ModGunItems.GUN_UZI.get()), false)) failures.add("item_reequip_missing");
    }
    private static class Capture extends BaseGunRenderer {
        Matrix4f pose; Matrix3f normal;
        protected ResourceLocation getWeaponTexture() { return null; }
        protected HFRWavefrontObject getWeaponModel() { return null; }
        protected void setupFirstPersonTransforms(PoseStack pose, ItemStack stack, float tick) { pose.translate(0.2F, 0.3F, 0.4F); pose.scale(2,3,4); }
        protected void renderFirstPersonWeapon(ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay, float tick) {
            this.pose = new Matrix4f(pose.last().pose()); this.normal = new Matrix3f(pose.last().normal());
        }
    }
    private static final class Probe extends Capture {
        private final BaseGunRenderer delegate;
        Probe(BaseGunRenderer delegate) { this.delegate = delegate; }
        @Override public void renderFirstPerson(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffer, int light, int overlay, float tick) {
            if (sampling) {
                Matrix4f matrix = pose.last().pose(); double y = matrix.m31();
                minY = Math.min(minY,y); maxY = Math.max(maxY,y); captured++;
                if (samples.size() < 15000) samples.add(scenario + "\t" + context + "\t" + tick + "\t" + java.util.Arrays.toString(matrix.get(new float[16])));
            }
            delegate.renderFirstPerson(stack, context, pose, buffer, light, overlay, tick);
        }
        @Override public void renderGUI(ItemStack s, PoseStack p, MultiBufferSource b, int l, int o) { delegate.renderGUI(s,p,b,l,o); }
        @Override public void renderThirdPerson(ItemStack s, ItemDisplayContext c, PoseStack p, MultiBufferSource b, int l, int o) { delegate.renderThirdPerson(s,c,p,b,l,o); }
        @Override public void renderGround(ItemStack s, PoseStack p, MultiBufferSource b, int l, int o) { delegate.renderGround(s,p,b,l,o); }
    }
}
