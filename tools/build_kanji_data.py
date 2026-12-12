#!/usr/bin/env python3
"""Builds app/src/main/assets/kanji.json from KANJIDIC2 + JMdict (EDRDG) + JLPT N-levels.

Sources (see ATTRIBUTION.md):
  - KANJIDIC2, EDRDG, CC BY-SA 4.0: https://www.edrdg.org/kanjidic/kanjidic2.xml.gz
  - JMdict, EDRDG, CC BY-SA 4.0: https://www.edrdg.org/pub/Nihongo/JMdict.gz (example words)
  - JLPT N5-N1 lists by Jonathan Waller (tanos.co.uk), taken from the `jlpt_new`
    field of https://github.com/davidluzgouveia/kanji-data (MIT). No WaniKani data is used.

Usage: python3 tools/build_kanji_data.py <kanjidic2.xml> <kanji-data.json> <out.json> [JMdict]
Re-run with the newest KANJIDIC2 and JMdict before each release (EDRDG licence, section 4).
"""
import json
import re
import sys
import xml.etree.ElementTree as ET

KANA = {
    "きゃ": "kya", "きゅ": "kyu", "きょ": "kyo", "しゃ": "sha", "しゅ": "shu", "しょ": "sho",
    "ちゃ": "cha", "ちゅ": "chu", "ちょ": "cho", "にゃ": "nya", "にゅ": "nyu", "にょ": "nyo",
    "ひゃ": "hya", "ひゅ": "hyu", "ひょ": "hyo", "みゃ": "mya", "みゅ": "myu", "みょ": "myo",
    "りゃ": "rya", "りゅ": "ryu", "りょ": "ryo", "ぎゃ": "gya", "ぎゅ": "gyu", "ぎょ": "gyo",
    "じゃ": "ja", "じゅ": "ju", "じょ": "jo", "びゃ": "bya", "びゅ": "byu", "びょ": "byo",
    "ぴゃ": "pya", "ぴゅ": "pyu", "ぴょ": "pyo",
    "あ": "a", "い": "i", "う": "u", "え": "e", "お": "o", "か": "ka", "き": "ki", "く": "ku",
    "け": "ke", "こ": "ko", "さ": "sa", "し": "shi", "す": "su", "せ": "se", "そ": "so",
    "た": "ta", "ち": "chi", "つ": "tsu", "て": "te", "と": "to", "な": "na", "に": "ni",
    "ぬ": "nu", "ね": "ne", "の": "no", "は": "ha", "ひ": "hi", "ふ": "fu", "へ": "he",
    "ほ": "ho", "ま": "ma", "み": "mi", "む": "mu", "め": "me", "も": "mo", "や": "ya",
    "ゆ": "yu", "よ": "yo", "ら": "ra", "り": "ri", "る": "ru", "れ": "re", "ろ": "ro",
    "わ": "wa", "ゐ": "i", "ゑ": "e", "を": "o", "ん": "n", "が": "ga", "ぎ": "gi", "ぐ": "gu",
    "げ": "ge", "ご": "go", "ざ": "za", "じ": "ji", "ず": "zu", "ぜ": "ze", "ぞ": "zo",
    "だ": "da", "ぢ": "ji", "づ": "zu", "で": "de", "ど": "do", "ば": "ba", "び": "bi",
    "ぶ": "bu", "べ": "be", "ぼ": "bo", "ぱ": "pa", "ぴ": "pi", "ぷ": "pu", "ぺ": "pe",
    "ぽ": "po", "ぁ": "a", "ぃ": "i", "ぅ": "u", "ぇ": "e", "ぉ": "o", "ゃ": "ya", "ゅ": "yu",
    "ょ": "yo", "ー": "-",
}


# Meaning languages bundled besides English (KANJIDIC2 m_lang); the app UI is translated to the same set.
LANGS = ("es", "fr", "pt")

RADICAL_NO = re.compile(r"radical \(no\.\s*\d+\)")
RADICAL_NO_ANY = re.compile(r"\(no\.\s*\d+\)")


def kata_to_hira(s):
    return "".join(chr(ord(c) - 0x60) if "ァ" <= c <= "ヶ" else c for c in s)


def romaji(kana):
    s = kata_to_hira(kana)
    out, i = [], 0
    while i < len(s):
        if s[i] == "っ" and i + 1 < len(s):
            nxt = KANA.get(s[i + 1:i + 3]) or KANA.get(s[i + 1], "")
            out.append(nxt[:1])
            i += 1
            continue
        if s[i:i + 2] in KANA:
            out.append(KANA[s[i:i + 2]])
            i += 2
            continue
        out.append(KANA.get(s[i], s[i]))  # keeps "." and "-" markers
        i += 1
    return "".join(out)


def okurigana(r):
    """KANJIDIC marks okurigana with a dot: まな.ぶ -> まな(ぶ)."""
    if "." in r:
        stem, tail = r.split(".", 1)
        return f"{stem}({tail})"
    return r


# --- Example words from JMdict -------------------------------------------------------------
# Up to EXAMPLES common words per kanji. A word is "common" when JMdict marks it news1, ichi1,
# spec1, spec2 or gai1 (the same rule as JMdict's own "common" flag). Words whose other kanji are
# harder than the kanji itself (a lower N number) are used only when nothing easier exists.
EXAMPLES = 3
COMMON = {"news1", "ichi1", "spec1", "spec2", "gai1"}
SKIP_MISC = {"arch", "obs", "vulg", "X", "derog", "rare", "sens", "obsc"}
JM_LANGS = {"spa": "es", "fre": "fr", "por": "pt"}
XML_LANG = "{http://www.w3.org/XML/1998/namespace}lang"
PAREN = re.compile(r"\s*\([^)]*\)")


def is_kana(c):
    return "\u3040" <= c <= "\u30ff"


def short_gloss(glosses, limit=40):
    """First one or two glosses, without parenthesised notes, cut to a short line."""
    out = []
    for g in glosses:
        g = PAREN.sub("", g).strip()
        # Interjections and editorial notes ("¡beban!", "{sumō}") rarely match the word's main sense.
        if not g or g in out or "!" in g or "{" in g:
            continue
        if out and len("; ".join(out + [g])) > limit:
            break
        out.append(g)
        if len(out) == 2:
            break
    return "; ".join(out)


def jmdict_words(jm_path):
    """Yields (word, reading, rank, misc, english, {lang: gloss}) for common JMdict words."""
    for _, e in ET.iterparse(jm_path, events=("end",)):
        if e.tag != "entry":
            continue
        kebs = []
        for k in e.findall("k_ele"):
            pri = {p.text for p in k.findall("ke_pri")}
            if pri & COMMON and k.find("ke_inf") is None:
                nf = min((int(p[2:]) for p in pri if p.startswith("nf")), default=99)
                kebs.append((k.findtext("keb"), nf))
        if kebs:
            senses = e.findall("sense")
            misc = {m.text for s in senses[:1] for m in s.findall("misc")}
            english, other = [], {}
            for s in senses:
                gl = s.findall("gloss")
                lang = gl[0].get(XML_LANG, "eng") if gl else None
                if lang == "eng" and not english:
                    english = [g.text for g in gl if g.text]
                elif lang in JM_LANGS:
                    other.setdefault(JM_LANGS[lang], []).extend(g.text for g in gl if g.text)
            for keb, nf in kebs:
                reb = None
                for r in e.findall("r_ele"):
                    if r.find("re_nokanji") is not None or r.find("re_inf") is not None:
                        continue
                    restr = [x.text for x in r.findall("re_restr")]
                    if restr and keb not in restr:
                        continue
                    reb = r.findtext("reb")
                    break
                if reb and english:
                    yield keb, reb, nf, misc, english, other
        e.clear()


def add_examples(out, jm_path):
    level = {e["k"]: e["n"] for e in out}
    cands = {k: [] for k in level}
    for word, reading, nf, misc, english, other in jmdict_words(jm_path):
        if misc & SKIP_MISC or not 2 <= len(word) <= 4:
            continue
        chars = [c for c in word if not is_kana(c)]
        if any(c not in level for c in chars):
            continue  # only words made of kana and JLPT kanji
        for c in set(chars):
            # 0 = every other kanji is as easy or easier; 1 = harder ones too.
            harder = any(level[o] < level[c] for o in chars if o != c)
            cands[c].append(((harder, nf, len(word)), word, reading, english, other))
    filled = 0
    for e in out:
        picked, readings = [], set()
        for _, word, reading, english, other in sorted(cands[e["k"]], key=lambda x: x[0]):
            if reading in readings or any(word == p["w"] for p in picked):
                continue
            meaning = short_gloss(english)
            if not meaning:
                continue  # every English gloss was an interjection or a note (只今: "Here I am!")
            ex = {"w": word, "r": reading, "rr": romaji(reading), "m": meaning}
            for lang, gl in other.items():
                # JMdict's Spanish and French glosses are not split by sense: a long list mixes
                # senses (就職: "intronisation; trouver un emploi"), so use only short, clear ones.
                if len(gl) > 3:
                    continue
                g = short_gloss(gl)
                if g:
                    ex[f"m_{lang}"] = g
            picked.append(ex)
            readings.add(reading)
            if len(picked) == EXAMPLES:
                break
        if picked:
            e["ex"] = picked
            filled += 1
    return filled


def main(kd2_path, levels_path, out_path, jm_path=None):
    levels = {k: v["jlpt_new"] for k, v in json.load(open(levels_path, encoding="utf-8")).items()
              if v.get("jlpt_new")}
    root = ET.parse(kd2_path).getroot()
    header = root.find("header")
    version = {
        "file_version": header.findtext("file_version"),
        "database_version": header.findtext("database_version"),
        "date_of_creation": header.findtext("date_of_creation"),
    }
    out = []
    for ch in root.iter("character"):
        lit = ch.findtext("literal")
        if lit not in levels:
            continue
        misc = ch.find("misc")
        rm = ch.find("reading_meaning")
        on, kun, meanings = [], [], []
        other = {lang: [] for lang in LANGS}
        if rm is not None:
            for grp in rm.iter("rmgroup"):
                for r in grp.findall("reading"):
                    if r.get("r_type") == "ja_on":
                        on.append(r.text)
                    elif r.get("r_type") == "ja_kun":
                        kun.append(r.text)
                for m in grp.findall("meaning"):
                    lang = m.get("m_lang")
                    if lang is None:
                        meanings.append(m.text)
                    elif lang in other and m.text:
                        other[lang].append(m.text)
        # "one radical (no.1)" is dictionary bookkeeping, not a meaning learners need.
        plain = [m for m in meanings if not RADICAL_NO.search(m)]
        meanings = plain or meanings
        if not meanings:
            continue
        entry = {
            "k": lit,
            "n": levels[lit],
            "s": int(misc.findtext("stroke_count") or 0),
            "f": int(misc.findtext("freq") or 9999),
            "on": on,
            "onr": [romaji(x) for x in on],
            "kun": [okurigana(x) for x in kun],
            "kunr": [okurigana(romaji(x)) for x in kun],
            "m": meanings,
        }
        # Spanish, French and Portuguese meanings where KANJIDIC2 has them; the app falls back to English.
        english_has_names = any(m[:1].isupper() for m in meanings)
        for lang, ms in other.items():
            # Radical bookkeeping in any language, e.g. "radical un (no. 1)".
            ms = [m for m in ms if not RADICAL_NO_ANY.search(m)]
            # Some translations start with a capital ("País", "Ano"); lowercase them unless the
            # English meanings hold a name (like "Japan"), where the capital may be right.
            if not english_has_names:
                ms = [m[:1].lower() + m[1:] if m[:1].isupper() and not m[1:2].isupper() else m for m in ms]
            if ms:
                entry[f"m_{lang}"] = ms
        out.append(entry)
    # Study order: easiest level first (N5), then by frequency.
    out.sort(key=lambda e: (-e["n"], e["f"], e["s"]))
    with_examples = add_examples(out, jm_path) if jm_path else 0
    json.dump({"source": version, "kanji": out}, open(out_path, "w", encoding="utf-8"),
              ensure_ascii=False, separators=(",", ":"))
    by_level = {n: sum(1 for e in out if e["n"] == n) for n in (5, 4, 3, 2, 1)}
    print(f"wrote {len(out)} kanji {by_level} from KANJIDIC2 {version}")
    for lang in LANGS:
        have = {n: sum(1 for e in out if e["n"] == n and f"m_{lang}" in e) for n in (5, 4, 3, 2, 1)}
        print(f"  meanings in {lang}: {sum(have.values())} of {len(out)} {have}")
    if jm_path:
        print(f"  example words (JMdict): {with_examples} of {len(out)} kanji have at least one")
        for lang in LANGS:
            n = sum(1 for e in out for x in e.get("ex", []) if f"m_{lang}" in x)
            print(f"    example glosses in {lang}: {n} of {sum(len(e.get('ex', [])) for e in out)}")


if __name__ == "__main__":
    main(*sys.argv[1:5])
