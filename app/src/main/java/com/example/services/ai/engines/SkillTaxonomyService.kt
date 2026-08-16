package com.example.services.ai.engines

data class SkillTaxonomyNode(
    val category: String,
    val domain: String,
    val skillName: String,
    val synonyms: List<String>,
    val relatedCertifications: List<String>,
    val highDemandInDistricts: List<String>
)

class SkillTaxonomyService {

    private val catalog = listOf(
        SkillTaxonomyNode("Technology", "Cybersecurity", "Network Security", listOf("NetSec", "Firewalls", "TCP/IP"), listOf("CompTIA Security+", "CEH"), listOf("Pune", "Mumbai", "Nagpur")),
        SkillTaxonomyNode("Technology", "Cybersecurity", "SOC Operations", listOf("Security Operations", "SIEM", "Log Analysis"), listOf("Splunk Certified", "Cisco CyberOps"), listOf("Pune", "Mumbai")),
        SkillTaxonomyNode("Technology", "Cloud & DevOps", "AWS Cloud", listOf("Amazon Web Services", "EC2", "S3", "IAM"), listOf("AWS Solutions Architect Associate"), listOf("Pune", "Mumbai", "Thane")),
        SkillTaxonomyNode("Technology", "Cloud & DevOps", "Docker & Kubernetes", listOf("Containers", "K8s", "Containerization"), listOf("CKA (Certified Kubernetes Admin)"), listOf("Pune", "Mumbai")),
        SkillTaxonomyNode("Technology", "AI & Data", "Python Programming", listOf("Python 3", "Py", "Scripting"), listOf("PCEP", "PCAP"), listOf("Pune", "Mumbai", "Nashik", "Chhatrapati Sambhajinagar")),
        SkillTaxonomyNode("Technology", "AI & Data", "Machine Learning", listOf("ML", "Scikit-Learn", "Deep Learning"), listOf("TensorFlow Developer"), listOf("Pune", "Mumbai")),
        SkillTaxonomyNode("Technology", "Web & Mobile", "Jetpack Compose", listOf("Android Compose", "Kotlin UI"), listOf("Android Certified Developer"), listOf("Pune", "Mumbai")),
        SkillTaxonomyNode("Technology", "Web & Mobile", "React & Next.js", listOf("ReactJS", "Frontend React"), listOf("Meta Frontend Certificate"), listOf("Pune", "Mumbai", "Kolhapur")),
        SkillTaxonomyNode("Business", "Finance & Accounting", "Tally & GST Filing", listOf("Tally Prime", "GST Return", "Indirect Tax"), listOf("Tally Professional"), listOf("Nagpur", "Nashik", "Solapur", "Kolhapur")),
        SkillTaxonomyNode("Business", "Digital Marketing", "SEO & Performance Ads", listOf("Search Engine Optimization", "Google Ads"), listOf("Google Digital Garage"), listOf("Pune", "Mumbai", "Aurangabad"))
    )

    fun normalizeSkill(raw: String): String {
        val clean = raw.trim().lowercase()
        val match = catalog.find { node ->
            node.skillName.lowercase() == clean || node.synonyms.any { it.lowercase() == clean }
        }
        return match?.skillName ?: raw.trim()
    }

    fun getCertificationsForSkill(skill: String): List<String> {
        val norm = normalizeSkill(skill)
        return catalog.find { it.skillName.equals(norm, ignoreCase = true) }?.relatedCertifications ?: emptyList()
    }

    fun getTaxonomyForDomain(domain: String): List<SkillTaxonomyNode> {
        return catalog.filter { it.domain.contains(domain, ignoreCase = true) || it.category.contains(domain, ignoreCase = true) }
    }

    fun getAllNodes(): List<SkillTaxonomyNode> = catalog
}
