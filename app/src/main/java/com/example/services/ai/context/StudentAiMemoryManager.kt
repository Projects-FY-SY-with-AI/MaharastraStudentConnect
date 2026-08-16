package com.example.services.ai.context

import com.example.data.local.daos.AiMemoryDao
import com.example.data.local.entities.AiMemoryEntity
import com.example.data.models.StudentAiMemoryItem
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class StudentAiMemoryManager(
    private val memoryDao: AiMemoryDao? = null
) {
    private val memoryStore = ConcurrentHashMap<String, MutableList<StudentAiMemoryItem>>()
    private var isPersonalizationEnabled: Boolean = true

    init {
        // Seed initial non-sensitive student memories
        val defaultMemories = mutableListOf(
            StudentAiMemoryItem(
                id = "mem_1",
                studentId = "stu_12345",
                category = "CAREER_INTEREST",
                key = "primary_career_goal",
                value = "Cybersecurity Analyst & SOC Operations",
                userVisibleSummary = "Interested in entry-level cybersecurity roles in Maharashtra",
                consented = true
            ),
            StudentAiMemoryItem(
                id = "mem_2",
                studentId = "stu_12345",
                category = "LOCATION_PREFERENCE",
                key = "preferred_districts",
                value = "Pune, Mumbai, Remote",
                userVisibleSummary = "Prefers internships in Pune, Mumbai, or Remote",
                consented = true
            ),
            StudentAiMemoryItem(
                id = "mem_3",
                studentId = "stu_12345",
                category = "SCHOLARSHIP_PREFERENCE",
                key = "merit_based_focus",
                value = "EBC & Merit Schemes",
                userVisibleSummary = "Tracking government tuition waivers and private trust grants",
                consented = true
            )
        )
        memoryStore["stu_12345"] = defaultMemories
    }

    fun getMemories(studentId: String): List<StudentAiMemoryItem> {
        if (!isPersonalizationEnabled) return emptyList()
        return memoryStore[studentId] ?: emptyList()
    }

    fun addOrUpdateMemory(item: StudentAiMemoryItem) {
        val list = memoryStore.computeIfAbsent(item.studentId) { mutableListOf() }
        list.removeAll { it.id == item.id || it.key == item.key }
        list.add(item)
    }

    fun deleteMemory(studentId: String, memoryId: String) {
        memoryStore[studentId]?.removeAll { it.id == memoryId }
    }

    fun clearAllMemories(studentId: String) {
        memoryStore[studentId]?.clear()
    }

    suspend fun remember(studentId: String, key: String, value: String, category: String, confidence: Float = 0.9f) {
        val item = StudentAiMemoryItem(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            category = category,
            key = key,
            value = value,
            userVisibleSummary = "$key: $value",
            consented = true
        )
        addOrUpdateMemory(item)
        memoryDao?.insertMemoryItem(
            AiMemoryEntity(
                id = item.id,
                studentId = studentId,
                category = category,
                memoryKey = key,
                memoryValue = value,
                summary = item.userVisibleSummary,
                confidence = confidence,
                isConsented = true,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    fun setPersonalizationEnabled(enabled: Boolean) {
        isPersonalizationEnabled = enabled
    }

    fun isPersonalizationEnabled(): Boolean = isPersonalizationEnabled
}
