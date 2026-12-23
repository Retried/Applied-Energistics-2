package appeng.recipes.game;

import javax.annotation.Nullable;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleRecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;

import appeng.api.upgrades.IUpgradeableItem;
import appeng.core.AppEng;

/**
 * Allows removing upgrades from upgradable items one at a time.
 */
public class RemoveItemUpgradeRecipe extends CustomRecipe {
    public static final ResourceLocation SERIALIZER_ID = AppEng.makeId("remove_item_upgrade");
    public static final SimpleRecipeSerializer<RemoveItemUpgradeRecipe> SERIALIZER = new SimpleRecipeSerializer<>(
            RemoveItemUpgradeRecipe::new);

    private RemoveItemUpgradeRecipe(ResourceLocation id) {
        super(id);
    }

    record RemovalResult(int slot, ItemStack upgradableItem, ItemStack upgrade) {
    }

    @Nullable
    private static RemovalResult attemptRemoval(CraftingContainer input) {
        // The upgradable item needs to be the only item in the grid
        var slot = -1;
        for (int i = 0; i < input.getContainerSize(); i++) {
            if (!input.getItem(i).isEmpty()) {
                if (slot != -1) {
                    return null;
                }
                slot = i;
            }
        }

        if (slot == -1 || !(input.getItem(slot).getItem() instanceof IUpgradeableItem upgradableItem)) {
            return null;
        }

        var upgradable = ItemHandlerHelper.copyStackWithSize(input.getItem(slot), 1);
        var upgrades = upgradableItem.getUpgrades(upgradable);
        for (int i = 0; i < upgrades.size(); i++) {
            var upgrade = upgrades.extractItem(i, 1, false);
            if (!upgrade.isEmpty()) {
                return new RemovalResult(slot, upgradable, upgrade);
            }
        }

        return null;
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        return attemptRemoval(input) != null;
    }

    /**
     * Assemble returns the extracted upgrade.
     */
    @Override
    public ItemStack assemble(CraftingContainer input) {
        var result = attemptRemoval(input);
        return result != null ? result.upgrade() : ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
        var result = attemptRemoval(input);
        if (result == null) {
            return super.getRemainingItems(input);
        }

        var remaining = NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);
        remaining.set(result.slot(), result.upgradableItem());
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
