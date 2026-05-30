package com.accesibilidad.accesibiliapp.vistas.editor

import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewAssetLoader.AssetsPathHandler
import com.accesibilidad.accesibiliapp.vistas.common.LoadingScreen
import kotlinx.coroutines.launch

@Composable
fun WebPreviewScreen(
    projectId: Long? = -1L,
    viewModel: WebPreviewViewModel = hiltViewModel(),
    url: String = "http://192.168.0.2:5173/editor",
    onNavigateNext: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    var isEditorLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            is WebPreviewUiState.Loading -> {
                LoadingScreen(text = "Cargando datos del proyecto...")
            }
            is WebPreviewUiState.Error -> {
                AppText(text = "Error: ${state.message}", modifier = Modifier.align(Alignment.Center))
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

                            WebView.setWebContentsDebuggingEnabled(true)

                            // Inyectar Interfaz
                            val webViewInstance = this
                            addJavascriptInterface(object {
                                @JavascriptInterface
                                fun saveProject(json: String) {
                                    Log.d("WebPreview", "Received JSON for saving: ${json.take(100)}...")
                                    scope.launch {
                                        viewModel.saveProject(json)
                                    }
                                }

                                @JavascriptInterface
                                fun onNextStep() {
                                    Log.d("WebPreview", "User clicked Next in Web")
                                    webViewInstance.post {
                                        val id = projectId ?: -1L
                                        onNavigateNext(id)
                                    }
                                }

                                @JavascriptInterface
                                fun onEditorLoaded() {
                                    Log.d("WebPreview", "Editor UI is fully loaded")
                                    webViewInstance.post {
                                        isEditorLoaded = true
                                    }
                                }

                                @JavascriptInterface
                                fun onEditorReady() {
                                    Log.d("WebPreview", "Editor is ready, loading project...")
                                    
                                    // Acceder al estado actual del ViewModel para evitar capturar estado antiguo
                                    val currentState = viewModel.uiState.value
                                    val projectJson = if (currentState is WebPreviewUiState.Success) {
                                        currentState.project?.contentJson ?: viewModel.getInitialProjectJson()
                                    } else {
                                        viewModel.getInitialProjectJson()
                                    }

                                    val safeProjectJson = projectJson.replace("'", "\\'")
                                    val script = "window.loadFromKotlin('$safeProjectJson', ${viewModel.getBridgeConfigJson()})"
                                    
                                    // evaluateJavascript debe ejecutarse en el hilo principal (UI thread)
                                    webViewInstance.post {
                                        Log.d("WebPreview", "Calling loadFromKotlin from onEditorReady")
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
                                        Log.d("WebViewConsole", "${it.message()} -- From line ${it.lineNumber()} of ${it.sourceId()}")
                                    }
                                    return true
                                }
                            }

                            loadUrl(url)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { view ->
                        view.visibility = if (isEditorLoaded) View.VISIBLE else View.INVISIBLE
                    }
                )

                if (!isEditorLoaded) {
                    LoadingScreen(text = "Cargando editor...")
                }
            }
        }
    }
}
