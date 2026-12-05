package de.cosmetics.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.cosmetics.Wardrobe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Blendet den echten Umhang aus, solange ein Cape aus der Mod angezogen ist. */
@Mixin(CapeLayer.class)
public class CapeLayerMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void freecosmetics$hideCape(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                        AvatarRenderState state, float yRot, float xRot, CallbackInfo ci) {
        var self = Minecraft.getInstance().player;
        if (self != null && state.id == self.getId() && Wardrobe.get(Wardrobe.BACK).type().equals("cape")) {
            ci.cancel();
        }
    }
}
