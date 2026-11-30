package dev.aaa1115910.biliapi.entity.user

import bilibili.app.dynamic.v2.DynModuleType
import bilibili.app.dynamic.v2.DynamicType
import bilibili.app.dynamic.v2.MdlDynArchive
import bilibili.app.dynamic.v2.dynamicItem
import bilibili.app.dynamic.v2.mdlDynArchive
import bilibili.app.dynamic.v2.module
import bilibili.app.dynamic.v2.moduleAuthor
import bilibili.app.dynamic.v2.moduleDynamic
import bilibili.app.dynamic.v2.userInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * 「哔哩哔哩电影」这类 UP 的投稿是 UGC 壳（`MdlDynArchive`）、实际是 PGC：
 * 接口给 `isPGC = true` 和 `pgc_season_id`，但 `episode_id` 是 0，普通 UGC 则两个 id 都是 0。
 * 映射必须保住 season_id，否则动态页会把它当成 UGC 视频打开详情/播放页。
 */
class DynamicPgcArchiveMappingTest {
    private fun archive(block: MdlDynArchive.Builder.() -> Unit) = MdlDynArchive.newBuilder().apply(block).build()

    private fun grpcVideoItem(archive: MdlDynArchive) = dynamicItem {
        cardType = DynamicType.av
        modules += module {
            moduleType = DynModuleType.module_author
            moduleAuthor = moduleAuthor {
                author = userInfo {
                    mid = 15773384
                    name = "哔哩哔哩电影"
                    face = "face"
                }
            }
        }
        modules += module {
            moduleType = DynModuleType.module_dynamic
            moduleDynamic = moduleDynamic { dynArchive = archive }
        }
    }

    @Test
    fun `pgc shell archive keeps season id and drops zero episode id`() {
        val module = DynamicItem.DynamicVideoModule.fromModuleArchive(
            archive {
                avid = 117670963841888
                title = "【苍狼之末】瘸子逆袭横扫中亚"
                isPGC = true
                episodeId = 0
                pgcSeasonId = 343636
            }
        )

        assertNull(module.epid)
        assertEquals(343636, module.seasonId)
    }

    @Test
    fun `plain ugc archive has no pgc ids`() {
        val module = DynamicItem.DynamicVideoModule.fromModuleArchive(
            archive {
                avid = 117670963841888
                title = "普通投稿"
                isPGC = false
            }
        )

        assertNull(module.epid)
        assertNull(module.seasonId)
    }

    @Test
    fun `dynamic video feed item keeps pgc season id`() {
        val video = assertNotNull(
            DynamicVideo.fromDynamicVideoItem(
                grpcVideoItem(
                    archive {
                        avid = 117670963841888
                        bvid = "BV1CsyfzKESi"
                        cid = 43885789808
                        title = "【苍狼之末】瘸子逆袭横扫中亚"
                        isPGC = true
                        pgcSeasonId = 343636
                    }
                )
            )
        )

        assertEquals(117670963841888, video.aid)
        assertNull(video.epid)
        assertEquals(343636, video.seasonId)
    }
}
