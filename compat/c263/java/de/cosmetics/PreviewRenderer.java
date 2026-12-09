package de.cosmetics;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

/** 3D-Vorschau: eigener Skin plus Cosmetics, funktioniert auch ohne Welt. */
public class PreviewRenderer extends PictureInPictureRenderer<PreviewState> {
    @Override
    public Class<PreviewState> getRenderStateClass() {
        return PreviewState.class;
    }

    @Override
    protected void renderToTexture(PreviewState state, PoseStack m, SubmitNodeCollector out) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.PLAYER_SKIN);
        PreviewDraw.draw(state, m, out);
    }

    @Override
    protected String getTextureLabel() {
        return "cosmetix preview";
    }
}
