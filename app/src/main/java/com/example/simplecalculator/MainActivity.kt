package com.example.simplecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
                    CalculatorScreen()
                }
            }
        }
    }
}

private val rows = listOf(
    listOf("C", "⌫", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "="),
)

@Composable
fun CalculatorScreen() {
    val state = remember { CalculatorState() }
    var display by remember { mutableStateOf(state.display) }

    fun press(key: String) {
        when (key) {
            "C" -> state.clear()
            "⌫" -> state.onBackspace()
            "=" -> state.onEquals()
            "." -> state.onDecimal()
            "+", "−", "×", "÷" -> state.onOperator(key[0])
            else -> state.onDigit(key[0])
        }
        display = state.display
    }

    // الأرقام والعمليات تُعرض من اليسار لليمين حتى لو كان الجهاز بالعربي
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(12.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = display,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 24.dp),
                textAlign = TextAlign.End,
                fontSize = if (display.length > 10) 40.sp else 64.sp,
                fontWeight = FontWeight.Light,
                color = Color.White,
                maxLines = 2
            )
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        val wide = (key == "0") || (key == "C")
                        CalcButton(
                            label = key,
                            modifier = Modifier.weight(if (wide) 2f else 1f),
                            onClick = { press(key) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
fun CalcButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val color = when (label) {
        "+", "−", "×", "÷", "=" -> Color(0xFFFF9800)
        "C", "⌫" -> Color(0xFF9E9E9E)
        else -> Color(0xFF333333)
    }
    Button(
        onClick = onClick,
        modifier = modifier.height(76.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White)
    ) {
        Text(label, fontSize = 28.sp)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun CalculatorPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) { CalculatorScreen() }
}
