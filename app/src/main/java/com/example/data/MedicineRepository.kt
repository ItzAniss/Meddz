package com.example.data

import kotlinx.coroutines.flow.Flow

class MedicineRepository(private val medicineDao: MedicineDao) {

    val allMedicines: Flow<List<Medicine>> = medicineDao.getAllMedicines()
    val favoriteMedicines: Flow<List<Medicine>> = medicineDao.getFavoriteMedicines()

    fun searchMedicines(query: String): Flow<List<Medicine>> {
        return medicineDao.searchMedicines(query)
    }

    fun getEquivalentsByDci(dci: String, excludeId: Int): Flow<List<Medicine>> {
        return medicineDao.getEquivalentsByDci(dci, excludeId)
    }

    suspend fun insertMedicine(medicine: Medicine) {
        medicineDao.insertMedicine(medicine)
    }

    suspend fun updateMedicine(medicine: Medicine) {
        medicineDao.updateMedicine(medicine)
    }

    suspend fun deleteMedicine(medicine: Medicine) {
        medicineDao.deleteMedicine(medicine)
    }
}
