package net.coolshell.poite.shared.feature.summary.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import net.coolshell.poite.shared.feature.settings.presentation.SettingsGroup
import net.coolshell.poite.shared.feature.summary.data.BiliSumApi
import net.coolshell.poite.shared.feature.summary.data.BiliSumSettings
import org.koin.compose.koinInject

@Composable
fun ConnectionSettings() {
    val settings = koinInject<BiliSumSettings>()
    val api = koinInject<BiliSumApi>()
    val config by settings.state.collectAsState()
    var server by remember { mutableStateOf(config.serverUrl) }
    var token by remember { mutableStateOf(config.token) }
    var visible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    SettingsGroup(label = "服务连接") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = server, onValueChange = { server = it; message = null }, modifier = Modifier.fillMaxWidth(),
                label = { Text("bilisum 服务地址") }, placeholder = { Text("https://…") }, singleLine = true)
            OutlinedTextField(value = token, onValueChange = { token = it; message = null }, modifier = Modifier.fillMaxWidth(),
                label = { Text("访问密钥") }, singleLine = true,
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = { TextButton(onClick = { visible = !visible }) { Text(if (visible) "隐藏" else "显示") } })
            message?.let { Text(it, color = if (it == "连接成功") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
            Button(onClick = {
                if (!loading) {
                    loading = true; message = null
                    scope.launch {
                        try {
                            val normalized = net.coolshell.poite.shared.feature.summary.data.normalizeServerUrl(server)
                            settings.save(normalized, token)
                            api.testConnection()
                            message = "连接成功"
                        } catch (e: Exception) {
                            message = e.userMessage().let { if (e is IllegalArgumentException) e.message ?: it else it }
                        }
                        loading = false
                    }
                }
            }, enabled = !loading, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                if (loading) CircularProgressIndicator(modifier = Modifier.height(20.dp), strokeWidth = 2.dp) else Text("保存并测试连接")
            }
            Text("地址与密钥只发送给上方配置的 bilisum 服务，不会用于其他请求。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
