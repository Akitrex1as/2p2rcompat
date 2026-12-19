"""Minecraft's names. The sources use the readable ones the community gave (MCP: getBlockState, posX); the running game
knows only the service ones (SRG: func_180495_p, field_70165_t). reobf.py turns the first into the second after
compiling, gen_stubs.py the second into the first.

Both lists are downloaded with the libraries (libs.txt), not kept here: the service names with their classes and
signatures come with Cleanroom, the readable ones from MCP stable 39.
"""
import csv, io, os, re, zipfile
from collections import defaultdict

from settings import LIB

CLEANROOM = os.path.join(LIB, "cleanroom-0.7.14-alpha-universal.jar")
MCP = os.path.join(LIB, "mcp_stable-39-1.12.zip")
SERVICE = re.compile(r"\b(?:func|field)_\d+_\w+")


def load_tsrg():
    """Obfuscated -> service names: {class: class}, {class: {field: name}}, {class: {(method, descriptor): name}}."""
    cmap, fmap, mmap = {}, defaultdict(dict), defaultdict(dict)
    cur = None
    with zipfile.ZipFile(CLEANROOM) as z:
        for line in z.read("deobf_data-1.12.2.tsrg").decode("utf8").splitlines():
            p = line.split()
            if not line.startswith("\t"):
                cmap[p[0]] = p[1]; cur = p[0]
            elif len(p) == 2:
                fmap[cur][p[0]] = p[1]
            else:
                mmap[cur][(p[0], p[1])] = p[2]
    return cmap, fmap, mmap


def load_readable():
    """Service name -> readable name."""
    out = {}
    with zipfile.ZipFile(MCP) as z:
        for part in ("methods.csv", "fields.csv"):
            for row in csv.DictReader(io.StringIO(z.read(part).decode("utf8"))):
                out[row["searge"]] = row["name"]
    return out


def params(desc):
    """The parameters of a method descriptor: an override may narrow the return type, never these."""
    return desc[:desc.index(")") + 1]


class Names:
    def __init__(self):
        self.readable = load_readable()
        cmap, fmap, mmap = load_tsrg()
        self.fields = defaultdict(dict)                           # class -> readable name -> service name
        self.methods = defaultdict(lambda: defaultdict(dict))     # class -> readable name -> parameters -> service name
        for c, members in fmap.items():
            for srg in members.values():
                if srg in self.readable:
                    self.fields[cmap[c]][self.readable[srg]] = srg
        for c, members in mmap.items():
            for (_, desc), srg in members.items():
                if srg in self.readable:
                    desc = re.sub(r"L([\w/$]+);", lambda m: "L" + cmap.get(m[1], m[1]) + ";", desc)
                    self.methods[cmap[c]][self.readable[srg]][params(desc)] = srg

    def to_readable(self, text):
        """Every service name in the text -> the readable one; the few without one stay."""
        return SERVICE.sub(lambda m: self.readable.get(m[0], m[0]), text)
