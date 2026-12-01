package net.coolshell.poite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.coolshell.poite.shared.core.ui.preview.CollectionsDesign
import net.coolshell.poite.shared.core.ui.preview.DetailDesign
import net.coolshell.poite.shared.core.ui.preview.LibraryDesign
import net.coolshell.poite.shared.core.ui.preview.LibraryEmptyDesign
import net.coolshell.poite.shared.core.ui.preview.NewSummaryDesign
import net.coolshell.poite.shared.core.ui.preview.PreviewCanvas
import net.coolshell.poite.shared.core.ui.preview.SettingsDesign

/** 只存在 debug：用真实 Compose 渲染静态设计稿，方便逐页评审与截图。 */
class DesignGalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var selected by remember { mutableIntStateOf(intent.getIntExtra(EXTRA_DESIGN, -1)) }
            if (selected < 0) {
                DesignGallery(onSelect = { selected = it })
            } else {
                PreviewCanvas(dark = selected == 1) {
                    when (selected) {
                        0, 1 -> LibraryDesign()
                        2 -> NewSummaryDesign()
                        3 -> DetailDesign()
                        4 -> DetailDesign(failedWithOldResult = true)
                        5 -> SettingsDesign()
                        6 -> CollectionsDesign()
                        else -> LibraryEmptyDesign()
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_DESIGN = "design"
    }
}

@Composable
private fun DesignGallery(onSelect: (Int) -> Unit) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 48.dp)) {
                Text("poite 设计画廊", style = MaterialTheme.typography.headlineMedium)
                Text("静态设计预览 · 未连接服务", modifier = Modifier.padding(top = 8.dp))
                LazyColumn(
                    modifier = Modifier.padding(top = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        listOf(
                            "视频库 · 浅色",
                            "视频库 · 深色",
                            "新建总结 · 分 P 选择",
                            "摘要阅读 · 处理中",
                            "摘要阅读 · 失败保留旧结果",
                            "服务连接与外观",
                            "合集",
                            "视频库 · 首次使用",
                        ).withIndex().toList(),
                    ) { (index, title) ->
                        Button(onClick = { onSelect(index) }, modifier = Modifier.fillMaxWidth()) {
                            Text(title)
                        }
                    }
                }
            }
        }
    }
}
