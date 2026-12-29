package com.hbm_addons.handler;

import com.hbm.items.ModItems;
import com.hbm.util.RefStrings;
import com.hbm_addons.config.AddonConfig;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/** Фильтруем авторские рецепты только на логическом сервере, не меняя датаген и регистрации. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID)
public final class AddonRecipeFilter {
    private AddonRecipeFilter() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        var server = event.getServer();
        apply(server.getRecipeManager(), server.registryAccess());
    }

    // Forge вызывает событие перед отправкой рецептов клиенту, в том числе при /reload.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        var server = event.getPlayerList().getServer();
        apply(server.getRecipeManager(), server.registryAccess());
    }

    /** Возвращает число исключённых рецептов; при ON не вмешивается в RecipeManager. */
    public static int apply(RecipeManager manager, RegistryAccess registries) {
        if (AddonConfig.enableColoredLighting) return 0;
        Set<Item> coloredLamps = new HashSet<>();
        ModItems.COLORED_LAMP_ITEMS.values().forEach(lamp -> coloredLamps.add(lamp.get()));

        var retained = new ArrayList<Recipe<?>>();
        int removed = 0;
        for (Recipe<?> recipe : manager.getRecipes()) {
            if (recipe.getType() == RecipeType.CRAFTING
                    && RefStrings.MODID.equals(recipe.getId().getNamespace())
                    && coloredLamps.contains(recipe.getResultItem(registries).getItem())) {
                removed++;
            } else {
                retained.add(recipe);
            }
        }
        // Не перестраиваем менеджер повторно при каждом входе игрока.
        if (removed > 0) manager.replaceRecipes(retained);
        return removed;
    }
}
