#!/usr/bin/env bash
# HUMAN ONLY: free a stale claim. Usage: ./scripts/release.sh T-005
source "$(dirname "$0")/lib.sh"
ID="${1:?task id}"; drop "$ID"
for l in $(field "$(card "$ID")" locks | tr -d '[],'); do drop "lock-$l"; done
echo "Released $ID. Work in progress, if any, is still on branch task/$ID."
