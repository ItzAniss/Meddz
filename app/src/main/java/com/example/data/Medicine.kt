package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dci: String, // Dénomination Commune Internationale (Generic Name)
    val dosage: String, // e.g. "500 mg", "1 g"
    val form: String, // e.g. "Comprimé", "Sirop", "Injection"
    val therapeuticClass: String, // e.g. "Antalgique", "Antibiotique"
    val ppaPrice: Double, // Prix Public Algérien in DZD (DA)
    val refundRate: Int, // e.g., 80 for 80%, 100 for 100%, 0 for non-refundable
    val isSaidal: Boolean, // Sovereign pharmaceutical local brand (usually cheaper)
    val frenchDescription: String,
    val arabicDescription: String,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false // If manually input by the user/pharmacist
)
