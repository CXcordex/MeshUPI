package com.meshupi.mobile.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Header

data class LoginRequest(val vpa: String, val password: String)
data class LoginResponse(val message: String)

data class PacketUploadRequest(
    val packetId: String,
    val ttl: Int,
    val createdAt: Long,
    val ciphertext: String
)

data class PacketUploadResponse(
    val outcome: String,
    val packetHash: String,
    val reason: String?,
    val transactionId: Long?
)

interface ApiService {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("/api/server-key")
    suspend fun getServerKey(): String

    @POST("/api/bridge/ingest")
    suspend fun uploadPacket(
        @Header("X-Bridge-Node-Id") bridgeNodeId: String,
        @Header("X-Hop-Count") hopCount: Int,
        @Body request: PacketUploadRequest
    ): PacketUploadResponse
}
