
package ao.co.isptec.aplm.helloandroid

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("MainActivity", "Aplicação iniciada com sucesso.")

        setContent {
            MaterialTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    var mensagem by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Hello Android!")

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = mensagem,
            onValueChange = { mensagem = it },
            label = { Text("Escreve uma mensagem") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                Toast.makeText(
                    context,
                    "Olá! O botão funciona!",
                    Toast.LENGTH_SHORT
                ).show()

                Log.d("MainActivity", "Botão Toast clicado.")
            }
        ) {
            Text("Mostrar Toast")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (mensagem.isNotBlank()) {
                    Log.d("MainActivity", "Mensagem enviada: $mensagem")

                    val intent = Intent(
                        context,
                        DisplayMessageActivity::class.java
                    )

                    intent.putExtra("EXTRA_MESSAGE", mensagem)
                    context.startActivity(intent)
                } else {
                    Toast.makeText(
                        context,
                        "Escreve uma mensagem primeiro!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        ) {
            Text("Enviar mensagem")
        }
    }
}
