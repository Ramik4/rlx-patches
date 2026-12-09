#!/usr/bin/env python3
"""Summarizes a Morphe CLI patching result (patch --result-file) for the Apps check workflow.

    rlx/scripts/patch_result.py <result.json>

Prints one Markdown table cell: the number of applied patches, or the failed patches with the first
line of their error (a fingerprint that no longer matches names the fingerprint). Exits with 1 when
patching failed or the result file is missing.
"""

import json
import sys


def cell(text):
    return text.replace("|", "\\|").replace("\n", " ")


def main():
    try:
        with open(sys.argv[1], encoding="utf-8") as file:
            result = json.load(file)
    except (OSError, ValueError) as error:
        print(cell(f"failed: no result ({error})"))
        return 1

    applied = len(result.get("appliedPatches", []))
    failed = result.get("failedPatches", [])
    if result.get("success") and not failed:
        print(f"{applied} patches applied")
        return 0

    lines = [f"{applied} applied, {len(failed)} failed:"]
    for patch in failed:
        error = (patch.get("error") or "").strip().splitlines()
        lines.append(f"<br>**{patch.get('name')}**: {error[0] if error else 'no error message'}")
    for step in result.get("stepResults", []):
        if not step.get("success") and step.get("error"):
            lines.append(f"<br>step {step.get('step')}: {step['error'].splitlines()[0]}")
    if result.get("failureReason"):
        lines.append(f"<br>{result['failureReason']}")
    print(cell(" ".join(lines)))
    return 1


if __name__ == "__main__":
    sys.exit(main())
