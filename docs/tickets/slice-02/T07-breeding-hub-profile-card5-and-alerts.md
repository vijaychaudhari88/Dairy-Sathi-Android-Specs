# T07: Tab 3 Breeding Hub KPIs, `[Mark as Barren]`, Profile Card 5 Timeline & Alerts

**Prerequisites:** `T03`, `T04`, `T05`, `T06`
**Contracts:** [slice-02-contracts.md §4](../../designs/slice-02-contracts.md#4-ui-mvi--compose-test-tag-contracts-comvghostdairysathiappui)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/BreedingHubScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/BreedingHubViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/animals/AnimalDetailScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/home/HomeScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/navigation/BarnNavigation.kt`
- `app/src/test/java/com/vghost/dairysathiapp/ui/BreedingHubAndTimelineTest.kt`

## Formal Invariants & Verification
- Tab 3 (`સંવર્ધન/આરોગ્ય`) transitions from Slice 1 stub to live `BREEDING_HUB_*` with `2×2` KPI tiles (`28.sp–32.sp` bold `Roboto Mono` `tabular-nums`, `#F8FAFC` fills, `4.dp` semantic accents), Barren/Repeat-Breeder watchlist, and `[Mark as Barren]` modal.
- Animal Profile Card 5 renders lactation-grouped vertical timeline (`Heat -> AI -> PD -> Calving`) with `🤖 Auto` / `✓ Verified` / `⚠️ No heat recorded` badges and `Sex.MALE` exclusion banner.
- Read-time `BreedingAlertEvaluator` + `AlertPrioritySorter` (`Red=0, Orange=1, Yellow=2`) wired to Home carousel & Tab 3 (`Alerts 1, 2, 3, 4, 5/11, 8/9/10, 17`, Cow-calf dehorning Day `14–29`).
