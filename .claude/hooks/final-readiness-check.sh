#!/usr/bin/env bash
# Stop: run backend tests and the frontend build before finishing.
active=$(python3 -I -c 'import json,sys; print(json.load(sys.stdin).get("stop_hook_active") is True)') || active=False
[ "$active" = "True" ] && exit 0
root="${CLAUDE_PROJECT_DIR:-$(cd "$(dirname "$0")/../.." && pwd)}"
failed=0

run() { # directory, label, command...
  local dir=$1 label=$2 out; shift 2
  if ! out=$(cd "$dir" 2>&1 && "$@" 2>&1); then
    printf '%s failed. Fix this before finishing:\n%s\n' "$label" "$(tail -n 60 <<<"$out")" >&2
    failed=1
  fi
}

[ -f "$root/backend/pom.xml" ] && run "$root/backend" "Backend tests (is PostgreSQL running?)" ./mvnw test -q
[ -f "$root/frontend/angular.json" ] && run "$root/frontend" "Frontend build" npx ng build --configuration development

[ "$failed" -eq 0 ] || exit 2
exit 0
