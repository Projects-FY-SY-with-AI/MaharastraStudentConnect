package com.example.data.repository

import com.example.data.models.*

class PrivateScholarshipRepository {

    private val privateScholarshipCatalog: List<PrivateScholarship> = listOf(
        PrivateScholarship(
            id = "pvt_lila_1",
            title = "Lila Poonawalla Foundation Undergraduate Scholarship for Women",
            organizationName = "Lila Poonawalla Foundation (LPF)",
            foundationType = FoundationType.NGO,
            registrationNumber = "E-1823 (Pune)",
            officialWebsite = "https://lilapoonawallafoundation.com",
            contactEmail = "lpf@lilapoonawallafoundation.com",
            contactPhone = "+91 20 26860268",
            verificationLevel = TrustVerificationLevel.VERIFIED_OFFICIAL,
            verificationNotes = "Official Charity Trust Maharashtra. Verified FCRA & 80G registration.",
            district = "Pune",
            state = "Maharashtra",
            estimatedBenefit = "₹60,000 / Year + Personal Grooming & Skill Training",
            annualFundBudget = "₹12 Crore / Year",
            applicationDeadline = "15 Sep 2026",
            description = "Merit-cum-means scholarship exclusively supporting female students pursuing B.Sc, B.E, or Science degrees in Pune/Amravati/Nagpur.",
            requirements = listOf(
                ScholarshipRequirement(
                    id = "req_lila_inc",
                    requirementType = "INCOME",
                    ruleDescription = "Family annual income must be under ₹3,50,000.",
                    isMandatory = true,
                    maxIncome = 350000.0,
                    provenance = RequirementProvenance(
                        sourceUrl = "https://lilapoonawallafoundation.com/eligibility",
                        sourceOrganization = "Lila Poonawalla Foundation",
                        extractedText = "Maximum family income limit is Rs. 3.5 Lakhs per annum supported by Tahsildar income certificate."
                    )
                ),
                ScholarshipRequirement(
                    id = "req_lila_acad",
                    requirementType = "ACADEMIC",
                    ruleDescription = "Minimum 70% in 12th Board / Previous Semester.",
                    isMandatory = true,
                    minPercentage = 70.0,
                    provenance = RequirementProvenance(
                        sourceUrl = "https://lilapoonawallafoundation.com/eligibility",
                        sourceOrganization = "Lila Poonawalla Foundation",
                        extractedText = "Student must have secured minimum 70% in Class 12 or diploma examination."
                    )
                ),
                ScholarshipRequirement(
                    id = "req_lila_loc",
                    requirementType = "LOCATION",
                    ruleDescription = "Must be studying in Pune, Amravati, Wardha, or Nagpur district.",
                    isMandatory = true,
                    restrictedDistricts = listOf("Pune", "Amravati", "Wardha", "Nagpur"),
                    provenance = RequirementProvenance(
                        sourceUrl = "https://lilapoonawallafoundation.com/guidelines",
                        sourceOrganization = "Lila Poonawalla Foundation",
                        extractedText = "Scholarship is restricted to students enrolled in accredited colleges within Pune and select district jurisdictions."
                    )
                )
            ),
            applicationProcessUrl = "https://lilapoonawallafoundation.com/apply"
        ),
        PrivateScholarship(
            id = "pvt_persistent_2",
            title = "Kiran Girls Scholarship Program (Persistent Foundation)",
            organizationName = "Persistent Foundation",
            foundationType = FoundationType.CORPORATE_CSR,
            registrationNumber = "U74999PN2009NPL133501",
            officialWebsite = "https://persistentfoundation.org",
            contactEmail = "persistent_foundation@persistent.com",
            contactPhone = "+91 20 67030000",
            verificationLevel = TrustVerificationLevel.VERIFIED_OFFICIAL,
            verificationNotes = "Persistent Systems CSR Arm. Verified MCA CSR portal record.",
            district = "Pune",
            state = "Maharashtra",
            estimatedBenefit = "₹40,000 / Year + Laptop Support + Mentorship",
            annualFundBudget = "₹5 Crore / Year",
            applicationDeadline = "31 Aug 2026",
            description = "Supports meritorious girls in 1st/2nd year Computer Science, IT, or BCA in Maharashtra colleges.",
            requirements = listOf(
                ScholarshipRequirement(
                    id = "req_pf_inc",
                    requirementType = "INCOME",
                    ruleDescription = "Family annual income limit ₹5,00,000.",
                    isMandatory = true,
                    maxIncome = 500000.0,
                    provenance = RequirementProvenance(
                        sourceUrl = "https://persistentfoundation.org/kiran-scholarship",
                        sourceOrganization = "Persistent Foundation",
                        extractedText = "Gross family income should not exceed Rs 5.0 Lakhs per year."
                    )
                ),
                ScholarshipRequirement(
                    id = "req_pf_acad",
                    requirementType = "ACADEMIC",
                    ruleDescription = "Minimum 70% in 10th & 12th exams.",
                    isMandatory = true,
                    minPercentage = 70.0,
                    provenance = RequirementProvenance(
                        sourceUrl = "https://persistentfoundation.org/kiran-scholarship",
                        sourceOrganization = "Persistent Foundation",
                        extractedText = "Minimum 70% aggregate in 10th and 12th standard."
                    )
                )
            ),
            applicationProcessUrl = "https://persistentfoundation.org/apply-kiran"
        ),
        PrivateScholarship(
            id = "pvt_tata_3",
            title = "Tata Trusts Means Grant for Higher Education",
            organizationName = "Tata Trusts",
            foundationType = FoundationType.EDUCATIONAL_FOUNDATION,
            registrationNumber = "PTR-1209 (Mumbai)",
            officialWebsite = "https://tatatrusts.org",
            contactEmail = "igp@tatatrusts.org",
            verificationLevel = TrustVerificationLevel.VERIFIED_OFFICIAL,
            verificationNotes = "Official Tata Trusts Portal. FCRA compliant.",
            district = "Mumbai",
            state = "Maharashtra",
            estimatedBenefit = "Up to 80% Tuition Fee Reimbursement",
            applicationDeadline = "10 Oct 2026",
            description = "Financial assistance for undergraduate science, engineering, and vocational degree students in Maharashtra.",
            requirements = listOf(
                ScholarshipRequirement(
                    id = "req_tata_inc",
                    requirementType = "INCOME",
                    ruleDescription = "Annual family income under ₹4,50,000.",
                    isMandatory = true,
                    maxIncome = 450000.0,
                    provenance = RequirementProvenance(
                        sourceUrl = "https://tatatrusts.org/grants-and-grants-in-aid/individual-grants",
                        sourceOrganization = "Tata Trusts",
                        extractedText = "Family income certificate required demonstrating annual income <= 4.5 Lakhs."
                    )
                )
            ),
            applicationProcessUrl = "https://igp.tatatrusts.org"
        )
    )

    fun getPrivateScholarships(): List<PrivateScholarship> = privateScholarshipCatalog

    fun searchPrivateScholarships(query: String, district: String = "Pune"): List<PrivateScholarship> {
        val q = query.trim().lowercase()
        return privateScholarshipCatalog.filter { sch ->
            val matchesQuery = q.isEmpty() || sch.title.lowercase().contains(q) || sch.organizationName.lowercase().contains(q)
            val matchesDistrict = sch.district.equals(district, ignoreCase = true) || sch.state == "Maharashtra"
            matchesQuery && matchesDistrict
        }
    }
}
