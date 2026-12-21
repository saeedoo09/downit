#!/usr/bin/env python3
"""Rebuilds app/src/main/res/raw/sites.txt, the "All sites" list, from yt-dlp's own readers.

    pip install yt-dlp && python3 scripts/update_sites.py

One line per site: readers for a playlist, a channel or a search of a site that is already there
are dropped, and so are broken readers, adult sites and yt-dlp's internal helpers.
"""
import pathlib
import re
import subprocess
import sys

OUT = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/res/raw/sites.txt"

# yt-dlp marks these 18+ because of one test video each; the sites themselves are general.
GENERAL = """Bluesky Reddit BravoTV CCMA CDA FOX KinoPoisk MagellanTV NBC NationalGeographicTV Netzkino Nintendo
PolsatGo Syfy TrueID USANetwork Vevo ViuOTTIndonesia YandexVideo goodgame iq.com tvigle OnDemandKorea Cineverse Mzaalo""".split()

SKIP = re.compile(
    r"porn|xhamster|spankbang|redgifs|manyvids|cammodels|eroprofile|thisvid|iwara|^oftv|^piracy$|^commonmistakes$|^drm$"
    r"|unicodebom|testurl|^html5$|^generic$|^blob$|^liability$|viewsource|^href|^rtmp$|^lnk$|extractor|^embedly$|elementor"
    r"|^pyvideo|fc2|nitter|^xboxclips",
    re.I,
)
PART = (
    r"(playlists?|channel|users?|live|livelist|recordings|movies|vod|series|season|shows?|episodes?|articles?|videos?|embeds?"
    r"|collection|category|clips?|albums?|artist|tag|search|course|lesson|profile|podcasts?|folder|audio|catalog|session|room"
    r"|news|story|post|moment|media|tab|crew|team|group|feed|page|player|prefix|redirecturl|pluginsvideo|ios|ytbe|livestream"
    r"|section|radio|tv)+$"
)


def readers(*options):
    out = subprocess.run([sys.executable, "-m", "yt_dlp", *options, "--list-extractors"], capture_output=True, text=True, check=True)
    for line in out.stdout.splitlines():
        if "(CURRENTLY BROKEN)" not in line:
            yield line.split(":")[0].strip()


names = {}
for name in list(readers("--age-limit", "10")) + [n for n in readers() if n in GENERAL]:
    if name and not SKIP.search(name):
        names.setdefault(name.lower(), name)

groups = {}
for key, name in names.items():
    base = re.sub(PART, "", key)
    if len(base) >= 3 and base != key and base in names:
        continue
    groups.setdefault(base if len(base) >= 4 else key, []).append(name)

sites = sorted({min(g, key=lambda n: (len(n), n)) for g in groups.values()}, key=str.lower)
OUT.write_text("\n".join(sites) + "\n", encoding="utf-8")
print(len(sites), "sites")
