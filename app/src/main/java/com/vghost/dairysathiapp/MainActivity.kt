package com.vghost.dairysathiapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.vghost.dairysathiapp.data.backup.LocalBackupManager
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.media.LocalPhotoCompressor
import com.vghost.dairysathiapp.data.preferences.BarnDisplayCacheProvider
import com.vghost.dairysathiapp.data.preferences.BarnDisplaySnapshot
import com.vghost.dairysathiapp.data.preferences.DisplayPreferenceStore
import com.vghost.dairysathiapp.data.preferences.ThemeClockLifecycleObserver
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomAppLockRepository
import com.vghost.dairysathiapp.data.repository.RoomDraftRepository
import com.vghost.dairysathiapp.data.repository.RoomOnboardingRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.rules.DefaultPhoneticSearchMatcher
import com.vghost.dairysathiapp.domain.theme.ThemeScheduleResolver
import com.vghost.dairysathiapp.ui.animals.AnimalDetailEvent
import com.vghost.dairysathiapp.ui.animals.AnimalDetailScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalDetailViewModel
import com.vghost.dairysathiapp.ui.animals.AnimalFormScreen
import com.vghost.dairysathiapp.ui.animals.AnimalFormViewModel
import com.vghost.dairysathiapp.ui.animals.AnimalListScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalListViewModel
import com.vghost.dairysathiapp.ui.breeding.BreedingHubScreenContent
import com.vghost.dairysathiapp.ui.breeding.BreedingHubViewModel
import com.vghost.dairysathiapp.ui.home.HomeScreenContent
import com.vghost.dairysathiapp.ui.home.HomeViewModel
import com.vghost.dairysathiapp.ui.search.OfflineSearchAction
import com.vghost.dairysathiapp.ui.search.OfflineSearchOverlay
import com.vghost.dairysathiapp.ui.search.OfflineSearchViewModel
import com.vghost.dairysathiapp.ui.settings.SettingsScreenContent
import com.vghost.dairysathiapp.ui.settings.SettingsViewModel
import com.vghost.dairysathiapp.ui.stubs.BreedingHealthStubScreen
import com.vghost.dairysathiapp.ui.stubs.EvpGuideStubScreen
import com.vghost.dairysathiapp.ui.stubs.HelpAboutStubScreen
import com.vghost.dairysathiapp.ui.trash.TrashScreenContent
import com.vghost.dairysathiapp.ui.trash.TrashViewModel
import org.json.JSONArray
import java.io.File
import com.vghost.dairysathiapp.ui.applock.AppLockAction
import com.vghost.dairysathiapp.ui.applock.AppLockCurtainScreen
import com.vghost.dairysathiapp.ui.applock.AppLockViewModel
import com.vghost.dairysathiapp.ui.applock.AppLockWindowPolicy
import com.vghost.dairysathiapp.ui.chrome.BarnScaffold
import com.vghost.dairysathiapp.ui.chrome.BarnSnackbarController
import com.vghost.dairysathiapp.ui.chrome.BarnSnackbarPriority
import com.vghost.dairysathiapp.domain.health.LineageLoopGuard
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Clock

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    private val _deepLinkUri = MutableStateFlow<Uri?>(null)
    val deepLinkUri: StateFlow<Uri?> = _deepLinkUri.asStateFlow()

    fun consumeDeepLink() {
        _deepLinkUri.value = null
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        _deepLinkUri.value = intent.data
    }

    private lateinit var db: DairySathiDatabase
    private lateinit var onboardingRepo: RoomOnboardingRepository
    private lateinit var appLockRepo: RoomAppLockRepository
    private lateinit var appLockViewModel: AppLockViewModel
    private lateinit var themeController: DisplayPreferenceStore
    private lateinit var clockObserver: ThemeClockLifecycleObserver
    private val systemClock: Clock = Clock.systemDefaultZone()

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
        _deepLinkUri.value = intent?.data

        db = DairySathiDatabase.build(applicationContext)
        onboardingRepo = RoomOnboardingRepository(db)
        appLockRepo = RoomAppLockRepository(db)
        val displayCache = BarnDisplayCacheProvider.getOrCreate(applicationContext)
        val initialSnapshot = runBlocking(Dispatchers.IO) {
            withTimeoutOrNull(150L) { displayCache.readSnapshot() }
        } ?: BarnDisplaySnapshot()
        themeController = DisplayPreferenceStore(
            db = db,
            displayCache = displayCache,
            initialSnapshot = initialSnapshot,
            clock = systemClock
        )
        themeController.startObservingRoom(lifecycleScope)
        clockObserver = ThemeClockLifecycleObserver(applicationContext) {
            themeController.refreshSchedule(systemClock)
        }
        lifecycle.addObserver(clockObserver)
        applyEdgeToEdgeForTheme(themeController.activeThemeFlow.value)

        val biometricAvailable = canUseBiometric()
        appLockViewModel = AppLockViewModel(appLockRepo, biometricAvailable)
        ProcessLifecycleOwner.get().lifecycle.addObserver(processObserver)
        runCatching {
            com.vghost.dairysathiapp.services.DailyLifecycleScheduler.scheduleDaily(applicationContext)
            com.vghost.dairysathiapp.services.DailyLifecycleScheduler.enqueueCatchUpIfStale(applicationContext)
        }

        setContent {
            val prefs by onboardingRepo.observePreferences().collectAsState(initial = null)
            val snapshot by themeController.snapshotFlow.collectAsState()
            val activeTheme by themeController.activeThemeFlow.collectAsState()
            val onboardingViewModel = remember { OnboardingViewModel(onboardingRepo) }
            val onboardingState by onboardingViewModel.state
            val lockState by appLockViewModel.state

            var currentRoute by remember { mutableStateOf(BarnRoutes.HOME) }
            var activeFarmer by remember { mutableStateOf<FarmerEntity?>(null) }

            val activeLocale = resolveEffectiveLocale(
                snapshot = snapshot,
                hasDbPreferences = prefs != null,
                onboardingSelectedLocale = onboardingState.selectedLocale
            )
            val activeFabSize = snapshot.fabSize
            val effectiveOnboardingCompleted = prefs?.onboardingCompleted ?: snapshot.onboardingCompleted

            LaunchedEffect(activeTheme) {
                applyEdgeToEdgeForTheme(activeTheme)
            }

            LaunchedEffect(snapshot.themePreference, activeTheme) {
                if (snapshot.themePreference == BarnThemePreference.AUTO_SCHEDULE) {
                    delay(ThemeScheduleResolver.nextBoundaryMillis(systemClock))
                    themeController.refreshSchedule(systemClock)
                }
            }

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
                            themeController.reconcileFromDb()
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

            BarnTheme(themeMode = activeTheme, locale = activeLocale) {
                BarnLocalizationProvider(locale = activeLocale) {
                    when {
                        lockState.isLocked -> {
                            AppLockCurtainScreen(
                                state = lockState,
                                onAction = appLockViewModel::onAction,
                                onRequestBiometric = { launchBiometricPrompt(activeLocale) }
                            )
                        }
                        !effectiveOnboardingCompleted -> {
                            OnboardingScreen(
                                state = onboardingState,
                                onAction = onboardingViewModel::onAction
                            )
                        }
                        else -> {
                            val activeFarmerId = FarmerId(
                                activeFarmer?.farmerId ?: prefs?.activeFarmerId ?: "guest_pending"
                            )
                            var selectedAnimalId by remember { mutableStateOf<AnimalId?>(null) }
                            var editingAnimalId by remember { mutableStateOf<AnimalId?>(null) }
                            var lineageBackStack by remember { mutableStateOf<List<String>>(emptyList()) }
                            val breedingRepo = remember(db) {
                                com.vghost.dairysathiapp.data.repository.BreedingRepositoryImpl(db)
                            }
                            val animalRepo = remember(db) {
                                RoomAnimalRepository(db, DefaultPhoneticSearchMatcher())
                            }
                            val shedRepo = remember(db) { RoomShedRepository(db) }
                            val backupManager = remember(db) {
                                LocalBackupManager(
                                    db = db,
                                    backupsRootDir = File(applicationContext.filesDir, "backups"),
                                    photosRootDir = File(applicationContext.filesDir, "animal_photos")
                                )
                            }
                            val searchViewModel = remember(activeFarmerId.value) {
                                OfflineSearchViewModel(activeFarmerId, animalRepo)
                            }
                            val pinnedQuickActions = remember(prefs?.pinnedQuickActionsJson) {
                                val raw = prefs?.pinnedQuickActionsJson.orEmpty()
                                val defaults = DefaultQuickActions.map { it.id }
                                if (raw.isBlank() || raw == "[]") defaults
                                else runCatching {
                                    val arr = JSONArray(raw)
                                    val list = List(arr.length()) { idx -> arr.getString(idx) }
                                    if (list.size >= 3) list else defaults
                                }.getOrDefault(defaults)
                            }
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
                                BarnRoutes.HEAT_FORM -> BarnStringKeys.HEAT_FORM_TITLE
                                BarnRoutes.AI_FORM -> BarnStringKeys.AI_FORM_TITLE
                                BarnRoutes.PD_FORM -> BarnStringKeys.PD_FORM_TITLE
                                BarnRoutes.CALVING_FORM -> BarnStringKeys.CALVING_FORM_TITLE
                                BarnRoutes.BREEDING_STUB -> BarnStringKeys.NAV_BREEDING
                                BarnRoutes.HEALTH_STUB -> BarnStringKeys.NAV_HEALTH
                                BarnRoutes.EVP_GUIDE -> BarnStringKeys.NAV_EVP_GUIDE
                                BarnRoutes.BACKUP_RESTORE -> BarnStringKeys.NAV_BACKUP_RESTORE
                                BarnRoutes.HELP_ABOUT -> BarnStringKeys.NAV_HELP_ABOUT
                                else -> BarnStringKeys.APP_TITLE
                            }

                            val snackbarHostState = remember { SnackbarHostState() }
                            val snackbarController = remember { BarnSnackbarController() }
                            val uiScope = rememberCoroutineScope()
                            val isAppLockEnabled = !prefs?.pinHash.isNullOrBlank()

                            BarnScaffold(
                                currentRoute = currentRoute,
                                titleKey = titleKey,
                                isTopLevel = currentRoute in topLevelRoutes,
                                farmerId = activeFarmerId.value,
                                ownerName = activeFarmer?.ownerName ?: "Dairy Sathi",
                                farmSubtitle = listOfNotNull(
                                    activeFarmer?.farmName,
                                    activeFarmer?.village
                                ).joinToString(" · ").ifBlank { null },
                                isOffline = true,
                                fabSize = activeFabSize,
                                pinnedQuickActionIds = pinnedQuickActions,
                                snackbarHostState = snackbarHostState,
                                snackbarController = snackbarController,
                                isAppLockEnabled = isAppLockEnabled,
                                onLockAppClick = {
                                    uiScope.launch {
                                        appLockRepo.onAppBackgrounded()
                                        appLockViewModel.onAction(AppLockAction.RefreshLockState)
                                    }
                                },
                                activeThemePreference = snapshot.themePreference,
                                onThemePreferenceSelect = { pref ->
                                    uiScope.launch {
                                        themeController.updateThemePreference(pref).onFailure { err ->
                                            if (snackbarController.canShow(BarnSnackbarPriority.INFO)) {
                                                snackbarController.onShowStarted(BarnSnackbarPriority.INFO)
                                                snackbarHostState.showSnackbar(err.message ?: "Failed to save theme")
                                                snackbarController.onDismissed()
                                            }
                                        }
                                    }
                                },
                                onNavigate = { currentRoute = it },
                                onBack = { currentRoute = BarnRoutes.HOME },
                                onSearchClick = { searchViewModel.onAction(OfflineSearchAction.Open) },
                                onNotificationsClick = { currentRoute = BarnRoutes.HOME },
                                onFabPrimaryClick = {
                                    editingAnimalId = null
                                    currentRoute = BarnRoutes.ANIMAL_FORM
                                },
                                onQuickActionClick = { actionId ->
                                    when (actionId) {
                                        "open_trash" -> currentRoute = BarnRoutes.TRASH
                                        "log_heat" -> currentRoute = BarnRoutes.HEAT_FORM
                                        "record_ai" -> currentRoute = BarnRoutes.AI_FORM
                                        else -> {
                                            editingAnimalId = null
                                            currentRoute = BarnRoutes.ANIMAL_FORM
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Box(modifier = Modifier.fillMaxSize()) {
                                    when (currentRoute) {
                                        BarnRoutes.HOME -> {
                                            val homeViewModel = remember(activeFarmerId.value) {
                                                HomeViewModel(activeFarmerId, animalRepo, db)
                                            }
                                            DisposableEffect(homeViewModel) {
                                                onDispose { homeViewModel.close() }
                                            }
                                            HomeScreenContent(
                                                state = homeViewModel.state.value,
                                                onOpenAnimals = { currentRoute = BarnRoutes.ANIMALS },
                                                onOpenAnimalDetail = { id ->
                                                    selectedAnimalId = id
                                                    currentRoute = BarnRoutes.ANIMAL_DETAIL
                                                },
                                                onAddAnimal = {
                                                    editingAnimalId = null
                                                    currentRoute = BarnRoutes.ANIMAL_FORM
                                                },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                        BarnRoutes.ANIMAL_FORM -> {
                                            val initialFormMode = snapshot.formMode
                                            val formViewModel = remember(activeFarmerId.value, editingAnimalId?.value) {
                                                AnimalFormViewModel(
                                                    farmerId = activeFarmerId,
                                                    animalRepository = animalRepo,
                                                    draftRepository = RoomDraftRepository(db),
                                                    shedRepository = shedRepo,
                                                    photoCompressor = LocalPhotoCompressor(applicationContext),
                                                    editingAnimalId = editingAnimalId,
                                                    initialMode = initialFormMode
                                                )
                                            }
                                            AnimalFormScreen(
                                                viewModel = formViewModel,
                                                onBack = {
                                                    editingAnimalId = null
                                                    currentRoute = BarnRoutes.ANIMALS
                                                },
                                                onSaved = {
                                                    editingAnimalId = null
                                                    currentRoute = BarnRoutes.ANIMALS
                                                },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                        BarnRoutes.HEAT_FORM -> {
                                            val heatVm = remember(activeFarmerId.value, selectedAnimalId?.value) {
                                                com.vghost.dairysathiapp.ui.breeding.HeatFormViewModel(
                                                    farmerId = activeFarmerId,
                                                    db = db,
                                                    breedingRepository = breedingRepo,
                                                    initialAnimalId = selectedAnimalId
                                                )
                                            }
                                            DisposableEffect(heatVm) {
                                                onDispose { heatVm.close() }
                                            }
                                            com.vghost.dairysathiapp.ui.breeding.HeatFormScreen(
                                                viewModel = heatVm,
                                                onBack = { currentRoute = BarnRoutes.HOME },
                                                onSaved = { currentRoute = BarnRoutes.HOME },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                        BarnRoutes.AI_FORM -> {
                                            val aiVm = remember(activeFarmerId.value, selectedAnimalId?.value) {
                                                com.vghost.dairysathiapp.ui.breeding.AiFormViewModel(
                                                    farmerId = activeFarmerId,
                                                    db = db,
                                                    breedingRepository = breedingRepo,
                                                    initialAnimalId = selectedAnimalId
                                                )
                                            }
                                            DisposableEffect(aiVm) {
                                                onDispose { aiVm.close() }
                                            }
                                            com.vghost.dairysathiapp.ui.breeding.AiFormScreen(
                                                viewModel = aiVm,
                                                onBack = { currentRoute = BarnRoutes.HOME },
                                                onSaved = { currentRoute = BarnRoutes.HOME },
                                                onOpenManualHeat = { animalId ->
                                                    selectedAnimalId = animalId
                                                    currentRoute = BarnRoutes.HEAT_FORM
                                                },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                        BarnRoutes.PD_FORM -> {
                                            val pdVm = remember(activeFarmerId.value, selectedAnimalId?.value) {
                                                com.vghost.dairysathiapp.ui.breeding.PdFormViewModel(
                                                    farmerId = activeFarmerId,
                                                    db = db,
                                                    breedingRepository = breedingRepo,
                                                    initialAnimalId = selectedAnimalId
                                                )
                                            }
                                            DisposableEffect(pdVm) {
                                                onDispose { pdVm.close() }
                                            }
                                            com.vghost.dairysathiapp.ui.breeding.PdFormScreen(
                                                viewModel = pdVm,
                                                onBack = { currentRoute = BarnRoutes.HOME },
                                                onSaved = { currentRoute = BarnRoutes.HOME },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                        BarnRoutes.CALVING_FORM -> {
                                            val calvingVm = remember(activeFarmerId.value, selectedAnimalId?.value) {
                                                com.vghost.dairysathiapp.ui.breeding.CalvingFormViewModel(
                                                    farmerId = activeFarmerId,
                                                    db = db,
                                                    breedingRepository = breedingRepo,
                                                    initialAnimalId = selectedAnimalId
                                                )
                                            }
                                            DisposableEffect(calvingVm) {
                                                onDispose { calvingVm.close() }
                                            }
                                            com.vghost.dairysathiapp.ui.breeding.CalvingFormScreen(
                                                viewModel = calvingVm,
                                                onBack = { currentRoute = BarnRoutes.HOME },
                                                onSaved = { currentRoute = BarnRoutes.HOME },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                        BarnRoutes.ANIMALS -> {
                                            val listViewModel = remember(activeFarmerId.value) {
                                                AnimalListViewModel(activeFarmerId, animalRepo, shedRepo)
                                            }
                                            AnimalListScreenContent(
                                                state = listViewModel.state.value,
                                                onAction = listViewModel::onAction,
                                                onAnimalClick = { id ->
                                                    selectedAnimalId = id
                                                    currentRoute = BarnRoutes.ANIMAL_DETAIL
                                                },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                        BarnRoutes.ANIMAL_DETAIL -> {
                                            val detailId = selectedAnimalId
                                            if (detailId != null) {
                                                val detailViewModel = remember(activeFarmerId.value, detailId.value) {
                                                    AnimalDetailViewModel(activeFarmerId, detailId, animalRepo, shedRepo, db, breedingRepo)
                                                }
                                                DisposableEffect(detailViewModel) {
                                                    onDispose { detailViewModel.close() }
                                                }
                                                LaunchedEffect(detailViewModel) {
                                                    detailViewModel.events.collect { event ->
                                                        if (event is AnimalDetailEvent.Deleted) {
                                                            selectedAnimalId = null
                                                            currentRoute = BarnRoutes.ANIMALS
                                                        }
                                                    }
                                                }
                                                AnimalDetailScreenContent(
                                                    state = detailViewModel.state.value,
                                                    onAction = detailViewModel::onAction,
                                                    onNavigateToAnimal = { targetId ->
                                                        when (val nav = LineageLoopGuard.resolve(lineageBackStack + detailId.value, targetId.value)) {
                                                            is LineageLoopGuard.LineageNavigationAction.PopToExisting -> {
                                                                val idx = lineageBackStack.indexOf(nav.targetAnimalId)
                                                                lineageBackStack = if (idx >= 0) lineageBackStack.take(idx) else emptyList()
                                                                selectedAnimalId = AnimalId(nav.targetAnimalId)
                                                            }
                                                            is LineageLoopGuard.LineageNavigationAction.Push -> {
                                                                lineageBackStack = lineageBackStack + detailId.value
                                                                selectedAnimalId = AnimalId(nav.targetAnimalId)
                                                            }
                                                            LineageLoopGuard.LineageNavigationAction.HopLimitReached -> {
                                                                if (snackbarController.canShow(BarnSnackbarPriority.INFO)) {
                                                                    uiScope.launch {
                                                                        snackbarController.onShowStarted(BarnSnackbarPriority.INFO)
                                                                        snackbarHostState.showSnackbar("Max lineage depth (5) reached")
                                                                        snackbarController.onDismissed()
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    onEditAnimal = { editId ->
                                                        editingAnimalId = editId
                                                        currentRoute = BarnRoutes.ANIMAL_FORM
                                                    },
                                                    onQuickLogHealth = {
                                                        currentRoute = BarnRoutes.BREEDING_HEALTH
                                                    },
                                                    modifier = Modifier.padding(innerPadding)
                                                )
                                            }
                                        }
                                        BarnRoutes.TRASH -> {
                                            val trashViewModel = remember(activeFarmerId.value) {
                                                TrashViewModel(activeFarmerId, db, animalRepo, backupManager)
                                            }
                                            TrashScreenContent(
                                                state = trashViewModel.state.value,
                                                onAction = trashViewModel::onAction,
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                        BarnRoutes.SETTINGS, BarnRoutes.BACKUP_RESTORE -> {
                                            val settingsViewModel = remember(activeFarmerId.value) {
                                                SettingsViewModel(
                                                    farmerId = activeFarmerId,
                                                    onboardingRepo = onboardingRepo,
                                                    shedRepo = shedRepo,
                                                    appLockRepo = appLockRepo,
                                                    backupManager = backupManager,
                                                    db = db,
                                                    displayStore = themeController
                                                )
                                            }
                                            DisposableEffect(settingsViewModel) {
                                                onDispose { settingsViewModel.close() }
                                            }
                                            val settingsState = settingsViewModel.state.value
                                            LaunchedEffect(settingsState.statusKey, settingsState.statusMessage) {
                                                val msg = settingsState.statusKey?.let {
                                                    BarnStrings.resolve(it, activeLocale).text
                                                } ?: settingsState.statusMessage
                                                if (!msg.isNullOrBlank()) {
                                                    snackbarHostState.showSnackbar(msg)
                                                }
                                            }
                                            SettingsScreenContent(
                                                state = settingsState,
                                                onAction = settingsViewModel::onAction,
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                        BarnRoutes.BREEDING_HEALTH, BarnRoutes.BREEDING_STUB, BarnRoutes.HEALTH_STUB -> {
                                            val hubVm = remember(activeFarmerId.value) {
                                                BreedingHubViewModel(activeFarmerId, breedingRepo, db)
                                            }
                                            DisposableEffect(hubVm) {
                                                onDispose { hubVm.close() }
                                            }
                                            androidx.compose.foundation.layout.Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(innerPadding)
                                            ) {
                                                BreedingHubScreenContent(
                                                    state = hubVm.state.value,
                                                    locale = activeLocale,
                                                    onAction = hubVm::onAction,
                                                    onNavigateToRoute = { route -> currentRoute = route },
                                                    modifier = Modifier.weight(1f)
                                                )
                                                com.vghost.dairysathiapp.ui.health.HealthHubSectionContent(
                                                    summary = com.vghost.dairysathiapp.ui.health.HealthHubSummary(),
                                                    language = activeLocale,
                                                    onOpenVaccination = { currentRoute = "health_vaccination" },
                                                    onOpenDeworming = { currentRoute = "health_deworming" },
                                                    onOpenDehorning = { currentRoute = "health_dehorning" },
                                                    onOpenTreatment = { currentRoute = "health_treatment" },
                                                    onOpenMastitis = { currentRoute = "health_mastitis" },
                                                    onOpenEvp = { currentRoute = BarnRoutes.EVP_GUIDE }
                                                )
                                            }
                                        }
                                        BarnRoutes.EVP_GUIDE -> {
                                            EvpGuideStubScreen(modifier = Modifier.padding(innerPadding))
                                        }
                                        BarnRoutes.HELP_ABOUT -> {
                                            HelpAboutStubScreen(modifier = Modifier.padding(innerPadding))
                                        }
                                        else -> {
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

                                    OfflineSearchOverlay(
                                        state = searchViewModel.state.value,
                                        onAction = searchViewModel::onAction,
                                        onSelectAnimal = { id ->
                                            selectedAnimalId = id
                                            currentRoute = BarnRoutes.ANIMAL_DETAIL
                                        },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        lifecycle.removeObserver(clockObserver)
        ProcessLifecycleOwner.get().lifecycle.removeObserver(processObserver)
        super.onDestroy()
    }

    private fun applyEdgeToEdgeForTheme(themeMode: BarnThemeMode) {
        val isNight = themeMode == BarnThemeMode.NIGHT_VISION
        enableEdgeToEdge(
            statusBarStyle = if (isNight) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                )
            },
            navigationBarStyle = if (isNight) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                )
            }
        )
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

internal fun resolveEffectiveLocale(
    snapshot: BarnDisplaySnapshot,
    hasDbPreferences: Boolean,
    onboardingSelectedLocale: BarnLocale
): BarnLocale = if (snapshot.isCacheHydrated || hasDbPreferences) snapshot.locale else onboardingSelectedLocale
