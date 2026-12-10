package de.cosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;

/** Unterschiede zwischen den Minecraft-Versionen. */
final class Compat {
    static final InputConstants.Type KEYBOARD = InputConstants.Type.KEYSYM;

    static void rot(PoseStack m, Axis axis, float degrees) {
        m.mulPose(axis.rotationDegrees(degrees));
    }

    static void open(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }

    static void registerPreview() {
        PictureInPictureRendererRegistry.register(context -> new PreviewRenderer(context.vertexConsumers()));
    }
}
