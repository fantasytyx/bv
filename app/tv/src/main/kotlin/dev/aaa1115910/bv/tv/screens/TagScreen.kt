package dev.aaa1115910.bv.tv.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.biliapi.entity.FavoriteResourceType
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.entity.carddata.VideoCardData
import dev.aaa1115910.bv.tv.component.VideoActionMenu
import dev.aaa1115910.bv.tv.component.videocard.SmallVideoCard
import dev.aaa1115910.bv.tv.activities.video.VideoInfoActivity
import dev.aaa1115910.bv.tv.util.keepGridFocus
import dev.aaa1115910.bv.tv.util.onMenuKeyDown
import dev.aaa1115910.bv.tv.util.ProvideListBringIntoViewSpec
import dev.aaa1115910.bv.tv.util.stableItemKey
import dev.aaa1115910.bv.viewmodel.TagViewModel
import dev.aaa1115910.bv.repository.VideoInfoRepository
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun TagScreen(
    modifier: Modifier = Modifier,
    tagViewModel: TagViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val videoInfoRepository: VideoInfoRepository = koinInject()
    var currentIndex by remember { mutableIntStateOf(0) }
    val lazyGridState = rememberLazyGridState()
    // 长按菜单状态
    var showVideoActionMenu by remember { mutableStateOf(false) }
    var menuAid by remember { mutableLongStateOf(0L) }
    var menuUpId by remember { mutableLongStateOf(0L) }
    var menuUpName by remember { mutableStateOf("") }
    var menuUpFace by remember { mutableStateOf("") }

    val openVideoMenu: (VideoCardData) -> Unit = { video ->
        menuAid = video.avid
        menuUpId = video.upId
        menuUpName = video.upName
        menuUpFace = video.upFace
        showVideoActionMenu = true
    }

    val showLargeTitle by remember { derivedStateOf { currentIndex < 4 } }
    val titleFontSize by animateFloatAsState(
        targetValue = if (showLargeTitle) 48f else 24f,
        label = "title font size"
    )

    LaunchedEffect(Unit) {
        val intent = (context as Activity).intent
        if (intent.hasExtra("tagId")) {
            val tagId = intent.getIntExtra("tagId", 0)
            val tagName = intent.getStringExtra("tagName") ?: ""
            tagViewModel.tagId = tagId
            tagViewModel.tagName = tagName
            tagViewModel.update()
        } else {
            context.finish()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            Box(
                modifier = Modifier.padding(start = 48.dp, top = 24.dp, bottom = 8.dp, end = 48.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TvText(
                        text = tagViewModel.tagName,
                        fontSize = titleFontSize.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TvText(
                            text = stringResource(
                                R.string.load_data_count,
                                tagViewModel.topVideos.size
                            ),
                            color = Color.White.copy(alpha = 0.6f)
                        )
                        AnimatedVisibility(visible = tagViewModel.noMore) {
                            TvText(
                                text = stringResource(R.string.load_data_no_more),
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        ProvideListBringIntoViewSpec(padding = 24.dp) {
            LazyVerticalGrid(
                modifier = Modifier
                    .padding(innerPadding)
                    .focusRestorer()
                    .keepGridFocus(
                        state = lazyGridState,
                        currentIndexProvider = { currentIndex },
                        itemCount = tagViewModel.topVideos.size,
                        columnCount = 4
                    )
                    .onMenuKeyDown {
                        tagViewModel.topVideos.getOrNull(currentIndex)?.let(openVideoMenu)
                    },
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                itemsIndexed(
                    items = tagViewModel.topVideos,
                    key = { index, video -> "$index-${video.stableItemKey()}" }
                ) { index, video ->
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        SmallVideoCard(
                            data = video,
                            onClick = {
                                videoInfoRepository.setPreloadedVideoList(tagViewModel.topVideos)
                                VideoInfoActivity.actionStart(context, video.avid)
                            },
                            onLongClick = {
                                openVideoMenu(video)
                            },
                            onFocus = {
                                currentIndex = index
                                if (index + 20 > tagViewModel.topVideos.size) {
                                    tagViewModel.update()
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // 长按操作菜单
    VideoActionMenu(
        show = showVideoActionMenu,
        aid = menuAid,
        upId = menuUpId,
        upName = menuUpName,
        upFace = menuUpFace,
        onDismiss = { showVideoActionMenu = false },
        resourceType = FavoriteResourceType.Video
    )
}