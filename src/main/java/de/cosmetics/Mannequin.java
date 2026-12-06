package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

/** Starre Figur mit dem eigenen Skin. Keine Animation, daher bewegen sich keine Beine. */
public final class Mannequin {
    public static void draw(PoseStack m, SubmitNodeCollector out, Identifier skin, boolean slim) {
        out.submitCustomGeometry(m, RenderTypes.entityCutout(skin), (pose, v) -> {
            int arm = slim ? 3 : 4;
            // Position, Größe, Textur Grundschicht, Textur Überschicht
            part(pose, v, -4, -8, -4, 8, 8, 8, 0, 0, 32, 0, 0.5f);
            part(pose, v, -4, 0, -2, 8, 12, 4, 16, 16, 16, 32, 0.25f);
            part(pose, v, -4 - arm, 0, -2, arm, 12, 4, 40, 16, 40, 32, 0.25f);
            part(pose, v, 4, 0, -2, arm, 12, 4, 32, 48, 48, 48, 0.25f);
            part(pose, v, -4, 12, -2, 4, 12, 4, 0, 16, 0, 32, 0.2f);
            part(pose, v, 0, 12, -2, 4, 12, 4, 16, 48, 0, 48, 0.2f);
        });
    }

    private static void part(PoseStack.Pose pose, VertexConsumer v, float x, float y, float z, int w, int h, int d,
                             int u, int t, int ou, int ot, float grow) {
        box(pose, v, x, y, z, w, h, d, u, t, 0);
        box(pose, v, x, y, z, w, h, d, ou, ot, grow);
    }

    static float texH = 64f;

    static void box(PoseStack.Pose p, VertexConsumer v, float x, float y, float z, int w, int h, int d,
                            int u, int t, float g) {
        float a = (x - g) / 16f, b = (y - g) / 16f, c = (z - g) / 16f;
        float X = (x + w + g) / 16f, Y = (y + h + g) / 16f, Z = (z + d + g) / 16f;
        // oben, unten
        face(p, v, 0, -1, 0, u + d, t, w, d, a,b,Z, X,b,Z, X,b,c, a,b,c);
        face(p, v, 0, 1, 0, u + d + w, t, w, d, a,Y,c, X,Y,c, X,Y,Z, a,Y,Z);
        // vorne, hinten, rechte Seite der Figur, linke Seite
        face(p, v, 0, 0, -1, u + d, t + d, w, h, a,b,c, X,b,c, X,Y,c, a,Y,c);
        face(p, v, 0, 0, 1, u + d + w + d, t + d, w, h, X,b,Z, a,b,Z, a,Y,Z, X,Y,Z);
        face(p, v, -1, 0, 0, u, t + d, d, h, a,b,Z, a,b,c, a,Y,c, a,Y,Z);
        face(p, v, 1, 0, 0, u + d + w, t + d, d, h, X,b,c, X,b,Z, X,Y,Z, X,Y,c);
    }

    /** Ecken: oben links, oben rechts, unten rechts, unten links (Blick von außen). */
    private static void face(PoseStack.Pose pose, VertexConsumer v, float nx, float ny, float nz,
                             int u, int t, int w, int h, float... p) {
        float u0 = u / 64f, u1 = (u + w) / 64f, v0 = t / texH, v1 = (t + h) / texH;
        float[][] uv = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
        for (int i : new int[]{3, 2, 1, 0}) {
            v.addVertex(pose, p[i * 3], p[i * 3 + 1], p[i * 3 + 2])
             .setColor(255, 255, 255, 255)
             .setUv(uv[i][0], uv[i][1])
             .setOverlay(OverlayTexture.NO_OVERLAY)
             .setLight(LightCoordsUtil.FULL_BRIGHT)
             .setNormal(pose, nx, ny, nz);
        }
    }
}
