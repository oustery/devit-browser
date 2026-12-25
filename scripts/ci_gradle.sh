#!/usr/bin/env bash
set -u

label="$1"
shift
log="${RUNNER_TEMP:-/tmp}/devsurf-gradle-$label.log"
./gradlew "$@" --no-daemon > "$log" 2>&1
status=$?
cat "$log"
if [ "$status" -ne 0 ]; then
  summary=$(tail -n 35 "$log" | sed -e 's/%/%25/g' -e 's/\r/%0D/g' -e ':a;N;$!ba;s/\n/%0A/g')
  printf '::error::%s\n' "$summary"
fi
exit "$status"
