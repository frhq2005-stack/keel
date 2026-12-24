#!/usr/bin/env bash
source "$(dirname "$0")/lib.sh"
claims=$(git ls-remote origin 'refs/heads/claim/*' | sed 's#.*/claim/##')
for f in tasks/T-*.md; do
  id=$(field "$f" id); s=$(field "$f" status)
  grep -qx "$id" <<<"$claims" && s="claimed:$(owner "$id")"
  [ "$s" = done ] && continue
  printf '%-6s %-7s %-18s %s\n' "$id" "$(field "$f" tier)" "$s" "$(field "$f" title)"
done | head -n 15
