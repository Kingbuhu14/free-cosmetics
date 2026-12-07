package de.cosmetics;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Markierte Lieblings-Cosmetics (config/freecosmetics-favs.txt), Format: slot;name. */
public final class Favorites {
    private static final Set<String> set = new LinkedHashSet<>();
    private static boolean loaded;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("freecosmetics-favs.txt");
    }

    private static String key(int slot, int item) {
        return slot + ";" + Wardrobe.ITEMS.get(slot).get(item).name();
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            if (Files.exists(file())) set.addAll(Files.readAllLines(file()));
        } catch (IOException e) {
            System.err.println("[FreeCosmetics] Favorites could not be loaded: " + e.getMessage());
        }
    }

    public static boolean has(int slot, int item) {
        load();
        return set.contains(key(slot, item));
    }

    public static void toggle(int slot, int item) {
        load();
        String k = key(slot, item);
        if (!set.remove(k)) set.add(k);
        try {
            Files.writeString(file(), String.join("\n", set));
        } catch (IOException e) {
            System.err.println("[FreeCosmetics] Favorites could not be saved: " + e.getMessage());
        }
    }

    /** Alle Favoriten als {slot, item}, nach Tab sortiert. */
    public static List<int[]> list() {
        load();
        List<int[]> out = new ArrayList<>();
        for (int s = 0; s < Wardrobe.SLOTS.length; s++)
            for (int i = 1; i < Wardrobe.ITEMS.get(s).size(); i++)
                if (has(s, i)) out.add(new int[]{s, i});
        return out;
    }
}
