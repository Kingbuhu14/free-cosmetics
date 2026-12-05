package de.cosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

/** Figur zum Drehen (mit der Maus ziehen). */
public class PreviewWidget extends AbstractWidget {
    private static float rotation = 150f;

    public PreviewWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.literal("Vorschau"));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        ScreenRectangle area = new ScreenRectangle(getX(), getY(), width, height);
        float time = (Util.getMillis() % 3_600_000L) / 50f;
        float scale = Math.min(height / 3.3f, width / 2.4f);
        graphics.guiRenderState.addPicturesInPictureState(new PreviewState(rotation, time,
                getX(), getY(), getX() + width, getY() + height, scale, null, area));
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        rotation += (float) dx * 2.5f;
    }

    @Override
    public void playDownSound(SoundManager sounds) {
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
