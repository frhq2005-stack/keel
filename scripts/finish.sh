#!/usr/bin/env bash
# Usage: ./scripts/finish.sh <T-id> <agent-id> [blocked]
source "$(dirname "$0")/lib.sh"
ID="${1:?task id}"; AGENT="${2:?agent id}"; MODE="${3:-done}"
f=$(card "$ID")
[ "$(git branch --show-current)" = "task/$ID" ] || { echo "Not on task/$ID"; exit 1; }
[ "$(owner "$ID")" = "$AGENT" ] || { echo "You do not own $ID"; exit 1; }
result=$(sed -n '/^## Result/,$p' "$f" | tail -n +2)
[ -n "${result//[[:space:]]/}" ] || { echo "Fill '## Result' in $f first."; exit 1; }
needs_build() { [ "$(field "$f" build)" != no ]; }
if [ "$MODE" = done ] && needs_build; then ./scripts/verify.sh; fi

log="docs/memory/log/$(date -u +%F)-$ID-$AGENT.md"
printf '# %s %s (%s)\n%s\n' "$ID" "$AGENT" "$MODE" "$result" >"$log"
sed -i.bak "s/^status: .*/status: $MODE/" "$f" && rm -f "$f.bak"
git add -A && git commit -q -m "$ID: $MODE ($AGENT)"

if [ "$MODE" = blocked ]; then
  # keep unfinished code on the task branch; publish only notes to main
  git push -q --force origin "HEAD:refs/heads/task/$ID"
  git checkout -q main && git pull -q --rebase origin main
  git checkout -q "task/$ID" -- "$f" "$log" docs/memory/LESSONS.md
  git commit -q -m "$ID: blocked ($AGENT)"
fi

for try in 1 2 3; do
  git fetch -q origin main
  if ! git rebase -q origin/main; then
    git rebase --abort
    echo "Merge conflict with main. Run: git rebase origin/main, fix, then finish again."; exit 1
  fi
  if [ "$MODE" = done ] && needs_build; then ./scripts/verify.sh; fi
  if git push -q origin HEAD:main; then
    drop "$ID"
    for l in $(field "$f" locks | tr -d '[],'); do drop "lock-$l"; done
    [ "$MODE" = done ] && git push -q origin ":refs/heads/task/$ID" 2>/dev/null || true
    git checkout -q main && git pull -q --rebase origin main
    echo "$ID $MODE and pushed."; exit 0
  fi
done
echo "Could not push after 3 tries. Ask the human."; exit 1
