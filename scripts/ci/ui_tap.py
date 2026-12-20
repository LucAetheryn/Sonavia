#!/usr/bin/env python3
"""Ketuk elemen layar berdasarkan teks atau content-desc memakai uiautomator (untuk CI)."""
import re
import subprocess
import sys
import xml.etree.ElementTree as ET


def adb(*args):
    try:
        return subprocess.run(["adb", *args], capture_output=True, text=True, timeout=30).stdout
    except subprocess.TimeoutExpired:
        return ""


def dump(path="/tmp/ui.xml"):
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    adb("pull", "/sdcard/ui.xml", path)
    return path


def find(root, labels):
    for node in root.iter("node"):
        text = (node.get("text") or "").strip()
        desc = (node.get("content-desc") or "").strip()
        for label in labels:
            if text == label or desc == label:
                m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.get("bounds") or "")
                if m:
                    x1, y1, x2, y2 = map(int, m.groups())
                    return (x1 + x2) // 2, (y1 + y2) // 2, label
    return None


def main():
    labels = sys.argv[1:]
    try:
        root = ET.parse(dump()).getroot()
    except Exception as exc:  # layar sedang berganti, dump gagal
        print(f"dump gagal: {exc}")
        return 1
    hit = find(root, labels)
    if not hit:
        print(f"tidak ditemukan: {labels}")
        return 1
    x, y, label = hit
    adb("shell", "input", "tap", str(x), str(y))
    print(f"ketuk '{label}' di {x},{y}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
