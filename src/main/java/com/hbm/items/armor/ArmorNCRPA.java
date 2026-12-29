package com.hbm.items.armor;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.render.item.armor.ArmorNCRPAItemsRenderer;
import com.hbm.render.model.ModelArmorNCRPA;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import java.util.function.Consumer;
import java.util.UUID;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "hbm")
public class ArmorNCRPA extends ArmorFSBPowered implements IPAWeaponsProvider {
    @OnlyIn(Dist.CLIENT)
    private ModelArmorNCRPA[] models;

    private static final ArmorNCRPAMelee MELEE = new ArmorNCRPAMelee();
    private static final ArmorNCRPARanged RANGED = new ArmorNCRPARanged();
    private static final UUID SPEED_ID = UUID.fromString("584b4f61-ecf3-4ad2-8d0b-762c4c6ff6a1");
    private static final AttributeModifier SPEED = new AttributeModifier(SPEED_ID,
            "NCRPA SPEED", 0.1D, AttributeModifier.Operation.ADDITION);

    public ArmorNCRPA(ArmorMaterial material, Type type, Properties properties,
                      long maxPower, long chargeRate, long consumption, long drain) {
        super(material, type, properties, maxPower, chargeRate, consumption, drain);
    }

    private static boolean fullSet(Player player) {
        if (player == null || !ArmorFSB.hasFSBArmorIgnoreCharge(player)) return false;
        for (ItemStack armor : player.getArmorSlots()) {
            if (!(armor.getItem() instanceof ArmorNCRPA)) return false;
        }
        return true;
    }

    @Override public Melee melee(Player player) { return fullSet(player) ? MELEE : null; }
    @Override public Ranged ranged(Player player) { return fullSet(player) ? RANGED : null; }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide()) return;
        boolean chest = player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorNCRPA;
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            boolean active = chest && player.isSprinting();
            if (active && speed.getModifier(SPEED_ID) == null) speed.addTransientModifier(SPEED);
            if (!active && speed.getModifier(SPEED_ID) != null) speed.removeModifier(SPEED_ID);
        }
        if (chest && fullSet(player) && ArmorFSB.hasFSBArmor(player)
                && player.level().getGameTime() % 20 == 0
                && HbmPlayerProps.getData(player).isHudEnabled()) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, true));
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> defaultModel) {
                if (models == null) {
                    models = new ModelArmorNCRPA[4];
                    for (int i = 0; i < 4; i++) {
                        Minecraft mc = Minecraft.getInstance();
                        ModelPart root = mc.getEntityModels().bakeLayer(ModelArmorNCRPA.NCRPA_LAYERS[i]);
                        models[i] = new ModelArmorNCRPA(root, i);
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
                return new ArmorNCRPAItemsRenderer();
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
        return "hbm:textures/models/armor/ncrpa_" + part + ".png";
    }
}