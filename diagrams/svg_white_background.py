"""Add an opaque white canvas to exported PlantUML SVGs, preserving their content."""

import argparse
from pathlib import Path
import re
import xml.etree.ElementTree as ET


def add_background(path: Path) -> bool:
    source = path.read_text(encoding="utf-8")
    root = ET.fromstring(source)
    if root.tag != "{http://www.w3.org/2000/svg}svg":
        raise ValueError(f"{path}: expected an SVG document")
    labels = ["".join(element.itertext()) for element in root.iter()
              if element.tag == "{http://www.w3.org/2000/svg}text"]
    if any("Syntax Error?" in label for label in labels):
        raise ValueError(
            f"{path}: PlantUML rendered a syntax error, not a diagram. "
            "Use plantuml.cfg as the PlantUML configuration; "
            "run this Python script separately after successful SVG export."
        )
    if any(child.get("id") == "diagram-background" for child in root):
        return False
    # PlantUML exports a viewBox; cover it in SVG coordinates, without CSS.
    x, y, width, height = map(float, root.attrib["viewBox"].split())
    rectangle = (
        f'<rect id="diagram-background" x="{x:g}" y="{y:g}" '
        f'width="{width:g}" height="{height:g}" '
        'fill="#FFFFFF" stroke="none" pointer-events="none"/>'
    )
    opening = re.search(r"<svg\b[^>]*>", source)
    if opening is None:
        raise ValueError(f"{path}: SVG opening tag not found")
    updated = source[:opening.end()] + rectangle + source[opening.end():]
    ET.fromstring(updated)  # Validate before replacing the original file.
    path.write_text(updated, encoding="utf-8")
    return True


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("files", nargs="*", type=Path)
    args = parser.parse_args()
    paths = args.files or sorted(Path(__file__).parent.glob("*.svg"))
    for path in paths:
        changed = add_background(path)
        print(f"{'Updated' if changed else 'Already white'}: {path}")


if __name__ == "__main__":
    main()
