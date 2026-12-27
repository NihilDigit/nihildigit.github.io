# /// script
# requires-python = ">=3.11"
# dependencies = ["pillow==12.2.0"]
# ///
from pathlib import Path
import sys

from PIL import Image

resources = Path("public")
output = Path(sys.argv[1]) if len(sys.argv) > 1 else resources
posters = [
    *(resources / "tongxing/posters").glob("*.jpg"),
    resources / "anvil/figures/qualitative.jpg",
    resources / "anvil/teaser-poster.jpg",
    resources / "media/about/outside-the-wall.jpg",
]
for source in [*(resources / "media").rglob("*.avif"), *posters]:
    if not source.exists():
        continue
    # Animated slides show their first frame until the user starts playback.
    with Image.open(source) as image:
        is_poster = source in posters
        sizes = (640, 800) if is_poster else (640, 1440)
        for size in sizes:
            preview = image.copy()
            preview.thumbnail((size, size), Image.Resampling.LANCZOS)
            target = output / source.relative_to(resources).with_suffix(
                f".{size}.webp"
            )
            target.parent.mkdir(parents=True, exist_ok=True)
            quality = 80 if size <= 640 else (85 if is_poster else 90)
            preview.save(target, quality=quality)
