package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Zeichnet farbige Quader. Einheit: Minecraft-Pixel, y zeigt nach unten. */
public final class Cubes {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("freecosmetics", "textures/white.png");

    public static void box(PoseStack m, SubmitNodeCollector out, int light,
                           float x, float y, float z, float w, float h, float d, int rgb) {
        float a = x / 16f, b = y / 16f, c = z / 16f;
        float X = (x + w) / 16f, Y = (y + h) / 16f, Z = (z + d) / 16f;
        out.submitCustomGeometry(m, RenderTypes.entitySolid(WHITE), (pose, v) -> {
            quad(pose, v, light, rgb, 0, -1, 0,  a,b,c,  X,b,c,  X,b,Z,  a,b,Z);
            quad(pose, v, light, rgb, 0, 1, 0,   a,Y,Z,  X,Y,Z,  X,Y,c,  a,Y,c);
            quad(pose, v, light, rgb, 0, 0, -1,  a,Y,c,  X,Y,c,  X,b,c,  a,b,c);
            quad(pose, v, light, rgb, 0, 0, 1,   a,b,Z,  X,b,Z,  X,Y,Z,  a,Y,Z);
            quad(pose, v, light, rgb, -1, 0, 0,  a,b,c,  a,b,Z,  a,Y,Z,  a,Y,c);
            quad(pose, v, light, rgb, 1, 0, 0,   X,Y,c,  X,Y,Z,  X,b,Z,  X,b,c);
        });
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer v, int light, int rgb,
                             float nx, float ny, float nz, float... p) {
        for (int i = 0; i < 12; i += 3) {
            v.addVertex(pose, p[i], p[i + 1], p[i + 2])
             .setColor((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 255)
             .setUv(0.5f, 0.5f)
             .setOverlay(OverlayTexture.NO_OVERLAY)
             .setLight(light)
             .setNormal(pose, nx, ny, nz);
        }
    }
}
