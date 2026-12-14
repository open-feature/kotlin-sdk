# Changelog

## [0.10.0](https://github.com/open-feature/kotlin-sdk/compare/v0.9.0...v0.10.0) (2026-12-14)


### ⚠ BREAKING CHANGES

* FeatureProvider implementations must add a status accessor and an observe() method and emit an event for every status transition; a silent initialize no longer counts as success. See the README "Status ownership" section for the migration recipe.
* **deps:** bump kotlin to 2.3.21 and coroutines to 1.11.0 ([#285](https://github.com/open-feature/kotlin-sdk/issues/285))

### 🐛 Bug Fixes

* move provider status tracking back to provider ([#262](https://github.com/open-feature/kotlin-sdk/issues/262)) ([116a4b1](https://github.com/open-feature/kotlin-sdk/commit/116a4b144b729360f5acce7ea7010635551f7e7c))


### 🧹 Chore

* **deps:** bump kotlin to 2.3.21 and coroutines to 1.11.0 ([#285](https://github.com/open-feature/kotlin-sdk/issues/285)) ([cd26ef2](https://github.com/open-feature/kotlin-sdk/commit/cd26ef2eefed748f8502bed452da8089f0088d1c))
* **deps:** pin open-feature/.github action to 58bb286 ([#295](https://github.com/open-feature/kotlin-sdk/issues/295)) ([07f4621](https://github.com/open-feature/kotlin-sdk/commit/07f4621dc8926fc6e585187fff558cf00126cf78))
* **deps:** update amannn/action-semantic-pull-request action to v6.1.2 ([#287](https://github.com/open-feature/kotlin-sdk/issues/287)) ([775a3e2](https://github.com/open-feature/kotlin-sdk/commit/775a3e2a5ca284b57e69dd918cc5400cc28a207a))
* **deps:** update amannn/action-semantic-pull-request action to v6.1.3 ([#293](https://github.com/open-feature/kotlin-sdk/issues/293)) ([227f69c](https://github.com/open-feature/kotlin-sdk/commit/227f69c8a5fa9e73c34a701bf6f85a80476881b8))
* **deps:** update amannn/action-semantic-pull-request action to v6.1.4 ([#294](https://github.com/open-feature/kotlin-sdk/issues/294)) ([b9816de](https://github.com/open-feature/kotlin-sdk/commit/b9816de095bdfad33647b582537eedb855854857))
* **deps:** update plugin org.jetbrains.dokka to v2.3.0 ([#288](https://github.com/open-feature/kotlin-sdk/issues/288)) ([8dba48a](https://github.com/open-feature/kotlin-sdk/commit/8dba48adefdc6850bf8effac0d30d4af4e1ecfad))
* **deps:** update plugin org.jetbrains.dokka to v2.3.1 ([#299](https://github.com/open-feature/kotlin-sdk/issues/299)) ([9871f1d](https://github.com/open-feature/kotlin-sdk/commit/9871f1d2f497c9c69b53962a8f841d263e223cdf))
* standardize/update release please config ([#276](https://github.com/open-feature/kotlin-sdk/issues/276)) ([8d727fb](https://github.com/open-feature/kotlin-sdk/commit/8d727fbead4b8d8bc66dc271ad35de1ece603a8b))

## [0.9.0](https://github.com/open-feature/kotlin-sdk/compare/v0.8.0...v0.9.0) (2026-09-25)


### ⚠ BREAKING CHANGES

* `OpenFeatureAPI` is now a top-level value backed by `OpenFeatureAPIInstance` ([#243](https://github.com/open-feature/kotlin-sdk/pull/243)).
* `ProviderNotReady` and the `ProviderError.error` property were removed ([#239](https://github.com/open-feature/kotlin-sdk/pull/239)).
* `Client` now requires `observe()` ([#234](https://github.com/open-feature/kotlin-sdk/pull/234)).
* `FeatureProvider`, `Client`, and `Features` now support `Long` values ([#225](https://github.com/open-feature/kotlin-sdk/pull/225)).

#### Migration instructions

* **API instances:** Calls such as `OpenFeatureAPI.getClient()` still work. Replace uses of `OpenFeatureAPI` as a type with `OpenFeatureAPIInstance`. To create independent state, call `createOpenFeatureAPIInstance()` from `dev.openfeature.kotlin.sdk.isolated` and opt in with `@OptIn(ExperimentalIsolatedApi::class)`. Recompile JVM/Android consumers against 0.9.0 because the former singleton's binary API changed.
* **Provider events:** Replace `OpenFeatureProviderEvents.ProviderNotReady` with readiness checks through `statusFlow` or `OpenFeatureAPI.getStatus()` and `OpenFeatureStatus.NotReady`. Do not emit a replacement provider event. Replace `ProviderError(error = ...)` with `ProviderError(OpenFeatureProviderEvents.EventDetails(message = "...", errorCode = ErrorCode.GENERAL))`, choosing the appropriate `ErrorCode`. Update code reading or copying the removed `error` property.
* **Client observation:** Add `fun observe(): Flow<OpenFeatureProviderEvents>` to custom `Client` implementations and return that client's provider event flow. `OpenFeatureClient` already implements it. Filter for a specific event with `client.observe().filterIsInstance<OpenFeatureProviderEvents.ProviderStale>()`.
* **Long values:** Add `getLongEvaluation(key: String, defaultValue: Long, context: EvaluationContext?): ProviderEvaluation<Long>` to custom `FeatureProvider` implementations. Add the `getLongValue` and `getLongDetails` overloads to custom `Client` or `Features` implementations. Handle `Value.Long` and `FlagValueType.LONG` in exhaustive `when` expressions. Evaluate 64-bit integer flags with `client.getLongValue("flag-key", 0L)`.

### 🐛 Bug Fixes

* reconcile evaluation context on every set ([#251](https://github.com/open-feature/kotlin-sdk/issues/251)) ([a530753](https://github.com/open-feature/kotlin-sdk/commit/a530753428264112c706b451a07ba4f6c7d2b957))
* snapshot provider and context for track and evaluation ([#253](https://github.com/open-feature/kotlin-sdk/issues/253)) ([4e865ce](https://github.com/open-feature/kotlin-sdk/commit/4e865ce2d45efe5558312f2d42585de53aac5679))
* validate documentation links in CI ([#257](https://github.com/open-feature/kotlin-sdk/issues/257)) ([a889712](https://github.com/open-feature/kotlin-sdk/commit/a8897122167e81421ec8f86b4157168597a23fdd))


### ✨ New Features

* add isolated api instances ([#243](https://github.com/open-feature/kotlin-sdk/issues/243)) ([43a7c91](https://github.com/open-feature/kotlin-sdk/commit/43a7c91504c48f333826686f821599efe723d4f5))
* Add observe() method to Client interface ([#234](https://github.com/open-feature/kotlin-sdk/issues/234)) ([134f97d](https://github.com/open-feature/kotlin-sdk/commit/134f97d176ddc05a98cd8c5c734bb289a899ead6))
* Adding Long type support ([#225](https://github.com/open-feature/kotlin-sdk/issues/225)) ([37bdea7](https://github.com/open-feature/kotlin-sdk/commit/37bdea76ba2aa8b2ff7cde443cfd676039c6d92c))
* Remove deprecated ProviderNotReady event ([#239](https://github.com/open-feature/kotlin-sdk/issues/239)) ([bbab739](https://github.com/open-feature/kotlin-sdk/commit/bbab739372c77bea84357f219f325a8779da716f))


### 🧹 Chore

* **deps:** replace google-github-actions/release-please-action action with googleapis/release-please-action v3 ([#193](https://github.com/open-feature/kotlin-sdk/issues/193)) ([cfe7ac4](https://github.com/open-feature/kotlin-sdk/commit/cfe7ac44d92aef0366e4e6cb8bd01ce070ea06d7))
* **deps:** Revert "update dependency org.jetbrains.kotlinx:kotlinx-collections-immutable to v0.5.2" ([#278](https://github.com/open-feature/kotlin-sdk/issues/278)) ([b0dc739](https://github.com/open-feature/kotlin-sdk/commit/b0dc739fb2e9a0a982502700fdf6b46c121cc951))
* **deps:** update actions/checkout action to v5.1.0 ([#267](https://github.com/open-feature/kotlin-sdk/issues/267)) ([34b9215](https://github.com/open-feature/kotlin-sdk/commit/34b9215d0884e5bdcad1666665dcc4b0340742fc))
* **deps:** update actions/setup-java action to v5.7.0 ([#268](https://github.com/open-feature/kotlin-sdk/issues/268)) ([8da3b2c](https://github.com/open-feature/kotlin-sdk/commit/8da3b2cfc38d7457a23693c7bf4bd4ec460b23c8))
* **deps:** update amannn/action-semantic-pull-request action to v6.1.1 ([#269](https://github.com/open-feature/kotlin-sdk/issues/269)) ([1866acf](https://github.com/open-feature/kotlin-sdk/commit/1866acf1281ae1e3756d6f8586ea8d2cf535beaa))
* **deps:** update browser-actions/setup-chrome action to v2.2.0 ([#270](https://github.com/open-feature/kotlin-sdk/issues/270)) ([3ec9237](https://github.com/open-feature/kotlin-sdk/commit/3ec9237e83fee4028b415c4739b3c0fc0afc782b))
* **deps:** update dependency org.jetbrains.kotlinx:atomicfu to v0.33.0 ([#271](https://github.com/open-feature/kotlin-sdk/issues/271)) ([fd78cc3](https://github.com/open-feature/kotlin-sdk/commit/fd78cc39c4a3dcf3c8d0e52cd854a61b312ce2e6))
* **deps:** update dependency org.jetbrains.kotlinx:kotlinx-collections-immutable to v0.5.2 ([#272](https://github.com/open-feature/kotlin-sdk/issues/272)) ([9349c98](https://github.com/open-feature/kotlin-sdk/commit/9349c98a13c8b33f5b17c4828ea7840662909993))
* **deps:** update gradle/actions action to v5.0.2 ([#265](https://github.com/open-feature/kotlin-sdk/issues/265)) ([9ec2dff](https://github.com/open-feature/kotlin-sdk/commit/9ec2dff33928472c99a9536f35922c784260a597))
* **deps:** update marocchino/sticky-pull-request-comment action to v2.9.4 ([#274](https://github.com/open-feature/kotlin-sdk/issues/274)) ([facf40d](https://github.com/open-feature/kotlin-sdk/commit/facf40d188244a5c5e4e2b4d4eeb46dc2c758477))
* **deps:** update plugin com.android.application to v8.13.2 ([#194](https://github.com/open-feature/kotlin-sdk/issues/194)) ([582f2b8](https://github.com/open-feature/kotlin-sdk/commit/582f2b816f975a6e1becac63b4327830b9c46698))
* **deps:** update plugin com.android.library to v8.13.2 ([#201](https://github.com/open-feature/kotlin-sdk/issues/201)) ([6e205c9](https://github.com/open-feature/kotlin-sdk/commit/6e205c9813c9856ea7254e2e5ab9748b646e20a3))
* **deps:** update plugin com.vanniktech.maven.publish to v0.37.0 ([#247](https://github.com/open-feature/kotlin-sdk/issues/247)) ([5ac781a](https://github.com/open-feature/kotlin-sdk/commit/5ac781a36ab47814c42158c5ea6833cabc76410a))
* **deps:** update plugin org.jetbrains.dokka to v2.2.0 ([#275](https://github.com/open-feature/kotlin-sdk/issues/275)) ([788c12b](https://github.com/open-feature/kotlin-sdk/commit/788c12b3a1398e55c36e968c502c2cd7a870ce56))
* **deps:** update plugin org.jetbrains.kotlinx.binary-compatibility-validator to v0.18.2 ([#266](https://github.com/open-feature/kotlin-sdk/issues/266)) ([96aeae5](https://github.com/open-feature/kotlin-sdk/commit/96aeae52d30f1f0e5ab655918cdb60ce5cc36321))
* extend from org renovate config ([#263](https://github.com/open-feature/kotlin-sdk/issues/263)) ([0dc2b1f](https://github.com/open-feature/kotlin-sdk/commit/0dc2b1fd1371bc80daa49bd2d1efc2531fa50980))


### 📚 Documentation

* fix link for Domains section in README ([#244](https://github.com/open-feature/kotlin-sdk/issues/244)) ([689485d](https://github.com/open-feature/kotlin-sdk/commit/689485d0e8b73710a0f0c14bfb062a35a18467eb))
* mark Logging as complete, Domains as in-progress in feature table ([#236](https://github.com/open-feature/kotlin-sdk/issues/236)) ([f50d9d9](https://github.com/open-feature/kotlin-sdk/commit/f50d9d9c342a1b319e223eb3b3e1074d81a60fcb))

## [0.8.0](https://github.com/open-feature/kotlin-sdk/compare/v0.7.2...v0.8.0) (2026-04-21)


### ⚠ BREAKING CHANGES

* Add hook data (binary breaking change) ([#228](https://github.com/open-feature/kotlin-sdk/issues/228))

### 🐛 Bug Fixes

* Update snapshot action to run on MacOS ([#227](https://github.com/open-feature/kotlin-sdk/issues/227)) ([b8cb0f2](https://github.com/open-feature/kotlin-sdk/commit/b8cb0f2a2d936369fae00d0e89624db496474610))


### ✨ New Features

* Add core logging infrastructure ([#217](https://github.com/open-feature/kotlin-sdk/issues/217)) ([a529a89](https://github.com/open-feature/kotlin-sdk/commit/a529a897f2c30c30b313bacfafc6f4255fd12c80))
* Add hook data (binary breaking change) ([#228](https://github.com/open-feature/kotlin-sdk/issues/228)) ([e7e29a5](https://github.com/open-feature/kotlin-sdk/commit/e7e29a58b8201d11ceb2c171a0f02f70e361da10))
* Add in iOS support ([#213](https://github.com/open-feature/kotlin-sdk/issues/213)) ([b418bf4](https://github.com/open-feature/kotlin-sdk/commit/b418bf4791cdbf384368d0eeb7343a578516c9d5))
* Add LoggingHook for evaluation logging ([#219](https://github.com/open-feature/kotlin-sdk/issues/219)) ([5f29ccc](https://github.com/open-feature/kotlin-sdk/commit/5f29ccc4d35c08a19ba5bdf0c138588ee587adf4))
* Add PII filtering controls to LoggingHook ([#221](https://github.com/open-feature/kotlin-sdk/issues/221)) ([8ba1d0c](https://github.com/open-feature/kotlin-sdk/commit/8ba1d0cd3511be9f366180bae2a5fffb892380a1))
* Add structured logging to Logger interface ([#233](https://github.com/open-feature/kotlin-sdk/issues/233)) ([2bd38d1](https://github.com/open-feature/kotlin-sdk/commit/2bd38d1ea11098f11b0c2d78d23ab1fb5fa864d6))


### 📚 Documentation

* Add comprehensive logging documentation ([#220](https://github.com/open-feature/kotlin-sdk/issues/220)) ([8a2aafc](https://github.com/open-feature/kotlin-sdk/commit/8a2aafc5150a728b87cb12ae8ec410a33814122f))
* fix inaccuracies in README code examples ([#235](https://github.com/open-feature/kotlin-sdk/issues/235)) ([bd58cb1](https://github.com/open-feature/kotlin-sdk/commit/bd58cb197db27499daf863db51e02d6d54a56f35))

## [0.7.2](https://github.com/open-feature/kotlin-sdk/compare/v0.7.1...v0.7.2) (2026-03-10)


### ✨ New Features

* MultiProvider tracking ([#209](https://github.com/open-feature/kotlin-sdk/issues/209)) ([601fcbd](https://github.com/open-feature/kotlin-sdk/commit/601fcbd431a7742b11480913abfc8381a794cbb0))


### 🧹 Chore

* remove temp ci job ([#214](https://github.com/open-feature/kotlin-sdk/issues/214)) ([da78bad](https://github.com/open-feature/kotlin-sdk/commit/da78badb212cacac19cd40bddeb7358bbd7159ac))

## [0.7.1](https://github.com/open-feature/kotlin-sdk/compare/v0.7.0...v0.7.1) (2026-01-16)


### 🐛 Bug Fixes

* call shutdown on previous provider when replacing ([#200](https://github.com/open-feature/kotlin-sdk/issues/200)) ([9619ab0](https://github.com/open-feature/kotlin-sdk/commit/9619ab0bbf5f53753d75fe59b48e4344b6bf2854))


### 🧹 Chore

* **deps:** update plugin com.android.library to v8.13.0 ([#179](https://github.com/open-feature/kotlin-sdk/issues/179)) ([491af0e](https://github.com/open-feature/kotlin-sdk/commit/491af0e4de91f16d2ffa5927d319deb59da4b2be))
* **deps:** update plugin org.jetbrains.dokka to v2.1.0 ([#192](https://github.com/open-feature/kotlin-sdk/issues/192)) ([50f864e](https://github.com/open-feature/kotlin-sdk/commit/50f864e7893f1377f266291006b33f0cc22aeaf9))
* update copyright to OpenFeature Maintainers ([#195](https://github.com/open-feature/kotlin-sdk/issues/195)) ([da47e54](https://github.com/open-feature/kotlin-sdk/commit/da47e54909bc1cfc77e2295b3d0ceb217d4193b9))
* update readme features ([#207](https://github.com/open-feature/kotlin-sdk/issues/207)) ([e10cb50](https://github.com/open-feature/kotlin-sdk/commit/e10cb50f421e11b1a13570ee22af877b6a28c7c3))

## [0.7.0](https://github.com/open-feature/kotlin-sdk/compare/v0.6.2...v0.7.0) (2025-09-17)


### ⚠ BREAKING CHANGES

* OpenFeatureProviderEvents are now data classes and need to be instantiated ([#170](https://github.com/open-feature/kotlin-sdk/issues/170))

### 🐛 Bug Fixes

* **deps:** update kotlin monorepo to v2.2.10 ([#161](https://github.com/open-feature/kotlin-sdk/issues/161)) ([8dcd870](https://github.com/open-feature/kotlin-sdk/commit/8dcd870195f61360464e94068f29bf11e49d5c1e))


### ✨ New Features

* Multi provider impl ([#168](https://github.com/open-feature/kotlin-sdk/issues/168)) ([807fcc1](https://github.com/open-feature/kotlin-sdk/commit/807fcc18e1a59c8eb08ec71b6e2aae81e6306ffc))
* Update ProviderEvents to match specifications ([#170](https://github.com/open-feature/kotlin-sdk/issues/170)) ([483f1bb](https://github.com/open-feature/kotlin-sdk/commit/483f1bb5ec4f4cef1a3a6378d28d3cec258f81b2))


### 🧹 Chore

* **deps:** update actions/checkout action to v5 ([#162](https://github.com/open-feature/kotlin-sdk/issues/162)) ([a585962](https://github.com/open-feature/kotlin-sdk/commit/a585962be39fe8bcfd8d08f17e181af31a1b356a))
* **deps:** update actions/setup-java action to v5 ([#174](https://github.com/open-feature/kotlin-sdk/issues/174)) ([b789313](https://github.com/open-feature/kotlin-sdk/commit/b7893138a97ea32f12bfc7a5039904ea7b9f8019))
* **deps:** update amannn/action-semantic-pull-request action to v6 ([#163](https://github.com/open-feature/kotlin-sdk/issues/163)) ([6b7fa1d](https://github.com/open-feature/kotlin-sdk/commit/6b7fa1d7fb6ad4910ed737ce0f70a1d975c284e4))
* **deps:** update browser-actions/setup-chrome action to v2 ([#175](https://github.com/open-feature/kotlin-sdk/issues/175)) ([6098e5a](https://github.com/open-feature/kotlin-sdk/commit/6098e5aeac0373b2d4b97a349175759e15424540))
* **deps:** update dependency gradle to v9 ([#176](https://github.com/open-feature/kotlin-sdk/issues/176)) ([bb1d63c](https://github.com/open-feature/kotlin-sdk/commit/bb1d63c97e852c1804ea0ef1282c213da3a69807))
* **deps:** update plugin com.android.application to v8.12.2 ([#143](https://github.com/open-feature/kotlin-sdk/issues/143)) ([7941bb9](https://github.com/open-feature/kotlin-sdk/commit/7941bb96b2ad886d15b561caadfe35ca2e05524a))
* **deps:** update plugin com.android.application to v8.13.0 ([#178](https://github.com/open-feature/kotlin-sdk/issues/178)) ([09dd988](https://github.com/open-feature/kotlin-sdk/commit/09dd988bdf27e419e36c5e37d588573a5b64aba4))
* **deps:** update plugin com.android.library to v8.12.2 ([#160](https://github.com/open-feature/kotlin-sdk/issues/160)) ([392cbb9](https://github.com/open-feature/kotlin-sdk/commit/392cbb9f3f4df57e2e041681b260cf3c6407672e))
* **deps:** update plugin org.jetbrains.kotlinx.binary-compatibility-validator to v0.18.1 ([#152](https://github.com/open-feature/kotlin-sdk/issues/152)) ([1392be3](https://github.com/open-feature/kotlin-sdk/commit/1392be35d7c93f7070c90b8613e28d5b56383aa3))


### 📚 Documentation

* Small fix for multiprovider ([#181](https://github.com/open-feature/kotlin-sdk/issues/181)) ([91d60bc](https://github.com/open-feature/kotlin-sdk/commit/91d60bccc7e4e13d5152b6bf4c00bbdcea033760))

## [0.6.2](https://github.com/open-feature/kotlin-sdk/compare/v0.6.1...v0.6.2) (2025-08-19)


### 🐛 Bug Fixes

* fix publication ([#166](https://github.com/open-feature/kotlin-sdk/issues/166)) ([c1284aa](https://github.com/open-feature/kotlin-sdk/commit/c1284aa1aa4c3e677b612735cd6830442884e193))

## [0.6.1](https://github.com/open-feature/kotlin-sdk/compare/v0.6.0...v0.6.1) (2025-08-18)


### 🐛 Bug Fixes

* setup java17 for release please ([#164](https://github.com/open-feature/kotlin-sdk/issues/164)) ([d84bd2a](https://github.com/open-feature/kotlin-sdk/commit/d84bd2a9838aa75e6ed7bd6240d2039ee774b5dd))

## [0.6.0](https://github.com/open-feature/kotlin-sdk/compare/v0.5.3...v0.6.0) (2025-08-18)


### ⚠ BREAKING CHANGES

> [!IMPORTANT]
> Before version 0.6.0 the Maven artifact's id was `android-sdk`. When upgrading to 0.6.0 or higher
> please do make sure to use the new artifact id, which is `kotlin-sdk`.
> 
> In version 0.6.0 the base package name has changed from `dev.openfeature.sdk` to
> `dev.openfeature.kotlin.sdk`. When upgrading to 0.6.0 or higher please update your imports
> accordingly.
> 
> **Example:** `import dev.openfeature.sdk.EvaluationContext` ->
> `import dev.openfeature.kotlin.sdk.EvaluationContext`.


* Kotlin Multiplatform support ([#148](https://github.com/open-feature/kotlin-sdk/issues/148))

### ✨ New Features

* Kotlin Multiplatform support ([#148](https://github.com/open-feature/kotlin-sdk/issues/148)) ([8eba3d7](https://github.com/open-feature/kotlin-sdk/commit/8eba3d772636877307eb955f566a01e311d74761))

## [0.5.3](https://github.com/open-feature/kotlin-sdk/compare/v0.5.2...v0.5.3) (2025-08-04)


### 🐛 Bug Fixes

* sonatype publishing secrets ([#157](https://github.com/open-feature/kotlin-sdk/issues/157)) ([28dd643](https://github.com/open-feature/kotlin-sdk/commit/28dd643a5e5b39a82ab40d2cfb18e43c0e366327))

## [0.5.2](https://github.com/open-feature/kotlin-sdk/compare/v0.5.1...v0.5.2) (2025-08-04)


### 🐛 Bug Fixes

* update SonarType Central credentials ([#155](https://github.com/open-feature/kotlin-sdk/issues/155)) ([3d648ec](https://github.com/open-feature/kotlin-sdk/commit/3d648ec6294efcca8fa3f7b9adb38c4dc15cc87b))

## [0.5.1](https://github.com/open-feature/kotlin-sdk/compare/v0.5.0...v0.5.1) (2025-08-04)


### 🐛 Bug Fixes

* update nexus publishing uris ([#153](https://github.com/open-feature/kotlin-sdk/issues/153)) ([53191d5](https://github.com/open-feature/kotlin-sdk/commit/53191d56a6c6c18e150e61281c6a983784dab809))

## [0.5.0](https://github.com/open-feature/kotlin-sdk/compare/v0.4.1...v0.5.0) (2025-07-29)


### ⚠ BREAKING CHANGES

* add evaluation details for finally hooks ([#136](https://github.com/open-feature/kotlin-sdk/issues/136))

### 🐛 Bug Fixes

* Immutability of context ([#151](https://github.com/open-feature/kotlin-sdk/issues/151)) ([4ba03b8](https://github.com/open-feature/kotlin-sdk/commit/4ba03b8e1ab67eb43bee5db790b71346aa2a8470))


### ✨ New Features

* add evaluation details for finally hooks ([#136](https://github.com/open-feature/kotlin-sdk/issues/136)) ([9847a52](https://github.com/open-feature/kotlin-sdk/commit/9847a52221dc91abe1a7d24b655b5c73925ee3c7))
* **sampleapp:** Adding sample app ([#132](https://github.com/open-feature/kotlin-sdk/issues/132)) ([d8b58b4](https://github.com/open-feature/kotlin-sdk/commit/d8b58b48ad1a89ab31e1f1c2d553e6c7c516f7a8))


### 🧹 Chore

* **deps:** update dependency gradle to v8.14.3 ([#98](https://github.com/open-feature/kotlin-sdk/issues/98)) ([62dcbde](https://github.com/open-feature/kotlin-sdk/commit/62dcbdedbb8c4d22cad3ea998d226998d92422be))

## [0.4.1](https://github.com/open-feature/kotlin-sdk/compare/v0.4.0...v0.4.1) (2025-03-11)


### 🐛 Bug Fixes

* ignore cancellation exceptions ([#134](https://github.com/open-feature/kotlin-sdk/issues/134)) ([d6ac0a4](https://github.com/open-feature/kotlin-sdk/commit/d6ac0a4eb4b49035360d5a186326842e541bc1e2))


### ✨ New Features

* add otel compatible telemetry signal ([#129](https://github.com/open-feature/kotlin-sdk/issues/129)) ([fc0ff3d](https://github.com/open-feature/kotlin-sdk/commit/fc0ff3d95403498696d25fdb8a4a4f29ea1b0248))

## [0.4.0](https://github.com/open-feature/kotlin-sdk/compare/v0.3.3...v0.4.0) (2025-03-05)


### ⚠ BREAKING CHANGES

* rework states and adapt spec v0.8 ([#117](https://github.com/open-feature/kotlin-sdk/issues/117))

### 🐛 Bug Fixes

* bring back provider eventing ([#124](https://github.com/open-feature/kotlin-sdk/issues/124)) ([06b6f6b](https://github.com/open-feature/kotlin-sdk/commit/06b6f6bef22c6ec55a07b686d13e848d1aad5857))
* **deps:** update dependency org.mockito.kotlin:mockito-kotlin to v5.4.0 ([#105](https://github.com/open-feature/kotlin-sdk/issues/105)) ([5bde444](https://github.com/open-feature/kotlin-sdk/commit/5bde4445a6bc6d6bfdaf7291b5eefd0cd4956ad5))


### 📚 Documentation

* add eventing section to read me ([#126](https://github.com/open-feature/kotlin-sdk/issues/126)) ([0921091](https://github.com/open-feature/kotlin-sdk/commit/09210914c217a1ebeb396e95ba2a5e0681892207))


### 🔄 Refactoring

* rework states and adapt spec v0.8 ([#117](https://github.com/open-feature/kotlin-sdk/issues/117)) ([458b564](https://github.com/open-feature/kotlin-sdk/commit/458b56424d9f9277e125c995234e742cd4873671))

## [0.3.3](https://github.com/open-feature/kotlin-sdk/compare/v0.3.2...v0.3.3) (2025-01-16)


### 🐛 Bug Fixes

* Coroutine resume bug ([#118](https://github.com/open-feature/kotlin-sdk/issues/118)) ([9cd73aa](https://github.com/open-feature/kotlin-sdk/commit/9cd73aa23a424e2622312b6063cfa7b616702d22))

## [0.3.2](https://github.com/open-feature/kotlin-sdk/compare/v0.3.1...v0.3.2) (2024-12-17)


### 🧹 Chore

* **deps:** update plugin io.github.gradle-nexus.publish-plugin to v2 ([#103](https://github.com/open-feature/kotlin-sdk/issues/103)) ([4443e0a](https://github.com/open-feature/kotlin-sdk/commit/4443e0a5eeb9ca4066f30a7039bce51a725c9cf7))

## [0.3.1](https://github.com/open-feature/kotlin-sdk/compare/v0.3.0...v0.3.1) (2024-12-17)


### ✨ New Features

* add flag evaluation metadata to evaluation details ([#111](https://github.com/open-feature/kotlin-sdk/issues/111)) ([6e9aa29](https://github.com/open-feature/kotlin-sdk/commit/6e9aa2977d6a47a600d0ccaad72d92b34b52d505))
* add support for tracking ([#114](https://github.com/open-feature/kotlin-sdk/issues/114)) ([3b7ce62](https://github.com/open-feature/kotlin-sdk/commit/3b7ce626af7c2d8058b0edece34a6353ec4df58a))


### 🔄 Refactoring

* use the noop-provider instead of null provider ([#112](https://github.com/open-feature/kotlin-sdk/issues/112)) ([1f59e3d](https://github.com/open-feature/kotlin-sdk/commit/1f59e3d2f0bca60fe71e2bc50deff29827ca22d6))

## [0.3.0](https://github.com/open-feature/kotlin-sdk/compare/v0.2.3...v0.3.0) (2024-04-08)


### ⚠ BREAKING CHANGES

* remove kotlinx.serialization dependency

### 🔄 Refactoring

* remove kotlinx.serialization dependency ([3145d6c](https://github.com/open-feature/kotlin-sdk/commit/3145d6c41359598e8565a19d576863df82de6f16))

## [0.2.3](https://github.com/open-feature/kotlin-sdk/compare/v0.2.2...v0.2.3) (2024-02-02)


### 🧹 Chore

* Remove AsyncClient and refactor extensions ([#96](https://github.com/open-feature/kotlin-sdk/issues/96)) ([53a0908](https://github.com/open-feature/kotlin-sdk/commit/53a0908ee5d2e2fbacbfca9ce22e92e2e5de2308))
* update readme ([#95](https://github.com/open-feature/kotlin-sdk/issues/95)) ([2f83367](https://github.com/open-feature/kotlin-sdk/commit/2f833679c0983d33ac0aecfdf172fff8175e4c82))


### 📚 Documentation

* changed emphasis of provider register disclaimer ([cce8368](https://github.com/open-feature/kotlin-sdk/commit/cce8368f090b335b7b29c66479aaebb44c58ca5b))


### 🔄 Refactoring

* Rename shutdown event to notready event ([#97](https://github.com/open-feature/kotlin-sdk/issues/97)) ([5a2bc63](https://github.com/open-feature/kotlin-sdk/commit/5a2bc6353d862597bdae7ca803ebd1f444601e12))

## [0.2.2](https://github.com/open-feature/kotlin-sdk/compare/v0.2.1...v0.2.2) (2024-01-15)


### 🐛 Bug Fixes

* setProviderAndWait does not hang on ProviderError ([#88](https://github.com/open-feature/kotlin-sdk/issues/88)) ([1d4c24f](https://github.com/open-feature/kotlin-sdk/commit/1d4c24f193589fa7d0c754308547a775a3b55856))


### ✨ New Features

* add getProviderStatus() function ([#84](https://github.com/open-feature/kotlin-sdk/issues/84)) ([b3ba673](https://github.com/open-feature/kotlin-sdk/commit/b3ba673807dbba6919a08ff47fdebd6ab0d2cceb))
* Update observeEvents() API ([#89](https://github.com/open-feature/kotlin-sdk/issues/89)) ([466115b](https://github.com/open-feature/kotlin-sdk/commit/466115bce5b0de978b47fe15ff29e8875083fb2d))


### 🧹 Chore

* fix MavenCentral badge ([e8eea26](https://github.com/open-feature/kotlin-sdk/commit/e8eea26b6e11fddd092a72b618a7e7eaaba567da))


### 📚 Documentation

* Update Events docs and signature ([#90](https://github.com/open-feature/kotlin-sdk/issues/90)) ([9ab5006](https://github.com/open-feature/kotlin-sdk/commit/9ab5006eb8c9945c68959efcd1722da2a2b522db))

## [0.2.1](https://github.com/open-feature/kotlin-sdk/compare/v0.2.0...v0.2.1) (2023-12-19)


### ✨ New Features

* downgrade the kotlin version so it's compatible with AGP 7.4 ([#83](https://github.com/open-feature/kotlin-sdk/issues/83)) ([8c3207a](https://github.com/open-feature/kotlin-sdk/commit/8c3207a1eba4be793fdcc87043f53ead05e314d5))
* set evaluation-context in setProviderAndWait() ([#80](https://github.com/open-feature/kotlin-sdk/issues/80)) ([e19dd88](https://github.com/open-feature/kotlin-sdk/commit/e19dd8893c8df98c49168af27ec44be43d542dcb))

## [0.2.0](https://github.com/open-feature/kotlin-sdk/compare/v0.1.0...v0.2.0) (2023-12-19)


### ⚠ BREAKING CHANGES

* Artifact name change ([#79](https://github.com/open-feature/kotlin-sdk/issues/79))

### 🐛 Bug Fixes

* **deps:** update dependency org.jetbrains.kotlinx:kotlinx-serialization-json to v1.6.2 ([#68](https://github.com/open-feature/kotlin-sdk/issues/68)) ([f7c7ab0](https://github.com/open-feature/kotlin-sdk/commit/f7c7ab0e7235533fc5f665ff6d383ea4522b25ad))


### ✨ New Features

* Make the eventing provider specific instead of being singleton ([#75](https://github.com/open-feature/kotlin-sdk/issues/75)) ([321f8be](https://github.com/open-feature/kotlin-sdk/commit/321f8be3201c4c7bf33ace1edb1b70e8efd352f8))


### 🧹 Chore

* Artifact name change ([#79](https://github.com/open-feature/kotlin-sdk/issues/79)) ([8c540e6](https://github.com/open-feature/kotlin-sdk/commit/8c540e6064bb79c1bf425bb006ad7e2b3b3a616e))
* Remove mentions of jitpack. Adjusts maven central instructions ([#78](https://github.com/open-feature/kotlin-sdk/issues/78)) ([1246d5d](https://github.com/open-feature/kotlin-sdk/commit/1246d5d1b53fc00898d3ac99cd750f0206ef11d6))
* Remove minify false  ([#77](https://github.com/open-feature/kotlin-sdk/issues/77)) ([f4ba35d](https://github.com/open-feature/kotlin-sdk/commit/f4ba35d34c19ddc3a7c4dd81ced01689766af4c3))

## [0.1.0](https://github.com/open-feature/kotlin-sdk/compare/v0.0.4...v0.1.0) (2023-11-08)


### ✨ New Features

* Add new error for type mismatch ([#64](https://github.com/open-feature/kotlin-sdk/issues/64)) ([95e910a](https://github.com/open-feature/kotlin-sdk/commit/95e910a23be8a55eda1218144e540a3221cd877f))


### 🧹 Chore

* update spec release link ([7888447](https://github.com/open-feature/kotlin-sdk/commit/7888447c968d911c4495a9e3bf027d1fcd739f70))
* update the release version badge on the readme ([#59](https://github.com/open-feature/kotlin-sdk/issues/59)) ([aa44c7f](https://github.com/open-feature/kotlin-sdk/commit/aa44c7f1bf1cf0922ad22d94b02693288be499d7))


### 🔄 Refactoring

* changing vars to vals ([#65](https://github.com/open-feature/kotlin-sdk/issues/65)) ([cdcb2df](https://github.com/open-feature/kotlin-sdk/commit/cdcb2df45fc956bc4f80d3273ea1cb5ba37446b9))
* make targeting key immutable ([#66](https://github.com/open-feature/kotlin-sdk/issues/66)) ([3ec73f2](https://github.com/open-feature/kotlin-sdk/commit/3ec73f243a650021464e872b6593fef7677d2153))

## [0.0.4](https://github.com/open-feature/kotlin-sdk/compare/v0.0.3...v0.0.4) (2023-10-16)


### 📚 Documentation

* add release instructions ([#57](https://github.com/open-feature/kotlin-sdk/issues/57)) ([8d87712](https://github.com/open-feature/kotlin-sdk/commit/8d877122449b3f298a71f336b84033fc43c879bd))

## [0.0.3](https://github.com/open-feature/kotlin-sdk/compare/v0.0.2...v0.0.3) (2023-10-12)


### 🐛 Bug Fixes

* **deps:** update dependency org.jetbrains.kotlinx:kotlinx-serialization-json to v1.6.0 ([#39](https://github.com/open-feature/kotlin-sdk/issues/39)) ([714dd05](https://github.com/open-feature/kotlin-sdk/commit/714dd058b6781f1eb7addb67de2905cab47b76df))
* **deps:** update dependency org.mockito.kotlin:mockito-kotlin to v5.1.0 ([#10](https://github.com/open-feature/kotlin-sdk/issues/10)) ([695c380](https://github.com/open-feature/kotlin-sdk/commit/695c3809c136f29e8682edc0a50b18f5938e252c))
* Release please handle versioning ([#47](https://github.com/open-feature/kotlin-sdk/issues/47)) ([bc249c5](https://github.com/open-feature/kotlin-sdk/commit/bc249c50225955fbda3319d490b188ddc399f0b7))


### 🧹 Chore

* add missing language to a code block ([028d880](https://github.com/open-feature/kotlin-sdk/commit/028d880a691151b784e7404dfab7e8611a62f599))
* **deps:** update actions/cache action to v3 ([#18](https://github.com/open-feature/kotlin-sdk/issues/18)) ([9db4359](https://github.com/open-feature/kotlin-sdk/commit/9db4359b31d5cd06ab01957c5a965e357742cef4))
* **deps:** update actions/checkout action to v3 ([#19](https://github.com/open-feature/kotlin-sdk/issues/19)) ([8299d5f](https://github.com/open-feature/kotlin-sdk/commit/8299d5fc92f2458cb720f0ab71212e70cac528d1))
* **deps:** update actions/checkout action to v4 ([#43](https://github.com/open-feature/kotlin-sdk/issues/43)) ([17d31e4](https://github.com/open-feature/kotlin-sdk/commit/17d31e40d773bea66d087b95e8339020e7dd7c3b))
* **deps:** update actions/setup-java action to v3 ([#22](https://github.com/open-feature/kotlin-sdk/issues/22)) ([8969edf](https://github.com/open-feature/kotlin-sdk/commit/8969edfca4bf7e58560bdec987709115bb703a72))
* **deps:** update dependency gradle to v8.3 ([#14](https://github.com/open-feature/kotlin-sdk/issues/14)) ([e59e2c1](https://github.com/open-feature/kotlin-sdk/commit/e59e2c1b13a359d22cf365d530e5fc9f68a3ca3c))
* **deps:** update kotlin monorepo to v1.9.10 ([#11](https://github.com/open-feature/kotlin-sdk/issues/11)) ([04717a1](https://github.com/open-feature/kotlin-sdk/commit/04717a192d4d54f2af9e289a5aaaca26da83798c))
* **deps:** update plugin org.jlleitschuh.gradle.ktlint to v11.5.1 ([#12](https://github.com/open-feature/kotlin-sdk/issues/12)) ([bdf5abb](https://github.com/open-feature/kotlin-sdk/commit/bdf5abb6192ee6d9062694fc03099ddb848de00e))
* **deps:** update plugin org.jlleitschuh.gradle.ktlint to v11.6.0 ([#45](https://github.com/open-feature/kotlin-sdk/issues/45)) ([6f0ad55](https://github.com/open-feature/kotlin-sdk/commit/6f0ad559a8a13a53f1948008b109506fd72c3db2))
* **deps:** update plugin org.jlleitschuh.gradle.ktlint to v11.6.1 ([#51](https://github.com/open-feature/kotlin-sdk/issues/51)) ([c66558a](https://github.com/open-feature/kotlin-sdk/commit/c66558a88710e146c6dc9d0cde047afd94820bdf))
* move release please managed artifacts ([#53](https://github.com/open-feature/kotlin-sdk/issues/53)) ([d19f2c5](https://github.com/open-feature/kotlin-sdk/commit/d19f2c505d69292f338ee80bec7acbf772aeb389))
* release please should use package "." ([#48](https://github.com/open-feature/kotlin-sdk/issues/48)) ([150883b](https://github.com/open-feature/kotlin-sdk/commit/150883bff037e64ea0383488c728e1627b46edde))


### 📚 Documentation

* add develop hook section ([4cfef58](https://github.com/open-feature/kotlin-sdk/commit/4cfef58b612ffdea12bff8e4d4060dfaad93f8ae))
* update install instructions ([#38](https://github.com/open-feature/kotlin-sdk/issues/38)) ([d7f504e](https://github.com/open-feature/kotlin-sdk/commit/d7f504e44bf1a896286c68b0b0df687b012e73d6))
* update jitpack link ([#42](https://github.com/open-feature/kotlin-sdk/issues/42)) ([1ed69d2](https://github.com/open-feature/kotlin-sdk/commit/1ed69d2b03c127e53e57252a47af1241337ed848))
* Update README according to latest template ([#41](https://github.com/open-feature/kotlin-sdk/issues/41)) ([ca30073](https://github.com/open-feature/kotlin-sdk/commit/ca3007333a4fe09a4e7ec439150beaf9814c6c5a))
* Update README.md ([#44](https://github.com/open-feature/kotlin-sdk/issues/44)) ([2b91c75](https://github.com/open-feature/kotlin-sdk/commit/2b91c7524fbb97d2c520455243cc5f2567690f5a))

## [0.0.2](https://github.com/open-feature/kotlin-sdk/compare/v0.0.1...v0.0.2) (2023-08-21)


### 🐛 Bug Fixes

* Test release please with feat. ([#21](https://github.com/open-feature/kotlin-sdk/issues/21)) ([fad1fc4](https://github.com/open-feature/kotlin-sdk/commit/fad1fc468aa298268e51ed3a2e6a2e65b2f9fcef))


### 🧹 Chore

* **main:** release 1.0.0 ([#31](https://github.com/open-feature/kotlin-sdk/issues/31)) ([8194fe0](https://github.com/open-feature/kotlin-sdk/commit/8194fe02feb0888cbfd69a24af77c3513cdf0759))
