package com.example.crud

/*
En esta clase es donde estarán las funciones/métodos que realiazarán las acciones que queramos en la DB. El DAO lo llamamos desde aquí
que está clase es la que lee la pantalla principal (no accede al DAO directamente)
 */
class CoctelesRepository (private val coctelDao: CoctelDao) {

    suspend fun obtenerTodosCocteles() : List<Coctel>  {
        return coctelDao.getAll()  //return porque está funcion si devuelve información, se marca con :
    }

    suspend fun insertarCoctel(coctel: Coctel) {
        coctelDao.insert(coctel)
    }

    suspend fun actualizarCoctel(coctel: Coctel) {
        coctelDao.update(coctel)
    }

    suspend fun eliminarCoctel(coctel: Coctel) {
        coctelDao.delete(coctel)
    }
}
