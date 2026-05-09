package com.posecoach.camera

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.posecoach.domain.model.Pose
import com.posecoach.viewmodel.GuidedCameraViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

private const val TAG = "CameraScreen"
private val CAMERA_PEOPLE_OPTIONS = listOf("", "solo_female", "solo_male", "couple", "group", "child")
private val CAMERA_LOCATION_OPTIONS = listOf("", "indoor", "outdoor", "beach", "nature", "urban", "studio", "wedding_stage")
private val CAMERA_OUTFIT_OPTIONS = listOf("", "casual", "formal", "saree", "lehenga", "kurta", "sherwani", "western", "ethnic_fusion")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    poseName: String = "",
    poseId: String? = null,
    guidedCameraViewModel: GuidedCameraViewModel = hiltViewModel(),
    onPoseSelectedForGuidance: (Pose) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }

    val isGuidanceMode = !poseId.isNullOrBlank()

    val guidedPose by guidedCameraViewModel.guidedPose.collectAsStateWithLifecycle()
    val isGuidanceLoading by guidedCameraViewModel.isLoading.collectAsStateWithLifecycle()
    val inferredContext by guidedCameraViewModel.inferredContext.collectAsStateWithLifecycle()
    val isInferenceRunning by guidedCameraViewModel.isInferenceRunning.collectAsStateWithLifecycle()
    val showInferenceWarmup by guidedCameraViewModel.showInferenceWarmup.collectAsStateWithLifecycle()
    val suggestedPoses by guidedCameraViewModel.suggestedPoses.collectAsStateWithLifecycle()
    val isSuggesting by guidedCameraViewModel.isSuggesting.collectAsStateWithLifecycle()

    val imageCaptureRef = remember { mutableStateOf<ImageCapture?>(null) }
    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    var cameraSelector by remember { mutableStateOf(CameraSelector.DEFAULT_BACK_CAMERA) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionsToRequest = buildList {
        add(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }.toTypedArray()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasCameraPermission = results[Manifest.permission.CAMERA] == true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(permissionsToRequest)
        }
    }

    LaunchedEffect(hasCameraPermission, isGuidanceMode) {
        Log.d(TAG, "CameraScreen: hasCameraPermission=$hasCameraPermission, isGuidanceMode=$isGuidanceMode")
        if (hasCameraPermission && !isGuidanceMode) {
            Log.d(TAG, "CameraScreen: Starting context inference")
            guidedCameraViewModel.startContextInference()
        } else {
            Log.d(TAG, "CameraScreen: Stopping context inference")
            guidedCameraViewModel.stopContextInference()
        }
    }

    DisposableEffect(Unit) {
        onDispose { guidedCameraViewModel.stopContextInference() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (poseName.isNotBlank()) poseName
                        else if (isGuidanceMode) "Guided Camera"
                        else "Camera Suggestions"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.6f),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Black)
        ) {
            when {
                !hasCameraPermission -> {
                    PermissionDeniedContent(
                        onRetry = { permissionLauncher.launch(permissionsToRequest) }
                    )
                }

                capturedUri != null -> {
                    CaptureSuccessContent(
                        uri = capturedUri!!,
                        onRetake = { capturedUri = null }
                    )
                }

                else -> {
                    CameraPreviewContent(
                        imageCaptureRef = imageCaptureRef,
                        lifecycleOwner = lifecycleOwner,
                        cameraSelector = cameraSelector,
                        onFlipCamera = {
                            cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            else
                                CameraSelector.DEFAULT_BACK_CAMERA
                        },
                        onFrameForInference = if (!isGuidanceMode) {
                            { frame ->
                                scope.launch {
                                    guidedCameraViewModel.processFrame(frame)
                                }
                            }
                        } else {
                            null
                        },
                        guidanceOverlay = {
                            if (!isGuidanceLoading && guidedPose != null) {
                                FramingGuideOverlay(
                                    pose = guidedPose!!,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        },
                        onCapture = {
                            val capture = imageCaptureRef.value ?: return@CameraPreviewContent

                            val windowManager =
                                context.getSystemService(android.content.Context.WINDOW_SERVICE)
                                    as android.view.WindowManager
                            @Suppress("DEPRECATION")
                            val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                context.display?.rotation ?: Surface.ROTATION_0
                            } else {
                                windowManager.defaultDisplay.rotation
                            }
                            capture.targetRotation = rotation

                            val contentValues = ContentValues().apply {
                                put(
                                    MediaStore.MediaColumns.DISPLAY_NAME,
                                    "PoseCoach_${System.currentTimeMillis()}.jpg"
                                )
                                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/PoseCoach")
                                }
                            }

                            val outputOptions = ImageCapture.OutputFileOptions.Builder(
                                context.contentResolver,
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                contentValues
                            ).build()

                            capture.takePicture(
                                outputOptions,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                        capturedUri = output.savedUri
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        scope.launch {
                                            snackbarHost.showSnackbar(
                                                "Capture failed: ${exception.message}"
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    )

                    if (!isGuidanceMode) {
                        CameraInferencePanel(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(start = 16.dp, end = 16.dp, bottom = 132.dp),
                            isInferenceRunning = isInferenceRunning,
                            showInferenceWarmup = showInferenceWarmup,
                            inferredPeople = inferredContext?.peopleType,
                            inferredLocation = inferredContext?.location,
                            inferredOutfit = inferredContext?.outfit,
                            peopleType = guidedCameraViewModel.peopleType,
                            location = guidedCameraViewModel.location,
                            outfit = guidedCameraViewModel.outfit,
                            useDetectedContext = guidedCameraViewModel.useDetectedContext,
                            isSuggesting = isSuggesting,
                            suggestedPoses = suggestedPoses,
                            onPeopleChange = guidedCameraViewModel::onPeopleTypeChange,
                            onLocationChange = guidedCameraViewModel::onLocationChange,
                            onOutfitChange = guidedCameraViewModel::onOutfitChange,
                            onUseDetectedChange = guidedCameraViewModel::onUseDetectedContextChange,
                            onSuggest = guidedCameraViewModel::suggestFromCurrentContext,
                            onSelectPose = onPoseSelectedForGuidance
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewContent(
    imageCaptureRef: androidx.compose.runtime.MutableState<ImageCapture?>,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    cameraSelector: CameraSelector,
    onFlipCamera: () -> Unit,
    onFrameForInference: ((androidx.camera.core.ImageProxy) -> Unit)?,
    guidanceOverlay: @Composable BoxScope.() -> Unit,
    onCapture: () -> Unit
) {
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        key(cameraSelector) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener(
                    {
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }

                        val imageCapture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()

                        imageCaptureRef.value = imageCapture

                        val useCases = mutableListOf<UseCase>(preview, imageCapture)

                        if (onFrameForInference != null) {
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { analyzer ->
                                    analyzer.setAnalyzer(analysisExecutor) { image ->
                                        onFrameForInference(image)
                                    }
                                }
                            useCases += analysis
                        }

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                *useCases.toTypedArray()
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    ContextCompat.getMainExecutor(ctx)
                )

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )
        } // end key(cameraSelector)

        guidanceOverlay()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            ShutterButton(onClick = onCapture)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 24.dp)
            ) {
                IconButton(onClick = onFlipCamera) {
                    Text(text = "⇄", color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CameraInferencePanel(
    modifier: Modifier = Modifier,
    isInferenceRunning: Boolean,
    showInferenceWarmup: Boolean,
    inferredPeople: String?,
    inferredLocation: String?,
    inferredOutfit: String?,
    peopleType: String,
    location: String,
    outfit: String,
    useDetectedContext: Boolean,
    isSuggesting: Boolean,
    suggestedPoses: List<Pose>,
    onPeopleChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onOutfitChange: (String) -> Unit,
    onUseDetectedChange: (Boolean) -> Unit,
    onSuggest: () -> Unit,
    onSelectPose: (Pose) -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.68f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = if (isInferenceRunning) "Live context from camera" else "Context paused",
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (showInferenceWarmup) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Text("Detecting people and location...", color = Color.White)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InferencePill(
                        label = "People",
                        value = inferredPeople ?: "Not detected"
                    )
                    InferencePill(
                        label = "Location",
                        value = inferredLocation ?: "Not detected"
                    )
                }
            }

            item {
                InferencePill(
                    label = "Outfit",
                    value = inferredOutfit ?: "Not detected"
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Use detected defaults", color = Color.White)
                    Switch(checked = useDetectedContext, onCheckedChange = onUseDetectedChange)
                }
            }

            item {
                CameraDropdownField(
                    label = "People",
                    selected = peopleType,
                    options = CAMERA_PEOPLE_OPTIONS,
                    onSelect = onPeopleChange
                )
            }

            item {
                CameraDropdownField(
                    label = "Location",
                    selected = location,
                    options = CAMERA_LOCATION_OPTIONS,
                    onSelect = onLocationChange
                )
            }

            item {
                CameraDropdownField(
                    label = "Outfit",
                    selected = outfit,
                    options = CAMERA_OUTFIT_OPTIONS,
                    onSelect = onOutfitChange
                )
            }

            item {
                Button(
                    onClick = onSuggest,
                    enabled = !isSuggesting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isSuggesting) "Finding poses..." else "Suggest poses")
                }
            }

            if (suggestedPoses.isNotEmpty()) {
                items(suggestedPoses, key = { it.id }) { pose ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { onSelectPose(pose) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = pose.imageUrl,
                            contentDescription = pose.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(52.dp)
                                .height(68.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pose.name,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Tap to guide overlay",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CameraDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = if (selected.isBlank()) "Any" else selected.replace('_', ' ').replaceFirstChar { it.uppercase() },
            onValueChange = {},
            readOnly = true,
            label = { Text(label, color = Color.White) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(type = MenuAnchorType.PrimaryNotEditable, enabled = true)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            if (option.isBlank()) "Any"
                            else option.replace('_', ' ').replaceFirstChar { it.uppercase() }
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun InferencePill(label: String, value: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = "$label:", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        Text(text = value.replace('_', ' ').replaceFirstChar { it.uppercase() }, color = Color.White, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ShutterButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(72.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
    ) {
    }
}

@Composable
private fun CaptureSuccessContent(uri: Uri, onRetake: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = uri,
            contentDescription = "Captured photo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF16A34A),
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Saved to Gallery",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Button(onClick = onRetake) {
                Text("Retake")
            }
        }
    }
}

@Composable
private fun PermissionDeniedContent(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Camera Access Required",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "PoseCoach needs camera access to help you capture poses. Please grant the permission.",
            color = Color.White.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRetry) {
            Text("Grant Permission")
        }
    }
}
