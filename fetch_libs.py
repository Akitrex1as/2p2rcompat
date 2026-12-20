"""Downloads the libraries listed in libs.txt to lib/ and checks each against its SHA-1.
build.py and gen_stubs.py call this themselves; files already there are kept."""
import hashlib, os, sys, urllib.request

from settings import HERE, LIB


def listed():
    """[(name, sha1, address, section)] from libs.txt; section: "" for the class path, "names" or "stubs"."""
    out, section = [], ""
    for line in open(os.path.join(HERE, "libs.txt"), encoding="utf8"):
        line = line.strip()
        if line in ("names", "stubs"):
            section = line
        elif line and not line.startswith("#"):
            out.append((*line.split(), section))
    return out


def fetch(with_stubs=False):
    """Makes sure the libraries are there; returns the class path."""
    os.makedirs(LIB, exist_ok=True)
    path = []
    for name, sha1, url, section in listed():
        target = os.path.join(LIB, name)
        if not section:
            path.append(target)
        if os.path.isfile(target) or section == "stubs" and not with_stubs:
            continue
        print("downloading", name, flush=True)
        request = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
        data = urllib.request.urlopen(request, timeout=120).read()
        if hashlib.sha1(data).hexdigest() != sha1:
            sys.exit("%s: the wrong file was downloaded (SHA-1 differs): %s" % (name, url))
        with open(target, "wb") as f:
            f.write(data)
    return path


if __name__ == "__main__":
    print(len(fetch(True)), "libraries in lib/")
