package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;

/** Begleiter. Ursprung = Boden unter dem Tier, y nach oben ist negativ, Blick nach -z. */
public final class Pets {
    private static final int BLACK = 0x15151A, WHITE = 0xFFFFFF, PINK = 0xFF9EB0;

    public static void draw(PoseStack m, SubmitNodeCollector out, Brush b, int l, Wardrobe.Item it, float time) {
        switch (it.type()) {
            case "cat" -> VanillaPets.cat(m, out, it.name(), time);
            case "dog" -> VanillaPets.wolf(m, out, it.name(), time);
            case "hamster" -> hamster(b, l, it, time);
            case "owl" -> owl(m, out, b, l, it, time);
            default -> { }
        }
        b.flush(m, out);
    }

    /** Quader mit abgeschrägten Kanten. */
    private static void round(Brush b, int l, float x, float y, float z, float w, float h, float d, int c) {
        float e = 0.45f;
        b.box(l, x + e, y, z + e, w - 2 * e, h, d - 2 * e, c);
        b.box(l, x, y + e, z + e, w, h - 2 * e, d - 2 * e, c);
        b.box(l, x + e, y + e, z, w - 2 * e, h - 2 * e, d, c);
    }

    /** Zwei Augen mit Glanzpunkt, blinzeln ab und zu. */
    private static void eyes(Brush b, int l, float gap, float y, float z, float size, int iris, float time) {
        boolean blink = time % 80f < 3f;
        for (int s : new int[]{-1, 1}) {
            float x = s * gap - size / 2;
            if (blink) {
                b.box(l, x, y + size / 2, z - 0.12f, size, 0.25f, 0.2f, BLACK);
                continue;
            }
            b.box(l, x, y, z - 0.1f, size, size, 0.2f, iris);
            b.box(l, x + size * 0.25f, y + size * 0.1f, z - 0.18f, size * 0.5f, size * 0.85f, 0.15f, BLACK);
            b.box(l, x + size * 0.2f, y + size * 0.12f, z - 0.24f, size * 0.28f, size * 0.28f, 0.1f, WHITE);
        }
    }

    private static void cat(Brush b, int l, Wardrobe.Item it, float time) {
        int fur = it.c1(), stripe = it.c2(), light = it.c3();
        float breathe = Mth.sin(time * 0.12f) * 0.12f;
        for (int s : new int[]{-1, 1}) {
            for (float z : new float[]{-2.6f, 2.2f}) {
                b.box(l, s * 1.5f - 0.7f, -3.2f, z, 1.4f, 2.5f, 1.4f, fur);
                b.box(l, s * 1.5f - 0.75f, -0.8f, z - 0.25f, 1.5f, 0.8f, 1.7f, light);
            }
        }
        round(b, l, -2.5f, -7f - breathe, -3.2f, 5, 4.2f + breathe, 7.4f, fur);
        b.box(l, -1.5f, -2.95f, -2.6f, 3, 0.25f, 5.8f, light);
        for (int i = 0; i < 3; i++) b.box(l, -2.2f, -7.1f - breathe, -0.8f + i * 1.7f, 4.4f, 0.3f, 0.7f, stripe);
        b.box(l, -1.6f, -6.2f, -3.35f, 3.2f, 3, 0.3f, light);
        // Kopf
        round(b, l, -2.8f, -10.4f, -6.2f, 5.6f, 4.6f, 4.4f, fur);
        b.box(l, -1.4f, -7.8f, -6.45f, 2.8f, 1.7f, 0.3f, light);
        b.box(l, -0.4f, -7.8f, -6.65f, 0.8f, 0.5f, 0.25f, PINK);
        b.box(l, -0.08f, -7.3f, -6.55f, 0.16f, 0.6f, 0.12f, stripe);
        eyes(b, l, 1.45f, -9.2f, -6.2f, 1.2f, 0x7CE05A, time);
        for (int i = -1; i <= 1; i++) b.box(l, i * 0.8f - 0.18f, -10.5f, -5.6f, 0.36f, 0.25f, 1.8f, stripe);
        for (int s : new int[]{-1, 1}) {
            float twitch = time % 130f < 5f && s > 0 ? 0.3f : 0;
            b.box(l, s * 1.8f - 1, -11.3f - twitch, -4.8f, 2, 1, 1.2f, fur);
            b.box(l, s * 2.1f - 0.55f, -12.2f - twitch, -4.8f, 1.1f, 0.9f, 1.1f, fur);
            b.box(l, s * 1.9f - 0.45f, -11.4f - twitch, -4.95f, 0.9f, 1, 0.2f, PINK);
            for (int i = 0; i < 2; i++)
                b.box(l, s > 0 ? 1.5f : -3.9f, -7.4f + i * 0.55f, -6.3f, 2.4f, 0.1f, 0.1f, WHITE);
        }
        for (int i = 0; i < 9; i++) {
            float sway = Mth.sin(time * 0.1f - i * 0.4f) * i * 0.18f;
            float y = -5.8f - i * i * 0.09f;
            b.box(l, sway - 0.65f, y, 4 + Math.min(i, 5) * 0.65f, 1.3f, 1.5f, 1.1f, i > 6 ? light : i % 3 == 2 ? stripe : fur);
        }
    }

    private static void dog(Brush b, int l, Wardrobe.Item it, float time) {
        int fur = it.c1(), dark = it.c2(), light = it.c3();
        float pant = Math.abs(Mth.sin(time * 0.35f)) * 0.35f;
        for (int s : new int[]{-1, 1}) {
            for (float z : new float[]{-2.8f, 2.4f}) {
                b.box(l, s * 1.7f - 0.8f, -3.6f, z, 1.6f, 2.8f, 1.6f, fur);
                b.box(l, s * 1.7f - 0.9f, -0.9f, z - 0.4f, 1.8f, 0.9f, 2.1f, light);
            }
        }
        round(b, l, -2.9f, -8, -3.4f, 5.8f, 4.8f, 7.8f, fur);
        b.box(l, -1.8f, -3.35f, -2.8f, 3.6f, 0.25f, 6.2f, light);
        b.box(l, -1.9f, -7.2f, -3.55f, 3.8f, 3.6f, 0.3f, light);
        // Halsband mit Marke
        b.box(l, -3, -7.8f, -3.6f, 6, 0.8f, 1.6f, 0xD3212C);
        b.box(l, -0.5f, -7.1f, -3.95f, 1, 1.1f, 0.35f, 0xFFC928);
        round(b, l, -3, -12.6f, -6, 6, 5.2f, 4.8f, fur);
        round(b, l, -1.8f, -10, -7.8f, 3.6f, 2.4f, 2.2f, light);
        b.box(l, -0.7f, -10.1f, -8.1f, 1.4f, 0.9f, 0.5f, BLACK);
        b.box(l, -0.6f, -7.75f, -7.6f, 1.2f, 0.4f + pant, 0.7f, 0xFF6F8A);
        eyes(b, l, 1.5f, -11.4f, -6, 1.1f, 0x5A3A1E, time);
        for (int s : new int[]{-1, 1}) {
            b.box(l, s * 1.5f - 0.6f, -12.1f, -6.12f, 1.2f, 0.35f, 0.2f, light);
            float flop = Mth.sin(time * 0.1f + s) * 0.2f;
            b.box(l, s > 0 ? 2.8f : -4, -12.4f, -4.8f, 1.2f, 2.2f, 2.4f, dark);
            b.box(l, (s > 0 ? 3.1f : -4.3f) + s * flop, -10.3f, -4.6f, 1.2f, 2, 2, dark);
        }
        float wag = Mth.sin(time * 0.6f);
        for (int i = 0; i < 5; i++)
            b.box(l, wag * i * 0.45f - 0.7f, -7.6f - i * 0.9f, 3.9f + i * 0.45f, 1.4f, 1.4f, 1.2f, i > 3 ? light : fur);
    }

    private static void hamster(Brush b, int l, Wardrobe.Item it, float time) {
        int fur = it.c1(), dark = it.c2(), light = it.c3();
        float chew = Math.abs(Mth.sin(time * 0.5f)) * 0.2f;
        float breathe = Mth.sin(time * 0.15f) * 0.12f;
        round(b, l, -3.2f, -6 - breathe, -2.6f, 6.4f, 5.6f + breathe, 6, fur);
        round(b, l, -2.2f, -4.8f, -3, 4.4f, 4.2f, 1.2f, light);
        b.box(l, -1.2f, -6.15f - breathe, -1.6f, 2.4f, 0.3f, 4.4f, dark);
        round(b, l, -3, -9.4f, -3.6f, 6, 4.4f, 4.2f, fur);
        b.box(l, -0.8f, -9.5f, -3.2f, 1.6f, 0.3f, 3.4f, dark);
        for (int s : new int[]{-1, 1}) {
            round(b, l, s > 0 ? 0.5f : -3.4f, -7.3f - chew, -4.1f, 2.9f, 2.2f + chew, 1.2f, light);
            round(b, l, s * 2.2f - 1, -10.8f, -2.4f, 2, 1.9f, 1, dark);
            b.box(l, s * 2.2f - 0.5f, -10.3f, -2.55f, 1, 1.1f, 0.2f, PINK);
            b.box(l, s * 1.9f - 0.8f, -0.7f, -3.2f, 1.6f, 0.7f, 2, PINK);
            b.box(l, s * 1 - 0.45f, -4.2f + chew, -3.8f, 0.9f, 0.9f, 1, PINK);
        }
        eyes(b, l, 1.5f, -8.5f, -3.6f, 0.95f, BLACK, time);
        b.box(l, -0.4f, -7.2f, -4.3f, 0.8f, 0.55f, 0.3f, PINK);
        // Sonnenblumenkern
        b.box(l, -0.55f, -4.8f + chew, -4.4f, 1.1f, 1.5f, 0.6f, 0x3A2E24);
        b.box(l, -0.1f, -4.7f + chew, -4.5f, 0.2f, 1.3f, 0.15f, 0xEDE6D6);
        round(b, l, -0.7f, -2.4f, 3.1f, 1.4f, 1.4f, 1.2f, light);
    }

    private static void owl(PoseStack m, SubmitNodeCollector out, Brush b, int l, Wardrobe.Item it, float time) {
        int fur = it.c1(), dark = it.c2(), light = it.c3();
        float y = -23 + Mth.sin(time * 0.16f) * 1.2f; // schwebt neben der Schulter
        round(b, l, -2.8f, y - 5.4f, -2.2f, 5.6f, 6.4f, 4.6f, fur);
        round(b, l, -2, y - 3.6f, -2.5f, 4, 4.4f, 0.8f, light);
        for (int row = 0; row < 3; row++)
            for (int i = -1; i <= 1; i++)
                b.box(l, i * 1.1f - 0.25f + (row % 2) * 0.3f, y - 2.8f + row * 1.2f, -2.62f, 0.5f, 0.35f, 0.15f, dark);
        round(b, l, -3.2f, y - 10, -2.6f, 6.4f, 5, 5, fur);
        for (int s : new int[]{-1, 1}) {
            round(b, l, s > 0 ? 0.1f : -2.9f, y - 9.2f, -3, 2.8f, 3, 0.8f, light);
            b.box(l, s * 2.5f - 0.7f, y - 10.8f, -1.6f, 1.4f, 1, 1.2f, dark);
            b.box(l, s * 2.9f - 0.4f, y - 11.7f, -1.5f, 0.8f, 1, 0.9f, dark);
            b.box(l, s * 1.2f - 0.6f, y + 1, -1.8f, 1.2f, 0.8f, 1.6f, 0xF2A21E);
        }
        eyes(b, l, 1.45f, y - 8.5f, -3, 1.7f, 0xFFC928, time);
        b.box(l, -0.45f, y - 6.8f, -3.45f, 0.9f, 0.9f, 0.6f, 0xF2A21E);
        b.box(l, -0.2f, y - 6, -3.4f, 0.4f, 0.5f, 0.4f, 0xC87C0A);
        b.box(l, -1.6f, y + 0.4f, 1.8f, 3.2f, 1.8f, 0.8f, dark);
        b.flush(m, out);
        float flap = 6 + (Mth.sin(time * 0.45f) * 0.5f + 0.5f) * 22;
        for (int s : new int[]{-1, 1}) {
            m.pushPose();
            m.translate(s * 2.8f / 16f, (y - 4.8f) / 16f, 0);
            m.rotateDegrees(Axis.ZP, -s * flap);
            float x0 = s > 0 ? 0 : -1.3f;
            b.box(l, x0, 0, -1.8f, 1.3f, 4.2f, 3.6f, fur);
            for (int i = 0; i < 4; i++)
                b.box(l, x0 + (s > 0 ? 0.05f : -0.05f), 3.6f, -1.8f + i * 0.9f, 1.2f, 1.6f + i * 0.6f, 0.9f,
                        i % 2 == 0 ? dark : fur);
            b.flush(m, out);
            m.popPose();
        }
    }
}
