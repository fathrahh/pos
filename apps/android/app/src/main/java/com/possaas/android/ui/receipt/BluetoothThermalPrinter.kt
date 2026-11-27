package com.possaas.android.ui.receipt

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

data class PairedBluetoothDevice(
    val name: String,
    val address: String
)

object BluetoothThermalPrinter {

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            emptyArray()
        }
    }

    fun hasPermission(context: Context): Boolean {
        return requiredPermissions().all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun getAdapter(context: Context): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    fun isBluetoothEnabled(context: Context): Boolean {
        return getAdapter(context)?.isEnabled == true
    }

    @SuppressLint("MissingPermission")
    fun getPairedDevices(context: Context): Result<List<PairedBluetoothDevice>> {
        if (!hasPermission(context)) {
            return Result.failure(SecurityException("Izin Bluetooth belum diberikan"))
        }
        val adapter = getAdapter(context)
            ?: return Result.failure(IllegalStateException("Perangkat tidak mendukung Bluetooth"))
        if (!adapter.isEnabled) {
            return Result.failure(IllegalStateException("Bluetooth belum dinyalakan"))
        }

        val devices = adapter.bondedDevices
            .orEmpty()
            .map { device ->
                PairedBluetoothDevice(
                    name = device.name?.takeIf { it.isNotBlank() } ?: "Perangkat Bluetooth",
                    address = device.address
                )
            }
            .sortedBy { it.name.lowercase() }

        return Result.success(devices)
    }

    @SuppressLint("MissingPermission")
    suspend fun printBytes(
        context: Context,
        macAddress: String,
        bytes: ByteArray
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (macAddress.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Printer Bluetooth belum dipilih"))
        }
        if (!hasPermission(context)) {
            return@withContext Result.failure(SecurityException("Izin Bluetooth diperlukan untuk mencetak"))
        }
        val adapter = getAdapter(context)
            ?: return@withContext Result.failure(IllegalStateException("Perangkat tidak mendukung Bluetooth"))
        if (!adapter.isEnabled) {
            return@withContext Result.failure(IllegalStateException("Nyalakan Bluetooth tablet terlebih dahulu"))
        }

        runCatching {
            val device = adapter.getRemoteDevice(macAddress)
            runCatching { adapter.cancelDiscovery() }

            var socket: BluetoothSocket? = null
            try {
                socket = openConnectedSocket(device)
                val out = socket.outputStream
                val chunkSize = 1024
                var offset = 0
                while (offset < bytes.size) {
                    val count = minOf(chunkSize, bytes.size - offset)
                    out.write(bytes, offset, count)
                    out.flush()
                    offset += count
                    delay(20)
                }
                delay(300)
            } finally {
                runCatching { socket?.close() }
            }
        }.recoverCatching { err ->
            throw IllegalStateException(
                "Gagal terhubung ke printer ($macAddress). Pastikan printer menyala dan dalam jangkauan. (${err.message ?: "Bluetooth error"})",
                err
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun openConnectedSocket(device: BluetoothDevice): BluetoothSocket {
        val primarySocket = device.createRfcommSocketToServiceRecord(SPP_UUID)
        return try {
            primarySocket.connect()
            primarySocket
        } catch (primaryError: IOException) {
            runCatching { primarySocket.close() }
            // Fallback for older thermal chips requiring RFCOMM channel 1 directly
            try {
                val createMethod = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                val fallbackSocket = createMethod.invoke(device, 1) as BluetoothSocket
                fallbackSocket.connect()
                fallbackSocket
            } catch (fallbackError: Exception) {
                throw primaryError
            }
        }
    }
}
