package de.cosmetics;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import java.util.function.Supplier;

/** 3D-Vorschau: eigener Skin plus Cosmetics, funktioniert auch ohne Welt. */
public class PreviewRenderer extends PictureInPictureRenderer<PreviewState> {
    private static Supplier<PlayerSkin> skin;

    @Override
    public Class<PreviewState> getRenderStateClass() {
        return PreviewState.class;
    }

    @Override
    protected void renderToTexture(PreviewState state, PoseStack m, SubmitNodeCollector out) {
        Minecraft mc = Minecraft.getInstance();
        if (skin == null) skin = mc.getSkinManager().createLookup(mc.getGameProfile(), false);
        PlayerSkin s = skin.get();
        mc.gameRenderer.lighting().setupFor(Lighting.Entry.PLAYER_SKIN);
        m.pushPose();
        m.translate(0f, state.lift(), 0f);
        Cosmetics.speed = 0f;
        m.translate(0f, state.focus() / 16f, 0f);
        m.rotateDegrees(Axis.XP, state.pitch());
        m.rotateDegrees(Axis.ZP, state.roll());
        m.translate(0f, -state.focus() / 16f, 0f);
        m.rotateDegrees(Axis.YP, state.rotation());
        if (state.petOnly()) {
            Pets.draw(m, out, new Brush(), LightCoordsUtil.FULL_BRIGHT,
                    state.look().item(Wardrobe.PETS, state.time()), state.time());
            m.popPose();
            return;
        }
        Mannequin.draw(m, out, s.body().texturePath(), s.model() == PlayerModelType.SLIM);
        Cosmetics.draw(m, out, LightCoordsUtil.FULL_BRIGHT, null, null, null, null, state.look(), state.time(), false, true);
        m.popPose();
    }

    @Override
    protected String getTextureLabel() {
        return "freecosmetics preview";
    }
}
