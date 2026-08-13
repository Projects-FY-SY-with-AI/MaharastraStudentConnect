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
        District("dist_pune", "Pune", "Pune Division"),
        District("dist_mumbai", "Mumbai City", "Konkan Division (Mumbai)"),
        District("dist_mumbai_sub", "Mumbai Suburban", "Konkan Division (Mumbai)"),
        District("dist_nagpur", "Nagpur", "Nagpur Division"),
        District("dist_nashik", "Nashik", "Nashik Division"),
        District("dist_csam", "Chhatrapati Sambhajinagar", "Chhatrapati Sambhajinagar Division"),
        District("dist_thane", "Thane", "Konkan Division (Mumbai)"),
        District("dist_kolhapur", "Kolhapur", "Pune Division"),
        District("dist_satara", "Satara", "Pune Division"),
        District("dist_solapur", "Solapur", "Pune Division"),
        District("dist_ahmednagar", "Ahilyanagar (Ahmednagar)", "Nashik Division"),
        District("dist_amravati", "Amravati", "Amravati Division")
    )

    val talukasMap = mapOf(
        "dist_pune" to listOf(
            Taluka("tal_haveli", "dist_pune", "Haveli (Pune City)"),
            Taluka("tal_baramati", "dist_pune", "Baramati"),
            Taluka("tal_shirur", "dist_pune", "Shirur"),
            Taluka("tal_indapur", "dist_pune", "Indapur"),
            Taluka("tal_khed", "dist_pune", "Khed"),
            Taluka("tal_maval", "dist_pune", "Maval"),
            Taluka("tal_mulshi", "dist_pune", "Mulshi"),
            Taluka("tal_purandar", "dist_pune", "Purandar")
        ),
        "dist_mumbai" to listOf(
            Taluka("tal_mumbai_d1", "dist_mumbai", "South Mumbai"),
            Taluka("tal_mumbai_d2", "dist_mumbai", "Dadar - Colaba")
        ),
        "dist_nagpur" to listOf(
            Taluka("tal_nagpur_urban", "dist_nagpur", "Nagpur Urban"),
            Taluka("tal_ramtek", "dist_nagpur", "Ramtek"),
            Taluka("tal_kamptee", "dist_nagpur", "Kamptee")
        ),
        "dist_nashik" to listOf(
            Taluka("tal_nashik_city", "dist_nashik", "Nashik City"),
            Taluka("tal_malegaon", "dist_nashik", "Malegaon"),
            Taluka("tal_sinnar", "dist_nashik", "Sinnar")
        )
    )

    fun getTalukasForDistrict(districtName: String): List<Taluka> {
        val dist = districts.find { it.name.equals(districtName, ignoreCase = true) }
        return if (dist != null) {
            talukasMap[dist.id] ?: listOf(Taluka("tal_default", dist.id, "$districtName Central"))
        } else {
            listOf(Taluka("tal_default", "dist_default", "$districtName Central"))
        }
    }
}
