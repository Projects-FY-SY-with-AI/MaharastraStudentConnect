package com.example.data.repository

import com.example.data.models.StudentAcademicContext
import com.example.data.models.StudentContextAggregator
import com.example.data.models.StudentProfile
import com.example.data.models.StudentUnifiedContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StudentContextRepository(
    private val studentRepository: StudentRepository = StudentRepository(),
    private val activityRepository: StudentActivityRepository = StudentActivityRepository()
) {

    private val _unifiedContext = MutableStateFlow<StudentUnifiedContext>(
        StudentContextAggregator.aggregate(
            profile = studentRepository.studentProfile.value,
            academicContext = StudentAcademicContext(),
            signals = activityRepository.preferenceSignals.value
        )
    )
    val unifiedContext: StateFlow<StudentUnifiedContext> = _unifiedContext.asStateFlow()

    fun updateAcademicContext(academicContext: StudentAcademicContext) {
        _unifiedContext.value = StudentContextAggregator.aggregate(
            profile = studentRepository.studentProfile.value,
            academicContext = academicContext,
            signals = activityRepository.preferenceSignals.value
        )
    }

    fun refreshContext() {
        _unifiedContext.value = StudentContextAggregator.aggregate(
            profile = studentRepository.studentProfile.value,
            academicContext = StudentAcademicContext(),
            signals = activityRepository.preferenceSignals.value
        )
    }
}
