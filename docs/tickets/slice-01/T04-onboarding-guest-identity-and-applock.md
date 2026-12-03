# T04: 3-Step Onboarding (`guest_<UUID>`), PIN + `BiometricPrompt` & `FLAG_SECURE`

**Prerequisites:** T02, T03
**Contracts:** [slice-01-contracts.md §1.4 & §4.2](../../designs/slice-01-contracts.md)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/ui/onboarding/OnboardingViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/onboarding/OnboardingScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/applock/AppLockViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/applock/AppLockScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/MainActivity.kt` (`FLAG_SECURE` / `setRecentsScreenshotEnabled(false)` + `ProcessLifecycleOwner` background timestamp)
- `app/src/test/java/com/vghost/dairysathiapp/ui/OnboardingAndAppLockTest.kt`

## Formal Invariants & Verification
- 3-Step Onboarding: (1) Language cards, (2) Owner Name (`>= 2` trimmed chars) + optional Farm/Village/Co-op, (3) Add First Animal / Restore Backup / 4-step Spotlight.
- Atomic Room write of `farmers` (`guest_<UUID>`) + `user_preferences` (`onboarding_completed = 1`).
- `BiometricPrompt` cannot be enabled without an active 4-digit PIN.
- Persisted `last_backgrounded_epoch_ms` + `is_locked` enforce `15`-minute auto-lock across process death/reboot.
- `5` failed PIN attempts trigger `30s` persisted `lockout_until_epoch_ms` blocking both PIN and Biometric unlock.
