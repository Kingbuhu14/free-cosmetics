package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import java.util.Map;

/** Katze und Hund mit den echten Minecraft-Modellen und -Texturen (64x32). */
public final class VanillaPets {
    private static final Map<String, String> TEX = Map.ofEntries(
        Map.entry("Katze", "cat/cat_tabby"), Map.entry("Schwarze Katze", "cat/cat_all_black"),
        Map.entry("Rote Katze", "cat/cat_red"), Map.entry("Siamkatze", "cat/cat_siamese"),
        Map.entry("Britisch Kurzhaar", "cat/cat_british_shorthair"), Map.entry("Kalikokatze", "cat/cat_calico"),
        Map.entry("Perserkatze", "cat/cat_persian"), Map.entry("Ragdoll", "cat/cat_ragdoll"),
        Map.entry("Weiße Katze", "cat/cat_white"), Map.entry("Jellie", "cat/cat_jellie"),
        Map.entry("Hund", "wolf/wolf"), Map.entry("Aschwolf", "wolf/wolf_ashen"),
        Map.entry("Schwarzer Wolf", "wolf/wolf_black"), Map.entry("Kastanienwolf", "wolf/wolf_chestnut"));

    private static Identifier tex(String name) {
        return Identifier.withDefaultNamespace("textures/entity/" + TEX.getOrDefault(name, "cat/cat_tabby") + ".png");
    }

    /** Ein Modellteil: Drehpunkt (px,py,pz), Drehung um X in Grad, Quader mit Textur-Startpunkt. */
    private static void part(PoseStack m, SubmitNodeCollector out, Identifier t, float px, float py, float pz,
                             float rotX, float bx, float by, float bz, int w, int h, int d, int u, int v) {
        m.pushPose();
        m.translate(px / 16f, py / 16f, pz / 16f);
        if (rotX != 0) m.rotateDegrees(Axis.XP, rotX);
        out.submitCustomGeometry(m, RenderTypes.entityCutout(t), (pose, vc) -> {
            Mannequin.texH = 32f;
            Mannequin.box(pose, vc, bx, by, bz, w, h, d, u, v, 0);
            Mannequin.texH = 64f;
        });
        m.popPose();
    }

    public static void cat(PoseStack m, SubmitNodeCollector out, String name, float time) {
        Identifier t = tex(name);
        float sway = Mth.sin(time * 0.1f) * 8f;
        float a = Mth.sin(time * 0.7f) * 45f * Cosmetics.speed;
        m.pushPose();
        m.translate(0, -24f / 16f * 0.8f, 0);
        m.scale(0.8f, 0.8f, 0.8f);
        m.translate(0, 0, 0.3f);
        float nod = Mth.sin(time * 0.07f) * 2f;
        // Kopf
        m.pushPose();
        m.translate(0, 15f / 16f, -9f / 16f);
        m.rotateDegrees(Axis.XP, nod);
        out.submitCustomGeometry(m, RenderTypes.entityCutout(t), (pose, vc) -> {
            Mannequin.texH = 32f;
            Mannequin.box(pose, vc, -2.5f, -2, -3, 5, 4, 5, 0, 0, 0);
            Mannequin.box(pose, vc, -1.5f, 0, -4, 3, 2, 2, 0, 24, 0);
            Mannequin.box(pose, vc, -2, -3, 0, 1, 1, 2, 0, 10, 0);
            Mannequin.box(pose, vc, 1, -3, 0, 1, 1, 2, 6, 10, 0);
            Mannequin.texH = 64f;
        });
        m.popPose();
        part(m, out, t, 0, 12, -10, 90, -2, 3, -8, 4, 16, 6, 20, 0);
        // Schwanz: kurz, nach hinten und am Ende leicht nach oben gebogen
        part(m, out, t, 0, 15, 8, 100, -0.5f, 0, 0, 1, 6, 1, 0, 15);
        part(m, out, t, 0, 14, 13.9f, 140 + sway, -0.5f, 0, 0, 1, 5, 1, 4, 15);
        part(m, out, t, 1.1f, 18, 5, -a, -1, 0, 1, 2, 6, 2, 8, 13);
        part(m, out, t, -1.1f, 18, 5, a, -1, 0, 1, 2, 6, 2, 8, 13);
        part(m, out, t, 1.2f, 14.1f, -5, a, -1, 0, 0, 2, 10, 2, 40, 0);
        part(m, out, t, -1.2f, 14.1f, -5, -a, -1, 0, 0, 2, 10, 2, 40, 0);
        m.popPose();
    }

    public static void wolf(PoseStack m, SubmitNodeCollector out, String name, float time) {
        Identifier t = tex(name);
        float wag = Mth.sin(time * 0.5f) * 12f;
        float a = Mth.sin(time * 0.7f) * 45f * Cosmetics.speed;
        m.pushPose();
        m.translate(0, -24f / 16f * 0.8f, 0);
        m.scale(0.8f, 0.8f, 0.8f);
        m.pushPose();
        m.translate(-1f / 16f, 13.5f / 16f, -7f / 16f);
        m.rotateDegrees(Axis.XP, Mth.sin(time * 0.07f) * 2f);
        out.submitCustomGeometry(m, RenderTypes.entityCutout(t), (pose, vc) -> {
            Mannequin.texH = 32f;
            Mannequin.box(pose, vc, -2, -3, -2, 6, 6, 4, 0, 0, 0);
            Mannequin.box(pose, vc, -2, -5, 0, 2, 2, 1, 16, 14, 0);
            Mannequin.box(pose, vc, 2, -5, 0, 2, 2, 1, 16, 14, 0);
            Mannequin.box(pose, vc, -0.5f, 0, -5, 3, 3, 4, 0, 10, 0);
            Mannequin.texH = 64f;
        });
        m.popPose();
        part(m, out, t, 0, 14, 2, 90, -3, -2, -3, 6, 9, 6, 18, 14);
        part(m, out, t, -1, 14, -3, 90, -3, -3, -3, 8, 6, 7, 21, 0);
        part(m, out, t, -2.5f, 16, 7, a, 0, 0, -1, 2, 8, 2, 0, 18);
        part(m, out, t, 0.5f, 16, 7, -a, 0, 0, -1, 2, 8, 2, 0, 18);
        part(m, out, t, -2.5f, 16, -4, -a, 0, 0, -1, 2, 8, 2, 0, 18);
        part(m, out, t, 0.5f, 16, -4, a, 0, 0, -1, 2, 8, 2, 0, 18);
        // Schwanz wedelt seitlich
        m.pushPose();
        m.translate(-1f / 16f, 12f / 16f, 8f / 16f);
        m.rotateDegrees(Axis.XP, 36f);
        m.rotateDegrees(Axis.ZP, wag);
        out.submitCustomGeometry(m, RenderTypes.entityCutout(t), (pose, vc) -> {
            Mannequin.texH = 32f;
            Mannequin.box(pose, vc, 0, 0, -1, 2, 8, 2, 9, 18, 0);
            Mannequin.texH = 64f;
        });
        m.popPose();
        m.popPose();
    }
}
