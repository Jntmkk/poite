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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.coolshell.poite.shared.core.ui.AppHeader
import net.coolshell.poite.shared.feature.summary.data.BiliSumApi
import net.coolshell.poite.shared.feature.summary.domain.TaskStatus
import org.koin.compose.koinInject

@Composable
fun VideoDetailScreen(id: String, onBack: () -> Unit) {
    val api = koinInject<BiliSumApi>()
    val state = rememberVideoState(api, id)
    var readingTab by remember(id) { mutableIntStateOf(0) }
    Scaffold(topBar = { AppHeader(title = "视频详情", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp)) {
            state.video?.let { video ->
                item {
                    VideoCover(video.coverUrl, video.title, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                    Text(video.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
                    Text("${video.platform.ifBlank { "视频" }} · ${formatDuration(video.duration)}", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                }
                if (video.pages.size > 1) {
                    item {
                        LazyRow(modifier = Modifier.padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(video.pages, key = { it.page }) { page ->
                                Surface(onClick = { state.onPage(page.page) }, color = if (state.page == page.page) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
                                    Text("P${page.page} ${page.title}", modifier = Modifier.padding(12.dp), maxLines = 1,
                                        color = if (state.page == page.page) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                state.progress?.let { progress ->
                    item {
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(progress.message ?: progress.stage ?: progress.status.label(state.result != null), color = MaterialTheme.colorScheme.primary)
                                Text("进度 ${progress.progress}%", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                    }
                }
                state.result?.let { result ->
                    item { ReadingTabs(readingTab) { readingTab = it } }
                    if (readingTab == 0) {
                        if (result.overview.isNotBlank()) item { SummarySection("核心概览", result.overview) }
                        if (result.keyPoints.isNotEmpty()) item {
                            Text("关键要点", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            result.keyPoints.forEachIndexed { index, point ->
                                Text("${index + 1}. $point", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                        if (result.noteMarkdown.isNotBlank()) item { SummarySection("知识笔记", result.noteMarkdown) }
                    } else if (readingTab == 1) {
                        item {
                            Text("章节", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            result.chapterGroups.forEach { group ->
                                Text(group.title ?: "章节", fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 16.dp))
                                group.summary?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)) }
                                group.children.forEach { child ->
                                    Text("${formatTimestamp(child.start)}  ${child.title ?: child.text ?: ""}", modifier = Modifier.padding(top = 10.dp))
                                    child.summary?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp)) }
                                }
                            }
                            if (result.chapterGroups.isEmpty()) {
                                result.timeline.forEach { chapter ->
                                    Text("${formatTimestamp(chapter.start)}  ${chapter.title ?: "时间轴"}", fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 16.dp))
                                    (chapter.summary ?: chapter.text)?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)) }
                                }
                            }
                            if (result.chapterGroups.isEmpty() && result.timeline.isEmpty()) Text("该视频没有章节信息。", modifier = Modifier.padding(top = 16.dp))
                        }
                    } else {
                        item { SummarySection("原文", result.transcript.ifBlank { "该视频没有转写原文。" }) }
                    }
                }
                if (state.result == null) item {
                    StateMessage(
                        if (video.latestStatus == TaskStatus.FAILED) "本次生成失败" else "摘要还没有准备好",
                        video.latestErrorMessage ?: "处理完成后会自动显示在这里。你也可以稍后刷新。",
                        "刷新", state.onRefresh,
                    )
                }
            }
            if (state.loading && state.video == null) item { CircularProgressIndicator(modifier = Modifier.padding(48.dp)) }
            if (state.error != null && state.video == null) item { StateMessage("无法打开视频", state.error, "重试", state.onRefresh) }
        }
    }
}

@Composable
private fun ReadingTabs(selected: Int, onSelect: (Int) -> Unit) {
    Row(modifier = Modifier.padding(vertical = 20.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        listOf("摘要", "章节", "原文").forEachIndexed { index, title ->
            androidx.compose.material3.TextButton(onClick = { onSelect(index) }) {
                Text(title, color = if (selected == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (selected == index) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}
