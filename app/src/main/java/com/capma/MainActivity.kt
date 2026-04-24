package com.capma

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.capma.data.DetectionResult
import com.capma.data.DetectionSeverity
import com.capma.processor.SignalProcessor
import com.capma.ui.CapmaViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔥 Ask VPN permission
        val intent = VpnService.prepare(this)
        if (intent != null) {
            startActivityForResult(intent, 100)
        } else {
            startVpn()
        }

        setContent {
            MaterialTheme {
                val vm: CapmaViewModel = viewModel()

                // connect processor
                remember { SignalProcessor(vm, this@MainActivity) }

                val results by vm.results.collectAsState()

                Surface(modifier = Modifier.fillMaxSize()) {
                    ResultList(results.values.toList())
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == 100 && resultCode == RESULT_OK) {
            startVpn()
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun startVpn() {
        val intent = Intent(this, com.capma.vpn.CapmaVpnService::class.java)
        startService(intent)
    }
}

@Composable
fun ResultList(results: List<DetectionResult>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(results) { result ->
            ResultCard(result)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun ResultCard(result: DetectionResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(text = result.packageName, style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = "Severity: ${result.severity}")
            Text(text = "Score: ${result.score}")

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = result.explanation)

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = when (result.severity) {
                    DetectionSeverity.NORMAL -> "Status: Normal"
                    DetectionSeverity.SUSPICIOUS -> "Status: Suspicious"
                    DetectionSeverity.TRACKING -> "Status: Tracking"
                }
            )
        }
    }
}