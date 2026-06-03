package com.meshupi.mobile.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "packets")
data class PacketEntity(
    @PrimaryKey val packetId: String,
    val ttl: Int,
    val createdAt: Long,
    val ciphertext: String,
    val isUploaded: Boolean = false
)
