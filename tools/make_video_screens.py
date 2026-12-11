#!/usr/bin/env python3
"""Localized app screens for the promo videos.

Run from the repo root after:  ./gradlew testDebugUnitTest --tests '*VideoScreensTest'
Reads app/build/screenshots/video-<lang>-*.png and writes video/promo-916-<lang>/assets/img/screen1.png (lock screen),
screen2.png (app home) and screen4.png (home-screen widgets), 840x1495 like the English video's screens.
Usage: python3 tools/make_video_screens.py [es pt fr]   (en = check against the English screens)
"""
import os, sys
from PIL import Image, ImageDraw, ImageFont

RAW = "app/build/screenshots"
INTER = "/usr/share/fonts/opentype/inter/Inter-{}.otf"
HEEBO = "video/promo-916/assets/fonts/heebo-{}.ttf"
ICON = "video/promo-916/assets/img/icon.png"
SIZE = (840, 1495)
CREAM = "#F4F1EA"
DATE = {"en": "Monday 23 November", "es": "lunes, 23 de noviembre", "pt": "segunda-feira, 23 de novembro", "fr": "lundi 23 novembre"}


def font(weight, size):
    p = INTER.format(weight)
    if os.path.exists(p):
        return ImageFont.truetype(p, size)
    w = {"Light": "400", "Medium": "400", "Regular": "400", "Bold": "800"}[weight]
    return ImageFont.truetype(HEEBO.format(w), size)


def out(img, lang, n):
    d = f"video/promo-916-{lang}/assets/img" if lang != "en" else "video/out/screens-en"
    os.makedirs(d, exist_ok=True)
    img.convert("RGB").resize(SIZE, Image.LANCZOS).save(f"{d}/screen{n}.png")


def lock(lang):
    im = Image.open(f"{RAW}/video-{lang}-lock.png").convert("RGB")
    d = ImageDraw.Draw(im)
    d.text((540, 300), DATE[lang], font=font("Medium", 40), fill="#A9A59D", anchor="mm")
    d.text((540, 420), "08:41", font=font("Light", 170), fill=CREAM, anchor="mm")
    return im


def widgets(lang):
    im = Image.new("RGB", (1080, 1920), (46, 52, 64))
    wide = Image.open(f"{RAW}/video-{lang}-widget-wide.png").convert("RGBA")
    small = Image.open(f"{RAW}/video-{lang}-widget-small.png").convert("RGBA")
    im.paste(wide, ((1080 - wide.width) // 2, 360), wide)
    im.paste(small, ((1080 - wide.width) // 2, 360 + wide.height + 60), small)
    d = ImageDraw.Draw(im)
    r = 82
    for i, c in enumerate(["#DADDD6", None, "#BFD3E6", "#F1E3B6"]):
        cx, cy = 134 + i * 270, 1640
        if c:
            d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=c)
        else:
            icon = Image.open(ICON).convert("RGBA").resize((2 * r, 2 * r), Image.LANCZOS)
            mask = Image.new("L", icon.size, 0)
            ImageDraw.Draw(mask).ellipse((0, 0, 2 * r, 2 * r), fill=255)
            im.paste(icon, (cx - r, cy - r), mask)
    return im


def main(langs):
    for lang in langs:
        out(lock(lang), lang, 1)
        out(Image.open(f"{RAW}/video-{lang}-home.png"), lang, 2)
        out(widgets(lang), lang, 4)
        print("screens for", lang)


if __name__ == "__main__":
    main(sys.argv[1:] or ["es", "pt", "fr"])
