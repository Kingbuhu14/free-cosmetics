package de.cosmetics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Schnellwahl der gespeicherten Outfits als Rad (Taste J). */
public class WheelScreen extends Screen {
    private static final int OUTER = 120, INNER = 34;

    public WheelScreen() {
        super(Component.literal("Outfits"));
    }

    @Override
    protected void init() {
        addRenderableWidget(new Wheel(0, 0, width, height));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class Wheel extends AbstractWidget {
        Wheel(int x, int y, int w, int h) {
            super(x, y, w, h, Component.literal("Outfits"));
        }

        private int cx() { return getX() + width / 2; }
        private int cy() { return getY() + height / 2; }

        /** Sektor unter der Maus, -1 außerhalb des Rings. */
        private int sector(double mx, double my) {
            double dx = mx - cx(), dy = my - cy(), dist = Math.sqrt(dx * dx + dy * dy);
            if (dist < INNER || dist > OUTER) return -1;
            double deg = Math.toDegrees(Math.atan2(dy, dx)) + 90 + 36;
            return (int) (((deg % 360 + 360) % 360) / 72);
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
            int hover = sector(mouseX, mouseY);
            int cx = cx(), cy = cy();
            for (int x = -OUTER; x <= OUTER; x += 3) {
                for (int y = -OUTER; y <= OUTER; y += 3) {
                    double dist = Math.sqrt(x * x + y * y);
                    if (dist < INNER || dist > OUTER) continue;
                    double deg = ((Math.toDegrees(Math.atan2(y, x)) + 126) % 360 + 360) % 360;
                    double rem = deg % 72;
                    if (rem < 1.5 || rem > 70.5) continue;
                    int s = (int) (deg / 72);
                    g.fill(cx + x, cy + y, cx + x + 3, cy + y + 3, s == hover ? 0xE02B3A55 : 0xC010131C);
                }
            }
            var font = Minecraft.getInstance().font;
            for (int i = 0; i < Outfits.COUNT; i++) {
                double a = Math.toRadians(-90 + 72 * i);
                int mx = cx + (int) (Math.cos(a) * 79), my = cy + (int) (Math.sin(a) * 79);
                Wardrobe.Look look = Outfits.get(i);
                if (look == null) {
                    g.centeredText(font, Component.literal("Empty"), mx, my - 4, 0xFF777777);
                } else {
                    g.guiRenderState.addPicturesInPictureState(
                            PreviewState.of(look, 25f, mx - 22, my - 30, 44, 60, 4f, 52f));
                }
                g.centeredText(font, Component.literal(String.valueOf(i + 1)), mx, my + 26,
                        i == hover ? 0xFFFFFFFF : 0xFFAAAAAA);
            }
            g.centeredText(font, Component.literal("Outfits"), cx, cy - 4, 0xFFFFFFFF);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubled) {
            int s = sector(event.x(), event.y());
            if (s >= 0 && Outfits.get(s) != null) Outfits.wear(s);
            if (s >= 0 || Math.hypot(event.x() - cx(), event.y() - cy()) > OUTER)
                Minecraft.getInstance().gui.setScreen(null);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }
}
