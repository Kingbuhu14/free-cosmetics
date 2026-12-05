package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

public class CosmeticsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public CosmeticsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack m, SubmitNodeCollector out, int light, AvatarRenderState state, float yRot, float xRot) {
        var self = Minecraft.getInstance().player;
        if (self == null || state.id != self.getId() || state.isInvisible) return;
        boolean fast = self.isSprinting() || self.getAbilities().flying;
        // Mit Elytra keine Flügel, sonst überlappt es
        Cosmetics.draw(m, out, light, getParentModel().head, getParentModel().body,
                Wardrobe.look(), state.ageInTicks, fast, !state.isFallFlying);
    }
}
