package de.cosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

/** Farbfeld; "Original" ist grau mit O, RGB wechselt laufend die Farbe. */
public class ColorSwatch extends AbstractWidget {
    private static final int[] SHOW = {0x6A6A74, 0x15151A, 0xF6F6FA, 0xD3212C, 0xFFC928, 0x35B04A, 0x2E6BE6, 0x8B4AE0, 0xFF6FB5, 0};
    private final int slot, color;
    private final Runnable changed;

    public ColorSwatch(int x, int y, int size, int slot, int color, Runnable changed) {
        super(x, y, size, size, Component.literal(Wardrobe.COLOR_NAMES[color]));
        this.slot = slot;
        this.color = color;
        this.changed = changed;
        setTooltip(Tooltip.create(getMessage()));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (color == Wardrobe.RGB) {
            for (int i = 0; i < width; i++) {
                float hue = (i / (float) width + (Util.getMillis() % 3000L) / 3000f) % 1f;
                graphics.fill(getX() + i, getY(), getX() + i + 1, getY() + height, 0xFF000000 | Wardrobe.hsv(hue, 0.8f, 1f));
            }
        } else {
            graphics.fill(getX(), getY(), getX() + width, getY() + height, 0xFF000000 | SHOW[color]);
        }
        graphics.outline(getX(), getY(), width, height, Wardrobe.color[slot] == color ? 0xFF55FF7F : 0xFF000000);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubled) {
        Wardrobe.color[slot] = color;
        CosmeticsScreen.pickerOpen = false;
        Wardrobe.save();
        changed.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
