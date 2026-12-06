package de.cosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Farbfeld (Helligkeit/Sättigung) mit Farbbalken daneben, beliebige Farbe per Maus. */
public class ColorPicker extends AbstractWidget {
    public static float h = 0f, s = 1f, v = 1f;
    private static final int CELL = 3, SW = 30, SH = 18, BAR = 6;
    private final int slot;

    public ColorPicker(int x, int y, int slot) {
        super(x, y, SW * CELL + 8 + BAR * CELL, SH * CELL, Component.literal("Farbe"));
        this.slot = slot;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        for (int cx = 0; cx < SW; cx++)
            for (int cy = 0; cy < SH; cy++)
                g.fill(getX() + cx * CELL, getY() + cy * CELL, getX() + cx * CELL + CELL, getY() + cy * CELL + CELL,
                        0xFF000000 | Wardrobe.hsv(h, cx / (SW - 1f), 1f - cy / (SH - 1f)));
        int bx = getX() + SW * CELL + 8;
        for (int cy = 0; cy < SH; cy++)
            g.fill(bx, getY() + cy * CELL, bx + BAR * CELL, getY() + cy * CELL + CELL,
                    0xFF000000 | Wardrobe.hsv(cy / (SH - 1f) * 0.999f, 1f, 1f));
        int mx = getX() + (int) (s * (SW * CELL - 1)), my = getY() + (int) ((1f - v) * (SH * CELL - 1));
        g.outline(mx - 2, my - 2, 5, 5, 0xFFFFFFFF);
        g.outline(mx - 3, my - 3, 7, 7, 0xFF000000);
        int hy = getY() + (int) (h / 0.999f * (SH * CELL - 1));
        g.outline(bx - 1, hy - 1, BAR * CELL + 2, 3, 0xFFFFFFFF);
    }

    private void apply(double mx, double my) {
        double lx = mx - getX(), ly = my - getY();
        if (lx < SW * CELL + 4) {
            s = (float) Math.clamp(lx / (SW * CELL), 0.0, 1.0);
            v = 1f - (float) Math.clamp(ly / (SH * CELL), 0.0, 1.0);
        } else {
            h = (float) Math.clamp(ly / (SH * CELL), 0.0, 0.999);
        }
        Wardrobe.color[slot] = Wardrobe.FLAG | Wardrobe.hsv(h, s, v);
        Wardrobe.save();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubled) {
        apply(event.x(), event.y());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        apply(event.x(), event.y());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
