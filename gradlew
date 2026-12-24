#!/bin/sh
# Gradle start up script for HexRiot (Android / termux environment)
# Workaround: default java.io.tmpdir does not exist on this device, so Gradle
# cannot extract its native library. We point tmpdir and GRADLE_USER_HOME to
# writable directories and disable the daemon.

APP_HOME=$(cd "$(dirname "$0")" && pwd) || exit 1

export _JAVA_OPTIONS="-Djava.io.tmpdir=$HOME/.gradle-tmp/sub${_JAVA_OPTIONS:+ ${_JAVA_OPTIONS}}"
export GRADLE_USER_HOME="$HOME/.gradle-home"

mkdir -p "$HOME/.gradle-tmp/sub" "$HOME/.gradle-home" 2>/dev/null

GRADLE_CMD="$HOME/gradle-8.14/bin/gradle"

if [ ! -x "$GRADLE_CMD" ] ; then
    echo "ERROR: Gradle installation not found at $GRADLE_CMD"
    exit 1
fi

exec "$GRADLE_CMD" --no-daemon "$@"
