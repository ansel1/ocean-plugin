#!/usr/bin/env python3
"""Generate every copy of the Ocean TextMate grammar from the authoritative
textmate/ocean.tmLanguage.json.

Edit only textmate/ocean.tmLanguage.json, then run:

    python3 textmate/sync-grammar.py          # regenerate derived copies
    python3 textmate/sync-grammar.py --check  # fail if any copy is stale

Derived copies:
  textmate/Ocean.tmLanguage                       plist (TextMate, Sublime Text, bat, git-delta)
  textmate/Ocean.tmbundle/Syntaxes/Ocean.tmLanguage  plist inside the TextMate bundle
  vscode/syntaxes/ocean.tmLanguage.json           VS Code loads it from inside the extension
"""
import json
import pathlib
import plistlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SOURCE = ROOT / "textmate" / "ocean.tmLanguage.json"
# TextMate identifies bundle items by UUID; keep it stable across regenerations.
UUID = "8D9A2F7E-1B44-4E8A-9C3D-5F1A7E2B9D00"
PLISTS = [
    ROOT / "textmate" / "Ocean.tmLanguage",
    ROOT / "textmate" / "Ocean.tmbundle" / "Syntaxes" / "Ocean.tmLanguage",
]
JSON_COPIES = [ROOT / "vscode" / "syntaxes" / "ocean.tmLanguage.json"]


def outputs():
    text = SOURCE.read_text(encoding="utf-8")
    grammar = json.loads(text)
    grammar.pop("$schema", None)
    grammar["uuid"] = UUID
    plist = plistlib.dumps(grammar, sort_keys=False)
    for path in PLISTS:
        yield path, plist
    for path in JSON_COPIES:
        yield path, text.encode("utf-8")


def main():
    check = "--check" in sys.argv[1:]
    stale = []
    for path, data in outputs():
        if path.exists() and path.read_bytes() == data:
            continue
        stale.append(path.relative_to(ROOT))
        if not check:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
    for path in stale:
        print(("stale: " if check else "wrote: ") + str(path))
    return 1 if check and stale else 0


if __name__ == "__main__":
    sys.exit(main())
