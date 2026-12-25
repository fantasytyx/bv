package dev.aaa1115910.bv.viewmodel.user

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.aaa1115910.biliapi.entity.FavoriteFolderMetadata
import dev.aaa1115910.biliapi.entity.FavoriteItemType
import dev.aaa1115910.biliapi.entity.ugc.toSmartDate
import dev.aaa1115910.biliapi.repositories.FavoriteRepository
import dev.aaa1115910.bv.BVApp.Companion.context
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.entity.carddata.VideoCardData
import dev.aaa1115910.bv.entity.carddata.toVideoCardDataOrNull
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.DeviceUtil
import dev.aaa1115910.bv.util.addWithMainContext
import dev.aaa1115910.bv.util.fInfo
import dev.aaa1115910.bv.util.fWarn
import dev.aaa1115910.bv.util.swapList
import dev.aaa1115910.bv.util.toast
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class FavoriteViewModel(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {
    companion object {
        private val logger = KotlinLogging.logger { }
        private const val CLEAN_REFRESH_DELAY_MS = 3000L
    }

    var favoriteFolderMetadataList = mutableStateListOf<FavoriteFolderMetadata>()
    var favorites = mutableStateListOf<VideoCardData>()

    var currentFavoriteFolderMetadata: FavoriteFolderMetadata? by mutableStateOf(null)

    private var pageSize = 20
    private var pageNumber = 1
    private var hasMore = true

    var updatingFolders by mutableStateOf(false)
    var updatingFolderItems by mutableStateOf(false)
    var cleaning by mutableStateOf(false)
        private set

    init {
        if (!DeviceUtil.isTvDevice()) {
            updateFoldersInfo()
        } else {
            logger.fInfo { "Skip updating favorite folders on TV device" }
        }
    }

    fun updateFoldersInfo() {
        if (updatingFolders) return
        updatingFolders = true
        logger.fInfo { "Updating favorite folders" }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val favoriteFolderMetadataList =
                    favoriteRepository.getAllFavoriteFolderMetadataList(
                        mid = Prefs.uid,
                        preferApiType = Prefs.apiType
                    )
                withContext(Dispatchers.Main) {
                    this@FavoriteViewModel.favoriteFolderMetadataList
                        .swapList(favoriteFolderMetadataList)
                    currentFavoriteFolderMetadata = favoriteFolderMetadataList.firstOrNull()
                }
                logger.fInfo { "Update favorite folders success: ${favoriteFolderMetadataList.map { it.id }}" }
            }.onFailure {
                logger.fWarn { "Update favorite folders failed: ${it.stackTraceToString()}" }
                //这里返回的数据并不会有用户认证失败的错误返回，没必要做身份验证失败提示
            }.onSuccess {
                updateFolderItems()
            }
            updatingFolders = false
        }
    }

    private var updateJob: Job? = null

    fun updateFolderItems(force: Boolean = false, onFinished: (() -> Unit)? = null) {
        if (force) {
            updateJob?.cancel()
            resetPageNumber()
            updatingFolderItems = false
        }
        if (updatingFolderItems || !hasMore) {
            onFinished?.invoke()
            return
        }
        updatingFolderItems = true
        logger.fInfo { "Updating favorite folder items with media id: ${currentFavoriteFolderMetadata?.id}" }
        updateJob = viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val favoriteFolderData = favoriteRepository.getFavoriteFolderData(
                    mediaId = currentFavoriteFolderMetadata!!.id,
                    pageSize = pageSize,
                    pageNumber = pageNumber,
                    preferApiType = Prefs.apiType
                )
                favoriteFolderData.medias.forEach { favoriteItem ->
                    val cardData = favoriteItem.toVideoCardDataOrNull(
                        pubTime = favoriteItem.favTime.toSmartDate() +
                            context.getString(R.string.favorite_at)
                    )
                    if (cardData == null) {
                        if (favoriteItem.type == FavoriteItemType.Pgc) {
                            logger.fWarn {
                                "Skip PGC favorite without a valid episode or season: ${favoriteItem.id}"
                            }
                        }
                        return@forEach
                    }
                    favorites.addWithMainContext(cardData)
                }
                hasMore = favoriteFolderData.hasMore
                logger.fInfo { "Update favorite items success" }
            }.onFailure {
                logger.fInfo { "Update favorite items failed: ${it.stackTraceToString()}" }
            }.onSuccess {
                pageNumber++
            }
            withContext(Dispatchers.Main) {
                updatingFolderItems = false
                onFinished?.invoke()
            }
        }
    }

    fun resetPageNumber() {
        pageNumber = 1
        hasMore = true
    }

    fun clearData() {
        favorites.clear()
        resetPageNumber()
        logger.fInfo { "Favorite data cleared" }
    }

    fun removeFavoriteFromList(aid: Long) {
        favorites.removeAll { it.avid == aid }
    }

    fun cleanCurrentFavoriteFolder(onRefreshed: () -> Unit = {}) {
        val folderId = currentFavoriteFolderMetadata?.id ?: return
        if (cleaning) return
        cleaning = true
        viewModelScope.launch(Dispatchers.IO) {
            val cleanResult = runCatching {
                favoriteRepository.cleanFavoriteFolder(mediaId = folderId)
            }
            if (cleanResult.isFailure) {
                logger.fWarn {
                    "Clean favorite folder failed: ${cleanResult.exceptionOrNull()?.stackTraceToString()}"
                }
                withContext(Dispatchers.Main) {
                    cleaning = false
                    context.getString(R.string.favorite_clean_failed).toast(context)
                }
                return@launch
            }
            logger.fInfo { "Clean favorite folder success: $folderId" }
            // 服务端清理生效有延迟，稍后再重新请求当前收藏夹列表
            delay(CLEAN_REFRESH_DELAY_MS)
            withContext(Dispatchers.Main) {
                cleaning = false
                if (currentFavoriteFolderMetadata?.id == folderId) {
                    clearData()
                    updateFolderItems(force = true, onFinished = onRefreshed)
                }
                context.getString(R.string.favorite_clean_success).toast(context)
            }
        }
    }
}