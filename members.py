"""Prints the fields and methods of real classes (vanilla client mapped to SRG, Cleanroom, mods), as gen_stubs.py indexes them.
  python members.py net/minecraft/block/BlockSlab [filter]"""
import os, sys

from settings import HERE

src = open(os.path.join(HERE, "gen_stubs.py"), encoding="utf8").read()
ns = {"__file__": os.path.join(HERE, "gen_stubs.py"), "__name__": "members"}
exec(src[:src.index("# ---------------------------------------------------------------- collect what 2P2Rcompat uses")], ns)
REAL = ns["REAL"]


def both(name):
    """The readable name to write in the sources and, if it is Minecraft's, the one the game uses."""
    readable = ns["NAMES"].readable.get(name)
    return "%s [%s]" % (readable, name) if readable else name


cls = sys.argv[1]; flt = sys.argv[2] if len(sys.argv) > 2 else ""
while cls:
    r = REAL.get(cls)
    if not r: print("not found:", cls); break
    print("==", cls, "extends", r["super"])
    for n, (a, d) in sorted(r["fields"].items()):
        if flt in both(n) or flt in d: print("  F %s %s%s" % (both(n), d, " static" if a & 8 else ""))
    for (n, d), a in sorted(r["methods"].items()):
        if flt in both(n) or flt in d: print("  M %s  %s%s" % (both(n), d, " static" if a & 8 else ""))
    cls = r["super"] if len(sys.argv) > 3 else None
