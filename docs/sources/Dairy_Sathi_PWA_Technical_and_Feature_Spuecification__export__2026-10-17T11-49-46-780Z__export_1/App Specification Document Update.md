**User**: Given response in app technical specification document format. Give detailed long response. Include all related details. Use best of best technology architect and ignore bundle size limitations. Use latest inter compatible technical architecture versions.

I will going to make some changes in app specifications document and for this changes. For this changes change app version to 12.0.0.2.

**Gemini**:

# APPLICATION TECHNICAL SPECIFICATION DOCUMENT

- **Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
- **Document Type:** Core Architectural Subsystem & Functional Interface Specification
- **Target Modules:** Financial Core, Item-First Ingestion, Dynamic Category Management, Transition Period Cost Centers, & Cross-Screen Settings Integration
- **Application Version Baseline:** 12.0.0.2
- **Database Schema Baseline:** v4.2.0 (Transition & Unified Itemized Extension)
- **Architecture Paradigm:** Distributed Edge-Heavy Client Framework, Heavy Client Edge Computation, Offline-First Data Authority Model
- **Performance Policy:** Bundle Size Constraints Explicitly Disabled (Maximum Edge Power)
- **Document Status:** Approved for Core Production Baseline (2026 Reference Implementation)

---

## 1. Executive Summary & Paradigm Shift

\[cite\_start\]Application Version 12.0.0.2 solidifies the ultimate integration of the financial ingestion pipeline in the Dairy Sathi Progressive Web Application (PWA)\[cite: 31, 75\]. \[cite\_start\]Engineered specifically for small-to-medium scale dairy operations within the rural sectors of Gujarat, India, this release merges the unified **Item-First Ingestion Subsystem**, the **Streamlined Two-Depth Financial Categories System**, and specialized **Transition Period Cost Centers** into a single cohesive interface architecture\[cite: 8, 31, 32, 62\].

\[cite\_start\]By removing traditional multi-tiered corporate accounting layers, Dairy Sathi operates purely on what matters to the farmer: directional cash flows—**INCOME**, **EXPENSE**, and **DEBT/LOAN**—and the specific biological or physical commodities moving through the farm (e.g., *Kapasiya Khol*, *Maize*, *FMD Vaccine*)\[cite: 14, 15, 93, 94\]. \[cite\_start\]With an absolute **Offline-First Data Authority Model**, all heavy token splitting, phonetic dictionary matching, Regular Expression scraping, and data schema normalization happen within milliseconds on the client device, rendering the system fully operational under zero-connectivity conditions\[cite: 4, 5, 33, 34\].

---

## 2. Global Technology Stack & Version Matrix

\[cite\_start\]To ensure a stutter-free 60fps interaction profile and absolute crash immunity on entry-level mobile devices under harsh field conditions, the runtime is locked to the following bleeding-edge, inter-compatible production stack\[cite: 22, 35\]:

```
+--------------------------------------------------------------------------+
|                       DIAGNOSTIC RUNTIME ENVIRONMENT                     |
+--------------------------------------------------------------------------+
| UI Core: React v19.0.0 Stable (Concurrent Mode & Automated React Comp)   |
+--------------------------------------------------------------------------+
| Compiler: Vite v8.0+ & Rust-based Rolldown Bundler                       |
+--------------------------------------------------------------------------+
| State Orchestration: Zustand v5.0+ Stable Client State Engine            |
+--------------------------------------------------------------------------+
| Local Database Layer: Dexie.js v4.4.4+ (IndexedDB ACID Wrapper)          |
+--------------------------------------------------------------------------+
| Fuzzy Search Indexer: MiniSearch v7.0+ / Orama Core v2.0+                |
+--------------------------------------------------------------------------+
| Schema Validation: Zod Validation Framework v4.4+                        |
+--------------------------------------------------------------------------+
| UI Engine: Tailwind CSS v4.0 (Oxide Engine Core w/ Native Variables)     |
+--------------------------------------------------------------------------+
```

- \[cite\_start\]**React v19.0.0 (Stable):** Leverages the concurrent rendering pipeline and native Transitions API\[cite: 35, 36\]. \[cite\_start\]The automated React Compiler eliminates manual `useMemo` and `useCallback` optimization blocks, handling background processing smoothly\[cite: 23, 67\].
- \[cite\_start\]**Tailwind CSS v4.0 (Oxide Engine):** Compiles high-visibility layouts directly via native CSS custom properties\[cite: 24, 38\]. \[cite\_start\]Enables instant styling updates between high-contrast Sunlight patterns and low-luminance Night Vision presets with zero runtime re-render costs\[cite: 18, 38\].
- \[cite\_start\]**Dexie.js v4.4.4+:** Serves as the reactive transactional wrapper over browser-native IndexedDB\[cite: 39, 69\]. \[cite\_start\]Executes atomic, multi-table operations (`db.transaction()`) with absolute ACID compliance and full query rollbacks\[cite: 25, 39\].
- \[cite\_start\]**Zustand v5.0+:** Orchestrates layout focuses, multi-step transaction machines, and transient states with a minimal footprint\[cite: 40, 70\].
- \[cite\_start\]**MiniSearch v7.0+ / Orama Core v2.0+:** Powers ultra-fast, client-side, in-memory keyword matching and cross-script phonetic string transliteration (Gujarati-English) within separate worker threads\[cite: 27, 41, 42\].
- \[cite\_start\]**Zod Framework v4.4+:** Enforces validation directly within the database pre-save hooks, ensuring structural, chronological, and biological integrity before data reaches disk storage\[cite: 28, 72\].

---

## 3. Database Schema Blueprint (v4.2.0)

\[cite\_start\]The local persistence layer transitions to an optimized 2-depth adjacency structure\[cite: 62, 95\]. \[cite\_start\]Legacy multi-depth trees are flattened into an explicit parent-child matrix, using unique string IDs to allow collision-free offline synchronization\[cite: 62, 95\].

### 3.1 Data Tables Definitions

#### `categories` Table

Stores primary ledger classifications and their operational definitions.

```typescript
interface CategorySchema {
  id: string;              // Format: "EXP_FEED", "INC_MILK", "DEBT_BANK"
  nameEn: string;          // English Display Name
  nameGu: string;          // Gujarati Transliterated Name (તમારા ડેરીનો સાથી)
  type: 'INCOME' | 'EXPENSE' | 'DEBT'; // Root Account Path
  parentId: string | null; // Null indicates a Root Category; otherwise links to Master Category
  isVirtualLeaf: boolean;  // True if generated automatically as a fallback node
  isTransitionPeriod: boolean; // Flag for high-risk calving window cost centers
}
```

#### `transactions` Table

\[cite\_start\]Stores consolidated records after passing string parsers and Zod verification rules\[cite: 21, 52\].

```typescript
interface TransactionSchema {
  id: string;              // Unique UUIDv4 string generated client-side
  timestamp: number;       // Unix epoch timestamp (ms)
  type: 'INCOME' | 'EXPENSE' | 'DEBT';
  masterCategoryId: string;// Reference to CategorySchema.id (Depth 1)
  subCategoryId: string;   // Reference to CategorySchema.id (Depth 2 / Leaf Node)
  rawNote: string;         // Unparsed original input note text
  amount: number;          // Total structural value in Double-Precision Decimal
  isSplit: boolean;        // True if transaction contains multiple sub-items
  isTransitionCost: boolean;// True if animal is inside the 21-day pre/post calving corridor
  items: Array<{
    itemName: string;      // Resolved via Natural Language Hashtag Extractor
    quantity?: number;
    unitPrice?: number;
    allocatedAmount: number;
  }>;
}
```

---

## 4. Subsystem Architectural Workflows

### 4.1 Transition Period Cost Center Protocol

\[cite\_start\]Telemetry demonstrates that the highest-risk financial corridors occur during the transition window: **21 days pre-calving to 21 days post-calving**\[cite: 9\]. \[cite\_start\]Metabolic disorders (e.g., milk fever, ketosis) demand specialized management strategies, including anionic salts addition and transition diet switching\[cite: 9\].

\[cite\_start\]When a transaction is initiated, the system references the local animal database table (`animals`)\[cite: 29\]. \[cite\_start\]If the transaction timestamp falls within an active animal's transition window, the system automatically tags the entry with `isTransitionCost: true`\[cite: 9\]. \[cite\_start\]It routes the item variables to dedicated transition cost workflows, updating metrics across the bimonthly history tracking systems\[cite: 8, 11\].

### 4.2 Item-First Ingestion & Regex Note Parser

\[cite\_start\]Instead of forcing farmers to choose category paths first, the layout provides a text entry and an autocomplete asset selector pattern matching their physical routines\[cite: 14\].

```
[ User types: "Kapasiya Khol 1400 #feed and medicine 300 #health" ]
                           │
                           ▼
             ┌───────────────────────────┐
             │ Regex Note Parser Engine  │
             └─────────────┬─────────────┘
                           │
            ┌──────────────┴──────────────┐
            ▼                             ▼
   [ Item 1: Kapasiya Khol ]     [ Item 2: Medicine ]
   [ Cost: 1400            ]     [ Cost: 300        ]
   [ Tag: #feed            ]     [ Tag: #health     ]
```

The underlying text scraper uses client-side Regular Expressions to scan text blocks:

- Extracts numerical sequences as operational costs (`allocatedAmount`).
- \[cite\_start\]Extracts text preceding numeric sequences as the `itemName` component\[cite: 14, 15\].
- \[cite\_start\]Extracts explicit hashtags (`#feed`, `#health`) to instantly cross-reference index identifiers within the localized `MiniSearch` matrix\[cite: 17, 27\].
- \[cite\_start\]If multiple monetary entries are identified in a single text string, the **Transaction Splitting Engine** activates, shifting the UI into multiple line-item sub-cards for confirmation\[cite: 12, 53\].

---

## 5. UI/UX Interaction Layout & Screen Integration

\[cite\_start\]To guarantee field usability under the **60dp Rule** (minimum 64px physical tap target height), the application layout is optimized for single-handed navigation\[cite: 89, 90\].

### 5.1 System Visual Themes (Oxide Compiled Styles)

- \[cite\_start\]**Sunlight Mode:** High-contrast pure white (#FFFFFF) backgrounds with solid black (#000000) typography borders and true primary colored chips, tailored for outdoors visibility under direct sunlight\[cite: 18, 38\].
- \[cite\_start\]**Night Vision Mode:** Low-luminance ultra-dark backgrounds (#0B0F19) paired with soft amber or muted green highlights, designed to prevent night blindness inside unlit barns\[cite: 18, 38\].

### 5.2 ASCII Wireframe Implementations

#### Screen A: Unified Add Transaction & Note Overlay

```
+-----------------------------------------------------------------------+
| [X] ADD TRANSACTION (v12.0.0.2)                     ☼ Sunlight |
+-----------------------------------------------------------------------+
|  [ INCOME ]                     ( EXPENSE )              [ DEBT ]     |
+-----------------------------------------------------------------------+
| ENTER ENTRY DETAILS (MANUAL OR VOICE INPUT NOTE)                     |
| > Kapasiya Khol 1400 #feed and medicine 300 #health                   |
+-----------------------------------------------------------------------+
|  DYNAMIC LINE-ITEM SPLIT DETECTED                                     |
|  ┌─────────────────────────────────────────────────────────────────┐  |
|  | Item 1: Kapasiya Khol                     Amt: ₹ 1400           |  |
|  | Category Master: Feed & Fodder > Concentrate Feed               |  |
|  ├─────────────────────────────────────────────────────────────────┤  |
|  | Item 2: Medicine                          Amt: ₹ 300            |  |
|  | Category Master: Livestock Health > Veterinary Care             |  |
|  └─────────────────────────────────────────────────────────────────┘  |
+-----------------------------------------------------------------------+
| [*] ACTIVE TRANSITION WINDOW DETECTED (Cow #042 - Calving in 12 Days) |
+-----------------------------------------------------------------------+
| [⇅ SORT CATEGORIES ]                                  [ SAVE ENTRY ]  |
+-----------------------------------------------------------------------+
```

#### Screen B: Categories Management & Slide-Up Tray (`[⇅ SORT]`)

```
+-----------------------------------------------------------------------+
| SELECT FINANCIAL CATEGORY                                         (X) |
+-----------------------------------------------------------------------+
| [ Search Category or Subcategory...                             ]     |
+-----------------------------------------------------------------------+
| FEED & FODDER (Master Classification)                                 |
|   ├── [Concentrate Feed] <Last Used 2h ago>                           |
|   ├── [Dry Fodder / Straw]                                            |
|   └── [Green Grass / Alfalfa]                                         |
+-----------------------------------------------------------------------+
| LIVESTOCK HEALTH & BREEDING                                           |
|   ├── [Veterinary Care & Vaccines]                                    |
|   └── [Transition Salts & Minerals] <-- (Suggested Transition Tag)    |
+-----------------------------------------------------------------------+
| ── Virtual Leaf Resolution Mode Active ────────────────────────────── |
| [ + Create Custom Subcategory Item: "New Entry Option" ]              |
+-----------------------------------------------------------------------+
```

---

## 6. Finite State Machine & Zustand Store

\[cite\_start\]The application runtime is governed by a deterministic Finite State Machine implemented using `Zustand` state slices\[cite: 44, 78\]. \[cite\_start\]This structure isolates state mutations and prevents thread-locking re-renders\[cite: 79, 80\].

```
                  ┌──────────────┐
                  │  STATE_IDLE  │
                  └──────┬───────┘
                         │ User Toggles Type
                         ▼
             ┌───────────────────────┐
             │  STATE_TYPE_TOGGLED   │
             └───────────┬───────────┘
                         │ User Inputs Text
                         ▼
            ┌─────────────────────────┐
            │  STATE_NOTE_COMPOSING   │
            └───────────┬─────────────┘
                         │ Focus Out / Parse Event
                         ▼
              ┌─────────────────────┐
              │  STATE_NOTE_PARSED  │
              └─────────┬───────────┘
                         │ Click Save
                         ▼
           ┌───────────────────────────┐
           │   STATE_DUPLICATE_CHECK   │
           └────────────┬──────────────┘
                        ├──────────────────────────┐
      No Duplicate Found│                          │ Duplicate Detected
                        ▼                          ▼
                 ┌──────────────┐       ┌───────────────────────┐
                 │ STATE_SAVING │       │ STATE_DUPLICATE_ALERT │
                 └──────────────┘       └───────────────────────┘
```

### 6.1 State Verification Details

- \[cite\_start\]`STATE_IDLE`**:** Default resting state\[cite: 45\]. \[cite\_start\]Form structures are initialized, caches are validated, and the local indexers are set to warm standby\[cite: 46\].
- \[cite\_start\]`STATE_TYPE_TOGGLED`**:** Triggered when swapping between ledger tracks (`INCOME` / `EXPENSE`)\[cite: 47\]. \[cite\_start\]Instantly swaps theme border accents and switches the local `MiniSearch` dictionary context\[cite: 48\].
- \[cite\_start\]`STATE_NOTE_COMPOSING`**:** Fires when mounting input canvases\[cite: 49\]. \[cite\_start\]Activates asynchronous transliteration tracking across English and Gujarati scripts\[cite: 50\].
- \[cite\_start\]`STATE_NOTE_PARSED`**:** Fires when processing raw notes via regular expressions\[cite: 51, 52\]. \[cite\_start\]Evaluates entry paths; if multiple item matches are confirmed, the system branches data fields into separate sub-ledger rows\[cite: 53\].
- \[cite\_start\]`STATE_DUPLICATE_CHECK`**:** Queries the local IndexedDB database using a compound index search (`[masterCategoryId+amount+timestamp]`) over the preceding 24-hour window to catch accidental multi-clicks\[cite: 54, 55\].
- \[cite\_start\]`STATE_DUPLICATE_ALERT`**:** Activated if a matching transaction footprint is found\[cite: 56\]. \[cite\_start\]Triggers a double-pulse hardware vibration, halts database writes, and brings up a split-screen layout for verification\[cite: 29, 57\].
- \[cite\_start\]`STATE_SAVING`**:** Runs the atomic `db.transaction()` operational query block\[cite: 58\]. \[cite\_start\]If validation checks pass, values clear, a 30ms haptic confirmation confirmation executes, and background history tracking arrays refresh instantly\[cite: 59\].

---

## 7. Technical Integration Framework & Code

### 7.1 Zustand Engine State Implementation (`store.ts`)

```typescript
import { create } from 'zustand';

interface TransactionState {
  currentState: 'IDLE' | 'TYPE_TOGGLED' | 'NOTE_COMPOSING' | 'NOTE_PARSED' | 'DUPLICATE_ALERT' | 'SAVING';
  transactionType: 'INCOME' | 'EXPENSE' | 'DEBT';
  noteText: string;
  parsedItems: Array<{ itemName: string; allocatedAmount: number; masterCategoryText?: string }>;
  isTransitionActive: boolean;
  setTransactionType: (type: 'INCOME' | 'EXPENSE' | 'DEBT') => void;
  updateNote: (text: string) => void;
  executeStateTransition: (nextState: any) => void;
}

export const useTransactionStore = create<TransactionState>((set) => ({
  currentState: 'IDLE',
  transactionType: 'EXPENSE',
  noteText: '',
  parsedItems: [],
  isTransitionActive: false,
  setTransactionType: (type) => set({ transactionType: type, currentState: 'TYPE_TOGGLED' }),
  updateNote: (text) => set({ noteText: text, currentState: 'NOTE_COMPOSING' }),
  executeStateTransition: (nextState) => set((state) => ({ ...state, ...nextState })),
}));
```

### 7.2 Core Parsing & Dexie Persistence Component (`IngestionEngine.tsx`)

```tsx
import React, { useEffect } from 'react';
import { useTransactionStore } from './store';
import Dexie, { Table } from 'dexie';
import { z } from 'zod';

// Initialize Local-First Database Architecture
class DairySathiDB extends Dexie {
  transactions!: Table<any>;
  categories!: Table<any>;
  constructor() {
    super('DairySathiDB_v4.2.0');
    this.version(4.2).stores({
      transactions: 'id, timestamp, type, masterCategoryId, subCategoryId, isTransitionCost',
      categories: 'id, parentId, type, isTransitionPeriod'
    });
  }
}
const db = new DairySathiDB();

// Enforce Zod Type Validations
const ItemPayloadSchema = z.object({
  itemName: z.string().min(1),
  allocatedAmount: z.number().positive(),
});
const TransactionPayloadSchema = z.object({
  id: z.string().uuid(),
  timestamp: z.number(),
  type: z.enum(['INCOME', 'EXPENSE', 'DEBT']),
  rawNote: z.string(),
  amount: z.number().positive(),
  isTransitionCost: z.boolean(),
  items: z.array(ItemPayloadSchema)
});

export const IngestionEngine: React.FC = () => {
  const store = useTransactionStore();

  const handleParsing = (text: string) => {
    // Advanced Extraction Pattern: Target specific items matching prices and tags
    const itemRegex = /([A-Za-zઆ-હઅ-ઔ\s]+)\s+(\d+)/g;
    let match;
    const items: Array<{ itemName: string; allocatedAmount: number }> = [];
    
    while ((match = itemRegex.exec(text)) !== null) {
      if (match[1] && match[2]) {
        items.push({
          itemName: match[1].trim(),
          allocatedAmount: parseFloat(match[2]),
        });
      }
    }

    if (items.length > 0) {
      store.executeStateTransition({
        parsedItems: items,
        currentState: 'NOTE_PARSED'
      });
    }
  };

  const commitTransaction = async () => {
    store.executeStateTransition({ currentState: 'SAVING' });
    const totalSum = store.parsedItems.reduce((acc, curr) => acc + curr.allocatedAmount, 0);

    const payload = {
      id: crypto.randomUUID(),
      timestamp: Date.now(),
      type: store.transactionType,
      rawNote: store.noteText,
      amount: totalSum,
      isTransitionCost: store.isTransitionActive,
      items: store.parsedItems,
    };

    try {
      // Direct Zod Validation Verification Core
      TransactionPayloadSchema.parse(payload);

      // ACID Local Execution Core Transaction Block
      await db.transaction('rw', db.transactions, async () => {
        // Query Duplicate Prevention Index Matrix
        const duplicate = await db.transactions
          .where('amount')
          .equals(payload.amount)
          .filter(tx => tx.type === payload.type && (payload.timestamp - tx.timestamp) < 86400000)
          .first();

        if (duplicate) {
          store.executeStateTransition({ currentState: 'DUPLICATE_ALERT' });
          if (navigator.vibrate) navigator.vibrate([100, 50, 100]); // Error Haptic Pattern
          throw new Error('Duplicate entry warning flags activated.');
        }

        await db.transactions.add(payload);
      });

      if (navigator.vibrate) navigator.vibrate(30); // Success Haptic
      store.executeStateTransition({ currentState: 'IDLE', noteText: '', parsedItems: [] });
    } catch (err) {
      console.error('Database write execution failed:', err);
    }
  };

  return (
    <div className="p-4 bg-white dark:bg-[#0B0F19] text-black dark:text-white border border-neutral-300 dark:border-neutral-800 rounded-xl shadow-md">
      <div className="flex gap-2 mb-4 h-[64px] items-center">
        {['INCOME', 'EXPENSE', 'DEBT'].map((t) => (
          <button
            key={t}
            onClick={() => store.setTransactionType(t as any)}
            className={`flex-1 h-full font-bold text-sm border-2 rounded-lg transition-all ${
              store.transactionType === t 
                ? 'bg-emerald-600 text-white border-emerald-700 shadow-md' 
                : 'bg-neutral-100 dark:bg-neutral-800 border-neutral-300 dark:border-neutral-700'
            }`}
          >
            {t}
          </button>
        ))}
      </div>

      <textarea
        className="w-full min-h-[120px] p-3 border-2 border-neutral-300 dark:border-neutral-700 bg-neutral-50 dark:bg-neutral-900 text-base font-medium rounded-lg focus:outline-none focus:border-emerald-500 placeholder-neutral-400"
        placeholder="તમારા ડેરીનો સાથી - Enter Feed, Fodder, or Medicine costs..."
        value={store.noteText}
        onChange={(e) => {
          store.updateNote(e.target.value);
          handleParsing(e.target.value);
        }}
      />

      {store.parsedItems.length > 0 && (
        <div className="mt-4 space-y-2">
          <p className="text-xs font-bold uppercase tracking-wider text-neutral-500">Extracted Ledger Sub-Items</p>
          {store.parsedItems.map((item, idx) => (
            <div key={idx} className="flex justify-between p-3 border dark:border-neutral-800 bg-neutral-50 dark:bg-neutral-900/50 rounded-lg">
              <span className="font-semibold">{item.itemName}</span>
              <span className="font-mono font-bold text-emerald-600">₹{item.allocatedAmount}</span>
            </div>
          ))}
        </div>
      )}

      <button
        onClick={commitTransaction}
        disabled={store.parsedItems.length === 0 || store.currentState === 'DUPLICATE_ALERT'}
        className="w-full h-[64px] mt-4 bg-black dark:bg-emerald-600 text-white font-bold text-base rounded-lg shadow-lg active:scale-[0.98] transition-transform disabled:opacity-40 disabled:pointer-events-none"
      >
        {store.currentState === 'SAVING' ? 'SAVING DATA...' : 'SAVE LEDGER RECORD'}
      </button>
    </div>
  );
};
```

---

## 8. Data Invalidation & Lifecycle Rules

To maintain high performance over extended local execution cycles, the engine implements automated data maintenance routines:

1. \[cite\_start\]**Memory Store Invalidation:** Autocomplete caches maintained by `MiniSearch` clear dynamically when database schema updates register or if local cache lifetimes cross a 12-hour boundary\[cite: 71\].
2. \[cite\_start\]**Virtual Leaf Promotion:** When a farmer specifies an item that isn't explicitly linked to a subcategory, the system generates a **virtual leaf node**\[cite: 62\]. \[cite\_start\]If this node receives more than 5 uses inside a bimonthly cycle, it automatically promotes to a permanent subcategory within the master options index\[cite: 11, 62\].
3. **Purge Schedules:** Transaction log records older than 730 days compress into an off-thread historical baseline summary object. \[cite\_start\]This maintains sub-10ms performance profiles on IndexedDB queries, regardless of how many records are accumulated over the years\[cite: 66, 85\].