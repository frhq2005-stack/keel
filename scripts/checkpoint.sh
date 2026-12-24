#!/usr/bin/env bash
# Save work in progress so another session (or a reset) can continue it.
source "$(dirname "$0")/lib.sh"
ID="${1:?task id}"
[ "$(git branch --show-current)" = "task/$ID" ] || { echo "Not on task/$ID"; exit 1; }
git add -A
git diff --cached --quiet || git commit -q -m "wip($ID): checkpoint"
git push -q --force-with-lease origin "HEAD:refs/heads/task/$ID" && echo "Saved task/$ID"
