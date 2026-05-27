package com.accesibilidad.accesibiliapp.vistas.common

import android.util.Log
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewAssetLoader.AssetsPathHandler
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Web3DPreviewScreen(
    projectId: Long? = -1L,
    viewModel: WebPreviewViewModel = hiltViewModel(),
    url: String = "http://192.168.0.2:5173/preview",
    onNavigateNext: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    
    // Estado para el BottomSheet
    var selectedObjectJson by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            is WebPreviewUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is WebPreviewUiState.Error -> {
                Text(text = "Error: ${state.message}", modifier = Modifier.align(Alignment.Center))
            }
            is WebPreviewUiState.Success -> {
                AndroidView(
                    factory = { context ->
                        val assetLoader = WebViewAssetLoader.Builder()
                            .addPathHandler("/assets/", AssetsPathHandler(context))
                            .build()

                        WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.allowFileAccess = true
                            settings.allowContentAccess = true
                            // Importante para modelos 3D locales
                            settings.allowFileAccessFromFileURLs = true
                            settings.allowUniversalAccessFromFileURLs = true

                            WebView.setWebContentsDebuggingEnabled(true)

                            // Inyectar Interfaz
                            val webViewInstance = this
                            addJavascriptInterface(object {
                                @JavascriptInterface
                                fun saveProject(json: String) {
                                    // En modo preview no solemos guardar, pero mantenemos por consistencia
                                    Log.d("Web3DPreview", "Save called in preview (ignored): ${json.take(50)}")
                                }

                                @JavascriptInterface
                                fun onNextStep() {
                                    Log.d("Web3DPreview", "User clicked Next in 3D Preview")
                                    webViewInstance.post {
                                        val id = projectId ?: -1L
                                        onNavigateNext(id)
                                    }
                                }

                                @JavascriptInterface
                                fun onObjectSelected(json: String) {
                                    Log.d("Web3DPreview", "Object selected: $json")
                                    webViewInstance.post {
                                        selectedObjectJson = json
                                        showBottomSheet = true
                                    }
                                }

                                @JavascriptInterface
                                fun onEditorReady() {
                                    Log.d("Web3DPreview", "3D Preview is ready, loading project...")
                                    
                                    val currentState = viewModel.uiState.value
                                    val projectJson = if (currentState is WebPreviewUiState.Success) {
                                        currentState.project?.contentJson ?: viewModel.getInitialProjectJson()
                                    } else {
                                        viewModel.getInitialProjectJson()
                                    }

                                    val safeProjectJson = projectJson.replace("'", "\\'")
                                    // Forzamos 3D y ReadOnly
                                    val configJson = viewModel.getBridgeConfigJson(viewMode = "3d", readOnly = true)
                                    val script = "window.loadFromKotlin('$safeProjectJson', $configJson)"
                                    
                                    webViewInstance.post {
                                        Log.d("Web3DPreview", "Calling loadFromKotlin from onEditorReady (3D)")
                                        webViewInstance.evaluateJavascript(script, null)
                                    }
                                }
                            }, "AndroidInterface")

                            webViewClient = object : WebViewClient() {
                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): WebResourceResponse? {
                                    val response = request?.let { assetLoader.shouldInterceptRequest(it.url) }
                                    if (response != null) {
                                        val headers = response.responseHeaders?.toMutableMap() ?: mutableMapOf()
                                        headers["Access-Control-Allow-Origin"] = "*"
                                        headers["Access-Control-Allow-Methods"] = "GET, OPTIONS"
                                        headers["Access-Control-Allow-Headers"] = "*"
                                        response.responseHeaders = headers
                                    }
                                    return response
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                    consoleMessage?.let {
                                        Log.d("Web3DConsole", "${it.message()} -- From line ${it.lineNumber()} of ${it.sourceId()}")
                                    }
                                    return true
                                }
                            }

                            loadUrl(url)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // BottomSheet para mostrar detalles del objeto
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Detalles del Objeto",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = selectedObjectJson ?: "No hay datos disponibles",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
