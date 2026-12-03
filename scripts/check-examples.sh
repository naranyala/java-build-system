#!/bin/sh
# Smoke-check the helper and standalone examples. Requires JDK 17+; Maven/Gradle are optional.
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
fail() { echo "FAIL: $*" >&2; exit 1; }
contains() { printf '%s' "$1" | grep -F -- "$2" >/dev/null || fail "expected output to contain: $2"; }

command -v java >/dev/null 2>&1 || fail "java not found on PATH"
command -v javac >/dev/null 2>&1 || fail "javac not found on PATH"

# Copies are intentional: each example remains independently runnable.
for copy in examples/*/build.java; do
    cmp -s build.java "$copy" || fail "$copy is stale; copy the root build.java into the example"
done

(cd examples/basic && output=$(java build.java run -- "two words") && contains "$output" "two words")
(cd examples/debugging && java build.java build >/dev/null)
(cd examples/cli && output=$(java build.java run --main 'Main$AlternateMain' -- hello) && contains "$output" "hello")
(cd examples/resource-app && java build.java verify >/dev/null && java build.java jar >/dev/null)
(cd examples/custom-output && java build.java build >/dev/null)
(cd examples/profile-build && java -Dbuild.profile=release build.java build >/dev/null)
(cd examples/test-options && java build.java test -- quick >/dev/null)

# Verify useful failure behavior and argument boundaries.
if (cd examples/basic && java build.java exec -- sh -c 'exit 23'); then
    fail "exec did not propagate a failing subprocess status"
else
    status=$?
    [ "$status" -eq 23 ] || fail "expected exec status 23, got $status"
fi
if (cd examples/basic && java build.java exec --); then fail "empty exec unexpectedly succeeded"; fi

# External-system examples are optional when the tools are unavailable.
if command -v mvn >/dev/null 2>&1; then (cd examples/external-maven && java build.java exec -- mvn -q package >/dev/null); else echo "SKIP: Maven example (mvn unavailable)"; fi
if command -v gradle >/dev/null 2>&1; then (cd examples/external-gradle && java build.java exec -- gradle -q build >/dev/null); else echo "SKIP: Gradle example (gradle unavailable)"; fi

echo "Smoke checks passed."
