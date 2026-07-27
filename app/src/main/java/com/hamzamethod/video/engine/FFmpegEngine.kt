package com.hamzamethod.video.engine

import android.content.Context
import android.util.Log
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegSession
import com.arthenica.ffmpegkit.ReturnCode
import com.hamzamethod.video.model.VideoMetadata
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

data class ProcessingProgress(
    val status: ProcessingStatus = ProcessingStatus.IDLE,
    val progressPercent: Int = 0,
    val currentFrame: Int = 0,
    val totalFrames: Int = 1,
    val speed: Float = 0f,
    val etaSeconds: Int = 0,
    val currentBitrate: String = "0 kbps",
    val logMessages: List<String> = emptyList(),
    val outputPath: String? = null,
    val error: String? = null
)

enum class ProcessingStatus { IDLE, PROCESSING, COMPLETED, ERROR }

class FFmpegEngine(private val context: Context) {

    private val _progress = MutableStateFlow(ProcessingProgress())
    val progress: StateFlow<ProcessingProgress> = _progress
    private var activeSession: FFmpegSession? = null

    fun startHamzaMethodProcessing(
        inputPath: String,
        outputFile: File,
        metadata: VideoMetadata,
        crf: Int = 18,
        useHardwareAccel: Boolean = true
    ) {
        val totalFrames = ((metadata.durationMillis / 1000.0) * metadata.fps).toInt().coerceAtLeast(1)
        val startTime = System.currentTimeMillis()
        
        // Build FFmpeg command for H.264 + AAC MP4 export
        val cmdBuilder = java.lang.StringBuilder()
        cmdBuilder.append("-y -i "$inputPath" ")
        
        if (useHardwareAccel) {
            cmdBuilder.append("-c:v h264_mediacodec -b:v ${metadata.bitrateKbps * 0.55}k ")
        } else {
            cmdBuilder.append("-c:v libx264 -preset veryslow -crf $crf ")
        }
        
        // Preserve resolution & fps, set pixel format
        cmdBuilder.append("-r ${metadata.fps} -pix_fmt yuv420p ")
        cmdBuilder.append("-c:a aac -b:a 320k ")
        cmdBuilder.append(""com.hamzamethod.video.storage.MediaStoreSaver.kt"") // will substitute actual file path
        
        val command = "-y -i "$inputPath" -c:v libx264 -preset veryslow -crf $crf -r ${metadata.fps} -pix_fmt yuv420p -c:a aac -b:a 320k "${outputFile.absolutePath}""
        
        _progress.value = ProcessingProgress(
            status = ProcessingStatus.PROCESSING,
            totalFrames = totalFrames,
            logMessages = listOf("Starting Hamza Method Pro Engine...", "Command: $command")
        )

        activeSession = FFmpegKit.executeAsync(command, { session ->
            val returnCode = session.returnCode
            if (ReturnCode.isSuccess(returnCode)) {
                _progress.value = _progress.value.copy(
                    status = ProcessingStatus.COMPLETED,
                    progressPercent = 100,
                    outputPath = outputFile.absolutePath,
                    logMessages = _progress.value.logMessages + "SUCCESS: Video processed and saved to Hamza Method directory!"
                )
            } else {
                _progress.value = _progress.value.copy(
                    status = ProcessingStatus.ERROR,
                    error = session.failStackTrace ?: "FFmpeg encoding failed with code $returnCode",
                    logMessages = _progress.value.logMessages + "ERROR: ${session.failStackTrace}"
                )
            }
        }, { log ->
            val message = log.message ?: return@executeAsync
            parseFFmpegLog(message, totalFrames, startTime)
        }, { /* Statistics callback handled via log parsing for compatibility */ })
    }

    private fun parseFFmpegLog(message: String, totalFrames: Int, startTime: Long) {
        val currentLogs = _progress.value.logMessages.takeLast(20) + message
        
        // Example FFmpeg output: "frame= 1240 fps= 48 q=22.0 size= 14200kB time=00:00:20.66 bitrate=5630.2kbits/s speed=4.12x"
        if (message.contains("frame=")) {
            try {
                val frameMatch = "frame=\\s*(\\d+)".toRegex().find(message)
                val speedMatch = "speed=\\s*([0-9.]+)x".toRegex().find(message)
                val bitrateMatch = "bitrate=\\s*([0-9.]+kbits/s)".toRegex().find(message)
                
                val currentFrame = frameMatch?.groupValues?.get(1)?.toIntOrNull() ?: _progress.value.currentFrame
                val speed = speedMatch?.groupValues?.get(1)?.toFloatOrNull() ?: 1.0f
                val bitrate = bitrateMatch?.groupValues?.get(1) ?: _progress.value.currentBitrate
                
                val percent = ((currentFrame.toFloat() / totalFrames) * 100).toInt().coerceIn(0, 99)
                val elapsedSec = (System.currentTimeMillis() - startTime) / 1000f
                val eta = if (percent > 0) ((elapsedSec / percent) * (100 - percent)).toInt() else 0
                
                _progress.value = _progress.value.copy(
                    progressPercent = percent,
                    currentFrame = currentFrame,
                    speed = speed,
                    etaSeconds = eta,
                    currentBitrate = bitrate,
                    logMessages = currentLogs
                )
            } catch (e: Exception) {
                Log.w("FFmpegEngine", "Log parse skip: $message")
            }
        } else {
            _progress.value = _progress.value.copy(logMessages = currentLogs)
        }
    }

    fun cancelProcessing() {
        activeSession?.cancel()
        _progress.value = _progress.value.copy(status = ProcessingStatus.IDLE)
    }
}