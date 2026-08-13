package com.example.services.profile

import com.example.data.models.StudentProfile

enum class OnboardingStep(val title: String, val isMandatory: Boolean) {
    BASIC_ACADEMIC_IDENTITY("Academic Identity", isMandatory = true),
    CATEGORY_AND_INCOME("Category & Income", isMandatory = false),
    SKILLS_AND_LOCATION("Location & Skills", isMandatory = false),
    DOCUMENT_VAULT_INIT("Document Vault", isMandatory = false)
}

data class AdaptiveOnboardingState(
    val currentStep: OnboardingStep = OnboardingStep.BASIC_ACADEMIC_IDENTITY,
    val isCompleted: Boolean = false,
    val skippedSteps: List<OnboardingStep> = emptyList()
)

class AdaptiveOnboardingManager {

    private var onboardingState = AdaptiveOnboardingState()

    fun getCurrentStep() = onboardingState.currentStep

    fun isCompleted() = onboardingState.isCompleted

    fun proceedToNextStep(profile: StudentProfile): AdaptiveOnboardingState {
        val nextStep = when (onboardingState.currentStep) {
            OnboardingStep.BASIC_ACADEMIC_IDENTITY -> OnboardingStep.CATEGORY_AND_INCOME
            OnboardingStep.CATEGORY_AND_INCOME -> OnboardingStep.SKILLS_AND_LOCATION
            OnboardingStep.SKILLS_AND_LOCATION -> OnboardingStep.DOCUMENT_VAULT_INIT
            OnboardingStep.DOCUMENT_VAULT_INIT -> {
                onboardingState = onboardingState.copy(isCompleted = true)
                return onboardingState
            }
        }
        onboardingState = onboardingState.copy(currentStep = nextStep)
        return onboardingState
    }

    fun skipCurrentStep(): AdaptiveOnboardingState {
        val stepToSkip = onboardingState.currentStep
        if (stepToSkip.isMandatory) {
            // Cannot skip mandatory initial identity
            return onboardingState
        }

        val updatedSkipped = onboardingState.skippedSteps + stepToSkip
        val nextStep = when (stepToSkip) {
            OnboardingStep.CATEGORY_AND_INCOME -> OnboardingStep.SKILLS_AND_LOCATION
            OnboardingStep.SKILLS_AND_LOCATION -> OnboardingStep.DOCUMENT_VAULT_INIT
            OnboardingStep.DOCUMENT_VAULT_INIT -> {
                onboardingState = onboardingState.copy(isCompleted = true, skippedSteps = updatedSkipped)
                return onboardingState
            }
            else -> stepToSkip
        }

        onboardingState = onboardingState.copy(
            currentStep = nextStep,
            skippedSteps = updatedSkipped
        )
        return onboardingState
    }

    fun completeOnboarding() {
        onboardingState = onboardingState.copy(isCompleted = true)
    }
}
