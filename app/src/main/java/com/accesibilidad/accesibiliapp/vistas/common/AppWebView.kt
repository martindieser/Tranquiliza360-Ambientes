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
                    .addPathHandler("/assets/", AssetsPathHandler(context))
                    .build()

                WebView(context).apply {
                    webViewInstance = this
                    onWebViewCreated(this)
                    
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        allowFileAccess = true
                        allowContentAccess = true
                        // Configuraciones por defecto para mejor compatibilidad
                        databaseEnabled = true
                    }

                    // Habilitar debugging si es necesario
                    WebView.setWebContentsDebuggingEnabled(true)

                    // Aplicar configuraciones adicionales
                    additionalSettings(this)

                    // Inyectar Interfaz
                    addJavascriptInterface(object {
                        @JavascriptInterface
                        fun saveProject(json: String) {
                            post { bridge.saveProject(json) }
                        }

                        @JavascriptInterface
                        fun onObjectSelected(json: String) {
                            post { bridge.onObjectSelected(json) }
                        }

                        @JavascriptInterface
                        fun onNextStep() {
                            post { bridge.onNextStep() }
                        }

                        @JavascriptInterface
                        fun onEditorLoaded() {
                            post { 
                                isLoaded = true
                                bridge.onEditorLoaded() 
                            }
                        }

                        @JavascriptInterface
                        fun onEditorReady() {
                            post { bridge.onEditorReady() }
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
