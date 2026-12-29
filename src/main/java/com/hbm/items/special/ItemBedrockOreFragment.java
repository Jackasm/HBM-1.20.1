package com.hbm.items.special;

import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ISmeltableMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A bedrock ore fragment carries its material ID in NBT.
 * One fragment contains one FRAGMENT unit (8 material quanta).
 */
public class ItemBedrockOreFragment extends Item implements ISmeltableMaterial {

    public ItemBedrockOreFragment(Properties properties) {
        super(properties);
    }

    @Nullable
    private static NTMMaterial getMaterial(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()
                || !stack.getTag().contains("material", net.minecraft.nbt.Tag.TAG_INT)) {
            return null;
        }
        return Mats.matById.get(stack.getTag().getInt("material"));
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        NTMMaterial material = getMaterial(stack);
        if (material == null) {
            return Component.translatable(this.getDescriptionId(stack));
        }
        return Component.translatable(this.getDescriptionId(stack),
                Component.translatable(material.getUnlocalizedName()));
    }

    @Override
    public MaterialStack getMaterialStack(ItemStack stack) {
        NTMMaterial material = getMaterial(stack);
        if (material == null) return null;
        // Mats.getSmeltingMaterialsFromItem applies smeltsInto/convIn/convOut
        // after this method. Returning the original material avoids double conversion.
        return new MaterialStack(material, MaterialShapes.FRAGMENT.q(1));
    }
}
