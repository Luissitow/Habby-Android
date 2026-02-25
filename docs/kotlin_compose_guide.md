# Guía Completa de Kotlin y Jetpack Compose

## 1. Fundamentos de Kotlin

### 1.1 Variables y Tipos
```kotlin
// Variables mutables
var nombre = "Juan"     // String
var edad = 25          // Int
var altura = 1.75      // Double

// Variables inmutables (preferidas en Kotlin)
val PI = 3.14159
val DIAS_SEMANA = 7

// Tipos nullables
var nombreNullable: String? = null
```

### 1.2 Funciones
```kotlin
// Función básica
fun suma(a: Int, b: Int): Int {
    return a + b
}

// Función de una línea
fun multiplicar(a: Int, b: Int) = a * b

// Función con parámetros por defecto
fun saludar(nombre: String = "Usuario") = "Hola, $nombre"
```

### 1.3 Control de Flujo
```kotlin
// If como expresión
val max = if (a > b) a else b

// When (switch mejorado)
when (edad) {
    in 0..12 -> "Niño"
    in 13..17 -> "Adolescente"
    in 18..65 -> "Adulto"
    else -> "Adulto mayor"
}

// Bucles
for (i in 1..10) { }
while (condicion) { }
```

### 1.4 Colecciones
```kotlin
// Listas
val lista = listOf(1, 2, 3)
val listaM = mutableListOf(1, 2, 3)

// Maps
val mapa = mapOf("uno" to 1, "dos" to 2)

// Sets
val conjunto = setOf(1, 2, 3)
```

## 2. Programación Orientada a Objetos

### 2.1 Clases
```kotlin
class Persona(
    val nombre: String,
    var edad: Int
) {
    fun saludar() = "Hola, soy $nombre"
}

// Data Class
data class Usuario(
    val id: Int,
    val nombre: String
)
```

### 2.2 Herencia y Interfaces
```kotlin
interface Comunicador {
    fun comunicar()
}

open class Animal {
    open fun hacerSonido() = "..."
}

class Perro : Animal(), Comunicador {
    override fun hacerSonido() = "Guau"
    override fun comunicar() = hacerSonido()
}
```

## 3. Jetpack Compose Básico

### 3.1 Composables Básicos
```kotlin
@Composable
fun MiPrimerComposable() {
    Text("Hola Compose!")
}

@Composable
fun BotonPersonalizado(
    texto: String,
    onClick: () -> Unit
) {
    Button(onClick = onClick) {
        Text(texto)
    }
}
```

### 3.2 Estado en Compose
```kotlin
// Estado mutable
var contador by remember { mutableStateOf(0) }

// Estado en ViewModel
class MiViewModel : ViewModel() {
    private val _estado = MutableStateFlow(0)
    val estado: StateFlow<Int> = _estado.asStateFlow()
}
```

## 4. Layouts en Compose

### 4.1 Contenedores Básicos
```kotlin
// Columna vertical
Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
) {
    Text("Item 1")
    Text("Item 2")
}

// Fila horizontal
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween
) {
    Text("Izquierda")
    Text("Derecha")
}

// Box para superposición
Box(modifier = Modifier.size(100.dp)) {
    Image(/*...*/)
    Text("Superpuesto")
}
```

## 5. Efectos Visuales y Animaciones

### 5.1 Efecto Glassmorfismo
```kotlin
@Composable
fun GlassmorphicSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Surface(
            color = Color.White.copy(alpha = 0.6f),
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .blur(radius = 8.dp)
        ) {
            content()
        }
    }
}
```

### 5.2 Animaciones Básicas
```kotlin
// Animación de valor
val alpha by animateFloatAsState(
    targetValue = if (isVisible) 1f else 0f
)

// Animación de contenido
AnimatedVisibility(
    visible = isVisible,
    enter = fadeIn() + slideInVertically(),
    exit = fadeOut() + slideOutVertically()
) {
    Text("Contenido Animado")
}

// Animación de color
val color by animateColorAsState(
    targetValue = if (isSelected) 
        Color.Green else Color.Gray
)
```

### 5.3 Transiciones Personalizadas
```kotlin
val transition = updateTransition(
    targetState = isExpanded,
    label = "expansion"
)

val height by transition.animateDp { state ->
    if (state) 200.dp else 50.dp
}

val alpha by transition.animateFloat { state ->
    if (state) 1f else 0.5f
}
```

## 6. Mejores Prácticas

### 6.1 Rendimiento
- Usar `remember` para cálculos costosos
- Evitar recomposiciones innecesarias
- Usar `LaunchedEffect` para efectos secundarios

### 6.2 Estructura
- Separar lógica de UI
- Usar ViewModel para estado
- Mantener composables pequeños y reutilizables

### 6.3 UX/UI
- Mantener consistencia en espaciado
- Usar Material Design guidelines
- Proporcionar feedback visual
- Implementar animaciones suaves

## 7. Recursos Adicionales
- [Documentación oficial de Kotlin](https://kotlinlang.org/docs/home.html)
- [Documentación de Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Material Design](https://material.io/design)
- [Android Developers Blog](https://android-developers.googleblog.com/)