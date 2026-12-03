package com.samuderakepri

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.samuderakepri.ads.AdMobManager
import com.samuderakepri.data.model.NewsConstants
import com.samuderakepri.ui.components.ToastBanner
import com.samuderakepri.ui.navigation.AppRoute
import com.samuderakepri.ui.screens.ArticleDetailScreen
import com.samuderakepri.ui.screens.GelarFaktaScreen
import com.samuderakepri.ui.screens.HomeScreen
import com.samuderakepri.ui.screens.ProfileScreen
import com.samuderakepri.ui.screens.SavedScreen
import com.samuderakepri.ui.screens.SplashScreen
import com.samuderakepri.ui.screens.WebPortalScreen
import com.samuderakepri.ui.theme.LocalSamuderaPalette
import com.samuderakepri.ui.theme.SamuderaKepriTheme
import com.samuderakepri.ui.viewmodel.SamuderaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: SamuderaViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            var showSplash by remember { mutableStateOf(true) }

            SamuderaKepriTheme(darkTheme = state.preferences.isDarkTheme) {
                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(durationMillis = 500),
                    label = "splash_to_main_crossfade",
                ) { isSplashVisible ->
                    if (isSplashVisible) {
                        SplashScreen(
                            onFinished = { showSplash = false },
                        )
                    } else {
                        SamuderaAppShell(
                            viewModel = viewModel,
                            activity = this@MainActivity,
                        )
                    }
                }
            }
        }
    }
}

private data class BottomNavTab(
    val route: AppRoute,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
private fun SamuderaAppShell(
    viewModel: SamuderaViewModel,
    activity: ComponentActivity,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val context = LocalContext.current
    val palette = LocalSamuderaPalette.current

    LaunchedEffect(state.isOnline) {
        if (state.isOnline) {
            AdMobManager.preloadInterstitial(activity, isOnline = true)
            AdMobManager.preloadRewarded(activity, isOnline = true)
        }
    }

    fun openArticleDetail(articleId: String) {
        navController.navigate(AppRoute.ArticleDetail(articleId))
        AdMobManager.onArticleOpened(
            activity = activity,
            isOnline = state.isOnline,
            hasError = !state.feedErrorMessage.isNullOrBlank(),
        )
    }

    val navTabs = listOf(
        BottomNavTab(
            route = AppRoute.Home,
            labelRes = R.string.nav_beranda,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            testTag = "nav_tab_beranda",
        ),
        BottomNavTab(
            route = AppRoute.GelarFakta,
            labelRes = R.string.nav_gelar_fakta,
            selectedIcon = Icons.Filled.Gavel,
            unselectedIcon = Icons.Outlined.Gavel,
            testTag = "nav_tab_gelar_fakta",
        ),
        BottomNavTab(
            route = AppRoute.Saved,
            labelRes = R.string.nav_tersimpan,
            selectedIcon = Icons.Filled.Bookmark,
            unselectedIcon = Icons.Outlined.BookmarkBorder,
            testTag = "nav_tab_tersimpan",
        ),
        BottomNavTab(
            route = AppRoute.Profile,
            labelRes = R.string.nav_profil,
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person,
            testTag = "nav_tab_profil",
        ),
    )

    val isTopLevelTab = destination == null ||
        destination.hasRoute<AppRoute.Home>() ||
        destination.hasRoute<AppRoute.GelarFakta>() ||
        destination.hasRoute<AppRoute.Saved>() ||
        destination.hasRoute<AppRoute.Profile>()

    fun navigateToTopTab(target: AppRoute) {
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = palette.brandAccent,
        selectedTextColor = palette.brandAccent,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    val railItemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = palette.brandAccent,
        selectedTextColor = palette.brandAccent,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (isTopLevelTab && !useNavigationRail) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = palette.cardBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = palette.bottomBarBg,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            navTabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    AppRoute.Home -> destination == null || destination.hasRoute<AppRoute.Home>()
                                    AppRoute.GelarFakta -> destination?.hasRoute<AppRoute.GelarFakta>() == true
                                    AppRoute.Saved -> destination?.hasRoute<AppRoute.Saved>() == true
                                    AppRoute.Profile -> destination?.hasRoute<AppRoute.Profile>() == true
                                    else -> false
                                }
                                val label = stringResource(tab.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = navItemColors,
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isTopLevelTab && useNavigationRail) {
                        NavigationRail(
                            containerColor = palette.bottomBarBg,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            navTabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    AppRoute.Home -> destination == null || destination.hasRoute<AppRoute.Home>()
                                    AppRoute.GelarFakta -> destination?.hasRoute<AppRoute.GelarFakta>() == true
                                    AppRoute.Saved -> destination?.hasRoute<AppRoute.Saved>() == true
                                    AppRoute.Profile -> destination?.hasRoute<AppRoute.Profile>() == true
                                    else -> false
                                }
                                val label = stringResource(tab.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = railItemColors,
                                    modifier = Modifier.testTag("${tab.testTag}_rail"),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        val contentModifier = if (useNavigationRail) {
                            Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize()
                        } else {
                            Modifier.fillMaxSize()
                        }

                        Box(modifier = contentModifier) {
                            NavHost(
                                navController = navController,
                                startDestination = AppRoute.Home,
                            ) {
                                composable<AppRoute.Home> {
                                    HomeScreen(
                                        categories = state.categories,
                                        selectedCategory = state.selectedCategory,
                                        searchQuery = state.searchQuery,
                                        isSearchActive = state.isSearchActive,
                                        isRefreshing = state.isRefreshing,
                                        isOnline = state.isOnline,
                                        feedErrorMessage = state.feedErrorMessage,
                                        allArticlesCount = state.allArticles.size,
                                        heroArticle = state.heroArticle,
                                        filteredArticles = state.filteredArticles,
                                        onToggleSearch = viewModel::toggleSearch,
                                        onSearchQueryChange = viewModel::setSearchQuery,
                                        onSelectCategory = viewModel::selectCategory,
                                        onRefresh = { viewModel.refreshNews(silent = false) },
                                        onOpenArticle = { article ->
                                            openArticleDetail(article.id)
                                        },
                                        onToggleBookmark = viewModel::toggleBookmark,
                                    )
                                }

                                composable<AppRoute.GelarFakta> {
                                    GelarFaktaScreen(
                                        investigativeArticles = state.investigativeArticles,
                                        allArticlesCount = state.allArticles.size,
                                        isOnline = state.isOnline,
                                        onOpenArticle = { article ->
                                            openArticleDetail(article.id)
                                        },
                                        onToggleBookmark = viewModel::toggleBookmark,
                                        onSendTipWhatsApp = {
                                            openExternalUrl(context, NewsConstants.REDAKSI_WHATSAPP_URL)
                                        },
                                    )
                                }

                                composable<AppRoute.Saved> {
                                    SavedScreen(
                                        allArticles = state.allArticles,
                                        bookmarkedArticles = state.bookmarkedArticles,
                                        isOnline = state.isOnline,
                                        isRefreshing = state.isRefreshing,
                                        onOpenArticle = { article ->
                                            openArticleDetail(article.id)
                                        },
                                        onToggleBookmark = viewModel::toggleBookmark,
                                        onSyncOffline = { viewModel.refreshNews(silent = false) },
                                        onClearNonBookmarkedCache = viewModel::clearNonBookmarkedCache,
                                    )
                                }

                                composable<AppRoute.Profile> {
                                    ProfileScreen(
                                        preferences = state.preferences,
                                        isOnline = state.isOnline,
                                        onToggleDarkTheme = viewModel::setDarkTheme,
                                        onSelectFontScale = viewModel::setFontSizeScale,
                                        onToggleAutoCache = viewModel::setAutoCacheOffline,
                                        onToggleNotifications = viewModel::setNotificationsEnabled,
                                        onOpenLiveWeb = {
                                            navController.navigate(AppRoute.WebPortal(NewsConstants.PORTAL_URL))
                                        },
                                        onOpenEditorialContact = {
                                            navController.navigate(
                                                AppRoute.WebPortal(NewsConstants.EDITORIAL_CONTACT_URL)
                                            )
                                        },
                                        onOpenPrivacyPolicy = {
                                            navController.navigate(
                                                AppRoute.WebPortal(NewsConstants.PRIVACY_POLICY_URL)
                                            )
                                        },
                                        onOpenTermsOfService = {
                                            navController.navigate(
                                                AppRoute.WebPortal(NewsConstants.TERMS_OF_SERVICE_URL)
                                            )
                                        },
                                        onOpenCyberMediaGuidelines = {
                                            navController.navigate(
                                                AppRoute.WebPortal(NewsConstants.CYBER_MEDIA_GUIDELINES_URL)
                                            )
                                        },
                                        onOpenWhatsApp = {
                                            openExternalUrl(context, NewsConstants.REDAKSI_WHATSAPP_URL)
                                        },
                                        onShareApp = {
                                            shareText(
                                                context = context,
                                                title = "Aplikasi Berita Resmi Samudera Kepri",
                                                url = NewsConstants.MOBILE_APP_URL,
                                            )
                                        },
                                        onWatchRewardedSupport = {
                                            AdMobManager.showRewarded(
                                                activity = activity,
                                                isOnline = state.isOnline,
                                                onRewarded = {
                                                    viewModel.grantGelarFaktaAccess()
                                                },
                                                onUnavailable = { msg ->
                                                    viewModel.showStatusBanner(msg)
                                                },
                                            )
                                        },
                                    )
                                }

                                composable<AppRoute.ArticleDetail> { entry ->
                                    val route = entry.toRoute<AppRoute.ArticleDetail>()
                                    val article = state.allArticles.firstOrNull { it.id == route.articleId }
                                    ArticleDetailScreen(
                                        article = article,
                                        isOnline = state.isOnline,
                                        fontSizeScale = state.preferences.fontSizeScale,
                                        onBack = { navController.popBackStack() },
                                        onToggleBookmark = viewModel::toggleBookmark,
                                        onShare = { art ->
                                            shareText(context, art.title, art.articleUrl)
                                        },
                                        onOpenInWebView = { url ->
                                            navController.navigate(AppRoute.WebPortal(url))
                                        },
                                        onOpenWhatsApp = { url ->
                                            openExternalUrl(context, url)
                                        },
                                    )
                                }

                                composable<AppRoute.WebPortal> { entry ->
                                    val route = entry.toRoute<AppRoute.WebPortal>()
                                    WebPortalScreen(
                                        initialUrl = route.url,
                                        isOnline = state.isOnline,
                                        cachedArticlesCount = state.allArticles.size,
                                        onClose = { navController.popBackStack() },
                                        onShare = { url ->
                                            shareText(context, "Samudera Kepri", url)
                                        },
                                        onOpenExternalBrowser = { url ->
                                            openCustomTabOrBrowser(context, url)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                val statusMsg = state.statusBannerMessage
                if (!statusMsg.isNullOrBlank()) {
                    ToastBanner(
                        message = statusMsg,
                        onDismiss = viewModel::clearStatusMessage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                    )
                }
            }
        }
    }
}

private fun shareText(context: Context, title: String, url: String) {
    val body = "$title\n\nBaca selengkapnya di Samudera Kepri:\n$url"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Bagikan melalui"))
    }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

private fun openCustomTabOrBrowser(context: Context, url: String) {
    runCatching {
        val customTabs = CustomTabsIntent.Builder().build()
        customTabs.launchUrl(context, Uri.parse(url))
    }.onFailure {
        openExternalUrl(context, url)
    }
}
