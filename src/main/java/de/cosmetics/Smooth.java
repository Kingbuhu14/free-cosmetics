package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import java.util.ArrayList;
import java.util.List;

/** Glatte Flügel aus echten Flächen mit Farbverlauf (keine Pixelblöcke). */
public final class Smooth {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("freecosmetics", "textures/white.png");
    private record Quad(float[] p, int[] c) {}
    private static final List<Quad> QUADS = new ArrayList<>();
    private static float side = 1, lag, zoff;

    public static boolean handles(String type) {
        return switch (type) {
            case "fan_phoenix", "fan_raven", "bat", "dragonfly", "blades" -> true;
            default -> false;
        };
    }

    private static int mix(int a, int b, float t) {
        t = Mth.clamp(t, 0f, 1f);
        int r = (int) Mth.lerp(t, (a >> 16) & 255, (b >> 16) & 255);
        int g = (int) Mth.lerp(t, (a >> 8) & 255, (b >> 8) & 255);
        int bl = (int) Mth.lerp(t, a & 255, b & 255);
        return r << 16 | g << 8 | bl;
    }

    private static void quad(float x0, float y0, int c0, float x1, float y1, int c1,
                             float x2, float y2, int c2, float x3, float y3, int c3) {
        float[] xs = {x0, x1, x2, x3}, ys = {y0, y1, y2, y3};
        float[] p = new float[12];
        for (int i = 0; i < 4; i++) {
            float k = Math.abs(xs[i]) / 28f;
            p[i * 3] = xs[i] * side;
            p[i * 3 + 1] = ys[i];
            p[i * 3 + 2] = zoff + lag * 3.5f * k * k; // weiche Biegung zur Spitze
        }
        QUADS.add(new Quad(p, new int[]{c0, c1, c2, c3}));
    }

    private static void tri(float x0, float y0, int c0, float x1, float y1, int c1, float x2, float y2, int c2) {
        quad(x0, y0, c0, x1, y1, c1, x2, y2, c2, x2, y2, c2);
    }

    /** Dünnes Band von (x0,y0) nach (x1,y1), zum Beispiel Knochen oder Adern. */
    private static void bar(float x0, float y0, float x1, float y1, float w, int c) {
        float dx = x1 - x0, dy = y1 - y0, len = Mth.sqrt(dx * dx + dy * dy);
        float px = -dy / len * w / 2, py = dx / len * w / 2;
        quad(x0 + px, y0 + py, c, x0 - px, y0 - py, c, x1 - px, y1 - py, c, x1 + px, y1 + py, c);
    }

    /** Gebogene Feder mit Farbverlauf. */
    private static void feather(float ang, float len, float wid, int c0, int c1, int c2) {
        float a = (float) Math.toRadians(ang), dx = Mth.cos(a), dy = Mth.sin(a), px = -dy, py = dx;
        float hb = wid * 0.18f, hm = wid * 0.5f, ht = wid * 0.32f;
        float m = len * 0.5f, n = len * 0.88f;
        quad(px * hb, py * hb, c0, -px * hb, -py * hb, c0,
                dx * m - px * hm, dy * m - py * hm, c1, dx * m + px * hm, dy * m + py * hm, c1);
        quad(dx * m + px * hm, dy * m + py * hm, c1, dx * m - px * hm, dy * m - py * hm, c1,
                dx * n - px * ht, dy * n - py * ht, c2, dx * n + px * ht, dy * n + py * ht, c2);
        tri(dx * n + px * ht, dy * n + py * ht, c2, dx * n - px * ht, dy * n - py * ht, c2, dx * len, dy * len, c2);
    }

    private static void row(float start, float step, int count, float len0, float len1, float wid, float z,
                            int c0, int c1, int c2) {
        for (int k = 0; k < count; k++) {
            zoff = z + k * 0.02f;
            feather(start + step * k, Mth.lerp(k / (count - 1f), len0, len1), wid, c0, c1, c2);
        }
    }

    /** Spitze Klinge mit hellem Kern. */
    private static void blade(float ang, float len, float wid, int c0, int c1, int c2) {
        float a = (float) Math.toRadians(ang), dx = Mth.cos(a), dy = Mth.sin(a), px = -dy, py = dx;
        float hb = wid * 0.2f, hw = wid * 0.5f, hn = wid * 0.28f;
        float m = len * 0.3f, n = len * 0.65f;
        quad(px * hb, py * hb, c0, -px * hb, -py * hb, c0,
                dx * m - px * hw, dy * m - py * hw, c1, dx * m + px * hw, dy * m + py * hw, c1);
        quad(dx * m + px * hw, dy * m + py * hw, c1, dx * m - px * hw, dy * m - py * hw, c1,
                dx * n - px * hn, dy * n - py * hn, c2, dx * n + px * hn, dy * n + py * hn, c2);
        tri(dx * n + px * hn, dy * n + py * hn, c2, dx * n - px * hn, dy * n - py * hn, c2, dx * len, dy * len, c2);
        zoff += 0.15f;
        bar(dx * len * 0.1f, dy * len * 0.1f, dx * len * 0.85f, dy * len * 0.85f, 0.7f, mix(c1, 0xFFFFFF, 0.75f));
    }

    /** Blattförmiger Flügel, wie bei einer Libelle. */
    private static void leaf(float ang, float len, float wid, int c0, int c1, int c2) {
        float a = (float) Math.toRadians(ang), dx = Mth.cos(a), dy = Mth.sin(a), px = -dy, py = dx;
        int n = 12;
        for (int k = 0; k < n; k++) {
            float u0 = k / (float) n, u1 = (k + 1) / (float) n;
            float w0 = wid / 2 * (float) Math.pow(Math.sin(Math.PI * u0), 0.65), w1 = wid / 2 * (float) Math.pow(Math.sin(Math.PI * u1), 0.65);
            int k0 = u0 < 0.5f ? mix(c0, c1, u0 * 2) : mix(c1, c2, (u0 - 0.5f) * 2);
            int k1 = u1 < 0.5f ? mix(c0, c1, u1 * 2) : mix(c1, c2, (u1 - 0.5f) * 2);
            quad(dx * len * u0 + px * w0, dy * len * u0 + py * w0, k0, dx * len * u0 - px * w0, dy * len * u0 - py * w0, k0,
                    dx * len * u1 - px * w1, dy * len * u1 - py * w1, k1, dx * len * u1 + px * w1, dy * len * u1 + py * w1, k1);
        }
        zoff += 0.12f;
        bar(dx * len * 0.04f, dy * len * 0.04f, dx * len * 0.92f, dy * len * 0.92f, 0.5f, mix(c0, 0x000000, 0.2f));
    }

    private static void batWing(int bone, int c1, int c2) {
        float[][] tip = {{34, -14}, {33, -2}, {27, 9}, {17, 15}, {1, 10}};
        float wx = 21, wy = -17;
        zoff = 0;
        for (int i = 0; i < tip.length - 1; i++) {
            float mx = (tip[i][0] + tip[i + 1][0]) / 2, my = (tip[i][1] + tip[i + 1][1]) / 2;
            mx += (wx - mx) * 0.22f;
            my += (wy - my) * 0.22f;
            tri(wx, wy, c1, tip[i][0], tip[i][1], c2, mx, my, mix(c1, c2, 0.6f));
            tri(wx, wy, c1, mx, my, mix(c1, c2, 0.6f), tip[i + 1][0], tip[i + 1][1], c2);
        }
        tri(0, 0, c1, wx, wy, c1, 1, 10, c2);
        zoff = 0.2f;
        bar(0, 0, 11, -9, 2.2f, bone);
        bar(11, -9, wx, wy, 1.8f, bone);
        for (float[] t : tip) bar(wx, wy, t[0], t[1], 1.1f, bone);
        bar(wx, wy, wx + 3, wy - 3, 1.4f, bone);
    }

    public static void draw(PoseStack m, SubmitNodeCollector out, int light, Wardrobe.Item it, int sideIn, float lagIn) {
        side = sideIn;
        lag = lagIn;
        zoff = 0;
        QUADS.clear();
        int c0 = it.c1(), c1 = it.c2(), c2 = it.c3();
        boolean glow = true;
        switch (it.type()) {
            case "fan_phoenix" -> {
                row(-75, 15, 6, 16, 21, 6.5f, 0f, c0, c1, c2);
                row(-50, 17, 5, 12, 16, 6f, 0.3f, c0, c1, c2);
                row(-20, 20, 5, 9, 12, 5.5f, 0.6f, c0, c1, c2);
            }
            case "fan_raven" -> {
                glow = false;
                row(-85, 13, 8, 20, 27, 4.8f, 0f, c0, c1, c2);
                row(-62, 15, 7, 15, 22, 4.6f, 0.25f, c0, c1, c2);
                row(-35, 17, 6, 11, 16, 4.4f, 0.5f, c0, c1, c2);
                row(-5, 20, 5, 8, 12, 4f, 0.75f, c0, c1, c2);
            }
            case "bat" -> {
                glow = false;
                batWing(c0, c1, c2);
            }
            case "dragonfly" -> {
                float[][] w = {{-34, 27, 8}, {-12, 25, 7}, {14, 21, 7}, {34, 17, 6}};
                for (int i = 0; i < w.length; i++) {
                    zoff = i * 0.3f;
                    leaf(w[i][0], w[i][1], w[i][2], c0, c1, c2);
                }
            }
            case "blades" -> {
                float[][] w = {{-70, 30, 5.5f}, {-45, 28, 5.5f}, {-18, 25, 5f}, {10, 20, 4.5f}, {38, 15, 4f}};
                for (int i = 0; i < w.length; i++) {
                    zoff = i * 0.3f;
                    blade(w[i][0], w[i][1], w[i][2], c0, c1, c2);
                }
            }
            default -> { }
        }
        List<Quad> q = new ArrayList<>(QUADS);
        QUADS.clear();
        int l = glow ? LightCoordsUtil.FULL_BRIGHT : light;
        out.submitCustomGeometry(m, RenderTypes.entitySolid(WHITE), (pose, v) -> {
            for (Quad k : q) {
                for (int pass = 0; pass < 2; pass++) {
                    for (int j = 0; j < 4; j++) {
                        int i = pass == 0 ? j : 3 - j;
                        int col = k.c()[i];
                        v.addVertex(pose, k.p()[i * 3] / 16f, k.p()[i * 3 + 1] / 16f, k.p()[i * 3 + 2] / 16f)
                         .setColor((col >> 16) & 255, (col >> 8) & 255, col & 255, 255)
                         .setUv(0.5f, 0.5f)
                         .setOverlay(OverlayTexture.NO_OVERLAY)
                         .setLight(l)
                         .setNormal(pose, 0, 0, pass == 0 ? -1 : 1);
                    }
                }
            }
        });
    }
}
