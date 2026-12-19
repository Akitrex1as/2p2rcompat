"""Copies src/ to src2/ with the changes javac needs, because it compiles against stubs, not the real classes:
- @Override dropped (stubs only declare the members 2P2Rcompat calls);
- in mixins, casts of `this` to the target type go through Object, as mixin sources must.
"""
import os, re, shutil
HERE = os.path.dirname(os.path.abspath(__file__))
src, dst = os.path.join(HERE, "src"), os.path.join(HERE, "src2")
shutil.rmtree(dst, ignore_errors=True)
shutil.copytree(src, dst)
n = 0
for dp, dn, fn in os.walk(dst):
    for f in fn:
        if not f.endswith(".java"): continue
        p = os.path.join(dp, f)
        t = open(p, encoding="utf8").read()
        t2 = re.sub(r"^(\s*)@Override\s*$\n", "", t, flags=re.M)
        if "@Mixin" in t2:
            t2 = re.sub(r"\((?!Object\))([A-Z][\w.]*(?:<[^>]*>)?)\)this\b", r"(\1)(Object)this", t2)
        if t2 != t:
            open(p, "w", encoding="utf8").write(t2); n += 1
print("виправлено файлів:", n)
