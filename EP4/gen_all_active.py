#!/usr/bin/env python3

import sys

m = int(sys.argv[1])

if not 1 <= m <= 1_000_000_000:
    sys.exit("Escolha 1 <= m <= 1000000000")

for i in range(1, m + 1):
    print(f"h 0 {m + 1} {2 * i}")

for i in range(1, m + 1):
    print(f"v {i} {2 * i - 1} {2 * i + 1}")
