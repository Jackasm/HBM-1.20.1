package com.hbm.client;

import com.hbm.items.armor.ArmorFSB;
import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.util.RefStrings;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ThermalVision extends RenderType {
    public enum Mode { OUTLINE, SHADER, OFF }
    private static Mode mode = Mode.SHADER;
    private static ShaderInstance shader;
    private static final Map<Key, RenderType> TYPES = new HashMap<>();

    private record Key(ResourceLocation texture, int category) {}

    private ThermalVision(String name, VertexFormat format, VertexFormat.Mode mode, int size,
                          boolean crumbling, boolean sort, Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sort, setup, clear);
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResLocation.ResLocation("thermal_entity"), DefaultVertexFormat.NEW_ENTITY),
                loaded -> {
                    shader = loaded;
                    TYPES.clear();
                });
    }

    public static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        if (mode == Mode.OFF || mc.player == null || mc.level == null) return false;
        Player player = mc.player;
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof GunItem gun
                && GunItem.prevAimingProgress == 1F && GunItem.aimingProgress == 1F) {
            for (int i = 0; i < gun.getConfigCount(); i++)
                if (gun.getConfig(held, i).hasThermalSights(held)) return true;
        }
        return ArmorFSB.hasFSBArmor(player)
                && player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorFSB armor
                && armor.hasThermal();
    }

    public static Mode cycleMode() {
        mode = Mode.values()[(mode.ordinal() + 1) % Mode.values().length];
        return mode;
    }

    private static boolean eligible(LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (!entity.level().isClientSide || !active() || entity == mc.player
                || !entity.isAlive() || entity.isInvisibleTo(mc.player)) return false;
        int range = mc.options.renderDistance().get() * 16;
        return entity.distanceToSqr(mc.player) <= (double) range * range;
    }

    private static int category(LivingEntity entity) {
        if (entity instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon
                || entity instanceof net.minecraft.world.entity.boss.wither.WitherBoss) return 3;
        return entity instanceof Player ? 2 : entity instanceof Enemy ? 1 : 0;
    }

    public static int outlineColor(LivingEntity entity) {
        if (mode != Mode.OUTLINE || !eligible(entity)) return -1;
        return switch (category(entity)) {
            case 3 -> 0xFF8800;
            case 2 -> 0xE040FF;
            case 1 -> 0xFF2020;
            default -> 0x30FF50;
        };
    }

    public static RenderType forEntity(LivingEntity entity, ResourceLocation texture) {
        if (mode != Mode.SHADER || shader == null || !eligible(entity)) return null;
        int category = category(entity);
        return TYPES.computeIfAbsent(new Key(texture, category), key -> {
            float[] tint = switch (key.category()) {
                case 3 -> new float[]{1.0F, 0.48F, 0.04F};
                case 2 -> new float[]{0.82F, 0.15F, 1.0F};
                case 1 -> new float[]{1.0F, 0.08F, 0.08F};
                default -> new float[]{0.12F, 1.0F, 0.24F};
            };
            return create("hbm_thermal_entity", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
                    256, false, false, CompositeState.builder()
                            .setShaderState(new ShaderStateShard(() -> {
                                if (shader != null) shader.safeGetUniform("ThermalTint").set(tint[0], tint[1], tint[2]);
                                return shader;
                            }))
                            .setTextureState(new TextureStateShard(key.texture(), false, false))
                            .setCullState(NO_CULL)
                            .setDepthTestState(LEQUAL_DEPTH_TEST)
                            .setWriteMaskState(COLOR_DEPTH_WRITE)
                            .createCompositeState(true));
        });
    }
}
