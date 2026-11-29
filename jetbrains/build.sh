#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if [[ "${1:-}" == "--theme-only" ]]; then
  OUT_JAR="${2:-$SCRIPT_DIR/ocean-lang-theme-only.jar}"
  STAGE_DIR="$(mktemp -d)"
  trap 'rm -rf "$STAGE_DIR"' EXIT
  mkdir -p "$STAGE_DIR/META-INF" "$STAGE_DIR/themes"
  cp "$SCRIPT_DIR/src/main/resources/META-INF/theme-only-plugin.xml" "$STAGE_DIR/META-INF/plugin.xml"
  cp "$SCRIPT_DIR"/src/main/resources/themes/* "$STAGE_DIR/themes/"
  rm -f "$OUT_JAR"
  (cd "$STAGE_DIR" && zip -qr "$OUT_JAR" META-INF themes)
  echo "Built theme-only plugin: $OUT_JAR"
  exit 0
fi

if [[ -x "$SCRIPT_DIR/gradlew" ]]; then
  (cd "$SCRIPT_DIR" && ./gradlew buildPlugin)
  exit 0
fi

if command -v gradle >/dev/null 2>&1; then
  (cd "$SCRIPT_DIR" && gradle buildPlugin)
  exit 0
fi

cat >&2 <<'EOF'
Error: Gradle is not installed (required with JDK 21 to compile the full Ocean JetBrains plugin).
Install JDK 21 + Gradle and run:
  gradle buildPlugin

Or build the pure-resource themes-only JAR (no JDK required):
  ./build.sh --theme-only
EOF
exit 1
