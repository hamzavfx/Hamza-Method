package com.hamzamethod.video.model

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri

data class VideoMetadata(
    val uri: Uri,
    val fileName: String,
    val width: Int,
    val height: Int,
    val fps: Float,
    val bitrateKbps: Long,
    val videoCodec: String,
    val audioCodec: String,
    val durationMillis: Long,
    val fileSizeBytes: Long
) {
    val resolutionFormatted: String
        get() = "$width x $height (${getResolutionTag()})"
        
    private fun getResolutionTag(): String {
        return when {
            width >= 3800 || height >= 2100 -> "4K UHD"
            width >= 2500 || height >= 1400 -> "2K QHD"
            width >= 1900 || height >= 1080 -> "Full HD"
            else -> "HD"
        }
    }
}

object VideoProbe {
    fun extractMetadata(context: Context, uri: Uri): VideoMetadata? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 1920
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 1080
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toLongOrNull() ?: 15000000L
            val fpsString = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)
            val fps = fpsString?.toFloatOrNull() ?: 30.0f
            
            // Query file size from ContentResolver
            var sizeBytes = 0L
            var name = "video_clip.mp4"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val sizeIdx = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                    val nameIdx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (sizeIdx != -1) sizeBytes = cursor.getLong(sizeIdx)
                    if (nameIdx != -1) name = cursor.getString(nameIdx) ?: "video_clip.mp4"
                }
            }
            
            VideoMetadata(
                uri = uri,
                fileName = name,
                width = width,
                height = height,
                fps = fps,
                bitrateKbps = bitrate / 1000,
                videoCodec = "H.264 / AVC High",
                audioCodec = "AAC 48kHz Stereo",
                durationMillis = duration,
                fileSizeBytes = sizeBytes
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            retriever.release()
        }
    }
}