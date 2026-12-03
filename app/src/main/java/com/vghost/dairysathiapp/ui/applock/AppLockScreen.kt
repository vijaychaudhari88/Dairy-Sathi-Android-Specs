package com.vghost.dairysathiapp.ui.applock

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object AppLockTestTags {
    const val CURTAIN = "applock_curtain"
    const val BIOMETRIC_BUTTON = "applock_biometric"
    const val BACKSPACE_BUTTON = "applock_backspace"
    const val CLEAR_BUTTON = "applock_clear"
    fun digitButton(digit: Int) = "applock_digit_$digit"
}

@Composable
fun AppLockCurtainScreen(
    state: AppLockState,
    onAction: (AppLockAction) -> Unit,
    onRequestBiometric: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val isLockedOut = state.lockoutRemainingSec > 0L

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(24.dp)
            .testTag(AppLockTestTags.CURTAIN),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BarnText(
            textKey = BarnStringKeys.APPLOCK_TITLE,
            style = BarnTypography.headline,
            color = colors.primaryText
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(4) { index ->
                val filled = index < state.enteredPin.length
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(
                            color = if (filled) colors.fabContainer else colors.cardSurface,
                            shape = CircleShape
                        )
                )
            }
        }

        if (state.errorKey != null) {
            Spacer(modifier = Modifier.height(12.dp))
            BarnText(
                textKey = state.errorKey,
                style = BarnTypography.body,
                color = colors.primaryText
            )
            if (isLockedOut) {
                Text(
                    text = "${state.lockoutRemainingSec}s",
                    style = BarnTypography.mono,
                    color = colors.primaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        val rows = listOf(
            listOf(1, 2, 3),
            listOf(4, 5, 6),
            listOf(7, 8, 9)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            rows.forEach { rowDigits ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowDigits.forEach { digit ->
                        KeypadDigitButton(
                            digit = digit,
                            enabled = !isLockedOut,
                            onClick = { onAction(AppLockAction.DigitPressed(digit)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { onAction(AppLockAction.ClearPressed) },
                    enabled = !isLockedOut,
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = BarnDimens.MinTouchTarget)
                        .testTag(AppLockTestTags.CLEAR_BUTTON)
                ) {
                    BarnText(textKey = BarnStringKeys.APPLOCK_CLEAR, style = BarnTypography.label)
                }

                KeypadDigitButton(
                    digit = 0,
                    enabled = !isLockedOut,
                    onClick = { onAction(AppLockAction.DigitPressed(0)) },
                    modifier = Modifier.weight(1f)
                )

                OutlinedButton(
                    onClick = { onAction(AppLockAction.BackspacePressed) },
                    enabled = !isLockedOut,
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = BarnDimens.MinTouchTarget)
                        .testTag(AppLockTestTags.BACKSPACE_BUTTON)
                ) {
                    Text(
                        text = "⌫",
                        style = BarnTypography.title,
                        color = colors.primaryText
                    )
                }
            }
        }

        if (state.biometricEnabled && state.biometricAvailable) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onRequestBiometric,
                enabled = !isLockedOut,
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.cardSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = BarnDimens.MinTouchTarget)
                    .testTag(AppLockTestTags.BIOMETRIC_BUTTON)
            ) {
                BarnText(
                    textKey = BarnStringKeys.APPLOCK_BIOMETRIC,
                    style = BarnTypography.title,
                    color = colors.primaryText
                )
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
    digit: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        color = colors.cardSurface,
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier
            .heightIn(min = BarnDimens.MinTouchTarget)
            .testTag(AppLockTestTags.digitButton(digit))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 14.dp)) {
            Text(
                text = digit.toString(),
                style = BarnTypography.headline,
                fontWeight = FontWeight.Bold,
                color = colors.primaryText
            )
        }
    }
}
