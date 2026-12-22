# BDK native security rebuild

The 3.0.0-clench.2 revision rebuilds the three Android JNI libraries using
the same upstream Kotlin wrapper, BDK source, manifests, Rust 1.94.0 and
NDK 28.2.13676358. Historical evidence for 3.0.0-clench.1 is retained in
the v0.3.36 source. The old Maven pins remain distinct.

## Exact scope

- BDK FFI 3.0.0: `cfb3418524d451ba8d1758f0ec27f8443740b422`.
- Local coordinate: `org.bitcoindevkit:bdk-android:3.0.0-clench.2`.
- ABIs: arm64-v8a, armeabi-v7a and x86_64. No changes to Kotlin bindings.
- Android API for the JNI toolchain: 24. Application minimum API: 26.

| Registry package | Previous Clench lock | This lock |
| --- | --- | --- |
| rustls (modern) | 0.23.45 | 0.23.46 |
| rustls-webpki (modern) | 0.103.14 | 0.103.16 |
| serde_json | 1.0.150 | 1.0.157 |
| rustix | 1.1.4 | 1.1.6 |
| tokio | 1.52.3 | 1.53.3 |

The immutable original Cargo lock remains checked in. The separately named
`upstream/bdk-ffi-3.0.0-clench-Cargo.lock` is the actual rebuild input. Its 198
registry candidates include conditional/build/development dependencies; that
number is not a claim that all 198 are present in the APK. BDK source code,
features, Kotlin bindings and application behavior are not otherwise changed.

## Repeatable build and identity

On the supported Linux x86_64 builder with Android NDK 28.2.13676358:

```bash
python3 -B scripts/native/prepare-bdk.py
./gradlew --no-daemon --dependency-verification=strict \
  -I scripts/verification/native-artifacts.init.gradle \
  :app:assembleDebug :app:testDebugUnitTest :app:lintDebug \
  :app:exportNativeRuntimeArtifacts
python3 -B scripts/release/inventory-native-artifacts.py \
  --baseline docs/security/native-dependencies.json \
  --output build/reports/native-dependency-inventory.json
python3 -B scripts/release/check-native-cargo-advisories.py \
  --output build/reports/native-cargo-advisories.json
```

The recipe downloads only pinned upstream/compiler archives, builds with the
reviewed Cargo lock, and checks native ABI exports and ELF hardening. The AAR
packager replaces every expected JNI entry and verifies all other entry bytes
remain identical to the vendor AAR. ZIP ordering, timestamps, permissions and
storage are deterministic. Gradle resolves the patched coordinate exclusively
from the local build repository and verifies its committed SHA-256 pins; there
is no remote fallback or committed native prebuilt.

`build/native-bdk/provenance.json`, `abi-comparison.json` and
`packaging-manifest.json` record the actual local result. The reviewed output
identities are also in `native-dependencies.json` and Gradle verification
metadata. A successful source rebuild records the inputs used for the new
libraries; it does not establish that the previous vendor libraries were
reproducible from those inputs.

CI explicitly prepares the local artifact before resolution. Independent
release jobs perform their own native builds, without receiving another job's
native binaries. The existing unsigned-APK equality and isolated-signing gates
remain required. Local tests do not substitute for those hosted release proofs.

## Advisory coverage retained

The five changes address published advisories without dropping any Cargo
candidates. They do not patch the older Rustls/WebPKI used by minreq, the
legacy root bundle or BDK's separate bundled SQLite. The host-only parser
maintenance notice also remains. See [the scoped review](native-cargo-dispositions.md).
Changed inputs, a new match, changed evidence or an expired review must block
release. SQLCipher is separate from BDK's SQLite.

The Maven SBOM records the unchanged wrapper's original 3.0.0 ancestry and AAR
hash. Maven advisory checks query both that upstream identity and the local
rebuild identity, so the private version suffix cannot conceal a future wrapper
advisory. The Cargo gate separately examines the real patched native lock.

Android runtime acceptance, physical devices, hardware signers, complete C
advisory coverage and independent release rebuilds must be reported according to
what actually executed; compilation or a clean advisory query alone is not
end-to-end security sign-off.
