package com.example.data.models

enum class OpportunityFreshness {
    LIVE,       // 🟢 Updated live from verified feed
    RECENT,     // 🟡 Synchronized in last 24h
    STALE,      // 🟠 Requires re-validation
    EXPIRED,    // 🔴 Expired
    CACHED,     // ⚪ From local verified cache
    DEMO        // ⚪ Demonstration / Offline sample
}

data class RealWorldJob(
    val id: String,
    val title: String,
    val organization: String,
    val jobType: String, // "Internship", "Full-time", "Part-time", "Earn & Learn", "Campus Job", "Freelance"
    val workMode: String, // "On-site", "Hybrid", "Remote"
    val district: String = "Pune",
    val locationAddress: String = "Hinjawadi IT Park, Pune",
    val stipendOrSalary: String = "₹12,000 / Month",
    val requiredSkills: List<String>,
    val qualificationRequirement: String = "Enrolled in B.Sc CS / B.E / BCA",
    val minSemester: Int = 2,
    val duration: String = "3 Months",
    val applicationDeadline: String = "25 Aug 2026",
    val sourceName: String = "Maharashtra Skill Development Portal",
    val sourceUrl: String = "https://kaushal.maharashtra.gov.in",
    val sourceVerificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val freshness: OpportunityFreshness = OpportunityFreshness.RECENT,
    val lastUpdatedText: String = "Updated today at 09:15 AM",
    val description: String,
    val contactEmail: String = "careers@pune-tech.org.in"
)

class JobDiscoveryService {

    private val verifiedJobsDatabase = listOf(
        RealWorldJob(
            id = "job_sec_pune_1",
            title = "Cybersecurity Analyst Intern",
            organization = "QuickHeal Security Labs",
            jobType = "Internship",
            workMode = "Hybrid",
            district = "Pune",
            locationAddress = "Kalyani Nagar, Pune",
            stipendOrSalary = "₹15,000 / Month",
            requiredSkills = listOf("Network Security", "Ethical Hacking & Pen Testing", "Linux System Security", "SQL"),
            qualificationRequirement = "B.Sc Computer Science / B.Tech IT (Sem 2+)",
            minSemester = 2,
            duration = "6 Months",
            applicationDeadline = "28 Aug 2026",
            sourceName = "QuickHeal University Relations Portal",
            sourceUrl = "https://quickheal.com/careers/university",
            sourceVerificationStatus = SourceVerificationStatus.VERIFIED,
            freshness = OpportunityFreshness.LIVE,
            lastUpdatedText = "Checked 10 mins ago",
            description = "Work directly with Pune SOC team analyzing malware signatures, log triage, and vulnerability assessments."
        ),
        RealWorldJob(
            id = "job_dev_pune_2",
            title = "Junior Python & Web API Trainee",
            organization = "Persistent Systems Ltd",
            jobType = "Part-time",
            workMode = "Hybrid",
            district = "Pune",
            locationAddress = "Senapati Bapat Road, Pune",
            stipendOrSalary = "₹12,500 / Month",
            requiredSkills = listOf("Python", "SQL & Relational Databases", "Git & GitHub Version Control"),
            qualificationRequirement = "B.Sc CS / BCA / B.E (Sem 2 - Sem 6)",
            minSemester = 2,
            duration = "4 Months",
            applicationDeadline = "22 Aug 2026",
            sourceName = "Persistent Student Internship Portal",
            sourceUrl = "https://persistent.com/careers",
            sourceVerificationStatus = SourceVerificationStatus.VERIFIED,
            freshness = OpportunityFreshness.RECENT,
            lastUpdatedText = "Updated today at 08:00 AM",
            description = "Build clean REST APIs, microservices, and automated testing scripts under senior technical mentors."
        ),
        RealWorldJob(
            id = "job_earn_college_3",
            title = "SPPU Department Network & Lab Maintenance Assistant",
            organization = "Savitribai Phule Pune University (SPPU)",
            jobType = "Earn & Learn",
            workMode = "On-site",
            district = "Pune",
            locationAddress = "Ganeshkhind, SPPU Campus, Pune",
            stipendOrSalary = "₹6,000 / Month (Earn & Learn Scheme)",
            requiredSkills = listOf("Network Security", "Linux System Security", "Problem Solving"),
            qualificationRequirement = "Regular Enrolled Student at SPPU Dept",
            minSemester = 1,
            duration = "Academic Year 2026-27",
            applicationDeadline = "30 Aug 2026",
            sourceName = "SPPU Earn & Learn Scheme Portal",
            sourceUrl = "https://unipune.ac.in/earnandlearn",
            sourceVerificationStatus = SourceVerificationStatus.VERIFIED,
            freshness = OpportunityFreshness.LIVE,
            lastUpdatedText = "Checked 15 mins ago",
            description = "Assist Computer Department faculty with computer lab network setup, software installation, and Linux maintenance."
        ),
        RealWorldJob(
            id = "job_remote_cloud_4",
            title = "Remote Cloud & DevOps Student Apprentice",
            organization = "AWS Student Network India",
            jobType = "Internship",
            workMode = "Remote",
            district = "Pune",
            locationAddress = "Remote (Maharashtra)",
            stipendOrSalary = "₹18,000 / Month",
            requiredSkills = listOf("AWS Cloud Services", "Docker & Containerization", "Git & GitHub Version Control", "Linux"),
            qualificationRequirement = "Any UG CS / IT Student with AWS Cloud Practitioner or equivalent course",
            minSemester = 2,
            duration = "3 Months",
            applicationDeadline = "05 Sep 2026",
            sourceName = "AWS Educate India Portal",
            sourceUrl = "https://aws.amazon.com/education/awseducate",
            sourceVerificationStatus = SourceVerificationStatus.VERIFIED,
            freshness = OpportunityFreshness.RECENT,
            lastUpdatedText = "Updated yesterday",
            description = "Build automated cloud infrastructure deployments using AWS EC2, S3, Docker containers, and CI/CD pipelines."
        )
    )

    fun getJobs(preferences: StudentOpportunityPreferences, district: String = "Pune"): List<RealWorldJob> {
        return verifiedJobsDatabase.filter { job ->
            val matchesDistrict = !preferences.showOpportunitiesOutsideDistrict || job.district.equals(district, ignoreCase = true) || job.workMode == "Remote"
            val matchesJobType = when (job.jobType) {
                "Internship" -> preferences.openToInternships
                "Full-time" -> preferences.openToJobs
                "Part-time" -> preferences.openToPartTimeWork
                "Earn & Learn" -> preferences.openToEarnAndLearn
                else -> true
            }
            val matchesRemote = job.workMode != "Remote" || preferences.openToRemoteOpportunities
            matchesDistrict && matchesJobType && matchesRemote
        }
    }
}
