package com.vghost.dairysathiapp.ui.onboarding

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object OnboardingTestTags {
    fun localeCard(locale: BarnLocale) = "onboarding_locale_${locale.tag}"
    const val CONTINUE_BUTTON = "onboarding_continue"
    const val BACK_BUTTON = "onboarding_back"
    const val OWNER_NAME_INPUT = "onboarding_owner_name"
    const val FARM_NAME_INPUT = "onboarding_farm_name"
    const val VILLAGE_INPUT = "onboarding_village"
    const val COOP_NAME_INPUT = "onboarding_coop_name"
    const val LAUNCH_ADD_ANIMAL = "onboarding_launch_add_animal"
    const val LAUNCH_RESTORE_BACKUP = "onboarding_launch_restore_backup"
    const val LAUNCH_SPOTLIGHT = "onboarding_launch_spotlight"
    const val SPOTLIGHT_OVERLAY = "onboarding_spotlight_overlay"
    const val SPOTLIGHT_NEXT_BUTTON = "onboarding_spotlight_next"
}

@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Step ${state.step} / 3",
                style = BarnTypography.label,
                color = colors.secondaryText
            )

            when (state.step) {
                1 -> StepOneLanguage(state = state, onAction = onAction)
                2 -> StepTwoIdentity(state = state, onAction = onAction)
                else -> StepThreeLaunchpad(onAction = onAction)
            }
        }

        if (state.showSpotlight) {
            SpotlightTutorialOverlay(
                spotlightStep = state.spotlightStep,
                onNext = { onAction(OnboardingAction.NextSpotlightStep) }
            )
        }
    }
}

@Composable
private fun StepOneLanguage(
    state: OnboardingState,
    onAction: (OnboardingAction) -> Unit
) {
    val colors = LocalBarnColors.current
    val options = listOf(
        BarnLocale.GU to "ગુજરાતી (Gujarati)",
        BarnLocale.HI to "हिन्दी (Hindi)",
        BarnLocale.EN to "English (India)"
    )

    BarnText(
        textKey = BarnStringKeys.ONBOARDING_LANGUAGE_TITLE,
        style = BarnTypography.headline,
        color = colors.primaryText
    )

    options.forEach { (locale, label) ->
        val selected = state.selectedLocale == locale
        Surface(
            onClick = { onAction(OnboardingAction.SelectLocale(locale)) },
            shape = RoundedCornerShape(8.dp),
            color = if (selected) colors.fabContainer else colors.cardSurface,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = BarnDimens.MinTouchTarget)
                .testTag(OnboardingTestTags.localeCard(locale))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = BarnTypography.title,
                    color = if (selected) colors.fabContent else colors.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (selected) "✓" else "",
                    style = BarnTypography.title,
                    color = if (selected) colors.fabContent else colors.primaryText
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Button(
        onClick = { onAction(OnboardingAction.NextStep) },
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.fabContainer,
            contentColor = colors.fabContent
        ),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = BarnDimens.MinTouchTarget)
            .testTag(OnboardingTestTags.CONTINUE_BUTTON)
    ) {
        BarnText(
            textKey = BarnStringKeys.ONBOARDING_CONTINUE,
            style = BarnTypography.title,
            color = colors.fabContent
        )
    }
}

@Composable
private fun StepTwoIdentity(
    state: OnboardingState,
    onAction: (OnboardingAction) -> Unit
) {
    val colors = LocalBarnColors.current

    BarnText(
        textKey = BarnStringKeys.ONBOARDING_IDENTITY_TITLE,
        style = BarnTypography.headline,
        color = colors.primaryText
    )

    OutlinedTextField(
        value = state.ownerName,
        onValueChange = { onAction(OnboardingAction.UpdateOwnerName(it)) },
        label = { BarnText(textKey = BarnStringKeys.ONBOARDING_OWNER_NAME, style = BarnTypography.label) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(OnboardingTestTags.OWNER_NAME_INPUT)
    )

    OutlinedTextField(
        value = state.farmName,
        onValueChange = { onAction(OnboardingAction.UpdateFarmName(it)) },
        label = { BarnText(textKey = BarnStringKeys.ONBOARDING_FARM_NAME, style = BarnTypography.label) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(OnboardingTestTags.FARM_NAME_INPUT)
    )

    OutlinedTextField(
        value = state.village,
        onValueChange = { onAction(OnboardingAction.UpdateVillage(it)) },
        label = { BarnText(textKey = BarnStringKeys.ONBOARDING_VILLAGE, style = BarnTypography.label) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(OnboardingTestTags.VILLAGE_INPUT)
    )

    OutlinedTextField(
        value = state.coopName,
        onValueChange = { onAction(OnboardingAction.UpdateCoopName(it)) },
        label = { BarnText(textKey = BarnStringKeys.ONBOARDING_COOP_NAME, style = BarnTypography.label) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(OnboardingTestTags.COOP_NAME_INPUT)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = { onAction(OnboardingAction.PreviousStep) },
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = BarnDimens.MinTouchTarget)
                .testTag(OnboardingTestTags.BACK_BUTTON)
        ) {
            BarnText(textKey = BarnStringKeys.ONBOARDING_BACK, style = BarnTypography.title)
        }

        Button(
            onClick = { onAction(OnboardingAction.NextStep) },
            enabled = state.canProceed,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.fabContainer,
                contentColor = colors.fabContent
            ),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = BarnDimens.MinTouchTarget)
                .testTag(OnboardingTestTags.CONTINUE_BUTTON)
        ) {
            BarnText(
                textKey = BarnStringKeys.ONBOARDING_CONTINUE,
                style = BarnTypography.title,
                color = colors.fabContent
            )
        }
    }
}

@Composable
private fun StepThreeLaunchpad(
    onAction: (OnboardingAction) -> Unit
) {
    val colors = LocalBarnColors.current

    BarnText(
        textKey = BarnStringKeys.ONBOARDING_LAUNCH_TITLE,
        style = BarnTypography.headline,
        color = colors.primaryText
    )

    Button(
        onClick = { onAction(OnboardingAction.LaunchSelected(OnboardingLaunchAction.ADD_FIRST_ANIMAL)) },
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.fabContainer,
            contentColor = colors.fabContent
        ),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = BarnDimens.MinTouchTarget)
            .testTag(OnboardingTestTags.LAUNCH_ADD_ANIMAL)
    ) {
        BarnText(
            textKey = BarnStringKeys.ONBOARDING_ADD_FIRST_ANIMAL,
            style = BarnTypography.title,
            color = colors.fabContent
        )
    }

    OutlinedButton(
        onClick = { onAction(OnboardingAction.LaunchSelected(OnboardingLaunchAction.RESTORE_BACKUP)) },
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = BarnDimens.MinTouchTarget)
            .testTag(OnboardingTestTags.LAUNCH_RESTORE_BACKUP)
    ) {
        BarnText(textKey = BarnStringKeys.ONBOARDING_RESTORE_BACKUP, style = BarnTypography.title)
    }

    OutlinedButton(
        onClick = { onAction(OnboardingAction.StartSpotlight) },
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = BarnDimens.MinTouchTarget)
            .testTag(OnboardingTestTags.LAUNCH_SPOTLIGHT)
    ) {
        BarnText(textKey = BarnStringKeys.ONBOARDING_SPOTLIGHT, style = BarnTypography.title)
    }
}

@Composable
private fun SpotlightTutorialOverlay(
    spotlightStep: Int,
    onNext: () -> Unit
) {
    val colors = LocalBarnColors.current
    val (title, description) = when (spotlightStep) {
        1 -> "1/4 · Home Census" to "Track active Cows, Buffaloes, and Calves at a glance."
        2 -> "2/4 · FAB + Quick Actions" to "Tap FAB to add animals; long-press 1s for Quick Actions."
        3 -> "3/4 · Offline Search" to "Find any animal by tag, previous tag, or phonetic name."
        else -> "4/4 · Settings & Theme" to "Switch Sunlight Flat, 4:00 AM Night Vision, or PIN Lock."
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas.copy(alpha = 0.94f))
            .padding(24.dp)
            .testTag(OnboardingTestTags.SPOTLIGHT_OVERLAY),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.cardSurface,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = BarnTypography.headline,
                    color = colors.primaryText
                )
                Text(
                    text = description,
                    style = BarnTypography.body,
                    color = colors.secondaryText
                )
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.fabContainer,
                        contentColor = colors.fabContent
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = BarnDimens.MinTouchTarget)
                        .testTag(OnboardingTestTags.SPOTLIGHT_NEXT_BUTTON)
                ) {
                    BarnText(
                        textKey = if (spotlightStep < 4) BarnStringKeys.SPOTLIGHT_NEXT else BarnStringKeys.SPOTLIGHT_DONE,
                        style = BarnTypography.title,
                        color = colors.fabContent
                    )
                }
            }
        }
    }
}
