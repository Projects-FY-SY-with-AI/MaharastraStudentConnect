package com.example.data.models

data class SkillItem(
    val id: String,
    val title: String,
    val category: String, // Programming, Cybersecurity, AI, Data Science, Cloud Computing, Communication, English, Digital Marketing, AgTech, Entrepreneurship
    val level: String, // Beginner, Intermediate, Advanced
    val learningResources: List<String>,
    val recommendedCourses: List<String>,
    val relatedJobs: List<String>,
    val relatedCertifications: List<String>,
    val description: String
)

data class CareerPath(
    val id: String,
    val title: String,
    val overview: String,
    val requiredEducation: String,
    val requiredSkills: List<String>,
    val suggestedCertifications: List<String>,
    val typicalRoles: List<String>,
    val roadmapSteps: List<String>
)

data class CommunityPost(
    val id: String,
    val authorName: String,
    val authorRole: String,
    val category: String, // CS Students, Pune Opportunities, Scholarship Help, Exam Prep, AgTech
    val timeAgo: String,
    val title: String,
    val content: String,
    val upvotes: Int,
    val commentsCount: Int,
    var isUpvoted: Boolean = false
)

data class DeadlineItem(
    val id: String,
    val title: String,
    val category: String, // Scholarship, Opportunity, Course Admission, Exam
    val dateString: String,
    val urgencyState: String, // Closing Soon, This Week, This Month
    var isReminded: Boolean = false,
    val detailNotes: String
)
