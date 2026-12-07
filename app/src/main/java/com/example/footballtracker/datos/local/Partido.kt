package com.example.footballtracker.datos.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "partidos",
    foreignKeys = [
        ForeignKey(
            entity = Equipo::class,
            parentColumns = ["id"],
            childColumns = ["equipoRivalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("equipoRivalId")]
)
data class Partido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val equipoRivalId: Int,
    val fecha: Long,
    val esLocal: Boolean,
    val golesFavor: Int,
    val golesContra: Int
)
