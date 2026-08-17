package com.example.ui.components

import android.Manifest
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.biometric.FaceDetectionResult
import com.example.biometric.RealFaceDetector
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonPurple
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraFaceScannerView(
    isScanning: Boolean,
    onScanTriggered: (Bitmap?) -> Unit,
    modifier: Modifier = Modifier
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var currentFaceDetection by remember { mutableStateOf(FaceDetectionResult(faceCount = 0, hasNoFace = true)) }
    var detectorWarningMessage by remember { mutableStateOf<String?>(null) }

    // Real-time camera frame face detection worker loop
    LaunchedEffect(previewViewRef, cameraPermissionState.status.isGranted) {
        if (!cameraPermissionState.status.isGranted) return@LaunchedEffect
        while (isActive) {
            val bitmap = previewViewRef?.bitmap
            if (bitmap != null && !bitmap.isRecycled) {
                val detection = RealFaceDetector.detectFaces(bitmap)
                currentFaceDetection = detection
                detectorWarningMessage = when {
                    detection.hasMultipleFaces -> "Multiple faces detected! Please ensure only one face is in view."
                    detection.faceCount == 1 -> null
                    else -> null
                }
            }
            delay(280) // 3-4 fps detection loop for fluid performance without CPU overhead
        }
    }

    // Laser scan animation
    val infiniteTransition = rememberInfiniteTransition(label = "LaserScan")
    val laserYRatio by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LaserY"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    // Pre-allocate canvas styling objects to prevent frame-by-frame GC allocations
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f) }
    val laserBrush = remember {
        Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                EmeraldGreen,
                ElectricCyan,
                EmeraldGreen,
                Color.Transparent
            )
        )
    }
    val laserGlowBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                EmeraldGreen.copy(alpha = 0.25f),
                Color.Transparent
            )
        )
    }
    val borderBrush = remember { Brush.verticalGradient(listOf(ElectricCyan, NeonPurple)) }
    val buttonBgBrush = remember { Brush.horizontalGradient(listOf(ElectricCyan, NeonPurple)) }
    val gridLineColor = remember { Color(0xFF1E293B).copy(alpha = 0.3f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.85f)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF070D19))
            .border(
                width = 2.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(24.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        // CameraX Preview Viewport or Permission Request Stream Placeholder
        if (cameraPermissionState.status.isGranted) {
            CameraXPreview(
                onPreviewReady = { previewViewRef = it },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Permission request prompt overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Camera Permission",
                    tint = ElectricCyan,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Live Video Stream Required",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Grant camera access to view live face scanner stream",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { cameraPermissionState.launchPermissionRequest() },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "Enable Camera Stream",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // HUD Overlay Canvas on top of Camera Stream
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Grid background lines
            val gridStep = 40.dp.toPx()
            var x = 0f
            while (x < width) {
                drawLine(
                    color = gridLineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
                x += gridStep
            }
            var y = 0f
            while (y < height) {
                drawLine(
                    color = gridLineColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
                y += gridStep
            }

            // Central Oval Reticle
            val ovalWidth = width * 0.65f
            val ovalHeight = height * 0.68f
            val left = (width - ovalWidth) / 2
            val top = (height - ovalHeight) / 2

            // Dynamic Reticle Color depending on Face Detection status
            val reticleColor = when {
                currentFaceDetection.hasMultipleFaces -> Color(0xFFEF4444) // Red for multiple faces
                currentFaceDetection.faceCount == 1 -> EmeraldGreen // Green for 1 valid face
                else -> ElectricCyan // Cyan for ready/scanning
            }

            // Draw Oval guide
            drawOval(
                color = reticleColor.copy(alpha = 0.35f * pulseAlpha),
                topLeft = Offset(left, top),
                size = Size(ovalWidth, ovalHeight),
                style = Stroke(
                    width = 3.dp.toPx(),
                    pathEffect = dashEffect
                )
            )

            // Dynamic Target Frame Bracket Corners
            val bracketLength = 36.dp.toPx()
            val bracketStroke = 4.dp.toPx()
            val bracketColor = if (isScanning) EmeraldGreen else reticleColor

            // Top-Left
            drawLine(bracketColor, Offset(left - 10f, top - 10f), Offset(left + bracketLength, top - 10f), bracketStroke)
            drawLine(bracketColor, Offset(left - 10f, top - 10f), Offset(left - 10f, top + bracketLength), bracketStroke)

            // Top-Right
            drawLine(bracketColor, Offset(left + ovalWidth + 10f, top - 10f), Offset(left + ovalWidth - bracketLength, top - 10f), bracketStroke)
            drawLine(bracketColor, Offset(left + ovalWidth + 10f, top - 10f), Offset(left + ovalWidth + 10f, top + bracketLength), bracketStroke)

            // Bottom-Left
            drawLine(bracketColor, Offset(left - 10f, top + ovalHeight + 10f), Offset(left + bracketLength, top + ovalHeight + 10f), bracketStroke)
            drawLine(bracketColor, Offset(left - 10f, top + ovalHeight + 10f), Offset(left - 10f, top + ovalHeight - bracketLength), bracketStroke)

            // Bottom-Right
            drawLine(bracketColor, Offset(left + ovalWidth + 10f, top + ovalHeight + 10f), Offset(left + ovalWidth - bracketLength, top + ovalHeight + 10f), bracketStroke)
            drawLine(bracketColor, Offset(left + ovalWidth + 10f, top + ovalHeight + 10f), Offset(left + ovalWidth + 10f, top + ovalHeight - bracketLength), bracketStroke)

            // Animated Laser Scan Bar
            val currentLaserY = top + (ovalHeight * laserYRatio)
            drawLine(
                brush = laserBrush,
                start = Offset(left - 20f, currentLaserY),
                end = Offset(left + ovalWidth + 20f, currentLaserY),
                strokeWidth = 5.dp.toPx()
            )

            // Laser glow fill under laser bar
            drawRect(
                brush = laserGlowBrush,
                topLeft = Offset(left, currentLaserY),
                size = Size(ovalWidth, 30.dp.toPx())
            )

            // Simulated Face Landmark Alignment Dots
            val centerX = width / 2f
            val centerY = height / 2f
            val dotColor = if (currentFaceDetection.faceCount == 1) EmeraldGreen else ElectricCyan.copy(alpha = 0.8f * pulseAlpha)

            // Eyes, Nose, Mouth landmark dots
            drawCircle(dotColor, 4.dp.toPx(), Offset(centerX - 40f, centerY - 50f))
            drawCircle(dotColor, 4.dp.toPx(), Offset(centerX + 40f, centerY - 50f))
            drawCircle(dotColor, 3.5f.dp.toPx(), Offset(centerX, centerY))
            drawCircle(dotColor, 4.dp.toPx(), Offset(centerX - 25f, centerY + 50f))
            drawCircle(dotColor, 4.dp.toPx(), Offset(centerX + 25f, centerY + 50f))
        }

        // Overlay status text banner at top of scanner frame
        val headerStatusText = when {
            isScanning -> "ANALYZING BIOMETRIC EMBEDDINGS..."
            currentFaceDetection.hasMultipleFaces -> "⚠️ MULTIPLE FACES DETECTED"
            currentFaceDetection.faceCount == 1 -> "✓ 1 FACE DETECTED (READY)"
            else -> "POSITION 1 FACE IN RETICLE"
        }

        val headerStatusColor = when {
            isScanning -> EmeraldGreen
            currentFaceDetection.hasMultipleFaces -> Color(0xFFEF4444)
            currentFaceDetection.faceCount == 1 -> EmeraldGreen
            else -> ElectricCyan
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0F172A).copy(alpha = 0.90f))
                .border(1.dp, headerStatusColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = headerStatusText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = headerStatusColor,
                letterSpacing = 1.sp
            )
        }

        // Multiple faces warning badge if present
        if (detectorWarningMessage != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF7F1D1D).copy(alpha = 0.95f))
                    .border(1.5.dp, Color(0xFFEF4444), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(22.dp))
                    Text(
                        text = detectorWarningMessage ?: "",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Bottom Scanner Action Button inside overlay
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
        ) {
            Button(
                onClick = {
                    val frameBitmap = previewViewRef?.bitmap
                    onScanTriggered(frameBitmap)
                },
                modifier = Modifier
                    .testTag("capture_face_button")
                    .height(54.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(buttonBgBrush),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "Authenticate Face",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (isScanning) "MATCHING BIOMETRICS..." else "AUTHENTICATE FACE",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

/**
 * CameraX PreviewView composable that binds the front camera feed to a PreviewView surface.
 */
@Composable
fun CameraXPreview(
    onPreviewReady: (PreviewView) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                scaleType = PreviewView.ScaleType.FILL_CENTER
                onPreviewReady(this)
            }
        },
        update = { previewView ->
            onPreviewReady(previewView)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    cameraProvider.unbindAll()

                    // Prefer front facing camera for face authentication, fallback to back camera if unavailable
                    val cameraSelector = when {
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                        else -> null
                    }

                    if (cameraSelector != null) {
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
        },
        modifier = modifier
    )
}
