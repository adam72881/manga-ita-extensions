#!/usr/bin/env python3
"""Controlla le parti di mangaball.net usate da Manga Ball ITA prima di compilare."""
import json
from urllib.request import Request, urlopen

BASE = "https://mangaball.net"
TITLE_ID = "685164b3702284f83417b64f"  # Way to Be the Evil Emperor
UA = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130 Mobile Safari/537.36"


def fetch(url, data=None, content_type=None):
    headers = {"User-Agent": UA, "X-Requested-With": "XMLHttpRequest", "Referer": BASE + "/"}
    if content_type:
        headers["Content-Type"] = content_type
    with urlopen(Request(url, data=data, headers=headers), timeout=30) as response:
        return response.read().decode("utf-8", "replace")


def fail(message):
    raise SystemExit(f"Controllo preliminare fallito: {message}; non compilare/pubblicare.")


search = json.loads(fetch(f"{BASE}/api/v1/title/search-advanced?page=1&limit=24&sort_by=views&sort_order=desc&tag_mode=AND&adult_mode=all&chapterLanguage=it,it-it"))
if not search.get("data"):
    fail("la ricerca dei titoli con capitoli in italiano è vuota")
print("Ricerca (capitoli in italiano):", len(search["data"]), "titoli, es.", [t.get("name") for t in search["data"][:3]])

detail = json.loads(fetch(f"{BASE}/api/v1/title/detail/{TITLE_ID}")).get("data") or {}
if not detail.get("name") or "description" not in detail:
    fail("la scheda del titolo di prova non ha nome o descrizione")
print("Scheda:", detail["name"], "| paragrafi descrizione:", len(detail.get("description") or []))

chapters = json.loads(fetch(
    f"{BASE}/api/v1/chapter/chapter-listing-by-title-id",
    data=json.dumps({"title_id": TITLE_ID}).encode(),
    content_type="application/json",
)).get("data") or []
italian = [c for c in chapters if c.get("lang") in ("it", "it-it")]
if not italian:
    fail("il titolo di prova non ha capitoli in italiano")
print("Capitoli:", len(chapters), "totali,", len(italian), "in italiano")

print("Controllo preliminare superato.")
