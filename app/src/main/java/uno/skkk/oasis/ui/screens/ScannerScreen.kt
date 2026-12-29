package uno.skkk.oasis.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveFilledIconButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import java.net.URI
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.min

@Composable
fun ScannerScreen(
    onBack: () -> Unit,
    onScanned: (String) -> Unit,
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var message by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (!granted) message = "需要相机权限"
    }
    val latestOnScanned = rememberUpdatedState(onScanned)

    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        if (hasPermission) {
            CameraQrPreview(
                modifier = Modifier.fillMaxSize(),
                onRawCode = { raw ->
                    val deviceId = extractDeviceIdFromQr(raw)
                    if (deviceId != null) {
                        latestOnScanned.value(deviceId)
                    } else {
                        message = "未识别到有效设备 ID"
                    }
                },
                onError = { error -> message = error },
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AdaptiveText(
                    text = "需要相机权限",
                    style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                    color = Color.White,
                )
                AdaptiveButton(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    prominent = true,
                ) {
                    AdaptiveText(
                        text = "授权",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = Color.White,
                    )
                }
            }
        }

        val primary = adaptivePrimaryColor()
        Canvas(modifier = Modifier.fillMaxSize()) {
            val side = min(size.width * 0.72f, size.height * 0.48f)
            val rect = Rect(
                left = (size.width - side) / 2f,
                top = (size.height - side) / 2f,
                right = (size.width + side) / 2f,
                bottom = (size.height + side) / 2f,
            )
            val full = Path().apply { addRect(Rect(0f, 0f, size.width, size.height)) }
            val hole = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        rect,
                        CornerRadius(28.dp.toPx()),
                    ),
                )
            }
            val overlay = Path.combine(PathOperation.Difference, full, hole)
            drawPath(overlay, Color.Black.copy(alpha = 0.55f))
            val corner = 34.dp.toPx()
            val stroke = 5.dp.toPx()
            fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
                drawLine(primary, Offset(x1, y1), Offset(x2, y2), strokeWidth = stroke, cap = StrokeCap.Round)
            }
            line(rect.left, rect.top + corner, rect.left, rect.top)
            line(rect.left, rect.top, rect.left + corner, rect.top)
            line(rect.right - corner, rect.top, rect.right, rect.top)
            line(rect.right, rect.top, rect.right, rect.top + corner)
            line(rect.left, rect.bottom - corner, rect.left, rect.bottom)
            line(rect.left, rect.bottom, rect.left + corner, rect.bottom)
            line(rect.right - corner, rect.bottom, rect.right, rect.bottom)
            line(rect.right, rect.bottom, rect.right, rect.bottom - corner)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.18f),
                topLeft = rect.topLeft,
                size = Size(rect.width, rect.height),
                cornerRadius = CornerRadius(28.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdaptiveFilledIconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp),
            ) {
                AdaptiveIcon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "返回",
                    modifier = Modifier.size(20.dp),
                    tint = adaptiveOnSurfaceColor(),
                )
            }
            Spacer(Modifier.width(8.dp))
            AdaptiveText(
                text = "扫描二维码",
                style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                color = Color.White,
            )
        }

        val currentMessage = message
        if (currentMessage != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 40.dp),
            ) {
                InfoBanner(message = currentMessage, onClick = { message = null })
            }
        }
    }
}

@Composable
private fun CameraQrPreview(
    modifier: Modifier,
    onRawCode: (String) -> Unit,
    onError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val handled = remember { AtomicBoolean(false) }
    val latestOnRawCode = rememberUpdatedState(onRawCode)
    val latestOnError = rememberUpdatedState(onError)

    AndroidView(
        factory = { previewView },
        modifier = modifier,
    )

    DisposableEffect(lifecycleOwner) {
        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_QR_CODE,
                    Barcode.FORMAT_CODE_128,
                    Barcode.FORMAT_CODE_39,
                    Barcode.FORMAT_DATA_MATRIX,
                )
                .build(),
        )
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var boundProvider: ProcessCameraProvider? = null

        providerFuture.addListener(
            {
                try {
                    val provider = providerFuture.get()
                    boundProvider = provider
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    analysis.setAnalyzer(mainExecutor) { imageProxy: ImageProxy ->
                        val mediaImage = imageProxy.image
                        if (mediaImage == null) {
                            imageProxy.close()
                            return@setAnalyzer
                        }
                        val input = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees,
                        )
                        scanner.process(input)
                            .addOnSuccessListener(mainExecutor) { barcodes ->
                                if (!handled.get()) {
                                    val raw = barcodes.firstNotNullOfOrNull { barcode ->
                                        barcode.rawValue?.takeIf { it.isNotBlank() }
                                    }
                                    if (raw != null) {
                                        val id = extractDeviceIdFromQr(raw)
                                        if (id != null) {
                                            handled.set(true)
                                            latestOnRawCode.value(raw)
                                        } else {
                                            latestOnError.value("未识别到有效设备 ID")
                                        }
                                    }
                                }
                            }
                            .addOnFailureListener(mainExecutor) { error ->
                                latestOnError.value("无法识别二维码")
                            }
                            .addOnCompleteListener { imageProxy.close() }
                    }
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis,
                    )
                } catch (error: Exception) {
                    latestOnError.value("无法打开相机")
                }
            },
            mainExecutor,
        )

        onDispose {
            runCatching { boundProvider?.unbindAll() }
            scanner.close()
        }
    }
}

/** 与旧 Flutter 版一致的设备二维码解析：支持纯 ID、?id/?did/?deviceId 与路径末段。 */
fun extractDeviceIdFromQr(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    var candidate: String? = null

    runCatching { URI(trimmed) }.getOrNull()?.let { uri ->
        val query = uri.rawQuery
        if (!query.isNullOrBlank()) {
            val params = query.split('&').mapNotNull { part ->
                val index = part.indexOf('=')
                if (index <= 0) null else part.substring(0, index) to part.substring(index + 1)
            }.toMap()
            val keys = listOf("did", "deviceId", "device_id", "id")
            candidate = keys.firstNotNullOfOrNull { key ->
                params[key]?.trim()?.takeIf { it.isNotEmpty() }
            }
        }
        if (candidate == null) {
            val segments = uri.path.orEmpty().split('/').filter { it.isNotBlank() }
            val last = segments.lastOrNull()?.trim().orEmpty()
            if (last.isNotEmpty() && !last.contains('.')) candidate = last
        }
    }

    if (candidate == null) {
        val match = Regex("(?:did|deviceId|device_id|id)\\s*[:=]\\s*([A-Za-z0-9_-]+)", RegexOption.IGNORE_CASE)
            .find(trimmed)
        candidate = match?.groupValues?.getOrNull(1)
    }

    val id = (candidate ?: trimmed).lowercase().trim()
    return id.takeIf { it.matches(Regex("[0-9a-z]{12,16}")) }
}
