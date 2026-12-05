package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import java.util.ArrayList;
import java.util.List;

/** Sammelt farbige Quader (Einheit: Pixel, y nach unten) und zeichnet sie gebündelt. */
public final class Brush {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("freecosmetics", "textures/white.png");
    private record Box(float x, float y, float z, float w, float h, float d, int rgb, int light) {}
    private List<Box> boxes = new ArrayList<>();

    public void box(int light, float x, float y, float z, float w, float h, float d, int rgb) {
        boxes.add(new Box(x, y, z, w, h, d, rgb, light));
    }

    public void flush(PoseStack m, SubmitNodeCollector out) {
        if (boxes.isEmpty()) return;
        List<Box> batch = boxes;
        boxes = new ArrayList<>();
        out.submitCustomGeometry(m, RenderTypes.entitySolid(WHITE), (pose, v) -> {
            for (Box q : batch) {
                float a = q.x / 16f, b = q.y / 16f, c = q.z / 16f;
                float X = (q.x + q.w) / 16f, Y = (q.y + q.h) / 16f, Z = (q.z + q.d) / 16f;
                quad(pose, v, q, 0, -1, 0,  a,b,c,  X,b,c,  X,b,Z,  a,b,Z);
                quad(pose, v, q, 0, 1, 0,   a,Y,Z,  X,Y,Z,  X,Y,c,  a,Y,c);
                quad(pose, v, q, 0, 0, -1,  a,Y,c,  X,Y,c,  X,b,c,  a,b,c);
                quad(pose, v, q, 0, 0, 1,   a,b,Z,  X,b,Z,  X,Y,Z,  a,Y,Z);
                quad(pose, v, q, -1, 0, 0,  a,b,c,  a,b,Z,  a,Y,Z,  a,Y,c);
                quad(pose, v, q, 1, 0, 0,   X,Y,c,  X,Y,Z,  X,b,Z,  X,b,c);
            }
        });
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer v, Box q,
                             float nx, float ny, float nz, float... p) {
        for (int i = 0; i < 12; i += 3) {
            v.addVertex(pose, p[i], p[i + 1], p[i + 2])
             .setColor((q.rgb >> 16) & 255, (q.rgb >> 8) & 255, q.rgb & 255, 255)
             .setUv(0.5f, 0.5f)
             .setOverlay(OverlayTexture.NO_OVERLAY)
             .setLight(q.light)
             .setNormal(pose, nx, ny, nz);
        }
    }
}
