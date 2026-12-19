"""Copies src/ to src2/ with one change javac needs: in mixins, casts of `this` to the target type go through Object."""
import os, re, shutil

from settings import HERE

src, dst = os.path.join(HERE, "src"), os.path.join(HERE, "src2")
shutil.rmtree(dst, ignore_errors=True)
shutil.copytree(src, dst)
n = 0
for dp, dn, fn in os.walk(dst):
    for f in fn:
        if not f.endswith(".java"): continue
        p = os.path.join(dp, f)
        t = open(p, encoding="utf8").read()
        t2 = t
        if "@Mixin" in t:
            t2 = re.sub(r"\((?!Object\))([A-Z][\w.]*(?:<[^>]*>)?)\)this\b", r"(\1)(Object)this", t)
        if t2 != t:
            open(p, "w", encoding="utf8").write(t2); n += 1
print("виправлено файлів:", n)
