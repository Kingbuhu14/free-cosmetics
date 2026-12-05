package de.cosmetics;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

public record PreviewState(float rotation, float time, int x0, int y0, int x1, int y1, float scale,
                           ScreenRectangle scissorArea, ScreenRectangle bounds) implements PictureInPictureRenderState {
}
