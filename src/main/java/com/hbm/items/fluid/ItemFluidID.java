package com.hbm.items.fluid;

import com.hbm.blocks.network.FluidDuctBase;
import com.hbm.inventory.container.ContainerFluidIdentifier;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemFluidID extends Item implements IItemFluidIdentifier {

    public ItemFluidID(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player,
                                                           @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);

        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                    (id, inventory, owner) -> new ContainerFluidIdentifier(id, owner, hand),
                    Component.translatable("gui.hbm.fluid_identifier.title")), buffer -> buffer.writeEnum(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        var state = context.getLevel().getBlockState(context.getClickedPos());
        if (!(state.getBlock() instanceof FluidDuctBase)) return InteractionResult.PASS;

        var hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        return state.use(context.getLevel(), player, context.getHand(), hit);
    }

    @Override
    public FluidTypeHBM getType(Level world, BlockPos pos, ItemStack stack) {
        return getFluidType(stack);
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
        return FluidContainerHelper.getFluidColor(stack);
    }

    public static ItemStack createForFluid(FluidTypeHBM fluid) {
        return FluidContainerHelper.createFilled(ModItems.FLUID_IDENTIFIER.get(), fluid);
    }

    public static ItemStack createEmpty() {
        return FluidContainerHelper.createEmpty(ModItems.FLUID_IDENTIFIER.get());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        FluidTypeHBM fluid = getFluidType(stack);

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

        // Проверяем зажат ли Shift
        boolean shiftDown = Screen.hasShiftDown();

        if (shiftDown) {
            // Полная информация
            tooltip.add(Component.literal("§7" + Component.translatable("item.hbm.fluid_identifier.info").getString()));
        } else {
            // Краткая подсказка
            tooltip.add(Component.literal("§6§o" + Component.translatable("item.hbm.fluid_identifier.hint").getString()));
        }
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        FluidTypeHBM fluid = getFluidType(stack);
            return Component.translatable("item.hbm.fluid_identifier", fluid.getLocalizedName());
    }
}