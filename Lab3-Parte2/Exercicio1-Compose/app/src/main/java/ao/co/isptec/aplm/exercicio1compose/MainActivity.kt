
package ao.co.isptec.aplm.exercicio1compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

enum class Operation(val symbol: String) {
    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("×"),
    DIVIDE("÷")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorScreen() {

    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("Introduza dois números") }

    var selectedOperation by remember {
        mutableStateOf<Operation?>(null)
    }

    fun calculate(operation: Operation) {

        selectedOperation = operation

        val numberA = a.replace(',', '.').toDoubleOrNull()
        val numberB = b.replace(',', '.').toDoubleOrNull()

        if (numberA == null || numberB == null) {
            result = "Por favor, introduza dois números válidos."
            return
        }

        val calculation = when (operation) {
            Operation.ADD -> numberA + numberB
            Operation.SUBTRACT -> numberA - numberB
            Operation.MULTIPLY -> numberA * numberB

            Operation.DIVIDE -> {
                if (numberB == 0.0) {
                    result = "Erro: divisão por zero!"
                    return
                }
                numberA / numberB
            }
        }

        result = calculation.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            text = "Calculadora Compose",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = a,
            onValueChange = { a = it },
            label = { Text("Número A") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = b,
            onValueChange = { b = it },
            label = { Text("Número B") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Escolha uma operação",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Operation.entries.forEach { operation ->

                Button(
                    onClick = { calculate(operation) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(operation.symbol)
                }
            }
        }

        HorizontalDivider()

        Text(
            text = "Operação: ${selectedOperation?.symbol ?: "-"}",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "Resultado",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = result,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedButton(
            onClick = {
                a = ""
                b = ""
                result = "Introduza dois números"
                selectedOperation = null
            }
        ) {
            Text("Limpar")
        }
    }
}
