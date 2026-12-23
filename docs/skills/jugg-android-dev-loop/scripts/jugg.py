#!/usr/bin/env python3
"""Disabled CLI entry point for the local compile-only edition."""
import sys

def main() -> None:
    print("Jugg CLI is disabled in the local compile-only edition.", file=sys.stderr)
    sys.exit(1)

if __name__ == "__main__":
    main()
