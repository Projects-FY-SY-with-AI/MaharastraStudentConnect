# Security & Privacy Policy — Maharashtra Student Connect (MSC)

## 1. Zero Direct API Key Exposure
- **No Hardcoded Secrets**: Production API keys (Gemini, Supabase, Google OAuth) MUST NEVER be hardcoded into Kotlin source code or committed to Git repositories.
- **BuildConfig Injections**: All external API keys are injected via `BuildConfig` using `.env` environment variables at compile time.
- **Backend AI Proxy**: Client calls pass through server-side gateway abstractions or serverless proxies where applicable to prevent APK decompilation key leakage.

## 2. Privacy-Aware Student Profile Data
- **Public vs. Private Segmentation**: Public student listings (e.g. Earn & Learn postings) expose ONLY name, district, course, and public skills. Sensitive data (Family Income Tier, Category, Domicile verification status, Domicile certificate numbers) is NEVER exposed publicly or sent in unencrypted AI payloads.
- **Minimal AI Context Transmission**: AI Assistant queries send anonymized course, district, and category tags to Mitra AI for scholarship matching without transmitting personal identification parameters (such as phone numbers or email addresses).

## 3. Data Integrity & Verification Standards
- **Trust Badges**: All scholarships, colleges, and job opportunities display explicit verification trust badges (`VERIFIED` 🟢, `NEEDS_VERIFICATION` 🟡, `COMMUNITY_REPORTED` 🔵).
- **No False Claims**: The scholarship eligibility engine uses deterministic rules to output "Likely Eligible" or "Insufficient Information", directing students to official government portals (MahaDBT) for final verification.
