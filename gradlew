#!/usr/bin/env sh
set -e
if [ -x "$HOME/.gradle/wrapper/dists/gradle-9.5.1-all/3mo7ofu40rhxhyro6vr9xd6jp/gradle-9.5.1/bin/gradle" ]; then
  exec "$HOME/.gradle/wrapper/dists/gradle-9.5.1-all/3mo7ofu40rhxhyro6vr9xd6jp/gradle-9.5.1/bin/gradle" "$@"
fi
echo "Gradle 9.5.1 is not available in the local wrapper cache." >&2
exit 1

