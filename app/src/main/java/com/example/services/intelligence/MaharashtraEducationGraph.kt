package com.example.services.intelligence

import com.example.data.models.*

class MaharashtraEducationGraph {

    fun getEcosystemNodes(): List<MaharashtraEducationGraphNode> {
        return listOf(
            MaharashtraEducationGraphNode("node_pune", "Pune District", "DISTRICT"),
            MaharashtraEducationGraphNode("node_mumbai", "Mumbai District", "DISTRICT"),
            MaharashtraEducationGraphNode("node_sppu", "Savitribai Phule Pune University", "UNIVERSITY"),
            MaharashtraEducationGraphNode("node_mu", "University of Mumbai", "UNIVERSITY"),
            MaharashtraEducationGraphNode("node_coep", "COEP Technological University", "COLLEGE"),
            MaharashtraEducationGraphNode("node_fergusson", "Fergusson College Pune", "COLLEGE"),
            MaharashtraEducationGraphNode("node_bsc_cs", "B.Sc Computer Science", "COURSE"),
            MaharashtraEducationGraphNode("node_btech", "B.Tech Information Technology", "COURSE"),
            MaharashtraEducationGraphNode("node_cyber_analyst", "Cybersecurity Analyst", "CAREER"),
            MaharashtraEducationGraphNode("node_skill_linux", "Linux System Administration", "SKILL"),
            MaharashtraEducationGraphNode("node_skill_python", "Python Programming", "SKILL"),
            MaharashtraEducationGraphNode("node_ind_it", "Information Technology & Services", "INDUSTRY"),
            MaharashtraEducationGraphNode("node_org_cybershield", "CyberShield India", "ORGANIZATION"),
            MaharashtraEducationGraphNode("node_opp_soc_intern", "SOC Analyst Internship", "OPPORTUNITY"),
            MaharashtraEducationGraphNode("node_sch_shahu", "Rajarshi Shahu Maharaj Scholarship", "SCHOLARSHIP")
        )
    }

    fun getEcosystemEdges(): List<MaharashtraEducationGraphEdge> {
        return listOf(
            MaharashtraEducationGraphEdge("node_pune", "node_sppu", "LOCATED_IN"),
            MaharashtraEducationGraphEdge("node_sppu", "node_coep", "AFFILIATES"),
            MaharashtraEducationGraphEdge("node_coep", "node_btech", "OFFERS"),
            MaharashtraEducationGraphEdge("node_fergusson", "node_bsc_cs", "OFFERS"),
            MaharashtraEducationGraphEdge("node_bsc_cs", "node_skill_linux", "DEVELOPS"),
            MaharashtraEducationGraphEdge("node_bsc_cs", "node_skill_python", "DEVELOPS"),
            MaharashtraEducationGraphEdge("node_skill_linux", "node_cyber_analyst", "REQUIRED_BY"),
            MaharashtraEducationGraphEdge("node_cyber_analyst", "node_ind_it", "ASSOCIATED_WITH"),
            MaharashtraEducationGraphEdge("node_org_cybershield", "node_opp_soc_intern", "PUBLISHES"),
            MaharashtraEducationGraphEdge("node_opp_soc_intern", "node_skill_linux", "REQUIRES"),
            MaharashtraEducationGraphEdge("node_sch_shahu", "node_bsc_cs", "SUPPORTS")
        )
    }
}
