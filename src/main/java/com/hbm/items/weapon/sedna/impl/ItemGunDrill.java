package com.hbm.items.weapon.sedna.impl;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.fluid.IFillableItem;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.items.weapon.sedna.mods.WeaponModManager;
import com.hbm.render.anim.AnimationEnums.GunAnimation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

public final class ItemGunDrill extends GunItem implements IBatteryItem, IFillableItem {
    public static final String MOTOR = "drill_motor";
    public static final String REACH = "drill_reach";
    public static final String RADIUS = "drill_radius";
    public static final String HARVEST = "drill_harvest";
    public static final String TANK = "drill_tank";
    public static final String BATTERY = "drill_battery";
    public static final String DT = "drill_dt";
    public static final String DR = "drill_dr";

    public record Motor(FluidTypeHBM fuel, boolean electric, long cost, int tank, long battery) {
        public boolean accepts(FluidTypeHBM type) {
            if (electric || type == null) return false;
            if (fuel == com.hbm.inventory.fluid.Fluids.GASOLINE.get()) {
                return type == fuel || type == com.hbm.inventory.fluid.Fluids.GASOLINE_LEADED.get()
                        || type == com.hbm.inventory.fluid.Fluids.COALGAS.get()
                        || type == com.hbm.inventory.fluid.Fluids.COALGAS_LEADED.get();
            }
            if (fuel == com.hbm.inventory.fluid.Fluids.DIESEL.get())
                return type == fuel || type == com.hbm.inventory.fluid.Fluids.DIESEL_CRACK.get() || type == com.hbm.inventory.fluid.Fluids.LIGHTOIL.get();
            if (fuel == com.hbm.inventory.fluid.Fluids.KEROSENE.get())
                return type == fuel || type == com.hbm.inventory.fluid.Fluids.LPG.get();
            if (fuel == com.hbm.inventory.fluid.Fluids.KEROSENE_REFORM.get())
                return type == fuel || type == com.hbm.inventory.fluid.Fluids.REFORMATE.get();
            return type == fuel;
        }
    }

    private final java.util.function.Supplier<Motor> defaultMotor;

    public ItemGunDrill(java.util.function.Supplier<Motor> defaultMotor, GunConfig config) {
        super(WeaponQuality.UTILITY, config);
        this.defaultMotor = defaultMotor;
    }

    public Motor motor(ItemStack stack) {
        Motor base = WeaponModManager.eval(defaultMotor.get(), stack, MOTOR, this, 0);
        int tank = WeaponModManager.eval(base.tank(), stack, TANK, this, 0);
        long battery = WeaponModManager.eval(base.battery(), stack, BATTERY, this, 0);
        return new Motor(base.fuel(), base.electric(), base.cost(), tank, battery);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level level,
            java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        Motor motor = motor(stack);
        if (motor.electric()) {
            tooltip.add(net.minecraft.network.chat.Component.literal(getCharge(stack) + " / " + getMaxCharge(stack) + " HE")
                    .withStyle(net.minecraft.ChatFormatting.AQUA));
        } else {
            FluidTypeHBM stored = DrillPower.fuelType(stack);
            FluidTypeHBM fuel = stored != null ? stored : motor.fuel();
            tooltip.add(net.minecraft.network.chat.Component.literal(fuel.getLocalizedName() + ": " + getFill(stack)
                    + " / " + motor.tank() + " mB").withStyle(net.minecraft.ChatFormatting.GOLD));
        }
    }

    public double reach(ItemStack stack) {
        return WeaponModManager.eval(5D, stack, REACH, this, 0);
    }

    public int radius(ItemStack stack) {
        return WeaponModManager.eval(1, stack, RADIUS, this, 0);
    }

    @Override public boolean isCorrectToolForDrops(ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
        if (!state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)) return false;
        int tier = WeaponModManager.eval(2, stack, HARVEST, this, 0);
        if (state.is(net.minecraft.tags.BlockTags.NEEDS_DIAMOND_TOOL)) return tier >= 3;
        if (state.is(net.minecraft.tags.BlockTags.NEEDS_IRON_TOOL)) return tier >= 2;
        if (state.is(net.minecraft.tags.BlockTags.NEEDS_STONE_TOOL)) return tier >= 1;
        return true;
    }

    public static boolean canOperate(ItemStack stack, LambdaContext ctx) {
        if (!(stack.getItem() instanceof ItemGunDrill drill) || ctx.getPlayer() == null) return false;
        Motor motor = drill.motor(stack);
        return getWear(stack, ctx.configIndex) < ctx.config.getDurability(stack)
                && (motor.electric() || motor.accepts(DrillPower.fuelType(stack)))
                && DrillPower.canConsume(stack, DrillPower.fuelType(stack), motor.cost(), motor.electric());
    }

    public static void operate(ItemStack stack, LambdaContext ctx) {
        if (!(ctx.getPlayer() instanceof ServerPlayer player)
                || player.getMainHandItem() != stack
                || !(stack.getItem() instanceof ItemGunDrill drill)
                || !canOperate(stack, ctx)) return;
        var hit = DrillMining.target(player, drill.reach(stack));
        Motor motor = drill.motor(stack);
        var target = com.hbm.util.EntityDamageUtil.getMouseOver(player, drill.reach(stack));
        if (target instanceof net.minecraft.world.phys.EntityHitResult entityHit
                && (hit.getType() != HitResult.Type.BLOCK || player.getEyePosition().distanceToSqr(entityHit.getLocation())
                    < player.getEyePosition().distanceToSqr(hit.getLocation()))) {
            var entity = entityHit.getEntity();
            if (entity instanceof net.minecraft.world.entity.player.Player victim && !victim.canHarmPlayer(player)) return;
            float damage = ctx.config.getReceivers(stack)[0].getBaseDamage(stack);
            boolean damaged = entity instanceof net.minecraft.world.entity.LivingEntity living
                    ? com.hbm.util.EntityDamageUtil.attackEntityFromNT(living, player.damageSources().playerAttack(player),
                            damage, true, 0.1D, WeaponModManager.eval(2F, stack, DT, drill, 0),
                            WeaponModManager.eval(0.15F, stack, DR, drill, 0))
                    : entity.hurt(player.damageSources().playerAttack(player), damage);
            if (damaged) finishOperation(stack, ctx, player, motor);
            return;
        }
        if (hit.getType() != HitResult.Type.BLOCK) return;
        boolean mined = false;
        for (var pos : DrillMining.targets(hit, player.isShiftKeyDown() ? 0 : drill.radius(stack))) {
            if (!canOperate(stack, ctx)) break;
            if (!player.serverLevel().hasChunkAt(pos)) continue;
            if (!drill.isCorrectToolForDrops(stack, player.level().getBlockState(pos)) || !DrillMining.tryBreak(player, pos, pos.equals(hit.getBlockPos()))) {
                if (pos.equals(hit.getBlockPos())) break;
                continue;
            }
            mined = true;
        }
        if (mined) finishOperation(stack, ctx, player, motor);
    }

    private static void finishOperation(ItemStack stack, LambdaContext ctx, ServerPlayer player, Motor motor) {
        DrillPower.consume(stack, DrillPower.fuelType(stack), motor.cost(), motor.electric());
        setWear(stack, ctx.configIndex, Math.min(getWear(stack, ctx.configIndex) + 1F,
                ctx.config.getDurability(stack)));
        playAnimation(player, stack, GunAnimation.CYCLE, ctx.configIndex);
    }

    @Override public boolean acceptsFluid(FluidTypeHBM type, ItemStack stack) {
        Motor m = motor(stack);
        return m.accepts(type)
                && (DrillPower.fuel(stack) == 0 || DrillPower.fuelType(stack) == type);
    }
    @Override public int tryFill(FluidTypeHBM type, int amount, ItemStack stack) {
        if (!acceptsFluid(type, stack)) return amount;
        Motor m = motor(stack);
        return DrillPower.fill(stack, type, type, amount, m.tank());
    }
    @Override public boolean providesFluid(FluidTypeHBM type, ItemStack stack) { return type != null && DrillPower.fuelType(stack) == type; }
    @Override public int tryEmpty(FluidTypeHBM type, int amount, ItemStack stack) { return DrillPower.drain(stack, type, amount); }
    @Override public FluidTypeHBM getFirstFluidType(ItemStack stack) { return DrillPower.fuelType(stack); }
    @Override public int getFill(ItemStack stack) { return DrillPower.fuel(stack); }
    @Override public boolean isFull(ItemStack stack) { return getFill(stack) >= motor(stack).tank(); }

    @Override public String getChargeTagName() { return "drill_energy"; }
    @Override public long getCharge(ItemStack stack) { return DrillPower.energy(stack); }
    @Override public long getMaxCharge(ItemStack stack) { return motor(stack).battery(); }
    @Override public long getChargeRate() { return 50_000L; }
    @Override public long getDischargeRate() { return 0L; }
    @Override public void setCharge(ItemStack stack, long amount) {
        DrillPower.setEnergy(stack, amount, getMaxCharge(stack));
    }
    @Override public void chargeBattery(ItemStack stack, long amount) {
        if (motor(stack).electric()) DrillPower.charge(stack, amount, getMaxCharge(stack));
    }
    @Override public void dischargeBattery(ItemStack stack, long amount) {
        if (amount > 0) setCharge(stack, getCharge(stack) - Math.min(amount, getCharge(stack)));
    }
}
