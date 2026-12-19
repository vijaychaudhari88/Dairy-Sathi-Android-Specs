package com.vghost.dairysathiapp.ui.chrome

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import com.vghost.dairysathiapp.ui.theme.LocalBarnTypography

@Composable
fun BarnSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val typography = LocalBarnTypography.current

    SnackbarHost(
        hostState = hostState,
        modifier = modifier
            .padding(horizontal = BarnDimens.Space16, vertical = BarnDimens.Space8)
            .testTag(BarnTestTags.SNACKBAR_HOST)
    ) { snackbarData ->
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(BarnDimens.CardRadius),
            color = colors.cardSurface,
            contentColor = colors.primaryText,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BarnDimens.Space16, vertical = BarnDimens.Space12),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = snackbarData.visuals.message,
                    style = typography.body,
                    color = colors.primaryText,
                    modifier = Modifier.weight(1f)
                )
                val actionLabel = snackbarData.visuals.actionLabel
                if (!actionLabel.isNullOrBlank()) {
                    TextButton(
                        onClick = { snackbarData.performAction() },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    ) {
                        Text(
                            text = actionLabel,
                            style = typography.label.copy(fontWeight = FontWeight.Bold),
                            color = colors.brandAccent
                        )
                    }
                }
            }
        }
    }
}
