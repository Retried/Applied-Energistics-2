package appeng.integration.modules.emi;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.TextWidget;
import dev.emi.emi.api.widget.WidgetHolder;

import appeng.core.AppEng;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.localization.ItemModText;
import appeng.decorative.solid.BuddingCertusQuartzBlock;

/**
 * Displays information about growing quartz from {@link BuddingCertusQuartzBlock}. This is the EMI version of the
 * certus growth category shown in JEI and REI.
 */
class EmiCertusGrowthRecipe extends BasicEmiRecipe {
    public static final EmiRecipeCategory CATEGORY = new AppEngRecipeCategory("certus_growth",
            EmiStack.of(AEBlocks.QUARTZ_CLUSTER), ItemModText.CERTUS_QUARTZ_GROWTH);

    private static final int WIDTH = 150;
    private static final int HEIGHT = 66;
    private static final int CENTER_X = WIDTH / 2;
    private static final int LINE_HEIGHT = 10;
    private static final int BODY_TEXT_COLOR = 0x7E7E7E;

    private final Page page;

    EmiCertusGrowthRecipe(Page page) {
        super(CATEGORY, AppEng.makeId("/certus_growth/" + page.name().toLowerCase(Locale.ROOT)), WIDTH, HEIGHT);
        this.page = page;

        switch (page) {
            case BUD_GROWTH -> {
                catalysts.add(buddingQuartz());
                addOutputs(AEBlocks.SMALL_QUARTZ_BUD, AEBlocks.MEDIUM_QUARTZ_BUD, AEBlocks.LARGE_QUARTZ_BUD,
                        AEBlocks.QUARTZ_CLUSTER);
            }
            case BUD_LOOT -> {
                inputs.add(ingredient(AEBlocks.SMALL_QUARTZ_BUD, AEBlocks.MEDIUM_QUARTZ_BUD,
                        AEBlocks.LARGE_QUARTZ_BUD));
                addOutputs(AEItems.CERTUS_QUARTZ_DUST);
            }
            case CLUSTER_LOOT -> {
                inputs.add(EmiStack.of(AEBlocks.QUARTZ_CLUSTER));
                // Default is 4. Fortune applies, though.
                outputs.add(EmiStack.of(AEItems.CERTUS_QUARTZ_CRYSTAL, 4));
            }
            case BUDDING_QUARTZ_DECAY -> {
                inputs.add(ingredient(AEBlocks.DAMAGED_BUDDING_QUARTZ, AEBlocks.CHIPPED_BUDDING_QUARTZ,
                        AEBlocks.FLAWED_BUDDING_QUARTZ));
                addOutputs(AEBlocks.QUARTZ_BLOCK, AEBlocks.DAMAGED_BUDDING_QUARTZ, AEBlocks.CHIPPED_BUDDING_QUARTZ);
            }
            case BUDDING_QUARTZ_MOVING -> {
                inputs.add(buddingQuartz());
                addOutputs(AEBlocks.QUARTZ_BLOCK);
            }
            case GETTING_BUDDING_QUARTZ -> {
                inputs.add(ingredient(AEBlocks.QUARTZ_BLOCK, AEBlocks.DAMAGED_BUDDING_QUARTZ,
                        AEBlocks.CHIPPED_BUDDING_QUARTZ, AEBlocks.FLAWED_BUDDING_QUARTZ));
                inputs.add(EmiStack.of(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED));
                catalysts.add(EmiStack.of(AEItems.METEORITE_COMPASS));
            }
            case FLAWLESS_BUDDING_QUARTZ -> {
                catalysts.add(EmiStack.of(AEBlocks.FLAWLESS_BUDDING_QUARTZ));
                catalysts.add(EmiStack.of(AEItems.METEORITE_COMPASS));
            }
            case BUDDING_QUARTZ_ACCELERATION -> {
                inputs.add(buddingQuartz());
                catalysts.add(EmiStack.of(AEBlocks.QUARTZ_GROWTH_ACCELERATOR));
            }
        }
    }

    private static EmiIngredient buddingQuartz() {
        return ingredient(AEBlocks.DAMAGED_BUDDING_QUARTZ, AEBlocks.CHIPPED_BUDDING_QUARTZ,
                AEBlocks.FLAWED_BUDDING_QUARTZ, AEBlocks.FLAWLESS_BUDDING_QUARTZ);
    }

    private static EmiIngredient ingredient(ItemLike... items) {
        return EmiIngredient.of(List.of(items).stream().map(EmiStack::of).toList());
    }

    private void addOutputs(ItemLike... items) {
        for (var item : items) {
            outputs.add(EmiStack.of(item));
        }
    }

    @Override
    public boolean supportsRecipeTree() {
        // These pages are purely informational
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        switch (page) {
            case BUD_GROWTH -> {
                addCenteredText(widgets, 0, ItemModText.QUARTZ_BUDS_GROW_ON_BUDDING_QUARTZ.text());
                addConversion(widgets, catalysts.get(0), 25);
            }
            case BUD_LOOT -> {
                addCenteredText(widgets, 0, ItemModText.BUDS_DROP_DUST_WHEN_NOT_FULLY_GROWN.text());
                addConversion(widgets, inputs.get(0), 25);
            }
            case CLUSTER_LOOT -> {
                addCenteredText(widgets, 0, ItemModText.FULLY_GROWN_BUDS_DROP_CRYSTALS.text());
                addConversion(widgets, inputs.get(0), 25);
                addCenteredText(widgets, 50, ItemModText.FORTUNE_APPLIES.text());
            }
            case BUDDING_QUARTZ_DECAY -> {
                addCenteredText(widgets, 0, ItemModText.IMPERFECT_BUDDING_QUARTZ_DECAYS.text());
                addConversion(widgets, inputs.get(0), 30);
                addCenteredText(widgets, 50,
                        ItemModText.DECAY_CHANCE.text(100 / BuddingCertusQuartzBlock.DECAY_CHANCE));
            }
            case BUDDING_QUARTZ_MOVING -> {
                addCenteredText(widgets, 0, ItemModText.BUDDING_QUARTZ_DECAYS_WHEN_BROKEN.text());
                addConversion(widgets, inputs.get(0), 22);
                addCenteredText(widgets, 42, ItemModText.SILK_TOUCH_PREVENTS_DECAY_FOR_IMPERFECT.text());
                addCenteredText(widgets, 53, ItemModText.SPATIAL_IO_NEVER_CAUSES_ANY_DECAY.text());
            }
            case GETTING_BUDDING_QUARTZ -> {
                widgets.addSlot(inputs.get(0), 0, 0);
                widgets.addSlot(inputs.get(1), 0, 21);
                widgets.addSlot(catalysts.get(0), 0, 42).catalyst(true);
                addText(widgets, 22, 3, ItemModText.BUDDING_QUARTZ_CREATION_AND_WORLDGEN.text(), false);
            }
            case FLAWLESS_BUDDING_QUARTZ -> {
                widgets.addSlot(catalysts.get(0), 0, 12);
                widgets.addSlot(catalysts.get(1), 0, 32).catalyst(true);
                addText(widgets, 22, 3, ItemModText.FLAWLESS_BUDDING_QUARTZ_DESCRIPTION.text(), false);
            }
            case BUDDING_QUARTZ_ACCELERATION -> {
                addCenteredText(widgets, 0, ItemModText.CRYSTAL_GROWTH_ACCELERATORS_EFFECT.text());
                widgets.addSlot(inputs.get(0), CENTER_X - 25, 42);
                addCenteredText(widgets, 47, Component.literal("+"));
                widgets.addSlot(catalysts.get(0), CENTER_X + 7, 42).catalyst(true);
            }
        }
    }

    private void addConversion(WidgetHolder widgets, EmiIngredient input, int y) {
        widgets.addSlot(input, CENTER_X - 41, y - 1);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, CENTER_X - 12, y);
        widgets.addSlot(EmiIngredient.of(outputs), CENTER_X + 21, y - 1).recipeContext(this);
    }

    private static void addCenteredText(WidgetHolder widgets, int y, Component text) {
        addText(widgets, CENTER_X, y, text, true);
    }

    private static void addText(WidgetHolder widgets, int x, int y, Component text, boolean centered) {
        var lines = Minecraft.getInstance().font.split(text, centered ? WIDTH : WIDTH - x);
        for (var line : lines) {
            widgets.addText(line, x, y, BODY_TEXT_COLOR, false)
                    .horizontalAlign(centered ? TextWidget.Alignment.CENTER : TextWidget.Alignment.START);
            y += LINE_HEIGHT;
        }
    }

    enum Page {
        BUD_GROWTH,
        BUD_LOOT,
        CLUSTER_LOOT,
        BUDDING_QUARTZ_DECAY,
        BUDDING_QUARTZ_MOVING,
        GETTING_BUDDING_QUARTZ,
        FLAWLESS_BUDDING_QUARTZ,
        BUDDING_QUARTZ_ACCELERATION
    }
}
