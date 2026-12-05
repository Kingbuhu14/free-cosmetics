package de.cosmetics;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Merkt sich, was angezogen ist (config/freecosmetics.txt). */
public final class Wardrobe {
    public static final List<String> SLOTS = List.of("Hüte", "Wings", "Extras");
    public static final String[][] ITEMS = {
        {"Nichts", "Zylinder", "Krone", "Propellerkappe", "Zauberhut", "Bauhelm"},
        {"Nichts", "Engel", "Drache", "Schmetterling", "Phönix"},
        {"Nichts", "Heiligenschein", "Rucksack", "Sonnenbrille"}
    };
    public static final int[] selected = {0, 0, 0};

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("freecosmetics.txt");
    }

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            String[] parts = Files.readString(file()).trim().split(",");
            for (int i = 0; i < selected.length && i < parts.length; i++) {
                int v = Integer.parseInt(parts[i]);
                if (v >= 0 && v < ITEMS[i].length) selected[i] = v;
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[FreeCosmetics] Laden fehlgeschlagen: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), selected[0] + "," + selected[1] + "," + selected[2]);
        } catch (IOException e) {
            System.err.println("[FreeCosmetics] Speichern fehlgeschlagen: " + e.getMessage());
        }
    }
}
