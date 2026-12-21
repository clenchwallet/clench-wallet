# SQLCipher encrypted-database upgrade fixture

This is a test-only source overlay, not an application feature or a real-wallet
backup/import path. The harness builds pinned producer commit
`3a96b6da8bcbd33d1ecc56cf9d49e1d66cd98609` with SQLCipher 4.15.0 and the exact
clean candidate HEAD with 4.22.0. It changes only instrumentation source in
separate worktrees, retains strict dependency verification and existing locks,
and gives both APK pairs a newly generated disposable debug certificate.

Both exact source commits must descend from pinned base
`ab00e8e56c006dc3dc872fc7ab2efc6db6b3cff3`. The producer is a reviewed
development snapshot and need not itself be an ancestor of the consumer: the
protected branch uses squash merges. Its full commit pin, version/lock checks,
and rejection of source-substitution metadata remain mandatory.

Run only on a new dedicated emulator with neither Clench debug package installed:

```bash
ADB_SERIAL=emulator-5554 CLENCH_SQLCIPHER_UPGRADE_DISPOSABLE=YES \
  python3 -B scripts/verification/run-sqlcipher-upgrade.py
```

The writer creates a private, encrypted Room fixture using a public synthetic
key. It records a committed main-database row and a second committed WAL row,
then freezes a DB/WAL snapshot while a later update is uncommitted. That update
is rolled back after the snapshot; this is crash-style snapshot recovery, not
a claim of killing a production process at a precisely measured instruction.

After `adb install -r`, the new reader first opens the original writer database
directly. It then restores the frozen fixture snapshot into the same dedicated
test database, rejects wrong-key/corrupt copies without mutation, validates Room
schema and committed rows, and checkpoints. A separate instrumented process
reopens and revalidates. Candidate runtime must report SQLCipher 4.22.0 and
SQLite 3.55.0. No public broadcast, real wallet/key, release credential, schema
destructive-migration fallback, or dependency-verification exception is used.

Evidence goes under `build/reports/sqlcipher-inplace-upgrade`: source IDs,
fixture/APK/certificate hashes, three actual instrumentation results and build
logs. Skipped, incomplete, wrong-class and failed executions are rejected by
the result parser; four parser and two source-history tests run without an emulator. Owned app
packages are removed after the device phase. Isolated build worktrees are
retained for diagnosis and disappear with the hosted runner; their disposable
debug keystore is never uploaded in the evidence artifact.

Compilation alone is not upgrade evidence. The Android v4.22.0 tag pins SQLCipher core
`9c847bda1c2a24f1fdec634399529253163766fc`, whose SQLite VERSION is 3.55.0.
The fixture must confirm those version expectations at runtime; matching versions
do not independently reproduce or authenticate the vendor's native binaries.

## Room schema 14 consumer

The pinned SQLCipher4.15 writer stays at Room13. The exact current consumer
uses Room14 and the production `MIGRATION_13_14`. The harness renders only this
explicit migration-list marker into the test-only overlay, recording each
rendered overlay digest and schema version. Unknown schema versions fail closed
until reviewed. Surviving frozen metadata is asserted across the original/WAL
upgrade and process restart as well as wallet rows. This does not replace the
separate all-route/interruption/offline-import Room regression tests.
