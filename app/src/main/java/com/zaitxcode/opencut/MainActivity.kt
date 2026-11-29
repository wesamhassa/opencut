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
import java.util.Locale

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

private data class ProjectItem(val name: String, val video: Uri? = null)

@Composable
private fun WeCutApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val projects = remember { mutableStateListOf<ProjectItem>() }
    var projectName by remember { mutableStateOf("") }
    var showNewProject by remember { mutableStateOf(false) }
    var activeProject by remember { mutableStateOf<ProjectItem?>(null) }
    var pendingAudio by remember { mutableStateOf<Uri?>(null) }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val project = activeProject ?: ProjectItem("مشروع جديد")
            activeProject = project.copy(video = uri)
        }
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            pendingAudio = uri
        }
    }

    Surface(Modifier.fillMaxSize(), color = AppBg) {
        if (activeProject != null) {
            EditorScreen(
                project = activeProject!!,
                audioUri = pendingAudio,
                onBack = { activeProject = null },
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
                    val item = ProjectItem(projectName.trim().ifBlank { "مشروع بدون عنوان" })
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
                Text("0.2.0", color = Muted, fontSize = 12.sp)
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
    onBack: () -> Unit,
    onPickVideo: () -> Unit,
    onPickAudio: () -> Unit,
) {
    var duration by remember { mutableIntStateOf(0) }
    var position by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var videoView by remember { mutableStateOf<VideoView?>(null) }
    val splitPoints = remember(project.video) { mutableStateListOf<Int>() }
    var splitMessage by remember { mutableStateOf("حرّك المؤشر إلى موضع القطع ثم اضغط تقسيم") }

    LaunchedEffect(isPlaying, duration) {
        while (isPlaying && duration > 0) {
            videoView?.let { position = it.currentPosition.coerceIn(0, duration) }
            delay(250)
            if (videoView?.isPlaying == false) isPlaying = false
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "رجوع", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(project.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("محرر الفيديو", color = Accent, fontSize = 12.sp)
            }
            Text("0.2.0", color = Muted, fontSize = 11.sp)
        }

        Card(Modifier.fillMaxWidth().weight(1f, fill = false), colors = CardDefaults.cardColors(containerColor = Color.Black), shape = RoundedCornerShape(18.dp)) {
            Box(Modifier.fillMaxWidth().height(245.dp), contentAlignment = Alignment.Center) {
                if (project.video != null) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            VideoView(context).also { view ->
                                videoView = view
                                view.setVideoURI(project.video)
                                view.setOnPreparedListener { player -> duration = player.duration.coerceAtLeast(0) }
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
                        Spacer(Modifier.height(10.dp))
                        Text("اختر فيديو لبدء التحرير", color = Color.White)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onPickVideo, colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg)) { Text("استيراد فيديو") }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text(formatTime(position), color = Color.White, fontSize = 12.sp)
            IconButton(onClick = {
                videoView?.let { view ->
                    if (view.isPlaying) { view.pause(); isPlaying = false }
                    else { view.start(); isPlaying = true }
                }
            }, enabled = project.video != null) {
                Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Accent, modifier = Modifier.size(34.dp))
            }
            Text(formatTime(duration), color = Muted, fontSize = 12.sp)
        }

        Text("الخط الزمني", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 8.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text(if (project.video == null) "مسار الفيديو · فارغ" else "مسار الفيديو · ${splitPoints.size + 1} مقاطع", color = Accent, fontSize = 13.sp)
                if (duration > 0) {
                    Slider(value = position.toFloat().coerceIn(0f, duration.toFloat()), onValueChange = { position = it.toInt(); videoView?.seekTo(position) }, valueRange = 0f..duration.toFloat())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("00:00", color = Muted, fontSize = 11.sp)
                        Text("موضع التشغيل " + formatTime(position), color = Color.White, fontSize = 11.sp)
                        Text(formatTime(duration), color = Muted, fontSize = 11.sp)
                    }
                    if (splitPoints.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("نقاط التقسيم: " + splitPoints.joinToString("  |  ") { formatTime(it) }, color = Accent, fontSize = 11.sp)
                    }
                } else {
                    Box(Modifier.fillMaxWidth().height(34.dp).background(Color(0xFF292B31), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Text("سيظهر المقطع هنا بعد استيراد الفيديو", color = Muted, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(if (audioUri == null) "مسار الصوت · لم تتم إضافة صوت" else "مسار الصوت · تم اختيار ملف صوتي", color = Muted, fontSize = 12.sp)
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onPickVideo, modifier = Modifier.weight(1f)) { Text("إضافة فيديو", color = Color.White) }
            OutlinedButton(onClick = onPickAudio, modifier = Modifier.weight(1f)) { Text("إضافة صوت", color = Color.White) }
        }
        Button(
            onClick = {
                val validPosition = position > 0 && position < duration
                val farFromExisting = splitPoints.none { kotlin.math.abs(it - position) < 300 }
                if (validPosition && farFromExisting) {
                    splitPoints.add(position)
                    splitPoints.sort()
                    splitMessage = "تم تسجيل نقطة تقسيم عند ${formatTime(position)}"
                } else {
                    splitMessage = if (!validPosition) "حرّك المؤشر إلى داخل المقطع أولًا" else "توجد نقطة تقسيم قريبة من هذا الموضع"
                }
            },
            enabled = project.video != null && duration > 0,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AppBg),
            shape = RoundedCornerShape(13.dp),
        ) {
            Icon(Icons.Default.ContentCut, contentDescription = null)
            Text("  تقسيم عند موضع التشغيل", fontWeight = FontWeight.Bold)
        }
        Text(splitMessage + " · التقسيم حاليًا علامة تحرير غير إتلافية، وليس ملفًا مقصوصًا بعد.", color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp))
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
