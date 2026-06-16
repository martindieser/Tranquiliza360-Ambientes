package com.accesibilidad.accesibiliapp.vistas.common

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewAssetLoader.AssetsPathHandler

/**
 * Interface para manejar los eventos del puente JavaScript entre el WebView y Kotlin.
 */
interface AppWebViewBridge {
    fun onEditorLoaded() {}
    fun onEditorReady() {}
    fun onObjectSelected(json: String) {}
    fun onNextStep() {}
    fun saveProject(json: String) {}
}

/**
 * Componente Web común que encapsula la configuración de WebView, el cargador de assets
 * y el puente de comunicación con JavaScript.
 */
@Composable
fun AppWebView(
    url: String,
    bridge: AppWebViewBridge,
    modifier: Modifier = Modifier,
    loaderText: String = "Cargando...",
    onWebViewCreated: (WebView) -> Unit = {},
    additionalSettings: (WebView) -> Unit = {}
) {
    var isLoaded by remember { mutableStateOf(false) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                val assetLoader = WebViewAssetLoader.Builder()
                    .setDomain("appassets.androidplatform.net")
                    .addPathHandler("/assets/", AssetsPathHandler(context))
                    .build()

                WebView(context).apply {
                    webViewInstance = this
                    onWebViewCreated(this)
                    
                    Log.d("AppWebViewDebug", "Iniciando WebView para: $url")
                    
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        allowFileAccess = true
                        allowContentAccess = true
                        databaseEnabled = true
                    }

                    WebView.setWebContentsDebuggingEnabled(true)

                    additionalSettings(this)

                    // Inyectar Interfaz con Logs
                    addJavascriptInterface(object {
                        @JavascriptInterface
                        fun saveProject(json: String) {
                            Log.d("AppWebViewBridge", "JS -> Kotlin: saveProject")
                            post { bridge.saveProject(json) }
                        }

                        @JavascriptInterface
                        fun onObjectSelected(json: String) {
                            Log.d("AppWebViewBridge", "JS -> Kotlin: onObjectSelected")
                            post { bridge.onObjectSelected(json) }
                        }

                        @JavascriptInterface
                        fun onNextStep() {
                            Log.d("AppWebViewBridge", "JS -> Kotlin: onNextStep")
                            post { bridge.onNextStep() }
                        }

                        @JavascriptInterface
                        fun onEditorLoaded() {
                            Log.d("AppWebViewBridge", "JS -> Kotlin: onEditorLoaded (Ocultando loader)")
                            post { 
                                isLoaded = true
                                bridge.onEditorLoaded() 
                            }
                        }

                        @JavascriptInterface
                        fun onEditorReady() {
                            Log.d("AppWebViewBridge", "JS -> Kotlin: onEditorReady")
                            post { bridge.onEditorReady() }
                        }
                    }, "AndroidInterface")

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                            Log.d("AppWebViewLifecycle", "Página iniciada: $url")
                            super.onPageStarted(view, url, favicon)
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            Log.d("AppWebViewLifecycle", "Página finalizada: $url")
                            super.onPageFinished(view, url)
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: android.webkit.WebResourceError?
                        ) {
                            Log.e("AppWebViewError", "Error cargando recurso: ${request?.url} - Error: ${error?.description}")
                            super.onReceivedError(view, request, error)
                        }

                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            var requestUrl = request?.url ?: return null
                            
                            // Si la URL no tiene extensión y es de nuestro dominio de assets, le agregamos .html
                            // Esto permite que rutas como /editor funcionen cargando editor.html
                            if (requestUrl.host == "appassets.androidplatform.net") {
                                val path = requestUrl.path
                                if (!path.isNullOrEmpty() && !path.substringAfterLast("/", "").contains(".")) {
                                    requestUrl = requestUrl.buildUpon().path("$path.html").build()
                                }
                            }

                            val response = assetLoader.shouldInterceptRequest(requestUrl)
                            
                            if (response != null) {
                                // Log para verificar que cargue los assets locales
                                if (requestUrl.host == "appassets.androidplatform.net") {
                                    Log.d("AppWebViewAssets", "HIT: $requestUrl")
                                }
                                
                                // Importante: Agregar headers CORS para que los módulos JS de Svelte no fallen
                                val headers = response.responseHeaders?.toMutableMap() ?: mutableMapOf()
                                headers["Access-Control-Allow-Origin"] = "*"
                                headers["Access-Control-Allow-Methods"] = "GET, OPTIONS"
                                headers["Access-Control-Allow-Headers"] = "*"
                                response.responseHeaders = headers
                            } else {
                                Log.w("AppWebViewAssets", "MISS: No encontrado: $requestUrl")
                            }
                            
                            return response
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                            consoleMessage?.let {
                                Log.d("AppWebViewConsole", "${it.message()} -- From line ${it.lineNumber()} of ${it.sourceId()}")
                            }
                            return true
                        }
                    }

                    loadUrl(url)
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                view.visibility = if (isLoaded) View.VISIBLE else View.INVISIBLE
            }
        )

        if (!isLoaded) {
            AppLoader(
                text = loaderText,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}
