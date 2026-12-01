#!/usr/bin/env python3
"""Builds the Google Play listing images in store/en-US/ from the Robolectric renders in
app/build/store/raw (run: ./gradlew testDebugUnitTest --tests '*StoreAssetsTest').
Fonts: Inter (system, /usr/share/fonts/opentype/inter) for captions, the app's Noto Sans JP for kanji."""
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

RAW = "app/build/store/raw"
OUT = "store/en-US"
INTER = "/usr/share/fonts/opentype/inter/Inter-{}.otf"
KANJI = "app/src/main/res/font/noto_sans_jp_bold.otf"
PAPER, INK, MUTED, RED, NIGHT, CREAM = "#F7F3EA", "#1C1B19", "#5E5850", "#C8402F", "#141519", "#F4F1EA"


def font(weight, size):
    return ImageFont.truetype(INTER.format(weight), size)


def rounded(im, r):
    mask = Image.new("L", im.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, im.width, im.height), r, fill=255)
    out = Image.new("RGBA", im.size)
    out.paste(im.convert("RGBA"), (0, 0), mask)
    return out


def caption(draw, text, y, color, width=1080, size=66):
    f = font("Bold", size)
    words, lines, line = text.split(), [], ""
    for w in words:
        t = (line + " " + w).strip()
        if draw.textlength(t, font=f) > width - 160 and line:
            lines.append(line)
            line = w
        else:
            line = t
    lines.append(line)
    for i, l in enumerate(lines):
        draw.text((width / 2, y + i * (size + 14)), l, font=f, fill=color, anchor="mt")


def framed(screen, title, bg=PAPER, fg=INK):
    canvas = Image.new("RGB", (1080, 1920), bg)
    d = ImageDraw.Draw(canvas)
    caption(d, title, 110, fg)
    shot = Image.open(screen).convert("RGB").resize((840, 1493), Image.LANCZOS)
    shot = rounded(shot, 48)
    shadow = Image.new("RGBA", (840 + 80, 1493 + 80), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle((40, 40, 880, 1533), 48, fill=(0, 0, 0, 60))
    shadow = shadow.filter(ImageFilter.GaussianBlur(18))
    canvas.paste(shadow, (120 - 40, 380 - 30), shadow)
    canvas.paste(shot, (120, 380), shot)
    return canvas


def lock_shot():
    im = Image.open(f"{RAW}/lock.png").convert("RGB")
    d = ImageDraw.Draw(im)
    d.text((540, 300), "Monday 23 November", font=font("Medium", 40), fill="#A9A59D", anchor="mm")
    d.text((540, 420), "08:41", font=font("Light", 170), fill=CREAM, anchor="mm")
    path = f"{RAW}/lock-with-clock.png"
    im.save(path)
    return path


def device(screen, title, bg, fg):
    """Screenshot inside a simple phone frame (bezel + camera hole)."""
    canvas = Image.new("RGB", (1080, 1920), bg)
    d = ImageDraw.Draw(canvas)
    caption(d, title, 110, fg)
    w, h, b = 800, 1422, 22
    x, y = (1080 - w) // 2, 400
    shadow = Image.new("RGBA", (w + 2 * b + 120, h + 2 * b + 120), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle((60, 60, w + 2 * b + 60, h + 2 * b + 60), 84, fill=(0, 0, 0, 90))
    shadow = shadow.filter(ImageFilter.GaussianBlur(24))
    canvas.paste(shadow, (x - b - 60, y - b - 40), shadow)
    d.rounded_rectangle((x - b, y - b, x + w + b, y + h + b), 84, fill="#0B0C0E", outline="#3A3B40", width=4)
    shot = Image.open(screen).convert("RGB").resize((w, h), Image.LANCZOS)
    shot = rounded(shot, 64)
    canvas.paste(shot, (x, y), shot)
    d.ellipse((540 - 14, y + 26, 540 + 14, y + 54), fill="#0B0C0E")
    return canvas


def notification_shot():
    """The real notification content for 水 (see work/Outputs.kt), on the dimmed lock screen."""
    im = Image.open(f"{RAW}/lock.png").convert("RGB").filter(ImageFilter.GaussianBlur(14))
    im = Image.blend(im, Image.new("RGB", im.size, "#000000"), 0.35)
    d = ImageDraw.Draw(im)
    d.text((540, 300), "Monday 23 November", font=font("Medium", 40), fill="#C9C5BD", anchor="mm")
    d.text((540, 420), "11:41", font=font("Light", 170), fill=CREAM, anchor="mm")
    x0, y0, x1, y1 = 48, 640, 1032, 1140
    card = Image.new("RGBA", im.size, (0, 0, 0, 0))
    ImageDraw.Draw(card).rounded_rectangle((x0, y0, x1, y1), 56, fill=(250, 248, 243, 245))
    im.paste(card, (0, 0), card)
    d = ImageDraw.Draw(im)
    icon = rounded(Image.open(f"{RAW}/icon-512.png").resize((64, 64), Image.LANCZOS), 32)
    im.paste(icon, (x0 + 44, y0 + 40), icon)
    d.text((x0 + 128, y0 + 72), "Kanjilink · now", font=font("Medium", 32), fill=MUTED, anchor="lm")
    jp = lambda size: ImageFont.truetype(KANJI, size)
    tx = x0 + 44
    d.text((tx, y0 + 150), "水", font=jp(56), fill=INK, anchor="lm")
    d.text((tx + 72, y0 + 150), "  ·  water", font=font("Bold", 46), fill=INK, anchor="lm")
    d.text((tx, y0 + 228), "スイ", font=jp(38), fill=INK, anchor="lm")
    w1 = d.textlength("スイ", font=jp(38))
    d.text((tx + w1, y0 + 228), " sui · ", font=font("Regular", 38), fill=INK, anchor="lm")
    w2 = w1 + d.textlength(" sui · ", font=font("Regular", 38))
    d.text((tx + w2, y0 + 228), "みず", font=jp(38), fill=INK, anchor="lm")
    w3 = w2 + d.textlength("みず", font=jp(38))
    d.text((tx + w3, y0 + 228), " mizu", font=font("Regular", 38), fill=INK, anchor="lm")
    d.text((tx, y0 + 292), "JLPT N5 · 4 strokes", font=font("Regular", 36), fill=MUTED, anchor="lm")
    for i, label in enumerate(["Again", "I know it"]):
        bx = tx + i * 300
        d.rounded_rectangle((bx - 8, y0 + 360, bx + 260, y0 + 450), 45, fill="#F0E2DC")
        d.text((bx + 126, y0 + 405), label, font=font("Bold", 36), fill=RED, anchor="mm")
    path = f"{RAW}/notification.png"
    im.save(path)
    return path


def home_widgets_shot():
    """Both widgets on a home screen with neutral placeholder app icons."""
    im = Image.new("RGB", (1080, 1920))
    top, bottom = (58, 72, 96), (164, 132, 120)
    d = ImageDraw.Draw(im)
    for yy in range(1920):
        t = yy / 1919
        d.line([(0, yy), (1080, yy)], fill=tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)))
    d.text((60, 60), "11:41", font=font("Medium", 38), fill=CREAM, anchor="lm")
    wide = Image.open(f"{RAW}/widget-wide.png").convert("RGBA")
    small = Image.open(f"{RAW}/widget-small.png").convert("RGBA")
    im.paste(wide, ((1080 - wide.width) // 2, 200), wide)
    sy = 200 + wide.height + 70
    im.paste(small, (45, sy), small)
    icons = ["#E4E1DA", "#BFD3E6", "#F1E3B6", "#CFE3CF", "#E8C9C2", "#D6D0E8"]
    gx = 45 + small.width + 70
    for i, c in enumerate(icons[:4]):
        cx, cy = gx + (i % 2) * 210 + 70, sy + (i // 2) * 230 + 80
        d.rounded_rectangle((cx - 70, cy - 70, cx + 70, cy + 70), 40, fill=c)
    for i, c in enumerate(icons[1:5]):
        cx = 135 + i * 270
        d.rounded_rectangle((cx - 80, 1600, cx + 80, 1760), 46, fill=c)
    d.rounded_rectangle((90, 1450, 990, 1540), 45, fill=(255, 255, 255, 230))
    path = f"{RAW}/widgets-home2.png"
    im.save(path)
    return path


def feature_graphic():
    im = Image.new("RGB", (1024, 500), NIGHT)
    d = ImageDraw.Draw(im)
    icon = rounded(Image.open(f"{RAW}/icon-512.png").resize((112, 112), Image.LANCZOS), 28)
    im.paste(icon, (72, 96), icon)
    d.text((72, 240), "Kanjilink", font=font("Bold", 72), fill=CREAM)
    d.text((72, 336), "Learn kanji every time", font=font("Medium", 34), fill="#A9A59D")
    d.text((72, 380), "you look at your phone", font=font("Medium", 34), fill="#A9A59D")
    d.text((790, 92), "JLPT N5", font=font("Bold", 26), fill="#E86A56", anchor="mt")
    d.text((790, 270), "学", font=ImageFont.truetype(KANJI, 260), fill=CREAM, anchor="mm")
    d.text((790, 430), "study, learning", font=font("Bold", 30), fill=CREAM, anchor="mt")
    return im


def main():
    os.makedirs(f"{OUT}/phoneScreenshots", exist_ok=True)
    Image.open(f"{RAW}/icon-512.png").convert("RGB").save(f"{OUT}/icon.png")
    feature_graphic().save(f"{OUT}/featureGraphic.png")
    shots = [
        (device, lock_shot(), "A new kanji on your lock screen", NIGHT, CREAM),
        (framed, f"{RAW}/home.png", "Meaning and readings at a glance", PAPER, INK),
        (device, notification_shot(), "Answer right from the notification", "#E9E3D6", INK),
        (framed, f"{RAW}/self-test.png", "Test yourself, then reveal", PAPER, INK),
        (device, home_widgets_shot(), "Kanji widget for your home screen", "#E9E3D6", INK),
        (framed, f"{RAW}/paywall.png", "JLPT N5 free. All 2,211 kanji with Pro", PAPER, INK),
        (framed, f"{RAW}/settings.png", "Quiet hours, on your schedule", PAPER, INK),
    ]
    for old in os.listdir(f"{OUT}/phoneScreenshots"):
        os.remove(f"{OUT}/phoneScreenshots/{old}")
    for i, (make, src, title, bg, fg) in enumerate(shots, 1):
        make(src, title, bg, fg).save(f"{OUT}/phoneScreenshots/{i}.png")
    print("wrote", OUT)


if __name__ == "__main__":
    main()
