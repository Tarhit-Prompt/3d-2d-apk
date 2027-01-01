package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AssetRegistry
import com.example.model.EnvironmentMode
import com.example.model.ObjectType
import com.example.model.SceneObject
import com.example.ui.theme.BtnBorder
import com.example.ui.theme.IconActive
import com.example.ui.theme.IconDefault
import com.example.ui.theme.SpaceBgBottom
import com.example.ui.theme.SpaceBgTop
import com.example.ui.theme.TextMuted
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val CheckerDark = Color(0xFF1A1C22)
private val CheckerLight = Color(0xFF252832)

private fun DrawScope.drawCheckerboard(cellPx: Float = 6.dp.toPx()) {
    drawRect(CheckerDark)
    val cols = (size.width / cellPx).toInt() + 1
    val rows = (size.height / cellPx).toInt() + 1
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if ((r + c) % 2 == 0) {
                drawRect(
                    color = CheckerLight,
                    topLeft = Offset(c * cellPx, r * cellPx),
                    size = Size(cellPx, cellPx)
                )
            }
        }
    }
}

private fun tintColor(base: Color, factor: Float): Color {
    return Color(
        red = (base.red * factor).coerceIn(0f, 1f),
        green = (base.green * factor).coerceIn(0f, 1f),
        blue = (base.blue * factor).coerceIn(0f, 1f),
        alpha = base.alpha
    )
}

@Composable
fun LayerObjectThumbnail(
    obj: SceneObject,
    selected: Boolean,
    effectivelyVisible: Boolean,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) IconActive else BtnBorder
    val previewAlpha = (if (effectivelyVisible) 1f else 0.4f) * obj.opacity.coerceIn(0.15f, 1f)
    val baseTint = remember(obj.colorArgb) { Color(obj.colorArgb.toInt()) }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(CheckerDark)
            .border(if (selected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (obj.type == ObjectType.IMAGE_2D && obj.textureKey != null) {
            val imgBitmap = remember(obj.textureKey) {
                AssetRegistry.bitmaps[obj.textureKey]?.takeIf { !it.isRecycled }?.asImageBitmap()
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCheckerboard()
            }
            if (imgBitmap != null) {
                Image(
                    bitmap = imgBitmap,
                    contentDescription = "Preview of ${obj.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(previewAlpha)
                )
            }
        } else if (obj.type == ObjectType.MODEL_3D) {
            val mesh = remember(obj.meshKey) { obj.meshKey?.let { AssetRegistry.meshes[it] } }
            val imgBitmap = remember(obj.textureKey) {
                obj.textureKey?.let { AssetRegistry.bitmaps[it]?.takeIf { b -> !b.isRecycled }?.asImageBitmap() }
            }
            if (imgBitmap != null) {
                Image(
                    bitmap = imgBitmap,
                    contentDescription = "Texture of ${obj.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(previewAlpha * 0.72f)
                )
            }
            // Fast 3D isometric wireframe silhouette sampled directly from imported mesh geometry
            val projectedSegments = remember(obj.meshKey, mesh) {
                if (mesh == null || mesh.positions.size < 9 || mesh.indices.size < 3) {
                    emptyList<Pair<Offset, Offset>>()
                } else {
                    val minB = mesh.minBounds
                    val maxB = mesh.maxBounds
                    val cx = (minB.x + maxB.x) * 0.5f
                    val cy = (minB.y + maxB.y) * 0.5f
                    val cz = (minB.z + maxB.z) * 0.5f
                    val extent = max(0.001f, max(maxB.x - minB.x, max(maxB.y - minB.y, maxB.z - minB.z)))
                    val yaw = 0.62f
                    val pitch = 0.42f
                    val cyaw = cos(yaw); val syaw = sin(yaw)
                    val cp = cos(pitch); val sp = sin(pitch)

                    fun proj(vi: Int): Offset {
                        val pi = vi * 3
                        val x = (mesh.positions[pi] - cx) / extent
                        val y = (mesh.positions[pi + 1] - cy) / extent
                        val z = (mesh.positions[pi + 2] - cz) / extent
                        val rx = x * cyaw + z * syaw
                        val rz = -x * syaw + z * cyaw
                        val ry = y * cp - rz * sp
                        return Offset(0.5f + rx * 0.68f, 0.52f - ry * 0.68f)
                    }

                    val triCount = mesh.indices.size / 3
                    val step = max(1, triCount / 90)
                    val segs = ArrayList<Pair<Offset, Offset>>(min(triCount, 90) * 3)
                    var t = 0
                    while (t < triCount) {
                        val base = t * 3
                        val a = mesh.indices[base]
                        val b = mesh.indices[base + 1]
                        val c = mesh.indices[base + 2]
                        if (a * 3 + 2 < mesh.positions.size &&
                            b * 3 + 2 < mesh.positions.size &&
                            c * 3 + 2 < mesh.positions.size
                        ) {
                            val pa = proj(a)
                            val pb = proj(b)
                            val pc = proj(c)
                            segs.add(pa to pb)
                            segs.add(pb to pc)
                            segs.add(pc to pa)
                        }
                        t += step
                    }
                    segs
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(previewAlpha)
            ) {
                if (imgBitmap == null) {
                    drawRect(
                        Brush.verticalGradient(listOf(Color(0xFF1D1F26), Color(0xFF15161B)))
                    )
                }
                if (projectedSegments.isNotEmpty()) {
                    val lineCol = tintColor(baseTint, 1.05f).copy(alpha = 0.92f)
                    val w = this.size.width
                    val h = this.size.height
                    for ((p1, p2) in projectedSegments) {
                        drawLine(
                            color = lineCol,
                            start = Offset(p1.x * w, p1.y * h),
                            end = Offset(p2.x * w, p2.y * h),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                } else {
                    drawCubeThumb(baseTint)
                }
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(previewAlpha)
            ) {
                drawCheckerboard()
                when (obj.type) {
                    ObjectType.CUBE -> drawCubeThumb(baseTint)
                    ObjectType.SPHERE -> drawSphereThumb(baseTint)
                    ObjectType.CYLINDER -> drawCylinderThumb(baseTint)
                    ObjectType.CONE -> drawConeThumb(baseTint)
                    ObjectType.TORUS -> drawTorusThumb(baseTint)
                    ObjectType.PLANE -> drawPlaneThumb(baseTint)
                    ObjectType.IMAGE_2D -> drawPlaneThumb(baseTint)
                    ObjectType.MODEL_3D -> drawCubeThumb(baseTint)
                }
            }
        }

        // Subtle type corner badge for instant visual scanning
        if (obj.opacity < 0.99f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 3.dp, vertical = 0.5.dp)
            ) {
                Text(
                    text = "${(obj.opacity * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                    color = IconActive
                )
            }
        }
    }
}

@Composable
fun LayerGroupThumbnail(
    childCount: Int,
    visible: Boolean,
    size: Dp = 40.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF202229))
            .border(1.dp, BtnBorder, RoundedCornerShape(8.dp))
            .alpha(if (visible) 1f else 0.45f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = this.size.width
            val h = this.size.height
            val folderPath = Path().apply {
                moveTo(w * 0.08f, h * 0.22f)
                lineTo(w * 0.38f, h * 0.22f)
                lineTo(w * 0.48f, h * 0.34f)
                lineTo(w * 0.92f, h * 0.34f)
                lineTo(w * 0.92f, h * 0.84f)
                lineTo(w * 0.08f, h * 0.84f)
                close()
            }
            drawPath(folderPath, color = Color(0xFF343844))
            drawPath(
                folderPath,
                color = IconDefault,
                style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(2.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF2E3038))
                .padding(horizontal = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$childCount",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = IconActive
            )
        }
    }
}

@Composable
fun CameraLayerThumbnail(
    visible: Boolean,
    size: Dp = 40.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.verticalGradient(listOf(SpaceBgTop, SpaceBgBottom)))
            .border(1.dp, BtnBorder, RoundedCornerShape(8.dp))
            .alpha(if (visible) 1f else 0.45f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = this.size.width
            val h = this.size.height
            // Camera body
            drawRoundRect(
                color = IconDefault,
                topLeft = Offset(w * 0.14f, h * 0.32f),
                size = Size(w * 0.46f, h * 0.38f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                style = Stroke(width = 1.4.dp.toPx())
            )
            // Lens cone / frustum
            val frustum = Path().apply {
                moveTo(w * 0.60f, h * 0.43f)
                lineTo(w * 0.88f, h * 0.25f)
                lineTo(w * 0.88f, h * 0.77f)
                lineTo(w * 0.60f, h * 0.59f)
                close()
            }
            drawPath(frustum, color = IconActive.copy(alpha = 0.20f))
            drawPath(frustum, color = IconActive, style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round))
        }
    }
}

@Composable
fun EnvironmentLayerThumbnail(
    mode: EnvironmentMode,
    size: Dp = 40.dp
) {
    val bgBrush = when (mode) {
        EnvironmentMode.NATURAL -> Brush.verticalGradient(
            listOf(Color(0xFF2E6EC2), Color(0xFF8AB8E6), Color(0xFF3E5E35))
        )
        EnvironmentMode.CUSTOM_MODEL -> Brush.verticalGradient(
            listOf(Color(0xFF232632), Color(0xFF17181E))
        )
        EnvironmentMode.DEFAULT -> Brush.verticalGradient(
            listOf(SpaceBgTop, SpaceBgBottom)
        )
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(bgBrush)
            .border(1.dp, BtnBorder, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
            val w = this.size.width
            val h = this.size.height
            if (mode == EnvironmentMode.DEFAULT) {
                val horizon = h * 0.65f
                drawLine(Color(0xFF3E4560), Offset(0f, horizon), Offset(w, horizon), 1.dp.toPx())
                drawLine(Color(0xFF3E4560), Offset(w * 0.5f, horizon), Offset(w * 0.1f, h), 0.9.dp.toPx())
                drawLine(Color(0xFF3E4560), Offset(w * 0.5f, horizon), Offset(w * 0.9f, h), 0.9.dp.toPx())
            }
        }
    }
}

private fun DrawScope.drawCubeThumb(tint: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = w * 0.32f
    val dx = r * 0.86f
    val dy = r * 0.48f

    val top = Offset(cx, cy - r)
    val tr = Offset(cx + dx, cy - dy)
    val tl = Offset(cx - dx, cy - dy)
    val mid = Offset(cx, cy)
    val br = Offset(cx + dx, cy + dy)
    val bl = Offset(cx - dx, cy + dy)
    val bot = Offset(cx, cy + r)

    val topFace = Path().apply {
        moveTo(top.x, top.y); lineTo(tr.x, tr.y); lineTo(mid.x, mid.y); lineTo(tl.x, tl.y); close()
    }
    val leftFace = Path().apply {
        moveTo(tl.x, tl.y); lineTo(mid.x, mid.y); lineTo(bot.x, bot.y); lineTo(bl.x, bl.y); close()
    }
    val rightFace = Path().apply {
        moveTo(mid.x, mid.y); lineTo(tr.x, tr.y); lineTo(br.x, br.y); lineTo(bot.x, bot.y); close()
    }
    drawPath(topFace, tintColor(tint, 1.08f))
    drawPath(leftFace, tintColor(tint, 0.78f))
    drawPath(rightFace, tintColor(tint, 0.56f))
    val edge = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round)
    drawPath(topFace, Color.White.copy(alpha = 0.25f), style = edge)
    drawPath(leftFace, Color.White.copy(alpha = 0.14f), style = edge)
    drawPath(rightFace, Color.White.copy(alpha = 0.14f), style = edge)
}

private fun DrawScope.drawSphereThumb(tint: Color) {
    val radius = size.minDimension * 0.34f
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val highlight = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f), tint, tintColor(tint, 0.35f)),
            center = highlight,
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.22f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.dp.toPx())
    )
}

private fun DrawScope.drawCylinderThumb(tint: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val rx = w * 0.25f
    val ry = h * 0.09f
    val topY = h * 0.26f
    val botY = h * 0.74f

    val body = Path().apply {
        moveTo(cx - rx, topY)
        lineTo(cx - rx, botY)
        quadraticTo(cx, botY + ry * 1.4f, cx + rx, botY)
        lineTo(cx + rx, topY)
        close()
    }
    drawPath(
        body,
        Brush.horizontalGradient(
            listOf(tintColor(tint, 0.88f), tintColor(tint, 0.52f)),
            startX = cx - rx,
            endX = cx + rx
        )
    )
    drawOval(
        color = tintColor(tint, 1.08f),
        topLeft = Offset(cx - rx, topY - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        color = Color.White.copy(alpha = 0.24f),
        topLeft = Offset(cx - rx, topY - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 1.dp.toPx())
    )
}

private fun DrawScope.drawConeThumb(tint: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val rx = w * 0.28f
    val topY = h * 0.20f
    val botY = h * 0.75f
    val cone = Path().apply {
        moveTo(cx, topY)
        lineTo(cx - rx, botY)
        quadraticTo(cx, botY + h * 0.10f, cx + rx, botY)
        close()
    }
    drawPath(
        cone,
        Brush.horizontalGradient(
            listOf(tintColor(tint, 1.05f), tintColor(tint, 0.48f)),
            startX = cx - rx,
            endX = cx + rx
        )
    )
    drawPath(cone, Color.White.copy(alpha = 0.20f), style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round))
}

private fun DrawScope.drawTorusThumb(tint: Color) {
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val rx = size.width * 0.30f
    val ry = size.height * 0.19f
    drawOval(
        color = tintColor(tint, 0.45f),
        topLeft = Offset(center.x - rx, center.y - ry + 2.dp.toPx()),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 6.5.dp.toPx())
    )
    drawOval(
        color = tintColor(tint, 0.98f),
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 5.5.dp.toPx())
    )
    drawOval(
        color = Color.White.copy(alpha = 0.25f),
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawPlaneThumb(tint: Color) {
    val w = size.width
    val h = size.height
    val p = Path().apply {
        moveTo(w * 0.5f, h * 0.28f)
        lineTo(w * 0.86f, h * 0.50f)
        lineTo(w * 0.5f, h * 0.72f)
        lineTo(w * 0.14f, h * 0.50f)
        close()
    }
    drawPath(p, tintColor(tint, 0.92f))
    drawPath(p, Color.White.copy(alpha = 0.28f), style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round))
}
