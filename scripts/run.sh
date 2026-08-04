#!/usr/bin/env sh

set -eu

PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)

"$PROJECT_DIR/scripts/build.sh"
java -cp "$PROJECT_DIR/bin:$PROJECT_DIR" VRM.main.Main
