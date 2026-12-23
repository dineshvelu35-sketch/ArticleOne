"""Builds every app icon from docs/logo/articleone-logo-source.png.

Run from the repo root:  python3 docs/logo/make_icons.py
- Launcher foreground (full logo, exactly as supplied) per density.
- Themed (monochrome) launcher icon and notification icon: the book and
  wheel from the logo, white on transparent.
- 512 px Play Store icon.
"""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "app/src/main/res"
SRC = Image.open(ROOT / "docs/logo/articleone-logo-source.png").convert("RGBA")

PAPER = (76, 92, 1181, 1155)        # the torn navy paper in the source
CONTENT_RADIUS = 600                 # px from the paper centre to the farthest text/emblem
EMBLEM = (300, 150, 940, 693)        # open book + wheel
DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}


def place(img, canvas_dp, width_dp, density):
    px = round(canvas_dp * density)
    w = round(width_dp * density)
    h = round(img.height * w / img.width)
    canvas = Image.new("RGBA", (px, px), (0, 0, 0, 0))
    canvas.alpha_composite(img.resize((w, h), Image.LANCZOS), ((px - w) // 2, (px - h) // 2))
    return canvas


def emblem_silhouette():
    crop = SRC.crop(EMBLEM)
    out = Image.new("RGBA", crop.size, (255, 255, 255, 0))
    src, dst = crop.load(), out.load()
    for y in range(crop.height):
        for x in range(crop.width):
            r, g, b, _ = src[x, y]
            lum = 0.299 * r + 0.587 * g + 0.114 * b
            # Navy paper -> transparent, cream and orange ink -> white, soft edge between.
            a = max(0, min(255, int((lum - 60) * 255 / 70)))
            dst[x, y] = (255, 255, 255, a)
    return out.crop(out.getbbox())


paper = SRC.crop(PAPER)
# Keep every word inside Android's 66dp safe circle (108dp canvas).
paper_width_dp = paper.width * 33 / CONTENT_RADIUS
emblem = emblem_silhouette()

for name, d in DENSITIES.items():
    folder = RES / f"mipmap-{name}"
    folder.mkdir(exist_ok=True)
    place(paper, 108, paper_width_dp, d).save(folder / "ic_launcher_foreground.png")
    place(emblem, 108, 50, d).save(folder / "ic_launcher_monochrome.png")
    nfolder = RES / f"drawable-{name}"
    nfolder.mkdir(exist_ok=True)
    place(emblem, 24, 22, d).save(nfolder / "ic_notification.png")

SRC.convert("RGB").resize((512, 512), Image.LANCZOS).save(ROOT / "docs/logo/play-store-icon-512.png")
print("icons written; paper width", round(paper_width_dp, 1), "dp")
