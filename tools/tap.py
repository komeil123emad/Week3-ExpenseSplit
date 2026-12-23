#!/usr/bin/env python3
"""Tap a UI element by its text via uiautomator dump."""
import re, subprocess, sys, time

def dump():
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"],
                   capture_output=True)
    out = subprocess.run(["adb", "shell", "cat", "/sdcard/ui.xml"],
                         capture_output=True, text=True).stdout
    return out

def find(text, exact=False):
    xml = dump()
    pat = re.compile(r'<node[^>]*?text="%s"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"'
                     % (re.escape(text),))
    for m in pat.finditer(xml):
        x1, y1, x2, y2 = map(int, m.groups())
        return (x1 + x2) // 2, (y1 + y2) // 2
    # also match resource-id or content-desc
    pat2 = re.compile(r'<node[^>]*?(?:resource-id|content-desc)="[^"]*%s[^"]*"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"'
                      % (re.escape(text),))
    for m in pat2.finditer(xml):
        x1, y1, x2, y2 = map(int, m.groups())
        return (x1 + x2) // 2, (y1 + y2) // 2
    return None

def tap(text, wait=1.2):
    for _ in range(6):
        pos = find(text)
        if pos:
            subprocess.run(["adb", "shell", "input", "tap", str(pos[0]), str(pos[1])])
            time.sleep(wait)
            return True
        time.sleep(0.8)
    print(f"NOT FOUND: {text}", file=sys.stderr)
    return False

def type_text(text):
    subprocess.run(["adb", "shell", "input", "text", text])
    time.sleep(0.6)

if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "tap":
        ok = tap(sys.argv[2], float(sys.argv[3]) if len(sys.argv) > 3 else 1.2)
        sys.exit(0 if ok else 1)
    elif cmd == "type":
        type_text(sys.argv[2])
    elif cmd == "find":
        print(find(sys.argv[2]))