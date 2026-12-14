package com.example.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.BeadStyle
import com.example.model.TasbeehItem
import com.example.model.TasbeehRepository
import com.example.model.Zikr
import com.example.ui.MisbahaCurve
import com.example.ui.MosqueBoardTheme
import com.example.ui.ZikrCardImageExporter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class PrayerWidgetRow(
    val nameAr: String,
    val adhan12: String,
    val iqamah12: String,
    val isNext: Boolean
)

/**
 * High-DPI Canvas Bitmap renderer for Home Screen Widgets:
 * 1. Azkar Daily Widget: Uses the exact Gallery PNG card engine (ZikrCardImageExporter.renderZikrCardBitmap)
 *    with automatic Dark (#161E27) / Light (#F7F3EA) theme matching system night mode.
 * 2. Mosque Prayer Board Widget: Uses the 5 high-resolution generated Mihrab arch backgrounds
 *    and auto-switches theme by prayer time.
 * 3. Tasbeeh Quick Widget: Renders a visual replica of TasbeehScreen (cosmic Milky Way background,
 *    golden arch ornament, frosted navy-gold Dhikr plaque, glowing counter ring + 3 diamonds,
 *    and curved Misbaha beads + pure golden tassel).
 */
object WidgetCardRenderer {

    private fun resolveSafeCanvasSize(widthDp: Int, heightDp: Int): Pair<Int, Int> {
        val safeW = widthDp.coerceIn(150, 480)
        val safeH = heightDp.coerceIn(150, 720)
        val scale = 2.0f
        var pxW = (safeW * scale).roundToInt()
        var pxH = (safeH * scale).roundToInt()
        val maxPixels = 560_000f
        if (pxW * pxH > maxPixels) {
            val ratio = sqrt(maxPixels / (pxW.toFloat() * pxH.toFloat()))
            pxW = max(240, (pxW * ratio).roundToInt())
            pxH = max(240, (pxH * ratio).roundToInt())
        }
        return pxW to pxH
    }

    private fun loadCalligraphyTypeface(context: Context): Typeface {
        return try {
            ResourcesCompat.getFont(context, R.font.khalid_art_bold) ?: Typeface.DEFAULT_BOLD
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }
    }

    fun isSystemDarkMode(context: Context): Boolean {
        val nightMask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightMask == Configuration.UI_MODE_NIGHT_YES
    }

    /**
     * Renders the exact Gallery-exported Zikr card (matching the app's Download/Save PNG output 100%)
     * and scales it proportionally to stay safely within RemoteViews Binder limits without stretching.
     */
    fun renderAzkarCardBitmap(
        context: Context,
        zikr: Zikr,
        chapterTitle: String,
        forceDark: Boolean? = null
    ): Bitmap {
        val isDark = forceDark ?: isSystemDarkMode(context)
        val fullCard = ZikrCardImageExporter.renderZikrCardBitmap(
            context = context,
            zikr = zikr,
            categoryTitle = chapterTitle,
            isDark = isDark
        )
        val rawW = fullCard.width.coerceAtLeast(1)
        val rawH = fullCard.height.coerceAtLeast(1)
        val maxPixels = 520_000f
        if (rawW.toFloat() * rawH.toFloat() <= maxPixels) {
            return fullCard
        }
        val ratio = sqrt(maxPixels / (rawW.toFloat() * rawH.toFloat()))
        val targetW = max(320, (rawW * ratio).roundToInt())
        val targetH = max(260, (rawH * ratio).roundToInt())
        val scaled = Bitmap.createScaledBitmap(fullCard, targetW, targetH, true)
        if (scaled !== fullCard && !fullCard.isRecycled) {
            fullCard.recycle()
        }
        return scaled
    }

    /**
     * Renders the Tawkit-inspired Mosque Clock Prayer Board using the high-resolution generated
     * Mihrab arch background drawable for the active theme.
     */
    fun renderPrayerBoardBitmap(
        context: Context,
        widthDp: Int,
        heightDp: Int,
        theme: MosqueBoardTheme,
        cityName: String,
        hijriDate: String,
        gregorianDate: String,
        nextPrayerStatus: String,
        rows: List<PrayerWidgetRow>
    ): Bitmap {
        val (w, h) = resolveSafeCanvasSize(widthDp, heightDp)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val tf = loadCalligraphyTypeface(context)
        val cornerRadius = min(w, h) * 0.065f

        val clipPath = Path().apply {
            addRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // 1. High-resolution Mihrab arch background image
        val bgBmp = try {
            BitmapFactory.decodeResource(context.resources, theme.backgroundResId)
        } catch (_: Exception) {
            null
        }
        if (bgBmp != null) {
            drawBitmapCenterCrop(canvas, bgBmp, w, h)
            if (!bgBmp.isRecycled) bgBmp.recycle()
        } else {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, h.toFloat(),
                    theme.bgTop.toArgb(),
                    theme.bgBottom.toArgb(),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)
        }

        // Readability gradient overlay tailored to dark/ivory theme
        val isLight = theme == MosqueBoardTheme.IVORY_GOLD
        val veilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(
                    if (isLight) Color.argb(12, 255, 255, 255) else Color.argb(28, 0, 0, 0),
                    theme.bgTop.copy(alpha = if (isLight) 0.52f else 0.44f).toArgb(),
                    theme.bgBottom.copy(alpha = if (isLight) 0.80f else 0.72f).toArgb()
                ),
                floatArrayOf(0f, 0.36f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), veilPaint)

        // Outer golden border frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.archBorder.toArgb()
            alpha = 195
            style = Paint.Style.STROKE
            strokeWidth = max(2.5f, min(w, h) * 0.006f)
        }
        canvas.drawRoundRect(
            RectF(2f, 2f, w - 2f, h - 2f),
            cornerRadius, cornerRadius, borderPaint
        )

        // 2. Header Text inside Mihrab Arch: City + Hijri Date + Next Prayer Pill
        val archH = h * 0.25f
        val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textAlign = Paint.Align.CENTER
        }
        val cityY = archH * 0.52f
        centerPaint.color = theme.timeAccent.toArgb()
        centerPaint.textSize = (min(w, h) * 0.054f).coerceIn(18f, 34f)
        canvas.drawText(cityName.take(24), w * 0.5f, cityY, centerPaint)

        val dateY = cityY + centerPaint.textSize * 1.05f
        centerPaint.color = theme.primaryText.toArgb()
        centerPaint.textSize = (min(w, h) * 0.041f).coerceIn(15f, 26f)
        canvas.drawText(hijriDate.ifBlank { gregorianDate }.take(34), w * 0.5f, dateY, centerPaint)

        // Next prayer countdown pill
        val statusY = dateY + centerPaint.textSize * 1.15f
        val pillH = (h * 0.072f).coerceIn(30f, 52f)
        val pillPadX = w * 0.08f
        val pillRect = RectF(pillPadX, statusY - pillH * 0.68f, w - pillPadX, statusY + pillH * 0.32f)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.highlightRowBg.toArgb()
        }
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.archBorder.toArgb()
            alpha = 150
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, pillBg)
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, pillStroke)

        centerPaint.color = theme.timeAccent.toArgb()
        centerPaint.textSize = (min(w, h) * 0.041f).coerceIn(15f, 26f)
        canvas.drawText(nextPrayerStatus.take(36), w * 0.5f, pillRect.centerY() + centerPaint.textSize * 0.32f, centerPaint)

        // 3. Three-Column Table Header (Right=الأذان, Center=الصلاة, Left=الإقامة)
        val tableTop = pillRect.bottom + max(10f, h * 0.024f)
        val tablePadX = w * 0.06f
        val rightColX = w - tablePadX - (w - tablePadX * 2f) * 0.16f
        val centerColX = w * 0.50f
        val leftColX = tablePadX + (w - tablePadX * 2f) * 0.16f

        val colHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textAlign = Paint.Align.CENTER
            color = theme.headerMuted.toArgb()
            textSize = (min(w, h) * 0.039f).coerceIn(14f, 24f)
        }
        val colHeaderBaseline = tableTop + colHeaderPaint.textSize
        canvas.drawText("الأذان", rightColX, colHeaderBaseline, colHeaderPaint)
        canvas.drawText("الصلاة", centerColX, colHeaderBaseline, colHeaderPaint)
        canvas.drawText("الإقامة", leftColX, colHeaderBaseline, colHeaderPaint)

        val headerDivY = colHeaderBaseline + max(6f, h * 0.012f)
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.archBorder.toArgb()
            alpha = 120
            strokeWidth = 1.5f
        }
        canvas.drawLine(tablePadX, headerDivY, w - tablePadX, headerDivY, divPaint)

        // 4. Six Prayer Rows evenly distributed
        val footerReserve = h * 0.055f
        val rowsStart = headerDivY + max(4f, h * 0.01f)
        val rowsAvailH = (h - footerReserve - rowsStart).coerceAtLeast(120f)
        val rowCount = rows.size.coerceAtLeast(1)
        val rowH = rowsAvailH / rowCount

        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
            textSize = min(rowH * 0.56f, (min(w, h) * 0.060f)).coerceIn(16f, 36f)
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textAlign = Paint.Align.CENTER
            textSize = min(rowH * 0.58f, (min(w, h) * 0.062f)).coerceIn(16f, 36f)
        }

        rows.forEachIndexed { idx, row ->
            val rTop = rowsStart + idx * rowH
            val rBottom = rTop + rowH
            val rMidY = (rTop + rBottom) / 2f

            if (row.isNext) {
                val hlRect = RectF(tablePadX * 0.7f, rTop + 2f, w - tablePadX * 0.7f, rBottom - 2f)
                canvas.drawRoundRect(hlRect, 12f, 12f, pillBg)
                canvas.drawRoundRect(hlRect, 12f, 12f, pillStroke)
            }

            val baselineOffset = timePaint.textSize * 0.34f
            timePaint.color = theme.timeAccent.toArgb()
            namePaint.color = if (row.isNext) theme.timeAccent.toArgb() else theme.primaryText.toArgb()

            canvas.drawText(row.adhan12, rightColX, rMidY + baselineOffset, timePaint)
            canvas.drawText(row.nameAr, centerColX, rMidY + baselineOffset, namePaint)
            canvas.drawText(row.iqamah12, leftColX, rMidY + baselineOffset, timePaint)
        }

        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textAlign = Paint.Align.CENTER
            color = theme.headerMuted.toArgb()
            alpha = 210
            textSize = (min(w, h) * 0.032f).coerceIn(12f, 20f)
        }
        canvas.drawText("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", w * 0.5f, h - footerReserve * 0.35f, footPaint)

        canvas.restore()
        return bitmap
    }

    /**
     * Renders a high-DPI cosmic Tasbeeh widget card matching TasbeehScreen 100%:
     * - Cosmic Milky Way & Moonlit Clouds background
     * - Golden Islamic arch ornament + "ذكّرني"
     * - Frosted navy-gold Dhikr plaque with 8-point golden floral rosettes
     * - Glowing circular counter ring + 3 golden diamonds
     * - Curved Misbaha beads along the right & bottom arc + pure golden chalice & silk tassel
     */
    fun renderTasbeehWidgetBitmap(
        context: Context,
        widthDp: Int,
        heightDp: Int,
        item: TasbeehItem,
        currentCount: Int,
        targetCount: Int?,
        beadStyle: BeadStyle
    ): Bitmap {
        val (w, h) = resolveSafeCanvasSize(widthDp, heightDp)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val tf = loadCalligraphyTypeface(context)
        val cornerRadius = min(w, h) * 0.075f

        val clipPath = Path().apply {
            addRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // 1. Cosmic Milky Way & Moonlit Clouds Background
        val bgBmp = try {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_tasbeeh_cosmic_bg_1796804012721)
        } catch (_: Exception) {
            null
        }
        if (bgBmp != null) {
            drawBitmapCenterCrop(canvas, bgBmp, w, h)
            if (!bgBmp.isRecycled) bgBmp.recycle()
        } else {
            val fallbackBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, h.toFloat(),
                    Color.parseColor("#071329"),
                    Color.parseColor("#102548"),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), fallbackBg)
        }

        // Subtle atmospheric veil
        val veil = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.argb(65, 4, 11, 24), Color.argb(25, 4, 11, 24), Color.argb(55, 4, 11, 24)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), veil)

        // 2. Curved Misbaha Bead String + Pure Golden Tassel
        drawWidgetMisbahaBeads(
            context = context,
            canvas = canvas,
            w = w.toFloat(),
            h = h.toFloat(),
            beadStyle = beadStyle,
            currentCount = currentCount
        )

        // 3. Content Axis (shifted slightly left of the right-hand bead column: centerX = w * 0.44f)
        val contentCenterX = w * 0.44f
        val goldColor = Color.parseColor("#E8BC66")
        val brightGoldColor = Color.parseColor("#FFD885")
        val ivoryColor = Color.parseColor("#FDF8EC")

        // Golden Islamic Arch Ornament + "ذكّرني"
        val archTopY = h * 0.045f
        val archW = w * 0.46f
        val archH = h * 0.055f
        val archPath = Path().apply {
            val left = contentCenterX - archW / 2f
            val right = contentCenterX + archW / 2f
            val base = archTopY + archH * 0.82f
            moveTo(left, base)
            lineTo(contentCenterX - archW * 0.22f, base)
            cubicTo(
                contentCenterX - archW * 0.12f, archTopY + archH * 0.78f,
                contentCenterX - archW * 0.05f, archTopY + archH * 0.34f,
                contentCenterX, archTopY
            )
            cubicTo(
                contentCenterX + archW * 0.05f, archTopY + archH * 0.34f,
                contentCenterX + archW * 0.12f, archTopY + archH * 0.78f,
                contentCenterX + archW * 0.22f, base
            )
            lineTo(right, base)
        }
        val archPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = brightGoldColor
            style = Paint.Style.STROKE
            strokeWidth = max(2f, min(w, h) * 0.0045f)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawPath(archPath, archPaint)
        drawEightPointRosette(canvas, contentCenterX, archTopY + archH * 0.65f, max(6f, min(w, h) * 0.016f), brightGoldColor)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            color = ivoryColor
            textAlign = Paint.Align.CENTER
            textSize = (min(w, h) * 0.062f).coerceIn(20f, 38f)
        }
        val titleBaseline = archTopY + archH + titlePaint.textSize * 0.95f
        canvas.drawText("ذكّرني", contentCenterX, titleBaseline, titlePaint)

        // 4. Central Frosted Navy-Gold Dhikr Glass Plaque
        val plaqueTop = titleBaseline + max(10f, h * 0.024f)
        val plaqueW = w * 0.76f
        val plaqueLeft = (contentCenterX - plaqueW / 2f).coerceAtLeast(w * 0.035f)
        val plaqueRight = plaqueLeft + plaqueW
        val plaqueH = (h * 0.255f).coerceIn(96f, 210f)
        val plaqueBottom = plaqueTop + plaqueH
        val plaqueRect = RectF(plaqueLeft, plaqueTop, plaqueRight, plaqueBottom)
        val plaqueRadius = min(w, h) * 0.048f

        val plaqueFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                plaqueLeft, plaqueTop, plaqueRight, plaqueBottom,
                intArrayOf(
                    Color.parseColor("#D4071327"),
                    Color.parseColor("#C20E203F"),
                    Color.parseColor("#D808152B")
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        val plaqueStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, min(w, h) * 0.005f)
        }
        canvas.drawRoundRect(plaqueRect, plaqueRadius, plaqueRadius, plaqueFill)
        canvas.drawRoundRect(plaqueRect, plaqueRadius, plaqueRadius, plaqueStroke)

        // Left & Right 8-point golden floral rosettes on the plaque border midpoints
        val rosetteR = max(7f, min(w, h) * 0.018f)
        drawEightPointRosette(canvas, plaqueRect.left, plaqueRect.centerY(), rosetteR, brightGoldColor)
        drawEightPointRosette(canvas, plaqueRect.right, plaqueRect.centerY(), rosetteR, brightGoldColor)

        // Vocalized Dhikr Text + Subtitle inside plaque
        val innerPadX = max(16f, plaqueW * 0.07f)
        val innerTextW = (plaqueW - innerPadX * 2f).toInt().coerceAtLeast(100)
        val dhikrPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            color = ivoryColor
            textSize = when {
                item.text.length > 80 -> (min(w, h) * 0.042f).coerceIn(15f, 26f)
                item.text.length > 35 -> (min(w, h) * 0.050f).coerceIn(17f, 30f)
                else -> (min(w, h) * 0.064f).coerceIn(21f, 38f)
            }
        }
        val dhikrLayout = buildRtlLayout(item.text, dhikrPaint, innerTextW, maxLines = 2)

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            color = Color.parseColor("#E6FDF8EC")
            textSize = (min(w, h) * 0.036f).coerceIn(13f, 22f)
        }
        val subText = item.title.ifBlank { item.category }
        val subLayout = buildRtlLayout(subText, subPaint, innerTextW, maxLines = 1)

        val totalPlaqueTextH = dhikrLayout.height + 6f + subLayout.height
        val textStartY = plaqueRect.top + max(8f, (plaqueH - totalPlaqueTextH) / 2f)

        canvas.save()
        canvas.translate(plaqueLeft + innerPadX, textStartY)
        dhikrLayout.draw(canvas)
        canvas.translate(0f, dhikrLayout.height + 6f)
        subLayout.draw(canvas)
        canvas.restore()

        // 5. Glowing Circular Counter Ring + 3 Golden Diamonds
        val ringRadius = (min(w, h) * 0.145f).coerceIn(44f, 92f)
        val ringCenterY = plaqueBottom + max(14f, h * 0.038f) + ringRadius
        val ringCenter = PointF(contentCenterX, ringCenterY)

        val ringFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                ringCenter.x, ringCenter.y, ringRadius,
                Color.parseColor("#A80A1934"),
                Color.parseColor("#D8061124"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(ringCenter.x, ringCenter.y, ringRadius, ringFill)

        val ringTrack = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(60, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = max(2f, ringRadius * 0.035f)
        }
        canvas.drawCircle(ringCenter.x, ringCenter.y, ringRadius, ringTrack)

        val progress = TasbeehRepository.computeTasbeehProgress(currentCount, targetCount).coerceIn(0f, 1f)
        val sweep = progress * 360f
        if (sweep > 1f) {
            val arcRect = RectF(
                ringCenter.x - ringRadius,
                ringCenter.y - ringRadius,
                ringCenter.x + ringRadius,
                ringCenter.y + ringRadius
            )
            val arcGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(90, 255, 216, 133)
                style = Paint.Style.STROKE
                strokeWidth = max(6f, ringRadius * 0.14f)
                strokeCap = Paint.Cap.ROUND
            }
            val arcStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = brightGoldColor
                style = Paint.Style.STROKE
                strokeWidth = max(3f, ringRadius * 0.065f)
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawArc(arcRect, -90f, sweep, false, arcGlow)
            canvas.drawArc(arcRect, -90f, sweep, false, arcStroke)

            val tipRad = ((-90f + sweep) * PI / 180.0)
            val tipX = ringCenter.x + (cos(tipRad) * ringRadius).toFloat()
            val tipY = ringCenter.y + (sin(tipRad) * ringRadius).toFloat()
            val tipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFFBF0")
            }
            canvas.drawCircle(tipX, tipY, max(3.5f, ringRadius * 0.07f), tipPaint)
        }

        // Counter number & target label inside ring
        val countPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            color = ivoryColor
            textAlign = Paint.Align.CENTER
            textSize = (ringRadius * (if (currentCount >= 1000) 0.62f else 0.78f)).coerceIn(22f, 56f)
        }
        val modePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            color = if (targetCount != null) Color.parseColor("#DDFDF8EC") else brightGoldColor
            textAlign = Paint.Align.CENTER
            textSize = (ringRadius * 0.24f).coerceIn(12f, 20f)
        }
        canvas.drawText(currentCount.toString(), ringCenter.x, ringCenter.y + countPaint.textSize * 0.16f, countPaint)
        val modeLabel = targetCount?.let { "من $it" } ?: "عداد مفتوح"
        canvas.drawText(modeLabel, ringCenter.x, ringCenter.y + ringRadius * 0.56f, modePaint)

        // 3 Golden Diamonds below ring
        val litDiamonds = TasbeehRepository.computeDiamondLitCount(currentCount, targetCount)
        val diamondY = ringCenter.y + ringRadius + max(12f, h * 0.032f)
        val diamondR = max(5.5f, min(w, h) * 0.015f)
        val diamondGap = diamondR * 3.6f
        for (i in 1..3) {
            val dx = ringCenter.x + (i - 2) * diamondGap
            val dPath = Path().apply {
                moveTo(dx, diamondY - diamondR)
                lineTo(dx + diamondR, diamondY)
                lineTo(dx, diamondY + diamondR)
                lineTo(dx - diamondR, diamondY)
                close()
            }
            val filled = i <= litDiamonds
            val dPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (filled) brightGoldColor else goldColor
                style = if (filled) Paint.Style.FILL else Paint.Style.STROKE
                strokeWidth = 2f
            }
            canvas.drawPath(dPath, dPaint)
        }

        // Outer golden border frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            alpha = 175
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, min(w, h) * 0.005f)
        }
        canvas.drawRoundRect(RectF(2f, 2f, w - 2f, h - 2f), cornerRadius, cornerRadius, framePaint)

        canvas.restore()
        return bitmap
    }

    private fun drawWidgetMisbahaBeads(
        context: Context,
        canvas: Canvas,
        w: Float,
        h: Float,
        beadStyle: BeadStyle,
        currentCount: Int
    ) {
        val beadRes = when (beadStyle) {
            BeadStyle.AMBER -> R.drawable.tasbeeh_bead_amber
            BeadStyle.GALAXY_CYAN -> R.drawable.tasbeeh_bead_galaxy_cyan
            BeadStyle.GALAXY_GOLD -> R.drawable.tasbeeh_bead_galaxy_gold
        }
        val beadBmp = try { BitmapFactory.decodeResource(context.resources, beadRes) } catch (_: Exception) { null } ?: return
        val spacerBmp = try { BitmapFactory.decodeResource(context.resources, R.drawable.tasbeeh_spacer_gold) } catch (_: Exception) { null }
        val tasselBmp = try { BitmapFactory.decodeResource(context.resources, R.drawable.tasbeeh_tassel) } catch (_: Exception) { null }

        val curve = MisbahaCurve(w, h)
        val beadSize = (w * 0.142f).coerceIn(36f, 84f)
        val spacerW = beadSize * 0.34f
        val spacerH = beadSize * 0.25f
        val pitch = beadSize + spacerH * 0.85f
        val angleOffset = if (beadStyle == BeadStyle.AMBER) -90f else 0f

        // 1. Braided crimson-gold cord path
        val cordPath = Path()
        var s = 0f
        var first = true
        while (s <= curve.totalLength) {
            val pt = curve.pointAt(s)
            if (first) {
                cordPath.moveTo(pt.x, pt.y)
                first = false
            } else {
                cordPath.lineTo(pt.x, pt.y)
            }
            s += 8f
        }
        val cordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9E2B25")
            style = Paint.Style.STROKE
            strokeWidth = max(4f, beadSize * 0.11f)
            strokeCap = Paint.Cap.ROUND
        }
        val cordHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#66FFD885")
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, beadSize * 0.04f)
        }
        canvas.drawPath(cordPath, cordPaint)
        canvas.drawPath(cordPath, cordHighlight)

        // 2. Pure golden chalice + silk tassel cropped from tasbeeh_tassel (bottom 50%)
        if (tasselBmp != null) {
            val tasselAnchor = curve.pointAt(curve.totalLength * 0.72f)
            val srcTopY = (tasselBmp.height * 0.504f).roundToInt().coerceIn(0, tasselBmp.height - 1)
            val srcCropH = (tasselBmp.height - srcTopY).coerceAtLeast(1)
            val tasselH = (h * 0.215f).coerceIn(72f, 220f)
            val tasselW = tasselH * (tasselBmp.width.toFloat() / srcCropH.toFloat())
            val srcRect = Rect(0, srcTopY, tasselBmp.width, tasselBmp.height)
            val dstRect = RectF(
                tasselAnchor.x - tasselW / 2f,
                tasselAnchor.y + beadSize * 0.34f,
                tasselAnchor.x + tasselW / 2f,
                tasselAnchor.y + beadSize * 0.34f + tasselH
            )
            canvas.drawBitmap(tasselBmp, srcRect, dstRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        }

        // 3. Draw beads along the J-curve with a subtle pull gap
        val gapStart = curve.totalLength * 0.44f
        val gapWidth = pitch * 0.92f
        val gapEnd = gapStart + gapWidth
        val phaseShift = ((currentCount % 4) * 0.22f) * pitch

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val aspect = beadBmp.width.toFloat() / beadBmp.height.toFloat().coerceAtLeast(1f)
        val drawW = if (aspect >= 1f) beadSize * aspect else beadSize
        val drawH = if (aspect >= 1f) beadSize else beadSize / aspect

        fun drawSingleBead(dist: Float, drawSpacer: Boolean) {
            val pt = curve.pointAt(dist)
            if (drawSpacer && spacerBmp != null) {
                val spDist = dist + beadSize * 0.54f
                if (spDist in 0f..curve.totalLength) {
                    val sp = curve.pointAt(spDist)
                    canvas.save()
                    canvas.rotate(sp.tangentDeg - 90f, sp.x, sp.y)
                    val sRect = RectF(sp.x - spacerW / 2f, sp.y - spacerH / 2f, sp.x + spacerW / 2f, sp.y + spacerH / 2f)
                    canvas.drawBitmap(spacerBmp, null, sRect, paint)
                    canvas.restore()
                }
            }
            canvas.save()
            canvas.rotate(pt.tangentDeg + angleOffset, pt.x, pt.y)
            val bRect = RectF(pt.x - drawW / 2f, pt.y - drawH / 2f, pt.x + drawW / 2f, pt.y + drawH / 2f)
            canvas.drawBitmap(beadBmp, null, bRect, paint)
            canvas.restore()
        }

        val upperCount = ((gapStart + pitch) / pitch).toInt().coerceAtLeast(5)
        for (i in upperCount downTo 1) {
            val d = gapStart - i * pitch + phaseShift * 0.25f
            if (d >= -beadSize && d <= gapStart) {
                drawSingleBead(d, drawSpacer = i > 1)
            }
        }

        val lowerCount = ((curve.totalLength - gapEnd + pitch * 2f) / pitch).toInt().coerceAtLeast(5)
        for (i in 0..lowerCount) {
            val d = gapEnd + i * pitch + phaseShift * 0.25f
            if (d >= gapEnd - pitch * 0.1f && d <= curve.totalLength + beadSize) {
                drawSingleBead(d, drawSpacer = true)
            }
        }

        // Active bead inside gap
        drawSingleBead(gapStart + gapWidth * 0.52f, drawSpacer = false)

        if (!beadBmp.isRecycled) beadBmp.recycle()
        if (spacerBmp != null && !spacerBmp.isRecycled) spacerBmp.recycle()
        if (tasselBmp != null && !tasselBmp.isRecycled) tasselBmp.recycle()
    }

    private fun drawEightPointRosette(canvas: Canvas, cx: Float, cy: Float, rOuter: Float, color: Int) {
        val rInner = rOuter * 0.44f
        val star = Path()
        for (i in 0 until 16) {
            val angle = (i * PI / 8.0) - PI / 2.0
            val r = if (i % 2 == 0) rOuter else rInner
            val px = cx + (cos(angle) * r).toFloat()
            val py = cy + (sin(angle) * r).toFloat()
            if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
        }
        star.close()
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = max(1.4f, rOuter * 0.16f)
        }
        canvas.drawPath(star, p)
        val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, max(1.8f, rOuter * 0.24f), dot)
    }

    private fun drawBitmapCenterCrop(canvas: Canvas, src: Bitmap, dstW: Int, dstH: Int) {
        val srcW = src.width.toFloat().coerceAtLeast(1f)
        val srcH = src.height.toFloat().coerceAtLeast(1f)
        val scale = max(dstW / srcW, dstH / srcH)
        val scaledW = srcW * scale
        val scaledH = srcH * scale
        val left = (dstW - scaledW) / 2f
        val top = (dstH - scaledH) / 2f
        val dstRect = RectF(left, top, left + scaledW, top + scaledH)
        canvas.drawBitmap(src, null, dstRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }

    private fun buildRtlLayout(
        text: String,
        paint: TextPaint,
        widthPx: Int,
        maxLines: Int
    ): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, widthPx.coerceAtLeast(60))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(0f, 1.18f)
            .setIncludePad(false)
            .setMaxLines(maxLines)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()
    }
}
