package de.cosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Grauer Stift-Knopf: öffnet die freie Farbwahl. */
public class CustomSwatch extends AbstractWidget {
    private final int slot;
    private final Runnable changed;

    public CustomSwatch(int x, int y, int size, int slot, Runnable changed) {
        super(x, y, size, size, Component.literal("Custom color"));
        this.slot = slot;
        this.changed = changed;
        setTooltip(Tooltip.create(getMessage()));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(getX(), getY(), getX() + width, getY() + height, isHovered() ? 0xFF7A7A86 : 0xFF5A5A66);
        // kleiner Stift
        for (int k = 0; k < 8; k++)
            g.fill(getX() + 3 + k, getY() + 11 - k, getX() + 5 + k, getY() + 13 - k, k == 7 ? 0xFFE58FA0 : k == 0 ? 0xFF2A2A30 : 0xFFE8E8EE);
        if (Wardrobe.color[slot] >= Wardrobe.FLAG)
            g.fill(getX() + 10, getY() + 10, getX() + width - 1, getY() + height - 1, 0xFF000000 | (Wardrobe.color[slot] & 0xFFFFFF));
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
