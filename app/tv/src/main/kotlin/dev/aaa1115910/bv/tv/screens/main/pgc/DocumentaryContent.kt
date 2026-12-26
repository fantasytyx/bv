package dev.aaa1115910.bv.tv.screens.main.pgc

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aaa1115910.biliapi.entity.pgc.PgcType
import dev.aaa1115910.biliapi.entity.season.FollowingSeasonType
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.tv.activities.pgc.PgcIndexActivity
import dev.aaa1115910.bv.tv.activities.user.FollowingSeasonActivity
import dev.aaa1115910.bv.ui.theme.BVTheme
import dev.aaa1115910.bv.viewmodel.pgc.PgcDocumentaryViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DocumentaryContent(
    modifier: Modifier = Modifier,
    lazyListState: LazyListState,
    pgcViewModel: PgcDocumentaryViewModel = koinViewModel()
) {
    val context = LocalContext.current

    val onOpenFollowing: () -> Unit = {
        FollowingSeasonActivity.actionStart(
            context = context,
            followingSeasonType = FollowingSeasonType.Cinema
        )
    }
    val onOpenIndex: () -> Unit = {
        PgcIndexActivity.actionStart(context = context, pgcType = PgcType.Documentary)
    }

    PgcScaffold(
        lazyListState = lazyListState,
        pgcViewModel = pgcViewModel,
        pgcType = PgcType.Documentary,
        featureButtons = {
            DocumentaryFeatureButtons(
                modifier = Modifier.padding(vertical = 24.dp),
                onOpenFollowing = onOpenFollowing,
                onOpenIndex = onOpenIndex
            )
        }
    )
}

@Composable
private fun DocumentaryFeatureButtons(
    modifier: Modifier = Modifier,
    onOpenFollowing: () -> Unit,
    onOpenIndex: () -> Unit
) {
    val buttons = listOf(
        Triple(
            stringResource(R.string.anime_home_button_following),
            Icons.Rounded.Favorite,
            onOpenFollowing
        ),
        Triple(
            stringResource(R.string.anime_home_button_index),
            Icons.AutoMirrored.Rounded.List,
            onOpenIndex
        )
    )
    PgcFeatureButtons(
        modifier = modifier,
        buttons = buttons
    )
}

@Preview(device = "id:tv_1080p")
@Composable
private fun DocumentaryFeatureButtonsPreview() {
    BVTheme {
        DocumentaryFeatureButtons(
            modifier = Modifier,
            onOpenFollowing = {},
            onOpenIndex = {},
        )
    }
}
