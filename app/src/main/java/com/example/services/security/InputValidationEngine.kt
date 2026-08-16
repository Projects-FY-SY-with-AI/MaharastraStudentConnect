package com.example.services.security

import com.example.data.models.InputValidationResult

/**
 * Phase 14 Centralized Input Validation Engine
 * Enforces strict, consistent validation rules across all student & organization inputs.
 */
object InputValidationEngine {

    private val EMAIL_REGEX = Regex("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,63}$")
    private val PHONE_MH_REGEX = Regex("^(?:\\+91|91|0)?[6-9]\\d{9}$")
    private val SAFE_ID_REGEX = Regex("^[a-zA-Z0-9_-]{3,64}$")
    private val URL_STRICT_REGEX = Regex("^(https)://[a-zA-Z0-9.-]+(?:\\.[a-zA-Z]{2,})+(/[a-zA-Z0-9._~:/?#\\[\\]@!$&'()*+,;=-]*)?$")

    fun validateText(input: String?, minLength: Int = 1, maxLength: Int = 500, fieldName: String = "Text"): InputValidationResult {
        if (input.isNullOrBlank()) {
            return if (minLength > 0) {
                InputValidationResult(false, "", listOf("$fieldName cannot be empty."))
            } else {
                InputValidationResult(true, "", emptyList())
            }
        }

        val trimmed = input.trim()
        val errors = mutableListOf<String>()

        if (trimmed.length < minLength) {
            errors.add("$fieldName must be at least $minLength characters.")
        }
        if (trimmed.length > maxLength) {
            errors.add("$fieldName cannot exceed $maxLength characters (currently ${trimmed.length}).")
        }

        return InputValidationResult(
            isValid = errors.isEmpty(),
            sanitizedValue = trimmed,
            validationErrors = errors
        )
    }

    fun validateEmail(email: String?): InputValidationResult {
        if (email.isNullOrBlank()) {
            return InputValidationResult(false, "", listOf("Email address is required."))
        }
        val clean = email.trim().lowercase()
        val isValid = EMAIL_REGEX.matches(clean)
        return if (isValid) {
            InputValidationResult(true, clean, emptyList())
        } else {
            InputValidationResult(false, clean, listOf("Please enter a valid email address (e.g. name@college.ac.in)."))
        }
    }

    fun validatePhone(phone: String?): InputValidationResult {
        if (phone.isNullOrBlank()) {
            return InputValidationResult(false, "", listOf("Mobile number is required."))
        }
        val clean = phone.replace(Regex("[\\s-]"), "")
        val isValid = PHONE_MH_REGEX.matches(clean)
        return if (isValid) {
            InputValidationResult(true, clean, emptyList())
        } else {
            InputValidationResult(false, clean, listOf("Please enter a valid 10-digit Indian mobile number starting with 6, 7, 8, or 9."))
        }
    }

    fun validateOrganizationName(orgName: String?): InputValidationResult {
        val res = validateText(orgName, minLength = 3, maxLength = 120, fieldName = "Organization Name")
        if (!res.isValid) return res

        val clean = res.sanitizedValue
        val errors = mutableListOf<String>()
        if (clean.matches(Regex("^[0-9]+$"))) {
            errors.add("Organization name cannot be solely numbers.")
        }
        return InputValidationResult(errors.isEmpty(), clean, errors)
    }

    fun validateSafeId(id: String?, fieldName: String = "Identifier"): InputValidationResult {
        if (id.isNullOrBlank()) {
            return InputValidationResult(false, "", listOf("$fieldName is required."))
        }
        val clean = id.trim()
        val isValid = SAFE_ID_REGEX.matches(clean)
        return if (isValid) {
            InputValidationResult(true, clean, emptyList())
        } else {
            InputValidationResult(false, clean, listOf("$fieldName contains invalid characters. Use alphanumeric, dash, or underscore only."))
        }
    }

    fun validateNumericRange(value: Double?, min: Double, max: Double, fieldName: String): InputValidationResult {
        if (value == null) {
            return InputValidationResult(false, "", listOf("$fieldName must be a numeric value."))
        }
        return if (value in min..max) {
            InputValidationResult(true, value.toString(), emptyList())
        } else {
            InputValidationResult(false, value.toString(), listOf("$fieldName must be between $min and $max."))
        }
    }
}
