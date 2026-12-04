# T05: Heat & AI Quick/Detailed Forms, `48h` Proxy Heat Modal & `36h` Auto-Fail UI

**Prerequisites:** `T02`, `T03`
**Contracts:** [slice-02-contracts.md §4](../../designs/slice-02-contracts.md#4-ui-mvi--compose-test-tag-contracts-comvghostdairysathiappui)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/HeatFormScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/HeatFormViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/AiFormScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/AiFormViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/i18n/BarnStrings.kt`
- `app/src/test/java/com/vghost/dairysathiapp/ui/HeatAndAiFormTest.kt`

## Formal Invariants & Verification
- Barn UI protocol: `60.dp` touch targets, `72.dp` primary Save CTA (`#111827` fill + `#FFFFFF` `contentColor` in Sunlight Flat; `#F59E0B` fill + `#000000` `contentColor` in Night Vision), `FlowRow` Indic chips (`1.5x` line-height, `+30%` buffer), `statusBarsPadding()` + `navigationBarsPadding()` + `imePadding()`.
- Zero `#E3F2FD` blue or `#22C55E` green in `NIGHT_VISION` (`#1A0505` + `#7F1D1D` + `#F59E0B`/`#FCA5A5`).
- `form_drafts` `30s`/`1,000ms` auto-save + `withContext(NonCancellable)` flush on `ON_STOP`/`onCleared()`, and `DisposableEffect` `close()` on non-AndroidViewModel holders.
- Stable tags: `HEAT_FORM_*` and `AI_FORM_*` (`AI_FORM_INBREEDING_BANNER`, `AI_FORM_PROXY_HEAT_MODAL`, `AI_FORM_AUTO_FAIL_DIALOG`).
- All Slice 2 labels/errors registered in `BarnStringKeys` (`gu-IN` / `hi-IN` / `en-IN`).
