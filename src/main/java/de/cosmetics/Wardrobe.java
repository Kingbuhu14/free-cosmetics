package de.cosmetics;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Alle Cosmetics, Auswahl, Farbe und Höhe pro Tab (config/freecosmetics.txt). */
public final class Wardrobe {
    public record Item(String name, String type, int c1, int c2, int c3) {}

    /** Was eine Figur trägt. */
    public record Look(int[] selected, int[] color, int[] height) {
        public Item item(int slot, float time) {
            Item it = ITEMS.get(slot).get(selected[slot]);
            int c = color[slot];
            if (c == 0 || it.type().equals("none")) return it;
            if (c >= FLAG) {
                int base = c & 0xFFFFFF;
                return new Item(it.name(), it.type(), base, shade(base, 0.55f), tint(base, 0.4f));
            }
            if (c == RGB) {
                float hue = (time * 0.008f) % 1f;
                if (slot == AURA)
                    return new Item(it.name(), it.type(), hsv(hue, 0.75f, 1f), hsv((hue + 0.1f) % 1f, 0.85f, 0.65f),
                            hsv((hue + 0.35f) % 1f, 0.7f, 1f));
                // alles schwarz, nur der Akzent (Streifen, Edelstein, Spitzen) wechselt die Farbe
                return new Item(it.name(), it.type(), 0x1B1B22, 0x0E0E12, hsv(hue, 0.85f, 1f));
            }
            int[] p = PALETTE[c];
            return new Item(it.name(), it.type(), p[0], p[1], p[2]);
        }
    }

    public static final String[] SLOTS = {"Hüte", "Flügel", "Gesicht", "Rücken", "Auren", "Stirnbänder", "Pets"};
    public static final int HATS = 0, WINGS = 1, FACE = 2, BACK = 3, AURA = 4, EXTRA = 5, PETS = 6;

    public static final String[] COLOR_NAMES = {"Original", "Schwarz", "Weiß", "Rot", "Gold", "Grün", "Blau", "Lila", "Pink", "RGB"};
    // Hauptfarbe, Zweitfarbe, Akzent
    private static final int[][] PALETTE = {
        {0, 0, 0}, {0x25252E, 0x0E0E12, 0xC62839}, {0xF6F6FA, 0xC4C8D6, 0x7FD6FF}, {0xD3212C, 0x6E0F1C, 0xFFD23F},
        {0xFFC928, 0xB87A00, 0xFFF6C0}, {0x35B04A, 0x14602A, 0xD7FF6A}, {0x2E6BE6, 0x16307A, 0x7FE7FF},
        {0x8B4AE0, 0x37206B, 0xFFE45C}, {0xFF6FB5, 0xB02E74, 0xFFFFFF}};
    public static final int RGB = 9;
    /** Eigene Farben: FLAG | 0xRRGGBB im Farb-Feld. */
    public static final int FLAG = 0x1000000;

    public static int fixColor(int v) {
        return v >= FLAG ? (v & 0x1FFFFFF) : Math.clamp(v, 0, RGB);
    }

    public static int tint(int rgb, float t) {
        int r = (int) (((rgb >> 16) & 255) * (1 - t) + 255 * t), g = (int) (((rgb >> 8) & 255) * (1 - t) + 255 * t),
            b = (int) ((rgb & 255) * (1 - t) + 255 * t);
        return r << 16 | g << 8 | b;
    }

    public static int shade(int rgb, float f) {
        return (int) (((rgb >> 16) & 255) * f) << 16 | (int) (((rgb >> 8) & 255) * f) << 8 | (int) ((rgb & 255) * f);
    }

    public static final List<List<Item>> ITEMS = new ArrayList<>();
    public static final int[] selected = new int[SLOTS.length];
    public static final int[] color = new int[SLOTS.length];
    public static final int[] height = new int[SLOTS.length];
    /** Erlaubter Höhenbereich je Slot, damit nichts absurd weit weg sitzt. */
    private static final int[] MIN = {-1, -6, -2, -6, -12, -1, -4};
    private static final int[] MAX = {10, 6, 2, 6, 12, 6, 12};
    public static int clampH(int slot, int v) { return Math.clamp(v, MIN[slot], MAX[slot]); }

    static {
        for (int i = 0; i < SLOTS.length; i++) {
            ITEMS.add(new ArrayList<>());
            add(i, "Nichts", "none", 0, 0, 0);
        }
        add(HATS, "Zylinder", "tophat", 0x25252E, 0x0E0E12, 0xC62839);
        add(HATS, "Krone", "crown", 0xFFC928, 0xE8A800, 0x29D8FF);
        add(HATS, "Kappe", "cap", 0x2E6BE6, 0x16307A, 0xFFFFFF);
        add(HATS, "Zauberhut", "wizard", 0x7B3FD1, 0x37206B, 0xFFE45C);
        add(HATS, "Beanie", "beanie", 0xD3212C, 0x6E0F1C, 0xFFFFFF);
        add(HATS, "Kopfhörer", "phones", 0x25252E, 0x0E0E12, 0x35D07A);
        add(HATS, "Propeller", "propeller", 0x2E6BE6, 0xF2C230, 0xE23B3B);
        add(HATS, "Bauhelm", "helmet", 0xFFC01E, 0xE8A317, 0xFFFBD0);
        add(HATS, "Hörner", "horns", 0xC62839, 0x3A0A12, 0xFF5A36);
        add(HATS, "Katzenohren", "cat", 0x25252E, 0xFF9EC4, 0);
        add(HATS, "Hasenohren", "bunny", 0xF4F4F4, 0xFFB3CF, 0);
        add(HATS, "Cowboyhut", "cowboy", 0x8A5A2E, 0x5E371C, 0xF2C230);
        add(HATS, "Santa", "santa", 0xD3212C, 0xFFFFFF, 0);
        add(HATS, "Heiligenschein", "halo", 0xFFE45C, 0xFFFFFF, 0);
        add(HATS, "Piratenhut", "pirate", 0x1B1B22, 0xE8E8E8, 0xC9A227);
        add(HATS, "Kochmütze", "chef", 0xFFFFFF, 0xE6E6EE, 0);
        add(HATS, "Ritterhelm", "knight", 0x9AA0AA, 0x5A606A, 0xD3212C);

        add(WINGS, "Engel", "feather", 0xFFFFFF, 0xE3F1FF, 0x9CCBF5);
        add(WINGS, "Drache", "dragon", 0x3A0A12, 0xB3182B, 0xFF5A36);
        add(WINGS, "Phönixfedern", "fan_phoenix", 0x7A0E10, 0xFF5A1E, 0xFFD23F);
        add(WINGS, "Rabenflügel", "fan_raven", 0x0B0B12, 0x2A1B4A, 0x3FD0C0);
        add(WINGS, "Fledermaus", "bat", 0x1A1020, 0x5B1A6E, 0xB03CFF);
        add(WINGS, "Libelle", "dragonfly", 0x2E9BFF, 0x9CF7FF, 0xE8FFFF);
        add(WINGS, "Neonklingen", "blades", 0x1A0A3A, 0x2EE6FF, 0xFF3BD2);
        add(WINGS, "Kristall", "crystal", 0xE8FFFF, 0x6CD6F5, 0x2E6BE6);
        add(WINGS, "Fee", "fairy", 0xFFFFFF, 0xB8FFE8, 0x6AD6FF);

        add(FACE, "Brille", "glasses", 0x25252E, 0x101014, 0);
        add(FACE, "Visier", "visor", 0x2EE6FF, 0x16307A, 0);
        add(FACE, "Maske", "mask", 0x25252E, 0x0E0E12, 0);
        add(FACE, "Schnurrbart", "mustache", 0x4A2C14, 0, 0);
        add(FACE, "Bart", "beard", 0xDDDDDD, 0xBBBBBB, 0);
        add(FACE, "Clownsnase", "nose", 0xFF2A2A, 0, 0);
        add(FACE, "Augenklappe", "patch", 0x101014, 0, 0);
        add(FACE, "Sonnenbrille", "shades", 0x15151A, 0x2A2A38, 0);
        add(FACE, "Herzbrille", "hearts", 0xFF3B7A, 0xFF8FB5, 0);
        add(FACE, "Monokel", "monocle", 0xC9A227, 0xBFEFFF, 0);
        add(FACE, "Vampirzähne", "fangs", 0xFFFFFF, 0xC62839, 0);

        add(BACK, "Cape", "cape", 0x25252E, 0x0E0E12, 0xC62839);
        add(BACK, "Rucksack", "backpack", 0x7A4A28, 0x94603A, 0xF2C230);
        add(BACK, "Schwanz", "tail", 0xE8741E, 0xFFF1E0, 0);
        add(BACK, "Jetpack", "jetpack", 0x9AA0AA, 0x5A606A, 0xFF8A00);
        add(BACK, "Köcher", "quiver", 0x6E4424, 0x94603A, 0xE8E8E8);
        add(BACK, "Schild", "shield", 0x2E6BE6, 0xC0C6D0, 0xFFC928);
        add(BACK, "Gitarre", "guitar", 0xC8561E, 0x6E3410, 0xF2E6C8);

        add(AURA, "Nobel", "noble", 0x25252E, 0xC62839, 0xFFC928);
        add(AURA, "Flammen", "rise", 0xFF8A00, 0xFFD23F, 0xE8321E);
        add(AURA, "Schnee", "fall", 0xFFFFFF, 0xDDF2FF, 0xBFE4FF);
        add(AURA, "Sterne", "orbit", 0xFFF27A, 0xFFFFFF, 0xFFC928);
        add(AURA, "Herzen", "hearts", 0xFF3B7A, 0xFF8FB5, 0xD3212C);
        add(AURA, "Galaxie", "spiral", 0xA65CFF, 0x2E6BE6, 0xFF6FE0);
        add(AURA, "Blitze", "bolt", 0xFFF45C, 0xFFFFFF, 0x7FE7FF);
        add(AURA, "Bodenring", "ring", 0x4FD1C5, 0x2E9BFF, 0xFFFFFF);

        add(PETS, "Katze", "cat", 0, 0, 0);
        add(PETS, "Schwarze Katze", "cat", 0, 0, 0);
        add(PETS, "Rote Katze", "cat", 0, 0, 0);
        add(PETS, "Siamkatze", "cat", 0, 0, 0);
        add(PETS, "Britisch Kurzhaar", "cat", 0, 0, 0);
        add(PETS, "Kalikokatze", "cat", 0, 0, 0);
        add(PETS, "Perserkatze", "cat", 0, 0, 0);
        add(PETS, "Ragdoll", "cat", 0, 0, 0);
        add(PETS, "Weiße Katze", "cat", 0, 0, 0);
        add(PETS, "Jellie", "cat", 0, 0, 0);
        add(PETS, "Hund", "dog", 0, 0, 0);
        add(PETS, "Aschwolf", "dog", 0, 0, 0);
        add(PETS, "Schwarzer Wolf", "dog", 0, 0, 0);
        add(PETS, "Kastanienwolf", "dog", 0, 0, 0);
        add(PETS, "Hamster", "hamster", 0xE8A552, 0xA86A2C, 0xFFF6E8);
        add(PETS, "Eule", "owl", 0x8A6240, 0x533820, 0xF1DFC0);

        add(EXTRA, "Ninja", "ninja", 0x15151A, 0xB8BEC8, 0xD3212C);
        add(EXTRA, "Sport", "sport", 0xFFFFFF, 0xD3212C, 0x2E6BE6);
        add(EXTRA, "Piratentuch", "bandana", 0xD3212C, 0xFFFFFF, 0x8A1020);
        add(EXTRA, "Heldenband", "hero", 0x2E6BE6, 0xFFC928, 0x7FE7FF);
    }

    private static void add(int slot, String name, String type, int c1, int c2, int c3) {
        ITEMS.get(slot).add(new Item(name, type, c1, c2, c3));
    }

    public static int hsv(float h, float s, float v) {
        float r = channel(h, 0f, s, v), g = channel(h, 4f, s, v), b = channel(h, 2f, s, v);
        return (int) (r * 255) << 16 | (int) (g * 255) << 8 | (int) (b * 255);
    }

    private static float channel(float h, float shift, float s, float v) {
        float k = (h * 6f + shift) % 6f;
        float x = Math.clamp(Math.abs(k - 3f) - 1f, 0f, 1f);
        return v * (1f - s + s * x);
    }

    public static Look look() {
        return new Look(selected, color, height);
    }

    public static Item get(int slot) {
        return ITEMS.get(slot).get(selected[slot]);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("freecosmetics.txt");
    }

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            for (String line : Files.readAllLines(file())) {
                String[] p = line.split(";");
                if (p.length < 3) continue;
                int slot = Integer.parseInt(p[0]);
                if (slot < 0 || slot >= SLOTS.length) continue;
                for (int i = 0; i < ITEMS.get(slot).size(); i++)
                    if (ITEMS.get(slot).get(i).name().equals(p[1])) selected[slot] = i;
                height[slot] = clampH(slot, Integer.parseInt(p[2]));
                if (p.length > 3) color[slot] = fixColor(Integer.parseInt(p[3]));
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[FreeCosmetics] Laden fehlgeschlagen: " + e.getMessage());
        }
    }

    public static void save() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < SLOTS.length; i++)
            out.append(i).append(';').append(get(i).name()).append(';').append(height[i])
               .append(';').append(color[i]).append('\n');
        try {
            Files.writeString(file(), out);
        } catch (IOException e) {
            System.err.println("[FreeCosmetics] Speichern fehlgeschlagen: " + e.getMessage());
        }
    }
}
