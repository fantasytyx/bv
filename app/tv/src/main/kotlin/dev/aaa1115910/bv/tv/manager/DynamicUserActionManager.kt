package dev.aaa1115910.bv.tv.manager

import dev.aaa1115910.biliapi.entity.user.DynamicItem
import dev.aaa1115910.biliapi.entity.user.DynamicType
import dev.aaa1115910.biliapi.repositories.FavoriteRepository
import dev.aaa1115910.biliapi.repositories.LikeRepository
import dev.aaa1115910.biliapi.repositories.UserRepository
import dev.aaa1115910.bv.util.Prefs
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.koin.java.KoinJavaComponent.get
import java.util.concurrent.ConcurrentHashMap

/** 动态卡片的个人操作状态：点赞、收藏 */
data class DynamicActionState(
    val liked: Boolean = false,
    val favorited: Boolean = false
)

/**
 * 非视频动态卡片（图文/文字/转发等）的点赞与收藏状态，供卡片长按菜单使用。
 *
 * 列表接口给不出收藏状态（`/feed/all` 的 `module_stat.favorite` 恒为 null），点赞状态也可能过期，
 * 所以菜单每次打开都刷新一次详情：
 * - 图文（opus）走 [UserRepository.getSpaceArticle]，点赞与收藏一次拿到；
 * - 其余卡片走 [UserRepository.getDynamicDetail]，只有点赞。
 *
 * 状态按用户 + 动态 id 缓存在内存里：刷新回来之前先用上次（或列表 footer）的值，菜单不会闪，
 * 切换成功后直接改缓存，关掉再打开也能看到当前状态。
 */
object DynamicUserActionManager {
    private val logger = KotlinLogging.logger {}
    private val states = ConcurrentHashMap<Pair<Long, String>, MutableStateFlow<DynamicActionState>>()
    private val noState = MutableStateFlow(DynamicActionState())

    /**
     * 图文（opus）动态：进图文详情，也是唯一能收藏的卡片类型，
     * 且点赞与收藏状态能在 opus 详情里一次拿到。
     */
    fun isOpus(dynamic: DynamicItem) =
        dynamic.type == DynamicType.Draw && dynamic.blocked == null && dynamic.id?.toLongOrNull() != null

    fun getStateFlow(dynamic: DynamicItem, uid: Long = Prefs.uid): StateFlow<DynamicActionState> {
        val id = dynamic.id ?: return noState
        return stateOf(id, uid, dynamic)
    }

    /** 拉一次服务端权威状态；失败或请求期间用户已改过状态时，保留现有值 */
    suspend fun refresh(dynamic: DynamicItem, uid: Long = Prefs.uid) {
        val id = dynamic.id ?: return
        if (!Prefs.isLogin) return
        val flow = stateOf(id, uid, dynamic)
        val before = flow.value
        val state = runCatching { fetchState(id, dynamic) }
            .onFailure { logger.warn(it) { "Load dynamic action state failed: $id" } }
            .getOrNull() ?: return
        if (flow.value == before) flow.value = state
    }

    suspend fun setLike(dynamic: DynamicItem, like: Boolean, uid: Long = Prefs.uid): Result<Unit> {
        val id = dynamic.id ?: return Result.failure(IllegalStateException("动态 id 缺失"))
        val likeRepository: LikeRepository = get(LikeRepository::class.java)
        return try {
            withContext(Dispatchers.IO) { likeRepository.setDynamicLike(id, like) }
            val flow = stateOf(id, uid, dynamic)
            flow.value = flow.value.copy(liked = like)
            Result.success(Unit)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            logger.warn(exception) { "Set dynamic like failed: $id" }
            Result.failure(exception)
        }
    }

    suspend fun setFavorite(dynamic: DynamicItem, favorite: Boolean, uid: Long = Prefs.uid): Result<Unit> {
        val id = dynamic.id ?: return Result.failure(IllegalStateException("动态 id 缺失"))
        val opusId = id.toLongOrNull() ?: return Result.failure(IllegalStateException("图文 id 无效"))
        val favoriteRepository: FavoriteRepository = get(FavoriteRepository::class.java)
        return try {
            withContext(Dispatchers.IO) {
                favoriteRepository.setOpusFavorite(opusId = opusId, favorite = favorite)
            }
            val flow = stateOf(id, uid, dynamic)
            flow.value = flow.value.copy(favorited = favorite)
            Result.success(Unit)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            logger.warn(exception) { "Set opus favorite failed: $opusId" }
            Result.failure(exception)
        }
    }

    private suspend fun fetchState(id: String, dynamic: DynamicItem): DynamicActionState {
        val userRepository: UserRepository = get(UserRepository::class.java)
        return withContext(Dispatchers.IO) {
            if (isOpus(dynamic)) {
                val article = userRepository.getSpaceArticle(id.toLong())
                DynamicActionState(liked = article.liked, favorited = article.favorited)
            } else {
                val detail = userRepository.getDynamicDetail(id, Prefs.apiType)
                DynamicActionState(liked = detail.footer?.liked == true)
            }
        }
    }

    private fun stateOf(
        id: String,
        uid: Long,
        dynamic: DynamicItem
    ): MutableStateFlow<DynamicActionState> {
        val key = uid to id
        states[key]?.let { return it }
        // putIfAbsent 需 API 24，minSdk 23 上会 NoSuchMethodError
        return synchronized(states) {
            states.getOrPut(key) {
                MutableStateFlow(
                    DynamicActionState(
                        liked = dynamic.footer?.liked == true,
                        favorited = dynamic.footer?.favorited == true
                    )
                )
            }
        }
    }
}
