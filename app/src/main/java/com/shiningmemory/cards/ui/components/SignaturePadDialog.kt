package com.shiningmemory.cards.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.shiningmemory.cards.model.NormalizedPoint
import com.shiningmemory.cards.model.SignatureStroke
import com.shiningmemory.cards.ui.theme.appleCorner

/**
 * Shared canonical aspect ratio between SignaturePadDialog and the signature strip on HolographicMemoryCard,
 * combined with isotropic uniform scaling so handwritten characters are never compressed or stretched.
 */
const val SIGNATURE_PAD_ASPECT = 3.4f

@Composable
fun SignaturePadDialog(
    initialStrokes: List<SignatureStroke>,
    onDismiss: () -> Unit,
    onConfirm: (List<SignatureStroke>) -> Unit
) {
    val strokes = remember { mutableStateListOf<SignatureStroke>().apply { addAll(initialStrokes) } }
    var activePoints by remember { mutableStateOf<List<NormalizedPoint>>(emptyList()) }

    val dialogShape = appleCorner(24.dp)
    val padShape = appleCorner(16.dp)
    val btnShape = appleCorner(12.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = dialogShape,
            color = Color(0xFF131722)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "手写专属签名",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "在下方横条区域内书写，将以 1:1 真实比例印制于卡片签名栏",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(SIGNATURE_PAD_ASPECT)
                        .clip(padShape)
                        .background(Color(0xFFFAF9F5), padShape)
                        .border(1.dp, Color(0xFFD6CFC0), padShape)
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val current = mutableListOf(
                                    NormalizedPoint(
                                        (down.position.x / size.width).coerceIn(0f, 1f),
                                        (down.position.y / size.height).coerceIn(0f, 1f)
                                    )
                                )
                                activePoints = current.toList()
                                do {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (change.pressed) {
                                        val pt = NormalizedPoint(
                                            (change.position.x / size.width).coerceIn(0f, 1f),
                                            (change.position.y / size.height).coerceIn(0f, 1f)
                                        )
                                        // Filter out redundant sub-pixel points to keep stroke data lightweight
                                        val last = current.last()
                                        if (kotlin.math.hypot(pt.x - last.x, pt.y - last.y) > 0.004f) {
                                            current.add(pt)
                                            activePoints = current.toList()
                                        }
                                        change.consume()
                                    }
                                } while (event.changes.any { it.pressed })

                                if (current.isNotEmpty()) {
                                    strokes.add(SignatureStroke(current.toList()))
                                }
                                activePoints = emptyList()
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val baseY = size.height * 0.80f
                        drawLine(
                            color = Color(0xFFCBD5E1),
                            start = Offset(size.width * 0.07f, baseY),
                            end = Offset(size.width * 0.94f, baseY),
                            strokeWidth = 2.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)
                        )

                        val strokeWidthPx = (size.height * 0.052f).coerceIn(4f, 8.5f)
                        val allStrokes = if (activePoints.isNotEmpty()) {
                            strokes + SignatureStroke(activePoints)
                        } else {
                            strokes.toList()
                        }

                        allStrokes.forEach { stroke ->
                            val pts = stroke.points
                            if (pts.size == 1) {
                                drawCircle(
                                    color = Color(0xFF11151E),
                                    radius = strokeWidthPx * 0.55f,
                                    center = Offset(pts[0].x * size.width, pts[0].y * size.height)
                                )
                            } else if (pts.size > 1) {
                                val path = Path().apply {
                                    moveTo(pts[0].x * size.width, pts[0].y * size.height)
                                    for (i in 1 until pts.size) {
                                        val prev = pts[i - 1]
                                        val curr = pts[i]
                                        quadraticTo(
                                            prev.x * size.width,
                                            prev.y * size.height,
                                            (prev.x + curr.x) * 0.5f * size.width,
                                            (prev.y + curr.y) * 0.5f * size.height
                                        )
                                    }
                                    val last = pts.last()
                                    lineTo(last.x * size.width, last.y * size.height)
                                }
                                drawPath(
                                    path = path,
                                    color = Color(0xFF11151E),
                                    style = Stroke(
                                        width = strokeWidthPx,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }

                    if (strokes.isEmpty() && activePoints.isEmpty()) {
                        Text(
                            text = "在此处签名...",
                            color = Color(0xFFA0AEC0),
                            fontSize = 15.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (strokes.isNotEmpty()) {
                                    strokes.removeAt(strokes.lastIndex)
                                }
                            },
                            enabled = strokes.isNotEmpty(),
                            shape = btnShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("撤销", color = Color(0xFFE2E8F0), fontSize = 13.sp)
                        }
                        TextButton(
                            onClick = { strokes.clear() },
                            enabled = strokes.isNotEmpty(),
                            shape = btnShape
                        ) {
                            Text("清空", color = Color(0xFFF87171), fontSize = 13.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = onDismiss,
                            shape = btnShape
                        ) {
                            Text("取消", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        }
                        Button(
                            onClick = { onConfirm(strokes.toList()) },
                            shape = btnShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF4B728),
                                contentColor = Color(0xFF111318)
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("应用签名", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
