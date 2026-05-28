package com.accesibilidad.accesibiliapp.vistas.common.recording

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import com.accesibilidad.accesibiliapp.vistas.camera.components.CameraPreview
import com.accesibilidad.accesibiliapp.vistas.camera.components.PermissionContent
import com.accesibilidad.accesibiliapp.vistas.common.refactor.LoadingScreen

@Composable
fun WebPreviewRecordingScreen(
    navController: NavController,
    projectId: Long = -1L,
    viewModel: WebPreviewRecordingViewModel = hiltViewModel()
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    val isRecording by viewModel.isRecording.collectAsState()
    val recordedLabels by viewModel.recordedLabels.collectAsState()
    val isDetectorInitialized by viewModel.isDetectorInitialized.collectAsState()
    val detectionResult by viewModel.detectionResult.collectAsState()
    val inferenceTime by viewModel.inferenceTime.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PermissionChecker.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted -> hasCameraPermission = isGranted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.navigationEvent.collect {
                val route = if (projectId != -1L) {
                    "webPreviewCuration?projectId=$projectId"
                } else {
                    "webPreviewCuration"
                }
                navController.navigate(route) {
                    popUpTo("webPreviewRecording") { inclusive = true }
                }
            }
        }
    }

    if (!hasCameraPermission) {
        PermissionContent(
            onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) }
        )
    } else if (!isDetectorInitialized) {
        LoadingScreen(text = "Iniciando motor IA...")
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    detectionResult = detectionResult,
                    isPaused = false,
                    onFrameCaptured = { bitmap ->
                        viewModel.processFrame(
                            viewModel.rotateBitmap(bitmap, 90f)
                        )
                    }
                )

                RecordingControls(
                    inferenceTime = inferenceTime,
                    isRecording = isRecording,
                    onRecordingToggle = {
                        if (isRecording) {
                            viewModel.stopRecording()
                        } else {
                            viewModel.startRecording()
                        }
                    },
                    recordedCount = recordedLabels.size
                )
            }
        }
    }
}
