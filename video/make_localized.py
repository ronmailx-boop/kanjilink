#!/usr/bin/env python3
"""Build video/promo-916-{es,pt,fr} from the English video/promo-916.

Usage (from the repo root):  python3 make_localized.py video/promo-916 [es pt fr]
Copies the EN project, swaps the on-screen texts, and moves the scenes and
animations to match each language's ElevenLabs narration (timings measured
from the narration's word timestamps). Total length stays 37.5 s.
"""
import json, re, shutil, sys
from pathlib import Path

TOTAL = 37.5

# Anchor times (seconds). G = kanji appears, SUB = "start from zero",
# K / A = taps on "I know it" / "Again", R2 = "No ads", B/P/F = end-card brand / Play / fine print.
TIMING = {
    "es": dict(G=2.45, S2=5.55, S3=6.95, S4=9.5, S5=10.35, S6=13.1, SUB=16.3, S7=17.7, K=18.6, A=20.5,
               S8=23.0, S9=27.2, R2=28.15, S10=29.2, B=31.55, P=32.7, F=33.3),
    "pt": dict(G=2.85, S2=5.5, S3=7.3, S4=9.7, S5=10.5, S6=13.8, SUB=17.3, S7=18.55, K=19.5, A=21.7,
               S8=24.2, S9=28.45, R2=29.4, S10=30.4, B=33.0, P=34.1, F=34.7),
    "fr": dict(G=2.6, S2=5.7, S3=7.3, S4=9.85, S5=10.9, S6=13.85, SUB=17.1, S7=18.2, K=19.25, A=21.4,
               S8=23.75, S9=27.35, R2=28.25, S10=29.05, B=31.35, P=32.4, F=33.0),
}

# (English text in index.html, translated text). Each English string must occur exactly once.
TEXT = {
    "es": [
        ('<div class="line1">You look at your phone all day.</div>', '<div class="line1">Miras tu teléfono todo el día.</div>'),
        ('<div class="glyph-meaning">study, learning</div>', '<div class="glyph-meaning">estudio, aprendizaje</div>'),
        ('What if every glance taught you <em>a kanji?</em>', '¿Y si cada mirada te enseñara <em>un kanji?</em>'),
        ('<div class="tag">Kanji on your lock screen</div>', '<div class="tag">Kanji en tu pantalla de bloqueo</div>'),
        ('On your <em>lock screen</em>', 'En tu <em>pantalla de bloqueo</em>'),
        ('In a home-screen <em>widget</em>', 'En un <em>widget</em> de inicio'),
        ('A gentle <em>notification</em><br />every few hours', 'Una <em>notificación</em> suave<br />cada pocas horas'),
        ('Kanjilink · now</div>', 'Kanjilink · ahora</div>'),
        ('<div class="t1">water</div>', '<div class="t1">agua</div>'),
        ('<span>AGAIN</span><span>I KNOW IT</span>', '<span>OTRA VEZ</span><span>YA LO SÉ</span>'),
        ('Meaning + readings,<br /><em>with romaji</em>', 'Significado + lecturas,<br /><em>con romaji</em>'),
        ('<div class="sub">Start from zero</div>', '<div class="sub">Empieza desde cero</div>'),
        ('<div class="head">Spaced repetition</div>', '<div class="head">Repaso espaciado</div>'),
        ('<div class="m">country</div>', '<div class="m">país</div>'),
        ('Again<small>in 10 min</small>', 'Otra vez<small>en 10 min</small>'),
        ('I know it<small>tomorrow</small>', 'Ya lo sé<small>mañana</small>'),
        ('<div class="label">kanji, JLPT N5 → N1</div>', '<div class="label">kanji, JLPT N5 → N1</div>'),
        ('N5<span>free</span>', 'N5<span>gratis</span>'),
        ('</div>No account</div>', '</div>Sin cuenta</div>'),
        ('</div>No ads</div>', '</div>Sin anuncios</div>'),
        ('Your progress stays on your phone', 'Tu progreso se queda en tu teléfono'),
        ('Just learning,<br />every time you look.', 'Solo aprender,<br />cada vez que miras.'),
        ('<div class="play">Free on Google Play</div>', '<div class="play">Gratis en Google Play</div>'),
        ('JLPT N5 free · Pro unlocks N4–N1', 'JLPT N5 gratis · Pro desbloquea N4–N1'),
    ],
    "pt": [
        ('<div class="line1">You look at your phone all day.</div>', '<div class="line1">Você olha para o celular o dia todo.</div>'),
        ('<div class="glyph-meaning">study, learning</div>', '<div class="glyph-meaning">estudo, aprendizagem</div>'),
        ('What if every glance taught you <em>a kanji?</em>', 'E se cada olhada te ensinasse <em>um kanji?</em>'),
        ('<div class="tag">Kanji on your lock screen</div>', '<div class="tag">Kanji na tela de bloqueio</div>'),
        ('On your <em>lock screen</em>', 'Na <em>tela de bloqueio</em>'),
        ('In a home-screen <em>widget</em>', 'Em um <em>widget</em> na tela inicial'),
        ('A gentle <em>notification</em><br />every few hours', 'Uma <em>notificação</em> discreta<br />a cada poucas horas'),
        ('Kanjilink · now</div>', 'Kanjilink · agora</div>'),
        ('<div class="t1">water</div>', '<div class="t1">água</div>'),
        ('<span>AGAIN</span><span>I KNOW IT</span>', '<span>DE NOVO</span><span>JÁ SEI</span>'),
        ('Meaning + readings,<br /><em>with romaji</em>', 'Significado + leituras,<br /><em>com romaji</em>'),
        ('<div class="sub">Start from zero</div>', '<div class="sub">Comece do zero</div>'),
        ('<div class="head">Spaced repetition</div>', '<div class="head">Repetição espaçada</div>'),
        ('<div class="m">country</div>', '<div class="m">país</div>'),
        ('Again<small>in 10 min</small>', 'De novo<small>em 10 min</small>'),
        ('I know it<small>tomorrow</small>', 'Já sei<small>amanhã</small>'),
        ('N5<span>free</span>', 'N5<span>grátis</span>'),
        ('</div>No account</div>', '</div>Sem conta</div>'),
        ('</div>No ads</div>', '</div>Sem anúncios</div>'),
        ('Your progress stays on your phone', 'Seu progresso fica no seu celular'),
        ('Just learning,<br />every time you look.', 'Só aprender,<br />toda vez que você olha.'),
        ('<div class="play">Free on Google Play</div>', '<div class="play">Grátis no Google Play</div>'),
        ('JLPT N5 free · Pro unlocks N4–N1', 'JLPT N5 grátis · Pro libera N4–N1'),
    ],
    "fr": [
        ('<div class="line1">You look at your phone all day.</div>', '<div class="line1">Vous regardez votre téléphone toute la journée.</div>'),
        ('<div class="glyph-meaning">study, learning</div>', '<div class="glyph-meaning">étudier, apprendre</div>'),
        ('What if every glance taught you <em>a kanji?</em>', 'Et si chaque coup d’œil vous apprenait <em>un kanji&nbsp;?</em>'),
        ('<div class="tag">Kanji on your lock screen</div>', '<div class="tag">Des kanji sur l’écran de verrouillage</div>'),
        ('On your <em>lock screen</em>', 'Sur l’<em>écran de verrouillage</em>'),
        ('In a home-screen <em>widget</em>', 'Dans un <em>widget</em> d’accueil'),
        ('A gentle <em>notification</em><br />every few hours', 'Une <em>notification</em> discrète<br />toutes les quelques heures'),
        ('Kanjilink · now</div>', 'Kanjilink · maintenant</div>'),
        ('<div class="t1">water</div>', '<div class="t1">eau</div>'),
        ('<span>AGAIN</span><span>I KNOW IT</span>', '<span>ENCORE</span><span>JE LE SAIS</span>'),
        ('Meaning + readings,<br /><em>with romaji</em>', 'Sens + lectures,<br /><em>avec romaji</em>'),
        ('<div class="sub">Start from zero</div>', '<div class="sub">Partez de zéro</div>'),
        ('<div class="head">Spaced repetition</div>', '<div class="head">Répétition espacée</div>'),
        ('<div class="m">country</div>', '<div class="m">pays</div>'),
        ('Again<small>in 10 min</small>', 'Encore<small>dans 10 min</small>'),
        ('I know it<small>tomorrow</small>', 'Je le sais<small>demain</small>'),
        ('N5<span>free</span>', 'N5<span>gratuit</span>'),
        ('</div>No account</div>', '</div>Pas de compte</div>'),
        ('</div>No ads</div>', '</div>Pas de pub</div>'),
        ('Your progress stays on your phone', 'Votre progression reste sur votre téléphone'),
        ('Just learning,<br />every time you look.', 'Juste apprendre,<br />à chaque regard.'),
        ('<div class="play">Free on Google Play</div>', '<div class="play">Gratuit sur Google Play</div>'),
        ('JLPT N5 free · Pro unlocks N4–N1', 'JLPT N5 gratuit · Pro débloque N4–N1'),
    ],
}

# Thousands separator for the 2211 counter ("" = none).
SEP = {"es": "", "pt": ".", "fr": " "}

# Extra CSS per language, for texts that are longer than the English ones.
CSS = {
    "es": "",
    "pt": "#s1 .line1 { font-size: 84px; }",
    "fr": "#s1 .line1 { font-size: 74px; } #s2 .tag { font-size: 38px; } #s9 .sub2 { font-size: 40px; padding: 0 60px; }",
}

TAG = "scr" + "ipt"  # the script tag name, split so this file can be pasted through chat

SCENES = ["S2", "S3", "S4", "S5", "S6", "S7", "S8", "S9", "S10"]


def r(x):
    return f"{x:.2f}".rstrip("0").rstrip(".") if "." in f"{x:.2f}" else str(x)


def script(T, sep):
    f = lambda x: r(round(x, 3))
    return f"""
    <{TAG}>
      const tl = gsap.timeline({{ paused: true }});
      const pop = {{ opacity: 0, y: 60 }};
      const popTo = (d) => ({{ opacity: 1, y: 0, duration: d || 0.5, ease: "power3.out" }});
      const SEP = {json.dumps(sep)};
      const fmt = (n) => SEP ? String(n).replace(/\\B(?=(\\d{{3}})+(?!\\d))/g, SEP) : String(n);

      // S1 (first frame must not be empty)
      tl.set("#s1 .line1", {{ opacity: 1 }}, 0);
      tl.fromTo("#s1 .glyph", {{ opacity: 0, scale: 0.7 }}, {{ opacity: 1, scale: 1, duration: 0.7, ease: "back.out(1.6)" }}, {f(T['G'])});
      tl.fromTo("#s1 .glyph-meaning", {{ opacity: 0 }}, {{ opacity: 1, duration: 0.4 }}, {f(T['G']+0.5)});
      tl.fromTo("#s1 .line2", pop, popTo(0.5), {f(T['G']+0.1)});
      tl.to("#s1 .line1", {{ opacity: 0.35, duration: 0.5 }}, {f(T['G'])});

      // S2
      tl.fromTo("#s2 img", {{ opacity: 0, scale: 0.6, rotate: -8 }}, {{ opacity: 1, scale: 1, rotate: 0, duration: 0.55, ease: "back.out(1.8)" }}, {f(T['S2']+0.05)});
      tl.fromTo("#s2 .name", pop, popTo(0.45), {f(T['S2']+0.2)});
      tl.fromTo("#s2 .tag", {{ opacity: 0 }}, {{ opacity: 1, duration: 0.4 }}, {f(T['S2']+0.5)});

      // S3
      tl.fromTo("#s3 .head", pop, popTo(0.45), {f(T['S3']+0.05)});
      tl.fromTo("#s3 .phone", {{ opacity: 0, y: 200 }}, {{ opacity: 1, y: 0, duration: 0.6, ease: "power3.out" }}, {f(T['S3']+0.1)});
      tl.to("#s3 .phone", {{ scale: 1.04, duration: 2, ease: "none" }}, {f(T['S3']+0.7)});

      // S4
      tl.fromTo("#s4 .head", pop, popTo(0.35), {f(T['S4']+0.02)});
      tl.fromTo("#s4 .phone", {{ opacity: 0, x: 300 }}, {{ opacity: 1, x: 0, duration: 0.45, ease: "power3.out" }}, {f(T['S4']+0.02)});

      // S5
      tl.fromTo("#s5 .head", pop, popTo(0.45), {f(T['S5']+0.05)});
      tl.fromTo("#s5 .shade, #s5 .clock", {{ opacity: 0 }}, {{ opacity: 1, duration: 0.4 }}, {f(T['S5']+0.05)});
      tl.fromTo("#s5 .notif", {{ opacity: 0, y: -260 }}, {{ opacity: 1, y: 0, duration: 0.6, ease: "back.out(1.4)" }}, {f(T['S5']+0.65)});

      // S6
      tl.fromTo("#s6 .head", pop, popTo(0.45), {f(T['S6']+0.05)});
      tl.fromTo("#s6 .sub", {{ opacity: 0 }}, {{ opacity: 1, duration: 0.4 }}, {f(T['SUB'])});
      tl.fromTo("#s6 .phone", {{ opacity: 0, y: 220 }}, {{ opacity: 1, y: 0, duration: 0.6, ease: "power3.out" }}, {f(T['S6']+0.15)});
      tl.to("#s6 .phone", {{ y: -120, duration: 3.6, ease: "sine.inOut" }}, {f(T['S6']+1.0)});

      // S7: tap "know it", then "again"
      tl.fromTo("#s7 .head", pop, popTo(0.4), {f(T['S7']+0.05)});
      tl.fromTo("#s7 .card", {{ opacity: 0, scale: 0.9 }}, {{ opacity: 1, scale: 1, duration: 0.5, ease: "power3.out" }}, {f(T['S7']+0.1)});
      tl.fromTo("#s7 .btns", {{ opacity: 0, y: 40 }}, {{ opacity: 1, y: 0, duration: 0.4 }}, {f(T['S7']+0.25)});
      tl.set("#tap", {{ left: 700 }}, {f(T['S7']+0.25)});
      tl.fromTo("#tap", {{ opacity: 0.8, scale: 0.3 }}, {{ opacity: 0, scale: 1.6, duration: 0.6 }}, {f(T['K'])});
      tl.to("#bKnow", {{ scale: 1.12, duration: 0.18, yoyo: true, repeat: 1 }}, {f(T['K'])});
      tl.to("#bAgain", {{ opacity: 0.35, duration: 0.3 }}, {f(T['K']+0.1)});
      tl.to("#bAgain", {{ opacity: 1, duration: 0.3 }}, {f(T['A']-0.5)});
      tl.set("#tap", {{ left: 270 }}, {f(T['A']-0.4)});
      tl.fromTo("#tap", {{ opacity: 0.8, scale: 0.3 }}, {{ opacity: 0, scale: 1.6, duration: 0.6 }}, {f(T['A'])});
      tl.to("#bAgain", {{ scale: 1.12, duration: 0.18, yoyo: true, repeat: 1 }}, {f(T['A'])});
      tl.to("#bKnow", {{ opacity: 0.35, duration: 0.3 }}, {f(T['A']+0.1)});

      // S8
      const counter = {{ v: 0 }};
      tl.fromTo("#s8 .count", {{ opacity: 0, scale: 0.8 }}, {{ opacity: 1, scale: 1, duration: 0.4 }}, {f(T['S8']+0.05)});
      tl.to(counter, {{ v: 2211, duration: 1.8, ease: "power2.out",
        onUpdate: () => {{ document.getElementById("count").textContent = fmt(Math.round(counter.v)); }} }}, {f(T['S8']+0.15)});
      tl.fromTo("#s8 .label", {{ opacity: 0 }}, {{ opacity: 1, duration: 0.4 }}, {f(T['S8']+0.55)});
      tl.fromTo("#s8 .lv", {{ opacity: 0, y: 50 }}, {{ opacity: 1, y: 0, duration: 0.35, stagger: 0.25, ease: "power3.out" }}, {f(T['S8']+1.85)});
      tl.fromTo("#s8 .wall", {{ opacity: 0 }}, {{ opacity: 0.9, duration: 0.6 }}, {f(T['S8']+2.05)});

      // S9
      tl.fromTo("#r1", {{ opacity: 0, x: -120 }}, {{ opacity: 1, x: 0, duration: 0.4, ease: "power3.out" }}, {f(T['S9']+0.05)});
      tl.fromTo("#r2", {{ opacity: 0, x: -120 }}, {{ opacity: 1, x: 0, duration: 0.4, ease: "power3.out" }}, {f(T['R2'])});
      tl.fromTo("#r3", {{ opacity: 0 }}, {{ opacity: 1, duration: 0.4 }}, {f(T['R2']+0.25)});

      // S10
      tl.fromTo("#s10 .glyph", {{ opacity: 0, scale: 0.8 }}, {{ opacity: 1, scale: 1, duration: 0.7, ease: "power3.out" }}, {f(T['S10']+0.05)});
      tl.fromTo("#s10 .slogan", pop, popTo(0.5), {f(T['S10']+0.2)});
      tl.fromTo("#s10 .brand", pop, popTo(0.5), {f(T['B'])});
      tl.fromTo("#s10 .play", {{ opacity: 0, scale: 0.8 }}, {{ opacity: 1, scale: 1, duration: 0.5, ease: "back.out(1.7)" }}, {f(T['P'])});
      tl.fromTo("#s10 .fine", {{ opacity: 0 }}, {{ opacity: 1, duration: 0.5 }}, {f(T['F'])});

      window.__timelines["main"] = tl;
      tl.seek(0);
    </{TAG}>
"""


def build(src: Path, lang: str):
    dst = src.parent / f"{src.name}-{lang}"
    if dst.exists():
        shutil.rmtree(dst)
    shutil.copytree(src, dst, ignore=shutil.ignore_patterns("node_modules", ".hyperframes", "soundtrack.mp3", "meta.json"))
    html = (src / "index.html").read_text(encoding="utf-8")
    T = TIMING[lang]

    for en, tr in TEXT[lang]:
        n = html.count(en)
        if n != 1:
            sys.exit(f"[{lang}] expected 1 match, found {n}: {en!r}")
        html = html.replace(en, tr)

    html = html.replace('<html lang="en"', f'<html lang="{lang}"', 1)

    # Scene clips: start and duration
    starts = {"s1": 0.0}
    for i, k in enumerate(SCENES, start=2):
        starts[f"s{i}"] = T[k]
    ids = [f"s{i}" for i in range(1, 11)]
    for i, sid in enumerate(ids):
        start = starts[sid]
        end = starts[ids[i + 1]] if i + 1 < len(ids) else TOTAL
        pat = re.compile(rf'(<div id="{sid}" class="[^"]*clip" )data-start="[^"]*" data-duration="[^"]*"')
        html, n = pat.subn(rf'\g<1>data-start="{r(start)}" data-duration="{r(round(end - start, 3))}"', html)
        if n != 1:
            sys.exit(f"[{lang}] scene {sid} not found")

    # Timeline script
    new_script = script(T, SEP[lang])
    html, n = re.subn(rf"\n    <{TAG}>\n      const tl = .*?</{TAG}>\n", lambda m: new_script, html, flags=re.S)
    if n != 1:
        sys.exit(f"[{lang}] timeline script not found")

    if CSS[lang]:
        html = html.replace("    </style>", f"      /* {lang} */ {CSS[lang]}\n    </style>", 1)

    (dst / "index.html").write_text(html, encoding="utf-8")
    print(f"built {dst}")


if __name__ == "__main__":
    src = Path(sys.argv[1] if len(sys.argv) > 1 else "video/promo-916")
    for lang in (sys.argv[2:] or ["es", "pt", "fr"]):
        build(src, lang)
