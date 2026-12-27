#!/bin/sh
# Stable, shell-builtin dashboard marker check for the RUDRAJA emulator smoke test.
# Usage: sh scripts/assert-rudraja-dashboard.sh path/to/window.xml
set -eu

hierarchy_file=${1:-visual-output/window.xml}
if [ ! -s "$hierarchy_file" ]; then
  echo "Dashboard verification failed: UI hierarchy is missing or empty: $hierarchy_file" >&2
  exit 2
fi

hierarchy_upper=$(tr '[:lower:]' '[:upper:]' < "$hierarchy_file")
case "$hierarchy_upper" in
  *"COSMIC COMMAND CENTRE"*)
    echo "Dashboard marker verified: COSMIC COMMAND CENTRE"
    ;;
  *)
    echo "Dashboard verification failed: COSMIC COMMAND CENTRE marker not found." >&2
    echo "Captured UI hierarchy: $hierarchy_file" >&2
    exit 1
    ;;
esac
