package com.hbm.items.armor;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.render.model.ModelArmorWings;
import com.hbm.util.ArmorUtil;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class WingsMurk extends JetpackBase {

    private static final ArmorMaterial WING_MATERIAL = new ArmorMaterial() {
        public int getDurabilityForType(Type type) { return 0; }
        public int getDefenseForType(Type type) { return 0; }
        public int getEnchantmentValue() { return 0; }
        public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
        public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
        public String getName() { return "hbm:wings"; }
        public float getToughness() { return 0; }
        public float getKnockbackResistance() { return 0; }
    };

    private final boolean limp;

    public WingsMurk(boolean limp) {
        super(WING_MATERIAL, Type.CHESTPLATE, new Properties().stacksTo(1));
        this.limp = limp;
    }

    @Override
    protected void tickFlight(ItemStack stack, Level level, Player player) {
        if (player.onGround() || (level.isClientSide && !player.isLocalPlayer())) {
            return;
        }
        ArmorUtil.resetFlightTime(player);
        player.fallDistance = 0;
        Vec3 motion = player.getDeltaMovement();
        if (limp) {
            double vertical = Math.max(motion.y, -0.4);
            motion = new Vec3(motion.x, vertical, motion.z);
            if (player.isShiftKeyDown() && vertical < -0.08) {
                double lift = -0.2 * vertical;
                motion = motion.add(0, lift, 0).add(player.getLookAngle().scale(lift));
            }
        } else {
            var props = HbmPlayerProps.getData(player);
            if (props == null || !props.isBackpackEnabled()) {
                return;
            }
            double vertical = motion.y;
            if (props.isJetpackActive()) {
                vertical = player.isShiftKeyDown() ? brake(vertical, true)
                        : vertical < 0.6 ? vertical + 0.2 : 0.8;
            } else if (!player.isShiftKeyDown()) {
                vertical = brake(vertical, false);
            }
            Vec3 facing = player.getLookAngle().multiply(1, 0, 1).normalize();
            double speed = player.isSprinting() ? 1 : 0.25;
            motion = new Vec3(motion.x, vertical, motion.z)
                    .add(facing.scale(0.35 * player.zza * speed))
                    .add(facing.yRot((float) (Math.PI / 2)).scale(0.15 * player.xxa * speed));
        }
        player.setDeltaMovement(motion);
    }

    private static double brake(double velocity, boolean bothDirections) {
        if (velocity < 0 || bothDirections) {
            double speed = Math.abs(velocity);
            double change = speed > 1 ? 0.4 : speed > 0.1 ? 0.2 : speed;
            return velocity - Math.copySign(change, velocity);
        }
        return velocity;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "hbm:textures/models/armor/wings_murk.png";
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ModelArmorWings model;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                          EquipmentSlot slot, HumanoidModel<?> defaultModel) {
                if (slot != EquipmentSlot.CHEST) {
                    return defaultModel;
                }
                if (model == null) {
                    model = new ModelArmorWings(limp);
                }
                model.setEntity(entity);
                return model;
            }
        });
    }
}
