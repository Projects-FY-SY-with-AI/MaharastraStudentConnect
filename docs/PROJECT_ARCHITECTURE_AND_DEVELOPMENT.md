# MSC — Project Architecture & Full Development History (Phases 1–20)

```
========================================================================================
           MAHARASHTRA STUDENT CONNECT (MSC) — TECHNICAL SPECIFICATION REPORT
========================================================================================
Author & Lead Architect: Rohan Salunke (rohansalunke0365@gmail.com)
Methodology: AI-Assisted Architecture & Engineering ("Vibe Coding")
Release Milestone: Phase 20 Production Showcase Finalization
Target Platform: Android (Kotlin / Jetpack Compose / Material Design 3 / Room / Supabase)
========================================================================================
```

---

## 1. Project Background & Vision

**MSC (Maharashtra Student Connect)** was created to resolve the fragmented, noisy, and inequitable digital experience faced by higher education students across Maharashtra's 36 districts.

Prior to MSC, students had to navigate dozens of uncoordinated websites to discover MahaDBT state scholarships, university circulars (SPPU, Mumbai University, DBATU), verified technical internships, college cutoff statistics, and verified campus recruitments. This fragmented ecosystem created high vulnerability to recruitment fraud, missed scholarship application windows, and regional opportunity gaps between metropolitan cities (Pune/Mumbai) and rural districts (Gadchiroli, Nandurbar, Beed, Yavatmal).

MSC addresses this by establishing **One Sovereign Profile** that unifies verified educational data, deterministic state scholarship calculation, cryptographic document consent vaults, multi-provider AI career guidance, and source-attributed opportunity feeds.

---

## 2. Complete Phase 1 to Phase 20 Development Evolution

### Phase 1: Core Foundation & Domain Model
- Engineered baseline domain models for Maharashtra students: `StudentProfile`, `Scholarship`, `College`, `Opportunity`, `District`, `AdministrativeDivision`.
- Structured the 36 districts into 6 administrative zones (Pune, Konkan, Nashik, Chhatrapati Sambhajinagar, Amravati, Nagpur).
- Established the initial Jetpack Compose presentation layer with Material 3 styling.

### Phase 2: MahaDBT Deterministic Scholarship Matching
- Designed the deterministic rule engine evaluating state criteria:
  - Rajarshi Chhatrapati Shahu Maharaj Shikshan Shulkh Shishyavrutti Yojna (EBC / Open 50% tuition waiver).
  - Post-Matric SC/ST/OBC/VJNT Freeship & Scholarship schemes.
  - Dr. Panjabrao Deshmukh Hostel Maintenance Allowance.
  - Cummins Fellowship for Women Engineers and Tata Endowments.
- Integrated annual income threshold filters (e.g., ₹2.5 LPA, ₹8.0 LPA) and reservation category constraints.

### Phase 3: Maharashtra College Hub & Course Directory
- Cataloged 3,000+ colleges across engineering, pharmacy, polytechnic, arts, science, and commerce.
- Added university affiliations (Savitribai Phule Pune University, University of Mumbai, Dr. Babasaheb Ambedkar Technological University, BATU, RTMNU).
- Embedded NIRF ratings, NAAC grades, intake capacities, and historic MHT-CET/JEE cutoffs.

### Phase 4: Opportunity Network & Earn & Learn Feed
- Created structured feeds for full-time jobs, graduate trainee roles, industrial internships, and government apprenticeships.
- Implemented dedicated support for state-sponsored "Earn & Learn" schemes for college campuses.
- Added bookmarking, category filtering, and direct application tracking.

### Phase 5: Mitra AI Copilot (Initial Prototype)
- Built the initial Gemini-powered conversational assistant ("Mitra AI").
- Grounded prompts with Maharashtra academic nomenclature, Marathi/English bilingual support, and domicile context.

### Phase 6: Document Vault & Encrypted Storage
- Implemented secure local document storage for 10th/12th marksheets, caste certificates, non-creamy layer certificates, income certificates, and resumes.
- Structured document verification statuses (Pending, Verified, Needs Re-upload).

### Phase 7: Unified Deadlines & Notification Service
- Added real-time tracking for scholarship deadlines, exam registration dates, and job applications.
- Integrated Android `WorkManager` for background alarm scheduling and status updates.

### Phase 8: Offline-First Architecture & SQLite Room Cache
- Built the Room local persistence layer for offline operation in low-connectivity rural zones.
- Designed `OfflineRepository` with delta sync caches and network retry queues.

### Phase 9: Academic Profile & Backlog Tracker
- Developed detailed academic trackers: 10th percentage, 12th/Diploma score, semester-by-semester CGPA graph, active backlogs, and cleared credits.
- Built dynamic PDF-ready Resume Generator pulling from profile skills, projects, and marks.

### Phase 10: Verified Organization Network & Publisher Workspace
- Added enterprise role switching (`STUDENT` vs. `ORGANIZATION`).
- Built Organization Publisher Workspace for HR teams to post verified job listings, review applicant pools, and manage team permissions.

### Phase 11: Trust, Safety & Anti-Fraud Engine
- Developed zero-tolerance anti-fraud heuristics:
  - Flagging job listings requesting registration fees or deposits.
  - Corporate email domain verification (e.g., `@tatatechnologies.com`, `@cummins.com`).
  - Physical office address verification within MIDC / Maharashtra SEZs.
  - Verified Trust Badges and student reporting workflows.

### Phase 12: Multi-Provider AI Fallback Router
- Built enterprise-grade AI resilience:
  - **Tier 1:** Google Gemini 2.5 Pro / Flash.
  - **Tier 2:** NVIDIA NIM (Nemotron / Llama-3-70B).
  - **Tier 3:** OpenRouter (DeepSeek / Qwen).
  - **Tier 4:** Deterministic Local Pattern Matcher (Regex & Keyword Dictionary).
- Handled API quotas, network timeouts, and zero-connectivity fallbacks seamlessly.

### Phase 13: Sovereign Privacy & Consent Framework
- Implemented user-controlled data sharing:
  - Fine-grained scope selection (Name, Email, Phone, Marksheets, Complete Academic Record, Resume).
  - Time-bounded expiration (7 days, 14 days, 30 days, 90 days).
  - One-tap grant revocation and cryptographic audit logging.

### Phase 14: Career Intelligence & Market Analytics
- Built market demand heatmaps across Pune Hinjewadi IT Park, Mumbai BKC, Aurangabad Auto Cluster, and Nagpur MIHAN.
- Added Target Role Skill Gap analyzer mapping student skills against industry requirements.

### Phase 15: Performance, Data Saver & Platform Telemetry
- Implemented adaptive data saver mode:
  - Image compression and thumbnail caching.
  - SQLite database page compaction.
  - Circuit breakers for unstable 2G/3G connections in remote areas.
  - Real-time platform latency and uptime vitals dashboard.

### Phase 16: Account Security & Passkeys
- Created session manager tracking active device IDs, IP geolocation, and login timestamps.
- Added biometric authentication gates (Fingerprint / Face Unlock) for sensitive document vault access.

### Phase 17: Modern Material 3 Design System Overhaul
- Upgraded the design system to strict Material 3 guidelines:
  - 8dp grid spacing system (`AppSpacing`).
  - Structured typography hierarchy (`AppTypographyTokens`).
  - High-contrast OLED dark palette with Saffron accents.

### Phase 18: Supabase Cloud Database & Row Level Security (RLS)
- Designed production PostgreSQL database schema with strict multi-tenant Row Level Security:
  - `students`, `scholarships`, `colleges`, `opportunities`, `organizations`, `applications`, `user_consents`, `audit_logs`.
- Enforced cryptographic tenant isolation where students can only read/write their own profiles and granted scopes.

### Phase 19: Authentication Hardening & Google Sign-In
- Integrated Jetpack Credential Manager for Google Sign-In.
- Built email OTP verification and credential state management.

### Phase 20: Production Finalization, Real Data & Showcase Readiness (FINAL)
- **Zero-Mock Audit:** Completely removed all placeholder demo data ("Aarav Deshmukh", "Rohan" demo profile, hardcoded mock strings). Real users authenticate and start with clean real state.
- **Appearance & Personalization Engine:** Created 7 custom theme presets (Maharashtra Blue, Royal Purple, Growth Green, Sunrise Orange, Crimson Red, Teal, Midnight), Dark/Light/System toggles, dynamic Material You, and accessibility controls.
- **About MSC & Creator Hub:** Transparent AI-assisted engineering attribution, Rohan Salunke profile, contact information, and project architecture summaries.
- **UI Overflow & Polish Fixes:** Sanitized bottom navigation, sidebar drawer layout, header bars, and responsive typography across all screen sizes.
- **Comprehensive Documentation:** Created `README.md` and this technical architecture reference.

---

## 3. High-Level Technical Architecture

```
┌───────────────────────────────────────────────────────────────────────────────────┐
│                                PRESENTATION LAYER                                 │
│  ┌─────────────────────────────────────────────────────────────────────────────┐  │
│  │ NavigationTab Router (Overview | Discover | Opps | Journey | More)          │  │
│  └─────────────────────────────────────────────────────────────────────────────┘  │
│   │                                                                               │
│   ├──> MainAppScreen (Scaffold, TopBar, BottomBar, Drawer, FAB)                   │
│   ├──> AppearanceScreen (Live Preview, 7 Palettes, Font Scaling, Dark/Light)       │
│   ├──> AboutMscScreen (Attribution, Creator Profile, Capabilities, Contact)        │
│   ├──> OpportunitiesScreen & UnifiedSearchDialog                                   │
│   └──> MitraAiDialog (Multi-Provider Chat Interface)                              │
└───────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
┌───────────────────────────────────────────────────────────────────────────────────┐
│                               BUSINESS LOGIC & STATE                              │
│  ┌─────────────────────────┐  ┌─────────────────────────┐  ┌───────────────────┐  │
│  │ ThemeManager            │  │ StudentRepository       │  │ OrganizationRepo  │  │
│  │ - StateFlow<Prefs>      │  │ - Flow<StudentProfile>  │  │ - Flow<OrgData>   │  │
│  │ - SharedPreferences     │  │ - Room SQLite           │  │ - Supabase Client │  │
│  └─────────────────────────┘  └─────────────────────────┘  └───────────────────┘  │
└───────────────────────────────────────────────────────────────────────────────────┘
                                          │
                                          ▼
┌───────────────────────────────────────────────────────────────────────────────────┐
│                               INTELLIGENCE & DATA                                 │
│  ┌─────────────────────────┐  ┌─────────────────────────┐  ┌───────────────────┐  │
│  │ AiProviderRouter        │  │ RealWorldConnectors     │  │ SecurityRepository│  │
│  │ - Gemini 2.5 Flash      │  │ - MahaDBT Connector     │  │ - Consent Vault   │  │
│  │ - NVIDIA NIM            │  │ - SPPU Placement Feed   │  │ - SOC Audit Logs  │  │
│  │ - OpenRouter            │  │ - Employer Direct Feeds │  │ - Session Manager │  │
│  └─────────────────────────┘  └─────────────────────────┘  └───────────────────┘  │
└───────────────────────────────────────────────────────────────────────────────────┘
```

---

## 4. Theme & Personalization System

The Appearance System in `com.example.ui.theme` is designed around dynamic reactivity and zero performance penalty:

1. **`UserAppearancePreferences`**: Holds user configuration:
   - `themeMode`: `LIGHT`, `DARK`, `FOLLOW_SYSTEM`
   - `selectedColorTheme`: 7 presets (Maharashtra Blue, Royal Purple, Growth Green, Sunrise Orange, Crimson Red, Teal, Midnight)
   - `useDynamicColors`: Material You dynamic wallpaper palette on Android 12+ (API 31+)
   - `fontScalePreference`: `SMALL` (0.85x), `DEFAULT` (1.0x), `LARGE` (1.15x), `EXTRA_LARGE` (1.3x)
   - `reduceMotion`: Disables non-essential animated transitions
   - `compactMode`: Adjusts `AppSpacing` tokens to compact dimensions for high data density

2. **`ThemeManager`**: Singleton holding a `StateFlow<UserAppearancePreferences>` backed by private Android `SharedPreferences`.

3. **`ThemePresets`**: Full Material 3 `ColorScheme` definitions for both Light and Dark modes for all 7 palettes.

---

## 5. Security, Sovereignty & Compliance Model

- **Row Level Security (RLS):** All Supabase PostgreSQL tables enforce user-specific ownership via `auth.uid() = user_id`.
- **Consent Tokens:** Time-bounded, purpose-specific grants generated when a student applies for an opportunity or shares their profile with a verified institution.
- **Audit Trails:** Immutable logging of all access grants, revocations, credential updates, and document views.
- **Biometric Integration:** Android BiometricPrompt security for unlocking credential credentials and sensitive marksheet vaults.

---

## 6. Project Attribution & Development Methodology Statement

```
========================================================================================
                              DEVELOPER ATTRIBUTION NOTICE
========================================================================================
Project: MSC — Maharashtra Student Connect
Creator & Lead Architect: Rohan Salunke
Contact Email: rohansalunke0365@gmail.com
GitHub: https://github.com/rohansalunke0365
LinkedIn: https://linkedin.com/in/rohansalunke

Development Methodology:
This application was engineered using an AI-assisted and AI-driven development methodology.
Rohan Salunke formulated the complete system architecture, domain taxonomy, business
logic, security parameters, opportunity verification pipelines, and testing guidelines.
Advanced AI coding tools and Gemini models were leveraged to accelerate iterative code
synthesis, refactoring, performance profiling, UI generation, and documentation.

All generated code was reviewed, validated, and finalized under strict software engineering
standards across 20 development phases.
========================================================================================
```
