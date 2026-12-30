#!/usr/bin/env python3
"""Parsea un volcado de uiautomator y lista los elementos con texto / content-desc
y el centro de sus coordenadas. Uso:
    python3 ui_icons.py /ruta/ui.xml
"""
import re
import sys
import xml.etree.ElementTree as ET


def center(bounds):
    m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds or "")
    if not m:
        return None
    x1, y1, x2, y2 = map(int, m.groups())
    return (x1 + x2) // 2, (y1 + y2) // 2, (x2 - x1), (y2 - y1)


def main(path):
    tree = ET.parse(path)
    rows = []
    for n in tree.iter("node"):
        label = (n.get("text") or "").strip()
        desc = (n.get("content-desc") or "").strip()
        name = label or desc
        if not name:
            continue
        c = center(n.get("bounds"))
        if not c:
            continue
        cx, cy, w, h = c
        rows.append((cy, cx, name, w, h, n.get("class", "").split(".")[-1],
                     n.get("resource-id", "").split("/")[-1]))
    rows.sort()
    print(f"{'Y':>5} {'X':>5} {'w':>4} {'h':>4}  {'clase':<16} nombre")
    print("-" * 70)
    for cy, cx, name, w, h, cls, rid in rows:
        print(f"{cy:>5} {cx:>5} {w:>4} {h:>4}  {cls:<16} {name}")


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "ui.xml")
