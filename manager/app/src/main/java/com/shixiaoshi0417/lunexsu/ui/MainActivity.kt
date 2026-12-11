package com.shixiaoshi0417.lunexsu.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.shixiaoshi0417.lunexsu.ui.theme.pack.currentFinaWallpaperTokens
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults.flingBehavior
import androidx.compose.foundation.pager.PagerDefaults.pageNestedScrollConnection
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import com.shixiaoshi0417.lunexsu.BuildConfig
import com.shixiaoshi0417.lunexsu.Natives
import com.shixiaoshi0417.lunexsu.R
import com.shixiaoshi0417.lunexsu.data.SavedSuperkey
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.BottomBar
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.FloatingBar
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.FloatingBarConfig
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.LocalFloatingBarReservedHeight
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.LocalFloatingBarVisible
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.LocalIsFloatingNavMode
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.MainPagerState
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.NavMode
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.NavigationBadgeState
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.NavigationRailMaterial
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.FinaNavigationRail
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.NavigationRailMiuix
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.WithMiuixPageRailInsets
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.floatingBarReservedHeight
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.floatingBarVisible
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.isRealTimeBlurAvailable
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.navBarLiquefiable
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.rememberFloatingBarVisibilityState
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.rememberMainPagerState
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.rememberMaterialNavigationRailState
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.rememberMiuixNavigationRailState
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.rememberNavBarGlassLiquidState
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.rememberNavMode
import com.shixiaoshi0417.lunexsu.ui.component.bottombar.useNavigationRail
import com.shixiaoshi0417.lunexsu.ui.component.dialog.GlassModalFocusHost
import com.shixiaoshi0417.lunexsu.ui.component.miuix.GlassMenuHost
import com.shixiaoshi0417.lunexsu.ui.component.miuix.GlassSearchRoute
import com.shixiaoshi0417.lunexsu.ui.navigation3.IntentDispatcher
import com.shixiaoshi0417.lunexsu.ui.navigation3.LocalNavigator
import com.shixiaoshi0417.lunexsu.ui.navigation3.Navigator
import com.shixiaoshi0417.lunexsu.ui.navigation3.Route
import com.shixiaoshi0417.lunexsu.ui.navigation3.rememberNavigator
import com.shixiaoshi0417.lunexsu.ui.navigation3.themeEntry
import com.shixiaoshi0417.lunexsu.ui.screen.about.AboutScreen
import com.shixiaoshi0417.lunexsu.ui.screen.appprofile.AppProfileScreen
import com.shixiaoshi0417.lunexsu.ui.screen.colorpalette.ColorPaletteScreen
import com.shixiaoshi0417.lunexsu.ui.screen.executemoduleaction.ExecuteModuleActionScreen
import com.shixiaoshi0417.lunexsu.ui.screen.flash.FlashScreen
import com.shixiaoshi0417.lunexsu.ui.screen.font.FontScreen
import com.shixiaoshi0417.lunexsu.ui.screen.home.HomePager
import com.shixiaoshi0417.lunexsu.ui.screen.home.LocalHomeLayoutOptions
import com.shixiaoshi0417.lunexsu.ui.screen.install.InstallScreen
import com.shixiaoshi0417.lunexsu.ui.screen.module.ModulePager
import com.shixiaoshi0417.lunexsu.ui.screen.modulerepo.ModuleRepoDetailScreen
import com.shixiaoshi0417.lunexsu.ui.screen.modulerepo.ModuleRepoScreen
import com.shixiaoshi0417.lunexsu.ui.screen.scriptrun.ScriptRunScreen
import com.shixiaoshi0417.lunexsu.ui.screen.settings.SettingPager
import com.shixiaoshi0417.lunexsu.ui.screen.sulog.SulogScreen
import com.shixiaoshi0417.lunexsu.ui.screen.superuser.SuperUserPager
import com.shixiaoshi0417.lunexsu.ui.screen.template.AppProfileTemplateScreen
import com.shixiaoshi0417.lunexsu.ui.screen.templateeditor.TemplateEditorScreen
import com.shixiaoshi0417.lunexsu.ui.screen.themestore.MyThemesScreen
import com.shixiaoshi0417.lunexsu.ui.screen.themestore.ThemeStoreScreen
import com.shixiaoshi0417.lunexsu.ui.theme.LocalColorMode
import com.shixiaoshi0417.lunexsu.ui.theme.LocalEnableBlur
import com.shixiaoshi0417.lunexsu.ui.theme.LocalEnableFloatingBottomBar
import com.shixiaoshi0417.lunexsu.ui.theme.LocalEnableNavigationBadge
import com.shixiaoshi0417.lunexsu.ui.theme.LocalModuleDescriptionMaxLines
import com.shixiaoshi0417.lunexsu.ui.theme.LunexSUTheme
import com.shixiaoshi0417.lunexsu.ui.theme.pack.LocalFinaThemeUi
import com.shixiaoshi0417.lunexsu.ui.theme.pack.LocalThemePackBackground
import com.shixiaoshi0417.lunexsu.ui.theme.pack.ThemePackLanguage
import com.shixiaoshi0417.lunexsu.ui.theme.pack.ThemePackMusic
import com.shixiaoshi0417.lunexsu.ui.theme.pack.ThemePackState
import com.shixiaoshi0417.lunexsu.ui.theme.pack.ThemePackWallpaper
import com.shixiaoshi0417.lunexsu.ui.util.LocalPageBackdrop
import com.shixiaoshi0417.lunexsu.ui.util.getSuperuserCount
import com.shixiaoshi0417.lunexsu.ui.util.install
import com.shixiaoshi0417.lunexsu.ui.util.rememberBlurBackdrop
import com.shixiaoshi0417.lunexsu.ui.util.rememberContentReady
import com.shixiaoshi0417.lunexsu.ui.viewmodel.MainActivityViewModel
import com.shixiaoshi0417.lunexsu.ui.viewmodel.MainPagerConfig
import com.shixiaoshi0417.lunexsu.ui.viewmodel.ModuleViewModel
import com.shixiaoshi0417.lunexsu.ui.viewmodel.SuperUserViewModel
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerGestureNestedScrollConnection
import top.yukonga.miuix.kmp.utils.PagerInterceptionMode
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.pagerGestureOverride

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(ThemePackLanguage.wrap(newBase))
    }

    private val intentChannel = Channel<Intent>(capacity = Channel.BUFFERED)
    private var contentReady = false
    private var splashStartedAt = 0L
    private val splashAnimationDurationMs = 500L


    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashStartedAt = SystemClock.uptimeMillis()
        super.onCreate(savedInstanceState)
        ThemePackState.reload(this)
        splashScreen.setKeepOnScreenCondition {
            !contentReady || SystemClock.uptimeMillis() - splashStartedAt < splashAnimationDurationMs
        }

        val isManager = Natives.isManager
        if (isManager && Natives.kernelUAPIVersion == Natives.managerUAPIVersion) install()

        if (savedInstanceState == null) intent?.let { intentChannel.trySend(it) }

        val demoPreferences = if (BuildConfig.NO_ROOT_DEMO) getSharedPreferences("no_root_demo_ui", MODE_PRIVATE) else null
        val showDemoNotice = demoPreferences?.getBoolean("notice_dismissed", false) == false

        setContent {
            val viewModel = viewModel<MainActivityViewModel>()
            val moduleViewModel = viewModel<ModuleViewModel>()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val selectedMainPage by viewModel.selectedMainPage.collectAsStateWithLifecycle()
            val appSettings = uiState.appSettings
            // Probe the current Core, never a saved "installed once" flag or the presence of a pack.
            val authenticationGeneration by SavedSuperkey.authenticationGeneration.collectAsStateWithLifecycle()
            var coreInstalled by remember(authenticationGeneration) { mutableStateOf(Natives.isManager) }
            LifecycleResumeEffect(authenticationGeneration) {
                coreInstalled = Natives.isManager
                onPauseOrDispose { }
            }
            val presentation = managerUiPresentation(uiState.uiMode, ThemePackState.active != null, coreInstalled)
            val finaThemeUi = presentation.finaThemeUi
            val uiMode = presentation.uiMode
            val darkMode = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && isSystemInDarkTheme())

            DisposableEffect(darkMode) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode },
                )
                window.isNavigationBarContrastEnforced = false
                onDispose { }
            }

            val navigator = rememberNavigator(Route.Main)
            val context = LocalContext.current
            val uriHandler = LocalUriHandler.current
            val systemDensity = LocalDensity.current
            val density = remember(systemDensity, uiState.pageScale) {
                Density(systemDensity.density * uiState.pageScale, systemDensity.fontScale)
            }

            CompositionLocalProvider(
                LocalUriHandler provides object : UriHandler {
                    override fun openUri(uri: String) {
                        try {
                            uriHandler.openUri(uri)
                        } catch (_: IllegalArgumentException) {
                            Toast.makeText(context, R.string.external_link_open_failed, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                LocalNavigator provides navigator,
                LocalDensity provides density,
                LocalColorMode provides appSettings.colorMode.value,
                LocalEnableBlur provides uiState.enableBlur,
                LocalEnableFloatingBottomBar provides uiState.enableFloatingBottomBar,
                LocalEnableNavigationBadge provides uiState.enableNavigationBadge,
                LocalModuleDescriptionMaxLines provides uiState.moduleDescriptionMaxLines,
                LocalUiMode provides uiMode,
                LocalFinaThemeUi provides finaThemeUi,
                LocalThemePackBackground provides (finaThemeUi && ThemePackState.hasBackground),
                LocalHomeLayoutOptions provides uiState.homeLayout,
            ) {
                LunexSUTheme(appSettings = appSettings, uiMode = uiMode) {
                    ThemePackMusic()
                    val swipeDismiss = if (uiState.enableSwipeDismiss) {
                        if (LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) {
                            NavSwipeDirection.RightToLeft
                        } else {
                            NavSwipeDirection.LeftToRight
                        }
                    } else {
                        NavSwipeDirection.None
                    }
                    val flashRoute = navigator.current() as? Route.Flash
                    var flashBackEnabled by remember(flashRoute) { mutableStateOf(false) }
                    val scriptRunRoute = navigator.current() as? Route.ScriptRun
                    var scriptRunBackEnabled by remember(scriptRunRoute) { mutableStateOf(true) }
                    // Read here, not inside the NavDisplay builder: NavDisplay only rebuilds its entries
                    // (and their swipeDismiss) when the builder lambda changes, so it must capture the value.
                    val scriptRunSwipeDismiss = if (scriptRunBackEnabled) swipeDismiss else NavSwipeDirection.None
                    val mainScreenEntry: @Composable (Route) -> Unit = { route ->
                        GlassSearchRoute(active = navigator.current() == route) {
                            MainScreen(
                                initialPage = selectedMainPage,
                                moduleViewModel = moduleViewModel,
                                pagerInterceptionMode = uiState.pagerInterceptionMode,
                                onPageChanged = viewModel::setSelectedMainPage,
                            )
                        }
                    }

                    val navDisplay = @Composable {
                        NavDisplay(
                            backStack = navigator.backStack,
                            effects = NavDisplayEffects(cornerClipRadius = rememberNavSystemCornerRadius()),
                            onBack = {
                                when (val top = navigator.current()) {
                                    is Route.TemplateEditor -> {
                                        if (!top.readOnly) {
                                            navigator.setResult("template_edit", true)
                                        } else {
                                            navigator.pop()
                                        }
                                    }

                                    else -> navigator.pop()
                                }
                            }) {
                            themeEntry<Route.Main>(swipeDismiss = swipeDismiss) { mainScreenEntry(it) }
                            themeEntry<Route.About>(swipeDismiss = swipeDismiss) { AboutScreen() }
                            themeEntry<Route.Susfs>(swipeDismiss = swipeDismiss) { com.shixiaoshi0417.lunexsu.ui.screen.susfs.SusfsScreen() }
                            themeEntry<Route.Sui>(swipeDismiss = swipeDismiss) { com.shixiaoshi0417.lunexsu.ui.screen.sui.SuiScreen() }
                            themeEntry<Route.Sulog>(swipeDismiss = swipeDismiss) { key ->
                                GlassSearchRoute(active = navigator.current() == key) { SulogScreen() }
                            }
                            themeEntry<Route.ColorPalette>(swipeDismiss = swipeDismiss) { ColorPaletteScreen() }
                            themeEntry<Route.Font>(swipeDismiss = swipeDismiss) { FontScreen() }
                            themeEntry<Route.ThemeStore>(swipeDismiss = swipeDismiss) { ThemeStoreScreen() }
                            themeEntry<Route.MyThemes>(swipeDismiss = swipeDismiss) { MyThemesScreen() }
                            themeEntry<Route.AppProfileTemplate>(swipeDismiss = swipeDismiss) { AppProfileTemplateScreen() }
                            themeEntry<Route.TemplateEditor>(swipeDismiss = swipeDismiss) { key -> TemplateEditorScreen(key.template, key.readOnly) }
                            themeEntry<Route.AppProfile>(swipeDismiss = swipeDismiss) { key -> AppProfileScreen(key.uid) }
                            themeEntry<Route.ModuleRepo>(swipeDismiss = swipeDismiss) { key ->
                                GlassSearchRoute(active = navigator.current() == key) { ModuleRepoScreen(moduleViewModel) }
                            }
                            themeEntry<Route.ModuleRepoDetail>(swipeDismiss = swipeDismiss) { key ->
                                ModuleRepoDetailScreen(
                                    key.module,
                                    moduleViewModel
                                )
                            }
                            themeEntry<Route.Install>(swipeDismiss = swipeDismiss) { InstallScreen() }
                            themeEntry<Route.Flash>(swipeDismiss = if (flashBackEnabled) swipeDismiss else NavSwipeDirection.None) { key ->
                                FlashScreen(
                                    key.flashIt,
                                    onBackEnabledChange = { enabled ->
                                        if (navigator.current() == key) flashBackEnabled = enabled
                                    },
                                    onModuleFlashFinished = {
                                        moduleViewModel.markNeedRefresh()
                                        moduleViewModel.fetchModuleList()
                                    },
                                )
                            }
                            themeEntry<Route.ExecuteModuleAction>(swipeDismiss = swipeDismiss) { key ->
                                ExecuteModuleActionScreen(
                                    key.moduleId,
                                    key.fromShortcut
                                )
                            }
                            themeEntry<Route.ScriptRun>(swipeDismiss = scriptRunSwipeDismiss) { key ->
                                ScriptRunScreen(
                                    key.arg,
                                    onBackEnabledChange = { enabled ->
                                        if (navigator.current() == key) scriptRunBackEnabled = enabled
                                    },
                                )
                            }
                            themeEntry<Route.Home>(swipeDismiss = swipeDismiss) { mainScreenEntry(it) }
                            themeEntry<Route.SuperUser>(swipeDismiss = swipeDismiss) { mainScreenEntry(it) }
                            themeEntry<Route.Module>(swipeDismiss = swipeDismiss) { mainScreenEntry(it) }
                            themeEntry<Route.Settings>(swipeDismiss = swipeDismiss) { mainScreenEntry(it) }
                        }
                    }

                    val scaffoldContent = @Composable {
                        when (uiMode) {
                            UiMode.Material -> androidx.compose.material3.Scaffold(
                                containerColor = if (LocalThemePackBackground.current) Color.Transparent else MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                IntentDispatcher(intentChannel = intentChannel)
                                navDisplay()
                            }

                            // Ordinary MIUIX keeps its native scaffold, now with the glass page backdrop.
                            UiMode.Miuix -> {
                                val pageBackdrop = rememberBlurBackdrop(uiState.enableBlur)
                                Scaffold {
                                    CompositionLocalProvider(LocalPageBackdrop provides pageBackdrop) {
                                        GlassModalFocusHost(activeDestination = navigator.current()) {
                                            IntentDispatcher(intentChannel = intentChannel)
                                            GlassMenuHost {
                                                Box(Modifier.then(if (pageBackdrop != null) Modifier.layerBackdrop(pageBackdrop) else Modifier)) {
                                                    navDisplay()
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (showDemoNotice) {
                        Column(Modifier.fillMaxSize()) {
                            com.shixiaoshi0417.lunexsu.ui.component.NoRootDemoBanner(onDismiss = {
                                demoPreferences?.edit()?.putBoolean("notice_dismissed", true)?.apply()
                                // Recreate backdrop/navigation layers at their final full-window size.
                                // Keeping resized layers from the banner layout can retain a stale blur.
                                recreate()
                            })
                            Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) { scaffoldContent() }
                        }
                    } else {
                        // Restore the ordinary full-window root, with no banner/inset wrapper left behind.
                        Box(Modifier.fillMaxSize().clipToBounds()) { scaffoldContent() }
                    }
                    SideEffect { contentReady = true }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.shixiaoshi0417.lunexsu.data.sui.SuiManager.onForeground()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intentChannel.trySend(intent)
    }
}

val LocalMainPagerState = staticCompositionLocalOf<MainPagerState> { error("LocalMainPagerState not provided") }

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainScreen(
    initialPage: Int = 0,
    moduleViewModel: ModuleViewModel,
    pagerInterceptionMode: Int = PagerInterceptionMode.CrossAxis.ordinal,
    onPageChanged: (Int) -> Unit = {},
) {
    val navController = LocalNavigator.current
    val enableBlur = LocalEnableBlur.current
    val enableFloatingBottomBar = LocalEnableFloatingBottomBar.current
    val useNavigationRail = useNavigationRail(enableFloatingBottomBar)
    val uiMode = LocalUiMode.current
    val isFullFeatured = Natives.isFullFeatured()
    val glassRailState = if (useNavigationRail && uiMode == UiMode.Miuix && isFullFeatured) {
        rememberMiuixNavigationRailState()
    } else {
        null
    }
    val materialRailState = if (useNavigationRail && uiMode == UiMode.Material && isFullFeatured) {
        rememberMaterialNavigationRailState()
    } else {
        null
    }
    val railAnimating: (() -> Boolean)? = remember(glassRailState, materialRailState) {
        when {
            glassRailState != null -> ({ glassRailState.progress != if (glassRailState.expanded) 1f else 0f })
            materialRailState != null -> ({ materialRailState.isAnimating })
            else -> null
        }
    }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { MainPagerConfig.PAGE_COUNT })
    val mainPagerState = rememberMainPagerState(
        pagerState = pagerState,
        animatePageChanges = { glassRailState?.let { !it.expanded } ?: !useNavigationRail },
    )
    val authenticationGeneration by SavedSuperkey.authenticationGeneration.collectAsStateWithLifecycle()
    val pagerMode = PagerInterceptionMode.entries.getOrElse(pagerInterceptionMode) {
        PagerInterceptionMode.Native
    }
    val interceptPagerGestures = pagerMode == PagerInterceptionMode.CrossAxis
    var userScrollEnabled by remember(isFullFeatured) { mutableStateOf(isFullFeatured) }

    val enableNavigationBadge = LocalEnableNavigationBadge.current
    val badgeEnabled = enableNavigationBadge && isFullFeatured
    val moduleUiState by moduleViewModel.uiState.collectAsStateWithLifecycle()

    val superUserViewModel = viewModel<SuperUserViewModel>()
    val grantedUidCount by remember(superUserViewModel) {
        superUserViewModel.uiState
            .map { state -> state.groupedApps.count { it.anyAllowSu } }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(0)

    // A newly authenticated superkey session must load the lists that were hidden before it.
    LifecycleResumeEffect(isFullFeatured, authenticationGeneration, moduleViewModel) {
        if (isFullFeatured) {
            val state = moduleViewModel.uiState.value
            if (!state.hasLoaded && !state.isRefreshing) {
                moduleViewModel.fetchModuleList()
            }
        }
        onPauseOrDispose {}
    }

    LaunchedEffect(isFullFeatured, authenticationGeneration, superUserViewModel) {
        if (isFullFeatured) {
            val state = superUserViewModel.uiState.value
            if (!state.hasLoaded && !state.isRefreshing) {
                superUserViewModel.initializePreferences()
                superUserViewModel.loadAppList()
            }
        }
    }

    // Read effective kernel grants: an unchanged app list cannot report Once consumption or expiry.
    // Stop polling when backgrounded and refresh immediately when resumed.
    var superuserCount by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, isFullFeatured, grantedUidCount) {
        if (!isFullFeatured) {
            superuserCount = 0
            return@LaunchedEffect
        }
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                superuserCount = withContext(Dispatchers.IO) { getSuperuserCount() }
                delay(1000)
            }
        }
    }
    val moduleEnabledCount = moduleUiState.modules.count { it.enabled }

    val navigationBadge = if (badgeEnabled) {
        NavigationBadgeState(
            superuserCount = superuserCount,
            moduleEnabledCount = moduleEnabledCount,
            moduleUpdatableCount = moduleUiState.updateInfo.count { it.value.downloadUrl.isNotBlank() },
        )
    } else {
        NavigationBadgeState()
    }
    val surfaceColor = when (uiMode) {
        // Blur is not used in Material, this is just a placeholder; it never covers a pack wallpaper.
        UiMode.Material -> if (currentFinaWallpaperTokens() != null) Color.Transparent else MaterialTheme.colorScheme.surface
        UiMode.Miuix -> MiuixTheme.colorScheme.surface
    }
    val blurBackdrop = rememberBlurBackdrop(uiMode == UiMode.Miuix && enableBlur && !useNavigationRail && !enableFloatingBottomBar)

    val backdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)

    val settledPage = mainPagerState.pagerState.settledPage
    LaunchedEffect(settledPage) {
        onPageChanged(settledPage)
    }

    val currentPage = mainPagerState.pagerState.currentPage
    LaunchedEffect(currentPage) {
        mainPagerState.syncPage()
    }

    MainScreenBackHandler(mainPagerState, navController)

    CompositionLocalProvider(
        LocalMainPagerState provides mainPagerState
    ) {
        val contentReady = rememberContentReady()
        val pagerFlingBehavior = flingBehavior(
            state = mainPagerState.pagerState,
            snapAnimationSpec = PagerNavigationSpringSpec,
        )
        // FinaSU navigation is exclusive to the dedicated theme presentation.
        val navMode = if (LocalFinaThemeUi.current) rememberNavMode() else NavMode.Auto
        val floatingBarEnabled = LocalFinaThemeUi.current && !useNavigationRail && navMode == NavMode.Floating
        val floatingBarRevision by FloatingBarConfig.revision.collectAsStateWithLifecycle()
        val floatingBarStyle = remember(floatingBarRevision) { FloatingBarConfig.style }
        val floatingBarCompact = remember(floatingBarRevision) { FloatingBarConfig.compact }
        val floatingBarGlassEnabled = floatingBarEnabled &&
            remember(floatingBarRevision) { FloatingBarConfig.glass } &&
            isRealTimeBlurAvailable()
        val floatingLiquidState = if (floatingBarGlassEnabled) rememberNavBarGlassLiquidState() else null
        val floatingAutoHide = remember(floatingBarRevision) { FloatingBarConfig.autoHide }
        val floatingSwipeHide = remember(floatingBarRevision) { FloatingBarConfig.swipeHide }
        val floatingBarVisibility = rememberFloatingBarVisibilityState(
            enabled = floatingBarEnabled,
            autoHide = floatingAutoHide,
            swipeHide = floatingSwipeHide,
        )
        val pagerContent = @Composable { bottomInnerPadding: Dp ->
            Box(
                modifier = (if (blurBackdrop != null) Modifier.layerBackdrop(blurBackdrop) else Modifier)
                    .navBarLiquefiable(floatingLiquidState)
            ) {
                HorizontalPager(
                    modifier = Modifier
                        .then(if (uiMode == UiMode.Miuix) Modifier.focusRestorer() else Modifier)
                        .pagerGestureOverride(
                            pagerState = mainPagerState.pagerState,
                            flingBehavior = pagerFlingBehavior,
                            mode = pagerMode,
                            enabled = userScrollEnabled,
                        )
                        .then(if (enableFloatingBottomBar && isRuntimeShaderSupported()) Modifier.layerBackdrop(backdrop) else Modifier),
                    state = mainPagerState.pagerState,
                    beyondViewportPageCount = if (contentReady) 3 else 0,
                    overscrollEffect = null,
                    userScrollEnabled = userScrollEnabled && !interceptPagerGestures,
                    pageNestedScrollConnection = if (interceptPagerGestures) {
                        PagerGestureNestedScrollConnection
                    } else {
                        pageNestedScrollConnection(
                            state = mainPagerState.pagerState,
                            orientation = androidx.compose.foundation.gestures.Orientation.Horizontal,
                        )
                    },
                    flingBehavior = pagerFlingBehavior,
                ) { page ->
                    val isCurrentPage = page == settledPage
                    MainPagerPage(page, uiMode, railAnimating) {
                      Box(Modifier.fillMaxSize().clipToBounds()) {
                        if (LocalFinaThemeUi.current) ThemePackWallpaper(page, isCurrentPage)
                        when (page) {
                            0 -> if (contentReady || isCurrentPage) HomePager(
                                navigator = navController,
                                bottomInnerPadding = bottomInnerPadding,
                                isCurrentPage = isCurrentPage,
                                superuserCount = superuserCount,
                                moduleEnabledCount = moduleEnabledCount,
                            )
                            1 -> if (contentReady || isCurrentPage) SuperUserPager(navController, bottomInnerPadding, isCurrentPage)
                            2 -> if (contentReady || isCurrentPage) ModulePager(bottomInnerPadding, isCurrentPage, moduleViewModel)
                            3 -> if (contentReady || isCurrentPage) SettingPager(navController, bottomInnerPadding, isCurrentPage)
                        }
                      }
                    }
                }
            }
        }

        if (useNavigationRail) {
            val startInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Start)
            val navBarBottomPadding = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

            when (uiMode) {
                UiMode.Material -> androidx.compose.material3.Scaffold(
                    containerColor = if (LocalThemePackBackground.current) Color.Transparent else MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row {
                        if (materialRailState != null) {
                            if (LocalFinaThemeUi.current) FinaNavigationRail(navigationBadge)
                            else NavigationRailMaterial(navigationBadge, materialRailState)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .consumeWindowInsets(startInsets)
                        ) {
                            pagerContent(navBarBottomPadding)
                        }
                    }
                }

                UiMode.Miuix -> Scaffold(popupHost = {}) { _ ->
                    if (glassRailState != null) {
                        NavigationRailMiuix(navigationBadge, glassRailState) { pagerContent(navBarBottomPadding) }
                    } else {
                        pagerContent(navBarBottomPadding)
                    }
                }
            }
        } else if (floatingBarEnabled) {
            val visible = floatingBarVisible(floatingBarVisibility, floatingAutoHide, floatingSwipeHide)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (LocalThemePackBackground.current) Color.Transparent else MaterialTheme.colorScheme.surfaceContainer
                    )
                    .nestedScroll(floatingBarVisibility.connection)
            ) {
                val floatingBarReserved = floatingBarReservedHeight(floatingBarCompact, floatingBarStyle)
                CompositionLocalProvider(
                    LocalIsFloatingNavMode provides true,
                    LocalFloatingBarVisible provides visible,
                    LocalFloatingBarReservedHeight provides floatingBarReserved,
                ) {
                    pagerContent(
                        floatingBarReserved + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    )
                    AnimatedVisibility(
                        visible = visible,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    ) {
                        FloatingBar(
                            navigationBadge = navigationBadge,
                            liquidState = floatingLiquidState,
                            onUserInteraction = { floatingBarVisibility.onUserInteraction() },
                        )
                    }
                }
            }
        } else {
            val bottomBar = @Composable {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BottomBar(
                        blurBackdrop = blurBackdrop,
                        backdrop = backdrop,
                        navigationBadge = navigationBadge,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }

            when (uiMode) {
                UiMode.Material -> androidx.compose.material3.Scaffold(
                    bottomBar = bottomBar,
                    containerColor = if (LocalThemePackBackground.current) Color.Transparent else MaterialTheme.colorScheme.surfaceContainer
                ) { innerPadding ->
                    pagerContent(innerPadding.calculateBottomPadding())
                }

                UiMode.Miuix -> Scaffold(bottomBar = bottomBar, popupHost = {}) { innerPadding ->
                    pagerContent(innerPadding.calculateBottomPadding())
                }
            }
        }
    }
}

@Composable
private fun MainPagerPage(
    page: Int,
    uiMode: UiMode,
    railAnimating: (() -> Boolean)?,
    content: @Composable () -> Unit,
) {
    if (railAnimating == null) {
        content()
        return
    }

    val pagerState = LocalMainPagerState.current.pagerState
    val freeze = remember(pagerState, page, railAnimating) {
        derivedStateOf {
            kotlin.math.abs(page - pagerState.currentPage - pagerState.currentPageOffsetFraction) >= 1f && railAnimating()
        }
    }
    // Update preloaded pages at rest, before the next swipe can expose their old layout.
    val shouldFreeze = remember(freeze) { { freeze.value } }
    when (uiMode) {
        UiMode.Miuix -> WithMiuixPageRailInsets(shouldFreeze, content)
        UiMode.Material -> Box(remember(shouldFreeze) { Modifier.keepPageWidthWhileFrozen(shouldFreeze) }) { content() }
    }
}

private fun Modifier.keepPageWidthWhileFrozen(freeze: () -> Boolean): Modifier {
    var lastWidth: Constraints? = null
    return clipToBounds().layout { measurable, constraints ->
        val held = lastWidth
        val used = if (freeze() && held != null) {
            constraints.copy(minWidth = held.minWidth, maxWidth = held.maxWidth)
        } else {
            constraints.also { lastWidth = it }
        }
        val placeable = measurable.measure(used)
        layout(constraints.constrainWidth(placeable.width), placeable.height) {
            placeable.placeRelative(0, 0)
        }
    }
}


@Composable
private fun MainScreenBackHandler(
    mainState: MainPagerState,
    navController: Navigator,
) {
    val isPagerBackHandlerEnabled by remember {
        derivedStateOf {
            navController.current() is Route.Main && navController.backStackSize() == 1 && mainState.selectedPage != 0
        }
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)

    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = isPagerBackHandlerEnabled,
        onBackCompleted = {
            mainState.animateToPage(0)
        }
    )
}
