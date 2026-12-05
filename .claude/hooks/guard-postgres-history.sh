#!/usr/bin/env bash
# PreToolUse (Bash|Edit|Write): block destructive SQL and unsafe Spring config.
payload=$(cat)
HOOK_PAYLOAD="$payload" python3 -I - <<'PY'
import json, os, re, sys

def block(msg):
    print("Blocked by guard-postgres-history: " + msg, file=sys.stderr)
    sys.exit(2)

try:
    event = json.loads(os.environ["HOOK_PAYLOAD"])
    tool = event.get("tool_name", "")
    data = event.get("tool_input") or {}
    path = data.get("file_path") or ""
    incoming = "\n".join(data.get(k) or "" for k in ("command", "content", "new_string"))
except Exception as e:
    block(f"could not read the hook payload ({e}).")

destructive = re.search(r"\b(drop\s+(table|database)|truncate(\s+table)?\s+(only\s+)?(if\s+exists\s+)?[\w\"]|dropdb\b)", incoming, re.I)
if destructive and re.search(r"blackjack|game_record", incoming, re.I):
    block(f"destructive SQL ('{destructive.group(0).strip()}') targeting blackjack/game_record. "
          "Game history must not be destroyed; give the user the SQL to run themselves.")

config = re.compile(r"application[\w.-]*\.(ya?ml|properties)$")
is_config = bool(config.search(os.path.basename(path)))

# For config files, check the file as it would be after the change, so partial edits are seen.
result = incoming
if is_config and tool == "Edit":
    try:
        with open(path, encoding="utf-8") as f:
            current = f.read()
        count = -1 if data.get("replace_all") else 1
        result = current.replace(data.get("old_string") or "", data.get("new_string") or "", count)
    except OSError:
        pass

in_command = tool == "Bash" and re.search(r"application[\w.-]*\.(ya?ml|properties)|spring[.-]|SPRING_", incoming)
if is_config or in_command:
    if re.search(r"ddl[-_]?auto[\"']?\s*[:=]\s*[\"']?create(-drop)?(?![\w-])", result, re.I):
        block("ddl-auto set to create/create-drop would wipe game history. Use 'update', 'validate' or 'none'.")

if is_config and re.match(r"application\.(yml|properties)$", os.path.basename(path)):
    if re.search(r"^[^#\n]*username[ \t]*[:=][ \t]*blackjack_admin\b", result, re.M):
        fix = ("write it quoted: username: \"blackjack_admin\"" if path.endswith(".yml") else
               "quotes are literal in .properties, so use a placeholder such as ${DB_USERNAME} or move it to application.yml")
        block(f"unquoted blackjack admin username in {os.path.basename(path)}; {fix}.")
PY
status=$?
# Fail closed: any unexpected error also blocks.
[ "$status" -eq 0 ] && exit 0
exit 2
