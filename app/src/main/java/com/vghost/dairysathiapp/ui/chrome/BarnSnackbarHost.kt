package com.vghost.dairysathiapp.ui.chrome

import android.content.Context
import android.os.Build
import android.view.accessibility.AccessibilityManager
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

enum class BarnSnackbarPriority {
    INFO,
    UNDO
}

class BarnSnackbarController {
    var activeIsUndo: Boolean = false
        private set

    fun canShow(priority: BarnSnackbarPriority): Boolean =
        if (activeIsUndo && priority == BarnSnackbarPriority.INFO) false else true

    fun onShowStarted(priority: BarnSnackbarPriority) {
        activeIsUndo = (priority == BarnSnackbarPriority.UNDO)
    }

    fun onDismissed() {
        activeIsUndo = false
    }

    fun recommendedTimeoutMillis(context: Context, baseMillis: Int): Int {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            ?: return baseMillis
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            am.getRecommendedTimeoutMillis(
                baseMillis,
                AccessibilityManager.FLAG_CONTENT_TEXT or AccessibilityManager.FLAG_CONTENT_CONTROLS
            )
        } else {
            baseMillis
        }
    }
}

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
