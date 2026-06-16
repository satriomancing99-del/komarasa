package id.komarasa.pos.features.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TactileNumpad(
    enteredPin: String,
    onPinChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val numpadRows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("CLEAR", "0", "⌫")
        )
        numpadRows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowKeys.forEach { key ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .background(
                                color = when (key) {
                                    "⌫", "CLEAR" -> Color(0xFFE5E7EB)
                                    else -> Color(0xFFF3F4F6)
                                },
                                shape = RoundedCornerShape(6.dp)
                            )
                            .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(6.dp))
                            .clickable {
                                when (key) {
                                    "CLEAR" -> onPinChange("")
                                    "⌫" -> {
                                        if (enteredPin.isNotEmpty()) {
                                            onPinChange(enteredPin.dropLast(1))
                                        }
                                    }
                                    else -> {
                                        if (enteredPin.length < 8) {
                                            onPinChange(enteredPin + key)
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}
