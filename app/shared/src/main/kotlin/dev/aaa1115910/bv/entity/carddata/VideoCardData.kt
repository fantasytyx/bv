package dev.aaa1115910.bv.entity.carddata

import androidx.compose.runtime.Immutable
import dev.aaa1115910.biliapi.entity.FavoriteItemType
import dev.aaa1115910.biliapi.entity.FavoriteResourceType
import dev.aaa1115910.bv.util.formatHourMinSec

@Immutable
data class VideoCardData(
    val avid: Long,
    val title: String,
    val cover: String,
    val upName: String,
    val upId: Long = 0,
    val upFace: String = "",
    val reason: String = "",
    val play: Long? = null,
    val playString: String = play?.let { if (it < 0) "" else if (it >= 10000) "${it / 10000}万" else "$it" } ?: "",
    val danmaku: Int? = null,
    val danmakuString: String = danmaku?.let { if (it < 0) "" else if (it >= 10000) "${it / 10000}万" else "$it" } ?: "",
    val time: Long? = null,
    val timeString: String = time?.let { if (it > 0) it.formatHourMinSec() else "" } ?: "",
    val jumpToSeason: Boolean = false,
    val epId: Int? = null,
    val seasonId: Int? = null,
    val pubTime: String? = null,
    val historyBusiness: String? = null,
    val historyKid: Long? = null,
    val historyCid: Long? = null,
    val historyProgress: Int? = null,
    val historyBadgeText: String = "",
    val isInteractive: Boolean = false,
    val isChargingArc: Boolean = false,
    val badgeText: String = "",
    val favoriteItemType: FavoriteItemType = FavoriteItemType.Video,
    val pgcTypeName: String? = null
) {
    val coverBadges: List<String> = listOfNotNull(
        "互动视频".takeIf { isInteractive },
        when {
            isChargingArc && badgeText.isNotBlank() -> "⚡$badgeText"
            isChargingArc -> "⚡充电专属"
            else -> null
        },
        historyBadgeText.takeIf { it.isNotBlank() },
        pgcTypeName?.takeIf { it.isNotBlank() }
    )

    val favoriteResourceType: FavoriteResourceType
        get() = FavoriteResourceType.fromFavoriteItemType(favoriteItemType)
}
