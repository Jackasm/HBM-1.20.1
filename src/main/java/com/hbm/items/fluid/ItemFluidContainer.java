package com.hbm.items.fluid;

import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class ItemFluidContainer extends Item {

    private final int capacity;

    public ItemFluidContainer(Properties properties, int capacity) {
        super(properties);
        this.capacity = capacity;
    }

    public int getCapacity() { return capacity; }

    /** Containers that may be placed in a machine's gas output slot. */
    public static boolean acceptsGasContainerSlot(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof ItemGasTank
                || item == com.hbm.items.ModItems.FLUID_TANK.get()
                || item == com.hbm.items.ModItems.FLUID_TANK_LEAD.get()
                || item == com.hbm.items.ModItems.FLUID_BARREL.get();
    }

    public static FluidTypeHBM getFluidType(ItemStack stack) {
        return FluidContainerHelper.getFluid(stack);
    }

    public static void setFluidType(ItemStack stack, FluidTypeHBM fluid) {
        FluidContainerHelper.setFluid(stack, fluid);
    }

    public static boolean isEmpty(ItemStack stack) {
        return FluidContainerHelper.isEmpty(stack);
    }

    public static int getFluidColor(ItemStack stack) {
        FluidTypeHBM fluid = getFluidType(stack);
        return fluid != Fluids.NONE.get() ? fluid.getColor() : 0x888888;
    }

    public static ItemStack createEmpty(Item containerItem) {
        return FluidContainerHelper.createEmpty(containerItem);
    }

    public static ItemStack createForFluid(Item containerItem, FluidTypeHBM fluid) {
        return FluidContainerHelper.createFilled(containerItem, fluid);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        // Старые пустые контейнеры приводим к тому же NBT, что и результат крафта.
        if (!level.isClientSide && stack.hasTag()
                && Fluids.NONE.get().getName().equals(stack.getTag().getString(FluidContainerHelper.FLUID_KEY))) {
            setFluidType(stack, Fluids.NONE.get());
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        FluidTypeHBM fluid = getFluidType(stack);
        tooltip.add(Component.translatable("item.hbm.fluid_container_capacity", capacity));

            if (fluid.isHot()) {
                tooltip.add(Component.translatable("hbm.text.temperature", fluid.getTemperature()));
            }
            if (fluid.isFlammable()) {
                tooltip.add(Component.translatable("hbm.text.flammable"));
            }
            if (fluid.isCorrosive()) {
                tooltip.add(Component.translatable("hbm.text.corrosive"));
            }
            if (fluid.isRadioactive()) {
                tooltip.add(Component.translatable("hbm.text.radioactive"));
            }

    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        FluidTypeHBM fluid = getFluidType(stack);
        String baseKey = this.getDescriptionId();
        return Component.translatable(baseKey, fluid.getLocalizedName());
    }
}