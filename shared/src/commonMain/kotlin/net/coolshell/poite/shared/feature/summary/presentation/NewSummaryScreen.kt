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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.coolshell.poite.shared.core.ui.AppHeader
import net.coolshell.poite.shared.feature.summary.data.BiliSumApi
import org.koin.compose.koinInject

@Composable
fun NewSummaryScreen(onBack: () -> Unit, onCompleted: (String) -> Unit) {
    val api = koinInject<BiliSumApi>()
    val state = rememberNewSummaryState(api)
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    LaunchedEffect(state.completed) { state.completed?.let(onCompleted) }
    Scaffold(topBar = { AppHeader(title = "新建总结", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp)) {
            item {
                Text("输入链接 → 确认内容 → 开始处理", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(24.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = state.url,
                    onValueChange = state.onUrl,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("视频链接或 BV 号") },
                    placeholder = { Text("https://…") },
                    singleLine = true,
                    trailingIcon = {
                        if (state.url.isNotEmpty()) TextButton(onClick = { state.onUrl("") }) { Text("清空") }
                    },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Uri),
                )
                TextButton(onClick = { clipboard.getText()?.text?.let(state.onUrl) }) { Text("粘贴剪贴板") }
                if (state.error != null) Text(state.error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
                if (state.probe == null) {
                    Button(onClick = state.onProbe, enabled = !state.loading, modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(48.dp)) {
                        Text(if (state.loading) "正在解析…" else "解析视频")
                    }
                }
            }
            state.probe?.let { probe ->
                item {
                    Spacer(Modifier.height(24.dp))
                    VideoCover(probe.video.coverUrl, probe.video.title, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                    Text(probe.video.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
                    Text("${probe.video.platform.ifBlank { "视频" }} · ${if (probe.cached) "已在库中" else "尚未添加"}", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                    if (probe.video.hasResult && probe.pages.isEmpty()) {
                        Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("这个视频已有摘要", fontWeight = FontWeight.SemiBold)
                                Text("可以直接阅读已有内容，无需重复生成。", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                                TextButton(onClick = { onCompleted(probe.video.id) }) { Text("查看已有摘要") }
                            }
                        }
                    }
                    if (probe.collection != null) Text("识别到合集：${probe.collection.title}", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp))
                    if (probe.pages.isNotEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("选择分 P · 已选 ${state.selected.size} 项", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { state.onAll(state.selected.size != probe.pages.size) }) { Text(if (state.selected.size == probe.pages.size) "清空" else "全选") }
                        }
                    } else {
                        Text("可直接生成完整视频摘要", modifier = Modifier.padding(vertical = 24.dp))
                    }
                }
                items(probe.pages, key = { it.page }) { page ->
                    Row(modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = page.page in state.selected, onCheckedChange = { state.onToggle(page.page) })
                        Text("P${page.page}  ${page.title}", modifier = Modifier.weight(1f))
                        Text(formatDuration(page.duration), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                item {
                    Row(modifier = Modifier.padding(top = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = state.onReset, modifier = Modifier.weight(1f).height(48.dp)) { Text("重新输入") }
                        Button(onClick = state.onConfirm, enabled = !state.loading && (state.selected.isNotEmpty() || probe.pages.isEmpty()), modifier = Modifier.weight(1.4f).height(48.dp)) {
                            Text(if (state.loading) "正在提交…" else "开始总结" + if (probe.pages.isNotEmpty()) "（${state.selected.size}）" else "")
                        }
                    }
                }
            }
        }
    }
    state.conflict?.let { conflict ->
        AlertDialog(
            onDismissRequest = state.onCancelConflict,
            title = { Text("部分内容已有摘要") },
            text = {
                Text("已选内容中有 ${conflict.conflictPages.size} 项已有摘要或正在处理。继续后将保留已有结果，只处理可新增的内容，不会覆盖原摘要。")
            },
            confirmButton = { TextButton(onClick = state.onConfirm) { Text("保留并继续") } },
            dismissButton = { TextButton(onClick = state.onCancelConflict) { Text("返回检查") } },
        )
    }
}
