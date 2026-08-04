#!/usr/bin/env sh

set -eu

PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
OUTPUT_DIR="$PROJECT_DIR/bin"

mkdir -p "$OUTPUT_DIR"
find "$OUTPUT_DIR" -type f -name '*.class' -delete

find "$PROJECT_DIR/VRM" -type f -name '*.java' -print0 \
    | xargs -0 javac -encoding UTF-8 -d "$OUTPUT_DIR"

echo "Build completata in $OUTPUT_DIR"
