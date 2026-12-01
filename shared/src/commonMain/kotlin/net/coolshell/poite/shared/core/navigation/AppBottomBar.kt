package net.coolshell.poite.shared.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import net.coolshell.poite.shared.core.ui.LocalThemeAssets
import net.coolshell.poite.shared.core.ui.ThemeAssetImage
import net.coolshell.poite.shared.core.ui.glass
import net.coolshell.poite.shared.feature.theme.domain.ThemeSlot
import net.coolshell.poite.shared.generated.resources.Res
import net.coolshell.poite.shared.generated.resources.compose_multiplatform
import net.coolshell.poite.shared.generated.resources.home_title
import net.coolshell.poite.shared.generated.resources.settings_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private data class Tab(
    val label: String,
    val icon: ImageVector,
    val slot: String,
    val testTag: String,
    val isSelected: (NavController) -> Boolean,
    val onClick: (NavController) -> Unit,
)

/** 悬浮胶囊底部 Tab：圆角浮起、选中项药丸高亮。新 tab 在 tabs 加一项 + AppNavHost 注册 */
@Composable
fun AppBottomBar(navController: NavController) {
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination

    val tabs = listOf(
        Tab(
            label = "视频库",
            icon = Icons.Filled.Home,
            slot = ThemeSlot.TAB_HOME,
            testTag = "bottombar-home-tab",
            isSelected = { destination?.hasRoute<HomeRoute>() == true },
            onClick = { it.navigateTab(HomeRoute) },
        ),
        Tab(
            label = "合集",
            icon = Icons.Filled.Menu,
            slot = ThemeSlot.TAB_HOME,
            testTag = "bottombar-collections-tab",
            isSelected = { destination?.hasRoute<CollectionsRoute>() == true },
            onClick = { it.navigateTab(CollectionsRoute) },
        ),
        Tab(
            label = "设置",
            icon = Icons.Filled.Settings,
            slot = ThemeSlot.TAB_SETTINGS,
            testTag = "bottombar-settings-tab",
            isSelected = { destination?.hasRoute<SettingsRoute>() == true },
            onClick = { it.navigateTab(SettingsRoute) },
        ),
    )

    Surface(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp)
            .fillMaxWidth()
            .glass(RoundedCornerShape(50)),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            tabs.forEach { tab ->
                val selected = tab.isSelected(navController)
                val contentColor = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    onClick = { tab.onClick(navController) },
                    modifier = Modifier.weight(1f).testTag(tab.testTag),
                    shape = RoundedCornerShape(24.dp),
                    color = if (selected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (LocalThemeAssets.current.containsKey(tab.slot)) {
                            ThemeAssetImage(
                                slot = tab.slot,
                                defaultRes = Res.drawable.compose_multiplatform,
                                contentDescription = tab.label,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Icon(
                                tab.icon,
                                contentDescription = tab.label,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(tab.label, style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = contentColor)
                    }
                }
            }
        }
    }
}

/** tab 切换标准行为：回到根、单实例、保存/恢复各 tab 状态 */
private fun NavController.navigateTab(route: Any) {
    navigate(route) {
        popUpTo(HomeRoute::class) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
