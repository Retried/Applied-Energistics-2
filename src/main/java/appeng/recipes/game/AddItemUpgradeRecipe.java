package appeng.recipes.game;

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
 * Allows adding upgrades to upgradable items.
 */
public class AddItemUpgradeRecipe extends CustomRecipe {
    public static final ResourceLocation SERIALIZER_ID = AppEng.makeId("add_item_upgrade");
    public static final SimpleRecipeSerializer<AddItemUpgradeRecipe> SERIALIZER = new SimpleRecipeSerializer<>(
            AddItemUpgradeRecipe::new);

    private AddItemUpgradeRecipe(ResourceLocation id) {
        super(id);
    }

    private static ItemStack attemptUpgrade(CraftingContainer input) {
        // Find the upgradable item
        for (int i = 0; i < input.getContainerSize(); i++) {
            var stack = input.getItem(i);
            if (stack.getItem() instanceof IUpgradeableItem upgradableItem) {
                var upgraded = ItemHandlerHelper.copyStackWithSize(stack, 1);
                var upgrades = upgradableItem.getUpgrades(upgraded);
                var upgradesAdded = 0;

                for (int j = 0; j < input.getContainerSize(); j++) {
                    var upgrade = input.getItem(j);
                    if (j == i || upgrade.isEmpty()) {
                        continue;
                    }
                    // Since we do not like unexpectedly adding all upgrades at once,
                    // we copy with count=1
                    // If we can't insert one of the items, break
                    if (!upgrades.addItems(ItemHandlerHelper.copyStackWithSize(upgrade, 1)).isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                    upgradesAdded++;
                }

                return upgradesAdded > 0 ? upgraded : ItemStack.EMPTY;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        return !attemptUpgrade(container).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer container) {
        return attemptUpgrade(container);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
