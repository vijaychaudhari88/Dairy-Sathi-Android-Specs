package com.vghost.dairysathiapp.ui.applock

import android.app.Activity
import android.os.Build
import android.view.WindowManager
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vghost.dairysathiapp.data.repository.AppLockVerifyResult
import com.vghost.dairysathiapp.data.repository.RoomAppLockRepository
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import kotlinx.coroutines.launch

object AppLockWindowPolicy {
    fun applyRecentsPrivacy(activity: Activity, pinEnabled: Boolean) {
        if (pinEnabled) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setRecentsScreenshotEnabled(!pinEnabled)
        }
    }
}

@Immutable
data class AppLockState(
    val isLocked: Boolean = false,
    val pinEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val biometricAvailable: Boolean = false,
    val enteredPin: String = "",
    val remainingAttempts: Int = RoomAppLockRepository.MAX_FAILED_ATTEMPTS,
    val lockoutRemainingSec: Long = 0L,
    val errorKey: String? = null
)

sealed interface AppLockAction {
    data class DigitPressed(val digit: Int) : AppLockAction
    data object BackspacePressed : AppLockAction
    data object ClearPressed : AppLockAction
    data object BiometricSucceeded : AppLockAction
    data object RefreshLockState : AppLockAction
}

class AppLockViewModel(
    private val repository: RoomAppLockRepository,
    private val biometricAvailable: Boolean
) : ViewModel() {

    private val _state = mutableStateOf(AppLockState(biometricAvailable = biometricAvailable))
    val state: State<AppLockState> = _state

    init {
        refreshFromStore()
    }

    fun onAction(action: AppLockAction) {
        when (action) {
            is AppLockAction.DigitPressed -> handleDigit(action.digit)
            AppLockAction.BackspacePressed -> {
                val cur = _state.value
                if (cur.enteredPin.isNotEmpty() && cur.lockoutRemainingSec == 0L) {
                    _state.value = cur.copy(enteredPin = cur.enteredPin.dropLast(1), errorKey = null)
                }
            }
            AppLockAction.ClearPressed -> {
                _state.value = _state.value.copy(enteredPin = "", errorKey = null)
            }
            AppLockAction.BiometricSucceeded -> {
                viewModelScope.launch {
                    applyVerifyResult(repository.unlockWithBiometric())
                }
            }
            AppLockAction.RefreshLockState -> refreshFromStore()
        }
    }

    private fun handleDigit(digit: Int) {
        val current = _state.value
        if (current.lockoutRemainingSec > 0L) return
        if (digit !in 0..9) return
        val nextPin = (current.enteredPin + digit.toString()).take(RoomAppLockRepository.PIN_LENGTH)
        _state.value = current.copy(enteredPin = nextPin, errorKey = null)
        if (nextPin.length == RoomAppLockRepository.PIN_LENGTH) {
            viewModelScope.launch {
                applyVerifyResult(repository.verifyPin(nextPin))
            }
        }
    }

    private fun applyVerifyResult(result: AppLockVerifyResult) {
        when (result) {
            AppLockVerifyResult.Unlocked -> {
                _state.value = _state.value.copy(
                    isLocked = false,
                    enteredPin = "",
                    remainingAttempts = RoomAppLockRepository.MAX_FAILED_ATTEMPTS,
                    lockoutRemainingSec = 0L,
                    errorKey = null
                )
            }
            is AppLockVerifyResult.WrongPin -> {
                _state.value = _state.value.copy(
                    isLocked = true,
                    enteredPin = "",
                    remainingAttempts = result.remainingAttempts,
                    errorKey = BarnStringKeys.APPLOCK_WRONG_PIN
                )
            }
            is AppLockVerifyResult.LockedOut -> {
                _state.value = _state.value.copy(
                    isLocked = true,
                    enteredPin = "",
                    remainingAttempts = 0,
                    lockoutRemainingSec = result.remainingSec,
                    errorKey = BarnStringKeys.APPLOCK_LOCKED_OUT
                )
            }
            AppLockVerifyResult.Unavailable -> Unit
        }
    }

    private fun refreshFromStore() {
        viewModelScope.launch {
            val prefs = repository.getPreferences() ?: return@launch
            val lockoutSec = repository.remainingLockoutSec(prefs.lockoutUntilEpochMs)
            _state.value = _state.value.copy(
                isLocked = prefs.isLocked,
                pinEnabled = !prefs.pinHash.isNullOrBlank(),
                biometricEnabled = prefs.biometricEnabled,
                biometricAvailable = biometricAvailable,
                remainingAttempts = (RoomAppLockRepository.MAX_FAILED_ATTEMPTS - prefs.failedPinAttempts).coerceAtLeast(0),
                lockoutRemainingSec = lockoutSec,
                errorKey = if (lockoutSec > 0L) BarnStringKeys.APPLOCK_LOCKED_OUT else null
            )
        }
    }
}
