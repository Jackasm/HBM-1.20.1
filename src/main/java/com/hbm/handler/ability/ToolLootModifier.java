package com.hbm.handler.ability;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemToolAbility;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public final class ToolLootModifier extends LootModifier {
    public static final Codec<ToolLootModifier> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, ToolLootModifier::new));
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "hbm");
    static { SERIALIZERS.register("tool_abilities", () -> CODEC); }

    public ToolLootModifier(LootItemCondition[] conditions) { super(conditions); }

    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC; }

    @Override protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        var state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        var stack = context.getParamOrNull(LootContextParams.TOOL);
        if (state == null || stack == null || !(stack.getItem() instanceof ItemToolAbility tool)
                || !(context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Player)
                || !tool.canOperate(stack)) return loot;

        var ability = tool.getConfiguration(stack).getActivePreset().harvestAbility;
        if (!ability.isAllowed()) return loot;
        var result = new ObjectArrayList<ItemStack>();
        ItemStack input = new ItemStack(state.getBlock());
        if (ability == IToolHarvestAbility.SMELTER) {
            for (ItemStack drop : loot) {
                var container = new SimpleContainer(drop.copy());
                var recipe = context.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMELTING, container, context.getLevel());
                ItemStack output = recipe.map(r -> r.assemble(container, context.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
                if (output.isEmpty()) result.add(drop);
                else addCopies(result, output, (long) output.getCount() * drop.getCount());
            }
            return result;
        }
        if (input.isEmpty()) return loot;
        if (ability == IToolHarvestAbility.SHREDDER) {
            ItemStack output = ShredderRecipes.getShredderResult(input);
            if (output != null && !output.isEmpty() && !output.is(ModItems.SCRAP.get())) result.add(output.copy());
        } else if (ability == IToolHarvestAbility.CENTRIFUGE) {
            ItemStack[] outputs = CentrifugeRecipes.getOutput(input);
            if (outputs != null) for (ItemStack output : outputs) {
                if (output != null && !output.isEmpty()) result.add(output.copy());
            }
        } else if (ability == IToolHarvestAbility.CRYSTALLIZER) {
            var recipe = CrystallizerRecipes.getOutput(input, Fluids.PEROXIDE.get());
            if (recipe != null && !recipe.output.isEmpty()) result.add(recipe.output.copy());
        } else if (ability == IToolHarvestAbility.MERCURY) {
            int count = 0;
            if (state.is(Blocks.REDSTONE_ORE) || state.is(Blocks.DEEPSLATE_REDSTONE_ORE)) count = context.getRandom().nextInt(5) + 4;
            else if (state.is(Blocks.REDSTONE_BLOCK)) count = context.getRandom().nextInt(7) + 8;
            if (count > 0) result.add(new ItemStack(ModItems.NUGGET_MERCURY.get(), count));
        }
        return result.isEmpty() ? loot : result;
    }

    private static void addCopies(ObjectArrayList<ItemStack> result, ItemStack template, long count) {
        while (count > 0) {
            int amount = (int) Math.min(count, template.getMaxStackSize());
            ItemStack copy = template.copy();
            copy.setCount(amount);
            result.add(copy);
            count -= amount;
        }
    }
}
