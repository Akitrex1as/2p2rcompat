"""Textures for the 'Планшет-карта' look of Antique Atlas (2P2Rcompat AtlasTabletMixin swaps them in after the Moon).
Every biome tile (hand-drawn ink lines on a transparent sheet) becomes a flat fill in the biome's colour with the
drawing in a darker shade of it; the parchment pages become a dark screen and the leather frame a dark bezel,
like Galacticraft's display screen.  Output: resources/assets/p2rcompat/textures/atlas_tablet/<same path as in the atlas>.
usage: atlas_tablet.py [preview.png]"""
import io, os, sys, zipfile
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, HERE)
from settings import need_minecraft
JAR = os.path.join(need_minecraft(), "mods", "antiqueatlas-1.12.2-4.6.3.jar")
OUT = os.path.join(HERE, "resources", "assets", "p2rcompat", "textures", "atlas_tablet")

# tile name keyword -> flat colour (first match wins, so specific words come first)
COLORS = [
    (("lava",), (214, 92, 34)), (("end_void",), (18, 18, 26)), (("end_island",), (196, 196, 140)),
    (("nether",), (122, 44, 40)), (("water",), (52, 104, 196)), (("shore", "rock_shore"), (196, 182, 128)),
    (("ice", "snow", "caps"), (226, 234, 240)), (("mesa", "bryce"), (186, 108, 66)),
    (("cacti", "sand"), (214, 196, 132)), (("savanna",), (166, 158, 78)), (("swamp",), (72, 98, 60)),
    (("jungle",), (44, 128, 52)), (("pines", "spruce", "taiga"), (50, 96, 70)), (("mushroom",), (150, 112, 150)),
    (("birch", "forest", "trees"), (58, 122, 56)), (("mountains", "cliffs", "ravine", "cave", "hills"), (128, 128, 124)),
    (("grass", "plateau", "sunflowers", "bushes"), (108, 158, 70)),
    (("house", "hut", "church", "library", "smithy", "well", "fence", "farmland", "village", "butchers"), (168, 138, 98)),
]
def color_for(name):
    for keys, c in COLORS:
        if any(k in name for k in keys): return c
    return (120, 140, 120)

SCREEN, SCREEN2, BEZEL, BEZEL_HI = (24, 30, 36), (32, 40, 48), (38, 42, 48), (86, 94, 104)

def tile(img, c):
    """flat opaque fill in c over the whole sheet, the drawing on top in c darkened"""
    img = img.convert("RGBA"); w, h = img.size
    out = Image.new("RGBA", (w, h), c + (255,))   # fully opaque: the atlas shows only opaque pixels reliably
    dark = tuple(int(v * 0.55) for v in c)
    src, dst = img.load(), out.load()
    for y in range(h):
        for x in range(w):
            a = src[x, y][3]
            if a > 40:  # ink: blend the dark shade in by the ink's opacity
                k = a / 255
                dst[x, y] = tuple(int(c[i] * (1 - k) + dark[i] * k) for i in range(3)) + (255,)
    return out

def recolor(img, lo, hi):
    """luminance of img mapped onto the gradient lo..hi, alpha kept"""
    img = img.convert("RGBA"); px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if not a: continue
            t = (0.299 * r + 0.587 * g + 0.114 * b) / 255
            px[x, y] = tuple(int(lo[i] + (hi[i] - lo[i]) * t) for i in range(3)) + (a,)
    return img

def book(img):
    """the open book: dark screen with a faint grid; the spine stays as a darker line"""
    img = recolor(img, (10, 12, 16), SCREEN2)
    d = ImageDraw.Draw(img, "RGBA")
    # the book is drawn without blending: grid lines must be opaque, a shade lighter than the screen
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, al = px[x, y]
            if al == 255 and (x % 16 == 0 or y % 16 == 0) and r < 60: px[x, y] = (r + 9, g + 10, b + 12, 255)
    return img

def main():
    z = zipfile.ZipFile(JAR)
    pre = "assets/antiqueatlas/textures/"
    n = 0
    for name in z.namelist():
        if not (name.startswith(pre) and name.endswith(".png")): continue
        rel = name[len(pre):]
        img = Image.open(io.BytesIO(z.read(name)))
        if rel.startswith("gui/tiles/"):
            out = tile(img, color_for(os.path.basename(rel)[:-4]))
        elif rel == "gui/book.png":
            out = book(img)
        elif rel == "gui/book_frame.png":
            out = recolor(img, BEZEL, BEZEL_HI)
        else:
            continue
        p = os.path.join(OUT, *rel.split("/")); os.makedirs(os.path.dirname(p), exist_ok=True)
        out.save(p, optimize=True); n += 1
    print("textures:", n, "->", OUT)
    if len(sys.argv) > 1: preview(z, sys.argv[1])

def preview(z, dst):
    """a fake map: the tablet page with a patch of several biomes, next to the original look"""
    G = os.path.join(OUT, "gui")
    def page(tablet):
        base = Image.open(os.path.join(G, "book.png")) if tablet else Image.open(io.BytesIO(z.read("assets/antiqueatlas/textures/gui/book.png")))
        base = base.convert("RGBA").copy()
        layout = ["water", "water", "shore", "sand", "sand", "savanna", "grass", "forest", "pines", "mountains", "snow", "swamp", "jungle", "mesa", "house", "grass"]
        for i, nm in enumerate(layout):
            src = os.path.join(G, "tiles", nm + ".png") if tablet else None
            t = Image.open(src) if tablet else Image.open(io.BytesIO(z.read("assets/antiqueatlas/textures/gui/tiles/%s.png" % nm)))
            t = t.convert("RGBA").crop((16, 16, 32, 32))   # an inner 16x16 piece of the autotile sheet
            base.alpha_composite(t, (24 + (i % 8) * 32, 40 + (i // 8) * 32))
            base.alpha_composite(t, (40 + (i % 8) * 32, 40 + (i // 8) * 32))
            base.alpha_composite(t, (24 + (i % 8) * 32, 56 + (i // 8) * 32))
            base.alpha_composite(t, (40 + (i % 8) * 32, 56 + (i // 8) * 32))
        frame = Image.open(os.path.join(G, "book_frame.png")) if tablet else Image.open(io.BytesIO(z.read("assets/antiqueatlas/textures/gui/book_frame.png")))
        base.alpha_composite(frame.convert("RGBA"))
        return base.resize((base.width * 2, base.height * 2), Image.NEAREST)
    a, b = page(False), page(True)
    W = Image.new("RGBA", (a.width * 2 + 20, a.height), (70, 70, 70, 255)); W.alpha_composite(a, (0, 0)); W.alpha_composite(b, (a.width + 20, 0))
    W.save(dst)

if __name__ == "__main__":
    main()
