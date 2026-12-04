package com.vghost.dairysathiapp.ui.onboarding

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.repository.RoomOnboardingRepository
import com.vghost.dairysathiapp.domain.model.BarnLocale
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

enum class OnboardingLaunchAction {
    ADD_FIRST_ANIMAL,
    RESTORE_BACKUP,
    DISMISS_TO_HOME
}

@Immutable
data class OnboardingState(
    val step: Int = 1,
    val selectedLocale: BarnLocale = BarnLocale.GU,
    val ownerName: String = "",
    val farmName: String = "",
    val village: String = "",
    val coopName: String = "",
    val showSpotlight: Boolean = false,
    val spotlightStep: Int = 1,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
) {
    val canProceed: Boolean
        get() = when (step) {
            1 -> true
            2 -> ownerName.trim().length >= 2
            else -> !isSubmitting
        }

    val resolvedFarmName: String
        get() = farmName.trim().ifBlank { "${ownerName.trim()}'s Farm" }
}

sealed interface OnboardingAction {
    data class SelectLocale(val locale: BarnLocale) : OnboardingAction
    data class UpdateOwnerName(val value: String) : OnboardingAction
    data class UpdateFarmName(val value: String) : OnboardingAction
    data class UpdateVillage(val value: String) : OnboardingAction
    data class UpdateCoopName(val value: String) : OnboardingAction
    data object NextStep : OnboardingAction
    data object PreviousStep : OnboardingAction
    data object StartSpotlight : OnboardingAction
    data object NextSpotlightStep : OnboardingAction
    data object DismissSpotlight : OnboardingAction
    data class LaunchSelected(val launchAction: OnboardingLaunchAction) : OnboardingAction
}

sealed interface OnboardingEvent {
    data class Completed(
        val farmer: FarmerEntity,
        val launchAction: OnboardingLaunchAction
    ) : OnboardingEvent
}

class OnboardingViewModel(
    private val repository: RoomOnboardingRepository
) : ViewModel() {

    private val _state = mutableStateOf(OnboardingState())
    val state: State<OnboardingState> = _state

    private val _events = Channel<OnboardingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: OnboardingAction) {
        when (action) {
            is OnboardingAction.SelectLocale -> {
                _state.value = _state.value.copy(selectedLocale = action.locale)
                viewModelScope.launch { repository.updateLocale(action.locale) }
            }
            is OnboardingAction.UpdateOwnerName -> {
                _state.value = _state.value.copy(ownerName = action.value, errorMessage = null)
            }
            is OnboardingAction.UpdateFarmName -> {
                _state.value = _state.value.copy(farmName = action.value)
            }
            is OnboardingAction.UpdateVillage -> {
                _state.value = _state.value.copy(village = action.value)
            }
            is OnboardingAction.UpdateCoopName -> {
                _state.value = _state.value.copy(coopName = action.value)
            }
            OnboardingAction.NextStep -> {
                val current = _state.value
                if (current.canProceed && current.step < 3) {
                    _state.value = current.copy(step = current.step + 1)
                }
            }
            OnboardingAction.PreviousStep -> {
                val current = _state.value
                if (current.step > 1) {
                    _state.value = current.copy(step = current.step - 1)
                }
            }
            OnboardingAction.StartSpotlight -> {
                _state.value = _state.value.copy(showSpotlight = true, spotlightStep = 1)
            }
            OnboardingAction.NextSpotlightStep -> {
                val current = _state.value
                if (current.spotlightStep < 4) {
                    _state.value = current.copy(spotlightStep = current.spotlightStep + 1)
                } else {
                    _state.value = current.copy(showSpotlight = false, spotlightStep = 1)
                }
            }
            OnboardingAction.DismissSpotlight -> {
                _state.value = _state.value.copy(showSpotlight = false, spotlightStep = 1)
            }
            is OnboardingAction.LaunchSelected -> submitOnboarding(action.launchAction)
        }
    }

    private fun submitOnboarding(launchAction: OnboardingLaunchAction) {
        val current = _state.value
        if (current.isSubmitting || current.ownerName.trim().length < 2) return
        _state.value = current.copy(isSubmitting = true, errorMessage = null)

        viewModelScope.launch {
            val result = repository.completeOnboarding(
                locale = current.selectedLocale,
                ownerName = current.ownerName,
                farmName = current.farmName,
                village = current.village,
                coopName = current.coopName
            )
            result.fold(
                onSuccess = { farmer ->
                    _state.value = _state.value.copy(isSubmitting = false)
                    _events.send(OnboardingEvent.Completed(farmer, launchAction))
                },
                onFailure = { error ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        errorMessage = error.message
                    )
                }
            )
        }
    }
}
