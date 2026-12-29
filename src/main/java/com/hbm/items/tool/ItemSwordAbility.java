package com.hbm.items.tool;

import com.hbm.handler.ability.AvailableAbilities;
import com.hbm.handler.ability.IWeaponAbility;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemSwordAbility extends SwordItem {

    protected final float attackDamage;
    protected final float attackSpeed;
    protected final AvailableAbilities availableAbilities;

    public ItemSwordAbility(Properties properties, Tier tier, float attackDamage, float attackSpeed) {
        super(tier, 0, 0, properties.stacksTo(1));
        this.attackDamage = attackDamage;
        this.attackSpeed = attackSpeed;
        this.availableAbilities = new AvailableAbilities();
    }

    public ItemSwordAbility addWeaponAbility(IWeaponAbility ability, int level) {
        this.availableAbilities.addAbility(ability, level);
        return this;
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        if (!attacker.level().isClientSide && attacker instanceof Player && canOperate(stack)) {
            this.availableAbilities.getWeaponAbilities().forEach((ability, level) ->
                    ability.onHit(level, attacker.level(), (Player) attacker, target, this));
        }
        if (!attacker.level().isClientSide && canOperate(stack)) consumeUse(stack, attacker);
        return true;
    }

    protected void consumeUse(ItemStack stack, LivingEntity entity) {
        stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, net.minecraft.world.level.block.state.BlockState state,
                             net.minecraft.core.BlockPos pos, LivingEntity entity) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0 && canOperate(stack)) consumeUse(stack, entity);
        return true;
    }

    @Override
    public com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier> getDefaultAttributeModifiers(net.minecraft.world.entity.EquipmentSlot slot) {
        if (slot != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return super.getDefaultAttributeModifiers(slot);
        return com.google.common.collect.ImmutableMultimap.<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier>builder()
                .put(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, new net.minecraft.world.entity.ai.attributes.AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", attackDamage, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION))
                .put(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED, new net.minecraft.world.entity.ai.attributes.AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", attackSpeed, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION))
                .build();
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        availableAbilities.addInformation(tooltip);
        super.appendHoverText(stack, level, tooltip, flag);
    }

    protected boolean canOperate(ItemStack stack) {
        return true;
    }
}