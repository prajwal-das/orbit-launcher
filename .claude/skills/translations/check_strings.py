#!/usr/bin/env python3
"""Audit translations against app/src/main/res/values/strings.xml.

Reports, per locale: missing keys, keys that no longer exist in English, and
format-marker mismatches (%1$s, %d ...) which crash or garble at runtime. Also
checks locales_config.xml lists every values-* directory.

Exit status is 1 only for format mismatches / unknown keys / bad XML / unlisted
locales; missing keys are normal (translations lag) and are just reported.
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

RES = Path(__file__).resolve().parents[3] / "app/src/main/res"
FMT = re.compile(r"%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[a-zA-Z]")


def load(path):
    out = {}
    for el in ET.parse(path).getroot():
        if el.get("translatable") == "false":
            continue
        if el.tag == "string":
            out[el.get("name")] = ["".join(el.itertext())]
        elif el.tag == "plurals":
            for item in el:
                out[f'{el.get("name")}[{item.get("quantity")}]'] = ["".join(item.itertext())]
    return out


def markers(text):
    return sorted(FMT.findall(text[0]))


def main():
    base = load(RES / "values/strings.xml")
    base_plural_roots = {k.split("[")[0] for k in base if "[" in k}
    failed = False
    locales = sorted(p.parent.name for p in RES.glob("values-*/strings.xml"))
    for loc in locales:
        try:
            tr = load(RES / loc / "strings.xml")
        except ET.ParseError as e:
            print(f"{loc}: INVALID XML: {e}")
            failed = True
            continue
        missing = [k for k in base if k not in tr and "[" not in k]
        # plural quantities legitimately differ per language; only flag whole plurals missing
        missing += sorted({k.split("[")[0] for k in base if "[" in k} - {k.split("[")[0] for k in tr if "[" in k})
        extra = [k for k in tr if k not in base and k.split("[")[0] not in base_plural_roots]
        bad = [k for k in tr if k in base and markers(tr[k]) != markers(base[k])]
        print(f"{loc}: {len(tr)} strings, {len(missing)} missing, {len(extra)} unknown, {len(bad)} format mismatch")
        for k in missing:
            print(f"    missing  {k}")
        for k in extra:
            print(f"    UNKNOWN  {k}")
            failed = True
        for k in bad:
            print(f"    FORMAT   {k}: en={markers(base[k])} {loc}={markers(tr[k])}")
            failed = True
    cfg = (RES / "xml/locales_config.xml").read_text()
    declared = set(re.findall(r'android:name="([^"]+)"', cfg))
    for loc in locales:
        tag = loc.removeprefix("values-").replace("-r", "-")
        if tag not in declared:
            print(f"locales_config.xml is missing {tag} (language picker will not offer it)")
            failed = True
    sys.exit(1 if failed else 0)


main()
