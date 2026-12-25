package dev.aaa1115910.bv.tv.screens.main

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aaa1115910.bv.player.component.TvText
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import coil.compose.AsyncImage
import dev.aaa1115910.bv.util.ImageSize
import dev.aaa1115910.bv.util.resizedImageUrl
import dev.aaa1115910.bv.entity.NavSwitchMode
import dev.aaa1115910.bv.tv.util.drawerNavItemsFlow
import dev.aaa1115910.bv.tv.util.parseDrawerNavItemsOrder
import dev.aaa1115910.bv.ui.theme.BVTheme
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.ifElse
import dev.aaa1115910.bv.util.isDpadRight
import dev.aaa1115910.bv.util.isKeyDown
import dev.aaa1115910.bv.util.onDelayFocusChanged
import kotlinx.coroutines.delay

// 创建全局的FocusRequester映射表，方便外部使用
val drawerItemFocusRequesters = mutableMapOf<DrawerItem, FocusRequester>().apply {
    DrawerItem.entries.filter { it != DrawerItem.User && it != DrawerItem.Settings }
        .forEach { item ->
            this[item] = FocusRequester()
        }
}

// 用于记住每个内容页当前选中的Tab
val currentSelectedTabs = mutableStateMapOf<DrawerItem, Int>()

@Composable
fun DrawerContent(
    modifier: Modifier = Modifier,
    isLogin: Boolean = false,
    avatar: String = "",
    username: String = "",
    navSwitchMode: NavSwitchMode = NavSwitchMode.Auto,
    onDrawerItemChanged: (DrawerItem) -> Unit = {},
    onDrawerItemfocused: (DrawerItem) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onShowUserPanel: () -> Unit = {},
    onFocusToContent: () -> Unit = {},
    onLogin: () -> Unit = {}
) {
    var selectedItem by remember { mutableStateOf(DrawerItem.Home) }
    // 添加一个新的状态用于即时跟踪获得焦点的项目
    var focusedItem by remember { mutableStateOf(DrawerItem.Home) }

    var focusOnContent by remember { mutableStateOf(true) }
    var tabMoved by remember { mutableStateOf(true) }

    LaunchedEffect(selectedItem) {
        tabMoved = false
        delay(80)
        onDrawerItemChanged(selectedItem)
        tabMoved = true
    }

    LaunchedEffect(focusedItem) {
        onDrawerItemfocused(focusedItem)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(4.dp)
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.isDpadRight()) {
                    if (keyEvent.isKeyDown()) {
                        if (tabMoved) {
                            focusedItem = selectedItem
                            onFocusToContent()
                        }
                        return@onPreviewKeyEvent true
                    }
                }
                false
            }
            .onFocusChanged {
                if (it.hasFocus) {
                    drawerItemFocusRequesters[focusedItem]?.requestFocus()
                }
            }
            .onDelayFocusChanged(delayTime = 0) {
                focusOnContent = !it.hasFocus
            },
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        NavigationRailItem(
            modifier = Modifier
                .onFocusChanged {
                    if (it.hasFocus && !focusOnContent) {
                        focusedItem = DrawerItem.User
                    }
                },
            onClick = {
                if (isLogin) {
                    onShowUserPanel()
                } else {
                    onLogin()
                }
                focusedItem = DrawerItem.User
            },
            selected = focusedItem == DrawerItem.User,
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = Color.Transparent,
                indicatorColor = Color.Transparent
            ),
            icon = {
                if (isLogin) {
                    AsyncImage(
                        modifier = Modifier
                            .size(52.dp)
                            .ifElse(
                                !focusOnContent && focusedItem == DrawerItem.User,
                                Modifier
                                    .border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.inverseSurface,
                                        shape = CircleShape
                                    )
                            )
                            .padding(3.dp)
                            .clip(CircleShape),
                        model = avatar.resizedImageUrl(ImageSize.Icon),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds
                    )
                } else {
                    Icon(
                        modifier = Modifier
                            .size(46.dp)
                            .ifElse(
                                !focusOnContent && focusedItem == DrawerItem.User,
                                Modifier
                                    .border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.inverseSurface,
                                        shape = CircleShape
                                    )
                            )
                            .clip(CircleShape),
                        imageVector = DrawerItem.User.displayIcon,
                        contentDescription = null,
                        tint = if (!focusOnContent && focusedItem == DrawerItem.User) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.inverseSurface
                    )
                }
            },
            label = {
                TvText(
                    modifier = Modifier.offset(y = (-3).dp),
                    text = if (isLogin) username
                    else DrawerItem.User.displayName,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        )
        // 菜单项列表：根据设置排序和过滤
        val menuItems by drawerNavItemsFlow.collectAsState(
            initial = remember { parseDrawerNavItemsOrder(Prefs.drawerNavItemsOrder) }
        )

        // 当选中项不在可见列表中时，自动切换到第一个可见项
        LaunchedEffect(menuItems) {
            if (menuItems.isNotEmpty() && selectedItem !in menuItems && selectedItem != DrawerItem.User && selectedItem != DrawerItem.Settings) {
                selectedItem = menuItems.first()
                focusedItem = menuItems.first()
            }
        }
        
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
        ) {
            items(menuItems.size) { index ->
                val item = menuItems[index]
                val isSelected = selectedItem == item
                val isFocused = focusedItem == item && !focusOnContent
                NavigationRailItem(
                        modifier = Modifier
                            .focusRequester(drawerItemFocusRequesters[item]!!)
                            .onFocusChanged {
                                if (it.hasFocus && !focusOnContent) {
                                    focusedItem = item
                                    if (navSwitchMode == NavSwitchMode.Auto) {
                                        selectedItem = item
                                    }
                                }
                            },
                        onClick = {
                            selectedItem = item
                            focusedItem = item
                        },
                        selected = isSelected || isFocused,
                        colors = NavigationRailItemDefaults.colors(
                            indicatorColor = when {
                                focusOnContent -> MaterialTheme.colorScheme.surfaceVariant
                                isFocused && isSelected -> MaterialTheme.colorScheme.inverseSurface
                                isFocused && !isSelected -> MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.3f)
                                !isFocused && isSelected -> MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.75f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        icon = {
                            Icon(
                                imageVector = item.displayIcon,
                                contentDescription = null,
                                tint = when {
                                    isFocused && !isSelected -> MaterialTheme.colorScheme.inverseSurface
                                    !focusOnContent && isSelected -> MaterialTheme.colorScheme.surface
                                    else -> MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.85f)
                                }
                            )
                        },
                        label = {
                            TvText(
                                modifier = Modifier.offset(y = (-4).dp),
                                text = item.displayName,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    )
            }
        }
        NavigationRailItem(
            modifier = Modifier.onFocusChanged {
                if (it.hasFocus && !focusOnContent) {
                    focusedItem = DrawerItem.Settings
                }
            },
            onClick = {
                onOpenSettings()
                focusedItem = DrawerItem.Settings
            },
            selected = run {
                val s = selectedItem == DrawerItem.Settings
                val f = focusedItem == DrawerItem.Settings && !focusOnContent
                s || f
            },
            colors = run {
                val s = selectedItem == DrawerItem.Settings
                val f = focusedItem == DrawerItem.Settings && !focusOnContent
                NavigationRailItemDefaults.colors(
                    indicatorColor = when {
                        focusOnContent -> MaterialTheme.colorScheme.surfaceVariant
                        f && s -> MaterialTheme.colorScheme.inverseSurface
                        f && !s -> MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.3f)
                        !f && s -> MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.7f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                )
            },
            icon = {
                val s = selectedItem == DrawerItem.Settings
                val f = focusedItem == DrawerItem.Settings && !focusOnContent
                Icon(
                    imageVector = DrawerItem.Settings.displayIcon,
                    contentDescription = null,
                    tint = when {
                        f && !s -> MaterialTheme.colorScheme.inverseSurface
                        !focusOnContent && s -> MaterialTheme.colorScheme.surface
                        else -> MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.85f)
                    }
                )
            },
            label = {
                TvText(
                    modifier = Modifier.offset(y = (-3).dp),
                    text = DrawerItem.Settings.displayName,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        )
    }
}

enum class DrawerItem(
    val displayName: String,
    val displayIcon: ImageVector
) {
    User(displayName = "点击登录", displayIcon = Icons.Default.AccountCircle),
    Search(displayName = "搜索", displayIcon = Icons.Default.Search),
    Home(displayName = "首页", displayIcon = Icons.Default.Home),
    UGC(displayName = "UGC", displayIcon = Icons.Default.OndemandVideo),
    PGC(displayName = "PGC", displayIcon = Icons.Default.Movie),
    Live(displayName = "直播", displayIcon = Icons.Default.Videocam),
    Settings(displayName = "设置", displayIcon = Icons.Default.Settings), ;
}

@Preview(device = "id:tv_1080p")
@Composable
private fun DrawerContentPreview() {
    BVTheme {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(180.dp)
        ) {
            NavigationRail(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(72.dp),
                containerColor = MaterialTheme.colorScheme.inverseOnSurface
            ) {
                DrawerContent()
            }
        }
    }
}