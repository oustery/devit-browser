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
  tail_output=$(tail -n 60 "$log")
  summary=$(printf '%s\n%s\n' "$errors" "$tail_output" | awk '!seen[$0]++' | sed -e 's/%/%25/g' -e 's/\r/%0D/g' -e ':a;N;$!ba;s/\n/%0A/g')
  printf '::error::%s\n' "$summary"
fi
exit "$status"
