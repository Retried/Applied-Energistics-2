#!/usr/bin/env bash
# Prints the next version to release as GitHub Actions step outputs.
#
# The first release of a version_major.version_minor uses version_patch from gradle.properties. After that the patch
# number is one above the highest existing tag, unless gradle.properties asks for an even higher one.
# Prints release=false if nothing that ends up in the mod has changed since the last release.
set -euo pipefail

property() {
    sed -n "s/^$1=//p" gradle.properties | tr -d '[:space:]'
}

series="$(property version_major).$(property version_minor)"
patch="$(property version_patch)"

# Only consider plain releases, not alphas or betas
last_patch="$(git tag --list "forge/v${series}.*" | sed -nE 's/^.*\.([0-9]+)$/\1/p' | sort -n | tail -n 1)"

if [ -n "$last_patch" ]; then
    previous_tag="forge/v${series}.${last_patch}"
    if git diff --quiet "$previous_tag" HEAD -- src libs guidebook gradle build.gradle settings.gradle gradle.properties; then
        echo "Nothing to release since ${previous_tag}" >&2
        echo "release=false"
        exit 0
    fi
    if [ "$patch" -le "$last_patch" ]; then
        patch=$((last_patch + 1))
    fi
else
    previous_tag="$(git describe --tags --abbrev=0 --match 'forge/v*' HEAD)"
fi

echo "release=true"
echo "version=${series}.${patch}"
echo "tag=forge/v${series}.${patch}"
echo "previous_tag=${previous_tag}"
