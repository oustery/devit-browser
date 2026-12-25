#!/usr/bin/env bash
set -u

label="$1"
shift
log="${RUNNER_TEMP:-/tmp}/devsurf-gradle-$label.log"
./gradlew "$@" --no-daemon > "$log" 2>&1
status=$?
cat "$log"
if [ "$status" -ne 0 ]; then
  errors=$(grep -E '^e:|^error:|Error:|Warning:|Lint found|^FAILURE:|^\* What went wrong:|^> ' "$log" | head -n 80 || true)
  lint_errors=''
  if [ "$label" = lint ] && [ -f app/build/reports/lint-results-debug.xml ]; then
    lint_errors=$(python3 - <<'PY'
import xml.etree.ElementTree as ET
from pathlib import Path
report = Path('app/build/reports/lint-results-debug.xml')
seen = set()
for issue in ET.parse(report).getroot().findall('issue'):
    if issue.get('severity') not in ('Error', 'Fatal') or issue.get('id') in seen:
        continue
    seen.add(issue.get('id'))
    location = issue.find('location')
    print(issue.get('id'), issue.get('message'), (location.get('file') if location is not None else ''))
PY
)
  fi
  tail_output=$(tail -n 60 "$log")
  summary=$(printf '%s\n%s\n%s\n' "$lint_errors" "$errors" "$tail_output" | awk '!seen[$0]++' | sed -e 's/%/%25/g' -e 's/\r/%0D/g' -e ':a;N;$!ba;s/\n/%0A/g')
  printf '::error::%s\n' "$summary"
fi
exit "$status"
