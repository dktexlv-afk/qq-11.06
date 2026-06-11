package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// Android CameraX, GPS location & Permission SDK imports
import android.Manifest
import android.annotation.SuppressLint
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices

@Composable
fun CameraPreview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview
                    )
                } catch (exc: Exception) {
                    exc.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
            previewView
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun DeployScreen(
    deployStep: Int,
    scannedStickerId: String?,
    takenPhotoUri: String?,
    onScanFinished: (String) -> Unit,
    onPhotoFinished: () -> Unit,
    onCoordinatesSubmitted: (Double, Double) -> Unit,
    onResetFlow: () -> Unit
) {
    // Permission states
    val cameraPermissionState = rememberPermissionState(permission = Manifest.permission.CAMERA)
    val locationPermissionState = rememberPermissionState(permission = Manifest.permission.ACCESS_FINE_LOCATION)

    var realLat by remember { mutableStateOf(56.9496) }
    var realLng by remember { mutableStateOf(24.1052) }
    var realAccuracy by remember { mutableStateOf(4.2f) }
    var isLocationLoaded by remember { mutableStateOf(false) }

    val context = LocalContext.current

    LaunchedEffect(deployStep, locationPermissionState.status.isGranted) {
        if (deployStep == 2 && locationPermissionState.status.isGranted) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        realLat = loc.latitude
                        realLng = loc.longitude
                        realAccuracy = loc.accuracy
                        isLocationLoaded = true
                    }
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }

    // Holographic status scanning line positions
    val infiniteTransition = rememberInfiniteTransition(label = "laser")
    val laserOffset by infiniteTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "laser"
    )

    var showManualField by remember { mutableStateOf(false) }
    var manualCodeInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // --- Step Stepper Bar Indicator ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            repeat(3) { stepIndex ->
                val progressColor = if (stepIndex <= deployStep) CyberPrimary else CyberBorder
                Box(
                    modifier = Modifier
                        .height(4.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (stepIndex <= deployStep) {
                                Brush.horizontalGradient(listOf(CyberPrimary, CyberSecondary))
                            } else {
                                Brush.horizontalGradient(listOf(CyberBorder, CyberBorder))
                            }
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- Holographic Viewfinder Scanner Canvas/Card Section ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, CyberBorder, RoundedCornerShape(24.dp))
                .testTag("stepper_viewfinder_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.5f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {

                // Contextual Coordinate Data HUD
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "SYS_OP_RUN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberTertiary,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "LAT: ${realLat.toString().take(7)}N",
                        fontSize = 10.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "LNG: ${realLng.toString().take(7)}E",
                        fontSize = 10.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(15.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "ЦЕЛЬ: QR_НОДА",
                        fontSize = 10.sp,
                        color = CyberPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    val statusOverlayText = if (deployStep == 0) "НЕ СВЯЗАН" else "СВЯЗАН"
                    val statusOverlayColor = if (deployStep == 0) CyberSecondary else CyberTertiary
                    Text(
                        text = "СТАТУС: $statusOverlayText",
                        fontSize = 10.sp,
                        color = statusOverlayColor,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // --- Viewfinder Graphic Overlay for Step 1 & 2 ---
                if (deployStep < 2) {
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .align(Alignment.Center)
                            .border(1.dp, CyberBorder.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    ) {
                        if (cameraPermissionState.status.isGranted) {
                            // Real back camera preview feed
                            CameraPreview(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            // Futuristic permission request block inside viewfinder
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CyberSurface.copy(alpha = 0.9f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NoPhotography,
                                        contentDescription = "Камера заблокирована",
                                        tint = CyberSecondary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "ТРЕБУЕТСЯ КАМЕРА",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Для сканирования стикера",
                                        fontSize = 9.sp,
                                        color = CyberTextSecondary,
                                        fontFamily = FontFamily.Monospace,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = { cameraPermissionState.launchPermissionRequest() },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "ПРЕДОСТАВИТЬ",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }

                        // Four neon corners markers
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Top Left Corner
                            Box(modifier = Modifier.size(24.dp).align(Alignment.TopStart).border(3.dp, CyberTertiary, RoundedCornerShape(topStart = 8.dp)))
                            // Top Right Corner
                            Box(modifier = Modifier.size(24.dp).align(Alignment.TopEnd).border(3.dp, CyberTertiary, RoundedCornerShape(topEnd = 8.dp)))
                            // Bottom Left Corner
                            Box(modifier = Modifier.size(24.dp).align(Alignment.BottomStart).border(3.dp, CyberTertiary, RoundedCornerShape(bottomStart = 8.dp)))
                            // Bottom Right Corner
                            Box(modifier = Modifier.size(24.dp).align(Alignment.BottomEnd).border(3.dp, CyberTertiary, RoundedCornerShape(bottomEnd = 8.dp)))

                            // Moving Laser Sweep animation line
                            val laserSweepY = laserOffset * 240f
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .offset(y = laserSweepY.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, CyberPrimary, Color.Transparent)
                                        )
                                    )
                                    .border(1.dp, CyberSecondary.copy(alpha = 0.5f))
                            )
                        }

                        // Stepper specific interactive trigger inside viewfinder
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 12.dp),
                            verticalArrangement = Arrangement.Bottom,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (deployStep == 0) {
                                Button(
                                    onClick = { onScanFinished("QQ-VEC-${(1000..9999).random()}") },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberTertiary.copy(alpha = 0.75f)),
                                    border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(CyberTertiary, CyberSecondary))),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("inner_scan_trigger")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = "Trigger Scan",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "СКАНИРОВАТЬ",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Button(
                                    onClick = onPhotoFinished,
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary.copy(alpha = 0.75f)),
                                    border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(CyberPrimary, CyberSecondary))),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("inner_photo_trigger")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = "Capture proof photo",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "СДЕЛАТЬ ФОТО",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // --- GPS coordinate linking step 3 View ---
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (locationPermissionState.status.isGranted) {
                            Icon(
                                imageVector = Icons.Default.PinDrop,
                                contentDescription = "GPS Lock",
                                tint = CyberTertiary,
                                modifier = Modifier
                                    .size(64.dp)
                                    .border(1.dp, CyberTertiary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "ГЕОЛОКАЦИЯ ПОДТВЕРЖДЕНА",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val accuracyStr = if (isLocationLoaded) "${realAccuracy.toString().take(4)}м" else "идет поиск..."
                            Text(
                                text = "Точность: $accuracyStr | Шир: ${realLat.toString().take(7)}, Долг: ${realLng.toString().take(7)}\nКоординаты успешно синхронизированы.",
                                fontSize = 11.sp,
                                color = CyberTextSecondary,
                                textAlign = TextAlign.Center,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            // Submit action deploying +25 coins
                            Button(
                                onClick = { onCoordinatesSubmitted(realLat, realLng) },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("deploy_submit_coordinates_button")
                                    .border(1.dp, CyberSecondary.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "ПРИВЯЗАТЬ НОДУ К РЕЕСТРУ (+25 QQ)",
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.GpsOff,
                                contentDescription = "GPS Off",
                                tint = CyberSecondary,
                                modifier = Modifier
                                    .size(64.dp)
                                    .border(1.dp, CyberSecondary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "ГЕОЛОКАЦИЯ ОТКЛЮЧЕНА",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Для точной привязки QR-ноды к глобальному реестру необходим доступ к вашей геолокации.",
                                fontSize = 11.sp,
                                color = CyberTextSecondary,
                                textAlign = TextAlign.Center,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = { locationPermissionState.launchPermissionRequest() },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "ПРЕДОСТАВИТЬ ДОСТУП К GPS",
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Stepper Card Description/Footer ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberBorder, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stepTitle = when (deployStep) {
                        0 -> "СВЯЗАТЬ ID АГЕНТА"
                        1 -> "ФОТО ПОДТВЕРЖДЕНИЯ"
                        else -> "СИНХРОНИЗАЦИЯ GPS"
                    }
                    Text(
                        text = stepTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .background(CyberPrimary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ШАГ ${deployStep + 1}/3",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val stepDesc = when (deployStep) {
                    0 -> "Отсканируйте QR-код на клейком стикере, чтобы зафиксировать его криптографический ID."
                    1 -> "Сделайте четкий снимок наклеенного стикера на месте размещения для отчета."
                    else -> "Дождитесь фиксации сигнала GPS. Это навсегда свяжет координаты."
                }
                Text(
                    text = stepDesc,
                    fontSize = 13.sp,
                    color = CyberTextSecondary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory,
                        contentDescription = "Cargo stock",
                        tint = CyberTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ЛИМИТ: осталось 3 из 5 размещений на сегодня",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberTertiary,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Manual entry override expandable block ---
        if (deployStep == 0) {
            if (!showManualField) {
                OutlinedButton(
                    onClick = { showManualField = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_entry_toggle"),
                    border = BorderStroke(1.dp, CyberBorder),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Keyboard, "Keyboard Override", tint = CyberTextSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "РУЧНОЙ ВВОД КОДА",
                        color = CyberTextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberSurfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = manualCodeInput,
                            onValueChange = { manualCodeInput = it },
                            placeholder = { Text("Код (например, QQ-921-X)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manual_code_input_field"),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                color = Color.White
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberPrimary,
                                unfocusedBorderColor = CyberBorder
                            )
                        )

                        Button(
                            onClick = {
                                if (manualCodeInput.isNotBlank()) {
                                    onScanFinished(manualCodeInput)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTertiary),
                            modifier = Modifier.testTag("manual_code_submit_button")
                        ) {
                            Icon(Icons.Default.ArrowForward, "Submit Manual Code")
                        }
                    }
                }
            }
        }
    }
}
