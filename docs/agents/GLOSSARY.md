# Dairy Sathi — Domain Glossary & Rules (`GLOSSARY.md`)

Canonical domain terminology, multilingual barn vocabulary, biological constraints, deterministic formulas, and hard safety locks for Dairy Sathi. All calculations and rule enforcement live in pure deterministic Kotlin inside `domain/`.

---

## 1. Multilingual Barn Vocabulary

Primary locale is Gujarati (`gu-IN`), alongside Hindi (`hi-IN`) and Indian English (`en-IN`). UI layouts must budget `1.45–1.6x` line-height and `+30%` horizontal label width for Indic script ascenders, descenders, and expansion.

| Canonical Term | Gujarati (`gu-IN`) | Hindi (`hi-IN`) | Definition |
| :--- | :--- | :--- | :--- |
| **Heat (Estrus)** | **વેતર** (Vetar) | **हीट / मद** | Fertile estrus window indicating readiness for breeding / AI. |
| **Calving** | **વિયાણ** (Viyan) | **ब्याना** | Parturition event ending gestation and initiating a lactation cycle. |
| **AI (Artificial Insemination)** | **કૃત્રિમ બીજદાન** | **कृत्रिम गर्भाधान** | Recorded breeding event tied to a female animal in heat. |
| **Dry-off** | **દૂધ બંધ કરવું** | **दूध सुखाना** | Transitioning a pregnant female out of active milking prior to calving. |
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
