package de.cosmetics;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import java.util.function.Supplier;

/** 3D-Vorschau: eigener Skin plus Cosmetics, funktioniert auch ohne Welt. */
public class PreviewRenderer extends PictureInPictureRenderer<PreviewState> {
    private static Supplier<PlayerSkin> skin;
    private Model.Simple wide, slim;

    @Override
    public Class<PreviewState> getRenderStateClass() {
        return PreviewState.class;
    }

    @Override
    protected void renderToTexture(PreviewState state, PoseStack m, SubmitNodeCollector out) {
        Minecraft mc = Minecraft.getInstance();
        if (skin == null) skin = mc.getSkinManager().createLookup(mc.getGameProfile(), false);
        PlayerSkin s = skin.get();
        if (wide == null) {
            wide = new Model.Simple(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), RenderTypes::entityTranslucent);
            slim = new Model.Simple(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), RenderTypes::entityTranslucent);
        }
        mc.gameRenderer.lighting().setupFor(Lighting.Entry.PLAYER_SKIN);
        m.pushPose();
        m.translate(0f, -1.75f, 0f);
        m.rotateDegrees(Axis.YP, state.rotation());
        out.submitModel(s.model() == PlayerModelType.SLIM ? slim : wide, Unit.INSTANCE, m, s.body().texturePath(),
                LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        Cosmetics.draw(m, out, LightCoordsUtil.FULL_BRIGHT, null, null, state.time(), false, true);
        m.popPose();
    }

    @Override
    protected String getTextureLabel() {
        return "freecosmetics preview";
    }
}
