package com.example.data.repository

import com.example.data.models.College
import com.example.data.models.MockData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CollegeRepository {
    private val _colleges = MutableStateFlow<List<College>>(MockData.collegesList)
    val colleges: StateFlow<List<College>> = _colleges.asStateFlow()

    fun getCollegeById(id: String): College? {
        return _colleges.value.find { it.id == id }
    }
}
