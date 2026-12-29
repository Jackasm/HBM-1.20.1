package com.hbm.datagen.recipes.ingredient;

import com.google.gson.JsonObject;
import com.hbm.items.machine.ItemGear;
import com.hbm.items.special.ItemHotDusted;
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

/** Сравнивает подтип, не запрещая пользовательское имя и прочие посторонние NBT. */
public final class VariantIngredient extends AbstractIngredient {
    private final Item item;
    private final int variant;

    public VariantIngredient(Item item, int variant) {
        super(Stream.of(new Ingredient.ItemValue(stack(item, variant))));
        if (variant < 0) throw new IllegalArgumentException("variant < 0");
        this.item = item;
        this.variant = variant;
    }

    public static ItemStack stack(Item item, int variant) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTag().putInt("CustomModelData", variant);
        return stack;
    }

    public static int variant(ItemStack stack) {
        if (stack.getItem() instanceof ItemHotDusted) return ItemHotDusted.getStage(stack);
        if (stack.hasTag() && stack.getTag().contains("CustomModelData"))
            return stack.getTag().getInt("CustomModelData");
        // Совместимость со старой стальной шестернёй, хранившей подтип в Damage.
        return stack.getItem() instanceof ItemGear ? stack.getDamageValue() : 0;
    }

    @Override public boolean test(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(item) && variant(stack) == variant;
    }
    @Override public boolean isSimple() { return false; }
    @Override public IIngredientSerializer<? extends Ingredient> getSerializer() { return Serializer.INSTANCE; }
    @Override public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", "hbm:variant");
        json.addProperty("item", Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item)).toString());
        json.addProperty("variant", variant);
        return json;
    }

    public static final class Serializer implements IIngredientSerializer<VariantIngredient> {
        public static final Serializer INSTANCE = new Serializer();
        @Override public VariantIngredient parse(JsonObject json) {
            ResourceLocation id = ResLocation.parse(json.get("item").getAsString());
            if (!ForgeRegistries.ITEMS.containsKey(id)) throw new IllegalArgumentException("Unknown item " + id);
            return new VariantIngredient(Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(id)), json.get("variant").getAsInt());
        }
        @Override public VariantIngredient parse(FriendlyByteBuf buffer) {
            return new VariantIngredient(Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(buffer.readResourceLocation())), buffer.readVarInt());
        }
        @Override public void write(FriendlyByteBuf buffer, VariantIngredient ingredient) {
            buffer.writeResourceLocation(Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(ingredient.item)));
            buffer.writeVarInt(ingredient.variant);
        }
    }
}
