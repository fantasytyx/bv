package dev.aaa1115910.bv.tv.screens.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.tv.component.HomeTopNavItem
import dev.aaa1115910.bv.tv.component.TopNav
import dev.aaa1115910.bv.tv.screens.main.home.DynamicsScreen
import dev.aaa1115910.bv.tv.screens.main.home.OtherFavoriteScreen
import dev.aaa1115910.bv.tv.screens.main.home.PopularScreen
import dev.aaa1115910.bv.tv.screens.main.home.RecommendScreen
import dev.aaa1115910.bv.tv.screens.user.FavoriteScreen
import dev.aaa1115910.bv.tv.screens.user.FollowingDramaScreen
import dev.aaa1115910.bv.tv.screens.user.FollowingSeasonScreen
import dev.aaa1115910.bv.tv.screens.user.HistoryScreen
import dev.aaa1115910.bv.tv.screens.user.ToViewScreen
import dev.aaa1115910.bv.tv.util.KeepAliveTabHost
import dev.aaa1115910.bv.tv.util.homeNavItemsFlow
import dev.aaa1115910.bv.tv.util.rememberTvLazyGridState
import dev.aaa1115910.bv.tv.util.parseHomeNavItemsOrder
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.collectAsStateLazily
import dev.aaa1115910.bv.util.fInfo
import dev.aaa1115910.bv.util.requestFocus
import dev.aaa1115910.bv.viewmodel.UserViewModel
import dev.aaa1115910.bv.viewmodel.home.DynamicViewModel
import dev.aaa1115910.bv.viewmodel.home.OtherFavoriteViewModel
import dev.aaa1115910.bv.viewmodel.home.PopularViewModel
import dev.aaa1115910.bv.viewmodel.home.RecommendViewModel
import dev.aaa1115910.bv.viewmodel.user.FavoriteViewModel
import dev.aaa1115910.bv.viewmodel.user.FollowingDramaViewModel
import dev.aaa1115910.bv.viewmodel.user.FollowingSeasonViewModel
import dev.aaa1115910.bv.viewmodel.user.HistoryViewModel
import dev.aaa1115910.bv.viewmodel.user.ToViewViewModel
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    navFocusRequester: FocusRequester,
    userViewModel: UserViewModel = koinViewModel()
) {
    val scope = rememberCoroutineScope()
    val logger = KotlinLogging.logger("HomeContent")
    val navSwitchMode by Prefs.navSwitchModeFlow.collectAsStateLazily { Prefs.navSwitchMode }

    val recommendState = rememberTvLazyGridState()
    val popularState = rememberTvLazyGridState()
    val dynamicState = rememberTvLazyGridState()
    val dynamicAllState = rememberLazyStaggeredGridState()
    // Three grids inside OtherFavorite: articles / folders / expanded folder items
    val otherFavoriteArticleState = rememberTvLazyGridState()
    val otherFavoriteFolderState = rememberTvLazyGridState()
    val otherFavoriteContentState = rememberTvLazyGridState()

    var focusOnContent by remember { mutableStateOf(false) }
    var topNavHasFocus by remember { mutableStateOf(false) }

    var loadJob by remember { mutableStateOf<Job?>(null) }

    val homeNavItems by homeNavItemsFlow.collectAsState(
        initial = remember { parseHomeNavItemsOrder(Prefs.homeNavItemsOrder) }
    )

    val effectiveNavItems = if (homeNavItems.isEmpty()) {
        listOf(HomeTopNavItem.Recommend)
    } else {
        homeNavItems
    }

    var selectedTab by remember {
        mutableStateOf(
            currentSelectedTabs[DrawerItem.Home]
                ?.let { HomeTopNavItem.entries.getOrNull(it) }
                ?: HomeTopNavItem.entries.getOrElse(Prefs.defaultHomeTab) { HomeTopNavItem.Recommend }
        )
    }

    // Resolve only the active tab's ViewModel instead of eagerly creating all 10 on cold start.
    val recommendViewModel: RecommendViewModel? =
        if (selectedTab == HomeTopNavItem.Recommend) koinViewModel() else null
    val popularViewModel: PopularViewModel? =
        if (selectedTab == HomeTopNavItem.Popular) koinViewModel() else null
    val dynamicViewModel: DynamicViewModel? =
        if (selectedTab == HomeTopNavItem.Dynamics) koinViewModel() else null
    val favouriteViewModel: FavoriteViewModel? =
        if (selectedTab == HomeTopNavItem.Favorite) koinViewModel() else null
    val followingSeasonViewModel: FollowingSeasonViewModel? =
        if (selectedTab == HomeTopNavItem.FollowingSeason) koinViewModel() else null
    val followingDramaViewModel: FollowingDramaViewModel? =
        if (selectedTab == HomeTopNavItem.FollowingDrama) koinViewModel() else null
    val historyViewModel: HistoryViewModel? =
        if (selectedTab == HomeTopNavItem.History) koinViewModel() else null
    val toViewViewModel: ToViewViewModel? =
        if (selectedTab == HomeTopNavItem.ToView) koinViewModel() else null
    val otherFavoriteViewModel: OtherFavoriteViewModel? =
        if (selectedTab == HomeTopNavItem.OtherFavorite) koinViewModel() else null

    fun initData() {
        scope.launch(Dispatchers.IO) {
            when (selectedTab) {
                HomeTopNavItem.Recommend -> {
                    val vm = recommendViewModel ?: return@launch
                    if (vm.recommendVideoList.isEmpty()) vm.loadMore()
                }
                HomeTopNavItem.Popular -> {
                    val vm = popularViewModel ?: return@launch
                    if (vm.popularVideoList.isEmpty()) vm.loadMore()
                }
                HomeTopNavItem.Dynamics -> {
                    val vm = dynamicViewModel ?: return@launch
                    if (vm.feed.videos.isEmpty()) vm.loadMoreVideos()
                }
                HomeTopNavItem.OtherFavorite -> {
                    if (userViewModel.isLogin) {
                        otherFavoriteViewModel?.loadIfEmpty()
                    }
                }
                else -> {}
            }
        }
    }

    LaunchedEffect(selectedTab) {
        currentSelectedTabs[DrawerItem.Home] = selectedTab.ordinal
        loadJob?.cancel()
        loadJob = scope.launch(Dispatchers.IO) {
            delay(150L)
            initData()
        }
    }

    LaunchedEffect(Unit) {
        initData()
    }

    //监听登录变化
    LaunchedEffect(userViewModel.isLogin) {
        if (userViewModel.isLogin) {
            //login
            userViewModel.updateUserInfo()
        } else {
            //logout
            userViewModel.clearUserInfo()
        }
    }

    BackHandler(focusOnContent || topNavHasFocus) {
        if (topNavHasFocus) {
            drawerItemFocusRequesters[DrawerItem.Home]?.requestFocus()
            return@BackHandler
        }
        navFocusRequester.requestFocus(scope)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopNav(
                modifier = Modifier
                    .focusRequester(navFocusRequester)
                    .onFocusChanged { topNavHasFocus = it.hasFocus },
                items = effectiveNavItems,
                initialSelectedItem = selectedTab,
                navSwitchMode = navSwitchMode,
                onSelectedChanged = { nav ->
                    loadJob?.cancel()
                    selectedTab = nav as HomeTopNavItem
                },
                onClick = { nav ->
                    loadJob?.cancel()
                    
                    when (nav) {
                        HomeTopNavItem.Recommend -> {
                            val vm = recommendViewModel ?: return@TopNav
                            logger.fInfo { "clear recommend data" }
                            vm.clearData()
                            logger.fInfo { "reload recommend data" }
                            scope.launch(Dispatchers.IO) { vm.loadMore() }
                        }

                        HomeTopNavItem.Popular -> {
                            val vm = popularViewModel ?: return@TopNav
                            logger.fInfo { "clear popular data" }
                            vm.clearData()
                            logger.fInfo { "reload popular data" }
                            scope.launch(Dispatchers.IO) { vm.loadMore() }
                        }

                        HomeTopNavItem.Dynamics -> {
                            logger.fInfo { "refresh dynamic data" }
                            dynamicViewModel?.refresh()
                        }

                        HomeTopNavItem.Favorite -> {
                            if (userViewModel.isLogin) {
                                favouriteViewModel?.clearData()
                                favouriteViewModel?.updateFoldersInfo()
                            }
                        }

                        HomeTopNavItem.FollowingSeason -> {
                            if (userViewModel.isLogin) {
                                followingSeasonViewModel?.clearData()
                                followingSeasonViewModel?.loadMore()
                            }
                        }

                        HomeTopNavItem.FollowingDrama -> {
                            if (userViewModel.isLogin) {
                                followingDramaViewModel?.clearData()
                                followingDramaViewModel?.loadMore()
                            }
                        }

                        HomeTopNavItem.History -> {
                            if (userViewModel.isLogin) {
                                historyViewModel?.clearData()
                                historyViewModel?.update()
                            }
                        }

                        HomeTopNavItem.ToView -> {
                            if (userViewModel.isLogin) {
                                toViewViewModel?.clearData()
                                toViewViewModel?.update()
                            }
                        }

                        HomeTopNavItem.OtherFavorite -> {
                            if (userViewModel.isLogin) {
                                otherFavoriteViewModel?.refresh()
                            }
                        }
                    }
                },
                onLeftKeyEvent = {
                    // 顶部栏最左侧按左键时，跳转到左侧导航栏
                    drawerItemFocusRequesters[DrawerItem.Home]?.requestFocus()
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .onFocusChanged { focusOnContent = it.hasFocus }
        ) {
            KeepAliveTabHost(
                currentTab = selectedTab,
                modifier = Modifier.fillMaxSize(),
                maxCachedTabs = 4
            ) { screen ->
                when (screen) {
                    HomeTopNavItem.Recommend -> RecommendScreen(lazyGridState = recommendState)
                    HomeTopNavItem.Popular -> PopularScreen(lazyGridState = popularState)
                    HomeTopNavItem.Dynamics -> {
                        if (userViewModel.isLogin) {
                            DynamicsScreen(lazyGridState = dynamicState, allState = dynamicAllState)
                        } else {
                            LoginRequiredScreen()
                        }
                    }
                    HomeTopNavItem.Favorite -> {
                        if (userViewModel.isLogin) {
                            FavoriteScreen(showPageTitle = false)
                        } else {
                            LoginRequiredScreen()
                        }
                    }
                    HomeTopNavItem.FollowingSeason -> {
                        if (userViewModel.isLogin) {
                            FollowingSeasonScreen(
                                showPageTitle = false,
                                topTabFocusRequester = navFocusRequester
                            )
                        } else {
                            LoginRequiredScreen()
                        }
                    }
                    HomeTopNavItem.FollowingDrama -> {
                        if (userViewModel.isLogin) {
                            FollowingDramaScreen(
                                showPageTitle = false,
                                topTabFocusRequester = navFocusRequester
                            )
                        } else {
                            LoginRequiredScreen()
                        }
                    }
                    HomeTopNavItem.History -> {
                        if (userViewModel.isLogin) {
                            HistoryScreen(
                                showPageTitle = false,
                                topTabFocusRequester = navFocusRequester
                            )
                        } else {
                            LoginRequiredScreen()
                        }
                    }
                    HomeTopNavItem.ToView -> {
                        if (userViewModel.isLogin) {
                            ToViewScreen(
                                showPageTitle = false,
                                topTabFocusRequester = navFocusRequester
                            )
                        } else {
                            LoginRequiredScreen()
                        }
                    }
                    HomeTopNavItem.OtherFavorite -> {
                        if (userViewModel.isLogin) {
                            OtherFavoriteScreen(
                                articleGridState = otherFavoriteArticleState,
                                folderGridState = otherFavoriteFolderState,
                                contentGridState = otherFavoriteContentState
                            )
                        } else {
                            LoginRequiredScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginRequiredScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        TvText(text = "请先登录")
    }
}
