package com.example.data.repository

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class StudentRepository() {

    private val _studentProfile = MutableStateFlow(StudentProfile())
    val studentProfile: StateFlow<StudentProfile> = _studentProfile.asStateFlow()

    private val _scholarships = MutableStateFlow(MockData.scholarshipsList)
    val scholarships: StateFlow<List<Scholarship>> = _scholarships.asStateFlow()

    private val _colleges = MutableStateFlow(MockData.collegesList)
    val colleges: StateFlow<List<College>> = _colleges.asStateFlow()

    private val _opportunities = MutableStateFlow(MockData.opportunitiesList)
    val opportunities: StateFlow<List<Opportunity>> = _opportunities.asStateFlow()

    private val _skillsList = MutableStateFlow(MockData.skillsList)
    val skillsList: StateFlow<List<SkillItem>> = _skillsList.asStateFlow()

    fun getStudentProfile(): StudentProfile = _studentProfile.value
    fun getScholarships(): List<Scholarship> = _scholarships.value
    fun getColleges(): List<College> = _colleges.value
    fun getOpportunities(): List<Opportunity> = _opportunities.value
    fun getSkillCourses(): List<SkillItem> = _skillsList.value
    fun getDeadlines(): List<DeadlineItem> = _deadlines.value
    fun getNotifications(): List<NotificationItem> = _notifications.value
    fun getNotices(): List<NotificationItem> = _notifications.value

    private val _communityPosts = MutableStateFlow(MockData.communityPosts)
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()

    private val _deadlines = MutableStateFlow(MockData.deadlinesList)
    val deadlines: StateFlow<List<DeadlineItem>> = _deadlines.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _savedItemIds = MutableStateFlow<Set<String>>(emptySet())
    val savedItemIds: StateFlow<Set<String>> = _savedItemIds.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _selectedDistrict = MutableStateFlow("")
    val selectedDistrict: StateFlow<String> = _selectedDistrict.asStateFlow()

    private val _selectedTaluka = MutableStateFlow("")
    val selectedTaluka: StateFlow<String> = _selectedTaluka.asStateFlow()

    fun updateDistrictAndTaluka(district: String, taluka: String) {
        _selectedDistrict.value = district
        _selectedTaluka.value = taluka
        _studentProfile.update { current ->
            current.copy(district = district, taluka = taluka)
        }
    }

    fun updateProfile(updated: StudentProfile) {
        _studentProfile.value = updated
    }

    fun addQualification(qualification: Qualification) {
        _studentProfile.update { current ->
            current.copy(qualifications = current.qualifications + qualification)
        }
    }

    fun toggleSavedItem(id: String) {
        _savedItemIds.update { current ->
            if (current.contains(id)) current - id else current + id
        }
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun postOpportunity(newOpp: Opportunity) {
        _opportunities.update { listOf(newOpp) + it }
    }

    fun addCommunityPost(title: String, category: String, content: String) {
        val newPost = CommunityPost(
            id = "post_${System.currentTimeMillis()}",
            authorName = _studentProfile.value.name,
            authorRole = "${_studentProfile.value.currentCourse}, ${_studentProfile.value.currentCollege}",
            category = category,
            timeAgo = "Just now",
            title = title,
            content = content,
            upvotes = 1,
            commentsCount = 0,
            isUpvoted = true
        )
        _communityPosts.update { listOf(newPost) + it }
    }

    fun toggleUpvote(postId: String) {
        _communityPosts.update { list ->
            list.map { post ->
                if (post.id == postId) {
                    val nextIsUpvoted = !post.isUpvoted
                    val delta = if (nextIsUpvoted) 1 else -1
                    post.copy(upvotes = post.upvotes + delta, isUpvoted = nextIsUpvoted)
                } else post
            }
        }
    }

    fun toggleDeadlineReminder(id: String) {
        _deadlines.update { list ->
            list.map { item ->
                if (item.id == id) item.copy(isReminded = !item.isReminded) else item
            }
        }
    }

    fun markNotificationRead(id: String) {
        _notifications.update { list ->
            list.map { notif ->
                if (notif.id == id) notif.copy(isRead = true) else notif
            }
        }
    }

    fun markAllNotificationsRead() {
        _notifications.update { list ->
            list.map { it.copy(isRead = true) }
        }
    }

    companion object {
        val instance by lazy { StudentRepository() }
    }
}
