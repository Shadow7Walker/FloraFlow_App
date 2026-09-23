package com.floraflow.app.data.network

import android.util.Log
import com.floraflow.app.data.model.DeviceCommand
import com.floraflow.app.data.model.SoilTelemetry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

class FloraWebSocketClient(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .connectTimeout(5, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var isExplicitlyDisconnected = false
    private var reconnectJob: Job? = null

    private val _telemetry = MutableStateFlow(SoilTelemetry())
    val telemetry: StateFlow<SoilTelemetry> = _telemetry.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _connectionUrl = MutableStateFlow("192.168.4.1")
    val connectionUrl: StateFlow<String> = _connectionUrl.asStateFlow()

    fun connect(ipAddress: String = "192.168.4.1") {
        disconnect(isUserExplicit = false)
        isExplicitlyDisconnected = false
        _connectionUrl.value = ipAddress

        val request = Request.Builder()
            .url("ws://$ipAddress/ws")
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d("FloraWS", "Connected to ESP32 at $ipAddress")
                _isConnected.value = true
                reconnectJob?.cancel()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val parsed = json.decodeFromString<SoilTelemetry>(text)
                    _telemetry.value = parsed
                } catch (e: Exception) {
                    Log.e("FloraWS", "Error parsing incoming JSON: ${e.message}")
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d("FloraWS", "Disconnected: $reason")
                _isConnected.value = false
                _telemetry.value = SoilTelemetry()
                if (!isExplicitlyDisconnected) {
                    scheduleReconnect(ipAddress)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w("FloraWS", "Connection failed: ${t.message}")
                _isConnected.value = false
                _telemetry.value = SoilTelemetry()
                if (!isExplicitlyDisconnected) {
                    scheduleReconnect(ipAddress)
                }
            }
        })
    }

    private fun scheduleReconnect(ipAddress: String) {
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(5000)
            if (!isExplicitlyDisconnected && !_isConnected.value) {
                Log.d("FloraWS", "Attempting auto-reconnect to ESP32 at $ipAddress...")
                connect(ipAddress)
            }
        }
    }

    fun disconnect(isUserExplicit: Boolean = true) {
        if (isUserExplicit) {
            isExplicitlyDisconnected = true
        }
        reconnectJob?.cancel()
        webSocket?.close(1000, "Disconnect requested")
        webSocket = null
        _isConnected.value = false
        _telemetry.value = SoilTelemetry()
    }

    fun sendCommand(command: DeviceCommand) {
        scope.launch {
            val payload = json.encodeToString(command)
            webSocket?.send(payload)
        }
    }

    fun updateTelemetryManually(newTelemetry: SoilTelemetry) {
        _telemetry.value = newTelemetry
    }
}
