package com.example.services.organization

import com.example.data.models.OrganizationVerificationRecord
import java.util.Date

class VerificationExpiryEngine {

    fun checkVerificationValidity(record: OrganizationVerificationRecord): OrganizationVerificationRecord {
        val now = System.currentTimeMillis()
        val isExpired = record.validUntil < now
        val daysUntilExpiry = ((record.validUntil - now) / (1000 * 60 * 60 * 24)).toInt()
        val requiresReverification = daysUntilExpiry <= 30

        return record.copy(
            isExpired = isExpired,
            requiresReverification = requiresReverification
        )
    }
}
