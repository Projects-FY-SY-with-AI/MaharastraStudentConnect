package com.example.services.college

import com.example.data.models.*

object EducationCatalogRepository {

    val universities = listOf(
        University(
            id = "univ_sppu",
            name = "Savitribai Phule Pune University",
            shortName = "SPPU (Pune University)",
            type = UniversityType.STATE_PUBLIC,
            officialWebsite = "https://unipune.ac.in",
            districtHeadquarters = "Pune",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            officialSources = listOf("https://unipune.ac.in", "https://exam.unipune.ac.in"),
            establishedYear = 1949,
            description = "One of India's premier state universities covering Pune, Ahmednagar, and Nashik districts with over 600 affiliated colleges."
        ),
        University(
            id = "univ_mu",
            name = "University of Mumbai",
            shortName = "Mumbai University (MU)",
            type = UniversityType.STATE_PUBLIC,
            officialWebsite = "https://mu.ac.in",
            districtHeadquarters = "Mumbai City",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            officialSources = listOf("https://mu.ac.in", "https://old.mu.ac.in/portal/results"),
            establishedYear = 1857,
            description = "Historic university with extensive jurisdiction across Mumbai, Thane, Palghar, Raigad, Ratnagiri, and Sindhudurg."
        ),
        University(
            id = "univ_rtmnu",
            name = "Rashtrasant Tukadoji Maharaj Nagpur University",
            shortName = "RTMNU Nagpur",
            type = UniversityType.STATE_PUBLIC,
            officialWebsite = "https://nagpuruniversity.ac.in",
            districtHeadquarters = "Nagpur",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            officialSources = listOf("https://nagpuruniversity.ac.in"),
            establishedYear = 1923,
            description = "Central India's leading university covering Nagpur, Wardha, Bhandara, and Gondia districts."
        ),
        University(
            id = "univ_bamu",
            name = "Dr. Babasaheb Ambedkar Marathwada University",
            shortName = "BAMU Sambhajinagar",
            type = UniversityType.STATE_PUBLIC,
            officialWebsite = "https://bamu.ac.in",
            districtHeadquarters = "Chhatrapati Sambhajinagar",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            officialSources = listOf("https://bamu.ac.in"),
            establishedYear = 1958,
            description = "Apex higher education institution for the Marathwada region covering Sambhajinagar, Jalna, Beed, and Dharashiv."
        ),
        University(
            id = "univ_coep",
            name = "COEP Technological University",
            shortName = "COEP Tech",
            type = UniversityType.STATE_PUBLIC,
            officialWebsite = "https://coep.org.in",
            districtHeadquarters = "Pune",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            officialSources = listOf("https://coep.org.in"),
            establishedYear = 1854,
            description = "Unitary public state technical university renowned for engineering research and industry incubation."
        ),
        University(
            id = "univ_msbte",
            name = "Maharashtra State Board of Technical Education",
            shortName = "MSBTE Mumbai",
            type = UniversityType.AUTONOMOUS_BOARD,
            officialWebsite = "https://msbte.org.in",
            districtHeadquarters = "Mumbai",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            officialSources = listOf("https://msbte.org.in"),
            establishedYear = 1963,
            description = "Autonomous regulatory authority governing all polytechnic and diploma technical education in Maharashtra."
        ),
        University(
            id = "univ_mpkv",
            name = "Mahatma Phule Krishi Vidyapeeth, Rahuri",
            shortName = "MPKV Rahuri",
            type = UniversityType.STATE_PUBLIC,
            officialWebsite = "https://mpkv.ac.in",
            districtHeadquarters = "Ahilyanagar (Ahmednagar)",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            officialSources = listOf("https://mpkv.ac.in"),
            establishedYear = 1968,
            description = "Maharashtra state agricultural university pioneering farming research, soil science, and agri-tech innovation."
        )
    )

    val academicCourses = listOf(
        AcademicCourse(
            id = "crs_1",
            name = "B.Sc. Computer Science",
            shortName = "B.Sc CS",
            degreeType = "B.Sc",
            stream = StreamType.COMPUTER_SCIENCE_IT,
            level = DegreeLevel.UNDERGRADUATE,
            duration = "3 Years / 4 Years NEP",
            eligibilitySummary = "Class 12 Science with Mathematics (Min 50% Aggregate)",
            department = "Department of Computer Science",
            officialSourceUrl = "https://unipune.ac.in/syllabi",
            careerProspects = listOf("Software Developer", "Cybersecurity Analyst", "Data Analyst", "Cloud Engineer"),
            keySubjects = listOf("C/C++", "Python", "Data Structures", "Linux", "RDBMS", "Web Tech")
        ),
        AcademicCourse(
            id = "crs_2",
            name = "B.Tech Computer Engineering",
            shortName = "B.Tech CSE",
            degreeType = "B.Tech",
            stream = StreamType.ENGINEERING_TECH,
            level = DegreeLevel.UNDERGRADUATE,
            duration = "4 Years",
            eligibilitySummary = "Class 12 Science (PCM) + Valid MHT-CET / JEE Main Score",
            department = "Department of Computer Engineering",
            officialSourceUrl = "https://fe2026.mahacet.org",
            careerProspects = listOf("Software Engineer", "DevOps Specialist", "AI/ML Engineer", "Systems Architect"),
            keySubjects = listOf("Java/Kotlin", "Computer Architecture", "Algorithms", "Operating Systems", "Cloud Computing")
        ),
        AcademicCourse(
            id = "crs_3",
            name = "Diploma in Information Technology",
            shortName = "Diploma IT",
            degreeType = "Diploma",
            stream = StreamType.SKILL_VOCATIONAL,
            level = DegreeLevel.DIPLOMA,
            duration = "3 Years",
            eligibilitySummary = "Class 10 SSC with Science and Mathematics (Min 35%)",
            department = "Polytechnic IT Division",
            officialSourceUrl = "https://msbte.org.in",
            careerProspects = listOf("Junior Developer", "Network Technician", "IT Support Engineer"),
            keySubjects = listOf("C Programming", "HTML5/JS", "Networking", "Database Tools", "Hardware")
        ),
        AcademicCourse(
            id = "crs_4",
            name = "B.Com (Banking, Financial Services & Insurance)",
            shortName = "B.Com BFSI",
            degreeType = "B.Com",
            stream = StreamType.COMMERCE_FINANCE,
            level = DegreeLevel.UNDERGRADUATE,
            duration = "3 Years",
            eligibilitySummary = "Class 12 Commerce or Any Stream (Min 45%)",
            department = "Department of Commerce",
            officialSourceUrl = "https://mu.ac.in",
            careerProspects = listOf("Banking Officer", "Financial Analyst", "GST Consultant", "Audit Associate"),
            keySubjects = listOf("Financial Accounting", "Direct Taxes & GST", "Tally Prime", "Banking Laws")
        ),
        AcademicCourse(
            id = "crs_5",
            name = "B.Sc. Agriculture (Hons)",
            shortName = "B.Sc Agri",
            degreeType = "B.Sc (Hons)",
            stream = StreamType.AGRICULTURE_ALLIED,
            level = DegreeLevel.UNDERGRADUATE,
            duration = "4 Years",
            eligibilitySummary = "Class 12 Science (PCB/PCM) + MCAER Entrance Exam",
            department = "Faculty of Agriculture",
            officialSourceUrl = "https://mcaer.org",
            careerProspects = listOf("Agricultural Officer", "Agri-Tech Manager", "Seed Analyst", "Farm Specialist"),
            keySubjects = listOf("Agronomy", "Soil Science", "Precision Farming", "Pest Management", "Agri-IoT")
        ),
        AcademicCourse(
            id = "crs_8",
            name = "B.Tech Cyber Security & Digital Forensics",
            shortName = "B.Tech Cyber",
            degreeType = "B.Tech",
            stream = StreamType.ENGINEERING_TECH,
            level = DegreeLevel.UNDERGRADUATE,
            duration = "4 Years",
            eligibilitySummary = "Class 12 Science (PCM) + Valid MHT-CET Score",
            department = "Department of Information Security",
            officialSourceUrl = "https://fe2026.mahacet.org",
            careerProspects = listOf("SOC Analyst", "Penetration Tester", "Security Architect", "Forensic Investigator"),
            keySubjects = listOf("Network Defense", "Cryptography", "Ethical Hacking", "Malware Analysis")
        )
    )

    val courseOfferings = listOf(
        CollegeCourseOffering(
            collegeId = "col_1",
            courseId = "crs_1",
            courseName = "B.Sc. Computer Science",
            departmentName = "Department of Computer Science (Fergusson)",
            academicYear = "2026-2027",
            availabilityStatus = "Open for Admission",
            verifiedFeesPerYear = "₹32,500 / year",
            feeSourceUrl = "https://fergusson.edu/admissions/fees2026",
            intakeCapacity = 160,
            eligibilityRuleText = "Class 12 Science with Mathematics (Min 50%)",
            admissionMode = "Autonomous Merit List"
        ),
        CollegeCourseOffering(
            collegeId = "col_2",
            courseId = "crs_2",
            courseName = "B.Tech Computer Engineering",
            departmentName = "Department of Computer Engineering (COEP Tech)",
            academicYear = "2026-2027",
            availabilityStatus = "CAP Round Ongoing",
            verifiedFeesPerYear = "₹92,000 / year",
            feeSourceUrl = "https://coep.org.in/admissions/btech_fees",
            intakeCapacity = 150,
            eligibilityRuleText = "Class 12 PCM (Min 45% / 40% reserved) + MHT-CET",
            admissionMode = "State DTE CAP Rounds"
        ),
        CollegeCourseOffering(
            collegeId = "col_5",
            courseId = "crs_2",
            courseName = "B.Tech Computer Engineering",
            departmentName = "Department of Computer Technology (VJTI Mumbai)",
            academicYear = "2026-2027",
            availabilityStatus = "CAP Round Ongoing",
            verifiedFeesPerYear = "₹86,500 / year",
            feeSourceUrl = "https://vjti.ac.in/fees",
            intakeCapacity = 120,
            eligibilityRuleText = "Class 12 PCM + MHT-CET Score",
            admissionMode = "State DTE CAP Rounds"
        ),
        CollegeCourseOffering(
            collegeId = "col_4",
            courseId = "crs_3",
            courseName = "Diploma in Information Technology",
            departmentName = "IT Diploma Department (GP Pune)",
            academicYear = "2026-2027",
            availabilityStatus = "Open for Admission",
            verifiedFeesPerYear = "₹12,400 / year",
            feeSourceUrl = "https://gppune.ac.in/fees",
            intakeCapacity = 60,
            eligibilityRuleText = "Class 10 SSC Pass",
            admissionMode = "MSBTE Centralized Allotment"
        )
    )

    val admissionNotices = listOf(
        AdmissionNotice(
            id = "adm_1",
            collegeId = "col_1",
            collegeName = "Fergusson College (Autonomous)",
            title = "First Year B.Sc. Computer Science Merit List & Document Verification",
            degreeLevel = "Undergraduate",
            academicYear = "2026-2027",
            startDate = "10 Jun 2026",
            deadlineDate = "25 Aug 2026",
            capRoundStage = "Institutional Merit Round II",
            entranceRequirement = "12th Science Board Marks Merit",
            requiredDocuments = listOf("10th Marksheet", "12th Marksheet", "Leaving Certificate (LC)", "MahaDBT Income Certificate", "Aadhaar Card"),
            officialApplicationLink = "https://fergusson.edu/admissions",
            seatIntakeVerified = true,
            sourceName = "Fergusson College Autonomous Admission Cell",
            lastVerifiedDate = "13 Aug 2026",
            isUrgent = true
        ),
        AdmissionNotice(
            id = "adm_2",
            collegeId = "col_2",
            collegeName = "COEP Technological University",
            title = "DTE Maharashtra Engineering Centralized Admission Process (CAP Round II)",
            degreeLevel = "Undergraduate Engineering",
            academicYear = "2026-2027",
            startDate = "01 Jul 2026",
            deadlineDate = "28 Aug 2026",
            capRoundStage = "State CAP Round II",
            entranceRequirement = "MHT-CET 2026 / JEE Main 2026",
            requiredDocuments = listOf("MHT-CET Score Card", "12th Marksheet", "Domicile Certificate", "Caste Validity (if applicable)"),
            officialApplicationLink = "https://fe2026.mahacet.org",
            seatIntakeVerified = true,
            sourceName = "State CET Cell Maharashtra",
            lastVerifiedDate = "13 Aug 2026",
            isUrgent = true
        ),
        AdmissionNotice(
            id = "adm_3",
            collegeId = "col_4",
            collegeName = "Government Polytechnic Pune",
            title = "First Year Post-SSC Polytechnic Diploma Admissions",
            degreeLevel = "Diploma",
            academicYear = "2026-2027",
            startDate = "20 Jun 2026",
            deadlineDate = "30 Aug 2026",
            capRoundStage = "DTE Diploma CAP Round I",
            entranceRequirement = "Class 10 SSC Merit",
            requiredDocuments = listOf("SSC Marksheet", "School Leaving Certificate", "Income Certificate"),
            officialApplicationLink = "https://poly2026.dtemaharashtra.gov.in",
            seatIntakeVerified = true,
            sourceName = "Directorate of Technical Education (DTE), Maharashtra",
            lastVerifiedDate = "13 Aug 2026",
            isUrgent = false
        )
    )

    val defaultStudentNotes = listOf(
        CollegeStudentNote(
            id = "note_1",
            collegeId = "col_1",
            studentId = "stu_default",
            content = "Autonomous curriculum updated with AI & Data Science electives. Recommended by alumni.",
            createdAt = System.currentTimeMillis() - 86400000L,
            isPrivate = true
        ),
        CollegeStudentNote(
            id = "note_2",
            collegeId = "col_2",
            studentId = "stu_default",
            content = "High placement record in Pune IT corridor. Check cutoff trends for CAP Round 2.",
            createdAt = System.currentTimeMillis() - 172800000L,
            isPrivate = true
        )
    )
}
