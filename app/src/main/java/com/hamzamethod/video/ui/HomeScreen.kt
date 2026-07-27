package com.hamzamethod.video.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamzamethod.video.engine.FFmpegEngine
import com.hamzamethod.video.engine.ProcessingStatus
import com.hamzamethod.video.model.VideoMetadata
import com.hamzamethod.video.model.VideoProbe
import com.hamzamethod.video.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun HomeScreen(onNavigateToSettings: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ffmpegEngine = remember { FFmpegEngine(context) }
    val progressState by ffmpegEngine.progress.collectAsState()
    
    var selectedVideo by remember { mutableStateOf<VideoMetadata?>(null) }
    var crfValue by remember { mutableStateOf(18f) }
    var useHardwareAccel by remember { mutableStateOf(true) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val meta = VideoProbe.extractMetadata(context, it)
                selectedVideo = meta
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("HAMZA METHOD", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                Text("Pro Video Encoding Studio", fontSize = 14.sp, color = TextSecondary)
            }
            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier.background(SteelSlate, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Video Import Dropzone / Button
        if (selectedVideo == null) {
            Card(
                onClick = { videoPickerLauncher.launch("video/*") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(2.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Import Video From Gallery", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Text("Supports 4K, HDR, 60FPS H.264 & HEVC clips", fontSize = 13.sp, color = TextSecondary)
                }
            }
        } else {
            // Video Information Display
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedVideo!!.fileName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        TextButton(onClick = { videoPickerLauncher.launch("video/*") }) {
                            Text("Change Video", color = ElectricCyan)
                        }
                    }
                    Divider(color = SteelSlate, modifier = Modifier.padding(vertical = 12.dp))
                    
                    // Metadata Grid
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetadataBadge("Resolution", selectedVideo!!.resolutionFormatted)
                        MetadataBadge("Frame Rate", "${selectedVideo!!.fps} FPS")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetadataBadge("Bitrate", "${selectedVideo!!.bitrateKbps} kbps")
                        MetadataBadge("Codec", selectedVideo!!.videoCodec)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // One-Click "Hamza Method" Processing Action
            Button(
                onClick = {
                    val tempOut = File(context.cacheDir, "hamza_out_${System.currentTimeMillis()}.mp4")
                    ffmpegEngine.startHamzaMethodProcessing(
                        inputPath = selectedVideo!!.uri.toString(),
                        outputFile = tempOut,
                        metadata = selectedVideo!!,
                        crf = crfValue.toInt(),
                        useHardwareAccel = useHardwareAccel
                    )
                },
                enabled = progressState.status != ProcessingStatus.PROCESSING,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.AutoFixHigh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("APPLY HAMZA METHOD (H.264 + AAC)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            // Real-time Progress Bar & ETA
            if (progressState.status != ProcessingStatus.IDLE) {
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SteelSlate),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = when(progressState.status) {
                                    ProcessingStatus.PROCESSING -> "Processing... (${progressState.progressPercent}%)"
                                    ProcessingStatus.COMPLETED -> "Processing Completed!"
                                    ProcessingStatus.ERROR -> "Error Occurred"
                                    else -> ""
                                },
                                fontWeight = FontWeight.Bold,
                                color = if (progressState.status == ProcessingStatus.COMPLETED) AccentSuccess else Color.White
                            )
                            if (progressState.status == ProcessingStatus.PROCESSING) {
                                Text("ETA: ${progressState.etaSeconds}s (${progressState.speed}x)", color = ElectricCyan)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = progressState.progressPercent / 100f,
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = ElectricCyan,
                            trackColor = DeepObsidian
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = progressState.logMessages.lastOrNull() ?: "Initializing FFmpeg...",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetadataBadge(label: String, value: String) {
    Column {
        Text(label, fontSize = 11.sp, color = TextSecondary)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.White)
    }
}