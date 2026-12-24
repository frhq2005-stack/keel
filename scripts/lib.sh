# shared helpers (sourced, not run)
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
field() { sed -n "s/^$2: *//p" "$1" | head -n1; }          # field <card> <key>
card()  { ls tasks/"$1"-*.md 2>/dev/null | head -n1; }
claimed() { git ls-remote --exit-code origin "refs/heads/claim/$1" >/dev/null 2>&1; }
# Atomic: succeeds only if the remote ref does not exist yet.
take() { # take <name> <agent>
  local sha
  sha=$(git commit-tree "$(git rev-parse 'HEAD^{tree}')" -m "claim $1 by $2 $(date -u +%FT%TZ) $RANDOM$$")
  git push -q --force-with-lease="refs/heads/claim/$1:" origin "$sha:refs/heads/claim/$1" 2>/dev/null
}
drop() { git push -q origin ":refs/heads/claim/$1" 2>/dev/null || true; }
owner() { # owner <name> -> agent id, or empty
  git fetch -q origin "refs/heads/claim/$1" 2>/dev/null || return 0
  git log -1 --format=%s FETCH_HEAD | awk '{print $4}'
}
deps_done() {
  local d f
  for d in $(field "$1" deps | tr -d '[],'); do
    f=$(card "$d"); [ -n "$f" ] && [ "$(field "$f" status)" = done ] || return 1
  done
}
