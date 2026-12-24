package com.maros.launcher.ui.apps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.model.CalcHistoryItem
import com.maros.launcher.ui.components.AppTopBar
import com.maros.launcher.ui.components.HomeBar
import com.maros.launcher.ui.theme.MarColors
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

@Composable
fun CalculatorApp(
    history: List<CalcHistoryItem>,
    onSaveHistory: (String, String) -> Unit,
    onClearHistory: () -> Unit,
    onClose: () -> Unit
) {
    val p = MarColors.palette
    val haptic = LocalHapticFeedback.current
    var expression by remember { mutableStateOf("") }
    var display by remember { mutableStateOf("0") }
    var justEvaluated by remember { mutableStateOf(false) }
    var scientific by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    fun tapKey(action: () -> Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        action()
    }

    fun appendToken(token: String) {
        if (justEvaluated && token.firstOrNull()?.isDigit() == true) {
            expression = token
        } else if (justEvaluated && token == ".") {
            expression = "0."
        } else {
            expression += token
        }
        justEvaluated = false
        display = expression.ifEmpty { "0" }
    }

    fun evaluateNow() {
        if (expression.isBlank()) return
        val result = evalMath(expression)
        if (result != null) {
            val formatted = formatNumber(result)
            onSaveHistory(expression, formatted)
            display = formatted
            expression = formatted
            justEvaluated = true
        } else {
            display = "Error"
            justEvaluated = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.appBackground)
    ) {
        AppTopBar(
            title = "Calculator",
            onBack = onClose,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (scientific) p.accent else p.cardElevated)
                            .clickable { scientific = !scientific },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Functions,
                            contentDescription = "Scientific",
                            tint = if (scientific) Color.White else p.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (showHistory) p.accent else p.cardElevated)
                            .clickable { showHistory = !showHistory },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.History,
                            contentDescription = "History",
                            tint = if (showHistory) Color.White else p.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )

        AnimatedVisibility(visible = showHistory) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(p.cardBackground)
                    .border(0.75.dp, p.divider, RoundedCornerShape(20.dp))
                    .padding(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Recent Calculations", color = p.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    if (history.isNotEmpty()) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Clear",
                            tint = p.textMuted,
                            modifier = Modifier.size(18.dp).clickable { onClearHistory() }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (history.isEmpty()) {
                    Text("No calculations yet", color = p.textMuted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
                } else {
                    LazyColumn(modifier = Modifier.height(140.dp)) {
                        items(history) { h ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expression = h.result
                                        display = h.result
                                        showHistory = false
                                    }
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(h.expression, color = p.textSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text("= ${h.result}", color = p.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Display
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            if (expression.isNotEmpty() && justEvaluated) {
                Text(
                    text = history.firstOrNull()?.expression ?: "",
                    color = p.textMuted,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            val fontSize = when {
                display.length > 14 -> 32.sp
                display.length > 10 -> 42.sp
                display.length > 7 -> 52.sp
                else -> 64.sp
            }
            Text(
                text = display,
                color = p.textPrimary,
                fontSize = fontSize,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.End,
                maxLines = 2,
                lineHeight = fontSize * 1.08f
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    imageVector = Icons.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = p.textSecondary,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable {
                            tapKey {
                                if (expression.isNotEmpty()) {
                                    expression = expression.dropLast(1)
                                    display = expression.ifEmpty { "0" }
                                    justEvaluated = false
                                }
                            }
                        }
                )
            }
        }

        // Scientific Strip
        AnimatedVisibility(visible = scientific) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sciRows = listOf(
                    listOf("sin(", "cos(", "tan(", "(", ")"),
                    listOf("ln(", "log(", "√(", "^", "π")
                )
                sciRows.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { token ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(p.cardBackground)
                                    .border(0.6.dp, p.divider, RoundedCornerShape(14.dp))
                                    .clickable {
                                        tapKey { appendToken(token) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(token.removeSuffix("("), color = p.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Keypad
        val rows = listOf(
            listOf("AC", "±", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        val isZero = key == "0"
                        val isOp = key in listOf("÷", "×", "−", "+", "=")
                        val isFn = key in listOf("AC", "±", "%")
                        val bg = when {
                            isOp -> p.accent
                            isFn -> p.cardElevated
                            else -> p.cardBackground
                        }
                        val fg = when {
                            isOp -> Color.White
                            else -> p.textPrimary
                        }
                        Box(
                            modifier = Modifier
                                .weight(if (isZero) 2.08f else 1f)
                                .height(68.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(bg)
                                .clickable {
                                    tapKey {
                                        when (key) {
                                            "AC" -> {
                                                expression = ""
                                                display = "0"
                                                justEvaluated = false
                                            }
                                            "±" -> {
                                                if (expression.startsWith("-")) expression = expression.drop(1)
                                                else if (expression.isNotEmpty()) expression = "-$expression"
                                                display = expression.ifEmpty { "0" }
                                            }
                                            "%" -> appendToken("/100")
                                            "÷" -> appendToken("÷")
                                            "×" -> appendToken("×")
                                            "−" -> appendToken("-")
                                            "+" -> appendToken("+")
                                            "=" -> evaluateNow()
                                            else -> appendToken(key)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                color = fg,
                                fontSize = if (isOp) 28.sp else 24.sp,
                                fontWeight = if (isOp) FontWeight.Medium else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        HomeBar(onGoHome = onClose)
    }
}

private fun formatNumber(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "Error"
    return try {
        val bd = BigDecimal.valueOf(value).round(MathContext.DECIMAL64).stripTrailingZeros()
        val plain = bd.toPlainString()
        if (plain.length > 15) "%.6g".format(value) else if (plain == "-0") "0" else plain
    } catch (_: Exception) {
        value.toString()
    }
}

// Clean recursive-descent math expression evaluator (supports +, -, *, /, ^, (), sin/cos/tan/ln/log/sqrt, pi)
private fun evalMath(raw: String): Double? {
    val expr = raw
        .replace("×", "*")
        .replace("÷", "/")
        .replace("−", "-")
        .replace("π", PI.toString())
        .replace(" ", "")

    return try {
        object {
            var pos = -1
            var ch = 0

            fun nextChar() {
                pos++
                ch = if (pos < expr.length) expr[pos].code else -1
            }

            fun eat(target: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == target) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val v = parseExpression()
                if (pos < expr.length) throw IllegalArgumentException("Unexpected")
                return v
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    x = when {
                        eat('+'.code) -> x + parseTerm()
                        eat('-'.code) -> x - parseTerm()
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    x = when {
                        eat('*'.code) -> x * parseFactor()
                        eat('/'.code) -> x / parseFactor()
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()
                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpression()
                    eat(')'.code)
                } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                    while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                    x = expr.substring(startPos, pos).toDouble()
                } else if (ch in 'a'.code..'z'.code || ch == '√'.code) {
                    while (ch in 'a'.code..'z'.code || ch == '√'.code) nextChar()
                    val func = expr.substring(startPos, pos)
                    x = parseFactor()
                    x = when (func) {
                        "sqrt", "√" -> sqrt(x)
                        "sin" -> sin(Math.toRadians(x))
                        "cos" -> cos(Math.toRadians(x))
                        "tan" -> tan(Math.toRadians(x))
                        "ln" -> ln(x)
                        "log" -> log10(x)
                        else -> throw IllegalArgumentException("Unknown func $func")
                    }
                } else {
                    throw IllegalArgumentException("Unexpected char")
                }
                if (eat('^'.code)) x = x.pow(parseFactor())
                return x
            }
        }.parse()
    } catch (_: Exception) {
        null
    }
}
