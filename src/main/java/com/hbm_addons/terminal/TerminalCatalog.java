package com.hbm_addons.terminal;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.recipes.*;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.loader.*;
import com.hbm.items.machine.ItemFluidIcon;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** Серверный каталог из действующих источников рецептов, а не из JEI или списка результатов. */
public final class TerminalCatalog {
    private TerminalCatalog() {}
    public static Component machineName(String type){return Component.translatable("hbm.terminal.machine."+type.toLowerCase(Locale.ROOT));}

    /** Витрина повествования: только конструкции из уже выданных заданий. Производственные знания остаются отдельными. */
    public static List<TerminalRecipe> storyMachines(ServerPlayer player,TerminalWorldData.Profile profile){
        if(!TerminalService.enabled()||!TerminalService.installed(player))return List.of();
        var targets=com.hbm_addons.quests.HBMQuests.getAllQuests().stream()
                .filter(q->com.hbm_addons.quests.QuestManager.hasActiveQuest(player,q.getId())
                        ||com.hbm_addons.quests.QuestManager.hasCompletedQuest(player,q.getId()))
                .flatMap(q->q.getCraftTargets().stream()).filter(s->s.getItem() instanceof BlockItem).toList();
        return known(player,profile).stream().filter(row->row.outputs().stream().anyMatch(slot->slot.variants().stream()
                .anyMatch(output->targets.stream().anyMatch(target->target.hasTag()
                        ?ItemStack.isSameItemSameTags(target,output):output.is(target.getItem()))))).toList();
    }

    public static List<TerminalRecipe> known(ServerPlayer player,TerminalWorldData.Profile profile){
        Map<String,TerminalRecipe> rows=new TreeMap<>();
        for(RecipeType type:RecipeType.values()) {
            if(!profile.mastered.contains(type.name()))continue;
            for(Object raw:type.getRecipes()) {
                if(raw instanceof BlastFurnaceRecipes.BlastFurnaceRecipe blast && BlastFurnaceRecipes.isRecipeHidden(blast.output()))continue;
                // Пул чертежа не открывается одним лишь освоением машины.
                if(raw instanceof GenericRecipe generic && generic.isPooled()) {
                    String id="hbm:"+type.name().toLowerCase(Locale.ROOT)+"/"+generic.getInternalName();
                    boolean blueprint=java.util.stream.Stream.concat(player.getInventory().items.stream(),player.getInventory().offhand.stream())
                            .map(com.hbm.items.machine.ItemBlueprints::grabPool).filter(Objects::nonNull).anyMatch(generic::isPartOfPool);
                    if(!blueprint&&!profile.knownRecipes.contains(id))continue;
                }
                TerminalRecipe row=adapt(type.name(),raw);
                if(row!=null){profile.knownRecipes.add(row.id());rows.put(row.id(),row);}
            }
        }
        // Обычный крафт использует персональную серверную книгу рецептов, без открытия всего верстака.
        for(var raw:player.serverLevel().getRecipeManager().getRecipes()) {
            if(!raw.getId().getNamespace().equals("hbm"))continue;
            boolean crafting=raw.getType()==net.minecraft.world.item.crafting.RecipeType.CRAFTING;
            boolean smelting=raw.getType()==net.minecraft.world.item.crafting.RecipeType.SMELTING;
            if(!(crafting && player.getRecipeBook().contains(raw) || smelting && profile.mastered.contains("SMELTING")))continue;
            Builder b=new Builder(crafting?"CRAFTING":"SMELTING");
            if(raw instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped){
                b.gridWidth=3;b.gridHeight=3;
                for(int i=0;i<shaped.getIngredients().size();i++){
                    var ingredient=shaped.getIngredients().get(i);
                    if(!ingredient.isEmpty()){
                        b.cells.add(i/shaped.getWidth()*3+i%shaped.getWidth());b.input(ingredient);
                    }
                }
            }else{
                raw.getIngredients().forEach(b::input);
                if(crafting)b.notes.add(Component.translatable("hbm.terminal.shapeless"));
            }
            b.output(raw.getResultItem(player.level().registryAccess()));
            TerminalRecipe row=b.finish(raw.getId().toString());
            if(row!=null){profile.knownRecipes.add(row.id());rows.put(row.id(),row);}
        }
        return List.copyOf(rows.values());
    }

    /** Адаптер форматов рецептов; набор самих рецептов приходит из RecipeType. */
    public static TerminalRecipe adapt(String machine,Object raw){
        Builder b=new Builder(machine);String id=null;
        if(raw instanceof GenericRecipe r){
            if(r.inputItem!=null)for(var x:r.inputItem)b.input(x);
            if(r.inputFluid!=null)for(var x:r.inputFluid)b.input(x);
            if(r.outputItem!=null)for(var x:r.outputItem){
                b.outputVariants(Arrays.asList(x.getAllPossibilities()));
                if(x instanceof GenericRecipes.ChanceOutput chance && chance.chance<1)b.notes.add(Component.translatable("hbm.terminal.chance",chance.chance*100));
            }
            if(r.outputFluid!=null)for(var x:r.outputFluid)b.output(x);
            b.notes.add(Component.translatable("hbm.terminal.process",r.duration,r.power));
            id="hbm:"+machine.toLowerCase(Locale.ROOT)+"/"+r.getInternalName();
            if(r.customLocalization)b.title=Component.translatable(r.getInternalName());
        } else if(raw instanceof AnvilRecipes.AnvilSmithingRecipe r){
            b.input(r.left);b.input(r.right);b.output(r.getSimpleOutput());b.notes.add(Component.translatable("hbm.terminal.tier",r.getTier()));
        } else if(raw instanceof AnvilRecipes.AnvilConstructionRecipe r){
            r.input.forEach(b::input);r.output.forEach(x->{b.output(x.getStack());if(x.getChance()<1)b.notes.add(Component.translatable("hbm.terminal.chance",x.getChance()*100));});
            b.notes.add(Component.translatable("hbm.terminal.tier",r.tierLower+".."+r.tierUpper));
        } else if(raw instanceof PressRecipes.PressRecipeWrapper r){
            b.input(r.getInput());
            List<ItemStack> stamps=ForgeRegistries.ITEMS.getValues().stream().filter(item->item instanceof com.hbm.items.machine.ItemStamp)
                    .map(ItemStack::new).filter(stack->PressRecipes.getStampTypePublic(stack)==r.getStampType()).toList();
            if(!stamps.isEmpty())b.in.add(new TerminalRecipe.Slot(stamps,Component.translatable("hbm.terminal.stamp",r.getStampType().name()),true));
            b.output(r.getOutput());b.notes.add(Component.translatable("hbm.terminal.stamp",r.getStampType().name()));
        } else if(raw instanceof BlastFurnaceRecipes.BlastFurnaceRecipe r){
            b.input(r.input1(),r.count1());b.input(r.input2(),r.count2());b.output(r.output());b.output(r.byproduct());
            b.notes.add(Component.translatable("hbm.terminal.process",r.duration(),0));
        } else if(raw instanceof CombinationRecipes.CombinationRecipeWrapper r){b.input(r.getInput());b.output(r.getOutputItem());b.output(r.getOutputFluid());
        } else if(raw instanceof RotaryFurnaceRecipes.RotaryFurnaceRecipe r){b.input(r.ingredients);b.input(r.fluid);b.output(r.output);b.notes.add(Component.translatable("hbm.terminal.rotary",r.duration,r.steam));
        } else if(raw instanceof CrucibleRecipes.CrucibleRecipe r){for(var x:r.input)b.input(x);for(var x:r.output)b.output(x);
        } else if(raw instanceof SolderingRecipes.SolderingRecipe r){b.input(r.pcb);b.input(r.solder);b.input(r.toppings);b.input(r.fluid);b.output(r.output);b.notes.add(Component.translatable("hbm.terminal.process",r.duration,r.consumption));
        } else if(raw instanceof ArcWelderRecipes.ArcWelderRecipe r){b.input(r.ingredients);b.input(r.fluid);b.output(r.output);b.notes.add(Component.translatable("hbm.terminal.process",r.duration,r.consumption));
        } else if(raw instanceof GasCentrifugeRecipeWrapper r){b.input(r.getInputFluid());r.getOutputs().forEach(b::output);b.notes.add(Component.translatable("hbm.terminal.speed",r.getSpeed()));
        } else if(raw instanceof CentrifugeRecipes.CentrifugeRecipeWrapper r){b.input(r.getInput());r.getOutputs().forEach(b::output);
        } else if(raw instanceof AmmoPressRecipes.AmmoPressRecipe r){b.input(r.input);b.output(r.output);
        } else if(raw instanceof Map.Entry<?,?> entry && entry.getValue() instanceof CrystallizerRecipes.CrystallizerRecipe r){
            b.input(entry.getKey(),r.itemAmount);b.input(new FluidStackHBM(r.acid,r.acidAmount));b.output(r.output);b.notes.add(Component.translatable("hbm.terminal.process",r.duration,0));
        } else if(raw instanceof Map.Entry<?,?> entry && entry.getValue() instanceof CompressorRecipes.CompressorRecipe r){
            var pair=(com.hbm.util.Tuple.Pair<?,?>)entry.getKey();
            b.input(new FluidStackHBM((com.hbm.inventory.fluid.FluidTypeHBM)pair.key(),r.inputAmount(),(Integer)pair.value()));b.output(r.output());b.notes.add(Component.translatable("hbm.terminal.process",r.duration(),0));
        } else if(raw instanceof IRecipeDisplay r){r.getDisplayIngredients().forEach(b::input);r.getDisplayOutputs().forEach(b::output);}
        else return null;
        return b.finish(id);
    }

    private static final class Builder {
        final String machine;final List<TerminalRecipe.Slot> in=new ArrayList<>(),out=new ArrayList<>();final List<Component> notes=new ArrayList<>();Component title;boolean invalid;
        int gridWidth,gridHeight;final List<Integer> cells=new ArrayList<>();
        Builder(String machine){this.machine=machine;}
        void input(Object object){input(object,0);}
        void input(Object object,int amount){
            if(object==null||object instanceof Ingredient ingredient&&ingredient.isEmpty())return;
            if(object instanceof Object[] array){for(var x:array)input(x);return;}
            TerminalRecipe.Slot slot=slot(object,amount);if(slot!=null)in.add(slot);else invalid=true;
        }
        void output(Object object){if(object!=null){var slot=slot(object,0);if(slot!=null)out.add(slot);}}
        void outputVariants(List<ItemStack> stacks){var filtered=stacks.stream().filter(x->x!=null&&!x.isEmpty()).map(ItemStack::copy).toList();if(!filtered.isEmpty())out.add(new TerminalRecipe.Slot(filtered,safeName(filtered.get(0))));}
        TerminalRecipe finish(String id){
            if(invalid || in.isEmpty() || out.isEmpty())return null;
            if(title==null)title=out.get(0).label();
            if(id==null){
                var tag=new TerminalRecipe("",machine,title,List.copyOf(in),List.copyOf(out),List.copyOf(notes)).save();
                try{id="hbm:"+machine.toLowerCase(Locale.ROOT)+"/"+HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(tag.toString().getBytes(StandardCharsets.UTF_8)));}
                catch(java.security.NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
            }
            return new TerminalRecipe(id,machine,title,List.copyOf(in),List.copyOf(out),List.copyOf(notes),gridWidth,gridHeight,List.copyOf(cells));
        }
    }

    public static boolean isFluidIcon(ItemStack stack){return stack.is(com.hbm.items.ModItems.FLUID_ICON.get());}
    public static Component safeName(ItemStack stack){
        if(isFluidIcon(stack)){var fluid=com.hbm.inventory.fluid.Fluids.fromID(stack.getDamageValue());return fluid.getDescription();}
        return stack.getHoverName();
    }
    @SuppressWarnings("unchecked")
    private static TerminalRecipe.Slot slot(Object object,int amount){
        List<ItemStack> variants=new ArrayList<>();Component label=null;
        if(object instanceof FluidStackHBM fluid){variants.add(ItemFluidIcon.make(fluid));label=Component.translatable("hbm.terminal.fluid",fluid.type.getDescription(),fluid.fill,fluid.pressure);}
        else if(object instanceof MaterialStack material){variants.add(RecipeDisplayUtil.getStackFromMaterial(material));label=Component.literal(material.material.names[0]+": "+material.amount+" mB");}
        else if(object instanceof com.hbm.inventory.recipes.common.TagStack tagged)return slot(tagged.tag,tagged.getStackSize());
        else if(object instanceof AStack stack){variants.addAll(stack.extractForNEI());for(var s:variants)s.setCount(stack.getStackSize());}
        else if(object instanceof Ingredient ingredient)variants.addAll(Arrays.asList(ingredient.getItems()));
        else if(object instanceof ItemStack stack)variants.add(stack.copy());
        else if(object instanceof Item item)variants.add(new ItemStack(item));
        else if(object instanceof Block block)variants.add(new ItemStack(block));
        else if(object instanceof ResourceLocation key){var item=ForgeRegistries.ITEMS.getValue(key);if(item!=null)variants.add(new ItemStack(item));}
        else if(object instanceof TagKey<?> tag){
            for(Item item:Objects.requireNonNull(ForgeRegistries.ITEMS.tags()).getTag((TagKey<Item>)tag)){
                if(item instanceof com.hbm.items.ItemEnumMulti<?> multi){for(Object value:multi.theEnum.getEnumConstants()){var stack=new ItemStack(item);stack.getOrCreateTag().putInt("CustomModelData",((Enum<?>)value).ordinal());variants.add(stack);}}
                else variants.add(new ItemStack(item));
            }
        }
        variants=variants.stream().filter(x->!x.isEmpty()).map(ItemStack::copy).sorted(Comparator.comparing(x->x.save(new CompoundTag()).toString())).toList();
        if(variants.isEmpty())return null;
        if(amount>0)variants.forEach(stack->stack.setCount(amount));
        if(label==null&&isFluidIcon(variants.get(0))){
            var icon=variants.get(0);var fluid=com.hbm.inventory.fluid.Fluids.fromID(icon.getDamageValue());
            label=Component.translatable("hbm.terminal.fluid",fluid.getDescription(),ItemFluidIcon.getQuantity(icon),ItemFluidIcon.getPressure(icon));
        }
        boolean exact=label!=null;
        if(label==null)label=safeName(variants.get(0));
        return new TerminalRecipe.Slot(variants,label,exact);
    }
}
