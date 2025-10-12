package appeng.integration.modules.emi;

import java.util.List;

import net.minecraft.ChatFormatting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;

import appeng.api.client.AEStackRendering;
import appeng.api.stacks.AEFluidKey;
import appeng.core.localization.ItemModText;

/**
 * Extended slot used in {@link EmiEntropyRecipe}.
 */
class EmiEntropySlot extends SlotWidget {
    private final boolean consumed;
    private final boolean flowing;

    public EmiEntropySlot(EmiStack stack, boolean consumed, boolean flowing, int x, int y) {
        super(stack, x, y);
        this.consumed = consumed;
        this.flowing = flowing;
    }

    @Override
    public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
        var tooltip = super.getTooltip(mouseX, mouseY);

        var fluid = ((EmiStack) stack).getKeyOfType(Fluid.class);
        if (fluid != null) {
            // We use our own tooltip composition here since it's hard to customize client tooltip components
            tooltip.clear();

            var fluidTooltip = AEStackRendering.getTooltip(AEFluidKey.of(fluid));
            // Prepend "Flowing" to the first line if we're dealing with a non-source block
            if (!fluidTooltip.isEmpty() && flowing) {
                fluidTooltip.set(
                        0,
                        ItemModText.FLOWING_FLUID_NAME.text(fluidTooltip.get(0)));
            }

            fluidTooltip.stream()
                    .map(Component::getVisualOrderText)
                    .map(ClientTooltipComponent::create)
                    .forEach(tooltip::add);

            addSlotTooltip(tooltip);
        }

        if (consumed) {
            var text = ItemModText.CONSUMED.text().withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
            tooltip.add(ClientTooltipComponent.create(text.getVisualOrderText()));
        }

        return tooltip;
    }

    @Override
    public void drawOverlay(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        // Draw an X over the input ingredient to represent that it is consumed
        if (consumed) {
            var bounds = getBounds();
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderTexture(0, AppEngEmiPlugin.TEXTURE);
            GuiComponent.blit(poseStack, bounds.x() + 1, bounds.y() + 1, 0, 0, 52, 16, 16, 256, 256);
        }
        super.drawOverlay(poseStack, mouseX, mouseY, delta);
    }
}
