#!/usr/bin/env python3
"""
Universal Enchants - Unlock All Incompatible Enchantments
Drop this script into config/universalenchants/ (or the modpack/config folder) and run it.
It recursively scans all *.json enchantment configs and sets "incompatible": [].
"""

import json
import os
import sys


def resolve_target_dir(base_dir: str) -> str:
    for sub in (os.path.join("config", "universalenchants"), "universalenchants"):
        candidate = os.path.join(base_dir, sub)
        if os.path.isdir(candidate):
            return candidate
    return base_dir


def main() -> int:
    base_dir = os.path.dirname(os.path.abspath(__file__))
    target_dir = resolve_target_dir(sys.argv[1] if len(sys.argv) > 1 else base_dir)
    print(f"Scanning: {target_dir}")

    scanned = 0
    updated = 0
    cleared = 0
    errors = 0

    for root, _, files in os.walk(target_dir):
        for fn in sorted(files):
            if not fn.endswith(".json"):
                continue
            fp = os.path.join(root, fn)
            scanned += 1
            try:
                with open(fp, "r", encoding="utf-8") as f:
                    data = json.load(f)
                if isinstance(data, dict) and isinstance(data.get("incompatible"), list):
                    count = len(data["incompatible"])
                    if count > 0:
                        data["incompatible"] = []
                        with open(fp, "w", encoding="utf-8", newline="\n") as f:
                            json.dump(data, f, indent=2, ensure_ascii=False)
                            f.write("\n")
                        updated += 1
                        cleared += count
                        rel = os.path.relpath(fp, target_dir)
                        print(f"  [UPDATED] {rel} (cleared {count})")
            except Exception as exc:
                errors += 1
                print(f"  [ERROR] {fp}: {exc}", file=sys.stderr)

    print(f"\nDone! Scanned: {scanned} files | Updated: {updated} files | Cleared entries: {cleared} | Errors: {errors}")
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
