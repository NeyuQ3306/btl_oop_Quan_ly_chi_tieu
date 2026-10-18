#!/usr/bin/env bash
# Linux-only repeatable UI verification; JavaFX and Monocle are supplied externally.
set -euo pipefail
: "${JAVA_HOME:?Set JAVA_HOME to JDK 21}"
: "${JAVAFX_LIB:?Set JAVAFX_LIB to JavaFX 21 Linux jars directory}"
: "${MONOCLE_JAR:?Set MONOCLE_JAR to the Monocle 21 jar}"
root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
mkdir -p build
run_dir=$(mktemp -d "$root/build/trung-headless-XXXXXX")
mkdir -p "$run_dir/classes" "$run_dir/data"
exec > >(tee "$run_dir/verification.log") 2>&1
printf 'UTC: %s\n' "$(date -u +%FT%TZ)"
"$JAVA_HOME/bin/java" -version
"$JAVA_HOME/bin/javac" -encoding UTF-8 --module-path "$JAVAFX_LIB" \
    --add-modules javafx.controls,javafx.swing -d "$run_dir/classes" \
    src/*.java tests/TrungUiLogicTest.java tests/TrungWeek1IntegrationTest.java \
    tests/DataLayerTest.java tests/TrungWeek1UiTest.java tests/TrungWeek1ReopenCheck.java tests/TrungWeek1RegressionTest.java
printf 'Source compilation: PASS (legacy excluded)\n'
cp categories.txt "$run_dir/data/categories.txt"
cp tests/fixtures/spendings-trung-demo.csv "$run_dir/data/fixture.csv"
cd "$run_dir/data"
for test_class in TrungUiLogicTest TrungWeek1IntegrationTest DataLayerTest; do
    "$JAVA_HOME/bin/java" -cp "$run_dir/classes" "$test_class"
done
timeout 90s "$JAVA_HOME/bin/java" \
    -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw \
    --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.swing \
    --add-exports javafx.graphics/com.sun.glass.ui=ALL-UNNAMED \
    --add-exports javafx.graphics/com.sun.javafx.util=ALL-UNNAMED \
    --add-exports javafx.graphics/com.sun.javafx.tk=ALL-UNNAMED \
    --add-exports javafx.graphics/com.sun.javafx.tk.quantum=ALL-UNNAMED \
    --add-exports javafx.base/com.sun.javafx.logging=ALL-UNNAMED \
    --add-opens javafx.graphics/com.sun.glass.ui=ALL-UNNAMED \
    -cp "$run_dir/classes:$MONOCLE_JAR" TrungWeek1UiTest
"$JAVA_HOME/bin/java" -cp "$run_dir/classes" TrungWeek1ReopenCheck
mkdir -p "$run_dir/regression"
cd "$run_dir/regression"
timeout 90s "$JAVA_HOME/bin/java" -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw \
    --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.swing \
    --add-exports javafx.graphics/com.sun.glass.ui=ALL-UNNAMED \
    --add-exports javafx.graphics/com.sun.javafx.util=ALL-UNNAMED \
    --add-exports javafx.graphics/com.sun.javafx.tk=ALL-UNNAMED \
    --add-exports javafx.graphics/com.sun.javafx.tk.quantum=ALL-UNNAMED \
    --add-exports javafx.base/com.sun.javafx.logging=ALL-UNNAMED \
    --add-opens javafx.graphics/com.sun.glass.ui=ALL-UNNAMED \
    -cp "$run_dir/classes:$MONOCLE_JAR" TrungWeek1RegressionTest
printf 'Artifacts: %s\n' "$run_dir"
