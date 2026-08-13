package com.example.data.repository

import com.example.data.models.EligibilityResult
import com.example.data.models.MockData
import com.example.data.models.Scholarship
import com.example.data.models.ScholarshipEligibilityEngine
import com.example.data.models.StudentProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ScholarshipRepository {
    private val _scholarships = MutableStateFlow<List<Scholarship>>(MockData.scholarshipsList)
    val scholarships: StateFlow<List<Scholarship>> = _scholarships.asStateFlow()

    fun evaluateEligibility(scholarship: Scholarship, profile: StudentProfile): EligibilityResult {
        return ScholarshipEligibilityEngine.evaluate(scholarship, profile)
    }

    fun getScholarshipById(id: String): Scholarship? {
        return _scholarships.value.find { it.id == id }
    }
}
