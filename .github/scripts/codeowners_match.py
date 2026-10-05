#!/usr/bin/env python3
"""Resolve CODEOWNERS owners for a list of changed files.

GitHub will not do this for us: code owners only run on private repos with a
paid plan, so on this repo the CODEOWNERS file routes nothing by itself. The
request-reviewers workflow uses this script to do the matching and then asks
the API to add the reviewers.

Reads paths on stdin (one per line), prints the union of matching owners
(one handle per line, without the leading @).

GitHub's rules, which this reproduces:
  - a pattern starting with / is anchored to the repository root
  - a pattern ending with / matches everything inside that directory
  - * matches within one path segment; ** matches across segments
  - the LAST matching pattern wins, not the most specific one
"""

import re
import sys
from pathlib import Path

CODEOWNERS = Path(__file__).resolve().parents[1] / "CODEOWNERS"


def to_regex(pattern: str) -> re.Pattern:
    anchored = pattern.startswith("/")
    body = pattern.lstrip("/")
    dir_only = body.endswith("/")
    if dir_only:
        body = body[:-1]

    out, i = [], 0
    while i < len(body):
        if body.startswith("**", i):
            out.append(".*")
            i += 2
            if i < len(body) and body[i] == "/":
                i += 1  # '**/' swallows its own separator
            continue
        c = body[i]
        if c == "*":
            out.append("[^/]*")
        elif c == "?":
            out.append("[^/]")
        else:
            out.append(re.escape(c))
        i += 1

    prefix = "^" if anchored else "^(?:.*/)?"
    return re.compile(prefix + "".join(out) + "(?:/.*)?$")


def load_rules():
    rules = []
    for line in CODEOWNERS.read_text(encoding="utf-8").splitlines():
        line = line.split("#", 1)[0].strip()
        if not line:
            continue
        parts = line.split()
        if len(parts) < 2:
            continue
        rules.append((to_regex(parts[0]), parts[1:]))
    return rules


def main() -> int:
    rules = load_rules()
    owners = set()
    for raw in sys.stdin:
        path = raw.strip()
        if not path:
            continue
        winner = None
        for regex, handles in rules:  # last match wins
            if regex.match(path):
                winner = handles
        if winner:
            owners.update(h.lstrip("@") for h in winner)
    for owner in sorted(owners):
        print(owner)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
