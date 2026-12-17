package com.egorychbog.pz9calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.egorychbog.pz9calculator.ui.theme.AccentOrange
import com.egorychbog.pz9calculator.ui.theme.Background
import com.egorychbog.pz9calculator.ui.theme.FunctionButton
import com.egorychbog.pz9calculator.ui.theme.MainText
import com.egorychbog.pz9calculator.ui.theme.NumberButton
import com.egorychbog.pz9calculator.ui.theme.Pz9CalculatorTheme
import com.egorychbog.pz9calculator.ui.theme.SecondaryText

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Pz9CalculatorTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Background) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var state by remember { mutableStateOf(CalculatorState()) }
    val rows = listOf(
        listOf("AC", "±", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "КАЛЬКУЛЯТОР",
                color = SecondaryText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "ПЗ №9",
                color = AccentOrange,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = state.expression,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            color = SecondaryText,
            fontSize = 18.sp,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = state.display,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            color = MainText,
            fontSize = when {
                state.display.length > 12 -> 34.sp
                state.display.length > 8 -> 42.sp
                else -> 56.sp
            },
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { key ->
                    CalculatorKey(
                        text = key,
                        modifier = Modifier.weight(1f),
                        onClick = { state = CalculatorEngine.press(state, key) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CalculatorKey(
                text = "0",
                modifier = Modifier.weight(2f),
                onClick = { state = CalculatorEngine.press(state, "0") },
                isWide = true
            )
            CalculatorKey(
                text = ".",
                modifier = Modifier.weight(1f),
                onClick = { state = CalculatorEngine.press(state, ".") }
            )
            CalculatorKey(
                text = "=",
                modifier = Modifier.weight(1f),
                onClick = { state = CalculatorEngine.press(state, "=") },
                isEquals = true
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun CalculatorKey(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isWide: Boolean = false,
    isEquals: Boolean = false
) {
    val isFunction = text in listOf("AC", "±", "%")
    val isOperator = text in listOf("÷", "×", "−", "+", "=")
    val backgroundColor = when {
        isEquals || isOperator -> AccentOrange
        isFunction -> FunctionButton
        else -> NumberButton
    }
    val textColor = if (isFunction) Color(0xFF17181D) else MainText
    val shape = if (isWide) RoundedCornerShape(percent = 50) else CircleShape

    Box(
        modifier = modifier
            .height(72.dp)
            .clip(shape)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = if (isWide) 30.dp else 4.dp),
        contentAlignment = if (isWide) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = if (text == "AC") 20.sp else 26.sp,
            fontWeight = if (isOperator) FontWeight.Medium else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}
