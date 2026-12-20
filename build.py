"""Builds 2P2Rcompat from src/ and resources/.

  python build.py            compile and pack dist/2P2Rcompat-1.0.0.jar
  python build.py --stubs    regenerate stubs/ first (needs an installed 2P2R, see settings.py)

With an installed 2P2R the new jar is also compared with the one the game uses: which classes, fields and methods
are new or gone.

Stubs: the mod is compiled against stubs/, empty copies of the Minecraft, Forge and mod classes it calls, so neither
the game nor the mods are needed to build. They are made by gen_stubs.py. A new call to something the mod never used
needs a stub too: list it in extra_needs.txt and run --stubs, or write it by hand in stubs_extra/ (same package
layout; stubs_extra/ wins over stubs/). Real libraries (mixin, asm, guava, ...) come from libs.txt.
"""
import os, shutil, subprocess, sys, zipfile

from fetch_libs import fetch
from reobf import reobf
from settings import HERE, installed_jar, javac

MANIFEST = ("Manifest-Version: 1.0\nFMLCorePlugin: p2rcompat.P2RCompatPlugin\nFMLCorePluginContainsFMLMod: true\n"
            "ForceLoadAsMod: true\n")
JAR = os.path.join(HERE, "dist", "2P2Rcompat-1.0.0.jar")
CLASSES = os.path.join(HERE, "classes")                        # as the game needs them
READABLE = os.path.join(HERE, "classes_readable")              # as javac made them, see reobf.py


def run(*cmd):
    r = subprocess.run(list(cmd), capture_output=True, text=True, encoding="utf8", errors="replace")
    return r.returncode, r.stdout + r.stderr


def files_in(folder, ending=""):
    """Every file under the folder, in the same order on every computer."""
    found = [os.path.join(dp, f) for dp, dn, fn in os.walk(folder) for f in fn if f.endswith(ending)]
    return sorted(found, key=lambda p: os.path.relpath(p, folder).replace(os.sep, "/"))


def compile_java():
    """src/ -> src2/ (prep_src.py) -> classes_readable/ -> classes/ (reobf.py)."""
    code, out = run(sys.executable, os.path.join(HERE, "prep_src.py"))
    if code:
        sys.exit(out)
    shutil.rmtree(READABLE, ignore_errors=True)
    os.makedirs(READABLE)
    listing = os.path.join(HERE, "files.txt")
    with open(listing, "w", encoding="utf8") as f:
        f.write("\n".join('"%s"' % p.replace("\\", "/") for p in files_in(os.path.join(HERE, "src2"), ".java")))
    stubs = [os.path.join(HERE, "stubs_extra"), os.path.join(HERE, "stubs")]
    code, out = run(javac(), "--release", "8", "-proc:none", "-nowarn", "-Xlint:-options", "-encoding", "UTF-8",
                    "-sourcepath", os.pathsep.join(stubs), "-implicit:none", "-cp", os.pathsep.join(fetch()),
                    "-d", READABLE, "@" + listing)
    if code:
        print(out)
        sys.exit("javac: errors, the jar was not built")
    shutil.rmtree(CLASSES, ignore_errors=True)
    problems = reobf(READABLE, stubs, CLASSES)
    if problems:
        sys.exit("\n".join(problems))
    print("classes compiled:", len(files_in(CLASSES, ".class")))


def pack():
    """classes/ and resources/ -> dist/."""
    os.makedirs(os.path.dirname(JAR), exist_ok=True)
    with zipfile.ZipFile(JAR, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("META-INF/MANIFEST.MF", MANIFEST)
        for base in (os.path.join(HERE, "resources"), CLASSES):
            for path in files_in(base):
                name = os.path.relpath(path, base).replace(os.sep, "/")
                if name != "META-INF/MANIFEST.MF":
                    z.write(path, name)
    print("jar:", JAR, os.path.getsize(JAR), "bytes")


def compare(installed):
    """Prints how the new jar's classes, fields and methods differ from the installed jar's."""
    ns = {"__file__": os.path.join(HERE, "gen_stubs.py")}
    src = open(os.path.join(HERE, "gen_stubs.py"), encoding="utf8").read()
    exec(src[:src.index("# ---------------------------------------------------------------- real class index")], ns)

    def members(data):
        c = ns["parse"](data)
        return ({(f["name"], f["desc"]) for f in c["fields"] if not f["name"].startswith("val$")},
                {(m["name"], m["desc"]) for m in c["methods"] if not m["name"].startswith("lambda$")})

    a, b = zipfile.ZipFile(installed), zipfile.ZipFile(JAR)
    old = {n for n in a.namelist() if n.endswith(".class")}
    new = {n for n in b.namelist() if n.endswith(".class")}
    print("compared with the installed jar: new classes", sorted(new - old), "| gone", sorted(old - new))
    changed = [n for n in sorted(old & new) if members(a.read(n)) != members(b.read(n))]
    print("classes with changed fields or methods:", changed or "none")


if "--stubs" in sys.argv:
    code, out = run(sys.executable, os.path.join(HERE, "gen_stubs.py"))
    if code:
        sys.exit(out)
    print(out.strip().splitlines()[-1])
compile_java()
pack()
if installed_jar():
    compare(installed_jar())
