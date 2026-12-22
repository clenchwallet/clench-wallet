# Exact-candidate Cargo applicability dispositions

## 0.3.37 candidate — 2026-12-22 UTC

The [dated review](native-cargo-review-2026-12-22.json) binds this assessment
to the new production inputs and the rebuilt BDK 3.0.0-clench.2 artifact.
The previous review expired. Its evidence and dates do **not** authorize
this release. Older sections below are historical.

The pre-update Cargo query found 29 package/advisory pairs. The new lock
updates exactly five packages, as listed in [the rebuild](native-bdk-rebuild.md).
The same scanner queried all 198 registry candidates on the new inputs.
It returned **15 package/advisory pairs**, not 15 independent vulnerabilities.
No alias is dropped. This is a source and application-path assessment, not a
claim of patched legacy libraries, complete C coverage or a clean binary.

- **Seven WebPKI 0.101.7 matches.** GHSA-965h-392x-2mh5 / RUSTSEC-2026-0098,
  GHSA-xgp8-3hg3-c2mh / RUSTSEC-2026-0099, GHSA-82j2-j2ch-gfr8 /
  RUSTSEC-2026-0104 and RUSTSEC-2026-0382 cover certificate name constraints,
  revocation-list processing and distrust policy. On all three Android targets,
  this branch belongs to minreq through Esplora. No production source constructs
  an Esplora client, passes it a URL, or submits certificates or CRLs to it.
- **Five Rustls 0.21.12 matches.** GHSA-c8m5-c952-6cm4 / RUSTSEC-2026-0346,
  GHSA-w44r-93j7-qv28 / RUSTSEC-2026-0349 and GHSA-h2v8-394m-p7vv are
  assessed individually in the exact records. This branch also belongs to
  minreq/Esplora. Production does not enter those native TLS handshakes,
  certificate decompression or session formatting. Modern Rustls was updated
  separately. No conclusion depends on treating a GHSA alias as a non-match.
- **Root bundle 0.25.4 (RUSTSEC-2026-0381).** Both native Electrum and Esplora
  depend on it. The only production ElectrumClient constructor receives a
  locally built TCP loopback URL with retries disabled. ElectrumConnectionFactory
  always creates a relay. The Java upstream connection, not a native Rustls
  connection, implements any configured TLS. The reviewed Android distrust
  control and network tests are separate requirements. The old root bundle
  remains present.
- **SQLite via libsqlite3-sys 0.28.0 (RUSTSEC-2026-0459).** The bundled
  SQLite 3.45.0 is in the affected version range. Its BDK persistence code
  **is used**. The scoped conclusion concerns the advisory's untrusted
  database and companion WAL input, not the absence of SQLite. All seven
  production Persister.newSqlite calls use per-wallet paths derived from
  Context.getDatabasePath in BdkBitcoinRepository. BDK's store constructor
  opens the supplied path. The app restores JSON records, not SQLite files
  or WALs. Nonblank imported IDs must be unique and match
  `[A-Za-z0-9_-]{1,128}` before use. The FileProvider exposes only cache
  exports. The manifest disables backups, and pre-31 backup, cloud backup
  and device-transfer rules all exclude the entire database domain.
  Under the supported Android app-sandbox contract, these interfaces do not
  accept an externally supplied database/WAL pair. This does not cover a
  compromised app UID or OS, tampered private files, an OEM disregarding the
  exclusions, or a future raw database import. Reassess before any storage or
  restore change. Updating Room's SQLCipher does not patch this separate copy.
  The fixed libsqlite3-sys 0.39.0 is outside rusqlite 0.31's 0.28 requirement;
  a compatible upstream BDK storage migration remains desirable.
- **basic-toml 0.1.10 (RUSTSEC-2026-0374).** This is an applicable
  unmaintained-package notice. The three target dependency graphs show the
  host Askama derive proc macro through UniFFI. It processes build configuration,
  not wallet input. This is maintenance debt, not an unaffected disposition.

Production source files under app/src are unchanged from v0.3.36. The
production-input hash is new because dependencies, version and build inputs
changed. The scan, exact public advisory records, dependency evidence and
application source hashes are retained with the review. The interval ends
2027-01-05 UTC. Any new or changed match, input, evidence, or expired review
requires reassessment. The protected release checks must still verify the
live records and the exact candidate. This assessment does not attest the
release workflow, grant signer approval or replace device tests.

## Android trust correction delta — 2026-10-25

The release preparation based on merged PR #107 (`07379ed04040d64589df09b60e62fd79c76fdb0f`)
adds application-level emSign public-key distrust to the existing Java TLS
transports. See [the separate Android trust review](android-emsign-distrust.md)
for its design, upstream identity evidence and required runtime acceptance.
This section supplements, not rewrites, the native-only renewal below.

Production review confirms that `ElectrumConnectionFactory.createConnection`
still always selects `createRelayedConnection`. Its single native
`ElectrumClient` constructor still receives only the locally constructed
`tcp://127.0.0.1` relay address with retries disabled. The change replaces the
Java upstream socket factory, not that native URL or any native constructor.
HTTPS still goes through `TorAwareHttpClient` and its controlled tunnel. The
new policy uses Java/Android certificate APIs, not Rustls, WebPKI or native CRLs.

Fresh searches across all production source sets and inspection of the changed
call paths found no Esplora/Kyoto/Cbf construction, reflective class loader,
direct JNA load, custom native TLS session store or AsyncFd entry point. The
only explicit application `System.loadLibrary` target remains SQLCipher.
No Cargo lock, native recipe, dependency, artifact or selected feature changes.
The 16 exact native call-path dispositions and one host-build maintenance
notice therefore retain their October 25 rationale and **November 8 expiry**.
The live gate must still re-fetch every exact advisory and reject any change.

Version metadata for the next candidate is included in the application binding.
Rebinding follows review of this bounded production delta; it is not a blind
extension of the earlier source approval. Android runtime acceptance, broader
physical hardware-wallet testing and SQLCipher/native assurance remain distinct.

## Native-only renewal baseline — 2026-10-25

Reviewed production source: `4d8d55cfa3cb141b699f5f16b388ac291b0e06be`
(v0.3.35 application inputs). The source/native/build binding still equals
`f494ee2f95f11676496ba7bbf0f819d270547aba0a27a6a4a8de5fc0d1311e97`.
No application, Cargo lock, native recipe, dependency, APK version or payload
is changed by this reassessment. The original expired gate was run unchanged:
it queried all 198 candidates, saved **17 package/advisory matches**, then
rejected the October 16 expiry. Seventeen matches are not seventeen independent
vulnerabilities: records can be aliases or match more than one package version.

The complete live advisory documents, raw match list and checksum-verified
source identities are retained in
[`native-cargo-review-2026-10-25.json`](native-cargo-review-2026-10-25.json).
All six earlier advisory documents have unchanged canonical hashes, but eight
additional advisory identities now produce eleven additional matches. These
new records were reviewed individually, not admitted by extending old dates.

The renewed interval is **October 25 through November 8, 2026** (14 days).
Changed production/native/build inputs, changed evidence or advisory contents,
new findings, lookup failures and expiry still invalidate the review. There is
no package-wide suppression, automatic renewal or change to the 30-day maximum.

### Decisions for the exact current input set

| Package and matches | Disposition and evidence |
| --- | --- |
| rustls-webpki 0.101.7: original six URI/wildcard/CRL IDs | Retain exact reviewed-call-path dispositions. The Esplora constructor remains unused; the minreq TLS configuration has no CRL input. Affected code remains bundled, not patched or removed. |
| rustls-webpki 0.101.7 and 0.103.14: RUSTSEC-2026-0382 | Two exact native-call-path dispositions. Legacy WebPKI is behind unused Esplora; modern WebPKI is behind native Electrum TLS, while Clench passes only a locally constructed `tcp://127.0.0.1` address. This does **not** establish protection of Android's separate platform trust store; see below. |
| webpki-roots 0.25.4: RUSTSEC-2026-0381 | The affected root is present. Its minreq and native Electrum TLS consumers are not entered by current application paths. Do not describe the root bundle as fixed, absent or equivalent to Android's root store. |
| rustls 0.21.12 and 0.23.45: RUSTSEC-2026-0346 | Two exact native-call-path dispositions. Both native TLS construction paths are unused; the reviewed constructors also use built-in session storage, not a custom store logging session-secret values. Ordinary connection/cache Debug output is not the affected operation. |
| rustls 0.21.12 and 0.23.45: RUSTSEC-2026-0349 | Two exact native-call-path dispositions. The attacker-controlled ServerHello/session-prediction operation requires a native TLS handshake, absent from the reviewed current application routes. No post-quantum protection claim is made. |
| rustls 0.23.45: RUSTSEC-2026-0347 and RUSTSEC-2026-0348 | Two exact native-call-path dispositions. The native TLS branch is unused; electrum-client's constructor does not configure enabled ECH, and the locked Rustls manifest/features do not enable Brotli certificate decompression. These are not general exceptions for reachable ECH or decompression. |
| tokio 1.52.3: RUSTSEC-2026-0386 | Exact reviewed-call-path disposition for the affected AsyncFd API. Tokio is a normal Kyoto dependency, **not dev-only**. BDK creates its runtime in `CbfNode::run`, which Clench does not construct/call. Checked Kyoto/bip157/bip324 sources and Tokio TCP/signal internals do not introduce the advisory's AsyncFd registration path. Code remains bundled. |
| basic-toml 0.1.10: RUSTSEC-2026-0374 | **Applicable informational maintenance warning**, recorded as `informational_unmaintained_reviewed`, not as unaffected. It parses Askama configuration in the host `askama_derive` proc-macro. The notice alleges discontinued maintenance, not an exploitable parsing flaw. The pinned build input is reviewed; replacing the unmaintained parser/toolchain remains maintenance debt. |

Resulting review: **16 exact not-affected-through-reviewed-call-path matches
and one explicitly applicable informational host-tool maintenance notice**.
The scanner must still query all candidates and validate every exact live
document. This review does not assert that dependency versions are patched.

### Source-path checks

- All 213 production files and all production source sets were considered.
  There is one application `ElectrumClient` constructor, at
  `ElectrumConnectionFactory.kt:250`, fed by the local relay URL constructed at
  line 247. `createConnection` always selects this relay. Upstream TLS uses
  Java `SSLSocket` with normal hostname/trust checks before relay traffic.
- The pinned upstream `electrum-client` 0.25.0 `ClientType::from_config`
  enters native TLS only for an `ssl://` URL. Its plain-TCP branch does not
  initialize TLS as a side effect. Retries retain the same URL; Clench disables
  native retries. BDK's `src/electrum.rs` passes the supplied URL through.
- Upstream `src/esplora.rs` requires `EsploraClient::new` to construct the
  blocking client. minreq 2.14.1 initializes its Rustls configuration lazily
  when a secured stream is created, not merely when its library is loaded.
- No production Esplora/Kyoto/Cbf constructor, reflective class loader, direct
  JNA load, CRL configuration, custom Rustls session store or AsyncFd call was
  found. The explicit application `System.loadLibrary` target is SQLCipher.
  These searches supplement inspection of constructors and transitive source;
  they are not proof that unused exported functionality was removed.
- UniFFI's `cli` feature **is enabled**. `basic-toml` is a real build dependency
  through `uniffi_bindgen` -> Askama -> the host proc-macro `askama_derive`.
  Its `config` feature invokes the TOML parser on pinned build configuration.
  It is neither described as absent nor silently treated as dev-only.

The new informational status is narrowly checked against the exact hash-bound
live RustSec document, exact Cargo package, explicit `unmaintained` classifier
and `host_build_tool_only` scope. Aliases, severity/CVSS, vulnerability categories,
ambiguous package/source metadata or other informational types are rejected.
Unknown vulnerability records cannot be relabelled as maintenance notices.
Expiry, input/evidence binding, raw match retention and live hashing also apply
to the maintenance entry. Migration to maintained build tooling remains due;
this status is not a claim that unmaintained software has no risk.

### Separate active-platform emSign boundary

The October emSign incident is not exclusively a Rust library issue. Clench's
ordinary upstream TLS uses Android's platform trust manager. AOSP Android
14/15 and main source snapshots still contain the emSign G3 root; root presence
alone does not establish current trust because a separate blocklist may apply.
[Google's primary incident notice](https://blog.google/security/protecting-chrome-and-android-users-from-compromised-emudhra-intermediate-ca-certificates/)
reports equivalent intermediate-SPKI blocking distributed to Android through
Google Play Services and says a device restart can trigger receipt. That report
does **not** prove receipt on a particular device, or coverage of non-GMS,
outdated or custom Android installations. Chrome protection is not by itself
proof for an application TLS connection.

This native-only review does not clear the active Android TLS path across the
supported device population. Before a broader security/release sign-off, verify
the actual platform blocklist behavior on supported targets or implement and
test an application-level mitigation for uncovered targets. Keep that platform
acceptance item open; a passing Cargo gate must not silently waive it. SQLCipher
source correspondence, full native C coverage and physical hardware-wallet
acceptance likewise remain separate unfinished work. No release is authorized
or published by this review.

## Historical six-entry review — 2026-09-17

These are six source-call-path dispositions for locally rebuilt **BDK Android
3.0.0-clench.1**, not claims that all native dependency versions are patched or
absent from the binary. The full candidate query runs, retains every raw finding
and blocks unknown findings. Each disposition is bound to the rebuilt AAR,
patched Cargo lock, production source/build inputs including the native build
recipe, this evidence and the full live OSV advisory document. Any changed
binding, stale entry, new ID, failed lookup or expiry requires a new review.
Reviews expire after at most 30 days. No exception is retained for anyhow or
added for the September 14 Rustls advisory: those versions are patched instead.

## rustls-webpki 0.101.7: three advisory groups, six IDs

The pinned BDK `src/esplora.rs` constructs its `BlockingClient` only through
the exported `EsploraClient::new`; its HTTP operations require that instance.
Its unchanged dependency chain is bdk_esplora 0.22.2 → esplora-client 0.12.3 →
minreq 2.14.1 → rustls 0.21.12 → rustls-webpki 0.101.7. The legacy API is not
interchangeable with the separately updated 0.103.14 implementation used by
electrum-client 0.25.0 / patched rustls 0.23.45. Upstream's fixed ranges do not
include any compatible 0.101.x patch release. This rebuild changes Cargo.lock,
not the upstream manifest, feature set or Esplora/UniFFI interface.

Current Clench production source (including additional source sets) has no
Esplora reference or construction path. `ElectrumConnectionFactory.kt`
constructs BDK `ElectrumClient` instances on controlled loopback TCP;
`BdkBitcoinRepository.kt` obtains sync/broadcast connections through that factory.
All current upstream Electrum transports use the controlled Java relay.
TLS-required modes use Java `SSLSocket` with trust and hostname verification;
plain modes remain plain. Patched modern native Rustls/WebPKI stays bundled,
but is no longer the ordinary application upstream TLS transport. No application `Class.forName`,
`loadClass` or direct JNA `Native.load` call is present; the application
`System.loadLibrary` call loads SQLCipher. These are static application-path
observations, not a claim that a compromised app process cannot invoke unused
exports. The broad BDK ProGuard keep rule remains. The old implementation is
not claimed to have been removed from the native artifact.

### Re-reviewed live advisory contents

All six complete OSV records were fetched/read again on September 16; the
three GHSA records changed since the original September 5 review. The hashes
in the JSON bind the newly reviewed documents, not merely their identifiers.

- [RUSTSEC-2026-0098](https://rustsec.org/advisories/RUSTSEC-2026-0098.html) /
  [GHSA-965h-392x-2mh5](https://github.com/advisories/GHSA-965h-392x-2mh5):
  URI constraints were accepted by the affected verifier. The current GHSA
  range starts at 0.101.0 and ends at 0.103.12, plus a separate prerelease
  range; **0.101.7 remains a match**. Proper signature verification and
  misissuance prerequisites do not justify ignoring a reachable path. Here
  the relevant legacy verifier is only used by the unconstructed Esplora client.
- [RUSTSEC-2026-0099](https://rustsec.org/advisories/RUSTSEC-2026-0099.html) /
  [GHSA-xgp8-3hg3-c2mh](https://github.com/advisories/GHSA-xgp8-3hg3-c2mh):
  wildcard DNS names could satisfy constraints too broadly. The same current
  stable/prerelease fixed ranges still include 0.101.7 as affected. The
  legacy call-path conclusion is the same, not a claim that certificate
  signatures alone prevent the problem.
- [RUSTSEC-2026-0104](https://rustsec.org/advisories/RUSTSEC-2026-0104.html) /
  [GHSA-82j2-j2ch-gfr8](https://github.com/advisories/GHSA-82j2-j2ch-gfr8):
  CRL parsing may panic before signature verification. Current stable fix
  starts at 0.103.13; **0.101.7 remains a match**. The updated detailed
  description still requires loading/parsing CRL input. In addition to the
  absent Esplora construction path, checksum-verified minreq 2.14.1's Rustls
  module creates a standard root-store client without CRL configuration;
  its constructor/network interface does not expose CRL input.

Disposition for these exact six package/advisory pairs: **not affected through
the reviewed application call paths**. Adding Esplora, another native entry
point, changed feature selection or any production source/build change
invalidates the bound review. This is not authorization to use the legacy TLS
implementation in new features. Electrum's updated webpki meets the fixed
ranges for all three groups.

## Patched findings, with no applicability exceptions

- Rustls **0.23.40 → 0.23.45** repairs the matched Electrum TLS dependency for
  [RUSTSEC-2026-0285](https://rustsec.org/advisories/RUSTSEC-2026-0285.html).
- anyhow **1.0.102 → 1.0.103** removes the match for
  [RUSTSEC-2026-0190](https://rustsec.org/advisories/RUSTSEC-2026-0190.html).
  The former Android-call-path exception is deleted because it would now be
  stale, even though the earlier source rationale was retained as history.

## Source and assurance boundary

The original source is BDK commit
`cfb3418524d451ba8d1758f0ec27f8443740b422`. Its immutable source archive and
original lock remain separately hashed in `native-dependencies.json`. The
patched local lock is `upstream/bdk-ffi-3.0.0-clench-Cargo.lock`; actual rebuilt
AAR and native library identities are recorded in the same baseline. The
[upstream Esplora source](https://github.com/bitcoindevkit/bdk-ffi/blob/cfb3418524d451ba8d1758f0ec27f8443740b422/bdk-ffi/src/esplora.rs)
is unchanged. This is an application-owned native rebuild, not a claim that the
new bytes equal the old vendor binaries. Byte reproducibility and the build
checks actually completed are reported with the rebuild evidence.

Neither this gate nor these dispositions resolve the separate SQLCipher
source-tag discrepancy, complete embedded C advisory coverage, physical-device
acceptance or unfinished whole-product audit lanes. No broader native security
clearance follows from this exact applicability review.

## 0.3.30 application binding re-review — 2026-09-16

The release candidate changes only versionName/versionCode in the application
build inputs after the imported remediation. Production source still constructs
Electrum clients through `ElectrumConnectionFactory`; no Esplora reference,
`Class.forName`, `loadClass` or direct `Native.load` path was found in production
source. The explicit native load remains SQLCipher. Native source, features,
recipe and dependency identities are unchanged by versioning. All six complete
live OSV records were fetched and reviewed again; their canonical content hashes
match the September 16 dispositions. The version bump adds no path to the legacy
verifier or CRL parser. Refreshing the application/evidence binding therefore
retains the same six exact dispositions and the original 2026-10-16 expiry.
Fresh native/app/runtime and live full-candidate gates remain required.

## 0.3.31 application binding re-review — 2026-09-17

The eight-finding remediation changes application behavior, including network
admission and cancellation, but adds no Esplora construction/reference,
reflection/direct JNA load or CRL configuration path. All active Electrum
connections use the controlled loopback relay described above; this supersedes
the earlier release's active native-TLS description. The legacy
Esplora/minreq/Rustls0.21/WebPKI0.101.7 dependency remains present but unconstructed
by reviewed production paths. Checksum-verified minreq2.14.1's TLS module still
constructs a trusted-root client without CRL input.

All six complete live OSV records were fetched and read on September17; their
canonical hashes match the September16 records. The native recipe, features,
locks, verification metadata and native payload identities are unchanged. The
same exact call-path dispositions remain justified with the original
2026-10-16 expiry. The JSON binds the final candidate source and these documents;
the full live query must pass on that binding before release. This is not a
blanket exception or a claim that legacy code is absent or patched.

The Room13-to-14 migration adds fixed-name SQL and bound metadata operations,
not a SQLCipher URI `hexkey`, arbitrary schema alias or `sqlcipher_export` path.
SQLCipher4.17's separate source/provenance and maintenance gaps remain open.

## Signer-label correction binding re-review — 2026-09-17

Reviewed correction `71597d9b4f3a601dc7b1acf94c46f1dcfe8d43cd` against
`20dfb45947629e8f27ff455aa8b1406ec85ea719`. The only production-input change
is WalletInfoViewModel's lookup of the two existing descriptor-derived metadata
ID spellings and selection of the newest matching display label. It adds no
network operation, native entry point, reflection, CRL configuration or dependency
change. The companion regression-test changes are outside production inputs.
The existing independent changed-path review is recorded on PR86.

A fresh production-source search found no Esplora construction/reference,
Class.forName, loadClass or direct Native.load call; the explicit loadLibrary
remains SQLCipher. ElectrumConnectionFactory still creates the native client
on controlled loopback TCP and uses Java SSLSocket for upstream TLS. The native
recipe, features, locks and verification metadata are unchanged from the prior
review. The correction therefore adds no route to the legacy URI/wildcard-name
constraint verifier or CRL parser described above.

All six full live OSV records were fetched again and their details re-read;
canonical hashes match the existing exact dispositions. The same affected
legacy versions remain reported, and no patched/removed-code claim is made.
This refresh retains all six exact dispositions and the original October16
expiry, binding the corrected production inputs and this evidence. A fresh
full-candidate live query remains required; device acceptance and broader native
assurance are separate gates.

## SeedSigner return correction binding re-review — 2026-09-19

Reviewed production correction 9783cc8 against merged c742179. The sole
production change validates the retained canonical PSBT before a signature-only
merge instead of extracting the metadata-trimmed return. Exact unsigned-byte
comparison, signature policy and full merged/final transaction validation remain.
This adds no network transport, Esplora construction, reflection, native loading,
CRL input, native feature or dependency change. ElectrumConnectionFactory still
uses controlled loopback and Java upstream TLS; the explicit application native
load remains SQLCipher. No new path reaches the legacy verifier/CRL parser.

All six complete live OSV documents were fetched and re-read on September19.
Their canonical hashes changed, so the old content hashes were not reused.
The live ranges still include legacy0.101.7: URI/wildcard fixes begin0.103.12,
CRL fix0.103.13, with separate prerelease ranges. URI/wildcard constraints still
require the affected verifier path; CRL panic can precede signature verification
but requires CRL parsing. The existing absent Esplora construction and unchanged
minreq no-CRL configuration evidence continues to apply. The six exact call-path
dispositions retain their original October16 expiry; legacy code is not claimed
patched or removed. Physical acceptance and independent review of the correction
remain separate outstanding gates. The full live candidate query remains required.

## Coldcard finalized-return display correction re-review — 2026-09-19

Physical Coldcard Q NFC acceptance exposed a Compose crash after a finalized
raw transaction passed repository policy validation: outbound PSBT QR generation
ran even though the completed-signing screen does not display that QR. The
correction skips outbound encoding in the completed state and keeps strict PSBT
validation for pending exports. It changes no transaction validation, native
entry point, dependency, transport or signing/broadcast policy. Production
searches still find no Esplora/reflection/direct JNA entry point; SQLCipher is
the explicit native load and Electrum uses the existing controlled relay.

All six complete live OSV records were fetched and their descriptions/ranges
re-read. Their canonical hashes match the earlier September19 review; legacy
0.101.7 remains affected in the same three groups. No new path reaches the
legacy verifier or CRL parser. Retain the six exact call-path dispositions and
the original October16 expiry, with a new application/evidence binding. This
is not a native clearance; regression, physical retest and independent review
of this display correction remain required.

## Coldcard lifecycle correction delta re-review — 2026-09-19

Independent review found that the initial display guard at f46dd95 was incomplete:
readiness clears after broadcast and replacement attempts. The delta separates
validated finalized transaction data from canonical PSBT data in repository
progress. Raw returns retain the reviewed original PSBT for export/replacement;
only the distinct signed payload reaches the existing explicit broadcast method.
The ViewModel exposes a pending export payload, preserves canonical recovery and
requires a fresh review after restart. Restart snapshots also bind the signed
payload and return count. The signature/transaction equality, freeze, session
and network authorization boundaries are unchanged.

This data-flow correction adds no native entry point, TLS/CRL input, Esplora or
reflection path, dependency, feature or native recipe change. Fresh production
searches retain the earlier no-Esplora/reflection/direct-JNA findings. All six
full live OSV documents were fetched again; their canonical hashes and affected
ranges match the previously reviewed records. The same exact six call-path
dispositions remain applicable, with the original October16 expiry and refreshed
application/evidence hashes. New lifecycle regressions, native raw-return
contract assertions, independent delta review and physical retry are separate
gates; the prior f46dd95 review is not an approval of this delta.


## Unsigned PSBT asynchronous completion delta review — 2026-09-20

The production delta reserves one createPsbt operation synchronously and binds completion to its request, draft revision and proposal fingerprint. Edited, ABA-edited, superseded-wallet and duplicate requests cannot navigate with an obsolete PSBT. Repository/native invocation signatures and TLS/CRL/Esplora reachability are unchanged.

The six legacy WebPKI applicability dispositions remain tied to the same BDK artifact, Cargo lock and input paths. Their original 2026-10-16 expiry is retained. The live gate re-fetches each complete advisory and rejects changed content; a matching gate is not a native clearance or independent approval of this change. Source and evidence hashes are refreshed for this bounded delta.

## Combined maintenance candidate0.3.32/332 — 2026-09-21

Combined reviewed network routing/pin, NFC ownership, asynchronous PSBT and phone-generation corrections with the maintained network-test contract. Application merge conflicts were absent; evidence conflicts retain both source reviews and the reviewed network-specific rationale. The version change is included in the application binding. No native binary, recipe, feature, Cargo lock, direct native TLS, Esplora or CRL input changed. All six exact advisory IDs/content hashes/statuses and original2026-10-16 expiry are preserved. Run the live applicability gate and exact combined runtime checks; component passes alone are insufficient. SQLCipher provenance remains a separately tracked open audit item.

## JNA 16 KB dependency delta re-review — 2026-09-23

Only JNA's complete Android artifact changes, from 5.14.0 to 5.19.1. BDK's
artifact, Kotlin bindings, native libraries, build recipe and Cargo lock remain
byte-identical. No production source, Esplora constructor, TLS/CRL input or
wallet/signing policy changes. The JNA update fixes its native initialization
on 16 KB pages; it does not select a different Rust TLS implementation.

All six live advisory documents were fetched again and their canonical hashes
match the existing reviewed records. The same three advisory groups and six
exact call-path dispositions remain applicable; original expiry 2026-10-16,
IDs, status and advisory hashes are retained. Application and evidence hashes
are rebound to this scoped dependency delta. This is not a native clearance or
independent approval; strict native runtime acceptance and independent review
remain required.

The 0.3.33/333 version metadata is included in this application binding; no
additional production logic or dependency changes are introduced.

## Startup route ownership correction re-review — 2026-09-24

Against master `778031f5fba92156bb28e757b627b4c7c3d3a4d7`, the only
production change moves StartupViewModel ownership from the Activity to the
explicit loading navigation entry and removes the duplicate refresh effect.
Each recreated loading entry evaluates current wallets/onboarding once instead
of exposing the preceding foreground's startup decision. No wallet persistence,
authentication policy, signing, network transport, native invocation surface,
features, dependency or build input other than that Kotlin file changes.

Fresh production-source inspection still finds no Esplora construction/reference,
Class.forName, loadClass, direct Native.load or CRL-configuration entry point.
SQLCipher is the explicit loadLibrary target; ElectrumConnectionFactory still
constructs the controlled loopback ElectrumClient and uses the existing Java
SSLSocket relay for upstream TLS. This navigation ownership change adds no path
to the legacy verifier or CRL parser discussed above.

All six complete live OSV advisory documents were retrieved and read again on
September 24. Their canonical hashes are unchanged: legacy WebPKI 0.101.7 remains
affected by URI/wildcard-name constraints (fixed at 0.103.12) and opt-in CRL
parsing (fixed at 0.103.13). The existing exact call-path dispositions continue
to apply; affected code is not claimed patched or removed. Retain the original
2026-10-16 expiry and all six advisory bindings; refresh only the reviewed date,
application binding and the hash of this added review. The full live candidate
gate must pass. This review does not substitute for the focused emulator check
of immediate post-onboarding background/reopen or broader unexamined audit lanes.

## 0.3.34 release metadata binding — 2026-09-24

Compared with independently reviewed PR #102 head
`081961da99e19eb109bd11ba21b7a748db8273b7`, the only additional production
input delta is versionName 0.3.33 to 0.3.34 and versionCode 333 to 334. All
production source, dependency, native recipe and lock bytes are unchanged.
This metadata adds no native call path or TLS/CRL input. Retain the existing six
exact dispositions, advisory hashes and original 2026-10-16 expiry. Rebind the
application/evidence hashes to the final version metadata; the live gate must
still validate exact advisory contents. No broader native clearance is claimed.
