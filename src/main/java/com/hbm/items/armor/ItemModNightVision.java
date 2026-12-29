package com.hbm.items.armor;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.ArmorModHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemModNightVision extends ItemArmorMod {

    public ItemModNightVision(Properties properties) {
        super(ArmorModHandler.HELMET_ONLY, true, false, false, false, properties);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.night_vision.description.item").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.empty());
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public void addDesc(List<Component> list, ItemStack stack, ItemStack armor) {
        list.add(Component.translatable("item.night_vision.description.in_armor", stack.getHoverName())
                .withStyle(ChatFormatting.YELLOW));
    }

    private static final java.util.Map<Player, MobEffectInstance> OWNED = new java.util.WeakHashMap<>();
    private static final int DURATION = 220;

    /** Called once per server tick even if the helmet or attachment has been removed. */
    public static void tickPlayer(Player player) {
        if (player.level().isClientSide) return;
        ItemStack armor = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
        ItemStack mod = ArmorModHandler.pryMod(armor, ArmorModHandler.HELMET_ONLY);
        var props = HbmPlayerProps.getData(player);
        boolean active = mod.getItem() instanceof ItemModNightVision
                && armor.getItem() instanceof ArmorFSBPowered
                && ArmorFSB.hasFSBArmor(player) && props != null && props.isHudEnabled();

        MobEffectInstance owned = OWNED.get(player);
        MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
        if (owned != null && (current != owned || current.getDuration() > DURATION || current.getAmplifier() != 0)) {
            OWNED.remove(player);
            owned = null;
        }
        if (!active) {
            if (owned != null) player.removeEffect(MobEffects.NIGHT_VISION);
            OWNED.remove(player);
            return;
        }

        if (current == null) {
            MobEffectInstance effect = new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false);
            if (player.addEffect(effect)) OWNED.put(player, player.getEffect(MobEffects.NIGHT_VISION));
        } else if (owned != null && current.getDuration() <= 210) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false));
        }

        if (!player.getAbilities().instabuild && player.getRandom().nextInt(200) == 0) {
            armor.hurtAndBreak(1, player, e -> {});
        }
    }
}
