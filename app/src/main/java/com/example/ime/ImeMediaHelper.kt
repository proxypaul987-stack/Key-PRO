package com.example.ime

import android.content.ClipDescription
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import com.example.data.emoji.EmojiCatalog
import com.example.data.sticker.BuiltInSticker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object ImeMediaHelper {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    private fun mediaCacheDir(context: Context): File {
        return File(context.cacheDir, "ime_media").apply {
            if (!exists()) mkdirs()
        }
    }

    fun isMimeSupported(editorInfo: EditorInfo?, mimeType: String): Boolean {
        if (editorInfo == null) return false
        val mimes = EditorInfoCompat.getContentMimeTypes(editorInfo)
        return mimes.any { ClipDescription.compareMimeTypes(it, mimeType) }
    }

    fun commitUri(
        context: Context,
        inputConnection: InputConnection?,
        editorInfo: EditorInfo?,
        uri: Uri,
        mimeType: String,
        description: String
    ): Boolean {
        if (inputConnection == null || editorInfo == null) return false
        if (!isMimeSupported(editorInfo, mimeType)) return false
        val info = InputContentInfoCompat(
            uri,
            ClipDescription(description, arrayOf(mimeType)),
            null
        )
        var flags = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            flags = flags or InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
        }
        return runCatching {
            InputConnectionCompat.commitContent(inputConnection, editorInfo, info, flags, null)
        }.getOrDefault(false)
    }

    suspend fun downloadToContentUri(
        context: Context,
        url: String,
        fileName: String
    ): Uri? = withContext(Dispatchers.IO) {
        val target = File(mediaCacheDir(context), fileName)
        if (target.exists() && target.length() > 0L) {
            return@withContext uriForFile(context, target)
        }
        runCatching {
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val body = resp.body ?: return@runCatching null
                FileOutputStream(target).use { out ->
                    body.byteStream().copyTo(out)
                }
                uriForFile(context, target)
            }
        }.getOrNull()
    }

    /**
     * Resolves an Emoji Kitchen mashup from official gstatic URLs first, and if offline or
     * unavailable for a custom pair, renders a crisp high-res on-device mashup sticker PNG.
     */
    suspend fun resolveOrRenderKitchenUri(
        context: Context,
        leftEmoji: String,
        rightEmoji: String
    ): Pair<Uri, String>? = withContext(Dispatchers.IO) {
        val safeKey = "kitchen_${leftEmoji.hashCode()}_${rightEmoji.hashCode()}.png"
        val cached = File(mediaCacheDir(context), safeKey)
        if (cached.exists() && cached.length() > 0L) {
            return@withContext uriForFile(context, cached) to "image/png"
        }

        val candidates = EmojiCatalog.buildCandidateKitchenUrls(leftEmoji, rightEmoji)
        for (url in candidates) {
            val downloaded = downloadToContentUri(context, url, safeKey)
            if (downloaded != null) {
                return@withContext downloaded to "image/png"
            }
        }

        // Offline / custom pair fallback: crisp local canvas mashup PNG
        val bmp = Bitmap.createBitmap(384, 384, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 384f, 384f,
                intArrayOf(Color.parseColor("#3306B6D4"), Color.parseColor("#33F59E0B")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(192f, 192f, 176f, glowPaint)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor("#8838BDF8")
        }
        canvas.drawCircle(192f, 192f, 170f, ringPaint)

        val mainEmojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 200f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(leftEmoji, 165f, 250f, mainEmojiPaint)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EE0F172A")
        }
        canvas.drawCircle(284f, 276f, 72f, badgePaint)

        val subEmojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 96f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(rightEmoji, 284f, 310f, subEmojiPaint)

        FileOutputStream(cached).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bmp.recycle()
        uriForFile(context, cached) to "image/png"
    }

    suspend fun renderBuiltInStickerUri(
        context: Context,
        sticker: BuiltInSticker
    ): Uri? = withContext(Dispatchers.IO) {
        val file = File(mediaCacheDir(context), "sticker_${sticker.id}.png")
        if (file.exists() && file.length() > 0L) {
            return@withContext uriForFile(context, file)
        }
        val bmp = Bitmap.createBitmap(420, 420, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 420f, 420f,
                sticker.bgStartHex.toInt(),
                sticker.bgEndHex.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        val rect = RectF(18f, 18f, 402f, 402f)
        canvas.drawRoundRect(rect, 72f, 72f, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.argb(90, 255, 255, 255)
        }
        canvas.drawRoundRect(rect, 72f, 72f, borderPaint)

        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 154f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(sticker.emoji, 210f, 200f, emojiPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sticker.textColorHex.toInt()
            textSize = 58f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(sticker.text, 210f, 326f, textPaint)

        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bmp.recycle()
        uriForFile(context, file)
    }

    fun uriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
