package com.example.data.models

import java.util.UUID

enum class SkillLevel {
    BEGINNER,
    BASIC,
    INTERMEDIATE,
    ADVANCED,
    EXPERT
}

enum class SkillCategoryDomain(val displayName: String, val iconName: String) {
    TECHNOLOGY("Technology & Core IT", "computer"),
    SOFTWARE("Software Engineering & Apps", "code"),
    CYBERSECURITY("Cybersecurity & Defense", "security"),
    DATA("Data Science & Analytics", "analytics"),
    AI("Artificial Intelligence & ML", "psychology"),
    CLOUD("Cloud Computing & DevOps", "cloud"),
    BUSINESS("Business & Strategy", "business_center"),
    FINANCE("Banking & Finance", "payments"),
    MARKETING("Marketing & Growth", "campaign"),
    DESIGN("UI/UX & Creative Design", "palette"),
    MEDIA("Media, Content & Journalism", "videocam"),
    LAW("Law, Compliance & Policy", "gavel"),
    SCIENCE("Pure & Applied Science", "science"),
    HEALTHCARE("Healthcare & Pharmacy", "local_hospital"),
    ENGINEERING("Core Engineering", "build"),
    EDUCATION("Education & Academic Tutoring", "school"),
    AGRICULTURE("AgriTech & Rural Economics", "grass"),
    GOVERNMENT("Public Sector & Administration", "account_balance"),
    SOFT_SKILLS("Leadership & Communication", "forum"),
    LANGUAGES("Languages & Regional Dialects", "translate"),
    TOOLS("Developer & Productivity Tools", "handyman"),
    CERTIFICATIONS("Industry Certifications", "workspace_premium")
}

data class SkillTaxonomyNode(
    val id: String,
    val name: String,
    val category: String, // "Technology", "Business", "Creative", "Academic", "Soft Skills", "Other"
    val subCategory: String, // e.g. "Cybersecurity", "Programming Languages", "Cloud Computing"
    val aliases: List<String> = emptyList(),
    val popularInCourses: List<String> = emptyList(), // e.g. ["B.Sc CS", "B.Tech IT"]
    val DemandLevel: String = "High Demand",
    val description: String = "",
    val domain: SkillCategoryDomain = SkillCategoryDomain.TECHNOLOGY,
    val parentSkillId: String? = null,
    val subSkills: List<String> = emptyList()
)

data class StudentSkillEntry(
    val node: SkillTaxonomyNode,
    val level: SkillLevel = SkillLevel.INTERMEDIATE,
    val monthsOfExperience: Int = 6,
    val verifiedByAssessment: Boolean = false,
    val isCurrentlyLearning: Boolean = false,
    val certifications: List<String> = emptyList()
)

object MaharashtraSkillTaxonomy {
    val masterSkills: List<SkillTaxonomyNode> = listOf(
        // CYBERSECURITY
        SkillTaxonomyNode("skill_netsec", "Network Security", "Technology", "Cybersecurity", listOf("Firewalls", "Wireshark", "VPN", "IDS/IPS"), listOf("B.Sc CS", "B.Tech IT", "Polytechnic CS"), "Very High Demand", "Securing computer networks and data packets from intrusion.", SkillCategoryDomain.CYBERSECURITY, "skill_cyber", listOf("Firewalls", "IDS/IPS", "VPN Configuration")),
        SkillTaxonomyNode("skill_websec", "Web Application Security", "Technology", "Cybersecurity", listOf("OWASP Top 10", "Burp Suite", "XSS/SQLi Defense"), listOf("B.Sc CS", "BCA", "B.Tech CSE"), "High Demand", "Securing web endpoints, REST APIs, and authentication flows.", SkillCategoryDomain.CYBERSECURITY, "skill_cyber", listOf("OWASP Top 10", "Burp Suite")),
        SkillTaxonomyNode("skill_soc", "SOC Analysis & Threat Hunting", "Technology", "Cybersecurity", listOf("SIEM", "Splunk", "Incident Response"), listOf("B.Sc Cyber Security", "B.Tech"), "High Demand", "Monitoring and analyzing security operations center telemetry.", SkillCategoryDomain.CYBERSECURITY, "skill_cyber", listOf("SIEM", "Incident Handling")),
        SkillTaxonomyNode("skill_forensics", "Digital Forensics & Malware Analysis", "Technology", "Cybersecurity", listOf("Autopsy", "Memory Forensics", "Static Analysis"), listOf("B.Sc CS", "M.Sc Cyber Security"), "Medium Demand", "Forensic artifact analysis and malware reverse engineering.", SkillCategoryDomain.CYBERSECURITY, "skill_cyber"),
        SkillTaxonomyNode("skill_cloudsec", "Cloud Security (AWS / Azure)", "Technology", "Cloud", listOf("IAM", "KMS", "GuardDuty"), listOf("B.Tech IT", "BCA"), "Very High Demand", "Hardening cloud infrastructure and IAM permissions.", SkillCategoryDomain.CYBERSECURITY, "skill_cyber"),

        // SOFTWARE & TECH
        SkillTaxonomyNode("skill_python", "Python Programming", "Technology", "Software Development", listOf("Python 3", "Django", "FastAPI", "Pandas"), listOf("All Science & Engineering Courses"), "High Demand", "Core Python programming for scripting, web, and data analysis.", SkillCategoryDomain.SOFTWARE),
        SkillTaxonomyNode("skill_kotlin", "Android & Kotlin Development", "Technology", "Mobile Development", listOf("Jetpack Compose", "Coroutines", "Room"), listOf("B.Sc CS", "B.Tech IT", "BCA"), "High Demand", "Native Android development using Kotlin and Jetpack Compose.", SkillCategoryDomain.SOFTWARE),
        SkillTaxonomyNode("skill_linux", "Linux System Administration", "Technology", "Operating Systems", listOf("Bash", "Ubuntu", "RedHat", "SSH"), listOf("All IT & CS Degrees"), "High Demand", "CLI navigation, bash scripting, and process management.", SkillCategoryDomain.TECHNOLOGY),
        SkillTaxonomyNode("skill_sql", "SQL & Relational Databases", "Technology", "Databases", listOf("PostgreSQL", "MySQL", "SQLite"), listOf("All Courses"), "High Demand", "Query writing, indexing, and relational data modeling.", SkillCategoryDomain.DATA),
        SkillTaxonomyNode("skill_docker", "Docker & Containerization", "Technology", "DevOps", listOf("Containers", "Docker Compose", "CI/CD"), listOf("B.Tech", "B.Sc CS"), "High Demand", "Creating reproducible microservice containers.", SkillCategoryDomain.CLOUD),
        SkillTaxonomyNode("skill_ml", "Machine Learning & Scikit-Learn", "Technology", "Artificial Intelligence", listOf("TensorFlow", "PyTorch", "Classification", "Regression"), listOf("B.Sc Data Science", "B.Tech AI"), "High Demand", "Predictive modeling and feature engineering.", SkillCategoryDomain.AI),

        // BUSINESS & FINANCE
        SkillTaxonomyNode("skill_tally", "TallyPrime & GST Accounting", "Business", "Accounting", listOf("Tally ERP 9", "GST Returns", "E-Way Bill"), listOf("B.Com", "BBA", "M.Com"), "High Demand", "Bookkeeping, ledger management, and GST reconciliation.", SkillCategoryDomain.FINANCE),
        SkillTaxonomyNode("skill_financial_analysis", "Financial Modeling & Excel", "Business", "Corporate Finance", listOf("DCF", "Valuation", "Pivot Tables"), listOf("BBA", "B.Com", "MBA"), "High Demand", "Spreadsheet modeling and ratio analysis.", SkillCategoryDomain.FINANCE),
        SkillTaxonomyNode("skill_digital_mkt", "Digital Marketing & SEO", "Business", "Growth Marketing", listOf("Google Ads", "Meta Ads", "Content Strategy"), listOf("BBA", "BA", "B.Sc"), "High Demand", "Search engine optimization and digital campaign performance.", SkillCategoryDomain.MARKETING),

        // DESIGN & CREATIVE
        SkillTaxonomyNode("skill_figma", "UI/UX Design (Figma)", "Creative", "Product Design", listOf("Wireframing", "Design Systems", "Prototyping"), listOf("B.Des", "B.Sc CS", "BCA"), "High Demand", "User interface layouts and interactive design systems.", SkillCategoryDomain.DESIGN),

        // AGRICULTURE & RURAL
        SkillTaxonomyNode("skill_agritech", "Precision Agriculture & Drone Mapping", "Agriculture", "AgriTech", listOf("Soil Testing", "Drone GIS", "Crop Analytics"), listOf("B.Sc Agriculture", "Diploma Agri"), "Medium Demand", "Smart irrigation, sensor analytics, and crop health mapping.", SkillCategoryDomain.AGRICULTURE),

        // SOFT SKILLS & LANGUAGES
        SkillTaxonomyNode("skill_comm_marathi", "Business Marathi & Translation", "Academic", "Language & Translation", listOf("Marathi Drafting", "Govt Office Marathi"), listOf("All Courses"), "High Demand", "Formal drafting and communication in Marathi.", SkillCategoryDomain.LANGUAGES),
        SkillTaxonomyNode("skill_comm_english", "Professional English & Technical Writing", "Soft Skills", "Communication", listOf("Report Writing", "Presentation", "Email Etiquette"), listOf("All Courses"), "High Demand", "Clear corporate communication and technical documentation.", SkillCategoryDomain.SOFT_SKILLS),

        // CORE ENGINEERING & ELECTRONICS
        SkillTaxonomyNode("skill_autocad", "AutoCAD & Engineering Drafting", "Engineering", "Mechanical & Civil", listOf("2D CAD", "3D SolidWorks", "Isometric Drawing"), listOf("B.E. Mechanical", "B.Tech Civil", "Diploma Mech"), "High Demand", "Engineering drafting and CAD modeling for industrial manufacturing.", SkillCategoryDomain.ENGINEERING),
        SkillTaxonomyNode("skill_embedded", "Embedded Systems & IoT (Arduino / ESP32)", "Engineering", "Electronics", listOf("C/C++ Embedded", "Microcontrollers", "RTOS", "Sensors"), listOf("B.E. E&TC", "B.Sc Electronics"), "High Demand", "Microcontroller programming and IoT telemetry interfacing.", SkillCategoryDomain.ENGINEERING),

        // PHARMACY & HEALTHCARE
        SkillTaxonomyNode("skill_gmp_pharma", "Good Manufacturing Practices (GMP) & QC", "Healthcare", "Pharmaceutical Science", listOf("QA/QC", "HPLC Analysis", "Pharmacovigilance"), listOf("B.Pharm", "M.Pharm", "B.Sc Chemistry"), "High Demand", "Pharmaceutical quality assurance, laboratory compliance, and formulation testing.", SkillCategoryDomain.HEALTHCARE),
        SkillTaxonomyNode("skill_clinical_data", "Clinical Data Management & SAS", "Healthcare", "Bioinformatics", listOf("CDISC", "MedDRA", "Clinical Trials"), listOf("B.Pharm", "B.Sc Biotech", "M.Sc Life Science"), "High Demand", "Managing clinical trial datasets and regulatory submission tables.", SkillCategoryDomain.HEALTHCARE),

        // DATA & MODERN AI
        SkillTaxonomyNode("skill_genai", "Prompt Engineering & Generative AI APIs", "Technology", "Artificial Intelligence", listOf("LLM Integration", "RAG", "LangChain", "Gemini API"), listOf("B.Sc CS", "B.Tech IT", "BCA"), "Very High Demand", "Building applications powered by Large Language Models and semantic retrieval.", SkillCategoryDomain.AI),
        SkillTaxonomyNode("skill_powerbi", "Power BI & Data Visualization", "Technology", "Analytics", listOf("DAX", "Tableau", "Dashboarding", "ETL"), listOf("B.Com", "B.Sc Stats", "BBA", "MBA"), "High Demand", "Interactive business intelligence dashboards and data modeling.", SkillCategoryDomain.DATA)
    )

    fun search(query: String): List<SkillTaxonomyNode> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return masterSkills
        return masterSkills.filter { node ->
            node.name.lowercase().contains(q) ||
            node.subCategory.lowercase().contains(q) ||
            node.aliases.any { it.lowercase().contains(q) } ||
            node.domain.displayName.lowercase().contains(q)
        }
    }

    fun getByDomain(domain: SkillCategoryDomain): List<SkillTaxonomyNode> {
        return masterSkills.filter { it.domain == domain }
    }
}

/**
 * Phase 13 Opportunity Skill Extraction Pipeline
 * Extracts normalized skills, tools, and experience requirements from free-text opportunity descriptions.
 */
data class ExtractedSkillResult(
    val normalizedSkill: SkillTaxonomyNode,
    val matchedTerm: String,
    val confidence: Int, // 0 to 100
    val isRequired: Boolean = true
)

object OpportunitySkillExtractionPipeline {
    fun extractSkillsFromText(rawText: String): List<ExtractedSkillResult> {
        val lowerText = rawText.lowercase()
        val results = mutableListOf<ExtractedSkillResult>()
        val seenSkillIds = mutableSetOf<String>()

        for (node in MaharashtraSkillTaxonomy.masterSkills) {
            // Check primary name
            if (lowerText.contains(node.name.lowercase())) {
                if (seenSkillIds.add(node.id)) {
                    results.add(
                        ExtractedSkillResult(
                            normalizedSkill = node,
                            matchedTerm = node.name,
                            confidence = 95,
                            isRequired = true
                        )
                    )
                }
                continue
            }

            // Check aliases
            for (alias in node.aliases) {
                if (lowerText.contains(alias.lowercase())) {
                    if (seenSkillIds.add(node.id)) {
                        results.add(
                            ExtractedSkillResult(
                                normalizedSkill = node,
                                matchedTerm = alias,
                                confidence = 85,
                                isRequired = true
                            )
                        )
                    }
                    break
                }
            }
        }
        return results
    }
}

