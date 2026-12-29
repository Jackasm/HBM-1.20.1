package com.hbm.items.armor;

import com.hbm.render.item.armor.ArmorRPAItemsRenderer;
import com.hbm.render.model.ModelArmorRPA;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class ArmorRPA extends ArmorFSBPowered implements IPAWeaponsProvider {

    private static final ArmorRPAMelee MELEE = new ArmorRPAMelee();

    @Override public IPAWeaponsProvider.Melee melee(net.minecraft.world.entity.player.Player player) {
        if (!ArmorFSB.hasFSBArmorIgnoreCharge(player)) return null;
        for (ItemStack armor : player.getArmorSlots()) if (!(armor.getItem() instanceof ArmorRPA)) return null;
        return MELEE;
    }

    @OnlyIn(Dist.CLIENT)
    private ModelArmorRPA[] models;

    public ArmorRPA(ArmorMaterial material, Type type, Properties properties,
                    long maxPower, long chargeRate, long consumption, long drain) {
        super(material, type, properties, maxPower, chargeRate, consumption, drain);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> defaultModel) {
                if (models == null) {
                    models = new ModelArmorRPA[4];
                    for (int i = 0; i < 4; i++) {
                        Minecraft mc = Minecraft.getInstance();
                        ModelPart root = mc.getEntityModels().bakeLayer(ModelArmorRPA.RPA_LAYERS[i]);
                        models[i] = new ModelArmorRPA(root, i);
                        models[i].setEntity(living);
                        models[i].young = living.isBaby();
                    }
                }

                int slotIndex = slot.getIndex();
                if (slotIndex >= 0 && slotIndex < 4) {
                    models[slotIndex].setEntity(living);
                    models[slotIndex].young = living.isBaby();
                    return models[slotIndex];
                }
                return defaultModel;
            }

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return new ArmorRPAItemsRenderer();
            }
        });
    }

    @Override
    public @NotNull String getArmorTexture(ItemStack stack, net.minecraft.world.entity.Entity entity, EquipmentSlot slot, String type) {
        String part = switch (slot) {
            case HEAD -> "helmet";
            case CHEST -> "chest";
            default -> "leg";
        };
        return "hbm:textures/models/armor/rpa_" + part + ".png";
    }
}