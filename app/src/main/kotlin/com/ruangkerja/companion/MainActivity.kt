package com.ruangkerja.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.screens.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.viewmodel.AppViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var openNotifications by mutableStateOf(false)

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: android.content.Intent) {
        if (intent.getBooleanExtra(com.ruangkerja.companion.notification.NotificationHelper.EXTRA_OPEN_NOTIFICATIONS, false)) {
            openNotifications = true
        }
        if (!SharedInbox.accept(intent)) {
            android.widget.Toast.makeText(this, "Jenis berkas ini belum didukung.", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        com.ruangkerja.companion.util.StartupDiagnostics.install(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) intent?.let { handleIntent(it) }
        setContent {
            LaunchedEffect(Unit) { com.ruangkerja.companion.util.StartupDiagnostics.markFirstComposition() }
            val vm: AppViewModel = viewModel()
            val context = androidx.compose.ui.platform.LocalContext.current
            LaunchedEffect(vm) {
                val throttle = com.ruangkerja.companion.util.NotifyThrottle(15_000L)
                vm.storageWriteFailures.collect {
                    if (throttle.shouldNotify(android.os.SystemClock.elapsedRealtime())) {
                        android.widget.Toast.makeText(
                            context,
                            "Data tidak dapat disimpan ke penyimpanan perangkat. Periksa ruang penyimpanan, lalu coba lagi.",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            val themeMode by vm.themeMode.collectAsStateWithLifecycle()
            val accent by vm.accent.collectAsStateWithLifecycle()
            val language by vm.language.collectAsStateWithLifecycle()
            AppTheme(themeMode = themeMode, accent = accent, language = language) {
                RuangKerjaApp(vm, openNotifications = openNotifications, onNotificationsOpened = { openNotifications = false })
            }
        }
    }
}

@Composable
fun RuangKerjaApp(vm: AppViewModel, openNotifications: Boolean = false, onNotificationsOpened: () -> Unit = {}) {
    val nav = rememberNavController()
    val recovery by vm.passwordRecovery.collectAsStateWithLifecycle()
    val recoveryUser by vm.currentUser.collectAsStateWithLifecycle()
    if (recovery && recoveryUser != null) NewPasswordDialog(remember(vm) { akunMasukUi(vm) })
    val currentEntry by nav.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route ?: "home"
    val isHome = currentRoute in TABS.map { it.route }
    val isBeranda = currentRoute == "home"

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    val drafts by vm.drafts.collectAsStateWithLifecycle()
    val suggestionHistory by vm.suggestionHistory.collectAsStateWithLifecycle()

    LaunchedEffect(openNotifications) {
        if (openNotifications) {
            nav.navigate("notifications")
            onNotificationsOpened()
        }
    }

    LaunchedEffect(isBeranda) { if (!isBeranda && drawerState.isOpen) drawerState.close() }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isBeranda,
        drawerContent = {
            HomeDrawerContent(
                drafts = drafts,
                pendingSuggestionCount = suggestionHistory.count { it.status == "SEEN" || it.status == "SNOOZED" || it.status == "PENDING" },
                onOpenDraft = { d -> drawerScope.launch { drawerState.close(); vm.setDraftEditTarget(d) } },
                onNewDraft = { drawerScope.launch { drawerState.close(); vm.setShowCreateDraft(true) } },
                onDeleteDraft = { d -> vm.deleteDraft(d.id) },
                onMoveDraft = { d -> drawerScope.launch { drawerState.close(); vm.startManualMove(d) } },
                onToggleFavoriteDraft = { d -> vm.toggleFavoriteDraft(d) },
                onSettings = { drawerScope.launch { drawerState.close(); nav.navigate("settings") } },
                onNotifications = { drawerScope.launch { drawerState.close(); nav.navigate("notifications") } },
                profil = profilRingkas(vm),
                onProfile = { drawerScope.launch { drawerState.close(); nav.navigate("akun") } }
            )
        }
    ) {
    Scaffold(
        containerColor = AppBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isHome) {
                AppBottomBar(currentRoute = currentRoute, nav = nav)
            }
        }
    ) { padding ->
        val openTasksInJadwal: () -> Unit = {
            JadwalLaunchRequest.openTasksTab = true
            nav.navigate("schedule") {
                launchSingleTop = true
                popUpTo("home") { saveState = true }
                restoreState = true
            }
        }
        NavHost(
            navController = nav, startDestination = "home", modifier = Modifier.padding(padding).consumeWindowInsets(padding).background(AppBg),
            enterTransition = {
                if (initialState.destination.route in TAB_ROUTES && targetState.destination.route in TAB_ROUTES) fadeIn(animationSpec = tween(140))
                else slideInHorizontally(animationSpec = tween(130), initialOffsetX = { it / 5 }) + fadeIn(animationSpec = tween(120))
            },
            exitTransition = {
                if (initialState.destination.route in TAB_ROUTES && targetState.destination.route in TAB_ROUTES) fadeOut(animationSpec = tween(120))
                else slideOutHorizontally(animationSpec = tween(110), targetOffsetX = { -it / 8 }) + fadeOut(animationSpec = tween(100))
            },
            popEnterTransition = {
                if (initialState.destination.route in TAB_ROUTES && targetState.destination.route in TAB_ROUTES) fadeIn(animationSpec = tween(140))
                else slideInHorizontally(animationSpec = tween(130), initialOffsetX = { -it / 8 }) + fadeIn(animationSpec = tween(120))
            },
            popExitTransition = {
                if (initialState.destination.route in TAB_ROUTES && targetState.destination.route in TAB_ROUTES) fadeOut(animationSpec = tween(120))
                else slideOutHorizontally(animationSpec = tween(110), targetOffsetX = { it / 5 }) + fadeOut(animationSpec = tween(100))
            }
        ) {
            homeRoute(vm, nav, openTasksInJadwal, openDrawer = { drawerScope.launch { drawerState.open() } })
            workspaceRoute(vm, nav)
            chapterRoute(vm, nav)
            editorRoute(vm, nav)
            composable("progress") { ProgressScreen(vm.workspaces, vm.tasks) }
            activityRoute(vm, nav, openTasksInJadwal)
            scheduleRoute(vm)
            favoritRoute(vm, nav, openTasksInJadwal)
            settingsRoute(vm, nav)
            akunRoute(vm, nav)
            composable("notifications") { NotificationCenterScreen(vm.suggestionHistory, { s -> vm.reopenSuggestion(s) }, onBack = { nav.popBackStack() }) }
        }
    }
    }

    AppRootDialogs(vm)

    SharedInbox.pending?.let { shared ->
        val workspaces by vm.workspaces.collectAsStateWithLifecycle()
        com.ruangkerja.companion.ui.screens.BagikanMasukDialog(
            content = shared,
            workspaces = workspaces,
            ensureDefaultChapter = { wsId -> vm.ensureDefaultChapter(wsId) },
            addMaterial = { chId, text, title -> vm.addMaterial(chId, text, title) },
            importFromUrlInto = { url, target -> vm.importFromUrlInto(url, target) },
            onDone = { SharedInbox.pending = null }
        )
    }
}
