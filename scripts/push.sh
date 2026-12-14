#!/usr/bin/env sh
set -eu

script_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
repo_root=$(git -C "$script_dir/.." rev-parse --show-toplevel)

branch=$(git -C "$repo_root" symbolic-ref --quiet --short HEAD) || {
    printf '%s\n' 'Error: HEAD is detached. Switch to a branch before pushing.' >&2
    exit 1
}

if ! git -C "$repo_root" remote get-url origin >/dev/null 2>&1; then
    printf '%s\n' 'Error: the origin remote is not configured.' >&2
    exit 1
fi

printf 'Pushing branch %s to origin...\n' "$branch"
git -C "$repo_root" push --set-upstream origin "$branch"
