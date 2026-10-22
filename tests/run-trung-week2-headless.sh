#!/usr/bin/env bash
set -euo pipefail
: "${JAVA_HOME:?Set JDK 21}"
: "${JAVAFX_LIB:?Set JavaFX 21 Linux jars}"
: "${MONOCLE_JAR:?Set Monocle 21 jar}"
cd "$(dirname "$0")/.."
bash tests/run-trung-headless.sh
root=$PWD
run_dir=$(mktemp -d "$root/build/trung-week2-XXXXXX")
mkdir -p "$run_dir/classes"
exec > >(tee "$run_dir/verification.log") 2>&1
"$JAVA_HOME/bin/java" -version
"$JAVA_HOME/bin/javac" -encoding UTF-8 --module-path "$JAVAFX_LIB" \
    --add-modules javafx.controls,javafx.swing -d "$run_dir/classes" src/*.java tests/*.java
for test_class in ReceiptOcrWeek1Test OcrContractCompileTest ReceiptOcrLayoutTest ReceiptOcrPhotoTest ReceiptOcrCategoryTest QuyenWeek1ContractTest DaiOcrSummaryTest; do
    "$JAVA_HOME/bin/java" -cp "$run_dir/classes" "$test_class"
done
timeout 90s "$JAVA_HOME/bin/java" -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw \
    --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.swing \
    --add-exports javafx.graphics/com.sun.glass.ui=ALL-UNNAMED \
    --add-exports javafx.graphics/com.sun.javafx.util=ALL-UNNAMED \
    --add-exports javafx.graphics/com.sun.javafx.tk=ALL-UNNAMED \
    --add-exports javafx.graphics/com.sun.javafx.tk.quantum=ALL-UNNAMED \
    --add-exports javafx.base/com.sun.javafx.logging=ALL-UNNAMED \
    --add-opens javafx.graphics/com.sun.glass.ui=ALL-UNNAMED \
    -cp "$run_dir/classes:$MONOCLE_JAR" TrungWeek2OcrUiTest
printf 'Evidence: %s\n' "$run_dir"
