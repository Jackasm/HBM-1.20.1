package com.hbm.hazard.transformer;

import com.hbm.blocks.generic.BlockStorageCrate;
import com.hbm.blocks.generic.MassStorage;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.items.tool.ItemContainmentBox;
import com.hbm.items.tool.ItemToolBox;
import com.hbm.util.BobMathUtil;
import com.hbm.util.ItemStackUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ContainmentBoxRadiation extends HazardTransformerBase {
    @Override
    public void transformPre(ItemStack stack, List<HazardEntry> entries) {}

    @Override
    public void transformPost(ItemStack stack, List<HazardEntry> entries) {
        if (!stack.hasTag()) return;
        boolean shielded = stack.getItem() instanceof ItemContainmentBox;
        float radiation = 0;
        if (stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof BlockStorageCrate) {
            CompoundTag tag = stack.getTag();
            CompoundTag contents = tag.getCompound("crate_items");
            for (int i = 0; i < 104; i++) {
                String key = "slot" + i;
                if (contents.contains(key, 10)) {
                    ItemStack item = ItemStack.of(contents.getCompound(key));
                    radiation += radiationOf(item);
                }
            }
            if (blockItem.getBlock() instanceof MassStorage storage) {
                ItemStack filter = ItemStack.of(tag.getCompound("filter"));
                int stock = Math.max(0, Math.min(storage.capacity, tag.getInt("stock")));
                if (!filter.isEmpty() && stock > 0) {
                    radiation += HazardSystem.getHazardLevelFromStack(filter, HazardRegistry.RADIATION) * stock;
                }
            }
        } else if (shielded || stack.getItem() instanceof ItemToolBox) {
            ItemStack[] contents = ItemStackUtil.readStacksFromNBT(stack, shielded ? ItemContainmentBox.SLOTS : 24);
            if (contents == null) return;
            for (ItemStack item : contents) {
                if (shielded && item != null && item.getItem() instanceof ItemContainmentBox) continue;
                radiation += radiationOf(item);
            }
        } else {
            return;
        }
        if (radiation > 0) {
            entries.add(new HazardEntry(HazardRegistry.RADIATION,
                    shielded ? (float) BobMathUtil.squirt(radiation) : radiation));
        }
    }

    private static float radiationOf(ItemStack item) {
        if (item == null || item.isEmpty()) return 0;
        return HazardSystem.getHazardLevelFromStack(item, HazardRegistry.RADIATION) * item.getCount();
    }
}
