package com.vghost.dairysathiapp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.media.LocalPhotoCompressor
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomAppLockRepository
import com.vghost.dairysathiapp.data.repository.RoomDraftRepository
import com.vghost.dairysathiapp.data.repository.RoomOnboardingRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.rules.DefaultPhoneticSearchMatcher
import com.vghost.dairysathiapp.ui.animals.AnimalFormScreen
import com.vghost.dairysathiapp.ui.animals.AnimalFormViewModel
import com.vghost.dairysathiapp.ui.applock.AppLockAction
import com.vghost.dairysathiapp.ui.applock.AppLockCurtainScreen
import com.vghost.dairysathiapp.ui.applock.AppLockViewModel
import com.vghost.dairysathiapp.ui.applock.AppLockWindowPolicy
import com.vghost.dairysathiapp.ui.chrome.BarnScaffold
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.onboarding.OnboardingEvent
import com.vghost.dairysathiapp.ui.onboarding.OnboardingLaunchAction
import com.vghost.dairysathiapp.ui.onboarding.OnboardingScreen
import com.vghost.dairysathiapp.ui.onboarding.OnboardingViewModel
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    private lateinit var db: DairySathiDatabase
    private lateinit var onboardingRepo: RoomOnboardingRepository
    private lateinit var appLockRepo: RoomAppLockRepository
    private lateinit var appLockViewModel: AppLockViewModel

    private val processObserver = object : DefaultLifecycleObserver {
        override fun onStop(owner: LifecycleOwner) {
            lifecycleScope.launch {
                appLockRepo.onAppBackgrounded()
            }
        }

        override fun onStart(owner: LifecycleOwner) {
            lifecycleScope.launch {
                appLockRepo.onAppForegrounded()
                appLockViewModel.onAction(AppLockAction.RefreshLockState)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        db = DairySathiDatabase.build(applicationContext)
        onboardingRepo = RoomOnboardingRepository(db)
        appLockRepo = RoomAppLockRepository(db)
        val biometricAvailable = canUseBiometric()
        appLockViewModel = AppLockViewModel(appLockRepo, biometricAvailable)
        ProcessLifecycleOwner.get().lifecycle.addObserver(processObserver)

        setContent {
            val prefs by onboardingRepo.observePreferences().collectAsState(initial = null)
            val onboardingViewModel = remember { OnboardingViewModel(onboardingRepo) }
            val onboardingState by onboardingViewModel.state
            val lockState by appLockViewModel.state

            var currentRoute by remember { mutableStateOf(BarnRoutes.HOME) }
            var activeFarmer by remember { mutableStateOf<FarmerEntity?>(null) }

            val activeLocale = prefs?.let { p ->
                BarnLocale.entries.firstOrNull { it.tag == p.localeCode } ?: BarnLocale.GU
            } ?: onboardingState.selectedLocale
            val activeTheme = prefs?.let {
                runCatching { BarnThemeMode.valueOf(it.themeMode) }.getOrDefault(BarnThemeMode.SUNLIGHT_FLAT)
            } ?: BarnThemeMode.SUNLIGHT_FLAT
            val activeFabSize = prefs?.let {
                runCatching { FabSize.valueOf(it.fabSize) }.getOrDefault(FabSize.NORMAL)
            } ?: FabSize.NORMAL

            LaunchedEffect(prefs?.pinHash) {
                AppLockWindowPolicy.applyRecentsPrivacy(
                    activity = this@MainActivity,
                    pinEnabled = !prefs?.pinHash.isNullOrBlank()
                )
            }

            LaunchedEffect(prefs?.activeFarmerId) {
                val id = prefs?.activeFarmerId ?: return@LaunchedEffect
                activeFarmer = onboardingRepo.getFarmer(id)
            }

            LaunchedEffect(onboardingViewModel) {
                onboardingViewModel.events.collect { event ->
                    when (event) {
                        is OnboardingEvent.Completed -> {
                            activeFarmer = event.farmer
                            currentRoute = when (event.launchAction) {
                                OnboardingLaunchAction.ADD_FIRST_ANIMAL -> BarnRoutes.ANIMAL_FORM
                                OnboardingLaunchAction.RESTORE_BACKUP -> BarnRoutes.BACKUP_RESTORE
                                OnboardingLaunchAction.DISMISS_TO_HOME -> BarnRoutes.HOME
                            }
                        }
                    }
                }
            }

            BarnTheme(themeMode = activeTheme) {
                BarnLocalizationProvider(locale = activeLocale) {
                    when {
                        lockState.isLocked -> {
                            AppLockCurtainScreen(
                                state = lockState,
                                onAction = appLockViewModel::onAction,
                                onRequestBiometric = { launchBiometricPrompt(activeLocale) }
                            )
                        }
                        prefs?.onboardingCompleted != true -> {
                            OnboardingScreen(
                                state = onboardingState,
                                onAction = onboardingViewModel::onAction
                            )
                        }
                        else -> {
                            val topLevelRoutes = remember {
                                setOf(
                                    BarnRoutes.HOME,
                                    BarnRoutes.ANIMALS,
                                    BarnRoutes.BREEDING_HEALTH,
                                    BarnRoutes.SETTINGS
                                )
                            }
                            val titleKey = when (currentRoute) {
                                BarnRoutes.HOME -> BarnStringKeys.NAV_HOME
                                BarnRoutes.ANIMALS -> BarnStringKeys.NAV_ANIMALS
                                BarnRoutes.BREEDING_HEALTH -> BarnStringKeys.NAV_BREEDING_HEALTH
                                BarnRoutes.SETTINGS -> BarnStringKeys.NAV_SETTINGS
                                BarnRoutes.TRASH -> BarnStringKeys.NAV_TRASH
                                BarnRoutes.BREEDING_STUB -> BarnStringKeys.NAV_BREEDING
                                BarnRoutes.HEALTH_STUB -> BarnStringKeys.NAV_HEALTH
                                BarnRoutes.EVP_GUIDE -> BarnStringKeys.NAV_EVP_GUIDE
                                BarnRoutes.BACKUP_RESTORE -> BarnStringKeys.NAV_BACKUP_RESTORE
                                BarnRoutes.HELP_ABOUT -> BarnStringKeys.NAV_HELP_ABOUT
                                else -> BarnStringKeys.APP_TITLE
                            }

                            BarnScaffold(
                                currentRoute = currentRoute,
                                titleKey = titleKey,
                                isTopLevel = currentRoute in topLevelRoutes,
                                farmerId = activeFarmer?.farmerId ?: prefs?.activeFarmerId ?: "guest_pending",
                                ownerName = activeFarmer?.ownerName ?: "Dairy Sathi",
                                farmSubtitle = listOfNotNull(
                                    activeFarmer?.farmName,
                                    activeFarmer?.village
                                ).joinToString(" · ").ifBlank { null },
                                isOffline = true,
                                fabSize = activeFabSize,
                                pinnedQuickActionIds = DefaultQuickActions.map { it.id },
                                onNavigate = { currentRoute = it },
                                onBack = { currentRoute = BarnRoutes.HOME },
                                onSearchClick = { currentRoute = BarnRoutes.ANIMALS },
                                onNotificationsClick = { currentRoute = BarnRoutes.HOME },
                                onFabPrimaryClick = { currentRoute = BarnRoutes.ANIMAL_FORM },
                                onQuickActionClick = { actionId ->
                                    currentRoute = if (actionId == "open_trash") {
                                        BarnRoutes.TRASH
                                    } else {
                                        BarnRoutes.ANIMAL_FORM
                                    }
                                }
                            ) { innerPadding ->
                                if (currentRoute == BarnRoutes.ANIMAL_FORM) {
                                    val activeFarmerId = FarmerId(
                                        activeFarmer?.farmerId ?: prefs?.activeFarmerId ?: "guest_pending"
                                    )
                                    val initialFormMode = prefs?.let {
                                        runCatching { FormMode.valueOf(it.formMode) }.getOrDefault(FormMode.QUICK)
                                    } ?: FormMode.QUICK
                                    val formViewModel = remember(activeFarmerId.value) {
                                        AnimalFormViewModel(
                                            farmerId = activeFarmerId,
                                            animalRepository = RoomAnimalRepository(db, DefaultPhoneticSearchMatcher()),
                                            draftRepository = RoomDraftRepository(db),
                                            shedRepository = RoomShedRepository(db),
                                            photoCompressor = LocalPhotoCompressor(applicationContext),
                                            initialMode = initialFormMode
                                        )
                                    }
                                    AnimalFormScreen(
                                        viewModel = formViewModel,
                                        onBack = { currentRoute = BarnRoutes.ANIMALS },
                                        onSaved = { currentRoute = BarnRoutes.ANIMALS },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        BarnText(
                                            textKey = titleKey,
                                            style = BarnTypography.headline
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        ProcessLifecycleOwner.get().lifecycle.removeObserver(processObserver)
        super.onDestroy()
    }

    private fun canUseBiometric(): Boolean {
        val manager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        return manager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun launchBiometricPrompt(locale: BarnLocale) {
        if (appLockViewModel.state.value.lockoutRemainingSec > 0L) return
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    appLockViewModel.onAction(AppLockAction.BiometricSucceeded)
                }
            }
        )
        val title = BarnStrings.resolve(BarnStringKeys.APPLOCK_BIOMETRIC, locale).text
        val negative = BarnStrings.resolve(BarnStringKeys.ACTION_BACK, locale).text
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setNegativeButtonText(negative)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            .build()
        prompt.authenticate(info)
    }
}
