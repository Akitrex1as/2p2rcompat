"""Last step of the build: gives the compiled classes the names the running game knows (see names.py).

javac compiled the sources against stubs with readable names, so a class now calls World.getBlockState. The game has no
such method, it has World.func_180495_p. This module walks every class of the mod and renames
- calls and field accesses: by the owner's class and its parents, so getName of a mod stays getName;
- the mod's own methods that override a method of Minecraft;
- in mixins: @Shadow members and the names in method = "...", target = "...", @Accessor and @Invoker.
"""
import os, re, struct

from names import Names, params

ACC_PRIVATE, ACC_STATIC, ACC_BRIDGE = 0x2, 0x8, 0x40
MIXIN, SHADOW = "Lorg/spongepowered/asm/mixin/Mixin;", "Lorg/spongepowered/asm/mixin/Shadow;"
OVERWRITE = "Lorg/spongepowered/asm/mixin/Overwrite;"
GEN = ("Lorg/spongepowered/asm/mixin/gen/Accessor;", "Lorg/spongepowered/asm/mixin/gen/Invoker;")


def count_params(desc):
    return len(re.findall(r"\[*(?:L[^;]+;|[A-Z])", params(desc)))


class ClassFile:
    """A class file that can get new names: constants are only ever added at the end, indexes to them changed in place."""

    def __init__(self, data):
        self.data = bytearray(data)
        self.cp, self.added, self.new = {}, bytearray(), {}
        i, k, self.count = 10, 1, self.u2(8)
        while k < self.count:
            tag, start = self.data[i], i
            if tag == 1:
                n = self.u2(i + 1); self.cp[k] = (1, bytes(self.data[i + 3:i + 3 + n]).decode("utf8", "surrogatepass")); i += 3 + n
            else:
                size = {3: 4, 4: 4, 5: 8, 6: 8, 7: 2, 8: 2, 9: 4, 10: 4, 11: 4, 12: 4, 15: 3, 16: 2, 17: 4, 18: 4}[tag]
                self.cp[k] = (tag, start); i += 1 + size
            k += 2 if tag in (5, 6) else 1
        self.cp_end = i
        self.name, parent = self.cls(self.u2(i + 2)), self.u2(i + 4)
        n = self.u2(i + 6)
        self.parents = ([self.cls(parent)] if parent else []) + [self.cls(self.u2(i + 8 + 2 * j)) for j in range(n)]
        i += 8 + 2 * n
        self.fields, i = self.read_members(i)
        self.methods, i = self.read_members(i)
        self.attributes, i = self.read_attributes(i)

    def u2(self, i): return struct.unpack_from(">H", self.data, i)[0]
    def u4(self, i): return struct.unpack_from(">I", self.data, i)[0]
    def put(self, i, value): struct.pack_into(">H", self.data, i, value)
    def utf(self, k): return self.cp[k][1]
    def cls(self, k): return self.utf(self.u2(self.cp[k][1] + 1))
    def nat(self, k): return self.utf(self.u2(self.cp[k][1] + 1)), self.utf(self.u2(self.cp[k][1] + 3))

    def read_members(self, i):
        out = []
        n = self.u2(i); i += 2
        for _ in range(n):
            at = i
            attributes, i = self.read_attributes(i + 6)
            out.append({"at": at, "access": self.u2(at), "name": self.utf(self.u2(at + 2)), "desc": self.utf(self.u2(at + 4)),
                        "annotations": self.read_annotations(attributes)})
        return out, i

    def read_attributes(self, i):
        out = []
        n = self.u2(i); i += 2
        for _ in range(n):
            out.append((self.utf(self.u2(i)), i + 6)); i += 6 + self.u4(i + 2)
        return out, i

    def read_annotations(self, attributes):
        """{type: [(key, value)]}; a text is (place of its index, text), a class its name, an annotation such a dict."""
        out = {}
        for name, i in attributes:
            if name in ("RuntimeVisibleAnnotations", "RuntimeInvisibleAnnotations"):
                n = self.u2(i); i += 2
                for _ in range(n):
                    a, i = self.read_annotation(i); out.update(a)
        return out

    def read_annotation(self, i):
        kind, n = self.utf(self.u2(i)), self.u2(i + 2); i += 4
        pairs = []
        for _ in range(n):
            key = self.utf(self.u2(i)); value, i = self.read_value(i + 2); pairs.append((key, value))
        return {kind: pairs}, i

    def read_value(self, i):
        tag = chr(self.data[i]); i += 1
        if tag == "s": return (i, self.utf(self.u2(i))), i + 2
        if tag == "c": return self.utf(self.u2(i)), i + 2
        if tag == "e": return None, i + 4
        if tag == "@": return self.read_annotation(i)
        if tag == "[":
            n = self.u2(i); i += 2; out = []
            for _ in range(n):
                v, i = self.read_value(i); out.append(v)
            return out, i
        return None, i + 2

    def add(self, key, data):
        if key not in self.new:
            self.new[key] = self.count; self.count += 1; self.added += data
        return self.new[key]

    def add_utf(self, text):
        raw = text.encode("utf8", "surrogatepass")
        return self.add(text, struct.pack(">BH", 1, len(raw)) + raw)

    def add_nat(self, name, desc_index):
        return self.add((name, desc_index), struct.pack(">BHH", 12, self.add_utf(name), desc_index))

    def rename_member(self, member, name): self.put(member["at"] + 2, self.add_utf(name))

    def rename_nat(self, at, name):
        """`at`: where the index of a name-and-type constant is."""
        self.put(at, self.add_nat(name, self.u2(self.cp[self.u2(at)][1] + 3)))

    def result(self):
        struct.pack_into(">H", self.data, 8, self.count)
        return bytes(self.data[:self.cp_end]) + bytes(self.added) + bytes(self.data[self.cp_end:])


class Reobf:
    def __init__(self, classes, stubs):
        """classes: {class name: ClassFile}; stubs: {class name: names of its parents}."""
        self.names, self.own, self.stubs = Names(), classes, stubs
        self.problems = []
        self.renamed = {}       # (class, method, descriptor) of the mod -> service name
        self.targets = {c.name: self.mixin_targets(c) for c in classes.values()}
        for c in classes.values():
            self.find_overrides(c)

    @staticmethod
    def mixin_targets(c):
        out = []
        for key, values in c.read_annotations(c.attributes).get(MIXIN, []):
            if key == "value": out += [v[1:-1] for v in values]
            if key == "targets": out += [v[1].replace(".", "/") for v in values]
        return out

    def family(self, name, above=False):
        """The class and everything above it, nearest first; a mixin counts as a child of its targets."""
        queue, seen = [name], set()
        while queue:
            c = queue.pop(0)
            if c in seen: continue
            seen.add(c)
            if not (above and c == name): yield c
            queue += (self.own[c].parents if c in self.own else self.stubs.get(c, [])) + self.targets.get(c, [])

    def method(self, owner, name, desc, above=False):
        for c in self.family(owner, above):
            if (c, name, desc) in self.renamed: return self.renamed[c, name, desc]
            if c in self.own and any(
                    (m["name"], m["desc"]) == (name, desc) and m["access"] & (ACC_PRIVATE | ACC_STATIC)
                    and not self.is_target_member(m) for m in self.own[c].methods):
                return None  # the mod's own, only named the same
            found = self.names.methods[c].get(name, {}).get(params(desc)) if c in self.names.methods else None
            if found: return found

    def field(self, owner, name, above=False):
        for c in self.family(owner, above):
            own = self.own.get(c)
            if own:
                declared = [f for f in own.fields if f["name"] == name]
                if declared and SHADOW not in declared[0]["annotations"]: return None
            if name in self.names.fields.get(c, {}): return self.names.fields[c][name]

    def find_overrides(self, c):
        for m in c.methods:
            if m["name"].startswith("<") or m["access"] & (ACC_PRIVATE | ACC_STATIC) and not self.is_target_member(m): continue
            srg = self.method(c.name, m["name"], m["desc"], above=True)
            if not srg: continue
            self.renamed[c.name, m["name"], m["desc"]] = srg
            if m["access"] & ACC_BRIDGE:  # the method behind it has the types of a generic parent filled in
                for o in c.methods:
                    if o["name"] == m["name"] and o["desc"].count(";") == m["desc"].count(";") and not o["access"] & ACC_BRIDGE:
                        self.renamed[c.name, o["name"], o["desc"]] = srg

    @staticmethod
    def is_target_member(m): return SHADOW in m["annotations"] or OVERWRITE in m["annotations"]

    def run(self, c):
        for m in c.methods:
            srg = self.renamed.get((c.name, m["name"], m["desc"]))
            if srg: c.rename_member(m, srg)
            self.rename_selectors(c, m["annotations"])
        for f in c.fields:
            if SHADOW in f["annotations"]:
                srg = self.field(c.name, f["name"], above=True)
                if srg: c.rename_member(f, srg)
        for name, at in c.attributes:
            if name == "EnclosingMethod" and c.u2(at + 2):  # of an anonymous class: the method it is written in
                srg = self.renamed.get((c.cls(c.u2(at)), *c.nat(c.u2(at + 2))))
                if srg: c.rename_nat(at + 2, srg)
        for tag, at in [v for v in c.cp.values() if v[0] in (9, 10, 11, 18)]:
            name, desc = c.nat(c.u2(at + 3))
            if tag == 18:  # a lambda: the name is the method of the interface it makes
                kind = re.search(r"\)L([^;]+);$", desc)
                srg = self.lambda_method(kind[1], name) if kind else None
            else:
                owner = c.cls(c.u2(at + 1))
                srg = None if owner[0] == "[" else self.field(owner, name) if tag == 9 else self.method(owner, name, desc)
                if not srg: self.check_stub(c, owner, name, desc)
            if srg: c.rename_nat(at + 3, srg)
        return c.result()

    def check_stub(self, c, owner, name, desc):
        """Minecraft has a method of this name with as many parameters, but other ones: a slip in a handwritten stub, which
        the game would answer with NoSuchMethodError. Another number of them, or a name it lacks, is Forge's addition."""
        if desc[0] != "(" or name == "<init>": return
        for k in self.family(owner):
            if k in self.own and any((m["name"], m["desc"]) == (name, desc) for m in self.own[k].methods): return
            if k not in self.own and not k.startswith("net/minecraft/"): return
            known = self.names.methods[k].get(name, {}) if k in self.names.methods else {}
            similar = [p for p in known if count_params(p) == count_params(desc)]
            if similar:
                self.problems.append("%s: %s has no %s%s, it has %s" % (c.name, k, name, desc, ", ".join(sorted(similar))))
                return

    def lambda_method(self, interface, name):
        for c in self.family(interface):
            found = set(self.names.methods[c].get(name, {}).values()) if c in self.names.methods else ()
            if len(found) == 1: return found.pop()

    def rename_selectors(self, c, annotations):
        """The names inside mixin annotations, at any depth."""
        for kind, pairs in annotations.items():
            for key, value in pairs:
                for v in value if isinstance(value, list) else [value]:
                    if isinstance(v, dict):
                        self.rename_selectors(c, v)
                    elif isinstance(v, tuple):
                        at, text = v
                        new = None
                        if key == "method" or key == "target": new = self.selector(c, text)
                        elif key == "value" and kind in GEN: new = self.member_of_targets(c, text)
                        if new and new != text: c.put(at, c.add_utf(new))

    def selector(self, c, text):
        """name, name(desc)ret, Lowner;name(desc)ret or Lowner;name:desc."""
        m = re.fullmatch(r"(?:L([^;]+);)?([\w$<>]+)(\(.*)?(:.*)?", text)
        if not m: return None
        owner, name, desc, kind = m.groups()
        if desc:
            owners = [owner] if owner else self.targets[c.name]
            srg = next(filter(None, (self.method(o, name, desc) for o in owners)), None)
        elif kind:
            srg = self.field(owner, name)
        else:
            srg = self.member_of_targets(c, name)
        if not srg: return None
        return ("L%s;" % owner if owner else "") + srg + (desc or "") + (kind or "")

    def member_of_targets(self, c, name):
        for target in self.targets[c.name]:
            if target not in self.stubs and target not in self.names.methods and not re.search(r"\$\d+$", target):
                self.problems.append("%s: no stub of the target %s (add it to extra_needs.txt)" % (c.name, target))
            for k in self.family(target):
                found = set(self.names.methods[k].get(name, {}).values()) if k in self.names.methods else set()
                if name in self.names.fields.get(k, {}): found.add(self.names.fields[k][name])
                if len(found) > 1:
                    self.problems.append("%s: %s has several %s, add the parameters: %s" % (
                        c.name, k, name, ", ".join(sorted(self.names.methods[k].get(name, {})))))
                if found: return min(found)


def read_classes(folder):
    out = {}
    for dp, _, files in os.walk(folder):
        for f in files:
            if f.endswith(".class"):
                with open(os.path.join(dp, f), "rb") as data:
                    c = ClassFile(data.read())
                out[c.name] = c
    return out


def read_stub_parents(folders):
    """{class: its parents} from the stub sources, all folders together: the handwritten ones may leave a parent out.
    Names are written in full, or bare from the same package."""
    declared = {}
    for folder in folders:
        for dp, _, files in os.walk(folder):
            package = os.path.relpath(dp, folder).replace(os.sep, "/")
            for f in files:
                with open(os.path.join(dp, f), encoding="utf8") as source:
                    for name, parents in stub_classes(package, source.read()):
                        declared.setdefault(name, []).extend(parents)
    dotted = {name.replace("/", ".").replace("$", "."): name for name in declared}
    return {name: [dotted.get(p, p.replace(".", "/")) for p in found] for name, found in declared.items()}


def stub_classes(package, source):
    """(class, [parents as written]) for every class of a stub file, nested ones too."""
    open_classes, depth = [], 0
    for line in source.splitlines():
        m = re.match(r"\s*(?:(?:public|static|abstract|final) )*(?:class|interface|enum|@interface) (\w+)([^{]*)\{", line)
        if m:
            while open_classes and open_classes[-1][1] >= depth: open_classes.pop()
            name = open_classes[-1][0] + "$" + m[1] if open_classes else package + "/" + m[1]
            open_classes.append((name, depth))
            rest, old = m[2], None
            while rest != old: old, rest = rest, re.sub(r"<[^<>]*>", "", rest)  # generics, from the inside out
            parents = re.findall(r"[\w.]+", re.sub(r"\b(?:extends|implements)\b", " ", rest))
            yield name, [p if "." in p else package.replace("/", ".") + "." + p for p in parents]
        depth += line.count("{") - line.count("}")


def reobf(readable, stubs, out):
    """Compiled classes in `readable` -> the same classes for the game in `out`; `stubs`: the folders with the stub
    sources. Returns the problems."""
    work = Reobf(read_classes(readable), read_stub_parents(stubs))
    for name, c in work.own.items():
        path = os.path.join(out, *name.split("/")) + ".class"
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as f:
            f.write(work.run(c))
    return work.problems
