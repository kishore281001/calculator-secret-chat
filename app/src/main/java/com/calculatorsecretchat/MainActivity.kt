package com.calculatorsecretchat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private const val DEFAULT_SECRET_CODE = "0.0001"

private val CalculatorBackground = Color(0xFF101010)
private val NumberButtonColor = Color(0xFF303030)
private val OperatorButtonColor = Color(0xFF344A55)
private val ClearButtonColor = Color(0xFF00647A)
private val EqualsButtonColor = Color(0xFFC9C4F2)
private val MainTextColor = Color(0xFFF5F5F5)
private val SecondaryTextColor = Color(0xFF9E9E9E)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CalculatorScreen()
        }
    }
}

@Composable
private fun CalculatorScreen() {
    var input by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf<String?>(null) }
    var justEvaluated by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var privateUnlocked by remember { mutableStateOf(false) }

    val history = remember { mutableStateListOf<String>() }

    if (privateUnlocked) {
        PrivateDashboard(
            onLock = {
                privateUnlocked = false
            }
        )
        return
    }

    fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) {
            return "Error"
        }

        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.8f", value)
                .trimEnd('0')
                .trimEnd('.')
        }
    }

    fun currentExpressionForDisplay(): String {
        return if (result != null) {
            "$input ="
        } else {
            input
        }
    }

    fun startNewCalculationIfNeeded() {
        if (justEvaluated) {
            input = "0"
            result = null
            justEvaluated = false
        }
    }

    fun appendDigit(digit: String) {
        startNewCalculationIfNeeded()

        input = if (input == "0") {
            digit
        } else {
            input + digit
        }
    }

    fun appendDecimal() {
        startNewCalculationIfNeeded()

        val lastNumber = input
            .split('+', '-', '−', '×', '÷', '(', ')')
            .lastOrNull()
            ?: ""

        if (!lastNumber.contains(".")) {
            input = if (input == "0") {
                "0."
            } else {
                input + "."
            }
        }
    }

    fun appendOperator(operator: String) {
        if (justEvaluated && result != null) {
            input = result!!
            result = null
            justEvaluated = false
        }

        if (input.isEmpty()) {
            input = "0$operator"
            return
        }

        val lastCharacter = input.last()

        input = if (
            lastCharacter == '+' ||
            lastCharacter == '-' ||
            lastCharacter == '−' ||
            lastCharacter == '×' ||
            lastCharacter == '÷'
        ) {
            input.dropLast(1) + operator
        } else {
            input + operator
        }
    }

    fun appendParentheses() {
        if (justEvaluated && result != null) {
            input = result!!
            result = null
            justEvaluated = false
        }

        if (input == "0") {
            input = "("
            return
        }

        val openBrackets = input.count { it == '(' }
        val closedBrackets = input.count { it == ')' }
        val lastCharacter = input.lastOrNull()

        if (
            openBrackets > closedBrackets &&
            lastCharacter != null &&
            (
                    lastCharacter.isDigit() ||
                            lastCharacter == '%' ||
                            lastCharacter == ')'
                    )
        ) {
            input += ")"
        } else if (
            lastCharacter != null &&
            (
                    lastCharacter.isDigit() ||
                            lastCharacter == '%' ||
                            lastCharacter == ')'
                    )
        ) {
            input += "×("
        } else {
            input += "("
        }
    }

    fun appendPercentage() {
        startNewCalculationIfNeeded()

        if (
            input.isNotEmpty() &&
            (
                    input.last().isDigit() ||
                            input.last() == ')'
                    )
        ) {
            input += "%"
        }
    }

    fun deleteLastCharacter() {
        if (justEvaluated) {
            input = "0"
            result = null
            justEvaluated = false
            return
        }

        input = if (input.length <= 1) {
            "0"
        } else {
            input.dropLast(1)
        }
    }

    fun clearAll() {
        input = "0"
        result = null
        justEvaluated = false
    }

    fun calculateResult() {
        if (input.isBlank() || input == "0") {
            return
        }

        // The secret code is never calculated or stored in history.
        if (input == DEFAULT_SECRET_CODE) {
            privateUnlocked = true
            input = "0"
            result = null
            showHistory = false
            justEvaluated = false
            return
        }

        try {
            val calculatedValue = ExpressionParser(input).parse()
            val answer = formatNumber(calculatedValue)

            result = answer
            history.add(0, "$input = $answer")
            justEvaluated = true
        } catch (_: Exception) {
            result = "Error"
            justEvaluated = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalculatorBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(
                horizontal = 8.dp,
                vertical = 8.dp
            ),
        verticalArrangement = Arrangement.Bottom
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "↶",
                modifier = Modifier
                    .clickable {
                        showHistory = !showHistory
                    }
                    .padding(8.dp),
                color = MainTextColor,
                fontSize = 32.sp
            )
        }

        if (showHistory) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 8.dp
                    )
            ) {
                Text(
                    text = "Calculation history",
                    color = MainTextColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (history.isEmpty()) {
                    Text(
                        text = "No calculations yet",
                        color = SecondaryTextColor,
                        fontSize = 14.sp
                    )
                } else {
                    history.take(8).forEach { calculation ->
                        Text(
                            text = calculation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            color = SecondaryTextColor,
                            fontSize = 15.sp,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    bottom = 18.dp
                ),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = currentExpressionForDisplay(),
                    color = SecondaryTextColor,
                    fontSize = 24.sp,
                    textAlign = TextAlign.End,
                    maxLines = 2
                )

                if (result != null) {
                    Text(
                        text = result!!,
                        color = MainTextColor,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }
            }
        }

        CalculatorRow {
            CalculatorButton(
                text = "AC",
                backgroundColor = ClearButtonColor,
                onClick = ::clearAll
            )

            CalculatorButton(
                text = "()",
                backgroundColor = OperatorButtonColor,
                onClick = ::appendParentheses
            )

            CalculatorButton(
                text = "%",
                backgroundColor = OperatorButtonColor,
                onClick = ::appendPercentage
            )

            CalculatorButton(
                text = "÷",
                backgroundColor = OperatorButtonColor,
                onClick = {
                    appendOperator("÷")
                }
            )
        }

        CalculatorRow {
            CalculatorButton(
                text = "7",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("7")
                }
            )

            CalculatorButton(
                text = "8",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("8")
                }
            )

            CalculatorButton(
                text = "9",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("9")
                }
            )

            CalculatorButton(
                text = "×",
                backgroundColor = OperatorButtonColor,
                onClick = {
                    appendOperator("×")
                }
            )
        }

        CalculatorRow {
            CalculatorButton(
                text = "4",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("4")
                }
            )

            CalculatorButton(
                text = "5",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("5")
                }
            )

            CalculatorButton(
                text = "6",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("6")
                }
            )

            CalculatorButton(
                text = "−",
                backgroundColor = OperatorButtonColor,
                onClick = {
                    appendOperator("−")
                }
            )
        }

        CalculatorRow {
            CalculatorButton(
                text = "1",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("1")
                }
            )

            CalculatorButton(
                text = "2",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("2")
                }
            )

            CalculatorButton(
                text = "3",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("3")
                }
            )

            CalculatorButton(
                text = "+",
                backgroundColor = OperatorButtonColor,
                onClick = {
                    appendOperator("+")
                }
            )
        }

        CalculatorRow {
            CalculatorButton(
                text = "0",
                backgroundColor = NumberButtonColor,
                onClick = {
                    appendDigit("0")
                }
            )

            CalculatorButton(
                text = ".",
                backgroundColor = NumberButtonColor,
                onClick = ::appendDecimal
            )

            CalculatorButton(
                text = "⌫",
                backgroundColor = NumberButtonColor,
                onClick = ::deleteLastCharacter
            )

            CalculatorButton(
                text = "=",
                backgroundColor = EqualsButtonColor,
                textColor = Color(0xFF24213D),
                onClick = ::calculateResult
            )
        }
    }
}

@Composable
private fun PrivateDashboard(
    onLock: () -> Unit
) {
    var selectedTab by remember {
        mutableStateOf("Chats")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalculatorBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Private Messages",
                    color = MainTextColor,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Calculator Secret Chat",
                    color = SecondaryTextColor,
                    fontSize = 13.sp
                )
            }

            Button(
                onClick = onLock,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OperatorButtonColor,
                    contentColor = MainTextColor
                ),
                contentPadding = PaddingValues(
                    horizontal = 14.dp,
                    vertical = 8.dp
                )
            ) {
                Text(
                    text = "Lock",
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        when (selectedTab) {
            "Chats" -> {
                Text(
                    text = "Your conversations",
                    color = MainTextColor,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            NumberButtonColor,
                            CircleShape
                        )
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No conversations yet",
                            modifier = Modifier.fillMaxWidth(),
                            color = MainTextColor,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Add a friend to start a private conversation.",
                            modifier = Modifier.fillMaxWidth(),
                            color = SecondaryTextColor,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                selectedTab = "Friends"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ClearButtonColor,
                                contentColor = MainTextColor
                            )
                        ) {
                            Text(text = "Find people")
                        }
                    }
                }
            }

            "Friends" -> {
                Text(
                    text = "Friends",
                    color = MainTextColor,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            NumberButtonColor,
                            CircleShape
                        )
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No friends added",
                            modifier = Modifier.fillMaxWidth(),
                            color = MainTextColor,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Username search will be added with Supabase.",
                            modifier = Modifier.fillMaxWidth(),
                            color = SecondaryTextColor,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            "Settings" -> {
                Text(
                    text = "Private settings",
                    color = MainTextColor,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                PrivateSettingRow(
                    title = "Secret code",
                    subtitle = "Default code is active"
                )

                PrivateSettingRow(
                    title = "Account",
                    subtitle = "Supabase login will be added next"
                )

                PrivateSettingRow(
                    title = "Notifications",
                    subtitle = "Notification settings will be added later"
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrivateNavigationButton(
                title = "Chats",
                selected = selectedTab == "Chats",
                modifier = Modifier.weight(1f),
                onClick = {
                    selectedTab = "Chats"
                }
            )

            PrivateNavigationButton(
                title = "Friends",
                selected = selectedTab == "Friends",
                modifier = Modifier.weight(1f),
                onClick = {
                    selectedTab = "Friends"
                }
            )

            PrivateNavigationButton(
                title = "Settings",
                selected = selectedTab == "Settings",
                modifier = Modifier.weight(1f),
                onClick = {
                    selectedTab = "Settings"
                }
            )
        }
    }
}

@Composable
private fun PrivateNavigationButton(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) {
                ClearButtonColor
            } else {
                NumberButtonColor
            },
            contentColor = MainTextColor
        ),
        contentPadding = PaddingValues(
            horizontal = 4.dp,
            vertical = 12.dp
        )
    ) {
        Text(
            text = title,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun PrivateSettingRow(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = title,
            color = MainTextColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = subtitle,
            color = SecondaryTextColor,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CalculatorRow(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun RowScope.CalculatorButton(
    text: String,
    backgroundColor: Color,
    textColor: Color = MainTextColor,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = textColor
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = when {
                text == "AC" -> 30.sp
                text.length == 1 && text[0].isDigit() -> 40.sp
                else -> 34.sp
            },
            fontWeight = FontWeight.Normal
        )
    }
}

private class ExpressionParser(
    private val expression: String
) {
    private var position = 0

    fun parse(): Double {
        val value = parseExpression()
        skipSpaces()

        if (position < expression.length) {
            throw IllegalArgumentException("Invalid expression")
        }

        return value
    }

    private fun parseExpression(): Double {
        var value = parseTerm()

        while (true) {
            skipSpaces()

            if (match('+')) {
                value += parseTerm()
            } else if (match('-') || match('−')) {
                value -= parseTerm()
            } else {
                return value
            }
        }
    }

    private fun parseTerm(): Double {
        var value = parseFactor()

        while (true) {
            skipSpaces()

            if (match('*') || match('×')) {
                value *= parseFactor()
            } else if (match('/') || match('÷')) {
                val divisor = parseFactor()

                if (divisor == 0.0) {
                    throw ArithmeticException("Division by zero")
                }

                value /= divisor
            } else {
                return value
            }
        }
    }

    private fun parseFactor(): Double {
        skipSpaces()

        if (match('+')) {
            return parseFactor()
        }

        if (match('-') || match('−')) {
            return -parseFactor()
        }

        val value = if (match('(')) {
            val inside = parseExpression()

            if (!match(')')) {
                throw IllegalArgumentException("Missing closing bracket")
            }

            inside
        } else {
            parseNumber()
        }

        skipSpaces()

        return if (match('%')) {
            value / 100.0
        } else {
            value
        }
    }

    private fun parseNumber(): Double {
        skipSpaces()

        val start = position
        var decimalFound = false

        while (position < expression.length) {
            val character = expression[position]

            if (character == '.') {
                if (decimalFound) {
                    break
                }

                decimalFound = true
                position++
            } else if (character.isDigit()) {
                position++
            } else {
                break
            }
        }

        if (start == position) {
            throw IllegalArgumentException("Number expected")
        }

        return expression
            .substring(start, position)
            .toDouble()
    }

    private fun match(character: Char): Boolean {
        skipSpaces()

        return if (
            position < expression.length &&
            expression[position] == character
        ) {
            position++
            true
        } else {
            false
        }
    }

    private fun skipSpaces() {
        while (
            position < expression.length &&
            expression[position].isWhitespace()
        ) {
            position++
        }
    }
}