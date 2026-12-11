"""Compare stored Android font-scale entries after effective-scale instrumentation."""
import math
import re
import sys


def parse_entry(entry):
    if not entry:
        return None
    match = re.fullmatch(r"font_scale=([0-9]+(?:\.[0-9]+)?)", entry)
    if not match:
        raise ValueError("Invalid font_scale entry")
    value = float(match[1])
    if not math.isfinite(value) or value <= 0:
        raise ValueError("Invalid font_scale value")
    return value


def restored(original, final):
    try:
        before, after = parse_entry(original), parse_entry(final)
    except ValueError:
        return False
    if before is not None:
        return original == final
    # The absent key represents the Android default (1.0). This storage
    # check is supplemental to the instrumentation's effective scale check.
    return after is None or after == 1.0


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit(2)
    raise SystemExit(0 if restored(sys.argv[1], sys.argv[2]) else 1)
