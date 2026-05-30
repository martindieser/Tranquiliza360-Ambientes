package com.accesibilidad.accesibiliapp.vistas.template

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.AppTopBar
import com.accesibilidad.accesibiliapp.vistas.common.EmptyState
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant

import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun ListScreenScaffold(
    title: String? = null,
    largeTitle: String? = null,
    isEmpty: Boolean,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    emptyMessage: String = "No hay elementos todavía.",
    floatingActionButton: @Composable () -> Unit = {},
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            if (title != null) {
                AppTopBar(
                    title = title,
                    onBack = onBack,
                    actions = actions
                )
            }
        },
        floatingActionButton = floatingActionButton
    ) { paddingValues ->
        if (isEmpty) {
            EmptyState(
                message = emptyMessage,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(AppTheme.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.listSpacing)
            ) {
                if (title == null && largeTitle != null) {
                    item {
                        AppText(
                            text = largeTitle,
                            variant = TextVariant.HeadlineLarge,
                            modifier = Modifier.padding(bottom = AppTheme.spacing.medium)
                        )
                    }
                }
                content()
            }
        }
    }
}
