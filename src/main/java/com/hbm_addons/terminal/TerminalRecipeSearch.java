package com.hbm_addons.terminal;
import java.util.*;
/** Поиск применяется только к уже отфильтрованному сервером снимку. */
public final class TerminalRecipeSearch {
    private TerminalRecipeSearch(){}
    public static List<TerminalRecipe> filter(List<TerminalRecipe> rows,String query,String machine){
        String q=query.strip().toLowerCase(Locale.ROOT);
        return rows.stream().filter(row->machine.isEmpty()||row.machine().equals(machine))
                .filter(row->q.isEmpty()||row.id().toLowerCase(Locale.ROOT).contains(q)||row.title().getString().toLowerCase(Locale.ROOT).contains(q)
                        ||row.outputs().stream().anyMatch(slot->matches(slot,q)))
                .sorted(Comparator.comparing((TerminalRecipe row)->row.title().getString()).thenComparing(TerminalRecipe::id)).toList();
    }
    private static boolean matches(TerminalRecipe.Slot slot,String query){
        if(slot.label().getString().toLowerCase(Locale.ROOT).contains(query))return true;
        return slot.variants().stream().anyMatch(stack->{
            var id=net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
            if(id!=null&&id.toString().toLowerCase(Locale.ROOT).contains(query))return true;
            if(TerminalCatalog.isFluidIcon(stack))return com.hbm.inventory.fluid.Fluids.fromID(stack.getDamageValue()).getName().toLowerCase(Locale.ROOT).contains(query);
            return TerminalCatalog.safeName(stack).getString().toLowerCase(Locale.ROOT).contains(query);
        });
    }
}
