package com.example.habby_app.views.missions.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.blur
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.habby_app.Domain.ProfileDomain
import com.example.habby_app.R
import com.example.habby_app.Navigation.Screen

/**
 * Barra de navegación superior que muestra el perfil del usuario y sus estadísticas
 * @param navController Controlador de navegación para manejar las transiciones entre pantallas
 * @param stats Información del perfil del usuario (nivel, monedas, etc.)
 */
@Composable
fun TopNavigationBar(navController: NavController, stats: ProfileDomain?) {
    // Contenedor principal que ocupa todo el ancho y respeta la barra de estado
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()  // Evita superposición con la barra de estado del sistema
            .padding(horizontal = 16.dp, vertical = 8.dp)  // Espaciado exterior
    ) {
        // Primera capa: Fondo con efecto glassmorfismo
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White.copy(alpha = 0.4f),  // Color blanco semitransparente
            tonalElevation = 4.dp,                   // Elevación para profundidad
            //shadowElevation = 8.dp,                  // Sombra suave
            shape = RoundedCornerShape(24.dp)        // Bordes redondeados
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .blur(radius = 8.dp)             // Efecto de desenfoque
            )
        }
        
        // Segunda capa: Contenido visible (iconos y estadísticas)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,  // Distribuye elementos a los extremos
            verticalAlignment = Alignment.CenterVertically     // Centra elementos verticalmente
        ) {
            // Botón de perfil (izquierda)
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,                          // Forma circular para el botón
                color = colorResource(R.color.primary1).copy(alpha = 0.1f)  // Color verde suave
            ) {
                IconButton(
                    onClick = { navController.navigate(Screen.RouteMission.route) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,    // Icono de perfil
                        contentDescription = "Profile",
                        tint = colorResource(R.color.primary1),  // Color verde para el icono
                        modifier = Modifier.size(24.dp)
                    )
                }
            }


            // Contenedor para las estadísticas (derecha)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)  // Espacio entre tarjetas
            ) {
                // Componente reutilizable para mostrar estadísticas
                @Composable
                fun StatCard(
                    icon: @Composable () -> Unit,     // Icono personalizable
                    iconColor: Color,                 // Color del icono y texto
                    value: String,                    // Valor a mostrar
                    backgroundColor: Color            // Color de fondo de la tarjeta
                ) {
                    Surface(
                        color = backgroundColor,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            icon()  // Muestra el icono personalizado
                            Spacer(modifier = Modifier.width(6.dp))  // Espacio entre icono y texto
                            Text(
                                text = value,
                                color = iconColor,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                }


                // Tarjeta de nivel/XP
                StatCard(
                    icon = {
                        Image(
                            painter = painterResource(R.drawable.xpleaf),  // Icono de hoja para XP
                            contentDescription = "Leaf Icon",
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    iconColor = colorResource(R.color.primary1),  // Color verde para XP
                    value = stats?.tree_level.toString() + "XP",  // Muestra el nivel del árbol
                    backgroundColor = colorResource(R.color.primary1).copy(alpha = 0.1f)  // Fondo verde suave
                )

                // Tarjeta de monedas
                StatCard(
                    icon = {
                        Image(
                            painter = painterResource(R.drawable.moneycoin),  // Icono de moneda
                            contentDescription = "Coin Icon",
                            modifier = Modifier.size(21.dp)
                        )
                    },
                    iconColor = Color(0xFFFABC2F),  // Color dorado para monedas
                    value = stats?.coins.toString(),  // Muestra cantidad de monedas
                    backgroundColor = Color(0xFFFABC2F).copy(alpha = 0.1f)  // Fondo dorado suave
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    value: String,
    backgroundColor: Color
) {
    Card(
        modifier = Modifier
            .height(40.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = iconColor
            )
        }
    }
}