package com.droidedr.ui

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    private var vpnActive by mutableStateOf(false)

    private val vpnLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            startVpnService()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EDRDashboard(
                vpnActive = vpnActive,
                onToggleVpn = { toggleVpn() }
            )
        }
    }

    private fun toggleVpn() {
        if (vpnActive) {
            stopService(Intent(this,
                Class.forName("com.droidedr.service.EDRVpnService")))
            vpnActive = false
        } else {
            val intent = VpnService.prepare(this)
            if (intent != null) vpnLauncher.launch(intent)
            else startVpnService()
        }
    }

    private fun startVpnService() {
        startForegroundService(Intent(this,
            Class.forName("com.droidedr.service.EDRVpnService")))
        vpnActive = true
    }
}

@Composable
fun EDRDashboard(vpnActive: Boolean, onToggleVpn: () -> Unit) {
    val bg      = Color(0xFF07090A)
    val surface = Color(0xFF0D1117)
    val accent  = Color(0xFF00FFC8)
    val danger  = Color(0xFFF43F5E)
    val warn    = Color(0xFFF59E0B)
    val ok      = Color(0xFF22C55E)
    val dim     = Color(0xFF4A6075)
    val text    = Color(0xFFCDD9E5)
    val mono    = FontFamily.Monospace

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(surface)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        if (vpnActive) ok else dim,
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "DROID·EDR",
                fontFamily = mono,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = accent,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.width(6.dp))
            Text("v2.0", fontFamily = mono, fontSize = 10.sp, color = dim)
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onToggleVpn,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (vpnActive) ok.copy(alpha = 0.15f) else accent.copy(alpha = 0.15f),
                    contentColor   = if (vpnActive) ok else accent
                )
            ) {
                Text(
                    if (vpnActive) "● VPN ON" else "○ VPN OFF",
                    fontFamily = mono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Status cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(
                Triple("STATUS",  if (vpnActive) "ACTIVE" else "IDLE",   if (vpnActive) ok else dim),
                Triple("RULES",   "27",      accent),
                Triple("CVEs",    "13",      warn),
            ).forEach { (label, value, color) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(surface, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(label, fontSize = 9.sp, fontFamily = mono, color = dim, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(value, fontSize = 22.sp, fontFamily = mono, color = color, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Threat indicators
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "DETECTION COVERAGE",
                fontSize = 10.sp,
                fontFamily = mono,
                color = dim,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            listOf(
                "C2 · Tor Exit · DGA · Beacon · Port Anomaly" to accent,
                "DNS Tunnel · DoH Abuse · Sinkhole · Geo-Flag" to accent,
                "LotL · Trusted Process Anomaly · Unknown UID" to warn,
                "Remote Access · VNC · ADB · SSH Tunnel" to danger,
                "MIC/CAM/LOC Collection · Accessibility Abuse" to danger,
                "Lateral Movement · LAN Scan · NFC/BT" to warn,
                "CVE Exploits 2021–2026 · Sideload · WebView" to warn,
                "7-Day Baseline · Exfil Threshold · Perm Combo" to ok,
            ).forEach { (label, color) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(surface, androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(color, androidx.compose.foundation.shape.CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(label, fontSize = 11.sp, fontFamily = mono, color = text)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            "ALL PROCESSING LOCAL · NO DATA LEAVES DEVICE",
            fontSize = 9.sp,
            fontFamily = mono,
            color = dim,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
