package com.example.services.search

import com.example.data.models.College
import com.example.data.models.Opportunity
import com.example.data.models.Scholarship
import com.example.ui.components.SearchResult

class GlobalSearchService {
    fun search(
        query: String,
        scholarships: List<Scholarship>,
        colleges: List<College>,
        opportunities: List<Opportunity>
    ): List<SearchResult> {
        if (query.trim().isEmpty()) return emptyList()
        val q = query.trim().lowercase()

        val results = mutableListOf<SearchResult>()

        // 1. Scholarships
        scholarships.filter {
            it.name.lowercase().contains(q) || it.provider.lowercase().contains(q) || it.categoryTag.lowercase().contains(q)
        }.forEach { sch ->
            results.add(
                SearchResult(
                    id = sch.id,
                    category = "Scholarship",
                    title = sch.name,
                    subtitle = "${sch.provider} • ${sch.categoryTag}",
                    badge = "${sch.matchPercentage}% Match"
                )
            )
        }

        // 2. Colleges
        colleges.filter {
            it.name.lowercase().contains(q) || it.district.lowercase().contains(q) || it.collegeType.lowercase().contains(q)
        }.forEach { col ->
            results.add(
                SearchResult(
                    id = col.id,
                    category = "College",
                    title = col.name,
                    subtitle = "${col.collegeType} • ${col.district}, MH",
                    badge = "${col.rating} ★"
                )
            )
        }

        // 3. Opportunities
        opportunities.filter {
            it.title.lowercase().contains(q) || it.organization.lowercase().contains(q) || it.category.lowercase().contains(q)
        }.forEach { opp ->
            results.add(
                SearchResult(
                    id = opp.id,
                    category = "Opportunity",
                    title = opp.title,
                    subtitle = "${opp.organization} • ${opp.earnings}",
                    badge = "${opp.matchPercentage}% Match"
                )
            )
        }

        return results
    }
}
