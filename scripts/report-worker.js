// Cloudflare Worker that collects anonymous "site X failed" reports from Downit.
// The app sends only { site, kind, app }: a domain, a failure kind and the app version.
//
// Deploy (free tier is plenty):
//   1. Cloudflare dashboard -> Workers & Pages -> Create -> paste this file.
//   2. Settings -> Bindings -> add a KV namespace bound as REPORTS.
//   3. Settings -> Variables -> add a secret STATS_KEY (any long random string).
//   4. Put the Worker URL in the repo as a build property REPORT_URL
//      (CI: add it as a repository variable and export REPORT_URL), e.g. https://downit-reports.you.workers.dev
//   5. See the counts at: https://<worker>/stats?key=<STATS_KEY>
export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (request.method === "GET" && url.pathname === "/stats") {
      if (url.searchParams.get("key") !== env.STATS_KEY) return new Response("forbidden", { status: 403 });
      const list = await env.REPORTS.list({ prefix: "r:" });
      const rows = [];
      for (const k of list.keys) rows.push({ key: k.name.slice(2), count: Number(await env.REPORTS.get(k.name)) });
      rows.sort((a, b) => b.count - a.count);
      return Response.json(rows);
    }

    if (request.method !== "POST") return new Response("ok");
    let body;
    try {
      body = await request.json();
    } catch {
      return new Response("bad request", { status: 400 });
    }
    const site = String(body.site || "").toLowerCase();
    const kind = String(body.kind || "");
    const app = String(body.app || "").slice(0, 20);
    // Accept only a plain domain; never store anything else.
    if (!/^[a-z0-9.-]{3,80}$/.test(site) || !/^[A-Za-z]{3,20}$/.test(kind)) {
      return new Response("bad request", { status: 400 });
    }
    const key = `r:${site}|${kind}|${app}`;
    const n = Number((await env.REPORTS.get(key)) || 0) + 1;
    await env.REPORTS.put(key, String(n));
    return new Response("ok");
  },
};
