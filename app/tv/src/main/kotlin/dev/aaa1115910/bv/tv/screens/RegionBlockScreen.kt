package dev.aaa1115910.bv.tv.screens

import android.app.Activity
import android.content.res.Configuration
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.ui.theme.BVTheme
import qrcode.QRCode
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.system.exitProcess

@Composable
fun RegionBlockScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var qrImage by remember { mutableStateOf(ImageBitmap(1, 1, ImageBitmapConfig.Argb8888)) }
    val primaryColorHex =
        "#" + Integer.toHexString(MaterialTheme.colorScheme.surface.toArgb()).substring(2)

    var finishNumberTarget by remember { mutableIntStateOf(0) }
    val finishNumber by animateIntAsState(
        targetValue = finishNumberTarget,
        animationSpec = keyframes {
            durationMillis = 12 * 1000
            0 at 0
            10 at 1 * 1000
            60 at 3 * 1000
            90 at 7 * 1000
            91 at 10 * 1000
            100 at 12 * 1000
        },
        label = "finish percent animation"
    )

    LaunchedEffect(Unit) {
        println(primaryColorHex)
        val output = ByteArrayOutputStream()
        finishNumberTarget = 100
        QRCode(context.getString(R.string.region_block_qr_content))
            .render()
            .writeImage(output)
        val input = ByteArrayInputStream(output.toByteArray())
        qrImage = BitmapFactory.decodeStream(input).asImageBitmap()
    }

    DisposableEffect(key1 = Unit) {
        onDispose {
            (context as Activity).finish()
            exitProcess(0)
        }
    }

    Surface(
        modifier = modifier
            .focusable()
            .onKeyEvent {
                (context as Activity).finish()
                exitProcess(0)
            },
        shape = RoundedCornerShape(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(84.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                TvText(
                    text = stringResource(R.string.region_block_character_painting),
                    fontSize = 100.sp
                )
                Column {
                    TvText(
                        text = stringResource(R.string.region_block_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    TvText(
                        text = stringResource(R.string.region_block_subtitle_tv),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                TvText(
                    text = "$finishNumber% 完成",
                    style = MaterialTheme.typography.titleLarge
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            modifier = Modifier.size(64.dp),
                            bitmap = qrImage,
                            contentDescription = null
                        )
                    }
                    Column {
                        TvText(text = stringResource(R.string.region_block_solution_title))
                        TvText(text = stringResource(R.string.region_block_solution_text))
                    }
                }
            }
        }
    }
}

@Preview(device = "id:tv_1080p")
@Preview(device = "id:tv_1080p", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RegionBlockScreenPreview() {
    BVTheme {
        RegionBlockScreen()
    }
}