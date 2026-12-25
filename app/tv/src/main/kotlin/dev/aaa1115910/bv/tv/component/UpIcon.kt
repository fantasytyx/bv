package dev.aaa1115910.bv.tv.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.tv.util.rememberCachedVectorBitmapPainter
import dev.aaa1115910.bv.ui.theme.BVTheme

@Composable
fun UpIcon(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Icon(
        modifier = modifier,
        painter = rememberCachedVectorBitmapPainter(R.drawable.ic_up),
        contentDescription = null,
        tint = color
    )
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun UpIconPreview() {
    BVTheme {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            UpIcon()
            TvText(text = "bishi")
        }
    }
}