package net.coolshell.poite.shared.feature.summary.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.coolshell.poite.shared.core.ui.AppHeader
import net.coolshell.poite.shared.feature.summary.data.BiliSumApi
import org.koin.compose.koinInject

@Composable
fun CollectionsScreen(onOpen: (String) -> Unit) {
    val api = koinInject<BiliSumApi>()
    val state = rememberLibraryState(api)
    Scaffold(topBar = { AppHeader(title = "合集") }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp)) {
            item { Text("把系列内容，整理成清晰的学习路径", color = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(Modifier.height(24.dp)) }
            if (state.loading && state.library == null) item { CircularProgressIndicator() }
            if (state.error != null && state.library == null) item { StateMessage("暂时无法读取合集", state.error, "重试", state.refresh) }
            if (state.library != null && state.collections.isEmpty()) item { StateMessage("还没有合集", "解析合集内的视频后，会自动整理在这里。") }
            items(state.collections, key = { it.id }) { collection ->
                Card(onClick = { onOpen(collection.id) }, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        VideoCover(collection.coverUrl, collection.title, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 7f))
                        Text(collection.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
                        Text("${collection.ownerName ?: "Bilibili"} · 共 ${collection.itemCount} 集", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                        Text("已总结 ${collection.summarizedCount}/${collection.itemCount}", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp))
                        LinearProgressIndicator(progress = { if (collection.itemCount == 0) 0f else collection.summarizedCount.toFloat() / collection.itemCount }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CollectionDetailScreen(id: String, onBack: () -> Unit, onOpenVideo: (String) -> Unit) {
    val api = koinInject<BiliSumApi>()
    val state = rememberCollectionState(api, id)
    Scaffold(topBar = { AppHeader(title = "合集详情", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp)) {
            state.collection?.let { collection ->
                item {
                    VideoCover(collection.coverUrl, collection.title, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8f))
                    Text(collection.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
                    Text("${collection.ownerName ?: "Bilibili"} · 已总结 ${collection.summarizedCount}/${collection.itemCount}", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                    Spacer(Modifier.height(16.dp))
                    SearchField(state.query, state.onQuery, "搜索本合集")
                    Spacer(Modifier.height(8.dp))
                }
                val items = collection.items.filter { state.query.isBlank() || it.title.contains(state.query, ignoreCase = true) }
                if (items.isEmpty()) item { StateMessage("没有匹配的视频", "试试其他关键词，或清除搜索。", "清除搜索") { state.onQuery("") } }
                items(items, key = { it.position }) { item ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                        VideoCover(item.coverUrl, item.title, modifier = Modifier.width(96.dp).aspectRatio(1.6f))
                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("第 ${item.position + 1} 集  ${item.title}", maxLines = 2)
                            Text(if (item.videoId == null) "未导入" else item.latestStatus.label(item.hasResult), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                            item.videoId?.let { androidx.compose.material3.TextButton(onClick = { onOpenVideo(it) }) { Text("查看视频") } }
                        }
                    }
                }
            }
            if (state.loading && state.collection == null) item { CircularProgressIndicator() }
            if (state.error != null && state.collection == null) item { StateMessage("无法打开合集", state.error, "重试", state.refresh) }
        }
    }
}
