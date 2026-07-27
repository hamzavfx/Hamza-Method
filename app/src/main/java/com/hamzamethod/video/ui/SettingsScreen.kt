package com.hamzamethod.video.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamzamethod.video.ui.theme.*

@Composable
fun SettingsScreen(onNavigateBack: () -> Unit) {
    var crfValue by remember { mutableStateOf(18f) }
    var hardwareAccel by remember { mutableStateOf(true) }
    var audioBitrate by remember { mutableStateOf("320 kbps") }
    var preserveRes by remember { mutableStateOf(true) }
    var preserveFps by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Hamza Method Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Output Quality (CRF)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Hamza Method Preset (CRF)", fontWeight = FontWeight.Bold, color = Color.White)
                    Text("CRF ${crfValue.toInt()}", color = ElectricCyan, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = when {
                        crfValue <= 17 -> "Ultra Clean (Lossless Master Quality)"
                        crfValue <= 20 -> "Hamza Recommended (Optimal Quality/Size Ratio)"
                        else -> "Fast Share (Compressed for Web/Social)"
                    },
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = crfValue,
                    onValueChange = { crfValue = it },
                    valueRange = 16f..26f,
                    steps = 9,
                    colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hardware Acceleration
        SettingToggleCard(
            title = "GPU Hardware Acceleration",
            subtitle = "Use MediaCodec (h264_mediacodec) for 4x faster processing",
            checked = hardwareAccel,
            onCheckedChange = { hardwareAccel = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Preserve Resolution
        SettingToggleCard(
            title = "Preserve Original Resolution",
            subtitle = "Maintain exact input width and height (e.g., 4K UHD)",
            checked = preserveRes,
            onCheckedChange = { preserveRes = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Output Folder Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Output Storage Location", fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "All processed clips are saved automatically into the dedicated \"Hamza Method\" folder inside your device Gallery / Movies directory.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun SettingToggleCard(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitle, fontSize = 12.sp, color = TextSecondary)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan, checkedTrackColor = SteelSlate)
            )
        }
    }
}