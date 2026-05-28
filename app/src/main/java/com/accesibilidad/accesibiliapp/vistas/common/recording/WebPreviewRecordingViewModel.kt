package com.accesibilidad.accesibiliapp.vistas.common.recording

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.deteccion.DetectionResult
import com.accesibilidad.accesibiliapp.data.deteccion.Detector
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.vistas.camera.ImageHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WebPreviewRecordingViewModel @Inject constructor(
    private val captureRepository: CaptureRepository,
    private val detector: Detector,
    private val imageHelper: ImageHelper
) : ViewModel() {

    companion object {
        private const val TAG = "WebPreviewRecordingVM"
    }

    private val _isRecording = MutableStateFlow(false)
    val isRecording = _isRecording.asStateFlow()

    private val _recordedLabels = MutableStateFlow<Set<String>>(emptySet())
    val recordedLabels = _recordedLabels.asStateFlow()

    private val _detectionResult = MutableStateFlow<DetectionResult?>(null)
    val detectionResult = _detectionResult.asStateFlow()

    private val _isDetectorInitialized = MutableStateFlow(false)
    val isDetectorInitialized = _isDetectorInitialized.asStateFlow()

    private val _inferenceTime = MutableStateFlow(0L)
    val inferenceTime = _inferenceTime.asStateFlow()

    private val _navigationEvent = Channel<Unit>(Channel.BUFFERED)
    val navigationEvent = _navigationEvent.receiveAsFlow()

    private var detectionJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                detector.initialize()
                _isDetectorInitialized.value = true
            } catch (e: Exception) {
                Log.e(TAG, "Error inicializando detector", e)
            }
        }

        detector.results
            .onEach { result ->
                _detectionResult.value = result
                _inferenceTime.value = result.inferenceTime

                if (_isRecording.value) {
                    val newLabels = result.boundingBoxes?.map { it.clsName }?.toSet() ?: emptySet()
                    if (newLabels.isNotEmpty()) {
                        _recordedLabels.value = _recordedLabels.value + newLabels
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun startRecording() {
        _isRecording.value = true
        _recordedLabels.value = emptySet()
    }

    fun stopRecording() {
        _isRecording.value = false
        captureRepository.setRecordedLabels(_recordedLabels.value)
        viewModelScope.launch {
            _navigationEvent.send(Unit)
        }
    }

    fun processFrame(bitmap: Bitmap) {
        if (detectionJob?.isActive == true) return

        detectionJob = viewModelScope.launch {
            try {
                if (!detector.isActive()) {
                    detector.restart()
                }
                detector.detect(bitmap)
            } catch (e: Exception) {
                Log.e(TAG, "Error processing frame", e)
            }
        }
    }

    fun rotateBitmap(source: Bitmap, angle: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(angle)
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    override fun onCleared() {
        detector.close()
        super.onCleared()
    }
}
