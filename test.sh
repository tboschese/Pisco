#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
mkdir -p build/tests
java --module jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d build/tests src/br/com/capi/tempo/Budget.java src/br/com/capi/tempo/Journal.java tests/BudgetTest.java tests/JournalTest.java src/br/com/capi/tempo/UsageTracker.java src/br/com/capi/tempo/Attention.java src/br/com/capi/tempo/Playback.java tests/UsageTrackerTest.java src/br/com/capi/tempo/Readers.java src/br/com/capi/tempo/Catalog.java tests/CatalogTest.java src/br/com/capi/tempo/Levels.java tests/LevelsTest.java
java -cp build/tests br.com.capi.tempo.BudgetTest
java -cp build/tests br.com.capi.tempo.CatalogTest
java -cp build/tests br.com.capi.tempo.JournalTest
java -cp build/tests br.com.capi.tempo.LevelsTest
node --check assets/app.js
node tests/PlanTest.cjs
node tests/BridgeTest.cjs
java -ea -cp build/tests br.com.capi.tempo.UsageTrackerTest
java --module jdk.compiler/com.sun.tools.javac.Main -cp build/tests -d build/tests tests/ReplayTest.java
java -ea -cp build/tests br.com.capi.tempo.ReplayTest
node tests/WorkspaceTest.cjs
