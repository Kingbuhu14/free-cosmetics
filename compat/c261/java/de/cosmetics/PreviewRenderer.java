package de.cosmetics;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;

/** 3D-Vorschau: eigener Skin plus Cosmetics, funktioniert auch ohne Welt. */
public class PreviewRenderer extends PictureInPictureRenderer<PreviewState> {
    public PreviewRenderer(MultiBufferSource.BufferSource buffers) {
        super(buffers);
    }

    @Override
    public Class<PreviewState> getRenderStateClass() {
        return PreviewState.class;
    }

    @Override
    protected void renderToTexture(PreviewState state, PoseStack m) {
        Minecraft mc = Minecraft.getInstance();
        mc.gameRenderer.getLighting().setupFor(Lighting.Entry.PLAYER_SKIN);
        var dispatcher = mc.gameRenderer.getFeatureRenderDispatcher();
        PreviewDraw.draw(state, m, dispatcher.getSubmitNodeStorage());
        dispatcher.renderAllFeatures();
    }

    @Override
    protected String getTextureLabel() {
        return "cosmetix preview";
    }
}
