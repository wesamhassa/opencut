package com.zaitxcode.opencut

import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.UUID

private val AppBg = Color(0xFF101114)
private val Panel = Color(0xFF1B1D22)
private val Accent = Color(0xFFE3B75B)
private val Muted = Color(0xFF9A9DA7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WeCutApp() }
    }
}

private data class ClipSegment(val id: Int, val startMs: Int, val endMs: Int)

private data class ProjectItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val video: Uri? = null,
    val audio: Uri? = null,
    val clips: List<ClipSegment> = emptyList(),
)

private const val PROJECTS_PREFS = "we_cut_projects"
private const val PROJECTS_KEY = "saved_projects"

private fun loadProjects(context: android.content.Context): List<ProjectItem> = runCatching {
    val raw = context.getSharedPreferences(PROJECTS_PREFS, android.content.Context.MODE_PRIVATE).getString(PROJECTS_KEY, "[]") ?: "[]"
    val array = JSONArray(raw)
    buildList {
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val clipArray = item.optJSONArray("clips") ?: JSONArray()
            val savedClips = buildList {
                for (j in 0 until clipArray.length()) {
                    val clip = clipArray.getJSONObject(j)
                    add(ClipSegment(clip.optInt("id"), clip.optInt("start"), clip.optInt("end")))
                }
            }
            add(ProjectItem(
                id = item.optString("id", UUID.randomUUID().toString()),
                name = item.optString("name", "مشروع بدون عنوان"),
                video = item.optString("video").takeIf { it.isNotBlank() }?.let(Uri::parse),
                audio = item.optString("audio").takeIf { it.isNotBlank() }?.let(Uri::parse),
                clips = savedClips,
            ))
        }
    }
}.getOrDefault(emptyList())

private fun saveProjects(context: android.content.Context, projects: List<ProjectItem>) {
    val array = JSONArray()
    projects.forEach { project ->
        val clips = JSONArray()
        project.clips.forEach { clip -> clips.put(JSONObject().put("id", clip.id).put("start", clip.startMs).put("end", clip.endMs)) }
        array.put(JSONObject().put("id", project.id).put("name", project.name)
            .put("video", project.video?.toString() ?: "").put("audio", project.audio?.toString() ?: "").put("clips", clips))
    }
    context.getSharedPreferences(PROJECTS_PREFS, android.content.Context.MODE_PRIVATE).edit()
        .putString(PROJECTS_KEY, array.toString()).apply()
}

@Composable
private fun WeCutApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val projects = remember { mutableStateListOf<ProjectItem>().apply { addAll(loadProjects(context)) } }
    LaunchedEffect(projects.toList()) { saveProjects(context, projects.toList()) }
    var projectName by remember { mutableStateOf("") }
    var showNewProject by remember { mutableStateOf(false) }
    var activeProject by remember { mutableStateOf<ProjectItem?>(null) }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            activeProject = (activeProject?.copy(video = uri, clips = emptyList()) ?: ProjectItem(name = "مشروع جديد", video = uri)).also { updated ->
                val index = projects.indexOfFirst { it.id == updated.id }
                if (index >= 0) projects[index] = updated else projects.add(0, updated)
            }
        }
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            activeProject = activeProject?.copy(audio = uri)?.also { updated ->
                val index = projects.indexOfFirst { it.id == updated.id }
                if (index >= 0) projects[index] = updated else projects.add(0, updated)
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = AppBg) {
        if (activeProject != null) {
            EditorScreen(
                project = activeProject!!,
                audioUri = activeProject!!.audio,
                onProjectChange = { updated ->
                    activeProject = updated
                    val index = projects.indexOfFirst { it.id == updated.id }
                    if (index >= 0) projects[index] = updated else projects.add(0, updated)
                },
                onBack = {
                    activeProject?.let { updated ->
                        val index = projects.indexOfFirst { it.id == updated.id }
                        if (index >= 0) projects[index] = updated else projects.add(0, updated)
                    }
                    activeProject = null
                },
                onPickVideo = { videoPicker.launch(arrayOf("video/*")) },
                onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
            )
        } else {
            HomeScreen(
                projects = projects,
                onNew = { showNewProject = true },
                onOpen = { activeProject = it },
                onPickVideo = { showNewProject = true },
                onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
            )
        }
    }

    if (showNewProject) {
        AlertDialog(
            onDismissRequest = { showNewProject = false },
            containerColor = Panel,
            title = { Text("مشروع جديد", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = projectName,
                    onValueChange = { projectName = it },
                    label = { Text("اسم المشروع") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Accent,
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Muted,
                        focusedLabelColor = Accent,
                        unfocusedLabelColor = Muted,
                        focusedContainerColor = Panel,
                        unfocusedContainerColor = Panel,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val item = ProjectItem(name = projectName.trim().ifBlank { "مشروع بدون عنوان" })
                    projects.add(0, item)
                    activeProject = item
                    projectName = ""
                    showNewProject = false
                }) { Text("إنشاء وفتح", color = Accent) }
            },
            dismissButton = { TextButton(onClick = { showNewProject = false }) { Text("إلغاء", color = Muted) } },
        )
    }
}

@Composable
private fun HomeScreen(
    projects: List<ProjectItem>,
    onNew: () -> Unit,
    onOpen: (ProjectItem) -> Unit,
    onPickVideo: () -> Unit,
    onPickAudio: () -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).background(Accent, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                    Text("W", color = AppBg, fontSize = 29.sp, fontWeight = FontWeight.Black)
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("We Cut", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("محرّر الفيديو", color = Accent, fontSize = 13.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("0.5.0", color = Muted, fontSize = 12.sp)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("اصنع مقطعك القادم", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(7.dp))
                    Text("ابدأ مشروعًا وافتح محرر الفيديو.", color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = onNew, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg), shape = RoundedCornerShape(15.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text("  مشروع جديد", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
        item { Text("أدوات سريعة", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction(Modifier.weight(1f), { Icon(Icons.Default.VideoLibrary, null, tint = Accent, modifier = Modifier.size(27.dp)) }, "استيراد فيديو", "فتح المحرر", onNew)
                QuickAction(Modifier.weight(1f), { Icon(Icons.Default.MusicNote, null, tint = Accent, modifier = Modifier.size(27.dp)) }, "استيراد صوت", "ملف صوتي", onPickAudio)
            }
        }
        item {
            OutlinedButton(onClick = onPickVideo, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Default.FolderOpen, contentDescription = null)
                Text("  إنشاء مشروع لاستيراد فيديو")
            }
        }
        item { Text("مشاريعي", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        if (projects.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(27.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Movie, null, tint = Muted, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("لا توجد مشاريع حتى الآن", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("اضغط «مشروع جديد» للبدء.", color = Muted, fontSize = 13.sp)
                    }
                }
            }
        }
        items(projects.size) { index ->
            val project = projects[index]
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onOpen(project) }) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Movie, null, tint = Accent)
                    Text(project.name, color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp))
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun EditorScreen(
    project: ProjectItem,
    audioUri: Uri?,
    onProjectChange: (ProjectItem) -> Unit,
    onBack: () -> Unit,
    onPickVideo: () -> Unit,
    onPickAudio: () -> Unit,
) {
    var duration by remember(project.video) { mutableIntStateOf(0) }
    var position by remember(project.video) { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var videoView by remember { mutableStateOf<VideoView?>(null) }
    val clips = remember(project.id, project.video) { mutableStateListOf<ClipSegment>().apply { addAll(project.clips) } }
    var selectedClipId by remember(project.video) { mutableIntStateOf(1) }
    var nextClipId by remember(project.video) { mutableIntStateOf(2) }
    var editMessage by remember { mutableStateOf("حدد مقطعًا ثم استخدم أدوات التحرير") }
    val selectedClip = clips.firstOrNull { it.id == selectedClipId }

    LaunchedEffect(isPlaying, selectedClipId, duration) {
        while (isPlaying && duration > 0) {
            val view = videoView
            if (view != null) {
                position = view.currentPosition.coerceIn(0, duration)
                val active = clips.firstOrNull { it.id == selectedClipId }
                if (active != null && position >= active.endMs) {
                    val currentIndex = clips.indexOfFirst { it.id == active.id }
                    val nextClip = clips.getOrNull(currentIndex + 1)
                    if (nextClip != null) {
                        view.seekTo(nextClip.startMs)
                        position = nextClip.startMs
                        view.start()
                    } else {
                        view.pause()
                        isPlaying = false
                        position = active.endMs
                    }
                } else if (!view.isPlaying && position < (active?.endMs ?: duration)) {
                    isPlaying = false
                }
            }
            delay(180)
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "رجوع", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(project.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("محرر الفيديو", color = Accent, fontSize = 12.sp)
            }
            Text("0.5.0", color = Muted, fontSize = 11.sp)
        }
        Card(Modifier.fillMaxWidth().weight(1f, fill = false), colors = CardDefaults.cardColors(containerColor = Color.Black), shape = RoundedCornerShape(18.dp)) {
            Box(Modifier.fillMaxWidth().height(215.dp), contentAlignment = Alignment.Center) {
                if (project.video != null) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            VideoView(context).also { view ->
                                videoView = view
                                view.setVideoURI(project.video)
                                view.setOnPreparedListener { player ->
                                    duration = player.duration.coerceAtLeast(0)
                                    if (clips.isEmpty() && duration > 0) {
                                        clips.add(ClipSegment(1, 0, duration))
                                        selectedClipId = 1
                                        onProjectChange(project.copy(clips = clips.toList()))
                                    }
                                }
                                view.setOnCompletionListener { isPlaying = false; position = duration }
                            }
                        },
                        update = { view ->
                            if (view.tag != project.video.toString()) {
                                view.tag = project.video.toString()
                                view.setVideoURI(project.video)
                            }
                        },
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.VideoLibrary, null, tint = Muted, modifier = Modifier.size(48.dp))
                        Text("اختر فيديو لبدء التحرير", color = Color.White)
                        Button(onClick = onPickVideo) { Text("استيراد فيديو") }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text(formatTime(position), color = Color.White, fontSize = 12.sp)
            IconButton(onClick = {
                val view = videoView
                val clip = selectedClip
                if (view != null && clip != null) {
                    if (view.isPlaying) { view.pause(); isPlaying = false }
                    else {
                        if (position < clip.startMs || position >= clip.endMs) {
                            view.seekTo(clip.startMs)
                            position = clip.startMs
                        }
                        view.start()
                        isPlaying = true
                    }
                }
            }, enabled = project.video != null && selectedClip != null) {
                Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Accent, modifier = Modifier.size(34.dp))
            }
            Text(formatTime(duration), color = Muted, fontSize = 12.sp)
        }
        Text("الخط الزمني · ${clips.size} مقاطع", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 4.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Column(Modifier.padding(10.dp)) {
                if (clips.isEmpty()) Text("استورد فيديو لإنشاء أول مقطع", color = Muted, fontSize = 12.sp)
                clips.forEachIndexed { index, clip ->
                    val selected = clip.id == selectedClipId
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).clickable {
                            selectedClipId = clip.id
                            position = clip.startMs
                            videoView?.pause()
                            isPlaying = false
                            videoView?.seekTo(clip.startMs)
                            editMessage = "تم تحديد المقطع ${index + 1}"
                        },
                        colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFF4D3C70) else Color(0xFF292B31)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("مقطع ${index + 1}", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text("${formatTime(clip.startMs)} – ${formatTime(clip.endMs)}", color = if (selected) Accent else Muted, fontSize = 10.sp)
                        }
                    }
                }
                if (duration > 0) {
                    Slider(
                        value = position.toFloat().coerceIn(0f, duration.toFloat()),
                        onValueChange = {
                            position = it.toInt()
                            videoView?.seekTo(position)
                            clips.firstOrNull { clip -> position >= clip.startMs && position < clip.endMs }?.let { selectedClipId = it.id }
                            videoView?.pause()
                            isPlaying = false
                        },
                        valueRange = 0f..duration.toFloat(),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("00:00", color = Muted, fontSize = 10.sp)
                        Text("الموضع ${formatTime(position)}", color = Color.White, fontSize = 10.sp)
                        Text(formatTime(duration), color = Muted, fontSize = 10.sp)
                    }
                }
                Text(if (audioUri == null) "مسار الصوت · لم تتم إضافة صوت" else "مسار الصوت · تم اختيار ملف صوتي", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 7.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onPickVideo, modifier = Modifier.weight(1f)) { Text("إضافة فيديو", color = Color.White) }
            OutlinedButton(onClick = onPickAudio, modifier = Modifier.weight(1f)) { Text("إضافة صوت", color = Color.White) }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = {
                    val clip = clips.firstOrNull { it.id == selectedClipId }
                    if (clip != null && position > clip.startMs + 250 && position < clip.endMs - 250) {
                        val index = clips.indexOfFirst { it.id == clip.id }
                        val right = ClipSegment(nextClipId++, position, clip.endMs)
                        clips[index] = clip.copy(endMs = position)
                        clips.add(index + 1, right)
                        selectedClipId = right.id
                        onProjectChange(project.copy(clips = clips.toList()))
                        editMessage = "تم فصل المقطع إلى جزأين عند ${formatTime(position)}"
                    } else editMessage = "ضع المؤشر داخل المقطع المحدد بعيدًا عن طرفيه"
                },
                enabled = selectedClip != null && duration > 0,
                modifier = Modifier.weight(1.1f),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg),
            ) {
                Icon(Icons.Default.ContentCut, null)
                Text(" تقسيم")
            }
            OutlinedButton(
                onClick = {
                    val index = clips.indexOfFirst { it.id == selectedClipId }
                    if (index >= 0 && clips.size > 1) {
                        clips.removeAt(index)
                        onProjectChange(project.copy(clips = clips.toList()))
                        selectedClipId = clips.getOrNull(index.coerceAtMost(clips.lastIndex))?.id ?: clips.last().id
                        position = clips.first { it.id == selectedClipId }.startMs
                        videoView?.pause()
                        isPlaying = false
                        videoView?.seekTo(position)
                        editMessage = "حُذف المقطع من ترتيب المشروع"
                    } else editMessage = "لا يمكن حذف آخر مقطع"
                },
                enabled = clips.size > 1 && selectedClip != null,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.Delete, null, tint = Color.White)
                Text("حذف")
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val i = clips.indexOfFirst { it.id == selectedClipId }
                    if (i > 0) { val item = clips.removeAt(i); clips.add(i - 1, item); onProjectChange(project.copy(clips = clips.toList())); editMessage = "تم نقل المقطع إلى اليسار" }
                },
                enabled = clips.indexOfFirst { it.id == selectedClipId } > 0,
                modifier = Modifier.weight(1f),
            ) { Text("نقل لليسار", color = Color.White) }
            OutlinedButton(
                onClick = {
                    val i = clips.indexOfFirst { it.id == selectedClipId }
                    if (i >= 0 && i < clips.lastIndex) { val item = clips.removeAt(i); clips.add(i + 1, item); onProjectChange(project.copy(clips = clips.toList())); editMessage = "تم نقل المقطع إلى اليمين" }
                },
                enabled = clips.indexOfFirst { it.id == selectedClipId } >= 0 && clips.indexOfFirst { it.id == selectedClipId } < clips.lastIndex,
                modifier = Modifier.weight(1f),
            ) { Text("نقل لليمين", color = Color.White) }
        }
        Text(
            editMessage + " · ترتيب المقاطع داخل المشروع فقط؛ المصدر الأصلي محفوظ، والتصدير لم يُنفذ بعد.",
            color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 3.dp),
        )
    }
}

@Composable
private fun QuickAction(modifier: Modifier = Modifier, icon: @Composable () -> Unit, title: String, subtitle: String, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            icon()
            Spacer(Modifier.height(13.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}

private fun formatTime(ms: Int): String {
    val seconds = (ms / 1000).coerceAtLeast(0)
    return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)
}
