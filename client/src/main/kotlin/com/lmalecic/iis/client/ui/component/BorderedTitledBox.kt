package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import com.jakewharton.mosaic.layout.offset
import com.jakewharton.mosaic.layout.padding
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.text.SpanStyle
import com.jakewharton.mosaic.text.buildAnnotatedString
import com.jakewharton.mosaic.text.withStyle
import com.jakewharton.mosaic.ui.Alignment
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.BoxScope
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle
import com.lmalecic.iis.client.ui.theme.AppTheme

@Composable
fun BorderedTitledBox(
    title: String,
    titleDetail: String? = null,
    titleColor: Color = AppTheme.colorScheme.primary,
    borderColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.border(color = borderColor).padding(horizontal = 1)) {
        Text(
            buildAnnotatedString {
                append("─◆ ")
                withStyle(
                    SpanStyle(color = titleColor, textStyle = TextStyle.Bold)
                ) {
                    append(title)
                }

                if (titleDetail != null) {
                    withStyle(
                        SpanStyle(color = Color.Unspecified, textStyle = TextStyle.Bold + TextStyle.Dim)
                    ) {
                        append(" $titleDetail")
                    }
                }

                append(" ◆─")
            },
            modifier = Modifier.align(Alignment.TopStart).offset(x = -1, y = -1),
            color = borderColor,
        )
        content()
    }
}