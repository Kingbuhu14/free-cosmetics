package de.cosmetics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/** Tauscht Outfits über den Online-Dienst aus. Nur aktiv, wenn der Spieler es einschaltet. */
public final class Sync {
    /** Adresse des Dienstes, z. B. https://freecosmetics.NAME.workers.dev */
    private static final String URL = "https://freecosmetics.kingbuhuyt.workers.dev";

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private static final Map<UUID, Wardrobe.Look> LOOKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> NEXT = new ConcurrentHashMap<>();
    private static boolean enabled;
    private static volatile boolean busy;
    private static volatile String token, uploaded;
    private static volatile long pauseUntil;
    private static int ticks;
    private static volatile String status = "wartet (10 Sekunden in einer Welt bleiben)";

    public static String status() {
        return status;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("freecosmetics-online.txt");
    }

    public static boolean available() {
        return !URL.isEmpty();
    }

    public static boolean enabled() {
        return enabled && available();
    }

    public static void load() {
        try {
            enabled = Files.exists(file()) && Files.readString(file()).trim().equals("on");
        } catch (IOException e) {
            enabled = false;
        }
    }

    public static void toggle() {
        enabled = !enabled;
        uploaded = null;
        pauseUntil = 0;
        status = "wartet (10 Sekunden in einer Welt bleiben)";
        LOOKS.clear();
        NEXT.clear();
        try {
            Files.writeString(file(), enabled ? "on" : "off");
        } catch (IOException e) {
            System.err.println("[FreeCosmetics] " + e.getMessage());
        }
    }

    public static Wardrobe.Look lookOf(UUID id) {
        return enabled() ? LOOKS.get(id) : null;
    }

    /** Wird jeden Tick aufgerufen, arbeitet aber nur alle 5 Sekunden und nie im Spiel-Thread. */
    public static void tick(Minecraft mc) {
        if (!enabled() || mc.level == null || mc.player == null || ++ticks % 100 != 0) return;
        long now = System.currentTimeMillis();
        if (busy || now < pauseUntil) return;

        String mine = serialize();
        if (!mine.equals(uploaded)) {
            upload(mc, mine);
            return;
        }
        List<UUID> wanted = new ArrayList<>();
        for (var player : mc.level.players()) {
            UUID id = player.getUUID();
            // Version 4 = echte Konten, NPCs werden übersprungen
            if (player == mc.player || id.version() != 4 || NEXT.getOrDefault(id, 0L) > now) continue;
            wanted.add(id);
            if (wanted.size() == 40) break;
        }
        if (!wanted.isEmpty()) download(wanted);
    }

    private static String plain(UUID id) {
        return id.toString().replace("-", "");
    }

    private static HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(URL + path)).timeout(Duration.ofSeconds(10));
    }

    private static CompletableFuture<HttpResponse<String>> send(HttpRequest r) {
        return HTTP.sendAsync(r, HttpResponse.BodyHandlers.ofString());
    }

    private static void finish(Throwable error) {
        busy = false;
        if (error != null) {
            pauseUntil = System.currentTimeMillis() + 120_000;
            Throwable cause = error;
            while (cause.getCause() != null) cause = cause.getCause();
            status = "Fehler: " + error.getMessage() + " | " + cause.getClass().getSimpleName() + " " + cause.getMessage();
            System.err.println("[FreeCosmetics] Online-Dienst: " + error.getMessage());
        }
    }

    private static void upload(Minecraft mc, String outfit) {
        busy = true;
        String name = mc.getUser().getName();
        UUID profile = mc.getUser().getProfileId();
        String access = mc.getUser().getAccessToken();
        CompletableFuture<String> login = token != null ? CompletableFuture.completedFuture(token)
                : CompletableFuture.supplyAsync(() -> {
                    String serverId = plain(UUID.randomUUID());
                    try {
                        // Der Zugangsschlüssel geht nur an Mojang, nie an unseren Dienst
                        mc.services().sessionService().joinServer(profile, access, serverId);
                    } catch (Exception e) {
                        throw new IllegalStateException("Mojang-Anmeldung fehlgeschlagen", e);
                    }
                    return serverId;
                }).thenCompose(serverId -> {
                    JsonObject body = new JsonObject();
                    body.addProperty("name", name);
                    body.addProperty("serverId", serverId);
                    return send(request("/auth").POST(HttpRequest.BodyPublishers.ofString(body.toString())).build());
                }).thenApply(res -> {
                    if (res.statusCode() != 200) throw new IllegalStateException("Anmeldung " + res.statusCode());
                    return token = JsonParser.parseString(res.body()).getAsJsonObject().get("token").getAsString();
                });
        login.thenCompose(t -> send(request("/outfit").header("authorization", t)
                        .PUT(HttpRequest.BodyPublishers.ofString(outfit)).build()))
             .thenAccept(res -> {
                 if (res.statusCode() == 401) token = null;
                 if (res.statusCode() != 200) throw new IllegalStateException("Hochladen " + res.statusCode());
                 uploaded = outfit;
                 status = "Outfit hochgeladen";
             }).whenComplete((v, e) -> finish(e));
    }

    private static void download(List<UUID> ids) {
        busy = true;
        String list = String.join(",", ids.stream().map(Sync::plain).toList());
        send(request("/outfits?ids=" + list).GET().build()).thenAccept(res -> {
            if (res.statusCode() != 200) throw new IllegalStateException("Abfragen " + res.statusCode());
            JsonObject all = JsonParser.parseString(res.body()).getAsJsonObject();
            for (UUID id : ids) {
                JsonElement entry = all.get(plain(id));
                if (entry != null) LOOKS.put(id, parse(entry.getAsJsonArray()));
                else LOOKS.remove(id);
                NEXT.put(id, System.currentTimeMillis() + (entry != null ? 180_000 : 600_000));
            }
        }).whenComplete((v, e) -> finish(e));
    }

    private static String serialize() {
        JsonArray all = new JsonArray();
        for (int s = 0; s < Wardrobe.SLOTS.length; s++) {
            JsonArray one = new JsonArray();
            String nm = Wardrobe.get(s).name();
            int col = Wardrobe.color[s];
            if (col >= Wardrobe.FLAG) { // eigene Farbe als #rrggbb im Namen, damit der Dienst gleich bleibt
                nm += "#" + String.format("%06x", col & 0xFFFFFF);
                col = 0;
            }
            one.add(nm);
            one.add(col);
            one.add(Wardrobe.height[s]);
            all.add(one);
        }
        return all.toString();
    }

    private static Wardrobe.Look parse(JsonArray all) {
        int n = Wardrobe.SLOTS.length;
        Wardrobe.Look look = new Wardrobe.Look(new int[n], new int[n], new int[n]);
        for (int s = 0; s < Math.min(n, all.size()); s++) {
            JsonArray one = all.get(s).getAsJsonArray();
            String raw = one.get(0).getAsString();
            int hash = raw.indexOf('#');
            String name = hash < 0 ? raw : raw.substring(0, hash);
            var items = Wardrobe.ITEMS.get(s);
            for (int i = 0; i < items.size(); i++)
                if (items.get(i).name().equals(name)) look.selected()[s] = i;
            look.color()[s] = Wardrobe.fixColor(one.get(1).getAsInt());
            if (hash >= 0) {
                try {
                    look.color()[s] = Wardrobe.FLAG | (Integer.parseInt(raw.substring(hash + 1), 16) & 0xFFFFFF);
                } catch (NumberFormatException ignored) {
                }
            }
            look.height()[s] = Math.clamp(one.get(2).getAsInt(), -12, 12);
        }
        return look;
    }
}
