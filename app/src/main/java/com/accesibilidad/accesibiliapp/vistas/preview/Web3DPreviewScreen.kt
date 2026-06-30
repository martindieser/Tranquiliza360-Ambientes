package com.accesibilidad.accesibiliapp.vistas.preview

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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.*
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
import com.accesibilidad.accesibiliapp.BuildConfig
import com.accesibilidad.accesibiliapp.vistas.common.AppButton
import com.accesibilidad.accesibiliapp.vistas.common.AppDialogScaffold
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.AppTextField
import com.accesibilidad.accesibiliapp.vistas.common.ButtonVariant
import com.accesibilidad.accesibiliapp.vistas.common.AppLoader
import com.accesibilidad.accesibiliapp.vistas.common.AppTopBar
import com.accesibilidad.accesibiliapp.vistas.common.AppWebView
import com.accesibilidad.accesibiliapp.vistas.common.AppWebViewBridge
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Web3DPreviewScreen(
    projectId: Long? = -1L,
    readOnly: Boolean = false,
    viewModel: Web3DPreviewViewModel = hiltViewModel(),
    url: String = "${BuildConfig.WEBVIEW_BASE_URL}/preview",
    onNavigateNext: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val isSavedReport by viewModel.isSavedReport.collectAsState()
    val issuesMap by viewModel.objectIssuesMap.collectAsState()
    val activeIssuesScoreSum by viewModel.activeIssuesScoreSum.collectAsState()
    val globalIssues by viewModel.globalIssues.collectAsState()
    val scope = rememberCoroutineScope()
    
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    
    // Estado para el objeto actualmente seleccionado
    var selectedObjectName by remember { mutableStateOf("") }
    var selectedObjectId by remember { mutableStateOf("") }
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    var showGlobalBottomSheet by remember { mutableStateOf(false) }

    // Estado para el diálogo de guardado
    var showSaveDialog by remember { mutableStateOf(false) }
    var reportName by remember { mutableStateOf("") }

    // Issues reactivas para el objeto seleccionado
    val selectedIssues = issuesMap[selectedObjectId] ?: emptyList()

    LaunchedEffect(projectId, readOnly) {
        viewModel.loadProject(projectId, forceReadOnly = readOnly)
    }

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect {
            onNavigateNext(-1L)
        }
    }

    // Efecto reactivo para el resaltado 3D
    LaunchedEffect(issuesMap) {
        val webView = webViewRef ?: return@LaunchedEffect
        // Repintamos todos los que quedan
        issuesMap.keys.forEach { nodeId ->
            webView.evaluateJavascript("window.highlightObject('$nodeId', '#DAA520', 0)", null)
        }
    }

    // Cerrar el sheet si ya no quedan issues para el objeto seleccionado
    LaunchedEffect(selectedIssues) {
        if (showBottomSheet && selectedIssues.isEmpty()) {
            showBottomSheet = false
            webViewRef?.evaluateJavascript("window.highlightObject('$selectedObjectId', 'transparent', 1)", null)
        }
    }

    // Cerrar el sheet global si ya no quedan issues globales
    LaunchedEffect(globalIssues) {
        if (showGlobalBottomSheet && globalIssues.isEmpty()) {
            showGlobalBottomSheet = false
        }
    }

    val bridge = remember {
        object : AppWebViewBridge {
            override fun onObjectSelected(json: String) {
                try {
                    val jsonObj = org.json.JSONObject(json)
                    val id = jsonObj.optString("id")
                    val name = jsonObj.optString("name", "Objeto")
                    
                    webViewRef?.post {
                        if (issuesMap.containsKey(id)) {
                            selectedObjectId = id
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

            override fun onNextStep() {
                webViewRef?.post { onNavigateNext(projectId ?: -1L) }
            }

            override fun onEditorReady() {
                Log.d("Web3DPreview", "Ready, loading project...")
                val currentState = viewModel.uiState.value
                val projectJson = if (currentState is Web3DPreviewUiState.Success) {
                    currentState.project?.toProjectDataJson() ?: viewModel.getInitialProjectJson()
                } else {
                    viewModel.getInitialProjectJson()
                }

                val safeProjectJson = projectJson.replace("'", "\\'")
                val configJson = viewModel.getBridgeConfigJson()
                val script = "window.loadFromKotlin('$safeProjectJson', $configJson)"
                
                webViewRef?.post {
                    webViewRef?.evaluateJavascript(script) {
                        scope.launch {
                            delay(1500)
                            issuesMap.keys.forEach { nodeId ->
                                webViewRef?.evaluateJavascript("window.highlightObject('$nodeId', '#DAA520', 0)", null)
                            }
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Puntaje total de issues activas",
                            tint = AppTheme.colors.warning,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(AppTheme.spacing.small))
                        AppText(
                            text = String.format(java.util.Locale.getDefault(), "%.1f", activeIssuesScoreSum),
                            variant = TextVariant.TitleLarge,
                            fontWeight = FontWeight.Bold,
                            color = AppTheme.colors.material.onSurface
                        )

                        if (globalIssues.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(AppTheme.spacing.medium))
                            IconButton(
                                onClick = { showGlobalBottomSheet = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = AppTheme.colors.material.error
                                        ) {
                                            AppText(
                                                text = globalIssues.size.toString(),
                                                color = AppTheme.colors.material.onError,
                                                variant = TextVariant.LabelSmall
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Assignment,
                                        contentDescription = "Globales",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                actions = {
                    if (!isSavedReport) {
                        IconButton(onClick = {
                            reportName = "Reporte ${System.currentTimeMillis() % 10000}"
                            showSaveDialog = true
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Guardar Reporte Final")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is Web3DPreviewUiState.Error -> {
                    AppText(text = "Error: ${state.message}", modifier = Modifier.align(Alignment.Center))
                }
                else -> {
                    AppWebView(
                        url = url,
                        bridge = bridge,
                        loaderText = "Cargando Vista 3D...",
                        onWebViewCreated = { webViewRef = it },
                        additionalSettings = { webView ->
                            webView.settings.allowFileAccessFromFileURLs = true
                            webView.settings.allowUniversalAccessFromFileURLs = true
                        }
                    )
                }
            }

            if (showBottomSheet && selectedIssues.isNotEmpty()) {
                ModalBottomSheet(
                    onDismissRequest = { showBottomSheet = false },
                    sheetState = sheetState,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = AppTheme.colors.material.surface,
                    tonalElevation = 4.dp,
                    dragHandle = {
                        Box(
                            modifier = Modifier
                                .padding(vertical = AppTheme.spacing.listSpacing)
                                .size(40.dp, 4.dp)
                                .background(AppTheme.colors.material.onSurfaceVariant.copy(alpha = 0.2f), CircleShape)
                                .align(Alignment.TopCenter)
                        )
                    }
                ) {
                    val pagerState = rememberPagerState(pageCount = { selectedIssues.size })
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppTheme.spacing.large)
                            .padding(bottom = AppTheme.spacing.huge)
                    ) {
                        // Header con Nombre y Botón Descartar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppText(
                                text = selectedObjectName,
                                variant = TextVariant.HeadlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.material.onSurface
                            )
                            
                            if (!isSavedReport) {
                                AppButton(
                                    variant = ButtonVariant.Text,
                                    onClick = {
                                        if (pagerState.currentPage < selectedIssues.size) {
                                            val currentIssue = selectedIssues[pagerState.currentPage]
                                            viewModel.dismissIssueForNode(currentIssue.identifier.toString(), selectedObjectId)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(AppTheme.spacing.small))
                                    AppText("DESCARTAR", variant = TextVariant.LabelLarge)
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(AppTheme.spacing.medium))
                        HorizontalDivider(thickness = 1.dp, color = AppTheme.colors.material.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(AppTheme.spacing.large))
                        
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                            verticalAlignment = Alignment.Top
                        ) { page ->
                            if (page < selectedIssues.size) {
                                val issue = selectedIssues[page]
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    AccessibilitySection(title = "Descripción", content = issue.longDescription, icon = Icons.Default.Info)
                                    Spacer(modifier = Modifier.height(AppTheme.spacing.large))
                                    AccessibilitySection(title = "Problema Detectado", content = issue.messageTemplate.ifEmpty { "Incumplimiento ADA." }, icon = Icons.Default.Warning)
                                    Spacer(modifier = Modifier.height(AppTheme.spacing.large))
                                    AccessibilitySection(title = "Sugerencia de Mejora", content = issue.fixSuggestions.joinToString("\n").ifEmpty { "Ajustar elemento." }, icon = Icons.Default.Build)
                                }
                            }
                        }
                        
                        if (selectedIssues.size > 1) {
                            Spacer(modifier = Modifier.height(AppTheme.spacing.xlarge))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(selectedIssues.size) { iteration ->
                                    val active = pagerState.currentPage == iteration
                                    Box(
                                        modifier = Modifier
                                            .padding(AppTheme.spacing.tiny)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (active) AppTheme.colors.material.onSurface else AppTheme.colors.material.outlineVariant)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showGlobalBottomSheet && globalIssues.isNotEmpty()) {
                ModalBottomSheet(
                    onDismissRequest = { showGlobalBottomSheet = false },
                    sheetState = rememberModalBottomSheetState(),
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = AppTheme.colors.material.surface,
                    tonalElevation = 4.dp,
                    dragHandle = {
                        Box(
                            modifier = Modifier
                                .padding(vertical = AppTheme.spacing.listSpacing)
                                .size(40.dp, 4.dp)
                                .background(AppTheme.colors.material.onSurfaceVariant.copy(alpha = 0.2f), CircleShape)
                                .align(Alignment.TopCenter)
                        )
                    }
                ) {
                    val pagerState = rememberPagerState(pageCount = { globalIssues.size })
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppTheme.spacing.large)
                            .padding(bottom = AppTheme.spacing.huge)
                    ) {
                        // Header con Nombre y Botón Descartar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppText(
                                text = "Globales",
                                variant = TextVariant.HeadlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.material.onSurface
                            )
                            
                            if (!isSavedReport) {
                                AppButton(
                                    variant = ButtonVariant.Text,
                                    onClick = {
                                        if (pagerState.currentPage < globalIssues.size) {
                                            val currentIssue = globalIssues[pagerState.currentPage]
                                            viewModel.dismissIssueForNode(
                                                currentIssue.identifier.toString(),
                                                currentIssue.sourceObjectId ?: "scene"
                                            )
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(AppTheme.spacing.small))
                                    AppText("DESCARTAR", variant = TextVariant.LabelLarge)
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(AppTheme.spacing.medium))
                        HorizontalDivider(thickness = 1.dp, color = AppTheme.colors.material.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(AppTheme.spacing.large))
                        
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                            verticalAlignment = Alignment.Top
                        ) { page ->
                            if (page < globalIssues.size) {
                                val issue = globalIssues[page]
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    AccessibilitySection(title = "Descripción", content = issue.longDescription, icon = Icons.Default.Info)
                                    Spacer(modifier = Modifier.height(AppTheme.spacing.large))
                                    AccessibilitySection(title = "Problema Detectado", content = issue.messageTemplate.ifEmpty { "Incumplimiento ADA." }, icon = Icons.Default.Warning)
                                    Spacer(modifier = Modifier.height(AppTheme.spacing.large))
                                    AccessibilitySection(title = "Sugerencia de Mejora", content = issue.fixSuggestions.joinToString("\n").ifEmpty { "Ajustar elemento." }, icon = Icons.Default.Build)
                                }
                            }
                        }
                        
                        if (globalIssues.size > 1) {
                            Spacer(modifier = Modifier.height(AppTheme.spacing.xlarge))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(globalIssues.size) { iteration ->
                                    val active = pagerState.currentPage == iteration
                                    Box(
                                        modifier = Modifier
                                            .padding(AppTheme.spacing.tiny)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (active) AppTheme.colors.material.onSurface else AppTheme.colors.material.outlineVariant)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showSaveDialog) {
                AppDialogScaffold(
                    onDismiss = { showSaveDialog = false },
                    title = "Guardar Reporte Final",
                    content = {
                        AppTextField(
                            value = reportName,
                            onValueChange = { reportName = it },
                            label = "Nombre del Reporte",
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        AppButton(onClick = {
                            viewModel.saveReport(reportName)
                            showSaveDialog = false
                        }) {
                            AppText("GUARDAR")
                        }
                    },
                    dismissButton = {
                        AppButton(
                            variant = ButtonVariant.Text,
                            onClick = { showSaveDialog = false }
                        ) {
                            AppText("CANCELAR")
                        }
                    }
                )
            }
        }
    }
}


@Composable
fun AccessibilitySection(title: String, content: String, icon: ImageVector) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = AppTheme.colors.material.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(AppTheme.spacing.small))
            AppText(text = title.uppercase(), variant = TextVariant.LabelMedium, fontWeight = FontWeight.Bold, color = AppTheme.colors.material.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(AppTheme.spacing.small))
        AppText(text = content, variant = TextVariant.BodyLarge, color = AppTheme.colors.material.onSurface)
    }
}

