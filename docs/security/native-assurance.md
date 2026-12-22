# Native dependency assurance

Status: native inventory and Rust applicability controls implemented; remaining
vendor provenance/C-coverage limits are explicit. **Not a native vulnerability clearance**.

Current release candidate: BDK 3.0.0-clench.2 retains the vendor Kotlin
wrapper and exact upstream source, and updates five Cargo dependencies.
The pinned evidence below now describes this candidate. For scope and
remaining matches see [the rebuild](native-bdk-rebuild.md) and
[the native review](native-cargo-dispositions.md).

Historical follow-up (2026-09-16): BDK's three JNI libraries are source-rebuilt under
the local `3.0.0-clench.1` coordinate with Rustls 0.23.45 and anyhow 1.0.103,
plus required compatible transitive updates. The actual replacement AAR and
JNI bytes are pinned, with original Kotlin bindings preserved. See
[the native rebuild](native-bdk-rebuild.md) and its checked-in input/output
evidence. Six remaining legacy WebPKI advisory IDs have newly reviewed,
short-lived source-call-path dispositions; new or changed inputs fail closed.
SQLCipher's published Android tag/submodule discrepancy and complete transitive
C coverage remain unresolved. No reproduction of the original vendor binaries
or whole-product clearance is claimed.

The Maven CycloneDX inventory remains useful for resolved Java/Kotlin coordinates,
but does not inventory source dependencies embedded in native binaries. Its zero
active advisory count must not be generalized to those dependencies.

## Repeatable identity check

From the repository root, with the normal supported SDK/JDK:

```bash
python3 -B scripts/native/prepare-bdk.py
./gradlew --no-daemon --dependency-verification=strict \
  -I scripts/verification/native-artifacts.init.gradle :app:exportNativeRuntimeArtifacts
python3 -B scripts/release/inventory-native-artifacts.py \
  --baseline docs/security/native-dependencies.json \
  --output build/reports/native-dependency-inventory.json
```

The locally generated Gradle manifest is the trusted resolution input; do not
substitute an externally supplied manifest. The scanner checks that its module
set matches the committed runtime lock, verifies resolved archive hashes against
Gradle's existing pins, and hashes native payloads without loading them. It scans
whole AAR/JAR files, including ABIs/platforms not necessarily packaged into the
APK. These records are **not** an APK entry manifest. ZIP parsing is bounded for
native payloads; normal Gradle strict verification precedes the scan.

Android CI runs finite regression tests, checks the native baseline and retains
the generated inventory. A changed native owner/archive/payload fails the check
until the baseline receives an explicit source/advisory review. A passing check
only establishes no drift from this baseline, whose gaps remain visible.

## Baseline and outstanding work

The machine-readable [baseline](native-dependencies.json) pins five owners,
their archive and native payload SHA-256 values, source evidence URLs/hashes, and
explicit incomplete review status:

- CameraX camera-core 1.6.1: image-processing and surface JNI libraries. The
  official release-note commit-range endpoint and CMake hash are recorded. It
  links external:libyuv. The matching superproject pins its exact Android and
  upstream revisions; source-bound commit queries found no matches, with C
  coverage limitations retained.
- AndroidX graphics-path 1.0.1: path JNI library. The official release-note
  commit-range endpoint and CMake source hash are recorded; no third-party link
  target is declared there. All twelve native source files and bundled math
  headers are pinned by Git blob and SHA-256; further advisory and vendor binary
  correspondence review remains open.
- JNA 5.19.1: jnidispatch updated for Android 16 KB page sizes. The Maven
  AAR matches the immutable upstream tag's distribution byte-for-byte. Its
  vendored libffi 3.4.4 includes the upstream JNA AArch64 CFI-label patch, so
  the tree is no longer claimed identical to unmodified libffi 3.4.4.
  Dated Maven/base-commit OSV queries returned no matches; incomplete native
  coverage and binary reproducibility limits remain. See
  [the scoped compatibility review](jna-16kb-compatibility.md).
- BDK Android 3.0.0-clench.2: locally source-built bdkffi, retaining the original
  3.0.0 Kotlin wrapper. The immutable vendor source and original lock are retained
  separately from the patched build lock. All three JNI output identities,
  toolchain inputs, ABI checks and build evidence are pinned. The lock contains
  198 registry candidates plus the local BDK root, including build/dev/conditional
  entries; this is not a claim that all are shipped. Legacy TLS, bundled
  SQLite and host-tool review limits remain.
- SQLCipher Android 4.22.0 candidate: the AAR and four JNI payloads are
  pinned. Version and source associations are described below. The previous
  4.17.0 migration and advisory evidence does not transfer to this update.

Source-tag association is not independent binary reproducibility. Do not call
an upstream advisory exploitable from Clench without checking affected version,
vendor patches, compiled options, application reachability and attack prerequisites.
Conversely, missing source/build evidence is not evidence that a package is safe.

SC-02 stays open until each owner has a pinned transitive source inventory,
dated authoritative advisory results and reviewed dispositions, and those inputs
are maintained by the release evidence pipeline. The current CI report supplements,
but does not replace or silently change, the signed release asset contract.

The [dated Cargo candidate review](native-cargo-review.md) records the patched
dependencies and remaining three legacy WebPKI advisory groups (six IDs).
Their exact expiring dispositions are not a blanket native clearance.

The [dated embedded C review](native-c-review.md) records the secp256k1 vendor
revision, an advisory component-mapping mismatch, SQLite build flags and entry
points, and the limits of the libffi/LibTomCrypt commit queries. These results
do not turn the unresolved source associations into a native clearance.

## Pre-sign release enforcement

The no-secrets `build_unsigned` job repeats the strict native identity check
and live Cargo query. Signing depends transitively on this job. Exact-ID
dispositions are now bound to the native artifact, lock, application source,
review evidence and live advisory contents, with at most 30-day expiry. Unknown
findings, stale reviews, changed inputs and lookup failures still block; raw
findings are always retained. These are not patched-version or binary-removal
claims. An upload with `always()` never converts a gate failure into success.
Four workflow mutation tests reject removing, skipping, ignoring or masking the
live gate. This is a supplement to the Maven SBOM, not a claim of complete C
coverage or a change to the thirteen public release assets. No release was run.

## SQLCipher 4.22.0 candidate

The [Android tag](https://github.com/sqlcipher/sqlcipher-android/tree/3645fc3dd799365fffa611a16132887f479a0631)
pins the [4.22.0 core commit](https://github.com/sqlcipher/sqlcipher/blob/9c847bda1c2a24f1fdec634399529253163766fc/VERSION)
(SQLite 3.55.0). All four JNI libraries contain both version strings. The AAR
requires compileSdk 36. The combined release candidate explicitly selects AndroidX
SQLite 2.7.0 at compile time and at runtime. This identifies the published
files, not a reproducible source-to-binary build or an advisory clearance.

Require fresh Android results for the 4.15.0 writer and 4.22.0 reader using the
[upgrade fixture](../../scripts/verification/sqlcipher-upgrade/README.md).
Do not reuse the 4.17.0 run or its source-specific review. The existing
migration and native review acceptance criteria still apply.

## Historical SQLCipher 4.17.0 disposition and acceptance plan

The [4.17.0 vendor notes](https://www.zetetic.net/blog/2026/07/08/sqlcipher-4.17.0-release/)
identify SQLite 3.53.3 FTS5 fixes and LibTomCrypt provider CSPRNG/error-handling
changes. The candidate branch selects 4.17.0 with unchanged AndroidX SQLite 2.6.2; the
published v0.3.28 release remains unchanged. The candidate is not called
validated merely by this review.
A 2026-09-05 source review found fixed application migration SQL and no FTS
queries, `sqlcipher_export`, extension loading or explicit defensive-mode
disable in Clench's database/backup/DI paths. The two cited FTS CVEs require
crafted database contents, FTS5 operations and disabled defensive mode per the
vendor; those app paths were not established. This narrows the FTS applicability
only. It does not dispose of the provider changes or all native advisories.

A deliberate update must establish Android compileSdk/Room compatibility from
the candidate AAR metadata, preserve existing locks/checksum verification,
refresh this native source inventory, and execute these acceptance cases:

- A database written by the existing production SQLCipher version opens with
  the candidate library using the same fixture key and retains wallet rows.
- WAL checkpoint/reopen and interrupted-upgrade recovery preserve committed
  synthetic data; no automatic destructive migration is allowed.
- A wrong key and corrupt database are rejected without modifying the input.
- Room schema validation, BDK wallet persistence, and reinstall/upgrade using
  the same debug fixture signer pass on a disposable emulator.

Current same-version tests are not proof of a cross-version upgrade. If a
candidate requires compileSdk 37, that must be an explicit compatible SDK
migration, not an unchecked Dependabot merge or a verification exception.

### Historical 4.17.0 evidence and source discrepancy

The 4.17 AAR, POM and module hashes matched Maven Central published SHA-256
sidecars. The AAR declares minCompileSdk 1 and the module requires the already
locked AndroidX SQLite 2.6.2. No SDK 37 migration or verification bypass was
needed for strict local resolution. The 475 JVM tests passed with zero
failures/errors/skips, and debug/test APK plus lint assembly passed.

Android tag commit `ae57a61052d8c41ce35cd48319b2f6f20f4de6bf` records SQLCipher
gitlink `e2a6040f2ae5cfff2b3e08eb3320007d93cdf3fc` (a 4.16-era source with
SQLite VERSION 3.53.1). The separate SQLCipher v4.17.0 source commit
`810db22f575ee7cf94ea96a3e91622b5fcece3dc` declares 3.53.3; the verified AAR's
x86_64/armeabi-v7a libraries contain 3.53.3 and 4.17.0 strings. Other ABI string
absence is not proof of another version. A vendor build manifest is needed to
reconcile the source association; no source-to-binary reproducibility claim
is made. The selected Android runtime is required to report 3.53.3 by the
[old-writer/new-reader fixture](../../scripts/verification/sqlcipher-upgrade/README.md).
Hosted run [33960440165](https://github.com/clenchwallet/clench-wallet/actions/runs/33960440165)
at `b099db055a62f39d1c71b60ae1c1a949bf553242` passed all three actual
instrumentation phases: the pinned 4.15 writer, 4.17 reader, and new-process
reopen. The result records producer `3a96b6da8bcbd33d1ecc56cf9d49e1d66cd98609`
and the exact candidate commit. The runtime version assertions, encrypted Room
rows, frozen WAL recovery, wrong-key/corruption non-mutation and checkpoint/reopen
checks therefore executed; they are not inferred from compilation.

The same run passed the additional 19 Android regression cases, including all
five real-system-authentication UI cases. This is API 35 x86_64 disposable-emulator
evidence, not physical/OEM-wide testing, all-ABI version proof, or resolution of
the vendor source discrepancy. The three upgrade phases remain separate from
the 19-case count.
