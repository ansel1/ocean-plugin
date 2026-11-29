#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
HELIX_CONFIG_DIR="${HELIX_CONFIG_DIR:-$HOME/.config/helix}"
DRY_RUN=false
CONFIGURE=false

for arg in "$@"; do
  case "$arg" in
    --dry-run)
      DRY_RUN=true
      ;;
    --configure)
      CONFIGURE=true
      ;;
    -h|--help)
      echo "Usage: $0 [--dry-run] [--configure]"
      echo "  --dry-run    Show what would be installed without writing files"
      echo "  --configure  Append Ocean language/LSP/grammar config to $HELIX_CONFIG_DIR/languages.toml if missing"
      exit 0
      ;;
    *)
      echo "Unknown option: $arg" >&2
      exit 1
      ;;
  esac
done

THEMES_DEST="$HELIX_CONFIG_DIR/themes"
QUERIES_DEST="$HELIX_CONFIG_DIR/runtime/queries/ocean"
LANG_TOML="$HELIX_CONFIG_DIR/languages.toml"

if $DRY_RUN; then
  echo "[dry-run] Would copy themes  -> $THEMES_DEST/"
  echo "[dry-run] Would copy queries -> $QUERIES_DEST/"
  if $CONFIGURE; then
    echo "[dry-run] Would ensure Ocean language/LSP/grammar entries exist in $LANG_TOML"
  fi
  exit 0
fi

mkdir -p "$THEMES_DEST" "$QUERIES_DEST"
cp "$SCRIPT_DIR"/themes/*.toml "$THEMES_DEST/"
cp "$SCRIPT_DIR"/queries/ocean/*.scm "$QUERIES_DEST/"

echo "Installed Ocean themes to $THEMES_DEST"
echo "Installed Ocean queries to $QUERIES_DEST"

if $CONFIGURE; then
  touch "$LANG_TOML"
  if grep -q 'ocean-lsp' "$LANG_TOML"; then
    echo "$LANG_TOML already contains an ocean-lsp configuration; skipping append."
  else
    printf '\n' >> "$LANG_TOML"
    cat "$SCRIPT_DIR/languages.toml" >> "$LANG_TOML"
    echo "Appended Ocean language, LSP, and grammar configuration to $LANG_TOML"
  fi
else
  echo ""
  echo "Add the following to $LANG_TOML (or re-run with --configure):"
  echo ""
  cat "$SCRIPT_DIR/languages.toml"
fi

echo ""
echo "Next, fetch and build the Tree-sitter grammar for Helix:"
echo "  hx --grammar fetch && hx --grammar build && hx --health ocean"
