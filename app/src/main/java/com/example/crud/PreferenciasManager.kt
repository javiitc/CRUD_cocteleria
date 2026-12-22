package com.example.crud

import android.content.Context

// INICIO IA
/*
En esta clase están las funciones para guardar y leer las preferencias. La pantalla llama a esta clase y no a las SharedPreferences directamente,
igual que hacemos con el Repository y el DAO.
SharedPreferences sirve para guardar datos pequeños (como un si/no) en el movil, y no se borran aunque cerremos la app
 */
class PreferenciasManager(context: Context) {

    private val prefs = context.getSharedPreferences("preferencias_cocteleria", Context.MODE_PRIVATE) //MODE_PRIVATE para que solo nuestra app pueda leerlas

    fun obtenerOrdenarPorPrecio(): Boolean {
        return prefs.getBoolean("ordenar_por_precio", false) //si todavía no hemos guardado nada devuelve false
    }

    fun guardarOrdenarPorPrecio(valor: Boolean) {
        prefs.edit().putBoolean("ordenar_por_precio", valor).apply() //apply lo guarda en segundo plano, así la pantalla no se congela
    }

    /*
    Se guarda como clave - valor: la clave es "ordenar_por_precio" (el nombre) y el valor es true o false
     */
}
// FIN IA
