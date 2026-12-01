package net.coolshell.poite.shared.feature.summary.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class TaskStatus {
    @SerialName("queued") QUEUED,
    @SerialName("running") RUNNING,
    @SerialName("waiting_offpeak") WAITING_OFFPEAK,
    @SerialName("completed") COMPLETED,
    @SerialName("failed") FAILED,
    @SerialName("cancelled") CANCELLED,
}

@Serializable
data class VideoPage(
    val page: Int,
    val title: String,
    @SerialName("source_url") val sourceUrl: String = "",
    @SerialName("cover_url") val coverUrl: String = "",
    val duration: Double? = null,
)

@Serializable
data class VideoSummary(
    @SerialName("video_id") val id: String,
    val title: String,
    val platform: String = "",
    @SerialName("source_url") val sourceUrl: String = "",
    @SerialName("cover_url") val coverUrl: String = "",
    val duration: Double? = null,
    @SerialName("latest_task_id") val latestTaskId: String? = null,
    @SerialName("latest_status") val latestStatus: TaskStatus? = null,
    @SerialName("latest_stage") val latestStage: String? = null,
    @SerialName("has_result") val hasResult: Boolean = false,
    @SerialName("last_summary_at") val lastSummaryAt: String? = null,
    val pages: List<VideoPage> = emptyList(),
)

@Serializable
data class VideoDetail(
    @SerialName("video_id") val id: String,
    val title: String,
    val platform: String = "",
    @SerialName("source_url") val sourceUrl: String = "",
    @SerialName("cover_url") val coverUrl: String = "",
    val duration: Double? = null,
    @SerialName("latest_task_id") val latestTaskId: String? = null,
    @SerialName("latest_status") val latestStatus: TaskStatus? = null,
    @SerialName("latest_stage") val latestStage: String? = null,
    @SerialName("has_result") val hasResult: Boolean = false,
    val pages: List<VideoPage> = emptyList(),
    @SerialName("latest_result") val latestResult: TaskResult? = null,
    @SerialName("latest_error_message") val latestErrorMessage: String? = null,
)

@Serializable
data class VideoLibrary(
    val videos: List<VideoSummary> = emptyList(),
    val collections: List<CollectionSummary> = emptyList(),
    @SerialName("has_more") val hasMore: Boolean = false,
    val total: Int? = null,
)

@Serializable
data class CollectionSummary(
    @SerialName("collection_id") val id: String,
    val title: String,
    @SerialName("cover_url") val coverUrl: String = "",
    @SerialName("owner_name") val ownerName: String? = null,
    @SerialName("item_count") val itemCount: Int = 0,
    @SerialName("summarized_count") val summarizedCount: Int = 0,
)

@Serializable
data class CollectionItem(
    val position: Int = 0,
    val title: String,
    @SerialName("source_url") val sourceUrl: String = "",
    @SerialName("cover_url") val coverUrl: String = "",
    val duration: Double? = null,
    @SerialName("video_id") val videoId: String? = null,
    @SerialName("has_result") val hasResult: Boolean = false,
    @SerialName("latest_status") val latestStatus: TaskStatus? = null,
)

@Serializable
data class VideoCollection(
    @SerialName("collection_id") val id: String,
    val title: String,
    @SerialName("cover_url") val coverUrl: String = "",
    @SerialName("owner_name") val ownerName: String? = null,
    @SerialName("item_count") val itemCount: Int = 0,
    @SerialName("summarized_count") val summarizedCount: Int = 0,
    val items: List<CollectionItem> = emptyList(),
)

@Serializable
data class TaskSummary(
    @SerialName("task_id") val id: String,
    val status: TaskStatus,
    @SerialName("page_number") val pageNumber: Int? = null,
    @SerialName("page_title") val pageTitle: String? = null,
    val title: String? = null,
)

@Serializable
data class TimelineItem(
    val start: Double? = null,
    val title: String? = null,
    val summary: String? = null,
    val text: String? = null,
)

@Serializable
data class ChapterGroup(
    val title: String? = null,
    val start: Double? = null,
    val summary: String? = null,
    val children: List<TimelineItem> = emptyList(),
)

@Serializable
data class TaskResult(
    val overview: String = "",
    @SerialName("knowledge_note_markdown") val noteMarkdown: String = "",
    @SerialName("transcript_text") val transcript: String = "",
    @SerialName("key_points") val keyPoints: List<String> = emptyList(),
    val timeline: List<TimelineItem> = emptyList(),
    @SerialName("chapter_groups") val chapterGroups: List<ChapterGroup> = emptyList(),
)

@Serializable
data class TaskProgress(
    @SerialName("task_id") val id: String,
    val status: TaskStatus,
    val progress: Int = 0,
    @SerialName("latest_stage") val stage: String? = null,
    @SerialName("latest_message") val message: String? = null,
)

@Serializable
data class TaskDetail(
    @SerialName("task_id") val id: String,
    val status: TaskStatus,
    @SerialName("page_number") val pageNumber: Int? = null,
    val result: TaskResult? = null,
    @SerialName("error_message") val errorMessage: String? = null,
)

@Serializable
data class ProbeResponse(
    val video: VideoSummary,
    val cached: Boolean = false,
    @SerialName("requires_selection") val requiresSelection: Boolean = false,
    val pages: List<VideoPage> = emptyList(),
    val collection: CollectionSummary? = null,
)

@Serializable
data class ProbeRequest(val url: String)

@Serializable
data class TaskCreateRequest(
    @SerialName("page_number") val pageNumber: Int? = null,
)

@Serializable
data class BatchRequest(
    @SerialName("page_numbers") val pageNumbers: List<Int> = emptyList(),
    val confirm: Boolean = false,
)

@Serializable
data class BatchResponse(
    @SerialName("requires_confirmation") val requiresConfirmation: Boolean = false,
    @SerialName("created_tasks") val createdTasks: List<TaskDetail> = emptyList(),
    @SerialName("skipped_pages") val skippedPages: List<BatchPage> = emptyList(),
    @SerialName("conflict_pages") val conflictPages: List<BatchPage> = emptyList(),
)

@Serializable
data class BatchPage(
    @SerialName("page_number") val pageNumber: Int,
    @SerialName("page_title") val pageTitle: String? = null,
    val reason: String? = null,
    @SerialName("has_existing_result") val hasExistingResult: Boolean = false,
)
