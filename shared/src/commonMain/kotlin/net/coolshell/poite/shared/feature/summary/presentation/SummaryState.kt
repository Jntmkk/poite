package net.coolshell.poite.shared.feature.summary.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.coolshell.poite.shared.feature.summary.data.BiliSumApi
import net.coolshell.poite.shared.feature.summary.data.ConnectionException
import net.coolshell.poite.shared.feature.summary.domain.BatchResponse
import net.coolshell.poite.shared.feature.summary.domain.ProbeResponse
import net.coolshell.poite.shared.feature.summary.domain.TaskDetail
import net.coolshell.poite.shared.feature.summary.domain.TaskProgress
import net.coolshell.poite.shared.feature.summary.domain.TaskResult
import net.coolshell.poite.shared.feature.summary.domain.TaskStatus
import net.coolshell.poite.shared.feature.summary.domain.TaskSummary
import net.coolshell.poite.shared.feature.summary.domain.VideoCollection
import net.coolshell.poite.shared.feature.summary.domain.VideoDetail
import net.coolshell.poite.shared.feature.summary.domain.VideoLibrary
import net.coolshell.poite.shared.feature.summary.domain.VideoSummary

suspend fun <T> apiCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: ConnectionException) {
    Result.failure(e)
} catch (e: Exception) {
    Result.failure(ConnectionException("请求失败，请稍后重试"))
}

fun Throwable.userMessage() = (this as? ConnectionException)?.userMessage ?: "请求失败，请稍后重试"

fun TaskStatus?.label(hasResult: Boolean = false): String = when (this) {
    TaskStatus.QUEUED -> "等待处理"
    TaskStatus.RUNNING -> "正在生成摘要"
    TaskStatus.WAITING_OFFPEAK -> "等待错峰处理"
    TaskStatus.COMPLETED -> if (hasResult) "已总结" else "未产出摘要"
    TaskStatus.FAILED -> if (hasResult) "本次生成失败" else "生成失败"
    TaskStatus.CANCELLED -> "已取消"
    null -> if (hasResult) "已总结" else "未总结"
}

fun TaskStatus?.active() = this == TaskStatus.QUEUED || this == TaskStatus.RUNNING || this == TaskStatus.WAITING_OFFPEAK

fun formatDuration(seconds: Double?): String = seconds?.toLong()?.let {
    val h = it / 3600
    val m = it % 3600 / 60
    val s = it % 60
    if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
} ?: "时长未知"

fun formatTimestamp(seconds: Double?): String = formatDuration(seconds)

@Composable
fun rememberLibraryState(api: BiliSumApi): LibraryState {
    var state by remember { mutableStateOf(LibraryState()) }
    val scope = rememberCoroutineScope()
    suspend fun load() {
        state = state.copy(loading = true, error = null)
        apiCall { api.library(state.query, state.filter) }
            .onSuccess { state = state.copy(loading = false, library = it, hasMore = it.hasMore) }
            .onFailure { state = state.copy(loading = false, error = it.userMessage()) }
    }
    LaunchedEffect(state.query, state.filter) {
        if (state.query.isNotBlank()) delay(300)
        load()
    }
    return LibraryState(
        loading = state.loading, library = state.library, error = state.error,
        query = state.query, filter = state.filter,
        hasMore = state.hasMore, loadingMore = state.loadingMore,
        onQuery = { state = state.copy(query = it) },
        onFilter = { state = state.copy(filter = it) },
        loadMore = {
            if (state.hasMore && !state.loadingMore && !state.loading) {
                state = state.copy(loadingMore = true, error = null)
                scope.launch {
                    val offset = state.library?.videos?.size ?: 0
                    apiCall { api.library(state.query, state.filter, offset = offset) }
                        .onSuccess {
                            state = state.copy(
                                loadingMore = false,
                                library = it.copy(videos = appendPage(state.library?.videos ?: emptyList(), PageResult(it.videos, it.hasMore)) { video -> video.id }),
                                hasMore = it.hasMore,
                            )
                        }
                        .onFailure { state = state.copy(loadingMore = false, error = it.userMessage()) }
                }
            }
        },
        refresh = { scope.launch { load() } },
    )
}

data class LibraryState(
    val loading: Boolean = true,
    val library: VideoLibrary? = null,
    val error: String? = null,
    val query: String = "",
    val filter: String = "",
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val onQuery: (String) -> Unit = {},
    val onFilter: (String) -> Unit = {},
    val loadMore: () -> Unit = {},
    val refresh: () -> Unit = {},
) {
    val videos get() = library?.videos ?: emptyList()
    val collections get() = library?.collections ?: emptyList()
}

@Composable
fun rememberNewSummaryState(api: BiliSumApi): NewSummaryState {
    var state by remember { mutableStateOf(NewSummaryState()) }
    val scope = rememberCoroutineScope()
    return NewSummaryState(
        url = state.url, probe = state.probe, loading = state.loading,
        error = state.error, selected = state.selected, conflict = state.conflict,
        completed = state.completed,
        onUrl = { state = state.copy(url = it, error = null) },
        onProbe = {
            if (state.url.isBlank()) {
                state = state.copy(error = "请粘贴视频链接或 BV 号")
            } else if (!state.url.trim().startsWith("http") && !state.url.trim().startsWith("BV", ignoreCase = true)) {
                state = state.copy(error = "请输入完整的视频链接或 BV 号")
            } else if (!state.loading) {
                state = state.copy(loading = true, error = null, conflict = null)
                scope.launch {
                    apiCall { api.probe(state.url) }.onSuccess {
                        state = state.copy(loading = false, probe = it, selected = it.pages.map { p -> p.page }.toSet())
                    }.onFailure { state = state.copy(loading = false, error = it.userMessage()) }
                }
            }
        },
        onToggle = { page ->
            state = state.copy(selected = if (page in state.selected) state.selected - page else state.selected + page)
        },
        onAll = { all -> state = state.copy(selected = if (all) state.probe?.pages?.map { it.page }?.toSet() ?: emptySet() else emptySet()) },
        onConfirm = {
            state.probe?.let { probe ->
                if (state.selected.isEmpty() && probe.pages.isNotEmpty()) {
                    state = state.copy(error = "至少选择一个分 P")
                } else if (!state.loading) {
                    state = state.copy(loading = true, error = null)
                    scope.launch {
                        apiCall {
                            if (probe.pages.size == 1) api.createTask(probe.video.id, probe.pages.first().page).let { created ->
                                BatchResponse(createdTasks = listOf(created))
                            } else api.createBatch(probe.video.id, state.selected.sorted(), confirm = state.conflict != null)
                        }.onSuccess { result ->
                            state = if (result.requiresConfirmation && state.conflict == null) {
                                state.copy(loading = false, conflict = result)
                            } else if (result.createdTasks.isEmpty()) {
                                state.copy(loading = false, conflict = null, error = "所选内容已有摘要或正在处理，无需重复创建")
                            } else {
                                state.copy(loading = false, conflict = null, completed = probe.video.id)
                            }
                        }.onFailure { state = state.copy(loading = false, error = it.userMessage()) }
                    }
                }
            }
        },
        onCancelConflict = { state = state.copy(conflict = null) },
        onReset = { state = NewSummaryState(url = state.url) },
    )
}

data class NewSummaryState(
    val url: String = "",
    val probe: ProbeResponse? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val selected: Set<Int> = emptySet(),
    val conflict: BatchResponse? = null,
    val completed: String? = null,
    val onUrl: (String) -> Unit = {},
    val onProbe: () -> Unit = {},
    val onToggle: (Int) -> Unit = {},
    val onAll: (Boolean) -> Unit = {},
    val onConfirm: () -> Unit = {},
    val onCancelConflict: () -> Unit = {},
    val onReset: () -> Unit = {},
)

@Composable
fun rememberVideoState(api: BiliSumApi, id: String): VideoState {
    var state by remember(id) { mutableStateOf(VideoState()) }
    val scope = rememberCoroutineScope()
    suspend fun load() {
        state = state.copy(loading = state.video == null, error = null)
        val videoResult = apiCall { api.video(id) }
        val tasksResult = apiCall { api.tasks(id) }
        val video = videoResult.getOrNull()
        val tasks = tasksResult.getOrNull() ?: emptyList()
        if (video != null) {
            val page = state.page ?: video.pages.firstOrNull()?.page
            val pageTasks = tasks.filter { it.pageNumber == page || (page == null && it.pageNumber == null) }
            val resultTask = pageTasks.firstOrNull { it.status == TaskStatus.COMPLETED }
                ?: tasks.firstOrNull { it.status == TaskStatus.COMPLETED }
            val result = state.results[resultTask?.id]
                ?: resultTask?.let { apiCall { api.task(it.id) }.getOrNull()?.result }
                ?: video.latestResult
            state = state.copy(
                loading = false, video = video, tasks = tasks, page = page,
                result = result, results = result?.let { r -> state.results + (resultTask?.id to r) } ?: state.results,
            )
            val active = pageTasks.firstOrNull { it.status.active() } ?: tasks.firstOrNull { it.status.active() }
            if (active != null) {
                apiCall { api.progress(active.id) }.onSuccess { state = state.copy(progress = it) }
            }
        }
        state = state.copy(loading = false, error = videoResult.exceptionOrNull()?.userMessage() ?: tasksResult.exceptionOrNull()?.userMessage())
    }
    LaunchedEffect(id, state.page) { load() }
    LaunchedEffect(id, state.progress?.status) {
        if (state.progress?.status.active() == true) {
            delay(3000)
            load()
        }
    }
    return VideoState(
        loading = state.loading, video = state.video, result = state.result,
        tasks = state.tasks, page = state.page, progress = state.progress, error = state.error,
        onPage = { page -> state = state.copy(page = page, result = null, progress = null); scope.launch { load() } },
        onRefresh = { scope.launch { load() } },
    )
}

data class VideoState(
    val loading: Boolean = true,
    val video: VideoDetail? = null,
    val result: TaskResult? = null,
    val tasks: List<TaskSummary> = emptyList(),
    val page: Int? = null,
    val progress: TaskProgress? = null,
    val error: String? = null,
    val results: Map<String?, TaskResult> = emptyMap(),
    val onPage: (Int?) -> Unit = {},
    val onRefresh: () -> Unit = {},
)

@Composable
fun rememberCollectionState(api: BiliSumApi, id: String): CollectionState {
    var state by remember(id) { mutableStateOf(CollectionState()) }
    val scope = rememberCoroutineScope()
    fun load() = scope.launch {
        state = state.copy(loading = state.collection == null, error = null)
        apiCall { api.collection(id) }.onSuccess { state = state.copy(loading = false, collection = it) }
            .onFailure { state = state.copy(loading = false, error = it.userMessage()) }
    }
    LaunchedEffect(id) { load() }
    return CollectionState(state.loading, state.collection, state.error, state.query, onQuery = { state = state.copy(query = it) }, refresh = { load() })
}

data class CollectionState(
    val loading: Boolean = true,
    val collection: VideoCollection? = null,
    val error: String? = null,
    val query: String = "",
    val onQuery: (String) -> Unit = {},
    val refresh: () -> Unit = {},
)
