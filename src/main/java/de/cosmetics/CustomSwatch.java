package de.cosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Regenbogenfeld: öffnet die freie Farbwahl. */
public class CustomSwatch extends AbstractWidget {
    private final int slot;
    private final Runnable changed;

    public CustomSwatch(int x, int y, int size, int slot, Runnable changed) {
        super(x, y, size, size, Component.literal("Eigene Farbe"));
        this.slot = slot;
        this.changed = changed;
        setTooltip(Tooltip.create(getMessage()));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        for (int i = 0; i < width; i++)
            for (int j = 0; j < height; j += 2)
                g.fill(getX() + i, getY() + j, getX() + i + 1, getY() + j + 2,
                        0xFF000000 | Wardrobe.hsv(i / (float) width * 0.999f, 1f - j / (float) height * 0.7f, 1f));
        g.outline(getX(), getY(), width, height, Wardrobe.color[slot] >= Wardrobe.FLAG ? 0xFF55FF7F : 0xFF000000);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubled) {
        CosmeticsScreen.pickerOpen = true;
        Wardrobe.color[slot] = Wardrobe.FLAG | Wardrobe.hsv(ColorPicker.h, ColorPicker.s, ColorPicker.v);
        Wardrobe.save();
        changed.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
