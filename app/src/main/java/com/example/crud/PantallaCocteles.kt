package com.example.crud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
// INICIO IA
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
// FIN IA
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable //composable declara que la funcion dibuja la interfaz en la pantalla
fun PantallaCoctel() {
    val context = LocalContext.current //LocalContext da acceso a los archivos de android para saber donde crear la DB
    val scope = rememberCoroutineScope()
    val repo = remember {
        CoctelesRepository(AppDatabase.getDatabase(context).coctelDao())
    }
    /*
    remember sirve para que, cada que se ejecute la pantalla, no se vuelva a ejecutar otra vez esta parte de código,
    se crea una sola vez el Repository y se reutiliza cada que se dibuja la pantalla
   */

    var cocteles by remember { mutableStateOf(emptyList<Coctel>()) }
    /*
    creamos la lista vacía, que luego se rellenara con la BD.
    MutableStateOf hace que la lista sea un estado, esto permite que cada que se cambie su valor, se añada un coctel, la app redibuja la lista de manera automática.
    El remember aqui para recordar el valor entre cada redibujado (sin remember cada redibujado dejaría la lista vacía al ejecutarse nuevamente, con remember evitamos esto conservando los valores de la lista)
     */
    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }

    // INICIO IA
    val preferencias = remember { PreferenciasManager(context) } //igual que con el repo, con remember se crea una sola vez
    var ordenarPorPrecio by remember { mutableStateOf(preferencias.obtenerOrdenarPorPrecio()) }
    /*
    ordenarPorPrecio empieza con lo que haya guardado en las preferencias, así al abrir la app se acuerda de como lo dejamos
     */

    var cocteleABorrar by remember { mutableStateOf<Coctel?>(null) }
    var cocteleEnEdicion by remember { mutableStateOf<Coctel?>(null) }
    /*
    El ? hace que puedan estar vacíos (null). Empiezan en null porque al principio no estamos borrando ni editando nada.
    Si cocteleABorrar tiene un coctel, sale el aviso de borrar. Si cocteleEnEdicion tiene un coctel, el formulario sirve para editarlo
     */

    val coctelesMostrados = if (ordenarPorPrecio) cocteles.sortedBy { it.precio } else cocteles
    /*
    Esta es la lista que se ve en pantalla. Si el switch está activado se ordena por precio (sortedBy), y si no, se queda como viene de la BD
     */

    fun limpiarFormulario() { //deja los campos vacíos y quita el modo editar, la usamos en varios sitios para no repetir código
        nombre = ""
        precio = ""
        descripcion = ""
        cocteleEnEdicion = null
    }
    // FIN IA

    LaunchedEffect(Unit) {
        cocteles = repo.obtenerTodosCocteles()
    }
    /*
    Las funciones suspend solo se pueden llamar desde otra funcion suspend, o desde una corrutina, en este caso con LaunchedEffect
    Una corrutina es simplemente una tarea que se ejecuta en segundo plano (ejecutamos la función que dibuja y en segundo plano,
    las funciones suspend para consultar la BD, y así la pantalla no se bloquea)
     */

    Scaffold { innerPadding ->
        Column (
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ){
            OutlinedTextField(
                value = nombre,
                onValueChange = {nombre = it},
                label = { Text("Nombre") }
            ) // Es lo equivalente a EditText en XML. Con onValueChange guardamos el texto nuevo cada que se pulsa una tecla y la guarda
            OutlinedTextField(
                value = precio,
                onValueChange = {precio = it},
                label = { Text("Precio") }
            )
            OutlinedTextField(
                value = descripcion,
                onValueChange = {descripcion = it},
                label = { Text("Descripcion") }
            )
            // INICIO IA
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val precioCoctel = precio.toDoubleOrNull()
                    if (nombre.isNotBlank() && precioCoctel != null) {
                        val enEdicion = cocteleEnEdicion
                        scope.launch {
                            if (enEdicion == null) {
                                repo.insertarCoctel(Coctel(nombre = nombre, precio = precioCoctel, descripcion = descripcion))
                            } else {
                                //copy hace una copia del coctel cambiando solo lo que le decimos, el id se queda igual y así Room sabe cual actualizar
                                repo.actualizarCoctel(enEdicion.copy(nombre = nombre, precio = precioCoctel, descripcion = descripcion))
                            }
                            cocteles = repo.obtenerTodosCocteles()
                            limpiarFormulario()
                        }
                    }
                }) {
                    Text(if (cocteleEnEdicion == null) "Guardar" else "Actualizar")
                }
                /*
                Es el mismo botón para guardar y para actualizar. Si no estamos editando nada crea un coctel nuevo,
                y si estamos editando actualiza el que ya existe. Después recarga la lista desde la BD y deja el formulario vacío
                 */

                //el botón cancelar solo sale cuando estamos editando, sirve para salir sin guardar los cambios
                if (cocteleEnEdicion != null) {
                    OutlinedButton(onClick = { limpiarFormulario() }) {
                        Text("Cancelar")
                    }
                }
            }

            /*
            Switch es el interruptor de encender/apagar. Cada que lo cambiamos se guarda en las preferencias,
            así la próxima vez que se abra la app sigue igual
             */
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ordenar por precio")
                Switch(
                    checked = ordenarPorPrecio,
                    onCheckedChange = {
                        ordenarPorPrecio = it
                        preferencias.guardarOrdenarPorPrecio(it)
                    },
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(coctelesMostrados) { coctel ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${coctel.nombre} - ${coctel.precio} €")
                            if (coctel.descripcion.isNotBlank()) {
                                Text(coctel.descripcion)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    //pone los datos del coctel en el formulario para poder cambiarlos
                                    cocteleEnEdicion = coctel
                                    nombre = coctel.nombre
                                    precio = coctel.precio.toString()
                                    descripcion = coctel.descripcion
                                }) {
                                    Text("Editar")
                                }
                                TextButton(onClick = { cocteleABorrar = coctel }) { //no borra todavía, solo hace que salga el aviso
                                    Text("Borrar")
                                }
                            }
                        }
                    }
                }
            }
            /*
            Card es como una tarjeta (un recuadro) donde metemos cada coctel, con sus botones de editar y borrar.
            Usamos coctelesMostrados en vez de cocteles para que salga ordenada según el switch
             */
            // FIN IA
            /*
            LazyColumn es una lista desplazable.
            items recorre la lista cocteles, y para cada coctel muestra su nombre y precio (como si fuese un bucle for)
             */
        }
    }

    // INICIO IA
    /*
    AlertDialog es la ventana de aviso que sale encima de la pantalla. Solo sale si cocteleABorrar tiene un coctel.
    Guardamos cocteleABorrar en coctelBorrar para que Kotlin sepa seguro que no es null
     */
    val coctelBorrar = cocteleABorrar
    if (coctelBorrar != null) {
        AlertDialog(
            onDismissRequest = { cocteleABorrar = null }, //si pulsamos fuera de la ventana se cierra sin borrar nada
            title = { Text("Borrar cóctel") },
            text = { Text("¿Seguro que quieres borrar ${coctelBorrar.nombre}?") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        repo.eliminarCoctel(coctelBorrar)
                        //si borramos el coctel que estabamos editando, se vacía el formulario (ya no existe)
                        if (cocteleEnEdicion?.id == coctelBorrar.id) {
                            limpiarFormulario()
                        }
                        cocteles = repo.obtenerTodosCocteles()
                    }
                    cocteleABorrar = null //lo ponemos a null para que se cierre la ventana
                }) {
                    Text("Borrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { cocteleABorrar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
    // FIN IA



}