#!/bin/bash

# helper script to run gradle with the correct java_home on macos
# this automatically detects homebrew openjdk installation

if [ -z "$JAVA_HOME" ]; then
    if [ -d "/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home" ]; then
        export JAVA_HOME="/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home"
    elif [ -d "/usr/local/opt/openjdk/libexec/openjdk.jdk/Contents/Home" ]; then
        export JAVA_HOME="/usr/local/opt/openjdk/libexec/openjdk.jdk/Contents/Home"
    else
        echo "Error: Could not find Java installation"
        echo "Please install Java 25 using: brew install openjdk"
        exit 1
    fi
fi

# run gradle with the detected java_home
./gradlew "$@"
