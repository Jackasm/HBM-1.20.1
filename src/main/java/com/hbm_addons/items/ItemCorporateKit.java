package com.hbm_addons.items;

import com.hbm.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Supplier;

/** Корпоративная упаковка самого обычного имущества. Никаких бонусов к предметам. */
public final class ItemCorporateKit extends Item {
    private final Supplier<List<ItemStack>> contents;

    public ItemCorporateKit(Supplier<List<ItemStack>> contents) {
        super(new Item.Properties().stacksTo(1));
        this.contents = contents;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level,
                                                            @NotNull Player player,
                                                            @NotNull InteractionHand hand) {
        ItemStack kit = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(kit, true);

        // Предметы не надеваются автоматически: личная экипировка игрока неприкосновенна.
        contents.get().forEach(stack -> give(player, stack));
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.UNPACK.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        kit.shrink(1);
        return InteractionResultHolder.sidedSuccess(kit, false);
    }

    private static void give(Player player, ItemStack stack) {
        // Forge выдаёт предмет в инвентарь, а при нехватке места выбрасывает рядом.
        ItemHandlerHelper.giveItemToPlayer(player, stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Level level,
                                @NotNull List<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.corporate_kit.prestige")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("item.hbm.corporate_kit.property")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.hbm.corporate_kit.penalty")
                .withStyle(ChatFormatting.RED));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
