package de.cosmetics;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Fünf Lieblings-Outfits (config/freecosmetics-outfits.txt). */
public final class Outfits {
    public static final int COUNT = 5;
    private static final Wardrobe.Look[] saved = new Wardrobe.Look[COUNT];
    private static boolean loaded;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("freecosmetics-outfits.txt");
    }

    public static Wardrobe.Look get(int index) {
        load();
        return saved[index];
    }

    public static void store(int index) {
        load();
        saved[index] = new Wardrobe.Look(Wardrobe.selected.clone(), Wardrobe.color.clone(), Wardrobe.height.clone());
        write();
    }

    public static void wear(int index) {
        Wardrobe.Look look = get(index);
        if (look == null) return;
        int n = Wardrobe.SLOTS.length;
        System.arraycopy(look.selected(), 0, Wardrobe.selected, 0, n);
        System.arraycopy(look.color(), 0, Wardrobe.color, 0, n);
        System.arraycopy(look.height(), 0, Wardrobe.height, 0, n);
        Wardrobe.save();
    }

    private static void write() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < COUNT; i++) {
            if (saved[i] == null) continue;
            for (int s = 0; s < Wardrobe.SLOTS.length; s++)
                out.append(i).append(';').append(s).append(';')
                   .append(Wardrobe.ITEMS.get(s).get(saved[i].selected()[s]).name()).append(';')
                   .append(saved[i].color()[s]).append(';').append(saved[i].height()[s]).append('\n');
        }
        try {
            Files.writeString(file(), out);
        } catch (IOException e) {
            System.err.println("[FreeCosmetics] Outfits speichern fehlgeschlagen: " + e.getMessage());
        }
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            if (!Files.exists(file())) return;
            int n = Wardrobe.SLOTS.length;
            for (String line : Files.readAllLines(file())) {
                String[] p = line.split(";");
                if (p.length != 5) continue;
                int i = Integer.parseInt(p[0]), s = Integer.parseInt(p[1]);
                if (i < 0 || i >= COUNT || s < 0 || s >= n) continue;
                if (saved[i] == null) saved[i] = new Wardrobe.Look(new int[n], new int[n], new int[n]);
                List<Wardrobe.Item> items = Wardrobe.ITEMS.get(s);
                for (int k = 0; k < items.size(); k++)
                    if (items.get(k).name().equals(p[2])) saved[i].selected()[s] = k;
                saved[i].color()[s] = Math.clamp(Integer.parseInt(p[3]), 0, Wardrobe.RGB);
                saved[i].height()[s] = Math.clamp(Integer.parseInt(p[4]), -12, 12);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[FreeCosmetics] Outfits laden fehlgeschlagen: " + e.getMessage());
        }
    }
}
