### Dairy Sathi Native Android Translation Technical Implementation Plan

### Application Technical Specification Document

**Project Name:** Dairy Sathi Native Android Translation **Document Type:** AI Prompt Guided Implementation Plan Outline (Part 1 of 2) **Technical Status:** Production Ready Vibe Coding Specification **Architecture Baseline:** Native Android (MVVM, Jetpack Compose, Room, Hilt, Gemini API) \[1, 2\]

### PHASE 1: Vibe Coding Environment Initialization

**Step 1**→ Objective: Initialize Google AI Studio workspace for native Android generation. → Action: Inject the comprehensive PRD and Schema v3.2.0 context into the Google Antigravity Agent framework \[1\]. → Dependencies: Google AI Studio, PRD.md, Schema\_v3.2.0. → Output: Context-aware AI sandbox workspace. → Blocks: Baseline project scaffolding.

**Step 2**→ Objective: Define Compose UI design tokens. → Action: Prompt the agent to parse Tailwind CSS tokens into Jetpack Compose Material 3 schema configurations \[3\]. → Dependencies: DESIGN\_SYSTEM.md, Jetpack Compose Material 3. → Output: Native Compose Theme instructions. → Blocks: UI layer component generation.

**Step 3**→ Objective: Establish Android Clean Architecture boundaries. → Action: Prompt the agent to map existing PWA domains into native presentation, data, and domain execution layers \[4\]. → Dependencies: Vibe Coding Architectural Prompt. → Output: Layered native directory execution plan. → Blocks: Gradle module setups.

**Step 4**→ Objective: Configure the baseline Android Studio project container. → Action: Generate the root `build.gradle.kts` configuration utilizing AI Studio export functions \[5\]. → Dependencies: Android Studio Hedgehog or newer. → Output: Empty native Android project shell. → Blocks: Core dependency injections.

**Step 5**→ Objective: Map PWA web dependencies to Native Android SDKs. → Action: Translate Dexie.js requirements to Room SQLite and Workbox configurations to Android WorkManager \[6\]. → Dependencies: Agent Translation Matrix. → Output: Native dependency mapping registry. → Blocks: Native SDK integrations.

**Step 6**→ Objective: Validate the Cloud Compilation Gate. → Action: Execute initial dry compilation workflows inside the AI Studio cloud-hosted emulator \[7\]. → Dependencies: Cloud Build Daemon. → Output: Verified cloud execution shell. → Blocks: Core application development.

### PHASE 2: Core Dependencies & Gradle Configuration

**Step 7**→ Objective: Configure Gradle Version Catalogs. → Action: Define Android SDK versions (Min 26, Target 35) and library versions centrally in `libs.versions.toml` \[8\]. → Dependencies: Gradle 8.0+. → Output: Centralized dependency versioning scheme. → Blocks: External library imports.

**Step 8**→ Objective: Implement Hilt Dependency Injection framework. → Action: Add Dagger-Hilt plugins to build files and annotate the core `Application` class \[2\]. → Dependencies: `com.google.dagger:hilt-android`. → Output: Initialized dependency injection graph. → Blocks: Module wiring and ViewModel injection.

**Step 9**→ Objective: Configure the Jetpack Compose Compiler. → Action: Enable Compose feature flags and configure compiler parameters within `build.gradle.kts`. → Dependencies: `androidx.compose.compiler`. → Output: Jetpack Compose compilation readiness. → Blocks: Presentation layer implementation.

**Step 10**→ Objective: Integrate Room Database dependencies. → Action: Add Room KSP compiler and Kotlin Coroutines support libraries \[2\]. → Dependencies: `androidx.room:room-compiler`, KSP. → Output: Object-Relational Mapping (ORM) capabilities. → Blocks: Local database and DAO creations.

**Step 11**→ Objective: Integrate remote network and AI interaction libraries. → Action: Incorporate Retrofit, OkHttp, and Google Generative AI SDK dependencies \[2\]. → Dependencies: `com.squareup.retrofit2:retrofit`, `com.google.ai.client.generativeai`. → Output: Remote network and AI pipeline readiness. → Blocks: Cloud connectivity operations.

**Step 12**→ Objective: Configure Firebase Native SDKs. → Action: Integrate Firebase Auth, Firestore, and Storage native plugins via Google Services \[9\]. → Dependencies: `com.google.gms.google-services`. → Output: Established cloud backend connection logic. → Blocks: Cloud synchronization flows.

### PHASE 3: Base Architecture & DI Wiring

**Step 13**→ Objective: Set up Hilt Core Modules. → Action: Create `AppModule.kt` to handle Singleton instantiations across the native environment. → Dependencies: Dagger-Hilt. → Output: Global dependency provider configuration. → Blocks: Repository and DAO injection.

**Step 14**→ Objective: Set up Network Module injection. → Action: Create `NetworkModule.kt` exposing customized Retrofit and OkHttp clients. → Dependencies: Retrofit, OkHttp3. → Output: Injected HTTP client structures. → Blocks: Remote data fetching.

**Step 15**→ Objective: Establish Kotlin Coroutines Dispatcher injection. → Action: Inject explicit `Dispatchers.IO` and `Dispatchers.Main` channels for asynchronous thread safety. → Dependencies: `kotlinx.coroutines`. → Output: Centralized thread management utilities. → Blocks: Asynchronous database and network processing.

**Step 16**→ Objective: Define native time handling utilities. → Action: Implement `java.time` wrappers to permanently replace external web-based date libraries \[6\]. → Dependencies: `java.time` (JSR-310). → Output: Native Kotlin time formatter functions. → Blocks: Timestamp synchronization logic.

**Step 17**→ Objective: Define State Machine Interfaces. → Action: Convert legacy PWA visual graph configurations into Kotlin Sealed Classes for exhaustive state representation \[6\]. → Dependencies: Kotlin Sealed Interfaces. → Output: Immutable presentation state definitions. → Blocks: ViewModel business logic execution.

**Step 18**→ Objective: Initialize Jetpack DataStore parameters. → Action: Replace browser `localStorage` mappings with Jetpack DataStore preferences configurations. → Dependencies: `androidx.datastore:datastore-preferences`. → Output: Type-safe asynchronous settings storage. → Blocks: User session persistence.

### PHASE 4: Material 3 Design System Porting

**Step 19**→ Objective: Define Jetpack Compose Color Palette. → Action: Port Tailwind Sunlight and Night Vision color tokens into native Compose `Color.kt` properties \[10\]. → Dependencies: Compose Material 3 ColorScheme. → Output: Adaptive Compose color scheme objects. → Blocks: Application theme configurations.

**Step 20**→ Objective: Define Jetpack Compose Typography. → Action: Port font stacks into `Typography.kt` ensuring native support for complex Gujarati conjunct text structures \[11\]. → Dependencies: Compose Text Typography. → Output: Standardized native text styling objects. → Blocks: Global text rendering logic.

**Step 21**→ Objective: Define Jetpack Compose Shape and Spacing boundaries. → Action: Create `Dimens.kt` to explicitly enforce the critical 60dp vertical touch target accessibility standard \[3\]. → Dependencies: Compose UI Dp. → Output: Centralized padding and sizing dimension references. → Blocks: UI component layout definitions.

**Step 22**→ Objective: Create Base Theme Composable. → Action: Implement the `DairySathiTheme` composable wrapper linking colors, typography, and shapes. → Dependencies: Compose Foundation. → Output: Global dynamic application theme. → Blocks: Individual screen UI developments.

**Step 23**→ Objective: Build Base Button Components. → Action: Implement reusable Composable buttons guaranteeing the 60dp standard sizing. → Dependencies: Compose Material 3 Button. → Output: Shared Primary and Secondary native buttons. → Blocks: Form submission interface components.

**Step 24**→ Objective: Build Input Components. → Action: Implement responsive text fields supporting dynamic `KeyboardOptions` and localized error states. → Dependencies: Compose TextField. → Output: Reusable native input structures. → Blocks: Data entry form generation.

### PHASE 5: Room Database Core Initialization

**Step 25**→ Objective: Create core Database Instance. → Action: Define `AppDatabase.kt` extending `RoomDatabase` to act as the primary local data authority \[2\]. → Dependencies: Room Database Framework. → Output: Local SQLite database container. → Blocks: Entity table implementations.

**Step 26**→ Objective: Inject Database Instance. → Action: Provide the `AppDatabase` singleton scope within `DatabaseModule.kt`. → Dependencies: Dagger-Hilt, Room. → Output: Globally injectable database instance. → Blocks: Data Access Object (DAO) access.

**Step 27**→ Objective: Configure Room Type Converters. → Action: Create serializable converters handling Lists, complex JSON strings, and UUID mappings natively. → Dependencies: Kotlinx.Serialization / Gson. → Output: Registered Room TypeConverters. → Blocks: Complex nested entity creations.

**Step 28**→ Objective: Setup local Schema Export mechanisms. → Action: Enable `room.schemaLocation` inside the build configuration to track schema JSON files natively. → Dependencies: Room KSP Compiler. → Output: Version-controlled database schema tracking. → Blocks: Room database migration paths.

**Step 29**→ Objective: Define Sync Queue Entity parameters. → Action: Create the `SyncQueueEntity` to persistently track all offline transactional mutations for the Last-Write-Wins protocol \[3\]. → Dependencies: Room `@Entity`. → Output: Local transactional buffer table. → Blocks: Background synchronization logic.

**Step 30**→ Objective: Implement Sync Queue DAO. → Action: Create `SyncQueueDao` featuring targeted insert, delete, and read flow queries. → Dependencies: Room `@Dao`. → Output: Operational sync queue access controls. → Blocks: WorkManager sync integration.

### PHASE 6: Room Entities - Animal Master System

**Step 31**→ Objective: Define Animal Master Entity. → Action: Create `AnimalEntity` natively mapping the required fields from schema version v3.2.0 \[12\]. → Dependencies: Room `@Entity`. → Output: SQLite animal registry table. → Blocks: Core herd management operations.

**Step 32**→ Objective: Add Entity Relational Constraints. → Action: Define native parent and offspring foreign key restraints directly inside `AnimalEntity`. → Dependencies: Room `@ForeignKey`. → Output: Database-level relational integrity enforcement. → Blocks: Lineage tracking calculations.

**Step 33**→ Objective: Apply Dual-Timestamp Fields. → Action: Append strict `user_recorded_at` and `server_normalized_at` tracking parameters to the entity \[13\]. → Dependencies: java.time.Instant. → Output: Baseline metadata for multi-device conflict resolution. → Blocks: Cloud synchronization engine.

**Step 34**→ Objective: Create Animal Data Access Object. → Action: Write `AnimalDao` utilizing Kotlin Flow-based reactive queries and transactional database locks. → Dependencies: Kotlin Coroutines Flow. → Output: Reactive local database read/write queries. → Blocks: Animal repository abstractions.

**Step 35**→ Objective: Write Complex DAO Relational Joins. → Action: Implement `getAnimalWithLineage` utilizing native relation mappings to retrieve deep entity models. → Dependencies: Room `@Relation`. → Output: Advanced nested read operations. → Blocks: Detailed progressive profile rendering.

**Step 36**→ Objective: Register and Inject Animal DAO. → Action: Add `AnimalDao` access to `AppDatabase` and inject it through the existing Hilt DI module. → Dependencies: Dagger-Hilt. → Output: Injectable, fully-wired DAO class. → Blocks: Domain layer implementation.

### PHASE 7: Room Entities - Breeding & Health Modules

**Step 37**→ Objective: Define Reproductive Entities. → Action: Create explicit `HeatEntity`, `AIEntity`, and `CalvingEntity` definitions mapping to the v3.2.0 blueprint \[14\]. → Dependencies: Room `@Entity`. → Output: Dedicated reproductive cycle tables. → Blocks: Breeding workflow module.

**Step 38**→ Objective: Define Clinical Entities. → Action: Create explicit `HealthEntity`, `VaccinationEntity`, and `DewormingEntity` definitions tracking compliance parameters. → Dependencies: Room `@Entity`. → Output: Dedicated medical intervention tables. → Blocks: Health workflow module.

**Step 39**→ Objective: Establish Strict Foreign Key Referencing. → Action: Bind all breeding and health entities directly back to the active `animal_id` constraints. → Dependencies: Room `@Index` and Foreign Keys. → Output: Strict cascade deletion policies. → Blocks: Orphaned data prevention.

**Step 40**→ Objective: Create Breeding Data Access Object. → Action: Implement reactive flow queries specifically handling sequential lifecycle operations. → Dependencies: Room `@Dao`. → Output: Encapsulated breeding database logic. → Blocks: Breeding Repository definitions.

**Step 41**→ Objective: Create Health Data Access Object. → Action: Implement specific logic targeting health compliance and withdrawal lock status queries. → Dependencies: Room `@Dao`. → Output: Encapsulated clinical database logic. → Blocks: Health Repository definitions.

**Step 42**→ Objective: Inject Reproductive and Clinical DAOs. → Action: Route newly generated DAO interfaces through the Hilt `DatabaseModule`. → Dependencies: Dagger-Hilt. → Output: Application-wide wired access endpoints. → Blocks: Service logic layer implementation.

### PHASE 8: Room Entities - Finance & Milk Production

**Step 43**→ Objective: Define Normalized Milk Record Entity. → Action: Create `MilkRecordEntity` capturing distinct fields to enforce the Sold-First allocation parameters. → Dependencies: Room `@Entity`. → Output: Local production tracking table. → Blocks: Daily milk yield calculations.

**Step 44**→ Objective: Define Financial Transaction Entity. → Action: Create `TransactionEntity` equipped with hierarchical category limitations. → Dependencies: Room `@Entity`. → Output: Native double-entry offline ledger table. → Blocks: Financial operations tracking.

**Step 45**→ Objective: Define Automation Alert Entity. → Action: Create `AlertEntity` natively tracking the 14 core alert types alongside deferred snooze states \[14\]. → Dependencies: Room `@Entity`. → Output: Local automated notification mapping table. → Blocks: Proactive alert engine.

**Step 46**→ Objective: Create Financial Data Access Object. → Action: Write native SQLite summation and aggregation scripts executing the Profit Per Animal calculations locally. → Dependencies: SQLite `SUM()`. → Output: High-performance analytical financial queries. → Blocks: Financial visual dashboard generation.

**Step 47**→ Objective: Create Milk Production DAO. → Action: Write specific queries extracting both daily tracking and bi-monthly aggregate milk data points. → Dependencies: Room `@Dao`. → Output: Encapsulated milk access logic. → Blocks: Production metric reporting.

**Step 48**→ Objective: Wire Finance and Production DAOs. → Action: Expose the finalized DAOs directly into the global Hilt dependency injection graph. → Dependencies: Dagger-Hilt. → Output: Complete operational data layer configuration. → Blocks: Final data presentation.

### PHASE 9: FTS5 Search Index Implementation

**Step 49**→ Objective: Set up FTS5 Virtual Table. → Action: Create the `SearchIndexEntity` mapped explicitly utilizing the specialized FTS5 structural extension \[3\]. → Dependencies: Room `@Fts5`. → Output: Virtual text-indexing database table. → Blocks: Sub-50ms offline search execution.

**Step 50**→ Objective: Map Animal Strings to Search Engine. → Action: Bind database trigger hooks directly connecting modifications in `AnimalEntity` to populate the FTS5 tracking indices. → Dependencies: SQLite Triggers. → Output: Real-time background query indexing. → Blocks: Instant query resolving.

**Step 51**→ Objective: Support Cross-Script Phonetic Interactions. → Action: Implement native Kotlin transliteration logic processing English keystrokes into matching Gujarati data strings \[3\]. → Dependencies: Kotlin string manipulators. → Output: Native phonetic bridging utility. → Blocks: Intuitive localized search fields.

**Step 52**→ Objective: Create FTS5 Search DAO. → Action: Write specialized `MATCH` queries designed specifically for full-text virtual table execution. → Dependencies: SQLite `MATCH` operations. → Output: Rapid text lookup DAO interface. → Blocks: Universal search user interfaces.

**Step 53**→ Objective: Validate Native Search Speed Profiles. → Action: Use AI Studio prompts to inject testing frameworks confirming search speeds perform under the 50ms performance threshold. → Dependencies: JUnit validation. → Output: Mathematically validated local search performance. → Blocks: Final production optimizations.

**Step 54**→ Objective: Expose Native Search DAO. → Action: Add the FTS5 configuration provider directly into the Hilt dependency scope. → Dependencies: Dagger-Hilt. → Output: Application-wide search indexing service. → Blocks: Compose search overlays.

### PHASE 10: Remote Network Layer Setup (Retrofit & Firebase)

**Step 55**→ Objective: Define Firebase Endpoint Abstractions. → Action: Construct Retrofit interfaces establishing the bridge payload schemas required for Firebase REST interactions. → Dependencies: Retrofit2 Interface definitions. → Output: Strongly-typed API interface mappings. → Blocks: Executable remote network calls.

**Step 56**→ Objective: Implement Native Firebase SDK Adapters. → Action: Wrap raw Firestore SDK calls inside asynchronous Kotlin suspend functions for coroutine safety. → Dependencies: `com.google.firebase:firebase-firestore`. → Output: Main-thread safe cloud mutation operations. → Blocks: Continuous background synchronization loops.

**Step 57**→ Objective: Configure Network Traffic Interceptors. → Action: Inject OkHttp interceptors responsible for injecting authentication bearer tokens and tracking outgoing log events. → Dependencies: OkHttp3 Logging Interceptor. → Output: Secure, auditable HTTP pathways. → Blocks: Secured cloud transmission operations.

**Step 58**→ Objective: Define Remote Data Transfer Objects (DTOs). → Action: Generate immutable Kotlin Data Classes matching the strict JSON payload shapes expected by the cloud schema. → Dependencies: Kotlinx.Serialization. → Output: Payload type safety mechanisms. → Blocks: Error-free parsing mappings.

**Step 59**→ Objective: Create Entity DTO Mappers. → Action: Implement bidirectional Kotlin extension functions morphing local Room entities to DTO configurations and vice versa. → Dependencies: Kotlin Extension Functions. → Output: Segregated architectural layer mappings. → Blocks: Centralized repository logic.

**Step 60**→ Objective: Provide Global Network Dependency Modules. 配置 → Action: Inject configured Retrofit and Firestore client instances directly into the designated Hilt module. → Dependencies: Dagger-Hilt. → Output: Remote execution components ready for consumption. → Blocks: Domain remote operations.

### PHASE 11: DataStore Preferences Configuration

**Step 61**→ Objective: Create the DataStore Preferences Container. → Action: Initialize `preferencesDataStore` mapping to handle complex user settings autonomously on background threads. → Dependencies: Jetpack DataStore Preferences. → Output: Asynchronous persistent key-value configuration. → Blocks: Local User Interface state themes.

**Step 62**→ Objective: Define Type-Safe Setting Keys. → Action: Map specific `preferencesKey` properties covering Theme selection, Linguistic configurations, and JWT status constraints. → Dependencies: DataStore Keys. → Output: Memory-safe preferences routing. → Blocks: User specific custom logic.

**Step 63**→ Objective: Construct the Core Preferences Repository. → Action: Expose internal DataStore properties strictly via read-only reactive Kotlin Flows and specific write suspending methods. → Dependencies: Kotlin Coroutines Flow. → Output: Reactive application settings streams. → Blocks: Live UI configurations.

**Step 64**→ Objective: Wire DataStore within Dependency Graph. → Action: Distribute the configured DataStore repository through the Hilt module definitions. → Dependencies: Dagger-Hilt. → Output: Injectable user setting objects. → Blocks: Auth session tracking validation.

**Step 65**→ Objective: Implement Native i18n Localization Controllers. → Action: Build localization managers observing DataStore Language state streams mapping directly to native `strings.xml` targets. → Dependencies: Android Localization Resources. → Output: On-the-fly language switching architecture. → Blocks: Gujarati / Hindi localized screen compositions.

**Step 66**→ Objective: Implement Dynamic Application Theme State. → Action: Build theme monitoring layers tracking Sunlight and Night Vision operational states via DataStore flows. → Dependencies: Compose Runtime State. → Output: Reactive dynamic styling states. → Blocks: Adaptive visual compositions.

### PHASE 12: Repository Layer - Core Data (Animals)

**Step 67**→ Objective: Define Animal Repository Implementation Contracts. → Action: Construct an abstract `AnimalRepository` interface defining strict clean architecture CRUD patterns. → Dependencies: Clean Architecture Contract Interfaces. → Output: Highly decoupled business layer contracts. → Blocks: Specific data implementations.

**Step 68**→ Objective: Implement Offline-First Read Methodology. → Action: Inside `AnimalRepositoryImpl`, mandate returning reactive `Flow