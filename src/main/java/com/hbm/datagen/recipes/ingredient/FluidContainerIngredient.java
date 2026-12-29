package com.hbm.datagen.recipes.ingredient;

import com.google.gson.JsonObject;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.fluid.ItemFluidContainer;
import com.hbm.util.ResLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.Objects;
import java.util.stream.Stream;

/** Проверяет одновременно вид ёмкости и содержащуюся жидкость. */
public final class FluidContainerIngredient extends AbstractIngredient {
    private final Item item;
    private final FluidTypeHBM fluid;
    public FluidContainerIngredient(Item item, FluidTypeHBM fluid) {
        super(Stream.of(new Ingredient.ItemValue(ItemFluidContainer.createForFluid(item, fluid))));
        if (!(item instanceof ItemFluidContainer)) throw new IllegalArgumentException("Not a fluid container");
        this.item = item; this.fluid = fluid;
    }
    @Override public boolean test(ItemStack stack) { return stack != null && !stack.isEmpty() && stack.is(item) && ItemFluidContainer.getFluidType(stack) == fluid; }
    @Override public boolean isSimple() { return false; }
    @Override public IIngredientSerializer<? extends Ingredient> getSerializer() { return Serializer.INSTANCE; }
    @Override public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", "hbm:fluid_container");
        json.addProperty("item", Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item)).toString());
        json.addProperty("fluid", fluid.getName());
        return json;
    }
    public static final class Serializer implements IIngredientSerializer<FluidContainerIngredient> {
        public static final Serializer INSTANCE = new Serializer();
        @Override public FluidContainerIngredient parse(JsonObject json) {
            ResourceLocation id = ResLocation.parse(json.get("item").getAsString());
            String fluidName = json.get("fluid").getAsString();
            FluidTypeHBM fluid = Fluids.fromName(fluidName);
            if (!ForgeRegistries.ITEMS.containsKey(id) || fluid == Fluids.NONE.get()) throw new IllegalArgumentException("Unknown container or fluid");
            return new FluidContainerIngredient(Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(id)), fluid);
        }
        @Override public FluidContainerIngredient parse(FriendlyByteBuf buffer) {
            JsonObject json = new JsonObject();
            json.addProperty("item", buffer.readResourceLocation().toString()); json.addProperty("fluid", buffer.readUtf());
            return parse(json);
        }
        @Override public void write(FriendlyByteBuf buffer, FluidContainerIngredient ingredient) {
            buffer.writeResourceLocation(Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(ingredient.item)));
            buffer.writeUtf(ingredient.fluid.getName());
        }
    }
}
