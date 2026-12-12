package com.example.dice_app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.theme.SpaceGroteskFamily

@Composable
fun EventPassDialog(
    event: DiceEvent,
    profile: StudentProfile,
    onDismiss: () -> Unit
) {
    val passCode = "DICE-${event.id.uppercase()}-${profile.rollNumber.takeLast(4).ifBlank { "0001" }}"

    Dialog(onDismissRequest = onDismiss) {
        HazardBorderCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderWidth = 5.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DiceWordmarkLogo(
                        onDarkSurface = true,
                        modifier = Modifier.height(26.dp)
                    )
                    DiceTagChip(
                        text = "EVENT PASS",
                        backgroundColor = Color(0xFFDCFCE7)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = event.title,
                    color = Color(0xFFFAF8F4),
                    fontSize = 18.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 23.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${event.shortDateTime} · ${event.venue}",
                    color = Color(0xFFA1A1AA),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(thickness = 1.dp, color = Color(0xFF27272A))
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ATTENDEE", color = Color(0xFFA1A1AA), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(profile.name, color = Color(0xFFFAF8F4), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("${profile.rollNumber} · ${profile.department}", color = Color(0xFFD4D4D8), fontSize = 12.sp)
                    }
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFAF8F4)
                    ) {
                        Box(modifier = Modifier.padding(6.dp)) {
                            PassMatrixGraphic(seed = passCode)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF18181B)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PASS ID", color = Color(0xFFA1A1AA), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Text(
                            text = passCode,
                            color = Color(0xFFFACC15),
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color(0xFFFAF8F4)
                    )
                ) {
                    Text("Done", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun PassMatrixGraphic(seed: String) {
    Canvas(modifier = Modifier.size(52.dp)) {
        val cells = 7
        val cellSize = size.width / cells
        val hash = seed.hashCode()
        for (r in 0 until cells) {
            for (c in 0 until cells) {
                val isCorner = (r < 2 && c < 2) || (r < 2 && c >= cells - 2) || (r >= cells - 2 && c < 2)
                val bit = ((hash ushr ((r * cells + c) % 31)) and 1) == 1
                if (isCorner || bit) {
                    drawRect(
                        color = Color(0xFF111113),
                        topLeft = Offset(c * cellSize, r * cellSize),
                        size = Size(cellSize * 0.86f, cellSize * 0.86f)
                    )
                }
            }
        }
    }
}
