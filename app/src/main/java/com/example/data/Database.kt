package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "knx_conversions")
data class KnxConversion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val level1: Int,
    val level2: Int,
    val level3: Int,
    val hexValue: String,
    val direction: String, // "KNX_TO_HEX" or "HEX_TO_KNX"
    val isFavorite: Boolean = false
)

@Dao
interface KnxDao {
    @Query("SELECT * FROM knx_conversions ORDER BY timestamp DESC")
    fun getAllConversions(): Flow<List<KnxConversion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversion(conversion: KnxConversion)

    @Query("DELETE FROM knx_conversions WHERE id = :id")
    suspend fun deleteConversion(id: Int)

    @Query("DELETE FROM knx_conversions")
    suspend fun clearAllConversions()

    @Query("UPDATE knx_conversions SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)
}

@Database(entities = [KnxConversion::class], version = 1, exportSchema = false)
abstract class KnxDatabase : RoomDatabase() {
    abstract fun knxDao(): KnxDao

    companion object {
        @Volatile
        private var INSTANCE: KnxDatabase? = null

        fun getDatabase(context: Context): KnxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = try {
                    Room.databaseBuilder(
                        context.applicationContext,
                        KnxDatabase::class.java,
                        "knx_address_db"
                    ).fallbackToDestructiveMigration()
                     .build()
                } catch (e: Exception) {
                    try {
                        Room.inMemoryDatabaseBuilder(
                            context.applicationContext,
                            KnxDatabase::class.java
                        ).build()
                    } catch (ex: Exception) {
                        // Return a dummy object if absolutely everything fails, but inMemoryBuilder should not fail
                        throw ex
                    }
                }
                INSTANCE = instance
                instance
            }
        }
    }
}

object KnxConverter {
    /**
     * Converts a 3-level KNX group address into a 4-digit hexadecimal string.
     */
    fun knxToHex(l1: Int, l2: Int, l3: Int): String {
        val level1 = l1.coerceIn(0, 15)
        val level2 = l2.coerceIn(0, 7)
        val level3 = l3.coerceIn(0, 255)

        val highByte = (level1 shl 3) or level2
        val lowByte = level3

        return "%02X%02X".format(highByte, lowByte)
    }

    /**
     * Converts a hexadecimal string into a 3-level KNX group address.
     * Returns null if the hex string is invalid.
     */
    fun hexToKnx(hex: String): Triple<Int, Int, Int>? {
        // Clean up the string: remove brackets, spaces, non-hex chars
        val clean = hex.uppercase()
            .replace("[", "")
            .replace("]", "")
            .replace(" ", "")
            .trim()

        if (clean.isEmpty()) return null
        
        // Ensure only valid hex digits
        if (!clean.all { it in '0'..'9' || it in 'A'..'F' }) return null

        // Pad with leading zeros up to 4 characters
        val padded = clean.padStart(4, '0')
        if (padded.length > 4) return null // Too long for a 16-bit address

        try {
            val highByte = padded.substring(0, 2).toInt(16)
            val lowByte = padded.substring(2, 4).toInt(16)

            val level1 = (highByte shr 3) and 0x1F
            val level2 = highByte and 0x07
            val level3 = lowByte

            return Triple(level1, level2, level3)
        } catch (e: Exception) {
            return null
        }
    }
}
