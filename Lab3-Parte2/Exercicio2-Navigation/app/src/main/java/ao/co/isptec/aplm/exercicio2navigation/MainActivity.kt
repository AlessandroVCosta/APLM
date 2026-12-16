
package ao.co.isptec.aplm.exercicio2navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

data class CatalogItem(
    val id: Int,
    val name: String,
    val description: String
)

val catalogItems = listOf(
    CatalogItem(1, "Kotlin", "Linguagem de programação utilizada no desenvolvimento Android."),
    CatalogItem(2, "Jetpack Compose", "Toolkit moderno para construir interfaces Android."),
    CatalogItem(3, "Navigation", "Biblioteca para navegar entre diferentes ecrãs."),
    CatalogItem(4, "ViewModel", "Componente que gere e mantém o estado da interface."),
    CatalogItem(5, "Material Design", "Sistema de design para construir interfaces consistentes.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                NavigationApp()
            }
        }
    }
}

@Composable
fun NavigationApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onItemClick = { itemId ->
                    navController.navigate("detail/$itemId")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable(
            route = "detail/{itemId}",
            arguments = listOf(
                navArgument("itemId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val itemId = backStackEntry.arguments?.getInt("itemId")
            val item = catalogItems.find { it.id == itemId }

            DetailScreen(
                item = item,
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
    }
}

@Composable
fun HomeScreen(
    onItemClick: (Int) -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Página Inicial",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Selecciona um elemento para consultar os detalhes."
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(catalogItems) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onItemClick(item.id)
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "ID: ${item.id}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Button(
            onClick = onSettingsClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Definições")
        }
    }
}

@Composable
fun DetailScreen(
    item: CatalogItem?,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Detalhes do elemento",
            style = MaterialTheme.typography.headlineMedium
        )

        if (item != null) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleLarge
            )

            Text(text = "Identificador: ${item.id}")

            Text(text = item.description)
        } else {
            Text("Elemento não encontrado.")
        }

        Button(onClick = onBackClick) {
            Text("Voltar")
        }
    }
}

@Composable
fun SettingsScreen(onBackClick: () -> Unit) {

    var notifications by rememberSaveable { mutableStateOf(true) }
    var darkMode by rememberSaveable { mutableStateOf(false) }
    var selectedLanguage by rememberSaveable { mutableStateOf("Português") }
    var saveMessage by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Definições",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Notificações",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Activar notificações")
            Switch(
                checked = notifications,
                onCheckedChange = {
                    notifications = it
                }
            )
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Modo escuro")
            Switch(
                checked = darkMode,
                onCheckedChange = {
                    darkMode = it
                }
            )
        }

        HorizontalDivider()

        Text(
            text = "Idioma",
            style = MaterialTheme.typography.titleMedium
        )

        listOf("Português", "Inglês", "Francês").forEach { language ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedLanguage = language
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedLanguage == language,
                    onClick = {
                        selectedLanguage = language
                    }
                )

                Text(language)
            }
        }

        Button(
            onClick = {
                saveMessage = "Definições guardadas com sucesso!"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar definições")
        }

        if (saveMessage.isNotEmpty()) {
            Text(
                text = saveMessage,
                color = MaterialTheme.colorScheme.primary
            )
        }

        OutlinedButton(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Voltar")
        }
    }
}
