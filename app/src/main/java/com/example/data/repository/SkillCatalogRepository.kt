package com.example.data.repository

import com.example.data.models.SkillLevel
import com.example.data.models.SkillTaxonomyNode
import com.example.data.models.StudentSkillEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SkillCatalogRepository {

    private val taxonomyCatalog: List<SkillTaxonomyNode> = listOf(
        // TECHNOLOGY - Programming Languages
        SkillTaxonomyNode("tech_py", "Python", "Technology", "Programming Languages", listOf("py", "python3"), listOf("B.Sc CS", "B.Tech", "BCA"), "High Demand", "Versatile language for AI, web scripting, data analytics, and backend APIs."),
        SkillTaxonomyNode("tech_cpp", "C++", "Technology", "Programming Languages", listOf("cpp", "c plus plus"), listOf("B.Sc CS", "B.E. Computer"), "High Demand", "High-performance systems programming, data structures, and competitive coding."),
        SkillTaxonomyNode("tech_java", "Java", "Technology", "Programming Languages", listOf("java8", "java17", "jdk"), listOf("B.Sc CS", "BCA", "MCA"), "High Demand", "Enterprise application development, Android core, and backend services."),
        SkillTaxonomyNode("tech_kt", "Kotlin", "Technology", "Programming Languages", listOf("android kotlin"), listOf("B.Sc CS", "B.Tech IT"), "High Demand", "Modern Concise language for Android Jetpack Compose and multiplatform development."),
        SkillTaxonomyNode("tech_js", "JavaScript", "Technology", "Programming Languages", listOf("js", "ecmascript"), listOf("B.Sc CS", "BCA"), "High Demand", "The standard programming language of the web for frontend and Node.js backend."),
        SkillTaxonomyNode("tech_ts", "TypeScript", "Technology", "Programming Languages", listOf("ts"), listOf("B.Sc CS", "B.Tech"), "High Demand", "Typed superset of JavaScript for scalable web architectures."),
        SkillTaxonomyNode("tech_sql", "SQL & Relational Databases", "Technology", "Databases", listOf("mysql", "postgresql", "sqlite"), listOf("B.Sc CS", "BCA"), "High Demand", "Relational database querying, schema design, and query optimization."),

        // TECHNOLOGY - Cybersecurity & Networking
        SkillTaxonomyNode("sec_net", "Network Security", "Technology", "Cybersecurity", listOf("networking", "firewalls", "cisco"), listOf("B.Sc CS", "B.Tech CS"), "High Demand", "Securing networks, firewalls, VPNs, routing protocols, and traffic analysis."),
        SkillTaxonomyNode("sec_eth", "Ethical Hacking & Pen Testing", "Technology", "Cybersecurity", listOf("vulnerability scan", "burp suite", "nmap"), listOf("B.Sc CS", "B.Tech IT"), "Very High Demand", "Identifying and patching system vulnerabilities through simulated penetration attacks."),
        SkillTaxonomyNode("sec_soc", "SOC Analysis & Incident Response", "Technology", "Cybersecurity", listOf("siem", "splunk", "wireshark"), listOf("B.Sc CS", "B.Tech IT"), "High Demand", "Monitoring security operations centers, threat triage, and incident remediation."),
        SkillTaxonomyNode("sec_linux", "Linux System Security", "Technology", "Cybersecurity", listOf("bash", "ubuntu", "kali linux"), listOf("B.Sc CS", "B.E. Comp"), "High Demand", "Linux administration, shell scripting, permission hardening, and server security."),

        // TECHNOLOGY - Cloud & DevOps
        SkillTaxonomyNode("cloud_aws", "AWS Cloud Services", "Technology", "Cloud Computing", listOf("aws", "ec2", "s3", "iam"), listOf("B.Sc CS", "B.Tech"), "High Demand", "Deploying and managing scalable cloud infrastructure on Amazon Web Services."),
        SkillTaxonomyNode("cloud_docker", "Docker & Containerization", "Technology", "DevOps", listOf("containers", "docker-compose"), listOf("B.Sc CS", "B.Tech"), "High Demand", "Packaging application dependencies into lightweight immutable software containers."),
        SkillTaxonomyNode("cloud_git", "Git & GitHub Version Control", "Technology", "DevOps", listOf("vcs", "git flow"), listOf("All IT Courses"), "Essential", "Distributed version control, branching strategies, and open-source collaboration."),

        // TECHNOLOGY - AI & Data Science
        SkillTaxonomyNode("ai_ml", "Machine Learning & Scikit-Learn", "Technology", "Artificial Intelligence", listOf("ml", "supervised learning"), listOf("B.Sc CS", "B.Tech AI"), "High Demand", "Building predictive models, regression, classification, and feature engineering."),
        SkillTaxonomyNode("ai_gen", "Generative AI & LLMs", "Technology", "Artificial Intelligence", listOf("prompt engineering", "gemini api", "langchain"), listOf("B.Sc CS", "B.Tech"), "Emerging High", "Building intelligent assistants using modern Gemini & Large Language Model APIs."),

        // BUSINESS & MANAGEMENT
        SkillTaxonomyNode("biz_pm", "Project Management", "Technology", "Business", listOf("agile", "scrum", "jira"), listOf("BBA", "MBA", "B.Tech"), "High Demand", "Planning sprints, managing milestone deliverables, and team orchestration."),
        SkillTaxonomyNode("biz_mkt", "Digital Marketing & SEO", "Business", "Marketing", listOf("sem", "social media marketing"), listOf("BBA", "B.Com"), "High Demand", "Search engine optimization, brand messaging, and digital growth analytics."),
        SkillTaxonomyNode("biz_fin", "Financial Accounting & Tally", "Business", "Finance", listOf("gst", "tally prime", "bookkeeping"), listOf("B.Com", "BBA"), "High Demand", "GST filing, ledger maintenance, financial statement preparation, and auditing."),

        // CREATIVE & DESIGN
        SkillTaxonomyNode("cr_ui", "UI/UX Design & Figma", "Creative", "Design", listOf("wireframing", "prototyping", "figma"), listOf("B.Sc CS", "B.Des", "BCA"), "High Demand", "Creating intuitive visual user interfaces, user flows, and interactive app prototypes."),
        SkillTaxonomyNode("cr_ve", "Video Editing & Premier Pro", "Creative", "Content Creation", listOf("video production", "davinci"), listOf("BA Mass Comm"), "High Demand", "Editing video content, motion graphics, audio sync, and visual storytelling."),
        SkillTaxonomyNode("cr_wr", "Technical Writing & Documentation", "Creative", "Writing", listOf("content writing", "api docs"), listOf("BA English", "B.Sc"), "High Demand", "Authoring clean documentation, API references, and educational guides."),

        // SOFT SKILLS & ACADEMIC
        SkillTaxonomyNode("soft_comm", "Professional Communication", "Soft Skills", "Communication", listOf("spoken english", "email etiquette"), listOf("All Courses"), "Essential", "Clear verbal, written, and presentation skills for workplace collaboration."),
        SkillTaxonomyNode("soft_ps", "Problem Solving & Algorithmic Thinking", "Soft Skills", "Problem Solving", listOf("dsa", "logic"), listOf("All CS/IT Courses"), "Essential", "Structured analytical thinking, algorithm design, and systematic debugging.")
    )

    private val _studentSkills = MutableStateFlow<List<StudentSkillEntry>>(
        listOf(
            StudentSkillEntry(taxonomyCatalog.first { it.id == "tech_py" }, SkillLevel.INTERMEDIATE, 12, true),
            StudentSkillEntry(taxonomyCatalog.first { it.id == "tech_sql" }, SkillLevel.BASIC, 6, true),
            StudentSkillEntry(taxonomyCatalog.first { it.id == "cloud_git" }, SkillLevel.INTERMEDIATE, 12, true),
            StudentSkillEntry(taxonomyCatalog.first { it.id == "sec_net" }, SkillLevel.BEGINNER, 3, false)
        )
    )
    val studentSkills: StateFlow<List<StudentSkillEntry>> = _studentSkills.asStateFlow()

    fun getAllTaxonomy(): List<SkillTaxonomyNode> = taxonomyCatalog

    fun getCategories(): List<String> = listOf("All", "Technology", "Business", "Creative", "Soft Skills", "Academic")

    fun searchSkills(query: String, category: String = "All"): List<SkillTaxonomyNode> {
        val q = query.trim().lowercase()
        return taxonomyCatalog.filter { node ->
            val matchesCategory = category == "All" || node.category.equals(category, ignoreCase = true)
            val matchesQuery = q.isEmpty() || node.name.lowercase().contains(q) ||
                    node.subCategory.lowercase().contains(q) ||
                    node.aliases.any { it.lowercase().contains(q) }
            matchesCategory && matchesQuery
        }
    }

    fun addOrUpdateSkill(node: SkillTaxonomyNode, level: SkillLevel, monthsExp: Int) {
        val current = _studentSkills.value.toMutableList()
        current.removeAll { it.node.id == node.id }
        current.add(StudentSkillEntry(node, level, monthsExp, false))
        _studentSkills.value = current
    }

    fun removeSkill(nodeId: String) {
        _studentSkills.value = _studentSkills.value.filter { it.node.id != nodeId }
    }
}
