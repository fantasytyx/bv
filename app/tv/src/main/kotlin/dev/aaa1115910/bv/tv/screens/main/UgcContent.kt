package dev.aaa1115910.bv.tv.screens.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import dev.aaa1115910.bv.tv.component.TopNav
import dev.aaa1115910.bv.tv.component.UgcTopNavItem
import dev.aaa1115910.bv.tv.screens.main.ugc.UgcRegionScaffold
import dev.aaa1115910.bv.tv.util.parseUgcTopNavItemsOrder
import dev.aaa1115910.bv.tv.util.rememberTvLazyGridState
import dev.aaa1115910.bv.tv.util.KeepAliveTabHost
import dev.aaa1115910.bv.tv.util.ugcNavItemsFlow
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.collectAsStateLazily
import dev.aaa1115910.bv.util.fInfo
import dev.aaa1115910.bv.util.requestFocus
import dev.aaa1115910.bv.viewmodel.ugc.UgcAiViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcAnimalViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcCarViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcCinephileViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcDanceViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcDougaViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcEmotionViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcEntViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcFashionViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcFoodViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcGameViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcGymViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcHandmakeViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcHealthViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcHomeViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcInformationViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcKichikuViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcKnowledgeViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcLifeExperienceViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcLifeJoyViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcMusicViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcMysticismViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcOutdoorsViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcPaintingViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcParentingViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcRuralViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcShortplayViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcSportsViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcTechViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcTravelViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcViewModel
import dev.aaa1115910.bv.viewmodel.ugc.UgcVlogViewModel
import io.github.oshai.kotlinlogging.KotlinLogging
import org.koin.androidx.compose.koinViewModel

@Composable
private fun ugcViewModelFor(tab: UgcTopNavItem): UgcViewModel = when (tab) {
    UgcTopNavItem.Douga -> koinViewModel<UgcDougaViewModel>()
    UgcTopNavItem.Game -> koinViewModel<UgcGameViewModel>()
    UgcTopNavItem.Kichiku -> koinViewModel<UgcKichikuViewModel>()
    UgcTopNavItem.Music -> koinViewModel<UgcMusicViewModel>()
    UgcTopNavItem.Dance -> koinViewModel<UgcDanceViewModel>()
    UgcTopNavItem.Cinephile -> koinViewModel<UgcCinephileViewModel>()
    UgcTopNavItem.Ent -> koinViewModel<UgcEntViewModel>()
    UgcTopNavItem.Knowledge -> koinViewModel<UgcKnowledgeViewModel>()
    UgcTopNavItem.Tech -> koinViewModel<UgcTechViewModel>()
    UgcTopNavItem.Information -> koinViewModel<UgcInformationViewModel>()
    UgcTopNavItem.Food -> koinViewModel<UgcFoodViewModel>()
    UgcTopNavItem.ShortPlay -> koinViewModel<UgcShortplayViewModel>()
    UgcTopNavItem.Car -> koinViewModel<UgcCarViewModel>()
    UgcTopNavItem.Fashion -> koinViewModel<UgcFashionViewModel>()
    UgcTopNavItem.Sports -> koinViewModel<UgcSportsViewModel>()
    UgcTopNavItem.Animal -> koinViewModel<UgcAnimalViewModel>()
    UgcTopNavItem.Vlog -> koinViewModel<UgcVlogViewModel>()
    UgcTopNavItem.Painting -> koinViewModel<UgcPaintingViewModel>()
    UgcTopNavItem.Ai -> koinViewModel<UgcAiViewModel>()
    UgcTopNavItem.Home -> koinViewModel<UgcHomeViewModel>()
    UgcTopNavItem.Outdoors -> koinViewModel<UgcOutdoorsViewModel>()
    UgcTopNavItem.Gym -> koinViewModel<UgcGymViewModel>()
    UgcTopNavItem.Handmake -> koinViewModel<UgcHandmakeViewModel>()
    UgcTopNavItem.Travel -> koinViewModel<UgcTravelViewModel>()
    UgcTopNavItem.Rural -> koinViewModel<UgcRuralViewModel>()
    UgcTopNavItem.Parenting -> koinViewModel<UgcParentingViewModel>()
    UgcTopNavItem.Health -> koinViewModel<UgcHealthViewModel>()
    UgcTopNavItem.Emotion -> koinViewModel<UgcEmotionViewModel>()
    UgcTopNavItem.LifeJoy -> koinViewModel<UgcLifeJoyViewModel>()
    UgcTopNavItem.LifeExperience -> koinViewModel<UgcLifeExperienceViewModel>()
    UgcTopNavItem.Mysticism -> koinViewModel<UgcMysticismViewModel>()
}

@Composable
fun UgcContent(
    modifier: Modifier = Modifier,
    navFocusRequester: FocusRequester,
) {
    val scope = rememberCoroutineScope()
    val logger = KotlinLogging.logger("UgcContent")
    val navSwitchMode by Prefs.navSwitchModeFlow.collectAsStateLazily { Prefs.navSwitchMode }

    val currentLazyGridState = rememberTvLazyGridState()
    var focusOnContent by remember { mutableStateOf(false) }
    var topNavHasFocus by remember { mutableStateOf(false) }

    val ugcNavItems by ugcNavItemsFlow.collectAsState(
        initial = remember { parseUgcTopNavItemsOrder(Prefs.ugcNavItemsOrder) }
    )

    val effectiveNavItems = if (ugcNavItems.isEmpty()) {
        listOf(UgcTopNavItem.entries.first())
    } else {
        ugcNavItems
    }

    var selectedTab by remember {
        mutableStateOf(
            currentSelectedTabs[DrawerItem.UGC]
                ?.let { UgcTopNavItem.entries.getOrNull(it) }
                ?: effectiveNavItems.first()
        )
    }

    LaunchedEffect(effectiveNavItems) {
        if (selectedTab !in effectiveNavItems) {
            selectedTab = effectiveNavItems.first()
        }
    }

    // Resolve only the active channel's ViewModel instead of instantiating all 31 eagerly.
    val activeViewModel = ugcViewModelFor(selectedTab)
    val loadedViewModels = remember { mutableMapOf<UgcTopNavItem, UgcViewModel>() }
    loadedViewModels[selectedTab] = activeViewModel

    LaunchedEffect(selectedTab) {
        currentSelectedTabs[DrawerItem.UGC] = selectedTab.ordinal
        loadedViewModels.forEach { (tab, vm) ->
            if (tab != selectedTab) vm.cancelDelayedLoad()
        }
        activeViewModel.loadDataWithDelay(300L)
    }

    BackHandler(focusOnContent || topNavHasFocus) {
        logger.fInfo { "onFocusBackToNav" }
        if (topNavHasFocus) {
            drawerItemFocusRequesters[DrawerItem.UGC]?.requestFocus()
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
                    val nextTab = nav as UgcTopNavItem
                    selectedTab = nextTab
                    loadedViewModels.forEach { (tab, vm) ->
                        if (tab != nextTab) vm.cancelDelayedLoad()
                    }
                },
                onClick = { nav ->
                    val target = nav as UgcTopNavItem
                    if (target == selectedTab) {
                        activeViewModel.reloadAll()
                    } else {
                        loadedViewModels[target]?.reloadAll()
                    }
                },
                onLeftKeyEvent = {
                    drawerItemFocusRequesters[DrawerItem.UGC]?.requestFocus()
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
                maxCachedTabs = 3
            ) { screen ->
                UgcRegionScaffold(
                    lazyGridState = currentLazyGridState,
                    ugcViewModel = ugcViewModelFor(screen)
                )
            }
        }
    }
}