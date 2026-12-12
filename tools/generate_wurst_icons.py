#!/usr/bin/env python3
"""Render the Wurst vector mark to legacy mipmap PNGs (ImageMagick 6+ required)."""
import re
import subprocess
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "TurtleLauncher/src/main/res"
ANDROID = "{http://schemas.android.com/apk/res/android}"
DENSITIES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}


def mvg(path, scale=1):
    """Translate Android's explicitly spaced M/L/H/V/Z path into ImageMagick MVG."""
    tokens = re.findall(r"[A-Za-z]|-?\d+(?:\.\d+)?", path)
    command = None
    result = []
    i = 0
    while i < len(tokens):
        if tokens[i].isalpha():
            command = tokens[i]
            i += 1
            if command.upper() == "Z":
                result.append("Z")
                continue
        if command.upper() in ("M", "L"):
            result.extend([command, f"{float(tokens[i]) * scale:g},{float(tokens[i + 1]) * scale:g}"])
            i += 2
        elif command.upper() in ("H", "V"):
            result.extend([command, f"{float(tokens[i]) * scale:g}"])
            i += 1
        else:
            raise ValueError(f"Unsupported command: {command}")
    return " ".join(result)


def drawing(name, scale=1):
    vector = ET.parse(ROOT / "drawable" / f"{name}.xml").getroot()
    result = []
    for path in vector.findall("path"):
        attrs = path.attrib
        result.extend(["-fill", ("none" if attrs.get(ANDROID + "fillColor", "none") == "#00000000" else attrs.get(ANDROID + "fillColor", "none")),
                       "-stroke", attrs.get(ANDROID + "strokeColor", "none"),
                       "-strokewidth", str(float(attrs.get(ANDROID + "strokeWidth", "0")) * scale),
                       "-draw", f'path "{mvg(attrs[ANDROID + "pathData"], scale)}"'])
    return result


def main():
    for density, size in DENSITIES.items():
        directory = ROOT / f"mipmap-{density}"
        for rounded in (False, True):
            # Render at 3x and downsample for antialiased legacy raster icons.
            work = 324
            command = ["convert", "-size", f"{work}x{work}", "xc:#111014"] + drawing("wurst_mark", 3)
            if rounded:
                with tempfile.TemporaryDirectory() as temp:
                    mask = Path(temp) / "mask.png"
                    subprocess.run(["convert", "-size", f"{work}x{work}", "xc:none",
                                    "-fill", "white", "-draw", f"circle {work // 2},{work // 2} {work // 2},0",
                                    str(mask)], check=True)
                    command.extend([str(mask), "-alpha", "off", "-compose", "CopyOpacity", "-composite"])
                    command.extend(["-resize", f"{size}x{size}", "-strip", "PNG32:" + str(directory / "ic_launcher_round.png")])
                    subprocess.run(command, check=True)
            else:
                command.extend(["-resize", f"{size}x{size}", "-strip", "PNG32:" + str(directory / "ic_launcher.png")])
                subprocess.run(command, check=True)


if __name__ == "__main__":
    main()
