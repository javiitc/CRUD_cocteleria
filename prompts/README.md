# Práctica 4 · CRUD con persistencia (Room)

App Android en Kotlin + Jetpack Compose para gestionar cócteles (crear, leer, editar y borrar). Los datos se guardan en una base de datos Room y se conservan al cerrar la app.

## Tecnologías

- Kotlin + Jetpack Compose
- Room 3.0 (`androidx.room3`) + KSP
- Corrutinas (`suspend`, `LaunchedEffect`, `scope.launch`)
- SharedPreferences

## Estructura

```
PantallaCoctel.kt → CoctelesRepository.kt → CoctelDao.kt → AppDatabase.kt (Coctel.kt)
                  → PreferenciasManager.kt → SharedPreferences
```

La pantalla nunca accede al DAO ni a SharedPreferences directamente.

## Uso de la IA

He usado Claude como apoyo para aprender: me explicaba los conceptos con código de ejemplo parecido y yo lo adaptaba a mi proyecto. Al final usé Claude Code para el borrado, la edición y las preferencias. La explicación detallada está en los comentarios de cada archivo, y las partes generadas por IA están marcadas con `// INICIO IA` y `// FIN IA`.

| Nº | Tema | Archivo |
|---|---|---|
| 01 | Dependencias Room 3 + KSP | `build.gradle.kts` |
| 02 | Entidad | `Coctel.kt` |
| 03 | DAO | `CoctelDAO.kt` |
| 04 | Base de datos y singleton | `AppDatabase.kt` |
| 05 | Repository | `CoctelesRepository.kt` |
| 06 | Lista | `PantallaCoctel.kt` |
| 07 | Formulario de creación | `PantallaCoctel.kt` |
| 08 | Borrar, editar y preferencias (Claude Code) | `PantallaCoctel.kt`, `PreferenciasManager.kt` |

---

### 01 · Dependencias

**Lo que pedí:**
> No me aclaro, tengo que añadir dependencias?

> es la 2.2.10

> No detecta el ksp

**Código de la respuesta:**
```kotlin
// build.gradle.kts (proyecto)
id("com.google.devtools.ksp") version "2.2.10-2.0.2" apply false

// app/build.gradle.kts
id("com.google.devtools.ksp")

implementation("androidx.room3:room3-runtime:3.0.1")
ksp("androidx.room3:room3-compiler:3.0.1")
```

**Captura 01:**

![Captura 01 - Dependencias](prompt_01.png)

Añadí el runtime de Room 3, su compilador y KSP, que es lo que genera el código del DAO.

---

### 02 · Entidad

**Lo que pedí:**
> Para poder hacer el @Entity, tengo que crearlo en formato Java o Kotlin? Java no?

**Código de la respuesta:**
```kotlin
@Entity(tableName = "cocteles")
data class Coctel(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Double
)
```

**Captura 02:**

![Captura 02 - Entidad](prompt_02.png)

Define la tabla `cocteles`. Lo había escrito con llaves al estilo Java y lo corregí con los atributos entre paréntesis. Explicación en `Coctel.kt`.

---

### 03 · DAO

**Lo que pedí:**
> Me estas diciendo que en kotlin, para el DAO, no tengo que esrcibir una función de 25 líneas sino que con la etiqueta, los @, ya basta?

> Dame un ejemplo de como sería una función con el @, el resto los haré yo

> Hay un error de sintaxis creo

**Código de la respuesta:**
```kotlin
@Dao
interface VinoDao {

    @Insert
    suspend fun insertar(vino: Vino)
}
```

**Captura 03:**

![Captura 03 - DAO: anotaciones frente a JDBC](prompt_03.png)

![Captura 03 (continuación) - Ejemplo de función con @Insert](prompt_04.png)

A partir del ejemplo escribí yo las cuatro funciones. Corregí `Interface` por `interface`. Explicación en `CoctelDAO.kt`.

---

### 04 · Base de datos

**Lo que pedí:**
> Una vez hecho el dao, que sigue?

> Algo pasa con sqlLiteDriver, sale en rojo

**Código de la respuesta:**
```kotlin
@Database(entities = [Vino::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vinoDao(): VinoDao

    companion object {
        private var instancia: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            if (instancia == null) {
                instancia = Room.databaseBuilder<AppDatabase>(
                    context.applicationContext,
                    "bodega.db"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .build()
            }
            return instancia!!
        }
    }
}
```

**Captura 04:**

![Captura 04 - Base de datos: clase @Database](prompt_05.png)

![Captura 04 (continuación) - Singleton y builder de Room 3](respuesta_a_prompt_05.png)

Es un singleton: una sola instancia de la base de datos para toda la app, es decir, se crea una sola vez

---

### 05 · Repository

**Lo que pedí:**
> Sigamos

> Porque el primero tiene return y los demas no?

**Código de la respuesta:**
```kotlin
class VinoRepository(private val vinoDao: VinoDao) {

    suspend fun obtenerTodos(): List<Vino> {
        return vinoDao.getAll()
    }

    suspend fun guardar(vino: Vino) {
        vinoDao.insert(vino)
    }

    suspend fun actualizar(vino: Vino) {
        vinoDao.update(vino)
    }

    suspend fun borrar(vino: Vino) {
        vinoDao.delete(vino)
    }
}
```

**Captura 05:**

![Captura 05 - Repository](prompt_06.png)

Es lo que conecta la pantalla y el DAO. 

---

### 06 · Lista

**Lo que pedí:**
> Lo siguiente?

> Ejemplo?

> Ahora explicame línea por línea que hace cada cpsa. El remember entiendo que es para recordar en que pantalla estamos

**Código de la respuesta:**
```kotlin
@Composable
fun PantallaVinos() {
    val context = LocalContext.current
    val repo = remember {
        VinosRepository(AppDatabase.getDatabase(context).vinoDao())
    }

    var vinos by remember { mutableStateOf(emptyList<Vino>()) }

    LaunchedEffect(Unit) {
        vinos = repo.obtenerTodosVinos()
    }

    LazyColumn {
        items(vinos) { vino ->
            Text("${vino.nombre} - ${vino.precio} €")
        }
    }
}
```

**Captura 06:**

![Captura 06 - Lista: explicación línea por línea](prompt_07.png)

La lista se lee de la base de datos al abrir la pantalla, sin bloquear el hilo principal. 

---

### 07 · Formulario de creación

**Lo que pedí:**
> Ahora, que hace OutlinedTextField, el scope. Además, no me deja añadir solo el nombre y precio en coctel, me pide que añada el resto, me sale subrayado en roojpo

> Funcionar funciona, pero se veo feo, y la lista se muiestra sobre el propio formulario

**Código de la respuesta:**
```kotlin
Button(onClick = {
    val precioNumero = precio.toDoubleOrNull()
    if (nombre.isNotBlank() && precioNumero != null) {
        scope.launch {
            repo.insertarVino(Vino(nombre = nombre, precio = precioNumero))
            vinos = repo.obtenerTodosVinos()
            nombre = ""
            precio = ""
        }
    }
}) {
    Text("Guardar")
}
```

**Captura 07:**

![Captura 07 - Formulario y Scaffold](prompt_08.png)

Al guardar se inserta el cóctel y se vuelve a leer la lista. Añadí todo en un `Scaffold` para que no se solapara y no se viera por debajo de la cámara del móvil

---

### 08 · Borrar, editar y preferencias (Claude Code)


**Prompt enviado a Claude Code** (redactado con ayuda de Claude a partir de mi petición):

**Captura 08:**

![Captura 08 - Prompt enviado a Claude Code](prompt_09.png)

Claude Code añadió la acción de borrar con `AlertDialog`, la edición reutilizando el formulario y "ordenar por precio". El código está marcado con `// INICIO IA` y `// FIN IA` en `PantallaCoctel.kt` y `PreferenciasManager.kt`, con mis comentarios.

**Lo que aprendí:**

- **Borrar:** el botón borrar no borra todavía, solo guarda el cóctel en `cocteleABorrar` y eso hace que salga el aviso. Si confirmas se borra, y si cancelas o pulsas fuera se pone a null y la ventana se cierra sin borrar nada.
- **Editar:** no hace falta otro formulario, se usa el mismo. Al pulsar editar se rellenan los campos con los datos del cóctel y el botón pasa a "Actualizar". Con `copy` se hace una copia cambiando solo lo que le decimos, el id se queda igual y así Room sabe cual actualizar.
- **No repetir código:** `limpiarFormulario()` deja los campos vacíos y quita el modo editar, y se usa en varios sitios.
- **SharedPreferences:** sirve para guardar cosas pequeñas como una opción (aquí, ordenar por precio). Va en una clase aparte, `PreferenciasManager`, para que la pantalla no acceda directamente, igual que con el repository. `MODE_PRIVATE` hace que solo nuestra app pueda leerlas, `apply` lo guarda en segundo plano para que la pantalla no se congele, y si todavía no hemos guardado nada devuelve false.

---

