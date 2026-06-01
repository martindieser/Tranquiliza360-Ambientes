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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewAssetLoader.AssetsPathHandler
import com.accesibilidad.accesibiliapp.vistas.common.*
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme
import com.accesibilidad.accesibiliapp.data.model.CatalogItem
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*
import kotlinx.serialization.encodeToString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebPreviewScreen(
    projectId: Long? = -1L,
    viewModel: WebPreviewViewModel = hiltViewModel(),
    url: String = "http://192.168.0.2:5173/editor",
    onNavigateNext: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val catalogItems by viewModel.catalogItems.collectAsState()
    val scope = rememberCoroutineScope()
    var isEditorLoaded by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    
    var showSheet by remember { mutableStateOf(false) }
    var selectedMenu by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState()

    var selectedElement by remember { mutableStateOf<JsonObject?>(null) }
    var showMenuDropdown by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Editor",
                actions = {
                    Box {
                        IconButton(onClick = { showMenuDropdown = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Más opciones")
                        }
                        DropdownMenu(
                            expanded = showMenuDropdown,
                            onDismissRequest = { showMenuDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { AppText("Cancelar Acción") },
                                onClick = {
                                    webViewRef?.evaluateJavascript("editorActions.cancelAction()", null)
                                    showMenuDropdown = false
                                },
                                leadingIcon = { Icon(Icons.Default.Cancel, null) }
                            )
                            DropdownMenuItem(
                                text = { AppText("Eliminar Seleccionado") },
                                onClick = {
                                    webViewRef?.evaluateJavascript("editorActions.deleteSelected()", null)
                                    showMenuDropdown = false
                                },
                                leadingIcon = { Icon(Icons.Default.Delete, null) }
                            )
                            DropdownMenuItem(
                                text = { AppText("Limpiar Proyecto") },
                                onClick = {
                                    webViewRef?.evaluateJavascript("editorActions.clearProject()", null)
                                    showMenuDropdown = false
                                },
                                leadingIcon = { Icon(Icons.Default.DeleteForever, null) }
                            )
                        }
                    }
                    IconButton(onClick = { webViewRef?.evaluateJavascript("editorActions.undo()", null) }) {
                        Icon(Icons.Default.Undo, contentDescription = "Deshacer")
                    }
                    IconButton(onClick = { webViewRef?.evaluateJavascript("editorActions.redo()", null) }) {
                        Icon(Icons.Default.Redo, contentDescription = "Rehacer")
                    }
                    AppButton(
                        variant = ButtonVariant.Text,
                        onClick = {
                            val id = projectId ?: -1L
                            onNavigateNext(id)
                        }
                    ) {
                        AppText("Siguiente", variant = TextVariant.LabelLarge)
                    }
                }
            )
        },
        bottomBar = {
            EditorBottomBar(
                onMenuSelected = { menu ->
                    selectedMenu = menu
                    showSheet = true
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = uiState) {
                is WebPreviewUiState.Error -> {
                    AppText(
                        text = "Error: ${state.message}",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    AndroidView(
                        factory = { context ->
                            val assetLoader = WebViewAssetLoader.Builder()
                                .addPathHandler("/assets/", AssetsPathHandler(context))
                                .build()

                            WebView(context).apply {
                                webViewRef = this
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
                                    fun onObjectSelected(json: String) {
                                        Log.d("WebPreview", "Object selected in Web: $json")
                                        webViewInstance.post {
                                            try {
                                                selectedElement = Json.parseToJsonElement(json).jsonObject
                                            } catch (e: Exception) {
                                                Log.e("WebPreview", "Error parsing selection JSON", e)
                                            }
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
                                        
                                        val currentState = viewModel.uiState.value
                                        val projectJson = if (currentState is WebPreviewUiState.Success) {
                                            currentState.project?.contentJson ?: viewModel.getInitialProjectJson()
                                        } else {
                                            viewModel.getInitialProjectJson()
                                        }

                                        val safeProjectJson = projectJson.replace("'", "\\'")
                                        val script = "window.loadFromKotlin('$safeProjectJson', ${viewModel.getBridgeConfigJson()})"
                                        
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
                        AppLoader(text = "Cargando editor...")
                    }
                }
            }
        }

        if (showSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                EditorBottomSheetContent(
                    selectedMenu = selectedMenu,
                    catalogItems = catalogItems,
                    selectedElement = selectedElement,
                    onActionSelected = { script ->
                        Log.d("WebPreview", "Executing script: $script")
                        webViewRef?.evaluateJavascript(script, null)
                        showSheet = false
                    },
                    onUpdateProperties = { id, props ->
                        val propsJson = Json.encodeToString(props)
                        val script = "window.editorActions.updateElement('$id', $propsJson)"
                        webViewRef?.evaluateJavascript(script, null)
                    }
                )
            }
        }
    }
}

@Composable
fun PropertyEditorContent(
    element: JsonObject,
    onUpdate: (String, Map<String, JsonElement>) -> Unit
) {
    val id = element["id"]?.jsonPrimitive?.content ?: ""
    val type = element["type"]?.jsonPrimitive?.content ?: ""
    
    // Usamos un estado local para que la UI sea responsiva y no dependa del round-trip del WebView
    val propertiesState = remember(element) {
        val initialProps = element["properties"]?.jsonObject ?: JsonObject(emptyMap())
        
        mutableStateMapOf<String, JsonElement>().apply {
            putAll(initialProps)
        }
    }

    // Ordenar llaves para consistencia visual
    val sortedKeys = remember(propertiesState.keys) {
        propertiesState.keys.toList().sortedWith(compareBy<String>({ 
            when(it) {
                "name" -> 0
                "width", "height", "depth" -> 1
                "elevation" -> 2
                else -> 3
            }
        }).thenBy { it })
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .navigationBarsPadding()
    ) {
        AppText(
            text = "Propiedades: ${type.replaceFirstChar { it.uppercase() }}",
            variant = TextVariant.TitleLarge,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(sortedKeys) { key ->
                val value = propertiesState[key]
                if (value != null) {
                    PropertyField(
                        label = key,
                        value = value,
                        onValueChange = { newValue ->
                            propertiesState[key] = newValue
                            onUpdate(id, mapOf(key to newValue))
                        }
                    )
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun PropertyField(
    label: String,
    value: JsonElement,
    onValueChange: (JsonElement) -> Unit
) {
    val primitive = value as? JsonPrimitive ?: return
    val friendlyLabel = remember(label) { getFriendlyLabel(label) }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppText(text = friendlyLabel, variant = TextVariant.LabelMedium)
            
            val booleanValue = primitive.booleanOrNull
            if (booleanValue != null && !primitive.isString) {
                Switch(
                    checked = booleanValue,
                    onCheckedChange = { onValueChange(JsonPrimitive(it)) }
                )
            }
        }
        
        when {
            primitive.isString -> {
                AppTextField(
                    value = primitive.content,
                    onValueChange = { onValueChange(JsonPrimitive(it)) },
                    placeholder = friendlyLabel
                )
            }
            primitive.doubleOrNull != null && primitive.booleanOrNull == null -> {
                AppTextField(
                    value = primitive.content,
                    onValueChange = { 
                        val num = it.toDoubleOrNull()
                        if (num != null) onValueChange(JsonPrimitive(num))
                        else if (it.isEmpty()) onValueChange(JsonPrimitive(0.0))
                    },
                    placeholder = friendlyLabel
                )
            }
        }
    }
}

private fun getFriendlyLabel(key: String): String {
    return when (key) {
        "name" -> "Nombre"
        "width" -> "Ancho (cm)"
        "depth" -> "Profundidad (cm)"
        "height" -> "Alto (cm)"
        "elevation" -> "Elevación (cm)"
        "rotation" -> "Rotación (°)"
        "color" -> "Color"
        "material" -> "Material"
        "thickness" -> "Grosor (cm)"
        "length" -> "Largo (cm)"
        "type" -> "Tipo"
        "swingDirection" -> "Dirección de apertura"
        "flipSide" -> "Invertir lado"
        "position" -> "Posición (0-1)"
        "sillHeight" -> "Altura de antepecho (cm)"
        "stairType" -> "Tipo de escalera"
        "riserCount" -> "N° de escalones"
        "direction" -> "Dirección"
        "shape" -> "Forma"
        "diameter" -> "Diámetro (cm)"
        "area" -> "Área (m²)"
        "roomType" -> "Tipo de ambiente"
        "text" -> "Texto"
        "fontSize" -> "Tamaño de letra"
        else -> key.replaceFirstChar { it.uppercase() }
    }
}

@Composable
fun EditorBottomBar(
    onMenuSelected: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem("Build", Icons.Default.Build),
        BottomNavItem("Templates", Icons.Default.Dashboard),
        BottomNavItem("Objects", Icons.Default.Category),
        BottomNavItem("View", Icons.Default.Visibility),
        BottomNavItem("Edit", Icons.Default.Edit)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { AppText(item.label, variant = TextVariant.LabelSmall) },
                selected = false,
                onClick = { onMenuSelected(item.label) }
            )
        }
    }
}

data class BottomNavItem(val label: String, val icon: ImageVector)

@Composable
fun EditorBottomSheetContent(
    selectedMenu: String,
    catalogItems: List<CatalogItem>,
    selectedElement: JsonObject?,
    onActionSelected: (String) -> Unit,
    onUpdateProperties: (String, Map<String, JsonElement>) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .navigationBarsPadding()
    ) {
        AppText(
            text = selectedMenu,
            variant = TextVariant.TitleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        when (selectedMenu) {
            "Edit" -> {
                if (selectedElement != null) {
                    PropertyEditorContent(
                        element = selectedElement,
                        onUpdate = onUpdateProperties
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AppText("Selecciona un objeto para editar sus propiedades", variant = TextVariant.BodyMedium)
                    }
                }
            }
            else -> {
                val items = when (selectedMenu) {
                    "Build" -> listOf(
                        EditorActionItem("Pared", "editorActions.addWall()", Icons.Default.Add),
                        EditorActionItem("Puerta Simple", "editorActions.addDoor('single')", Icons.Default.DoorFront),
                        EditorActionItem("Puerta Doble", "editorActions.addDoor('double')", Icons.Default.DoorFront),
                        EditorActionItem("Puerta Corrediza", "editorActions.addDoor('sliding')", Icons.Default.DoorSliding),
                        EditorActionItem("Ventana Estándar", "editorActions.addWindow('standard')", Icons.Default.Window),
                        EditorActionItem("Ventana Corrediza", "editorActions.addWindow('sliding')", Icons.Default.Window),
                        EditorActionItem("Columna Redonda", "editorActions.addColumn('round')", Icons.Default.Circle),
                        EditorActionItem("Columna Cuadrada", "editorActions.addColumn('square')", Icons.Default.Square),
                        EditorActionItem("Escalera", "editorActions.addStair()", Icons.Default.TableRows)
                    )
                    "Templates" -> listOf(
                        EditorActionItem("Sala", "editorActions.addRoomTemplate('Living Room')", Icons.Default.Weekend),
                        EditorActionItem("Dormitorio", "editorActions.addRoomTemplate('Bedroom')", Icons.Default.Bed),
                        EditorActionItem("Cocina", "editorActions.addRoomTemplate('Kitchen')", Icons.Default.Kitchen),
                        EditorActionItem("Baño", "editorActions.addRoomTemplate('Bathroom')", Icons.Default.Bathtub),
                        EditorActionItem("Oficina", "editorActions.addRoomTemplate('Office')", Icons.Default.Work),
                        EditorActionItem("Comedor", "editorActions.addRoomTemplate('Dining Room')", Icons.Default.TableBar)
                    )
                    "Objects" -> catalogItems.map { item ->
                        EditorActionItem(
                            label = item.name,
                            script = "editorActions.addFurniture('${item.id}')",
                            icon = Icons.Default.Category
                        )
                    }
                    "View" -> listOf(
                        EditorActionItem("Vista 2D", "editorActions.setMode('2d')", Icons.Default.ViewInAr),
                        EditorActionItem("Vista 3D", "editorActions.setMode('3d')", Icons.Default.ViewInAr),
                        EditorActionItem("Ajustar Zoom", "editorActions.zoomToFit()", Icons.Default.ZoomOutMap)
                    )
                    else -> emptyList()
                }

                LazyColumn {
                    items(items) { item ->
                        ListItem(
                            headlineContent = { AppText(item.label) },
                            leadingContent = { Icon(item.icon, contentDescription = null) },
                            modifier = Modifier.clickable { onActionSelected(item.script) }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

data class EditorActionItem(val label: String, val script: String, val icon: ImageVector)
