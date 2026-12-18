package com.example.crud

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update

/**
Para el DAO usaremos la librería de Room, que a diferencia de JDBC, que es lo que usabamos hasta ahora, nos ahorra 25 lineas de código por función
para cada una de las operaciones CRUD (INSERT, SELECT, UPDATE, DELETE). Con tal solo poner @Insert, @Update, @Delete, @Query el programa detecta
que operación tiene que hacer
**/

@Dao
interface CoctelDao {

    @Insert
    suspend fun insert(coctel: Coctel)

    @Update
    suspend fun update(coctel: Coctel)

    @Delete
    suspend fun delete(coctel: Coctel)

    @Query("SELECT * FROM cocteles") //Para el @Query si que especificamos la consulta que queremos hacer con sql
    suspend fun getAll(): List<Coctel>


}