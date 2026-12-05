// Free Cosmetics Online-Dienst (Cloudflare Worker)
// Braucht: KV-Namespace mit Bindung OUTFITS und ein Secret namens SECRET
const json = (data, status = 200) =>
  new Response(JSON.stringify(data), { status, headers: { "content-type": "application/json" } });

async function sign(text, secret) {
  const key = await crypto.subtle.importKey("raw", new TextEncoder().encode(secret),
    { name: "HMAC", hash: "SHA-256" }, false, ["sign"]);
  const mac = await crypto.subtle.sign("HMAC", key, new TextEncoder().encode(text));
  return [...new Uint8Array(mac)].map(b => b.toString(16).padStart(2, "0")).join("");
}

const validOutfit = o => Array.isArray(o) && o.length >= 6 && o.length <= 8 && o.every(s =>
  Array.isArray(s) && s.length === 3 && typeof s[0] === "string" && s[0].length <= 32 &&
  Number.isInteger(s[1]) && s[1] >= 0 && s[1] <= 9 &&
  Number.isInteger(s[2]) && s[2] >= -12 && s[2] <= 12);

export default {
  async fetch(request, env) {
    if (!env.SECRET || !env.OUTFITS) return json({ error: "Dienst nicht eingerichtet" }, 500);
    const url = new URL(request.url);

    // Anmeldung: Mojang bestätigt, dass der Spieler wirklich er selbst ist
    if (request.method === "POST" && url.pathname === "/auth") {
      const body = await request.json().catch(() => null);
      if (!body || !/^\w{1,16}$/.test(body.name) || !/^[0-9a-f]{32}$/.test(body.serverId)) return json({ error: "bad" }, 400);
      const res = await fetch("https://sessionserver.mojang.com/session/minecraft/hasJoined?username=" +
        body.name + "&serverId=" + body.serverId);
      if (res.status !== 200) return json({ error: "mojang " + res.status }, 401);
      const id = (await res.json()).id;
      const until = Date.now() + 12 * 3600 * 1000;
      return json({ token: id + "." + until + "." + await sign(id + "." + until, env.SECRET) });
    }

    // Eigenes Outfit speichern
    if (request.method === "PUT" && url.pathname === "/outfit") {
      const [id, until, mac] = (request.headers.get("authorization") || "").split(".");
      if (!mac || Number(until) < Date.now() || mac !== await sign(id + "." + until, env.SECRET)) return json({ error: "auth" }, 401);
      const text = await request.text();
      let outfit = null;
      try { outfit = JSON.parse(text); } catch { }
      if (text.length > 800 || !validOutfit(outfit)) return json({ error: "bad" }, 400);
      await env.OUTFITS.put(id, JSON.stringify(outfit), { expirationTtl: 60 * 24 * 3600 });
      return json({ ok: true });
    }

    // Outfits anderer Spieler abfragen
    if (request.method === "GET" && url.pathname === "/outfits") {
      const ids = (url.searchParams.get("ids") || "").split(",").filter(i => /^[0-9a-f]{32}$/.test(i)).slice(0, 40);
      const result = {};
      await Promise.all(ids.map(async id => {
        const value = await env.OUTFITS.get(id, { type: "json", cacheTtl: 60 });
        if (value) result[id] = value;
      }));
      return json(result);
    }
    return json({ error: "not found" }, 404);
  }
};
