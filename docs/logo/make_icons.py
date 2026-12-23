"""Builds every app icon from docs/logo/articleone-logo-source.png.

Run from the repo root:  python3 docs/logo/make_icons.py

The source is the open book with a "1" and a saffron bookmark on a navy
rounded square. The book and bookmark are lifted off the navy so Android
can shape the icon itself (circle, squircle, rounded square):
- launcher foreground: book + bookmark in colour, per density
- launcher background: the same navy (drawable/ic_launcher_background.xml)
- themed (monochrome) icon and notification icon: book + bookmark in white
- 512 px Play Store icon: full square, navy with the book
"""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "app/src/main/res"
SRC = Image.open(ROOT / "docs/logo/articleone-logo-source.png").convert("RGB")

NAVY = (1, 18, 81)
EMBLEM = (180, 296, 1074, 1038)      # book + bookmark, with a little margin
DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}


def lift_emblem(white=False):
    """Book and bookmark on transparent: alpha from the distance to navy,
    colour un-mixed from the navy so edges stay clean."""
    crop = SRC.crop(EMBLEM)
    out = Image.new("RGBA", crop.size)
    src, dst = crop.load(), out.load()
    for y in range(crop.height):
        for x in range(crop.width):
            r, g, b = src[x, y]
            d = max(abs(r - NAVY[0]), abs(g - NAVY[1]), abs(b - NAVY[2]))
            a = max(0.0, min(1.0, (d - 25) / 140))
            if a == 0:
                dst[x, y] = (0, 0, 0, 0)
            elif white:
                dst[x, y] = (255, 255, 255, int(a * 255))
            else:
                c = [max(0, min(255, int((v - (1 - a) * n) / a))) for v, n in zip((r, g, b), NAVY)]
                dst[x, y] = (*c, int(a * 255))
    return out


def place(img, canvas_dp, width_dp, density):
    px = round(canvas_dp * density)
    w = round(width_dp * density)
    h = round(img.height * w / img.width)
    canvas = Image.new("RGBA", (px, px), (0, 0, 0, 0))
    canvas.alpha_composite(img.resize((w, h), Image.LANCZOS), ((px - w) // 2, (px - h) // 2))
    return canvas


color = lift_emblem()
white = lift_emblem(white=True)

# Keep the whole book inside Android's 66dp safe circle on the 108dp canvas.
half_diag = ((color.width / 2) ** 2 + (color.height / 2) ** 2) ** 0.5
fg_width_dp = color.width * 33 / half_diag

for name, d in DENSITIES.items():
    (RES / f"mipmap-{name}").mkdir(exist_ok=True)
    place(color, 108, fg_width_dp, d).save(RES / f"mipmap-{name}/ic_launcher_foreground.png")
    place(white, 108, fg_width_dp * 0.9, d).save(RES / f"mipmap-{name}/ic_launcher_monochrome.png")
    (RES / f"drawable-{name}").mkdir(exist_ok=True)
    place(white, 24, 22, d).save(RES / f"drawable-{name}/ic_notification.png")

store = Image.new("RGBA", (512, 512), (*NAVY, 255))
store.alpha_composite(place(color, 512, 512 * 0.68, 1))
store.convert("RGB").save(ROOT / "docs/logo/play-store-icon-512.png")
print("icons written; book width", round(fg_width_dp, 1), "dp of 108")
