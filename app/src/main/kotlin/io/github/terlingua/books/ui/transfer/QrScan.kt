package io.github.terlingua.books.ui.transfer

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.ProgressCodec
import io.github.terlingua.books.feedback.FeedbackButton
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.FeedbackIconButton
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.BackButton
import io.github.terlingua.books.ui.components.MessageState
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.theme.LocalReduceMotion
import kotlinx.coroutines.awaitCancellation
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScanScreen(onResult: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        asked = true
    }
    LaunchedEffect(Unit) { if (!granted && !asked) launcher.launch(Manifest.permission.CAMERA) }
    val hasCamera = remember { context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.qr_scan_title)) }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        when {
            !hasCamera -> MessageState(Icons.Filled.Warning, stringResource(R.string.qr_no_camera), null, Modifier.padding(padding))
            !granted -> MessageState(Icons.Filled.Warning, stringResource(R.string.qr_camera_denied), null, Modifier.padding(padding)) {
                FeedbackButton(onClick = { launcher.launch(Manifest.permission.CAMERA) }) { Text(stringResource(R.string.qr_grant)) }
            }
            else -> CameraPreview(onResult, Modifier.fillMaxSize().padding(padding))
        }
    }
}

@Composable
private fun CameraPreview(onResult: (String) -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnResult by rememberUpdatedState(onResult)
    val previewView = remember { PreviewView(context) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var torch by remember { mutableStateOf(false) }

    LaunchedEffect(lifecycleOwner) {
        val executor = Executors.newSingleThreadExecutor()
        try {
            val provider = ProcessCameraProvider.awaitInstance(context)
            try {
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { a ->
                        a.setAnalyzer(executor, QrAnalyzer { text -> ContextCompat.getMainExecutor(context).execute { currentOnResult(text) } })
                    }
                val back = CameraSelector.DEFAULT_BACK_CAMERA
                val selector = if (provider.hasCamera(back)) back else CameraSelector.DEFAULT_FRONT_CAMERA
                provider.unbindAll()
                camera = provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                awaitCancellation()
            } finally {
                provider.unbindAll()
            }
        } finally {
            executor.shutdown()
        }
    }

    Box(modifier) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        Viewfinder(Modifier.fillMaxSize())
        Column(
            Modifier.align(Alignment.BottomCenter).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            camera?.takeIf { it.cameraInfo.hasFlashUnit() }?.let { active ->
                FeedbackIconButton(
                    onClick = {
                        torch = !torch
                        active.cameraControl.enableTorch(torch)
                    },
                    modifier = Modifier
                        .focusRing(CircleShape)
                        .background(if (torch) Color.White else Color.Black.copy(alpha = 0.6f), CircleShape)
                        .testTag("torch"),
                    event = FeedbackEvent.Toggle,
                ) {
                    Icon(
                        if (torch) AppIcons.FlashlightOff else AppIcons.Flashlight,
                        contentDescription = stringResource(if (torch) R.string.qr_torch_off else R.string.qr_torch_on),
                        tint = if (torch) Color.Black else Color.White,
                    )
                }
            }
            Text(
                stringResource(R.string.qr_scan_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(16.dp)).padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}

private const val FINDER_FRACTION = 0.68f

@Composable
private fun Viewfinder(modifier: Modifier) {
    val accent = MaterialTheme.colorScheme.primaryContainer
    val pulse = if (LocalReduceMotion.current) {
        remember { mutableFloatStateOf(0f) }
    } else {
        rememberInfiniteTransition(label = "finder")
            .animateFloat(0f, 1f, infiniteRepeatable(tween(1_100), RepeatMode.Reverse), label = "pulse")
    }
    Canvas(modifier) {
        val side = size.minDimension * FINDER_FRACTION
        val origin = Offset((size.width - side) / 2, (size.height - side) / 2)
        val radius = 24.dp.toPx()
        val window = RoundRect(Rect(origin, Size(side, side)), CornerRadius(radius))
        val mask = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(Offset.Zero, size))
            addRoundRect(window)
        }
        drawPath(mask, Color.Black.copy(alpha = 0.55f))
        reticle(origin, side, radius, inset = -4.dp.toPx() * pulse.value, accent)
    }
}

private fun DrawScope.reticle(origin: Offset, side: Float, radius: Float, inset: Float, color: Color) {
    val near = Offset(origin.x + inset, origin.y + inset)
    val length = side - inset * 2
    val arm = length * 0.14f
    val path = Path().apply {
        moveTo(0f, radius + arm)
        lineTo(0f, radius)
        quadraticTo(0f, 0f, radius, 0f)
        lineTo(radius + arm, 0f)
    }
    val center = Offset(near.x + length / 2, near.y + length / 2)
    repeat(4) { corner ->
        rotate(90f * corner, center) {
            translate(near.x, near.y) { drawPath(path, color, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round)) }
        }
    }
}

/** Decodes the luminance (Y) plane with ZXing; no Google Play Services involved. */
private class QrAnalyzer(private val onFound: (String) -> Unit) : ImageAnalysis.Analyzer {
    private val reader = QRCodeReader()
    private val hints = mapOf(DecodeHintType.TRY_HARDER to true)
    @Volatile private var done = false

    override fun analyze(image: ImageProxy) {
        image.use {
            if (done) return
            val plane = image.planes[0]
            val buffer = plane.buffer
            val data = ByteArray(plane.rowStride * image.height)
            buffer.get(data, 0, minOf(buffer.remaining(), data.size))
            val source = PlanarYUVLuminanceSource(data, plane.rowStride, image.height, 0, 0, image.width, image.height, false)
            try {
                val text = reader.decode(BinaryBitmap(HybridBinarizer(source)), hints).text
                if (text.startsWith(ProgressCodec.QR_PREFIX)) {
                    done = true
                    onFound(text)
                }
            } catch (_: ReaderException) {
                // No QR code in this frame.
            } finally {
                reader.reset()
            }
        }
    }
}
