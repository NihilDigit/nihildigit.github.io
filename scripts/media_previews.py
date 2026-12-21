# /// script
# requires-python = ">=3.11"
# dependencies = ["pillow==12.2.0"]
# ///
from pathlib import Path
import sys

from PIL import Image

resources = Path("src/wasmJsMain/resources")
output = Path(sys.argv[1])
posters = [
    resources / "tongxing/posters/street.jpg",
    resources / "anvil/figures/qualitative.jpg",
]
for source in [*(resources / "media").rglob("*.avif"), *posters]:
    # Animated slides show their first frame until the user starts playback.
    with Image.open(source) as image:
        sizes = (800,) if source in posters else (900, 1440)
        for size in sizes:
            preview = image.copy()
            preview.thumbnail((size, size), Image.Resampling.LANCZOS)
            target = output / source.relative_to(resources).with_suffix(
                f".{size}.webp"
            )
            target.parent.mkdir(parents=True, exist_ok=True)
            preview.save(target, quality=85 if source in posters else 94)
