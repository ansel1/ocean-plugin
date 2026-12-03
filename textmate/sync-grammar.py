#!/usr/bin/env python3
"""Generate every copy of the Ocean TextMate grammar from the authoritative
textmate/ocean.tmLanguage.json.

Edit only textmate/ocean.tmLanguage.json, then run:

    python3 textmate/sync-grammar.py          # regenerate derived copies
    python3 textmate/sync-grammar.py --check  # fail if any copy is stale

Derived copies:
  textmate/Ocean.tmLanguage                          plist (TextMate, Sublime Text)
  textmate/Ocean.tmbundle/Syntaxes/Ocean.tmLanguage  plist inside the TextMate bundle
  textmate/Ocean.sublime-syntax                      Sublime Syntax YAML (bat, git-delta, Sublime Text)
  vscode/syntaxes/ocean.tmLanguage.json              VS Code loads it from inside the extension
"""
import json
import pathlib
import plistlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SOURCE = ROOT / "textmate" / "ocean.tmLanguage.json"
# TextMate identifies bundle items by UUID; keep it stable across regenerations.
UUID = "8D9A2F7E-1B44-4E8A-9C3D-5F1A7E2B9D00"
PLISTS = [
    ROOT / "textmate" / "Ocean.tmLanguage",
    ROOT / "textmate" / "Ocean.tmbundle" / "Syntaxes" / "Ocean.tmLanguage",
]
SUBLIME_SYNTAX = ROOT / "textmate" / "Ocean.sublime-syntax"
JSON_COPIES = [ROOT / "vscode" / "syntaxes" / "ocean.tmLanguage.json"]

_PLAIN_YAML_RE = re.compile(r"^[A-Za-z_][A-Za-z0-9_.\- ]*[A-Za-z0-9_.\-]$|^[A-Za-z_]$")
_YAML_KEYWORDS = {"true", "false", "null", "yes", "no", "on", "off"}


def _find_capturing_groups(pattern: str) -> list[tuple[int, int]]:
    """Return (start, end_exclusive) spans for every capturing group in pattern."""
    groups: list[tuple[int, int]] = []
    stack: list[tuple[int, int | None]] = []
    in_class = False
    class_start = False
    i = 0
    n = len(pattern)
    while i < n:
        ch = pattern[i]
        if ch == "\\":
            i += 2
            continue
        if in_class:
            if ch == "]" and not class_start:
                in_class = False
            class_start = False
            i += 1
            continue
        if ch == "[":
            in_class = True
            class_start = True
            if i + 1 < n and pattern[i + 1] == "^":
                i += 1
            i += 1
            continue
        if ch == "(":
            is_capturing = True
            if i + 1 < n and pattern[i + 1] == "?":
                # Named groups (?<name>...) or (?P<name>...) are capturing;
                # lookarounds (?<=...), (?<!...), (?:...), (?=...), (?!...), etc. are not.
                if pattern[i + 1 : i + 3] == "?<" and pattern[i + 3 : i + 4] not in ("=", "!"):
                    is_capturing = True
                elif pattern[i + 1 : i + 4] == "?P<":
                    is_capturing = True
                else:
                    is_capturing = False
            if is_capturing:
                idx = len(groups)
                groups.append((i, -1))
                stack.append((i, idx))
            else:
                stack.append((i, None))
            i += 1
            continue
        if ch == ")" and stack:
            start, idx = stack.pop()
            if idx is not None:
                groups[idx] = (start, i + 1)
            i += 1
            continue
        i += 1
    return groups


def _convert_captures(captures: dict) -> dict[int, str]:
    out: dict[int, str] = {}
    for k, v in captures.items():
        if "patterns" in v:
            raise ValueError(f"Unsupported nested patterns in capture {k!r}")
        if "name" in v:
            out[int(k)] = v["name"]
    return out


def _apply_captures(rule_out: dict, captures: dict | None, allow_scope_shorthand: bool = True) -> None:
    if not captures:
        return
    converted = _convert_captures(captures)
    if not converted:
        return
    if allow_scope_shorthand and list(converted.keys()) == [0] and "scope" not in rule_out:
        rule_out["scope"] = converted[0]
    else:
        rule_out["captures"] = converted


def _convert_rule(rule: dict) -> dict:
    if "include" in rule:
        target = rule["include"]
        if target == "$self":
            return {"include": "main"}
        if target.startswith("#"):
            return {"include": target[1:]}
        raise ValueError(f"Unsupported TextMate include target: {target!r}")

    if "begin" in rule:
        out: dict = {"match": rule["begin"]}
        _apply_captures(out, rule.get("beginCaptures"))
        push_ctx: list[dict] = []
        if "name" in rule:
            push_ctx.append({"meta_scope": rule["name"]})
        if "contentName" in rule:
            push_ctx.append({"meta_content_scope": rule["contentName"]})
        end_rule: dict = {"match": rule["end"]}
        _apply_captures(end_rule, rule.get("endCaptures"))
        end_rule["pop"] = True
        push_ctx.append(end_rule)
        for sub in rule.get("patterns", []):
            push_ctx.append(_convert_rule(sub))
        out["push"] = push_ctx
        return out

    if "match" in rule:
        caps = rule.get("captures") or {}
        pattern_keys = sorted(int(k) for k, v in caps.items() if "patterns" in v)
        if not pattern_keys:
            out = {"match": rule["match"]}
            if "name" in rule:
                out["scope"] = rule["name"]
            _apply_captures(out, caps)
            return out

        if len(pattern_keys) != 1 or "name" in rule:
            raise ValueError(f"Unsupported nested capture patterns in rule: {rule!r}")
        k = pattern_keys[0]
        groups = _find_capturing_groups(rule["match"])
        if k < 1 or k > len(groups):
            raise ValueError(f"Capture group {k} out of range for pattern: {rule['match']!r}")
        g_start, _ = groups[k - 1]
        prefix = rule["match"][:g_start]
        rest = rule["match"][g_start:]

        out = {"match": f"{prefix}(?={rest})"}
        before_caps = {int(idx): v["name"] for idx, v in caps.items() if int(idx) < k and "name" in v}
        if before_caps:
            out["captures"] = before_caps

        push_ctx = []
        after_keys = sorted(int(idx) for idx in caps if int(idx) > k)
        if after_keys:
            if after_keys != [k + 1] or "name" not in caps[str(k + 1)]:
                raise ValueError(f"Unsupported captures after nested capture {k}: {after_keys}")
            next_start, _ = groups[k]
            trailing_regex = rule["match"][next_start:]
            push_ctx.append({
                "match": trailing_regex,
                "scope": caps[str(k + 1)]["name"],
                "pop": True,
            })
        for sub in caps[str(k)]["patterns"]:
            push_ctx.append(_convert_rule(sub))
        push_ctx.append({"match": r"(?=\n|$)", "pop": True})
        out["push"] = push_ctx
        return out

    raise ValueError(f"Unsupported TextMate rule: {rule!r}")


def _yaml_scalar(value, *, force_single_quote: bool = False) -> str:
    if isinstance(value, bool):
        return "true" if value else "false"
    if isinstance(value, int):
        return str(value)
    if not isinstance(value, str):
        raise TypeError(f"Unsupported YAML scalar type: {type(value).__name__}")
    if not force_single_quote and _PLAIN_YAML_RE.match(value) and value.lower() not in _YAML_KEYWORDS:
        return value
    if all(0x20 <= ord(c) < 0x7F for c in value):
        return "'" + value.replace("'", "''") + "'"
    return json.dumps(value)


def _emit_rules(rules: list[dict], indent: int, lines: list[str]) -> None:
    pad = " " * indent
    inner_pad = " " * (indent + 2)
    for rule in rules:
        first = True
        for key, val in rule.items():
            prefix = f"{pad}- " if first else inner_pad
            first = False
            if key == "captures":
                lines.append(f"{prefix}captures:")
                for cap_idx in sorted(val):
                    lines.append(f"{inner_pad}  {cap_idx}: {_yaml_scalar(val[cap_idx])}")
            elif key == "push":
                lines.append(f"{prefix}push:")
                _emit_rules(val, indent + 4, lines)
            elif key == "match":
                lines.append(f"{prefix}match: {_yaml_scalar(val, force_single_quote=True)}")
            else:
                lines.append(f"{prefix}{key}: {_yaml_scalar(val)}")


def build_sublime_syntax(grammar: dict) -> bytes:
    lines = [
        "%YAML 1.2",
        "---",
        "# Generated from textmate/ocean.tmLanguage.json by textmate/sync-grammar.py — do not edit by hand.",
        f"name: {_yaml_scalar(grammar['name'])}",
        "file_extensions:",
    ]
    for ext in grammar.get("fileTypes", []):
        lines.append(f"  - {_yaml_scalar(ext)}")
    lines.append(f"scope: {_yaml_scalar(grammar['scopeName'])}")
    lines.append("")
    lines.append("contexts:")

    contexts: list[tuple[str, list[dict]]] = [
        ("main", [_convert_rule(r) for r in grammar.get("patterns", [])]),
    ]
    for name, entry in grammar.get("repository", {}).items():
        if "match" in entry or "begin" in entry:
            ctx_rules = [_convert_rule(entry)]
        else:
            ctx_rules = [_convert_rule(r) for r in entry.get("patterns", [])]
        contexts.append((name, ctx_rules))

    for i, (ctx_name, ctx_rules) in enumerate(contexts):
        if i > 0:
            lines.append("")
        lines.append(f"  {ctx_name}:")
        _emit_rules(ctx_rules, 4, lines)

    return ("\n".join(lines) + "\n").encode("utf-8")


def outputs():
    text = SOURCE.read_text(encoding="utf-8")
    grammar = json.loads(text)
    grammar.pop("$schema", None)
    sublime = build_sublime_syntax(grammar)
    grammar["uuid"] = UUID
    plist = plistlib.dumps(grammar, sort_keys=False)
    for path in PLISTS:
        yield path, plist
    yield SUBLIME_SYNTAX, sublime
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
