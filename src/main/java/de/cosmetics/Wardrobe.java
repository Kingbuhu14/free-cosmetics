package de.cosmetics;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Alle Cosmetics, Auswahl und Höhe pro Tab (config/freecosmetics.txt). */
public final class Wardrobe {
    public record Item(String name, String type, int c1, int c2, int c3) {}

    public static final String[] SLOTS = {"Hüte", "Flügel", "Gesicht", "Rücken", "Auren", "Extras"};
    public static final int HATS = 0, WINGS = 1, FACE = 2, BACK = 3, AURA = 4, EXTRA = 5;
    public static final List<List<Item>> ITEMS = new ArrayList<>();
    public static final int[] selected = new int[SLOTS.length];
    public static final int[] height = new int[SLOTS.length];

    static {
        for (int i = 0; i < SLOTS.length; i++) {
            ITEMS.add(new ArrayList<>());
            add(i, "Nichts", "none", 0, 0, 0);
        }
        // Farben: Name, Hauptfarbe, Zweitfarbe, Akzent
        Object[][] c = {
            {"Rot", 0xC62839, 0x6E0F1C, 0xFFD23F}, {"Blau", 0x2E6BE6, 0x16307A, 0x7FE7FF},
            {"Schwarz", 0x25252E, 0x0E0E12, 0xC62839}, {"Pink", 0xFF6FB5, 0xB02E74, 0xFFFFFF},
            {"Grün", 0x35B04A, 0x14602A, 0xD7FF6A}, {"Lila", 0x7B3FD1, 0x37206B, 0xFFE45C}};
        String[][] hats = {{"Zylinder", "tophat"}, {"Kappe", "cap"}, {"Zauberhut", "wizard"}, {"Beanie", "beanie"}, {"Kopfhörer", "phones"}};
        for (String[] h : hats)
            for (Object[] f : c) add(HATS, h[0] + " " + f[0], h[1], (int) f[1], (int) f[2], (int) f[3]);
        add(HATS, "Goldkrone", "crown", 0xFFC928, 0xE8A800, 0x29D8FF);
        add(HATS, "Eiskrone", "crown", 0xBDEFFF, 0x6CC4F0, 0xFFFFFF);
        add(HATS, "Propellerkappe", "propeller", 0x2E6BE6, 0xF2C230, 0xE23B3B);
        add(HATS, "Bauhelm", "helmet", 0xFFC01E, 0xE8A317, 0xFFFBD0);
        add(HATS, "Teufelshörner", "horns", 0xC62839, 0x3A0A12, 0xFF5A36);
        add(HATS, "Katzenohren", "cat", 0x25252E, 0xFF9EC4, 0);
        add(HATS, "Fuchsohren", "cat", 0xE8741E, 0xFFF1E0, 0);
        add(HATS, "Hasenohren", "bunny", 0xF4F4F4, 0xFFB3CF, 0);
        add(HATS, "Cowboyhut", "cowboy", 0x8A5A2E, 0x5E371C, 0xF2C230);
        add(HATS, "Weihnachtsmütze", "santa", 0xD3212C, 0xFFFFFF, 0);

        // Flügel: Typ = Form, c1 innen, c2 Mitte, c3 Spitze
        Object[][] w = {
            {"Soft Engel", "feather", 0xFFFFFF, 0xE3F1FF, 0x9CCBF5}, {"Soft Rosa", "feather", 0xFFFFFF, 0xFFD3E8, 0xFF7FC0},
            {"Soft Nacht", "feather", 0x4A4A60, 0x23232F, 0x7B3FD1}, {"Soft Gold", "feather", 0xFFF7C2, 0xFFC928, 0xE8741E},
            {"Soft Himmel", "feather", 0xE8FFFF, 0x7FE7FF, 0x2E6BE6}, {"Phönix", "feather", 0xFFF07A, 0xFF8A00, 0xD3212C},
            {"Smaragd", "feather", 0xE8FFD0, 0x35D07A, 0x0F6A55}, {"Drache Rot", "dragon", 0x3A0A12, 0xB3182B, 0xFF5A36},
            {"Drache Ender", "dragon", 0x0E0E12, 0x37206B, 0xD65CFF}, {"Drache Gift", "dragon", 0x0F2A14, 0x2E8A34, 0xC8FF3D},
            {"Drache Frost", "dragon", 0x16307A, 0x4FB6E8, 0xE8FFFF}, {"Dämon", "dragon", 0x0E0E12, 0x25252E, 0xC62839},
            {"Schmetterling Pink", "butterfly", 0x3B1157, 0xE04FC8, 0xFFD1F4}, {"Schmetterling Blau", "butterfly", 0x0B1B4A, 0x1E8CFF, 0xA8F4FF},
            {"Monarch", "butterfly", 0x25140A, 0xF07818, 0xFFD23F}, {"Kristall Eis", "crystal", 0xE8FFFF, 0x6CD6F5, 0x2E6BE6},
            {"Kristall Amethyst", "crystal", 0xF3DEFF, 0xA65CFF, 0x4B1C91}, {"Kristall Rubin", "crystal", 0xFFD0D0, 0xFF3B55, 0x7A0A20},
            {"Fee", "fairy", 0xFFFFFF, 0xB8FFE8, 0x6AD6FF}, {"Sonnenfee", "fairy", 0xFFFFFF, 0xFFF09A, 0xFF9E3D}};
        for (Object[] x : w) add(WINGS, (String) x[0], (String) x[1], (int) x[2], (int) x[3], (int) x[4]);

        for (Object[] f : c) {
            add(FACE, "Sonnenbrille " + f[0], "glasses", (int) f[1], 0x101014, 0);
            add(FACE, "Visier " + f[0], "visor", (int) f[1], (int) f[2], (int) f[3]);
            add(FACE, "Maske " + f[0], "mask", (int) f[1], (int) f[2], 0);
            add(BACK, "Cape " + f[0], "cape", (int) f[1], (int) f[2], (int) f[3]);
            add(BACK, "Rucksack " + f[0], "backpack", (int) f[1], (int) f[2], (int) f[3]);
        }
        add(FACE, "Schnurrbart", "mustache", 0x4A2C14, 0, 0);
        add(FACE, "Bart", "beard", 0xDDDDDD, 0xBBBBBB, 0);
        add(FACE, "Clownsnase", "nose", 0xFF2A2A, 0, 0);
        add(FACE, "Augenklappe", "patch", 0x101014, 0, 0);
        add(BACK, "Katzenschwanz", "tail", 0x25252E, 0x25252E, 0);
        add(BACK, "Fuchsschwanz", "tail", 0xE8741E, 0xFFF1E0, 0);
        add(BACK, "Drachenschwanz", "tail", 0x2E8A34, 0xC8FF3D, 0);
        add(BACK, "Diamantschwert", "sword", 0x4FE0D8, 0x1E8C88, 0x6B4A2B);
        add(BACK, "Feuerschwert", "sword", 0xFF8A00, 0xD3212C, 0x25252E);
        add(BACK, "Jetpack", "jetpack", 0x9AA0AA, 0x5A606A, 0xFF8A00);

        Object[][] a = {
            {"Flammen", "rise", 0xFF8A00, 0xFFD23F, 0xE8321E}, {"Seelenfeuer", "rise", 0x2EE6FF, 0x9CF7FF, 0x1677C8},
            {"Blasen", "rise", 0xBDEFFF, 0xFFFFFF, 0x6CC4F0}, {"Gift", "rise", 0x7CFF3D, 0x2E8A34, 0xD7FF6A},
            {"Schnee", "fall", 0xFFFFFF, 0xDDF2FF, 0xBFE4FF}, {"Kirschblüten", "fall", 0xFF9EC4, 0xFFD1E4, 0xFF6FB5},
            {"Konfetti", "fall", 0xFF3B55, 0x35D07A, 0x2E9BFF}, {"Goldregen", "fall", 0xFFC928, 0xFFF09A, 0xE8A800},
            {"Sterne", "orbit", 0xFFF27A, 0xFFFFFF, 0xFFC928}, {"Herzen", "hearts", 0xFF3B7A, 0xFF8FB5, 0xD3212C},
            {"Galaxie", "spiral", 0xA65CFF, 0x2E6BE6, 0xFF6FE0}, {"Regenbogen", "rainbow", 0, 0, 0},
            {"Blitze", "bolt", 0xFFF45C, 0xFFFFFF, 0x7FE7FF}, {"Bodenring", "ring", 0x4FD1C5, 0x2E9BFF, 0xFFFFFF},
            {"Void", "spiral", 0x37206B, 0x0E0E12, 0xD65CFF}};
        for (Object[] x : a) add(AURA, (String) x[0], (String) x[1], (int) x[2], (int) x[3], (int) x[4]);

        add(EXTRA, "Heiligenschein", "halo", 0xFFF27A, 0xFFE23D, 0);
        add(EXTRA, "Dunkler Ring", "halo", 0xD65CFF, 0x7B3FD1, 0);
        for (Object[] f : c) add(EXTRA, "Drohne " + f[0], "drone", (int) f[1], (int) f[2], (int) f[3]);
        add(EXTRA, "Mini-Geist", "ghost", 0xF4F8FF, 0x25252E, 0);
        add(EXTRA, "Schulterküken", "chick", 0xFFE23D, 0xFF8A00, 0x101014);
        add(EXTRA, "Kristallkreis", "crystals", 0x6CD6F5, 0xA65CFF, 0xFF3B7A);
        add(EXTRA, "Regenwolke", "cloud", 0xC8CDD8, 0x2E9BFF, 0);
    }

    private static void add(int slot, String name, String type, int c1, int c2, int c3) {
        ITEMS.get(slot).add(new Item(name, type, c1, c2, c3));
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
                if (p.length != 3) continue;
                int slot = Integer.parseInt(p[0]);
                if (slot < 0 || slot >= SLOTS.length) continue;
                for (int i = 0; i < ITEMS.get(slot).size(); i++)
                    if (ITEMS.get(slot).get(i).name().equals(p[1])) selected[slot] = i;
                height[slot] = Math.clamp(Integer.parseInt(p[2]), -12, 12);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[FreeCosmetics] Laden fehlgeschlagen: " + e.getMessage());
        }
    }

    public static void save() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < SLOTS.length; i++)
            out.append(i).append(';').append(get(i).name()).append(';').append(height[i]).append('\n');
        try {
            Files.writeString(file(), out);
        } catch (IOException e) {
            System.err.println("[FreeCosmetics] Speichern fehlgeschlagen: " + e.getMessage());
        }
    }
}
