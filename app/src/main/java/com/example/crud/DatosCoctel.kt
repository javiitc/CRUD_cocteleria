package com.example.crud

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "cocteles")
data class Coctel (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Double
    )