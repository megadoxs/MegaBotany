package io.github.megadoxs.megabotany.common.crafting.recipe;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.crafting.CraftingHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class SpiritTradeRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final NonNullList<Ingredient> inputs;
    private final ImmutableList<ItemStack> pureOutputs;
    private final ImmutableList<ItemStack> impureOutputs;

    public SpiritTradeRecipe(ResourceLocation id, ItemStack[] pureOutputs, ItemStack[] impureOutputs, Ingredient... inputs) {
        this.id = id;
        this.pureOutputs = ImmutableList.copyOf(pureOutputs);
        this.impureOutputs = ImmutableList.copyOf(impureOutputs);
        this.inputs = NonNullList.create();
        this.inputs.addAll(Arrays.asList(inputs));
    }

    @Override
    public boolean matches(Container container, Level level) {
        List<Ingredient> inputsMissing = new ArrayList<>(inputs);
        List<ItemStack> stacksToRemove = new ArrayList<>();

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (inputsMissing.isEmpty()) {
                break;
            }

            int stackIndex = -1;

            for (int j = 0; j < inputsMissing.size(); j++) {
                Ingredient ingr = inputsMissing.get(j);
                if (ingr.test(stack)) {
                    if (!stacksToRemove.contains(stack)) {
                        stacksToRemove.add(stack);
                    }
                    stackIndex = j;
                    break;
                }
            }

            if (stackIndex != -1) {
                inputsMissing.remove(stackIndex);
            }
        }

        return inputsMissing.isEmpty();
    }

    public List<ItemStack> getOutputs(float purity) {
        return Math.random() * 100 < purity ? pureOutputs : impureOutputs;
    }

    public List<ItemStack> getOutputs() {
        return Stream.concat(pureOutputs.stream(), impureOutputs.stream()).toList();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return inputs;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack assemble(Container pContainer, RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SpiritTradeRecipe.Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return SpiritTradeRecipe.Type.INSTANCE;
    }

    public static class Type implements RecipeType<SpiritTradeRecipe> {
        public static final SpiritTradeRecipe.Type INSTANCE = new SpiritTradeRecipe.Type();
    }

    public static class Serializer implements RecipeSerializer<SpiritTradeRecipe> {
        public static final SpiritTradeRecipe.Serializer INSTANCE = new SpiritTradeRecipe.Serializer();

        @Override
        public SpiritTradeRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonElement pureOutput = json.get("pure_output");
            JsonElement impureOutput = json.get("impure_output");
            List<ItemStack> pureOutputStacks = new ArrayList<>();
            List<ItemStack> impureOutputStacks = new ArrayList<>();
            if (pureOutput.isJsonArray()) {
                for (JsonElement e : pureOutput.getAsJsonArray()) {
                    JsonObject o = GsonHelper.convertToJsonObject(e, "pure output stack");
                    pureOutputStacks.add(CraftingHelper.getItemStack(o, true, false));
                }
            } else {
                JsonObject o = GsonHelper.convertToJsonObject(pureOutput, "pure output stack");
                pureOutputStacks.add(CraftingHelper.getItemStack(o, true, false));
            }

            if (impureOutput.isJsonArray()) {
                for (JsonElement e : impureOutput.getAsJsonArray()) {
                    JsonObject o = GsonHelper.convertToJsonObject(e, "impure output stack");
                    impureOutputStacks.add(CraftingHelper.getItemStack(o, true, false));
                }
            } else {
                JsonObject o = GsonHelper.convertToJsonObject(impureOutput, "impure output stack");
                impureOutputStacks.add(CraftingHelper.getItemStack(o, true, false));
            }

            List<Ingredient> inputs = new ArrayList<>();
            for (JsonElement e : GsonHelper.getAsJsonArray(json, "ingredients")) {
                Ingredient ing = Ingredient.fromJson(e);
                if (!ing.isEmpty()) {
                    inputs.add(ing);
                }
            }

            return new SpiritTradeRecipe(id, pureOutputStacks.toArray(new ItemStack[0]), impureOutputStacks.toArray(new ItemStack[0]), inputs.toArray(new Ingredient[0]));
        }

        @Override
        public @Nullable SpiritTradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient[] inputs = new Ingredient[buf.readVarInt()];
            for (int i = 0; i < inputs.length; i++) {
                inputs[i] = Ingredient.fromNetwork(buf);
            }
            ItemStack[] pureOutputs = new ItemStack[buf.readVarInt()];
            for (int i = 0; i < pureOutputs.length; i++) {
                pureOutputs[i] = buf.readItem();
            }
            ItemStack[] impureOutputs = new ItemStack[buf.readVarInt()];
            for (int i = 0; i < impureOutputs.length; i++) {
                impureOutputs[i] = buf.readItem();
            }
            return new SpiritTradeRecipe(id, pureOutputs, impureOutputs, inputs);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, SpiritTradeRecipe recipe) {
            buf.writeVarInt(recipe.getIngredients().size());
            for (Ingredient input : recipe.getIngredients()) {
                input.toNetwork(buf);
            }
            buf.writeVarInt(recipe.pureOutputs.size());
            for (ItemStack output : recipe.pureOutputs) {
                buf.writeItem(output);
            }
            buf.writeVarInt(recipe.impureOutputs.size());
            for (ItemStack output : recipe.impureOutputs) {
                buf.writeItem(output);
            }
        }
    }
}
