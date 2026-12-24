Since you are using AI Studio's Vibe Coding tool (which typically generates React/Node.js/Next.js code), you need libraries that play well with modern JavaScript/TypeScript stacks.

Based on the V11.4.6 Architecture we just designed, here are the best libraries to implement your rules.

1. Schema & Form Validation (The "Hard Blocks")

Use these to enforce Category A (Biological Constraints) and Category E (Duplicates) rules.

\* Zod (Highly Recommended)

\* Why: It is the industry standard for TypeScript. It allows you to define a "schema" for your data (e.g., "Age must be > 15 months") and automatically validates it before saving. It works perfectly with AI code generators.

\* Use Case: Preventing "Male" animals from having "Calving" records; ensuring "Milk Sold" is not negative.

\* Example Rule: z.number().min(0, "Milk sold cannot be negative")

\* React Hook Form

\* Why: It handles the UI side of validation (showing red error messages under fields) without slowing down the app. It integrates seamlessly with Zod.

\* Use Case: The "Sold-First" Milk Entry form where you need to check math (Sold + Home + Calf != 0) instantly.

2. Date & Time Logic (The "Chronology")

Use these for Category B (Date Logic) rules like Gestation periods and Withdrawal windows.

\* date-fns

\* Why: It is lightweight and powerful. It handles the complex math of dairy farming easily.

\* Use Case: Calculating "Expected Calving Date" (AI Date + 280 days); checking if an AI record is within the "12-24 hour" optimal window.

\* Example Rule: addDays(aiDate, 280)

3. Business Logic & Complex Rules (The "Brain")

Use these for Category C (Status Conflicts) and complex workflows.

\* XState (State Machines)

\* Why: Dairy farming is a state machine. A cow goes from Heifer \\rightarrow Pregnant \\rightarrow Lactating \\rightarrow Dry. XState prevents illegal transitions (e.g., going from "Dry" to "Pregnant" without "Insemination").

\* Use Case: Enforcing the "Status Conflict" rules (e.g., "Cannot breed a pregnant cow").

\* JSON Rules Engine

\* Why: If you want to store your rules in the database (so you can change them without rewriting code), this is great.

\* Use Case: Managing the "Withdrawal Period" logic where different medicines have different day counts (e.g., "Ceftriaxone = 3 days", "Albendazole = 5 days").

Summary Recommendation for Your Stack

Since you are building Dairy Sathi V11.4.6:

\* For Forms: Use React Hook Form + Zod. It's the cleanest way to handle the "Milk Entry" and "Add Animal" screens.

\* For Dates: Use date-fns. It will save you headaches with the "15-day period" logic.

\* For Logic: Start with simple TypeScript functions for your business rules (e.g., isCowEligibleForBreeding(cow)). You likely don't need a heavy engine like XState yet; simple if/else logic inside Zod schemas is usually enough for V1.

Would you like me to generate a schema.ts file using Zod that implements the "Milk Record" validation rules we discussed?