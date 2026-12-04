# Dairy Sathi — Domain Glossary & Rules (`GLOSSARY.md`)

Canonical domain terminology, multilingual barn vocabulary, biological constraints, deterministic formulas, and hard safety locks for Dairy Sathi. All calculations and rule enforcement live in pure deterministic Kotlin inside `domain/`.

---

## 1. Multilingual Barn Vocabulary

Primary locale is Gujarati (`gu-IN`), alongside Hindi (`hi-IN`) and Indian English (`en-IN`). UI layouts must budget `1.45–1.6x` line-height and `+30%` horizontal label width for Indic script ascenders, descenders, and expansion.

| Canonical Term | Gujarati (`gu-IN`) | Hindi (`hi-IN`) | Definition |
| :--- | :--- | :--- | :--- |
| **Heat (Estrus)** | **વેતર** (Vetar) | **हीट / मद** | Fertile estrus window indicating readiness for breeding / AI. |
| **Calving** | **વિયાણ** (Viyan) | **ब्याना** | Parturition event ending gestation and initiating a lactation cycle. |
| **AI (Artificial Insemination)** | **કૃત્રિમ બીજદાન / બીજદાન** | **कृत्रिम गर्भाधान** | Recorded breeding event tied to a female animal in heat. |
| **Pregnant** | **ગાભણ** (Gabhan) | **गाभिन** | Confirmed gravid female carrying an active gestation. |
| **Dry / Dry-off** | **વસૂકેલ / દૂધ બંધ કરવું** | **सूखा / दूध सुखाना** | Non-lactating state or transition out of active milking prior to calving. |
| **Cattle** | **ગાય** | **गाय** | Bovine (*Bos indicus* / *Bos taurus* / crossbred). |
| **Buffalo** | **ભેંસ** | **भैंस** | Water buffalo (*Bubalus bubalis*). |
| **Calf** | **વાછરડું / પાડું** | **बछड़ा / पड़िया** | Young offspring (cattle or buffalo) prior to maturity. |
| **Milk Withdrawal** | **દવા પ્રતિબંધ અવધિ** | **दवा निकासी अवधि** | Mandatory post-treatment period during which milk cannot be sold. |
| **Quarantine** | **અલગ રાખવું / ક્વોરેન્ટાઇન** | **क्वारंटाइन / पृथकवास** | Isolation status for sick, newly acquired, or exposed animals. |
| **Barn Units & Formats** | `L`, `kg`, `₹1,50,000`, `DD/MM/YYYY` | `L`, `kg`, `₹1,50,000`, `DD/MM/YYYY` | Metric volume/mass, Indian lakhs/crores grouping, day-first dates. |

---

## 2. Species Biological Rules

### 2.1 Gestation & Calving Thresholds
Expected calving dates and premature-calving validation are species-specific:

| Species | Standard Gestation | Minimum Viable Gestation | Notes |
| :--- | :--- | :--- | :--- |
| **Cattle** | **`280d`** | **`250d`** | Expected calving = breeding date + `280` days; calving `< 250d` is flagged/blocked as invalid or premature abortion event. |
| **Buffalo** | **`310d`** | **`270d`** | Expected calving = breeding date + `310` days; calving `< 270d` is flagged/blocked as invalid or premature abortion event. |

### 2.2 Calf Dehorning Cap (`<30d` Cattle-Only)
- **Rule**: Dehorning is permitted **only** for **Cattle** calves strictly younger than **`30` days (`ageDays < 30`)**.
- **Hard Blocks**:
  - **Species block**: Never applicable to **Buffalo** calves.
  - **Age cap block**: Blocked once a cattle calf reaches `>= 30` days of age.

---

## 3. Milk Yield & Sold-First Reverse Allocation

Dairy Sathi uses a **sold-first reverse allocation** model so commercial sales and calf/waste deductions determine remaining household milk deterministically:

```text
Home = Total - Sold - Calf - Waste
```

- **`Total`** (`L`): Total milk collected for the animal/herd in the milking session or day.
- **`Sold`** (`L`): Milk dispatched/sold commercially (dairy cooperative, vendor, or direct buyer).
- **`Calf`** (`L`): Milk fed directly to calves.
- **`Waste`** (`L`): Discarded milk (spillage, mastitis, colostrum excess, or milk under active **drug withdrawal**).
- **`Home`** (`L`): Residual milk retained for household consumption.
- **Validation Invariant**: All components must be `>= 0.0`, and `Sold + Calf + Waste <= Total` so `Home >= 0.0`. All arithmetic is computed in deterministic Kotlin in `domain/`.

---

## 4. Hard Biological & Safety Locks

These locks must be enforced at both the `domain/` rule layer (infallible validation) and the UI layer (disabling/blocking restricted actions with clear localized explanations):

1. **Male Animal Exclusion**:
   - Male animals (`Sex.MALE`) are strictly blocked from all female-only workflows: **Heat (`વેતર`)**, **AI / Breeding**, **Pregnancy tracking**, **Calving (`વિયાણ`)**, **Dry-off**, and **Milking / Milk Yield logging**.
2. **Active Drug Milk Withdrawal Lock**:
   - Any animal with an active veterinary treatment whose milk withdrawal period has not elapsed (`currentDate <= withdrawalEndDate`) is **strictly blocked from commercial milk sales (`Sold = 0` enforced)**.
   - Milk produced during an active withdrawal period must be routed to `Waste` (or non-commercial handling per veterinary guidance) and cannot enter the sellable pool.
3. **Quarantine Lock**:
   - Any animal currently marked in **Quarantine** is **strictly blocked from sales, dispatches, or herd transfers** until quarantine is explicitly cleared.

---

## 5. Animal Master Identity, Lineage & Lifecycle Rules (`schema_v3.2.0`)

- **`animal_id`**: Immutable UUID primary key.
- **`tag_number`**: Optional, globally unique across all animals (active + archived/trash), immutable once set (`^[A-Z0-9-]+$`, max `20 chars`, validated via `ON_BLUR` duplicate check). Changing a physical ear tag uses **Replace Tag**, which moves the old tag into `previous_tags` and never silently overwrites history.
- **`name` & Display Label**: Active-unique vernacular name (`2–50 chars`), rendered canonically as `Name (Tag)` when tagged.
- **`species` Lock**: Locked after creation (`Cow` = `280d` gestation / `Buffalo` = `310d` gestation); breed picker is strictly filtered by selected species.
- **Lineage**: Optional `mother_id` and `father_id` foreign keys referencing `animals.animal_id`.
- **Age Estimators**: Three mutually explicit estimation modes: `actual` (exact DOB), `age_group_estimate`, and `lactation_estimate`.
- **Entry Modes**: **Quick Mode** (`6` core fields) vs. **Detailed Mode** (`9` sections).
- **7-Day Purchased Grace Period**: Newly purchased animals enter a 7-day grace window (`is_grandfathered = false`); on Day 8, `is_grandfathered` flips to `true`.
- **Local Photo Compression**: Target `< 200 KB` (`500 KB` hard cap), EXIF-stripped local file storage.
- **30-Day Soft-Delete Trash**: Recursive soft-delete into `deletion_metadata` with a `30-day` recovery window before permanent purge; archived animals are strictly read-only.

---

## 6. Offline Identity, Security, Backup, Search & Barn UI Invariants

- **Offline Guest Identity**: 3-step Golden Path Onboarding (Language Cards → Owner Name `>= 2 chars` + optional Farm/Village/Co-op → First Animal / Restore / 4-step Spotlight) initializes `guest_<UUID>` in Room SQLite (`farmers` + `user_preferences`).
- **App Lock & Destructive Guards**: Optional 4-digit locally hashed PIN + `BiometricPrompt`, `15-minute` auto-lock timeout, `30s` failed-attempt lockout, Recent Apps preview blur, and graduated `"DELETE"` / Tag-ID confirmation.
- **Backup & Recovery**: Manual JSON/CSV/ZIP export & restore (`Documents/DairySathi/Backups/`), automated daily `02:00 AM` `WorkManager` rolling backups (`1–10` retention), mandatory `7-day` `PreAction` snapshots, optional Google Drive (`drive.file`) backup, and schema migration rollback guard.
- **Draft Auto-Save (`form_drafts`)**: `30s` periodic / `1,000ms` debounce auto-save with `7-day` retention.
- **Offline Search**: `< 50ms` Room `@Fts4` (`contentEntity = AnimalEntity::class`, `minSdk = 26` / `16 KB` safe) + Latin-to-Gujarati/Devanagari phonetic transliteration & bounded Levenshtein (`1–2` edit distance, `<= 200` candidates) fuzzy search (`300ms` debounce, `>= 2 chars` query).
- **Localization Cascade & Typography**: `gu-IN` (default) → `hi-IN` → `en-IN` (shown with inline `"EN"` badge) fallback cascade; `Inter` + `Noto Sans Gujarati` + `Noto Sans Devanagari` + tabular `Roboto Mono`; LTR locked; `1.45–1.6x` line-height; `+30%` horizontal width buffer; `< 100ms` theme/locale hot-swap; language toggle isolated from Top Header Bar; currency stored as `Long` paise (`₹1,50,000`).
- **Barn Chrome & Themes**: `60dp` Top Header (`60dp × 60dp` hit boxes, `16dp` buffers, max `2` right slots), `60dp` zero-animation Bottom Nav (`4` MVP tabs → `5` V2 tabs, `10ms` haptic, `16dp` FAB clearance), `280dp` Hamburger Drawer (`schema_v3.2.0` footer), Context-aware FAB (`56dp` Normal / `64dp` Large, `1s` long-press `50ms` haptic for Quick Actions with `>= 3` pinned actions, hidden on forms/settings). **7:1 Sunlight Flat** (`#FFFFFF` canvas, `#F8FAFC` cards, `1.dp` dividers / `2.dp` structural `#111827`/`#CBD5E1` borders, `0.dp` shadow, no light-gray text `#111827`/`#374151`) vs. **4:00 AM Night Vision Dark** (`#000000` canvas, `#1A0505` cards, `1.dp–2.dp` `#7F1D1D` borders, `#FCA5A5` high-contrast red text `>= 7:1`, `#F59E0B` amber FAB, zero blue/white light, red-tint media filter).
- **Alert Priority Ranking**: Read-time deterministic sort `(severityRank ASC [Red=0, Orange=1, Yellow=2], dueOrExpiryEpochDay ASC, animalName ASC, animalId ASC)`.

---

## 7. Slice 2: Daily Life Clock, Breeding, Pregnancy Diagnosis & Calving Glossary

### 7.1 Canonical Domain & State Terms
- **Daily Life Clock**: Deterministic age-category and time-dependent evaluator driven by `dob_epoch_day` against `EffectiveUtcClock` (`max(lastKnownServerNormalizedAt, anchorUtcMs + elapsedRealtimeDelta)`) dynamically on read (`ageDays = todayEpochDay - dobEpochDay`) and persisted daily at `02:00 AM` via `WorkManager` (and on app launch if `>24h` stale). Transitions `Calf` (`0–209d` / `0–6m`) → `Weaner` (`210–394d` / `7–12m`) → `Heifer` (`395+d` / `13+m` female) / `Young Bull` (`395–729d` / `13–24m` male) → `Bull` (`730+d` / `25+m` male); Heat/AI/Calving are hard-blocked `< 450d` (`15m`), and Milk production is hard-blocked `< 730d` (`24m`). A `48m` nulliparous `Heifer` fires a `"Low Fertility"` advisory without changing `age_group`; first calving refines `ESTIMATED` DOB to `REFINED`.
- **Heifer-to-Adult Gate**: A `Heifer` (`395+d` nulliparous female) upgrades to `Adult` (`Cow` or `Buffalo`) **strictly** upon saving a `CalvingRecord` (live birth or premature live birth `>=250d` Cow / `>=270d` Buffalo, or full-term stillbirth `>=260d` Cow / `>=290d` Buffalo without `skip_lactation_increment`). Never triggered by age alone, positive PD alone, abortion (`<250d` Cow / `<270d` Buffalo), or `Stillbirth + Prolapse` (`skip_lactation_increment = true`).
- **Adult Female Multi-Stage (`production_status`)**: Normalized active stage set (`Milking`, `Dry`, `Pregnant`, `Open`, `Barren`, `Recently Calved` 7-day temporary overlay) partitioned by `dimension` (`LACTATION` | `REPRODUCTION` | `POST_PARTUM`) with SQLite-enforced mutual exclusions (`Milking ⊕ Dry` and `Pregnant ⊕ Open ⊕ Barren`). Governed by `milking_override` (`Auto` | `Yes` | `No`).
- **Barren & Repeat Breeder**: Watchlist/alert triggers at `365d` post-calving with no heat/AI (Alert 8/12 Orange), `730d` post-calving with no confirmed pregnancy (Alert 9/12 Red), or `consecutive_ai_failures >= 3` (Alert 10 Repeat Breeder). Formal `Barren` stage is applied via `[Mark as Barren]` with a mandatory reason (`Age`, `Repeat Breeder`, `Vet Diagnosis`, `Unknown`), suppresses Heat Expected and Breeding Pending alerts, and reverses via Category C prompts or automatically on Positive PD / Calving.
- **Weighted Moving Average (WMA) Heat Predictor**: Computes expected cycle length across the last `3–5` intervals (excluding `<10d` split-heat and `>45d` missed-cycle outliers) using weights `Strong/Very Strong = 1.5x`, `Moderate/Proxy/Auto = 1.0x`, `Weak = 0.7x`, `Silent = 0.5x`, falling back to `21d` (Cow) or `22d` (Buffalo) when `<2` intervals exist.
- **Night-Aware Optimal AI Window**: Target service window `12–18h` post-heat onset (`6–18h` / `12–18h` traffic-light Green `#22C55E`; `0–12h` or `18–24h` Yellow; `>24h` Red). Any calculated `Window_Start` falling between `19:00` and `06:00` (`07:00`) automatically shifts to `06:00–07:00 AM` the next morning (configurable `ai_service_start_hour = 7`, `ai_service_end_hour = 19`).
- **48-Hour Backward Proxy Heat Linking**: When saving an `ai_records` row with no `heat_records` entry in the preceding `48h`, prompts `[Auto-Create Proxy Heat]` (`AI_Timestamp - 12h` clamped backward to `19:00` on `D-1` if outside `07:00–19:00`, linking any existing non-deleted `heat_records` on that day; otherwise inserting `is_auto_generated = true`, `entry_method = 'auto_from_ai'`, `generated_from_ai_id = ai_id`, blue `🤖 Auto` badge), `[Skip / Save AI Only]` (`heat_record_missing = true`, `⚠️ No heat record`), or `[Manual Heat Entry]`.
- **36-Hour Split-Service Merge vs. Auto-Fail Cascade**: A second AI `<36h` after a pending AI merges as a split/double insemination in the same cycle without incrementing failures. Any subsequent Heat or AI at `>=36h` (or Heat return `>=18d` Cow / `>=20d` Buffalo) auto-fails the pending AI (`pd_test_result = 'Negative'`), increments `consecutive_ai_failures += 1`, keeps `Open`, and clears the PD Test Due alert.
- **Pregnancy Diagnosis (PD) Windows & ECD**: `<21d` post-AI hard block; `21–59d` early soft warning (`<=200`-char `override_reason`); `60–90d` optimal green window (`75d` default PD Test Due alert, escalating Yellow `75–79d` → Orange `80–84d` → Red `85+d`); `>100–120d` late warning. Positive PD locks `conception_date = ai_date`, computes `expected_calving_date` (`ai_date + 280d` Cow / `+310d` Buffalo), and schedules Calving Expected (`-5 to -7d`) and 3-Phase Dry-Off (`Dry_Target_Date = ECD - 75d` Cow / `-90d` Buffalo).
- **Calving (`વિયાણ`) & Gestation Bounds**: Cow standard `280d` (`260–300d` strict calving window; `250–320d` allowed linked-AI calving range; `<250d` routed to Abortion/Pregnancy Loss) vs. Buffalo standard `310d` (`290–330d` strict calving window; `270–350d` allowed linked-AI calving range; `<270d` routed to Abortion/Pregnancy Loss), `>=240d` minimum inter-calving interval, `1–5` delivery ease scale, Retained Placenta (`12h` check & `18h` non-dismissible Red Alert 17), Twin dual-calf creation (`calf_details` + two `animals` rows with `Calf1.Tag != Calf2.Tag`), and atomic newborn calf creation (`[MotherName]-C[Lactation#]`).
- **Validation Categories A–F**: `A` (Hard Block — zero override), `B` (Soft Warning + mandatory `<=200`-char `override_reason`; future event dates hard-blocked), `C` (Two-Step Auto-Correct prompt), `D` (Smart Prerequisite prompt; relaxed during 7-day purchased grace period until Day-8 `is_grandfathered = true` ratchet), `E` (Exact duplicate hard block vs. fuzzy duplicate soft warning), `F` (Retroactive edit impact dialog, safe vs. unsafe cascades, `24h` undo, and locked `is_auto_generated` financial ledger links).

### 7.2 Vernacular Barn Glossary (`gu-IN` / `hi-IN` / `en-IN`)
| Concept | Gujarati (`gu-IN`) | Hindi (`hi-IN`) | English (`en-IN`) |
|---|---|---|---|
| Heat / Estrus | વેતરમાં / વેતર (ઘરમી / ગરમ; ઋતુકાળ) | गर्मी | Heat / Estrus |
| AI / Insemination | બીજદાન (કૃત્રિમ બીજદાન) | कृत्रिम गर्भाधान | AI / Insemination |
| Pregnancy Diagnosis (PD) | ચેકઅપ / ગર્ભ તપાસ (ગર્ભાવસ્થા નિદાન) | गर्भ जांच / पीडी | Pregnancy Check (PD) |
| Pregnant | ગાભણ / ગર્ભવતી | गर्भवती | Pregnant |
| Calving | વાછરડું પેદા થવું / વિયાણ | ब्यांत (प्रसव) | Calving |
| Dry | વસૂકી / વસૂકેલ / સૂકી | सूखी | Dry |
| Open | ખાલી / ખુલ્લી | खुला | Open |
| Barren | બાંઝ / ખસી | बांझ | Barren |
| Recently Calved | તાજેતરમાં વિયાયેલ | हाल ही में ब्याई | Recently Calved |
| Calf | વાછરડું / પાડું (માદા: વાછરડી / પાડી) | बछड़ा | Calf |
| Weaner | ઉછરતું / ઉછરતી | विनर | Weaner |
| Heifer | વાછરડી / પાડી / યુવાન | बछिया / हीफर | Heifer |
| Young Bull / Bull | બળદ / આખલો / ખૂંટ / પાડો (ભેંસ) | साँड़ | Young Bull / Bull |
| Colostrum | ખીર / પેલી | खीस | Colostrum |
| Retained Placenta | જેર અટકવી / ન પડવી | जेर रुकना | Retained Placenta |
| Prolapse | ગર્ભાશય બહાર આવવું | प्रोलेप्स | Prolapse |
| Stillbirth | મરેલું બચ્ચું જન્મવું | मृत बच्चा जन्म | Stillbirth |
| Abortion | ગર્ભપાત | गर्भपात | Abortion |
