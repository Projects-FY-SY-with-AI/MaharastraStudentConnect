package com.example.data.models

data class District(
    val id: String,
    val name: String,
    val division: String
)

data class Taluka(
    val id: String,
    val districtId: String,
    val name: String
)

object MaharashtraLocationService {
    val divisions = listOf(
        "Pune Division",
        "Konkan Division (Mumbai)",
        "Nagpur Division",
        "Chhatrapati Sambhajinagar Division",
        "Nashik Division",
        "Amravati Division"
    )

    val districts = listOf(
        // Pune Division
        District("dist_pune", "Pune", "Pune Division"),
        District("dist_satara", "Satara", "Pune Division"),
        District("dist_sangli", "Sangli", "Pune Division"),
        District("dist_solapur", "Solapur", "Pune Division"),
        District("dist_kolhapur", "Kolhapur", "Pune Division"),

        // Konkan Division
        District("dist_mumbai", "Mumbai City", "Konkan Division (Mumbai)"),
        District("dist_mumbai_sub", "Mumbai Suburban", "Konkan Division (Mumbai)"),
        District("dist_thane", "Thane", "Konkan Division (Mumbai)"),
        District("dist_palghar", "Palghar", "Konkan Division (Mumbai)"),
        District("dist_raigad", "Raigad", "Konkan Division (Mumbai)"),
        District("dist_ratnagiri", "Ratnagiri", "Konkan Division (Mumbai)"),
        District("dist_sindhudurg", "Sindhudurg", "Konkan Division (Mumbai)"),

        // Nashik Division
        District("dist_nashik", "Nashik", "Nashik Division"),
        District("dist_ahmednagar", "Ahilyanagar (Ahmednagar)", "Nashik Division"),
        District("dist_jalgaon", "Jalgaon", "Nashik Division"),
        District("dist_dhule", "Dhule", "Nashik Division"),
        District("dist_nandurbar", "Nandurbar", "Nashik Division"),

        // Chhatrapati Sambhajinagar Division
        District("dist_csam", "Chhatrapati Sambhajinagar", "Chhatrapati Sambhajinagar Division"),
        District("dist_jalna", "Jalna", "Chhatrapati Sambhajinagar Division"),
        District("dist_parbhani", "Parbhani", "Chhatrapati Sambhajinagar Division"),
        District("dist_hingoli", "Hingoli", "Chhatrapati Sambhajinagar Division"),
        District("dist_nanded", "Nanded", "Chhatrapati Sambhajinagar Division"),
        District("dist_beed", "Beed", "Chhatrapati Sambhajinagar Division"),
        District("dist_latur", "Latur", "Chhatrapati Sambhajinagar Division"),
        District("dist_dharashiv", "Dharashiv (Osmanabad)", "Chhatrapati Sambhajinagar Division"),

        // Nagpur Division
        District("dist_nagpur", "Nagpur", "Nagpur Division"),
        District("dist_wardha", "Wardha", "Nagpur Division"),
        District("dist_bhandara", "Bhandara", "Nagpur Division"),
        District("dist_gondia", "Gondia", "Nagpur Division"),
        District("dist_chandrapur", "Chandrapur", "Nagpur Division"),
        District("dist_gadchiroli", "Gadchiroli", "Nagpur Division"),

        // Amravati Division
        District("dist_amravati", "Amravati", "Amravati Division"),
        District("dist_akola", "Akola", "Amravati Division"),
        District("dist_yavatmal", "Yavatmal", "Amravati Division"),
        District("dist_buldhana", "Buldhana", "Amravati Division"),
        District("dist_washim", "Washim", "Amravati Division")
    )

    val talukasMap = mapOf(
        "dist_pune" to listOf(
            Taluka("tal_haveli", "dist_pune", "Haveli (Pune City)"),
            Taluka("tal_baramati", "dist_pune", "Baramati"),
            Taluka("tal_shirur", "dist_pune", "Shirur"),
            Taluka("tal_indapur", "dist_pune", "Indapur"),
            Taluka("tal_khed", "dist_pune", "Khed (Rajgurunagar)"),
            Taluka("tal_maval", "dist_pune", "Maval (Vadgaon)"),
            Taluka("tal_mulshi", "dist_pune", "Mulshi (Paud)"),
            Taluka("tal_purandar", "dist_pune", "Purandar (Saswad)"),
            Taluka("tal_daund", "dist_pune", "Daund"),
            Taluka("tal_junnar", "dist_pune", "Junnar"),
            Taluka("tal_ambegaon", "dist_pune", "Ambegaon (Ghodegaon)"),
            Taluka("tal_bhor", "dist_pune", "Bhor"),
            Taluka("tal_velhe", "dist_pune", "Velhe")
        ),
        "dist_mumbai" to listOf(
            Taluka("tal_mumbai_d1", "dist_mumbai", "South Mumbai (Fort / Colaba)"),
            Taluka("tal_mumbai_d2", "dist_mumbai", "Dadar - Byculla")
        ),
        "dist_mumbai_sub" to listOf(
            Taluka("tal_kurla", "dist_mumbai_sub", "Kurla"),
            Taluka("tal_andheri", "dist_mumbai_sub", "Andheri"),
            Taluka("tal_borivali", "dist_mumbai_sub", "Borivali")
        ),
        "dist_nagpur" to listOf(
            Taluka("tal_nagpur_urban", "dist_nagpur", "Nagpur Urban"),
            Taluka("tal_nagpur_rural", "dist_nagpur", "Nagpur Rural"),
            Taluka("tal_ramtek", "dist_nagpur", "Ramtek"),
            Taluka("tal_kamptee", "dist_nagpur", "Kamptee"),
            Taluka("tal_hingna", "dist_nagpur", "Hingna"),
            Taluka("tal_katol", "dist_nagpur", "Katol"),
            Taluka("tal_umred", "dist_nagpur", "Umred")
        ),
        "dist_nashik" to listOf(
            Taluka("tal_nashik_city", "dist_nashik", "Nashik City"),
            Taluka("tal_malegaon", "dist_nashik", "Malegaon"),
            Taluka("tal_sinnar", "dist_nashik", "Sinnar"),
            Taluka("tal_niphad", "dist_nashik", "Niphad"),
            Taluka("tal_yeola", "dist_nashik", "Yeola"),
            Taluka("tal_dindori", "dist_nashik", "Dindori"),
            Taluka("tal_igatpuri", "dist_nashik", "Igatpuri")
        ),
        "dist_csam" to listOf(
            Taluka("tal_csam_city", "dist_csam", "Chhatrapati Sambhajinagar City"),
            Taluka("tal_paithan", "dist_csam", "Paithan"),
            Taluka("tal_vaijapur", "dist_csam", "Vaijapur"),
            Taluka("tal_gangapur", "dist_csam", "Gangapur"),
            Taluka("tal_sillod", "dist_csam", "Sillod"),
            Taluka("tal_kannad", "dist_csam", "Kannad")
        ),
        "dist_thane" to listOf(
            Taluka("tal_thane_city", "dist_thane", "Thane"),
            Taluka("tal_kalyan", "dist_thane", "Kalyan"),
            Taluka("tal_bhiwandi", "dist_thane", "Bhiwandi"),
            Taluka("tal_ulhasnagar", "dist_thane", "Ulhasnagar"),
            Taluka("tal_ambarnath", "dist_thane", "Ambarnath"),
            Taluka("tal_murbad", "dist_thane", "Murbad"),
            Taluka("tal_shahapur", "dist_thane", "Shahapur")
        ),
        "dist_kolhapur" to listOf(
            Taluka("tal_karvir", "dist_kolhapur", "Karvir (Kolhapur)"),
            Taluka("tal_hatkanangale", "dist_kolhapur", "Hatkanangale"),
            Taluka("tal_shirol", "dist_kolhapur", "Shirol"),
            Taluka("tal_radhanagari", "dist_kolhapur", "Radhanagari"),
            Taluka("tal_panhala", "dist_kolhapur", "Panhala"),
            Taluka("tal_kagal", "dist_kolhapur", "Kagal")
        ),
        "dist_amravati" to listOf(
            Taluka("tal_amravati_city", "dist_amravati", "Amravati City"),
            Taluka("tal_achlapur", "dist_amravati", "Achalpur"),
            Taluka("tal_chandur_rly", "dist_amravati", "Chandur Railway"),
            Taluka("tal_morshi", "dist_amravati", "Morshi"),
            Taluka("tal_warud", "dist_amravati", "Warud")
        ),
        "dist_solapur" to listOf(
            Taluka("tal_solapur_north", "dist_solapur", "Solapur North"),
            Taluka("tal_solapur_south", "dist_solapur", "Solapur South"),
            Taluka("tal_pandharpur", "dist_solapur", "Pandharpur"),
            Taluka("tal_barshi", "dist_solapur", "Barshi"),
            Taluka("tal_akkalkot", "dist_solapur", "Akkalkot")
        ),
        "dist_ahmednagar" to listOf(
            Taluka("tal_ahmednagar_city", "dist_ahmednagar", "Ahilyanagar (Ahmednagar)"),
            Taluka("tal_shrirampur", "dist_ahmednagar", "Shrirampur"),
            Taluka("tal_sangamner", "dist_ahmednagar", "Sangamner"),
            Taluka("tal_rahata", "dist_ahmednagar", "Rahata (Shirdi)"),
            Taluka("tal_kopargaon", "dist_ahmednagar", "Kopargaon"),
            Taluka("tal_shevgaon", "dist_ahmednagar", "Shevgaon")
        )
    )

    fun getTalukasForDistrict(districtName: String): List<Taluka> {
        val dist = districts.find { it.name.equals(districtName, ignoreCase = true) || it.name.contains(districtName, ignoreCase = true) }
        return if (dist != null) {
            talukasMap[dist.id] ?: listOf(
                Taluka("tal_${dist.id}_1", dist.id, "${dist.name} Central"),
                Taluka("tal_${dist.id}_2", dist.id, "${dist.name} North"),
                Taluka("tal_${dist.id}_3", dist.id, "${dist.name} South")
            )
        } else {
            listOf(Taluka("tal_default", "dist_default", "$districtName Central"))
        }
    }

    fun isNearbyOrSameDivision(studentDistrict: String, opportunityDistrict: String): Boolean {
        if (studentDistrict.equals(opportunityDistrict, ignoreCase = true)) return true
        val d1 = districts.find { it.name.equals(studentDistrict, ignoreCase = true) || it.name.contains(studentDistrict, ignoreCase = true) }
        val d2 = districts.find { it.name.equals(opportunityDistrict, ignoreCase = true) || it.name.contains(opportunityDistrict, ignoreCase = true) }
        return d1 != null && d2 != null && d1.division == d2.division
    }
}

