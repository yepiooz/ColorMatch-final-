package com.efimov.colormatch.presentation.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalDensity
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.efimov.colormatch.R
import com.efimov.colormatch.domain.model.MarkerStyle
import com.efimov.colormatch.presentation.viewmodel.CameraViewModel
import com.efimov.colormatch.presentation.viewmodel.SettingsViewModel
import com.efimov.colormatch.presentation.navigation.Screen
import com.efimov.colormatch.presentation.ui.components.IttenPanel
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    navController: NavController, 
    cameraViewModel: CameraViewModel,
    settingsViewModel: SettingsViewModel,
    onCaptureImage: (Bitmap, Float) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPermission by remember { mutableStateOf(checkCameraPermission(context)) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    when {
        hasPermission -> {
            CameraPreview(
                lifecycleOwner = lifecycleOwner, 
                context = context, 
                viewModel = cameraViewModel, 
                navController = navController, 
                settingsViewModel = settingsViewModel,
                onCaptureImage = onCaptureImage
            )
        }
        else -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Необходимо разрешение на камеру")
            }
        }
    }
}

private fun checkCameraPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
}

@Composable
fun CameraPreview(
    lifecycleOwner: LifecycleOwner,
    context: Context,
    viewModel: CameraViewModel,
    navController: NavController,
    settingsViewModel: SettingsViewModel,
    onCaptureImage: (Bitmap, Float) -> Unit
) {
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    var isCapturing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Получаем состояние круга Иттена из ViewModel
    val ittenWheelState by viewModel.ittenWheelState.collectAsStateWithLifecycle()
    
    // Получаем настройки канваса
    val canvasSettings by settingsViewModel.canvasSettings.collectAsStateWithLifecycle()
    
    // Reference для передачи координат в ImageAnalysis (захватывается по ссылке)
    val coordinateRef = remember { CoordinateRef() }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    
    // Анимация смещения канваса вверх при показе панели
    val canvasOffsetY by animateDpAsState(
        targetValue = if (ittenWheelState.isVisible) (-150).dp else 0.dp,
        animationSpec = tween(durationMillis = 300),
        label = "canvasOffset"
    )
    val canvasOffsetYPx = with(LocalDensity.current) { canvasOffsetY.toPx() }
    
    // Принудительное обновление цвета каждую секунду когда панель Иттена открыта
    LaunchedEffect(ittenWheelState.isVisible) {
        if (ittenWheelState.isVisible) {
            while (true) {
                delay(1000L)
                viewModel.forceUpdateIttenWheel()
            }
        }
    }
    
    // Получаем scaleFactor из настроек для синхронизации размера области захвата
    val scaleFactor = canvasSettings.size.scaleFactor
    
    // Обновляем reference при изменении значений
    coordinateRef.scaleFactor = scaleFactor
    
    // Анализатор изображений - создаётся один раз, использует coordinateRef для актуальных координат
    val imageAnalyzer = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { analysis ->
                analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    // Читаем актуальные значения из reference
                    extractColorFromImageProxy(
                        imageProxy = imageProxy,
                        coordinateRef = coordinateRef
                    ) { color, hue, saturation ->
                        if (ittenWheelState.isVisible) {
                            viewModel.updateIttenWheelColor(color, hue, saturation)
                        }
                    }
                }
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        imageCapture,
                        preview,
                        imageAnalyzer
                    )
                } catch (e: Exception) {
                    errorMessage = "Ошибка камеры: ${e.localizedMessage ?: "неизвестная ошибка"}"
                }
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Квадратный маркер с анимацией смещения и применением настроек
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(x = 0, y = canvasOffsetY.roundToPx()) }
        ) {
            // Сохраняем размеры экрана
            coordinateRef.screenSize = size
            
            val centerX = size.width / 2
            val centerY = size.height / 2
            // Применяем размер из настроек
            val side = minOf(size.width, size.height) * canvasSettings.size.scaleFactor
            val left = centerX - side / 2
            val top = centerY - side / 2
            
            // Создаем стиль линии с учетом пунктира и прозрачности
            val stroke = Stroke(
                width = 4f,
                pathEffect = if (canvasSettings.isDashed) {
                    PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                } else null
            )
            
            val color = Color.White.copy(alpha = canvasSettings.opacity)
            
            when (canvasSettings.markerStyle) {
                MarkerStyle.FRAME -> {
                    // Полная рамка
                    drawRect(
                        color = color,
                        topLeft = Offset(left, top),
                        size = Size(side, side),
                        style = stroke
                    )
                }
                MarkerStyle.CORNERS -> {
                    // Только скруглённые уголки
                    val cornerLength = side * 0.15f
                    val cornerRadius = 12f
                    
                    // Верхний-левый угол
                    drawArc(
                        color = color,
                        startAngle = 180f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(left, top),
                        size = Size(cornerRadius * 2, cornerRadius * 2),
                        style = stroke
                    )
                    drawLine(color, Offset(left + cornerRadius, top), Offset(left + cornerLength, top), stroke.width)
                    drawLine(color, Offset(left, top + cornerRadius), Offset(left, top + cornerLength), stroke.width)
                    
                    // Верхний-правый угол
                    drawArc(
                        color = color,
                        startAngle = 270f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(left + side - cornerRadius * 2, top),
                        size = Size(cornerRadius * 2, cornerRadius * 2),
                        style = stroke
                    )
                    drawLine(color, Offset(left + side - cornerLength, top), Offset(left + side - cornerRadius, top), stroke.width)
                    drawLine(color, Offset(left + side, top + cornerRadius), Offset(left + side, top + cornerLength), stroke.width)
                    
                    // Нижний-правый угол
                    drawArc(
                        color = color,
                        startAngle = 0f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(left + side - cornerRadius * 2, top + side - cornerRadius * 2),
                        size = Size(cornerRadius * 2, cornerRadius * 2),
                        style = stroke
                    )
                    drawLine(color, Offset(left + side - cornerRadius, top + side), Offset(left + side - cornerLength, top + side), stroke.width)
                    drawLine(color, Offset(left + side, top + side - cornerRadius), Offset(left + side, top + side - cornerLength), stroke.width)
                    
                    // Нижний-левый угол
                    drawArc(
                        color = color,
                        startAngle = 90f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(left, top + side - cornerRadius * 2),
                        size = Size(cornerRadius * 2, cornerRadius * 2),
                        style = stroke
                    )
                    drawLine(color, Offset(left + cornerRadius, top + side), Offset(left + cornerLength, top + side), stroke.width)
                    drawLine(color, Offset(left, top + side - cornerRadius), Offset(left, top + side - cornerLength), stroke.width)
                }
            }
            
            coordinateRef.canvasRect = androidx.compose.ui.geometry.Rect(
                left,
                top + canvasOffsetYPx,
                left + side,
                top + side + canvasOffsetYPx
            )
        }

        // Кнопка настроек (левый верхний угол)
        IconButton(
            onClick = { navController.navigate(Screen.Settings.route) },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.3f), shape = androidx.compose.foundation.shape.CircleShape)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_settings),
                contentDescription = "Настройки",
                tint = Color.White
            )
        }

        // Кнопка истории (правый верхний угол)
        IconButton(
            onClick = { navController.navigate(Screen.History.route) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.3f), shape = androidx.compose.foundation.shape.CircleShape)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_history),
                contentDescription = "История",
                tint = Color.White
            )
        }

        // Кнопки захвата и круга Иттена
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                // Кнопка захвата
                Button(
                    onClick = {
                        if (!isCapturing) {
                            isCapturing = true
                            captureImage(imageCapture, cameraExecutor) { bitmap ->
                                isCapturing = false
                                if (bitmap != null) {
                                    // Передаём bitmap и scaleFactor через колбэк
                                    onCaptureImage(bitmap, canvasSettings.size.scaleFactor)
                                    navController.navigate(Screen.Result.route)
                                } else {
                                    errorMessage = "Не удалось захватить изображение"
                                }
                            }
                        }
                    },
                    enabled = !isCapturing,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isCapturing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Сделать снимок")
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Кнопка круга Иттена
                OutlinedButton(
                    onClick = {
                        if (ittenWheelState.isVisible) {
                            viewModel.hideIttenWheel()
                        } else {
                            // Захватываем текущий цвет из центра кадра
                            captureColorFromCenter(imageCapture, cameraExecutor) { color, hue, saturation ->
                                viewModel.showIttenWheel(color, hue, saturation)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (ittenWheelState.isVisible) "Скрыть" else "Круг Иттена",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Панель круга Иттена (выезжает снизу над кнопками)
        if (ittenWheelState.isVisible && ittenWheelState.currentColor != null && ittenWheelState.currentHue != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 100.dp)
            ) {
                IttenPanel(
                    visible = ittenWheelState.isVisible,
                    selectedHue = ittenWheelState.currentHue,
                    primaryColor = ittenWheelState.currentColor!!,
                    harmonyMode = ittenWheelState.harmonyMode,
                    harmonyHues = ittenWheelState.harmonyHues,
                    onHarmonyModeChange = { viewModel.setHarmonyMode(it) },
                    saturation = ittenWheelState.saturation
                )
            }
        }

        // Сообщение об ошибке
        errorMessage?.let {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(16.dp)
            ) {
                Text(
                    text = it,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

/**
 * Захватить цвет из центра кадра
 */
private fun captureColorFromCenter(
    imageCapture: ImageCapture,
    executor: ExecutorService,
    onResult: (Color, Float, Float) -> Unit
) {
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(imageProxy: ImageProxy) {
                try {
                    // Получаем буфер изображения
                    val buffer = imageProxy.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)
                    
                    // Декодируем в bitmap
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    
                    // Получаем угол поворота из ImageProxy
                    val rotationDegrees = imageProxy.imageInfo.rotationDegrees
                    
                    // Поворачиваем bitmap если нужно
                    val rotatedBitmap = if (rotationDegrees != 0 && bitmap != null) {
                        val matrix = Matrix()
                        matrix.postRotate(rotationDegrees.toFloat())
                        Bitmap.createBitmap(
                            bitmap, 0, 0, 
                            bitmap.width, bitmap.height, 
                            matrix, true
                        )
                    } else {
                        bitmap
                    }
                    
                    if (rotatedBitmap != null) {
                        val centerX = rotatedBitmap.width / 2
                        val centerY = rotatedBitmap.height / 2
                        val pixel = rotatedBitmap.getPixel(centerX, centerY)
                        
                        val hsv = FloatArray(3)
                        android.graphics.Color.colorToHSV(pixel, hsv)
                        
                        val color = Color(pixel)
                        val hue = hsv[0]
                        val saturation = hsv[1]
                        
                        Handler(Looper.getMainLooper()).post {
                            onResult(color, hue, saturation)
                        }
                    }
                } finally {
                    imageProxy.close()
                }
            }

            override fun onError(exception: ImageCaptureException) {
                // Ошибка захвата цвета
            }
        }
    )
}

private fun captureImage(
    imageCapture: ImageCapture,
    executor: ExecutorService,
    onResult: (Bitmap?) -> Unit
) {
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(imageProxy: ImageProxy) {
                try {
                    // Получаем буфер изображения
                    val buffer = imageProxy.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)
                    
                    // Декодируем в bitmap
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    
                    // Получаем угол поворота из ImageProxy
                    val rotationDegrees = imageProxy.imageInfo.rotationDegrees
                    
                    // Поворачиваем bitmap если нужно
                    val rotatedBitmap = if (rotationDegrees != 0 && bitmap != null) {
                        val matrix = Matrix()
                        matrix.postRotate(rotationDegrees.toFloat())
                        Bitmap.createBitmap(
                            bitmap, 0, 0, 
                            bitmap.width, bitmap.height, 
                            matrix, true
                        )
                    } else {
                        bitmap
                    }
                    
                    Handler(Looper.getMainLooper()).post {
                        onResult(rotatedBitmap)
                    }
                } catch (e: Exception) {
                    Handler(Looper.getMainLooper()).post {
                        onResult(null)
                    }
                } finally {
                    imageProxy.close()
                }
            }

            override fun onError(exception: ImageCaptureException) {
                Handler(Looper.getMainLooper()).post {
                    onResult(null)
                }
            }
        }
    )
}

/**
 * Класс для передачи координат в ImageAnalysis (захватывается по ссылке)
 */
private class CoordinateRef {
    var canvasRect: androidx.compose.ui.geometry.Rect? = null
    var screenSize: Size? = null
    var scaleFactor: Float = 0.5f
}

/**
 * Извлечь средний цвет из области ImageProxy, используя CoordinateRef
 * CoordinateRef позволяет получать актуальные значения без пересоздания анализатора
 */
private fun extractColorFromImageProxy(
    imageProxy: ImageProxy,
    coordinateRef: CoordinateRef,
    onResult: (Color, Float, Float) -> Unit
) {
    extractColorFromImageProxy(
        imageProxy = imageProxy,
        scaleFactor = coordinateRef.scaleFactor,
        canvasRect = coordinateRef.canvasRect,
        screenSize = coordinateRef.screenSize,
        onResult = onResult
    )
}

/**
 * Извлечь средний цвет из области ImageProxy, соответствующей canvasRect
 * 
 * PreviewView использует FILL mode - изображение обрезается чтобы заполнить экран.
 * Нужно вычислить crop offset для правильного маппинга координат.
 * 
 * @param imageProxy изображение от CameraX (YUV_420_888 формат)
 * @param scaleFactor коэффициент размера области захвата из настроек
 * @param canvasRect координаты канваса на экране (уже с учётом visual offset)
 * @param screenSize размеры экрана
 * @param onResult колбэк с цветом, hue и saturation
 */
private fun extractColorFromImageProxy(
    imageProxy: ImageProxy,
    scaleFactor: Float = 0.5f,
    canvasRect: androidx.compose.ui.geometry.Rect?,
    screenSize: Size?,
    onResult: (Color, Float, Float) -> Unit
) {
    try {
        // Если координаты канваса ещё не известны - берём центр
        if (canvasRect == null || screenSize == null) {
            imageProxy.close()
            return
        }
        
        val yBuffer = imageProxy.planes[0].buffer
        val uBuffer = imageProxy.planes[1].buffer
        val vBuffer = imageProxy.planes[2].buffer
        
        val yRowStride = imageProxy.planes[0].rowStride
        val yPixelStride = imageProxy.planes[0].pixelStride
        
        val uvRowStride = imageProxy.planes[1].rowStride
        val uvPixelStride = imageProxy.planes[1].pixelStride
        
        // Размеры ImageProxy напрямую, без трансформаций
        val imageWidth = imageProxy.width
        val imageHeight = imageProxy.height
        
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val rotatedImageWidth = if (rotationDegrees == 90 || rotationDegrees == 270) imageHeight.toFloat() else imageWidth.toFloat()
        val rotatedImageHeight = if (rotationDegrees == 90 || rotationDegrees == 270) imageWidth.toFloat() else imageHeight.toFloat()
        
        // === Вычисляем crop offset (PreviewView FILL mode) в координатах ПОВЁРНУТОГО кадра ===
        val screenAspect = screenSize.width / screenSize.height
        val rotatedImageAspect = rotatedImageWidth / rotatedImageHeight
        
        val displayedWidth: Float
        val displayedHeight: Float
        val cropOffsetX: Float
        val cropOffsetY: Float
        
        if (screenAspect > rotatedImageAspect) {
            displayedWidth = rotatedImageWidth
            displayedHeight = rotatedImageWidth / screenAspect
            cropOffsetX = 0f
            cropOffsetY = (rotatedImageHeight - displayedHeight) / 2f
        } else {
            displayedHeight = rotatedImageHeight
            displayedWidth = rotatedImageHeight * screenAspect
            cropOffsetX = (rotatedImageWidth - displayedWidth) / 2f
            cropOffsetY = 0f
        }
        
        val scaleX = displayedWidth / screenSize.width
        val scaleY = displayedHeight / screenSize.height
        
        val rotatedWidthInt = rotatedImageWidth.toInt()
        val rotatedHeightInt = rotatedImageHeight.toInt()
        
        val rotLeft = (cropOffsetX + canvasRect.left * scaleX).toInt().coerceIn(0, rotatedWidthInt - 1)
        val rotTop = (cropOffsetY + canvasRect.top * scaleY).toInt().coerceIn(0, rotatedHeightInt - 1)
        val rotRight = (cropOffsetX + canvasRect.right * scaleX).toInt().coerceIn(0, rotatedWidthInt)
        val rotBottom = (cropOffsetY + canvasRect.bottom * scaleY).toInt().coerceIn(0, rotatedHeightInt)
        
        if (rotRight <= rotLeft || rotBottom <= rotTop) {
            imageProxy.close()
            return
        }
        
        Log.d("COLOR_LIVE", "screen=${screenSize.width.toInt()}x${screenSize.height.toInt()} | " +
            "img=${imageWidth}x${imageHeight} rot=$rotationDegrees rotated=${rotatedWidthInt}x${rotatedHeightInt} | " +
            "screenAspect=$screenAspect rotatedAspect=$rotatedImageAspect | " +
            "crop=(${cropOffsetX.toInt()},${cropOffsetY.toInt()}) displayed=${displayedWidth.toInt()}x${displayedHeight.toInt()} | " +
            "canvasLocal=(${canvasRect.left.toInt()},${canvasRect.top.toInt()})-(${canvasRect.right.toInt()},${canvasRect.bottom.toInt()}) | " +
            "rotRect=($rotLeft,$rotTop)-($rotRight,$rotBottom)")
        
        var totalR = 0
        var totalG = 0
        var totalB = 0
        var pixelCount = 0
        
        // Шаг выборки
        val regionWidth = rotRight - rotLeft
        val regionHeight = rotBottom - rotTop
        val step = maxOf(1, minOf(regionWidth, regionHeight) / 20)
        
        for (rotY in rotTop until rotBottom step step) {
            for (rotX in rotLeft until rotRight step step) {
                val rawX: Int
                val rawY: Int
                
                when (rotationDegrees) {
                    90 -> {
                        rawX = rotY
                        rawY = imageHeight - 1 - rotX
                    }
                    180 -> {
                        rawX = imageWidth - 1 - rotX
                        rawY = imageHeight - 1 - rotY
                    }
                    270 -> {
                        rawX = imageWidth - 1 - rotY
                        rawY = rotX
                    }
                    else -> {
                        rawX = rotX
                        rawY = rotY
                    }
                }
                
                val x = rawX.coerceIn(0, imageWidth - 1)
                val y = rawY.coerceIn(0, imageHeight - 1)
                
                // Y канал (яркость)
                val yIndex = y * yRowStride + x * yPixelStride
                val yValue = (yBuffer.get(yIndex).toInt() and 0xFF).toFloat()
                
                // UV каналы (цветность) - субдискретизация 4:2:0
                val uvX = x / 2
                val uvY = y / 2
                val uvIndex = uvY * uvRowStride + uvX * uvPixelStride
                
                val uValue = (uBuffer.get(uvIndex).toInt() and 0xFF).toFloat() - 128f
                val vValue = (vBuffer.get(uvIndex).toInt() and 0xFF).toFloat() - 128f
                
                // YUV to RGB конвертация (стандартная формула BT.601)
                val r = (yValue + 1.402f * vValue).coerceIn(0f, 255f).toInt()
                val g = (yValue - 0.344136f * uValue - 0.714136f * vValue).coerceIn(0f, 255f).toInt()
                val b = (yValue + 1.772f * uValue).coerceIn(0f, 255f).toInt()
                
                totalR += r
                totalG += g
                totalB += b
                pixelCount++
            }
        }
        
        if (pixelCount > 0) {
            val avgR = totalR / pixelCount
            val avgG = totalG / pixelCount
            val avgB = totalB / pixelCount
            
            val color = Color(avgR, avgG, avgB)
            val hsv = FloatArray(3)
            android.graphics.Color.RGBToHSV(avgR, avgG, avgB, hsv)
            val hue = hsv[0]
            val saturation = hsv[1]
            
            val hexR = avgR.toString(16).padStart(2, '0')
            val hexG = avgG.toString(16).padStart(2, '0')
            val hexB = avgB.toString(16).padStart(2, '0')
            Log.d("COLOR_LIVE", "#$hexR$hexG$hexB | R=$avgR G=$avgG B=$avgB | H=${String.format("%.0f", hue)}° S=${String.format("%.2f", saturation)}")
            
            onResult(color, hue, saturation)
        }
    } catch (e: Exception) {
        Log.e("COLOR_LIVE", "Error extracting color", e)
    } finally {
        imageProxy.close()
    }
}
