package dev.aaa1115910.bv.tv.activities.user

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dev.aaa1115910.biliapi.entity.season.FollowingSeasonType
import dev.aaa1115910.bv.tv.screens.user.FollowingSeasonScreen
import dev.aaa1115910.bv.ui.theme.BVTheme

class FollowingSeasonActivity : ComponentActivity() {
    companion object {
        fun actionStart(
            context: Context,
            followingSeasonType: FollowingSeasonType = FollowingSeasonType.Bangumi
        ) {
            context.startActivity(
                Intent(context, FollowingSeasonActivity::class.java).apply {
                    putExtra("followingSeasonType", followingSeasonType.ordinal)
                }
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val followingSeasonType = FollowingSeasonType.entries.getOrElse(
            intent.getIntExtra("followingSeasonType", FollowingSeasonType.Bangumi.ordinal)
        ) { FollowingSeasonType.Bangumi }
        setContent {
            BVTheme {
                FollowingSeasonScreen(followingSeasonType = followingSeasonType)
            }
        }
    }
}