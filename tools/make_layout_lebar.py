#!/usr/bin/env python3
"""Phantom v0.4.0 layout layar lebar: master 720x1600 + aset bersih.

Master disusun prosedural (bukan edit gambar) supaya rect terkunci
layout-lebar/manifest-layout-rapi.json persis: layar 40,170 640x640,
LCD 640x56, D-pad 4 pisah titik tengah y=1105 sejajar LOMPAT, OK di
atas LOMPAT, CONTINUE/BACK/MENU/123 baris bawah. Bahasa visual hitam
ungu redup berjenjang: LOMPAT paling menonjol, OK menengah, D-pad dan
baris bawah tenang, LCD strip gelap tenang.

Semua digambar supersample 3x lalu diturunkan, aset tombol di latar
transparan (tepi alpha bersih, warna tepi = warna tombol, tanpa halo),
body panel membawa soket + bingkai + lubang layar/LCD. Recomposed
disusun ulang dari berkas aset di disk + label dinamis, harus sama
dengan master (selisih piksel dilaporkan).
"""
import json
import math
import os
import random

from PIL import Image, ImageDraw, ImageFilter, ImageFont

SS = 3
W, H = 720, 1600
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "layout-lebar")
ASSETS = os.path.join(OUT, "assets-lebar")

# Rect terkunci (x, y, w, h) dari manifest-layout-rapi.json.
RECT = {
    "screen": (40, 170, 640, 640),
    "lcd": (40, 830, 640, 56),
    "dpad_up": (140, 960, 110, 110),
    "dpad_left": (50, 1050, 110, 110),
    "dpad_right": (230, 1050, 110, 110),
    "dpad_down": (140, 1140, 110, 110),
    "ok": (500, 880, 120, 120),
    "lompat": (470, 1015, 180, 180),
    "softkey_left": (36, 1400, 196, 76),
    "softkey_right": (252, 1400, 166, 76),
    "menu": (438, 1400, 150, 76),
    "numpad_123": (608, 1400, 76, 76),
}
KEY = {
    "screen": "game_surface", "lcd": "info_lcd",
    "dpad_up": -1, "dpad_down": -2, "dpad_left": -3, "dpad_right": -4,
    "ok": -5, "lompat": -1, "softkey_left": -6, "softkey_right": -7,
    "menu": "emulator_menu", "numpad_123": "numpad_toggle",
}

FONT_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
FONT_MONO = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf"


def font(path, size):
    return ImageFont.truetype(path, int(size * SS))


def S(v):
    return v * SS


def box(x, y, w, h):
    return [S(x), S(y), S(x + w), S(y + h)]


def vgrad(w, h, top, bottom):
    img = Image.new("RGB", (1, max(1, h)))
    for j in range(max(1, h)):
        t = j / max(1, h - 1)
        img.putpixel((0, j), tuple(
            int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)))
    return img.resize((max(1, w), max(1, h)))


def rgrad(w, h, center, edge, cx=0.5, cy=0.38):
    small = 160
    img = Image.new("RGB", (small, small))
    px = img.load()
    for j in range(small):
        for i in range(small):
            d = min(1.0, math.hypot(i / small - cx, j / small - cy) * 1.9)
            px[i, j] = tuple(int(center[k] + (edge[k] - center[k]) * d)
                             for k in range(3))
    return img.resize((w, h), Image.BILINEAR)


def paste_masked(base, fill_rgb, mask, xy=(0, 0)):
    base.paste(fill_rgb, xy, mask)


def rounded_mask(w, h, r):
    m = Image.new("L", (S(w), S(h)), 0)
    ImageDraw.Draw(m).rounded_rectangle(
        [0, 0, S(w) - 1, S(h) - 1], S(r), fill=255)
    return m


def ellipse_mask(w, h):
    m = Image.new("L", (S(w), S(h)), 0)
    ImageDraw.Draw(m).ellipse([0, 0, S(w) - 1, S(h) - 1], fill=255)
    return m


def text_center(d, cx, cy, s, fnt, fill, spacing=0):
    if spacing:
        widths = [d.textlength(ch, font=fnt) for ch in s]
        total = sum(widths) + S(spacing) * (len(s) - 1)
        x = S(cx) - total / 2
        asc, desc = fnt.getmetrics()
        y = S(cy) - (asc + desc) / 2
        for ch, wd in zip(s, widths):
            d.text((x, y), ch, font=fnt, fill=fill)
            x += wd + S(spacing)
    else:
        d.text((S(cx), S(cy)), s, font=fnt, fill=fill, anchor="mm")


def gloss(img, x, y, w, h, mask, alpha=36):
    """Sorot lembut atas tombol, terpotong mask wajah (tanpa halo)."""
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.ellipse(box(x + w * 0.10, y + h * 0.02, w * 0.80, h * 0.52),
              fill=(255, 255, 255, alpha))
    layer = layer.filter(ImageFilter.GaussianBlur(S(7)))
    clip = Image.new("L", img.size, 0)
    clip.paste(mask, (S(x), S(y)))
    layer.putalpha(Image.composite(layer.getchannel("A"),
                                   Image.new("L", img.size, 0), clip))
    img.alpha_composite(layer)


def button_face(w, h, shape, top, bottom, rim, rim_w=2.2, inset=7):
    """Wajah tombol dalam rect aset: bayangan jatuh + badan gradien +
    rim + sorot atas. Latar transparan bersih."""
    img = Image.new("RGBA", (S(w), S(h)), (0, 0, 0, 0))
    bx, by, bw, bh = inset, inset, w - 2 * inset, h - 2 * inset
    # Bayangan jatuh ke soket.
    sh = Image.new("RGBA", img.size, (0, 0, 0, 0))
    sd = ImageDraw.Draw(sh)
    if shape == "circle":
        sd.ellipse(box(bx, by + 5, bw, bh), fill=(0, 0, 0, 165))
    else:
        sd.rounded_rectangle(box(bx, by + 5, bw, bh), S(min(bw, bh) * 0.30),
                             fill=(0, 0, 0, 165))
    img.alpha_composite(sh.filter(ImageFilter.GaussianBlur(S(3))))
    # Badan.
    if shape == "circle":
        mask = ellipse_mask(bw, bh)
        fill = rgrad(S(bw), S(bh), top, bottom)
    else:
        mask = rounded_mask(bw, bh, min(bw, bh) * 0.30)
        fill = vgrad(S(bw), S(bh), top, bottom)
    face = Image.new("RGBA", (S(bw), S(bh)), (0, 0, 0, 0))
    face.paste(fill.convert("RGBA"), (0, 0), mask)
    img.paste(face, (S(bx), S(by)), face)
    d = ImageDraw.Draw(img)
    # Rim luar + garis terang atas (bevel).
    if shape == "circle":
        d.ellipse(box(bx, by, bw, bh), outline=rim + (255,), width=int(S(rim_w)))
        d.arc(box(bx + 2, by + 2, bw - 4, bh - 4), 195, 345,
              fill=(150, 146, 176, 255), width=int(S(1.6)))
        d.arc(box(bx + 2, by + 2, bw - 4, bh - 4), 25, 155,
              fill=(6, 6, 10, 255), width=int(S(2.2)))
    else:
        r = min(bw, bh) * 0.30
        d.rounded_rectangle(box(bx, by, bw, bh), S(r),
                            outline=rim + (255,), width=int(S(rim_w)))
        d.rounded_rectangle(box(bx + 2, by + 2, bw - 4, bh - 4), S(r - 2),
                            outline=(74, 70, 94, 255), width=int(S(1.2)))
    gloss(img, bx, by, bw, bh, mask)
    return img


def chevron(img, cx, cy, direction, size=17, color=(216, 205, 255, 255)):
    d = ImageDraw.Draw(img)
    pts = {
        "up": [(cx - size, cy + size * 0.55), (cx, cy - size * 0.65),
               (cx + size, cy + size * 0.55)],
        "down": [(cx - size, cy - size * 0.55), (cx, cy + size * 0.65),
                 (cx + size, cy - size * 0.55)],
        "left": [(cx + size * 0.55, cy - size), (cx - size * 0.65, cy),
                 (cx + size * 0.55, cy + size)],
        "right": [(cx - size * 0.55, cy - size), (cx + size * 0.65, cy),
                  (cx - size * 0.55, cy + size)],
    }[direction]
    d.line([(S(x), S(y)) for x, y in pts], fill=color,
           width=int(S(6.5)), joint="curve")


def make_assets():
    assets = {}
    # D-pad: kotak membulat gelap tenang, chevron lavender.
    for name, direction in [("dpad_up", "up"), ("dpad_down", "down"),
                            ("dpad_left", "left"), ("dpad_right", "right")]:
        _, _, w, h = RECT[name]
        img = button_face(w, h, "round", (44, 42, 58), (16, 15, 24),
                          (96, 84, 150), rim_w=2.0, inset=8)
        chevron(img, w / 2, h / 2, direction)
        assets[name] = img
    # OK: lingkaran gelap, ring ungu redup, label OK.
    _, _, w, h = RECT["ok"]
    img = button_face(w, h, "circle", (52, 46, 78), (18, 16, 30),
                      (124, 102, 205), rim_w=3.0, inset=7)
    d = ImageDraw.Draw(img)
    d.ellipse(box(17, 17, w - 34, h - 34), outline=(150, 128, 225, 255),
              width=int(S(2.0)))
    text_center(d, w / 2, h / 2 + 1, "OK", font(FONT_BOLD, 30),
                (238, 233, 255, 255))
    assets["ok"] = img
    # LOMPAT: paling menonjol, ungu penuh, panah + label.
    _, _, w, h = RECT["lompat"]
    img = button_face(w, h, "circle", (139, 108, 255), (74, 44, 168),
                      (176, 152, 255), rim_w=3.4, inset=7)
    d = ImageDraw.Draw(img)
    d.ellipse(box(16, 16, w - 32, h - 32), outline=(205, 190, 255, 255),
              width=int(S(2.0)))
    chevron(img, w / 2, 58, "up", size=20, color=(255, 255, 255, 255))
    text_center(d, w / 2, 112, "LOMPAT", font(FONT_BOLD, 27),
                (255, 255, 255, 255), spacing=1.5)
    assets["lompat"] = img
    # Softkey kosong (label dinamis dari game dilukis shell).
    for name in ("softkey_left", "softkey_right"):
        _, _, w, h = RECT[name]
        assets[name] = button_face(w, h, "round", (40, 38, 54), (15, 14, 22),
                                   (88, 78, 138), rim_w=1.8, inset=5)
    # MENU + 123: label tetap terbakar di aset.
    _, _, w, h = RECT["menu"]
    img = button_face(w, h, "round", (40, 38, 54), (15, 14, 22),
                      (88, 78, 138), rim_w=1.8, inset=5)
    d = ImageDraw.Draw(img)
    for i in range(3):
        yy = h / 2 - 11 + i * 11
        d.line([S(24), S(yy), S(42), S(yy)], fill=(216, 205, 255, 255),
               width=int(S(4.2)))
    text_center(d, w / 2 + 20, h / 2 + 1, "MENU", font(FONT_BOLD, 25),
                (238, 233, 255, 255), spacing=1)
    assets["menu"] = img
    _, _, w, h = RECT["numpad_123"]
    img = button_face(w, h, "round", (40, 38, 54), (15, 14, 22),
                      (88, 78, 138), rim_w=1.8, inset=5)
    d = ImageDraw.Draw(img)
    text_center(d, w / 2, h / 2 + 1, "123", font(FONT_BOLD, 26),
                (238, 233, 255, 255))
    assets["numpad_123"] = img
    # LCD strip tenang: wajah gelap plum, teks dinamis shell.
    _, _, w, h = RECT["lcd"]
    img = Image.new("RGBA", (S(w), S(h)), (0, 0, 0, 0))
    mask = rounded_mask(w, h, 16)
    face = Image.new("RGBA", (S(w), S(h)), (0, 0, 0, 0))
    face.paste(vgrad(S(w), S(h), (30, 24, 48), (17, 13, 30)).convert("RGBA"),
               (0, 0), mask)
    img.paste(face, (0, 0), face)
    d = ImageDraw.Draw(img)
    d.rounded_rectangle(box(1, 1, w - 2, h - 2), S(15),
                        outline=(104, 88, 168, 255), width=int(S(1.8)))
    d.rounded_rectangle(box(4, 4, w - 8, h - 8), S(13),
                        outline=(8, 6, 16, 255), width=int(S(2.4)))
    assets["lcd"] = img
    # Layar standby (placeholder perpustakaan/master): nyaris hitam.
    _, _, w, h = RECT["screen"]
    img = Image.new("RGBA", (S(w), S(h)), (0, 0, 0, 0))
    mask = rounded_mask(w, h, 18)
    face = Image.new("RGBA", (S(w), S(h)), (0, 0, 0, 0))
    face.paste(rgrad(S(w), S(h), (16, 17, 30), (5, 5, 10), cy=0.32)
               .convert("RGBA"), (0, 0), mask)
    img.paste(face, (0, 0), face)
    d = ImageDraw.Draw(img)
    text_center(d, w / 2, h / 2 - 14, "PHANTOM", font(FONT_BOLD, 34),
                (128, 112, 196, 255), spacing=7)
    text_center(d, w / 2, h / 2 + 30, "JAVA CONSOLE", font(FONT, 15),
                (92, 86, 128, 255), spacing=5)
    assets["screen"] = img
    # Bingkai layar overlay: bayangan dalam tepi, tengah transparan.
    img = Image.new("RGBA", (S(w), S(h)), (0, 0, 0, 0))
    for i in range(14):
        alpha = int(120 * (1 - i / 14) ** 1.6)
        ImageDraw.Draw(img).rounded_rectangle(
            box(i, i, w - 2 * i, h - 2 * i), S(18 - min(i, 10)),
            outline=(0, 0, 0, alpha), width=int(S(1.4)))
    ImageDraw.Draw(img).rounded_rectangle(
        box(1, 1, w - 2, h - 2), S(17),
        outline=(150, 132, 225, 120), width=int(S(1.2)))
    assets["screen_frame"] = img
    return assets


def socket(d, x, y, w, h, shape="round", r=None):
    """Soket cekung di body: gelap, rim bawah terang tipis."""
    if shape == "circle":
        d.ellipse(box(x, y, w, h), fill=(13, 12, 20, 255))
        d.arc(box(x, y, w, h), 15, 165, fill=(120, 108, 170, 90),
              width=int(S(1.8)))
        d.arc(box(x, y, w, h), 195, 345, fill=(0, 0, 0, 200),
              width=int(S(2.6)))
    else:
        rr = r if r is not None else min(w, h) * 0.32
        d.rounded_rectangle(box(x, y, w, h), S(rr), fill=(8, 8, 13, 255),
                            outline=(0, 0, 0, 220), width=int(S(2.2)))
        d.rounded_rectangle(box(x + 2, y + 3, w - 4, h - 4), S(rr - 2),
                            outline=(120, 108, 170, 64), width=int(S(1.4)))


def make_body():
    img = Image.new("RGBA", (S(W), S(H)), (0, 0, 0, 255))
    img.paste(vgrad(S(W), S(H), (22, 21, 32), (8, 8, 13)).convert("RGBA"),
              (0, 0))
    # Tekstur halus: noise redup + vignette tepi.
    rnd = random.Random(7201600)
    noise = Image.new("L", (W // 2, H // 2), 0)
    noise.putdata([rnd.randint(0, 255) for _ in range((W // 2) * (H // 2))])
    noise = noise.resize((S(W), S(H)), Image.BILINEAR)
    faint = noise.point(lambda v: int(abs(v - 128) / 128 * 9))
    img.paste(Image.merge("RGBA", (noise, noise, noise, faint)), (0, 0),
              faint)
    d = ImageDraw.Draw(img)
    # Panel seams + sekrup sudut.
    d.rounded_rectangle(box(14, 14, W - 28, H - 28), S(34),
                        outline=(58, 54, 84, 255), width=int(S(1.6)))
    d.rounded_rectangle(box(18, 18, W - 36, H - 36), S(30),
                        outline=(0, 0, 0, 170), width=int(S(1.4)))
    for cx, cy in [(44, 44), (W - 44, 44), (44, H - 44), (W - 44, H - 44)]:
        d.ellipse(box(cx - 9, cy - 9, 18, 18), fill=(30, 29, 42, 255),
                  outline=(96, 90, 132, 255), width=int(S(1.4)))
        d.line([S(cx - 5), S(cy), S(cx + 5), S(cy)],
               fill=(140, 132, 180, 255), width=int(S(2.0)))
    # Header: wordmark + chip JAVA, tenang.
    d.ellipse(box(42, 78, 34, 34), fill=(96, 74, 190, 255))
    d.ellipse(box(53, 90, 5, 7), fill=(10, 8, 20, 255))
    d.ellipse(box(64, 90, 5, 7), fill=(10, 8, 20, 255))
    text_center(d, 222, 88, "PHANTOM", font(FONT_BOLD, 37),
                (242, 240, 252, 255), spacing=4)
    text_center(d, 176, 122, "JAVA CONSOLE", font(FONT, 14),
                (138, 130, 176, 255), spacing=5)
    d.rounded_rectangle(box(566, 76, 112, 40), S(20), fill=(24, 20, 40, 255),
                        outline=(104, 88, 168, 255), width=int(S(1.6)))
    text_center(d, 622, 97, "JAVA", font(FONT_BOLD, 19),
                (196, 182, 255, 255), spacing=2)
    # Bingkai layar: bezel luar + lubang 40,170 640x640.
    sx, sy, sw, sh = RECT["screen"]
    d.rounded_rectangle(box(sx - 13, sy - 13, sw + 26, sh + 26), S(30),
                        fill=(13, 13, 20, 255),
                        outline=(86, 74, 140, 255), width=int(S(2.0)))
    d.rounded_rectangle(box(sx - 6, sy - 6, sw + 12, sh + 12), S(24),
                        outline=(0, 0, 0, 230), width=int(S(3.0)))
    d.rounded_rectangle(box(sx, sy, sw, sh), S(18), fill=(0, 0, 0, 255))
    # Soket LCD.
    lx, ly, lw, lh = RECT["lcd"]
    socket(d, lx - 5, ly - 5, lw + 10, lh + 10, r=20)
    # Soket klaster D-pad: lingkaran cekung titik tengah 195,1105.
    socket(d, 195 - 174, 1105 - 174, 348, 348, shape="circle")
    d.ellipse(box(195 - 174, 1105 - 174, 348, 348),
              outline=(72, 64, 112, 160), width=int(S(1.6)))
    d.ellipse(box(195 - 158, 1105 - 158, 316, 316),
              outline=(44, 40, 66, 200), width=int(S(1.4)))
    # Soket OK + LOMPAT (glow ungu redup hanya LOMPAT).
    glow = Image.new("RGBA", img.size, (0, 0, 0, 0))
    ImageDraw.Draw(glow).ellipse(box(560 - 108, 1105 - 108, 216, 216),
                                 fill=(110, 80, 230, 74))
    img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(S(18))))
    d = ImageDraw.Draw(img)
    socket(d, 560 - 68, 940 - 68, 136, 136, shape="circle")
    socket(d, 560 - 98, 1105 - 98, 196, 196, shape="circle")
    # Soket baris bawah.
    for name in ("softkey_left", "softkey_right", "menu", "numpad_123"):
        x, y, w, h = RECT[name]
        socket(d, x - 4, y - 4, w + 8, h + 8)
    # Garis pemisah halus + label kecil bawah klaster.
    d.line([S(48), S(1324), S(W - 48), S(1324)],
           fill=(52, 48, 76, 255), width=int(S(1.4)))
    for gx in (300, 420):
        for row in range(2):
            for col in range(6):
                cx = gx + col * 13
                cy = 1348 + row * 13
                d.ellipse(box(cx - 3, cy - 3, 6, 6), fill=(5, 5, 9, 255),
                          outline=(64, 58, 94, 200), width=int(S(0.8)))
    text_center(d, W / 2, 1536, "PHANTOM JAVA CONSOLE", font(FONT, 13),
                (96, 90, 128, 255), spacing=4)
    img.putalpha(255)
    return img


def down(img):
    return img.resize((img.width // SS, img.height // SS), Image.LANCZOS)


def compose(body, assets):
    """Susun master/recomposed: body + layar + LCD + tombol + label
    dinamis contoh (CONTINUE/BACK + teks LCD) seperti shell melukis."""
    img = body.copy()
    for name in ("screen", "lcd", "dpad_up", "dpad_left", "dpad_right",
                 "dpad_down", "ok", "lompat", "softkey_left",
                 "softkey_right", "menu", "numpad_123"):
        x, y, _, _ = RECT[name]
        img.paste(assets[name], (S(x), S(y)), assets[name])
    x, y, _, _ = RECT["screen"]
    img.paste(assets["screen_frame"], (S(x), S(y)), assets["screen_frame"])
    d = ImageDraw.Draw(img)
    # Label dinamis softkey (contoh perintah game).
    for name, label in [("softkey_left", "CONTINUE"),
                        ("softkey_right", "BACK")]:
        x, y, w, h = RECT[name]
        text_center(d, x + w / 2, y + h / 2 + 1, label,
                    font(FONT_BOLD, 24), (238, 233, 255, 255), spacing=1)
    # Teks LCD dinamis satu baris tenang.
    lx, ly, lw, lh = RECT["lcd"]
    d.ellipse(box(lx + 26, ly + lh / 2 - 5, 10, 10),
              fill=(150, 128, 255, 255))
    d.text((S(lx + 48), S(ly + lh / 2)), "Bounce.jar",
           font=font(FONT_MONO, 21), fill=(226, 220, 255, 255), anchor="lm")
    d.text((S(lx + lw - 24), S(ly + lh / 2)), "128x128  BERMAIN",
           font=font(FONT_MONO, 19), fill=(164, 154, 214, 255), anchor="rm")
    return img


def overlay_proof(master):
    img = master.convert("RGBA")
    d = ImageDraw.Draw(img)
    colors = {"screen": (64, 200, 255), "lcd": (190, 140, 255),
              "lompat": (255, 205, 64), "ok": (110, 255, 170)}
    for name, (x, y, w, h) in RECT.items():
        c = colors.get(name, (255, 120, 180))
        d.rectangle(box(x, y, w, h), outline=c + (255,), width=int(S(2.4)))
        d.text((S(x + 4), S(y + 2)), name, font=font(FONT_BOLD, 15),
               fill=c + (255,))
    d.line([0, S(1105), S(W), S(1105)], fill=(255, 205, 64, 255),
           width=int(S(2.2)))
    for cx, cy in [(195, 1105), (560, 1105)]:
        d.ellipse(box(cx - 7, cy - 7, 14, 14), fill=(255, 205, 64, 255))
    return img


def contact_sheet(names):
    cols, cw, ch = 3, 400, 430
    rows = math.ceil(len(names) / cols)
    sheet = Image.new("RGB", (cols * cw, rows * ch), (24, 24, 32))
    d = ImageDraw.Draw(sheet)
    for i, name in enumerate(names):
        im = Image.open(os.path.join(ASSETS, name + ".png")).convert("RGBA")
        # Papan catur transparansi.
        cell = Image.new("RGBA", (cw - 16, ch - 56), (0, 0, 0, 0))
        cd = ImageDraw.Draw(cell)
        for yy in range(0, cell.height, 20):
            for xx in range(0, cell.width, 20):
                if (xx // 20 + yy // 20) % 2 == 0:
                    cd.rectangle([xx, yy, xx + 20, yy + 20],
                                 fill=(70, 70, 84, 255))
                else:
                    cd.rectangle([xx, yy, xx + 20, yy + 20],
                                 fill=(44, 44, 56, 255))
        thumb = im.copy()
        thumb.thumbnail((cw - 32, ch - 72), Image.LANCZOS)
        cell.paste(thumb, ((cell.width - thumb.width) // 2,
                           (cell.height - thumb.height) // 2), thumb)
        ox, oy = (i % cols) * cw, (i // cols) * ch
        sheet.paste(cell.convert("RGB"), (ox + 8, oy + 44))
        d.text((ox + 10, oy + 8), f"{name}.png {im.width}x{im.height}",
               font=ImageFont.truetype(FONT_BOLD, 19), fill=(255, 255, 255))
    return sheet


def main():
    os.makedirs(ASSETS, exist_ok=True)
    assets = make_assets()
    body = make_body()
    master = compose(body, assets)
    # Simpan aset ukuran master (turun dari supersample).
    down(body).save(os.path.join(ASSETS, "body_panel.png"))
    for name, im in assets.items():
        down(im).save(os.path.join(ASSETS, name + ".png"))
    down(master).save(os.path.join(OUT, "master-final.png"))
    down(overlay_proof(master)).save(
        os.path.join(OUT, "overlay-master-final.png"))
    # Recomposed dari berkas di disk (naik lagi ke supersample).
    def load(name):
        im = Image.open(os.path.join(ASSETS, name + ".png")).convert("RGBA")
        return im.resize((im.width * SS, im.height * SS), Image.NEAREST)
    re_assets = {n: load(n) for n in assets}
    recomposed = compose(load("body_panel"), re_assets)
    down(recomposed).save(os.path.join(OUT, "recomposed-lebar.png"))
    # Selisih master vs recomposed pada ukuran master.
    a = down(master).convert("RGB")
    b = down(recomposed).convert("RGB")
    diff = [abs(p - q) for pa, pb in zip(a.getdata(), b.getdata())
            for p, q in zip(pa, pb)]
    print("master vs recomposed: mean abs diff %.3f, max %d, "
          "pixels>8: %.4f%%" % (sum(diff) / len(diff), max(diff),
                                100.0 * sum(1 for v in diff if v > 8)
                                / len(diff)))
    names = ["body_panel", "screen", "screen_frame", "lcd",
             "softkey_left", "softkey_right", "dpad_up", "dpad_left",
             "dpad_right", "dpad_down", "ok", "lompat", "menu",
             "numpad_123"]
    contact_sheet(names).save(os.path.join(OUT, "contact-sheet-lebar.png"))
    manifest = {
        "master": {"width": W, "height": H,
                   "file": "layout-lebar/master-final.png",
                   "note": "layout layar lebar v0.4.0, rect terkunci "
                           "manifest-layout-rapi.json"},
        "assets": [{
            "name": n, "file": n + ".png",
            "x": 0 if n == "body_panel" else RECT.get(
                n, RECT["screen"])[0],
            "y": 0 if n == "body_panel" else RECT.get(
                n, RECT["screen"])[1],
            "width": W if n == "body_panel" else RECT.get(
                n, RECT["screen"])[2],
            "height": H if n == "body_panel" else RECT.get(
                n, RECT["screen"])[3],
            "key": KEY.get(n),
            "note": {"body_panel": "soket+bingkai+lubang layar/LCD, "
                                   "tekstur hitam ungu redup",
                     "screen_frame": "bayangan dalam frame layar, "
                                     "tengah transparan, tanpa sentuh",
                     "softkey_left": "kosong, label dinamis",
                     "softkey_right": "kosong, label dinamis",
                     "lcd": "strip tenang kosong, teks dinamis shell",
                     "lompat": "KEY_UP -1 lompat Bounce",
                     "ok": "FIRE -5"}.get(n, ""),
        } for n in names],
    }
    with open(os.path.join(ASSETS, "manifest.json"), "w") as f:
        json.dump(manifest, f, indent=2)
        f.write("\n")
    # Statistik tepi alpha (defringe): piksel semi-transparan.
    for n in names[1:]:
        im = Image.open(os.path.join(ASSETS, n + ".png")).convert("RGBA")
        alpha = im.getchannel("A")
        semi = sum(1 for v in alpha.getdata() if 8 < v < 247)
        print(f"{n}: {im.width}x{im.height} semi-alpha {semi} "
              f"({100.0 * semi / (im.width * im.height):.2f}%)")
    print("selesai:", OUT)


if __name__ == "__main__":
    main()
