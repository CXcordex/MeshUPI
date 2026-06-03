package com.meshupi.mobile.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PacketDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPacket(packet: PacketEntity)

    @Query("SELECT * FROM packets WHERE isUploaded = 0")
    suspend fun getPendingPackets(): List<PacketEntity>

    @Query("UPDATE packets SET isUploaded = 1 WHERE packetId = :id")
    suspend fun markAsUploaded(id: String)
}
