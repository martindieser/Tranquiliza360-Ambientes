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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewAssetLoader.AssetsPathHandler
import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Web3DPreviewScreen(
    projectId: Long? = -1L,
    viewModel: Web3DPreviewViewModel = hiltViewModel(),
    url: String = "http://192.168.0.2:5173/preview",
    onNavigateNext: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val issuesMap by viewModel.objectIssuesMap.collectAsState()
    val scope = rememberCoroutineScope()
    
    // Estado para el BottomSheet y Paginador
    var selectedIssues by remember { mutableStateOf<List<GraphIssue>>(emptyList()) }
    var selectedObjectName by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            is Web3DPreviewUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is Web3DPreviewUiState.Error -> {
                Text(text = "Error: ${state.message}", modifier = Modifier.align(Alignment.Center))
            }
            is Web3DPreviewUiState.Success -> {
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
                            settings.allowFileAccessFromFileURLs = true
                            settings.allowUniversalAccessFromFileURLs = true

                            WebView.setWebContentsDebuggingEnabled(true)

                            val webViewInstance = this
                            addJavascriptInterface(object {
                                @JavascriptInterface
                                fun saveProject(json: String) {
                                    Log.d("Web3DPreview", "Save ignored")
                                }

                                @JavascriptInterface
                                fun onNextStep() {
                                    webViewInstance.post {
                                        onNavigateNext(projectId ?: -1L)
                                    }
                                }

                                @JavascriptInterface
                                fun onObjectSelected(json: String) {
                                    try {
                                        val jsonObj = JSONObject(json)
                                        val id = jsonObj.optString("id")
                                        val name = jsonObj.optString("name", "Objeto")
                                        
                                        webViewInstance.post {
                                            val issues = issuesMap[id]
                                            if (!issues.isNullOrEmpty()) {
                                                selectedIssues = issues
                                                selectedObjectName = name
                                                showBottomSheet = true
                                            } else {
                                                showBottomSheet = false
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Log.e("Web3DPreview", "Error parsing object JSON", e)
                                    }
                                }

                                @JavascriptInterface
                                fun onEditorReady() {
                                    Log.d("Web3DPreview", "Ready, loading project...")

                                    val currentState = viewModel.uiState.value
                                    val projectJson = if (currentState is Web3DPreviewUiState.Success) {
                                        currentState.project?.contentJson ?: viewModel.getInitialProjectJson()
                                    } else {
                                        viewModel.getInitialProjectJson()
                                    }

                                    val safeProjectJson = projectJson.replace("'", "\\'")
                                    val configJson = viewModel.getBridgeConfigJson()
                                    val script = "window.loadFromKotlin('$safeProjectJson', $configJson)"
                                    
                                    webViewInstance.post {
                                        webViewInstance.evaluateJavascript(script) {
                                            scope.launch {
                                                delay(1500)
                                                issuesMap.keys.forEach { nodeId ->
                                                    webViewInstance.evaluateJavascript("window.highlightObject('$nodeId', '#DAA520', 0)", null)
                                                }
                                            }
                                        }
                                    }
                                }
                            }, "AndroidInterface")

                            webViewClient = object : WebViewClient() {
                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): WebResourceResponse? {
                                    return assetLoader.shouldInterceptRequest(request!!.url)?.also {
                                        it.responseHeaders = (it.responseHeaders ?: mutableMapOf()).apply {
                                            put("Access-Control-Allow-Origin", "*")
                                        }
                                    }
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                    consoleMessage?.let { Log.d("Web3DConsole", "${it.message()} -- ${it.sourceId()}:${it.lineNumber()}") }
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

        if (showBottomSheet && selectedIssues.isNotEmpty()) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .size(40.dp, 4.dp)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f), CircleShape)
                            .align(Alignment.TopCenter)
                    )
                }
            ) {
                val pagerState = rememberPagerState(pageCount = { selectedIssues.size })
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 48.dp)
                ) {
                    Text(
                        text = selectedObjectName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                        verticalAlignment = Alignment.Top
                    ) { page ->
                        val issue = selectedIssues[page]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            AccessibilitySection(title = "Descripción", content = issue.desc, icon = Icons.Default.Info)
                            Spacer(modifier = Modifier.height(24.dp))
                            AccessibilitySection(title = "Problema Detectado", content = issue.warning.ifEmpty { "Incumplimiento ADA." }, icon = Icons.Default.Warning)
                            Spacer(modifier = Modifier.height(24.dp))
                            AccessibilitySection(title = "Sugerencia de Mejora", content = issue.fix.ifEmpty { "Ajustar elemento." }, icon = Icons.Default.Build)
                        }
                    }
                    
                    if (selectedIssues.size > 1) {
                        Spacer(modifier = Modifier.height(32.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(selectedIssues.size) { iteration ->
                                val active = pagerState.currentPage == iteration
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccessibilitySection(title: String, content: String, icon: ImageVector) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = title.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = content, style = MaterialTheme.typography.bodyLarge, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}
