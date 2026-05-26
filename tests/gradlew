#!/usr/bin/env sh
###############################################################################
# Gradle start up script for UN*X
###############################################################################

set -e
APP_NAME=Gradle
APP_BASE_NAME=`basename "$0"`
CLASSPATH=""
APP_VERSION=8.6.4

if [ -z "$JAVA_HOME" ]; then
  JAVA_EXEC=java
else
  JAVA_EXEC="$JAVA_HOME/bin/java"
fi

if [ ! -x "$JAVA_EXEC" ]; then
  echo "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH."
  exit 1
fi

DEFAULT_JVM_OPTS=''

CLASSPATH="$APP_BASE_NAME.jar"

exec "$JAVA_EXEC" $DEFAULT_JVM_OPTS -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
