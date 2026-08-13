package com.example.services.ai

import com.example.data.models.StudentAcademicContext
import com.example.data.models.StudentNotice

class NoticeSummaryService(
    private val aiGatewayService: AIGatewayService = AIGatewayService()
) {
    suspend fun summarizeNotice(
        notice: StudentNotice,
        context: StudentAcademicContext
    ): Result<String> {
        return try {
            val studentContextStr = """
                Student Academic Profile:
                - College: ${context.collegeName}
                - University: ${context.universityName ?: "Maharashtra University"}
                - Course: ${context.courseName}
                - Semester: Semester ${context.semester} (${context.academicYear})
            """.trimIndent()

            val prompt = """
                Summarize the following official education notice for the student.
                STRICT RULE: Do NOT invent, assume, or alter any dates, deadlines, policy details, or eligibility criteria. Extract facts ONLY from the notice text.

                Notice Title: ${notice.title}
                Category: ${notice.category.name}
                Source: ${notice.sourceInfo.sourceName} (${notice.sourceInfo.sourceUrl})
                Published Date: ${notice.publishedAt ?: "Not specified"}
                Official Deadline: ${notice.deadline ?: "No deadline specified"}
                Official Notice Details: ${notice.description ?: "No description provided."}

                Provide a structured response formatted clearly with these bullet points:
                1. 📌 **What Happened**: (Concise 1-2 sentence overview)
                2. ✅ **Action Required**: (What the student must do next)
                3. ⏰ **Important Dates**: (Extract exact dates/deadlines mentioned above)
                4. 🎓 **Relevance to You**: (Why this notice matters for a ${context.courseName} student at ${context.collegeName})
            """.trimIndent()

            val response = aiGatewayService.processQuery(
                prompt = prompt,
                studentContext = studentContextStr
            )

            Result.success(response.text)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
