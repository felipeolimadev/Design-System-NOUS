"""Reuse exact shader strings. Strip only JVM IDE language annotations."""
from hashlib import sha256
from pathlib import Path
import re
ROOT = Path(__file__).resolve().parent
source = ROOT.parents[1] / "backdrop/src/main/java/com/kyant/backdrop/Shaders.kt"
raw = source.read_bytes()
original = raw.decode("utf-8")
generated = re.sub(r'^import org\.intellij\.lang\.annotations\.Language\r?\n|^@Language\("AGSL"\)\r?\n', "", original, flags=re.M)
assert generated != original
assert re.findall(r'"""(.*?)"""', original, re.S) == re.findall(r'"""(.*?)"""', generated, re.S), "Shader literal changed"
out = ROOT / "build/generated/shaders/com/kyant/backdrop"
out.mkdir(parents=True, exist_ok=True)
(out / "Shaders.kt").write_bytes(generated.encode("utf-8"))
print("Original Shaders.kt SHA256:", sha256(raw).hexdigest())
