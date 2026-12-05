package de.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

public class CosmeticsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final int FULL_BRIGHT = LightCoordsUtil.FULL_BRIGHT;
    static final String[] ANGEL = {
        ".........AAA",
        "......AAAAAA",
        "...AAAAAAABB",
        ".AAAAAABBBB.",
        "AAAABBBBBC..",
        "AABBBBBCC...",
        "ABBBACCC....",
        "BB.AB.C.....",
        "B..A..B.....",
        "...B........"
    };
    static final String[] DRAGON = {
        "..........AA",
        ".......AAAAA",
        "....AAABBABA",
        "..AABBBABBA.",
        "AABBBABBBA..",
        "ABBBABBBAC..",
        "ABBABBBAC...",
        "A.BAB.BA....",
        "..A.A..A....",
        "..A........."
    };
    static final String[] BUTTERFLY = {
        "AAAA........",
        "ABBBAA......",
        "ABCCBBAA....",
        "ABCCBBBBAA..",
        ".ABBBBBBBBA.",
        "..AAAAAAAAAA",
        "...ABBBBBA..",
        "..ABCCBBA...",
        "..ABCBBA....",
        "...AAAA....."
    };
    static final String[] PHOENIX = {
        "C...........",
        "BC.......AAA",
        "ABC...AAAAAA",
        "AABCAAAABBAA",
        ".AABBBBBBA..",
        "CAABBCBBA...",
        ".BAACCBA....",
        "..BA.CBA....",
        "...B..C.....",
        "......C....."
    };

    public CosmeticsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack m, SubmitNodeCollector v, int light, AvatarRenderState state, float yRot, float xRot) {
        var self = Minecraft.getInstance().player;
        if (self == null || state.id != self.getId() || state.isInvisible) return;
        float time = state.ageInTicks;
        int hat = Wardrobe.selected[0], wing = Wardrobe.selected[1], extra = Wardrobe.selected[2];

        m.pushPose();
        getParentModel().head.translateAndRotate(m);
        hat(m, v, light, hat, time);
        if (extra == 1) halo(m, v, time);
        if (extra == 3) glasses(m, v, light);
        m.popPose();

        m.pushPose();
        getParentModel().body.translateAndRotate(m);
        if (extra == 2) backpack(m, v, light);
        // Mit Elytra keine Wings, sonst überlappt es
        if (wing > 0 && !state.isFallFlying) {
            boolean fast = self.isSprinting() || self.getAbilities().flying;
            float flap = 28f + Mth.sin(time * (fast ? 0.45f : 0.12f)) * (fast ? 28f : 16f);
            String[] shape = switch (wing) { case 1 -> ANGEL; case 2 -> DRAGON; case 3 -> BUTTERFLY; default -> PHOENIX; };
            int[] colors = switch (wing) {
                case 1 -> new int[]{0xFFFFFF, 0xD8ECFF, 0x8FC4F2};
                case 2 -> new int[]{0x3A0A12, 0xB3182B, 0xFF5A36};
                case 3 -> new int[]{0x3B1157, 0xE04FC8, 0xFFD1F4};
                default -> new int[]{0xFF8A00, 0xFFD23F, 0xE8321E};
            };
            int glow = wing == 4 ? FULL_BRIGHT : light;
            wing(m, v, glow, shape, colors, flap, 1);
            wing(m, v, glow, shape, colors, flap, -1);
        }
        m.popPose();
    }

    private void wing(PoseStack m, SubmitNodeCollector v, int light, String[] shape, int[] colors, float angle, int side) {
        m.pushPose();
        m.translate(side / 16f, 2f / 16f, 2.6f / 16f);
        m.mulPose(Axis.YP.rotationDegrees(-side * angle));
        float s = 1.35f;
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < 12; col++) {
                char c = shape[row].charAt(col);
                if (c == '.') continue;
                float out = (11 - col) * s;   // rechte Spalte = am Rücken
                float x = side > 0 ? out : -out - s;
                Cubes.box(m, v, light, x, (row - 5) * s, 0, s, s, 0.7f + (c - 'A') * 0.15f, colors[c - 'A']);
            }
        }
        m.popPose();
    }

    private void hat(PoseStack m, SubmitNodeCollector v, int l, int hat, float time) {
        switch (hat) {
            case 1 -> { // Zylinder
                Cubes.box(m, v, l, -6, -9, -6, 12, 1, 12, 0x1B1B22);
                Cubes.box(m, v, l, -4, -16, -4, 8, 7, 8, 0x25252E);
                Cubes.box(m, v, l, -4.2f, -11, -4.2f, 8.4f, 1.5f, 8.4f, 0xC62839);
            }
            case 2 -> { // Krone
                Cubes.box(m, v, l, -4.5f, -10, -4.5f, 9, 2, 1, 0xFFC928);
                Cubes.box(m, v, l, -4.5f, -10, 3.5f, 9, 2, 1, 0xFFC928);
                Cubes.box(m, v, l, -4.5f, -10, -3.5f, 1, 2, 7, 0xE8A800);
                Cubes.box(m, v, l, 3.5f, -10, -3.5f, 1, 2, 7, 0xE8A800);
                for (float x : new float[]{-4.5f, -0.5f, 3.5f}) {
                    Cubes.box(m, v, l, x, -13, -4.5f, 1, 3, 1, 0xFFE066);
                    Cubes.box(m, v, l, x, -13, 3.5f, 1, 3, 1, 0xFFE066);
                }
                Cubes.box(m, v, FULL_BRIGHT, -1, -9.7f, -5, 2, 1.4f, 0.6f, 0x29D8FF);
            }
            case 3 -> { // Propellerkappe
                Cubes.box(m, v, l, -4.4f, -10, -4.4f, 8.8f, 2.2f, 8.8f, 0x2E6BE6);
                Cubes.box(m, v, l, -3, -11, -3, 6, 1, 6, 0xF2C230);
                Cubes.box(m, v, l, -3.5f, -8.8f, -6.5f, 7, 0.8f, 2.2f, 0xE23B3B);
                Cubes.box(m, v, l, -0.4f, -13, -0.4f, 0.8f, 2, 0.8f, 0x999999);
                m.pushPose();
                m.mulPose(Axis.YP.rotationDegrees(time * 30f));
                Cubes.box(m, v, l, -5, -13.4f, -0.8f, 5, 0.4f, 1.6f, 0xE23B3B);
                Cubes.box(m, v, l, 0, -13.4f, -0.8f, 5, 0.4f, 1.6f, 0x3FBF5A);
                m.popPose();
            }
            case 4 -> { // Zauberhut
                Cubes.box(m, v, l, -7, -9, -7, 14, 1, 14, 0x37206B);
                Cubes.box(m, v, l, -4.3f, -12, -4.3f, 8.6f, 3, 8.6f, 0x4B2C91);
                Cubes.box(m, v, l, -3, -15, -2.5f, 6, 3, 6, 0x5A36AB);
                Cubes.box(m, v, l, -2, -18, -0.5f, 4, 3, 4, 0x6A43C2);
                Cubes.box(m, v, l, -1, -20, 2, 2, 2, 3, 0x7B52D6);
                Cubes.box(m, v, FULL_BRIGHT, -1, -11.5f, -4.7f, 2, 2, 0.5f, 0xFFE45C);
            }
            case 5 -> { // Bauhelm
                Cubes.box(m, v, l, -5.5f, -8.8f, -6, 11, 1, 11.5f, 0xE8A317);
                Cubes.box(m, v, l, -4.5f, -11, -4.5f, 9, 2.2f, 9, 0xFFC01E);
                Cubes.box(m, v, l, -1, -12, -4.7f, 2, 1, 9.4f, 0xFFD65A);
                Cubes.box(m, v, FULL_BRIGHT, -1.5f, -11, -5.4f, 3, 2, 1, 0xFFFBD0);
            }
            default -> { }
        }
    }

    private void halo(PoseStack m, SubmitNodeCollector v, float time) {
        float y = -22f + Mth.sin(time * 0.1f) * 0.8f; // schwebt über allen Hüten
        Cubes.box(m, v, FULL_BRIGHT, -4, y, -4, 8, 1, 1, 0xFFF27A);
        Cubes.box(m, v, FULL_BRIGHT, -4, y, 3, 8, 1, 1, 0xFFF27A);
        Cubes.box(m, v, FULL_BRIGHT, -4, y, -3, 1, 1, 6, 0xFFE23D);
        Cubes.box(m, v, FULL_BRIGHT, 3, y, -3, 1, 1, 6, 0xFFE23D);
    }

    private void glasses(PoseStack m, SubmitNodeCollector v, int l) {
        Cubes.box(m, v, l, -3.8f, -4.6f, -4.7f, 3.2f, 2, 0.5f, 0x101014);
        Cubes.box(m, v, l, 0.6f, -4.6f, -4.7f, 3.2f, 2, 0.5f, 0x101014);
        Cubes.box(m, v, l, -0.6f, -4.4f, -4.7f, 1.2f, 0.5f, 0.5f, 0x101014);
    }

    private void backpack(PoseStack m, SubmitNodeCollector v, int l) {
        Cubes.box(m, v, l, -3.5f, 1, 2.2f, 7, 9, 3, 0x7A4A28);
        Cubes.box(m, v, l, -3.7f, 0.8f, 2.1f, 7.4f, 3, 3.4f, 0x94603A);
        Cubes.box(m, v, l, -2.5f, 6, 5.2f, 5, 3, 1, 0x5E371C);
        Cubes.box(m, v, l, -0.6f, 3.2f, 5.5f, 1.2f, 1.6f, 0.4f, 0xF2C230);
    }
}
