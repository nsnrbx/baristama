package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PhotoSizeSelectLarge
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

private val RESIZE_PRESETS = listOf(
    320 to "320 px",
    512 to "512 px",
    768 to "768 px"
)

@Composable
fun PhotoCropResizeDialog(
    sourceUri: Uri,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val primaryColor = MaterialTheme.colorScheme.primary

    var baseBitmap by remember(sourceUri) { mutableStateOf<Bitmap?>(null) }
    var loadError by remember(sourceUri) { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    var rotationSteps by remember { mutableIntStateOf(0) } // 0, 1, 2, 3 (*90 deg)
    var zoom by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var previewSizePx by remember { mutableIntStateOf(0) }
    var targetSizePx by remember { mutableIntStateOf(512) }

    LaunchedEffect(sourceUri) {
        loadError = null
        baseBitmap = withContext(Dispatchers.IO) {
            decodeSampledOrientedBitmap(context, sourceUri, maxDim = 1400)
        }
        if (baseBitmap == null) {
            loadError = "Gagal memuat gambar dari perangkat."
        }
    }

    val rotatedBitmap = remember(baseBitmap, rotationSteps) {
        val src = baseBitmap ?: return@remember null
        if (rotationSteps % 4 == 0) {
            src
        } else {
            val matrix = Matrix().apply { postRotate((rotationSteps % 4) * 90f) }
            Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
        }
    }

    // Clamp offset whenever zoom, rotation, or viewport size changes
    fun clampOffset(dx: Float, dy: Float, currentZoom: Float): Pair<Float, Float> {
        val bmp = rotatedBitmap ?: return 0f to 0f
        if (previewSizePx <= 0) return 0f to 0f
        val baseScale = max(previewSizePx.toFloat() / bmp.width, previewSizePx.toFloat() / bmp.height)
        val totalScale = baseScale * currentZoom
        val maxX = ((bmp.width * totalScale - previewSizePx) / 2f).coerceAtLeast(0f)
        val maxY = ((bmp.height * totalScale - previewSizePx) / 2f).coerceAtLeast(0f)
        return dx.coerceIn(-maxX, maxX) to dy.coerceIn(-maxY, maxY)
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("Edit & Resize Foto Siswa") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Geser foto untuk mengatur posisi wajah, atur zoom, dan pilih ukuran resize sebelum diterapkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, primaryColor.copy(alpha = 0.6f)),
                    color = Color.Black,
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .onSizeChanged { size ->
                            previewSizePx = size.width
                            val (cx, cy) = clampOffset(offsetX, offsetY, zoom)
                            offsetX = cx
                            offsetY = cy
                        }
                ) {
                    val bmp = rotatedBitmap
                    when {
                        loadError != null -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = loadError.orEmpty(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        bmp == null -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color.White)
                            }
                        }

                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(bmp, zoom, previewSizePx) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            val (nx, ny) = clampOffset(
                                                offsetX + dragAmount.x,
                                                offsetY + dragAmount.y,
                                                zoom
                                            )
                                            offsetX = nx
                                            offsetY = ny
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Pratinjau edit foto siswa",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer(
                                            scaleX = zoom,
                                            scaleY = zoom,
                                            translationX = offsetX,
                                            translationY = offsetY
                                        )
                                )
                                // Subtle circular + grid guide so avatar & ID card framing are both clear
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val third = size.width / 3f
                                    val gridColor = Color.White.copy(alpha = 0.28f)
                                    drawLine(gridColor, Offset(third, 0f), Offset(third, size.height), strokeWidth = 1f)
                                    drawLine(gridColor, Offset(third * 2, 0f), Offset(third * 2, size.height), strokeWidth = 1f)
                                    drawLine(gridColor, Offset(0f, third), Offset(size.width, third), strokeWidth = 1f)
                                    drawLine(gridColor, Offset(0f, third * 2), Offset(size.width, third * 2), strokeWidth = 1f)
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.65f),
                                        radius = size.minDimension * 0.46f,
                                        style = Stroke(width = 2f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Zoom Slider
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = null, modifier = Modifier.size(16.dp), tint = primaryColor)
                            Text("Zoom / Crop", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Text("${(zoom * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = primaryColor, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = zoom,
                        onValueChange = { newZoom ->
                            zoom = newZoom
                            val (cx, cy) = clampOffset(offsetX, offsetY, newZoom)
                            offsetX = cx
                            offsetY = cy
                        },
                        valueRange = 1f..3f
                    )
                }

                // Output Resize Presets
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.PhotoSizeSelectLarge, contentDescription = null, modifier = Modifier.size(16.dp), tint = primaryColor)
                        Text("Ukuran Resize Output", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RESIZE_PRESETS.forEach { (px, label) ->
                            FilterChip(
                                selected = targetSizePx == px,
                                onClick = { targetSizePx = px },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Rotate & Reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            rotationSteps = (rotationSteps + 1) % 4
                            offsetX = 0f
                            offsetY = 0f
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Putar 90°")
                    }
                    OutlinedButton(
                        onClick = {
                            rotationSteps = 0
                            zoom = 1f
                            offsetX = 0f
                            offsetY = 0f
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bmp = rotatedBitmap ?: return@Button
                    val vp = previewSizePx.coerceAtLeast(240)
                    isSaving = true
                    scope.launch {
                        val savedUri = withContext(Dispatchers.IO) {
                            renderAndSaveCroppedSquare(
                                context = context,
                                bitmap = bmp,
                                previewSizePx = vp,
                                zoom = zoom,
                                offsetX = offsetX,
                                offsetY = offsetY,
                                targetSizePx = targetSizePx
                            )
                        }
                        isSaving = false
                        if (savedUri != null) {
                            onApply(savedUri)
                        } else {
                            loadError = "Gagal menyimpan hasil foto."
                        }
                    }
                },
                enabled = rotatedBitmap != null && !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("Menyimpan...")
                } else {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Terapkan Foto")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Batal")
            }
        }
    )
}

private fun decodeSampledOrientedBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sampleSize = 1
        while (origW / sampleSize > maxDim * 2 || origH / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val exifMatrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> exifMatrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> exifMatrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> exifMatrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> exifMatrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> exifMatrix.postScale(1f, -1f)
        }
        if (exifMatrix.isIdentity) raw else Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, exifMatrix, true)
    }.getOrNull()
}

private fun renderAndSaveCroppedSquare(
    context: Context,
    bitmap: Bitmap,
    previewSizePx: Int,
    zoom: Float,
    offsetX: Float,
    offsetY: Float,
    targetSizePx: Int
): String? {
    return runCatching {
        val outBitmap = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outBitmap)
        val baseScale = max(previewSizePx.toFloat() / bitmap.width, previewSizePx.toFloat() / bitmap.height)
        val totalScale = baseScale * zoom
        val ratio = targetSizePx.toFloat() / previewSizePx.toFloat()

        val matrix = Matrix().apply {
            postTranslate(-bitmap.width / 2f, -bitmap.height / 2f)
            postScale(totalScale * ratio, totalScale * ratio)
            postTranslate((targetSizePx / 2f) + offsetX * ratio, (targetSizePx / 2f) + offsetY * ratio)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bitmap, matrix, paint)

        val dir = File(context.filesDir, "member_photos").apply { mkdirs() }
        val outFile = File(dir, "member_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            outBitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
        }
        outBitmap.recycle()
        Uri.fromFile(outFile).toString()
    }.getOrNull()
}
