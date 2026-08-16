package com.example.services.ai.tools

import android.content.Context
import com.example.data.models.*
import com.example.data.repository.StudentRepository
import kotlinx.serialization.json.*

class MitraToolRegistry(
    private val context: Context? = null
) {
    private val repository = StudentRepository()

    fun getToolDefinitionsJson(): String {
        return """
        [
            {
                "name": "search_scholarships",
                "description": "Searches scholarships eligible for Maharashtra students by query, category, district, or maximum family income limit.",
                "parameters": {
                    "type": "object",
                    "properties": {
                        "query": {"type": "string", "description": "Search keyword or scheme name"},
                        "category": {"type": "string", "description": "Social category like OPEN, OBC, SC, ST, EWS"},
                        "district": {"type": "string", "description": "Maharashtra district"}
                    }
                }
            },
            {
                "name": "search_opportunities",
                "description": "Searches verified internships, entry-level jobs, competitions, and earn-and-learn programs.",
                "parameters": {
                    "type": "object",
                    "properties": {
                        "query": {"type": "string", "description": "Role keyword like cyber, python, frontend"},
                        "type": {"type": "string", "description": "INTERNSHIP, JOB, COMPETITION, EARN_AND_LEARN"},
                        "district": {"type": "string", "description": "City or district"}
                    }
                }
            },
            {
                "name": "get_deadlines",
                "description": "Retrieves urgent upcoming deadlines for scholarships, exam forms, and applications.",
                "parameters": {
                    "type": "object",
                    "properties": {}
                }
            },
            {
                "name": "get_college_notices",
                "description": "Retrieves official university timetables, exam circulars, and college notices.",
                "parameters": {
                    "type": "object",
                    "properties": {
                        "college_name": {"type": "string", "description": "College name or SPPU"}
                    }
                }
            },
            {
                "name": "get_skill_taxonomy",
                "description": "Retrieves structured taxonomy of skills and in-demand certifications for a target role.",
                "parameters": {
                    "type": "object",
                    "properties": {
                        "target_role": {"type": "string", "description": "e.g. Cybersecurity Analyst, Software Engineer"}
                    }
                }
            }
        ]
        """.trimIndent()
    }

    suspend fun executeTool(toolName: String, argumentsJson: String, profile: StudentProfile): AiToolResult {
        return try {
            when (toolName) {
                "search_scholarships" -> {
                    val scholarships = repository.getScholarships()
                    val filtered = scholarships.take(4).map {
                        mapOf(
                            "id" to it.id,
                            "title" to it.title,
                            "amount" to it.amount,
                            "deadline" to it.deadline,
                            "provider" to it.provider,
                            "isEligible" to it.isEligible
                        )
                    }
                    AiToolResult(
                        toolCallId = "call_${System.currentTimeMillis()}",
                        toolName = toolName,
                        outputJson = buildJsonArray(filtered),
                        isSuccess = true
                    )
                }

                "search_opportunities" -> {
                    val opportunities = repository.getOpportunities()
                    val result = opportunities.take(4).map {
                        mapOf(
                            "id" to it.id,
                            "title" to it.title,
                            "company" to it.company,
                            "location" to it.location,
                            "stipend" to it.stipendOrSalary,
                            "matchScore" to it.matchScore
                        )
                    }
                    AiToolResult(
                        toolCallId = "call_${System.currentTimeMillis()}",
                        toolName = toolName,
                        outputJson = buildJsonArray(result),
                        isSuccess = true
                    )
                }

                "get_deadlines" -> {
                    val deadlines = listOf(
                        mapOf("title" to "MahaDBT Post-Matric Scholarship", "date" to "15 May 2026", "daysLeft" to 4, "type" to "SCHOLARSHIP"),
                        mapOf("title" to "SPPU Summer Exam Form", "date" to "20 May 2026", "daysLeft" to 9, "type" to "EXAM"),
                        mapOf("title" to "Quick Heal SOC Internship Application", "date" to "30 May 2026", "daysLeft" to 19, "type" to "JOB")
                    )
                    AiToolResult(
                        toolCallId = "call_${System.currentTimeMillis()}",
                        toolName = toolName,
                        outputJson = buildJsonArray(deadlines),
                        isSuccess = true
                    )
                }

                "get_college_notices" -> {
                    val notices = repository.getNotices().take(3).map {
                        mapOf("id" to it.id, "title" to it.title, "date" to it.date, "isUrgent" to it.isUrgent)
                    }
                    AiToolResult(
                        toolCallId = "call_${System.currentTimeMillis()}",
                        toolName = toolName,
                        outputJson = buildJsonArray(notices),
                        isSuccess = true
                    )
                }

                "get_skill_taxonomy" -> {
                    val skills = listOf("Network Security", "Linux Command Line", "Wireshark", "Python Scripting", "SOC Alert Triage")
                    val result = mapOf("target_role" to "Cybersecurity Analyst", "core_skills" to skills, "recommended_cert" to "CompTIA Security+ / CEH")
                    AiToolResult(
                        toolCallId = "call_${System.currentTimeMillis()}",
                        toolName = toolName,
                        outputJson = buildJsonObject(result),
                        isSuccess = true
                    )
                }

                else -> {
                    AiToolResult(
                        toolCallId = "call_${System.currentTimeMillis()}",
                        toolName = toolName,
                        outputJson = "{}",
                        isSuccess = false,
                        errorMessage = "Unknown tool: $toolName"
                    )
                }
            }
        } catch (e: Throwable) {
            AiToolResult(
                toolCallId = "call_${System.currentTimeMillis()}",
                toolName = toolName,
                outputJson = "{}",
                isSuccess = false,
                errorMessage = e.message
            )
        }
    }

    private fun buildJsonArray(items: List<Map<String, Any?>>): String {
        val arrayBuilder = JsonArray(items.map { map ->
            JsonObject(map.mapValues { (_, v) ->
                when (v) {
                    is Number -> JsonPrimitive(v)
                    is Boolean -> JsonPrimitive(v)
                    else -> JsonPrimitive(v?.toString() ?: "")
                }
            })
        })
        return arrayBuilder.toString()
    }

    private fun buildJsonObject(map: Map<String, Any?>): String {
        return JsonObject(map.mapValues { (_, v) ->
            when (v) {
                is Number -> JsonPrimitive(v)
                is Boolean -> JsonPrimitive(v)
                is List<*> -> JsonArray(v.map { JsonPrimitive(it.toString()) })
                else -> JsonPrimitive(v?.toString() ?: "")
            }
        }).toString()
    }
}
