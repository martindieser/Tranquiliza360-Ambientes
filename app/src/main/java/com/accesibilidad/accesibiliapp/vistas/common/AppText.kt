package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

enum class TextVariant {
    DisplayLarge, DisplayMedium, DisplaySmall,
    HeadlineLarge, HeadlineMedium, HeadlineSmall,
    TitleLarge, TitleMedium, TitleSmall,
    BodyLarge, BodyMedium, BodySmall,
    LabelLarge, LabelMedium, LabelSmall
}

@Composable
fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    variant: TextVariant = TextVariant.BodyLarge,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val style = when (variant) {
        TextVariant.DisplayLarge -> AppTheme.typography.material.displayLarge
        TextVariant.DisplayMedium -> AppTheme.typography.material.displayMedium
        TextVariant.DisplaySmall -> AppTheme.typography.material.displaySmall
        TextVariant.HeadlineLarge -> AppTheme.typography.material.headlineLarge
        TextVariant.HeadlineMedium -> AppTheme.typography.material.headlineMedium
        TextVariant.HeadlineSmall -> AppTheme.typography.material.headlineSmall
        TextVariant.TitleLarge -> AppTheme.typography.material.titleLarge
        TextVariant.TitleMedium -> AppTheme.typography.material.titleMedium
        TextVariant.TitleSmall -> AppTheme.typography.material.titleSmall
        TextVariant.BodyLarge -> AppTheme.typography.material.bodyLarge
        TextVariant.BodyMedium -> AppTheme.typography.material.bodyMedium
        TextVariant.BodySmall -> AppTheme.typography.material.bodySmall
        TextVariant.LabelLarge -> AppTheme.typography.material.labelLarge
        TextVariant.LabelMedium -> AppTheme.typography.material.labelMedium
        TextVariant.LabelSmall -> AppTheme.typography.material.labelSmall
    }

    Text(
        text = text,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = overflow
    )
}
