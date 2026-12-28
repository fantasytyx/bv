package dev.aaa1115910.bv.tv.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.ProvideTextStyle
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.ui.theme.BVTheme
import dev.aaa1115910.bv.util.ProvideDialogDrawInvalidation
import dev.aaa1115910.bv.util.observeDialogDrawInvalidation
import dev.aaa1115910.bv.util.rememberDialogDrawInvalidation

@Composable
fun TvAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(16.dp),
    containerColor: Color = AlertDialogDefaults.containerColor,
    iconContentColor: Color = AlertDialogDefaults.iconContentColor,
    titleContentColor: Color = AlertDialogDefaults.titleContentColor,
    textContentColor: Color = AlertDialogDefaults.textContentColor,
    tonalElevation: Dp = AlertDialogDefaults.TonalElevation,
    properties: DialogProperties = DialogProperties()
) {
    val invalidation = rememberDialogDrawInvalidation()
    ProvideDialogDrawInvalidation(invalidation) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            modifier = modifier.observeDialogDrawInvalidation(invalidation),
            dismissButton = dismissButton,
            icon = icon,
            title = (@Composable {
                ProvideTextStyle(
                    value = MaterialTheme.typography.headlineSmall
                ) {
                    title?.invoke()
                }
            }).takeIf { title != null },
            text = (@Composable {
                ProvideTextStyle(
                    value = MaterialTheme.typography.bodyMedium
                ) {
                    text?.invoke()
                }
            }).takeIf { title != null },
            shape = shape,
            containerColor = containerColor,
            iconContentColor = iconContentColor,
            titleContentColor = titleContentColor,
            textContentColor = textContentColor,
            tonalElevation = tonalElevation,
            properties = properties
        )
    }
}

@Preview
@Composable
private fun DialogPreview() {
    BVTheme {
        TvAlertDialog(
            title = {
                TvText(text = "Dialog Title")
            },
            text = {
                Column {
                    TvText(text = "This is a sample dialog text. It can be used to display information or ask for user input.")
                    TvText(
                        text = "This is a sample dialog text. It can be used to display information or ask for user input.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            onDismissRequest = {},
            confirmButton = {
                OutlinedButton(onClick = {}) {
                    TvText(text = "Confirm")
                }
            },
        )
    }
}