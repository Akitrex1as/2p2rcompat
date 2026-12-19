"""The picture Galacticraft's display screen shows in map mode without a satellite (ScreenNoSignalMixin): animated
static with «НЕМАЄ СИГНАЛУ» in the game's own font. The letters come from the pack's font resource pack
(MinecraftFont_1.zip, unicode_page_04 = Cyrillic, as the game draws Ukrainian text), else vanilla; each glyph is cut
to its inked columns, spaced one pixel apart, scaled with nearest neighbour and given Minecraft's text shadow.
Square, the message in the middle third so it survives the crop for wide or tall screens; 6 frames of noise.
Output: resources/assets/p2rcompat/textures/screen/no_signal_<n>.png"""
import io, os, random, sys, zipfile
from PIL import Image

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, HERE)
from settings import LIB, need_minecraft
MC = need_minecraft()
VANILLA = os.path.join(LIB, "minecraft-1.12.2-client.jar")  # downloaded by fetch_libs.py
OUTDIR = os.path.join(HERE, "resources", "assets", "p2rcompat", "textures", "screen")
N, FRAMES, TEXT = 256, 6, "НЕМАЄ СИГНАЛУ"
RED, SHADOW = (232, 92, 64), (58, 23, 16)

def page(n):
    rel = "assets/minecraft/textures/font/unicode_page_%02x.png" % n
    for src in (os.path.join(MC, "resourcepacks", "MinecraftFont_1.zip"), VANILLA):
        try:
            return Image.open(io.BytesIO(zipfile.ZipFile(src).read(rel))).convert("RGBA")
        except KeyError:
            continue
    raise KeyError(rel)

def glyph(ch):
    if ch == " ": return Image.new("RGBA", (6, 16), (0, 0, 0, 0))   # the font page draws a visible "SP" box for space
    code = ord(ch)
    img = page(code >> 8); cell = img.width // 16; i = code & 0xFF
    g = img.crop(((i % 16) * cell, (i // 16) * cell, (i % 16 + 1) * cell, (i // 16 + 1) * cell))
    cols = [x for x in range(cell) if any(g.getpixel((x, y))[3] > 0 for y in range(cell))]
    if not cols: return Image.new("RGBA", (cell // 3, cell), (0, 0, 0, 0))   # space
    return g.crop((cols[0], 0, cols[-1] + 1, cell))

def text_image(text, color):
    gs = [glyph(c) for c in text]
    h = max(g.height for g in gs); w = sum(g.width for g in gs) + len(gs) - 1
    out = Image.new("RGBA", (w, h), (0, 0, 0, 0)); x = 0
    for g in gs:
        tinted = Image.new("RGBA", g.size, color + (255,)); tinted.putalpha(g.split()[3])
        out.alpha_composite(tinted, (x, 0)); x += g.width + 1
    return out

def main():
    os.makedirs(OUTDIR, exist_ok=True)
    fg, sh = text_image(TEXT, RED), text_image(TEXT, SHADOW)
    scale = max(1, int(N * 0.62) // fg.width)
    fg = fg.resize((fg.width * scale, fg.height * scale), Image.NEAREST)
    sh = sh.resize(fg.size, Image.NEAREST)
    for f in range(FRAMES):
        random.seed(100 + f)
        img = Image.new("RGB", (N, N))
        px = img.load()
        band = random.randint(0, N - 1)                      # a brighter rolling band, as on a lost signal
        for y in range(N):
            lift = 10 if abs(y - band) < 6 else 0
            for x in range(N):
                v = random.randint(0, 34) + lift + (5 if y % 3 == 0 else 0)
                px[x, y] = (14 + v, 18 + v, 27 + v)
        img = img.convert("RGBA")
        x0, y0 = (N - fg.width) // 2, (N - fg.height) // 2
        pad = scale * 2
        Image.Image.paste(img, (10, 12, 16, 255), (x0 - pad, y0 - pad, x0 + fg.width + pad + scale, y0 + fg.height + pad))
        img.alpha_composite(sh, (x0 + scale, y0 + scale))     # Minecraft's shadow: one font pixel down-right
        img.alpha_composite(fg, (x0, y0))
        img.convert("RGB").save(os.path.join(OUTDIR, "no_signal_%d.png" % f), optimize=True)
    print(FRAMES, "кадрів, масштаб шрифту", scale, "->", OUTDIR)

if __name__ == "__main__":
    main()
