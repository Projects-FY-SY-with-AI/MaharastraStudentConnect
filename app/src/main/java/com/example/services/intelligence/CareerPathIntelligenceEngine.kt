package com.example.services.intelligence

import com.example.data.models.*

class CareerPathIntelligenceEngine {

    private val masterCareerCatalog: List<CareerPathNode> = listOf(
        // 1. Cybersecurity Analyst
        CareerPathNode(
            careerId = "career_cyber_analyst",
            careerTitle = "Cybersecurity & SOC Analyst",
            domain = "Technology",
            description = "Protect organizational networks, cloud systems, and data endpoints against intrusion, breaches, and ransomware.",
            typicalDegrees = listOf("B.Sc Computer Science", "B.Tech IT / CSE", "BCA", "Polytechnic Diploma"),
            foundationSkills = listOf("Linux System Administration", "Networking & TCP/IP", "Python Scripting"),
            coreSkills = listOf("Web Application Security", "OWASP Top 10", "SIEM (Splunk / Elastic)", "Incident Handling"),
            advancedSkills = listOf("Cloud Security (AWS/Azure)", "Malware Analysis", "Penetration Testing"),
            milestones = listOf(
                CareerMilestone(
                    stageName = "Foundation (Months 1-3)",
                    description = "Master Linux command line, networking packet analysis with Wireshark, and Python automation.",
                    keySkills = listOf("Linux", "Networking", "Python"),
                    suggestedProjects = listOf("Network Packet Sniffer", "Automated Port Scanner")
                ),
                CareerMilestone(
                    stageName = "Intermediate (Months 4-6)",
                    description = "Learn log analysis, SIEM tools, and web security vulnerability defense.",
                    keySkills = listOf("SIEM", "Burp Suite", "OWASP"),
                    recommendedCertifications = listOf("CompTIA Security+", "NPTEL Cybersecurity")
                ),
                CareerMilestone(
                    stageName = "Experience (Months 7-12)",
                    description = "Participate in college SOC labs, bug bounties, and secure a junior internship.",
                    keySkills = listOf("Incident Handling", "Firewall Config"),
                    targetRoles = listOf("SOC Analyst L1", "Junior Security Associate")
                )
            ),
            demandTrend = SkillDemandLevel.VERY_HIGH,
            maharashtraHubs = listOf("Pune (Cyber Hub)", "Mumbai (BFSI Security)", "Nagpur (Tech Center)")
        ),

        // 2. Android & Mobile Developer
        CareerPathNode(
            careerId = "career_android_dev",
            careerTitle = "Android & Mobile App Engineer",
            domain = "Technology",
            description = "Design and build native modern mobile applications for smartphones, tablets, and enterprise field devices.",
            typicalDegrees = listOf("B.Sc CS", "B.Tech IT / CSE", "BCA", "M.Sc CS", "MCA"),
            foundationSkills = listOf("Kotlin Fundamentals", "Object-Oriented Programming", "Git & GitHub"),
            coreSkills = listOf("Jetpack Compose", "Coroutines & Flow", "Room Database", "Retrofit / Ktor"),
            advancedSkills = listOf("M3 Clean Architecture", "Hilt Dependency Injection", "CI/CD & Play Console"),
            milestones = listOf(
                CareerMilestone(
                    stageName = "Foundation",
                    description = "Understand Kotlin syntax, classes, interfaces, lambdas, and modern Compose state.",
                    keySkills = listOf("Kotlin", "Jetpack Compose", "Git"),
                    suggestedProjects = listOf("Student Task Planner", "Local Notes App")
                ),
                CareerMilestone(
                    stageName = "Intermediate",
                    description = "Integrate REST APIs, local Room persistence, coroutines, and Material 3 design.",
                    keySkills = listOf("Room DB", "REST APIs", "Coroutines"),
                    suggestedProjects = listOf("Maharashtra Portal Client", "E-Commerce App")
                ),
                CareerMilestone(
                    stageName = "Entry Roles",
                    description = "Publish an app to Google Play and apply for full-stack mobile development roles.",
                    keySkills = listOf("Clean Architecture", "App Optimization"),
                    targetRoles = listOf("Junior Android Engineer", "Mobile Software Developer")
                )
            ),
            demandTrend = SkillDemandLevel.HIGH,
            maharashtraHubs = listOf("Pune", "Mumbai", "Nashik")
        ),

        // 3. Financial & GST Accountant
        CareerPathNode(
            careerId = "career_gst_accountant",
            careerTitle = "Corporate & GST Accountant",
            domain = "Business",
            description = "Manage business balance sheets, tax filings, GST reconciliation, and computerized financial audits.",
            typicalDegrees = listOf("B.Com", "BBA Finance", "M.Com", "Inter CA / CMA"),
            foundationSkills = listOf("Double Entry Bookkeeping", "Financial Accounting", "MS Excel (VLOOKUP, Pivots)"),
            coreSkills = listOf("TallyPrime", "GST Returns (GSTR-1, 3B)", "E-Way Bill Generation", "TDS Computation"),
            advancedSkills = listOf("Financial Statement Analysis", "Auditing Standards", "Corporate Tax Planning"),
            milestones = listOf(
                CareerMilestone(
                    stageName = "Foundation",
                    description = "Master chart of accounts, journal entries, and spreadsheet modeling.",
                    keySkills = listOf("Bookkeeping", "Excel Pivots")
                ),
                CareerMilestone(
                    stageName = "Professional Practice",
                    description = "Hands-on voucher entry and GST return filing in TallyPrime.",
                    keySkills = listOf("TallyPrime", "GST Compliance"),
                    recommendedCertifications = listOf("Tally Certified Professional")
                ),
                CareerMilestone(
                    stageName = "Career Entry",
                    description = "Work in CA firms, manufacturing units, or retail corporate finance departments.",
                    keySkills = listOf("TDS", "Balance Sheet Finalization"),
                    targetRoles = listOf("Junior Accountant", "GST Executive", "Accounts Officer")
                )
            ),
            demandTrend = SkillDemandLevel.HIGH,
            maharashtraHubs = listOf("Mumbai (Financial Capital)", "Pune", "Kolhapur", "Solapur")
        ),

        // 4. Agri-Tech Specialist
        CareerPathNode(
            careerId = "career_agri_tech",
            careerTitle = "Agri-Tech & Precision Farming Specialist",
            domain = "Agriculture",
            description = "Deploy IoT sensors, drone mapping, weather analytics, and digital supply chains to modernize agriculture in Maharashtra.",
            typicalDegrees = listOf("B.Sc Agriculture", "B.Tech Agri Engineering", "Diploma Agriculture", "B.Sc Botany"),
            foundationSkills = listOf("Soil Science & Agronomy", "Crop Physiology", "Basic GIS Tools"),
            coreSkills = listOf("Precision Irrigation", "Drone Crop Health Mapping", "Farm ERP Software"),
            advancedSkills = listOf("Agri Supply Chain Analytics", "Post-Harvest Cold Chain Tech", "Carbon Credit Modeling"),
            milestones = listOf(
                CareerMilestone(
                    stageName = "Foundations",
                    description = "Study soil nutrient profiles, local crop cycles, and sensor operations.",
                    keySkills = listOf("Agronomy", "Soil Testing")
                ),
                CareerMilestone(
                    stageName = "Digital Agriculture",
                    description = "Operate drone mapping software and analyze satellite vegetative indices (NDVI).",
                    keySkills = listOf("Drone Mapping", "Farm GIS"),
                    recommendedCertifications = listOf("DGCA Drone Pilot License")
                ),
                CareerMilestone(
                    stageName = "Industry Deployment",
                    description = "Join FPOs, Agri-input corporations, or state rural development missions.",
                    keySkills = listOf("Crop Health Analytics", "FPO Management"),
                    targetRoles = listOf("Agri-Tech Field Officer", "Precision Agriculture Advisor")
                )
            ),
            demandTrend = SkillDemandLevel.HIGH,
            maharashtraHubs = listOf("Nashik (Grape & Onion Capital)", "Chhatrapati Sambhajinagar", "Nagpur (Citrus)", "Amravati", "Baramati")
        ),

        // 5. UI/UX & Product Designer
        CareerPathNode(
            careerId = "career_ui_ux",
            careerTitle = "UI/UX & Digital Product Designer",
            domain = "Design",
            description = "Craft user experiences, interactive wireframes, and design systems for enterprise software and public service apps.",
            typicalDegrees = listOf("B.Des", "B.Sc CS", "BCA", "B.Arch", "B.Voc Multimedia"),
            foundationSkills = listOf("User Research & Empathy", "Information Architecture", "Typography & Color Theory"),
            coreSkills = listOf("Figma & Design Systems", "Interactive Prototyping", "Usability Testing"),
            advancedSkills = listOf("Design Tokens & Dev Handoff", "Micro-Interactions", "Accessibility (WCAG 2.1)"),
            milestones = listOf(
                CareerMilestone(
                    stageName = "Foundation",
                    description = "Learn layout principles, responsive grids, and design software tooling.",
                    keySkills = listOf("Figma", "Typography", "Wireframing")
                ),
                CareerMilestone(
                    stageName = "Case Study Building",
                    description = "Conduct user interviews and design two complete mobile app prototypes.",
                    keySkills = listOf("Prototyping", "Design System"),
                    suggestedProjects = listOf("Local Bus Booking UI", "Maha Agriculture Marketplace")
                ),
                CareerMilestone(
                    stageName = "Industry Placement",
                    description = "Portfolio review with agency art directors and tech product startups.",
                    keySkills = listOf("Dev Handoff", "WCAG Accessibility"),
                    targetRoles = listOf("Junior UI/UX Designer", "Product Design Intern")
                )
            ),
            demandTrend = SkillDemandLevel.HIGH,
            maharashtraHubs = listOf("Pune", "Mumbai")
        ),

        // 6. Data Analyst & BI Specialist
        CareerPathNode(
            careerId = "career_data_analyst",
            careerTitle = "Data Analyst & Business Intelligence",
            domain = "Science",
            description = "Extract actionable intelligence from large operational databases using SQL, Python, and PowerBI dashboards.",
            typicalDegrees = listOf("B.Sc Statistics", "B.Sc CS", "B.Sc Data Science", "BCA", "B.Tech"),
            foundationSkills = listOf("SQL & Database Queries", "Descriptive Statistics", "Spreadsheets"),
            coreSkills = listOf("Python (Pandas, NumPy)", "PowerBI / Tableau", "Data Cleaning & ETL"),
            advancedSkills = listOf("Predictive Modeling (Scikit-Learn)", "BigQuery / Snowflake", "A/B Testing"),
            milestones = listOf(
                CareerMilestone(
                    stageName = "Data Foundations",
                    description = "Write complex SQL joins, aggregations, window functions, and statistical formulas.",
                    keySkills = listOf("SQL", "Statistics", "Excel")
                ),
                CareerMilestone(
                    stageName = "Visualization & Automation",
                    description = "Build interactive business dashboards and automate report generation scripts.",
                    keySkills = listOf("PowerBI", "Pandas", "Data Cleaning"),
                    suggestedProjects = listOf("Maharashtra Scholarship Disbursal Analytics Dashboard")
                ),
                CareerMilestone(
                    stageName = "Corporate Roles",
                    description = "Join corporate analytics teams, analytics consultancies, or government research bureaus.",
                    keySkills = listOf("Business Insights", "ETL Pipelines"),
                    targetRoles = listOf("Junior Data Analyst", "Business Intelligence Associate")
                )
            ),
            demandTrend = SkillDemandLevel.VERY_HIGH,
            maharashtraHubs = listOf("Pune", "Mumbai", "Nagpur")
        )
    )

    fun getAllCareerPaths(): List<CareerPathNode> = masterCareerCatalog

    fun getCareerById(id: String): CareerPathNode? = masterCareerCatalog.find { it.careerId == id }

    fun findCareersForDegree(degreeName: String): List<CareerPathNode> {
        val lower = degreeName.lowercase()
        return masterCareerCatalog.filter { career ->
            career.typicalDegrees.any { lower.contains(it.lowercase()) || it.lowercase().contains(lower) }
        }
    }

    fun findCareersForDomain(domain: String): List<CareerPathNode> {
        return masterCareerCatalog.filter { it.domain.equals(domain, ignoreCase = true) }
    }
}
