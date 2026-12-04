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
