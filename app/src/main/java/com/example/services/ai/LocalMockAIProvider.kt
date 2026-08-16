package com.example.services.ai

import com.example.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class LocalMockAIProvider : AIProvider {
    override val name: String = "Local Rule-Based AI Engine"

    override suspend fun isAvailable(): Boolean = true

    override fun capabilities(): AiCapabilities {
        return AiCapabilities(
            supportsStreaming = true,
            supportsFunctionCalling = false,
            supportsVision = false,
            supportsJsonOutput = true,
            contextWindowTokens = 32000,
            supportedTaskTypes = AiTaskType.values().toList()
        )
    }

    override suspend fun healthCheck(): ProviderHealth {
        return ProviderHealth(
            providerName = name,
            isAvailable = true,
            latencyMs = 5,
            message = "Always Available (Offline/Fallback Mode)"
        )
    }

    override suspend fun generate(request: AiRequest): com.example.data.models.AiResponse {
        val q = request.prompt.lowercase()
        val text = when {
            q.contains("search") || q.contains("cybersecurity") || q.contains("find") || q.contains("internship") -> {
                "🔍 UNIFIED SEARCH RESULTS (4 verified sources matched):\n\n" +
                        "1. 🛡️ QuickHeal Security Labs — Cybersecurity Analyst Intern\n" +
                        "   • Location: Pune (Hybrid) | Stipend: ₹15,000/Mo\n" +
                        "   • Source: QuickHeal University Relations Portal (VERIFIED • Live 10m ago)\n\n" +
                        "2. 🌸 Lila Poonawalla Foundation — Trust Grant for Women\n" +
                        "   • Benefit: ₹60,000/Yr + Skill Mentorship\n" +
                        "   • Source: LPF Official Trust Registry (VERIFIED • Recent)\n\n" +
                        "3. 💻 Persistent Systems — Junior Python & API Trainee\n" +
                        "   • Location: Pune (Hybrid) | Stipend: ₹12,500/Mo\n" +
                        "   • Source: Persistent Kiran Internship Portal (VERIFIED • Today)\n\n" +
                        "4. 🎓 COEP Tech University — B.Tech Cybersecurity & Networking\n" +
                        "   • Duration: 4 Years | Degree: B.Tech\n" +
                        "   • Source: COEP Admissions Portal (VERIFIED • Live)"
            }
            q.contains("today") || q.contains("attention") || q.contains("do now") -> {
                "🔴 URGENT ACTIONS FOR TODAY (13 Aug 2026):\n" +
                        "1. SPPU Semester II B.Sc CS Practical Exam Timetable (Submit Seat Choice by 25 Aug)\n" +
                        "2. MahaDBT Aadhaar Bank Seeding Verification (Ensure NPCI mapping to prevent grant delay)\n" +
                        "3. AWS Cloud Practitioner Student Voucher (Apply by 22 Aug for 100% discount)\n\n" +
                        "Source: Verified SPPU Exam Cell & MahaDBT Portal"
            }
            q.contains("deadline") || q.contains("due") -> {
                "⏰ UPCOMING DEADLINES THIS WEEK:\n" +
                        "• 15 Aug: Dr. Panjabrao Deshmukh Hostel Grant Phase II\n" +
                        "• 22 Aug: AWS Student Cloud Certification Registration\n" +
                        "• 25 Aug: Maharashtra Cybersecurity Innovation Hackathon 2026\n" +
                        "• 30 Aug: CM Youth Skill Fellowship (₹10,000/mo stipend)\n\n" +
                        "All deadlines cross-verified with Maharashtra Education Data Registry."
            }
            q.contains("improvement") || q.contains("profile") -> {
                "🎓 RECOMMENDED PROFILE IMPROVEMENTS:\n" +
                        "1. Upload Income Verification Certificate (< ₹2.5 Lakhs) -> Unlocks 3 EWS schemes\n" +
                        "2. Add 2 technical skills (e.g., Docker, SQL) -> Boosts internship match fit by +15%\n" +
                        "3. Confirm Semester 2 enrolment details -> Enables automatic college notice filtering"
            }
            q.contains("scholarship") || q.contains("ebc") || q.contains("mahadbt") -> {
                "Based on Maharashtra Student Connect criteria, top schemes matching your category include:\n" +
                        "1. Rajarshi Chhatrapati Shahu Maharaj EBC Scheme (50% tuition waiver for EWS/General <8L income)\n" +
                        "2. Dr. Panjabrao Deshmukh Hostel Allowance (Up to ₹30,000/yr for hostelites)\n" +
                        "3. Post-Matric Scholarship for SC/ST/OBC\n" +
                        "Check the Scholarships tab to verify required documents!"
            }
            q.contains("college") || q.contains("pune") || q.contains("mumbai") -> {
                "Top recommended institutions in Maharashtra:\n" +
                        "• COEP Technological University, Pune (NAAC A++, NIRF #73)\n" +
                        "• Fergusson College, Pune (Autonomous, NAAC A+)\n" +
                        "• VJTI Mumbai (Govt. Aided Autonomous)\n" +
                        "Use the College Explorer screen to run side-by-side comparisons!"
            }
            q.contains("skill") || q.contains("career") || q.contains("course") -> {
                "Recommended free skill learning pathways:\n" +
                        "1. Linux Administration & Networking (NPTEL / SWAYAM)\n" +
                        "2. Python for Cybersecurity Operations\n" +
                        "3. AWS Cloud Foundations (Free Student Tier)\n" +
                        "Explore the Skills & Career screen for certification roadmaps."
            }
            q.contains("job") || q.contains("earn") || q.contains("opportunity") -> {
                "Local Earn & Learn opportunities:\n" +
                        "• Library Assistant @ College Library (₹6,500 - ₹9,000/month)\n" +
                        "• Computer Lab Assistant (₹8,000 - ₹11,000/month)\n" +
                        "• Junior Web Developer Intern (Remote/Hybrid, ₹12,000/month)\n" +
                        "Apply directly in the Earn & Learn section!"
            }
            else -> {
                "Maharashtra Student Connect Assistant: I have processed your query regarding '${request.prompt}'. " +
                        "You qualify for local state higher education schemes and career guidance. Check out the navigation tabs for detailed matches!"
            }
        }

        return com.example.data.models.AiResponse(
            text = text,
            providerName = name,
            modelName = "offline-rule-v1",
            isFallback = true,
            taskType = request.taskType
        )
    }

    override suspend fun stream(request: AiRequest): Flow<AiStreamEvent> = flow {
        val resp = generate(request)
        val words = resp.text.split(" ")
        for (chunk in words.chunked(3)) {
            emit(AiStreamEvent.Token(chunk.joinToString(" ") + " "))
            kotlinx.coroutines.delay(15)
        }
        emit(AiStreamEvent.Completed(resp))
    }.flowOn(Dispatchers.IO)
}

