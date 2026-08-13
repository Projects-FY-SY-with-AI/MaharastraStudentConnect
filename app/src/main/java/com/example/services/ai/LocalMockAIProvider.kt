package com.example.services.ai

class LocalMockAIProvider : AIProvider {
    override val name: String = "Local Rule-Based AI Engine"

    override suspend fun isAvailable(): Boolean = true

    override suspend fun generateResponse(request: AIRequest): AIResponse {
        val q = request.prompt.lowercase()
        val text = when {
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

        return AIResponse(
            text = text,
            providerName = name,
            isFallback = true
        )
    }
}
