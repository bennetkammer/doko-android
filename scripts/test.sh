#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p .build/tests
javac -encoding UTF-8 -d .build/tests app/src/main/java/de/doko/score/Game.java \
    app/src/test/java/de/doko/score/GameTest.java
java -cp .build/tests de.doko.score.GameTest
