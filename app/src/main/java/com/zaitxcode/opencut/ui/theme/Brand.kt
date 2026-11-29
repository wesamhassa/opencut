package com.zaitxcode.opencut.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.zaitxcode.opencut.R

/** Wesam palette sampled from the supplied identity artwork. */
object BrandColors {
    val Accent = Color(0xFFFFC928)
    val AccentDeep = Color(0xFFB77908)
    val Teal = Color(0xFF00B7A8)
    val Red = Color(0xFFB51225)
    val Ink = Color(0xFF071A17)
    val Paper = Color(0xFFF8F3E7)
}

/**
 * Wesam emblem: a gold crescent framing a teal mosque silhouette above an open book.
 * Drawn as vector primitives so the mark remains crisp at launcher and UI sizes.
 */
@Composable
fun BrandMark(
    size: Dp = 44.dp,
    disc: Color = BrandColors.Ink,
    glyph: Color = BrandColors.Accent,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier.size(size),
    ) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(disc, radius = this.size.minDimension / 2f)
        // Crescent ring.
        drawArc(
            color = BrandColors.Accent,
            startAngle = 125f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(w * .12f, h * .08f),
            size = androidx.compose.ui.geometry.Size(w * .76f, h * .76f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * .075f),
        )
        // Central dome and minaret.
        val mosque = Path().apply {
            moveTo(w * .31f, h * .61f)
            lineTo(w * .31f, h * .45f)
            quadraticTo(w * .50f, h * .20f, w * .69f, h * .45f)
            lineTo(w * .69f, h * .61f)
            close()
            moveTo(w * .46f, h * .40f)
            lineTo(w * .46f, h * .19f)
            lineTo(w * .50f, h * .13f)
            lineTo(w * .54f, h * .19f)
            lineTo(w * .54f, h * .40f)
            close()
        }
        drawPath(mosque, BrandColors.Teal)
        drawCircle(BrandColors.Accent, radius = w * .035f, center = androidx.compose.ui.geometry.Offset(w * .5f, h * .12f))
        // Open Qur'an/book pages.
        val book = Path().apply {
            moveTo(w * .12f, h * .66f)
            quadraticTo(w * .30f, h * .56f, w * .49f, h * .70f)
            lineTo(w * .50f, h * .88f)
            quadraticTo(w * .30f, h * .75f, w * .12f, h * .79f)
            close()
            moveTo(w * .88f, h * .66f)
            quadraticTo(w * .70f, h * .56f, w * .51f, h * .70f)
            lineTo(w * .50f, h * .88f)
            quadraticTo(w * .70f, h * .75f, w * .88f, h * .79f)
            close()
        }
        drawPath(book, BrandColors.Accent)
        drawLine(BrandColors.Teal, androidx.compose.ui.geometry.Offset(w * .50f, h * .70f), androidx.compose.ui.geometry.Offset(w * .50f, h * .89f), strokeWidth = w * .035f)
    }
}

/** Wesam emblem paired with the Arabic wordmark. */
@Composable
fun BrandLogo(
    markSize: Dp = 44.dp,
    fontSize: Int = 26,
    tint: Color = MaterialTheme.colorScheme.onBackground,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        BrandMark(size = markSize)
        Spacer(Modifier.width(12.dp))
        BrandWordmark(fontSize = fontSize, tint = tint)
    }
}

/** The wordmark alone, used where the mark is already present. */
@Composable
fun BrandWordmark(
    fontSize: Int = 26,
    tint: Color = MaterialTheme.colorScheme.onBackground,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.brand_name),
        modifier = modifier,
        color = if (tint == MaterialTheme.colorScheme.onBackground) BrandColors.Red else tint,
        fontSize = fontSize.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.5).sp,
    )
}

/** Centred lockup used by the onboarding and splash screens. */
@Composable
fun BrandCentered(
    markSize: Dp = 72.dp,
    fontSize: Int = 34,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BrandMark(size = markSize)
        BrandWordmark(fontSize = fontSize)
        Text(
            text = stringResource(R.string.brand_tagline),
            color = BrandColors.Accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = stringResource(R.string.brand_motto),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** The "free forever" pill shown next to the logo. */
@Composable
fun FreeBadge(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.home_free_badge),
        color = BrandColors.Accent,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = modifier
            .clip(CircleShape)
            .background(BrandColors.Accent.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}
