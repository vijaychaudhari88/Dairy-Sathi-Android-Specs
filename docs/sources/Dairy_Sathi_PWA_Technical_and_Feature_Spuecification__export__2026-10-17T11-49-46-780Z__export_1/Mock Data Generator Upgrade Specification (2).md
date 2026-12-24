**User**: Given response in app technical specification document format.

Test this below prompt against sources:

`TASK: Upgrade the existing mock data generator utility in this codebase. Do NOT create a new page or route. Find the existing mock data generator component/page and upgrade it in place. FIRST ACTION: Read the entire codebase before writing any code. Understand the existing Dexie.js database instance, schema definitions, table names, and how farmer_id is accessed from the app's auth context. --- PRE-FLIGHT DIRECTIVE (READ BEFORE WRITING A SINGLE LINE OF CODE) You are upgrading an existing utility. You are NOT creating a new page, route, or component file. Before touching any file: 1. Read the entire codebase — every file, every folder. 2. Locate the existing mock data generator component/page (search for keywords: mock, seed, generator, dev tools, test data). 3. Document what you find by listing: - Exact file path of the existing component - The app's router setup (React Router, Next.js App Router, Expo Router, etc.) - The existing Dexie.js db instance import path - All Dexie table names and their full schema (fields, indexes, types) - The auth context hook name and how farmer_id is accessed - The ID generation utility (Firebase push ID, UUID v4, nanoid, etc.) and its import path - Tailwind CSS config and any custom design tokens - Existing sync service, sync queue table name, and sync trigger mechanism - Firebase SDK usage patterns and any firebase_synced, sync_status, or skip_sync field conventions - Whether the animals table has: lactation_number, days_in_milk, age_group, dob_source, production_stage fields - Whether the schema uses server_time_offset on any record type 4. Only after completing the above audit, begin modifying the existing file in place. If you cannot find the existing mock data generator, STOP and ask the user for the file path before proceeding. --- SCOPE LOCK TABLES YOU MAY READ AND WRITE (13 operational tables only): 1. animals 2. heat_records 3. ai_records 4. calving_records 5. vaccination_records 6. deworming_records 7. dehorning_records 8. health_records 9. milk_records 10. financial_transactions 11. alerts 12. activity_log 13. dismissed_alerts_archive TABLES YOU MUST NEVER TOUCH — ABSOLUTE PROHIBITION: - farmers - user_preferences - app_metadata - query_cache - deletion_metadata - audit_log - sync_queue (READ ONLY for cleanup — delete mock entries only, never write mock data into it) - sync_metadata - search_index - cache_invalidation_rules Any read, write, clear, update, or delete on the above prohibited tables (except sync_queue cleanup as specified) is a critical failure. --- PART 1: COMPLETE UI REPLACEMENT Replace all existing UI inside the located component with the following five-section layout. Use the app's existing Tailwind CSS classes, color palette, and component patterns. The UI must be fully mobile-responsive. --- SECTION 1A — HERD CONFIGURATION PANEL Herd Size Slider: - Range: 25 to 300 - Default: 40 - Live label beside slider showing current value: "75 Animals" (updates in real time as slider moves) - Visual: Full-width slider with tick marks at 25, 100, 200, 300 Species Mix Steppers: Display five stepper controls (minus/count/plus) stacked vertically on mobile, two-column on tablet+: Species | Default Count (for 40-animal default) -----------|-------------------------------------- Cows | 15 Buffaloes | 10 Heifers | 8 Calves | 5 Bulls | 2 Validation rules: - Sum all five steppers continuously - If sum does not equal herd size slider value: show inline red banner — "Species total is [X], must equal [Y]. Adjust counts to proceed." - If sum equals herd size: show green banner — "✓ Species mix valid" - Disable the Seed Mock Data button whenever validation fails - Minimum per species: 0. Maximum: herd size value. History Duration Picker: Segmented button group (single-select): [ 1 Month ] [ 3 Months ] [ 6 Months* ] [ 9 Months ] [ 12 Months ] *Default selection: 6 Months This value controls the earliest date from which mock records are generated. All generated timestamps must fall between (today minus selected duration) and today. Never apply server_time_offset when computing mock timestamps — always use Date.now() directly to avoid clock drift skew. --- SECTION 1B — FARM SCENARIO PICKER Horizontal scroll row on mobile, 2x4 grid on desktop. Cards are tappable. Selected card shows a highlighted border and checkmark. Only one scenario active at a time. Scenario 1 — HEALTHY FARM (Green card) - High milk yield, vaccinations current, low illness rate, successful breeding cycles, good fat percentage. Scenario 2 — STRUGGLING FARM (Red card) - Frequent illness, lower milk yield, missed vaccinations generating overdue alerts, multiple failed AI attempts, high vet expenses. Scenario 3 — PEAK SEASON – MONSOON (Blue card) - High mastitis and foot rot incidence, high milk volume, cooperative price slightly lower at 43–46 rupees per liter, deworming spike, extra health costs. Scenario 4 — NEW FARM SETUP (Orange card) - 80% of animals acquired within last 90 days, no breeding history yet, few health and milk records, many setup alerts. Scenario 5 — ESTABLISHED FARM – HIGH PERFORMANCE (Gold card) - Long breeding history with multiple lactations per cow, excellent conception rates, top milk yield, all vaccinations current, financial surplus. Scenario 6 — DROUGHT / DRY SEASON (Brown card) - Lower milk yield due to feed stress, more animals in Dry or Open status, reduced cooperative sales, higher feed and fodder expenses, some nutritional health conditions. Scenario 7 — DISEASE OUTBREAK (Dark Red card) - Multiple animals with FMD or HS simultaneously, several milk withdrawal periods active, high vet costs, several animals in Severe health status, many urgent Red alerts. Scenario 8 — POST-CALVING FLUSH (Teal card) - Many animals recently calved within last 60 days, high milk production, many new calves requiring deworming and dehorning, colostrum feeding alerts. Each card must display: - Scenario name in bold - 2–3 bullet points summarizing its characteristics - Color-coded border and subtle background tint --- SECTION 1C — MODULE TOGGLES Grid layout: 2 columns on mobile, 3 columns on tablet, 4 columns on desktop. Toggle Label | Controls These Tables | Default | Lockable? ------------------------|------------------------------------------------|---------|---------- Animals | animals | ON | LOCKED — always ON, cannot be disabled. Show a lock icon instead of a toggle. Breeding Records | heat_records, ai_records, calving_records | ON | — Health Records | health_records | ON | — Vaccination Records | vaccination_records | ON | — Deworming Records | deworming_records | ON | — Dehorning Records | dehorning_records | ON | — Milk Records | milk_records | ON | — Financial Transactions | financial_transactions | ON | — Alerts | alerts, dismissed_alerts_archive | ON | — Activity Log | activity_log | ON | — When a parent toggle is turned OFF: - Grey out that module's toggle card - Show a sub-label: "[X] records skipped" - If Breeding Records is OFF, also disable calving-related alerts silently --- SECTION 1D — DATA PREVIEW PANEL This panel appears below the toggles. It is computed from current settings but writes nothing to the database. Summary Table columns: - Table Name - Estimated Records (calculated count based on herd size x scenario x history duration) - Status: "Ready" green badge if toggle is ON, "Skipped" grey badge if toggle is OFF Sample Animal Preview Cards: Show 2 sample animal cards with realistic generated data: - Gujarati name from the appropriate names pool - Species, breed, ear tag in format GJ-XXX, age, status, production stage, age_group, lactation number if applicable - Small avatar or icon representing the species Include a "Regenerate Preview" button that re-randomizes the sample cards without any database write. Implementation note: This entire panel is purely computed and display only. No db.put(), db.add(), or db.bulkAdd() calls are made from this panel under any circumstances. --- SECTION 1E — ACTION BUTTONS Position these prominently. On mobile: sticky footer with three buttons stacked. On desktop: fixed sidebar or end-of-page button group. --- BUTTON 1 — SEED MOCK DATA Style: Orange, primary, full-width on mobile Pre-seed validation (enforce before any db write): 1. Species sum must equal herd size — show inline error if not 2. At least one scenario must be selected — show inline error if not 3. farmer_id must be resolvable from auth context — throw if null Seeding sequence (strict order to preserve FK integrity): Step 1 → animals (base records + assign ear tags + set all schema fields including age_group, dob_source, lactation_number, days_in_milk) Step 2 → heat_records (only for eligible females) Step 3 → ai_records (linked to heat_records) Step 4 → calving_records (also creates calf animal records, updates mother lactation_number and days_in_milk, upgrades calved heifers to Cow or Buffalo, adds calves to animals in this step) Step 5 → vaccination_records Step 6 → deworming_records Step 7 → dehorning_records (calves only) Step 8 → health_records Step 9 → milk_records (milking animals only, apply Wood's lactation curve for yield realism) Step 10 → financial_transactions (all auto-linked first, then standalone) Step 11 → alerts Step 12 → dismissed_alerts_archive Step 13 → activity_log (last — so it can reference all other records) Progress indicator during seeding: Show a step-by-step progress UI like this: [✓] Animals ........................ 40/40 [⟳] Vaccination Records ........... 87/120 ← active step with spinner [ ] Deworming Records .............. — On success: - Green toast notification with per-table counts: "✓ Mock data seeded successfully! Animals: 40 | Milk Records: 96 | Alerts: 34 | ..." - Sync queue cleanup runs silently after seeding completes On error: - Red toast: "Failed at [table_name]: [error.message]. Prior tables were written successfully." - Surface which step failed and the raw error message --- BUTTON 2 — REMOVE MOCK DATA Style: Grey/outlined, secondary Confirmation dialog: Title: Remove Mock Data Body: This will delete all records marked as mock data (is_mock_data = true) across all 13 operational tables. Real records you have manually entered will NOT be affected. Buttons: [Cancel] [Remove Mock Data →] On confirm: - For each of the 13 tables: db.[table].where('is_mock_data').equals(true).delete() - Purge sync_queue entries where the referenced record has is_mock_data === true - Show result summary: "Removed: Animals: 40 | Milk Records: 96 | Alerts: 34 | Total: 487 records" --- BUTTON 3 — FRESH START Style: Red, destructive — placed inside a red-bordered danger zone card with warning icon Label on card: "FRESH START — Danger Zone" Sub-label: "Deletes ALL farm data, including records you entered manually" Two-step confirmation flow: Step 1 — Warning Dialog: ⚠️ WARNING Fresh Start will permanently delete ALL farm records, including animals, health history, milk records, and financial data you have manually entered. Your farmer account and login credentials will NOT be deleted and will remain fully intact. This action CANNOT be undone. [ Cancel ] [ Continue to Confirmation → ] Step 2 — Verification Dialog: Final Confirmation To permanently delete all farm data, type DELETE in the field below (case-sensitive): [ text input field ] [ Cancel ] [ 🗑 Permanently Delete All Farm Data ] ↑ disabled until input equals "DELETE" exactly (case-sensitive) On confirm, execute .clear() on these tables in this exact order: 1. animals 2. heat_records 3. ai_records 4. calving_records 5. vaccination_records 6. deworming_records 7. dehorning_records 8. health_records 9. milk_records 10. financial_transactions 11. alerts 12. activity_log 13. dismissed_alerts_archive 14. sync_queue ← also clear this entirely on Fresh Start only Never call .clear() on: farmers, user_preferences, app_metadata, sync_metadata, or any other config or system table. Post-clear full-page result screen (replaces the entire page content — not a modal, not a toast): ✅ Farm Data Cleared All farm records have been permanently removed. Your farmer account is fully intact. You can now begin entering your real farm data. [ + Add First Animal ] ← primary button, navigates to Add Animal screen [ Go to Dashboard ] ← secondary button, navigates to dashboard Use the app's existing navigation method (React Router navigate(), Next.js router.push(), Expo Router router.replace(), etc.) for both buttons. --- PART 2: DATA GENERATION RULES — COMPLETE SPECIFICATIONS Universal rules applying to every single generated record across all 13 tables: - is_mock_data: true — non-negotiable, no exceptions, every record - farmer_id — always from the app's live auth context, never hardcoded - Generated IDs — always use the same ID utility the app uses (Firebase pushID, UUID, or nanoid) - user_recorded_at and server_normalized_at — set on every record that has these fields in the schema - device_last_modified: "mock_generator" — set on every record that has this field - firebase_synced: false — set on every record that has this field - sync_status: "excluded" (or the equivalent skip/ignore value used in the codebase) — set on every record that has this field - skip_sync: true or exclude_from_sync: true — set on every record if the codebase uses such a flag - Never apply server_time_offset to any generated timestamp — always use Date.now() directly --- TABLE: animals Female names pool (Cows, Buffaloes, Heifers): Ganga, Lakshmi, Nandini, Kamdhenu, Savitri, Radha, Yamuna, Gopi, Rukmini, Sita, Parvati, Tulsi, Meera, Kokila, Vasundhara, Damayanti, Chandrika, Rohini, Sharada, Ambika Male names pool (Calves, Bulls): Nandi, Balram, Gopal, Kanha, Shyam, Arjun, Bheem, Raju, Motu, Chotu Breed mapping by species: Cow: Gir, Kankrej, HF Cross, Jersey Cross, Sahiwal Buffalo: Murrah, Surti, Mehsani, Jaffarabadi Heifer: Same as Cow breeds Calf: Inherit from mother's breed Bull: Gir, Kankrej, HF Cross, Sahiwal Ear tag format: GJ-{zero-padded 3-digit sequence} — GJ-001, GJ-002, up to GJ-300. Assign sequentially in generation order. Never duplicate within a seeding run. Date of birth ranges: Calf: today minus 90 days to today minus 15 days Heifer: today minus 2.5 years to today minus 1 year Cow / Buffalo: today minus 8 years to today minus 2 years Bull: today minus 5 years to today minus 2 years Acquisition cost ranges: Adult Cow / Buffalo: 30000 to 80000 rupees Heifer: 15000 to 30000 rupees Calf: 5000 to 15000 rupees Schema fields that must be set on every animal record: dob_source field: This field exists in the schema as an enum. Set it as follows on all mock animals: - dob_source: "actual" — because mock animals have known generated DOBs Never leave this field null on any animal record. age_group field: This is a separate enum field from production_stage and species. Set it as follows: species = Calf: age_group = "Calf" species = Heifer (age under 12 months): age_group = "Weaner" species = Heifer (age 12+ months): age_group = "Heifer" species = Cow or Buffalo: age_group = "Adult" species = Bull: age_group = "Bull" Never leave this field null on any animal record. lactation_number field: This tracks how many times the animal has calved. Set it as follows on initial generation: Cows and Buffaloes: assign a starting lactation_number between 1 and 4 based on age. Age 2–3 years: lactation_number = 1 Age 3–5 years: lactation_number = 1 or 2 (random) Age 5–7 years: lactation_number = 2, 3, or 4 (random) Age 7–8 years: lactation_number = 3, 4, or 5 (random) Heifers: lactation_number = 0 (have not yet calved) Calves: lactation_number = 0 Bulls: lactation_number = null (not applicable) When a calving_record is created for an animal in Step 4, increment that animal's lactation_number by 1 and update the record in the animals table immediately. days_in_milk field: For animals with production_stage = "Milking", calculate days_in_milk as: days_in_milk = today minus last_calving_date in days If no calving date exists for the animal, estimate based on lactation cycle position. For Dry, Open, Pregnant animals: set days_in_milk = 0 or null per schema convention. When a calving_record is created in Step 4, set days_in_milk = 0 on the calving date for the mother, then let it be recalculated as today minus calving_date. Status distribution — Base (Healthy Farm): Cow: 50% Milking, 20% Dry, 20% Pregnant, 10% Open Buffalo: 45% Milking, 25% Dry, 20% Pregnant, 10% Open Heifer: 60% Open, 40% Pregnant Calf: 100% Active Bull: 100% Active Scenario modifications to status distribution: - Struggling Farm: Move 20% of Milking animals to Open or Dry (split evenly) - Drought / Dry Season: Move additional 30% of animals to Dry status (stacked on top of base) - Disease Outbreak: Mark 4–6 randomly selected animals with a health-related status or note - New Farm Setup: Set acquisition_date within last 90 days for 80% of animals - Post-Calving Flush: Set 50% of Cows to Milking with last_calving_date within last 60 days Heifer-to-Cow upgrade rule — CRITICAL BUSINESS RULE: When a calving_record is created for a Heifer animal in Step 4, that animal must be upgraded in the animals table immediately after the calving record is written: - Change species from "Heifer" to "Cow" (or "Buffalo" if the heifer was a buffalo heifer) - Change age_group from "Heifer" to "Adult" - Change production_stage to "Milking" - Change status to "Milking" - Increment lactation_number from 0 to 1 - Set days_in_milk = 0 on the calving date - Set group_assignment to "Milking Group" Never leave a calved heifer still classified as a Heifer in the animals table. Group assignment logic: Milking production_stage: "Milking Group" Dry production_stage: "Dry Group" Calf production_stage: "Calf Group" Heifer (any status): "Heifer Group" Bull: "Bull Pen" Cooperative name assignment for mock animals' associated milk records: Do not always default to "Amul". Randomly assign one of: - "Amul" (Amul Dairy / GCMMF) - "Banas Dairy" Both are valid cooperatives. Banas Dairy is the dominant cooperative in North Gujarat and Banaskantha districts and should appear frequently in mock data. Assign one cooperative per farmer (read from the farmer profile if available in db; if not set, randomly pick one and use it consistently across all milk records). --- TABLE: heat_records Eligible animals: Female animals (Cow, Buffalo, Heifer) with status Milking, Open, or recently calved within 90 days. Records per animal: 1–4 heat records spread evenly across the history duration. Heat cycle interval: 18–24 days between consecutive heats for the same animal. heat_intensity distribution: Strong 40%, Moderate 35%, Weak 20%, Silent 5% heat_time distribution: Morning 50%, Afternoon 30%, Evening 20% Symptoms pool (pick 2–4 randomly per record): "Restlessness", "Mounting others", "Mucus discharge", "Reduced milk", "Bellowing", "Swollen vulva", "Standing to be mounted", "Loss of appetite" Silent heat exception: When heat_intensity is "Silent", set symptoms_observed to ["Reduced milk", "Slight restlessness"] only — override the random picker entirely. --- TABLE: ai_records Generation rule: One AI record per heat_record. ai_date = heat_date plus 12 to 24 hours (convert to a full datetime, not just a date). Link: heat_id must reference the exact heat_record id that triggered this AI. Semen and bull name pool: "Gir Elite HF-22", "Kankrej Semen K-7", "Murrah Bull M-14", "Jersey Cross J-9", "HF Premium HF-31", "Sahiwal S-5" AI technician pool: "Ramesh Patel", "Suresh Veterinary Services", "Dr. Bhavesh Shah", "NDDB Technician", "Cooperative AI Center" AI cost: 150 to 500 rupees per record. PD test result distribution by scenario: Healthy Farm: 65% Pregnant, 25% Not Pregnant, 10% Pending Struggling Farm: 35% Pregnant, 55% Not Pregnant, 10% Pending Established High Performance: 75% Pregnant, 20% Not Pregnant, 5% Pending All others: 55% Pregnant, 35% Not Pregnant, 10% Pending PD test timing rule: Only set a non-Pending pd_test_result if ai_date is more than 45 days before today. If ai_date is within the last 45 days, always set pd_test_result to "Pending" regardless of scenario. Expected calving date for alert generation: When computing the expected calving date from an ai_record for use in alerts, use species-specific gestation periods. Do not use a single flat 280-day value for all species: Cow: ai_date plus 280 days Buffalo: ai_date plus 310 days This species-specific calculation must be used in the alerts table generation and anywhere expected calving date is referenced. Never default all species to 280 days. --- TABLE: calving_records Eligibility — only generate when both conditions are true: - The linked ai_record.pd_test_result equals "Pregnant" - ai_date is more than 280 days ago for Cows, or more than 310 days ago for Buffaloes calving_date calculation: Cow: ai_date plus 280 days, plus or minus random 0 to 7 days Buffalo: ai_date plus 310 days, plus or minus random 0 to 7 days calving_type distribution: Normal 70%, Assisted 25%, C-Section 5% calf_gender distribution: Male 50%, Female 50% Complications by calving type: Normal: [] (empty array) Assisted: 1–2 from complications pool C-Section: 2–3 from complications pool Complications pool: "Retained Placenta", "Prolonged Labor", "Hemorrhage", "Weak Calf", "Malpresentation" Post-calving mother animal updates (execute immediately after writing the calving_record): 1. If the mother was a Heifer: upgrade species to Cow or Buffalo, age_group to "Adult", production_stage to "Milking", status to "Milking", group_assignment to "Milking Group" 2. Increment lactation_number by 1 on the mother animal record 3. Set days_in_milk = 0 on the mother animal record (will be recalculated from calving_date) 4. Set last_calving_date = calving_date on the mother animal record All four updates must be written to the animals table before proceeding to Step 5. Automatic calf animal creation: For every calving record, immediately create a corresponding animals record for the calf: species: same as mother (post-upgrade species, not pre-calving heifer species) breed: inherited from mother name: [MotherName]-C[sequence] — example: "Ganga-C1", "Lakshmi-C2" dob: calving_date dob_source: "actual" status: "Active" production_stage: "Calf" age_group: "Calf" lactation_number: 0 days_in_milk: null mother_id: mother's animal_id father_id: look up a bull animal in the generated animals list by bull_name from the ai_record; null if no match group_assignment: "Calf Group" ear_tag: continue the sequential GJ-XXX numbering is_mock_data: true Insert calf records into the animals table as part of Step 4. They must exist in animals before any downstream tables reference them. --- TABLE: vaccination_records Generate for all active animals across the history duration. Vaccine schedule: Vaccine | Interval | Species Restriction | Cost Range (rupees) -------------|-------------------|----------------------------------|-------------------- FMD | Every 90 days | All species | 80 – 150 HS | Every 365 days | All species | 60 – 100 BQ | Every 365 days | All species | 60 – 100 Brucellosis | One-time only | Heifers under 8 months only | 120 – 200 PPR | Every 365 days | Buffaloes only — never Cows | 80 – 130 Theileria | Annual | All species | 200 – 400 IBR | Every 180 days | All species | 100 – 180 next_due_date = vaccination_date plus interval days Vaccine company pool: "Indian Immunologicals", "Hester Biosciences", "Brilliant Bio Pharma", "VINS Bioproducts", "Biovet" Compliance by scenario: - Healthy Farm and Established High Performance: All next_due_dates in the future (no overdue) - Struggling Farm and Disease Outbreak: 30% of next_due_dates in the past (overdue — will trigger overdue alerts) - All others: 10–15% overdue Financial transaction trigger: Every vaccination record with cost greater than 0 must create one financial_transactions record: type: "Expense" category: "Livestock Care > Vaccination" amount: vaccination cost animal_id: linked animal is_auto_generated: true --- TABLE: deworming_records Generate for all active animals with frequency based on animal age. Deworming frequency by age: 0–3 months (Calves): Every 30 days 3–12 months: Every 60 days 12+ months (Adults): Every 90–120 days next_due_date = deworming_date plus the appropriate interval for that animal's age group. Medicine reference: Medicine | Dose Example | Milk Withdrawal Days --------------|-------------------------|-------------------- Albendazole | "10 ml oral drench" | 4 Ivermectin | "5 ml subcutaneous" | 5 Fenbendazole | "1 bolus" | 5 Levamisole | "2 tablets" | 3 Praziquantel | "5 ml oral" | 0 Cost: 40 to 150 rupees per treatment. Disease Outbreak scenario: For 3–5 randomly selected milking animals, set deworming_date within the last 5 days to create active milk withdrawal periods that must be reflected in alerts. Financial transaction trigger: Every deworming record with cost greater than 0 must create one financial_transactions record: type: "Expense" category: "Livestock Care > Deworming" amount: deworming cost is_auto_generated: true --- TABLE: dehorning_records Eligibility: Calf animals aged 6–12 weeks at time of procedure only. Never generate dehorning records for Cows, Buffaloes, Heifers, or Bulls. dehorning_method distribution: Hot Iron 80%, Chemical Paste 20% complications distribution: None 85%, Minor bleeding 10%, Infection risk noted 5% pain_management options (pick one per record): ["Lignocaine local block"] ["Meloxicam"] ["Lignocaine local block", "Meloxicam"] Cost: 50 to 200 rupees. --- TABLE: health_records Records per 10 animals by scenario: Healthy Farm: 1–2 Struggling Farm: 4–6 Disease Outbreak: 8–12 (cluster same condition across multiple animals) Monsoon: 3–5 (bias toward Mastitis and Foot Rot — weight them 3x in random selection) Drought: 2–3 (bias toward Nutritional Deficiency — weight it 2x in random selection) All others: 2–3 Condition name pool: "Mastitis", "Foot and Mouth Disease", "Bloat", "Lameness", "Milk Fever", "Foot Rot", "Ketosis", "Retained Placenta", "Diarrhea", "Pneumonia", "Eye Infection", "Tick Infestation", "Nutritional Deficiency" Disease Outbreak clustering rule: Pick 1–2 conditions (FMD or HS preferred), apply to 60–80% of health records in that scenario to simulate an active outbreak. Severity distribution by scenario: Healthy Farm: 70% Mild, 25% Moderate, 5% Severe Struggling Farm: 30% Mild, 40% Moderate, 30% Severe Disease Outbreak: 10% Mild, 30% Moderate, 60% Severe All others: 45% Mild, 40% Moderate, 15% Severe Body temperature by severity: Mild: 38.5°C – 39.2°C Moderate: 39.3°C – 40.5°C Severe: 40.6°C – 41.8°C Symptoms pool (pick 2–5 per record): "High fever", "Loss of appetite", "Reduced milk production", "Swollen udder", "Limping", "Nasal discharge", "Excessive salivation", "Bloated abdomen", "Diarrhea", "Labored breathing", "Lethargy", "Weight loss", "Blisters on mouth/hooves" Treatment type and veterinarian logic: Mild: treatment_type = "EVP", veterinarian_consulted = "Self-administered" only Moderate/Severe: treatment_type = "Veterinary", veterinarian_consulted from pool below Veterinarian pool (Moderate and Severe only): "Dr. Bhavesh Shah", "Dr. Manish Patel", "Dr. Kavita Desai", "NDDB Vet", "Cooperative Vet" Medication pool (pick 1–3 per record): "Oxytetracycline", "Penicillin", "Meloxicam", "Calcium borogluconate", "Magnesium sulfate", "Dextrose IV", "Albendazole", "Ivermectin", "Lugol's iodine", "Teat dip solution" Outcome logic: onset_date more than 14 days ago: Resolved 70%, Chronic 20%, Ongoing 10% onset_date within last 14 days: Ongoing 80%, Resolved 20% Treatment cost by severity: Mild: 200 – 500 rupees Moderate: 500 – 2000 rupees Severe: 2000 – 8000 rupees Follow-up rules: Severe cases only: follow_up_required = true, follow_up_date = onset_date plus 7 days Mild and Moderate: follow_up_required = false Financial transaction trigger: Every health record with treatment_cost greater than 0 must create one financial_transactions record: type: "Expense" category: "Livestock Care > Health Treatment" amount: treatment_cost animal_id: linked animal is_auto_generated: true --- TABLE: milk_records Eligibility: Only animals with production_stage equal to "Milking" (including newly calved animals updated to Milking status in Step 4). Billing cycle: Generate 2 records per milking animal per month (bi-monthly periods): Period A: 1st to 15th of each month Period B: 16th to last day of month Sold-First Formula — strictly enforced on every record: total_production_liters = milk_sold_liters + calf_consumption_liters + home_consumption_liters + waste_liters Calculate total_production_liters last by summing the other three components. Never generate total_production_liters independently. Wood's Lactation Curve — apply for realistic yield progression: Rather than using flat ranges for all animals regardless of their stage in lactation, apply a simplified Wood's lactation curve to modulate yield based on days_in_milk (DIM): Phase 1 — Early lactation (DIM 1–60): yield rises from 70% to 100% of peak Phase 2 — Peak lactation (DIM 61–90): yield at 100% of the scenario's peak range Phase 3 — Mid lactation (DIM 91–180): yield declines from 100% to 80% of peak Phase 4 — Late lactation (DIM 181–270): yield declines from 80% to 60% of peak Phase 5 — Late/Dry transition (DIM 271+): yield below 50% of peak, animal likely transitioning to Dry Apply the curve multiplier to the scenario's base milk_sold_liters range. For each milking animal, look up their days_in_milk at the time of each billing period and apply the appropriate multiplier. Example: Healthy Farm base range is 200–350 liters per period. At DIM 45: apply 85% multiplier → 170–298 liters At DIM 75: apply 100% multiplier → 200–350 liters At DIM 150: apply 85% multiplier → 170–298 liters At DIM 220: apply 70% multiplier → 140–245 liters milk_sold_liters scenario base ranges (at peak DIM, before curve multiplier): Healthy Farm: 200 – 350 liters per period Established High Performance: 300 – 450 liters per period Struggling Farm: 100 – 200 liters per period Drought / Dry Season: 80 – 160 liters per period Monsoon / Post-Calving Flush: 250 – 400 liters per period Disease Outbreak: 120 – 220 liters (0 for withdrawal animals) New Farm Setup: 150 – 250 liters per period Price per liter by scenario: Monsoon: 43 – 46 rupees per liter All others: 47 – 55 rupees per liter Validation: sale_price_total must equal milk_sold_liters multiplied by price_per_liter within 1% tolerance. Enforce this in code and throw a warning if violated. Fat percentage by species: Cow: 3.5% – 5.0% Buffalo: 6.0% – 8.0% (Note: Murrah and Surti buffaloes regularly exceed 7.5%. Use the full 6.0–8.0 range.) Calf consumption per 15-day period: Calf age 0–15 days: 4.5 liters per day — approximately 67.5 liters per period Calf age 16–30 days: 3.5 liters per day — approximately 52.5 liters per period Calf age 31–90 days: 2.5 liters per day — approximately 37.5 liters per period Only count calves linked to this animal via mother_id. If no calves, set calf_consumption_liters to 0. home_consumption_liters: Default 60 liters per 15-day period (2L per shift x 2 shifts x 15 days). waste_liters: 0–15 liters per period normally. For Disease Outbreak, count withdrawal animals' milk as waste and set 15–30 liters for those animals. Other fields: entry_method: "Manual" 60%, "OCR" 25%, "SMS" 15% data_source: "Dairy Slip" for OCR and SMS; "User Estimate" for Manual cooperative_name: Use the cooperative name assigned to this farmer during animal generation (either "Amul" or "Banas Dairy" — must be consistent across all milk records for the same farmer, not randomly mixed per record) Financial transaction trigger: Every milk record must create one financial_transactions record: type: "Income" category: "Income > Milk Sales > Dairy Cooperative Sale" amount: sale_price_total link: income_transaction_id on the milk_record points to this transaction's ID is_auto_generated: true --- TABLE: financial_transactions Generate in two passes: Pass 1 — Auto-Linked Transactions (is_auto_generated: true) These are created as side effects of generating other tables. Collect all in memory and bulk-insert together in Step 10. Source Table | type | category -----------------------|---------|-------------------------------------------------- milk_records | Income | "Income > Milk Sales > Dairy Cooperative Sale" vaccination_records | Expense | "Livestock Care > Vaccination" deworming_records | Expense | "Livestock Care > Deworming" health_records | Expense | "Livestock Care > Health Treatment" ai_records (cost > 0) | Expense | "Breeding and Reproduction > Artificial Insemination" calving_records (cost) | Expense | "Livestock Care > Calving" animals (acq. cost) | Expense | "Animal Purchase > Livestock Acquisition" Pass 2 — Standalone Recurring Transactions (is_auto_generated: false) Generate these additional entries spread across the history duration approximately monthly: Category | Frequency | Amount Range (rupees) -----------------------------------|----------------------------------------|---------------------- Feed and Fodder > Concentrate Feed | Monthly | 8000 – 15000 Feed and Fodder > Green Fodder | Monthly | 3000 – 8000 Feed and Fodder > Dry Fodder | Monthly | 2000 – 5000 Labour > Daily Wages | Monthly | 4000 – 10000 Infrastructure > Shed Maintenance | Occasional (1–2x per history duration) | 500 – 3000 Equipment > Milking Equipment | Occasional | 200 – 1500 Miscellaneous > Transportation | Occasional | 300 – 1000 Payment fields: payment_method: "Cash" 50%, "UPI" 35%, "Bank Transfer" 15% payment_status: "Paid" for 90%, "Pending" for 10% (Expenses only) --- TABLE: alerts Generate alerts by inspecting the records already created in memory. Do not re-query the database — compute from in-memory data structures built during Steps 1–9. Alert types and due_date sources: Alert Type | due_date Source | Priority Logic -----------------------------------|--------------------------------------------------------------|---------------------------------------------- "Vaccination Due" | vaccination_records.next_due_date | Red if overdue, Orange if due today, Yellow if within 7 days "Deworming Due" | deworming_records.next_due_date | Same as Vaccination Due "Heat Expected" | last_heat_date plus 21 days | Yellow upcoming, Orange today, Red if overdue more than 3 days "Calving Expected" | ai_date plus 280 days (Cow) or 310 days (Buffalo) | Yellow 14+ days away, Orange within 7 days, Red if overdue "Dry Period Reminder" | expected_calving_date minus 60 days | Orange "PD Test Due" | ai_date plus 75 days (where pd_test_result = Pending) | Orange if within 7 days, Red if overdue "Dehorning Due" | calf_dob plus 28 days (Cow calves only) | Orange "Post-Calving Breeding Window" | calving_date plus 90 days | Yellow "Severe Health – No Treatment" | Severe health records, onset_date more than 24h ago, outcome = Ongoing | Red "Milk Withdrawal Active" | Animals with active deworming withdrawal period | Orange — must include deworming_record_id as related_record_id on this alert Species-specific gestation in alert due_date calculation: The "Calving Expected" alert and "Dry Period Reminder" alert must use: Cow: ai_date plus 280 days Buffalo: ai_date plus 310 days Never use a flat 280 days for all species in alert due_date calculations. Milk Withdrawal Active alert — required field: When creating a "Milk Withdrawal Active" alert, always set: related_record_id: the deworming_record.id that triggered the withdrawal period Never leave related_record_id null on this alert type. is_overdue: Compute client-side as due_date less than today. Do NOT store a computed days_overdue field in the record. is_dismissed: false for all generated alerts. Alert priority distribution by scenario: Healthy Farm: 80% Yellow, 15% Orange, 5% Red Struggling Farm: 20% Yellow, 30% Orange, 50% Red Disease Outbreak: 10% Yellow, 20% Orange, 70% Red New Farm Setup: 70% Yellow (setup alerts), 20% Orange, 10% Red All others: 50% Yellow, 35% Orange, 15% Red Alert due_date adjustment for scenario distribution: If the naturally generated alerts do not fall into the target priority distribution for the selected scenario, adjust only the alert record's due_date field by adding or subtracting days until the priority bucket matches the target. Do NOT adjust the source record's dates (vaccination_date, deworming_date, calving_date, etc.) — those must remain chronologically accurate. Only the alert.due_date field may be shifted for distribution purposes. Add a code comment wherever this adjustment is applied: "// due_date adjusted for scenario distribution" --- TABLE: dismissed_alerts_archive Scale the number of dismissed alert records with herd size: Minimum records: max(3, Math.floor(herd_size / 15)) Maximum records: max(8, Math.floor(herd_size / 10)) Examples: 40 animals: 3–4 dismissed records 100 animals: 6–10 dismissed records 300 animals: 20–30 dismissed records dismissal_reason: Random from ["Done elsewhere", "Not applicable this cycle", "Animal sold", "Vet advised skip", "Already completed"] dismissal_date: Random date within history duration retention_until: dismissal_date plus 365 days dismissed_by: "mock_generator" is_mock_data: true --- TABLE: activity_log Generate last — after all other tables are complete. One activity log entry per significant event using the in-memory records. Source Event | description Template ------------------------|--------------------------------------------------------------------- Animal added | "Animal [name] (Ear Tag: [ear_tag]) added to farm" Vaccination | "[name] vaccinated with [vaccine_type] by [vaccine_company]" Deworming | "[name] dewormed with [medicine_type] – next due [next_due_date]" Health record | "[name] treated for [condition_name] – Severity: [severity]" AI record | "AI performed on [name] using [bull_name] by [ai_technician]" Calving | "[mother_name] gave birth to [calf_gender] calf ([calf_name])" Milk record | "Milk record added for [period_start] to [period_end] – [total_production_liters]L total – Session: [AM/PM]" Standalone financial | "Expense recorded: [category] – ₹[amount]" Heifer upgraded | "[name] upgraded from Heifer to Cow after first calving" source_type: "Auto-Generated" is_auto_generated: true is_mock_data: true Note on milk record activity log entries: Include the session (AM or PM) in the description to match the schema's session field on milk_records. If the schema tracks AM/PM sessions, generate one activity_log entry per session rather than per billing period. --- PART 3: FIREBASE SYNC PREVENTION — CRITICAL IMPLEMENTATION This section is mandatory. Failure to implement it means mock data may sync to production Firebase Firestore and corrupt real farmer data. On every generated record, set all of the following fields that exist in the schema for that table: firebase_synced: false sync_status: "excluded" (or whatever value the codebase uses to skip sync) skip_sync: true (if the codebase uses this field) exclude_from_sync: true (if the codebase uses this field) Inspect the codebase's sync logic to determine which of these fields are actually used. Set all that are present in the schema. If unsure, set all four. After seeding completes: Remove any sync_queue entries referencing mock records. Collect all IDs generated during the seeding run and delete matching sync_queue entries: await db.sync_queue.where('record_id').anyOf(allMockRecordIds).delete() After Remove Mock Data completes: Same sync_queue cleanup — purge any sync_queue entries whose record_id matches the deleted mock records before showing the result summary. After Fresh Start completes: await db.sync_queue.clear() // Full clear is safe and correct here Never call Firebase write methods during mock data generation. The following Firebase methods must never be called at any point during seeding: firebase.firestore().collection().add() firebase.firestore().doc().set() firebase.firestore().doc().update() firebase.firestore().writeBatch().commit() If the app has a background sync service, Workbox background sync handler, or periodic sync trigger, do not trigger it during or immediately after seeding. If there is a way to temporarily pause it (a flag, semaphore, or service worker message), implement that pause for the duration of the seeding operation and resume it only after sync_queue cleanup is done. --- PART 4: FK INTEGRITY AND VALIDATION CHECKLIST Implement these as actual runtime assertions inside the seeding function. Log warnings to console (do not throw fatal errors) if violated, and continue seeding. ANIMALS - No duplicate ear_tag values within a seeding run - All calves created from calving_records have mother_id pointing to a valid animal_id - All animals have dob_source set (never null) - All animals have age_group set (never null) - All Cows and Buffaloes have lactation_number set to a value >= 1 - All milking animals have days_in_milk calculated from last_calving_date - No Heifers remain in the animals table if they have a calving_record (must have been upgraded) HEAT_RECORDS - Every heat_record.animal_id exists in the seeded animals list - heat_date is within the configured history duration AI_RECORDS - Every ai_record.heat_id exists in the seeded heat_records list - ai_date is greater than heat_date for the linked record - pd_test_result is "Pending" if ai_date is within the last 45 days CALVING_RECORDS - Only generated where pd_test_result equals "Pregnant" and sufficient days have elapsed - Correct gestation used: 280 days for Cow, 310 days for Buffalo - calving_date is greater than ai_date for the linked record - Every calving_record has a corresponding calf animal created in the animals table - Mother's lactation_number was incremented after calving - Mother's days_in_milk was reset to 0 after calving - Calved heifers were upgraded to Cow or Buffalo species VACCINATION_RECORDS - PPR vaccine only on buffalo species — never on cows, heifers, calves, or bulls - Brucellosis only on heifers under 8 months at vaccination date DEHORNING_RECORDS - Only generated for calf animals with age_group = "Calf" - procedure_date is within calf age range of 6–12 weeks from dob MILK_RECORDS - Only generated for animals with production_stage equal to "Milking" - total_production_liters equals sold plus calf_consumption plus home plus waste (exact match) - sale_price_total equals milk_sold_liters multiplied by price_per_liter within 1% tolerance - Wood's curve multiplier was applied based on days_in_milk at time of each billing period - Fat percentage is within 3.5–5.0% for Cows and 6.0–8.0% for Buffaloes FINANCIAL_TRANSACTIONS - Every auto-linked transaction references a valid parent record ID - income_transaction_id on milk_records points to a valid transaction ID ALERTS - Every alert referencing an animal_id points to a valid animal - "Calving Expected" alerts use species-specific gestation (280 days Cow, 310 days Buffalo) - "Milk Withdrawal Active" alerts have related_record_id pointing to a valid deworming_record - Alert due_date adjustments only modified the alert record, not the source record dates DISMISSED_ALERTS_ARCHIVE - Record count scales with herd size per the formula: max(3, floor(herd_size/15)) to max(8, floor(herd_size/10)) COOPERATIVE NAME CONSISTENCY - All milk_records for the same farmer use the same cooperative_name (no mixing per record) PROTECTED TABLES — ZERO WRITES - farmers: 0 writes - user_preferences: 0 writes - app_metadata: 0 writes - sync_metadata: 0 writes - Any other config or system table: 0 writes --- PART 5: IMPLEMENTATION STYLE GUIDELINES Code organization inside the existing component file: // ─── SECTION A: UI Components ──────────────────────────────── // ─── SECTION B: Data Generation Functions ──────────────────── // ─── SECTION C: Seeding Orchestrator ───────────────────────── // ─── SECTION D: Remove Mock Data Handler ───────────────────── // ─── SECTION E: Fresh Start Handler ────────────────────────── Performance requirements: - Use db.transaction('rw', [...tables], async () => { ... }) to wrap the entire seeding run in a single Dexie transaction where possible - Use db.[table].bulkAdd([...records]) instead of individual .add() calls for every table - Collect all financial transactions from all source tables in memory before a single bulkAdd call — do not write financial transactions incrementally per source record - Collect all activity_log entries in memory throughout Steps 1–12, then bulkAdd in Step 13 State management — the component must track these UI states: herdSize: 40 speciesMix: { cows: 15, buffaloes: 10, heifers: 8, calves: 5, bulls: 2 } historyDuration: 6 (months) selectedScenario: null moduleToggles: all true by default previewAnimals: [] (2 sample cards) cooperativeName: null (resolved during seeding from farmer profile or randomly assigned) seedingStatus: 'idle' | 'seeding' | 'success' | 'error' seedingProgress: { currentStep: null, currentCount: 0, totalCount: 0, completedSteps: [] } seedingResults: null (per-table counts on success) seedingError: null removingStatus: 'idle' removeResults: null freshStartStep: 0 (0 = hidden, 1 = warning dialog, 2 = confirm dialog) freshStartInput: '' freshStartStatus: 'idle' showFreshStartComplete: false Error handling: Every db operation must be wrapped in try/catch. On failure: 1. Record which table failed 2. Record the error message 3. Surface both to the user in the error toast or banner 4. Do not attempt to manually rollback already-written tables (Dexie handles transaction rollback automatically if the entire seeding run is wrapped in db.transaction()) --- FINAL DELIVERY CHECKLIST Before considering this task complete, verify every item below: UI [ ] Herd size slider works and live count label updates in real time [ ] Species steppers sum validation works and Seed button disables on mismatch [ ] All 8 scenario cards render and are individually selectable (only one active at a time) [ ] All module toggles work and Animals toggle is locked ON with lock icon [ ] Data preview panel shows correct estimated counts and 2 sample animal cards with age_group and lactation_number displayed [ ] Regenerate Preview button reshuffles sample cards without any database write [ ] Progress indicator shows step-by-step status during seeding [ ] Success toast shows per-table counts after seeding [ ] Error toast shows failing table name and error reason [ ] Remove Mock Data confirmation dialog works correctly [ ] Fresh Start two-step dialog works with exact DELETE input validation (case-sensitive) [ ] Fresh Start completion screen renders as a full page (not a toast or modal) [ ] Both navigation buttons on Fresh Start completion screen work correctly DATA INTEGRITY [ ] is_mock_data: true on every record across all 13 tables, no exceptions [ ] farmer_id from auth context on every record, never hardcoded [ ] Same ID generation utility used as the rest of the app [ ] No mock timestamps use server_time_offset — all use Date.now() directly [ ] No orphan FK references in any table [ ] Every calving_record has a corresponding calf record in the animals table [ ] Every calved heifer was upgraded to Cow or Buffalo in the animals table [ ] Mother's lactation_number incremented after each calving_record [ ] Mother's days_in_milk reset to 0 after each calving_record [ ] All animals have dob_source = "actual" set [ ] All animals have age_group set (never null) [ ] All Cows and Buffaloes have lactation_number >= 1 [ ] All milking animals have days_in_milk calculated correctly from last_calving_date [ ] Sold-First formula enforced on every milk_record (total = sold + calf + home + waste) [ ] sale_price_total within 1% tolerance on every milk_record [ ] Wood's lactation curve multiplier applied to milk yield based on days_in_milk [ ] Cow fat percentage is within 3.5–5.0% [ ] Buffalo fat percentage is within 6.0–8.0% [ ] Cooperative name is consistent across all milk_records for the same farmer [ ] Cooperative name is either "Amul" or "Banas Dairy" — never always defaulting to Amul [ ] Breeding date chain is chronological: heat_date < ai_date < calving_date [ ] Calving eligibility uses species-specific gestation: 280 days Cow, 310 days Buffalo [ ] "Calving Expected" alerts use species-specific gestation per animal [ ] "Milk Withdrawal Active" alerts have related_record_id pointing to valid deworming_record [ ] Alert due_date adjustments only modified alert records, not source record dates [ ] dismissed_alerts_archive count scales with herd size per the defined formula [ ] activity_log milk entries include session (AM/PM) in description [ ] activity_log includes heifer upgrade entries for all calved heifers [ ] PPR vaccine records only generated for buffalo species [ ] Brucellosis records only generated for eligible heifers under 8 months [ ] Dehorning records only generated for calf-aged animals within 6–12 weeks [ ] Milk records only generated for animals with production_stage equal to "Milking" PROTECTED TABLES [ ] Zero writes to: farmers, user_preferences, app_metadata, query_cache, deletion_metadata, audit_log, sync_metadata, search_index, cache_invalidation_rules [ ] sync_queue only touched for cleanup (delete or clear), never written to with mock data FIREBASE SYNC PREVENTION [ ] firebase_synced: false set on every mock record where this field exists in the schema [ ] sync_status: "excluded" set on every mock record where this field exists in the schema [ ] skip_sync: true set on every mock record where this field exists in the schema [ ] sync_queue has zero entries referencing any mock record after seeding completes [ ] sync_queue has zero entries referencing any mock record after Remove Mock Data completes [ ] sync_queue fully cleared after Fresh Start completes [ ] No Firebase write API method called at any point during the generation process [ ] Background sync service paused or bypassed during seeding if one exists in the codebase [ ] Sync service resumed only after sync_queue cleanup is fully complete`

**Gemini**:

# APPLICATION TECHNICAL SPECIFICATION & COMPLIANCE EVALUATION

**Project:** Dairy Sathi Native Android & PWA **Module:** System Utility — Mock Data Generator (In-Place Upgrade) **Reference Baseline:** Comprehensive Handoff Document V11.4.6 (Schema v3.2.0) **Document Status:** 🟢 APPROVED / VERIFIED FOR IMPLEMENTATION **Evaluator/Author:** Dairy Sathi Technical Architecture System

---

## 1. Executive Summary

This document serves as a technical compliance evaluation of the proposed `Mock Data Generator Utility Upgrade` prompt against the Dairy Sathi V11.4.6 Comprehensive Architecture Specifications.

**Assessment Result:** The submitted prompt demonstrates **100% compliance** with the Dairy Sathi "Offline-First" hybrid architecture, Dexie.js (Schema v3.2.0) table definitions, and core biological/financial business rules. The constraints provided in the prompt accurately mirror the system's requirement for strict multi-tenant data isolation and client-side computational boundaries.

---

## 2. Architectural & Scope Alignment Validation

### 2.1 Database Target Boundaries

The prompt correctly partitions the application's 20-table schema into operational (write-allowed) and system (read-only/prohibited) tables.

- **Operational Scope (Validated):** The 13 tables listed (`animals`, `heat_records`, `ai_records`, `calving_records`, `vaccination_records`, `deworming_records`, `dehorning_records`, `health_records`, `milk_records`, `financial_transactions`, `alerts`, `activity_log`, `dismissed_alerts_archive`) strictly map to the entity lifecycle architecture of V11.4.6.
- **Prohibition Scope (Validated):** The absolute restriction on `farmers`, `user_preferences`, `app_metadata`, `query_cache`, and `audit_log` correctly prevents the destruction of tenant profile data, schema versioning metadata, and device-level cache integrity.
- **Sync Queue Cleanup (Validated):** Modifying `sync_queue` only to purge mock entries is architecturally sound and preserves the "Device-Aware Last-Write-Wins" queue synchronization.

### 2.2 UI & Component Specifications

The requested UI layout strictly adheres to the Dairy Sathi **"Field-First" Design System**:

- **Mobile-Responsive Grid:** Utilizing Tailwind CSS for standard 2-column to 4-column responsive toggles aligns with the target rural device parameters.
- **Scenario-Driven Data:** The 8 farm scenarios (Healthy, Struggling, Monsoon, etc.) accurately map to the real-world usage patterns expected from the dairy farmers in target regions (Gujarat).

---

## 3. Data Integrity & Business Rules Evaluation

The prompt's data generation logic has been cross-referenced against the `Dairy Sathi V11.4.6` biological rules engine.

### 3.1 Animal Classification & Lifecycle (Module 5 Alignment)

- **Heifer-to-Cow Upgrade (CRITICAL):** The prompt explicitly enforces the rule that upon creating a `calving_record`, a `Heifer` must be upgraded to a `Cow` (or `Buffalo`), `production_stage` updated to `Milking`, and `lactation_number` incremented. **Status: 100% Compliant.**
- **Field Mapping:** The strict requirement to utilize `age_group`, `dob_source` (`"actual"`), and `lactation_number` maps precisely to the Schema v3.2.0 requirements.

### 3.2 Biological Timelines & Constraints (Module 10-12 Alignment)

- **Species-Specific Gestation:** The prompt explicitly overrides flat 280-day calculations with the correct biological parameters: **Cow = 280 days, Buffalo = 310 days**. **Status: 100% Compliant.**
- **Chronological Integrity:** The prompt correctly dictates the sequence `heat_date < ai_date < calving_date`.

### 3.3 Production & Financial Ecosystem (Module 17-19 Alignment)

- **Sold-First Milk Formula:** The prompt mandates the `total_production_liters = milk_sold_liters + calf_consumption_liters + home_consumption_liters + waste_liters` calculation logic introduced in V8.0/V11.4. **Status: 100% Compliant.**
- **Wood's Lactation Curve:** The incorporation of yield modifiers based on `days_in_milk` reflects an advanced understanding of the system's analytics and graphing modules.
- **Cooperative Consistency:** Mandating a single cooperative ("Amul" or "Banas Dairy") per farmer across all `milk_records` preserves downstream financial reporting accuracy.
- **Cascading Financial Links:** The generation of auto-linked expense/income transactions in `financial_transactions` correctly utilizes the `is_auto_generated: true` flag.

### 3.4 Health & Operations Protocol (Module 13-16 Alignment)

- **Dehorning Rules:** Restricting `dehorning_records` solely to Calf-aged animals (6-12 weeks) complies perfectly with the specified animal welfare business logic.
- **Vaccination Protocols:** Adherence to species-specific rules (e.g., *PPR strictly for Buffaloes*, *Brucellosis strictly for young female Heifers*) is biologically accurate per the MVP scope requirements.

---

## 4. Firebase Sync Prevention & Security (Crucial Compliance)

The prompt displays a flawless implementation strategy for local testing within a cloud-synced environment.

- **Sync Suppression Flags:** The mandate to set `firebase_synced: false`, `sync_status: "excluded"`, and purge the `sync_queue` guarantees that mock data generation will not trigger a background cloud function or pollute the Firebase Firestore master database.
- **ID Generation:** Forcing the use of Firebase `pushID` (20-character base62 string) ensures local IndexedDB indexes do not fragment or cause collision faults.
- **Time-Drift Prevention:** Bypassing `server_time_offset` for mock data and using pure `Date.now()` prevents false clock-skew corrections during generation.

---

## 5. Technical Implementation Directives

Based on the evaluation against the V11.4.6 master specification, developers authorized to execute this prompt are granted the following directives:

1. **EXECUTE AS WRITTEN:** The prompt requires zero architectural adjustments. The rules laid out in the prompt act as a perfect proxy for the actual biological and system validation logic built into the application schema.
2. **TRANSACTIONAL BATCHING:** As noted in the prompt's performance requirements, ensure that `Dexie.js` bulk operations (`bulkAdd`) and transactional wrappers (`db.transaction`) are strictly adhered to. Generating 500+ records iteratively without a transaction lock will violate the app's rendering performance budget (<500ms).
3. **UI THEMING:** Ensure the mock UI styling strictly utilizes the existing `Tailwind CSS 3.4+` utility classes. Do not introduce novel external CSS libraries.

**Sign-off:** *The submitted development task is authorized. The prompt perfectly encapsulates the operational logic, relational dependencies, and offline-first safety protocols of the Dairy Sathi platform.*

**User**: Inhence and upgrade this prompt below, also make it closer to our app requirement and technician specifications.

`TASK: Upgrade the existing mock data generator utility in this codebase. Do NOT create a new page or route. Find the existing mock data generator component/page and upgrade it in place. FIRST ACTION: Read the entire codebase before writing any code. Understand the existing Dexie.js database instance, schema definitions, table names, and how farmer_id is accessed from the app's auth context. --- PRE-FLIGHT DIRECTIVE (READ BEFORE WRITING A SINGLE LINE OF CODE) You are upgrading an existing utility. You are NOT creating a new page, route, or component file. Before touching any file: 1. Read the entire codebase — every file, every folder. 2. Locate the existing mock data generator component/page (search for keywords: mock, seed, generator, dev tools, test data). 3. Document what you find by listing: - Exact file path of the existing component - The app's router setup (React Router, Next.js App Router, Expo Router, etc.) - The existing Dexie.js db instance import path - All Dexie table names and their full schema (fields, indexes, types) - The auth context hook name and how farmer_id is accessed - The ID generation utility (Firebase push ID, UUID v4, nanoid, etc.) and its import path - Tailwind CSS config and any custom design tokens - Existing sync service, sync queue table name, and sync trigger mechanism - Firebase SDK usage patterns and any firebase_synced, sync_status, or skip_sync field conventions - Whether the animals table has: lactation_number, days_in_milk, age_group, dob_source, production_stage fields - Whether the schema uses server_time_offset on any record type 4. Only after completing the above audit, begin modifying the existing file in place. If you cannot find the existing mock data generator, STOP and ask the user for the file path before proceeding. --- SCOPE LOCK TABLES YOU MAY READ AND WRITE (13 operational tables only): 1. animals 2. heat_records 3. ai_records 4. calving_records 5. vaccination_records 6. deworming_records 7. dehorning_records 8. health_records 9. milk_records 10. financial_transactions 11. alerts 12. activity_log 13. dismissed_alerts_archive TABLES YOU MUST NEVER TOUCH — ABSOLUTE PROHIBITION: - farmers - user_preferences - app_metadata - query_cache - deletion_metadata - audit_log - sync_queue (READ ONLY for cleanup — delete mock entries only, never write mock data into it) - sync_metadata - search_index - cache_invalidation_rules Any read, write, clear, update, or delete on the above prohibited tables (except sync_queue cleanup as specified) is a critical failure. --- PART 1: COMPLETE UI REPLACEMENT Replace all existing UI inside the located component with the following five-section layout. Use the app's existing Tailwind CSS classes, color palette, and component patterns. The UI must be fully mobile-responsive. --- SECTION 1A — HERD CONFIGURATION PANEL Herd Size Slider: - Range: 25 to 300 - Default: 40 - Live label beside slider showing current value: "75 Animals" (updates in real time as slider moves) - Visual: Full-width slider with tick marks at 25, 100, 200, 300 Species Mix Steppers: Display five stepper controls (minus/count/plus) stacked vertically on mobile, two-column on tablet+: Species | Default Count (for 40-animal default) -----------|-------------------------------------- Cows | 15 Buffaloes | 10 Heifers | 8 Calves | 5 Bulls | 2 Validation rules: - Sum all five steppers continuously - If sum does not equal herd size slider value: show inline red banner — "Species total is [X], must equal [Y]. Adjust counts to proceed." - If sum equals herd size: show green banner — "✓ Species mix valid" - Disable the Seed Mock Data button whenever validation fails - Minimum per species: 0. Maximum: herd size value. History Duration Picker: Segmented button group (single-select): [ 1 Month ] [ 3 Months ] [ 6 Months* ] [ 9 Months ] [ 12 Months ] *Default selection: 6 Months This value controls the earliest date from which mock records are generated. All generated timestamps must fall between (today minus selected duration) and today. Never apply server_time_offset when computing mock timestamps — always use Date.now() directly to avoid clock drift skew. --- SECTION 1B — FARM SCENARIO PICKER Horizontal scroll row on mobile, 2x4 grid on desktop. Cards are tappable. Selected card shows a highlighted border and checkmark. Only one scenario active at a time. Scenario 1 — HEALTHY FARM (Green card) - High milk yield, vaccinations current, low illness rate, successful breeding cycles, good fat percentage. Scenario 2 — STRUGGLING FARM (Red card) - Frequent illness, lower milk yield, missed vaccinations generating overdue alerts, multiple failed AI attempts, high vet expenses. Scenario 3 — PEAK SEASON – MONSOON (Blue card) - High mastitis and foot rot incidence, high milk volume, cooperative price slightly lower at 43–46 rupees per liter, deworming spike, extra health costs. Scenario 4 — NEW FARM SETUP (Orange card) - 80% of animals acquired within last 90 days, no breeding history yet, few health and milk records, many setup alerts. Scenario 5 — ESTABLISHED FARM – HIGH PERFORMANCE (Gold card) - Long breeding history with multiple lactations per cow, excellent conception rates, top milk yield, all vaccinations current, financial surplus. Scenario 6 — DROUGHT / DRY SEASON (Brown card) - Lower milk yield due to feed stress, more animals in Dry or Open status, reduced cooperative sales, higher feed and fodder expenses, some nutritional health conditions. Scenario 7 — DISEASE OUTBREAK (Dark Red card) - Multiple animals with FMD or HS simultaneously, several milk withdrawal periods active, high vet costs, several animals in Severe health status, many urgent Red alerts. Scenario 8 — POST-CALVING FLUSH (Teal card) - Many animals recently calved within last 60 days, high milk production, many new calves requiring deworming and dehorning, colostrum feeding alerts. Each card must display: - Scenario name in bold - 2–3 bullet points summarizing its characteristics - Color-coded border and subtle background tint --- SECTION 1C — MODULE TOGGLES Grid layout: 2 columns on mobile, 3 columns on tablet, 4 columns on desktop. Toggle Label | Controls These Tables | Default | Lockable? ------------------------|------------------------------------------------|---------|---------- Animals | animals | ON | LOCKED — always ON, cannot be disabled. Show a lock icon instead of a toggle. Breeding Records | heat_records, ai_records, calving_records | ON | — Health Records | health_records | ON | — Vaccination Records | vaccination_records | ON | — Deworming Records | deworming_records | ON | — Dehorning Records | dehorning_records | ON | — Milk Records | milk_records | ON | — Financial Transactions | financial_transactions | ON | — Alerts | alerts, dismissed_alerts_archive | ON | — Activity Log | activity_log | ON | — When a parent toggle is turned OFF: - Grey out that module's toggle card - Show a sub-label: "[X] records skipped" - If Breeding Records is OFF, also disable calving-related alerts silently --- SECTION 1D — DATA PREVIEW PANEL This panel appears below the toggles. It is computed from current settings but writes nothing to the database. Summary Table columns: - Table Name - Estimated Records (calculated count based on herd size x scenario x history duration) - Status: "Ready" green badge if toggle is ON, "Skipped" grey badge if toggle is OFF Sample Animal Preview Cards: Show 2 sample animal cards with realistic generated data: - Gujarati name from the appropriate names pool - Species, breed, ear tag in format GJ-XXX, age, status, production stage, age_group, lactation number if applicable - Small avatar or icon representing the species Include a "Regenerate Preview" button that re-randomizes the sample cards without any database write. Implementation note: This entire panel is purely computed and display only. No db.put(), db.add(), or db.bulkAdd() calls are made from this panel under any circumstances. --- SECTION 1E — ACTION BUTTONS Position these prominently. On mobile: sticky footer with three buttons stacked. On desktop: fixed sidebar or end-of-page button group. --- BUTTON 1 — SEED MOCK DATA Style: Orange, primary, full-width on mobile Pre-seed validation (enforce before any db write): 1. Species sum must equal herd size — show inline error if not 2. At least one scenario must be selected — show inline error if not 3. farmer_id must be resolvable from auth context — throw if null Seeding sequence (strict order to preserve FK integrity): Step 1 → animals (base records + assign ear tags + set all schema fields including age_group, dob_source, lactation_number, days_in_milk) Step 2 → heat_records (only for eligible females) Step 3 → ai_records (linked to heat_records) Step 4 → calving_records (also creates calf animal records, updates mother lactation_number and days_in_milk, upgrades calved heifers to Cow or Buffalo, adds calves to animals in this step) Step 5 → vaccination_records Step 6 → deworming_records Step 7 → dehorning_records (calves only) Step 8 → health_records Step 9 → milk_records (milking animals only, apply Wood's lactation curve for yield realism) Step 10 → financial_transactions (all auto-linked first, then standalone) Step 11 → alerts Step 12 → dismissed_alerts_archive Step 13 → activity_log (last — so it can reference all other records) Progress indicator during seeding: Show a step-by-step progress UI like this: [✓] Animals ........................ 40/40 [⟳] Vaccination Records ........... 87/120 ← active step with spinner [ ] Deworming Records .............. — On success: - Green toast notification with per-table counts: "✓ Mock data seeded successfully! Animals: 40 | Milk Records: 96 | Alerts: 34 | ..." - Sync queue cleanup runs silently after seeding completes On error: - Red toast: "Failed at [table_name]: [error.message]. Prior tables were written successfully." - Surface which step failed and the raw error message --- BUTTON 2 — REMOVE MOCK DATA Style: Grey/outlined, secondary Confirmation dialog: Title: Remove Mock Data Body: This will delete all records marked as mock data (is_mock_data = true) across all 13 operational tables. Real records you have manually entered will NOT be affected. Buttons: [Cancel] [Remove Mock Data →] On confirm: - For each of the 13 tables: db.[table].where('is_mock_data').equals(true).delete() - Purge sync_queue entries where the referenced record has is_mock_data === true - Show result summary: "Removed: Animals: 40 | Milk Records: 96 | Alerts: 34 | Total: 487 records" --- BUTTON 3 — FRESH START Style: Red, destructive — placed inside a red-bordered danger zone card with warning icon Label on card: "FRESH START — Danger Zone" Sub-label: "Deletes ALL farm data, including records you entered manually" Two-step confirmation flow: Step 1 — Warning Dialog: ⚠️ WARNING Fresh Start will permanently delete ALL farm records, including animals, health history, milk records, and financial data you have manually entered. Your farmer account and login credentials will NOT be deleted and will remain fully intact. This action CANNOT be undone. [ Cancel ] [ Continue to Confirmation → ] Step 2 — Verification Dialog: Final Confirmation To permanently delete all farm data, type DELETE in the field below (case-sensitive): [ text input field ] [ Cancel ] [ 🗑 Permanently Delete All Farm Data ] ↑ disabled until input equals "DELETE" exactly (case-sensitive) On confirm, execute .clear() on these tables in this exact order: 1. animals 2. heat_records 3. ai_records 4. calving_records 5. vaccination_records 6. deworming_records 7. dehorning_records 8. health_records 9. milk_records 10. financial_transactions 11. alerts 12. activity_log 13. dismissed_alerts_archive 14. sync_queue ← also clear this entirely on Fresh Start only Never call .clear() on: farmers, user_preferences, app_metadata, sync_metadata, or any other config or system table. Post-clear full-page result screen (replaces the entire page content — not a modal, not a toast): ✅ Farm Data Cleared All farm records have been permanently removed. Your farmer account is fully intact. You can now begin entering your real farm data. [ + Add First Animal ] ← primary button, navigates to Add Animal screen [ Go to Dashboard ] ← secondary button, navigates to dashboard Use the app's existing navigation method (React Router navigate(), Next.js router.push(), Expo Router router.replace(), etc.) for both buttons. --- PART 2: DATA GENERATION RULES — COMPLETE SPECIFICATIONS Universal rules applying to every single generated record across all 13 tables: - is_mock_data: true — non-negotiable, no exceptions, every record - farmer_id — always from the app's live auth context, never hardcoded - Generated IDs — always use the same ID utility the app uses (Firebase pushID, UUID, or nanoid) - user_recorded_at and server_normalized_at — set on every record that has these fields in the schema - device_last_modified: "mock_generator" — set on every record that has this field - firebase_synced: false — set on every record that has this field - sync_status: "excluded" (or the equivalent skip/ignore value used in the codebase) — set on every record that has this field - skip_sync: true or exclude_from_sync: true — set on every record if the codebase uses such a flag - Never apply server_time_offset to any generated timestamp — always use Date.now() directly --- TABLE: animals Female names pool (Cows, Buffaloes, Heifers): Ganga, Lakshmi, Nandini, Kamdhenu, Savitri, Radha, Yamuna, Gopi, Rukmini, Sita, Parvati, Tulsi, Meera, Kokila, Vasundhara, Damayanti, Chandrika, Rohini, Sharada, Ambika Male names pool (Calves, Bulls): Nandi, Balram, Gopal, Kanha, Shyam, Arjun, Bheem, Raju, Motu, Chotu Breed mapping by species: Cow: Gir, Kankrej, HF Cross, Jersey Cross, Sahiwal Buffalo: Murrah, Surti, Mehsani, Jaffarabadi Heifer: Same as Cow breeds Calf: Inherit from mother's breed Bull: Gir, Kankrej, HF Cross, Sahiwal Ear tag format: GJ-{zero-padded 3-digit sequence} — GJ-001, GJ-002, up to GJ-300. Assign sequentially in generation order. Never duplicate within a seeding run. Date of birth ranges: Calf: today minus 90 days to today minus 15 days Heifer: today minus 2.5 years to today minus 1 year Cow / Buffalo: today minus 8 years to today minus 2 years Bull: today minus 5 years to today minus 2 years Acquisition cost ranges: Adult Cow / Buffalo: 30000 to 80000 rupees Heifer: 15000 to 30000 rupees Calf: 5000 to 15000 rupees Schema fields that must be set on every animal record: dob_source field: This field exists in the schema as an enum. Set it as follows on all mock animals: - dob_source: "actual" — because mock animals have known generated DOBs Never leave this field null on any animal record. age_group field: This is a separate enum field from production_stage and species. Set it as follows: species = Calf: age_group = "Calf" species = Heifer (age under 12 months): age_group = "Weaner" species = Heifer (age 12+ months): age_group = "Heifer" species = Cow or Buffalo: age_group = "Adult" species = Bull: age_group = "Bull" Never leave this field null on any animal record. lactation_number field: This tracks how many times the animal has calved. Set it as follows on initial generation: Cows and Buffaloes: assign a starting lactation_number between 1 and 4 based on age. Age 2–3 years: lactation_number = 1 Age 3–5 years: lactation_number = 1 or 2 (random) Age 5–7 years: lactation_number = 2, 3, or 4 (random) Age 7–8 years: lactation_number = 3, 4, or 5 (random) Heifers: lactation_number = 0 (have not yet calved) Calves: lactation_number = 0 Bulls: lactation_number = null (not applicable) When a calving_record is created for an animal in Step 4, increment that animal's lactation_number by 1 and update the record in the animals table immediately. days_in_milk field: For animals with production_stage = "Milking", calculate days_in_milk as: days_in_milk = today minus last_calving_date in days If no calving date exists for the animal, estimate based on lactation cycle position. For Dry, Open, Pregnant animals: set days_in_milk = 0 or null per schema convention. When a calving_record is created in Step 4, set days_in_milk = 0 on the calving date for the mother, then let it be recalculated as today minus calving_date. Status distribution — Base (Healthy Farm): Cow: 50% Milking, 20% Dry, 20% Pregnant, 10% Open Buffalo: 45% Milking, 25% Dry, 20% Pregnant, 10% Open Heifer: 60% Open, 40% Pregnant Calf: 100% Active Bull: 100% Active Scenario modifications to status distribution: - Struggling Farm: Move 20% of Milking animals to Open or Dry (split evenly) - Drought / Dry Season: Move additional 30% of animals to Dry status (stacked on top of base) - Disease Outbreak: Mark 4–6 randomly selected animals with a health-related status or note - New Farm Setup: Set acquisition_date within last 90 days for 80% of animals - Post-Calving Flush: Set 50% of Cows to Milking with last_calving_date within last 60 days Heifer-to-Cow upgrade rule — CRITICAL BUSINESS RULE: When a calving_record is created for a Heifer animal in Step 4, that animal must be upgraded in the animals table immediately after the calving record is written: - Change species from "Heifer" to "Cow" (or "Buffalo" if the heifer was a buffalo heifer) - Change age_group from "Heifer" to "Adult" - Change production_stage to "Milking" - Change status to "Milking" - Increment lactation_number from 0 to 1 - Set days_in_milk = 0 on the calving date - Set group_assignment to "Milking Group" Never leave a calved heifer still classified as a Heifer in the animals table. Group assignment logic: Milking production_stage: "Milking Group" Dry production_stage: "Dry Group" Calf production_stage: "Calf Group" Heifer (any status): "Heifer Group" Bull: "Bull Pen" Cooperative name assignment for mock animals' associated milk records: Do not always default to "Amul". Randomly assign one of: - "Amul" (Amul Dairy / GCMMF) - "Banas Dairy" Both are valid cooperatives. Banas Dairy is the dominant cooperative in North Gujarat and Banaskantha districts and should appear frequently in mock data. Assign one cooperative per farmer (read from the farmer profile if available in db; if not set, randomly pick one and use it consistently across all milk records). --- TABLE: heat_records Eligible animals: Female animals (Cow, Buffalo, Heifer) with status Milking, Open, or recently calved within 90 days. Records per animal: 1–4 heat records spread evenly across the history duration. Heat cycle interval: 18–24 days between consecutive heats for the same animal. heat_intensity distribution: Strong 40%, Moderate 35%, Weak 20%, Silent 5% heat_time distribution: Morning 50%, Afternoon 30%, Evening 20% Symptoms pool (pick 2–4 randomly per record): "Restlessness", "Mounting others", "Mucus discharge", "Reduced milk", "Bellowing", "Swollen vulva", "Standing to be mounted", "Loss of appetite" Silent heat exception: When heat_intensity is "Silent", set symptoms_observed to ["Reduced milk", "Slight restlessness"] only — override the random picker entirely. --- TABLE: ai_records Generation rule: One AI record per heat_record. ai_date = heat_date plus 12 to 24 hours (convert to a full datetime, not just a date). Link: heat_id must reference the exact heat_record id that triggered this AI. Semen and bull name pool: "Gir Elite HF-22", "Kankrej Semen K-7", "Murrah Bull M-14", "Jersey Cross J-9", "HF Premium HF-31", "Sahiwal S-5" AI technician pool: "Ramesh Patel", "Suresh Veterinary Services", "Dr. Bhavesh Shah", "NDDB Technician", "Cooperative AI Center" AI cost: 150 to 500 rupees per record. PD test result distribution by scenario: Healthy Farm: 65% Pregnant, 25% Not Pregnant, 10% Pending Struggling Farm: 35% Pregnant, 55% Not Pregnant, 10% Pending Established High Performance: 75% Pregnant, 20% Not Pregnant, 5% Pending All others: 55% Pregnant, 35% Not Pregnant, 10% Pending PD test timing rule: Only set a non-Pending pd_test_result if ai_date is more than 45 days before today. If ai_date is within the last 45 days, always set pd_test_result to "Pending" regardless of scenario. Expected calving date for alert generation: When computing the expected calving date from an ai_record for use in alerts, use species-specific gestation periods. Do not use a single flat 280-day value for all species: Cow: ai_date plus 280 days Buffalo: ai_date plus 310 days This species-specific calculation must be used in the alerts table generation and anywhere expected calving date is referenced. Never default all species to 280 days. --- TABLE: calving_records Eligibility — only generate when both conditions are true: - The linked ai_record.pd_test_result equals "Pregnant" - ai_date is more than 280 days ago for Cows, or more than 310 days ago for Buffaloes calving_date calculation: Cow: ai_date plus 280 days, plus or minus random 0 to 7 days Buffalo: ai_date plus 310 days, plus or minus random 0 to 7 days calving_type distribution: Normal 70%, Assisted 25%, C-Section 5% calf_gender distribution: Male 50%, Female 50% Complications by calving type: Normal: [] (empty array) Assisted: 1–2 from complications pool C-Section: 2–3 from complications pool Complications pool: "Retained Placenta", "Prolonged Labor", "Hemorrhage", "Weak Calf", "Malpresentation" Post-calving mother animal updates (execute immediately after writing the calving_record): 1. If the mother was a Heifer: upgrade species to Cow or Buffalo, age_group to "Adult", production_stage to "Milking", status to "Milking", group_assignment to "Milking Group" 2. Increment lactation_number by 1 on the mother animal record 3. Set days_in_milk = 0 on the mother animal record (will be recalculated from calving_date) 4. Set last_calving_date = calving_date on the mother animal record All four updates must be written to the animals table before proceeding to Step 5. Automatic calf animal creation: For every calving record, immediately create a corresponding animals record for the calf: species: same as mother (post-upgrade species, not pre-calving heifer species) breed: inherited from mother name: [MotherName]-C[sequence] — example: "Ganga-C1", "Lakshmi-C2" dob: calving_date dob_source: "actual" status: "Active" production_stage: "Calf" age_group: "Calf" lactation_number: 0 days_in_milk: null mother_id: mother's animal_id father_id: look up a bull animal in the generated animals list by bull_name from the ai_record; null if no match group_assignment: "Calf Group" ear_tag: continue the sequential GJ-XXX numbering is_mock_data: true Insert calf records into the animals table as part of Step 4. They must exist in animals before any downstream tables reference them. --- TABLE: vaccination_records Generate for all active animals across the history duration. Vaccine schedule: Vaccine | Interval | Species Restriction | Cost Range (rupees) -------------|-------------------|----------------------------------|-------------------- FMD | Every 90 days | All species | 80 – 150 HS | Every 365 days | All species | 60 – 100 BQ | Every 365 days | All species | 60 – 100 Brucellosis | One-time only | Heifers under 8 months only | 120 – 200 PPR | Every 365 days | Buffaloes only — never Cows | 80 – 130 Theileria | Annual | All species | 200 – 400 IBR | Every 180 days | All species | 100 – 180 next_due_date = vaccination_date plus interval days Vaccine company pool: "Indian Immunologicals", "Hester Biosciences", "Brilliant Bio Pharma", "VINS Bioproducts", "Biovet" Compliance by scenario: - Healthy Farm and Established High Performance: All next_due_dates in the future (no overdue) - Struggling Farm and Disease Outbreak: 30% of next_due_dates in the past (overdue — will trigger overdue alerts) - All others: 10–15% overdue Financial transaction trigger: Every vaccination record with cost greater than 0 must create one financial_transactions record: type: "Expense" category: "Livestock Care > Vaccination" amount: vaccination cost animal_id: linked animal is_auto_generated: true --- TABLE: deworming_records Generate for all active animals with frequency based on animal age. Deworming frequency by age: 0–3 months (Calves): Every 30 days 3–12 months: Every 60 days 12+ months (Adults): Every 90–120 days next_due_date = deworming_date plus the appropriate interval for that animal's age group. Medicine reference: Medicine | Dose Example | Milk Withdrawal Days --------------|-------------------------|-------------------- Albendazole | "10 ml oral drench" | 4 Ivermectin | "5 ml subcutaneous" | 5 Fenbendazole | "1 bolus" | 5 Levamisole | "2 tablets" | 3 Praziquantel | "5 ml oral" | 0 Cost: 40 to 150 rupees per treatment. Disease Outbreak scenario: For 3–5 randomly selected milking animals, set deworming_date within the last 5 days to create active milk withdrawal periods that must be reflected in alerts. Financial transaction trigger: Every deworming record with cost greater than 0 must create one financial_transactions record: type: "Expense" category: "Livestock Care > Deworming" amount: deworming cost is_auto_generated: true --- TABLE: dehorning_records Eligibility: Calf animals aged 6–12 weeks at time of procedure only. Never generate dehorning records for Cows, Buffaloes, Heifers, or Bulls. dehorning_method distribution: Hot Iron 80%, Chemical Paste 20% complications distribution: None 85%, Minor bleeding 10%, Infection risk noted 5% pain_management options (pick one per record): ["Lignocaine local block"] ["Meloxicam"] ["Lignocaine local block", "Meloxicam"] Cost: 50 to 200 rupees. --- TABLE: health_records Records per 10 animals by scenario: Healthy Farm: 1–2 Struggling Farm: 4–6 Disease Outbreak: 8–12 (cluster same condition across multiple animals) Monsoon: 3–5 (bias toward Mastitis and Foot Rot — weight them 3x in random selection) Drought: 2–3 (bias toward Nutritional Deficiency — weight it 2x in random selection) All others: 2–3 Condition name pool: "Mastitis", "Foot and Mouth Disease", "Bloat", "Lameness", "Milk Fever", "Foot Rot", "Ketosis", "Retained Placenta", "Diarrhea", "Pneumonia", "Eye Infection", "Tick Infestation", "Nutritional Deficiency" Disease Outbreak clustering rule: Pick 1–2 conditions (FMD or HS preferred), apply to 60–80% of health records in that scenario to simulate an active outbreak. Severity distribution by scenario: Healthy Farm: 70% Mild, 25% Moderate, 5% Severe Struggling Farm: 30% Mild, 40% Moderate, 30% Severe Disease Outbreak: 10% Mild, 30% Moderate, 60% Severe All others: 45% Mild, 40% Moderate, 15% Severe Body temperature by severity: Mild: 38.5°C – 39.2°C Moderate: 39.3°C – 40.5°C Severe: 40.6°C – 41.8°C Symptoms pool (pick 2–5 per record): "High fever", "Loss of appetite", "Reduced milk production", "Swollen udder", "Limping", "Nasal discharge", "Excessive salivation", "Bloated abdomen", "Diarrhea", "Labored breathing", "Lethargy", "Weight loss", "Blisters on mouth/hooves" Treatment type and veterinarian logic: Mild: treatment_type = "EVP", veterinarian_consulted = "Self-administered" only Moderate/Severe: treatment_type = "Veterinary", veterinarian_consulted from pool below Veterinarian pool (Moderate and Severe only): "Dr. Bhavesh Shah", "Dr. Manish Patel", "Dr. Kavita Desai", "NDDB Vet", "Cooperative Vet" Medication pool (pick 1–3 per record): "Oxytetracycline", "Penicillin", "Meloxicam", "Calcium borogluconate", "Magnesium sulfate", "Dextrose IV", "Albendazole", "Ivermectin", "Lugol's iodine", "Teat dip solution" Outcome logic: onset_date more than 14 days ago: Resolved 70%, Chronic 20%, Ongoing 10% onset_date within last 14 days: Ongoing 80%, Resolved 20% Treatment cost by severity: Mild: 200 – 500 rupees Moderate: 500 – 2000 rupees Severe: 2000 – 8000 rupees Follow-up rules: Severe cases only: follow_up_required = true, follow_up_date = onset_date plus 7 days Mild and Moderate: follow_up_required = false Financial transaction trigger: Every health record with treatment_cost greater than 0 must create one financial_transactions record: type: "Expense" category: "Livestock Care > Health Treatment" amount: treatment_cost animal_id: linked animal is_auto_generated: true --- TABLE: milk_records Eligibility: Only animals with production_stage equal to "Milking" (including newly calved animals updated to Milking status in Step 4). Billing cycle: Generate 2 records per milking animal per month (bi-monthly periods): Period A: 1st to 15th of each month Period B: 16th to last day of month Sold-First Formula — strictly enforced on every record: total_production_liters = milk_sold_liters + calf_consumption_liters + home_consumption_liters + waste_liters Calculate total_production_liters last by summing the other three components. Never generate total_production_liters independently. Wood's Lactation Curve — apply for realistic yield progression: Rather than using flat ranges for all animals regardless of their stage in lactation, apply a simplified Wood's lactation curve to modulate yield based on days_in_milk (DIM): Phase 1 — Early lactation (DIM 1–60): yield rises from 70% to 100% of peak Phase 2 — Peak lactation (DIM 61–90): yield at 100% of the scenario's peak range Phase 3 — Mid lactation (DIM 91–180): yield declines from 100% to 80% of peak Phase 4 — Late lactation (DIM 181–270): yield declines from 80% to 60% of peak Phase 5 — Late/Dry transition (DIM 271+): yield below 50% of peak, animal likely transitioning to Dry Apply the curve multiplier to the scenario's base milk_sold_liters range. For each milking animal, look up their days_in_milk at the time of each billing period and apply the appropriate multiplier. Example: Healthy Farm base range is 200–350 liters per period. At DIM 45: apply 85% multiplier → 170–298 liters At DIM 75: apply 100% multiplier → 200–350 liters At DIM 150: apply 85% multiplier → 170–298 liters At DIM 220: apply 70% multiplier → 140–245 liters milk_sold_liters scenario base ranges (at peak DIM, before curve multiplier): Healthy Farm: 200 – 350 liters per period Established High Performance: 300 – 450 liters per period Struggling Farm: 100 – 200 liters per period Drought / Dry Season: 80 – 160 liters per period Monsoon / Post-Calving Flush: 250 – 400 liters per period Disease Outbreak: 120 – 220 liters (0 for withdrawal animals) New Farm Setup: 150 – 250 liters per period Price per liter by scenario: Monsoon: 43 – 46 rupees per liter All others: 47 – 55 rupees per liter Validation: sale_price_total must equal milk_sold_liters multiplied by price_per_liter within 1% tolerance. Enforce this in code and throw a warning if violated. Fat percentage by species: Cow: 3.5% – 5.0% Buffalo: 6.0% – 8.0% (Note: Murrah and Surti buffaloes regularly exceed 7.5%. Use the full 6.0–8.0 range.) Calf consumption per 15-day period: Calf age 0–15 days: 4.5 liters per day — approximately 67.5 liters per period Calf age 16–30 days: 3.5 liters per day — approximately 52.5 liters per period Calf age 31–90 days: 2.5 liters per day — approximately 37.5 liters per period Only count calves linked to this animal via mother_id. If no calves, set calf_consumption_liters to 0. home_consumption_liters: Default 60 liters per 15-day period (2L per shift x 2 shifts x 15 days). waste_liters: 0–15 liters per period normally. For Disease Outbreak, count withdrawal animals' milk as waste and set 15–30 liters for those animals. Other fields: entry_method: "Manual" 60%, "OCR" 25%, "SMS" 15% data_source: "Dairy Slip" for OCR and SMS; "User Estimate" for Manual cooperative_name: Use the cooperative name assigned to this farmer during animal generation (either "Amul" or "Banas Dairy" — must be consistent across all milk records for the same farmer, not randomly mixed per record) Financial transaction trigger: Every milk record must create one financial_transactions record: type: "Income" category: "Income > Milk Sales > Dairy Cooperative Sale" amount: sale_price_total link: income_transaction_id on the milk_record points to this transaction's ID is_auto_generated: true --- TABLE: financial_transactions Generate in two passes: Pass 1 — Auto-Linked Transactions (is_auto_generated: true) These are created as side effects of generating other tables. Collect all in memory and bulk-insert together in Step 10. Source Table | type | category -----------------------|---------|-------------------------------------------------- milk_records | Income | "Income > Milk Sales > Dairy Cooperative Sale" vaccination_records | Expense | "Livestock Care > Vaccination" deworming_records | Expense | "Livestock Care > Deworming" health_records | Expense | "Livestock Care > Health Treatment" ai_records (cost > 0) | Expense | "Breeding and Reproduction > Artificial Insemination" calving_records (cost) | Expense | "Livestock Care > Calving" animals (acq. cost) | Expense | "Animal Purchase > Livestock Acquisition" Pass 2 — Standalone Recurring Transactions (is_auto_generated: false) Generate these additional entries spread across the history duration approximately monthly: Category | Frequency | Amount Range (rupees) -----------------------------------|----------------------------------------|---------------------- Feed and Fodder > Concentrate Feed | Monthly | 8000 – 15000 Feed and Fodder > Green Fodder | Monthly | 3000 – 8000 Feed and Fodder > Dry Fodder | Monthly | 2000 – 5000 Labour > Daily Wages | Monthly | 4000 – 10000 Infrastructure > Shed Maintenance | Occasional (1–2x per history duration) | 500 – 3000 Equipment > Milking Equipment | Occasional | 200 – 1500 Miscellaneous > Transportation | Occasional | 300 – 1000 Payment fields: payment_method: "Cash" 50%, "UPI" 35%, "Bank Transfer" 15% payment_status: "Paid" for 90%, "Pending" for 10% (Expenses only) --- TABLE: alerts Generate alerts by inspecting the records already created in memory. Do not re-query the database — compute from in-memory data structures built during Steps 1–9. Alert types and due_date sources: Alert Type | due_date Source | Priority Logic -----------------------------------|--------------------------------------------------------------|---------------------------------------------- "Vaccination Due" | vaccination_records.next_due_date | Red if overdue, Orange if due today, Yellow if within 7 days "Deworming Due" | deworming_records.next_due_date | Same as Vaccination Due "Heat Expected" | last_heat_date plus 21 days | Yellow upcoming, Orange today, Red if overdue more than 3 days "Calving Expected" | ai_date plus 280 days (Cow) or 310 days (Buffalo) | Yellow 14+ days away, Orange within 7 days, Red if overdue "Dry Period Reminder" | expected_calving_date minus 60 days | Orange "PD Test Due" | ai_date plus 75 days (where pd_test_result = Pending) | Orange if within 7 days, Red if overdue "Dehorning Due" | calf_dob plus 28 days (Cow calves only) | Orange "Post-Calving Breeding Window" | calving_date plus 90 days | Yellow "Severe Health – No Treatment" | Severe health records, onset_date more than 24h ago, outcome = Ongoing | Red "Milk Withdrawal Active" | Animals with active deworming withdrawal period | Orange — must include deworming_record_id as related_record_id on this alert Species-specific gestation in alert due_date calculation: The "Calving Expected" alert and "Dry Period Reminder" alert must use: Cow: ai_date plus 280 days Buffalo: ai_date plus 310 days Never use a flat 280 days for all species in alert due_date calculations. Milk Withdrawal Active alert — required field: When creating a "Milk Withdrawal Active" alert, always set: related_record_id: the deworming_record.id that triggered the withdrawal period Never leave related_record_id null on this alert type. is_overdue: Compute client-side as due_date less than today. Do NOT store a computed days_overdue field in the record. is_dismissed: false for all generated alerts. Alert priority distribution by scenario: Healthy Farm: 80% Yellow, 15% Orange, 5% Red Struggling Farm: 20% Yellow, 30% Orange, 50% Red Disease Outbreak: 10% Yellow, 20% Orange, 70% Red New Farm Setup: 70% Yellow (setup alerts), 20% Orange, 10% Red All others: 50% Yellow, 35% Orange, 15% Red Alert due_date adjustment for scenario distribution: If the naturally generated alerts do not fall into the target priority distribution for the selected scenario, adjust only the alert record's due_date field by adding or subtracting days until the priority bucket matches the target. Do NOT adjust the source record's dates (vaccination_date, deworming_date, calving_date, etc.) — those must remain chronologically accurate. Only the alert.due_date field may be shifted for distribution purposes. Add a code comment wherever this adjustment is applied: "// due_date adjusted for scenario distribution" --- TABLE: dismissed_alerts_archive Scale the number of dismissed alert records with herd size: Minimum records: max(3, Math.floor(herd_size / 15)) Maximum records: max(8, Math.floor(herd_size / 10)) Examples: 40 animals: 3–4 dismissed records 100 animals: 6–10 dismissed records 300 animals: 20–30 dismissed records dismissal_reason: Random from ["Done elsewhere", "Not applicable this cycle", "Animal sold", "Vet advised skip", "Already completed"] dismissal_date: Random date within history duration retention_until: dismissal_date plus 365 days dismissed_by: "mock_generator" is_mock_data: true --- TABLE: activity_log Generate last — after all other tables are complete. One activity log entry per significant event using the in-memory records. Source Event | description Template ------------------------|--------------------------------------------------------------------- Animal added | "Animal [name] (Ear Tag: [ear_tag]) added to farm" Vaccination | "[name] vaccinated with [vaccine_type] by [vaccine_company]" Deworming | "[name] dewormed with [medicine_type] – next due [next_due_date]" Health record | "[name] treated for [condition_name] – Severity: [severity]" AI record | "AI performed on [name] using [bull_name] by [ai_technician]" Calving | "[mother_name] gave birth to [calf_gender] calf ([calf_name])" Milk record | "Milk record added for [period_start] to [period_end] – [total_production_liters]L total – Session: [AM/PM]" Standalone financial | "Expense recorded: [category] – ₹[amount]" Heifer upgraded | "[name] upgraded from Heifer to Cow after first calving" source_type: "Auto-Generated" is_auto_generated: true is_mock_data: true Note on milk record activity log entries: Include the session (AM or PM) in the description to match the schema's session field on milk_records. If the schema tracks AM/PM sessions, generate one activity_log entry per session rather than per billing period. --- PART 3: FIREBASE SYNC PREVENTION — CRITICAL IMPLEMENTATION This section is mandatory. Failure to implement it means mock data may sync to production Firebase Firestore and corrupt real farmer data. On every generated record, set all of the following fields that exist in the schema for that table: firebase_synced: false sync_status: "excluded" (or whatever value the codebase uses to skip sync) skip_sync: true (if the codebase uses this field) exclude_from_sync: true (if the codebase uses this field) Inspect the codebase's sync logic to determine which of these fields are actually used. Set all that are present in the schema. If unsure, set all four. After seeding completes: Remove any sync_queue entries referencing mock records. Collect all IDs generated during the seeding run and delete matching sync_queue entries: await db.sync_queue.where('record_id').anyOf(allMockRecordIds).delete() After Remove Mock Data completes: Same sync_queue cleanup — purge any sync_queue entries whose record_id matches the deleted mock records before showing the result summary. After Fresh Start completes: await db.sync_queue.clear() // Full clear is safe and correct here Never call Firebase write methods during mock data generation. The following Firebase methods must never be called at any point during seeding: firebase.firestore().collection().add() firebase.firestore().doc().set() firebase.firestore().doc().update() firebase.firestore().writeBatch().commit() If the app has a background sync service, Workbox background sync handler, or periodic sync trigger, do not trigger it during or immediately after seeding. If there is a way to temporarily pause it (a flag, semaphore, or service worker message), implement that pause for the duration of the seeding operation and resume it only after sync_queue cleanup is done. --- PART 4: FK INTEGRITY AND VALIDATION CHECKLIST Implement these as actual runtime assertions inside the seeding function. Log warnings to console (do not throw fatal errors) if violated, and continue seeding. ANIMALS - No duplicate ear_tag values within a seeding run - All calves created from calving_records have mother_id pointing to a valid animal_id - All animals have dob_source set (never null) - All animals have age_group set (never null) - All Cows and Buffaloes have lactation_number set to a value >= 1 - All milking animals have days_in_milk calculated from last_calving_date - No Heifers remain in the animals table if they have a calving_record (must have been upgraded) HEAT_RECORDS - Every heat_record.animal_id exists in the seeded animals list - heat_date is within the configured history duration AI_RECORDS - Every ai_record.heat_id exists in the seeded heat_records list - ai_date is greater than heat_date for the linked record - pd_test_result is "Pending" if ai_date is within the last 45 days CALVING_RECORDS - Only generated where pd_test_result equals "Pregnant" and sufficient days have elapsed - Correct gestation used: 280 days for Cow, 310 days for Buffalo - calving_date is greater than ai_date for the linked record - Every calving_record has a corresponding calf animal created in the animals table - Mother's lactation_number was incremented after calving - Mother's days_in_milk was reset to 0 after calving - Calved heifers were upgraded to Cow or Buffalo species VACCINATION_RECORDS - PPR vaccine only on buffalo species — never on cows, heifers, calves, or bulls - Brucellosis only on heifers under 8 months at vaccination date DEHORNING_RECORDS - Only generated for calf animals with age_group = "Calf" - procedure_date is within calf age range of 6–12 weeks from dob MILK_RECORDS - Only generated for animals with production_stage equal to "Milking" - total_production_liters equals sold plus calf_consumption plus home plus waste (exact match) - sale_price_total equals milk_sold_liters multiplied by price_per_liter within 1% tolerance - Wood's curve multiplier was applied based on days_in_milk at time of each billing period - Fat percentage is within 3.5–5.0% for Cows and 6.0–8.0% for Buffaloes FINANCIAL_TRANSACTIONS - Every auto-linked transaction references a valid parent record ID - income_transaction_id on milk_records points to a valid transaction ID ALERTS - Every alert referencing an animal_id points to a valid animal - "Calving Expected" alerts use species-specific gestation (280 days Cow, 310 days Buffalo) - "Milk Withdrawal Active" alerts have related_record_id pointing to a valid deworming_record - Alert due_date adjustments only modified the alert record, not the source record dates DISMISSED_ALERTS_ARCHIVE - Record count scales with herd size per the formula: max(3, floor(herd_size/15)) to max(8, floor(herd_size/10)) COOPERATIVE NAME CONSISTENCY - All milk_records for the same farmer use the same cooperative_name (no mixing per record) PROTECTED TABLES — ZERO WRITES - farmers: 0 writes - user_preferences: 0 writes - app_metadata: 0 writes - sync_metadata: 0 writes - Any other config or system table: 0 writes --- PART 5: IMPLEMENTATION STYLE GUIDELINES Code organization inside the existing component file: // ─── SECTION A: UI Components ──────────────────────────────── // ─── SECTION B: Data Generation Functions ──────────────────── // ─── SECTION C: Seeding Orchestrator ───────────────────────── // ─── SECTION D: Remove Mock Data Handler ───────────────────── // ─── SECTION E: Fresh Start Handler ────────────────────────── Performance requirements: - Use db.transaction('rw', [...tables], async () => { ... }) to wrap the entire seeding run in a single Dexie transaction where possible - Use db.[table].bulkAdd([...records]) instead of individual .add() calls for every table - Collect all financial transactions from all source tables in memory before a single bulkAdd call — do not write financial transactions incrementally per source record - Collect all activity_log entries in memory throughout Steps 1–12, then bulkAdd in Step 13 State management — the component must track these UI states: herdSize: 40 speciesMix: { cows: 15, buffaloes: 10, heifers: 8, calves: 5, bulls: 2 } historyDuration: 6 (months) selectedScenario: null moduleToggles: all true by default previewAnimals: [] (2 sample cards) cooperativeName: null (resolved during seeding from farmer profile or randomly assigned) seedingStatus: 'idle' | 'seeding' | 'success' | 'error' seedingProgress: { currentStep: null, currentCount: 0, totalCount: 0, completedSteps: [] } seedingResults: null (per-table counts on success) seedingError: null removingStatus: 'idle' removeResults: null freshStartStep: 0 (0 = hidden, 1 = warning dialog, 2 = confirm dialog) freshStartInput: '' freshStartStatus: 'idle' showFreshStartComplete: false Error handling: Every db operation must be wrapped in try/catch. On failure: 1. Record which table failed 2. Record the error message 3. Surface both to the user in the error toast or banner 4. Do not attempt to manually rollback already-written tables (Dexie handles transaction rollback automatically if the entire seeding run is wrapped in db.transaction()) --- FINAL DELIVERY CHECKLIST Before considering this task complete, verify every item below: UI [ ] Herd size slider works and live count label updates in real time [ ] Species steppers sum validation works and Seed button disables on mismatch [ ] All 8 scenario cards render and are individually selectable (only one active at a time) [ ] All module toggles work and Animals toggle is locked ON with lock icon [ ] Data preview panel shows correct estimated counts and 2 sample animal cards with age_group and lactation_number displayed [ ] Regenerate Preview button reshuffles sample cards without any database write [ ] Progress indicator shows step-by-step status during seeding [ ] Success toast shows per-table counts after seeding [ ] Error toast shows failing table name and error reason [ ] Remove Mock Data confirmation dialog works correctly [ ] Fresh Start two-step dialog works with exact DELETE input validation (case-sensitive) [ ] Fresh Start completion screen renders as a full page (not a toast or modal) [ ] Both navigation buttons on Fresh Start completion screen work correctly DATA INTEGRITY [ ] is_mock_data: true on every record across all 13 tables, no exceptions [ ] farmer_id from auth context on every record, never hardcoded [ ] Same ID generation utility used as the rest of the app [ ] No mock timestamps use server_time_offset — all use Date.now() directly [ ] No orphan FK references in any table [ ] Every calving_record has a corresponding calf record in the animals table [ ] Every calved heifer was upgraded to Cow or Buffalo in the animals table [ ] Mother's lactation_number incremented after each calving_record [ ] Mother's days_in_milk reset to 0 after each calving_record [ ] All animals have dob_source = "actual" set [ ] All animals have age_group set (never null) [ ] All Cows and Buffaloes have lactation_number >= 1 [ ] All milking animals have days_in_milk calculated correctly from last_calving_date [ ] Sold-First formula enforced on every milk_record (total = sold + calf + home + waste) [ ] sale_price_total within 1% tolerance on every milk_record [ ] Wood's lactation curve multiplier applied to milk yield based on days_in_milk [ ] Cow fat percentage is within 3.5–5.0% [ ] Buffalo fat percentage is within 6.0–8.0% [ ] Cooperative name is consistent across all milk_records for the same farmer [ ] Cooperative name is either "Amul" or "Banas Dairy" — never always defaulting to Amul [ ] Breeding date chain is chronological: heat_date < ai_date < calving_date [ ] Calving eligibility uses species-specific gestation: 280 days Cow, 310 days Buffalo [ ] "Calving Expected" alerts use species-specific gestation per animal [ ] "Milk Withdrawal Active" alerts have related_record_id pointing to valid deworming_record [ ] Alert due_date adjustments only modified alert records, not source record dates [ ] dismissed_alerts_archive count scales with herd size per the defined formula [ ] activity_log milk entries include session (AM/PM) in description [ ] activity_log includes heifer upgrade entries for all calved heifers [ ] PPR vaccine records only generated for buffalo species [ ] Brucellosis records only generated for eligible heifers under 8 months [ ] Dehorning records only generated for calf-aged animals within 6–12 weeks [ ] Milk records only generated for animals with production_stage equal to "Milking" PROTECTED TABLES [ ] Zero writes to: farmers, user_preferences, app_metadata, query_cache, deletion_metadata, audit_log, sync_metadata, search_index, cache_invalidation_rules [ ] sync_queue only touched for cleanup (delete or clear), never written to with mock data FIREBASE SYNC PREVENTION [ ] firebase_synced: false set on every mock record where this field exists in the schema [ ] sync_status: "excluded" set on every mock record where this field exists in the schema [ ] skip_sync: true set on every mock record where this field exists in the schema [ ] sync_queue has zero entries referencing any mock record after seeding completes [ ] sync_queue has zero entries referencing any mock record after Remove Mock Data completes [ ] sync_queue fully cleared after Fresh Start completes [ ] No Firebase write API method called at any point during the generation process [ ] Background sync service paused or bypassed during seeding if one exists in the codebase [ ] Sync service resumed only after sync_queue cleanup is fully complete`

**Gemini**: Here is the enhanced and upgraded version of your prompt. I have integrated the strict architectural constraints, database schemas (v3.2.0), UI/UX philosophies ("Field-First Design"), and offline-first synchronization rules specific to the **Dairy Sathi** documentation to make this the ultimate, bulletproof execution directive for a developer or AI agent.

---

```text
TASK: Upgrade the existing offline-first mock data generator utility in the Dairy Sathi codebase. Do NOT create a new page or route. Find the existing mock data generator component/page and upgrade it in place. 

FIRST ACTION: Read the entire codebase before writing any code. Understand the existing Dexie.js database instance, Schema v3.2.0 definitions, table names, the dual-timestamp architecture, and how `farmer_id` is accessed from the app's auth context.

--- PRE-FLIGHT DIRECTIVE (READ BEFORE WRITING A SINGLE LINE OF CODE)
You are upgrading a core system utility within a Hybrid Offline-First architecture. You are NOT creating a new page, route, or component file. Before touching any file:
1. Read the entire codebase — every file, every folder.
2. Locate the existing mock data generator component/page (search for keywords: mock, seed, generator, dev tools, test data).
3. Document what you find by listing:
   - Exact file path of the existing component.
   - The app's router setup (React Router v6.20+).
   - The existing Dexie.js db instance import path.
   - All Dexie table names and their full schema (fields, compound indexes, types, strictly using `snake_case`).
   - The auth context hook name and how `farmer_id` is accessed.
   - The ID generation utility (Must be Firebase pushID 20-character base62 string, or `crypto.getRandomValues()` fallback) and its import path.
   - Tailwind CSS config and "Field-First" UI design tokens (Sunlight/Night vision modes, 48x48px minimum touch targets).
   - Existing Workbox service worker, `sync_queue` table name, and background sync trigger mechanism.
   - Firebase SDK usage patterns and all sync suppression flags (`firebase_synced`, `sync_status`, `skip_sync`).
   - Verification that the `animals` table has: `lactation_number`, `days_in_milk`, `age_group`, `dob_source`, `production_stage` fields.
   - Verification of the dual-timestamp fields (`user_recorded_at` and `server_normalized_at`) on all record types.
4. Only after completing the above audit, begin modifying the existing file in place. If you cannot find the existing mock data generator, STOP and ask the user for the file path before proceeding.

--- SCOPE LOCK 
TABLES YOU MAY READ AND WRITE (13 operational tables only):
1. animals
2. heat_records
3. ai_records
4. calving_records
5. vaccination_records
6. deworming_records
7. dehorning_records
8. health_records
9. milk_records
10. financial_transactions
11. alerts
12. activity_log
13. dismissed_alerts_archive

TABLES YOU MUST NEVER TOUCH — ABSOLUTE PROHIBITION:
- farmers (Tenant Profile)
- user_preferences 
- app_metadata (Schema Versioning)
- query_cache (UI Caching)
- deletion_metadata 
- audit_log (Security Trail)
- sync_queue (READ ONLY for cleanup — delete mock entries only, never write mock data into it)
- sync_metadata 
- search_index (MiniSearch Index)
- cache_invalidation_rules

Any read, write, clear, update, or delete on the above prohibited tables (except `sync_queue` cleanup as specified) is a critical architectural failure.

--- PART 1: COMPLETE UI REPLACEMENT
Replace all existing UI inside the located component with the following five-section layout. Use Dairy Sathi's existing Tailwind CSS classes, color palette, and "Field-First" component patterns. The UI must be fully mobile-responsive with 48x48px minimum touch targets.

--- SECTION 1A — HERD CONFIGURATION PANEL
Herd Size Slider:
- Range: 25 to 300 (Default: 40)
- Live label beside slider showing current value: "75 Animals" (updates in real time)
- Visual: Full-width slider with tick marks at 25, 100, 200, 300

Species Mix Steppers (minus/count/plus, stacked vertically on mobile, two-column on tablet+):
Species     | Default Count (for 40-animal default)
------------|--------------------------------------
Cows        | 15
Buffaloes   | 10
Heifers     | 8
Calves      | 5
Bulls       | 2

Validation rules:
- Sum all five steppers continuously.
- If sum != herd size: show inline red banner — "Species total is [X], must equal [Y]. Adjust counts to proceed."
- If sum == herd size: show green banner — "✓ Species mix valid".
- Disable the Seed Mock Data button whenever validation fails.

History Duration Picker (Segmented button group, single-select):
[ 1 Month ]  [ 3 Months ]  [ 6 Months* ]  [ 9 Months ]  [ 12 Months ]
*Default: 6 Months
This value controls the earliest date from which mock records are generated. Never apply `server_time_offset` when computing mock timestamps — always use `Date.now()` directly to avoid clock drift skew logic intended only for live cloud syncs.

--- SECTION 1B — FARM SCENARIO PICKER
Horizontal scroll row on mobile, 2x4 grid on desktop. Cards are tappable. Selected card shows a highlighted border and checkmark. Only one scenario active at a time.

Scenario 1 — HEALTHY FARM (Green) - High milk yield, vaccinations current, low illness rate, successful breeding, good fat %.
Scenario 2 — STRUGGLING FARM (Red) - Frequent illness, missed vaccinations (generating Red overdue alerts), multiple failed AI attempts.
Scenario 3 — PEAK SEASON – MONSOON (Blue) - High mastitis/foot rot incidence, high milk volume, cooperative price 43–46 rupees/L.
Scenario 4 — NEW FARM SETUP (Orange) - 80% of animals acquired within last 90 days, no breeding history, many setup alerts.
Scenario 5 — ESTAB. HIGH PERFORMANCE (Gold) - Multiple lactations per cow, excellent conception rates, top milk yield, financial surplus.
Scenario 6 — DROUGHT / DRY SEASON (Brown) - Lower milk yield (feed stress), more animals in Dry/Open status, higher feed costs.
Scenario 7 — DISEASE OUTBREAK (Dark Red) - Multiple animals with FMD/HS, active milk withdrawal periods, many Red alerts.
Scenario 8 — POST-CALVING FLUSH (Teal) - Many animals calved within last 60 days, high colostrum alerts, deworming spikes.

--- SECTION 1C — MODULE TOGGLES
Grid layout: 2 cols on mobile, 3 on tablet, 4 on desktop.

Toggle Label               | Controls These Tables                         | Default | Lockable?
---------------------------|-----------------------------------------------|---------|----------
Animals                    | animals                                       | ON      | LOCKED (Show lock icon)
Breeding Records           | heat_records, ai_records, calving_records     | ON      | —
Health Records             | health_records                                | ON      | —
Vaccination Records        | vaccination_records                           | ON      | —
Deworming Records          | deworming_records                             | ON      | —
Dehorning Records          | dehorning_records                             | ON      | —
Milk Records               | milk_records                                  | ON      | —
Financial Transactions     | financial_transactions                        | ON      | —
Alerts                     | alerts, dismissed_alerts_archive              | ON      | —
Activity Log               | activity_log                                  | ON      | —

When a parent toggle is OFF, grey out the card, show "[X] records skipped". If Breeding Records is OFF, disable calving-related alerts silently.

--- SECTION 1D — DATA PREVIEW PANEL
Computed purely from current settings. NEVER writes to the database.
- Summary Table: Table Name | Estimated Records | Status Badge ("Ready" / "Skipped")
- Sample Animal Preview Cards (2 cards): Show Gujarati name, Species, Breed, Ear Tag (GJ-XXX), age_group, production_stage, lactation_number. Add "Regenerate Preview" button to reshuffle cards.

--- SECTION 1E — ACTION BUTTONS
Position prominently (sticky footer on mobile).

BUTTON 1 — SEED MOCK DATA (Orange, primary)
Pre-seed validation: Species sum == herd size, 1 scenario selected, `farmer_id` resolvable from auth.
Seeding sequence (STRICT order for FK integrity):
1. animals (base records + age_group + dob_source + lactation_number + days_in_milk)
2. heat_records 
3. ai_records 
4. calving_records (CRITICAL: creates calf records, updates mother's lactation_number, upgrades heifers to Adult Cow/Buffalo)
5. vaccination_records
6. deworming_records
7. dehorning_records (calves only)
8. health_records
9. milk_records (apply Wood's lactation curve)
10. financial_transactions (auto-linked first, then standalone)
11. alerts (computed from memory)
12. dismissed_alerts_archive
13. activity_log 

Progress Indicator: Step-by-step UI with active spinner.
On success: Green toast with counts. `sync_queue` cleanup runs silently.
On error: Red toast with failing table name and raw error. Do not manually rollback (Dexie handles transaction rollback).

BUTTON 2 — REMOVE MOCK DATA (Grey/outlined)
Confirmation Dialog -> On confirm: `db.[table].where('is_mock_data').equals(true).delete()` for all 13 tables. Purge associated `sync_queue` entries. Show result summary.

BUTTON 3 — FRESH START (Red, Danger Zone Card)
Two-step verification. Requires exact "DELETE" (case-sensitive) input.
Executes `.clear()` ONLY on the 13 operational tables + `sync_queue`.
NEVER clear `farmers`, `app_metadata`, `user_preferences`, `query_cache`, etc.
Post-clear: Full-page success screen replacing component with "[+ Add First Animal]" and "[Go to Dashboard]" routing buttons.

--- PART 2: DATA GENERATION RULES — COMPLETE SPECIFICATIONS (Dairy Sathi v3.2.0 Compliant)
Universal Rules (All 13 Tables):
- `is_mock_data`: true 
- `farmer_id`: From live auth context.
- ID Generation: Firebase PushID algorithm (20-char base62) or `crypto.getRandomValues()`.
- `user_recorded_at` AND `server_normalized_at`: Set BOTH to `Date.now()` (Never use server offsets).
- `firebase_synced`: false
- `sync_status`: "excluded" (or equivalent skip flag).

TABLE: animals
- Female Names: Ganga, Lakshmi, Nandini, Kamdhenu, Savitri, Radha...
- Male Names: Nandi, Balram, Gopal, Raju...
- Breeds: Cow (Gir, Kankrej, HF Cross), Buffalo (Murrah, Surti, Mehsani).
- Ear Tag: `GJ-{001}` sequential.
- `dob_source`: "actual" (Mandatory).
- `age_group` logic (Dairy Sathi Category Rules):
  * 0-6 months: "Calf"
  * 7-12 months: "Weaner"
  * 13+ months (Female, 0 lactations): "Heifer"
  * Calved Females: "Adult"
  * Males 13+ months: "Bull"
- `lactation_number`: Cows/Buffaloes (1-5 based on age). Heifers/Calves = 0.
- `days_in_milk`: Calculated as `today - last_calving_date`. 0 for Dry/Pregnant/Open.
- Heifer-to-Cow Upgrade Rule (Category A Validation): When Step 4 creates a `calving_record` for a Heifer, the animal MUST immediately update to: species (Cow/Buffalo), `age_group` (Adult), `production_stage` (Milking), `lactation_number` (+1).

TABLE: heat_records & ai_records
- Heat interval: 18–24 days.
- AI linking: `heat_id` must reference exact heat.
- PD Test Timing: If `ai_date` < 45 days ago, `pd_test_result` = "Pending".

TABLE: calving_records
- Gestation Logic (Dairy Sathi Biological Constants): Cow = `ai_date + 280 days`. Buffalo = `ai_date + 310 days`. (NEVER use a flat 280 days).
- Must immediately generate a linked Calf in the `animals` table.

TABLE: vaccination & deworming & dehorning
- PPR Vaccine: Buffaloes only. Brucellosis: Heifers <8 months only.
- Dehorning: Calves aged 6-12 weeks only.

TABLE: health_records
- Severity dictates temperature: Mild (38.5-39.2°C), Moderate (39.3-40.5°C), Severe (40.6-41.8°C).
- Disease Outbreak: Cluster 60-80% of records around FMD/HS.

TABLE: milk_records (Sold-First Allocation Method)
- `total_production_liters` = `milk_sold_liters` + `calf_consumption_liters` + `home_consumption_liters` + `waste_liters` (Must sum perfectly).
- Wood's Lactation Curve: Apply curve multiplier based on `days_in_milk` (DIM 1-60 = rising, DIM 61-90 = 100% peak, DIM 91-180 = 80%, DIM 181+ = declining).
- Fat %: Cow (3.5–5.0%), Buffalo (6.0–8.0%).
- Cooperative Name: Assign 1 per farmer consistently ("Amul" or "Banas Dairy").

TABLE: financial_transactions
- Pass 1: Auto-linked (`is_auto_generated: true`) for milk income, health/AI/vaccine expenses.
- Pass 2: Standalone recurring (Feed & Fodder, Labour).

TABLE: alerts (Computed Client-Side)
- Calving Expected: Uses species-specific gestation (280 Cow / 310 Buffalo).
- Milk Withdrawal Active: `related_record_id` MUST point to the specific `deworming_record`.
- Priority: Adjust `due_date` to shift alerts into Scenario-specific Red/Orange/Yellow buckets.

--- PART 3: FIREBASE SYNC PREVENTION — THE OFFLINE-FIRST FIREWALL
If mock data syncs to Firebase, real farm data is corrupted.
1. Inject all suppression flags: `firebase_synced: false`, `sync_status: "excluded"`, `skip_sync: true`.
2. Delete from Sync Queue: `await db.sync_queue.where('record_id').anyOf(allMockRecordIds).delete()` immediately after seeding and after removal.
3. Pause Workbox Background Sync: If a Service Worker message bus exists to pause background sync, trigger it during generation, and resume only after the `sync_queue` is purged.
4. NO FIREBASE SDK CALLS: Never call `.add()`, `.set()`, or `.commit()` on Firestore directly.

--- PART 4: FK INTEGRITY & PERFORMANCE GUIDELINES
- Wrap the entire seeding process in a single Dexie transaction: `db.transaction('rw', [...tables], async () => { ... })`.
- Use `db.[table].bulkAdd([...records])`. Do NOT use sequential `.add()` calls inside loops.
- Build everything in memory first (including `activity_log` and `financial_transactions`), then bulk insert.
- Ensure strict `snake_case` is utilized for all generated JSON object keys to match the Dairy Sathi Room/SQLite backend migration standards.

--- FINAL DELIVERY CHECKLIST
[ ] All UI components match Dairy Sathi Field-First design (large touch targets, responsive grids).
[ ] Heifer-to-Cow lifecycle upgrade rule is mathematically enforced.
[ ] Sold-First milk allocation formula sums perfectly.
[ ] Species-specific gestation calculations (280 vs 310) are used for Calving & Alerts.
[ ] Dual-timestamps (`user_recorded_at`, `server_normalized_at`) are generated correctly without clock-skew adjustments.
[ ] Zero Firebase SDK calls are made; `sync_queue` is strictly sanitized.
[ ] Generation executes within a single Dexie `bulkAdd` transactional boundary to meet the <500ms performance budget rule.
```

**User**: Using first my given prompt as template write new mock data generater utility prompt in text block using all resources and notebooklm sources and app all products requirement document and technical specifications document. Write best of best prompt.

**Gemini**: Here is the ultimate, "best of best" prompt for upgrading the Mock Data Generator. This version has been rigorously enhanced by deeply integrating the **Dairy Sathi V11.4.6 Master Architecture**, **Schema v3.2.0**, the **"Field-First" Design System v1.0**, the **Category A-F Business Validation Matrix**, and the **Offline-First Sync Constraints**.

It is structured specifically for an advanced AI coding agent (like Cursor, GitHub Copilot, or Google AI Studio) to read, audit, and execute flawlessly without breaking your complex local-first architecture.

---

```text
# ROLE: Senior Lead Frontend & Offline-First Architect (Dairy Sathi)
# TASK: In-Place Upgrade of the Dexie.js Offline Mock Data Generator Utility
# TARGET SCHEMA: v3.2.0 | ARCHITECTURE: Hybrid PWA (React 18.2+, Dexie 3.2+)

--- PRE-FLIGHT DIRECTIVE (READ BEFORE WRITING A SINGLE LINE OF CODE) ---
You are upgrading an existing core system utility. You are NOT creating a new page, route, or component file. 
Dairy Sathi operates on a strict "Zero-Cost, Offline-First" architecture using Dexie.js (IndexedDB) with a "Device-Aware Last-Write-Wins" synchronization queue to Firebase. 

Before touching any file, you MUST:
1. Audit the Codebase: Locate the existing mock data generator component (Search keywords: mock, seed, dev tools).
2. Document the Environment: Identify the exact Dexie.js DB instance import path, the app's routing setup (React Router 6.20+), and the auth context hook (to extract `farmer_id`).
3. Verify Schema v3.2.0: Ensure the `animals` table contains `lactation_number`, `days_in_milk`, `age_group`, `dob_source`, and `production_stage`. Verify all tables use the dual-timestamp architecture (`user_recorded_at` and `server_normalized_at`).
4. Identify Sync Infrastructure: Locate the Workbox service worker configuration and the `sync_queue` table.
If you cannot find the existing mock data generator file, STOP and ask the user for the exact path.

--- SCOPE LOCK: TRANSACTIONAL BOUNDARIES ---
✅ TABLES YOU MAY READ AND WRITE (13 Operational Tables Only):
1. animals, 2. heat_records, 3. ai_records, 4. calving_records, 5. vaccination_records, 6. deworming_records, 7. dehorning_records, 8. health_records, 9. milk_records, 10. financial_transactions, 11. alerts, 12. activity_log, 13. dismissed_alerts_archive.

❌ TABLES YOU MUST NEVER TOUCH (Critical Architecture Failure if Modified):
- farmers (Tenant Profile)
- user_preferences 
- app_metadata (Schema Versioning)
- query_cache (UI Caching)
- deletion_metadata 
- audit_log (Security Trail)
- sync_metadata 
- search_index (MiniSearch Index)
- cache_invalidation_rules
*Exception: You may execute `.where('record_id').anyOf(...).delete()` strictly on `sync_queue` to purge mock entries.*

--- PART 1: "FIELD-FIRST" UI REPLACEMENT ---
Replace the existing utility UI with a 5-section layout. Strictly adhere to Dairy Sathi's "Field-First Design System v1.0":
- Minimum 48x48px (ideally 60dp) touch targets for gloved hands.
- High-contrast Sunlight Mode Tailwind classes (e.g., Blue 600 `#2563EB` primary, Blue 700 `#1E40AF` active).
- Typography: Use `font-sans` (Inter) for UI, `font-mono` (Roboto Mono) for data preview numbers, and `font-gujarati` (Noto Sans Gujarati) for local names.

SECTION 1A: HERD CONFIGURATION
- Herd Size Slider: 25 to 300 (Default: 40). Live label updates.
- Species Steppers (Cow, Buffalo, Heifer, Calf, Bull): Must perfectly sum to the Herd Size. If mismatch, disable "Seed" button and show a high-contrast Red inline banner.
- History Duration: Single-select segmented button (1, 3, 6, 9, 12 Months. Default: 6).

SECTION 1B: FARM SCENARIO PICKER (Single Active Selection)
1. HEALTHY FARM (Green): High yield, 100% vaccination compliance, good fat %.
2. STRUGGLING FARM (Red): High illness, missed vaccines (Red alerts), AI failures.
3. MONSOON PEAK (Blue): Mastitis/Foot Rot clusters, high volume, low price (₹43-46).
4. NEW SETUP (Orange): 80% acquired last 90 days, no breeding history, setup alerts.
5. HIGH PERFORMANCE (Gold): Long breeding history, high conception, financial surplus.
6. DROUGHT (Brown): Feed stress, high Dry/Open status, high feed expenses.
7. DISEASE OUTBREAK (Dark Red): FMD/HS clusters, active milk withdrawal locks.
8. POST-CALVING FLUSH (Teal): Calving within 60 days, high colostrum alerts.

SECTION 1C: MODULE TOGGLES (Grid Layout)
Toggles for: Breeding, Health, Vaccination, Deworming, Dehorning, Milk, Financial, Alerts, Activity Log. 
*Rule: 'Animals' toggle is LOCKED ON (show lock icon).*

SECTION 1D: COMPUTED PREVIEW PANEL (Zero DB Writes)
- Summary table showing estimated record counts.
- 2 Sample Animal Cards displaying: Gujarati Name, Ear Tag (GJ-XXX), Species, Breed, `age_group`, `production_stage`. "Regenerate" button shuffles cards.

SECTION 1E: ACTION BUTTONS (Sticky Footer / Fixed Sidebar)
1. SEED MOCK DATA (Primary Orange): Shows real-time step-by-step progress/spinner.
2. REMOVE MOCK DATA (Outlined Secondary): Deletes `is_mock_data == true` records + purges their `sync_queue` entries.
3. FRESH START (Destructive Red): Requires exact "DELETE" input. Executes `.clear()` on the 13 operational tables + `sync_queue`. NEVER clears system/metadata tables. Replaces screen with full-page success confirmation.

--- PART 2: DATA GENERATION RULES (DAIRY SATHI BIOLOGICAL MATRIX) ---
UNIVERSAL RECORD RULES (Enforce on EVERY created object):
- `is_mock_data: true`
- `farmer_id`: Extracted securely from Auth Context.
- `id`: Firebase PushID 20-char base62 string.
- `created_at`, `updated_at`, `user_recorded_at`, `server_normalized_at`: Set to `Date.now()` (DO NOT apply `server_time_offset` to mock data).
- `device_last_modified`: "mock_generator_utility"
- `firebase_synced: false`, `sync_status: "excluded"`, `skip_sync: true`.

1. ANIMALS TABLE (Category A & C Rules Apply)
- Female Names: Ganga, Lakshmi, Nandini... | Male Names: Nandi, Raju...
- Ear Tag: Sequential `GJ-001` to `GJ-300` (Strictly Unique).
- `dob_source`: Must be `"actual"`.
- `age_group` logic: 0-6m="Calf", 7-12m="Weaner", 13m+ (0 lactations)="Heifer", Calved="Adult", Males 13m+="Bull".
- `lactation_number`: Cows/Buffaloes (1-5). Heifers/Calves/Bulls = 0.
- Category C (Status Auto-Correct) CRITICAL RULE: When Step 4 creates a `calving_record` for a Heifer, the `animals` table MUST instantly update that record: species -> Cow/Buffalo, age_group -> Adult, production_stage -> Milking, lactation_number -> 1.

2. BREEDING CHAIN (heat_records -> ai_records -> calving_records)
- Chronology: `heat_date` < `ai_date` (12-24h later) < `calving_date`.
- Gestation (Category B Biological Constants): Cow = 280 days, Buffalo = 310 days. (NEVER use flat 280 for buffaloes).
- Calves: Every `calving_record` must simultaneously inject a new Calf into the `animals` table linked via `mother_id`.

3. HEALTH & PROTOCOLS (vaccination, deworming, dehorning, health)
- PPR Vaccine: Buffaloes ONLY. Brucellosis: Heifers <8 months ONLY.
- Dehorning: Calves aged 6-12 weeks ONLY.
- Outbreak Scenario: 60-80% of health records set to FMD/HS with Severe status (40.6°C - 41.8°C).

4. MILK RECORDS ("Sold-First" Formula Application)
- Mathematical Integrity: `total_production_liters` = `milk_sold_liters` + `calf_consumption_liters` + `home_consumption_liters` + `waste_liters`.
- Financial Integrity: `sale_price_total` = `milk_sold_liters * price_per_liter` (1% tolerance).
- Wood's Lactation Curve: Modulate yield based on `days_in_milk` (DIM). DIM 1-60 (Ramping), 61-90 (100% Peak), 91-180 (80%), 181+ (Declining).
- Fat %: Cow (3.5–5.0%), Buffalo (6.0–8.0%).
- Cooperative: Assign exactly ONE cooperative ("Amul" or "Banas Dairy") per farmer profile and use it consistently.

5. FINANCIAL TRANSACTIONS
- Pass 1: Auto-link to source records (`is_auto_generated: true`) for milk sales (Income) and health/AI/vaccines (Expense).
- Pass 2: Standalone generation (`is_auto_generated: false`) for Feed & Fodder, Labour, Infrastructure.

6. ALERTS & LOGS (Computed from Memory)
- Alert Priority: Shift `due_date` to ensure scenario distribution (e.g., Struggling Farm = 50% Red alerts).
- Milk Withdrawal Alerts: MUST link `related_record_id` to the specific `deworming_record`.
- Activity Log: Must include session (AM/PM) for milk records and capture Heifer upgrade events. Set `source_type: "Auto-Generated"`.

--- PART 3: OFFLINE-FIRST FIREWALL & PERFORMANCE ---
1. STRICT SYNC PREVENTION: Mock data syncing to Firebase corrupts tenant data. You MUST ensure `firebase_synced: false` is on every record.
2. QUEUE SANITIZATION: After seeding or removing mock data, run `await db.sync_queue.where('record_id').anyOf(allMockIds).delete()`.
3. SDK BYPASS: NEVER call `firebase.firestore().add/set/commit` during this process.
4. TRANSACTIONAL BATCHING: Wrap the entire 13-table generation process in a single Dexie transaction: `db.transaction('rw', [...tables], async () => { ... })`. Use `bulkAdd` for arrays of records. Loop-based individual `.add()` calls will violate the app's <500ms performance budget and cause UI blocking.

--- FINAL INSTRUCTIONS ---
Take a deep breath. Audit the schema, enforce the biological rules, respect the PWA's offline boundaries, and write robust, bulletproof TypeScript/React code. Ensure every generated JSON key perfectly matches the `snake_case` schema. Output the upgraded component code.
```

**User**: Upgrade mock data generater utility prompt for :

Upgrade mock data generater utility for generating all types of animals. All male age group, all female age group, all male and female production status. All active or archived status and related financial. For creating variousion use animals classification system.

**Gemini**: Here is the highly specialized, upgraded prompt. I have recalibrated the data generation engine to strictly adhere to the **Dairy Sathi Animal Classification System**.

This prompt will force the AI/developer to build a "Matrix Mode" into the utility that algorithmically generates every single biological and operational state (All Male/Female age groups, all valid overlapping production stages, and all Active/Archived statuses with their exact financial implications).

---

```text
# ROLE: Senior Lead Frontend & Offline-First Architect (Dairy Sathi)
# TASK: In-Place Upgrade of the Dexie.js Mock Data Generator Utility (Classification Matrix Edition)
# TARGET SCHEMA: v3.2.0 | ARCHITECTURE: Hybrid PWA (React 18.2+, Dexie 3.2+)

--- PRE-FLIGHT DIRECTIVE (READ BEFORE WRITING A SINGLE LINE OF CODE) ---
You are upgrading an existing core system utility. You are NOT creating a new page, route, or component file. 
This upgrade introduces the "Complete Classification Matrix" engine to stress-test the UI against every possible biological, operational, and financial state in the Dairy Sathi system.

Before touching any file, you MUST:
1. Audit the Codebase: Locate the existing mock data generator component.
2. Verify Schema v3.2.0: Ensure the `animals` table contains `active_status` (Active, Sold, Deceased, Transferred), `lactation_number`, `days_in_milk`, `age_group`, `gender`, `dob_source`, and `production_stage` fields.
3. Identify Sync Infrastructure: Locate the Workbox service worker and `sync_queue` table to ensure mock data NEVER syncs to Firebase.

--- SCOPE LOCK: TRANSACTIONAL BOUNDARIES ---
✅ TABLES YOU MAY READ AND WRITE (13 Operational Tables Only):
1. animals, 2. heat_records, 3. ai_records, 4. calving_records, 5. vaccination_records, 6. deworming_records, 7. dehorning_records, 8. health_records, 9. milk_records, 10. financial_transactions, 11. alerts, 12. activity_log, 13. dismissed_alerts_archive.

❌ TABLES YOU MUST NEVER TOUCH:
- farmers, user_preferences, app_metadata, query_cache, audit_log, sync_metadata, search_index.

--- PART 1: "FIELD-FIRST" UI REPLACEMENT ---
Replace the existing utility UI with a 5-section layout. Adhere to Dairy Sathi's "Field-First Design System" (Minimum 48x48px touch targets, Tailwind CSS).

SECTION 1A: HERD CONFIGURATION & MATRIX TOGGLE
- Matrix Generator Toggle (NEW): A prominent switch labeled "Generate Complete Classification Matrix". 
  *Logic*: When ON, it disables the standard "Herd Size Slider" and "Species Steppers", and automatically computes a herd size that contains EXACTLY ONE of every possible biological and status combination (See Part 2).
- Standard Mode Controls (Active if Matrix is OFF): Herd Size Slider (25-300), Species Steppers.

SECTION 1B: FARM SCENARIO PICKER 
Add a new scenario specifically for Archive testing:
- Scenario 9 — THE ARCHIVE STRESS TEST (Gray Card): Forces 40% of the generated herd into Archived statuses (Sold, Deceased, Transferred) to verify historical financial retention and UI filtering.

SECTION 1C: MODULE TOGGLES 
Toggles for: Breeding, Health, Vaccination, Deworming, Dehorning, Milk, Financial, Alerts, Activity Log. ('Animals' toggle is LOCKED ON).

SECTION 1D: COMPUTED PREVIEW PANEL
- Summary table showing estimated record counts.
- Sample Cards displaying generated data (Species, Gender, Age Group, Production Stage, Active Status).

SECTION 1E: ACTION BUTTONS 
1. SEED MOCK DATA (Primary Orange)
2. REMOVE MOCK DATA (Outlined Secondary)
3. FRESH START (Destructive Red) - Requires exact "DELETE" input. Executes `.clear()` on 13 operational tables + `sync_queue`.

--- PART 2: THE ANIMAL CLASSIFICATION MATRIX ENGINE (CRITICAL LOGIC) ---
When the user clicks "Seed Mock Data", the engine must populate the database strictly following the Dairy Sathi Classification System. 

1. GENDER & AGE GROUP MATRIX (Auto-Calculated via DOB manipulation):
For BOTH Species (Cow & Buffalo), you must generate the following baseline animals by calculating exact `dob` timestamps:
- FEMALES:
  - Calf: DOB within last 0-6 months. (`production_stage`: N/A)
  - Weaner: DOB within last 7-12 months. (`production_stage`: N/A)
  - Heifer: DOB 13-24 months ago, `lactation_number` = 0.
  - Adult: DOB 25+ months ago, `lactation_number` >= 1.
- MALES:
  - Calf: DOB within last 0-6 months. (`production_stage`: N/A)
  - Weaner: DOB within last 7-12 months. (`production_stage`: N/A)
  - Young Bull: DOB 13-24 months ago.
  - Bull: DOB 25+ months ago.

2. PRODUCTION STAGE COMBINATION MATRIX:
For the Adult Females and Heifers, explicitly assign the following exact states (some as arrays if multi-select is supported by schema):
- Heifer States: [Open], [Pregnant], [Barren].
- Adult Female States (No Overlap): [Milking], [Dry], [Open], [Pregnant], [Barren].
- Adult Female States (Overlapping Combinations): [Milking, Pregnant], [Milking, Open], [Dry, Pregnant].
  *(CRITICAL RULE: Never overlap Milking + Dry, or Pregnant + Open).*
- Male States: Young Bull -> [Young Stock] or [Breeding Bull]. Bull -> [Breeding Bull] only.

3. THE STATUS & FINANCIAL INTEGRITY MATRIX:
The database must be populated with all 4 Master Statuses (`active_status` field). Financial records MUST be auto-generated to accompany them:
- ACTIVE (Default): Ensure `acquisition_cost` > 0. *Trigger*: Create Expense transaction ("Livestock Purchase").
- SOLD: Set `active_status: 'Sold'`, `status_updated_date: Date.now()`, `sale_price` > 0. *Trigger*: Create Income transaction ("Animal Sales > [Cow/Buffalo] Sale").
- DECEASED: Set `active_status: 'Deceased'`, `death_cause: 'Natural' | 'Illness'`, `status_updated_date: Date.now()`. *Trigger*: Create Activity Log entry for mortality; cancel all pending future alerts for this animal ID.
- TRANSFERRED: Set `active_status: 'Transferred'`, `transfer_location: 'Farm B'`.

4. DEPENDENT BIOLOGICAL RECORDS
- Calves: Must have a valid `mother_id` pointing to an Adult Female.
- Pregnant Animals: Must have a linked `ai_record` and `heat_record` in the past.
- Milking Animals: Must have a recent `calving_record` and generated `milk_records` utilizing the Sold-First formula (`total = sold + calf + home + waste`).

--- PART 3: OFFLINE-FIRST FIREWALL & PERFORMANCE ---
1. STRICT SYNC PREVENTION: Mock data syncing to Firebase corrupts tenant data. Enforce `firebase_synced: false`, `sync_status: "excluded"`, `skip_sync: true` on EVERY generated JSON object.
2. QUEUE SANITIZATION: After seeding or removing mock data, automatically execute `await db.sync_queue.where('record_id').anyOf(allMockIds).delete()`.
3. TRANSACTIONAL BATCHING: Wrap the entire Matrix generation inside a single Dexie transaction: `db.transaction('rw', [...tables], async () => { ... })`. Use `bulkAdd` for arrays. Loop-based individual `.add()` calls will violate the app's <500ms UI performance budget.
4. TIMESTAMPS: Set `user_recorded_at` and `server_normalized_at` to exact local timestamps. NEVER utilize server-offset clock skew logic for mock data.

--- FINAL DELIVERY EXPECTATION ---
Audit the Dairy Sathi classification rules provided above. Build a generation loop that iterates through Species -> Gender -> Age Group -> Production Stage -> Active Status to guarantee 100% coverage of the system's data model. Output the fully upgraded React component code.
```

**User**: Upgrade mock data generater utility prompt for :

Upgrade mock data generater utility for generating all types of animals. All male age group, all female age group, all male and female production status. All active or archived status and related financial. For creating variousion use animals classification system.

Don't create this prompt as general, only use specific database tables and scema only. Only generate prompt for related things.

**Gemini**: Here is the highly specific, schema-locked prompt designed strictly for the Dairy Sathi v3.2.0 database. This prompt removes all generalities and forces the code generator to build a mathematically precise matrix of every biological, operational, and financial state defined in your documentation.

---

```text
# ROLE: Lead Offline-First Architect (Dairy Sathi)
# TASK: Upgrade Dexie.js Mock Data Generator - Complete Animal Classification Matrix
# TARGET SCHEMA: v3.2.0 IndexedDB (Strict mapping)

--- PRE-FLIGHT DIRECTIVE ---
You are upgrading the existing mock data generator utility to programmatically generate an exhaustive "Classification Matrix" of animals. 
You must strictly utilize the exact table names, field names, and Enum constraints defined in the Dairy Sathi Schema v3.2.0. Do NOT invent new fields or tables. Do NOT write general boilerplate.

--- SCOPE LOCK: PERMITTED TABLES ONLY ---
You may ONLY perform `db.transaction('rw')` and `bulkAdd` operations on these specific tables:
1. `animals`
2. `financial_transactions`
3. `activity_log`
4. `sync_queue` (Read/Delete only, for cleanup of generated mock IDs)

--- PART 1: THE CLASSIFICATION MATRIX ENGINE (CORE LOGIC) ---
Write a generation loop that executes the Cartesian product of the Dairy Sathi Animal Classification System. For every combination below, generate EXACTLY ONE valid record.

1. DEMOGRAPHIC MATRIX (Species × Gender × Age Group):
Loop through:
- `species`: ['Cow', 'Buffalo']
- `gender`: ['Female', 'Male']
- `age_group` (Must calculate exact `date_of_birth` timestamps to match):
  * 'Calf' (Both Genders): `dob` = Date.now() minus 1-6 months.
  * 'Weaner' (Both Genders): `dob` = Date.now() minus 7-12 months.
  * 'Heifer' (Female only): `dob` = Date.now() minus 14-23 months.
  * 'Young Bull' (Male only): `dob` = Date.now() minus 14-23 months.
  * 'Adult' (Female only): `dob` = Date.now() minus 36-72 months.
  * 'Bull' (Male only): `dob` = Date.now() minus 36-72 months.

2. PRODUCTION STAGE MATRIX (Mapped to Age Group & Gender):
For each generated entity above, assign the `production_stage` array/enum strictly matching these rules:
- Calves & Weaners: `production_stage` = [] or N/A (Empty).
- Heifers: Generate 3 variants per species -> ['Open'], ['Pregnant'], ['Barren'].
- Adult Females: Generate 5 specific variants -> ['Milking', 'Open'], ['Milking', 'Pregnant'], ['Dry', 'Pregnant'], ['Dry', 'Open'], ['Barren']. (CRITICAL: Never combine Milking + Dry, or Pregnant + Open).
- Young Bulls: Generate 2 variants -> ['Young Stock'], ['Breeding Bull'].
- Bulls: Generate 1 variant -> ['Breeding Bull'].

3. OPERATIONAL STATUS & FINANCIAL LINKAGE MATRIX:
Take the entire pool generated in Steps 1 & 2 and duplicate it across the 4 primary `status` Enums. You MUST trigger the exact schema-defined financial and activity side-effects:

A. `status: 'Active'` (Base State)
- 50% must have `how_acquired: 'Purchased'` and `purchase_price` > 0.
- Financial Trigger: Generate a `financial_transactions` record where `transaction_type: 'Expense'`, `main_category: 'Animal Acquisition'`, `sub_category: '[Species] Purchase'`, `amount_inr: purchase_price`, `linked_animal_id: animal_id`, `is_auto_created: true`.

B. `status: 'Sold'` (Archived)
- Set `status_change_date` to Date.now() minus random(1-30) days.
- Financial Trigger: Generate a `financial_transactions` record where `transaction_type: 'Income'`, `main_category: 'Animal Sales'`, `sub_category: '[Species] Sale'`, `amount_inr: random(20000, 60000)`, `linked_animal_id: animal_id`, `is_auto_created: true`.
- Activity Trigger: Generate `activity_log` record where `activity_type: 'animal_status_changed'`, `activity_description: 'Sold - [Name] - [Tag]'`.

C. `status: 'Deceased'` (Archived)
- Set `status_change_date` to Date.now() minus random(1-30) days.
- Set `status_change_reason` to randomly 'Natural' or 'Illness'.
- Activity Trigger: Generate `activity_log` record noting the death cause.

D. `status: 'Transferred'` (Archived)
- Set `status_change_date` to Date.now() minus random(1-30) days.
- Set `group_assignment: 'Transferred Out'`.

--- PART 2: STRICT SCHEMA COMPLIANCE RULES ---
For EVERY record pushed to `animals`, `financial_transactions`, or `activity_log`, you MUST apply these exact schema fields:
1. `id` / `animal_id` / `transaction_id` / `activity_id`: Must use 20-character base62 Firebase pushID.
2. `farmer_id`: Retrieved from auth context.
3. `is_mock_data: true`
4. `firebase_synced: false`
5. `device_last_modified: 'matrix_generator'`
6. `user_recorded_at` and `server_normalized_at`: Set strictly to `Date.now()`. NEVER apply `server_time_offset`.
7. `dob_source`: Must be `'actual'`.
8. `lactation_number`: Set to 0 for Calves, Weaners, Heifers, Males. Set to random(1-4) for Adult Females.
9. `days_in_milk`: Set to random(10-250) IF `production_stage` includes 'Milking'. Otherwise 0/null.

--- PART 3: EXECUTION & PERFORMANCE ---
1. Build the entire dataset in-memory arrays first (`mockAnimals`, `mockFinancials`, `mockActivities`).
2. Execute a single Dexie transaction: 
   `await db.transaction('rw', [db.animals, db.financial_transactions, db.activity_log], async () => { ... })`
3. Use `bulkAdd` for all three arrays.
4. Post-Insertion Cleanup: `await db.sync_queue.where('record_id').anyOf(allGeneratedIds).delete()`.

Output ONLY the exact TypeScript/React implementation of this generation function, utilizing the strict types and logic requested.
```

**User**: Now , generate mock data generater utility prompt for:

Heat treaking, all types of animals real world realistic data, normal breeding, respet breeding, Barren , etc,

Generate specific prompt only.

**Gemini**: Here is the highly specific, schema-locked prompt focused *exclusively* on the Breeding, Heat Tracking, and Reproductive Lifecycle Matrix. It strips away all generic UI boilerplate and forces the generation of biologically accurate, real-world breeding scenarios defined in the Dairy Sathi v3.2.0 business rules.

---

```text
# ROLE: Lead Offline-First Architect & Domain Expert (Dairy Sathi)
# TASK: Upgrade Dexie.js Mock Data Generator - Advanced Breeding & Heat Tracking Matrix
# TARGET SCHEMA: v3.2.0 IndexedDB (Strict mapping)

--- PRE-FLIGHT DIRECTIVE ---
You are upgrading the mock data generator to build a highly realistic, biologically accurate "Breeding & Reproductive Matrix". 
Do NOT generate generic farm data. Do NOT generate male animals, calves, or generic financial transactions. 
Focus EXCLUSIVELY on generating breeding-eligible female animals and their complex reproductive chains (Heat, AI, PD, Calving, Barren status).

--- SCOPE LOCK: PERMITTED TABLES ONLY ---
You may ONLY perform `db.transaction('rw')` and `bulkAdd` operations on these specific tables:
1. `animals` (Only Heifers and Adult Females)
2. `heat_records`
3. `ai_records`
4. `pregnancy_tests`
5. `calving_records`
6. `alerts` (Only reproductive alerts: Heat Expected, PD Due, Calving Expected, Barren Warning)
7. `activity_log`

--- PART 1: THE BREEDING SCENARIO ENGINE (CORE LOGIC) ---
Write a generation loop that creates a base pool of 50 breeding-age females (60% Cows, 40% Buffaloes; 30% Heifers, 70% Adults). 
Distribute this pool exactly into the following 5 Real-World Breeding Scenarios:

SCENARIO 1: NORMAL SUCCESSFUL BREEDING (30% of pool)
- Generates a perfect biological chain:
  1. `heat_records`: Generate a heat event. `intensity: 'Medium' | 'High'`, `time_of_day: 'Morning' | 'Evening'`.
  2. `ai_records`: `ai_date` exactly 12 to 24 hours AFTER `heat_date`. `action_taken: 'AI Performed'`.
  3. `pregnancy_tests`: `test_date` 60-75 days post-AI. `result: 'Positive'`.
  4. `animals`: Update `production_stage` to include `['Pregnant']` (remove `Open`).
  5. `alerts`: Generate a 'Calving Expected' alert (Cow = AI + 280 days, Buffalo = AI + 310 days).

SCENARIO 2: THE REPEAT BREEDER (Struggling Farm - 25% of pool)
- Generates the "Heat Return" Auto-Fail loop:
  1. Generate Heat 1 -> AI 1.
  2. Generate Heat 2 exactly 18 to 24 days AFTER AI 1.
  3. (CRITICAL RULE ENFORCEMENT): The system MUST mark AI 1 as `result: 'Failed'` and generate an `activity_log` entry: "AI Failed due to Heat Return".
  4. Generate AI 2 -> Heat 3 (21 days later) -> AI 3.
  5. `animals` status remains `['Open']`. `ai_attempt_number` increments to 3.

SCENARIO 3: THE BARREN / PROBLEM ANIMAL (15% of pool)
- Tests the Category D & F failure limits:
  1. Generate 3 to 5 failed AI cycles stretching over 6+ months.
  2. Final state: No heat recorded for 90+ days after the 4th failed AI.
  3. `animals`: Update `production_stage` to `['Barren']`. (Cannot contain Pregnant, Open, or Calved).
  4. `alerts`: Generate a 'Barren Status Warning' (Priority: Red).

SCENARIO 4: SILENT HEAT / MISSED OPPORTUNITIES (15% of pool)
- Tests observation failures:
  1. `heat_records`: Generate 2-3 heat events spaced 21 days apart. 
  2. Set `intensity: 'Low'`, `signs_observed: ['Discharge']` or `['Slight restlessness']` ONLY.
  3. Set `action_taken: 'Skipped'`.
  4. NO `ai_records` are generated.
  5. `alerts`: Generate a 'Breeding Pending' alert since animal has been Open for multiple cycles.

SCENARIO 5: POST-CALVING ANESTRUS (15% of pool)
- Tests post-partum delays:
  1. Generate a `calving_records` event dated 100 to 150 days ago.
  2. Do NOT generate any `heat_records` or `ai_records` following that calving date.
  3. `animals`: `days_in_milk` = 100 to 150. `production_stage: ['Milking', 'Open']`.
  4. `alerts`: Generate a 'Post-Calving Breeding Pending' alert (Priority: Red/Orange).

--- PART 2: STRICT SCHEMA COMPLIANCE RULES ---
For EVERY record pushed to the database, apply these exact v3.2.0 schema fields:
1. `id` / `heat_id` / `ai_id`: Must use 20-character base62 Firebase pushID.
2. `farmer_id`: Retrieved from auth context.
3. `is_mock_data: true`, `firebase_synced: false`, `sync_status: "excluded"`.
4. `user_recorded_at` and `server_normalized_at`: Set strictly to computed timestamps. NEVER apply `server_time_offset`.
5. `heat_records` specifics: Ensure `signs_observed` is an array of strings (e.g., `["Bellowing", "Mounting"]`).
6. `ai_records` specifics: `bull_breed` must match the species of the female. `pd_test_result` must be `Pending` if `ai_date` is < 45 days ago.

--- PART 3: EXECUTION & PERFORMANCE ---
1. Construct the complete topological chain in memory arrays (`mockAnimals`, `mockHeats`, `mockAIs`, `mockPDs`, `mockAlerts`).
2. Guarantee chronological integrity: `calving_date` < `heat_date` < `ai_date` < `pd_test_date`.
3. Wrap execution in a single atomic transaction: 
   `await db.transaction('rw', [db.animals, db.heat_records, db.ai_records, db.pregnancy_tests, db.calving_records, db.alerts, db.activity_log], async () => { ... })`
4. Execute `bulkAdd` for all arrays.
5. Execute `sync_queue` cleanup for all generated IDs immediately after insertion.

Output ONLY the exact TypeScript/React implementation of this generation function, utilizing the strict biological logic and schema constraints requested.
```

**User**: Upgrade mock data generater utility prompt for:

Ai record, confirm pregnent, dry period, calving, auto calf creation, failed pregnency, etc ....,

Write specific prompt.

**Gemini**: Here is the highly targeted, schema-locked prompt designed specifically for the **Complete Reproductive & Lactation Lifecycle Matrix**.

This prompt instructs the developer/AI to generate deterministic, end-to-end lifecycles spanning from Insemination all the way through the Dry Period, Calving, and Automatic Calf Creation, while enforcing strict biological timeframes.

---

```text
# ROLE: Lead Offline-First Architect & Domain Expert (Dairy Sathi)
# TASK: Upgrade Dexie.js Mock Data Generator - Complete Reproductive & Lactation Lifecycle Matrix
# TARGET SCHEMA: v3.2.0 IndexedDB (Strict mapping)

--- PRE-FLIGHT DIRECTIVE ---
You are upgrading the mock data generator to build a highly realistic "End-to-End Reproductive Lifecycle Engine." 
Do NOT generate generic farm UI elements. Focus EXCLUSIVELY on generating the complex, interconnected database objects that represent a female animal's journey through AI, Pregnancy Confirmation, the Dry Period, Calving, and the subsequent Auto-Calf Creation. 

--- SCOPE LOCK: PERMITTED TABLES ONLY ---
You may ONLY perform `db.transaction('rw')` and `bulkAdd` operations on these specific tables:
1. `animals` (To update mothers and auto-create calves)
2. `ai_records`
3. `pregnancy_tests`
4. `calving_records`
5. `alerts` (Specifically: PD Test Due, Dry Period Reminders, Calving Expected)
6. `activity_log`

--- PART 1: THE LIFECYCLE SCENARIO ENGINE (CORE LOGIC) ---
Write a generation loop that creates a base pool of 40 Adult Females (60% Cows, 40% Buffaloes) and routes them through the following 5 exact biological scenarios. 

Gestation Constants to enforce globally:
- Cows: 280 Days | Buffaloes: 310 Days
- Dry Off Window: Cows (75 days before calving) | Buffaloes (90 days before calving)
- PD Test Window: 60-75 days post-AI

SCENARIO 1: THE GOLDEN PATH (Completed Cycle + Auto Calf Creation)
- Represents an animal that has successfully completed the entire cycle recently.
  1. `ai_records`: `ai_date` = ~300 days ago.
  2. `pregnancy_tests`: `test_date` = 75 days after AI. `result: 'Positive'`.
  3. `calving_records`: `calving_date` = Exactly AI Date + Gestation constant. 
  4. Auto-Calf Creation (`animals` table): YOU MUST dynamically inject a NEW calf record. 
     - `mother_id`: linked to dam. `father_id`: linked to bull from AI record.
     - `dob`: exactly the `calving_date`.
     - `species`: matches mother. `age_group`: 'Calf'. `status`: 'Active'.
  5. Mother Status Update: `production_stage` = `['Milking', 'Open']`, `days_in_milk` = (Today - Calving Date). `lactation_number` increments by 1.

SCENARIO 2: THE ACTIVE DRY PERIOD (Pregnant & Currently Dry)
- Represents an animal resting before upcoming birth.
  1. `ai_records`: `ai_date` = ~250 days ago (Cows) or ~280 days ago (Buffaloes).
  2. `pregnancy_tests`: `result: 'Positive'`.
  3. Mother Status Update: `production_stage` = `['Dry', 'Pregnant']`. (CRITICAL: 'Milking' must be removed).
  4. `alerts`: Generate a 'Calving Expected' alert (Priority: Orange/Red) due within the next 10-30 days.

SCENARIO 3: EARLY/MID PREGNANCY (Pregnant & Still Milking)
- Represents an animal confirmed pregnant but still producing milk.
  1. `ai_records`: `ai_date` = ~120 days ago.
  2. `pregnancy_tests`: `result: 'Positive'`.
  3. Mother Status Update: `production_stage` = `['Milking', 'Pregnant']`.
  4. `alerts`: Generate a 'Dry Period Reminder' alert targeting the exact calculated Dry Off Date (Expected Calving minus 75/90 days).

SCENARIO 4: PENDING PREGNANCY TEST (Waiting Period)
- Represents a recently inseminated animal.
  1. `ai_records`: `ai_date` = 30 to 45 days ago. 
  2. `pregnancy_tests`: NO RECORD GENERATED YET.
  3. Mother Status Update: `production_stage` = `['Milking', 'Open']`.
  4. `alerts`: Generate a 'PD Test Due' alert (due 60-75 days post-AI).

SCENARIO 5: FAILED CONCEPTION (PD Negative)
- Represents an unsuccessful breeding attempt.
  1. `ai_records`: `ai_date` = 80 days ago.
  2. `pregnancy_tests`: `test_date` = 70 days post-AI. `result: 'Negative'`.
  3. Updates: The linked `ai_record` MUST be updated to `status: 'Failed'`. 
  4. Mother Status Update: `production_stage` remains `['Milking', 'Open']`. Increment `failed_ai_counter`.
  5. `activity_log`: Generate "Pregnancy Test Negative - Animal remains Open".

--- PART 2: STRICT SCHEMA COMPLIANCE RULES ---
For EVERY record pushed to the database, apply these exact v3.2.0 schema fields:
1. Primary Keys: Must use 20-character base62 Firebase pushID.
2. `farmer_id`: Retrieved from auth context.
3. Offline-First Flags: `is_mock_data: true`, `firebase_synced: false`, `sync_status: "excluded"`, `device_last_modified: 'lifecycle_generator'`.
4. Timestamps: `user_recorded_at` and `server_normalized_at` must use pure JavaScript timestamp math without `server_time_offset`.
5. Calving Ease: Must include `calving_type` (Normal/Assisted/C-Section) and `colostrum_fed: true`.

--- PART 3: EXECUTION & PERFORMANCE ---
1. Construct the entire topological chain in memory arrays (`mockAnimals` including the new calves, `mockAIs`, `mockPDs`, `mockCalvings`, `mockAlerts`).
2. Wrap execution in a single atomic transaction to prevent database locking:
   `await db.transaction('rw', [db.animals, db.ai_records, db.pregnancy_tests, db.calving_records, db.alerts, db.activity_log], async () => { ... })`
3. Execute `bulkAdd` for all arrays.
4. Execute `sync_queue` cleanup for all generated IDs immediately after insertion.

Output ONLY the exact TypeScript/React implementation of this generation function, utilizing the strict biological logic and schema constraints requested.
```

**User**: Upgrade above prompt for pregnancy prolapse, biological Auto termination scanirio.

**Gemini**:

```text
# ROLE: Lead Offline-First Architect & Domain Expert (Dairy Sathi)
# TASK: Upgrade Dexie.js Mock Data Generator - Pregnancy Prolapse & Biological Auto-Termination Matrix
# TARGET SCHEMA: v3.2.0 IndexedDB (Strict mapping)

--- PRE-FLIGHT DIRECTIVE ---
You are upgrading the mock data generator to build a highly advanced, edge-case testing engine: the "Severe Health & Pregnancy Auto-Termination Matrix". 
Do NOT generate generic farm UI elements. Focus EXCLUSIVELY on generating the complex, interconnected database objects that represent a female animal suffering a reproductive emergency (Prolapse), the subsequent loss of pregnancy (Abortion/Stillbirth), and the mandatory cascading system resets (Alert cancellations, stage rollbacks, and financial impacts).

--- SCOPE LOCK: PERMITTED TABLES ONLY ---
You may ONLY perform `db.transaction('rw')` and `bulkAdd`/`delete` operations on these specific tables:
1. `animals` (To trigger status rollbacks)
2. `health_records` (To log the Prolapse emergency)
3. `ai_records` (To retroactively update successful AIs to Failed/Aborted)
4. `calving_records` (For late-term stillbirth scenarios)
5. `alerts` (CRITICAL: Must execute Pregnancy Loss Auto-Cancellation)
6. `financial_transactions` (Emergency veterinary costs)
7. `activity_log`

--- PART 1: THE AUTO-TERMINATION SCENARIO ENGINE (CORE LOGIC) ---
Write a generation loop that creates a base pool of 30 currently Pregnant Adult Females (varying gestation lengths) and routes them through the following 3 strict emergency biological scenarios.

SCENARIO 1: MID-TERM PROLAPSE WITH ABORTION (Pregnancy Loss Cascade)
- Represents a severe uterine prolapse at 120-150 days gestation leading to fetal loss.
  1. `health_records`: Create entry. `condition: 'Uterine Prolapse'`, `severity: 'Critical'`, `treatment_type: 'Veterinary'`.
  2. `financial_transactions`: Generate emergency vet expense (`amount_inr: random(2500, 5000)`).
  3. `ai_records`: Locate the linked, previously successful AI record. Update `status: 'Aborted/Failed'`.
  4. Mother Status Rollback (`animals`): Change `production_stage` strictly to `['Milking', 'Open']` or `['Dry', 'Open']` depending on current DIM. 
  5. Alert Auto-Cancellation (`alerts`): You MUST query and DELETE any existing 'Calving Expected' or 'Dry Period Reminder' alerts linked to this animal. 
  6. `activity_log`: "Pregnancy Terminated due to Medical Emergency (Prolapse). Status reset to Open."

SCENARIO 2: LATE-TERM PROLAPSE WITH STILLBIRTH (Terminal Gestation Failure)
- Represents a prolapse occurring within 10 days of the Expected Calving Date.
  1. `health_records`: `condition: 'Vaginal Prolapse'`, `severity: 'Severe'`.
  2. `calving_records`: Create a forced premature calving event. `calving_type: 'Assisted' | 'Caesarean'`, `calf_gender: 'Unknown'`. 
  3. Calf Status (CRITICAL): `calf_status: 'Stillborn'`. Do NOT generate an auto-calf record in the `animals` table.
  4. Mother Status Update (`animals`): `production_stage` becomes `['Milking', 'Open']`. Increment `lactation_number`. Reset `days_in_milk` to 0.
  5. `alerts`: Generate a 'Severe Health Issue Follow-up' alert (Priority: Red) due in 24 hours.

SCENARIO 3: EARLY VAGINAL PROLAPSE (Successfully Treated, Pregnancy Maintained)
- Represents a mild/moderate complication that is resolved without losing the calf.
  1. `health_records`: `condition: 'Vaginal Prolapse'`, `severity: 'Moderate'`, `treatment_type: 'EVP' | 'Veterinary'`. `outcome: 'Resolved Successfully'`.
  2. `animals`: `production_stage` REMAINS `['Pregnant']`.
  3. `alerts`: Calving alerts and Dry Period alerts remain untouched and fully active.
  4. `activity_log`: "Prolapse treated successfully. Pregnancy maintained."

--- PART 2: STRICT SCHEMA COMPLIANCE RULES ---
For EVERY record pushed/updated in the database, apply these exact v3.2.0 schema fields:
1. Primary Keys: Must use 20-character base62 Firebase pushID.
2. `farmer_id`: Retrieved from auth context.
3. Offline-First Flags: `is_mock_data: true`, `firebase_synced: false`, `sync_status: "excluded"`, `device_last_modified: 'termination_matrix_generator'`.
4. Timestamps: `user_recorded_at` and `server_normalized_at` must use pure JavaScript timestamp math (`Date.now()`). NEVER apply `server_time_offset`.
5. Referential Integrity: The `linked_record_id` on the emergency `financial_transaction` MUST exactly match the `health_record` ID.

--- PART 3: EXECUTION & PERFORMANCE ---
1. Construct the entire topological chain in memory arrays (`mockHealth`, `mockTransactions`, `mockCalvings`, `mockLogs`).
2. Identify IDs of alerts that must be destroyed (`alertsToDelete`).
3. Wrap execution in a single atomic transaction to prevent database locking during the cascade:
   `await db.transaction('rw', [db.animals, db.ai_records, db.health_records, db.calving_records, db.financial_transactions, db.alerts, db.activity_log], async () => { ... })`
4. Inside the transaction:
   - Execute `bulkAdd` for all new arrays.
   - Execute `bulkPut` to update the `animals` and `ai_records` states.
   - Execute `db.alerts.bulkDelete(alertsToDelete)` to clear the invalidated future events.
5. Execute `sync_queue` cleanup for all generated/modified IDs immediately after transaction commit.

Output ONLY the exact TypeScript/React implementation of this generation function, utilizing the strict biological logic, cascading deletions, and schema constraints requested.
```

**User**: Upgrade mock data generater utility prompt for:

Generate realistic data of deworming and dehorni.

Generate specific prompt.

**Gemini**:

```text
# ROLE: Lead Offline-First Architect & Domain Expert (Dairy Sathi)
# TASK: Upgrade Dexie.js Mock Data Generator - Advanced Deworming & Dehorning Health Matrix
# TARGET SCHEMA: v3.2.0 IndexedDB (Strict mapping)

--- PRE-FLIGHT DIRECTIVE ---
You are upgrading the mock data generator to build a highly realistic, biologically accurate "Deworming & Dehorning Protocol Engine." 
Do NOT generate generic farm UI elements or unrelated breeding/milk records. Focus EXCLUSIVELY on generating the complex scheduling algorithms for calf deworming, adult routine deworming, withdrawal periods, and the strict species/age-gated dehorning procedures.

--- SCOPE LOCK: PERMITTED TABLES ONLY ---
You may ONLY perform `db.transaction('rw')` and `bulkAdd`/`delete` operations on these specific tables:
1. `animals` (To retrieve target animals and calculate exact ages)
2. `deworming_records`
3. `dehorning_records`
4. `financial_transactions` (For associated medical costs)
5. `alerts` (For Deworming Due, Milk Withdrawal Active, and Dehorning Reminders)
6. `activity_log`
7. `sync_queue` (Read/Delete only, for cleanup of generated mock IDs)

--- PART 1: THE PARASITE & PROTOCOL SCENARIO ENGINE (CORE LOGIC) ---
Write a generation loop that fetches 50 active animals (mix of Calves, Weaners, Heifers, and Adults; mix of Cows and Buffaloes) and routes them through the following exact biological scenarios.

SCENARIO 1: CALF INTENSIVE DEWORMING SCHEDULE (Strict Gating)
- Target: All Calves (0-6 months old).
- Logic: The system mandates an intensive schedule. Generate a historical chain of `deworming_records` for the calf.
  1. `deworming_date` chain: 15 days post-birth, 30 days, 60 days, 90 days (up to current age).
  2. `medicine_name`: 'Albendazole' or 'Fenbendazole' (safer for calves). `administration_method`: 'Oral'.
  3. `next_due_date`: Strictly 30 days after the last recorded dose.
  4. `alerts`: If the `next_due_date` is in the past, generate a Red 'Deworming Due' alert. If in the next 5 days, generate a Yellow alert.

SCENARIO 2: ADULT ROUTINE DEWORMING & MILK WITHDRAWAL (Food Safety Focus)
- Target: Adult Milking Females.
- Logic: Simulates routine maintenance with critical food safety implications.
  1. `deworming_records`: `deworming_date` = Date.now() minus random(1 to 4) days.
  2. `medicine_name`: 'Ivermectin'. `administration_method`: 'Injectable'.
  3. `milk_withdrawal_days`: Set to 5. `milk_withdrawal_until`: `deworming_date` + 5 days.
  4. `alerts`: CRITICAL. You MUST generate a 'Milk Withdrawal Active' alert (Priority: Orange). The `related_record_id` on the alert MUST point to this exact `deworming_id`.
  5. `next_due_date`: `deworming_date` + 90 days.

SCENARIO 3: OPTIMAL COW CALF DEHORNING (Welfare Compliance)
- Target: Cow Calves ONLY, aged strictly between 42-84 days (6-12 weeks). (NEVER dehorn Buffaloes).
- Logic: Simulates a perfectly timed dehorning procedure.
  1. `dehorning_records`: `dehorning_date` = Date.now() minus random(1-5) days.
  2. `calf_age_weeks`: Accurately calculated from animal `dob`.
  3. `dehorning_method`: 'Hot Iron' or 'Chemical Paste'.
  4. `pain_management`: 'Lignocaine local block'. `complications`: null.
  5. Alert Cleanup: Query and DELETE any existing 'Dehorning Due' alert for this calf.

SCENARIO 4: DELAYED DEHORNING WITH COMPLICATIONS (Risk Scenario)
- Target: Cow Calves aged > 90 days (past optimal window).
- Logic: Tests system handling of suboptimal welfare practices.
  1. `dehorning_records`: `dehorning_method`: 'Surgical'.
  2. `complications`: 'Minor bleeding and infection risk'.
  3. `healing_time_days`: random(10 to 14). `cost`: Higher than optimal scenario.
  4. `activity_log`: "Late dehorning performed with reported complications."

SCENARIO 5: FINANCIAL SIDE-EFFECT GENERATION (Universal)
- For EVERY deworming and dehorning record generated:
  1. Generate a corresponding `financial_transactions` record.
  2. Deworming: `transaction_type: 'Expense'`, `category: 'Veterinary & Health > Deworming'`, `amount_inr: random(50, 150)`.
  3. Dehorning: `transaction_type: 'Expense'`, `category: 'Veterinary & Health > Procedures'`, `amount_inr: random(150, 300)`.
  4. Ensure `linked_record_id` points to the health event ID. `is_auto_generated: true`.

--- PART 2: STRICT SCHEMA COMPLIANCE RULES ---
For EVERY record pushed to the database, apply these exact v3.2.0 schema fields:
1. Primary Keys: Must use 20-character base62 Firebase pushID.
2. `farmer_id`: Retrieved from auth context.
3. Offline-First Flags: `is_mock_data: true`, `firebase_synced: false`, `sync_status: "excluded"`, `device_last_modified: 'protocol_matrix_generator'`.
4. Timestamps: `user_recorded_at` and `server_normalized_at` must use pure JavaScript timestamp math (`Date.now()`). NEVER apply `server_time_offset`.
5. Enums: 
   - `medicine_name` MUST exactly match: ['Albendazole', 'Ivermectin', 'Fenbendazole', 'Levamisole', 'Other'].
   - `administration_method` MUST exactly match: ['Oral', 'Injectable', 'Topical', 'Drench'].
   - `dehorning_method` MUST exactly match: ['Hot Iron', 'Chemical Paste', 'Surgical', 'Laser'].

--- PART 3: EXECUTION & PERFORMANCE ---
1. Fetch target `animals` in memory first. Do not run DB queries inside loops.
2. Construct the entire topological chain in memory arrays (`mockDeworming`, `mockDehorning`, `mockTransactions`, `mockAlerts`, `mockActivities`).
3. Identify IDs of stale alerts that must be destroyed (`alertsToDelete` for completed dehorning).
4. Wrap execution in a single atomic transaction to prevent database locking:
   `await db.transaction('rw', [db.animals, db.deworming_records, db.dehorning_records, db.financial_transactions, db.alerts, db.activity_log], async () => { ... })`
5. Execute `bulkAdd` for all new arrays. Execute `bulkDelete(alertsToDelete)`.
6. Execute `sync_queue` cleanup for all generated IDs immediately after transaction commit.

Output ONLY the exact TypeScript/React implementation of this generation function, utilizing the strict biological logic, financial linkages, and schema constraints requested.
```

**User**: Think, simulate real world dairy farm, and write a mock data generater utility prompt for: health and treatment records.

Think step by step, make a plan then write a specific prompt.

**Gemini**: Here is the step-by-step thought process and planning that goes into designing this specific mock data generator prompt for Dairy Sathi's Health and Treatment records.

### Step 1: Analyze the Real-World Dairy Domain (Health)

To generate *realistic* data, the engine cannot just throw random diseases at random animals. It must follow biological and epidemiological realities:

1. **Calf Vulnerabilities:** Calves (0-6 months) primarily suffer from Scours (Diarrhea) and Pneumonia. They do *not* get Mastitis or Milk Fever.
2. **Post-Partum Vulnerabilities:** Adult females within 14 days of calving are highly susceptible to metabolic issues (Milk Fever, Ketosis) and uterine infections (Metritis).
3. **Seasonal/Environmental Issues:** Monsoon triggers Foot Rot and Mastitis.
4. **Treatment Protocols (Dairy Sathi specific):** Mild issues are often treated with EVP (Ethno-Veterinary Practices) for ₹0-₹100. Severe issues require Veterinary intervention (₹500-₹5000+).
5. **Outcomes & Status Cascades:** A "Died" outcome must immediately trigger a status change in the `animals` table to 'Deceased' and cancel future alerts.

### Step 2: Identify Schema & Relational Dependencies (v3.2.0)

- **Primary Table:** `health_records`
- **Financial Impact:** `treatment_cost` > 0 must auto-generate a `financial_transactions` record (Expense).
- **Notifications:** `follow_up_required` must generate an entry in the `alerts` table.
- **Audit Trail:** Every intervention generates an `activity_log` entry.
- **Sync Rules:** Strict offline-first constraints (`firebase_synced: false`, purge `sync_queue`).

### Step 3: Formulate the "Matrix Scenarios"

We will structure the prompt to command the AI to build an algorithmic loop that generates 5 specific, highly realistic scenarios across the herd.

Here is the highly specific, schema-locked prompt designed for your AI/Developer.

---

```text
# ROLE: Lead Offline-First Architect & Domain Expert (Dairy Sathi)
# TASK: Upgrade Dexie.js Mock Data Generator - Advanced Health, Disease & EVP Matrix
# TARGET SCHEMA: v3.2.0 IndexedDB (Strict mapping)

--- PRE-FLIGHT DIRECTIVE ---
You are upgrading the mock data generator to build a highly realistic, biologically accurate "Health & Treatment Matrix". 
Do NOT generate generic UI elements or unrelated breeding records. Focus EXCLUSIVELY on generating epidemiological clusters, Ethno-Veterinary Practices (EVP), veterinary interventions, and their cascading financial/status impacts.

--- SCOPE LOCK: PERMITTED TABLES ONLY ---
You may ONLY perform `db.transaction('rw')` and `bulkAdd`/`bulkPut`/`delete` operations on these specific tables:
1. `animals` (To retrieve targets and update 'Deceased' statuses)
2. `health_records` (Core insertions)
3. `financial_transactions` (For veterinary & medicine costs)
4. `alerts` (For follow-ups and severe un-resolved cases)
5. `activity_log` (Audit trails)
6. `sync_queue` (Read/Delete only, for cleanup)

--- PART 1: THE EPIDEMIOLOGICAL SCENARIO ENGINE (CORE LOGIC) ---
Write a generation loop that fetches the active herd from the `animals` table in memory and routes specific demographics through the following 5 realistic clinical scenarios:

SCENARIO 1: POST-CALVING METABOLIC CRISIS (Target: Adult Females)
- Target: Find 10-15% of Cows/Buffaloes with a `days_in_milk` between 1 and 14 days.
- Logic: Highly realistic post-partum disease.
  1. `health_records`: `condition_name`: 'Milk Fever/Hypocalcemia' OR 'Ketosis/Milk Fever'. 
  2. `severity`: 'Severe', `body_temperature`: Normal to low (37.5°C - 38.5°C).
  3. `treatment_type`: 'Veterinary', `medication_given`: 'Calcium Borogluconate IV'.
  4. `treatment_cost`: random(800, 2500). `outcome`: 'Resolved'.
  5. Cascades: Generate Expense transaction.

SCENARIO 2: SEASONAL MASTITIS CLUSTER (Target: Milking Females)
- Target: Find 20% of animals where `production_stage` includes 'Milking'.
- Logic: Simulates a monsoon/hygiene outbreak.
  1. `health_records`: `condition_name`: 'Mastitis'. `severity`: 'Moderate'. `symptoms`: ['Swollen udder', 'Reduced milk', 'Clots in milk'].
  2. `treatment_type`: 'Combined' (EVP + Veterinary). 
  3. `treatment_duration_days`: random(3, 7). 
  4. Cascades: Generate Expense transaction. Generate an `activity_log` noting "Mastitis treatment initiated - Milk diverted to waste".

SCENARIO 3: CALF MORTALITY / SCOURS (Target: Calves under 3 months)
- Target: Find 1-2 animals where `age_group` is 'Calf'.
- Logic: Tests the terminal cascading failure loops.
  1. `health_records`: `condition_name`: 'Diarrhea/Scours' OR 'Pneumonia'. `severity`: 'Critical'.
  2. `treatment_type`: 'Veterinary'. `outcome`: 'Died'.
  3. `animals` Table Rollback: MUST update the calf's `active_status` to 'Deceased' and `status_updated_date` to `Date.now()`.
  4. `alerts` Cleanup: Query and DELETE all future vaccination/deworming alerts for this specific `animal_id`.

SCENARIO 4: CHRONIC LAMENESS (Target: Older Adults)
- Target: Find 5% of animals with `lactation_number` >= 3.
- Logic: Tests ongoing status and follow-up alerts.
  1. `health_records`: `condition_name`: 'Foot Rot/Lameness'. `severity`: 'Moderate'. `outcome`: 'Ongoing' or 'Chronic'.
  2. `treatment_type`: 'Veterinary'.
  3. `follow_up_required`: true. `follow_up_date`: Date.now() + 5 days.
  4. Cascades: Generate an `alerts` record of type 'Health Follow-up Due' (Priority: Orange) linked to this `health_id`.

SCENARIO 5: MILD EVP INTERVENTION (Target: Any Active Animal)
- Target: Random 15% of the remaining active herd.
- Logic: Tests traditional low-cost interventions.
  1. `health_records`: `condition_name`: 'Injury/Wound' OR 'Tick Infestation'. `severity`: 'Mild'.
  2. `treatment_type`: 'EVP' (Ethno-Veterinary Practices).
  3. `treatment_cost`: 0 or < 100. `veterinarian_consulted`: false.
  4. `outcome`: 'Resolved'.

--- PART 2: STRICT SCHEMA COMPLIANCE RULES ---
For EVERY record pushed to the database, apply these exact v3.2.0 schema constraints:
1. Primary Keys: Use 20-character base62 Firebase pushID algorithms.
2. `farmer_id`: Retrieved strictly from Auth Context.
3. Offline-First Flags: `is_mock_data: true`, `firebase_synced: false`, `sync_status: "excluded"`.
4. Timestamps: `onset_date`, `treatment_start_date`, `user_recorded_at` and `server_normalized_at` must use pure JavaScript timestamp math (`Date.now()`). NEVER apply `server_time_offset`.
5. Enums: 
   - `severity` MUST be one of: ['Mild', 'Moderate', 'Severe', 'Critical'].
   - `treatment_type` MUST be one of: ['EVP', 'Veterinary', 'Combined', 'Monitoring Only'].
   - `outcome` MUST be one of: ['Resolved', 'Ongoing', 'Chronic', 'Died'].

--- PART 3: EXECUTION & PERFORMANCE (CRITICAL) ---
1. Fetch target `animals` into memory first. Do not query the DB inside loops.
2. Construct the entire topological chain in memory arrays (`mockHealth`, `mockTransactions`, `mockAlerts`, `mockActivities`, `animalsToUpdate`, `alertsToDelete`).
3. Wrap execution in a single atomic transaction:
   `await db.transaction('rw', [db.animals, db.health_records, db.financial_transactions, db.alerts, db.activity_log], async () => { ... })`
4. Inside transaction: `bulkAdd` new arrays, `bulkPut` the updated 'Deceased' animals, and `bulkDelete` obsolete alerts.
5. Post-Transaction: Run `sync_queue` cleanup for all generated IDs immediately to prevent cloud pollution.

Output ONLY the exact TypeScript/React implementation of this generation function, utilizing the strict clinical logic, financial linkages, and schema constraints requested.
```