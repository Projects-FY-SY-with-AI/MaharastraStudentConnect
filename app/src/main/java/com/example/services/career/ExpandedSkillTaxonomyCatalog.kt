package com.example.services.career

import com.example.data.models.SkillTaxonomyNode

object ExpandedSkillTaxonomyCatalog {
    val allSkillsNodeList: List<SkillTaxonomyNode> = listOf(
        // Technology & Software
        SkillTaxonomyNode("s1", "Linux Administration", "Technology", "Cybersecurity", listOf("Linux", "Ubuntu", "Bash"), listOf("B.Sc CS", "B.Tech IT"), "High Demand", "Linux command line, permissions, user management, and shell scripting"),
        SkillTaxonomyNode("s2", "Python Programming", "Technology", "Software Development", listOf("Python", "Py"), listOf("B.Sc CS", "B.Tech CSE"), "High Demand", "Python 3 core language, data structures, OOP, and script automation"),
        SkillTaxonomyNode("s3", "Network Security & Firewalls", "Technology", "Cybersecurity", listOf("Networking", "Firewalls", "Wireshark"), listOf("B.Tech IT", "M.Sc CS"), "High Demand", "TCP/IP protocol suite, packet inspection, firewall policies, and VPNs"),
        SkillTaxonomyNode("s4", "SQL & Relational Databases", "Technology", "Data Science & AI", listOf("SQL", "MySQL", "PostgreSQL"), listOf("B.Sc CS", "BCA"), "High Demand", "Database modeling, SQL queries, joins, indexes, and transaction management"),
        SkillTaxonomyNode("s5", "Android Development (Kotlin)", "Technology", "Mobile Development", listOf("Kotlin", "Android", "Jetpack Compose"), listOf("B.Tech CSE", "B.Sc CS"), "High Demand", "Modern Android app development using Jetpack Compose, Coroutines, and ViewModel"),
        SkillTaxonomyNode("s6", "AWS Cloud Infrastructure", "Technology", "Cloud Computing", listOf("AWS", "EC2", "S3"), listOf("B.Tech IT"), "High Demand", "EC2 provisioning, S3 bucket management, IAM policies, and VPC configuration"),

        // Data & AI
        SkillTaxonomyNode("s7", "Data Analysis with Pandas", "Technology", "Data Analytics", listOf("Pandas", "NumPy", "Data Analysis"), listOf("B.Sc Statistics", "B.Tech"), "High Demand", "Data cleaning, transformation, aggregation, and EDA in Python"),
        SkillTaxonomyNode("s8", "Machine Learning Fundamentals", "Technology", "AI & ML", listOf("Scikit-Learn", "ML", "Regression"), listOf("B.Tech AI"), "High Demand", "Supervised and unsupervised learning, model evaluation, and feature engineering"),
        SkillTaxonomyNode("s9", "Power BI & Dashboarding", "Business", "Data Analytics", listOf("PowerBI", "Dashboards"), listOf("B.Com", "BBA"), "Medium Demand", "Interactive business intelligence dashboards, DAX queries, and visual reporting"),

        // Government & Competitive Exams
        SkillTaxonomyNode("s10", "Quantitative Aptitude", "Academic", "Competitive Exams", listOf("Quant", "Aptitude"), listOf("MPSC", "UPSC", "Banking"), "High Demand", "Arithmetic, speed math, data interpretation, and problem solving"),
        SkillTaxonomyNode("s11", "Logical Reasoning", "Academic", "Competitive Exams", listOf("Reasoning", "Logic"), listOf("MPSC", "UPSC"), "High Demand", "Syllogisms, analytical reasoning, coding-decoding, and series completion"),
        SkillTaxonomyNode("s12", "General Awareness & Current Affairs", "Academic", "Competitive Exams", listOf("GK", "Current Affairs"), listOf("MPSC", "UPSC"), "High Demand", "Indian polity, Maharashtra history, economy, and national events"),

        // Business, Finance & Agriculture
        SkillTaxonomyNode("s13", "Tally PRIME & GST Accounting", "Business", "Finance & Accounting", listOf("Tally", "GST"), listOf("B.Com", "M.Com"), "High Demand", "Voucher entry, GST return computation, inventory management, and P&L statements"),
        SkillTaxonomyNode("s14", "Digital Agri-Tech & Smart Farming", "Agriculture", "Agri-Tech", listOf("Agri-Tech", "Precision Farming"), listOf("B.Sc Agriculture"), "High Demand", "IoT soil sensors, drone crop imaging, and agricultural supply chain software"),
        SkillTaxonomyNode("s15", "Digital Marketing & SEO", "Business", "Marketing", listOf("SEO", "Social Media"), listOf("BBA", "B.Com"), "High Demand", "On-page/off-page SEO, Google Ads, content marketing, and analytics")
    )

    fun searchSkills(query: String): List<SkillTaxonomyNode> {
        if (query.isBlank()) return allSkillsNodeList.take(6)
        val q = query.lowercase().trim()
        return allSkillsNodeList.filter {
            it.name.lowercase().contains(q) ||
            it.category.lowercase().contains(q) ||
            it.subCategory.lowercase().contains(q) ||
            it.description.lowercase().contains(q)
        }
    }
}
