package com.example.data

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.R
import com.example.model.AppEntry
import com.example.model.AppEntryAnimStyle
import com.example.model.BuiltInAppId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

class InstalledAppsRepository(private val context: Context) {

    private val defaultPaletteRotation = listOf(
        "pink", "green", "carbon", "crimson", "blue", "indigo", "cyan", "amber", "teal"
    )

    suspend fun loadAllApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val selfPackage = context.packageName
        val systemApps = resolved
            .filter { it.activityInfo.packageName != selfPackage }
            .distinctBy { it.activityInfo.packageName }
            .mapIndexed { idx, info ->
                val pkg = info.activityInfo.packageName
                val appInfo = info.activityInfo.applicationInfo
                val isDetectedGame = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    appInfo.category == ApplicationInfo.CATEGORY_GAME) ||
                    @Suppress("DEPRECATION")
                    ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0)
                val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrBlank() } ?: pkg
                val rawDrawable = try { info.loadIcon(pm) } catch (_: Exception) { null }
                val icon = rawDrawable?.let { runCatching { drawableToImageBitmap(it) }.getOrNull() }
                val whiteIcon = rawDrawable?.let { runCatching { drawableToWhiteMetroBitmap(it) }.getOrNull() }
                AppEntry(
                    packageName = pkg,
                    label = label,
                    isBuiltIn = false,
                    iconBitmap = icon,
                    whiteIconBitmap = whiteIcon,
                    defaultPaletteId = if (isDetectedGame) "games" else inferPaletteForPackage(pkg, idx),
                    isGame = isDetectedGame
                )
            }

        val builtIns = BuiltInAppId.entries.map { builtIn ->
            AppEntry(
                packageName = builtIn.packageId,
                label = builtIn.title,
                isBuiltIn = true,
                builtInId = builtIn,
                iconBitmap = null,
                defaultPaletteId = builtIn.defaultPaletteId,
                subtitle = builtIn.subtitle
            )
        }

        val collator = Collator.getInstance(Locale("pt", "BR")).apply {
            strength = Collator.PRIMARY
        }

        (builtIns + systemApps).sortedWith { a, b ->
            collator.compare(a.label, b.label)
        }
    }

    fun launchInstalledApp(
        packageName: String,
        animStyle: AppEntryAnimStyle = AppEntryAnimStyle.TURNSTILE
    ): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val animOptions = when (animStyle) {
                AppEntryAnimStyle.NORMAL -> null
                AppEntryAnimStyle.TURNSTILE -> ActivityOptions.makeCustomAnimation(
                    context,
                    R.anim.wp_app_enter,
                    R.anim.wp_home_exit
                ).toBundle()
                AppEntryAnimStyle.CARD_ZOOM,
                AppEntryAnimStyle.TILE_SPOTLIGHT,
                AppEntryAnimStyle.DOMINO_CASCADE -> ActivityOptions.makeCustomAnimation(
                    context,
                    R.anim.zoom_app_enter,
                    R.anim.zoom_home_exit
                ).toBundle()
                AppEntryAnimStyle.SLIDE_HORIZONTAL -> ActivityOptions.makeCustomAnimation(
                    context,
                    R.anim.slide_app_enter,
                    R.anim.slide_home_exit
                ).toBundle()
            }
            if (animOptions != null) {
                context.startActivity(intent, animOptions)
            } else {
                context.startActivity(intent)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openAppInfo(packageName: String): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun uninstallApp(packageName: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun inferPaletteForPackage(pkg: String, index: Int): String {
        val lower = pkg.lowercase()
        return when {
            lower.contains("instagram") -> "pink"
            lower.contains("whatsapp") || lower.contains("phone") || lower.contains("dialer") -> "green"
            lower.contains("youtube") || lower.contains("music") || lower.contains("netflix") -> "crimson"
            lower.contains("twitter") || lower.contains("x.") || lower.contains("camera") -> "carbon"
            lower.contains("facebook") || lower.contains("chrome") || lower.contains("browser") || lower.contains("messaging") -> "blue"
            lower.contains("gmail") || lower.contains("mail") -> "amber"
            lower.contains("maps") || lower.contains("contacts") -> "teal"
            else -> defaultPaletteRotation[index % defaultPaletteRotation.size]
        }
    }

    private fun drawableToImageBitmap(drawable: Drawable): ImageBitmap {
        val size = 128
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    private fun drawableToWhiteMetroBitmap(drawable: Drawable): ImageBitmap {
        val size = 128
        val srcBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(srcBitmap)
        val targetDrawable: Drawable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
            drawable.foreground ?: drawable
        } else {
            drawable
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable && drawable.foreground != null) {
            // AdaptiveIconDrawable foregrounds have 18dp safe inset on each side (108dp total, 72dp safe zone)
            val pad = -(size * 0.22f).toInt()
            targetDrawable.setBounds(pad, pad, size - pad, size - pad)
        } else {
            targetDrawable.setBounds(0, 0, size, size)
        }
        targetDrawable.draw(canvas)

        val pixels = IntArray(size * size)
        srcBitmap.getPixels(pixels, 0, size, 0, 0, size, size)

        var minLum = 1f
        var maxLum = 0f
        var borderLumSum = 0f
        var borderOpaqueCount = 0
        var opaqueCount = 0

        for (y in 0 until size) {
            for (x in 0 until size) {
                val p = pixels[y * size + x]
                val a = (p ushr 24) and 0xFF
                if (a > 36) {
                    opaqueCount++
                    val r = ((p ushr 16) and 0xFF) / 255f
                    val g = ((p ushr 8) and 0xFF) / 255f
                    val b = (p and 0xFF) / 255f
                    val lum = 0.299f * r + 0.587f * g + 0.114f * b
                    if (lum < minLum) minLum = lum
                    if (lum > maxLum) maxLum = lum
                    if (x < 10 || x >= size - 10 || y < 10 || y >= size - 10) {
                        borderOpaqueCount++
                        borderLumSum += lum
                    }
                }
            }
        }

        val hasOpaqueFullBleedBorder = borderOpaqueCount > (size * 2)
        val borderAvgLum = if (borderOpaqueCount > 0) borderLumSum / borderOpaqueCount else 0f
        val contrastRange = (maxLum - minLum).coerceAtLeast(0.01f)
        val isMultiTone = opaqueCount > 0 && contrastRange > 0.28f

        val outPixels = IntArray(size * size)
        for (i in pixels.indices) {
            val p = pixels[i]
            val a = (p ushr 24) and 0xFF
            if (a <= 12) {
                outPixels[i] = 0
            } else if (hasOpaqueFullBleedBorder && isMultiTone) {
                // Full-bleed icon (e.g. white circle background with colored/dark symbol inside):
                // fade the background color matching the border and render the contrasting inner glyph pure white.
                val r = ((p ushr 16) and 0xFF) / 255f
                val g = ((p ushr 8) and 0xFF) / 255f
                val b = (p and 0xFF) / 255f
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                val diffFromBorder = kotlin.math.abs(lum - borderAvgLum) / contrastRange
                val newAlpha = ((diffFromBorder.coerceIn(0f, 1f) * 255f) * (a / 255f)).toInt().coerceIn(0, 255)
                outPixels[i] = (newAlpha shl 24) or 0x00FFFFFF
            } else if (isMultiTone) {
                // Shaped icon with inner highlights (e.g. YouTube white play button in red box):
                // keep highlights crisp pure white and mid-tones soft translucent white.
                val r = ((p ushr 16) and 0xFF) / 255f
                val g = ((p ushr 8) and 0xFF) / 255f
                val b = (p and 0xFF) / 255f
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                val norm = ((lum - minLum) / contrastRange).coerceIn(0f, 1f)
                val toneAlpha = if (borderAvgLum > 0.72f && borderOpaqueCount > 120) {
                    1f - norm * 0.72f
                } else {
                    0.34f + norm * 0.66f
                }
                val newAlpha = (a * toneAlpha).toInt().coerceIn(0, 255)
                outPixels[i] = (newAlpha shl 24) or 0x00FFFFFF
            } else {
                // Flat glyph: pure white silhouette preserving alpha anti-aliasing
                outPixels[i] = (a shl 24) or 0x00FFFFFF
            }
        }

        val outBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        outBitmap.setPixels(outPixels, 0, size, 0, 0, size, size)
        return outBitmap.asImageBitmap()
    }
}
