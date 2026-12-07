package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static de.cosmetics.Wardrobe.*;

/** Zeichnet alle angezogenen Cosmetics. head/body = null heißt: Figur steht still (Vorschau). */
public final class Cosmetics {
    private static final int GLOW = LightCoordsUtil.FULL_BRIGHT;

    public static void draw(PoseStack m, SubmitNodeCollector out, int light, ModelPart head, ModelPart body, ModelPart legL, ModelPart legR, Look look,
                            float time, boolean fast, boolean wings) {
        Brush b = new Brush();
        part(m, head, look.height()[HATS]);
        hat(m, out, b, light, look.item(HATS, time), time);
        b.flush(m, out);
        m.popPose();

        part(m, head, look.height()[FACE]);
        face(b, light, look.item(FACE, time));
        b.flush(m, out);
        m.popPose();

        part(m, body, look.height()[BACK]);
        back(b, light, look.item(BACK, time), time, fast);
        b.flush(m, out);
        m.popPose();

        if (wings && look.selected()[WINGS] > 0) {
            part(m, body, look.height()[WINGS]);
            wing(m, out, b, look.item(WINGS, time), light, time, fast, 1);
            wing(m, out, b, look.item(WINGS, time), light, time, fast, -1);
            m.popPose();
        }

        part(m, null, look.height()[AURA]);
        aura(b, look.item(AURA, time), time, look.color()[AURA] == RGB);
        b.flush(m, out);
        m.popPose();

        if (look.selected()[PETS] > 0) {
            part(m, null, look.height()[PETS]);
            m.translate(11f / 16f, 24f / 16f, 0);
            Pets.draw(m, out, b, light, look.item(PETS, time), time);
            m.popPose();
        }

        part(m, head, look.height()[EXTRA]);
        headband(b, light, look.item(EXTRA, time), time);
        b.flush(m, out);
        m.popPose();

        if (look.selected()[SHOES] > 0) {
            for (int side : new int[]{-1, 1}) {
                ModelPart leg = side < 0 ? legR : legL;
                part(m, leg, look.height()[SHOES]);
                if (leg == null) m.translate(side * 0.125f, 0.75f, 0);
                shoes(b, light, look.item(SHOES, time), time, side);
                b.flush(m, out);
                m.popPose();
            }
        }
    }

    private static void part(PoseStack m, ModelPart p, int up) {
        m.pushPose();
        if (p != null) p.translateAndRotate(m);
        m.translate(0, -up / 16f, 0);
    }

    private static int mix(int a, int b, float t) {
        t = Mth.clamp(t, 0f, 1f);
        int r = (int) Mth.lerp(t, (a >> 16) & 255, (b >> 16) & 255);
        int g = (int) Mth.lerp(t, (a >> 8) & 255, (b >> 8) & 255);
        int bl = (int) Mth.lerp(t, a & 255, b & 255);
        return r << 16 | g << 8 | bl;
    }

    private record Strip(int col, int row, int length, int shade) {}
    private static final Map<String, List<Strip>> WING_CACHE = new HashMap<>();
    private static final int COLS = 52, ROWS = 64;

    /** Ober- und Unterkante der Flügelform an Position u (0 = Rücken, 1 = Spitze). */
    private static float[] edges(String type, float u) {
        return switch (type) {
            case "dragon" -> new float[]{-0.15f - 0.8f * Mth.sin(u * 2.2f),
                    0.15f + 0.65f * Math.abs(Mth.sin(u * 9.4f)) * (1 - u * 0.5f) - u * u * 0.55f};
            case "butterfly" -> new float[]{-0.15f - 0.8f * Mth.sin(u * 2.5f), 0.1f + 0.85f * Mth.sin(u * 3.6f)};
            case "crystal" -> {
                float tri = Math.abs((u * 5f) % 1f - 0.5f) * 2f;
                yield new float[]{-0.2f - 0.55f * u - 0.3f * (1 - tri), 0.2f + 0.7f * (1 - tri) * (1 - u) - 0.5f * u};
            }
            case "fairy" -> new float[]{-0.1f - 0.9f * Mth.sin(u * 2.9f), 0.05f + 0.6f * Mth.sin(u * 3.1f)};
            default -> new float[]{-0.1f - 0.75f * Mth.sin(u * 2.3f),
                    0.35f + 0.55f * Mth.sin(u * 2.6f) - 0.55f * u * u + 0.12f * Math.abs(Mth.sin(u * 22f))};
        };
    }

    /** Berechnet die Form nur einmal und fasst gleichfarbige Pixel zu Streifen zusammen. */
    private static List<Strip> buildWing(String type) {
        List<Strip> strips = new ArrayList<>();
        for (int col = 0; col < COLS; col++) {
            float u = col / (float) (COLS - 1);
            float[] e = edges(type, u);
            int start = 0, length = 0, last = 0;
            for (int row = 0; row <= ROWS; row++) {
                float v = (row - ROWS / 2) / (ROWS / 2f);
                boolean inside = row < ROWS && v >= e[0] && v <= e[1];
                int color = 0;
                if (inside) {
                    float depth = (v - e[0]) / Math.max(0.05f, e[1] - e[0]);
                    // Farbcode: 0-6 Verlauf, 10 Rand dunkel, 11 Rand hell, 20-26 Federschatten
                    color = Math.round(Mth.clamp(u * 0.6f + depth * 0.5f, 0f, 1f) * 6);
                    boolean topEdge = v - e[0] < 0.07f, bottomEdge = e[1] - v < 0.07f;
                    switch (type) {
                        case "dragon" -> { if (topEdge || col % 13 == 0) color = 10; }
                        case "butterfly" -> { if (topEdge || bottomEdge || u > 0.96f) color = 10; }
                        case "feather" -> {
                            if (col % 9 == 8 && depth > 0.5f) color += 20;
                            if (topEdge) color = 11;
                        }
                        default -> { if (topEdge || bottomEdge) color = 11; }
                    }
                }
                if (length > 0 && (!inside || color != last)) {
                    strips.add(new Strip(col, start, length, last));
                    length = 0;
                }
                if (inside) {
                    if (length == 0) start = row;
                    length++;
                    last = color;
                }
            }
        }
        return strips;
    }

    /** 0 = steht, 1 = läuft/rennt; wird vom Renderer gesetzt. */
    public static float speed;

    private static int shade(Item it, int code) {
        if (code == 10) return it.c1();
        if (code == 11) return mix(it.c1(), 0xFFFFFF, 0.6f);
        float t = (code % 20) / 6f;
        int color = t < 0.5f ? mix(it.c1(), it.c2(), t * 2) : mix(it.c2(), it.c3(), (t - 0.5f) * 2);
        return code >= 20 ? mix(color, 0x000000, 0.12f) : color;
    }

    private static void wing(PoseStack m, SubmitNodeCollector out, Brush b, Item it, int light, float time, boolean fast, int side) {
        float speed = fast ? 0.45f : 0.11f;
        float beat = Mth.sin(time * speed);
        float lag = Mth.sin(time * speed - 1.1f);
        int glow = it.type().equals("crystal") || it.type().equals("fairy") ? GLOW : light;
        m.pushPose();
        m.translate(side / 16f, 3f / 16f, 2.8f / 16f);
        m.rotateDegrees(Axis.YP, -side * (26f + beat * (fast ? 26f : 15f)));
        if (Smooth.handles(it.type())) {
            Smooth.draw(m, out, light, it, side, lag);
            m.popPose();
            return;
        }
        float s = 0.43f;
        for (Strip strip : WING_CACHE.computeIfAbsent(it.type(), Cosmetics::buildWing)) {
            float u = strip.col() / (float) (COLS - 1);
            float x = strip.col() * s * side - (side > 0 ? 0 : s);
            float z = u * u * lag * 3.5f; // weiche Biegung zur Spitze
            b.box(glow, x, (strip.row() - ROWS / 2) * s, z, s, strip.length() * s, 0.6f, shade(it, strip.shade()));
        }
        b.flush(m, out);
        m.popPose();
    }

    private static void hat(PoseStack m, SubmitNodeCollector out, Brush b, int l, Item it, float time) {
        int a = it.c1(), d = it.c2(), x = it.c3();
        switch (it.type()) {
            case "halo" -> {
                float bob = Mth.sin(time * 0.1f) * 0.6f;
                ring(b, GLOW, -13f + bob, 0.7f, 0.6f, a);
                ring(b, GLOW, -13.4f + bob, 0.3f, 0.35f, d);
            }
            case "pirate" -> {
                b.box(l, -4.6f, -9f, -4.6f, 9.2f, 2f, 9.2f, a);
                b.box(l, -7f, -10.5f, -3f, 14f, 2.2f, 6f, a);
                b.box(l, -5f, -12.5f, -3.5f, 10f, 2.4f, 7f, a);
                b.box(l, -1f, -11.6f, -3.9f, 2f, 1.8f, 0.4f, d);
                b.box(l, -2.2f, -11f, -4f, 4.4f, 0.5f, 0.3f, d);
                b.box(l, -4.8f, -9.5f, -4.7f, 9.6f, 0.6f, 0.2f, x);
            }
            case "chef" -> {
                b.box(l, -4.5f, -9.2f, -4.5f, 9f, 2f, 9f, d);
                b.box(l, -5f, -13f, -5f, 10f, 4f, 10f, a);
                b.box(l, -4f, -16f, -4f, 8f, 3.4f, 8f, a);
                b.box(l, -5.4f, -14.5f, -2f, 1f, 3f, 4f, a);
                b.box(l, 4.4f, -14.5f, -2f, 1f, 3f, 4f, a);
            }
            case "knight" -> {
                b.box(l, -4.7f, -9.5f, -4.7f, 9.4f, 5f, 9.4f, a);
                b.box(l, -4.9f, -9.8f, -4.9f, 9.8f, 1.2f, 9.8f, d);
                b.box(l, -3.8f, -6f, -5f, 7.6f, 0.8f, 0.4f, 0x0E0E12);
                b.box(l, -0.4f, -9.8f, -5f, 0.8f, 5.5f, 0.4f, d);
                b.box(l, -0.8f, -13f, -2f, 1.6f, 3.5f, 5f, x);
                b.box(l, -0.8f, -15f, 1.5f, 1.6f, 3f, 3f, x);
            }
            case "tophat" -> {
                b.box(l, -6, -9, -6, 12, 1, 12, d);
                b.box(l, -4, -16, -4, 8, 7, 8, a);
                b.box(l, -4.2f, -11, -4.2f, 8.4f, 1.5f, 8.4f, x);
            }
            case "cap" -> {
                b.box(l, -4.4f, -10, -4.4f, 8.8f, 2.2f, 8.8f, a);
                b.box(l, -3, -11, -3, 6, 1, 6, a);
                b.box(l, -3.5f, -8.8f, -7, 7, 0.8f, 2.8f, d);
                b.box(l, -1, -9.8f, -4.8f, 2, 1.4f, 0.5f, x);
            }
            case "wizard" -> {
                b.box(l, -7, -9, -7, 14, 1, 14, d);
                b.box(l, -4.3f, -12, -4.3f, 8.6f, 3, 8.6f, a);
                b.box(l, -3, -15, -2.5f, 6, 3, 6, a);
                b.box(l, -2, -18, -0.5f, 4, 3, 4, a);
                b.box(l, -1, -20, 2, 2, 2, 3, d);
                b.box(GLOW, -1, -11.5f, -4.7f, 2, 2, 0.5f, x);
            }
            case "beanie" -> {
                // gerippter Umschlag, darüber eine runde, leicht nach hinten fallende Mütze
                b.box(l, -4.7f, -8.4f, -4.7f, 9.4f, 1.9f, 9.4f, d);
                for (float r = -4.2f; r < 4.5f; r += 1.4f) {
                    b.box(l, r, -8.3f, -4.9f, 0.6f, 1.7f, 9.8f, a);
                    b.box(l, -4.9f, -8.3f, r, 9.8f, 1.7f, 0.6f, a);
                }
                b.box(l, -4.6f, -9.7f, -4.6f, 9.2f, 1.3f, 9.2f, a);
                b.box(l, -4.1f, -10.6f, -3.8f, 8.2f, 0.9f, 8.4f, a);
                b.box(l, -3.3f, -11.3f, -2.4f, 6.6f, 0.7f, 7.2f, a);
                b.box(l, -2.2f, -11.8f, -0.4f, 4.4f, 0.5f, 5.2f, a);
            }
            case "phones" -> {
                b.box(l, -5, -9.6f, -1, 10, 1, 2, d);
                b.box(l, -5.2f, -9, -1, 1, 4, 2, d);
                b.box(l, 4.2f, -9, -1, 1, 4, 2, d);
                b.box(l, -6, -6, -2, 2, 4, 4, a);
                b.box(l, 4, -6, -2, 2, 4, 4, a);
                float pulse = 1 + Math.abs(Mth.sin(time * 0.2f));
                b.box(GLOW, -6.3f, -4 - pulse, -1, 0.4f, pulse * 2, 2, x);
                b.box(GLOW, 5.9f, -4 - pulse, -1, 0.4f, pulse * 2, 2, x);
            }
            case "crown" -> {
                float lum = (((a >> 16) & 255) + ((a >> 8) & 255) + (a & 255)) / 765f;
                int shine = mix(a, 0xFFFFFF, 0.9f * lum * lum), dark = mix(d, 0x000000, 0.25f);
                for (int side = 0; side < 4; side++) {
                    b.flush(m, out);
                    m.pushPose();
                    m.rotateDegrees(Axis.YP, side * 90f);
                    b.box(l, -4.8f, -9.6f, -4.8f, 9.6f, 1.6f, 0.7f, a);
                    b.box(l, -4.9f, -8.3f, -4.9f, 9.8f, 0.5f, 0.8f, dark);
                    b.box(l, -4.9f, -9.8f, -4.9f, 9.8f, 0.4f, 0.8f, shine);
                    b.box(l, -4.8f, -10.6f, -4.8f, 1.6f, 0.9f, 0.7f, a);
                    b.box(l, -4.8f, -11.3f, -4.8f, 0.8f, 0.7f, 0.7f, shine);
                    b.box(l, -1.4f, -10.5f, -4.8f, 2.8f, 0.8f, 0.7f, a);
                    b.box(l, -0.7f, -11.2f, -4.8f, 1.4f, 0.7f, 0.7f, a);
                    b.box(GLOW, -0.35f, -11.8f, -4.8f, 0.7f, 0.7f, 0.7f, shine);
                    b.box(GLOW, -0.8f, -9.5f, -5.1f, 1.6f, 1.1f, 0.4f, x);
                    b.box(GLOW, -3.2f, -9.2f, -5.0f, 0.7f, 0.7f, 0.3f, x);
                    b.box(GLOW, 2.5f, -9.2f, -5.0f, 0.7f, 0.7f, 0.3f, x);
                    b.flush(m, out);
                    m.popPose();
                }
            }
            case "propeller" -> {
                b.box(l, -4.4f, -10, -4.4f, 8.8f, 2.2f, 8.8f, a);
                b.box(l, -3, -11, -3, 6, 1, 6, d);
                b.box(l, -0.4f, -13, -0.4f, 0.8f, 2, 0.8f, 0x999999);
                b.flush(m, out);
                m.pushPose();
                m.rotateDegrees(Axis.YP, time * 30f);
                b.box(l, -5, -13.4f, -0.8f, 5, 0.4f, 1.6f, x);
                b.box(l, 0, -13.4f, -0.8f, 5, 0.4f, 1.6f, 0x3FBF5A);
                b.flush(m, out);
                m.popPose();
            }
            case "helmet" -> {
                b.box(l, -5.5f, -8.8f, -6, 11, 1, 11.5f, d);
                b.box(l, -4.5f, -11, -4.5f, 9, 2.2f, 9, a);
                b.box(l, -1, -12, -4.7f, 2, 1, 9.4f, a);
                b.box(GLOW, -1.5f, -11, -5.4f, 3, 2, 1, x);
            }
            case "horns" -> {
                for (int s : new int[]{-1, 1}) {
                    b.box(l, s * 3 - 1, -10, -3, 2, 2, 2, d);
                    b.box(l, s * 4 - 0.8f, -11.8f, -2.8f, 1.6f, 2, 1.6f, a);
                    b.box(GLOW, s * 4.4f - 0.5f, -13.5f, -2.5f, 1, 1.8f, 1, x);
                }
            }
            case "cat" -> {
                for (int s : new int[]{-1, 1}) {
                    b.box(l, s * 2.8f - 1.5f, -10, -1, 3, 2, 1.5f, a);
                    b.box(l, s * 3.2f - 0.8f, -11.5f, -1, 1.6f, 1.5f, 1.5f, a);
                    b.box(l, s * 2.8f - 0.6f, -9.6f, -1.2f, 1.2f, 1.6f, 0.3f, d);
                }
            }
            case "bunny" -> {
                float wob = Mth.sin(time * 0.1f) * 0.4f;
                for (int s : new int[]{-1, 1}) {
                    b.box(l, s * 2 - 1 + s * wob, -15, -0.5f, 2, 7, 1, a);
                    b.box(l, s * 2 - 0.5f + s * wob, -14, -0.7f, 1, 5, 0.3f, d);
                }
            }
            case "cowboy" -> {
                b.box(l, -7, -9, -6, 14, 0.8f, 12, a);
                b.box(l, -7.5f, -10.2f, -5, 1.5f, 1.2f, 10, a);
                b.box(l, 6, -10.2f, -5, 1.5f, 1.2f, 10, a);
                b.box(l, -4, -13, -4, 8, 4, 8, a);
                b.box(l, -4.2f, -10.5f, -4.2f, 8.4f, 1.2f, 8.4f, d);
                b.box(GLOW, -0.7f, -10.6f, -4.5f, 1.4f, 1.4f, 0.4f, x);
            }
            case "santa" -> {
                b.box(l, -4.6f, -9.8f, -4.6f, 9.2f, 2, 9.2f, d);
                b.box(l, -3.8f, -12, -3.8f, 7.6f, 2.2f, 7.6f, a);
                b.box(l, -2.5f, -14, -2, 5, 2, 5, a);
                b.box(l, 0, -14.5f, 1, 5, 2, 2.5f, a);
                b.box(l, 4.5f, -13.5f + Mth.sin(time * 0.15f) * 0.5f, 1, 2.5f, 2.5f, 2.5f, d);
            }
            default -> { }
        }
    }

    private static void face(Brush b, int l, Item it) {
        int a = it.c1(), d = it.c2();
        switch (it.type()) {
            case "glasses" -> {
                b.box(l, -3.8f, -4.8f, -4.7f, 3.2f, 2.2f, 0.4f, d);
                b.box(l, 0.6f, -4.8f, -4.7f, 3.2f, 2.2f, 0.4f, d);
                b.box(l, -4.2f, -5.2f, -4.8f, 8.4f, 0.6f, 0.5f, a);
            }
            case "visor" -> {
                b.box(GLOW, -4.4f, -5, -4.9f, 8.8f, 1.8f, 0.5f, a);
                b.box(GLOW, -3.5f, -4.5f, -5.1f, 3, 0.4f, 0.3f, 0xFFFFFF);
                b.box(l, -4.8f, -5, -4.6f, 0.5f, 1.8f, 4, d);
                b.box(l, 4.3f, -5, -4.6f, 0.5f, 1.8f, 4, d);
            }
            case "mask" -> {
                b.box(l, -4.2f, -3, -4.6f, 8.4f, 3, 0.4f, a);
                b.box(l, -4.2f, -2, -4.8f, 8.4f, 0.4f, 0.3f, d);
                b.box(l, -4.4f, -3, -4.4f, 0.3f, 0.6f, 5, d);
                b.box(l, 4.1f, -3, -4.4f, 0.3f, 0.6f, 5, d);
            }
            case "mustache" -> {
                b.box(l, -2.5f, -2.6f, -4.6f, 5, 0.9f, 0.5f, a);
                b.box(l, -3.2f, -2.2f, -4.6f, 1, 1.2f, 0.5f, a);
                b.box(l, 2.2f, -2.2f, -4.6f, 1, 1.2f, 0.5f, a);
            }
            case "beard" -> {
                b.box(l, -4.2f, -2.4f, -4.8f, 8.4f, 3, 0.8f, a);
                b.box(l, -3, 0.5f, -4.8f, 6, 2, 0.8f, d);
                b.box(l, -1.5f, 2.5f, -4.8f, 3, 1.5f, 0.8f, a);
            }
            case "shades" -> {
                b.box(l, -4.2f, -4.9f, -4.8f, 3.8f, 2.4f, 0.5f, a);
                b.box(l, 0.4f, -4.9f, -4.8f, 3.8f, 2.4f, 0.5f, a);
                b.box(l, -0.4f, -4.6f, -4.8f, 0.8f, 0.6f, 0.5f, a);
                b.box(GLOW, -3.6f, -4.5f, -5.05f, 1.2f, 0.4f, 0.2f, 0x9AA6FF);
                b.box(GLOW, 1f, -4.5f, -5.05f, 1.2f, 0.4f, 0.2f, 0x9AA6FF);
                b.box(l, -4.6f, -4.8f, -4.6f, 0.5f, 0.6f, 4f, d);
                b.box(l, 4.1f, -4.8f, -4.6f, 0.5f, 0.6f, 4f, d);
            }
            case "hearts" -> {
                for (int s : new int[]{-1, 1}) {
                    float cx = s * 2f;
                    b.box(GLOW, cx - 1.6f, -4.9f, -4.9f, 1.3f, 1.5f, 0.5f, a);
                    b.box(GLOW, cx + 0.3f, -4.9f, -4.9f, 1.3f, 1.5f, 0.5f, a);
                    b.box(GLOW, cx - 1.6f, -3.6f, -4.9f, 3.2f, 1f, 0.5f, a);
                    b.box(GLOW, cx - 0.7f, -2.7f, -4.9f, 1.4f, 0.8f, 0.5f, d);
                }
                b.box(l, -0.5f, -4.4f, -4.8f, 1f, 0.5f, 0.5f, a);
            }
            case "monocle" -> {
                b.box(l, 0.3f, -5.4f, -4.9f, 3.6f, 0.5f, 0.4f, a);
                b.box(l, 0.3f, -2.7f, -4.9f, 3.6f, 0.5f, 0.4f, a);
                b.box(l, 0.3f, -5.4f, -4.9f, 0.5f, 3.2f, 0.4f, a);
                b.box(l, 3.4f, -5.4f, -4.9f, 0.5f, 3.2f, 0.4f, a);
                b.box(GLOW, 0.8f, -4.9f, -4.8f, 2.6f, 2.2f, 0.2f, d);
                b.box(l, 3.6f, -2.5f, -4.9f, 0.35f, 5f, 0.3f, a);
            }
            case "fangs" -> {
                b.box(l, -1.9f, -1.2f, -4.8f, 1f, 1.8f, 0.4f, a);
                b.box(l, 0.9f, -1.2f, -4.8f, 1f, 1.8f, 0.4f, a);
                b.box(l, -1.9f, 0.6f, -4.8f, 1f, 0.5f, 0.4f, d);
                b.box(l, 0.9f, 0.6f, -4.8f, 1f, 0.5f, 0.4f, d);
            }
            case "nose" -> b.box(l, -1, -3.8f, -5.6f, 2, 2, 1.6f, a);
            case "patch" -> {
                b.box(l, -3.6f, -5, -4.6f, 3, 2.6f, 0.4f, a);
                b.box(l, -4.2f, -5.6f, -4.4f, 8.4f, 0.5f, 0.3f, a);
            }
            default -> { }
        }
    }

    private static void back(Brush b, int l, Item it, float time, boolean fast) {
        int a = it.c1(), d = it.c2(), x = it.c3();
        switch (it.type()) {
            case "cape" -> {
                for (int i = 0; i < 20; i++) {
                    float wave = Mth.sin(time * (fast ? 0.4f : 0.1f) - i * 0.3f) * i * 0.05f;
                    float z = 2.2f + i * (fast ? 0.45f : 0.1f) + wave;
                    b.box(l, -4.5f, i * 0.9f, z, 9, 0.95f, 0.5f, mix(a, d, i / 19f));
                    b.box(l, -4.7f, i * 0.9f, z, 0.4f, 0.95f, 0.65f, x);
                    b.box(l, 4.3f, i * 0.9f, z, 0.4f, 0.95f, 0.65f, x);
                }
            }
            case "backpack" -> {
                b.box(l, -3.5f, 1, 2.2f, 7, 9, 3, a);
                b.box(l, -3.7f, 0.8f, 2.1f, 7.4f, 3, 3.4f, d);
                b.box(l, -2.5f, 6, 5.2f, 5, 3, 1, d);
                b.box(l, -0.6f, 3.2f, 5.5f, 1.2f, 1.6f, 0.4f, x);
            }
            case "tail" -> {
                for (int i = 0; i < 14; i++) {
                    float sway = Mth.sin(time * 0.12f - i * 0.25f) * i * 0.22f;
                    float size = 1.5f + Mth.sin(i / 13f * 3f) * 1.8f;
                    b.box(l, sway - size / 2, 10.5f - i * i * 0.035f, 2 + i * 0.85f, size, size, 1.1f, i > 10 ? d : a);
                }
            }
            case "quiver" -> {
                b.box(l, -1.5f, 1f, 2.3f, 3.2f, 9f, 2.6f, a);
                b.box(l, -1.7f, 0.6f, 2.2f, 3.6f, 1f, 2.8f, d);
                for (int i = 0; i < 3; i++) {
                    b.box(l, -1f + i * 1.1f, -2f - i * 0.4f, 3.2f, 0.4f, 3.2f, 0.4f, x);
                    b.box(l, -1.2f + i * 1.1f, -3.2f - i * 0.4f, 3.1f, 0.8f, 1.2f, 0.6f, 0xD3212C);
                }
                b.box(l, -4.4f, 1.2f, -2.5f, 0.6f, 0.6f, 0.2f, d);
            }
            case "shield" -> {
                b.box(l, -4f, 1.5f, 2.3f, 8f, 9f, 1.2f, a);
                b.box(l, -3f, 10.5f, 2.3f, 6f, 1.5f, 1.2f, a);
                b.box(l, -1.5f, 12f, 2.3f, 3f, 1f, 1.2f, a);
                b.box(l, -4.3f, 1.2f, 2.2f, 8.6f, 0.7f, 1.4f, d);
                b.box(l, -4.3f, 1.2f, 2.2f, 0.7f, 9.5f, 1.4f, d);
                b.box(l, 3.6f, 1.2f, 2.2f, 0.7f, 9.5f, 1.4f, d);
                b.box(GLOW, -0.6f, 3f, 3.5f, 1.2f, 7f, 0.4f, x);
                b.box(GLOW, -2.5f, 5.2f, 3.5f, 5f, 1.2f, 0.4f, x);
            }
            case "jetpack" -> {
                for (int s : new int[]{-1, 1}) {
                    b.box(l, s * 2.2f - 1.6f, 1, 2.2f, 3.2f, 9, 3, a);
                    b.box(l, s * 2.2f - 1, 10, 2.7f, 2, 1.5f, 2, d);
                    float flame = (fast ? 6 : 2) + Mth.sin(time * 1.7f + s) * 0.8f;
                    b.box(GLOW, s * 2.2f - 0.8f, 11.5f, 2.9f, 1.6f, flame, 1.6f, x);
                    b.box(GLOW, s * 2.2f - 0.4f, 11.5f + flame, 3.3f, 0.8f, 1.5f, 0.8f, 0xFFF09A);
                }
                b.box(l, -1, 3, 2.1f, 2, 4, 2, d);
            }
            default -> { }
        }
    }

    private static int cc(boolean rgb, int col, float y, int i) {
        if (!rgb) return col;
        // unten Rot, nach oben einmal durch den Regenbogen; gleiche Höhe = fast gleiche Farbe
        float frac = Mth.clamp((24f - y) / 36f, 0f, 1f);
        float sat = Mth.clamp(0.8f + 0.18f * Mth.sin(i * 1.7f), 0f, 1f);
        float val = Mth.clamp(0.88f + 0.12f * Mth.sin(i * 2.3f), 0f, 1f);
        return hsv(frac * 0.82f, sat, val);
    }

    private static void aura(Brush b, Item it, float time, boolean rgb) {
        if (it.type().equals("none")) return;
        int[] c = {it.c1(), it.c2(), it.c3()};
        int[] rainbow = {0xFF3B55, 0xFF8A00, 0xFFE23D, 0x35D07A, 0x2E9BFF, 0xA65CFF};
        for (int i = 0; i < 24; i++) {
            float p = (time * 0.012f + i * 0.618f) % 1f;
            float ang = i * 2.4f + time * 0.03f;
            float r = 10 + (i % 5);
            int col = c[i % 3];
            float x = Mth.cos(ang) * r, z = Mth.sin(ang) * r, y, s = 1;
            switch (it.type()) {
                case "noble" -> {
                    // dunkler Rauch mit roten und goldenen Funken, passt zum schwarzen Zylinder
                    ang = i * 0.8f + time * 0.05f;
                    r = 8 + p * 4;
                    x = Mth.cos(ang) * r; z = Mth.sin(ang) * r; y = 24 - p * 36;
                    if (i % 3 == 0) { col = c[0]; s = 2.6f * (1 - p) + 0.6f; }
                    else { col = c[i % 3]; s = 0.8f; }
                }
                case "rise" -> { y = 24 - p * 34; s = 1.8f * (1 - p) + 0.4f; }
                case "fall" -> { y = -12 + p * 36; x += Mth.sin(time * 0.1f + i) * 1.5f; s = 0.9f; }
                case "orbit" -> { y = (i % 9) * 3.6f - 6; s = 0.6f + Math.abs(Mth.sin(time * 0.15f + i)); }
                case "hearts" -> {
                    if (i >= 10) continue;
                    y = 20 - p * 30;
                    b.box(GLOW, x - 1.4f, y, z, 1.2f, 1.2f, 0.8f, cc(rgb, col, y, i));
                    b.box(GLOW, x + 0.2f, y, z, 1.2f, 1.2f, 0.8f, cc(rgb, col, y, i));
                    b.box(GLOW, x - 1.4f, y + 1, z, 2.8f, 1, 0.8f, cc(rgb, col, y, i));
                    b.box(GLOW, x - 0.6f, y + 2, z, 1.2f, 0.8f, 0.8f, cc(rgb, col, y, i));
                    continue;
                }
                case "spiral" -> {
                    ang = i * 0.5f + time * 0.08f;
                    r = 7 + i * 0.25f;
                    x = Mth.cos(ang) * r; z = Mth.sin(ang) * r; y = 22 - i * 0.9f;
                }
                case "rainbow" -> {
                    ang = i / 24f * 6.283f + time * 0.06f;
                    x = Mth.cos(ang) * 12; z = Mth.sin(ang) * 12;
                    y = 12 + Mth.sin(ang * 2 + time * 0.05f) * 6;
                    col = rainbow[(i / 4) % 6]; s = 1.6f;
                }
                case "bolt" -> {
                    if (((int) (time * 0.5f) + i) % 4 != 0) continue;
                    y = (i % 12) * 3 - 8;
                    b.box(GLOW, x, y, z, 0.5f, 2.5f, 0.5f, cc(rgb, col, y, i));
                    b.box(GLOW, x + 0.5f, y + 2, z, 0.5f, 2.5f, 0.5f, cc(rgb, col, y, i));
                    continue;
                }
                case "ring" -> {
                    ang = i / 24f * 6.283f + time * 0.04f;
                    float rr = i % 2 == 0 ? 11 : 13;
                    x = Mth.cos(ang) * rr; z = Mth.sin(ang) * rr;
                    y = 23 - Math.abs(Mth.sin(time * 0.1f + i * 0.5f)) * 2; s = 1.5f;
                }
                default -> { continue; }
            }
            b.box(GLOW, x - s / 2, y, z - s / 2, s, s, s, cc(rgb, col, y, i));
        }
    }

    private static void ring(Brush b, int l, float y, float h, float pad, int c) {
        b.box(l, -4.55f - pad, y, -4.55f - pad, 9.1f + 2 * pad, h, 0.6f + 2 * pad, c);
        b.box(l, -4.55f - pad, y, 3.95f - pad, 9.1f + 2 * pad, h, 0.6f + 2 * pad, c);
        b.box(l, -4.55f - pad, y, -3.95f, 0.6f + 2 * pad, h, 7.9f, c);
        b.box(l, 3.95f - pad, y, -3.95f, 0.6f + 2 * pad, h, 7.9f, c);
    }

    private static void tails(Brush b, int l, int c, float time, int n) {
        b.box(l, -1, -7.2f, 4.0f, 2, 2, 1.1f, c);
        for (int s : new int[]{-1, 1})
            for (int i = 0; i < n; i++) {
                float sw = Mth.sin(time * 0.16f - i * 0.5f) * i * 0.28f;
                b.box(l, s * 0.9f - 0.6f + sw, -6.6f + i * 1.15f, 4.4f + i * 0.35f, 1.2f, 1.2f, 0.5f, c);
            }
    }

    private static void headband(Brush b, int l, Item it, float time) {
        if (it.type().equals("none")) return;
        int a = it.c1(), d = it.c2(), x = it.c3();
        ring(b, l, -7.4f, 1.6f, 0.12f, a);
        switch (it.type()) {
            case "ninja" -> {
                b.box(l, -2.6f, -7.7f, -4.95f, 5.2f, 2.2f, 0.4f, d);
                b.box(GLOW, -0.5f, -7.1f, -5.25f, 1f, 1.2f, 0.25f, x);
                tails(b, l, a, time, 6);
            }
            case "sport" -> {
                ring(b, l, -6.95f, 0.45f, 0.08f, d);
                ring(b, l, -6.05f, 0.3f, 0.08f, x);
            }
            case "bandana" -> {
                b.box(l, -4.9f, -9f, -4.9f, 9.8f, 1.8f, 9.8f, a);
                for (int i = -3; i <= 3; i += 2)
                    for (int j = -3; j <= 3; j += 2)
                        if (((i + j) / 2) % 2 == 0) b.box(l, i - 0.5f, -9.25f, j - 0.5f, 1f, 0.25f, 1f, d);
                ring(b, l, -6.2f, 0.45f, 0.08f, x);
                tails(b, l, a, time, 5);
            }
            case "hero" -> {
                b.box(l, -1.4f, -7.6f, -4.95f, 2.8f, 2.1f, 0.3f, d);
                b.box(GLOW, -0.9f, -7.3f, -5.2f, 1.8f, 1.5f, 0.4f, x);
                tails(b, l, d, time, 8);
            }
            default -> { }
        }
    }

    /** Schuhe im Koordinatensystem des Beins: Ursprung an der Hüfte, Fuß bei y = 12. */
    private static void shoes(Brush b, int l, Item it, float time, int side) {
        int a = it.c1(), d = it.c2(), x = it.c3();
        switch (it.type()) {
            case "sneakers" -> {
                b.box(l, -2.55f, 11f, -3.7f, 5.1f, 1f, 6.2f, d);
                b.box(l, -2.5f, 9f, -2.5f, 5f, 2f, 5f, a);
                b.box(l, -2.45f, 9.6f, -3.6f, 4.9f, 1.4f, 1.2f, a);
                b.box(l, -2.6f, 9.5f, -1.3f, 5.2f, 0.6f, 1.6f, x);
                b.box(l, -1f, 8.9f, -2.6f, 2f, 0.3f, 1.4f, 0xFFFFFF);
            }
            case "boots" -> {
                b.box(l, -2.6f, 5.5f, -2.6f, 5.2f, 6f, 5.2f, a);
                b.box(l, -2.75f, 4.9f, -2.75f, 5.5f, 1.1f, 5.5f, d);
                b.box(l, -2.65f, 11f, -3.7f, 5.3f, 1f, 6.3f, d);
                b.box(l, -2.6f, 9f, -3.6f, 5.2f, 2f, 1.1f, a);
                b.box(l, -2.7f, 7.4f, -2.7f, 5.4f, 0.6f, 5.4f, x);
                b.box(GLOW, -0.6f, 7.2f, -2.9f, 1.2f, 1f, 0.3f, x);
            }
            case "rocket" -> {
                b.box(l, -2.6f, 6.5f, -2.6f, 5.2f, 5f, 5.2f, a);
                b.box(l, -2.65f, 11f, -3.5f, 5.3f, 1f, 6f, d);
                b.box(l, -2.6f, 9.3f, -3.5f, 5.2f, 1.7f, 1f, a);
                b.box(l, -1.3f, 7.5f, 2.6f, 2.6f, 3.6f, 1.6f, d);
                float flame = 1.5f + Mth.sin(time * 1.7f + side) * 0.5f + speed * 3f;
                b.box(GLOW, -1.8f, 12f, -1.2f, 3.6f, flame, 2.4f, x);
                b.box(GLOW, -1f, 12f + flame, -0.6f, 2f, 1.2f, 1.2f, 0xFFF09A);
            }
            case "hover" -> {
                float y = 12.8f + Mth.sin(time * 0.12f + side) * 0.4f;
                for (int i = 0; i < 2; i++) {
                    float p = i * 0.9f, yy = y + i * 1.3f;
                    int c = i == 0 ? a : d;
                    b.box(GLOW, -3.3f + p, yy, -3.5f + p, 6.6f - 2 * p, 0.5f, 0.8f, c);
                    b.box(GLOW, -3.3f + p, yy, 2.7f - p, 6.6f - 2 * p, 0.5f, 0.8f, c);
                    b.box(GLOW, -3.3f + p, yy, -3.5f + p, 0.8f, 0.5f, 7f - 2 * p, c);
                    b.box(GLOW, 2.5f - p, yy, -3.5f + p, 0.8f, 0.5f, 7f - 2 * p, c);
                }
                b.box(GLOW, -2.2f, y + 0.5f, -2.5f, 4.4f, 0.2f, 5f, x);
            }
            case "sandals" -> {
                b.box(l, -2.6f, 11.1f, -3.4f, 5.2f, 0.9f, 6f, d);
                b.box(l, -2.6f, 9.4f, -2.6f, 5.2f, 0.5f, 5.2f, a);
                b.box(l, -2.6f, 7.4f, -2.6f, 5.2f, 0.5f, 5.2f, a);
                b.box(l, -2.6f, 9.4f, -2.6f, 0.5f, 1.8f, 0.5f, a);
                b.box(GLOW, -0.7f, 7.2f, -2.9f, 1.4f, 1.4f, 0.4f, x);
                for (int i = 0; i < 4; i++) {
                    float len = 1.8f + i * 0.9f, flap = Mth.sin(time * 0.25f + side) * 0.35f * i;
                    int c = mix(x, d, i / 4f);
                    b.box(GLOW, side > 0 ? 2.6f : -2.6f - len, 8.4f - i * 0.9f + flap, 0.6f + i * 0.5f, len, 0.7f, 2.2f, c);
                }
            }
            default -> { }
        }
    }
}
