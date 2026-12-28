package dev.aaa1115910.bv.tv.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.ui.theme.BVTheme
import kotlinx.coroutines.delay

@Composable
fun LoadingTip(
    modifier: Modifier = Modifier,
    appearDelayMillis: Long = 300L,
    text: String? = null
) {
    var visible by remember { mutableStateOf(appearDelayMillis <= 0L) }
    LaunchedEffect(Unit) {
        if (appearDelayMillis > 0L) delay(appearDelayMillis)
        visible = true
    }
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        if (visible) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(36.dp)
                        .padding(8.dp),
                    color = MaterialTheme.colorScheme.onSurface,
                    strokeWidth = 2.dp
                )
                TvText(text = text ?: stringResource(id = R.string.loading), fontSize = 22.sp)
            }
        }
    }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoadingTipPreview() {
    BVTheme {
        LoadingTip(appearDelayMillis = 0L)
    }
}