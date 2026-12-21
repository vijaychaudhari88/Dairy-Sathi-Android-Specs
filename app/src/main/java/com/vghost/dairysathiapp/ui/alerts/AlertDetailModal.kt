package com.vghost.dairysathiapp.ui.alerts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.health.AlertDismissalGuard
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object AlertDetailTestTags {
    const val MODAL_ROOT = "ALERT_DETAIL_MODAL_ROOT"
    const val MODAL_SCRIM = "ALERT_DETAIL_MODAL_SCRIM"
    const val MODAL_TITLE = "ALERT_DETAIL_MODAL_TITLE"
    const val CLOSE = "ALERT_DETAIL_CLOSE"
    const val QUICK_ACTION = "ALERT_DETAIL_QUICK_ACTION"
    const val DISMISS = "ALERT_DETAIL_DISMISS"
    fun snooze(days: Int) = "ALERT_DETAIL_SNOOZE_$days"
}

data class AlertDetailPayload(
    val alertKey: String,
    val title: String,
    val body: String,
    val animalSex: Sex = Sex.FEMALE,
    val priorityColorRole: String = "CAUTION",
    val quickActionLabelKey: String = BarnStringKeys.ALERT_MODAL_QUICK_ACTION
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlertDetailModal(
    payload: AlertDetailPayload,
    onCloseModal: () -> Unit,
    onQuickAction: () -> Unit,
    onSnooze: (Int) -> Unit,
    onDismissPermanently: () -> Unit,
    returnFocusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val locale = LocalBarnLocale.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val isTabletDialog = screenWidthDp >= 640
    val canDismiss = AlertDismissalGuard.canDismissPermanently(payload.alertKey, payload.animalSex)
    val policy = AlertDismissalGuard.policyForAlertKey(payload.alertKey, payload.animalSex)
    val titleFocusRequester = remember { FocusRequester() }

    val priorityColor = when (payload.priorityColorRole.uppercase()) {
        "DANGER" -> colors.dangerAccent
        "HEALTHY" -> colors.healthyAccent
        else -> colors.cautionAccent
    }

    // Back strictly closes modal UI only, never dismissing alerts in DB.
    BackHandler(onBack = onCloseModal)

    LaunchedEffect(payload.alertKey) {
        runCatching { titleFocusRequester.requestFocus() }
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { returnFocusRequester?.requestFocus() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag(AlertDetailTestTags.MODAL_ROOT)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.modalScrim)
                .testTag(AlertDetailTestTags.MODAL_SCRIM)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCloseModal
                )
        )

        val cardShape = if (isTabletDialog) {
            RoundedCornerShape(16.dp)
        } else {
            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        }

        val cardModifier = if (isTabletDialog) {
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .widthIn(max = 500.dp)
                .fillMaxWidth()
        } else {
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.96f)
                .navigationBarsPadding()
                .imePadding()
        }

        Surface(
            modifier = cardModifier,
            shape = cardShape,
            color = colors.cardSurface,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(priorityColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = colors.primaryCtaContent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = payload.title,
                        style = BarnTypography.title.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.primaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                            .focusRequester(titleFocusRequester)
                            .focusable()
                            .testTag(AlertDetailTestTags.MODAL_TITLE)
                    )
                    Box(
                        modifier = Modifier
                            .size(BarnDimens.MinTouchTarget)
                            .testTag(AlertDetailTestTags.CLOSE)
                            .clickable(onClick = onCloseModal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = BarnStrings.resolve(BarnStringKeys.ALERT_MODAL_CLOSE, locale).text,
                            tint = colors.primaryText
                        )
                    }
                }

                Text(
                    text = payload.body,
                    style = BarnTypography.body,
                    color = colors.primaryText
                )

                if (policy != AlertDismissalGuard.AlertDismissalPolicy.DISMISSIBLE) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.dangerContainer,
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.dangerBorder),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = BarnStrings.resolve(BarnStringKeys.ALERT_MODAL_LOCKED_REASON, locale).text,
                            style = BarnTypography.label,
                            color = colors.primaryText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        onQuickAction()
                        onCloseModal()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryCtaContainer,
                        contentColor = colors.primaryCtaContent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .testTag(AlertDetailTestTags.QUICK_ACTION)
                ) {
                    Text(
                        text = BarnStrings.resolve(payload.quickActionLabelKey, locale).text,
                        style = BarnTypography.title.copy(fontWeight = FontWeight.Bold)
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        1 to BarnStringKeys.ALERT_MODAL_SNOOZE_1D,
                        3 to BarnStringKeys.ALERT_MODAL_SNOOZE_3D,
                        7 to BarnStringKeys.ALERT_MODAL_SNOOZE_7D
                    ).forEach { (days, key) ->
                        OutlinedButton(
                            onClick = {
                                onSnooze(days)
                                onCloseModal()
                            },
                            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = BarnDimens.MinTouchTarget)
                                .testTag(AlertDetailTestTags.snooze(days))
                        ) {
                            Text(
                                text = BarnStrings.resolve(key, locale).text,
                                style = BarnTypography.label,
                                color = colors.primaryText
                            )
                        }
                    }
                }

                if (canDismiss) {
                    OutlinedButton(
                        onClick = {
                            if (AlertDismissalGuard.canDismissPermanently(payload.alertKey, payload.animalSex)) {
                                onDismissPermanently()
                                onCloseModal()
                            }
                        },
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.dangerBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = BarnDimens.MinTouchTarget)
                            .testTag(AlertDetailTestTags.DISMISS)
                    ) {
                        Text(
                            text = BarnStrings.resolve(BarnStringKeys.ALERT_MODAL_DISMISS, locale).text,
                            style = BarnTypography.label.copy(fontWeight = FontWeight.Bold),
                            color = colors.dangerAccent
                        )
                    }
                }
            }
        }
    }
}
