package appeng.items.storage;

import java.util.List;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.GenericStack;

public record StorageCellTooltipComponent(List<ItemStack> upgrades,
        List<GenericStack> content,
        boolean hasMoreContent,
        boolean showAmounts) implements TooltipComponent {
    /**
     * Kept for addons compiled against earlier 1.19.2 versions.
     */
    public StorageCellTooltipComponent(List<ItemStack> upgrades, List<GenericStack> content, boolean hasMoreContent) {
        this(upgrades, content, hasMoreContent, true);
    }
}
