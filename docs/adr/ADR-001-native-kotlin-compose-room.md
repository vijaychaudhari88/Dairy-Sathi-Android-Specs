# ADR-001: Native Kotlin + Jetpack Compose + Room Architecture

- **Status**: Accepted
- **Date**: 2026-12-02
- **Scope**: Dairy Sathi Android Application

---

## Context

Dairy Sathi is a personal, offline-first dairy herd and milk ledger application built for rural Indian barn conditions:
- **Connectivity**: Must operate 100% offline with zero cloud or network dependency during 4:00 AM milking and field operations.
- **Locale & Ergonomics**: Must support Gujarati (`gu-IN` primary), Hindi (`hi-IN`), and Indian English (`en-IN`) with generous Indic typography (`1.45–1.6x` line-height, `+30%` label buffer), `60dp` minimum touch targets in the bottom-40% dominant thumb reach zone, a `7:1` Sunlight Flat Theme (solid `2px` borders, zero shadows), and a low-glare 4:00 AM Night Vision Dark Theme.
- **Domain Integrity**: Biological rules (species gestation windows, `<30d` cattle-only dehorning cap), sold-first reverse milk allocation, Indian `₹` lakhs/crores accounting, and hard safety locks (male exclusion, active drug milk withdrawal, quarantine) require strict compile-time types and deterministic unit-tested logic.
- **Build Environment**: Developed and compiled directly on-device via AntiGem `adev`.

---

## Decision

Build Dairy Sathi as a **native Android application** (explicitly **NOT** a Progressive Web App / PWA) using:
1. **Language & SDK**: **Kotlin** (`2.4.21`) targeting **Android SDK 36** (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, AGP `9.5.1`, Gradle `9.9.0`).
2. **UI Layer**: **Jetpack Compose** (`composeBom = 2026.09.00` + Material 3) for deterministic declarative rendering, strict custom theme tokens (Sunlight Flat & 4:00 AM Night Vision), and full control over Indic script metrics and `60dp` barn touch targets.
3. **Persistence Layer**: **Room** (local SQLite with compile-time SQL verification and typed DAOs/entities) for durable offline-first herd, breeding, health/withdrawal, and milk ledger storage.
4. **Pure Domain Layer (`domain/`)**: All dairy, yield, ration, financial, and safety-lock logic implemented in pure Kotlin without Android or LLM dependencies, enabling fast JVM unit testing.
5. **On-Device Build & Verification**: Compiled and verified on-device via AntiGem `adev`:
   - `adev ./gradlew testDebugUnitTest`
   - `adev ./gradlew assembleDebug` (using `--no-daemon` when device RAM is tight)

---

## Consequences

### Positive
- **True Offline-First Reliability**: Native Room/SQLite persistence and local Compose UI avoid browser cache eviction, WebView overhead, and network stalls in the barn.
- **Deterministic Correctness**: Strongly typed Kotlin domain models and Room schemas prevent invalid states (e.g., selling milk during drug withdrawal, logging calving for male animals).
- **Predictable Barn UI**: Direct Compose layout primitives guarantee `60dp` touch targets, zero-shadow `2px` high-contrast borders, and proper Gujarati/Hindi font rendering.
- **Fast Verification Gate**: Pure Kotlin `domain/` unit tests execute rapidly via `adev ./gradlew testDebugUnitTest`, paired with full APK verification via `adev ./gradlew assembleDebug`.

### Trade-Offs
- **Android-Only Target**: Native Kotlin + Compose targets Android (`minSdk = 26+`) rather than cross-platform web browsers.
- **On-Device Build Resource Constraints**: Running Gradle/Kotlin compilation on-device requires mindful memory management (e.g., `--no-daemon` when RAM is constrained) and keeping all project and temporary files inside `$HOME/AndroidProjects/dairy-sathi` and `$TMPDIR`.
