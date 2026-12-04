# T08: Slice 2 Robolectric Visual Proof (`w360dp`/`w412dp` `1.0x`/`1.5x`) & E2E Integration Gate

**Prerequisites:** `T01..T07`
**Contracts:** [CONSTRAINTS.md §6](../../../CONSTRAINTS.md#6-slice-1-ratcheted-guardrails-inherited-by-slice-2), [system.md §4](../../../.interface-design/system.md#4-slice-1-on-device-ergonomic--edge-to-edge-invariants-slice-2)

## Target Files
- `app/src/test/java/com/vghost/dairysathiapp/ui/Slice2BarnVisualProofTest.kt`
- `app/src/test/java/com/vghost/dairysathiapp/integration/Slice2BreedingE2ETest.kt`

## Formal Invariants & Verification
- Robolectric `ui-test-junit4` across `w360dp-h800dp-xhdpi` and `w412dp-h915dp-xxhdpi` at `1.0x` and `1.5x` font scaling in both `SUNLIGHT_FLAT` and `NIGHT_VISION`:
  - `>= 60.dp` touch targets, `72.dp` `#111827`/`#FFFFFF` CTA non-zero text bounds, `>= 16.dp` FAB clearance above `BarnBottomNavBar`, `FlowRow` containment, and zero raw English enum keys under `gu-IN` / `hi-IN`.
- E2E Integration tests: `v3 -> v4` migration with `PRE_ACTION` backup, Heat → 48h Proxy → 36h Auto-Fail → Positive PD → Twin Calving → `24h` Undo → Category F cascade, and `adev ./gradlew testDebugUnitTest --no-daemon && adev ./gradlew assembleDebug --no-daemon` green.
