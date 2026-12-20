"""Generates compile stubs for everything 2P2Rcompat uses from Minecraft, Forge and other mods.

Reads the compiled 2P2Rcompat jar, collects every external class, field, method and constructor its bytecode
references (with static/interface information from the opcodes) or overrides, looks up each class's real kind and
parents in the vanilla client jar (notch names mapped through Cleanroom's tsrg), the Cleanroom jar and the mod jars,
and writes Java stubs to stubs/, with the readable names the sources use (names.py). Libraries that are fine on the
classpath (mixin, asm, guava, ...) are not stubbed.
Needs an installed 2P2R (local.properties, see settings.py); stubs/ is kept in git, so only new calls need this.

  python gen_stubs.py
"""
import glob, os, re, struct, sys, zipfile
from collections import defaultdict

from fetch_libs import fetch
from names import CLEANROOM, Names, load_tsrg, params
from settings import HERE, LIB, installed_jar, need_minecraft

MC = need_minecraft()
OWN = installed_jar() or sys.exit("There is no 2P2Rcompat in the mods folder")
CLIENT = os.path.join(LIB, "minecraft-1.12.2-client.jar")
fetch(with_stubs=True)
NAMES = Names()
STUB_PREFIXES = ("net/minecraft/", "net/minecraftforge/", "com/mojang/authlib/")  # authlib is real, see below
KEEP_REAL = ("java/", "javax/", "org/spongepowered/", "org/objectweb/", "com/google/", "io/netty/", "org/apache/",
             "org/lwjgl/", "it/unimi/", "com/mojang/authlib/", "com/llamalad7/", "kotlin/", "sun/", "jdk/",
             "zone/rong/", "com/cleanroommc/", "top/outlands/", "org/jetbrains/", "net/minecraft/launchwrapper/")

# ---------------------------------------------------------------- class file parsing
def u1(b, i): return b[i], i + 1
def u2(b, i): return struct.unpack(">H", b[i:i + 2])[0], i + 2
def u4(b, i): return struct.unpack(">I", b[i:i + 4])[0], i + 4

OPS_LEN = {}
def _oplens():
    # instruction lengths for opcodes we must skip over (non-variable ones)
    one = list(range(0x00, 0x10)) + list(range(0x1a, 0x36)) + list(range(0x3b, 0x84)) + list(range(0x85, 0xa8)) + \
          list(range(0xac, 0xb2)) + [0xbe, 0xbf, 0xc2, 0xc3]
    for o in one: OPS_LEN[o] = 1
    for o in (0x10, 0x12) + tuple(range(0x15, 0x1a)) + tuple(range(0x36, 0x3b)) + (0xa9, 0xbc): OPS_LEN[o] = 2
    for o in (0x11, 0x13, 0x14, 0x84) + tuple(range(0x99, 0xa9)) + tuple(range(0xb2, 0xb9)) + (0xbb, 0xbd, 0xc0, 0xc1, 0xc6, 0xc7): OPS_LEN[o] = 3
    OPS_LEN[0xc5] = 4
    for o in (0xb9, 0xba, 0xc8, 0xc9): OPS_LEN[o] = 5
_oplens()

def parse(data):
    i = 8
    n, i = u2(data, i)
    cp = [None] * n
    k = 1
    while k < n:
        tag, i = u1(data, i)
        if tag == 1:
            ln, i = u2(data, i); cp[k] = ("utf", data[i:i + ln].decode("utf8", "replace")); i += ln
        elif tag in (3, 4): cp[k] = ("num",); i += 4
        elif tag in (5, 6): cp[k] = ("num",); i += 8; k += 1
        elif tag == 7: a, i = u2(data, i); cp[k] = ("class", a)
        elif tag == 8: a, i = u2(data, i); cp[k] = ("str", a)
        elif tag in (9, 10, 11): a, i = u2(data, i); b2, i = u2(data, i); cp[k] = ({9: "field", 10: "method", 11: "imethod"}[tag], a, b2)
        elif tag == 12: a, i = u2(data, i); b2, i = u2(data, i); cp[k] = ("nat", a, b2)
        elif tag == 15: i += 3; cp[k] = ("mh",)
        elif tag == 16: a, i = u2(data, i); cp[k] = ("mt", a)
        elif tag in (17, 18): i += 4; cp[k] = ("dyn",)
        elif tag in (19, 20): i += 2; cp[k] = ("mod",)
        else: raise ValueError("tag %d" % tag)
        k += 1
    U = lambda x: cp[x][1]
    cls = lambda x: U(cp[x][1])
    access, i = u2(data, i)
    this, i = u2(data, i)
    sup, i = u2(data, i)
    nif, i = u2(data, i)
    ifs = []
    for _ in range(nif):
        x, i = u2(data, i); ifs.append(cls(x))
    out = {"name": cls(this), "access": access, "super": cls(sup) if sup else None, "interfaces": ifs,
           "fields": [], "methods": [], "refs": [], "types": set(), "cp": cp}
    def attrs(i, owner):
        na, i = u2(data, i)
        for _ in range(na):
            an, i = u2(data, i); ln, i = u4(data, i)
            name = U(an)
            if name == "Code" and owner is not None:
                code_len = struct.unpack(">I", data[i + 4:i + 8])[0]
                scan_code(data[i + 8:i + 8 + code_len])
            if name == "Signature" and owner is not None:
                owner["sig"] = U(struct.unpack(">H", data[i:i + 2])[0])
            if name == "Exceptions" and owner is not None:
                ne = struct.unpack(">H", data[i:i + 2])[0]
                owner["throws"] = [cls(struct.unpack(">H", data[i + 2 + 2 * q:i + 4 + 2 * q])[0]) for q in range(ne)]
            i += ln
        return i
    def scan_code(code):
        p = 0
        while p < len(code):
            op = code[p]
            if op in (0xb2, 0xb3, 0xb4, 0xb5, 0xb6, 0xb7, 0xb8, 0xb9):
                idx = struct.unpack(">H", code[p + 1:p + 3])[0]
                kind, ci, nat = cp[idx]
                owner = cls(ci); nm = U(cp[nat][1]); desc = U(cp[nat][2])
                out["refs"].append((op, kind, owner, nm, desc))
            elif op in (0xbb, 0xbd, 0xc0, 0xc1, 0xc5):
                idx = struct.unpack(">H", code[p + 1:p + 3])[0]
                out["refs"].append((op, "class", cls(idx), None, None))
            elif op in (0x12, 0x13):
                idx = code[p + 1] if op == 0x12 else struct.unpack(">H", code[p + 1:p + 3])[0]
                if cp[idx] and cp[idx][0] == "class": out["refs"].append((op, "class", cls(idx), None, None))
            if op == 0xaa:  # tableswitch
                q = p + 1 + ((4 - (p + 1) % 4) % 4)
                lo, hi = struct.unpack(">ii", code[q + 4:q + 12])
                p = q + 12 + 4 * (hi - lo + 1); continue
            if op == 0xab:  # lookupswitch
                q = p + 1 + ((4 - (p + 1) % 4) % 4)
                npairs = struct.unpack(">i", code[q + 4:q + 8])[0]
                p = q + 8 + 8 * npairs; continue
            if op == 0xc4:  # wide
                p += 6 if code[p + 1] == 0x84 else 4; continue
            p += OPS_LEN.get(op, 1)
    nf, i = u2(data, i)
    for _ in range(nf):
        acc, i = u2(data, i); nm, i = u2(data, i); ds, i = u2(data, i)
        f = {"access": acc, "name": U(nm), "desc": U(ds)}
        i = attrs(i, f); out["fields"].append(f)
    nm_, i = u2(data, i)
    for _ in range(nm_):
        acc, i = u2(data, i); nm, i = u2(data, i); ds, i = u2(data, i)
        m = {"access": acc, "name": U(nm), "desc": U(ds)}
        i = attrs(i, m); out["methods"].append(m)
    attrs(i, out)
    for e in cp:
        if e and e[0] == "class": out["types"].add(U(e[1]))
        if e and e[0] == "utf":
            for t in re.findall(r"L([\w/$]+);", e[1]): out["types"].add(t)
    return out

# ---------------------------------------------------------------- real class index
CMAP, FMAP, MMAP = load_tsrg()
def mapname(n): return CMAP.get(n, n)
def mapdesc(d): return re.sub(r"L([\w/$]+)(?=[;<.])", lambda m: "L" + mapname(m.group(1)), d) if d else d

REAL = {}  # srg class name -> info dict (kind, super, interfaces, fields{name:static}, methods{(name,desc):static})
def index_jar(path, notch=False):
    try: z = zipfile.ZipFile(path)
    except Exception: return
    for n in z.namelist():
        if not n.endswith(".class") or n.startswith("META-INF"): continue
        try: c = parse(z.read(n))
        except Exception: continue
        name = mapname(c["name"])
        if name in REAL: continue
        info = {"access": c["access"], "super": mapname(c["super"]) if c["super"] else None,
                "interfaces": [mapname(x) for x in c["interfaces"]], "fields": {}, "methods": {},
                "sig": mapdesc(c.get("sig")), "fsig": {}, "msig": {}, "mlist": []}
        for f in c["fields"]:
            fn = FMAP.get(c["name"], {}).get(f["name"], f["name"]) if notch else f["name"]
            info["fields"][fn] = (f["access"], mapdesc(f["desc"]))
            if f.get("sig"): info["fsig"][fn] = mapdesc(f["sig"])
        for m in c["methods"]:
            mn = MMAP.get(c["name"], {}).get((m["name"], m["desc"]), m["name"]) if notch else m["name"]
            key = (mn, mapdesc(m["desc"]))
            info["methods"][key] = m["access"]
            if m.get("sig"): info["msig"][key] = mapdesc(m["sig"])
            if m.get("throws"): info.setdefault("mthrows", {})[key] = [mapname(x) for x in m["throws"]]
            info["mlist"].append(key)
        REAL[name] = info

print("indexing the real classes…", flush=True)
index_jar(CLIENT, notch=True)
index_jar(CLEANROOM)
for j in glob.glob(os.path.join(MC, "mods", "*.jar")):
    if "2P2Rcompat" not in j: index_jar(j)
print("classes in the index:", len(REAL))

# ---------------------------------------------------------------- collect what 2P2Rcompat uses
own = zipfile.ZipFile(OWN)
OWNCLS = {}
for n in own.namelist():
    if n.endswith(".class"): OWNCLS[n[:-6]] = parse(own.read(n))
need = defaultdict(lambda: {"fields": {}, "methods": {}, "ctors": set(), "iface": False, "protected": set()})
def is_ext(n):
    return bool(n) and "/" in n and not n.startswith(("p2rcompat/", "[")) and not n.startswith(KEEP_REAL) \
        and not re.search(r"\$\d+$", n)  # anonymous classes cannot be named in a source

def add_type(t):
    t = t.lstrip("[")
    if t.startswith("L") and t.endswith(";"): t = t[1:-1]
    if is_ext(t): need[t]
for c in OWNCLS.values():
    for parent in [c["super"]] + c["interfaces"]:
        if parent and is_ext(parent): need[parent]
    for t in c["types"]: add_type(t)
    for op, kind, owner, nm, desc in c["refs"]:
        owner = owner.lstrip("[")
        if owner.startswith("L"): owner = owner[1:-1]
        if not is_ext(owner): continue
        e = need[owner]
        if kind == "field":
            e["fields"][nm] = (op in (0xb2, 0xb3), desc)
        elif kind in ("method", "imethod"):
            if kind == "imethod": e["iface"] = True
            if nm == "getClass": continue  # final in Object: javac knows it, a stub must not declare it
            if nm == "<init>": e["ctors"].add(desc)
            else: e["methods"][(nm, desc)] = op == 0xb8
        for t in re.findall(r"L([\w/$]+);", desc or ""): add_type("L" + t + ";")

# what the mod's classes override, so that @Override compiles, and the classes mixins change
def parents(n):
    r = REAL.get(n) or OWNCLS.get(n)
    return [p for p in [r["super"]] + r["interfaces"] if p] if r else []
def overridden(n, m):
    """Every class above n that declares the method m."""
    queue, seen = parents(n), set()
    while queue:
        c = queue.pop(0)
        if c in seen: continue
        seen.add(c); queue += parents(c)
        for (name, desc), access in REAL.get(c, {"methods": {}})["methods"].items():
            if name == m["name"] and params(desc) == params(m["desc"]) and not access & 0x100A: yield c, (name, desc), access
for n, c in OWNCLS.items():
    for m in c["methods"]:
        if m["name"].startswith("<") or m["access"] & 0x100A: continue
        for owner, key, access in overridden(n, m):
            if not is_ext(owner): continue
            need[owner]["methods"].setdefault(key, False)
            if m["access"] & 0x4 and access & 0x4: need[owner]["protected"].add(key)
            for t in re.findall(r"L([\w/$]+);", key[1]): add_type("L" + t + ";")
    for e in c["cp"]:
        if e and e[0] == "utf" and re.fullmatch(r"[a-z]\w*(\.[\w$]+)+", e[1]) and e[1].replace(".", "/") in REAL:
            add_type("L" + e[1].replace(".", "/") + ";")

# extra_needs.txt: members new code uses that the installed jar never did, by their readable names ("owner/Class name" or "owner/Class name desc";
# name <init> = all constructors, a bare class name = just the type). They are looked up in the real jars.
def _declaring(owner, pred):
    seen = owner
    while seen:
        r = REAL.get(seen)
        if not r: return None, None
        hits = pred(r)
        if hits: return seen, hits
        seen = r["super"]
    return None, None
_ex = os.path.join(HERE, "extra_needs.txt")
if os.path.exists(_ex):
    for line in open(_ex, encoding="utf8"):
        line = line.split("#")[0].split()
        if not line: continue
        owner = line[0]; need[owner]
        if len(line) == 1: continue
        nm, want = line[1], (line[2] if len(line) > 2 else None)
        if nm == "<init>":
            for (m, d) in REAL[owner]["methods"]:
                if m == "<init>" and (not want or d == want): need[owner]["ctors"].add(d)
            continue
        cls, hits = _declaring(owner, lambda r: [k for k in r["methods"] if nm in (k[0], NAMES.readable.get(k[0])) and (not want or k[1] == want) and not r["methods"][k] & 0x1040])
        if hits:
            for k in hits:
                need[cls]["methods"][k] = bool(REAL[cls]["methods"][k] & 0x8)
                if REAL[cls]["access"] & 0x200: need[cls]["iface"] = True
                for t in re.findall(r"L([\w/$]+);", k[1]): add_type("L" + t + ";")
            continue
        cls, hit = _declaring(owner, lambda r: [f for f in r["fields"] if nm in (f, NAMES.readable.get(f))])
        if hit:
            nm = hit[0]; hit = REAL[cls]["fields"][nm]
            need[cls]["fields"][nm] = (bool(hit[0] & 0x8), hit[1]); add_type(hit[1]); continue
        if want and want.startswith("("):
            # Forge patches to vanilla classes live in Cleanroom's binpatches, not as classes: trust the given descriptor
            need[owner]["methods"][(nm, want)] = len(line) > 3 and line[3] == "static"
            for t in re.findall(r"L([\w/$]+);", want): add_type("L" + t + ";")
            continue
        print("extra_needs: not found", owner, nm)

# own classes extending external ones call super constructors and need overridable methods only implicitly
# pull in parents of every needed class so assignments to supertypes compile
changed = True
while changed:
    changed = False
    for n in list(need):
        r = REAL.get(n)
        if not r: continue
        for p in [r["super"]] + r["interfaces"]:
            if p and is_ext(p) and p not in need:
                need[p]; changed = True
        for fn, (acc, d) in r["fields"].items():
            pass
# enum constants and outer classes of nested ones
for n in list(need):
    if "$" in n:
        outer = n.split("$")[0]
        if is_ext(outer): need[outer]

# ---------------------------------------------------------------- write stubs
PRIM = {"B": "byte", "C": "char", "D": "double", "F": "float", "I": "int", "J": "long", "S": "short", "Z": "boolean", "V": "void"}
def jname(n): return n.replace("/", ".").replace("$", ".")
def sig_type(s, i):
    """generic signature (or descriptor) type -> (java source type, next index); records referenced classes"""
    c = s[i]
    if c == "[":
        t, i = sig_type(s, i + 1); return t + "[]", i
    if c in PRIM: return PRIM[c], i + 1
    if c == "T":
        e = s.index(";", i); return s[i + 1:e], e + 1
    i += 1
    out = ""; first = True; full = ""
    while True:
        j = i
        while s[j] not in ";<.": j += 1
        seg = s[i:j]
        if first:
            full = seg; add_type("L" + seg + ";"); out = jname(seg)
        else:
            full = full + "$" + seg; add_type("L" + full + ";"); out += "." + seg
        first = False
        i = j
        if s[i] == "<":
            i += 1; args = []
            while s[i] != ">":
                if s[i] == "*": args.append("?"); i += 1
                elif s[i] in "+-":
                    w = s[i]; t, i = sig_type(s, i + 1); args.append(("? extends " if w == "+" else "? super ") + t)
                else:
                    t, i = sig_type(s, i); args.append(t)
            i += 1; out += "<" + ", ".join(args) + ">"
        if s[i] == ".": i += 1; continue
        return out, i + 1
def formals(s, i):
    if i >= len(s) or s[i] != "<": return "", i
    i += 1; parts = []
    while s[i] != ">":
        e = s.index(":", i); name = s[i:e]; i = e; bounds = []
        while i < len(s) and s[i] == ":":
            i += 1
            if s[i] == ":": continue
            t, i = sig_type(s, i); bounds.append(t)
        bounds = [b for b in bounds if b != "java.lang.Object"]
        parts.append(name + (" extends " + " & ".join(bounds) if bounds else ""))
    return "<" + ", ".join(parts) + ">", i + 1
def method_sig(s):
    f, i = formals(s, 0)
    i += 1; ps = []
    while s[i] != ")":
        t, i = sig_type(s, i); ps.append(t)
    ret, i = sig_type(s, i + 1)
    return f, ps, ret
def desc_types(d):
    i, ps = 1, []
    while d[i] != ")":
        t, i = sig_type(d, i); ps.append(t)
    return ps, sig_type(d, i + 1)[0]
def default(t):
    if t == "void": return ""
    if t == "boolean": return " return false;"
    if t in ("byte", "char", "double", "float", "int", "long", "short"): return " return 0;"
    return " return null;"
def ann_default(t):
    if t.endswith("[]"): return " default {}"
    if t == "java.lang.String": return ' default ""'
    if t == "boolean": return " default false"
    if t in ("byte", "char", "double", "float", "int", "long", "short"): return " default 0"
    return ""
def kind_of(n):
    r = REAL.get(n)
    if r:
        a = r["access"]
        if a & 0x2000: return "@interface"
        if a & 0x4000: return "enum"
        if a & 0x0200: return "interface"
        return "class"
    return "interface" if need[n]["iface"] else "class"
def body(n, indent):
    e, r, k = need[n], REAL.get(n), kind_of(n)
    pad = " " * indent
    out = []
    simple = n.split("/")[-1].split("$")[-1]
    if k == "enum":
        consts = [f for f, (st, d) in e["fields"].items() if st and d == "L" + n + ";"]
        if r: consts = [f for f, (a, d) in r["fields"].items() if a & 0x4000] or consts
        out.append(pad + "    " + (", ".join(consts) or "STUB") + ";")
    if k == "@interface" and r:
        for (m, d) in r["mlist"]:
            if m.startswith("<"): continue
            ps, ret = desc_types(d)
            dflt = ann_default(ret)
            if not dflt:
                en = ret.replace(".", "/")
                cands = [x for x in REAL if jname(x) == ret and REAL[x]["access"] & 0x4000]
                if cands:
                    cs = [f for f, (acc, dd) in REAL[cands[0]]["fields"].items() if acc & 0x4000]
                    if cs: dflt = " default " + ret + "." + cs[0]
            out.append(pad + "    %s %s()%s;" % (ret, m, dflt))
        for inner in sorted(x for x in need if x.startswith(n + "$") and "$" not in x[len(n) + 1:]):
            out += decl(inner, indent + 4, nested=True)
        return out
    for f, (st, d) in sorted(e["fields"].items()):
        if k == "enum" and r and f in r["fields"] and r["fields"][f][0] & 0x4000: continue
        fs = r["fsig"].get(f) if r else None
        try: t = sig_type(fs, 0)[0] if fs else sig_type(d, 0)[0]
        except Exception: t = sig_type(d, 0)[0]
        if k == "interface": out.append(pad + "    %s %s = %s;" % (t, f, default(t).replace(" return ", "").rstrip(";") or "null"))
        else: out.append(pad + "    public %s%s %s;" % ("static " if st else "", t, f))
    for d in sorted(e["ctors"]):
        ps, _ = desc_types(d)
        if r and r["methods"].get(("<init>", d), 0) & 0x80 and ps and ps[-1].endswith("[]"): ps[-1] = ps[-1][:-2] + "..."
        if k == "class":
            out.append(pad + "    public %s(%s) {}" % (simple, ", ".join("%s a%d" % (p, i) for i, p in enumerate(ps))))
    if k == "class" and e["ctors"] and "()V" not in e["ctors"]:
        out.append(pad + "    protected %s() {}" % simple)
    for (m, d), st in sorted(e["methods"].items()):
        if k == "enum" and m in ("values", "valueOf", "ordinal", "name", "compareTo"): continue
        ms = r["msig"].get((m, d)) if r else None
        f, (ps, ret) = "", desc_types(d)
        if ms:
            try: f, ps, ret = method_sig(ms)
            except Exception: f, (ps, ret) = "", desc_types(d)
        f = (f + " ") if f else ""
        if r and r["methods"].get((m, d), 0) & 0x80 and ps and ps[-1].endswith("[]"): ps[-1] = ps[-1][:-2] + "..."
        args = ", ".join("%s a%d" % (p, i) for i, p in enumerate(ps))
        th = (r.get("mthrows", {}).get((m, d)) if r else None) or []
        for x in th: add_type("L" + x + ";")
        if th: args = args + ") throws " + ", ".join(jname(x) for x in th) + " ("
        if k == "interface":
            out.append(pad + ("    %s%s%s %s(%s) {%s }" % ("static " if st else "default ", f, ret, m, args, default(ret))).replace(" () {", " {"))
        else:
            access = "protected" if (m, d) in e["protected"] else "public"
            out.append(pad + ("    %s %s%s%s %s(%s) {%s }" % (access, "static " if st else "", f, ret, m, args, default(ret))).replace(" () {", " {"))
    for inner in sorted(x for x in need if x.startswith(n + "$") and "$" not in x[len(n) + 1:]):
        out += decl(inner, indent + 4, nested=True)
    return out
def decl(n, indent, nested=False):
    r, k = REAL.get(n), kind_of(n)
    simple = n.split("/")[-1].split("$")[-1]
    head = ""
    if r:
        f, sup, ifs = "", jname(r["super"] or "java/lang/Object"), [jname(x) for x in r["interfaces"]]
        if r.get("sig") and k in ("class", "interface"):
            try:
                f, i = formals(r["sig"], 0)
                sup, i = sig_type(r["sig"], i)
                ifs = []
                while i < len(r["sig"]):
                    t, i = sig_type(r["sig"], i); ifs.append(t)
            except Exception:
                pass
        ifs = [x for x in ifs if not x.startswith("java.lang.annotation")]
        # Forge patches vanilla registry classes to extend IForgeRegistryEntry.Impl; the vanilla jar does not show that
        if n in FORGE_SUPER: sup = FORGE_SUPER[n]
        head = f
        if k == "class" and sup != "java.lang.Object": head += " extends " + sup
        if ifs and k in ("class", "enum"): head += " implements " + ", ".join(ifs)
        if ifs and k == "interface": head += " extends " + ", ".join(ifs)
    pad = " " * indent
    mods = "public " + ("static " if nested and k in ("class", "enum", "interface") else "") +            ("abstract " if r and k == "class" and r["access"] & 0x400 else "")
    # annotations must stay visible at runtime: FML and the event bus find @Mod.EventHandler / @SubscribeEvent by reflection
    ann = [pad + "@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)"] if k == "@interface" else []
    return ann + [pad + "%s%s %s%s {" % (mods, k, simple, head)] + body(n, indent) + [pad + "}"]
FORGE_SUPER = {"net/minecraft/block/Block": "net.minecraftforge.registries.IForgeRegistryEntry.Impl<net.minecraft.block.Block>",
               "net/minecraft/item/Item": "net.minecraftforge.registries.IForgeRegistryEntry.Impl<net.minecraft.item.Item>"}
need["net/minecraftforge/registries/IForgeRegistryEntry$Impl"]; need["net/minecraftforge/registries/IForgeRegistryEntry"]
# keep generating until signatures stop pulling in new classes
for _ in range(8):
    before = len(need)
    for n in list(need):
        if REAL.get(n):
            for p in [REAL[n]["super"]] + REAL[n]["interfaces"]:
                if p and is_ext(p): need[p]
        if "$" in n and is_ext(n.split("$")[0]): need[n.split("$")[0]]
    for n in list(need):
        decl(n, 0)
    if len(need) == before: break
ROOT = os.path.join(HERE, "stubs")
import shutil
shutil.rmtree(ROOT, ignore_errors=True)
tops = defaultdict(list)
for n in need: tops[n.split("$")[0]].append(n)
count = 0
for top, members in tops.items():
    path = os.path.join(ROOT, top + ".java")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    pkg = "/".join(top.split("/")[:-1]).replace("/", ".")
    with open(path, "w", encoding="utf8") as f:
        f.write(NAMES.to_readable("package %s;\n\n" % pkg + "\n".join(decl(top, 0)) + "\n"))
    count += 1
print("stubs:", count, "classes (with nested ones):", len(need))
missing = sorted(n for n in need if n not in REAL)
print("not found in the real jars:", len(missing), missing[:15])
