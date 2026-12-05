#!/usr/bin/env bash
# PostToolUse (Edit|Write): compile the side of the stack that was just changed.
file=$(python3 -I -c 'import json,sys; print((json.load(sys.stdin).get("tool_input") or {}).get("file_path") or "")') || {
  echo "verify-stack-build: could not read the hook payload." >&2; exit 2; }
root="${CLAUDE_PROJECT_DIR:-$(cd "$(dirname "$0")/../.." && pwd)}"

run() { # directory, label, command...
  local dir=$1 label=$2 out; shift 2
  if ! out=$(cd "$dir" 2>&1 && "$@" 2>&1); then
    printf '%s failed after editing %s. Fix these errors:\n%s\n' "$label" "$file" "$(tail -n 60 <<<"$out")" >&2
    exit 2
  fi
}

case "$file" in
  "$root"/backend/*.java) run "$root/backend" "Backend compile" ./mvnw test-compile -q ;;
  "$root"/frontend/node_modules/*) ;;
  "$root"/frontend/*.ts | "$root"/frontend/*.html)
    run "$root/frontend" "Frontend build" npx ng build --configuration development ;;
esac
exit 0
