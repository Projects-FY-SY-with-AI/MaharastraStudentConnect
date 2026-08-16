package com.example.services.ai.routing

import com.example.data.models.AiTaskType

class AiTaskClassifier {

    fun classify(prompt: String): AiTaskType {
        val q = prompt.lowercase().trim()

        return when {
            // Safety & moderation checks
            q.contains("scam") || q.contains("fraud") || q.contains("fake job") || q.contains("ask for money") || q.contains("pay fee") || q.contains("registration deposit") -> {
                AiTaskType.SAFETY_MODERATION
            }

            // Multi-opportunity comparison
            q.contains("compare") || q.contains("which is better") || q.contains("versus") || q.contains(" vs ") || q.contains("difference between") -> {
                AiTaskType.MULTI_OPPORTUNITY_COMPARISON
            }

            // Complex roadmap & reasoning
            q.contains("action plan") || q.contains("roadmap") || q.contains("6-month") || q.contains("30 day") || q.contains("how should i prepare") || q.contains("career strategy") -> {
                AiTaskType.COMPLEX_REASONING
            }

            // Scholarship & Eligibility
            q.contains("scholarship") || q.contains("mahadbt") || q.contains("ebc") || q.contains("freeship") || q.contains("hostel allowance") || q.contains("tuition waiver") -> {
                if (q.contains("why am i not") || q.contains("eligible") || q.contains("criteria") || q.contains("qualify")) {
                    AiTaskType.ELIGIBILITY_REASONING
                } else {
                    AiTaskType.SCHOLARSHIP_MATCHING
                }
            }

            // Job & Internship matching
            q.contains("internship") || q.contains("job") || q.contains("stipend") || q.contains("hiring") || q.contains("open to work") || q.contains("earn and learn") -> {
                AiTaskType.JOB_MATCHING
            }

            // Skill Gap Analysis
            q.contains("skill gap") || q.contains("what skills am i missing") || q.contains("which skill should i learn") || q.contains("missing for") || q.contains("taxonomy") -> {
                AiTaskType.SKILL_GAP_ANALYSIS
            }

            // Career Guidance
            q.contains("career") || q.contains("become a") || q.contains("job prospects") || q.contains("target role") || q.contains("scope of") -> {
                AiTaskType.CAREER_GUIDANCE
            }

            // College Guidance
            q.contains("college") || q.contains("university") || q.contains("admission") || q.contains("naac") || q.contains("cutoff") || q.contains("hostel in pune") -> {
                AiTaskType.COLLEGE_GUIDANCE
            }

            // Deadlines
            q.contains("deadline") || q.contains("due date") || q.contains("last date") || q.contains("calendar") || q.contains("schedule collision") -> {
                AiTaskType.DEADLINE_ANALYSIS
            }

            // Documents
            q.contains("document") || q.contains("certificate") || q.contains("domicile") || q.contains("income cert") || q.contains("caste validity") -> {
                AiTaskType.DOCUMENT_EXPLANATION
            }

            // Resume
            q.contains("resume") || q.contains("cv") || q.contains("profile summary") -> {
                AiTaskType.RESUME_ANALYSIS
            }

            // Notices
            q.contains("notice") || q.contains("circular") || q.contains("timetable") || q.contains("exam schedule") -> {
                AiTaskType.NOTICE_SUMMARIZATION
            }

            // Classification / extraction / search queries
            q.startsWith("search") || q.startsWith("find") || q.startsWith("filter") || q.length < 25 -> {
                AiTaskType.FAST_CHAT
            }

            // General Mitra chat
            else -> AiTaskType.FAST_CHAT
        }
    }
}
