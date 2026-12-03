"""Instagram launch posts (1080x1350, 4:5) from the Play store assets.

Run from the repo root: python3 tools/make_instagram_posts.py
Output: marketing/instagram/posts/01.png ... 08.png (01 = intro post, uploaded LAST so it shows first)
and marketing/instagram/profile.png (the app icon, 1080x1080).
Posts 02-08 are the real en-US Play screenshots on a 4:5 canvas in their own background colour.
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
SHOTS = ROOT / "store/en-US/phoneScreenshots"
OUT = ROOT / "marketing/instagram"
INTER = "/usr/share/fonts/opentype/inter/Inter-{}.otf"
KANJI = str(ROOT / "app/src/main/res/font/noto_sans_jp_bold.otf")
W, H = 1080, 1350
DARK, CREAM, MUTED, RED = "#15161A", "#F2EFE8", "#A9A59D", "#E8634F"


def font(weight, size):
    return ImageFont.truetype(INTER.format(weight), size)


def intro():
    im = Image.new("RGB", (W, H), DARK)
    d = ImageDraw.Draw(im)
    icon = Image.open(SHOTS.parent / "icon.png").convert("RGBA").resize((200, 200), Image.LANCZOS)
    im.paste(icon, ((W - 200) // 2, 110), icon)
    d.text((W / 2, 400), "Kanjilink", font=font("Bold", 96), fill=CREAM, anchor="mm")
    d.text((W / 2, 490), "Learn kanji every time", font=font("Regular", 50), fill=MUTED, anchor="mm")
    d.text((W / 2, 552), "you look at your phone", font=font("Regular", 50), fill=MUTED, anchor="mm")
    d.text((W / 2, 680), "JLPT N5", font=font("Bold", 40), fill=RED, anchor="mm")
    d.text((W / 2, 900), "学", font=ImageFont.truetype(KANJI, 330), fill=CREAM, anchor="mm")
    d.text((W / 2, 1120), "study, learning, science", font=font("Bold", 46), fill=CREAM, anchor="mm")
    d.text((W / 2, 1180), "ガク gaku · まな(ぶ) mana(bu)", font=ImageFont.truetype(
        "/usr/share/fonts/opentype/ipafont-gothic/ipag.ttf", 38), fill=MUTED, anchor="mm")
    d.text((W / 2, 1275), "Lock screen · Widget · Notifications", font=font("Medium", 34), fill=MUTED, anchor="mm")
    return im


def padded(shot):
    src = Image.open(shot).convert("RGB")
    bg = src.getpixel((5, 5))
    src = src.resize((round(1080 * H / 1920), H), Image.LANCZOS)
    im = Image.new("RGB", (W, H), bg)
    im.paste(src, ((W - src.width) // 2, 0))
    return im


def main():
    posts = OUT / "posts"
    posts.mkdir(parents=True, exist_ok=True)
    intro().save(posts / "01.png")
    for i in range(1, 8):
        padded(SHOTS / f"{i}.png").save(posts / f"{i + 1:02d}.png")
    icon = Image.open(SHOTS.parent / "icon.png").convert("RGB").resize((1080, 1080), Image.LANCZOS)
    icon.save(OUT / "profile.png")


if __name__ == "__main__":
    main()
