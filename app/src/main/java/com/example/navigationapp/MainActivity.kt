package com.example.navigationapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// Actividad principal que inicia la app con el tema Material y la raíz de navegación
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                NavigationRoot()
            }
        }
    }
}

// Definición de rutas selladas: Home, Perfil, Configuración, Detalles (con parámetro)
sealed class Screen(val route: String) {
    object Home     : Screen("home")
    object Profile  : Screen("profile")
    object Settings : Screen("settings")
    object Details  : Screen("details/{extra}") {
        fun passArg(extra: String): String = "details/$extra"
    }
}

// Modelo para los ítems de la barra inferior
data class BottomNavItem(val route: String, val title: String, val icon: ImageVector)

// Componente raíz que contiene el NavHost y la barra de navegación inferior
@Composable
fun NavigationRoot() {
    val navController = rememberNavController()
    // Solo tres ítems en la barra inferior (Detalles se accede mediante el Super Botón)
    val items = listOf(
        BottomNavItem(Screen.Home.route,     "Inicio",        Icons.Default.Home),
        BottomNavItem(Screen.Profile.route,  "Perfil",        Icons.Default.Person),
        BottomNavItem(Screen.Settings.route, "Configuración", Icons.Default.Settings),
    )

    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route ?: Screen.Home.route

    // Ocultamos la barra inferior cuando estamos en la pantalla de Detalles
    val showBottomBar = !currentRoute.startsWith("details")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    tonalElevation = 0.dp
                ) {
                    items.forEach { item ->
                        NavigationBarItem(
                            icon  = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Home.route,
            modifier         = Modifier.padding(innerPadding)
        ) {
            // Pantalla Home con animación de entrada/salida
            composable(
                route           = Screen.Home.route,
                enterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn(tween(300)) },
                exitTransition  = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(tween(300)) }
            ) {
                HomeScreen(navController)
            }
            // Pantalla Perfil
            composable(
                route           = Screen.Profile.route,
                enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn(tween(300)) },
                exitTransition  = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut(tween(300)) }
            ) {
                ProfileScreen(navController)
            }
            // Pantalla Configuración
            composable(
                route           = Screen.Settings.route,
                enterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn(tween(300)) },
                exitTransition  = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(tween(300)) }
            ) {
                SettingsScreen(navController)
            }
            // Pantalla Detalles con argumento dinámico (el extra que llega del Super Botón)
            composable(
                route       = Screen.Details.route,
                arguments   = listOf(navArgument("extra") { type = NavType.StringType }),
                enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn(tween(300)) },
                exitTransition  = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut(tween(300)) }
            ) { backStackEntry ->
                val extra = backStackEntry.arguments?.getString("extra") ?: "Sin parámetro"
                DetailsScreen(navController, extra)
            }
        }
    }
}

// Pantalla Home: fondo degradado, icono de casa, TextField, nombre del ingeniero y Super Botón
@Composable
fun HomeScreen(navController: NavController) {
    ScreenWithElements(
        title           = "Home",
        imageVector     = Icons.Default.Home,
        imageDesc       = "Imagen Home",
        gradientColors  = listOf(Color(0xFFFDEB71), Color(0xFFF8D800)),
        onSuperButtonClick = { navController.navigate(Screen.Details.passArg("Desde Home")) }
    )
}

// Pantalla Perfil
@Composable
fun ProfileScreen(navController: NavController) {
    ScreenWithElements(
        title           = "Perfil",
        imageVector     = Icons.Default.Person,
        imageDesc       = "Imagen Perfil",
        gradientColors  = listOf(Color(0xFFABDCFF), Color(0xFF0396FF)),
        onSuperButtonClick = { navController.navigate(Screen.Details.passArg("Desde Perfil")) }
    )
}

// Pantalla Configuración
@Composable
fun SettingsScreen(navController: NavController) {
    ScreenWithElements(
        title           = "Configuración",
        imageVector     = Icons.Default.Settings,
        imageDesc       = "Imagen Configuración",
        gradientColors  = listOf(Color(0xFFFF9A9E), Color(0xFFFECFEF)),
        onSuperButtonClick = { navController.navigate(Screen.Details.passArg("Desde Ajustes")) }
    )
}

// Pantalla Detalles: recibe un parámetro extra y al pulsar el botón regresa a la pantalla anterior
@Composable
fun DetailsScreen(navController: NavController, extraParam: String) {
    ScreenWithElements(
        title           = "Detalles",
        imageVector     = Icons.Default.Info,
        imageDesc       = "Imagen Detalles",
        gradientColors  = listOf(Color(0xFFC2E9FB), Color(0xFFA1C4FD)),
        onSuperButtonClick = { navController.popBackStack() },  // Regresa sin necesidad de parámetro
        extraInfo       = "Parámetro recibido: $extraParam"
    )
}

// Componente reutilizable que unifica el diseño de todas las pantallas:
// - Fondo degradado
// - Título
// - Icono distintivo (cambia por pantalla)
// - Texto fijo con el nombre del ingeniero desarrollador
// - TextField editable para que el usuario ingrese su nombre
// - Botón que realiza la acción especificada (navegar a Detalles o regresar)
// - Información adicional opcional (solo se muestra en Detalles)
@Composable
fun ScreenWithElements(
    title              : String,
    imageVector        : ImageVector,
    imageDesc          : String,
    gradientColors     : List<Color>,
    onSuperButtonClick : () -> Unit,
    extraInfo          : String? = null
) {
    var ingenieroName by remember { mutableStateOf("") }  // Estado local del TextField

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = gradientColors))
    ) {
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Título de la pantalla
            Text(
                text      = title,
                fontSize  = 32.sp,
                color     = Color.White,
                style     = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier  = Modifier
                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            )

            Spacer(Modifier.height(24.dp))

            Card(
                shape    = RoundedCornerShape(24.dp),
                colors   = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                Column(
                    modifier            = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Imagen/icono distintivo de la pantalla
                    Icon(
                        imageVector     = imageVector,
                        contentDescription = imageDesc,
                        modifier        = Modifier.size(110.dp),
                        tint            = Color.Gray
                    )

                    Spacer(Modifier.height(16.dp))

                    // Nombre fijo del ingeniero desarrollador
                    Text(
                        text     = "Ing. Edwin Hou",
                        style    = MaterialTheme.typography.titleMedium,
                        color    = Color.DarkGray
                    )

                    Spacer(Modifier.height(12.dp))

                    // TextField donde el usuario puede escribir su nombre (comienza vacío)
                    OutlinedTextField(
                        value         = ingenieroName,
                        onValueChange = { ingenieroName = it },
                        label         = { Text("Ingeniero Desarrollador") },
                        singleLine    = true,
                        shape         = RoundedCornerShape(16.dp),
                        modifier      = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    // Super Botón: en Home/Perfil/Ajustes navega a Detalles con parámetro;
                    // en Detalles hace popBackStack para regresar.
                    Button(
                        onClick  = onSuperButtonClick,
                        colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape    = RoundedCornerShape(32.dp),
                        modifier = Modifier.fillMaxWidth(0.7f)
                    ) {
                        Text("Super Botón", fontSize = 16.sp)
                    }

                    // Muestra información extra solo en la pantalla Detalles (el parámetro recibido)
                    if (extraInfo != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text     = extraInfo,
                            color    = Color.DarkGray,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}