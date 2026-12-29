package com.hbm.items.armor;

import com.hbm.util.RefStrings;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Dispatch item-specific armor abilities once per attack and once per hurt event. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID)
public final class ArmorAbilityEvents {
    private ArmorAbilityEvents() {}

    private static boolean eligible(ItemStack stack, EquipmentSlot slot) {
        // Full-set abilities belong to the chest piece, not every piece of the set.
        return !stack.isEmpty() && (!(stack.getItem() instanceof ArmorFSB) || slot == EquipmentSlot.CHEST);
    }

    @SubscribeEvent
    public static void onJump(net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.player.Player player)
                || player.level().isClientSide || !ArmorFSB.hasFSBArmor(player)) return;
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorFSB armor
                && armor.getJumpSound() != null) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    armor.getJumpSound(), player.getSoundSource(), 0.5F, 1.0F);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(LivingAttackEvent event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide || event.getAmount() <= 0
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.ARMOR) continue;
            ItemStack stack = entity.getItemBySlot(slot);
            if (eligible(stack, slot) && stack.getItem() instanceof IAttackHandler handler) {
                handler.handleAttack(event, stack);
                if (event.isCanceled()) return;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide || event.getAmount() <= 0
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.ARMOR) continue;
            ItemStack stack = entity.getItemBySlot(slot);
            if (eligible(stack, slot) && stack.getItem() instanceof IDamageHandler handler) {
                handler.handleDamage(event, stack);
                if (event.isCanceled() || event.getAmount() <= 0) return;
            }
        }
    }
}
