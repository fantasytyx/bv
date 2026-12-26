package dev.aaa1115910.bv.tv.activities.pgc.anime

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dev.aaa1115910.biliapi.entity.season.TimelineFilter
import dev.aaa1115910.bv.tv.screens.main.pgc.anime.AnimeTimelineScreen
import dev.aaa1115910.bv.ui.theme.BVTheme

class AnimeTimelineActivity : ComponentActivity() {
    companion object {
        fun actionStart(
            context: Context,
            filter: TimelineFilter = TimelineFilter.Anime
        ) {
            context.startActivity(
                Intent(context, AnimeTimelineActivity::class.java).apply {
                    putExtra("filter", filter.ordinal)
                }
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val filter = TimelineFilter.entries.getOrElse(
            intent.getIntExtra("filter", TimelineFilter.Anime.ordinal)
        ) { TimelineFilter.Anime }
        setContent {
            BVTheme {
                AnimeTimelineScreen(filter = filter)
            }
        }
    }
}