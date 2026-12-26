"""Render PlantUML / Mermaid sources in docs/diagrams/src to SVG + PNG using kroki.io.

Usage:  python docs/diagrams/render_diagrams.py [name ...]
Requires: requests  (pip install requests)
"""
import io
import sys
import time
from pathlib import Path

import requests
from PIL import Image

ROOT = Path(__file__).resolve().parent
SRC = ROOT / "src"
SVG = ROOT / "svg"
PNG = ROOT / "png"
SVG.mkdir(exist_ok=True)
PNG.mkdir(exist_ok=True)


def render(kind: str, source: str, fmt: str) -> bytes:
    url = f"https://kroki.io/{kind}/{fmt}"
    last = None
    for attempt in range(4):
        try:
            r = requests.post(url, data=source.encode("utf-8"), headers={"Content-Type": "text/plain"}, timeout=90)
            if r.status_code == 200 and r.content:
                return r.content
            last = f"HTTP {r.status_code}: {r.text[:300]}"
        except Exception as e:  # noqa: BLE001
            last = str(e)
        time.sleep(2 + attempt * 2)
    raise RuntimeError(last)


def main() -> None:
    wanted = set(sys.argv[1:])
    failures: list[tuple[str, str]] = []
    for path in sorted(SRC.iterdir()):
        if path.suffix not in (".puml", ".mmd"):
            continue
        name = path.stem
        if wanted and name not in wanted:
            continue
        kind = "plantuml" if path.suffix == ".puml" else "mermaid"
        src = path.read_text(encoding="utf-8")
        try:
            for fmt, outdir in (("svg", SVG), ("png", PNG)):
                data = render(kind, src, fmt)
                target = outdir / f"{name}.{fmt}"
                if fmt == "png":
                    # Một số sơ đồ Mermaid trả về PNG nền trong suốt -> trộn lên nền trắng để in ấn
                    img = Image.open(io.BytesIO(data))
                    if img.mode in ("RGBA", "LA", "P"):
                        img = img.convert("RGBA")
                        canvas = Image.new("RGBA", img.size, (255, 255, 255, 255))
                        canvas.alpha_composite(img)
                        canvas.convert("RGB").save(target, "PNG")
                    else:
                        target.write_bytes(data)
                else:
                    target.write_bytes(data)
                print(f"  ok  {name}.{fmt}  ({len(data) // 1024} KB)")
        except Exception as exc:  # noqa: BLE001
            failures.append((name, str(exc)[:500]))
            print(f"  FAIL {name}: {str(exc)[:500]}")

    if failures:
        print(f"\n{len(failures)} diagram(s) failed.")
        sys.exit(1)


if __name__ == "__main__":
    main()
