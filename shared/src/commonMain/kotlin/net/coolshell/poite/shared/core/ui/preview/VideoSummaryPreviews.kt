package net.coolshell.poite.shared.core.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 独立设计稿：不连接 Koin、服务端或正式页面，供 Android Studio 评审布局。 */
private val previewColors = lightColorScheme(
    primary = Color(0xFF6C5CE7),
    onPrimary = Color.White,
    background = Color(0xFFFAFAF8),
    onBackground = Color(0xFF232229),
    surface = Color.White,
    onSurface = Color(0xFF232229),
    surfaceVariant = Color(0xFFF0EFF3),
    onSurfaceVariant = Color(0xFF65626D),
    outline = Color(0xFFE1DEE7),
)

private val previewDarkColors = darkColorScheme(
    primary = Color(0xFFA79AFF),
    onPrimary = Color(0xFF241A55),
    background = Color(0xFF17171C),
    onBackground = Color(0xFFF1EFF5),
    surface = Color(0xFF232229),
    onSurface = Color(0xFFF1EFF5),
    surfaceVariant = Color(0xFF302E37),
    onSurfaceVariant = Color(0xFFB9B4C3),
    outline = Color(0xFF45414E),
)

private data class PreviewVideo(
    val title: String,
    val metadata: String,
    val status: String,
)

@Composable
fun PreviewCanvas(dark: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) previewDarkColors else previewColors) {
        Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding(), color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

@Composable
private fun DesignTopBar(title: String, back: Boolean = false, search: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (back) Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = if (back) 16.dp else 0.dp).weight(1f),
        )
        if (search) Icon(Icons.Filled.Search, contentDescription = "搜索视频")
    }
}

@Composable
private fun DesignCover(modifier: Modifier = Modifier, label: String = "视频封面") {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DesignStatus(text: String) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (text == "已总结") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DesignVideoRow(video: PreviewVideo) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 104.dp).padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DesignCover(modifier = Modifier.width(104.dp).aspectRatio(16f / 10f), label = "18:20")
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(video.title, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
            Text(video.metadata, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            DesignStatus(video.status)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DesignBottomBar(selected: Int = 0) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 6.dp,
    ) {
        Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(Triple("视频库", Icons.Filled.Home, 0), Triple("合集", Icons.Filled.Menu, 1), Triple("设置", Icons.Filled.Settings, 2)).forEach { (label, icon, index) ->
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                    color = if (selected == index) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = if (selected == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryDesign() {
    val videos = listOf(
        PreviewVideo("用 20 分钟理解大模型上下文窗口", "Bilibili · 18:20", "已总结"),
        PreviewVideo("如何建立真正有效的知识管理系统", "Bilibili · 32:18", "尚未总结"),
    )
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        DesignTopBar("视频库", search = true)
        Text("把想看的视频，变成读得懂的笔记", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("添加视频并生成摘要", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimary)
                    Text("支持 B 站 / YouTube 链接", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("全部", "处理中 1", "未总结", "已总结")) { filter ->
                Surface(shape = CircleShape, color = if (filter == "全部") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
                    Text(filter, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = if (filter == "全部") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Text("正在处理", modifier = Modifier.padding(vertical = 16.dp), fontWeight = FontWeight.SemiBold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DesignCover(modifier = Modifier.width(82.dp).aspectRatio(1.5f), label = "封面")
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("构建你的第二大脑", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                    Text("正在提取字幕 · 45%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(progress = { 0.45f }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Text("最近添加", modifier = Modifier.padding(top = 24.dp, bottom = 4.dp), fontWeight = FontWeight.SemiBold)
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(videos) { DesignVideoRow(it) }
        }
        DesignBottomBar()
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun NewSummaryDesign() {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        DesignTopBar("新建总结", back = true)
        Text("01 输入链接  ─  02 确认内容  ─  03 开始处理", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(24.dp))
        Text("选择要总结的内容", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        DesignCover(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        Spacer(Modifier.height(16.dp))
        Text("从信息过载到知识沉淀：一套可持续的方法", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text("Bilibili · 共 3P · 已在库中", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("选择分 P", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("已选 2 项 · 全选", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
        listOf("P1  信息为什么需要被重新组织", "P2  从收藏到理解的关键一步", "P3  让知识真正服务于行动").forEachIndexed { index, title ->
            Row(modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Check, contentDescription = if (index < 2) "已选择" else "未选择", tint = if (index < 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(title, modifier = Modifier.padding(start = 12.dp).weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text(if (index == 0) "12:30" else "08:42", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = {}, modifier = Modifier.weight(1f).height(48.dp)) { Text("重新输入") }
            Button(onClick = {}, modifier = Modifier.weight(1.4f).height(48.dp)) { Text("开始总结（2）") }
        }
    }
}

@Composable
fun DetailDesign(failedWithOldResult: Boolean = false) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        item {
            DesignTopBar("视频详情", back = true)
            DesignCover(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
            Text("从信息过载到知识沉淀：一套可持续的方法", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
            Text("Bilibili · 32:18 · P1", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp, bottom = 16.dp))
            if (failedWithOldResult) {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.errorContainer) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("本次生成失败，以下仍是上次成功的摘要", fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onErrorContainer)
                        Text("重试", color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            } else {
                Text("转写完成 · 正在整理章节  65%", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                LinearProgressIndicator(progress = { 0.65f }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
            }
            Row(modifier = Modifier.padding(vertical = 20.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Text("摘要", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Text("章节", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("原文", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("核心概览", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("这期视频讨论如何将零散的信息转化为可以反复使用的知识。重点不在于收藏更多内容，而是建立输入、整理和输出之间的稳定循环。", lineHeight = 26.sp, modifier = Modifier.padding(top = 12.dp))
            Text("关键要点", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 24.dp))
            Text("01  先明确问题，再决定保存什么", fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 16.dp))
            Text("02  输出是检验理解的重要方式", fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 16.dp))
            Text("知识笔记", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 24.dp))
            Text("• 减少无目的的收藏\n• 定期回顾并重组笔记\n• 用实际项目检验知识的有效性", lineHeight = 26.sp, modifier = Modifier.padding(top = 12.dp, bottom = 32.dp))
        }
    }
}

@Composable
fun SettingsDesign() {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        DesignTopBar("设置")
        Text("服务连接", fontWeight = FontWeight.SemiBold)
        Card(modifier = Modifier.padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("服务器地址", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("http://192.168.1.10:3838")
                Text("访问密钥", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("••••••••••••                         显示")
                DesignStatus("可连接")
                Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("保存并测试连接") }
                Text("地址与密钥只发送给上方配置的 bilisum 服务", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("外观与装扮", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 24.dp))
        Row(modifier = Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("跟随系统", "浅色", "深色").forEachIndexed { index, title ->
                Surface(shape = CircleShape, color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
                    Text(title, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), color = if (index == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text("存储与关于", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 24.dp))
        Text("缓存 24.6 MB                                      清理缓存", modifier = Modifier.padding(top = 16.dp))
        Text("版本 1.0 (1)", modifier = Modifier.padding(top = 20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        DesignBottomBar(selected = 2)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun CollectionsDesign() {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        DesignTopBar("合集")
        Text("把系列内容，整理成清晰的学习路径", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                DesignCover(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8f), label = "合集封面")
                Text("个人知识管理：从入门到实践", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
                Text("知识研究所 · 共 36 集", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp)) {
                    Text("已总结 12/36", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    Text("33%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LinearProgressIndicator(progress = { 12f / 36f }, modifier = Modifier.fillMaxWidth())
            }
        }
        Text("最近更新", modifier = Modifier.padding(top = 28.dp, bottom = 12.dp), fontWeight = FontWeight.SemiBold)
        DesignVideoRow(PreviewVideo("如何真正读懂一本书", "阅读方法 · 共 12 集", "已总结 8/12"))
        DesignVideoRow(PreviewVideo("建立长期有效的学习习惯", "成长计划 · 共 8 集", "已总结 2/8"))
        Spacer(Modifier.weight(1f))
        DesignBottomBar(selected = 1)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun LibraryEmptyDesign() {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        DesignTopBar("视频库", search = true)
        Text("把想看的视频，变成读得懂的笔记", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(72.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            }
            Text("从一条视频链接开始", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 24.dp))
            Text("粘贴 B 站 / YouTube 链接，\n生成一份清晰、可阅读的摘要。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 24.sp, modifier = Modifier.padding(top = 12.dp))
            Button(onClick = {}, modifier = Modifier.padding(top = 28.dp).height(48.dp)) { Text("添加视频") }
        }
        DesignBottomBar()
        Spacer(Modifier.height(16.dp))
    }
}

@Preview(name = "视频库 · 浅色", widthDp = 390, heightDp = 844)
@Composable
private fun LibraryPreview() = PreviewCanvas { LibraryDesign() }

@Preview(name = "视频库 · 首次使用", widthDp = 390, heightDp = 844)
@Composable
private fun LibraryEmptyPreview() = PreviewCanvas { LibraryEmptyDesign() }

@Preview(name = "合集", widthDp = 390, heightDp = 844)
@Composable
private fun CollectionsPreview() = PreviewCanvas { CollectionsDesign() }

@Preview(name = "视频库 · 深色", widthDp = 390, heightDp = 844)
@Composable
private fun LibraryDarkPreview() = PreviewCanvas(dark = true) { LibraryDesign() }

@Preview(name = "新建总结 · 分 P 选择", widthDp = 390, heightDp = 844)
@Composable
private fun NewSummaryPreview() = PreviewCanvas { NewSummaryDesign() }

@Preview(name = "摘要阅读 · 处理中", widthDp = 390, heightDp = 844)
@Composable
private fun DetailPreview() = PreviewCanvas { DetailDesign() }

@Preview(name = "摘要阅读 · 失败保留旧结果", widthDp = 390, heightDp = 844)
@Composable
private fun DetailFailurePreview() = PreviewCanvas { DetailDesign(failedWithOldResult = true) }

@Preview(name = "服务连接与外观", widthDp = 390, heightDp = 844)
@Composable
private fun SettingsPreview() = PreviewCanvas { SettingsDesign() }
