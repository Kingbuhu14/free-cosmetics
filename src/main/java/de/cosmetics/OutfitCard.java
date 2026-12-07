package de.cosmetics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Zeigt ein gespeichertes Outfit; Klick zieht es an. */
public class OutfitCard extends AbstractWidget {
    private final int index;

    public OutfitCard(int x, int y, int w, int h, int index) {
        super(x, y, w, h, Component.literal("Outfit " + (index + 1)));
        this.index = index;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(getX(), getY(), getX() + width, getY() + height, isHovered() ? 0xCC2A3348 : 0xAA10131C);
        graphics.outline(getX(), getY(), width, height, isHovered() ? 0xFFFFFFFF : 0xFF3A4258);
        Wardrobe.Look look = Outfits.get(index);
        var font = Minecraft.getInstance().font;
        if (look != null) {
            graphics.guiRenderState.addPicturesInPictureState(
                    PreviewState.of(look, 25f, getX() + 1, getY() + 1, width - 2, height - 13, 4f, 52f));
        } else {
            graphics.centeredText(font, Component.literal("Empty"), getX() + width / 2, getY() + height / 2 - 4, 0xFF888888);
        }
        graphics.centeredText(font, getMessage(), getX() + width / 2, getY() + height - 10, 0xFFFFFFFF);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubled) {
        Outfits.wear(index);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
