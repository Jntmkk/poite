package net.coolshell.poite.shared.feature.summary.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.coolshell.poite.shared.core.ui.AppHeader
import net.coolshell.poite.shared.feature.summary.data.BiliSumApi
import org.koin.compose.koinInject

@Composable
fun LibraryScreen(onOpenVideo: (String) -> Unit, onAdd: () -> Unit, onSettings: () -> Unit) {
    val api = koinInject<BiliSumApi>()
    val settings = koinInject<net.coolshell.poite.shared.feature.summary.data.BiliSumSettings>()
    val configured by settings.state.collectAsState()
    val state = rememberLibraryState(api)
    val listState = rememberLazyListState()
    val shouldLoadMore by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= listState.layoutInfo.totalItemsCount - 3
        }
    }
    LaunchedEffect(shouldLoadMore, state.hasMore, state.loadingMore) {
        if (shouldLoadMore && state.hasMore && !state.loadingMore) state.loadMore()
    }
    androidx.compose.material3.Scaffold(topBar = { AppHeader(title = "视频库") }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            state = listState,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
        ) {
            item {
                Text("把想看的视频，变成读得懂的笔记", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    onClick = onAdd,
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text("添加视频并生成摘要", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimary)
                            Text("支持 B 站 / YouTube 链接", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                SearchField(state.query, state.onQuery)
                LazyRow(
                    modifier = Modifier.padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(listOf("" to "全部", "active" to "处理中", "unsummarized" to "未总结", "summarized" to "已总结")) { (value, label) ->
                        Surface(onClick = { state.onFilter(value); state.refresh() }, shape = CircleShape,
                            color = if (state.filter == value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
                            Text(label, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                color = if (state.filter == value) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            state.library?.let { library ->
                val active = library.videos.filter { it.latestStatus.active() }
                if (active.isNotEmpty()) {
                    item { SectionTitle("正在处理") }
                    items(active, key = { "active-${it.id}" }) { video ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(video.title, fontWeight = FontWeight.Medium, maxLines = 2)
                                Text(video.latestStage ?: video.latestStatus.label(), modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            item { SectionTitle("最近添加") }
            when {
                !configured.configured -> item {
                    StateMessage("连接 bilisum 服务", "配置服务地址和访问密钥后，即可读取视频库与生成摘要。", "设置服务连接", onSettings)
                }
                state.loading && state.library == null -> item {
                    Column(modifier = Modifier.padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                    }
                }
                state.error != null && state.library == null -> item {
                    StateMessage("暂时无法读取视频库", state.error, "重试", state.refresh)
                }
                state.videos.isEmpty() -> item {
                    if (state.query.isBlank() && state.filter.isBlank()) {
                        StateMessage("从一条视频链接开始", "粘贴 B 站 / YouTube 链接，生成一份清晰、可阅读的摘要。", "添加视频", onAdd)
                    } else {
                        StateMessage("没有匹配的视频", "试试其他关键词，或清除筛选条件。", "清除筛选") {
                            state.onQuery(""); state.onFilter(""); state.refresh()
                        }
                    }
                }
                else -> items(state.videos, key = { it.id }) { video -> VideoListItem(video) { onOpenVideo(video.id) } }
            }
            if (state.hasMore) item {
                TextButton(onClick = state.loadMore, enabled = !state.loadingMore, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.loadingMore) "正在加载下一页…" else "加载更多")
                }
            }
            if (state.error != null && state.library != null) item {
                Text(state.error, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
}
