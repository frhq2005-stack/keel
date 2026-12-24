#!/usr/bin/env bash
# Usage: ./scripts/start.sh <agent-id> [--strong]
source "$(dirname "$0")/lib.sh"
AGENT="${1:?give an agent id, e.g. laptop-a}"; STRONG="${2:-}"
[ -z "$(git status --porcelain)" ] || { echo "Uncommitted changes. Run ./scripts/checkpoint.sh <T-id> first."; exit 1; }
git fetch -q --prune origin
git checkout -q main && git pull -q --rebase origin main

resume() { # continue a task this agent already owns
  local id=$1
  if git ls-remote --exit-code origin "refs/heads/task/$id" >/dev/null 2>&1; then
    git fetch -q origin "task/$id"; git checkout -q -B "task/$id" FETCH_HEAD
  else git checkout -q -B "task/$id"; fi
  echo "TASK $id -> $(card "$id")"
}

for f in tasks/T-*.md; do
  id=$(field "$f" id)
  [ "$(field "$f" status)" = todo ] && claimed "$id" && [ "$(owner "$id")" = "$AGENT" ] \
    && { echo "Resuming your unfinished task."; resume "$id"; exit 0; }
done

for f in tasks/T-*.md; do
  id=$(field "$f" id)
  [ "$(field "$f" status)" = todo ] || continue
  [ "$(field "$f" tier)" != strong ] || [ "$STRONG" = --strong ] || continue
  deps_done "$f" || continue
  take "$id" "$AGENT" || continue
  got=(); ok=1
  for l in $(field "$f" locks | tr -d '[],'); do
    if take "lock-$l" "$AGENT"; then got+=("lock-$l"); else ok=0; break; fi
  done
  if [ $ok = 0 ]; then for l in "${got[@]:-}"; do [ -n "$l" ] && drop "$l"; done; drop "$id"; continue; fi
  resume "$id"; exit 0
done
echo "No eligible task. Run ./scripts/status.sh and report to the human."
