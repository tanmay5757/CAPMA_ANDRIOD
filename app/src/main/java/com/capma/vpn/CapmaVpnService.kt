package com.capma.vpn

import android.net.VpnService
import android.os.ParcelFileDescriptor
import com.capma.bus.CapmaRuntimeBus
import com.capma.data.NetworkEvent
import kotlinx.coroutines.*
import java.io.FileInputStream
import java.nio.ByteBuffer
import kotlin.random.Random

class CapmaVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val apps = listOf(
        "com.instagram.android",
        "com.whatsapp",
        "com.google.android.youtube",
        "com.facebook.katana"
    )

    private val ips = listOf(
        "142.250.183.14",
        "157.240.20.35",
        "172.217.160.78",
        "31.13.71.36"
    )

    override fun onCreate() {
        super.onCreate()
        startVpn()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        vpnInterface?.close()
    }

    private fun startVpn() {
        val builder = Builder()
            .setSession("CAPMA VPN")
            .addAddress("10.0.0.2", 32)
            .addRoute("0.0.0.0", 0)

        vpnInterface = builder.establish()

        vpnInterface?.fileDescriptor?.let { fd ->
            scope.launch {
                readPackets(FileInputStream(fd))
            }
        }
    }

    private fun readPackets(input: FileInputStream) {
        val buffer = ByteBuffer.allocate(32767)

        while (true) {
            try {
                val length = input.read(buffer.array())
                if (length > 0) {

                    val app = apps.random()
                    val ip = ips.random()

                    val behaviorType = Random.nextInt(0, 3)

                    when (behaviorType) {

                        // 🔹 NORMAL (foreground-like burst)
                        0 -> {
                            repeat(Random.nextInt(2, 5)) {
                                emitEvent(app, ip)
                            }
                            Thread.sleep(Random.nextLong(300, 800))
                        }

                        // 🔸 SUSPICIOUS (background moderate)
                        1 -> {
                            repeat(Random.nextInt(1, 3)) {
                                emitEvent(app, ip)
                            }
                            Thread.sleep(Random.nextLong(800, 1500))
                        }

                        // 🔴 TRACKING (periodic background)
                        2 -> {
                            emitEvent(app, ip)
                            Thread.sleep(200) // consistent interval → periodic
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun emitEvent(app: String, ip: String) {
        val event = NetworkEvent(
            uid = Random.nextInt(1000, 2000),
            packageName = app,
            destIp = ip,
            destDomain = null,
            timestamp = System.currentTimeMillis()
        )
        CapmaRuntimeBus.emit(event)
    }
}