package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.player.Player;

public class CosmeticsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public CosmeticsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    /** Eigenes Outfit oder das online geladene eines anderen Spielers, sonst null. */
    public static Wardrobe.Look lookFor(int entityId) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return null;
        if (entityId == mc.player.getId()) return Wardrobe.look();
        return mc.level.getEntity(entityId) instanceof Player other ? Sync.lookOf(other.getUUID()) : null;
    }

    @Override
    public void submit(PoseStack m, SubmitNodeCollector out, int light, AvatarRenderState state, float yRot, float xRot) {
        Wardrobe.Look look = lookFor(state.id);
        if (look == null || state.isInvisible) return;
        var entity = Minecraft.getInstance().level.getEntity(state.id);
        boolean fast = entity != null && entity.isSprinting();
        if (entity instanceof Player p) fast |= p.getAbilities().flying;
        // Mit Elytra keine Flügel, sonst überlappt es
        Cosmetics.speed = entity == null ? 0f : Math.min(1f, (float) entity.getDeltaMovement().horizontalDistance() * 6f);
        Cosmetics.draw(m, out, light, getParentModel().head, getParentModel().body,
                getParentModel().leftLeg, getParentModel().rightLeg,
                look, state.ageInTicks, fast, !state.isFallFlying);
        Cosmetics.speed = 0f;
    }
}
