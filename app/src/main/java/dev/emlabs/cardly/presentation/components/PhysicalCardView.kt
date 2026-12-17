package dev.emlabs.cardly.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.emlabs.cardly.R
import dev.emlabs.cardly.presentation.theme.CardlyTheme
import dev.emlabs.cardly.presentation.theme.FigtreeFontFamily

/**
 * Tarjeta física interactiva diseñada 100% en Jetpack Compose.
 * Proporción ISO/IEC 7810 (1.586:1), fondo con gradiente geométrico, chip minimalista,
 * dos círculos superpuestos abstractos y entrada de 16 dígitos con [TextFieldState].
 */
@Composable
fun PhysicalCardView(
    cardDigits: String,
    onCardDigitsChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val textFieldState = rememberTextFieldState(initialText = cardDigits)

    LaunchedEffect(cardDigits) {
        if (textFieldState.text.toString() != cardDigits) {
            textFieldState.setTextAndPlaceCursorAtEnd(cardDigits)
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { current ->
            if (current != cardDigits) {
                onCardDigitsChange(current)
            }
        }
    }

    val digitsOnlyTransformation = remember {
        InputTransformation {
            val filtered = asCharSequence().filter { it.isDigit() }.take(16)
            if (filtered.toString() != asCharSequence().toString()) {
                replace(0, length, filtered.toString())
            }
        }
    }

    val cardNumberOutputTransformation = remember {
        OutputTransformation {
            if (length > 12) insert(12, " ")
            if (length > 8) insert(8, " ")
            if (length > 4) insert(4, " ")
        }
    }

    val cardGradient = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF1E293B),
                Color(0xFF0F172A),
                Color(0xFF334155)
            )
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.586f),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(cardGradient)
        ) {
            val textScale = (maxWidth.value / 320f).coerceIn(0.95f, 1.40f)

            // Subtle decorative geometric glow (100% Compose Canvas, no external artwork)
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0xFFFD5209).copy(alpha = 0.22f),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.88f, size.height * 0.15f)
                )
                drawCircle(
                    color = Color(0xFFFF8F00).copy(alpha = 0.14f),
                    radius = size.minDimension * 0.55f,
                    center = Offset(size.width * 0.12f, size.height * 0.92f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.app_name),
                        fontFamily = FigtreeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (20f * textScale).sp,
                        color = Color.White,
                        maxLines = 1
                    )

                    Text(
                        text = "${cardDigits.length}/16",
                        fontFamily = FigtreeFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = (12f * textScale).sp,
                        color = Color.White.copy(alpha = 0.75f),
                        maxLines = 1
                    )
                }

                // Minimalist metallic chip
                CardChip(modifier = Modifier.size(width = 40.dp, height = 28.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "NÚMERO DE TARJETA",
                        fontFamily = FigtreeFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = (10f * textScale).sp,
                        letterSpacing = 1.sp,
                        color = Color.White.copy(alpha = 0.70f),
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    BasicTextField(
                        state = textFieldState,
                        enabled = enabled,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        inputTransformation = digitsOnlyTransformation,
                        outputTransformation = cardNumberOutputTransformation,
                        cursorBrush = SolidColor(Color.White),
                        textStyle = TextStyle(
                            fontFamily = FigtreeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (20f * textScale).sp,
                            color = Color.White,
                            letterSpacing = 1.5.sp
                        ),
                        decorator = TextFieldDecorator { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (textFieldState.text.isEmpty()) {
                                    Text(
                                        text = "0000 0000 0000 0000",
                                        fontFamily = FigtreeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (20f * textScale).sp,
                                        color = Color.White.copy(alpha = 0.35f),
                                        letterSpacing = 1.5.sp,
                                        maxLines = 1
                                    )
                                }
                                innerTextField()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EMLABS CARD",
                        fontFamily = FigtreeFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (11f * textScale).sp,
                        letterSpacing = 1.2.sp,
                        color = Color.White.copy(alpha = 0.70f),
                        maxLines = 1
                    )

                    // Two abstract overlapping circles evoking a card network mark
                    OverlappingCardCircles(modifier = Modifier.size(width = 44.dp, height = 26.dp))
                }
            }
        }
    }
}

@Composable
private fun CardChip(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF6D365), Color(0xFFD4A346))
            ),
            cornerRadius = radius
        )
        val lineColor = Color(0xFF7C5A1A).copy(alpha = 0.45f)
        val stroke = 1.dp.toPx()
        drawLine(lineColor, Offset(0f, size.height * 0.35f), Offset(size.width, size.height * 0.35f), stroke)
        drawLine(lineColor, Offset(0f, size.height * 0.65f), Offset(size.width, size.height * 0.65f), stroke)
        drawLine(lineColor, Offset(size.width * 0.35f, 0f), Offset(size.width * 0.35f, size.height), stroke)
        drawLine(lineColor, Offset(size.width * 0.65f, 0f), Offset(size.width * 0.65f, size.height), stroke)
        drawRoundRect(
            color = lineColor,
            size = Size(size.width, size.height),
            cornerRadius = radius,
            style = Stroke(width = stroke)
        )
    }
}

@Composable
private fun OverlappingCardCircles(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = size.height / 2f
        drawCircle(
            color = Color(0xFFEB001B).copy(alpha = 0.90f),
            radius = r,
            center = Offset(r, size.height / 2f)
        )
        drawCircle(
            color = Color(0xFFF79E1B).copy(alpha = 0.85f),
            radius = r,
            center = Offset(size.width - r, size.height / 2f)
        )
    }
}

@Preview(name = "Physical Card - Filled", showBackground = true)
@Composable
private fun PhysicalCardFilledPreview() {
    CardlyTheme {
        PhysicalCardView(
            cardDigits = "5241890012345678",
            onCardDigitsChange = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Physical Card - Empty", showBackground = true)
@Composable
private fun PhysicalCardEmptyPreview() {
    CardlyTheme {
        PhysicalCardView(
            cardDigits = "",
            onCardDigitsChange = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
