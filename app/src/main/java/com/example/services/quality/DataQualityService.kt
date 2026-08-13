package com.example.services.quality

import com.example.data.models.DataConfidence
import com.example.data.models.DataSourceInfo
import com.example.data.models.SourceHealth
import com.example.data.models.SourceHealthStatus
import com.example.data.models.SourceType
import com.example.data.models.SourceVerificationStatus

class DataQualityService {

    fun evaluateSourceQuality(sourceInfo: DataSourceInfo): DataConfidence {
        return when {
            sourceInfo.verificationStatus == SourceVerificationStatus.VERIFIED &&
                    (sourceInfo.sourceType == SourceType.GOVERNMENT_PORTAL || sourceInfo.sourceType == SourceType.UNIVERSITY_PORTAL) -> {
                DataConfidence.HIGH
            }
            sourceInfo.verificationStatus == SourceVerificationStatus.LIKELY_VERIFIED ||
                    sourceInfo.sourceType == SourceType.COLLEGE_WEBSITE -> {
                DataConfidence.MEDIUM
            }
            else -> {
                DataConfidence.LOW
            }
        }
    }

    fun getSourceHealthStatus(sourceName: String): SourceHealth {
        return SourceHealth(
            sourceName = sourceName,
            status = SourceHealthStatus.ACTIVE,
            lastSuccessfulFetch = "13 Aug 2026, 03:30 PM"
        )
    }
}
