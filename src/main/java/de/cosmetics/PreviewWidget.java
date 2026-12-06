package de.cosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

/** Figur zum Drehen (mit der Maus ziehen). */
public class PreviewWidget extends AbstractWidget {
    public static float rotation = 25f, pitch = 0f, roll = 0f, zoom = 1f;

    public static void resetCamera() {
        rotation = 25f;
        pitch = 0f;
        roll = 0f;
        zoom = 1f;
    }

    public PreviewWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.literal("Vorschau"));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.guiRenderState.addPicturesInPictureState(
                PreviewState.of(Wardrobe.look(), rotation, getX(), getY(), width, height, 4f, 50f / zoom).view(pitch, roll));
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        rotation += (float) dx * 2.5f;
        pitch = Math.clamp(pitch + (float) dy * 1.5f, -80f, 80f);
    }

    @Override
    public void playDownSound(SoundManager sounds) {
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
