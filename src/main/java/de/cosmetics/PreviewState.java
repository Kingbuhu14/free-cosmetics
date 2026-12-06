package de.cosmetics;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

public record PreviewState(Wardrobe.Look look, float rotation, float time, float lift,
                           int x0, int y0, int x1, int y1, float scale,
                           ScreenRectangle scissorArea, ScreenRectangle bounds, boolean petOnly,
                           float pitch, float roll, float focus) implements PictureInPictureRenderState {

    /** focus = Höhe (Modellpixel), die in der Mitte liegt; span = sichtbare Höhe in Pixeln. */
    public static PreviewState of(Wardrobe.Look look, float rotation, int x, int y, int w, int h,
                                  float focus, float span) {
        float scale = Math.min(h, w * 1.35f) * 16f / span;
        float lift = -(h / 2f) / scale - focus / 16f;
        float time = (net.minecraft.util.Util.getMillis() % 3_600_000L) / 50f;
        return new PreviewState(look, rotation, time, lift, x, y, x + w, y + h, scale, null,
                new ScreenRectangle(x, y, w, h), false, 0f, 0f, focus);
    }

    /** Nur das Tier zeigen, ohne Spielerfigur. */
    public PreviewState asPet() {
        return new PreviewState(look, rotation, time, lift, x0, y0, x1, y1, scale, scissorArea, bounds, true, pitch, roll, focus);
    }

    public PreviewState view(float pitch, float roll) {
        return new PreviewState(look, rotation, time, lift, x0, y0, x1, y1, scale, scissorArea, bounds, petOnly, pitch, roll, focus);
    }
}
