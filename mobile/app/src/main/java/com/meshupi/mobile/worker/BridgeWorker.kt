package com.meshupi.mobile.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.meshupi.mobile.database.AppDatabase
import com.meshupi.mobile.network.PacketUploadRequest
import com.meshupi.mobile.network.RetrofitClient

class BridgeWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.packetDao()

        val pendingPackets = dao.getPendingPackets()
        if (pendingPackets.isEmpty()) {
            return Result.success()
        }

        Log.d("BridgeWorker", "Attempting to upload ${pendingPackets.size} offline packets to backend...")

        return try {
            for (packet in pendingPackets) {
                val request = PacketUploadRequest(
                    packetId = packet.packetId,
                    ttl = packet.ttl,
                    createdAt = packet.createdAt,
                    ciphertext = packet.ciphertext
                )

                // Simulating a bridge node ID
                val bridgeNodeId = "android-bridge-${packet.packetId.take(5)}"
                
                val response = RetrofitClient.apiService.uploadPacket(
                    bridgeNodeId = bridgeNodeId,
                    hopCount = 3,
                    request = request
                )

                if (response.outcome == "SETTLED" || response.outcome == "DUPLICATE_DROPPED") {
                    dao.markAsUploaded(packet.packetId)
                    Log.d("BridgeWorker", "Packet ${packet.packetId} processed by server: ${response.outcome}")
                }
            }
            Result.success()
        } catch (e: Exception) {
            Log.e("BridgeWorker", "Failed to upload packets to backend. Will retry when connection stabilizes.", e)
            Result.retry()
        }
    }
}
