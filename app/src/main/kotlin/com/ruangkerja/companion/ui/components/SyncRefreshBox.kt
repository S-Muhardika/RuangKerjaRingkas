package com.ruangkerja.companion.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ruangkerja.companion.ui.theme.AppAccent
import com.ruangkerja.companion.ui.theme.AppBgCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncRefreshBox(enabled: Boolean, onRefresh: suspend () -> String?, content: @Composable () -> Unit) {
    val state = rememberPullToRefreshState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var refreshing by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().pullToRefresh(isRefreshing = refreshing, state = state, enabled = enabled, onRefresh = {
            refreshing = true
            scope.launch {
                try {
                    onRefresh()?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                } finally {
                    refreshing = false
                }
            }
        })
    ) {
        content()
        PullToRefreshDefaults.Indicator(
            state = state,
            isRefreshing = refreshing,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = cappedStatusBarTopPadding() + 64.dp),
            containerColor = AppBgCard,
            color = AppAccent
        )
    }
}
