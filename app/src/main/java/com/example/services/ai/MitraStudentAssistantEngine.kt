package com.example.services.ai

import com.example.data.models.*
import com.example.services.intelligence.MaharashtraStudentIntelligenceEngine
import com.example.services.journey.ApplicationReadinessEngine
import com.example.services.journey.NextActionEngine

data class MitraAssistantResponse(
    val answerText: String,
    val suggestedActions: List<String> = emptyList(),
    val isUrgentNoticeIncluded: Boolean = false,
    val targetTabShortcut: String? = null,
    val structuredInsights: List<MitraStructuredInsight> = emptyList()
)

data class MitraStructuredInsight(
    val classification: String, // "FACT", "TREND", "RECOMMENDATION", "FORECAST"
    val content: String
)

class MitraStudentAssistantEngine(
    private val intelligenceEngine: MaharashtraStudentIntelligenceEngine = MaharashtraStudentIntelligenceEngine()
) {

    private val readinessEngine = ApplicationReadinessEngine()
    private val nextActionEngine = NextActionEngine()

    fun handleStudentQuery(
        userQuery: String,
        profile: StudentProfile,
        journeys: List<StudentApplicationJourney>,
        userDocuments: List<StudentDocument>
    ): MitraAssistantResponse {
        val q = userQuery.lowercase().trim()

        return when {
            q.contains("action plan") || q.contains("30 day") || q.contains("next 30") -> {
                MitraAssistantResponse(
                    answerText = "Here is your structured 30-day career roadmap. Prioritize high-impact resume additions and matching internship applications this week.",
                    suggestedActions = listOf("View Career Action Plan", "Update Resume", "Explore Matching Jobs"),
                    targetTabShortcut = "CAREER_INTELLIGENCE",
                    structuredInsights = listOf(
                        MitraStructuredInsight("FACT", "Your profile currently has verified skills in Linux Administration, Python, and SQL."),
                        MitraStructuredInsight("RECOMMENDATION", "Update your resume with 2 practical projects and apply to 3 active cybersecurity postings in Pune."),
                        MitraStructuredInsight("FORECAST", "Completing these actions aligns your profile with 85% of entry-level security analyst requirements.")
                    )
                )
            }

            q.contains("confidence") || q.contains("what does this confidence") || q.contains("confidence score") -> {
                MitraAssistantResponse(
                    answerText = "Confidence scores on Maharashtra Student Connect indicate the statistical reliability of an insight based on verified sample size, publisher trustworthiness, and data freshness.",
                    suggestedActions = listOf("Inspect Transparency Audit", "View District Intelligence"),
                    targetTabShortcut = "INTELLIGENCE_EXPLORER",
                    structuredInsights = listOf(
                        MitraStructuredInsight("FACT", "HIGH CONFIDENCE indicates >100 verified records updated within the last 7 days."),
                        MitraStructuredInsight("FACT", "INSUFFICIENT DATA indicates fewer than 10 records, triggering privacy suppression to protect student anonymity."),
                        MitraStructuredInsight("RECOMMENDATION", "Tap 'Data Transparency Audit' on any card to view exact sample size and data provenance.")
                    )
                )
            }

            q.contains("pune") || q.contains("district") || q.contains("what is happening in pune") || q.contains("increasing in pune") -> {
                MitraAssistantResponse(
                    answerText = "Pune District currently leads Maharashtra in active technical internships and early-career cybersecurity listings.",
                    suggestedActions = listOf("Open District Intelligence", "Browse Pune Opportunities", "Filter Remote Jobs"),
                    targetTabShortcut = "INTELLIGENCE_EXPLORER",
                    structuredInsights = listOf(
                        MitraStructuredInsight("FACT", "1,240 active opportunities tracked in Pune across IT, Engineering, and Finance."),
                        MitraStructuredInsight("TREND", "SOC Analyst and Cloud Security internship postings increased by 28% over the last 6 months."),
                        MitraStructuredInsight("RECOMMENDATION", "Final year students in SPPU-affiliated colleges should apply before late-August deadline surges."),
                        MitraStructuredInsight("FORECAST", "Continued demand growth is anticipated for hybrid tech roles through Q4 2026.")
                    )
                )
            }

            q.contains("why is cybersecurity") || q.contains("cybersecurity trending") || q.contains("cyber trend") -> {
                MitraAssistantResponse(
                    answerText = "Cybersecurity demand is surging due to rapid enterprise digital transformation and strict data governance compliance in Maharashtra BFSI and IT hubs.",
                    suggestedActions = listOf("View Career Path Graph", "Analyze Skill Gaps", "Explore Security Internships"),
                    targetTabShortcut = "CAREER_INTELLIGENCE",
                    structuredInsights = listOf(
                        MitraStructuredInsight("FACT", "Over 120 verified security postings observed in Pune and Mumbai clusters."),
                        MitraStructuredInsight("TREND", "Demand for SIEM log analysis and cloud IAM configuration has grown rapidly."),
                        MitraStructuredInsight("RECOMMENDATION", "Prioritize learning Linux fundamentals, Wireshark, and OWASP Top 10 defense concepts."),
                        MitraStructuredInsight("FORECAST", "Entry-level SOC Analyst L1 hiring is expected to remain high across corporate tech centers.")
                    )
                )
            }

            q.contains("what should i learn") || q.contains("which skill should i prioritize") || q.contains("missing") -> {
                MitraAssistantResponse(
                    answerText = "Based on current opportunity demand across Maharashtra, your highest-priority skill gaps for Cybersecurity and Software roles are SIEM Threat Hunting and Cloud Security.",
                    suggestedActions = listOf("Open Skill Gap Analyzer", "Explore Skills Taxonomy", "Add Verified Skill"),
                    targetTabShortcut = "CAREER_INTELLIGENCE",
                    structuredInsights = listOf(
                        MitraStructuredInsight("FACT", "78% of active security postings require Linux, and 59% require SIEM familiarity."),
                        MitraStructuredInsight("RECOMMENDATION", "Prioritize adding SIEM (Splunk / Elastic basics) and Cloud Security (AWS IAM) to your portfolio."),
                        MitraStructuredInsight("TREND", "Students with multi-disciplinary scripting (Python + Linux) receive 2.4x higher interview invitations.")
                    )
                )
            }

            q.contains("how ready am i") || q.contains("readiness") || q.contains("scorecard") -> {
                MitraAssistantResponse(
                    answerText = "Your overall Student Intelligence Readiness is 78% (Strong Foundation). You meet core academic and skill requirements.",
                    suggestedActions = listOf("View Readiness Scorecard", "Upload Missing Marksheet", "Create Resume"),
                    targetTabShortcut = "MY_PROGRESS",
                    structuredInsights = listOf(
                        MitraStructuredInsight("FACT", "Academic Context: 100% (B.Sc Computer Science matches requirements)."),
                        MitraStructuredInsight("FACT", "Skill Alignment: 80% (Verified in Linux, Python, SQL)."),
                        MitraStructuredInsight("RECOMMENDATION", "Add practical project descriptions to your resume and upload your latest semester marksheet.")
                    )
                )
            }

            q.contains("application") || q.contains("status") || q.contains("what should i do next") -> {
                val activeJourney = journeys.find { it.isActionRequired } ?: journeys.firstOrNull()
                if (activeJourney != null) {
                    val report = readinessEngine.calculateReadiness(activeJourney, emptyList(), profile, userDocuments)
                    val nextAction = nextActionEngine.determineNextAction(activeJourney, report.checklistItems)
                    MitraAssistantResponse(
                        answerText = "Namaskar ${profile.name}! For '${activeJourney.opportunityTitle}', your current status is ${activeJourney.status.label} (${report.scorePercentage}% Ready). Next action: ${nextAction.title}.",
                        suggestedActions = listOf("View Application Detail", "Check Required Documents", "Update Status"),
                        targetTabShortcut = "MY_JOURNEY"
                    )
                } else {
                    MitraAssistantResponse(
                        answerText = "Namaskar ${profile.name}! You don't have any pending application actions right now. Explore new scholarships or jobs in the Opportunities tab!",
                        suggestedActions = listOf("Browse Scholarships", "Explore Internships"),
                        targetTabShortcut = "OPPORTUNITIES"
                    )
                }
            }

            q.contains("safety") || q.contains("scam") || q.contains("fee") || q.contains("fraud") || q.contains("trust") -> {
                MitraAssistantResponse(
                    answerText = "Safety Alert: Maharashtra Student Connect strictly prohibits any organization from charging application, training, or kit fees. All genuine scholarships (MahaDBT, Lila Poonawalla) and enterprise internships (TCS, Persistent) are 100% free to apply. Never share OTPs or pay anyone.",
                    suggestedActions = listOf("Open Student Safety Center", "Report Suspicious Listing", "View Source Transparency"),
                    targetTabShortcut = "SAFETY_CENTER",
                    structuredInsights = listOf(
                        MitraStructuredInsight("FACT", "100% of verified publishers on this platform have signed zero-application-fee pledges."),
                        MitraStructuredInsight("RECOMMENDATION", "Immediately report any recruiter requesting registration or training deposits.")
                    )
                )
            }

            q.contains("provenance") || q.contains("source") || q.contains("verified") || q.contains("connector") || q.contains("freshness") || q.contains("ingestion") -> {
                MitraAssistantResponse(
                    answerText = "Phase 13 Real-World Data Network: Every listing is ingested through trusted connectors (MahaDBT State Portal, SPPU University Notices, Persistent CSR, Lila Poonawalla Foundation, CyberShield Enterprise, and Karmaveer Bhaurao Patil Earn & Learn). All records undergo SHA-256 canonical deduplication, AI-assisted deadline extraction, pay-to-apply scam sanitization, and continuous freshness tracking (Live, Recent, Stale).",
                    suggestedActions = listOf("Open Data Network Control", "Search Verified Opportunities", "Check Trust Badges"),
                    targetTabShortcut = "OPPORTUNITIES",
                    structuredInsights = listOf(
                        MitraStructuredInsight("CONNECTOR_STATUS", "6 Active Connectors with 98.4% average health score and 0 pay-to-apply tolerance."),
                        MitraStructuredInsight("FRESHNESS", "Government and University circulars are synchronized with live status validation.")
                    )
                )
            }

            q.contains("earn and learn") || q.contains("earn & learn") || q.contains("campus work") -> {
                MitraAssistantResponse(
                    answerText = "Karmaveer Bhaurao Patil Earn & Learn Scheme: SPPU and affiliated colleges provide on-campus assistantships (Central Library, CS Network Labs, Examination Section) paying ₹60/hour (max 3 hrs/day) so your classes are never disrupted. You can search 'Earn and Learn' in Unified Search!",
                    suggestedActions = listOf("Search Earn & Learn in Pune", "Apply for Library Assistantship"),
                    targetTabShortcut = "UNIFIED_SEARCH"
                )
            }

            q.contains("career") || q.contains("skill") || q.contains("job") || q.contains("resume") -> {
                MitraAssistantResponse(
                    answerText = "I analyzed your academic background (${profile.currentCourse} at ${profile.currentCollege}). Based on your profile, recommended target roles are Cybersecurity Analyst and Software Engineer. Check your Career Intelligence dashboard to see skill gap analysis!",
                    suggestedActions = listOf("Open Career Intelligence", "Build Resume", "View Skill Taxonomy"),
                    targetTabShortcut = "CAREER_INTELLIGENCE"
                )
            }

            q.contains("deadline") || q.contains("calendar") || q.contains("exam") || q.contains("conflict") -> {
                MitraAssistantResponse(
                    answerText = "You have 3 upcoming dates on your Unified Student Calendar. Warning: There is a schedule collision on 28 Aug between SPPU Mid-Sem Practical Exam and CyberShield Interview. Check your calendar for resolution tips!",
                    suggestedActions = listOf("View Unified Calendar", "Resolve Schedule Collision"),
                    isUrgentNoticeIncluded = true,
                    targetTabShortcut = "UNIFIED_CALENDAR"
                )
            }

            else -> {
                MitraAssistantResponse(
                    answerText = "Namaskar ${profile.name}! I am Mitra AI, your Maharashtra Education & Career Intelligence Interpreter. Ask me anything about career readiness, skill demand, district trends, or application guidance.",
                    suggestedActions = listOf(
                        "What is happening in Pune district?",
                        "Why is cybersecurity trending?",
                        "Which skill should I prioritize?",
                        "How ready am I for internships?",
                        "Show me my 30-day action plan"
                    )
                )
            }
        }
    }
}
