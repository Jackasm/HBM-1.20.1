package com.hbm.items.machine;

import com.hbm.inventory.recipes.loader.GenericRecipes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ItemBlueprintFolder extends Item {

    public ItemBlueprintFolder(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        List<String> pools = new ArrayList<>();
        int folderTier = getFolderTier(stack);

        for (String pool : GenericRecipes.blueprintPools.keySet()) {
            if (folderTier == 0 && pool.startsWith(GenericRecipes.POOL_PREFIX_ALT)) {
                pools.add(pool);
            }
            if (folderTier == 1 && pool.startsWith(GenericRecipes.POOL_PREFIX_DISCOVER)) {
                pools.add(pool);
            }
            if (folderTier == 2 && pool.startsWith(GenericRecipes.POOL_PREFIX_SECRET)) {
                pools.add(pool);
            }
        }

        if (pools.isEmpty()) return InteractionResultHolder.fail(stack);

        java.util.Collections.sort(pools);
        String chosen = pools.get(player.getRandom().nextInt(pools.size()));
        // Minecraft writes the returned stack back to the used hand.
        return InteractionResultHolder.success(ItemBlueprints.make(chosen));
    }

    /** Legacy metadata is preserved only when explicitly stored in NBT. */
    public static int getFolderTier(ItemStack stack) {
        if (stack.hasTag() && stack.getTag().contains("folderTier", net.minecraft.nbt.Tag.TAG_INT))
            return Math.max(0, Math.min(2, stack.getTag().getInt("folderTier")));
        if (stack.hasTag() && stack.getTag().contains("Damage", net.minecraft.nbt.Tag.TAG_INT))
            return Math.max(0, Math.min(2, stack.getTag().getInt("Damage")));
        return 0;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        int meta = getFolderTier(stack);
        String key = switch (meta) {
            case 1 -> "blueprint_folder.discover";
            case 2 -> "blueprint_folder.secret";
            default -> "blueprint_folder.alt";
        };
        tooltip.add(Component.translatable(key));
    }
}