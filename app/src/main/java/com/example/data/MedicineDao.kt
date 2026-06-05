package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines ORDER BY name ASC")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Query("""
        SELECT * FROM medicines 
        WHERE name LIKE '%' || :query || '%' 
        OR dci LIKE '%' || :query || '%' 
        OR therapeuticClass LIKE '%' || :query || '%'
        ORDER BY name ASC
    """)
    fun searchMedicines(query: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE dci = :dci AND id != :excludeId ORDER BY ppaPrice ASC")
    fun getEquivalentsByDci(dci: String, excludeId: Int): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteMedicines(): Flow<List<Medicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(medicines: List<Medicine>)

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Delete
    suspend fun deleteMedicine(medicine: Medicine)

    @Query("SELECT COUNT(*) FROM medicines")
    suspend fun getMedicineCount(): Int
}
