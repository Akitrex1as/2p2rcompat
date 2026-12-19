"""Where this computer keeps Java and the 2P2R game folder. Used by build.py, gen_stubs.py and tools/.

Nothing to set up in the usual case. If something is not found, create local.properties next to this file
(git ignores it):

  jdk=C:/Program Files/Java/jdk-25
  minecraft=C:/Users/me/AppData/Roaming/PrismLauncher/instances/2P2R/minecraft
"""
import glob, os, shutil, sys

sys.stdout.reconfigure(encoding="utf-8", errors="replace")  # the messages are Ukrainian, not every console is

HERE = os.path.dirname(os.path.abspath(__file__))
LIB = os.path.join(HERE, "lib")
MIN_JAVA = 25  # Cleanroom's own libraries are compiled for it


def _local():
    path, out = os.path.join(HERE, "local.properties"), {}
    if os.path.isfile(path):
        for line in open(path, encoding="utf8"):
            if "=" in line and not line.lstrip().startswith("#"):
                key, value = line.split("=", 1)
                out[key.strip()] = value.strip()
    return out


LOCAL = _local()


def javac():
    """The javac to compile with: local.properties, JAVA_HOME, then PATH."""
    exe = "javac.exe" if os.name == "nt" else "javac"
    for home in (LOCAL.get("jdk"), os.environ.get("JAVA_HOME")):
        if home and os.path.isfile(os.path.join(home, "bin", exe)):
            return os.path.join(home, "bin", exe)
    found = shutil.which("javac")
    if found:
        return found
    sys.exit("Не знайдено JDK %d. Встанови його (https://adoptium.net) або впиши шлях у local.properties: jdk=..." % MIN_JAVA)


def minecraft():
    """The game folder of an installed 2P2R (with mods/), or None."""
    path = LOCAL.get("minecraft")
    return path if path and os.path.isdir(os.path.join(path, "mods")) else None


def need_minecraft():
    path = minecraft()
    if not path:
        sys.exit("Для цього потрібна встановлена збірка 2P2R. Впиши її теку в local.properties: minecraft=...")
    return path


def installed_jar():
    """The 2P2Rcompat the game uses now, or None."""
    path = minecraft()
    jars = glob.glob(os.path.join(path, "mods", "2P2Rcompat-*.jar")) if path else []
    return jars[0] if jars else None
