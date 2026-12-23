package appeng.recipes.game;

import java.util.Objects;

import javax.annotation.Nullable;

import com.google.gson.JsonObject;

import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import appeng.core.AppEng;

/**
 * Allows swapping out the storage component of a cell without having to empty it first.
 */
public class StorageCellUpgradeRecipe extends CustomRecipe {
    public static final ResourceLocation SERIALIZER_ID = AppEng.makeId("storage_cell_upgrade");
    public static final RecipeSerializer<StorageCellUpgradeRecipe> SERIALIZER = new Serializer();

    private final Item inputCell;
    private final Item inputComponent;
    private final Item resultCell;
    private final Item resultComponent;

    public StorageCellUpgradeRecipe(ResourceLocation id, Item inputCell, Item inputComponent, Item resultCell,
            Item resultComponent) {
        super(id);
        this.inputCell = inputCell;
        this.inputComponent = inputComponent;
        this.resultCell = resultCell;
        this.resultComponent = resultComponent;
    }

    public Item getInputCell() {
        return inputCell;
    }

    public Item getInputComponent() {
        return inputComponent;
    }

    public Item getResultCell() {
        return resultCell;
    }

    public Item getResultComponent() {
        return resultComponent;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, Ingredient.of(inputCell), Ingredient.of(inputComponent));
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        var cellsFound = 0;
        var componentsFound = 0;

        for (int i = 0; i < container.getContainerSize(); i++) {
            var stack = container.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.is(inputCell)) {
                    // Also bail out if somehow someone managed to stack cells (since we replace it with a component)
                    cellsFound += stack.getCount();
                } else if (stack.is(inputComponent)) {
                    componentsFound++;
                } else {
                    return false;
                }

                if (cellsFound > 1 || componentsFound > 1) {
                    return false;
                }
            }
        }

        return cellsFound == 1 && componentsFound == 1;
    }

    @Override
    public ItemStack getResultItem() {
        return new ItemStack(resultCell);
    }

    @Override
    public ItemStack assemble(CraftingContainer container) {
        ItemStack foundCell = ItemStack.EMPTY;
        var componentsFound = 0;

        for (int i = 0; i < container.getContainerSize(); i++) {
            var stack = container.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.is(inputCell)) {
                    if (stack.getCount() > 1 || !foundCell.isEmpty()) {
                        return ItemStack.EMPTY; // More than one cell found
                    }
                    foundCell = stack;
                } else if (stack.is(inputComponent)) {
                    if (++componentsFound > 1) {
                        return ItemStack.EMPTY; // More than one component found
                    }
                } else {
                    return ItemStack.EMPTY; // Other item found
                }
            }
        }

        if (foundCell.isEmpty() || componentsFound == 0) {
            return ItemStack.EMPTY;
        } else {
            var result = new ItemStack(resultCell);
            var oldTag = foundCell.getTag();
            if (oldTag != null) {
                result.setTag(oldTag.copy());
            }
            return result;
        }
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer inv) {
        var remainder = NonNullList.withSize(inv.getContainerSize(), ItemStack.EMPTY);

        for (int i = 0; i < remainder.size(); ++i) {
            var stack = inv.getItem(i);
            if (stack.is(inputCell)) {
                // We replace the cell with the component since it is unstackable and forced to be in match
                remainder.set(i, new ItemStack(resultComponent));
            } else {
                remainder.set(i, stack.getCraftingRemainingItem());
            }
        }

        return remainder;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    private static class Serializer implements RecipeSerializer<StorageCellUpgradeRecipe> {
        @Override
        public StorageCellUpgradeRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            return new StorageCellUpgradeRecipe(
                    recipeId,
                    GsonHelper.getAsItem(json, "input_cell"),
                    GsonHelper.getAsItem(json, "input_component"),
                    GsonHelper.getAsItem(json, "result_cell"),
                    GsonHelper.getAsItem(json, "result_component"));
        }

        @Override
        public StorageCellUpgradeRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            var inputCell = Objects.requireNonNull(buffer.readById(Registry.ITEM));
            var inputComponent = Objects.requireNonNull(buffer.readById(Registry.ITEM));
            var resultCell = Objects.requireNonNull(buffer.readById(Registry.ITEM));
            var resultComponent = Objects.requireNonNull(buffer.readById(Registry.ITEM));

            return new StorageCellUpgradeRecipe(
                    recipeId,
                    inputCell,
                    inputComponent,
                    resultCell,
                    resultComponent);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, StorageCellUpgradeRecipe recipe) {
            buffer.writeId(Registry.ITEM, recipe.inputCell);
            buffer.writeId(Registry.ITEM, recipe.inputComponent);
            buffer.writeId(Registry.ITEM, recipe.resultCell);
            buffer.writeId(Registry.ITEM, recipe.resultComponent);
        }
    }

    /**
     * Used to write this recipe to JSON during data generation.
     */
    public record Result(StorageCellUpgradeRecipe recipe) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            json.addProperty("input_cell", Registry.ITEM.getKey(recipe.inputCell).toString());
            json.addProperty("input_component", Registry.ITEM.getKey(recipe.inputComponent).toString());
            json.addProperty("result_cell", Registry.ITEM.getKey(recipe.resultCell).toString());
            json.addProperty("result_component", Registry.ITEM.getKey(recipe.resultComponent).toString());
        }

        @Override
        public ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public RecipeSerializer<?> getType() {
            return SERIALIZER;
        }

        @Nullable
        @Override
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Nullable
        @Override
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }
}
