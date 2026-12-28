package dev.aaa1115910.biliapi.entity

import bilibili.pgc.gateway.player.v2.EpisodeInfo
import bilibili.pgc.gateway.player.v2.PlayViewBusinessInfo
import bilibili.pgc.gateway.player.v2.PlayViewReply
import bilibili.pgc.gateway.player.v2.SeasonInfo
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * UGC 合集里的「UGC 壳、实为 PGC」稿件从合集列表切进来时拿不到 season 信息，
 * 心跳上报要靠 playurl 响应里的 season_id / season_type 补齐（否则 sub_type 缺省会被当 UGC）。
 */
class PlayDataPgcSeasonInfoTest {
    @Test
    fun `grpc pgc play view reply carries season info`() {
        val reply = PlayViewReply.newBuilder()
            .setBusiness(
                PlayViewBusinessInfo.newBuilder().setEpisodeInfo(
                    EpisodeInfo.newBuilder().setSeasonInfo(
                        SeasonInfo.newBuilder().setSeasonId(318350).setSeasonType(7)
                    )
                )
            )
            .build()

        val playData = PlayData.fromPgcPlayViewReply(reply)

        assertEquals(318350, playData.seasonId)
        assertEquals(7, playData.subType)
    }
}
