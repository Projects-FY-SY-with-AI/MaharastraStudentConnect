package com.example.data.models

enum class NotificationFrequency {
    IMMEDIATE,
    DAILY_SUMMARY,
    WEEKLY_SUMMARY
}

data class ScholarshipNotificationSettings(
    val scholarshipMatches: Boolean = true,
    val newScholarshipsReleased: Boolean = true,
    val deadlineReminders: Boolean = true,
    val eligibilityRuleChanges: Boolean = true,
    val deadlineExtensions: Boolean = true
)

data class JobNotificationSettings(
    val newJobMatches: Boolean = true,
    val internshipMatches: Boolean = true,
    val localOpportunities: Boolean = true,
    val remoteOpportunities: Boolean = true,
    val applicationDeadlines: Boolean = true
)

data class CollegeNotificationSettings(
    val collegeOfficialNotices: Boolean = true,
    val examTimeTableNotices: Boolean = true,
    val departmentNotices: Boolean = true,
    val placementDrives: Boolean = true,
    val academicDeadlines: Boolean = true
)

data class CareerSkillNotificationSettings(
    val skillRecommendations: Boolean = true,
    val certificationAlerts: Boolean = true,
    val careerGuidance: Boolean = true,
    val hackathonsAndCompetitions: Boolean = true
)

data class SystemNotificationSettings(
    val accountSecurityAlerts: Boolean = true,
    val dataRefreshUpdates: Boolean = true,
    val weeklyStudentBriefing: Boolean = true
)

data class StudentNotificationPreferences(
    val masterNotificationsEnabled: Boolean = true,
    val frequency: NotificationFrequency = NotificationFrequency.IMMEDIATE,
    val quietHoursEnabled: Boolean = false,
    val quietHoursStart: String = "22:00",
    val quietHoursEnd: String = "07:00",
    val scholarshipSettings: ScholarshipNotificationSettings = ScholarshipNotificationSettings(),
    val jobSettings: JobNotificationSettings = JobNotificationSettings(),
    val collegeSettings: CollegeNotificationSettings = CollegeNotificationSettings(),
    val careerSkillSettings: CareerSkillNotificationSettings = CareerSkillNotificationSettings(),
    val systemSettings: SystemNotificationSettings = SystemNotificationSettings()
)
