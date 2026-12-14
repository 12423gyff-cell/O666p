package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BushraFontFamily
import com.example.ui.theme.HadithFontFamily

/**
 * Extracts a concise narrator / collection tag (e.g. "الترمذي", "متفق عليه", "مسلم")
 * from the full Hadith source citation to display in the badge above the counter button.
 */
fun extractShortNarratorBadge(sourceText: String?, grading: String?): String? {
    val src = sourceText?.trim().orEmpty()
    if (src.isEmpty() && grading.isNullOrBlank()) return null

    return when {
        src.contains("متفق عليه") || (src.contains("البخاري") && src.contains("مسلم")) -> "متفق عليه"
        src.contains("البخاري") -> "البخاري"
        src.contains("مسلم") -> "مسلم"
        src.contains("الترمذي") -> "الترمذي"
        src.contains("أبو داود") || src.contains("أبي داود") -> "أبو داود"
        src.contains("النسائي") -> "النسائي"
        src.contains("ابن ماجه") || src.contains("ابن ماجة") -> "ابن ماجه"
        src.contains("أحمد") -> "أحمد"
        src.contains("الحاكم") -> "الحاكم"
        src.contains("الدارمي") -> "الدارمي"
        src.contains("ابن حبان") -> "ابن حبان"
        src.contains("ابن السني") -> "ابن السني"
        src.contains("الطبراني") -> "الطبراني"
        src.contains("البيهقي") -> "البيهقي"
        src.contains("مالك") || src.contains("الموطأ") -> "الموطأ"
        !grading.isNullOrBlank() -> grading.trim()
        else -> null
    }
}

/**
 * Draws a precision vector double-line Islamic manuscript frame with inward-curved corner
 * flourishes that NEVER stretches or distorts regardless of how tall the Hadith text is.
 */
private fun DrawScope.drawOrnateIslamicHadithFrame(isDark: Boolean) {
    val bgFill = if (isDark) Color(0xFF141C25) else Color(0xFFF6F1E6)
    val outerGold = if (isDark) Color(0xFFC8AA6E) else Color(0xFFB89B62)
    val innerGold = if (isDark) Color(0x99C8AA6E) else Color(0x99B89B62)

    val outerInset = 1.5.dp.toPx()
    val outerRadius = 18.dp.toPx()

    // 1. Background fill
    drawRoundRect(
        color = bgFill,
        topLeft = Offset(outerInset, outerInset),
        size = Size(size.width - outerInset * 2f, size.height - outerInset * 2f),
        cornerRadius = CornerRadius(outerRadius, outerRadius)
    )

    // 2. Outer golden rounded frame
    drawRoundRect(
        color = outerGold,
        topLeft = Offset(outerInset, outerInset),
        size = Size(size.width - outerInset * 2f, size.height - outerInset * 2f),
        cornerRadius = CornerRadius(outerRadius, outerRadius),
        style = Stroke(width = 1.8.dp.toPx())
    )

    // 3. Inner golden manuscript frame with concave quarter-circle corner notches
    val inset = 7.dp.toPx()
    val notchR = 11.dp.toPx()
    val left = inset
    val top = inset
    val right = size.width - inset
    val bottom = size.height - inset

    if (right - left > notchR * 3f && bottom - top > notchR * 3f) {
        val innerPath = Path().apply {
            moveTo(left + notchR, top)
            lineTo(right - notchR, top)
            arcTo(
                rect = Rect(right - notchR, top - notchR, right + notchR, top + notchR),
                startAngleDegrees = 180f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            lineTo(right, bottom - notchR)
            arcTo(
                rect = Rect(right - notchR, bottom - notchR, right + notchR, bottom + notchR),
                startAngleDegrees = 270f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            lineTo(left + notchR, bottom)
            arcTo(
                rect = Rect(left - notchR, bottom - notchR, left + notchR, bottom + notchR),
                startAngleDegrees = 0f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            lineTo(left, top + notchR)
            arcTo(
                rect = Rect(left - notchR, top - notchR, left + notchR, top + notchR),
                startAngleDegrees = 90f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(
            path = innerPath,
            color = innerGold,
            style = Stroke(width = 1.1.dp.toPx())
        )
    }
}

/**
 * Renders the introductory Hadith narrative / preamble above the core Dhikr/Dua
 * inside a non-distorting ornate Islamic frame with generous safe margins.
 */
@Composable
fun HadithPreambleCard(
    preamble: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val goldColor = if (isDark) Color(0xFFD6BA7B) else Color(0xFF7A5C2E)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawOrnateIslamicHadithFrame(isDark = isDark)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_hadith_ornament),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = preamble,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = HadithFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 31.sp,
                    color = goldColor,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_hadith_ornament),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Renders the Hadith narrative / context box inside a precision vector double-line Islamic frame
 * that never stretches or clips long Hadiths (such as Istikharah) at the corners or top/bottom borders.
 */
@Composable
fun HadithContextCard(
    contextText: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val headerGold = if (isDark) Color(0xFFD6BA7B) else Color(0xFF7A5C2E)
    val bodyColor = if (isDark) Color(0xFFF7F4EE) else Color(0xFF141414)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawOrnateIslamicHadithFrame(isDark = isDark)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header row with golden Islamic rosettes on both sides
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_hadith_ornament),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "نَصُّ الْحَدِيثِ الشَّرِيفِ وَسِيَاقُ الرِّوَايَةِ",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = HadithFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        lineHeight = 24.sp,
                        color = headerGold,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Image(
                    painter = painterResource(id = R.drawable.ic_hadith_ornament),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hadith / narrative body text with generous safe padding away from all 4 corners
            Text(
                text = contextText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = HadithFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.5.sp,
                    lineHeight = 34.sp,
                    textAlign = TextAlign.Center,
                    color = bodyColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Renders the Hadith Takhrīj (source citation) and authentication badge (صحيح / متفق عليه / حسن)
 * using ic_open_book.png on the right and an oval gold-bordered pill on the left.
 */
@Composable
fun HadithSourceCard(
    sourceText: String,
    grading: String? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val containerBg = if (isDark) Color(0xFF1A222D).copy(alpha = 0.72f) else Color(0xFFF3ECE0).copy(alpha = 0.78f)
    val borderColor = if (isDark) Color(0xFFC5A870).copy(alpha = 0.45f) else Color(0xFFC9B386).copy(alpha = 0.65f)
    val sourceTextColor = if (isDark) Color(0xFFF2EFE9) else Color(0xFF1A1A1A)
    val gradingTextColor = if (isDark) Color(0xFFD6BA7B) else Color(0xFF7A5C2E)
    val gradingPillBg = if (isDark) Color(0xFF282B29).copy(alpha = 0.85f) else Color(0xFFEBE1CD).copy(alpha = 0.90f)
    val gradingPillBorder = if (isDark) Color(0xFFC5A870).copy(alpha = 0.65f) else Color(0xFFB5965B).copy(alpha = 0.70f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerBg)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Right side in RTL: Golden open book icon + source citation text
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_open_book),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = sourceText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = BushraFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = sourceTextColor
                )
            )
        }

        // Left side in RTL: Authentication grading pill (e.g., صحيح / متفق عليه / حسن)
        if (!grading.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                color = gradingPillBg,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, gradingPillBorder)
            ) {
                Text(
                    text = grading,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = BushraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = gradingTextColor
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
        }
    }
}
